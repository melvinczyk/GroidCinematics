package com.groid.cinematics.added.antarchy.entity.nightmare;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightmareBiteEntity extends Entity implements GeoEntity {
   private static final EntityDataAccessor<Boolean> PHASE_TWO = SynchedEntityData.defineId(NightmareBiteEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TELEGRAPH_ONLY = SynchedEntityData.defineId(NightmareBiteEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation BITE_ANIM = RawAnimation.begin().thenPlay("bite");
   private static final int LIFETIME_TICKS = 30;
   private static final int SOUND_TICK = 9;
   private static final int DAMAGE_TICK = 10;
   private static final double START_SIDE_OFFSET = 1.35D;
   private static final double START_BACK_OFFSET = 1.4D;
   private static final double END_SIDE_OFFSET = 0.15D;
   private static final double END_BACK_OFFSET = 0.2D;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int ageTicks;
   private int approachSide = 1;
   private boolean biteSoundPlayed;
   private boolean biteDamageApplied;
   private @Nullable UUID targetId;

   public NightmareBiteEntity(EntityType<? extends NightmareBiteEntity> entityType, Level level) {
      super(entityType, level);
      this.setInvulnerable(true);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public static NightmareBiteEntity spawnAt(ServerLevel level, Player target, boolean phaseTwo) {
      NightmareBiteEntity bite = new NightmareBiteEntity((EntityType)AntarchyObjects.NIGHTMARE_BITE.get(), level);
      bite.targetId = target.getUUID();
      bite.setPhaseTwo(phaseTwo);
      bite.approachSide = target.getRandom().nextBoolean() ? 1 : -1;
      bite.updateTrackingPosition(target, 0.0D);
      level.addFreshEntity(bite);
      return bite;
   }

   public static NightmareBiteEntity spawnTelegraphAt(ServerLevel level, LivingEntity target, boolean phaseTwo) {
      NightmareBiteEntity bite = new NightmareBiteEntity((EntityType)AntarchyObjects.NIGHTMARE_BITE.get(), level);
      bite.targetId = target.getUUID();
      bite.setPhaseTwo(phaseTwo);
      bite.setTelegraphOnly(true);
      bite.approachSide = target.getRandom().nextBoolean() ? 1 : -1;
      bite.updateTrackingPosition(target, 0.0D);
      level.addFreshEntity(bite);
      return bite;
   }

   protected void defineSynchedData() {
      this.entityData.define(PHASE_TWO, false);
      this.entityData.define(TELEGRAPH_ONLY, false);
   }

   public boolean isInvulnerableTo(DamageSource damageSource) {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public void lavaHurt() {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isPhaseTwo() {
      return this.entityData.get(PHASE_TWO);
   }

   private void setPhaseTwo(boolean phaseTwo) {
      this.getEntityData().set(PHASE_TWO, phaseTwo);
   }

   private boolean isTelegraphOnly() {
      return this.entityData.get(TELEGRAPH_ONLY);
   }

   private void setTelegraphOnly(boolean telegraphOnly) {
      this.getEntityData().set(TELEGRAPH_ONLY, telegraphOnly);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         LivingEntity target = this.resolveTarget();
         if (target != null && target.isAlive() && (this.isTelegraphOnly() || target.hasEffect((MobEffect)AntarchyObjects.DREAD.get()))) {
            int nextAge = ++this.ageTicks;
            double progress = Math.min(1.0D, (double)nextAge / 10.0D);
            this.updateTrackingPosition(target, progress);
            if (!this.biteSoundPlayed && nextAge >= 9) {
               this.biteSoundPlayed = true;
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)AntarchySoundEvents.NIGHTMARE_BITE.get(), SoundSource.HOSTILE, 0.75F, 0.86F + this.random.nextFloat() * 0.1F);
            }

            if (!this.biteDamageApplied && nextAge >= 10) {
               this.biteDamageApplied = true;
               if (!this.isTelegraphOnly()) {
                  this.performBite(target);
               }
            }

            if (nextAge >= 30) {
               this.discard();
            }

         } else {
            this.discard();
         }
      }
   }

   private @Nullable LivingEntity resolveTarget() {
      Level entity$t = this.level();
      if (entity$t instanceof ServerLevel serverLevel) {
         if (this.targetId != null) {
            Entity entity = serverLevel.getEntity(this.targetId);
            LivingEntity var10000;
            if (entity instanceof LivingEntity) {
               LivingEntity livingEntity = (LivingEntity)entity;
               var10000 = livingEntity;
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }

      return null;
   }

   private void updateTrackingPosition(LivingEntity target, double progress) {
      GravityDirection targetGravity = GravityApi.getGravityDirection(target);
      if (GravityApi.getGravityDirection(this) != targetGravity) {
         GravityApi.setGravityDirection(this, targetGravity);
      }

      Vec3 forward = target.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = new Vec3(0.0D, 0.0D, 1.0D);
      }

      forward = forward.normalize();
      Vec3 localUp = GravityRotationUtil.vecPlayerToWorld(0.0D, 1.0D, 0.0D, targetGravity);
      Vec3 right = forward.cross(localUp).normalize();
      double sideOffset = 1.35D + -1.2000000000000002D * progress;
      double backOffset = 1.4D + -1.2D * progress;
      Vec3 bodyCenter = target.position().add(GravityRotationUtil.vecPlayerToWorld(0.0D, (double)target.getBbHeight() * 0.55D, 0.0D, targetGravity));
      Vec3 desiredPos = bodyCenter.add(right.scale((double)this.approachSide * sideOffset)).subtract(forward.scale(backOffset));
      Vec3 toTarget = bodyCenter.subtract(desiredPos);
      this.setPos(desiredPos.x, desiredPos.y, desiredPos.z);
      if (toTarget.lengthSqr() > 1.0E-4D) {
         Vec3 localToTarget = GravityRotationUtil.vecWorldToPlayer(toTarget, targetGravity);
         float yaw = (float)Math.toDegrees(Math.atan2(localToTarget.z, localToTarget.x)) - 90.0F;
         this.setYRot(yaw);
      }

   }

   private void performBite(LivingEntity target) {
      if (!(target.distanceToSqr(this) > 6.25D)) {
         float damage = (float)Math.max(3.0D, AntarchySettings.nightmareAttackDamage() * 0.35D);
         target.hurt(this.damageSources().magic(), damage);
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putBoolean("PhaseTwo", this.isPhaseTwo());
      tag.putBoolean("TelegraphOnly", this.isTelegraphOnly());
      tag.putInt("AgeTicks", this.ageTicks);
      tag.putInt("ApproachSide", this.approachSide);
      tag.putBoolean("BiteSoundPlayed", this.biteSoundPlayed);
      tag.putBoolean("BiteDamageApplied", this.biteDamageApplied);
      if (this.targetId != null) {
         tag.putUUID("TargetId", this.targetId);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      this.setPhaseTwo(tag.getBoolean("PhaseTwo"));
      this.setTelegraphOnly(tag.getBoolean("TelegraphOnly"));
      this.ageTicks = tag.getInt("AgeTicks");
      this.approachSide = tag.getInt("ApproachSide");
      this.biteSoundPlayed = tag.getBoolean("BiteSoundPlayed");
      this.biteDamageApplied = tag.getBoolean("BiteDamageApplied");
      if (tag.hasUUID("TargetId")) {
         this.targetId = tag.getUUID("TargetId");
      }

   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "bite_controller", 0, this::biteController)});
   }

   private PlayState biteController(AnimationState<NightmareBiteEntity> state) {
      return state.setAndContinue(BITE_ANIM);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }
}
