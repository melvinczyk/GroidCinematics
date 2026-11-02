package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosity02Entity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class MechMonstrosity02SCProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         entity.noCulling = true;
         if (!entity.level().isClientSide) {
            MechmonstrosityMod.queueServerWork(1, () -> {
               if (entity.isAlive()) {
                  ServerLevel _levelx;
                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LAVA, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.EXPLOSION_EMITTER, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 2, 0.5, 0.5, 0.5, 0.2);
                  }

                  Level _level;
                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }

                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(22, () -> {
               if (entity.isAlive()) {
                  ServerLevel _levelx;
                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.EXPLOSION_EMITTER, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 2, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LAVA, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.2);
                  }

                  Level _level;
                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }

                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.02);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LAVA, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.02);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.02);
                  }

                  if (world instanceof ServerLevel) {
                     _levelx = (ServerLevel)world;
                     _levelx.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ(), 10, 0.5, 0.5, 0.5, 0.02);
                  }

                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }

                  if (world instanceof Level) {
                     _level = (Level)world;
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                     } else {
                        _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                     }
                  }

                  Vec3 _center = new Vec3(entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5, entity.getZ());
                  List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(9.0), (e) -> {
                     return true;
                  }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                     return _entcnd.distanceToSqr(_center);
                  })).collect(Collectors.toList());
                  Iterator var4 = _entfound.iterator();

                  while(true) {
                     Entity entityiterator;
                     do {
                        if (!var4.hasNext()) {
                           return;
                        }

                        entityiterator = (Entity)var4.next();
                     } while((entityiterator instanceof ServerPlayer || entityiterator instanceof Player) && ((new Object() {
                        public boolean checkGamemode(Entity _ent) {
                           if (_ent instanceof ServerPlayer _serverPlayer) {
                              return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                           } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                              return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                           } else {
                              return false;
                           }
                        }
                     }).checkGamemode(entityiterator) || (new Object() {
                        public boolean checkGamemode(Entity _ent) {
                           if (_ent instanceof ServerPlayer _serverPlayer) {
                              return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                           } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                              return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                           } else {
                              return false;
                           }
                        }
                     }).checkGamemode(entityiterator)));

                     if (!(entityiterator instanceof MechMonstrosity02Entity) && entityiterator instanceof LivingEntity) {
                        entityiterator.hurt(entity.damageSources().mobAttack((LivingEntity)entity), 30.0F);
                        entityiterator.setDeltaMovement(new Vec3(entityiterator.getLookAngle().x * -0.8, entityiterator.getDeltaMovement().y() + 0.7, entityiterator.getLookAngle().z * -0.8));
                     }
                  }
               }
            });
            MechmonstrosityMod.queueServerWork(32, () -> {
               if (!entity.level().isClientSide()) {
                  entity.discard();
               }

            });
         }

      }
   }
}
