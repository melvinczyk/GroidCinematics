package com.groid.cinematics.added.m3h.entity;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.SlowRotMoveControl;
import com.groid.cinematics.added.m3h.M3hEntities;
import com.groid.cinematics.added.m3h.procedures.AggroProcedureProcedure;
import com.groid.cinematics.added.m3h.procedures.BasariosRoarResetProcedure;
import com.groid.cinematics.added.m3h.procedures.BasariosTimerProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
import com.groid.cinematics.added.m3h.M3hMeleeGoal;   // GROID: the original's MeleeAttackGoal, stopping at body contact
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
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

public class BasariosEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_basariosattack = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basariosroar = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basariosrage = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basariosrageroar = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basariosWA = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basariosprojectiletimer = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_basariosstrength = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_basartheme = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_basaroarparticles = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_questvariant = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_themeless = SynchedEntityData.defineId(BasariosEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public BasariosEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)M3hEntities.BASARIOS.get(), world);
   }

   public BasariosEntity(EntityType type, Level world) {
      super(type, world);
      this.xpReward = 1250;
      this.setNoAi(false);
      this.setMaxUpStep(1.8F);
      this.setPersistenceRequired();
      this.moveControl = new SlowRotMoveControl(this);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "basariosremastertexture");
      this.entityData.define(DATA_basariosattack, false);
      this.entityData.define(DATA_basariosroar, true);
      this.entityData.define(DATA_basariosrage, false);
      this.entityData.define(DATA_basariosrageroar, true);
      this.entityData.define(DATA_basariosWA, false);
      this.entityData.define(DATA_basariosprojectiletimer, false);
      this.entityData.define(DATA_basariosstrength, 0);
      this.entityData.define(DATA_basartheme, true);
      this.entityData.define(DATA_basaroarparticles, false);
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
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, ServerPlayer.class, true, false));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true, false));
      this.goalSelector.addGoal(3, new M3hMeleeGoal(this, 1.2D, true) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());
         }
      });
      this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
      this.targetSelector.addGoal(5, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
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
      this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.dripstone_block.step")), 0.15F, 1.0F);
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
      BasariosRoarResetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this, source.getEntity());
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("Databasariosattack", this.entityData.get(DATA_basariosattack));
      compound.putBoolean("Databasariosroar", this.entityData.get(DATA_basariosroar));
      compound.putBoolean("Databasariosrage", this.entityData.get(DATA_basariosrage));
      compound.putBoolean("Databasariosrageroar", this.entityData.get(DATA_basariosrageroar));
      compound.putBoolean("DatabasariosWA", this.entityData.get(DATA_basariosWA));
      compound.putBoolean("Databasariosprojectiletimer", this.entityData.get(DATA_basariosprojectiletimer));
      compound.putInt("Databasariosstrength", this.entityData.get(DATA_basariosstrength));
      compound.putBoolean("Databasartheme", this.entityData.get(DATA_basartheme));
      compound.putBoolean("Databasaroarparticles", this.entityData.get(DATA_basaroarparticles));
      compound.putBoolean("Dataquestvariant", this.entityData.get(DATA_questvariant));
      compound.putBoolean("Datathemeless", this.entityData.get(DATA_themeless));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("Databasariosattack")) {
         this.entityData.set(DATA_basariosattack, compound.getBoolean("Databasariosattack"));
      }

      if (compound.contains("Databasariosroar")) {
         this.entityData.set(DATA_basariosroar, compound.getBoolean("Databasariosroar"));
      }

      if (compound.contains("Databasariosrage")) {
         this.entityData.set(DATA_basariosrage, compound.getBoolean("Databasariosrage"));
      }

      if (compound.contains("Databasariosrageroar")) {
         this.entityData.set(DATA_basariosrageroar, compound.getBoolean("Databasariosrageroar"));
      }

      if (compound.contains("DatabasariosWA")) {
         this.entityData.set(DATA_basariosWA, compound.getBoolean("DatabasariosWA"));
      }

      if (compound.contains("Databasariosprojectiletimer")) {
         this.entityData.set(DATA_basariosprojectiletimer, compound.getBoolean("Databasariosprojectiletimer"));
      }

      if (compound.contains("Databasariosstrength")) {
         this.entityData.set(DATA_basariosstrength, compound.getInt("Databasariosstrength"));
      }

      if (compound.contains("Databasartheme")) {
         this.entityData.set(DATA_basartheme, compound.getBoolean("Databasartheme"));
      }

      if (compound.contains("Databasaroarparticles")) {
         this.entityData.set(DATA_basaroarparticles, compound.getBoolean("Databasaroarparticles"));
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
      BasariosTimerProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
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

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 560.0D);
      builder = builder.add(Attributes.ARMOR, 40.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 12.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 40.0D);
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
      if (this.deathTime == 95) {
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 5, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 3, this::procedurePredicate).setAnimationSpeed(M3hCombat.TEMPO)});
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
