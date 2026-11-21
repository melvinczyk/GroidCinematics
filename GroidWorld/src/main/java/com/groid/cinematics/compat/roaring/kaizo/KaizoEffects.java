package com.groid.cinematics.compat.roaring.kaizo;

import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;

/** What a parried blow looks and sounds like. */
public final class KaizoEffects {
    private KaizoEffects() {}

    static void parry(ServerLevel level, RoaringKnightEntity k) {
        parry(level, k, SoundSource.HOSTILE);
    }

    public static void parry(ServerLevel level, net.minecraft.world.entity.LivingEntity k, SoundSource source) {
        level.playSound(null, k.blockPosition(), KaizoSfx.PARRY, source, 1.35F, 1.2F);
        double y = k.getY() + k.getBbHeight() * 0.58D;
        level.sendParticles((SimpleParticleType) RoaringModParticleTypes.EXPLOSION.get(), k.getX(), y, k.getZ(), 28, 0.75D, 0.85D, 0.75D, 0.12D);
        level.sendParticles(ParticleTypes.CRIT, k.getX(), y, k.getZ(), 22, 0.9D, 0.9D, 0.9D, 0.2D);
    }
}
