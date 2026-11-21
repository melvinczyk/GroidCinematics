package com.groid.cinematics.added.antarchy.lib.time;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: ours, standing in for Anthology's time-dilation field. A dome of {@code radius} round its position for {@code duration} ticks: the living inside
 * (not its owner) get Slowness and Mining Fatigue as strong as the field's rate is low, projectiles inside slow toward that rate. It follows the entity it is
 * attached to (the black hole) or its owner (the Queen's chronosphere). Server only; the shell shows as reverse-portal particles.
 */
public class TimeDilationFieldEntity extends Entity {
   private double radius = 8.0D;
   private double rate = 0.2D;
   private int duration = 100;
   private @Nullable UUID ownerId;
   private boolean visual = true;
   private @Nullable Entity attached;
   private boolean ownerAnchored;

   public TimeDilationFieldEntity(EntityType<? extends TimeDilationFieldEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   void configure(double radius, double rate, int duration, @Nullable UUID ownerId, boolean visual) {
      this.radius = radius;
      this.rate = Mth.clamp(rate, 0.05D, 1.0D);
      this.duration = duration;
      this.ownerId = ownerId;
      this.visual = visual;
   }

   public void setFieldRadius(double radius) {
      this.radius = radius;
   }

   public void attachTo(Entity entity) {
      this.attached = entity;
   }

   public void configureOwnerAnchored(Entity owner) {
      this.attached = owner;
      this.ownerAnchored = true;
   }

   protected void defineSynchedData() {
   }

   public void tick() {
      super.tick();
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.tickCount > this.duration || this.attached != null && !this.attached.isAlive()) {
         this.discard();
         return;
      }
      if (this.attached != null) {
         Vec3 p = this.ownerAnchored ? this.attached.position() : this.position();
         this.setPos(p.x, p.y, p.z);
      }
      double r2 = this.radius * this.radius;
      AABB box = this.getBoundingBox().inflate(this.radius);
      int amp = Mth.clamp((int)Math.round((1.0D - this.rate) * 5.0D) - 1, 0, 4);
      for (Entity e : level.getEntities(this, box, e -> e.distanceToSqr(this) <= r2)) {
         if (this.ownerId != null && this.ownerId.equals(e.getUUID()) || e instanceof TimeDilationFieldEntity) {
            continue;
         }
         if (e instanceof LivingEntity living) {
            if (living instanceof Player p && (p.isCreative() || p.isSpectator())) {
               continue;
            }
            if (this.tickCount % 10 == 0) {
               living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, amp, false, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 20, amp, false, false, true));
            }
         } else if (e instanceof Projectile proj) {
            Vec3 v = proj.getDeltaMovement();
            double slowest = 0.12D;
            if (v.lengthSqr() > slowest * slowest) {
               proj.setDeltaMovement(v.scale(Mth.lerp(this.rate, 0.85D, 1.0D)));
               proj.hurtMarked = true;
            }
         }
      }
      if (this.visual && this.tickCount % 4 == 0) {
         for (int i = 0; i < 24; i++) {
            double u = this.random.nextDouble() * Math.PI * 2.0D;
            double v = Math.acos(2.0D * this.random.nextDouble() - 1.0D);
            double x = Math.sin(v) * Math.cos(u) * this.radius;
            double y = Math.abs(Math.cos(v)) * this.radius;
            double z = Math.sin(v) * Math.sin(u) * this.radius;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX() + x, this.getY() + y, this.getZ() + z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.discard();   // a field never outlives a reload: its owner re-makes it
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return new ClientboundAddEntityPacket(this);
   }
}
