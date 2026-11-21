package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.effect.DevouredVitalityEffect;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DevouredVitalityHandler {
    private static final Map<UUID, Long> NEXT_APPLY = new HashMap<UUID, Long>();

    private DevouredVitalityHandler() {
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        Player player;
        int seconds;
        block6: {
            block5: {
                LivingEntity livingEntity;
                seconds = (Integer)DogConfig.COMMON.regenHaltSeconds.get();
                if (seconds <= 0 || !((livingEntity = event.getEntity()) instanceof Player)) break block5;
                player = (Player)livingEntity;
                if (!player.level().isClientSide) break block6;
            }
            return;
        }
        DamageSource source = event.getSource();
        if (!(source.is(ModDamageTypes.DEVOUR) || source.is(ModDamageTypes.LASER) || source.is(ModDamageTypes.FIREBALL))) {
            return;
        }
        long now = player.level().getGameTime();
        Long next = NEXT_APPLY.get(player.getUUID());
        if (next != null && now < next) {
            return;
        }
        NEXT_APPLY.put(player.getUUID(), now + (long)((Integer)DogConfig.COMMON.regenHaltCooldownSeconds.get()).intValue() * 20L);
        player.addEffect(new MobEffectInstance((MobEffect)ModEffects.DEVOURED_VITALITY.get(), seconds * 20, (Integer)DogConfig.COMMON.regenHaltLevel.get() - 1));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onHeal(LivingHealEvent event) {
        float factor = DevouredVitalityEffect.healingFactor(event.getEntity(), (MobEffect)ModEffects.DEVOURED_VITALITY.get());
        if (factor >= 1.0f) {
            return;
        }
        if (factor <= 0.0f) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(event.getAmount() * factor);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        NEXT_APPLY.remove(event.getEntity().getUUID());
    }
}

