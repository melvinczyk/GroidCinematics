package com.groid.cinematics.legendary.host;

import com.groid.cinematics.lore.helvar.Bearers;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.Units;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * What Helvar added to the Builder knights he burned: they never sleep (the kept do not), their blows <b>brand</b> you (withering), the
 * ghost-light in them burns his cold blue, and every so often they <b>scorch the ground</b> round them: a ring of soul fire that withers
 * whoever stands in it, so you cannot simply stand toe to toe.
 */
final class Charred {
    static final int SCORCH_EVERY = 20 * 12;

    private Charred() {}

    static AttributeSupplier.Builder buff(AttributeSupplier.Builder b) {
        return b.add(Attributes.ARMOR, 12).add(Attributes.FOLLOW_RANGE, 48);
    }

    static boolean allied(Entity other) {
        return other.getPersistentData().contains(Units.HOST) || other instanceof HostEntities.Acts || other.getPersistentData().getBoolean(Bearers.KEPT);
    }

    static void brand(Entity target) {
        if (target instanceof LivingEntity le) le.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
    }

    /** Server tick: scorch the ground every so often while it has a target. */
    static void tick(Mob m, long[] nextScorch) {
        if (!(m.level() instanceof ServerLevel level) || m.getTarget() == null || m.tickCount < nextScorch[0]) return;
        if (m.distanceTo(m.getTarget()) > 8) return;
        nextScorch[0] = m.tickCount + SCORCH_EVERY + m.getRandom().nextInt(80);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3, r = 3.2;
            double x = m.getX() + Math.cos(a) * r, z = m.getZ() + Math.sin(a) * r;
            com.groid.cinematics.geckolib.host.Telegraphs.fire(level, m, new net.minecraft.world.phys.Vec3(x,
                    level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z), 1.6, 100);
        }
        level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.5F);
        level.playSound(null, m.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1F, 0.5F);
    }

    static void ambient(Mob m) {
        if (m.getRandom().nextInt(3) == 0)
            m.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, m.getRandomX(0.7), m.getY() + m.getRandom().nextDouble() * m.getBbHeight(), m.getRandomZ(0.7), 0, 0.02, 0);
    }
}
