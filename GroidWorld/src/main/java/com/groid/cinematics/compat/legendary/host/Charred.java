package com.groid.cinematics.compat.legendary.host;

import com.groid.cinematics.helvar.Bearers;
import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.helvar.army.Units;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * What Helvar did to the Builder knights he burned. Their blows are <b>soul-sucking</b>: whatever they strike is hurt by something no
 * armour turns, a stream of souls runs from the victim into the knight, and it heals on what it takes (the mod's own attacks stay, this is
 * what they do). And they have an attack of their own, the <b>draw</b> ({@link SoulDraw}). They never sleep, and are his, so nothing
 * of his is their enemy.
 */
public final class Charred {
    private Charred() {}

    /** The Beheaded Knight's uppercut (its attack state 2), started now; it lands {@link #UPPERCUT_HIT} ticks on. False if {@code m} is no knight of the mod's. */
    public static boolean uppercut(Mob m) {
        if (!(m instanceof net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedMonster a)) return false;
        a.setAttackState(2);
        return true;
    }

    public static final int UPPERCUT_HIT = 18;

    static AttributeSupplier.Builder buff(AttributeSupplier.Builder b) {
        return b.add(Attributes.ARMOR, 12).add(Attributes.FOLLOW_RANGE, 48);
    }

    static boolean allied(Entity other) {
        return other.getPersistentData().contains(Units.HOST) || other instanceof HostEntities.Acts || other.getPersistentData().getBoolean(Bearers.KEPT);
    }

    static void brand(Entity target) {
        if (target instanceof LivingEntity le) le.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
    }

    static void ambient(Mob m) {
        if (m.getRandom().nextInt(4) == 0)
            m.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, m.getRandomX(0.7), m.getY() + m.getRandom().nextDouble() * m.getBbHeight(), m.getRandomZ(0.7), 0, 0.02, 0);
    }
}
