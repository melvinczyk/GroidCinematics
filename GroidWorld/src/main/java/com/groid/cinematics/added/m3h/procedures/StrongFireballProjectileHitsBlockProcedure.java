package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;

public class StrongFireballProjectileHitsBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity immediatesourceentity) {
      if (immediatesourceentity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               Entity owner = immediatesourceentity instanceof net.minecraft.world.entity.projectile.Projectile pr ? pr.getOwner() : null;
               boolean was = owner != null && owner.isInvulnerable();
               if (owner != null) owner.setInvulnerable(true);   // GROID 0.262: its own blast does not hurt the beast that threw it
               _level.explode((Entity)null, x, y, z, 5.0F, ExplosionInteraction.NONE);
               if (owner != null) owner.setInvulnerable(was);
            }
         }

         for(int index0 = 0; index0 < 6; ++index0) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 5, 1.3D, 1.3D, 1.3D, 0.8D);
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 5, 1.3D, 1.3D, 1.3D, 0.8D);
            }
         }

         if (!immediatesourceentity.level().isClientSide()) {
            immediatesourceentity.discard();
         }

      }
   }
}
