package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.DeepSeaSomnacanthEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber
public class DSSomnaAttacksProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event != null && event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource().getEntity());
      }

   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      execute((Event)null, world, x, y, z, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      if (sourceentity != null) {
         if (!world.isClientSide() && sourceentity instanceof DeepSeaSomnacanthEntity) {
            boolean var10000;
            label82: {
               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntL2 = (DeepSeaSomnacanthEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaattacks)) {
                     var10000 = true;
                     break label82;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.3D) {
                  sourceentity.getPersistentData().putDouble("DSSomnaLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("somnaattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(100), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(45, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt7 = (LivingEntity)sourceentity;
                           if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.bubble_column.whirlpool_inside")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.bubble_column.whirlpool_inside")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(3.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_somna_damage"))));
                              int var10003;
                              if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                                 DeepSeaSomnacanthEntity _datEntI = (DeepSeaSomnacanthEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)(20 + var10003));
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("somnaattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(45, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt20 = (LivingEntity)sourceentity;
                           if (_livEnt20.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F, false);
                           }
                        }

                        Vec3 _center1 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(4.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_somna_damage"))));
                              int var10003;
                              if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                                 DeepSeaSomnacanthEntity _datEntI = (DeepSeaSomnacanthEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)(25 + var10003));
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 100, 1, false, false));
                                 }
                              }

                              M3hCombat.knock(entityiterator, sourceentity, 2.0, 1.0);
                           }
                        }

                        if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(7, () -> {
                           if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("somnaattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(100), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt40 = (LivingEntity)sourceentity;
                           if (_livEnt40.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.bubble_column.whirlpool_inside")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.bubble_column.whirlpool_inside")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("somnaattack4");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(140), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(100, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt46 = (LivingEntity)sourceentity;
                           if (_livEnt46.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 0.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 0.5F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.5F, false);
                           }
                        }

                        Vec3 _center2 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(3.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_somna_damage")))), 999.0F);
                           }
                        }
                     }

                  });
               }

               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
                  _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaattacks, false);
               }

               /* GROID: DSSWATimer is no longer put back here */
            }

            sourceentity.getPersistentData().putDouble("DSSomnaLeapTimer", 45.0D /* GROID: was 100.0 */);
         }

      }
   }
}
