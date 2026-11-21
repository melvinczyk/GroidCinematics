package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReference;
import com.groid.cinematics.added.creaking.entity.AmberentityEntity;
import com.groid.cinematics.added.creaking.entity.EmberFlyEntity;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

public class EmberFlyOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double slot;
         boolean var10000;
         label257: {
            boolean playing = false;
            double X_block = 0.0D;
            double Y_block = 0.0D;
            double Z_block = 0.0D;
            slot = 0.0D;
            double idle_play = 0.0D;
            double random_item_sound = 0.0D;
            if (entity instanceof EmberFlyEntity) {
               EmberFlyEntity _datEntL0 = (EmberFlyEntity)entity;
               if (_datEntL0.getEntityData().get(EmberFlyEntity.DATA_Item_Holding)) {
                  var10000 = true;
                  break label257;
               }
            }

            var10000 = false;
         }

         if (!var10000 && ((new Object() {
            public ItemStack getItemStack(int sltid, Entity entity) {
               AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
               entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(sltid).copy()));
               return (ItemStack)_retval.get();
            }
         })).getItemStack(0, entity).getItem() == Blocks.AIR.asItem()) {
            label261: {
               if (entity instanceof Mob) {
                  Mob _mob = (Mob)entity;
                  if (_mob.isAggressive()) {
                     break label261;
                  }
               }

               label245: {
                  if (entity instanceof EmberFlyEntity) {
                     EmberFlyEntity _datEntL4 = (EmberFlyEntity)entity;
                     if (_datEntL4.getEntityData().get(EmberFlyEntity.DATA_Spawned)) {
                        var10000 = true;
                        break label245;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000 && Math.random() < 0.1D) {
                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(20.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator == (Entity)world.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(new Vec3(x, y, z), 40.0D, 40.0D, 40.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null) && entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().moveTo(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), 1.0D);
                     }
                  }

                  Vec3 _center1 = new Vec3(x, y, z);

                  for(final Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(1.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                     if (entityiterator == (Entity)world.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                        if (entity instanceof EmberFlyEntity) {
                           EmberFlyEntity _datEntSetL = (EmberFlyEntity)entity;
                           _datEntSetL.getEntityData().set(EmberFlyEntity.DATA_Item_Holding, true);
                        }

                        int _slotid = 0;
                        ItemStack var69;
                        if (entityiterator instanceof ItemEntity) {
                           ItemEntity _itemEnt = (ItemEntity)entityiterator;
                           var69 = _itemEnt.getItem();
                        } else {
                           var69 = ItemStack.EMPTY;
                        }

                        ItemStack _setstack = var69.copy();
                        _setstack.setCount((int)((new Object() {
                           public double getValue() {
                              CompoundTag dataIndex = new CompoundTag();
                              entityiterator.saveWithoutId(dataIndex);
                              return dataIndex.getCompound("Item").getDouble("Count");
                           }
                        })).getValue());
                        entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> {
                           if (capability instanceof IItemHandlerModifiable _modHandlerEntSetSlot) {
                              _modHandlerEntSetSlot.setStackInSlot(0, _setstack);
                           }

                        });
                        if (entity instanceof EmberFlyEntity) {
                           EmberFlyEntity _datEntSetI = (EmberFlyEntity)entity;
                           _datEntSetI.getEntityData().set(EmberFlyEntity.DATA_Item_inventory_number, (int)((new Object() {
                              public double getValue() {
                                 CompoundTag dataIndex = new CompoundTag();
                                 entityiterator.saveWithoutId(dataIndex);
                                 return dataIndex.getCompound("Item").getDouble("Count");
                              }
                           })).getValue());
                        }

                        if (world instanceof ServerLevel) {
                           ServerLevel _level = (ServerLevel)world;
                           _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/execute as @e[type= minecraft:item , distance= ..1, sort= nearest, limit=1] run kill @s");
                        }

                        if (world instanceof Level) {
                           Level _pm1 = (Level)world;
                           if (!_pm1.isClientSide()) {
                              _pm1.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.item.pickup")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                           } else {
                              _pm1.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.item.pickup")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof ServerLevel) {
                           ServerLevel _level = (ServerLevel)world;
                           _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(entity.getX(), entity.getY(), entity.getZ()), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/summon minecraft:item_display ~ ~ ~ {item:{\"id\":\"" + ForgeRegistries.ITEMS.getKey(((new Object() {
                              public ItemStack getItemStack(int sltid, Entity entity) {
                                 AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                 entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(sltid).copy()));
                                 return (ItemStack)_retval.get();
                              }
                           })).getItemStack(0, entity).getItem()).toString() + "\",Count:1b},Tags:[\"caried_item\"],transformation:{scale:[0.4f,0.4f,0.4f]},interpolation_duration:10}");
                        }

                        if (world instanceof ServerLevel) {
                           ServerLevel _level = (ServerLevel)world;
                           _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(entity.getX(), entity.getY() + 0.5D, entity.getZ()), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/execute as @e[type= minecraft:item_display, tag=caried_item,distance= ..2 ] run data merge entity @s {transformation:{scale:[0.3f,0.3f,0.3f]},interpolation_duration:10}");
                        }

                        if (!world.getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).isEmpty()) {
                           ((Entity)world.getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).stream().sorted(((new Object() {
                              Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                 return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                              }
                           })).compareDistOf(x, y, z)).findFirst().orElse(null)).getPersistentData().putBoolean("Caried", true);
                        }
                     }
                  }
               }
            }
         }

         label227: {
            if (entity instanceof EmberFlyEntity) {
               EmberFlyEntity _datEntL36 = (EmberFlyEntity)entity;
               if (_datEntL36.getEntityData().get(EmberFlyEntity.DATA_Item_Holding)) {
                  var10000 = true;
                  break label227;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            Vec3 _center2 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(20.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
               if (entityiterator == (Entity)world.getEntitiesOfClass(AmberentityEntity.class, AABB.ofSize(new Vec3(x, y, z), 40.0D, 40.0D, 40.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                  if (entity instanceof Mob) {
                     Mob _entity = (Mob)entity;
                     _entity.getNavigation().moveTo(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), 1.0D);
                  }

                  if (entity.getX() > entityiterator.getX() + -2.0D && entity.getX() < entityiterator.getX() + 2.0D && entity.getY() > entityiterator.getY() + -2.0D && entity.getY() < entityiterator.getY() + 2.0D && entity.getZ() > entityiterator.getZ() + -2.0D && entity.getZ() < entityiterator.getZ() + 2.0D) {
                     if (((new Object() {
                        public ItemStack getItemStack(LevelAccessor world, BlockPos pos, int slotid) {
                           AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                           BlockEntity _ent = world.getBlockEntity(pos);
                           if (_ent != null) {
                              _ent.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(slotid).copy()));
                           }

                           return (ItemStack)_retval.get();
                        }
                     })).getItemStack(world, BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()), 17).getItem() == ItemStack.EMPTY.getItem()) {
                        for(int index0 = 0; index0 < (int)(slot + 1.0D); ++index0) {
                           if (((new Object() {
                              public ItemStack getItemStack(LevelAccessor world, BlockPos pos, int slotid) {
                                 AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                 BlockEntity _ent = world.getBlockEntity(pos);
                                 if (_ent != null) {
                                    _ent.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(slotid).copy()));
                                 }

                                 return (ItemStack)_retval.get();
                              }
                           })).getItemStack(world, BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()), (int)slot).getItem() == ItemStack.EMPTY.getItem() || ((new Object() {
                              public ItemStack getItemStack(LevelAccessor world, BlockPos pos, int slotid) {
                                 AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                 BlockEntity _ent = world.getBlockEntity(pos);
                                 if (_ent != null) {
                                    _ent.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(slotid).copy()));
                                 }

                                 return (ItemStack)_retval.get();
                              }
                           })).getItemStack(world, BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()), (int)slot).getItem() == ((new Object() {
                              public ItemStack getItemStack(int sltid, Entity entity) {
                                 AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                 entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(sltid).copy()));
                                 return (ItemStack)_retval.get();
                              }
                           })).getItemStack(0, entity).getItem() && ((new Object() {
                              public ItemStack getItemStack(int sltid, Entity entity) {
                                 AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                 entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(sltid).copy()));
                                 return (ItemStack)_retval.get();
                              }
                           })).getItemStack(0, entity).isStackable()) {
                              BlockEntity _ent = world.getBlockEntity(BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()));
                              if (_ent != null) {
                                 int _slotid = (int)slot;
                                 ItemStack _setstack = ((new Object() {
                                    public ItemStack getItemStack(int sltid, Entity entity) {
                                       AtomicReference<ItemStack> _retval = new AtomicReference(ItemStack.EMPTY);
                                       entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> _retval.set(capability.getStackInSlot(sltid).copy()));
                                       return (ItemStack)_retval.get();
                                    }
                                 })).getItemStack(0, entity).copy();
                                 int var72;
                                 if (entity instanceof EmberFlyEntity) {
                                    EmberFlyEntity _datEntI = (EmberFlyEntity)entity;
                                    var72 = _datEntI.getEntityData().get(EmberFlyEntity.DATA_Item_inventory_number);
                                 } else {
                                    var72 = 0;
                                 }

                                 _setstack.setCount(var72);
                                 _ent.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> {
                                    if (capability instanceof IItemHandlerModifiable) {
                                       ((IItemHandlerModifiable)capability).setStackInSlot(_slotid, _setstack);
                                    }

                                 });
                              }

                              slot = 0.0D;
                           } else {
                              ++slot;
                           }
                        }
                     }

                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(entity.getX(), entity.getY() + 0.5D, entity.getZ()), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/execute as @e[type= minecraft:item_display, distance= ..2, tag=caried_item ] run kill @s");
                     }

                     int _slotid = 0;
                     ItemStack _setstack = (new ItemStack(Blocks.AIR)).copy();
                     _setstack.setCount(1);
                     entity.getCapability(ForgeCapabilities.ITEM_HANDLER, (Direction)null).ifPresent((capability) -> {
                        if (capability instanceof IItemHandlerModifiable _modHandlerEntSetSlot) {
                           _modHandlerEntSetSlot.setStackInSlot(0, _setstack);
                        }

                     });
                     if (entity instanceof EmberFlyEntity) {
                        EmberFlyEntity _datEntSetL = (EmberFlyEntity)entity;
                        _datEntSetL.getEntityData().set(EmberFlyEntity.DATA_Item_Holding, false);
                     }

                     double var31 = (double)Mth.nextInt(RandomSource.create(), 1, 4);
                     if (var31 == 1.0D && world instanceof Level) {
                        Level _pm2 = (Level)world;
                        if (!_pm2.isClientSide()) {
                           _pm2.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item1")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                        } else {
                           _pm2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item1")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                        }
                     }

                     if (var31 == 2.0D && world instanceof Level) {
                        Level _pm3 = (Level)world;
                        if (!_pm3.isClientSide()) {
                           _pm3.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item2")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                        } else {
                           _pm3.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item2")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                        }
                     }

                     if (var31 == 3.0D && world instanceof Level) {
                        Level _pm4 = (Level)world;
                        if (!_pm4.isClientSide()) {
                           _pm4.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item3")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                        } else {
                           _pm4.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item3")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                        }
                     }

                     if (var31 == 4.0D && world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item4")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_amber_fly_item4")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                        }
                     }
                  }
               }
            }

            Vec3 _center3 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(1.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
               if (entityiterator == (Entity)world.getEntitiesOfClass(Display.ItemDisplay.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y, z)).findFirst().orElse(null) && entityiterator.getPersistentData().getBoolean("Caried")) {
                  entityiterator.teleportTo(x, y + 0.2D, z);
                  if (entityiterator instanceof ServerPlayer) {
                     ServerPlayer _serverPlayer = (ServerPlayer)entityiterator;
                     _serverPlayer.connection.teleport(x, y + 0.2D, z, entityiterator.getYRot(), entityiterator.getXRot());
                  }

                  entityiterator.setYRot(entity.getYRot());
                  entityiterator.setXRot(0.0F);
                  entityiterator.setYBodyRot(entityiterator.getYRot());
                  entityiterator.setYHeadRot(entityiterator.getYRot());
                  entityiterator.yRotO = entityiterator.getYRot();
                  entityiterator.xRotO = entityiterator.getXRot();
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     _entity.yBodyRotO = _entity.getYRot();
                     _entity.yHeadRotO = _entity.getYRot();
                  }
               }
            }
         }

      }
   }
}
