package com.groid.cinematics.added.legend.entity;

import com.groid.cinematics.added.legend.config.LegendTier;
import com.groid.cinematics.added.legend.entity.boss.ActionController;
import com.groid.cinematics.added.legend.entity.boss.Entity303Entity;
import com.groid.cinematics.added.legend.LbEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class Entity303MinionEntity extends Monster implements GeoEntity {
   private static final ResourceLocation TEXTURE_BASE = new ResourceLocation("groidcinematics", "textures/lb/entity/entity_303.png");
   private static final ResourceLocation TEXTURE_INFERNO = new ResourceLocation("groidcinematics", "textures/lb/entity/entity_303_inferno.png");
   private static final EntityDataAccessor<Boolean> DATA_INFERNO = SynchedEntityData.defineId(Entity303MinionEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int CLONE_LIFETIME = 260;
   private static final int MINI_LIFETIME = 400;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private Entity303Entity owner;
   private int life;
   private int attackTimer;
   private int chargeTicks;
   private Vec3 chargeDir = Vec3.ZERO;
   private double orbitAngle;

   public Entity303MinionEntity(EntityType<? extends Entity303MinionEntity> type, Level level) {
      super(type, level);
      this.xpReward = 0;
      this.setNoGravity(true);
      this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0D;
   }

   public static AttributeSupplier.Builder createCloneAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1.0D).add(Attributes.ATTACK_DAMAGE, 8.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 48.0D);
   }

   public static AttributeSupplier.Builder createMiniAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0D).add(Attributes.ATTACK_DAMAGE, 5.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 48.0D);
   }

   public static Entity303MinionEntity summon(EntityType<Entity303MinionEntity> type, Entity303Entity owner, ServerLevel level, Vec3 at, boolean inferno) {
      Entity303MinionEntity minion = (Entity303MinionEntity)type.create(level);
      if (minion == null) {
         return null;
      } else {
         minion.owner = owner;
         minion.life = minion.isClone() ? 260 : 400;
         minion.attackTimer = 30 + minion.random.nextInt(40);
         minion.entityData.set(DATA_INFERNO, inferno);
         minion.setItemSlot(EquipmentSlot.MAINHAND, Entity303Entity.heldScythe(inferno));
         minion.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
         minion.moveTo(at.x, at.y, at.z, owner.getYRot(), 0.0F);
         minion.setTarget(owner.getTarget());
         level.addFreshEntity(minion);
         minion.glitch(level, 18);
         return minion;
      }
   }

   public boolean isClone() {
      return this.getType() == LbEntities.ENTITY_303_CLONE.get();
   }

   public ResourceLocation getTexture() {
      return this.entityData.get(DATA_INFERNO) ? TEXTURE_INFERNO : TEXTURE_BASE;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_INFERNO, false);
   }

   protected void registerGoals() {
   }

   public boolean shouldBeSaved() {
      return false;
   }

   public void checkDespawn() {
      this.noActionTime = 0;
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean isAlliedTo(Entity other) {
      return other instanceof Entity303Entity || other instanceof Entity303MinionEntity || super.isAlliedTo(other);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!(source.getEntity() instanceof Entity303Entity) && !(source.getEntity() instanceof Entity303MinionEntity)) {
         if (this.isClone()) {
            Level var4 = this.level();
            if (var4 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var4;
               if (!this.isRemoved()) {
                  serverLevel.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.0F, 0.5F);
                  this.vanish(serverLevel);
                  return true;
               }
            }
         }

         return super.hurt(source, amount);
      } else {
         return false;
      }
   }

   public void vanish(ServerLevel level) {
      this.glitch(level, 24);
      this.discard();
   }

   public void aiStep() {
      super.aiStep();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         this.setNoGravity(true);
         if (this.owner != null && this.owner.isAlive() && !this.owner.isRemoved() && --this.life > 0) {
            LivingEntity target = this.owner.getTarget();
            this.setTarget(target);
            if (target != null && target.isAlive()) {
               this.faceTowards(target);
               if (this.isClone()) {
                  this.tickClone(serverLevel, target);
               } else {
                  this.tickMini(serverLevel, target);
               }

               if (this.tickCount % 4 == 0) {
                  serverLevel.sendParticles(this.glitchDust(), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 1, 0.2D, 0.3D, 0.2D, 0.0D);
               }

            } else {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.7D));
            }
         } else {
            this.vanish(serverLevel);
         }
      }
   }

   private void tickClone(ServerLevel level, LivingEntity target) {
      if (this.chargeTicks > 0) {
         --this.chargeTicks;
         Vec3 to = target.position().add(0.0D, 0.3D, 0.0D).subtract(this.position());
         this.steer(target.position().add(0.0D, 0.3D, 0.0D), 0.75D, 0.5D);
         if (to.length() < 2.3D) {
            this.chargeTicks = 0;
            this.triggerAnim("action", "reap_right");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 1.1F);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0D, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            this.owner.drawMinionSlash(this.position().add(0.0D, 1.1D, 0.0D), target.position().subtract(this.position()));
            this.doHurtTarget(target);
         }

      } else {
         this.orbitAngle += 0.04D;
         Vec3 slot = target.position().add(Math.cos(this.orbitAngle) * 4.5D, 1.6D + Math.sin((double)this.tickCount * 0.1D) * 0.25D, Math.sin(this.orbitAngle) * 4.5D);
         this.steer(slot, 0.4D, 0.25D);
         if (--this.attackTimer <= 0) {
            this.attackTimer = 50 + this.random.nextInt(40);
            this.chargeTicks = 20;
         }

      }
   }

   private void tickMini(ServerLevel level, LivingEntity target) {
      if (this.chargeTicks > 0) {
         --this.chargeTicks;
         this.setDeltaMovement(this.chargeDir.scale(0.85D));
         if (this.distanceToSqr(target) < 2.5600000000000005D) {
            this.chargeTicks = 0;
            this.doHurtTarget(target);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.VEX_HURT, SoundSource.HOSTILE, 0.8F, 0.6F);
         }

      } else {
         this.orbitAngle += 0.07D;
         Vec3 slot = target.position().add(Math.cos(this.orbitAngle) * 3.0D, 2.3D + Math.sin((double)this.tickCount * 0.2D) * 0.4D, Math.sin(this.orbitAngle) * 3.0D);
         this.steer(slot, 0.45D, 0.3D);
         if (--this.attackTimer <= 0) {
            this.attackTimer = 45 + this.random.nextInt(35);
            this.chargeTicks = 18;
            Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D).subtract(this.position());
            this.chargeDir = aim.lengthSqr() < 1.0E-4D ? Vec3.ZERO : aim.normalize();
            this.triggerAnim("action", "dash");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 1.0F, 0.7F);
         }

      }
   }

   private void steer(Vec3 dest, double maxSpeed, double responsiveness) {
      Vec3 want = dest.subtract(this.position()).scale(0.2D);
      if (want.length() > maxSpeed) {
         want = want.normalize().scale(maxSpeed);
      }

      Vec3 v = this.getDeltaMovement();
      this.setDeltaMovement(v.add(want.subtract(v).scale(responsiveness)));
   }

   private void faceTowards(LivingEntity target) {
      float yaw = (float)(Math.toDegrees(Math.atan2(target.getZ() - this.getZ(), target.getX() - this.getX())) - 90.0D);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   private void glitch(ServerLevel level, int count) {
      level.sendParticles(this.glitchDust(), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), count, 0.3D, (double)this.getBbHeight() * 0.35D, 0.3D, 0.0D);
      level.sendParticles(new DustParticleOptions(new Vector3f(0.02F, 0.02F, 0.02F), 1.4F), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), count / 2, 0.3D, (double)this.getBbHeight() * 0.35D, 0.3D, 0.0D);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), count / 3, 0.3D, 0.4D, 0.3D, 0.05D);
   }

   private DustParticleOptions glitchDust() {
      return this.entityData.get(DATA_INFERNO) ? new DustParticleOptions(new Vector3f(1.0F, 0.45F, 0.05F), 1.2F) : new DustParticleOptions(new Vector3f(0.95F, 0.1F, 0.85F), 1.2F);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "movement", 5, (state) -> state.setAndContinue(state.isMoving() ? RawAnimation.begin().thenLoop("animation.entity_303.fly") : RawAnimation.begin().thenLoop("animation.entity_303.hover")))});
      controllers.add(new AnimationController[]{(new ActionController(this)).triggerableAnim("reap_right", RawAnimation.begin().thenPlay("animation.entity_303.reap_right")).triggerableAnim("dash", RawAnimation.begin().thenPlay("animation.entity_303.dash"))});
   }

   public double getTick(Object animatable) {
      return (double)this.tickCount;
   }
}
