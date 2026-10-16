// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;

public final class FinalSentenceHandler extends PaimonMove {
   private static final int VERDICTS = 12;
   private static final int FIRST_WARNING = 46;
   private static final int VERDICT_GAP = 8;
   private static final int IMPACT_DELAY = 7;
   private final Vec3[] verdictEnd = new Vec3[12];
   private final Vec3[] verdictStart = new Vec3[12];
   private Vec3 center = Vec3.ZERO;

   public FinalSentenceHandler(PaimonEntity boss) {
      super(boss, MoveId.FINAL_SENTENCE);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "FinalSentenceHandler");
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.animate(24);
      this.center = this.boss.arenaCenter();
      this.fx(4, this.center, this.center.add(0.0D, 34.0D, 0.0D), 48.0F, 236, 2000);
      this.castSound(0.46F);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      if (this.tick == 22 || this.tick == 34) {
         this.castSound(this.tick == 22 ? 0.62F : 0.78F);
      }

      for(int i = 0; i < 12; ++i) {
         int warnTick = 46 + i * 8;
         int impactTick = warnTick + 7;
         if (this.tick == warnTick) {
            double lead = 0.18D + 0.045D * (double)(i % 4);
            Vec3 target = this.ground(this.predictedTarget(lead));
            double angle = ((double)Math.floorMod(this.seed, 360) + (double)i * 137.5D) * Math.PI / 180.0D;
            double bias = i < 4 ? 1.2D : 0.65D;
            target = this.ground(target.add(Math.cos(angle) * bias, 0.0D, Math.sin(angle) * bias));
            this.verdictEnd[i] = target;
            this.verdictStart[i] = target.add(Math.cos(angle + 0.72D) * (4.0D + (double)(i % 3)), 30.0D + 2.6D * (double)(i % 4), Math.sin(angle + 0.72D) * (4.0D + (double)(i % 3)));
            this.fx(3, this.verdictStart[i], this.verdictEnd[i], 1.85F + 0.08F * (float)(i % 3), 10, 2100 + i);
         }

         if (this.tick == impactTick && this.verdictEnd[i] != null) {
            this.clearHit();
            this.burst(this.verdictEnd[i].add(0.0D, 0.65D, 0.0D), i < 4 ? 2.6D : 3.15D, i < 4 ? 10.0F : 11.5F);
            this.fx(2, this.verdictEnd[i], this.verdictEnd[i].add(0.0D, 5.0D, 0.0D), i < 4 ? 3.4F : 4.1F, 13, 2200 + i);
         }
      }

      if (this.tick == 151) {
         this.clearHit();
         this.ringDamage(this.center, 10.5D, 1.5D, 12.0F);
         this.fx(2, this.center, this.center.add(0.0D, 20.0D, 0.0D), 15.0F, 19, 2300);
         this.castSound(0.84F);
      }

      if (this.tick == 169) {
         this.clearHit();
         this.ringDamage(this.center, 19.0D, 1.8D, 13.0F);
         this.fx(2, this.center, this.center.add(0.0D, 26.0D, 0.0D), 25.0F, 21, 2301);
         this.castSound(0.92F);
      }

      if (this.tick == 184) {
         Vec3 target = this.ground(this.predictedTarget(0.2D));

         for(int i = 0; i < 6; ++i) {
            double a = (double)i * Math.PI / 3.0D + (double)Math.floorMod(this.seed, 120) * Math.PI / 180.0D;
            Vec3 p = this.ground(target.add(Math.cos(a) * 4.7D, 0.0D, Math.sin(a) * 4.7D));
            this.fx(3, p.add(0.0D, 25.0D, 0.0D), p, 1.55F, 14, 2400 + i);
         }
      }

      if (this.tick == 196) {
         Vec3 target = this.ground(this.predictedTarget(0.12D));
         this.clearHit();

         for(int i = 0; i < 6; ++i) {
            double a = (double)i * Math.PI / 3.0D + (double)Math.floorMod(this.seed, 120) * Math.PI / 180.0D;
            Vec3 p = this.ground(target.add(Math.cos(a) * 4.7D, 0.0D, Math.sin(a) * 4.7D));
            this.burst(p.add(0.0D, 0.6D, 0.0D), 2.7D, 9.5F);
            this.fx(2, p, p.add(0.0D, 10.0D, 0.0D), 3.7F, 14, 2500 + i);
         }

         this.clearHit();
         this.burst(target.add(0.0D, 0.8D, 0.0D), 6.2D, 17.0F);
         this.pushOut(target, 13.0D, 1.05D, 0.24D);
         this.impact(target, 5.5F, false);
         this.fx(4, target, target.add(0.0D, 34.0D, 0.0D), 32.0F, 28, 2600);
         this.castSound(1.0F);
      }

      if (this.tick == 216) {
         this.boss.animate(25);
      }

   }

   public boolean recovering() {
      return this.tick >= 222;
   }
}
