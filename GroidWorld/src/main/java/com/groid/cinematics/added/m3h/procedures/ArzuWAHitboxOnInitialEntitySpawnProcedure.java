package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ArzuWAHitboxOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            int horizontalRadiusHemiTop = 5;
            int verticalRadiusHemiTop = 5;
            int yIterationsHemiTop = verticalRadiusHemiTop;

            for(int i = 0; i < yIterationsHemiTop; ++i) {
               if (i != verticalRadiusHemiTop) {
                  for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
                     for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                        double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                        if (distanceSq <= 1.0D) {
                           world.destroyBlock(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), false);
                        }
                     }
                  }
               }
            }
         }

         Vec3 _center = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(com.groid.cinematics.added.beast.BeastDamage.owner(entity), _center, 3.0D, com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
            if (!(entityiterator instanceof ArzurosEntity)) {
               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage")))), com.groid.cinematics.added.beast.BeastDamage.owner(entity), com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE);   // GROID: was 24.0 flat
               if (entityiterator instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entityiterator;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 100, 1));
                  }
               }
            }
         }

         M3hBoot.queueServerWork(1, () -> {
            if (!entity.level().isClientSide()) {
               entity.discard();
            }

         });
      }
   }
}
