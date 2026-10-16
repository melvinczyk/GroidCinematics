// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonArenaS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PaimonArenaController {
   private final PaimonEntity boss;
   private int sentStage;
   private int debugStage = -1;
   private boolean domain;

   public PaimonArenaController(PaimonEntity boss) {
      this.boss = boss;
   }

   public void tick() {
      int stage = this.stage();
      if (stage == 0) {
         if (this.sentStage != 0) {
            this.end();
         }

      } else {
         if (stage != this.sentStage || this.boss.tickCount % 20 == 0) {
            this.sync();
         }

         if (this.boss.tickCount % 7 == 0) {
            AzazelCompat.arena(this.boss.server(), this.center(), this.radius(), stage, this.boss.getRandom());
         }

         if (this.boss.state().fighting() && this.boss.tickCount % 2 == 0) {
            Vec3 center = this.center();
            double radius = this.radius();

            for(Player player : this.boss.level().getEntitiesOfClass(Player.class, (new AABB(center, center)).inflate(radius + 9.0D, 8.0D, radius + 9.0D), (p) -> PaimonHitboxes.enemy(p) && this.boss.isParticipant(p.getUUID()))) {
               Vec3 delta = player.position().subtract(center);
               double distance = delta.horizontalDistance();
               if (!(distance <= radius)) {
                  Vec3 inward = PaimonHitboxes.flat(center.subtract(player.position())).scale(Math.min(0.24D, 0.08D + (distance - radius) * 0.025D));
                  player.push(inward.x, 0.018D, inward.z);
                  player.hurtMarked = true;
                  if (this.boss.tickCount % 20 == 0 && distance > radius + 2.5D) {
                     player.hurt(this.boss.damageSources().mobAttack(this.boss), stage >= 4 ? 4.0F : 2.0F);
                     AzazelCompat.boundary(this.boss.server(), player.position().add(0.0D, 0.8D, 0.0D), stage >= 4);
                  }
               }
            }

         }
      }
   }

   public void sync() {
      this.sentStage = this.stage();
      PaimonNetwork.tracking(this.boss, this.snapshot(this.sentStage != 0));
   }

   public void sync(ServerPlayer player) {
      PaimonNetwork.send(player, this.snapshot(this.stage() != 0));
   }

   public void end() {
      this.sentStage = 0;
      this.domain = false;
      PaimonNetwork.tracking(this.boss, this.snapshot(false));
   }

   public void domain(boolean value) {
      this.domain = value;
      this.sync();
   }

   public boolean domain() {
      return this.domain;
   }

   public void debug(int stage) {
      this.debugStage = Math.max(-1, Math.min(5, stage));
      this.sync();
   }

   private PaimonArenaS2C snapshot(boolean active) {
      return new PaimonArenaS2C(this.boss.level().dimension().location(), this.boss.getId(), this.boss.getUUID(), this.center(), (float)this.radius(), this.stage(), active);
   }

   public Vec3 center() {
      return this.boss.arenaCenter();
   }

   public double radius() {
      return this.stage() >= 3 ? 150.0D : 150.0D;
   }

   public int stage() {
      if (this.debugStage >= 0) {
         return this.debugStage;
      } else if (this.domain && this.boss.state().fighting()) {
         return 5;
      } else {
         byte var10000;
         switch (this.boss.state()) {
            case PHASE_ONE:
               var10000 = 1;
               break;
            case FALLING:
            case MERCY:
            case ABANDONED:
               var10000 = 2;
               break;
            case REVIVING:
               var10000 = 3;
               break;
            case PHASE_TWO:
               var10000 = 4;
               break;
            default:
               var10000 = 0;
         }

         return var10000;
      }
   }
}
