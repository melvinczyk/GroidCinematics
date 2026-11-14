package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.entity.LookEntityEntity;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LookEntityOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double raytrace_distance = 0.0D;
         boolean entity_found = false;

         for(int index0 = 0; index0 < 41; ++index0) {
            if (!world.getEntitiesOfClass(LookEntityEntity.class, AABB.ofSize(new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ()), 2.0D, 2.0D, 2.0D), (e) -> true).isEmpty() && (Entity)world.getEntitiesOfClass(LookEntityEntity.class, AABB.ofSize(new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ()), 2.0D, 2.0D, 2.0D), (e) -> true).stream().sorted(((new Object() {
               Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                  return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
               }
            })).compareDistOf((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(raytrace_distance)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ())).findFirst().orElse(null) != entity) {
               entity.getPersistentData().putDouble("Distance", raytrace_distance);
               TheCreakingForestModVariables.WorldVariables.get(world).Distance = raytrace_distance;
               TheCreakingForestModVariables.WorldVariables.get(world).syncData(world);
            } else {
               ++raytrace_distance;
            }
         }

      }
   }
}
