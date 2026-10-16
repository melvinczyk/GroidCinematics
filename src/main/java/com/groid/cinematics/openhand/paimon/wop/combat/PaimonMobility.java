// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

public final class PaimonMobility {
   private final PaimonEntity boss;

   public PaimonMobility(PaimonEntity boss) {
      this.boss = boss;
   }

   public Vec3 teleportReposition(Vec3 wanted, int seed) {
      Vec3 safe = PaimonHitboxes.safeGround(this.boss, wanted, seed);
      this.boss.setPos(safe.x, safe.y, safe.z);
      this.boss.setDeltaMovement(Vec3.ZERO);
      return safe;
   }

   public Vec3 teleportAir(Vec3 wanted) {
      this.boss.getNavigation().stop();
      this.boss.setPos(wanted.x, wanted.y, wanted.z);
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.setNoGravity(true);
      return wanted;
   }

   private Vec3 groundMove(Vec3 wanted, boolean burst) {
      Vec3 old = this.boss.position();
      this.boss.move(MoverType.SELF, wanted);
      Vec3 moved = this.boss.position().subtract(old);
      if (burst) {
         this.boss.effects().add(MoveId.HEAVENBREAKER_RUSH, 4, old, this.boss.position(), 0.38F, 10, this.boss.getRandom().nextInt());
         AzazelCompat.play(this.boss.server(), old, "dodge", SoundEvents.PHANTOM_FLAP, 0.82F, 1.15F);
         AzazelCompat.wings(this.boss.server(), old.add(0.0D, 1.2D, 0.0D), 4);
      }

      return moved;
   }

   private void moveTo(Vec3 wanted) {
      Vec3 delta = wanted.subtract(this.boss.position());
      this.boss.move(MoverType.SELF, delta);
      if (delta.horizontalDistanceSqr() > 1.0E-5D) {
         this.boss.face(PaimonHitboxes.flat(delta));
      }

   }
}
