// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RoyalCleaveChainHandler extends PaimonMove {
   private static final int TELEPORT_TICK = 12;
   private static final int WINDUP_TICK = 13;
   private static final int HIT_TICK = 34;
   private static final double RANGE = 6.8D;
   private static final double HALF_ANGLE = Math.toRadians(72.0D);
   private static final float DAMAGE = 12.5F;
   private static final double KNOCKBACK = 7.35D;
   private static final double LIFT = 0.72D;
   private Vec3 cleaveFacing = new Vec3(0.0D, 0.0D, 1.0D);

   public RoyalCleaveChainHandler(PaimonEntity boss) {
      super(boss, MoveId.ROYAL_CLEAVE_CHAIN);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "RoyalCleaveChainHandler");
      this.boss.getNavigation().stop();
      this.boss.animate(9);
      this.lockPredictiveAim(0.55D);
      this.cleaveFacing = normalized(this.direction);
      this.fx(0, this.boss.position().add(0.0D, 1.1D, 0.0D), this.boss.position().add(this.cleaveFacing.scale(5.2D)).add(0.0D, 1.1D, 0.0D), 2.2F, 14, 70);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      if (this.tick == 12) {
         Vec3 target = this.ground(this.predictedTarget(0.38D));
         Vec3 fromTarget = PaimonHitboxes.flat(this.boss.position().subtract(target));
         if (fromTarget.lengthSqr() < 1.0E-8D) {
            fromTarget = this.direction.scale(-1.0D);
         }

         fromTarget = normalized(fromTarget);
         double turn = (((long)this.seed & 1L) == 0L ? 1.0D : -1.0D) * (0.3D + this.boss.getRandom().nextDouble() * 0.18D);
         Vec3 arrivalVector = PaimonHitboxes.rotate(fromTarget.scale(-1.0D), turn);
         Vec3 wanted = target.add(arrivalVector.scale(3.25D));
         this.boss.mobility().teleportReposition(wanted, (int)((long)this.seed ^ 20903L));
         this.cleaveFacing = normalized(PaimonHitboxes.flat(target.subtract(this.boss.position())));
         this.boss.face(this.cleaveFacing);
         this.castSound(0.58F);
      }

      if (this.tick == 13) {
         this.boss.animate(11);
         this.fx(0, this.boss.position().add(0.0D, 1.12D, 0.0D), this.boss.position().add(this.cleaveFacing.scale(6.8D)).add(0.0D, 1.12D, 0.0D), 6.8F, 23, 101);
      }

      if (this.tick == 24) {
         this.castSound(0.72F);
      }

      if (this.tick == 34) {
         this.clearHit();
         this.swipeSound();
         PaimonHitboxes.arc(this.boss, this.boss.position(), this.cleaveFacing, 6.8D, HALF_ANGLE, 12.5F, this.hit);
         this.knockVictims();
         this.fx(1, this.boss.position().add(0.0D, 1.16D, 0.0D), this.boss.position().add(this.cleaveFacing.scale(6.8D)).add(0.0D, 1.16D, 0.0D), 6.8F, 15, 201);
      }

      if (this.tick == 36) {
         this.fx(2, this.boss.position().add(this.cleaveFacing.scale(2.6D)).add(0.0D, 0.72D, 0.0D), this.boss.position().add(this.cleaveFacing.scale(10.5D)).add(0.0D, 0.72D, 0.0D), 7.5F, 18, 301);
      }

   }

   private void knockVictims() {
      AABB box = this.boss.getBoundingBox().inflate(7.8D, 3.0D, 7.8D);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, box, PaimonHitboxes::enemy)) {
         if (this.hit.contains(player.getUUID())) {
            Vec3 away = PaimonHitboxes.flat(player.position().subtract(this.boss.position()));
            if (away.lengthSqr() < 1.0E-8D) {
               away = this.cleaveFacing;
            }

            away = away.normalize();
            Vec3 old = player.getDeltaMovement();
            player.setDeltaMovement(away.x * 7.35D, Math.max(0.72D, old.y + 0.28D), away.z * 7.35D);
            player.hasImpulse = true;
         }
      }

   }

   private static Vec3 normalized(Vec3 value) {
      return value.lengthSqr() < 1.0E-8D ? new Vec3(0.0D, 0.0D, 1.0D) : value.normalize();
   }

   public boolean recovering() {
      return this.tick >= 54;
   }
}
