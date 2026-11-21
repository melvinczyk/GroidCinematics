package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.NargacugaEntity;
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

public class NargaWAHitboxOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            int horizontalRadiusHemiTop = 7;
            int verticalRadiusHemiTop = 6;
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
            if (!(entityiterator instanceof NargacugaEntity)) {
               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage")))), com.groid.cinematics.added.beast.BeastDamage.owner(entity), com.groid.cinematics.added.beast.BeastDamage.Move.POUNCE);   // GROID: was 60.0 flat
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 100, 2));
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
