// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HeavenbreakerRushHandler extends PaimonMove {
   private static final int OBELISK_COUNT = 3;
   private static final int INITIAL_DELAY = 120;
   private static final int ACTIVE_TICKS = 500;
   private static final int COOLDOWN_TICKS = 520;
   private static final int FIRST_DROP = 70;
   private static final int DROP_GAP = 80;
   private static final int DROP_COUNT = 6;
   private static final int FALL_TICKS = 64;
   private static final int REFORM_DELAY = 50;
   private static final int SHOCKWAVE_TICKS = 60;
   private static final int SHOCKWAVE_DAMAGE_INTERVAL = 4;
   private static final double CORNER_RADIUS = 24.0D;
   private static final double SKY_HEIGHT = 34.0D;
   private static final double SHOCKWAVE_RADIUS = 22.0D;
   private static final double SHOCKWAVE_WIDTH = 1.1D;
   private static final double IMPACT_RADIUS = 3.5D;
   private static final float IMPACT_DAMAGE = 10.0F;
   private static final float SHOCKWAVE_DAMAGE = 6.0F;
   private static final Map<UUID, HeavenbreakerRushHandler> PASSIVES = new ConcurrentHashMap();
   private final HeavenbreakerRushHandler.Obelisk[] obelisks = new HeavenbreakerRushHandler.Obelisk[3];
   private final List<HeavenbreakerRushHandler.Shockwave> shockwaves = new ArrayList();
   private int cooldown = 120;
   private int activeAge = -1;
   private int nextDropAge;
   private int drops;
   private int cycle;
   private Vec3 anchor = Vec3.ZERO;
   private double rotation;

   public HeavenbreakerRushHandler(PaimonEntity boss) {
      super(boss, MoveId.HEAVENBREAKER_RUSH);

      for(int i = 0; i < 3; ++i) {
         this.obelisks[i] = new HeavenbreakerRushHandler.Obelisk();
      }

   }

   public static void tickPassive(PaimonEntity boss) {
      HeavenbreakerRushHandler handler = (HeavenbreakerRushHandler)PASSIVES.get(boss.getUUID());
      if (handler != null && handler.boss != boss) {
         handler.shutdown();
         PASSIVES.remove(boss.getUUID(), handler);
         handler = null;
      }

      if (boss.isAlive() && boss.state().fighting() && boss.getTarget() != null) {
         if (handler == null) {
            handler = new HeavenbreakerRushHandler(boss);
            PASSIVES.put(boss.getUUID(), handler);
         }

         handler.tickController();
      } else {
         if (handler != null) {
            handler.shutdown();
            PASSIVES.remove(boss.getUUID(), handler);
         }

      }
   }

   public static boolean active(PaimonEntity boss) {
      HeavenbreakerRushHandler handler = (HeavenbreakerRushHandler)PASSIVES.get(boss.getUUID());
      return handler != null && handler.activeAge >= 0;
   }

   public static void clearPassive(PaimonEntity boss) {
      HeavenbreakerRushHandler handler = (HeavenbreakerRushHandler)PASSIVES.remove(boss.getUUID());
      if (handler != null) {
         handler.shutdown();
      }

   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "HeavenbreakerRushHandler");
      HeavenbreakerRushHandler handler = (HeavenbreakerRushHandler)PASSIVES.computeIfAbsent(this.boss.getUUID(), (ignored) -> this);
      handler.activateCycle();
   }

   protected void update() {
   }

   public boolean recovering() {
      return this.tick >= 1;
   }

   private void tickController() {
      this.tickFallingObelisks();
      this.tickShockwaves();
      if (this.activeAge < 0) {
         if (this.cooldown > 0) {
            --this.cooldown;
         }

         if (this.cooldown <= 0) {
            this.activateCycle();
         }

      } else {
         ++this.activeAge;

         while(this.drops < 6 && this.activeAge >= this.nextDropAge) {
            this.dropObelisk(this.drops % 3);
            ++this.drops;
            this.nextDropAge += 80;
         }

         if (this.activeAge >= 500) {
            this.endCycle();
         }

      }
   }

   private void activateCycle() {
      if (this.boss.isAlive() && this.boss.state().fighting() && this.boss.getTarget() != null) {
         this.clearObeliskEffects();
         this.shockwaves.clear();
         ++this.cycle;
         this.activeAge = 0;
         this.drops = 0;
         this.nextDropAge = 70;
         this.cooldown = 520;
         this.anchor = this.ground(this.boss.getTarget().position());
         this.rotation = this.boss.getRandom().nextDouble() * Math.PI * 2.0D;

         for(int i = 0; i < 3; ++i) {
            double angle = this.rotation + (double)i * Math.PI * 2.0D / 3.0D;
            Vec3 impact = this.ground(this.anchor.add(Math.cos(angle) * 24.0D, 0.0D, Math.sin(angle) * 24.0D));
            Vec3 sky = impact.add(0.0D, 34.0D + (double)i * 2.2D, 0.0D);
            HeavenbreakerRushHandler.Obelisk obelisk = this.obelisks[i];
            obelisk.impact = impact;
            obelisk.sky = sky;
            obelisk.falling = false;
            obelisk.impactTick = -1;
            obelisk.reformTick = -1;
            obelisk.fallEffect = -1;
            this.spawnSuspended(i);
         }

         this.castSound(0.56F);
      }
   }

   private void spawnSuspended(int index) {
      HeavenbreakerRushHandler.Obelisk obelisk = this.obelisks[index];
      if (obelisk.suspendedEffect >= 0) {
         this.boss.effects().remove(obelisk.suspendedEffect);
      }

      int remaining = this.activeAge < 0 ? 80 : Math.max(80, 500 - this.activeAge + 40);
      obelisk.suspendedEffect = this.boss.effects().add(MoveId.HEAVENBREAKER_RUSH, 4, obelisk.sky, obelisk.impact, 3.6F, remaining, 1000 + this.cycle * 100 + index);
   }

   private void dropObelisk(int index) {
      HeavenbreakerRushHandler.Obelisk obelisk = this.obelisks[index];
      if (!obelisk.falling) {
         if (obelisk.suspendedEffect >= 0) {
            this.boss.effects().remove(obelisk.suspendedEffect);
            obelisk.suspendedEffect = -1;
         }

         obelisk.falling = true;
         obelisk.reformTick = -1;
         obelisk.impactTick = this.boss.tickCount + 64;
         obelisk.fallEffect = this.boss.effects().add(MoveId.HEAVENBREAKER_RUSH, 3, obelisk.sky, obelisk.impact, 3.8F, 68, 2000 + this.cycle * 100 + this.drops);
         this.castSound(0.68F + (float)index * 0.05F);
      }
   }

   private void tickFallingObelisks() {
      for(int i = 0; i < 3; ++i) {
         HeavenbreakerRushHandler.Obelisk obelisk = this.obelisks[i];
         if (obelisk.falling && this.boss.tickCount >= obelisk.impactTick) {
            if (obelisk.fallEffect >= 0) {
               this.boss.effects().remove(obelisk.fallEffect);
               obelisk.fallEffect = -1;
            }

            obelisk.falling = false;
            this.damageGroundedImpact(obelisk.impact, 3.5D, 10.0F);
            this.shockwaves.add(new HeavenbreakerRushHandler.Shockwave(obelisk.impact, this.boss.tickCount));
            this.boss.effects().add(MoveId.HEAVENBREAKER_RUSH, 2, obelisk.impact, obelisk.impact.add(0.0D, 0.01D, 0.0D), 22.0F, 70, 3000 + this.cycle * 100 + i * 10 + this.drops);
            this.castSound(0.92F);
            if (this.activeAge >= 0 && this.activeAge < 432) {
               obelisk.reformTick = this.boss.tickCount + 50;
            } else {
               obelisk.reformTick = -1;
            }
         }

         if (!obelisk.falling && obelisk.reformTick >= 0 && this.boss.tickCount >= obelisk.reformTick) {
            obelisk.reformTick = -1;
            if (this.activeAge >= 0) {
               this.spawnSuspended(i);
            }
         }
      }

   }

   private void tickShockwaves() {
      Iterator<HeavenbreakerRushHandler.Shockwave> iterator = this.shockwaves.iterator();

      while(iterator.hasNext()) {
         HeavenbreakerRushHandler.Shockwave wave = (HeavenbreakerRushHandler.Shockwave)iterator.next();
         int age = this.boss.tickCount - wave.startTick;
         if (age > 60) {
            iterator.remove();
         } else if (age >= 2 && age % 4 == 0) {
            double progress = Math.min(1.0D, (double)age / 60.0D);
            double eased = 1.0D - Math.pow(1.0D - progress, 2.6D);
            double radius = 1.4D + 20.6D * eased;
            this.damageGroundedWave(wave, radius);
         }
      }

   }

   private void damageGroundedImpact(Vec3 center, double radius, float damage) {
      PaimonBlockBreaking.cylinder(this.boss, center, radius, center.y - 1.0D, center.y + 2.5D);
      AABB box = new AABB(center.x - radius, center.y - 1.0D, center.z - radius, center.x + radius, center.y + 2.5D, center.z + radius);

      for(LivingEntity entity : this.boss.level().getEntitiesOfClass(LivingEntity.class, box, this::canDamage)) {
         if (entity.onGround()) {
            double dx = entity.getX() - center.x;
            double dz = entity.getZ() - center.z;
            if (!(dx * dx + dz * dz > radius * radius)) {
               PaimonHitboxes.hurt(this.boss, entity, damage);
            }
         }
      }

   }

   private void damageGroundedWave(HeavenbreakerRushHandler.Shockwave wave, double radius) {
      PaimonBlockBreaking.ring(this.boss, wave.center, radius, 1.1D, wave.center.y - 1.0D, wave.center.y + 2.5D);
      double reach = radius + 1.1D + 1.5D;
      AABB box = new AABB(wave.center.x - reach, wave.center.y - 1.0D, wave.center.z - reach, wave.center.x + reach, wave.center.y + 2.5D, wave.center.z + reach);
      double inner = Math.max(0.0D, radius - 1.1D);
      double outer = radius + 1.1D;
      double innerSq = inner * inner;
      double outerSq = outer * outer;

      for(LivingEntity entity : this.boss.level().getEntitiesOfClass(LivingEntity.class, box, this::canDamage)) {
         if (entity.onGround() && !wave.hit.contains(entity.getUUID())) {
            double dx = entity.getX() - wave.center.x;
            double dz = entity.getZ() - wave.center.z;
            double distanceSq = dx * dx + dz * dz;
            if (!(distanceSq < innerSq) && !(distanceSq > outerSq) && PaimonHitboxes.hurt(this.boss, entity, 6.0F)) {
               wave.hit.add(entity.getUUID());
            }
         }
      }

   }

   private boolean canDamage(LivingEntity entity) {
      return entity != this.boss && entity.isAlive() && !entity.isSpectator();
   }

   private void endCycle() {
      this.activeAge = -1;
      this.cooldown = 520;

      for(HeavenbreakerRushHandler.Obelisk obelisk : this.obelisks) {
         if (obelisk.suspendedEffect >= 0) {
            this.boss.effects().remove(obelisk.suspendedEffect);
            obelisk.suspendedEffect = -1;
         }

         obelisk.reformTick = -1;
      }

   }

   private void clearObeliskEffects() {
      for(HeavenbreakerRushHandler.Obelisk obelisk : this.obelisks) {
         if (obelisk.suspendedEffect >= 0) {
            this.boss.effects().remove(obelisk.suspendedEffect);
         }

         if (obelisk.fallEffect >= 0) {
            this.boss.effects().remove(obelisk.fallEffect);
         }

         obelisk.suspendedEffect = -1;
         obelisk.fallEffect = -1;
         obelisk.falling = false;
         obelisk.impactTick = -1;
         obelisk.reformTick = -1;
      }

   }

   private void shutdown() {
      this.clearObeliskEffects();
      this.shockwaves.clear();
      this.activeAge = -1;
      this.cooldown = 120;
   }

   private static final class Obelisk {
      private Vec3 sky = Vec3.ZERO;
      private Vec3 impact = Vec3.ZERO;
      private int suspendedEffect = -1;
      private int fallEffect = -1;
      private int impactTick = -1;
      private int reformTick = -1;
      private boolean falling;
   }

   private static final class Shockwave {
      private final Vec3 center;
      private final int startTick;
      private final Set<UUID> hit = new HashSet();

      private Shockwave(Vec3 center, int startTick) {
         this.center = center;
         this.startTick = startTick;
      }
   }
}
