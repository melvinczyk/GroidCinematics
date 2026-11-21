package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.JadeBarrothEntity;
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

public class JadeBarrothHeadSlamProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.barroth.small_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.barroth.small_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof JadeBarrothEntity) {
            ((JadeBarrothEntity)entity).setAnimation("animation.barroth.hit1");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(60), 16, false, false));
            }
         }

         UmBoot.queueServerWork(45, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie.break_wooden_door")), SoundSource.HOSTILE, 1.25F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie.break_wooden_door")), SoundSource.HOSTILE, 1.25F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.CIRCLE_HIT.get(), x, y, z, 32, 1.0D, 0.0D, 1.0D, 0.15D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 256, 0.0D, 0.0D, 0.0D, 1.0D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 128, 1.0D, 0.0D, 1.0D, 0.15D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 150, 0.15D, 1.0D, 0.15D, 1.25D);
            }

            Vec3 _center = com.groid.cinematics.added.beast.BeastBody.head(entity, x, y, z, 0.65);   // GROID: at its head, not its middle

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 4.0D, com.groid.cinematics.added.beast.BeastDamage.Move.SLAM), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.ICEBLIGHT.get(), 180, 0));
                     }
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.SLAM);   // GROID: was 12.0 flat
                  entityiterator.setDeltaMovement(new Vec3(entityiterator.getDeltaMovement().x() - entityiterator.getLookAngle().x * 2.0D, entityiterator.getDeltaMovement().y() + 0.0D - entityiterator.getLookAngle().y * 0.125D, entityiterator.getDeltaMovement().z() - entityiterator.getLookAngle().z * 2.0D));
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt19 = (LivingEntity)entityiterator;
                     if (_livEnt19.isBlocking()) {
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
                              ItemCooldowns var32 = _player.getCooldowns();
                              ItemStack var10001;
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entityiterator;
                                 var10001 = _livEnt.getMainHandItem();
                              } else {
                                 var10001 = ItemStack.EMPTY;
                              }

                              var32.addCooldown(var10001.getItem(), 45);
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
                                 ItemCooldowns var35 = _player.getCooldowns();
                                 ItemStack var37;
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _livEnt = (LivingEntity)entityiterator;
                                    var37 = _livEnt.getOffhandItem();
                                 } else {
                                    var37 = ItemStack.EMPTY;
                                 }

                                 var35.addCooldown(var37.getItem(), 45);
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

         });
      }
   }
}
