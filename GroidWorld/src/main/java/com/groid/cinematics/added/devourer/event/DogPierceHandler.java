package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogPierceHandler {
    private static final float PROTECTION_CAP = 20.0f;
    private static final float PROTECTION_SCALE = 25.0f;
    private static final int SOLVE_ITERATIONS = 24;
    private static final float MAX_SCALE = 25.0f;

    private DogPierceHandler() {
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        float actual;
        DamageSource source = event.getSource();
        if (!(source.is(ModDamageTypes.LASER) || source.is(ModDamageTypes.DEVOUR) || source.is(ModDamageTypes.FIREBALL))) {
            return;
        }
        DogConfig.Common config = DogConfig.COMMON;
        float armorPierce = ((Double)config.armorPierce.get()).floatValue();
        float enchantPierce = ((Double)config.enchantmentPierce.get()).floatValue();
        float toughnessPierce = ((Double)config.armorToughnessPierce.get()).floatValue();
        if (toughnessPierce < 0.0f) {
            toughnessPierce = armorPierce * 0.5f;
        }
        if (armorPierce <= 0.0f && enchantPierce <= 0.0f) {
            return;
        }
        LivingEntity victim = event.getEntity();
        float amount = event.getAmount();
        if (amount <= 0.0f) {
            return;
        }
        float armor = victim.getArmorValue();
        float toughness = (float)victim.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float pierced = Math.max(0.0f, armor - armorPierce);
        float piercedToughness = Math.max(0.0f, toughness - toughnessPierce);
        int protection = EnchantmentHelper.getDamageProtection((Iterable)victim.getArmorSlots(), (DamageSource)source);
        float protectionFactor = DogPierceHandler.protectionFactor(protection);
        float wantedProtection = DogPierceHandler.protectionFactor(Math.max(0.0f, (float)protection - enchantPierce));
        if (protectionFactor <= 0.0f) {
            return;
        }
        float target = CombatRules.getDamageAfterAbsorb((float)amount, (float)pierced, (float)piercedToughness) * (wantedProtection / protectionFactor);
        if (target <= (actual = CombatRules.getDamageAfterAbsorb((float)amount, (float)armor, (float)toughness))) {
            return;
        }
        event.setAmount(DogPierceHandler.solveForInput(target, amount, armor, toughness));
    }

    private static float protectionFactor(float points) {
        return 1.0f - Mth.clamp((float)points, (float)0.0f, (float)20.0f) / 25.0f;
    }

    private static float solveForInput(float target, float amount, float armor, float toughness) {
        float low = amount;
        float high = amount * 25.0f;
        for (int i = 0; i < 24; ++i) {
            float mid = (low + high) * 0.5f;
            if (CombatRules.getDamageAfterAbsorb((float)mid, (float)armor, (float)toughness) < target) {
                low = mid;
                continue;
            }
            high = mid;
        }
        return high;
    }
}

