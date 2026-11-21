package com.groid.cinematics.added.unnamed.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class RathalosSkillAirSlamHitboxProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.onGround()) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), x, y, z, 128, 2.0D, 0.0D, 2.0D, 0.35D);
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.FLAME, x, y, z, 128, 2.0D, 0.0D, 2.0D, 0.35D);
            }

            Vec3 _center0 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center0, 5.0D, com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.FIREBLIGHT.get(), 250, 0));
                     }
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE);   // GROID: was 15.0 flat
                  entityiterator.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.35D, 1.0D, entity.getLookAngle().z * 0.35D));
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt10 = (LivingEntity)entityiterator;
                     if (_livEnt10.isBlocking()) {
                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.break")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.break")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                           }
                        }

                        ItemStack var10000;
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var10000 = _livEnt.getMainHandItem();
                        } else {
                           var10000 = ItemStack.EMPTY;
                        }

                        if (var10000.getItem() instanceof ShieldItem) {
                           if (entityiterator instanceof Player) {
                              Player _player = (Player)entityiterator;
                              ItemCooldowns var43 = _player.getCooldowns();
                              ItemStack var10001;
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entityiterator;
                                 var10001 = _livEnt.getMainHandItem();
                              } else {
                                 var10001 = ItemStack.EMPTY;
                              }

                              var43.addCooldown(var10001.getItem(), 100);
                           }

                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var10000 = _livEnt.getMainHandItem();
                           } else {
                              var10000 = ItemStack.EMPTY;
                           }

                           ItemStack _ist = var10000;
                           if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                              _ist.shrink(1);
                              _ist.setDamageValue(0);
                           }

                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _entity = (LivingEntity)entityiterator;
                              _entity.stopUsingItem();
                           }
                        } else {
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var10000 = _livEnt.getOffhandItem();
                           } else {
                              var10000 = ItemStack.EMPTY;
                           }

                           if (var10000.getItem() instanceof ShieldItem) {
                              if (entityiterator instanceof Player) {
                                 Player _player = (Player)entityiterator;
                                 ItemCooldowns var46 = _player.getCooldowns();
                                 ItemStack var52;
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _livEnt = (LivingEntity)entityiterator;
                                    var52 = _livEnt.getOffhandItem();
                                 } else {
                                    var52 = ItemStack.EMPTY;
                                 }

                                 var46.addCooldown(var52.getItem(), 100);
                              }

                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entityiterator;
                                 var10000 = _livEnt.getOffhandItem();
                              } else {
                                 var10000 = ItemStack.EMPTY;
                              }

                              ItemStack _ist = var10000;
                              if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                                 _ist.shrink(1);
                                 _ist.setDamageValue(0);
                              }

                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 _entity.stopUsingItem();
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 64, 2.0D, 2.0D, 2.0D, 0.1D);
            }

            Vec3 _center1 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center1, 3.5D, com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt29 = (LivingEntity)entityiterator;
                     if (_livEnt29.isBlocking()) {
                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.block")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.block")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                           }
                        }

                        ItemStack var48;
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var48 = _livEnt.getMainHandItem();
                        } else {
                           var48 = ItemStack.EMPTY;
                        }

                        if (var48.getItem() instanceof ShieldItem) {
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var48 = _livEnt.getMainHandItem();
                           } else {
                              var48 = ItemStack.EMPTY;
                           }

                           ItemStack _ist = var48;
                           if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                              _ist.shrink(1);
                              _ist.setDamageValue(0);
                           }
                        } else {
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var48 = _livEnt.getOffhandItem();
                           } else {
                              var48 = ItemStack.EMPTY;
                           }

                           if (var48.getItem() instanceof ShieldItem) {
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entityiterator;
                                 var48 = _livEnt.getOffhandItem();
                              } else {
                                 var48 = ItemStack.EMPTY;
                              }

                              ItemStack _ist = var48;
                              if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                                 _ist.shrink(1);
                                 _ist.setDamageValue(0);
                              }
                           }
                        }
                        continue;
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                     }
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE);   // GROID: was 6.0 flat
                  entityiterator.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.35D, 0.15D, entity.getLookAngle().z * 0.35D));
               }
            }
         }

      }
   }
}
