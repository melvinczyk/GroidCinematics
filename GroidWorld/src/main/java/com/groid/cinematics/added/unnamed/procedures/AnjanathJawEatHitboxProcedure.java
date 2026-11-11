package com.groid.cinematics.added.unnamed.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AnjanathJawEatHitboxProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label91: {
            world.levelEvent(2001, BlockPos.containing(x, y, z), Block.getId(Blocks.ROOTED_DIRT.defaultBlockState()));
            world.levelEvent(2001, BlockPos.containing(x + 1.0D, y, z), Block.getId(Blocks.ROOTED_DIRT.defaultBlockState()));
            world.levelEvent(2001, BlockPos.containing(x + 1.0D, y, z + 1.0D), Block.getId(Blocks.ROOTED_DIRT.defaultBlockState()));
            world.levelEvent(2001, BlockPos.containing(x - 1.0D, y, z - 1.0D), Block.getId(Blocks.ROOTED_DIRT.defaultBlockState()));
            world.levelEvent(2001, BlockPos.containing(x - 1.0D, y, z), Block.getId(Blocks.ROOTED_DIRT.defaultBlockState()));
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL5 = (AnjanathEntity)entity;
               if (_datEntL5.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                  var10000 = true;
                  break label91;
               }
            }

            var10000 = false;
         }

         if (var10000 && world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            _level.sendParticles(ParticleTypes.FLAME, x, y, z, 16, 0.35D, 0.0D, 0.35D, 0.15D);
         }

         Vec3 _center = com.groid.cinematics.added.beast.BeastBody.head(entity, x, y, z, 0.65);   // GROID: at its head, not its middle

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 3.5D, com.groid.cinematics.added.beast.BeastDamage.Move.GRAB), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
            if (entityiterator != entity) {
               label82: {
                  if (entity instanceof AnjanathEntity) {
                     AnjanathEntity _datEntL8 = (AnjanathEntity)entity;
                     if (_datEntL8.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                        var10000 = true;
                        break label82;
                     }
                  }

                  var10000 = false;
               }

               if (var10000 && entityiterator instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entityiterator;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.FIREBLIGHT.get(), 500, 0));
                  }
               }

               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _livEnt10 = (LivingEntity)entityiterator;
                  if (_livEnt10.isBlocking()) {
                     ItemStack var25;
                     if (entityiterator instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entityiterator;
                        var25 = _livEnt.getMainHandItem();
                     } else {
                        var25 = ItemStack.EMPTY;
                     }

                     if (var25.getItem() instanceof ShieldItem) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var25 = _livEnt.getMainHandItem();
                        } else {
                           var25 = ItemStack.EMPTY;
                        }

                        ItemStack _ist = var25;
                        if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                           _ist.shrink(1);
                           _ist.setDamageValue(0);
                        }
                     } else {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var25 = _livEnt.getOffhandItem();
                        } else {
                           var25 = ItemStack.EMPTY;
                        }

                        if (var25.getItem() instanceof ShieldItem) {
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var25 = _livEnt.getOffhandItem();
                           } else {
                              var25 = ItemStack.EMPTY;
                           }

                           ItemStack _ist = var25;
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
                  LivingEntity _livEnt19 = (LivingEntity)entityiterator;
                  if (_livEnt19.isBlocking()) {
                     continue;
                  }
               }

               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.GRAB);   // GROID: was 3.0 flat
            }
         }

      }
   }
}
