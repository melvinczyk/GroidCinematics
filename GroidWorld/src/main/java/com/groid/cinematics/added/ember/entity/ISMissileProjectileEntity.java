package com.groid.cinematics.added.ember.entity;

import java.util.List;
import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ISMissileProjectileEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ISMissileProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ISMissileProjectileEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ISMissileProjectileEntity.class, EntityDataSerializers.STRING);
   public static final float MAX_MISSILE_PITCH_DEG = 88.0F;
   public static final float MAX_MISSILE_ROLL_DEG = 24.0F;
   private static final float MISSILE_ROLL_TURN_GAIN = 2.2F;
   private static final float MAX_YAW_STEP_PER_TICK = 32.0F;
   private static final float MAX_PITCH_STEP_PER_TICK = 28.0F;
   private static final float YAW_FOLLOW_FACTOR = 0.65F;
   private static final float PITCH_FOLLOW_FACTOR = 0.65F;
   private static final float ROLL_ACTIVE_LERP = 0.3F;
   private static final float ROLL_NEUTRAL_RETURN_LERP = 0.22F;
   private static final double MIN_SPEED_SQR_FOR_ORIENTATION = 1.0E-4D;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   String prevAnim = "empty";
   public Entity owner;
   private LivingEntity target;
   private int flightTicks = 0;
   private int pursuitTicks = 0;
   private final double speed = 0.65D;
   private Vec3 lastValidFlightDirection = Vec3.ZERO;
   private boolean targetLostAfterAcquisition = false;
   private boolean orientationInitialized = false;
   private float prevVisualPitch = 0.0F;
   private float visualPitch = 0.0F;
   private float prevVisualRoll = 0.0F;
   private float visualRoll = 0.0F;

   public ISMissileProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.IS_MISSILE_PROJECTILE.get(), world);
   }

   public ISMissileProjectileEntity(EntityType<ISMissileProjectileEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
      this.moveControl = new FlyingMoveControl(this, 10, true);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "ismissileprojectiletexture");
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public float getLerpedVisualPitch(float partialTick) {
      return Mth.lerp(partialTick, this.prevVisualPitch, this.visualPitch);
   }

   public float getLerpedVisualRoll(float partialTick) {
      return Mth.lerp(partialTick, this.prevVisualRoll, this.visualRoll);
   }

   protected float tickHeadTurn(float bodyRot, float moveDist) {
      this.yBodyRot = this.getYRot();
      return moveDist;
   }

   private boolean isTargetStillValid(LivingEntity candidate) {
      if (candidate != null && candidate.isAlive() && !candidate.isRemoved() && candidate.level() == this.level()) {
         if (candidate instanceof Player) {
            Player player = (Player)candidate;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void sustainStraightFlight(double targetSpeed) {
      Vec3 currentMotion = this.getDeltaMovement();
      Vec3 dir;
      if (currentMotion.lengthSqr() > 1.0E-4D) {
         dir = currentMotion.normalize();
         this.lastValidFlightDirection = dir;
      } else if (this.lastValidFlightDirection.lengthSqr() > 1.0E-4D) {
         dir = this.lastValidFlightDirection;
      } else {
         dir = Vec3.directionFromRotation(this.getXRot(), this.getYRot()).normalize();
         this.lastValidFlightDirection = dir;
      }

      this.setDeltaMovement(dir.scale(targetSpeed));
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         ++this.flightTicks;
         if (this.flightTicks > 1200) {
            this.discard();
            return;
         }

         Vec3 preTickMotion = this.getDeltaMovement();
         if (preTickMotion.lengthSqr() > 1.0E-4D) {
            this.lastValidFlightDirection = preTickMotion.normalize();
         }

         Level _pm1 = this.level();
         if (_pm1 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)_pm1;
            SimpleParticleType steam = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_steam_particle"));
            if (steam != null) {
               sLevel.sendParticles(steam, this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ(), 1, 0.05D, 0.05D, 0.05D, 0.0D);
            }
         }

         if (this.target != null && !this.isTargetStillValid(this.target)) {
            this.target = null;
            this.targetLostAfterAcquisition = true;
         }

         if (this.target == null) {
            if (!this.targetLostAfterAcquisition) {
               if (this.flightTicks % 5 == 0) {
                  this.findTarget();
               }

               if (this.target == null) {
                  this.sustainStraightFlight(0.325D);
               }
            } else {
               this.sustainStraightFlight(0.65D);
            }
         }

         if (this.target != null) {
            ++this.pursuitTicks;
            if (this.pursuitTicks > 60) {
               this.sustainStraightFlight(0.65D);
            } else {
               Vec3 targetPos = this.target.position().add(0.0D, (double)this.target.getBbHeight() / 2.0D, 0.0D);
               Vec3 currentDir = this.getDeltaMovement();
               Vec3 desiredDir = targetPos.subtract(this.position()).normalize();
               AABB repulsionBox = this.getBoundingBox().inflate(2.0D);
               List<ISMissileProjectileEntity> others = this.level().getEntitiesOfClass(ISMissileProjectileEntity.class, repulsionBox);
               Vec3 repulsion = Vec3.ZERO;

               for(ISMissileProjectileEntity other : others) {
                  if (other != this) {
                     Vec3 diff = this.position().subtract(other.position());
                     if (diff.lengthSqr() > 0.0D) {
                        repulsion = repulsion.add(diff.normalize().scale(1.0D / diff.length()));
                     }
                  }
               }

               desiredDir = desiredDir.add(repulsion.scale(0.5D)).normalize();
               if (currentDir.lengthSqr() > 1.0E-4D) {
                  Vec3 lookAhead = this.position().add(currentDir.normalize().scale(2.5D));
                  BlockPos forwardPos = BlockPos.containing(lookAhead.x, lookAhead.y, lookAhead.z);
                  if (!this.level().getBlockState(forwardPos).isAir() && !this.level().getBlockState(forwardPos).canBeReplaced()) {
                     desiredDir = desiredDir.add(0.0D, 1.5D, 0.0D).normalize();
                  }
               }

               desiredDir = desiredDir.scale(0.65D);
               Vec3 nextVel = new Vec3(Mth.lerp(0.15D, currentDir.x, desiredDir.x), Mth.lerp(0.15D, currentDir.y, desiredDir.y), Mth.lerp(0.15D, currentDir.z, desiredDir.z));
               if (nextVel.lengthSqr() > 1.0E-4D) {
                  this.lastValidFlightDirection = nextVel.normalize();
               }

               this.setDeltaMovement(nextVel);
            }
         }

         this.checkCollisions();
      }

   }

   public void tick() {
      float previousYaw = this.getYRot();
      float previousPitch = this.getXRot();
      this.prevVisualPitch = this.visualPitch;
      this.prevVisualRoll = this.visualRoll;
      super.tick();
      this.updateDynamicMissileOrientation(previousYaw, previousPitch);
   }

   private void updateDynamicMissileOrientation(float previousYaw, float previousPitch) {
      Vec3 motion = this.getDeltaMovement();
      Vec3 posDelta = new Vec3(this.getX() - this.xo, this.getY() - this.yo, this.getZ() - this.zo);
      Vec3 trajectoryVec;
      if (this.level().isClientSide()) {
         double posDeltaSqr = posDelta.lengthSqr();
         if (posDeltaSqr > 1.0E-4D && posDeltaSqr < 9.0D) {
            trajectoryVec = motion.lengthSqr() > 1.0E-4D ? posDelta.scale(0.75D).add(motion.scale(0.25D)) : posDelta;
         } else {
            trajectoryVec = motion;
         }
      } else {
         trajectoryVec = motion.lengthSqr() > 1.0E-4D ? motion : posDelta;
      }

      double speedSqr = trajectoryVec.lengthSqr();
      if (speedSqr <= 1.0E-4D) {
         this.visualRoll = Mth.lerp(0.22F, this.visualRoll, 0.0F);
         if (Math.abs(this.visualRoll) < 0.05F) {
            this.visualRoll = 0.0F;
         }

         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      } else {
         double horizDist = Math.hypot(trajectoryVec.x, trajectoryVec.z);
         float targetYaw = horizDist > 0.001D ? (float)(Mth.atan2(trajectoryVec.z, trajectoryVec.x) * (180D / Math.PI)) - 90.0F : previousYaw;
         float targetElevationPitch = (float)(Mth.atan2(trajectoryVec.y, Math.max(horizDist, 1.0E-4D)) * (180D / Math.PI));
         targetElevationPitch = Mth.clamp(targetElevationPitch, -88.0F, 88.0F);
         if (this.orientationInitialized && this.tickCount > 1) {
            float yawDiff = Mth.wrapDegrees(targetYaw - previousYaw);
            float yawStep = Mth.clamp(yawDiff * 0.65F, -32.0F, 32.0F);
            float smoothYaw = Math.abs(yawDiff) < 0.2F ? targetYaw : previousYaw + yawStep;
            this.yRotO = previousYaw;
            this.yBodyRotO = previousYaw;
            this.yHeadRotO = previousYaw;
            this.setYRot(smoothYaw);
            this.yBodyRot = smoothYaw;
            this.yHeadRot = smoothYaw;
            float pitchDiff = targetElevationPitch - this.prevVisualPitch;
            float pitchStep = Mth.clamp(pitchDiff * 0.65F, -28.0F, 28.0F);
            this.visualPitch = Math.abs(pitchDiff) < 0.2F ? targetElevationPitch : this.prevVisualPitch + pitchStep;
            this.visualPitch = Mth.clamp(this.visualPitch, -88.0F, 88.0F);
            this.xRotO = previousPitch;
            this.setXRot(-this.visualPitch);
            float horizWeight = (float)Mth.clamp(horizDist / 0.2D, 0.0D, 1.0D);
            float targetRoll = Mth.clamp(yawStep * horizWeight * 2.2F, -24.0F, 24.0F);
            float rollLerp = Math.abs(targetRoll) > 0.35F ? 0.3F : 0.22F;
            this.visualRoll = Mth.lerp(rollLerp, this.prevVisualRoll, targetRoll);
            if (Math.abs(this.visualRoll) < 0.05F && Math.abs(targetRoll) < 0.05F) {
               this.visualRoll = 0.0F;
            }

         } else {
            this.orientationInitialized = true;
            this.setYRot(targetYaw);
            this.yRotO = targetYaw;
            this.yBodyRot = targetYaw;
            this.yBodyRotO = targetYaw;
            this.yHeadRot = targetYaw;
            this.yHeadRotO = targetYaw;
            this.setXRot(-targetElevationPitch);
            this.xRotO = -targetElevationPitch;
            this.visualPitch = targetElevationPitch;
            this.prevVisualPitch = targetElevationPitch;
            this.visualRoll = 0.0F;
            this.prevVisualRoll = 0.0F;
         }
      }
   }

   private void findTarget() {
      AABB searchBox = this.getBoundingBox().inflate(64.0D);
      List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, searchBox);
      LivingEntity closest = null;
      double closestDist = Double.MAX_VALUE;

      for(LivingEntity entity : entities) {
         if (entity instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
               continue;
            }
         }

         if (entity.isAlive() && entity != this && entity != this.owner && !(entity instanceof ISMissileProjectileEntity) && !(entity instanceof IceSentinelEntity) && !(entity instanceof ISHighspikeatkEntity) && !(entity instanceof ISIceBeamATKEntity)) {
            double dist = this.distanceToSqr(entity);
            if (dist < closestDist) {
               closestDist = dist;
               closest = entity;
            }
         }
      }

      this.target = closest;
   }

   private void checkCollisions() {
      AABB hitbox = this.getBoundingBox().inflate(0.2D);

      for(LivingEntity hit : this.level().getEntitiesOfClass(LivingEntity.class, hitbox)) {
         if (hit != this && hit != this.owner && hit.isAlive() && !(hit instanceof ISMissileProjectileEntity) && !(hit instanceof IceSentinelEntity) && !(hit instanceof ISHighspikeatkEntity) && !(hit instanceof ISIceBeamATKEntity)) {
            this.explodeAndDamage(hit);
            return;
         }
      }

      if (this.horizontalCollision || this.verticalCollision || !this.level().getBlockState(this.blockPosition()).isAir() && !this.level().getBlockState(this.blockPosition()).canBeReplaced()) {
         this.explodeAndDamage((LivingEntity)null);
      }

   }

   private void explodeAndDamage(LivingEntity hitEntity) {
      SoundEvent explodeSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_ismissileexplosion"));
      if (explodeSound != null) {
         this.playSound(explodeSound, 2.0F, 1.0F);
      }

      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel sLevel) {
         SimpleParticleType customExplosion = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_iceexplomparticlesmall"));
         if (customExplosion != null) {
            sLevel.sendParticles(customExplosion, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

      List<LivingEntity> caughtEntities;
      double explosionRadius;
      DamageSources var10000;
      Object var10002;
      label51: {
         explosionRadius = 2.0D;
         AABB explosionBox = this.getBoundingBox().inflate(explosionRadius);
         caughtEntities = this.level().getEntitiesOfClass(LivingEntity.class, explosionBox);
         var10000 = this.damageSources();
         if (this.owner != null) {
            Entity _pm3 = this.owner;
            if (_pm3 instanceof LivingEntity) {
               LivingEntity livingOwner = (LivingEntity)_pm3;
               var10002 = livingOwner;
               break label51;
            }
         }

         var10002 = this;
      }

      DamageSource source = var10000.mobProjectile(this, (LivingEntity)var10002);

      for(LivingEntity e : caughtEntities) {
         if (e != this && e != this.owner && e.isAlive() && !(e instanceof IceSentinelEntity) && !(e instanceof ISMissileProjectileEntity)) {
            double distance = (double)e.distanceTo(this);
            if (distance <= explosionRadius) {
               if (e instanceof Player) {
                  Player player = (Player)e;
                  if (player.isBlocking()) {
                     player.disableShield(true);
                  }
               }

               if (e.hurt(source, 20.0F)) {
                  int cryoLevel = 1;
                  MobEffectInstance currentCryo = e.getEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get());
                  if (currentCryo != null) {
                     cryoLevel = currentCryo.getAmplifier() + 1;
                  }

                  e.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.CRYO_EFFECT.get(), 100, cryoLevel));
                  e.knockback(0.8D, this.getX() - e.getX(), this.getZ() - e.getZ());
               }
            }
         }
      }

      this.discard();
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   public void push(double x, double y, double z) {
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public void aiStep() {
      super.aiStep();
      this.setNoGravity(true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.FLYING_SPEED, 0.3D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return this.animationprocedure.equals("empty") ? event.setAndContinue(RawAnimation.begin().thenLoop("missileidle")) : PlayState.STOP;
   }

   private PlayState procedurePredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty") && event.getController().getAnimationState() == State.STOPPED || !this.animationprocedure.equals(this.prevAnim) && !this.animationprocedure.equals("empty")) {
         if (!this.animationprocedure.equals(this.prevAnim)) {
            event.getController().forceAnimationReset();
         }

         event.getController().setAnimation(RawAnimation.begin().thenPlay(this.animationprocedure));
         if (event.getController().getAnimationState() == State.STOPPED) {
            this.animationprocedure = "empty";
            event.getController().forceAnimationReset();
         }
      } else if (this.animationprocedure.equals("empty")) {
         this.prevAnim = "empty";
         return PlayState.STOP;
      }

      this.prevAnim = this.animationprocedure;
      return PlayState.CONTINUE;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public static void init() {
   }
}
