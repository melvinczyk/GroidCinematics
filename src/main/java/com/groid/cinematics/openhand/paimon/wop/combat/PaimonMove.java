// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class PaimonMove {
   protected final PaimonEntity boss;
   protected final MoveId id;
   protected int tick;
   protected int duration;
   protected int seed;
   protected Vec3 origin = Vec3.ZERO;
   protected Vec3 direction = new Vec3(0.0D, 0.0D, 1.0D);
   protected Vec3 aim = Vec3.ZERO;
   protected final Set<UUID> hit = new HashSet();

   protected PaimonMove(PaimonEntity boss, MoveId id) {
      this.boss = boss;
      this.id = id;
      this.duration = id.duration;
   }

   public final void start() {
      this.origin = this.boss.position();
      this.aim = this.targetPosition();
      this.direction = PaimonHitboxes.flat(this.aim.subtract(this.origin));
      this.seed = this.boss.getRandom().nextInt();
      this.boss.face(this.direction);
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.begin();
   }

   protected void begin() {
      this.boss.animate(5);
   }

   protected abstract void update();

   public final boolean advance() {
      this.update();
      ++this.tick;
      return this.tick >= this.duration;
   }

   public void finish() {
      this.boss.setFireball(false);
      this.boss.setNoGravity(false);
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.animate(0);
   }

   public void cancel() {
      this.finish();
   }

   public boolean recovering() {
      return this.tick >= Math.max(0, this.duration - 18);
   }

   public boolean intercept(LivingEntity attacker, float amount) {
      return false;
   }

   public MoveId id() {
      return this.id;
   }

   protected LivingEntity target() {
      return this.boss.getTarget();
   }

   protected Vec3 targetPosition() {
      LivingEntity target = this.target();
      return target != null ? target.position() : this.boss.position().add(this.boss.getLookAngle().scale(8.0D));
   }

   protected Vec3 targetCenter() {
      LivingEntity target = this.target();
      return target == null ? this.targetPosition().add(0.0D, 1.0D, 0.0D) : target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
   }

   protected Vec3 predictedTarget(double ticksAhead) {
      LivingEntity target = this.target();
      if (target == null) {
         return this.targetPosition();
      } else {
         Vec3 velocity = target.getDeltaMovement();
         double scale = Mth.clamp(ticksAhead, 0.0D, 12.0D);
         return target.position().add(velocity.x * scale, Mth.clamp(velocity.y * scale * 0.32D, -2.0D, 2.0D), velocity.z * scale);
      }
   }

   protected void lockAim() {
      this.aim = this.targetPosition();
      this.direction = PaimonHitboxes.flat(this.aim.subtract(this.boss.position()));
      this.boss.face(this.direction);
   }

   protected void lockPredictiveAim(double ticksAhead) {
      this.aim = this.predictedTarget(ticksAhead);
      this.direction = PaimonHitboxes.flat(this.aim.subtract(this.boss.position()));
      this.boss.face(this.direction);
   }

   protected Vec3 ground(Vec3 wanted) {
      return PaimonHitboxes.ground(this.boss, wanted);
   }

   protected Vec3 right() {
      return PaimonHitboxes.rotate(this.direction, (Math.PI / 2D));
   }

   protected Vec3 pointAround(Vec3 center, double radius, double angleRadians) {
      return this.ground(center.add(Math.cos(angleRadians) * radius, 0.0D, Math.sin(angleRadians) * radius));
   }

   protected Vec3 pointAroundTarget(double radius, double angleRadians) {
      return this.pointAround(this.targetPosition(), radius, angleRadians);
   }

   protected Vec3 commitToward(Vec3 destination, double maxHorizontalStep, double maxVerticalStep) {
      Vec3 old = this.boss.position();
      Vec3 delta = destination.subtract(old);
      Vec3 horizontal = new Vec3(delta.x, 0.0D, delta.z);
      double horizontalLength = horizontal.length();
      if (horizontalLength > maxHorizontalStep && horizontalLength > 1.0E-8D) {
         horizontal = horizontal.scale(maxHorizontalStep / horizontalLength);
      }

      double y = Mth.clamp(delta.y, -maxVerticalStep, maxVerticalStep);
      this.boss.move(MoverType.SELF, new Vec3(horizontal.x, y, horizontal.z));
      return old;
   }

   protected Vec3 commitDirection(Vec3 wantedDirection, double horizontalStep, double yStep) {
      Vec3 flat = PaimonHitboxes.flat(wantedDirection);
      Vec3 old = this.boss.position();
      this.boss.move(MoverType.SELF, new Vec3(flat.x * horizontalStep, yStep, flat.z * horizontalStep));
      return old;
   }

   protected int fx(int cue, Vec3 start, Vec3 end, float radius, int ticks) {
      if (cue == 5) {
         WopAudio.at(this.boss, "rush", start, 0.55F, 1.0F, 8);
      }

      if (cue == 2) {
         WopAudio.at(this.boss, "impact", start, 0.55F, 1.0F, 3);
      }

      return this.boss.effects().add(this.id, cue, start, end, radius, ticks, this.seed);
   }

   protected int fx(int cue, Vec3 start, Vec3 end, float radius, int ticks, int salt) {
      if (cue == 5) {
         WopAudio.at(this.boss, "rush", start, 0.55F, 1.0F, 8);
      }

      if (cue == 2) {
         WopAudio.at(this.boss, "impact", start, 0.55F, 1.0F, 3);
      }

      return this.boss.effects().add(this.id, cue, start, end, radius, ticks, this.seed ^ salt * 73244475);
   }

   /** GROID: an effect drawn with another working's look (a new working of ours reusing his visuals). */
   protected int fxAs(MoveId look, int cue, Vec3 start, Vec3 end, float radius, int ticks, int salt) {
      return this.boss.effects().add(look, cue, start, end, radius, ticks, this.seed ^ salt * 73244475);
   }

   /** GROID: an effect with another working's look and an exact seed (some of his looks key a variant off the seed: the black sun's 9100/9200/9300). */
   protected int fxSeed(MoveId look, int cue, Vec3 start, Vec3 end, float radius, int ticks, int seed) {
      return this.boss.effects().add(look, cue, start, end, radius, ticks, seed);
   }

   protected void impact(Vec3 at, float radius, boolean heavy) {
      WopAudio.impact(this.boss, at);
      this.fx(2, at, at, radius, 14);
      AzazelCompat.impact(this.boss.server(), at, heavy);
      AzazelCompat.play(this.boss.server(), at, "stomp", SoundEvents.GENERIC_EXPLODE, heavy ? 1.25F : 0.72F, heavy ? 0.68F : 1.08F);
   }

   protected void swipeSound() {
      AzazelCompat.play(this.boss.server(), this.boss.position(), "swing1", SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.84F);
   }

   protected void castSound(float pitch) {
      WopAudio.cast(this.boss, pitch);
      AzazelCompat.play(this.boss.server(), this.boss.position(), "fire_charge", SoundEvents.BEACON_POWER_SELECT, 0.82F, pitch);
   }

   protected void clearHit() {
      this.hit.clear();
   }

   protected void arc(double radius, double halfAngleRadians, float damage) {
      PaimonHitboxes.arc(this.boss, this.boss.position(), this.direction, radius, halfAngleRadians, damage, this.hit);
   }

   protected void burst(Vec3 center, double radius, float damage) {
      PaimonHitboxes.burst(this.boss, center, radius, damage, this.hit);
   }

   protected void capsule(Vec3 from, Vec3 to, double radius, float damage) {
      PaimonHitboxes.capsule(this.boss, from, to, radius, damage, this.hit, true);
   }

   protected void beamStrike(Vec3 from, Vec3 to, double radius, float damage) {
      this.clearHit();
      this.capsule(from, to, radius, damage);
   }

   protected List<Player> players(double radius) {
      return new ArrayList(this.boss.level().getEntitiesOfClass(Player.class, this.boss.getBoundingBox().inflate(radius), PaimonHitboxes::enemy));
   }

   protected void pull(Vec3 center, double radius, double strength, double vertical) {
      AABB bounds = (new AABB(center, center)).inflate(radius);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, PaimonHitboxes::enemy)) {
         Vec3 delta = center.subtract(player.position());
         double distance = Math.max(0.8D, delta.length());
         if (!(distance > radius)) {
            double falloff = 1.0D - distance / radius;
            Vec3 velocity = delta.normalize().scale(strength * (0.35D + falloff * 0.65D));
            player.setDeltaMovement(player.getDeltaMovement().scale(0.72D).add(velocity.x, vertical * (0.25D + falloff * 0.75D), velocity.z));
            player.hurtMarked = true;
         }
      }

   }

   protected void launch(Vec3 center, double radius, double yVelocity) {
      AABB bounds = (new AABB(center, center)).inflate(radius);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, PaimonHitboxes::enemy)) {
         player.setDeltaMovement(player.getDeltaMovement().x, Math.max(player.getDeltaMovement().y, yVelocity), player.getDeltaMovement().z);
         player.hurtMarked = true;
      }

   }

   protected void ringDamage(Vec3 center, double ringRadius, double thickness, float damage) {
      PaimonBlockBreaking.ring(this.boss, center, ringRadius, thickness);
      double outer = ringRadius + thickness;
      double inner = Math.max(0.0D, ringRadius - thickness);
      PaimonHitboxes.strike(this.boss, (new AABB(center, center)).inflate(outer + 1.0D, 3.2D, outer + 1.0D), (player) -> {
         Vec3 delta = player.position().subtract(center);
         double d = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
         return d >= inner && d <= outer + (double)player.getBbWidth() * 0.5D && PaimonHitboxes.visible(this.boss, center.add(0.0D, 1.0D, 0.0D), player.getBoundingBox().getCenter());
      }, damage, this.hit, true);
   }

   protected void pushOut(Vec3 center, double radius, double strength, double vertical) {
      AABB bounds = (new AABB(center, center)).inflate(radius);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, PaimonHitboxes::enemy)) {
         Vec3 away = player.position().subtract(center);
         away = new Vec3(away.x, 0.0D, away.z);
         if (away.lengthSqr() < 1.0E-6D) {
            away = this.direction;
         }

         double distance = Math.max(0.1D, away.length());
         if (!(distance > radius)) {
            Vec3 impulse = away.normalize().scale(strength * (1.0D - distance / radius * 0.35D));
            player.setDeltaMovement(player.getDeltaMovement().scale(0.75D).add(impulse.x, vertical, impulse.z));
            player.hurtMarked = true;
         }
      }

   }

   protected void standingJudgment(Vec3 center, double radius, float fractionOfMaxHealth, float minimumDamage) {
      AABB bounds = (new AABB(center, center)).inflate(radius, 6.0D, radius);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, PaimonHitboxes::enemy)) {
         Vec3 flat = new Vec3(player.getX() - center.x, 0.0D, player.getZ() - center.z);
         if (!(flat.lengthSqr() > radius * radius) && !player.isShiftKeyDown()) {
            float damage = Math.max(minimumDamage, player.getMaxHealth() * fractionOfMaxHealth);
            player.hurt(this.boss.damageSources().mobAttack(this.boss), damage);
         }
      }

   }
}
