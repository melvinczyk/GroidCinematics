package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.network.ClientboundBossQuotePacket;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.taunt.TauntLibrary;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogDeathTaunts {
    private DogDeathTaunts() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (!(livingEntity instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer)livingEntity;
        if (!DogDeathTaunts.killedByDevourer(event.getSource())) {
            return;
        }
        String key = TauntLibrary.pick(TauntLibrary.Category.DEATH, player.getRandom());
        DogNetwork.sendToPlayer(player, new ClientboundBossQuotePacket((byte)3, key));
    }

    private static boolean killedByDevourer(DamageSource source) {
        return source.is(ModDamageTypes.DEVOUR) || source.is(ModDamageTypes.LASER) || source.is(ModDamageTypes.FIREBALL);
    }
}

