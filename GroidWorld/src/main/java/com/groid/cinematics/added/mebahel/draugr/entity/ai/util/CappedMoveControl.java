package com.groid.cinematics.added.mebahel.draugr.entity.ai.util;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

public class CappedMoveControl extends MoveControl {
   private final Mob mob;
   private double maxSpeedModifier;
   private double maxHorizontalSpeed;

   public CappedMoveControl(Mob mob, double maxSpeedModifier) {
      super(mob);
      this.mob = mob;
      this.maxSpeedModifier = Math.max(0.0D, maxSpeedModifier);
      this.maxHorizontalSpeed = Math.max(0.0D, 0.5D);
   }

   public void setCaps(double maxSpeedModifier, double maxHorizontalSpeed) {
      this.maxSpeedModifier = Math.max(0.0D, maxSpeedModifier);
      this.maxHorizontalSpeed = Math.max(0.0D, maxHorizontalSpeed);
   }

   public double getMaxSpeedModifier() {
      return this.maxSpeedModifier;
   }

   public double getMaxHorizontalSpeed() {
      return this.maxHorizontalSpeed;
   }

   public void setWantedPosition(double x, double y, double z, double speed) {
      super.setWantedPosition(x, y, z, Math.min(speed, this.maxSpeedModifier));
   }

   public void tick() {
      super.tick();
      this.clampHorizontalVelocity();
   }

   private void clampHorizontalVelocity() {
      if (this.mob.onGround()) {
         Vec3 v = this.mob.getDeltaMovement();
         double hx = v.x;
         double hz = v.z;
         double hLen = Math.sqrt(hx * hx + hz * hz);
         if (!(hLen <= 1.0E-6D)) {
            if (hLen > this.maxHorizontalSpeed) {
               double s = this.maxHorizontalSpeed / hLen;
               this.mob.setDeltaMovement(hx * s, v.y, hz * s);
               this.mob.hasImpulse = true;
            }

         }
      }
   }
}
