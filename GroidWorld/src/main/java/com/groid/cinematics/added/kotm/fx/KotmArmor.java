package com.groid.cinematics.added.kotm.fx;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * GROID: every blow of a KOTM beast (its own, its projectiles', its attack kit's, the originals' moves, King Gumborah's) goes 75% through armour: the
 * victim takes 75% of it as if unarmoured and 25% reduced by its armour as usual. Forge raises LivingHurtEvent before armour is applied, so the amount is
 * set here to the one armour will bring down to that sum (armour's curve rises with the blow: found by halving). Protection enchantments still count after.
 */
public final class KotmArmor {
    public static final float THROUGH = 0.75F;

    private KotmArmor() {}

    public static void onHurt(LivingHurtEvent e) {
        DamageSource s = e.getSource();
        if (s.is(DamageTypeTags.BYPASSES_ARMOR)) return;
        if (!fromBeast(s.getEntity()) && !fromBeast(s.getDirectEntity())) return;
        LivingEntity v = e.getEntity();
        float armor = v.getArmorValue();
        if (armor <= 0) return;
        float tough = (float) v.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float a = e.getAmount();
        float want = a * THROUGH + CombatRules.getDamageAfterAbsorb(a * (1 - THROUGH), armor, tough);
        float lo = want, hi = want * 6;
        for (int i = 0; i < 24; i++) {
            float mid = (lo + hi) * 0.5F;
            if (CombatRules.getDamageAfterAbsorb(mid, armor, tough) < want) lo = mid;
            else hi = mid;
        }
        e.setAmount(hi);
    }

    private static boolean fromBeast(Entity e) {
        if (e == null) return false;
        String n = e.getClass().getName();
        return n.startsWith("com.groid.cinematics.added.kotm.") || BOSSES.contains(e.getType());
    }

    /** The Antarchy bosses with our combat brain (docs/ANTARCHY_BEASTS.md): their blows go through armour as the KOTM beasts' do. */
    private static final java.util.Set<net.minecraft.world.entity.EntityType<?>> BOSSES = new java.util.HashSet<>();

    public static void pierces(net.minecraft.world.entity.EntityType<?> type) {
        BOSSES.add(type);
    }
}
