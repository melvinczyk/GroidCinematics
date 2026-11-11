package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.RathalosEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class RathalosSkillFireballProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.roar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.roar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof RathalosEntity) {
            ((RathalosEntity)entity).setAnimation("animation.rathalos.hit2");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(45), 16, false, false));
            }
         }

         UmBoot.queueServerWork(19, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.fireball")), SoundSource.HOSTILE, 1.25F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.fireball")), SoundSource.HOSTILE, 1.25F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 256, 0.75D, 0.75D, 0.75D, 1.0D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.FLAME, (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 128, 0.75D, 0.75D, 0.75D, 0.08D);
            }

            if (world instanceof ServerLevel projectileLevel) {
               Projectile _entityToSpawn = ((new Object() {
                  public Projectile getFireball(Level level, Entity shooter, double ax, double ay, double az) {
                     AbstractHurtingProjectile entityToSpawn = new LargeFireball(EntityType.FIREBALL, level);
                     entityToSpawn.setOwner(shooter);
                     entityToSpawn.xPower = ax;
                     entityToSpawn.yPower = ay;
                     entityToSpawn.zPower = az;
                     return entityToSpawn;
                  }
               })).getFireball(projectileLevel, entity, 1.0D, 1.0D, 1.0D);
               _entityToSpawn.setPos((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());
               _entityToSpawn.shoot(entity.getLookAngle().x, entity.getLookAngle().y, entity.getLookAngle().z, 1.25F, 0.0F);
               projectileLevel.addFreshEntity(_entityToSpawn);
            }

            Vec3 _center = new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(3.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 1.5D, com.groid.cinematics.added.beast.BeastDamage.Move.SHOT), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.FIREBLIGHT.get(), 250, 0));
                     }
                  }

                  entityiterator.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 2.9D, entity.getDeltaMovement().y() + 1.0D + entity.getLookAngle().y * 0.75D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 2.9D));
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt32 = (LivingEntity)entityiterator;
                     if (_livEnt32.isBlocking()) {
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
                        continue;
                     }
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.SHOT);   // GROID: was 4.0 flat
               }
            }

         });
      }
   }
}
