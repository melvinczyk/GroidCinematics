package com.groid.cinematics.added.legend.entity;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NaeusGraspEntity extends Mob {
   private static final EntityDataAccessor<Integer> DATA_OWNER = SynchedEntityData.defineId(NaeusGraspEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_VICTIM = SynchedEntityData.defineId(NaeusGraspEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_GRIP = SynchedEntityData.defineId(NaeusGraspEntity.class, EntityDataSerializers.BOOLEAN);
   public static final double HOLD_OFFSET = 0.8D;
   public static final double HOLD_HEIGHT = 0.95D;
   private int undriven;
   public ServerPlayer victim;
   public float angle;
   public float rootHeight;
   public int born;
   private float clench;
   private float clenchO;

   public NaeusGraspEntity(EntityType<? extends NaeusGraspEntity> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.noPhysics = true;
      this.setPersistenceRequired();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.MOVEMENT_SPEED, 0.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_OWNER, -1);
      this.entityData.define(DATA_VICTIM, -1);
      this.entityData.define(DATA_GRIP, false);
   }

   public void setOwner(Entity owner) {
      this.entityData.set(DATA_OWNER, owner.getId());
   }

   public void drive(Vec3 at) {
      this.undriven = 0;
      this.setPos(at.x, at.y, at.z);
      this.setDeltaMovement(Vec3.ZERO);
   }

   public void setVictim(ServerPlayer player, boolean grip) {
      this.victim = player;
      this.entityData.set(DATA_VICTIM, player == null ? -1 : player.getId());
      this.entityData.set(DATA_GRIP, player != null && grip);
   }

   public boolean gripping() {
      return this.entityData.get(DATA_GRIP);
   }

   public Entity owner() {
      int id = this.entityData.get(DATA_OWNER);
      return id < 0 ? null : this.level().getEntity(id);
   }

   public Entity victimEntity() {
      int id = this.entityData.get(DATA_VICTIM);
      return id < 0 ? null : this.level().getEntity(id);
   }

   public float clench(float partialTicks) {
      return this.clenchO + (this.clench - this.clenchO) * partialTicks;
   }

   public void tick() {
      super.tick();
      this.setDeltaMovement(Vec3.ZERO);
      if (this.level().isClientSide) {
         this.clenchO = this.clench;
         float goal = this.gripping() ? 1.0F : 0.0F;
         this.clench += (goal - this.clench) * 0.35F;
      } else {
         Entity owner = this.owner();
         if (++this.undriven > 5 || owner == null || !owner.isAlive()) {
            this.crumble();
         }

      }
   }

   public void crumble() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel level) {
         level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BONE)), this.getX(), this.getY() + 0.3D, this.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.12D);
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.3D, this.getZ(), 3, 0.15D, 0.15D, 0.15D, 0.02D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_DEATH, SoundSource.HOSTILE, 0.8F, 1.3F);
      }

      this.discard();
   }

   public boolean hurt(DamageSource source, float amount) {
      return !(source.getEntity() instanceof Player) && !isUnstoppable(source) ? false : super.hurt(source, amount);
   }

   private static boolean isUnstoppable(DamageSource source) {
      return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
   }

   protected void tickDeath() {
      if (!this.level().isClientSide) {
         this.crumble();
      }

   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SKELETON_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   public boolean isPushable() {
      return false;
   }

   public void push(Entity entity) {
   }

   protected void doPush(Entity entity) {
   }

   public void knockback(double strength, double x, double z) {
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return this.isAlive();
   }

   public boolean shouldBeSaved() {
      return false;
   }

   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   protected boolean shouldDropLoot() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return false;
   }

   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 9216.0D;
   }

   protected void registerGoals() {
   }

   public boolean isAlliedTo(Entity entity) {
      return entity == this.owner() || super.isAlliedTo(entity);
   }

   public boolean canAttack(LivingEntity target) {
      return false;
   }
}
