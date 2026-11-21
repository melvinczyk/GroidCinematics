package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CreakingLocateHeartConditionsProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      return !world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).isEmpty() || !world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(x, y, z), 2.0D, 2.0D, 2.0D), (e) -> true).isEmpty();
   }
}
