package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.entity.JyuratodusEntity;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class JyuratodusHurtProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         int var10000;
         label63: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL0 = (JyuratodusEntity)entity;
               if (_datEntL0.getEntityData().get(JyuratodusEntity.DATA_isMuddy)) {
                  var10000 = 1;
                  break label63;
               }
            }

            var10000 = 0;
         }

         if (var10000 != 0) {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
               var10000 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_muddyHits);
            } else {
               var10000 = 0;
            }

            if (var10000 > 0) {
               if (entity instanceof JyuratodusEntity) {
                  JyuratodusEntity _datEntSetI = (JyuratodusEntity)entity;
                  SynchedEntityData var19 = _datEntSetI.getEntityData();
                  EntityDataAccessor var10001 = JyuratodusEntity.DATA_muddyHits;
                  int var10002;
                  if (entity instanceof JyuratodusEntity) {
                     JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
                     var10002 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_muddyHits);
                  } else {
                     var10002 = 0;
                  }

                  var19.set(var10001, var10002 - 1);
               }
            } else {
               if (entity instanceof JyuratodusEntity) {
                  JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
                  var10000 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_muddyHits);
               } else {
                  var10000 = 0;
               }

               if (var10000 <= 0) {
                  if (entity instanceof JyuratodusEntity) {
                     JyuratodusEntity _datEntSetL = (JyuratodusEntity)entity;
                     _datEntSetL.getEntityData().set(JyuratodusEntity.DATA_isMuddy, false);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles((SimpleParticleType)UmParticles.MUD_PARTICLE.get(), x, y + 1.0D, z, 325, 1.25D, 0.25D, 1.25D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 1.0D, z, 325, 0.25D, 0.25D, 0.25D, 0.08D);
                  }

                  if (world instanceof Level) {
                     Level _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.special")), SoundSource.HOSTILE, 0.75F, 1.0F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.special")), SoundSource.HOSTILE, 0.75F, 1.0F, false);
                     }
                  }

                  if (entity instanceof JyuratodusEntity) {
                     JyuratodusEntity animatable = (JyuratodusEntity)entity;
                     animatable.setTexture("jyuratodus");
                  }
               }
            }
         }

      }
   }
}
