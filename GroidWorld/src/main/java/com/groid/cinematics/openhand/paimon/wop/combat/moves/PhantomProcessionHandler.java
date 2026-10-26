// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;

public final class PhantomProcessionHandler extends PaimonMove {
   private Vec3 start;
   private Vec3 end;

   public PhantomProcessionHandler(PaimonEntity boss) {
      super(boss, MoveId.PHANTOM_PROCESSION);
   }

   protected void begin() {
      this.boss.animate(23);
      this.castSound(0.75F);
   }

   protected void update() {
      if (this.tick == 6 || this.tick == 43 || this.tick == 80) {
         Vec3 at = this.ground(this.predictedTarget(4.0D));
         Vec3 axis = PaimonHitboxes.rotate(PaimonHitboxes.flat(at.subtract(this.boss.position())), this.tick == 43 ? (Math.PI / 2D) : (this.tick == 80 ? (Math.PI / 4D) : 0.0D));
         this.start = at.subtract(axis.scale(18.0D)).add(0.0D, 1.0D, 0.0D);
         this.end = at.add(axis.scale(18.0D)).add(0.0D, 1.0D, 0.0D);
         this.boss.effects().add(this.id, 0, this.start, this.end, 1.35F, 26, 9600);
         this.boss.face(axis);
      }

      if (this.tick == 32 || this.tick == 69 || this.tick == 106) {
         this.boss.animate(19);
         this.boss.effects().add(this.id, 1, this.start, this.end, 1.35F, 12, 9601);
         this.clearHit();
         this.capsule(this.start, this.end, 1.35D, 9.0F);
         this.swipeSound();
      }

   }
}
