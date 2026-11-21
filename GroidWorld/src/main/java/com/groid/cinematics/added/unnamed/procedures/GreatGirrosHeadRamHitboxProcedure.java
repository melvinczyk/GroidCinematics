package com.groid.cinematics.added.unnamed.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.unnamed.entity.GreatGirrosEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GreatGirrosHeadRamHitboxProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         Vec3 _center = com.groid.cinematics.added.beast.BeastBody.head(entity, x, y, z, 0.65);   // GROID: at its head, not its middle

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 2.5D, com.groid.cinematics.added.beast.BeastDamage.Move.CHARGE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
            if (entityiterator != entity) {
               int var10000;
               if (entity instanceof GreatGirrosEntity) {
                  GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
                  var10000 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_paralysisMeter);
               } else {
                  var10000 = 0;
               }

               if (var10000 >= 100) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.PARALYSIS.get(), 200, 0));
                     }
                  }

                  if (entity instanceof GreatGirrosEntity) {
                     GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
                     _datEntSetI.getEntityData().set(GreatGirrosEntity.DATA_paralysisMeter, 0);
                  }
               }

               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _livEnt4 = (LivingEntity)entityiterator;
                  if (_livEnt4.isBlocking()) {
                     ItemStack var26;
                     if (entityiterator instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entityiterator;
                        var26 = _livEnt.getMainHandItem();
                     } else {
                        var26 = ItemStack.EMPTY;
                     }

                     if (var26.getItem() instanceof ShieldItem) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var26 = _livEnt.getMainHandItem();
                        } else {
                           var26 = ItemStack.EMPTY;
                        }

                        ItemStack _ist = var26;
                        if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                           _ist.shrink(1);
                           _ist.setDamageValue(0);
                        }
                     } else {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt = (LivingEntity)entityiterator;
                           var26 = _livEnt.getOffhandItem();
                        } else {
                           var26 = ItemStack.EMPTY;
                        }

                        if (var26.getItem() instanceof ShieldItem) {
                           if (entityiterator instanceof LivingEntity) {
                              LivingEntity _livEnt = (LivingEntity)entityiterator;
                              var26 = _livEnt.getOffhandItem();
                           } else {
                              var26 = ItemStack.EMPTY;
                           }

                           ItemStack _ist = var26;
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
                  LivingEntity _livEnt13 = (LivingEntity)entityiterator;
                  if (_livEnt13.isBlocking()) {
                     continue;
                  }
               }

               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.CHARGE);   // GROID: was 1.0 flat
               if (entity instanceof GreatGirrosEntity) {
                  GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
                  SynchedEntityData var25 = _datEntSetI.getEntityData();
                  EntityDataAccessor var10001 = GreatGirrosEntity.DATA_paralysisMeter;
                  int var10002;
                  if (entity instanceof GreatGirrosEntity) {
                     GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
                     var10002 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_paralysisMeter);
                  } else {
                     var10002 = 0;
                  }

                  var25.set(var10001, var10002 + 1);
               }
            }
         }

      }
   }
}
