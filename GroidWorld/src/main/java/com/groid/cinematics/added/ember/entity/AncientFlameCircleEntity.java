package com.groid.cinematics.added.ember.entity;

import java.util.List;
import com.groid.cinematics.added.ember.EiEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AncientFlameCircleEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(AncientFlameCircleEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(AncientFlameCircleEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(AncientFlameCircleEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   String prevAnim = "empty";
   private int lifeTicks = 0;

   public AncientFlameCircleEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.ANCIENT_FLAME_CIRCLE.get(), world);
   }

   public AncientFlameCircleEntity(EntityType<AncientFlameCircleEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(true);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
      this.moveControl = new FlyingMoveControl(this, 10, true);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "fginvocationmeteor");
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected PathNavigation createNavigation(Level world) {
      return new FlyingPathNavigation(this, world);
   }

   protected void registerGoals() {
      super.registerGoals();
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean canCollideWith(Entity entity) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!source.is(DamageTypes.IN_FIRE) && !(source.getDirectEntity() instanceof AbstractArrow) && !(source.getDirectEntity() instanceof Player)) {
         if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud)) {
            if (!source.is(DamageTypes.FALL) && !source.is(DamageTypes.CACTUS) && !source.is(DamageTypes.DROWN) && !source.is(DamageTypes.LIGHTNING_BOLT)) {
               return !source.is(DamageTypes.EXPLOSION) && !source.is(DamageTypes.TRIDENT) && !source.is(DamageTypes.DRAGON_BREATH) && !source.is(DamageTypes.WITHER) ? super.hurt(source, amount) : false;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         this.setDeltaMovement(0.0D, 0.0D, 0.0D);
         ++this.lifeTicks;
         LivingEntity activeTarget = null;
         List<FireGargoyleEntity> bosses = this.level().getEntitiesOfClass(FireGargoyleEntity.class, this.getBoundingBox().inflate(64.0D));
         if (!bosses.isEmpty() && ((FireGargoyleEntity)bosses.get(0)).getTarget() != null) {
            activeTarget = ((FireGargoyleEntity)bosses.get(0)).getTarget();
         } else {
            activeTarget = this.level().getNearestPlayer(this, 40.0D);
         }

         if (activeTarget != null) {
            double dX = activeTarget.getX() - this.getX();
            double dY = activeTarget.getY() + (double)(activeTarget.getBbHeight() / 2.0F) - this.getY();
            double dZ = activeTarget.getZ() - this.getZ();
            float targetYaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
            float targetPitch = (float)(-(Math.atan2(dY, Math.sqrt(dX * dX + dZ * dZ)) * (180D / Math.PI)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
            this.yBodyRotO = this.yBodyRot;
            this.yHeadRotO = this.yHeadRot;
            if (this.lifeTicks == 1) {
               this.setYRot(targetYaw);
               this.setXRot(targetPitch);
               this.yRotO = targetYaw;
               this.xRotO = targetPitch;
               this.yBodyRot = targetYaw;
               this.yBodyRotO = targetYaw;
               this.yHeadRot = targetYaw;
               this.yHeadRotO = targetYaw;
            } else {
               float smoothYaw = Mth.rotLerp(0.3F, this.getYRot(), targetYaw);
               float smoothPitch = Mth.lerp(0.3F, this.getXRot(), targetPitch);
               this.setYRot(smoothYaw);
               this.setXRot(smoothPitch);
               this.yBodyRot = smoothYaw;
               this.yHeadRot = smoothYaw;
            }

            if (this.lifeTicks == 50) {
               Level var24 = this.level();
               if (var24 instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)var24;
                  int ballCount = 3 + (int)(Math.random() * 4.0D);
                  Vec3 baseDir = (new Vec3(dX, dY, dZ)).normalize();

                  for(int i = 0; i < ballCount; ++i) {
                     Entity ball = ((EntityType)EiEntities.MAGMA_GARGOYLE_BALL.get()).spawn(sLevel, BlockPos.containing(this.getX(), this.getY(), this.getZ()), MobSpawnType.MOB_SUMMONED);
                     if (ball != null) {
                        double spreadX = (Math.random() - 0.5D) * 0.5D;
                        double spreadY = (Math.random() - 0.5D) * 0.5D;
                        double spreadZ = (Math.random() - 0.5D) * 0.5D;
                        ball.setDeltaMovement(baseDir.add(spreadX, spreadY, spreadZ).normalize().scale(1.5D));
                     }
                  }

                  sLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 2.0F, 0.8F);
               }
            }
         }

         if (this.lifeTicks >= 55) {
            this.discard();
         }
      }

   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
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

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0D).add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.ARMOR, 0.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.FOLLOW_RANGE, 40.0D).add(Attributes.FLYING_SPEED, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1000.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return this.animationprocedure.equals("empty") ? event.setAndContinue(RawAnimation.begin().thenLoop("idle")) : PlayState.STOP;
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

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 20) {
         this.remove(RemovalReason.KILLED);
      }

   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
