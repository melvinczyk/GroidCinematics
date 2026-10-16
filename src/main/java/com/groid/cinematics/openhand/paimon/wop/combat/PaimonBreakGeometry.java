// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

public final class PaimonBreakGeometry {
   private PaimonBreakGeometry() {
   }

   public static boolean ringBox(double cx, double cz, double inner, double outer, double minX, double minZ, double maxX, double maxZ) {
      double dx = cx - clamp(cx, minX, maxX);
      double dz = cz - clamp(cz, minZ, maxZ);
      double farX = Math.max(Math.abs(minX - cx), Math.abs(maxX - cx));
      double farZ = Math.max(Math.abs(minZ - cz), Math.abs(maxZ - cz));
      return dx * dx + dz * dz <= outer * outer && farX * farX + farZ * farZ >= inner * inner;
   }

   public static boolean sectorBox(double cx, double cz, double fx, double fz, double radius, double halfAngle, double minX, double minZ, double maxX, double maxZ) {
      double cos = Math.cos(halfAngle);
      if (inSector(clamp(cx, minX, maxX) - cx, clamp(cz, minZ, maxZ) - cz, fx, fz, radius, cos)) {
         return true;
      } else {
         for(double x : new double[]{minX, maxX}) {
            for(double z : new double[]{minZ, maxZ}) {
               if (inSector(x - cx, z - cz, fx, fz, radius, cos)) {
                  return true;
               }
            }
         }

         for(double angle : new double[]{-halfAngle, halfAngle}) {
            double ex = cx + radius * (fx * Math.cos(angle) - fz * Math.sin(angle));
            double ez = cz + radius * (fx * Math.sin(angle) + fz * Math.cos(angle));
            if (CombatMath.segmentBox(cx, 0.0D, cz, ex, 0.0D, ez, minX, 0.0D, minZ, maxX, 0.0D, maxZ, 0.0D)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean inSector(double x, double z, double fx, double fz, double radius, double cos) {
      double lengthSq = x * x + z * z;
      return lengthSq <= radius * radius && (lengthSq < 1.0E-12D || x * fx + z * fz >= Math.sqrt(lengthSq) * cos);
   }

   private static double clamp(double n, double min, double max) {
      return Math.max(min, Math.min(n, max));
   }
}
