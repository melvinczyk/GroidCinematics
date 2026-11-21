package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.beast.BeastBreath;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastScale;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/** GROID: Anjanath's fire breath leaves its mouth (the head zone) as a cone along its facing, 12 blocks long; see {@link BeastBreath}. */
public class AnjanathFireBreathHitboxProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity == null || !(world instanceof ServerLevel level)) return;
      BeastBreath.tick(level, entity, ParticleTypes.FLAME, 12.0D * BeastScale.K, 2.4D * BeastScale.K, BeastDamage.Move.BREATH, 5,
            v -> v.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.FIREBLIGHT.get(), 875, 0)));
   }
}
