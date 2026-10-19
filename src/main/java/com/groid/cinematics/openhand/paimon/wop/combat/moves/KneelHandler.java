// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class KneelHandler extends PaimonMove {
   private static final double JUDGMENT_RADIUS = 28.0D;
   private static final int EXECUTION_TICK = 74;
   private Vec3 center = Vec3.ZERO;

   public KneelHandler(PaimonEntity boss) {
      super(boss, MoveId.KNEEL);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "KneelHandler");
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.center = this.boss.position();
      this.boss.animate(24);
      this.boss.say("kneel", 110);
      this.fx(4, this.center, this.center.add(0.0D, 38.0D, 0.0D), 34.0F, 104, 1);
      this.castSound(0.46F);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      if (this.tick == 30) {
         this.fx(3, this.center.add(0.0D, 42.0D, 0.0D), this.center.add(0.0D, 3.0D, 0.0D), 1.8F, 18, 2);
         this.castSound(0.62F);
      }

      if (this.tick == 52) {
         this.boss.animate(24);
         this.fx(3, this.center.add(0.0D, 50.0D, 0.0D), this.center.add(0.0D, 2.4D, 0.0D), 2.5F, 15, 3);
         this.castSound(0.78F);
      }

      if (this.tick == 68) {
         this.fx(3, this.center.add(0.0D, 58.0D, 0.0D), this.center.add(0.0D, 1.8D, 0.0D), 3.3F, 10, 4);
      }

      if (this.tick == 74) {
         this.executeEdict();
         this.fx(2, this.center.add(0.0D, 1.0D, 0.0D), this.center.add(0.0D, 48.0D, 0.0D), 25.0F, 22, 5);
         this.impact(this.center, 6.5F, false);
         this.castSound(1.0F);
      }

      if (this.tick == 86) {
         this.boss.animate(25);
      }

   }

   private void executeEdict() {
      for(ServerPlayer player : this.boss.level().getEntitiesOfClass(ServerPlayer.class, this.boss.getBoundingBox().inflate(28.0D), (playerx) -> playerx.isAlive() && !playerx.isSpectator() && !playerx.isCreative() && playerx.distanceToSqr(this.center) <= 784.0D)) {
         if (!player.isShiftKeyDown()) {
            player.invulnerableTime = 0;
            PaimonHitboxes.hurt(this.boss, player, Float.MAX_VALUE);
         }
      }

   }

   public boolean recovering() {
      return this.tick >= 90;
   }
}
