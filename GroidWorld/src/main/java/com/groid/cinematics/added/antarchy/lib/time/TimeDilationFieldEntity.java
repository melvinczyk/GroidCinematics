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
 * (not its owner) move, swing and mine at about the field's rate and fall slowly, projectiles inside slow toward that rate. It follows the entity it is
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

   private static final UUID SLOW_MOVE = UUID.nameUUIDFromBytes("groidcinematics:time_field_move".getBytes(java.nio.charset.StandardCharsets.UTF_8));
   private static final UUID SLOW_SWING = UUID.nameUUIDFromBytes("groidcinematics:time_field_swing".getBytes(java.nio.charset.StandardCharsets.UTF_8));
   private final java.util.Set<LivingEntity> slowed = new java.util.HashSet<>();

   private Vec3 dialSpot(ServerLevel level) {
      net.minecraft.core.BlockPos.MutableBlockPos m = net.minecraft.core.BlockPos.containing(this.getX(), this.getY() + 2, this.getZ()).mutable();
      for (int i = 0; i < 40 && level.getBlockState(m).getCollisionShape(level, m).isEmpty(); i++) m.move(0, -1, 0);
      return new Vec3(this.getX(), m.getY() + 1.05D, this.getZ());
   }

   private void slow(LivingEntity living) {
      if (!this.slowed.add(living)) return;
      double cut = -(1.0D - this.rate) * 0.75D;
      for (var pair : java.util.List.of(java.util.Map.entry(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, SLOW_MOVE),
            java.util.Map.entry(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, SLOW_SWING))) {
         var inst = living.getAttribute(pair.getKey());
         if (inst != null && inst.getModifier(pair.getValue()) == null)
            inst.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(pair.getValue(), "time field", cut,
                  net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
      }
   }

   private static void release(LivingEntity living) {
      var move = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
      if (move != null) move.removeModifier(SLOW_MOVE);
      var swing = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
      if (swing != null) swing.removeModifier(SLOW_SWING);
   }

   @Override
   public void remove(RemovalReason reason) {
      this.slowed.forEach(TimeDilationFieldEntity::release);
      this.slowed.clear();
      super.remove(reason);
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
      if (this.visual && this.tickCount == 1) {
         // GROID: the field's face on the ground: a modelled dial under it (tools/gen_antarchy_fx.py, queen_chronosphere), following it
         float size = (float)(Math.min(this.radius, 15.0D) / 3.0D);
         com.groid.cinematics.added.antarchy.fx.AntarchyProp.spawn(level, "queen_chronosphere", this.dialSpot(level), 0, 0, size, Math.max(20, this.duration), null)
               .play("rise>~tick").fade(12).tick(p -> {
                  if (this.isRemoved()) p.discard();
                  else if (this.attached != null) p.setPos(this.dialSpot(level));
               });
      }
      double r2 = this.radius * this.radius;
      AABB box = this.getBoundingBox().inflate(this.radius);
      int amp = Mth.clamp((int)Math.round((1.0D - this.rate) * 5.0D) - 1, 0, 4);
      java.util.Set<LivingEntity> seen = new java.util.HashSet<>();
      for (Entity e : level.getEntities(this, box, e -> e.distanceToSqr(this) <= r2)) {
         if (this.ownerId != null && this.ownerId.equals(e.getUUID()) || e instanceof TimeDilationFieldEntity) {
            continue;
         }
         if (e instanceof LivingEntity living) {
            if (living instanceof Player p && (p.isCreative() || p.isSpectator())) {
               continue;
            }
            // slowed time, not a slowness potion: walking, swinging and mining all run at the field's rate (attribute modifiers that go when it
            // leaves or the field ends), a fall inside it is a slow fall, and what is thrown about inside it (mobs) drifts
            this.slow(living);
            seen.add(living);
            if (this.tickCount % 10 == 0) {
               living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 20, amp, false, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false, true));
            }
            if (!(living instanceof Player) && !living.onGround()) {
               living.setDeltaMovement(living.getDeltaMovement().scale(Mth.lerp(this.rate, 0.8D, 1.0D)));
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
      for (java.util.Iterator<LivingEntity> it = this.slowed.iterator(); it.hasNext(); ) {
         LivingEntity l = it.next();
         if (!seen.contains(l)) {
            release(l);
            it.remove();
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
