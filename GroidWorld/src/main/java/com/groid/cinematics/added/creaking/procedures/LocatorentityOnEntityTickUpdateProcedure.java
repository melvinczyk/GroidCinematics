package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.entity.LocatorentityEntity;
import com.groid.cinematics.added.creaking.CkBlocks;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class LocatorentityOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double X_pos = 0.0D;
         double Y_pos = 0.0D;
         double Z_pos = 0.0D;
         Vec3 _center0 = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(3.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
            if (entityiterator == (Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 7.0D, 7.0D, 7.0D), (e) -> true).stream().sorted(((new Object() {
               Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                  return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
               }
            })).compareDistOf(x, y, z)).findFirst().orElse(null) && !((TheCreakingForestModVariables.PlayerVariables)entityiterator.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).orElse(new TheCreakingForestModVariables.PlayerVariables())).Camera && (((new Object() {
               public boolean checkGamemode(Entity _ent) {
                  if (_ent instanceof ServerPlayer _serverPlayer) {
                     return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
                  } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                     return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SURVIVAL;
                  } else {
                     return false;
                  }
               }
            })).checkGamemode(entityiterator) || ((new Object() {
               public boolean checkGamemode(Entity _ent) {
                  if (_ent instanceof ServerPlayer _serverPlayer) {
                     return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.ADVENTURE;
                  } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                     return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.ADVENTURE;
                  } else {
                     return false;
                  }
               }
            })).checkGamemode(entityiterator))) {
               boolean var10000;
               label173: {
                  entity.lookAt(Anchor.EYES, new Vec3(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()));
                  if (entity instanceof LocatorentityEntity) {
                     LocatorentityEntity _datEntL8 = (LocatorentityEntity)entity;
                     if (_datEntL8.getEntityData().get(LocatorentityEntity.DATA_Not_Look)) {
                        var10000 = true;
                        break label173;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000 && entityiterator.getYRot() > entity.getYRot() - 80.0F && entityiterator.getYRot() < entity.getYRot() + 80.0F && entity instanceof LocatorentityEntity) {
                  LocatorentityEntity _datEntSetL = (LocatorentityEntity)entity;
                  _datEntSetL.getEntityData().set(LocatorentityEntity.DATA_Not_Look, true);
               }
            }
         }

         int var53;
         label164: {
            if (entity instanceof LocatorentityEntity) {
               LocatorentityEntity _datEntL15 = (LocatorentityEntity)entity;
               if (_datEntL15.getEntityData().get(LocatorentityEntity.DATA_Not_Look)) {
                  var53 = 1;
                  break label164;
               }
            }

            var53 = 0;
         }

         if (var53 != 0) {
            if (entity instanceof LocatorentityEntity) {
               LocatorentityEntity _datEntSetI = (LocatorentityEntity)entity;
               SynchedEntityData var54 = _datEntSetI.getEntityData();
               EntityDataAccessor var10001 = LocatorentityEntity.DATA_Timne;
               int var10002;
               if (entity instanceof LocatorentityEntity) {
                  LocatorentityEntity _datEntI = (LocatorentityEntity)entity;
                  var10002 = _datEntI.getEntityData().get(LocatorentityEntity.DATA_Timne);
               } else {
                  var10002 = 0;
               }

               var54.set(var10001, var10002 + 1);
            }

            if (entity instanceof LocatorentityEntity) {
               LocatorentityEntity _datEntI = (LocatorentityEntity)entity;
               var53 = _datEntI.getEntityData().get(LocatorentityEntity.DATA_Timne);
            } else {
               var53 = 0;
            }

            if (var53 == 1) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/photon fx photon:svetlo_locator block ~ ~ ~");
               }

               Vec3 _center1 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(3.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                  if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:ck_creakings"))) && !((TheCreakingForestModVariables.PlayerVariables)entityiterator.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).orElse(new TheCreakingForestModVariables.PlayerVariables())).Camera && (((new Object() {
                     public boolean checkGamemode(Entity _ent) {
                        if (_ent instanceof ServerPlayer _serverPlayer) {
                           return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
                        } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                           return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SURVIVAL;
                        } else {
                           return false;
                        }
                     }
                  })).checkGamemode(entityiterator) || ((new Object() {
                     public boolean checkGamemode(Entity _ent) {
                        if (_ent instanceof ServerPlayer _serverPlayer) {
                           return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.ADVENTURE;
                        } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                           return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.ADVENTURE;
                        } else {
                           return false;
                        }
                     }
                  })).checkGamemode(entityiterator)) && entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 320, 1, false, false));
                     }
                  }
               }

               if (Math.random() < 0.5D) {
                  if (world instanceof Level) {
                     Level _pm1 = (Level)world;
                     if (!_pm1.isClientSide()) {
                        _pm1.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_light_locator_locate1")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                     } else {
                        _pm1.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_light_locator_locate1")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                     }
                  }
               } else if (world instanceof Level) {
                  Level _pm2 = (Level)world;
                  if (!_pm2.isClientSide()) {
                     _pm2.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_light_locator_locate2")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                  } else {
                     _pm2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_light_locator_locate2")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                  }
               }

               int _value = 1;
               BlockPos _pos = BlockPos.containing(x, y - 1.0D, z);
               BlockState _bs = world.getBlockState(_pos);
               Property var51 = _bs.getBlock().getStateDefinition().getProperty("blockstate");
               if (var51 instanceof IntegerProperty) {
                  IntegerProperty _integerProp = (IntegerProperty)var51;
                  if (_integerProp.getPossibleValues().contains(_value)) {
                     world.setBlock(_pos, (BlockState)_bs.setValue(_integerProp, _value), 3);
                  }
               }

               if (Math.random() < 0.8D && !TheCreakingForestModVariables.MapVariables.get(world).Creaking_Spawned && !TheCreakingForestModVariables.MapVariables.get(world).Boss_Fight) {
                  ResourceKey var56;
                  if (world instanceof Level) {
                     Level _lvl = (Level)world;
                     var56 = _lvl.dimension();
                  } else if (world instanceof WorldGenLevel) {
                     WorldGenLevel _wgl = (WorldGenLevel)world;
                     var56 = _wgl.getLevel().dimension();
                  } else {
                     var56 = Level.OVERWORLD;
                  }

                  if (var56 == ResourceKey.create(Registries.DIMENSION, new ResourceLocation("groidcinematics:ck_pale_deeps"))) {
                     X_pos = x + (double)Mth.nextInt(RandomSource.create(), -20, 20);
                     Y_pos = y + (double)Mth.nextInt(RandomSource.create(), -8, 8);
                     Z_pos = z + (double)Mth.nextInt(RandomSource.create(), -20, 20);
                     if (world.isEmptyBlock(BlockPos.containing(X_pos, Y_pos, Z_pos)) && world.isEmptyBlock(BlockPos.containing(X_pos, Y_pos + 1.0D, Z_pos)) && world.isEmptyBlock(BlockPos.containing(X_pos, Y_pos + 2.0D, Z_pos)) && world.getBlockState(BlockPos.containing(X_pos, Y_pos - 1.0D, Z_pos)).canOcclude() && world.getBlockState(BlockPos.containing(X_pos, Y_pos - 1.0D, Z_pos)).getBlock() != CkBlocks.PALE_LEAVES.get()) {
                        if (world instanceof Level) {
                           Level _pm3 = (Level)world;
                           if (!_pm3.isClientSide()) {
                              _pm3.playSound((Player)null, BlockPos.containing(X_pos, Y_pos, Z_pos), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_spawn")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                           } else {
                              _pm3.playLocalSound(X_pos, Y_pos, Z_pos, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_spawn")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof ServerLevel) {
                           ServerLevel _level = (ServerLevel)world;
                           Entity entityToSpawn = ((EntityType)CkEntities.THE_CRUNCHER.get()).spawn(_level, BlockPos.containing(X_pos, Y_pos, Z_pos), MobSpawnType.MOB_SUMMONED);
                           if (entityToSpawn != null) {
                              entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
                           }
                        }
                     }
                  }
               }
            }

            if (entity instanceof LocatorentityEntity) {
               LocatorentityEntity _datEntI = (LocatorentityEntity)entity;
               var53 = _datEntI.getEntityData().get(LocatorentityEntity.DATA_Timne);
            } else {
               var53 = 0;
            }

            if (var53 == 140) {
               if (entity instanceof LocatorentityEntity) {
                  LocatorentityEntity _datEntSetL = (LocatorentityEntity)entity;
                  _datEntSetL.getEntityData().set(LocatorentityEntity.DATA_Not_Look, false);
               }

               if (entity instanceof LocatorentityEntity) {
                  LocatorentityEntity _datEntSetI = (LocatorentityEntity)entity;
                  _datEntSetI.getEntityData().set(LocatorentityEntity.DATA_Timne, 0);
               }

               int _value = 0;
               BlockPos _pos = BlockPos.containing(x, y - 1.0D, z);
               BlockState _bs = world.getBlockState(_pos);
               Property var52 = _bs.getBlock().getStateDefinition().getProperty("blockstate");
               if (var52 instanceof IntegerProperty) {
                  IntegerProperty _integerProp = (IntegerProperty)var52;
                  if (_integerProp.getPossibleValues().contains(_value)) {
                     world.setBlock(_pos, (BlockState)_bs.setValue(_integerProp, _value), 3);
                  }
               }
            }
         }

      }
   }
}
