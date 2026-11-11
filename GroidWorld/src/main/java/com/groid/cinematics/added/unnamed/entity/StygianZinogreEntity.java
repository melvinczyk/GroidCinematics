package com.groid.cinematics.added.unnamed.entity;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmEntities;
import com.groid.cinematics.added.unnamed.procedures.StygianZinogreTickUpdateProcedure;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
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

public class StygianZinogreEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_chooseSkill = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_enragedIsTrue = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_enragedDuration = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_isEnraged = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_midSkill = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_sleep = SynchedEntityData.defineId(StygianZinogreEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public StygianZinogreEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)UmEntities.STYGIAN_ZINOGRE.get(), world);
   }

   public StygianZinogreEntity(EntityType<StygianZinogreEntity> type, Level world) {
      super(type, world);
      this.xpReward = 20;
      this.setNoAi(false);
      this.setMaxUpStep(1.2F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "stygian_zinogre");
      this.entityData.define(DATA_chooseSkill, 0);
      this.entityData.define(DATA_enragedIsTrue, false);
      this.entityData.define(DATA_enragedDuration, 0);
      this.entityData.define(DATA_isEnraged, false);
      this.entityData.define(DATA_midSkill, false);
      this.entityData.define(DATA_sleep, false);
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
      this.goalSelector.addGoal(1, new com.groid.cinematics.added.beast.BeastEngageGoal(this, 1.25D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return 16.0D;
         }
      });
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D));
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

   public void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.idle")), 0.15F, 1.0F);
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.die"));
   }

   public boolean hurt(DamageSource source, float amount) {
      return source.is(DamageTypes.LIGHTNING_BOLT) ? false : super.hurt(source, amount);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DatachooseSkill", this.entityData.get(DATA_chooseSkill));
      compound.putBoolean("DataenragedIsTrue", this.entityData.get(DATA_enragedIsTrue));
      compound.putInt("DataenragedDuration", this.entityData.get(DATA_enragedDuration));
      compound.putBoolean("DataisEnraged", this.entityData.get(DATA_isEnraged));
      compound.putBoolean("DatamidSkill", this.entityData.get(DATA_midSkill));
      compound.putBoolean("Datasleep", this.entityData.get(DATA_sleep));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DatachooseSkill")) {
         this.entityData.set(DATA_chooseSkill, compound.getInt("DatachooseSkill"));
      }

      if (compound.contains("DataenragedIsTrue")) {
         this.entityData.set(DATA_enragedIsTrue, compound.getBoolean("DataenragedIsTrue"));
      }

      if (compound.contains("DataenragedDuration")) {
         this.entityData.set(DATA_enragedDuration, compound.getInt("DataenragedDuration"));
      }

      if (compound.contains("DataisEnraged")) {
         this.entityData.set(DATA_isEnraged, compound.getBoolean("DataisEnraged"));
      }

      if (compound.contains("DatamidSkill")) {
         this.entityData.set(DATA_midSkill, compound.getBoolean("DatamidSkill"));
      }

      if (compound.contains("Datasleep")) {
         this.entityData.set(DATA_sleep, compound.getBoolean("Datasleep"));
      }

   }

   public void baseTick() {
      super.baseTick();
      StygianZinogreTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.45F);
   }

   public static void init() {
      SpawnPlacements.register((EntityType)UmEntities.STYGIAN_ZINOGRE.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(world, pos, random) && Mob.checkMobSpawnRules(entityType, world, reason, pos, random));
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 600.0D);
      builder = builder.add(Attributes.ARMOR, 40.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 10.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 32.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 0.9D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.zinogre.walk"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.zinogre.sprint")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.zinogre.idle"));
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 4, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 4, this::procedurePredicate).setAnimationSpeed(UmCombat.TEMPO)});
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
