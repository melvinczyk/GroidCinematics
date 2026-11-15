package com.groid.cinematics.added.unnamed.entity;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmEntities;
import com.groid.cinematics.added.unnamed.procedures.GreatGirrosTickUpdateProcedure;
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
import net.minecraft.world.entity.AreaEffectCloud;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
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

public class GreatGirrosEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_chooseSkill = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_headRamTrue = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_paralysisMeter = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_sleep = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isAlbino = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_isMelanistic = SynchedEntityData.defineId(GreatGirrosEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public GreatGirrosEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)UmEntities.GREAT_GIRROS.get(), world);
   }

   public GreatGirrosEntity(EntityType<GreatGirrosEntity> type, Level world) {
      super(type, world);
      this.moveControl = new com.groid.cinematics.added.beast.BeastMoveControl(this);   // GROID: it swings round, it does not snap
      this.xpReward = 8;
      this.setNoAi(false);
      this.setMaxUpStep(2.0F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "great_girros");
      this.entityData.define(DATA_chooseSkill, 0);
      this.entityData.define(DATA_headRamTrue, false);
      this.entityData.define(DATA_paralysisMeter, 0);
      this.entityData.define(DATA_sleep, false);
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
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, false, false));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Animal.class, false, false));
      this.goalSelector.addGoal(3, new com.groid.cinematics.added.beast.BeastEngageGoal(this, 1.0D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return 6.25D;
         }
      });
      this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.85D));
      this.targetSelector.addGoal(5, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(7, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.idle"));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.die"));
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud)) {
         if (source.is(DamageTypes.WITHER)) {
            return false;
         } else {
            return source.is(DamageTypes.WITHER_SKULL) ? false : super.hurt(source, amount);
         }
      } else {
         return false;
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DatachooseSkill", this.entityData.get(DATA_chooseSkill));
      compound.putBoolean("DataheadRamTrue", this.entityData.get(DATA_headRamTrue));
      compound.putInt("DataparalysisMeter", this.entityData.get(DATA_paralysisMeter));
      compound.putBoolean("Datasleep", this.entityData.get(DATA_sleep));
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

      if (compound.contains("DataheadRamTrue")) {
         this.entityData.set(DATA_headRamTrue, compound.getBoolean("DataheadRamTrue"));
      }

      if (compound.contains("DataparalysisMeter")) {
         this.entityData.set(DATA_paralysisMeter, compound.getInt("DataparalysisMeter"));
      }

      if (compound.contains("Datasleep")) {
         this.entityData.set(DATA_sleep, compound.getBoolean("Datasleep"));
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
      GreatGirrosTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.1F);
   }

   public static void init() {
      SpawnPlacements.register((EntityType)UmEntities.GREAT_GIRROS.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(world, pos, random) && Mob.checkMobSpawnRules(entityType, world, reason, pos, random));
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 600.0D);
      builder = builder.add(Attributes.ARMOR, 10.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 15.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 32.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return com.groid.cinematics.added.beast.BeastGait.movement(this, event);   // GROID: idle, walk or run by its real speed (BeastGait)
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
      if (this.deathTime == com.groid.cinematics.added.beast.Hunt.deathTicks(this, 20)) {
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
      data.add(new AnimationController[]{new com.groid.cinematics.added.beast.BeastGait.Controller(this, "movement", 5, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 5, this::procedurePredicate).setAnimationSpeed(UmCombat.TEMPO)});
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

   @Override
   public boolean isPushable() {
      return false;   // GROID: a giant: it pushes players out of its box, a player does not shove it (it slid)
   }
}
