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

public class BarrothSkillPersecutionHitboxProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            _level.sendParticles(ParticleTypes.CLOUD, x, y + 3.25D, z, 16, 0.0D, 0.0D, 0.0D, 0.15D);
         }

         if (world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            _level.sendParticles((SimpleParticleType)UmParticles.MUD_PARTICLE.get(), x, y + 2.0D, z, 16, 1.0D, 0.0D, 1.0D, 0.15D);
         }

         Vec3 _center = com.groid.cinematics.added.beast.BeastBody.head(entity, x, y, z, 0.65);   // GROID: at its head, not its middle

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 3.5D, com.groid.cinematics.added.beast.BeastDamage.Move.CHARGE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
            if (entityiterator != entity) {
               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _livEnt3 = (LivingEntity)entityiterator;
                  if (_livEnt3.isBlocking()) {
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
                           ItemCooldowns var30 = _player.getCooldowns();
                           ItemStack var10001;
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var10001 = _livEnt.getMainHandItem();
                           } else {
                              var10001 = ItemStack.EMPTY;
                           }

                           var30.addCooldown(var10001.getItem(), 100);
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
                              ItemCooldowns var33 = _player.getCooldowns();
                              ItemStack var35;
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entityiterator;
                                 var35 = _livEnt.getOffhandItem();
                              } else {
                                 var35 = ItemStack.EMPTY;
                              }

                              var33.addCooldown(var35.getItem(), 100);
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

               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _livEnt19 = (LivingEntity)entityiterator;
                  if (_livEnt19.isBlocking()) {
                     continue;
                  }
               }

               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entityiterator;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.WATERBLIGHT.get(), 500, 0));
                  }
               }

               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.CHARGE);   // GROID: was 3.0 flat
               entityiterator.push(0.0D, 0.15D, 0.0D);
            }
         }

      }
   }
}
