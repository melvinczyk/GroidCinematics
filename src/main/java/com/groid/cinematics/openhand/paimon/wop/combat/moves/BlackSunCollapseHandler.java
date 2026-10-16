// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class BlackSunCollapseHandler extends PaimonMove {
   private static final int TELEPORT_COUNT = 4;
   private static final int[] TELEPORT_TICKS = new int[]{14, 46, 78, 110};
   private static final double TELEPORT_RADIUS = 14.5D;
   private static final double TELEPORT_STEP = (Math.PI / 2D);
   private static final int ORB_TRACK_TICKS = 10;
   private static final int ORB_IMPACT_DELAY = 30;
   private static final int ORB_VFX_LIFE = 34;
   private static final double ORB_IMPACT_RADIUS = 1.85D;
   private static final float ORB_IMPACT_DAMAGE = 8.2F;
   private static final int SKY_TELEPORT = 148;
   private static final int CHARGE_START = 154;
   private static final int DROP_START = 224;
   private static final int SPIRIT_IMPACT = 278;
   private static final int RETURN_TICK = 296;
   private static final double SKY_HEIGHT = 20.0D;
   private static final double HAND_OFFSET = 7.0D;
   private static final double SPIRIT_RADIUS = 10.5D;
   private static final float SPIRIT_DAMAGE = 18.0F;
   private final List<BlackSunCollapseHandler.OrbMine> mines = new ArrayList();
   private Vec3 orbitCenter = Vec3.ZERO;
   private Vec3 spiritOrigin = Vec3.ZERO;
   private Vec3 spiritTarget = Vec3.ZERO;
   private double orbitBaseAngle;
   private int teleportIndex;
   private int chargeFx = -1;
   private int dropFx = -1;

   public BlackSunCollapseHandler(PaimonEntity boss) {
      super(boss, MoveId.BLACK_SUN_COLLAPSE);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "BlackSunCollapseHandler");
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.animate(18);
      LivingEntity target = this.boss.getTarget();
      Vec3 center = target == null ? this.ground(this.boss.position()) : this.ground(target.position());
      this.orbitCenter = center;
      Vec3 fromCenter = PaimonHitboxes.flat(this.boss.position().subtract(center));
      if (fromCenter.lengthSqr() < 1.0E-8D) {
         this.orbitBaseAngle = (double)Math.floorMod(this.seed, 360) * Math.PI / 180.0D;
      } else {
         this.orbitBaseAngle = Math.atan2(fromCenter.z, fromCenter.x);
      }

   }

   protected void update() {
      this.boss.getNavigation().stop();
      if (this.teleportIndex < 4 && this.tick == TELEPORT_TICKS[this.teleportIndex]) {
         this.teleportAroundTarget(this.teleportIndex);
         ++this.teleportIndex;
      }

      this.updateMines();
      if (this.tick == 148) {
         LivingEntity target = this.boss.getTarget();
         Vec3 targetGround = target == null ? this.orbitCenter : this.ground(target.position());
         if (target != null) {
            this.spiritTarget = this.ground(target.position().add(target.getDeltaMovement().scale(5.0D)));
         } else {
            this.spiritTarget = targetGround;
         }

         Vec3 sky = targetGround.add(0.0D, 20.0D, 0.0D);
         this.boss.mobility().teleportAir(sky);
         this.boss.setDeltaMovement(Vec3.ZERO);
         this.boss.setNoGravity(true);
         this.boss.animate(24);
         this.spiritOrigin = sky.add(0.0D, 7.0D, 0.0D);
         Vec3 facing = PaimonHitboxes.flat(this.spiritTarget.subtract(sky));
         if (facing.lengthSqr() > 1.0E-8D) {
            this.boss.face(facing.normalize());
         }
      }

      if (this.tick == 154) {
         this.castSound(0.72F);
         this.chargeFx = this.boss.effects().add(MoveId.BLACK_SUN_COLLAPSE, 4, this.spiritOrigin, this.spiritTarget.add(0.0D, 0.2D, 0.0D), 7.5F, 80, 9100);
      }

      if (this.tick > 148 && this.tick < 296) {
         this.boss.setNoGravity(true);
         this.boss.setDeltaMovement(Vec3.ZERO);
         LivingEntity target = this.boss.getTarget();
         if (target != null) {
            Vec3 facing = PaimonHitboxes.flat(target.position().subtract(this.boss.position()));
            if (facing.lengthSqr() > 1.0E-8D) {
               this.boss.face(facing.normalize());
            }
         }
      }

      if (this.tick == 224) {
         if (this.chargeFx >= 0) {
            this.boss.effects().remove(this.chargeFx);
            this.chargeFx = -1;
         }

         this.castSound(0.98F);
         this.dropFx = this.boss.effects().add(MoveId.BLACK_SUN_COLLAPSE, 3, this.spiritOrigin, this.spiritTarget.add(0.0D, 0.28D, 0.0D), 7.5F, 60, 9200);
      }

      if (this.tick == 278) {
         if (this.dropFx >= 0) {
            this.boss.effects().remove(this.dropFx);
            this.dropFx = -1;
         }

         this.clearHit();
         this.burst(this.spiritTarget.add(0.0D, 0.75D, 0.0D), 10.5D, 18.0F);
         this.pushOut(this.spiritTarget, 13.0D, 1.25D, 0.55D);
         this.impact(this.spiritTarget, 5.6F, true);
         this.boss.effects().add(MoveId.BLACK_SUN_COLLAPSE, 2, this.spiritTarget.add(0.0D, 0.15D, 0.0D), this.spiritTarget.add(0.0D, 18.0D, 0.0D), 15.5F, 90, 9300);
      }

      if (this.tick == 296) {
         Vec3 landing = this.ground(this.spiritTarget.add(6.0D, 0.0D, 0.0D));
         this.boss.mobility().teleportReposition(landing, (int)((long)this.seed ^ 27153L));
         this.boss.setNoGravity(false);
         this.boss.setDeltaMovement(Vec3.ZERO);
         this.boss.animate(25);
      }

   }

   private void teleportAroundTarget(int index) {
      LivingEntity target = this.boss.getTarget();
      if (target != null) {
         double angle = this.orbitBaseAngle + (double)index * (Math.PI / 2D);
         Vec3 wanted = this.orbitCenter.add(Math.cos(angle) * 14.5D, 0.0D, Math.sin(angle) * 14.5D);
         Vec3 placed = this.boss.mobility().teleportReposition(wanted, (int)((long)this.seed + (long)index * 719L));
         Vec3 facing = PaimonHitboxes.flat(target.position().subtract(placed));
         if (facing.lengthSqr() > 1.0E-8D) {
            this.boss.face(facing.normalize());
         }

         this.spawnSeraphicMine(this.ground(placed), index);
         this.castSound(0.48F + (float)index * 0.035F);
      }
   }

   private void spawnSeraphicMine(Vec3 originGround, int serial) {
      Vec3 from = originGround.add(0.0D, 1.28D, 0.0D);
      Vec3 target = this.currentOrbTarget();
      int effectId = this.boss.effects().add(MoveId.SERAPHIC_COMET, 1, from, target.add(0.0D, 0.12D, 0.0D), 0.92F, 34, 2000 + serial);
      this.mines.add(new BlackSunCollapseHandler.OrbMine(serial, from, target, this.tick, this.tick + 30, effectId));
   }

   private void updateMines() {
      for(BlackSunCollapseHandler.OrbMine mine : this.mines) {
         int age = this.tick - mine.spawnTick;
         if (!mine.locked && age <= 10) {
            if ((age & 1) == 0) {
               mine.target = this.currentOrbTarget();
               if (mine.effectId >= 0) {
                  this.boss.effects().move(mine.effectId, mine.origin, mine.target.add(0.0D, 0.12D, 0.0D));
               }
            }

            if (age >= 10) {
               mine.locked = true;
            }
         }

         if (!mine.hit && this.tick >= mine.impactTick) {
            mine.hit = true;
            if (mine.effectId >= 0) {
               this.boss.effects().remove(mine.effectId);
               mine.effectId = -1;
            }

            this.clearHit();
            this.burst(mine.target.add(0.0D, 0.58D, 0.0D), 1.85D, 8.2F);
            this.impact(mine.target, 1.15F, false);
            this.boss.effects().add(MoveId.SERAPHIC_COMET, 2, mine.target.add(0.0D, 0.08D, 0.0D), mine.target.add(0.0D, 4.4D, 0.0D), 1.85F, 18, 6000 + mine.serial);
         }
      }

   }

   private Vec3 currentOrbTarget() {
      LivingEntity target = this.boss.getTarget();
      return target == null ? this.orbitCenter : this.ground(target.position().add(target.getDeltaMovement().scale(5.0D)));
   }

   public void finish() {
      this.cleanupEffects();
      this.boss.setNoGravity(false);
      this.boss.setDeltaMovement(Vec3.ZERO);
      super.finish();
   }

   public void cancel() {
      this.cleanupEffects();
      this.boss.setNoGravity(false);
      this.boss.setDeltaMovement(Vec3.ZERO);
      super.cancel();
   }

   private void cleanupEffects() {
      if (this.chargeFx >= 0) {
         this.boss.effects().remove(this.chargeFx);
         this.chargeFx = -1;
      }

      if (this.dropFx >= 0) {
         this.boss.effects().remove(this.dropFx);
         this.dropFx = -1;
      }

      for(BlackSunCollapseHandler.OrbMine mine : this.mines) {
         if (mine.effectId >= 0) {
            this.boss.effects().remove(mine.effectId);
            mine.effectId = -1;
         }
      }

   }

   public boolean recovering() {
      return this.tick >= 304;
   }

   private static final class OrbMine {
      private final int serial;
      private final Vec3 origin;
      private final int spawnTick;
      private final int impactTick;
      private Vec3 target;
      private int effectId;
      private boolean locked;
      private boolean hit;

      private OrbMine(int serial, Vec3 origin, Vec3 target, int spawnTick, int impactTick, int effectId) {
         this.serial = serial;
         this.origin = origin;
         this.target = target;
         this.spawnTick = spawnTick;
         this.impactTick = impactTick;
         this.effectId = effectId;
      }
   }
}
