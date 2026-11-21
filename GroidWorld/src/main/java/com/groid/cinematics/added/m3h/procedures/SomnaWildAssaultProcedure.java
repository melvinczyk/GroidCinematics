package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.DeepSeaSomnacanthEntity;
import com.groid.cinematics.added.m3h.M3hEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class SomnaWildAssaultProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         boolean var10000;
         label41: {
            if (sourceentity instanceof DeepSeaSomnacanthEntity) {
               DeepSeaSomnacanthEntity _datEntL0 = (DeepSeaSomnacanthEntity)sourceentity;
               if (_datEntL0.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaWA)) {
                  var10000 = true;
                  break label41;
               }
            }

            var10000 = false;
         }

         if (var10000 && sourceentity instanceof DeepSeaSomnacanthEntity) {
            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(130), 10, false, false));
               }
            }

            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, M3hCombat.beat(130), 10, false, false));
               }
            }

            if (sourceentity instanceof DeepSeaSomnacanthEntity) {
               ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("somnawildassault");
            }

            M3hBoot.queueServerWork(20, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                  }
               }

               M3hBoot.queueServerWork(5, () -> {
                  M3hCombat.pounce(sourceentity, entity, 85);
                  if (sourceentity instanceof ServerPlayer _serverPlayer) {
                     _serverPlayer.connection.teleport(entity.getX(), entity.getY(), entity.getZ(), sourceentity.getYRot(), sourceentity.getXRot());
                  }

                  M3hBoot.queueServerWork(85, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.phantom.bite")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.phantom.bite")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.NEUTRAL, 5.0F, 1.3F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.NEUTRAL, 5.0F, 1.3F, false);
                        }
                     }

                     if (world instanceof ServerLevel _level) {
                        Entity entityToSpawn = ((EntityType)M3hEntities.SOMNA_WA_HITBOX.get()).spawn(_level, BlockPos.containing(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ()), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                           entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                        }
                     }

                     if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, true);
                     }

                     M3hBoot.queueServerWork(7, () -> {
                        if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, false);
                        }

                     });
                  });
               });
            });
            if (sourceentity instanceof DeepSeaSomnacanthEntity) {
               DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
               _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaWA, false);
            }

            sourceentity.getPersistentData().putDouble("DSSLeapTimer", 189.0D /* GROID: was 420.0 */);
         }

      }
   }
}
