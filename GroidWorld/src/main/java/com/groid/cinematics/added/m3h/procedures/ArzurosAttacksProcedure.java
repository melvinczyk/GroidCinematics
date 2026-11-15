package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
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
public class ArzurosAttacksProcedure {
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
      if (com.groid.cinematics.added.m3h.ArzurosMoves.OWNS_FIGHT) return;   // GROID 0.259: Arzuros's own kit (BeastKits, tools/arzuros_anims.py) is its whole fight
      if (sourceentity != null) {
         if (!world.isClientSide() && sourceentity instanceof ArzurosEntity) {
            boolean var10000;
            label69: {
               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntL2 = (ArzurosEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(ArzurosEntity.DATA_arzurosattack)) {
                     var10000 = true;
                     break label69;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.5D) {
                  sourceentity.getPersistentData().putDouble("ArzurosLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(62), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(46, () -> {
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center0, 3.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                              int var10003;
                              if (sourceentity instanceof ArzurosEntity) {
                                 ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                              } else {
                                 var10003 = 0;
                              }

                              com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, null, var10003);   // GROID: was 10 flat
                              M3hCombat.knock(entityiterator, sourceentity, 1.0, 0.5);
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt22 = (LivingEntity)sourceentity;
                           if (_livEnt22.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center1 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center1, 2.5D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                              int var10003;
                              if (sourceentity instanceof ArzurosEntity) {
                                 ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                              } else {
                                 var10003 = 0;
                              }

                              com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, null, var10003);   // GROID: was 6 flat
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                 }
                              }
                           }
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                              }
                           }

                           Vec3 _center2 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center2, 2.5D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                              if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                 DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                 int var10003;
                                 if (sourceentity instanceof ArzurosEntity) {
                                    ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                    var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                 } else {
                                    var10003 = 0;
                                 }

                                 com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, null, var10003);   // GROID: was 8 flat
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)entityiterator;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                    }
                                 }
                              }
                           }

                           M3hBoot.queueServerWork(10, () -> {
                              if (world instanceof Level _level) {
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                 }
                              }

                              Vec3 _center3 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center3, 2.5D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof ArzurosEntity) {
                                       ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, null, var10003);   // GROID: was 12 flat
                                    if (entityiterator instanceof LivingEntity) {
                                       LivingEntity _entity = (LivingEntity)entityiterator;
                                       if (!_entity.level().isClientSide()) {
                                          _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                       }
                                    }

                                    M3hCombat.knock(entityiterator, sourceentity, 1.2, 0.5);
                                 }
                              }

                           });
                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 4.0F, 0.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 4.0F, 0.5F, false);
                        }
                     }

                     M3hBoot.queueServerWork(20, () -> {
                        if (sourceentity.isAlive()) {
                           if (sourceentity instanceof LivingEntity) {
                              LivingEntity _livEnt57 = (LivingEntity)sourceentity;
                              if (_livEnt57.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                 return;
                              }
                           }

                           if (world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, -1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, -1.0F, false);
                              }
                           }

                           if (world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                              }
                           }

                           Vec3 _center4 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center4, 2.5D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                              if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                 DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                 int var10003;
                                 if (sourceentity instanceof ArzurosEntity) {
                                    ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                    var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                 } else {
                                    var10003 = 0;
                                 }

                                 com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, null, var10003);   // GROID: was 15 flat
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)entityiterator;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.GUARD_CRUSH.get(), 140, 0, false, false));
                                    }
                                 }

                                 M3hCombat.knock(entityiterator, sourceentity, 1.3, 1.0);
                              }
                           }
                        }

                     });
                  });
               }

               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosattack, false);
               }

               /* GROID: ArzurosWATimer is no longer put back here */
            }

            sourceentity.getPersistentData().putDouble("ArzurosLeapTimer", 36.0D /* GROID: was 80.0 */);
         }

      }
   }
}
