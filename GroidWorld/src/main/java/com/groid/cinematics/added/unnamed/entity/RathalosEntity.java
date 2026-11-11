package com.groid.cinematics.added.unnamed.entity;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmEntities;
import com.groid.cinematics.added.unnamed.procedures.RathalosTickUpdateProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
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

public class RathalosEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_chooseSkill = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_sleep = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isAirStrike = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isAirCharge = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isAirSlam = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_onAir = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isAlbino = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isMelanistic = SynchedEntityData.defineId(RathalosEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public RathalosEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)UmEntities.RATHALOS.get(), world);
   }

   public RathalosEntity(EntityType<RathalosEntity> type, Level world) {
      super(type, world);
      this.xpReward = 21;
      this.setNoAi(false);
      this.setMaxUpStep(1.2F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "rathalos");
      this.entityData.define(DATA_chooseSkill, 0);
      this.entityData.define(DATA_sleep, false);
      this.entityData.define(DATA_isAirStrike, false);
      this.entityData.define(DATA_isAirCharge, false);
      this.entityData.define(DATA_isAirSlam, false);
      this.entityData.define(DATA_onAir, false);
      this.entityData.define(DATA_isAlbino, false);
      this.entityData.define(DATA_isMelanistic, false);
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

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, true, false));   // GROID: they only fought back once hit
      this.goalSelector.addGoal(1, new com.groid.cinematics.added.beast.BeastEngageGoal(this, 1.1D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return 22.5625D;
         }
      });
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.9D));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, AnjanathEntity.class, false, false));
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(6, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.idle"));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.die"));
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.IN_FIRE)) {
         return false;
      } else {
         return source.is(DamageTypes.FALL) ? false : super.hurt(source, amount);
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DatachooseSkill", this.entityData.get(DATA_chooseSkill));
      compound.putBoolean("Datasleep", this.entityData.get(DATA_sleep));
      compound.putBoolean("DataisAirStrike", this.entityData.get(DATA_isAirStrike));
      compound.putBoolean("DataisAirCharge", this.entityData.get(DATA_isAirCharge));
      compound.putBoolean("DataisAirSlam", this.entityData.get(DATA_isAirSlam));
      compound.putBoolean("DataonAir", this.entityData.get(DATA_onAir));
      compound.putBoolean("DataisAlbino", this.entityData.get(DATA_isAlbino));
      compound.putBoolean("DataisMelanistic", this.entityData.get(DATA_isMelanistic));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DatachooseSkill")) {
         this.entityData.set(DATA_chooseSkill, compound.getInt("DatachooseSkill"));
      }

      if (compound.contains("Datasleep")) {
         this.entityData.set(DATA_sleep, compound.getBoolean("Datasleep"));
      }

      if (compound.contains("DataisAirStrike")) {
         this.entityData.set(DATA_isAirStrike, compound.getBoolean("DataisAirStrike"));
      }

      if (compound.contains("DataisAirCharge")) {
         this.entityData.set(DATA_isAirCharge, compound.getBoolean("DataisAirCharge"));
      }

      if (compound.contains("DataisAirSlam")) {
         this.entityData.set(DATA_isAirSlam, compound.getBoolean("DataisAirSlam"));
      }

      if (compound.contains("DataonAir")) {
         this.entityData.set(DATA_onAir, compound.getBoolean("DataonAir"));
      }

      if (compound.contains("DataisAlbino")) {
         this.entityData.set(DATA_isAlbino, compound.getBoolean("DataisAlbino"));
      }

      if (compound.contains("DataisMelanistic")) {
         this.entityData.set(DATA_isMelanistic, compound.getBoolean("DataisMelanistic"));
      }

   }

   public void baseTick() {
      super.baseTick();
      RathalosTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.5F);
   }

   public static void init() {
      SpawnPlacements.register((EntityType)UmEntities.RATHALOS.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(world, pos, random) && Mob.checkMobSpawnRules(entityType, world, reason, pos, random));
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 545.0D);
      builder = builder.add(Attributes.ARMOR, 32.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 11.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 48.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 1.6D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.rathalos.walk"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.rathalos.sprint")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.rathalos.idle"));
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
      if (this.deathTime == 20) {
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 7, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 7, this::procedurePredicate).setAnimationSpeed(UmCombat.TEMPO)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   // GROID: hit zones on the model's own bones, weak and armored (added/beast/BeastParts)
   private final com.groid.cinematics.added.beast.BeastParts groidParts = com.groid.cinematics.added.beast.BeastParts.of(this);

   public com.groid.cinematics.added.beast.BeastParts groid$parts() {
      return this.groidParts;
   }

   @Override
   public boolean isMultipartEntity() {
      return this.groidParts != null;
   }

   @Override
   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groidParts == null ? null : this.groidParts.parts();
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.groidParts != null) this.groidParts.setIds(id);
   }

   @Override
   public boolean isPickable() {
      return this.groidParts == null && super.isPickable();   // the zones take the hits
   }
}
