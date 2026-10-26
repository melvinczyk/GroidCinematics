// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import java.util.Arrays;

public final class CombatMath {
   private CombatMath() {
   }

   public static double clamp(double value, double low, double high) {
      return Math.max(low, Math.min(high, value));
   }

   public static double smooth(double value) {
      double t = clamp(value, 0.0D, 1.0D);
      return t * t * (3.0D - 2.0D * t);
   }

   public static double segmentDistanceSqr(double px, double py, double pz, double ax, double ay, double az, double bx, double by, double bz) {
      double dx = bx - ax;
      double dy = by - ay;
      double dz = bz - az;
      double den = dx * dx + dy * dy + dz * dz;
      double t = den < 1.0E-9D ? 0.0D : clamp(((px - ax) * dx + (py - ay) * dy + (pz - az) * dz) / den, 0.0D, 1.0D);
      double x = px - (ax + t * dx);
      double y = py - (ay + t * dy);
      double z = pz - (az + t * dz);
      return x * x + y * y + z * z;
   }

   public static boolean segmentBox(double ax, double ay, double az, double bx, double by, double bz, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, double radius) {
      double[] a = new double[]{ax, ay, az};
      double[] d = new double[]{bx - ax, by - ay, bz - az};
      double[] min = new double[]{minX, minY, minZ};
      double[] max = new double[]{maxX, maxY, maxZ};
      double[] cuts = new double[8];
      cuts[0] = 0.0D;
      cuts[1] = 1.0D;
      int count = 2;

      for(int i = 0; i < 3; ++i) {
         if (!(Math.abs(d[i]) < 1.0E-12D)) {
            double left = (min[i] - a[i]) / d[i];
            double right = (max[i] - a[i]) / d[i];
            if (left > 0.0D && left < 1.0D) {
               cuts[count++] = left;
            }

            if (right > 0.0D && right < 1.0D) {
               cuts[count++] = right;
            }
         }
      }

      Arrays.sort(cuts, 0, count);

      for(int k = 0; k < count - 1; ++k) {
         double low = cuts[k];
         double high = cuts[k + 1];
         double mid = (low + high) * 0.5D;
         double aa = 0.0D;
         double ab = 0.0D;

         for(int i = 0; i < 3; ++i) {
            double value = a[i] + d[i] * mid;
            if (value < min[i] || value > max[i]) {
               double bound = value < min[i] ? min[i] : max[i];
               aa += d[i] * d[i];
               ab += d[i] * (a[i] - bound);
            }
         }

         double t = aa > 1.0E-12D ? clamp(-ab / aa, low, high) : low;
         double dist = 0.0D;

         for(int i = 0; i < 3; ++i) {
            double v = a[i] + d[i] * t;
            double e = v - clamp(v, min[i], max[i]);
            dist += e * e;
         }

         if (dist <= radius * radius + 1.0E-10D) {
            return true;
         }
      }

      return false;
   }

   public static double ringRadius(double age, double speed) {
      return 1.1D + Math.max(0.0D, age) * speed;
   }

   public static double wheelProgress(double age, double legTicks) {
      return age <= legTicks ? clamp(age / legTicks, 0.0D, 1.0D) : clamp(2.0D - age / legTicks, 0.0D, 1.0D);
   }

   public static double flightHeight(double progress, double distance) {
      return Math.sin(clamp(progress, 0.0D, 1.0D) * Math.PI) * Math.min(8.0D, 3.4D + Math.max(0.0D, distance) * 0.16D);
   }

   public static boolean shouldUseTransit(double distance) {
      return distance >= 10.0D;
   }

   public static double aggressionRecovery(boolean secondPhase) {
      return secondPhase ? 3.0D : 6.0D;
   }

   public static boolean leftCorpse(double corpseDistanceSqr, double displacementSqr) {
      return corpseDistanceSqr >= 900.0D && displacementSqr >= 25.0D;
   }

   public static boolean mayChoose(EncounterState state, boolean participant, boolean owner, boolean alive, boolean survival, double distanceSqr, boolean lineOfSight) {
      return state == EncounterState.MERCY && participant && owner && alive && survival && distanceSqr <= 144.0D && lineOfSight;
   }
}
