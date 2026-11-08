package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class StunOnEffectActiveTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25D, 0.05D, 0.25D));
         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20, 1, true, false));
            }
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20, 1, true, false));
            }
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20, 1, true, false));
            }
         }

         if (entity.getPersistentData().getDouble("stunCOUNTER") == 0.0D) {
            entity.getPersistentData().putDouble("stunCOUNTER", 30.0D);
         } else {
            entity.getPersistentData().putDouble("stunCOUNTER", entity.getPersistentData().getDouble("stunCOUNTER") - 1.0D);
         }

         if (entity.getPersistentData().getDouble("stunCOUNTER") == 0.0D) {
            for(int index0 = 0; index0 < 2; ++index0) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles((SimpleParticleType)M3hParticles.STUN_PARTICLE.get(), x, y, z, 6, 1.0D, 1.0D, 1.0D, 0.2D);
               }
            }
         }

      }
   }
}
