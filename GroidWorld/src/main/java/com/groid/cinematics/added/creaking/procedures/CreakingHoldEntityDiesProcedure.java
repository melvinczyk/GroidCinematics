package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CreakingHoldEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if ((Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 80.0D, 80.0D, 80.0D), (e) -> true).stream().sorted(((new Object() {
         Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
            return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
         }
      })).compareDistOf(x, y, z)).findFirst().orElse(null) != null) {
         ((Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 80.0D, 80.0D, 80.0D), (e) -> true).stream().sorted(((new Object() {
            Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
               return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
            }
         })).compareDistOf(x, y, z)).findFirst().orElse(null)).getPersistentData().putBoolean("Holded", false);
      }

   }
}
