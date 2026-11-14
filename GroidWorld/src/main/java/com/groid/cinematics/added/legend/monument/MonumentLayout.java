package com.groid.cinematics.added.legend.monument;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class MonumentLayout {
   public static final int ARENA_RADIUS = 20;
   public static final int WALL_INNER = 21;
   public static final int WALL_OUTER = 23;
   public static final int PEDESTAL_DISTANCE = 25;
   public static final int ALCOVE_BACK = 28;
   public static final int ALCOVE_HALF_WIDTH = 3;
   public static final int HALF_SIZE = 31;
   public static final int HEIGHT = 16;
   public static final float ENTRANCE_ANGLE = 90.0F;
   public static final int PIT_DEPTH = 3;

   public static int pedestalHeight(Legend legend) {
      return legend == Legend.NOTCH ? 2 : 1;
   }

   public static BlockPos pedestal(BlockPos center, Legend legend) {
      double a = Math.toRadians((double)legend.angle());
      return center.offset((int)Math.round(Math.cos(a) * 25.0D), 0, (int)Math.round(Math.sin(a) * 25.0D));
   }

   public static Vec3 statuePos(BlockPos center, Legend legend) {
      if (!legend.hasAlcove()) {
         return new Vec3((double)center.getX() + 0.5D, (double)(center.getY() - 3), (double)center.getZ() + 0.5D);
      } else {
         BlockPos pedestal = pedestal(center, legend);
         return new Vec3((double)pedestal.getX() + 0.5D, (double)(pedestal.getY() + 1 + pedestalHeight(legend)), (double)pedestal.getZ() + 0.5D);
      }
   }

   public static float yawToward(BlockPos center, Vec3 from) {
      double dx = (double)center.getX() + 0.5D - from.x;
      double dz = (double)center.getZ() + 0.5D - from.z;
      return (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
   }

   public static Vec3 floorCenter(BlockPos center) {
      return new Vec3((double)center.getX() + 0.5D, (double)center.getY() + 1.0D, (double)center.getZ() + 0.5D);
   }

   public static Vec3 ringPoint(BlockPos center, double angle, double radius) {
      double a = Math.toRadians(angle);
      return new Vec3((double)center.getX() + 0.5D + Math.cos(a) * radius, (double)center.getY() + 1.0D, (double)center.getZ() + 0.5D + Math.sin(a) * radius);
   }

   public static BlockPos ringFloor(BlockPos center, double angle, double radius) {
      Vec3 p = ringPoint(center, angle, radius);
      return BlockPos.containing(p.x, (double)center.getY(), p.z);
   }

   public static double horizontalDistance(BlockPos center, Vec3 pos) {
      double dx = pos.x - ((double)center.getX() + 0.5D);
      double dz = pos.z - ((double)center.getZ() + 0.5D);
      return Math.sqrt(dx * dx + dz * dz);
   }

   public static boolean inArena(BlockPos center, Vec3 pos, double margin) {
      return horizontalDistance(center, pos) <= 20.0D + margin && pos.y >= (double)(center.getY() - 4) && pos.y <= (double)(center.getY() + 16 + 8);
   }

   public static List<BlockPos> floorRing(BlockPos center, double minRadius, double maxRadius) {
      List<BlockPos> out = new ArrayList();
      int r = (int)Math.ceil(maxRadius);

      for(int dx = -r; dx <= r; ++dx) {
         for(int dz = -r; dz <= r; ++dz) {
            double d = Math.sqrt((double)(dx * dx + dz * dz));
            if (d >= minRadius && d < maxRadius) {
               out.add(center.offset(dx, 0, dz));
            }
         }
      }

      return out;
   }

   private MonumentLayout() {
   }
}
