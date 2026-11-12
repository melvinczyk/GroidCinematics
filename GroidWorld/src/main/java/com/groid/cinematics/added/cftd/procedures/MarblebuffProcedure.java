package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import com.groid.cinematics.added.cftd.CfParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class MarblebuffProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("IA") == 20.0D) {
            if (entity instanceof InjuredmarbleguardEntity) {
               ((InjuredmarbleguardEntity)entity).setAnimation("marble_buff");
            }

            CfBoot.queueServerWork(31, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_hurt")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_hurt")), SoundSource.MASTER, 1.0F, 1.0F, false);
                  }
               }

               if (entity instanceof LivingEntity _entity) {
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 2));
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.ENERGYSWORD.get(), x, y, z, 150, 10.0D, 3.0D, 10.0D, 0.01D);
               }

               float var10000;
               if (entity instanceof LivingEntity _livEnt) {
                  var10000 = _livEnt.getHealth();
               } else {
                  var10000 = -1.0F;
               }

               if (var10000 <= 400.0F) {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt = (LivingEntity)entity;
                     var10000 = _livEnt.getHealth();
                  } else {
                     var10000 = -1.0F;
                  }

                  if (var10000 > 250.0F) {
                     if (entity instanceof InjuredmarbleguardEntity) {
                        InjuredmarbleguardEntity animatable = (InjuredmarbleguardEntity)entity;
                        animatable.setTexture("marble_guardian_injured");
                     }

                     return;
                  }
               }

               if (entity instanceof LivingEntity _livEnt) {
                  var10000 = _livEnt.getHealth();
               } else {
                  var10000 = -1.0F;
               }

               if (var10000 <= 250.0F && entity instanceof InjuredmarbleguardEntity animatable) {
                  animatable.setTexture("marble_guardian_injured_2");
               }

            });
         }

         if (entity.getPersistentData().getDouble("IA") == 60.0D) {
            MarbleStateProcedure.execute(entity);
         }

      }
   }
}
