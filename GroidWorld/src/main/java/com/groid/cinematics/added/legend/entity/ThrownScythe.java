package com.groid.cinematics.added.legend.entity;

import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector3f;

public final class ThrownScythe {
   private static final int MAX_AGE = 120;
   private static final double HIT_RADIUS = 1.5D;
   private static final int PATCH_LIFE = 60;
   private static final int PATCH_EVERY = 3;
   private final ServerLevel level;
   private final LivingEntity owner;
   private final DisplayFx fx;
   private final List<DisplayFx.Handle> blades;
   private final ItemStack look;
   private final float scale;
   private final Vec3 anchor;
   private final float damage;
   private final boolean fireTrail;
   private final Predicate<LivingEntity> canHit;
   private final Set<Integer> hitOut = new HashSet();
   private final Set<Integer> hitBack = new HashSet();
   private final List<ThrownScythe.FirePatch> patches = new ArrayList();
   private Vec3 pos;
   private final Vec3 outDir;
   private final double outDistance;
   private double speed;
   private double travelled;
   private boolean returning;
   private boolean caught;
   private float spin;
   private int age;

   private ThrownScythe(ServerLevel level, LivingEntity owner, DisplayFx fx, List<DisplayFx.Handle> blades, ItemStack look, float scale, Vec3 start, Vec3 outDir, double outDistance, double speed, float damage, boolean fireTrail, Predicate<LivingEntity> canHit) {
      this.level = level;
      this.owner = owner;
      this.fx = fx;
      this.blades = blades;
      this.look = look;
      this.scale = scale;
      this.anchor = start;
      this.pos = start;
      this.outDir = outDir;
      this.outDistance = outDistance;
      this.speed = speed;
      this.damage = damage;
      this.fireTrail = fireTrail;
      this.canHit = canHit;
   }

   public static ThrownScythe launch(ServerLevel level, LivingEntity owner, ItemStack look, float scale, int bladeCount, Vec3 start, Vec3 target, double maxDistance, double speed, float damage, boolean fireTrail, Predicate<LivingEntity> canHit) {
      Vec3 delta = target.subtract(start);
      Vec3 dir = delta.lengthSqr() < 1.0E-4D ? owner.getLookAngle() : delta.normalize();
      double distance = Mth.clamp(delta.length() + 3.0D, 6.0D, maxDistance);
      DisplayFx fx = new DisplayFx(level);
      List<DisplayFx.Handle> blades = new ArrayList();

      for(int i = 0; i < Math.max(1, bladeCount); ++i) {
         DisplayFx.Handle blade = fx.item(look, start, bladePose(Vec3.ZERO, (float)i * 360.0F / (float)bladeCount, 0.0F)).forever();
         if (blade.alive()) {
            blades.add(blade);
         }
      }

      if (blades.isEmpty()) {
         return null;
      } else {
         level.playSound((Player)null, owner.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.3F, 0.6F);
         level.playSound((Player)null, owner.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.5F);
         return new ThrownScythe(level, owner, fx, blades, look, scale, start, dir, distance, speed, damage, fireTrail, canHit);
      }
   }

   public boolean isCaught() {
      return this.caught;
   }

