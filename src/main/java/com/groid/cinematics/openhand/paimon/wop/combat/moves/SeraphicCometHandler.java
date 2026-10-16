// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public final class SeraphicCometHandler extends PaimonMove {
   private static final int TAKEOFF_END = 18;
   private static final int FLIGHT_START = 20;
   private static final int FLIGHT_END = 82;
   private static final int DROP_START = 24;
   private static final int DROP_END = 79;
   private static final int DROP_INTERVAL = 5;
   private static final int DROP_IMPACT_DELAY = 30;
   private static final int DROP_VFX_LIFE = 34;
   private static final double TAKEOFF_HEIGHT = 8.4D;
   private static final double FLY_DISTANCE = 30.0D;
   private static final double FLY_HEIGHT = 8.8D;
   private static final double FLY_SIDE = 4.0D;
   private static final double ORB_TRAIL_BACK = 1.35D;
   private static final double ORB_TRAIL_SIDE = 0.72D;
   private static final double ORB_TRAIL_HEIGHT = 0.95D;
   private static final double ORB_IMPACT_RADIUS = 1.85D;
   private static final float ORB_IMPACT_DAMAGE = 8.2F;
   private final List<SeraphicCometHandler.OrbDrop> drops = new ArrayList();
   private Vec3 takeoff = Vec3.ZERO;
   private Vec3 flightForward = new Vec3(0.0D, 0.0D, 1.0D);
   private Vec3 flightSide = new Vec3(1.0D, 0.0D, 0.0D);
   private Vec3 flightEnd = Vec3.ZERO;
   private Vec3 landing = Vec3.ZERO;
   private int orbSerial;

   public SeraphicCometHandler(PaimonEntity boss) {
      super(boss, MoveId.SERAPHIC_COMET);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "SeraphicCometHandler");
      this.boss.getNavigation().stop();
      this.boss.setNoGravity(true);
      this.boss.animate(14);
      Vec3 center = this.ground(this.predictedTarget(0.7D));
      Vec3 f = PaimonHitboxes.flat(center.subtract(this.boss.position()));
      if (f.lengthSqr() < 1.0E-8D) {
         f = new Vec3(0.0D, 0.0D, 1.0D);
      } else {
         f = f.normalize();
      }

      this.flightForward = f;
      this.flightSide = new Vec3(-f.z, 0.0D, f.x);
      double sideSign = this.boss.getRandom().nextBoolean() ? 1.0D : -1.0D;
      this.takeoff = this.boss.position().add(0.0D, 8.4D, 0.0D);
      this.flightEnd = center.add(this.flightForward.scale(30.0D)).add(this.flightSide.scale(4.0D * sideSign)).add(0.0D, 8.8D, 0.0D);
      this.landing = this.ground(this.flightEnd).add(this.flightForward.scale(2.2D));
      this.fx(4, this.boss.position().add(0.0D, 1.1D, 0.0D), this.takeoff, 2.1F, 24, 1000);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      if (this.tick <= 18) {
         this.boss.setNoGravity(true);
         this.commitToward(this.takeoff, 0.64D, 0.76D);
      }

      if (this.tick == 20) {
         this.boss.animate(2);
         this.castSound(0.82F);
      }

      if (this.tick >= 20 && this.tick <= 82) {
         this.boss.setNoGravity(true);
         this.commitToward(this.flightEnd, 0.88D, 0.06D);
         this.boss.face(this.flightForward);
         if (this.tick >= 24 && this.tick <= 79 && (this.tick - 24) % 5 == 0) {
            this.spawnDrop();
         }
      }

      for(SeraphicCometHandler.OrbDrop drop : this.drops) {
         if (!drop.hit && this.tick >= drop.impactTick) {
            drop.hit = true;
            this.clearHit();
            this.burst(drop.target.add(0.0D, 0.58D, 0.0D), 1.85D, 8.2F);
            this.impact(drop.target, 1.15F, false);
            this.fx(2, drop.target.add(0.0D, 0.08D, 0.0D), drop.target.add(0.0D, 4.4D, 0.0D), 1.85F, 18, 6000 + drop.serial);
         }
      }

      if (this.tick == 84) {
         this.boss.animate(2);
      }

      if (this.tick >= 86 && this.tick <= 108) {
         this.boss.setNoGravity(true);
         this.commitToward(this.landing, 1.02D, -0.34D);
      }

      if (this.tick == 110) {
         this.boss.setNoGravity(false);
         this.boss.setDeltaMovement(this.boss.getDeltaMovement().multiply(0.55D, 0.3D, 0.55D));
         this.fx(4, this.boss.position().add(0.0D, 0.3D, 0.0D), this.boss.position().add(0.0D, 2.4D, 0.0D), 1.4F, 10, 9000);
      }

   }

   private void spawnDrop() {
      int serial = this.orbSerial++;
      double side = (serial & 1) == 0 ? 0.72D : -0.72D;
      Vec3 spawn = this.boss.position().subtract(this.flightForward.scale(1.35D)).add(this.flightSide.scale(side)).add(0.0D, 0.95D, 0.0D);
      Vec3 target = this.ground(this.predictedTarget(0.55D));
      int impactTick = this.tick + 30;
      this.drops.add(new SeraphicCometHandler.OrbDrop(serial, target, impactTick));
      this.fx(1, spawn, target.add(0.0D, 0.12D, 0.0D), 0.92F, 34, 2000 + serial);
   }

   public void finish() {
      this.boss.setNoGravity(false);
      super.finish();
   }

   public boolean recovering() {
      return this.tick >= 116;
   }

   private static final class OrbDrop {
      private final int serial;
      private final Vec3 target;
      private final int impactTick;
      private boolean hit;

      private OrbDrop(int serial, Vec3 target, int impactTick) {
         this.serial = serial;
         this.target = target;
         this.impactTick = impactTick;
      }
   }
}
