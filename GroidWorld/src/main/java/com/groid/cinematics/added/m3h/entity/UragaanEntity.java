package com.groid.cinematics.added.m3h.entity;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.SlowRotMoveControl;
import com.groid.cinematics.added.m3h.M3hEntities;
import com.groid.cinematics.added.m3h.procedures.AggroProcedureProcedure;
import com.groid.cinematics.added.m3h.procedures.UragaanRoarResetProcedure;
import com.groid.cinematics.added.m3h.procedures.UragaanTimerProcedure;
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
import com.groid.cinematics.added.m3h.M3hMeleeGoal;   // GROID: the original's MeleeAttackGoal, stopping at body contact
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

public class UragaanEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder, com.groid.cinematics.added.beast.BeastGait.OwnLoop {
   /** GROID 0.269: rolling (UragaanRoll), its whole body is the ball's loop. */
   @Override
   public String ownLoop() {
      return this.entityData.get(DATA_groidroll) ? "roll_loop" : null;
   }

   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_uragaanattack = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragaanroar = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragaanrage = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragaanrageroar = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragaanWA = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_uragstrength = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_uragtheme = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragroarparticles = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_uragaanrolling = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_questvariant = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_themeless = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_groidroll = SynchedEntityData.defineId(UragaanEntity.class, EntityDataSerializers.BOOLEAN);   // GROID 0.269: UragaanRoll's ball
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public UragaanEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)M3hEntities.URAGAAN.get(), world);
   }

   public UragaanEntity(EntityType type, Level world) {
      super(type, world);
      this.xpReward = 1000;
      this.setNoAi(false);
      this.setMaxUpStep(1.8F);
      this.setPersistenceRequired();
      this.moveControl = new SlowRotMoveControl(this);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "uragaanremastertexture");
      this.entityData.define(DATA_uragaanattack, false);
      this.entityData.define(DATA_groidroll, false);
      this.entityData.define(DATA_uragaanroar, true);
      this.entityData.define(DATA_uragaanrage, false);
      this.entityData.define(DATA_uragaanrageroar, true);
      this.entityData.define(DATA_uragaanWA, false);
      this.entityData.define(DATA_uragstrength, 0);
      this.entityData.define(DATA_uragtheme, true);
      this.entityData.define(DATA_uragroarparticles, false);
      this.entityData.define(DATA_uragaanrolling, false);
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
      this.goalSelector.addGoal(1, new M3hMeleeGoal(this, 1.2D, true) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());
         }
      });
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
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
      UragaanRoarResetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this, source.getEntity());
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("Datauragaanattack", this.entityData.get(DATA_uragaanattack));
      compound.putBoolean("Datauragaanroar", this.entityData.get(DATA_uragaanroar));
      compound.putBoolean("Datauragaanrage", this.entityData.get(DATA_uragaanrage));
      compound.putBoolean("Datauragaanrageroar", this.entityData.get(DATA_uragaanrageroar));
      compound.putBoolean("DatauragaanWA", this.entityData.get(DATA_uragaanWA));
      compound.putInt("Datauragstrength", this.entityData.get(DATA_uragstrength));
      compound.putBoolean("Datauragtheme", this.entityData.get(DATA_uragtheme));
      compound.putBoolean("Datauragroarparticles", this.entityData.get(DATA_uragroarparticles));
      compound.putBoolean("Datauragaanrolling", this.entityData.get(DATA_uragaanrolling));
      compound.putBoolean("Dataquestvariant", this.entityData.get(DATA_questvariant));
      compound.putBoolean("Datathemeless", this.entityData.get(DATA_themeless));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("Datauragaanattack")) {
         this.entityData.set(DATA_uragaanattack, compound.getBoolean("Datauragaanattack"));
      }

      if (compound.contains("Datauragaanroar")) {
         this.entityData.set(DATA_uragaanroar, compound.getBoolean("Datauragaanroar"));
      }

      if (compound.contains("Datauragaanrage")) {
         this.entityData.set(DATA_uragaanrage, compound.getBoolean("Datauragaanrage"));
      }

      if (compound.contains("Datauragaanrageroar")) {
         this.entityData.set(DATA_uragaanrageroar, compound.getBoolean("Datauragaanrageroar"));
      }

      if (compound.contains("DatauragaanWA")) {
         this.entityData.set(DATA_uragaanWA, compound.getBoolean("DatauragaanWA"));
      }

      if (compound.contains("Datauragstrength")) {
         this.entityData.set(DATA_uragstrength, compound.getInt("Datauragstrength"));
      }

      if (compound.contains("Datauragtheme")) {
         this.entityData.set(DATA_uragtheme, compound.getBoolean("Datauragtheme"));
      }

      if (compound.contains("Datauragroarparticles")) {
         this.entityData.set(DATA_uragroarparticles, compound.getBoolean("Datauragroarparticles"));
      }

      if (compound.contains("Datauragaanrolling")) {
         this.entityData.set(DATA_uragaanrolling, compound.getBoolean("Datauragaanrolling"));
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
      com.groid.cinematics.added.m3h.UragaanRoll.tick(this);   // GROID 0.269: it rolls everywhere (its main way to move)
      com.groid.cinematics.added.m3h.procedures.UragaanROARProcedure.roll(this.level(), this.getX(), this.getY(), this.getZ(), this);   // GROID 0.269: its per-tick motion (the mod ran it from a target event that our AI rarely fires: it stayed put)
      UragaanTimerProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public boolean isPushable() {
      return false;   // GROID: a giant: it pushes players out of its box, a player does not shove it (it slid)
   }



   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 1150.0D);   // GROID 0.199: on the pack scale beside the Unnamed beasts
      builder = builder.add(Attributes.ARMOR, 30.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 26.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 40.0D);
      return builder.add(Attributes.KNOCKBACK_RESISTANCE, 999.0D);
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
      if (this.deathTime == 60) {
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
      data.add(new AnimationController[]{com.groid.cinematics.added.beast.BeastAnim.Body.of(this, null)});   // GROID 0.250: the action (BeastAnim); its movement is a blend space (BeastPose)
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
