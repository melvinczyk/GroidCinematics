// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RancorStormHandler {
   private static final Map<UUID, RancorStormHandler.State> STATES = new HashMap();

   private RancorStormHandler() {
   }

   public static void tickPersistent(PaimonEntity boss) {
      if (boss.isAlive() && boss.state().fighting()) {
         LivingEntity target = boss.getTarget();
         if (target != null && target.isAlive()) {
            RancorStormHandler.State state = (RancorStormHandler.State)STATES.computeIfAbsent(boss.getUUID(), (ignored) -> new RancorStormHandler.State(300 + boss.getRandom().nextInt(220)));
            state.tick(boss, target);
         } else {
            clearPersistent(boss);
         }
      } else {
         clearPersistent(boss);
      }
   }

   public static void clearPersistent(PaimonEntity boss) {
      RancorStormHandler.State state = (RancorStormHandler.State)STATES.remove(boss.getUUID());
      if (state != null) {
         state.clear(boss);
      }

   }

   private static double hash01(long value) {
      long x = value + -7046029254386353131L;
      x = (x ^ x >>> 30) * -4658895280553007687L;
      x = (x ^ x >>> 27) * -7723592293110705685L;
      x ^= x >>> 31;
      return (double)(x >>> 11) * (double)1.110223E-16F;
   }

   private static final class Skull {
      private final int serial;
      private final int life;
      private final float radius;
      private final float damage;
      private final int fx;
      private final boolean phaseTwo;
      private Vec3 position;
      private Vec3 velocity;
      private Vec3 aim;
      private int age;

      private Skull(int serial, Vec3 position, Vec3 velocity, Vec3 aim, int life, float radius, float damage, int fx, boolean phaseTwo) {
         this.serial = serial;
         this.position = position;
         this.velocity = velocity;
         this.aim = aim;
         this.life = life;
         this.radius = radius;
         this.damage = damage;
         this.fx = fx;
         this.phaseTwo = phaseTwo;
      }
   }

   private static final class State {
      private final List<RancorStormHandler.Skull> skulls = new ArrayList();
      private int cooldown;
      private int stormTicks;
      private int spawnCooldown;
      private int stormFx = -1;
      private int serial;
      private boolean phaseTwo;
      private Vec3 center = Vec3.ZERO;

      private State(int cooldown) {
         this.cooldown = cooldown;
      }

      private void tick(PaimonEntity boss, LivingEntity target) {
         if (this.stormTicks <= 0) {
            if (this.cooldown > 0) {
               --this.cooldown;
               return;
            }

            this.start(boss, target);
         }

         this.phaseTwo = boss.secondPhase();
         --this.stormTicks;
         this.center = this.center.lerp(PaimonHitboxes.ground(boss, target.position()), this.phaseTwo ? 0.055D : 0.04D);
         if (this.stormFx >= 0 && (this.stormTicks & 3) == 0) {
            boss.effects().move(this.stormFx, this.center.add(0.0D, this.phaseTwo ? 7.5D : 6.0D, 0.0D), this.center);
         }

         if (this.spawnCooldown > 0) {
            --this.spawnCooldown;
         }

         int cap = this.phaseTwo ? 32 : 24;
         if (this.spawnCooldown <= 0 && this.stormTicks > 30 && this.skulls.size() < cap) {
            this.spawnWave(boss, target);
            this.spawnCooldown = this.phaseTwo ? 7 + boss.getRandom().nextInt(4) : 10 + boss.getRandom().nextInt(5);
         }

         if (this.stormTicks > 0 && this.stormTicks % 46 == 0) {
            boss.level().playSound((Player)null, boss.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, this.phaseTwo ? 1.55F : 1.2F, this.phaseTwo ? 0.54F : 0.66F);
         }

         Iterator<RancorStormHandler.Skull> iterator = this.skulls.iterator();

         while(iterator.hasNext()) {
            if (this.updateSkull(boss, target, (RancorStormHandler.Skull)iterator.next())) {
               iterator.remove();
            }
         }

         if (this.stormTicks <= 0) {
            if (this.stormFx >= 0) {
               boss.effects().remove(this.stormFx);
               this.stormFx = -1;
            }

            this.clearSkulls(boss);
            this.cooldown = this.phaseTwo ? 760 + boss.getRandom().nextInt(360) : 980 + boss.getRandom().nextInt(420);
         }

      }

      private void start(PaimonEntity boss, LivingEntity target) {
         this.phaseTwo = boss.secondPhase();
         this.stormTicks = this.phaseTwo ? 520 + boss.getRandom().nextInt(81) : 420 + boss.getRandom().nextInt(81);
         this.spawnCooldown = this.phaseTwo ? 16 : 22;
         this.center = PaimonHitboxes.ground(boss, target.position());
         this.clearSkulls(boss);
         this.stormFx = boss.effects().add(MoveId.FUNERAL_CONSTELLATION, 4, this.center.add(0.0D, this.phaseTwo ? 7.5D : 6.0D, 0.0D), this.center, this.phaseTwo ? 38.0F : 32.0F, this.stormTicks, 5100 + boss.getRandom().nextInt(5000));
         boss.level().playSound((Player)null, boss.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, this.phaseTwo ? 3.1F : 2.6F, this.phaseTwo ? 0.53F : 0.64F);
         boss.level().playSound((Player)null, boss.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, this.phaseTwo ? 2.1F : 1.7F, this.phaseTwo ? 0.7F : 0.8F);
      }

      private void spawnWave(PaimonEntity boss, LivingEntity target) {
         int count = this.phaseTwo ? 1 + (boss.getRandom().nextFloat() < 0.42F ? 1 : 0) : 1 + (boss.getRandom().nextFloat() < 0.16F ? 1 : 0);

         for(int i = 0; i < count; ++i) {
            if (this.skulls.size() >= (this.phaseTwo ? 32 : 24)) {
               return;
            }

            Vec3 playerLead = target.position().add(target.getDeltaMovement().scale(this.phaseTwo ? 1.8D : 1.4D));
            double angle = boss.getRandom().nextDouble() * Math.PI * 2.0D;
            double spawnRadius = this.phaseTwo ? 31.0D + boss.getRandom().nextDouble() * 17.0D : 25.0D + boss.getRandom().nextDouble() * 15.0D;
            double height = this.phaseTwo ? 21.0D + boss.getRandom().nextDouble() * 12.0D : 18.0D + boss.getRandom().nextDouble() * 10.0D;
            Vec3 spawn = playerLead.add(Math.cos(angle) * spawnRadius, height, Math.sin(angle) * spawnRadius);
            Vec3 aimOffset = new Vec3((boss.getRandom().nextDouble() - 0.5D) * (this.phaseTwo ? 7.0D : 9.0D), 0.0D, (boss.getRandom().nextDouble() - 0.5D) * (this.phaseTwo ? 7.0D : 9.0D));
            Vec3 aim = PaimonHitboxes.ground(boss, playerLead.add(aimOffset)).add(0.0D, 0.85D, 0.0D);
            Vec3 direction = aim.subtract(spawn);
            if (direction.lengthSqr() < 1.0E-8D) {
               direction = new Vec3(0.0D, -1.0D, 0.0D);
            }

            int life = this.phaseTwo ? 112 + boss.getRandom().nextInt(30) : 122 + boss.getRandom().nextInt(32);
            float radius = this.phaseTwo ? 2.25F : 1.9F;
            float damage = this.phaseTwo ? 9.5F : 7.0F;
            int fx = boss.effects().add(MoveId.FUNERAL_CONSTELLATION, 3, spawn, aim, this.phaseTwo ? 1.3F : 1.1F, life, 7200 + this.serial * 23 + boss.getId());
            this.skulls.add(new RancorStormHandler.Skull(this.serial++, spawn, direction.normalize().scale(this.phaseTwo ? 0.34D : 0.31D), aim, life, radius, damage, fx, this.phaseTwo));
         }

      }

      private boolean updateSkull(PaimonEntity boss, LivingEntity target, RancorStormHandler.Skull skull) {
         ++skull.age;
         if (skull.age < skull.life - 12) {
            Vec3 targetLead = target.position().add(target.getDeltaMovement().scale(skull.phaseTwo ? 1.85D : 1.45D));
            double wanderAngle = RancorStormHandler.hash01((long)skull.serial * 73L + (long)skull.age * 19L) * Math.PI * 2.0D;
            double wanderRadius = skull.phaseTwo ? 2.8D : 3.8D;
            Vec3 desiredAim = PaimonHitboxes.ground(boss, targetLead.add(Math.cos(wanderAngle) * wanderRadius, 0.0D, Math.sin(wanderAngle) * wanderRadius)).add(0.0D, 0.85D, 0.0D);
            skull.aim = skull.aim.lerp(desiredAim, skull.phaseTwo ? 0.04D : 0.028D);
         }

         Vec3 desired = skull.aim.subtract(skull.position);
         Vec3 currentDir = skull.velocity.lengthSqr() < 1.0E-8D ? new Vec3(0.0D, -1.0D, 0.0D) : skull.velocity.normalize();
         Vec3 wantedDir = desired.lengthSqr() < 1.0E-8D ? currentDir : desired.normalize();
         double turn = skull.phaseTwo ? 0.046D : 0.034D;
         Vec3 direction = currentDir.scale(1.0D - turn).add(wantedDir.scale(turn));
         if (direction.lengthSqr() < 1.0E-8D) {
            direction = wantedDir;
         }

         double speed = Math.min(skull.phaseTwo ? 0.58D : 0.52D, skull.velocity.length() + 0.006D);
         skull.velocity = direction.normalize().scale(speed);
         skull.position = skull.position.add(skull.velocity);
         if (skull.fx >= 0 && (skull.age & 1) == 0) {
            boss.effects().move(skull.fx, skull.position, skull.aim);
         }

         Vec3 targetCenter = target.position().add(0.0D, (double)target.getBbHeight() * 0.45D, 0.0D);
         double contact = skull.phaseTwo ? 1.2D : 1.05D;
         if (skull.age > 12 && targetCenter.distanceToSqr(skull.position) <= contact * contact) {
            this.explode(boss, skull, skull.position);
            return true;
         } else if (skull.age >= skull.life) {
            this.explode(boss, skull, skull.position);
            return true;
         } else {
            return false;
         }
      }

      private void explode(PaimonEntity boss, RancorStormHandler.Skull skull, Vec3 center) {
         PaimonBlockBreaking.burst(boss, center, (double)skull.radius);
         if (skull.fx >= 0) {
            boss.effects().remove(skull.fx);
         }

         AABB box = (new AABB(center, center)).inflate((double)skull.radius, (double)skull.radius, (double)skull.radius);
         double radiusSq = (double)(skull.radius * skull.radius);

         for(LivingEntity entity : boss.level().getEntitiesOfClass(LivingEntity.class, box, PaimonHitboxes::enemy)) {
            Vec3 sample = entity.position().add(0.0D, (double)entity.getBbHeight() * 0.45D, 0.0D);
            if (!(sample.distanceToSqr(center) > radiusSq) && entity.hurt(boss.damageSources().mobAttack(boss), skull.damage)) {
               Vec3 push = entity.position().subtract(center);
               Vec3 flat = new Vec3(push.x, 0.0D, push.z);
               if (flat.lengthSqr() < 1.0E-8D) {
                  flat = new Vec3(1.0D, 0.0D, 0.0D);
               }

               flat = flat.normalize().scale(skull.phaseTwo ? 0.46D : 0.36D);
               entity.push(flat.x, skull.phaseTwo ? 0.16D : 0.12D, flat.z);
            }
         }

         boss.effects().add(MoveId.FUNERAL_CONSTELLATION, 2, center, center.add(0.0D, skull.phaseTwo ? 2.8D : 2.3D, 0.0D), skull.radius, skull.phaseTwo ? 24 : 22, 11000 + skull.serial * 31 + boss.getId());
         boss.level().playSound((Player)null, boss.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, skull.phaseTwo ? 1.15F : 0.95F, skull.phaseTwo ? 0.78F : 0.9F);
      }

      private void clear(PaimonEntity boss) {
         if (this.stormFx >= 0) {
            boss.effects().remove(this.stormFx);
            this.stormFx = -1;
         }

         this.clearSkulls(boss);
         this.stormTicks = 0;
      }

      private void clearSkulls(PaimonEntity boss) {
         for(RancorStormHandler.Skull skull : this.skulls) {
            if (skull.fx >= 0) {
               boss.effects().remove(skull.fx);
            }
         }

         this.skulls.clear();
      }
   }
}
