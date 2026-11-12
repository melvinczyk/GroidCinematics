package com.groid.cinematics.added.m3h.entity;

import com.groid.cinematics.added.m3h.M3hBoot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import com.groid.cinematics.added.m3h.SlowRotMoveControl;
import com.groid.cinematics.added.m3h.M3hEntities;
import com.groid.cinematics.added.m3h.procedures.AggroProcedureProcedure;
import com.groid.cinematics.added.m3h.procedures.RhenoRoarResetProcedure;
import com.groid.cinematics.added.m3h.procedures.RhenoTimerProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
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

public class RhenokaikaEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_rhenoattack = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_rhenoroar = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_rhenorage = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_rhenorageroar = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_rhenoWA = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_rhenostrength = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_rhenotheme = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_rhenoroarpartices = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_questvariant = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_themeless = SynchedEntityData.defineId(RhenokaikaEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public RhenokaikaEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)M3hEntities.RHENOKAIKA.get(), world);
   }

   public RhenokaikaEntity(EntityType type, Level world) {
      super(type, world);
      this.xpReward = 900;
      this.setNoAi(false);
      this.setMaxUpStep(1.5F);
      this.setPersistenceRequired();
      this.moveControl = new SlowRotMoveControl(this);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "rhenokaikaremastertexture");
      this.entityData.define(DATA_rhenoattack, false);
      this.entityData.define(DATA_rhenoroar, true);
      this.entityData.define(DATA_rhenorage, false);
      this.entityData.define(DATA_rhenorageroar, true);
      this.entityData.define(DATA_rhenoWA, false);
      this.entityData.define(DATA_rhenostrength, 0);
      this.entityData.define(DATA_rhenotheme, true);
      this.entityData.define(DATA_rhenoroarpartices, false);
      this.entityData.define(DATA_questvariant, false);
      this.entityData.define(DATA_themeless, false);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D * 1.25D, true) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return M3hBoot.reachSqr(this.mob, entity);   // GROID: edge to edge (M3hBoot.reachSqr)
         }
      });
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
      this.targetSelector.addGoal(0, new NearestAttackableTargetGoal(this, Player.class, true, false));   // GROID: always hostile
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(5, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_heavymonsterambient"));
   }

   public void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.azalea_leaves.step")), 0.15F, 1.0F);
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_heavymonsterambient"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.ender_dragon.death"));
   }

   public boolean hurt(DamageSource source, float amount) {
      AggroProcedureProcedure.execute(this, source.getEntity());
      if (source.is(DamageTypes.IN_FIRE)) {
         return false;
      } else if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud)) {
         if (source.is(DamageTypes.FALL)) {
            return false;
         } else if (source.is(DamageTypes.CACTUS)) {
            return false;
         } else if (source.is(DamageTypes.DROWN)) {
            return false;
         } else if (source.is(DamageTypes.LIGHTNING_BOLT)) {
            return false;
         } else if (source.is(DamageTypes.EXPLOSION)) {
            return false;
         } else if (source.is(DamageTypes.FALLING_ANVIL)) {
            return false;
         } else if (source.is(DamageTypes.DRAGON_BREATH)) {
            return false;
         } else if (source.is(DamageTypes.WITHER)) {
            return false;
         } else {
            return source.is(DamageTypes.WITHER_SKULL) ? false : super.hurt(source, amount);
         }
      } else {
         return false;
      }
   }

   public void die(DamageSource source) {
      super.die(source);
      RhenoRoarResetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this, source.getEntity());
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("Datarhenoattack", this.entityData.get(DATA_rhenoattack));
      compound.putBoolean("Datarhenoroar", this.entityData.get(DATA_rhenoroar));
      compound.putBoolean("Datarhenorage", this.entityData.get(DATA_rhenorage));
      compound.putBoolean("Datarhenorageroar", this.entityData.get(DATA_rhenorageroar));
      compound.putBoolean("DatarhenoWA", this.entityData.get(DATA_rhenoWA));
      compound.putInt("Datarhenostrength", this.entityData.get(DATA_rhenostrength));
      compound.putBoolean("Datarhenotheme", this.entityData.get(DATA_rhenotheme));
      compound.putBoolean("Datarhenoroarpartices", this.entityData.get(DATA_rhenoroarpartices));
      compound.putBoolean("Dataquestvariant", this.entityData.get(DATA_questvariant));
      compound.putBoolean("Datathemeless", this.entityData.get(DATA_themeless));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("Datarhenoattack")) {
         this.entityData.set(DATA_rhenoattack, compound.getBoolean("Datarhenoattack"));
      }

      if (compound.contains("Datarhenoroar")) {
         this.entityData.set(DATA_rhenoroar, compound.getBoolean("Datarhenoroar"));
      }

      if (compound.contains("Datarhenorage")) {
         this.entityData.set(DATA_rhenorage, compound.getBoolean("Datarhenorage"));
      }

      if (compound.contains("Datarhenorageroar")) {
         this.entityData.set(DATA_rhenorageroar, compound.getBoolean("Datarhenorageroar"));
      }

      if (compound.contains("DatarhenoWA")) {
         this.entityData.set(DATA_rhenoWA, compound.getBoolean("DatarhenoWA"));
      }

      if (compound.contains("Datarhenostrength")) {
         this.entityData.set(DATA_rhenostrength, compound.getInt("Datarhenostrength"));
      }

      if (compound.contains("Datarhenotheme")) {
         this.entityData.set(DATA_rhenotheme, compound.getBoolean("Datarhenotheme"));
      }

      if (compound.contains("Datarhenoroarpartices")) {
         this.entityData.set(DATA_rhenoroarpartices, compound.getBoolean("Datarhenoroarpartices"));
      }

      if (compound.contains("Dataquestvariant")) {
         this.entityData.set(DATA_questvariant, compound.getBoolean("Dataquestvariant"));
      }

      if (compound.contains("Datathemeless")) {
         this.entityData.set(DATA_themeless, compound.getBoolean("Datathemeless"));
      }

   }

   public void baseTick() {
      super.baseTick();
      RhenoTimerProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }


   /** GROID: the body bump stays the original's 0 (the attack-damage attribute is the blows' multiplier now, M3hBoot.power), and lands not at all in a move. */
   public boolean doHurtTarget(Entity target) {
      if (M3hBoot.busy(this)) return false;   // GROID: one move at a time
      boolean hit = target.hurt(this.damageSources().mobAttack(this), 0.0F);
      if (hit) this.setLastHurtMob(target);
      return hit;
   }


   /** GROID: drawn while any of its moves can be on screen (M3hBoot.cullBox). */
   public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
      return M3hBoot.cullBox(this);
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D * M3hBoot.SPEED);
      builder = builder.add(Attributes.MAX_HEALTH, 380.0D);
      builder = builder.add(Attributes.ARMOR, 28.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0D)   /* GROID: the blows' multiplier (M3hBoot.power) */;
      builder = builder.add(Attributes.FOLLOW_RANGE, 64.0D)   /* GROID: was 40.0 */;
      return builder.add(Attributes.KNOCKBACK_RESISTANCE, 999.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("walk"));
      } else if (this.isDeadOrDying()) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("death"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("run")) : event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
      }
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
      if (this.deathTime == 100) {
         this.remove(RemovalReason.KILLED);
         this.dropExperience();
      }

   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate).setAnimationSpeed(M3hBoot.SPEED / M3hBoot.SCALE)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate).setAnimationSpeed(M3hBoot.SPEED)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