   public boolean tick() {
      this.tickPatches();
      this.fx.tick();
      if (this.caught) {
         return this.patches.isEmpty() && this.fx.isEmpty();
      } else {
         ++this.age;
         if (((DisplayFx.Handle)this.blades.get(0)).alive() && this.owner.isAlive() && this.age <= 120) {
            Vec3 previous = this.pos;
            if (!this.returning) {
               Vec3 next = this.pos.add(this.outDir.scale(this.speed));
               HitResult wall = this.level.clip(new ClipContext(this.pos, next, Block.COLLIDER, Fluid.NONE, this.owner));
               if (wall.getType() != Type.MISS) {
                  next = wall.getLocation().subtract(this.outDir.scale(0.3D));
                  this.level.playSound((Player)null, BlockPos.containing(next), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.6F);
                  this.level.sendParticles(ParticleTypes.CRIT, next.x, next.y, next.z, 12, 0.2D, 0.2D, 0.2D, 0.2D);
                  this.returning = true;
               }

               this.travelled += next.subtract(this.pos).length();
               this.pos = next;
               if (this.travelled >= this.outDistance) {
                  this.returning = true;
               }
            } else {
               Vec3 hand = this.owner.position().add(0.0D, (double)this.owner.getBbHeight() * 0.6D, 0.0D);
               Vec3 toHand = hand.subtract(this.pos);
               this.speed = Math.min(this.speed + 0.05D, 1.8D);
               if (toHand.length() <= this.speed + 0.4D) {
                  this.catchIt();
                  return this.patches.isEmpty() && this.fx.isEmpty();
               }

               this.pos = this.pos.add(toHand.normalize().scale(this.speed));
            }

            float grow = Math.min(1.0F, (float)this.age / 4.0F) * this.scale;
            this.spin = Mth.wrapDegrees(this.spin + 42.0F);

            for(int i = 0; i < this.blades.size(); ++i) {
               ((DisplayFx.Handle)this.blades.get(i)).moveNow(bladePose(this.pos.subtract(this.anchor), this.spin + (float)i * 360.0F / (float)this.blades.size(), grow), 1);
            }

            if (this.age % 2 == 0) {
               this.fx.item(this.look, this.anchor, bladePose(previous.subtract(this.anchor), this.spin - 25.0F, grow * 0.9F)).key(1, bladePose(previous.subtract(this.anchor), this.spin - 70.0F, 0.0F), 5).life(7);
            }

            if (this.age % 3 == 0) {
               this.level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.5F, 1.4F + (float)(this.age % 6) * 0.05F);
            }

            this.level.sendParticles(this.fireTrail ? ParticleTypes.FLAME : ParticleTypes.CRIMSON_SPORE, this.pos.x, this.pos.y, this.pos.z, 3, 0.3D, 0.1D, 0.3D, 0.01D);
            if (this.fireTrail && this.age % 3 == 0) {
               double ground = this.groundBelow(this.pos);
               if (this.pos.y - ground < 4.0D) {
                  this.patches.add(new ThrownScythe.FirePatch(new Vec3(this.pos.x, ground, this.pos.z)));
               }
            }

            Set<Integer> hit = this.returning ? this.hitBack : this.hitOut;
            AABB sweep = (new AABB(previous, this.pos)).inflate(1.5D);

            for(LivingEntity victim : this.level.getEntitiesOfClass(LivingEntity.class, sweep, (e) -> e != this.owner && e.isAlive() && this.canHit.test(e))) {
               if (hit.add(victim.getId()) && victim.hurt(this.damageSource(), this.damage)) {
                  Vec3 push = this.returning ? this.owner.position().subtract(victim.position()) : this.outDir;
                  push = new Vec3(push.x, 0.0D, push.z);
                  if (push.lengthSqr() > 1.0E-4D) {
                     push = push.normalize().scale(0.5D);
                     victim.setDeltaMovement(push.x, 0.25D, push.z);
                     victim.hurtMarked = true;
                  }

                  if (this.fireTrail) {
                     victim.setSecondsOnFire(4);
                  }

                  this.level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + (double)victim.getBbHeight() * 0.5D, victim.getZ(), 12, 0.25D, 0.3D, 0.25D, 0.2D);
               }
            }

            return false;
         } else {
            this.catchIt();
            return this.patches.isEmpty() && this.fx.isEmpty();
         }
      }
   }

   public void discard() {
      this.fx.clear();
      this.patches.clear();
      this.caught = true;
   }

   private void catchIt() {
      this.caught = true;

      for(DisplayFx.Handle blade : this.blades) {
         blade.kill();
      }

      this.level.playSound((Player)null, this.owner.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 1.2F, 0.7F);
   }

   private DamageSource damageSource() {
      LivingEntity var2 = this.owner;
      DamageSource var10000;
      if (var2 instanceof Player player) {
         var10000 = this.level.damageSources().playerAttack(player);
      } else {
         var10000 = this.level.damageSources().mobAttack(this.owner);
      }

      return var10000;
   }

   private double groundBelow(Vec3 at) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int start = Mth.floor(at.y);

      for(int y = start; y >= start - 6; --y) {
         cursor.set(Mth.floor(at.x), y, Mth.floor(at.z));
         if (!this.level.getBlockState(cursor).getCollisionShape(this.level, cursor).isEmpty()) {
            return (double)y + 1.0D;
         }
      }

      return at.y - 10.0D;
   }

   private void tickPatches() {
      Iterator<ThrownScythe.FirePatch> iterator = this.patches.iterator();

      while(iterator.hasNext()) {
         if (((ThrownScythe.FirePatch)iterator.next()).tick()) {
            iterator.remove();
         }
      }

   }

   private static DisplayFx.Pose bladePose(Vec3 offset, float spinDeg, float scale) {
      return DisplayFx.Pose.at(new Vector3f((float)offset.x, (float)offset.y, (float)offset.z), DisplayFx.flatSpin(spinDeg), scale);
   }

   private final class FirePatch {
      private final Vec3 at;
      private int life = 60;

      FirePatch(Vec3 at) {
         this.at = at;
      }

      boolean tick() {
         --this.life;
         if (this.life % 2 == 0) {
            ThrownScythe.this.level.sendParticles(ParticleTypes.FLAME, this.at.x, this.at.y + 0.1D, this.at.z, 2, 0.35D, 0.05D, 0.35D, 0.01D);
         }

         if (this.life % 7 == 0) {
            ThrownScythe.this.level.sendParticles(ParticleTypes.SMOKE, this.at.x, this.at.y + 0.3D, this.at.z, 1, 0.3D, 0.1D, 0.3D, 0.01D);
         }

         if (this.life % 5 == 0) {
            AABB area = new AABB(this.at.x - 0.9D, this.at.y - 0.5D, this.at.z - 0.9D, this.at.x + 0.9D, this.at.y + 1.5D, this.at.z + 0.9D);

            for(LivingEntity victim : ThrownScythe.this.level.getEntitiesOfClass(LivingEntity.class, area, (e) -> e != ThrownScythe.this.owner && e.isAlive() && ThrownScythe.this.canHit.test(e))) {
               victim.setSecondsOnFire(3);
            }
         }

         return this.life <= 0;
      }
   }
}
