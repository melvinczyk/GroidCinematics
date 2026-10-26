// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientClock;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PaimonFxCast {
   private PaimonFxS2C packet;
   private long received;
   private Vec3 previousFrom;
   private Vec3 previousTo;

   public PaimonFxCast(PaimonFxS2C packet) {
      this.update(packet);
   }

   public void update(PaimonFxS2C packet) {
      if (this.packet != null && interpolated(packet)) {
         this.previousFrom = this.from();
         this.previousTo = this.to();
      } else {
         this.previousFrom = packet.from();
         this.previousTo = packet.to();
      }

      this.packet = packet;
      this.received = PaimonClientClock.now();
   }

   private static boolean interpolated(PaimonFxS2C p) {
      return p.cue() == 3 && (p.move() == 3 || p.move() == 5 || p.move() == 6 || p.move() == 8);
   }

   private double interpolation() {
      return Math.max(0.0D, Math.min(1.0D, (double)(PaimonClientClock.now() - this.received) / 50.0D));
   }

   public PaimonFxS2C packet() {
      return this.packet;
   }

   public double age() {
      return Math.min((double)this.packet.duration(), (double)this.packet.age() + (double)(PaimonClientClock.now() - this.received) / 50.0D * this.tempo());
   }

   /** GROID: effects age at their boss's tempo (PaimonEntity#tempo), so they land with his clock. */
   private double tempo() {
      PaimonEntity boss = this.owner();
      return boss == null ? 1.0D : boss.tempo();
   }

   public boolean expired() {
      return PaimonClientClock.now() - this.received > Math.max(4000L, (long)(this.packet.duration() - this.packet.age() + 24) * 50L);
   }

   public double progress() {
      return Math.max(0.0D, Math.min(1.0D, this.age() / (double)Math.max(1, this.packet.duration())));
   }

   public float alpha() {
      return (float)Math.min(1.0D, Math.max(0.0D, ((double)this.packet.duration() - this.age()) / 3.0D));
   }

   public Vec3 from() {
      return interpolated(this.packet) ? this.previousFrom.lerp(this.packet.from(), this.interpolation()) : this.packet.from();
   }

   public Vec3 to() {
      return interpolated(this.packet) ? this.previousTo.lerp(this.packet.to(), this.interpolation()) : this.packet.to();
   }

   public float radius() {
      return this.packet.radius();
   }

   public int cue() {
      return this.packet.cue();
   }

   public int seed() {
      return this.packet.seed();
   }

   public Vec3 point() {
      return this.from().lerp(this.to(), this.progress());
   }

   public PaimonEntity owner() {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         Entity var3 = level.getEntity(this.packet.bossId());
         if (var3 instanceof PaimonEntity) {
            PaimonEntity boss = (PaimonEntity)var3;
            if (boss.getUUID().equals(this.packet.bossUuid())) {
               return boss;
            }
         }
      }

      return null;
   }

   public Vec3 bossPosition(float partial) {
      PaimonEntity boss = this.owner();
      return boss == null ? this.from() : new Vec3(boss.xOld + (boss.getX() - boss.xOld) * (double)partial, boss.yOld + (boss.getY() - boss.yOld) * (double)partial, boss.zOld + (boss.getZ() - boss.zOld) * (double)partial);
   }
}
