package com.groid.cinematics.added.m3h.entity;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.M3hEntities;
import com.groid.cinematics.added.m3h.procedures.AggroProcedureProcedure;
import com.groid.cinematics.added.m3h.procedures.PlesiothRoarResetProcedure;
import com.groid.cinematics.added.m3h.procedures.PlesiothTimerProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FollowBoatGoal;
import com.groid.cinematics.added.m3h.M3hMeleeGoal;   // GROID: the original's MeleeAttackGoal, stopping at body contact
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;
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

public class PlesiothEntity extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_plesattacks = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_plesroar = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_plesrage = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_plesrageroar = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_plesWA = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_plesistrength = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_plesitheme = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_plesiroarparticles = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_questvariant = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_themeless = SynchedEntityData.defineId(PlesiothEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public PlesiothEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)M3hEntities.PLESIOTH.get(), world);
   }

   public PlesiothEntity(EntityType type, Level world) {
      super(type, world);
      this.xpReward = 1450;
      this.setNoAi(false);
      this.setMaxUpStep(1.8F);
      this.setPersistenceRequired();
      this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
      this.moveControl = new MoveControl(this) {
         public void tick() {
            if (PlesiothEntity.this.isInWater()) {
               PlesiothEntity.this.setDeltaMovement(PlesiothEntity.this.getDeltaMovement().add(0.0D, 0.005D, 0.0D));
            }

            if (this.operation == MoveControl.Operation.MOVE_TO && PlesiothEntity.this.distanceToSqr(this.wantedX, this.wantedY, this.wantedZ) > 0.25D) {   // GROID: any wanted point, not only along a path
               double dx = this.wantedX - PlesiothEntity.this.getX();
               double dy = this.wantedY - PlesiothEntity.this.getY();
               double dz = this.wantedZ - PlesiothEntity.this.getZ();
               float f = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
               float f1 = (float)(this.speedModifier * PlesiothEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
               PlesiothEntity.this.setYRot(this.rotlerp(PlesiothEntity.this.getYRot(), f, 10.0F));
               PlesiothEntity.this.yBodyRot = PlesiothEntity.this.getYRot();
               PlesiothEntity.this.yHeadRot = PlesiothEntity.this.getYRot();
               if (PlesiothEntity.this.isInWater()) {
                  PlesiothEntity.this.setSpeed((float)PlesiothEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());
                  float f2 = -((float)(Mth.atan2(dy, (double)((float)Math.sqrt(dx * dx + dz * dz))) * (180D / Math.PI)));
                  f2 = Mth.clamp(Mth.wrapDegrees(f2), -85.0F, 85.0F);
                  PlesiothEntity.this.setXRot(this.rotlerp(PlesiothEntity.this.getXRot(), f2, 5.0F));
                  float f3 = Mth.cos(PlesiothEntity.this.getXRot() * ((float)Math.PI / 180F));
                  PlesiothEntity.this.setZza(f3 * f1);
                  PlesiothEntity.this.setYya((float)((double)f1 * dy));
               } else {
                  PlesiothEntity.this.setSpeed(f1 * 0.5F);   // GROID: 0.05 in the original
               }
            } else {
               PlesiothEntity.this.setSpeed(0.0F);
               PlesiothEntity.this.setYya(0.0F);
               PlesiothEntity.this.setZza(0.0F);
            }

         }
      };
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "plesiothremastertexture");
      this.entityData.define(DATA_plesattacks, false);
      this.entityData.define(DATA_plesroar, true);
      this.entityData.define(DATA_plesrage, false);
      this.entityData.define(DATA_plesrageroar, true);
      this.entityData.define(DATA_plesWA, false);
      this.entityData.define(DATA_plesistrength, 0);
      this.entityData.define(DATA_plesitheme, true);
      this.entityData.define(DATA_plesiroarparticles, false);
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

   protected PathNavigation createNavigation(Level world) {
      return new WaterBoundPathNavigation(this, world);
   }


   // GROID: a ground path out of water, the water path in it
   private final PathNavigation landNavigation = new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, this.level());
   private PathNavigation waterNavigation;

   public void aiStep() {
      if (this.waterNavigation == null) this.waterNavigation = this.navigation;
      PathNavigation want = this.isInWater() ? this.waterNavigation : this.landNavigation;
      if (this.navigation != want) {
         this.navigation.stop();
         this.navigation = want;
      }
      super.aiStep();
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
      this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0D, 40));
      this.goalSelector.addGoal(5, new FollowBoatGoal(this));
      this.targetSelector.addGoal(6, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_amphibianambient"));
   }

   public void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.gravel.step")), 0.15F, 1.0F);
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_amphibianambient"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wither.death"));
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
      PlesiothRoarResetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this, source.getEntity());
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("Dataplesattacks", this.entityData.get(DATA_plesattacks));
      compound.putBoolean("Dataplesroar", this.entityData.get(DATA_plesroar));
      compound.putBoolean("Dataplesrage", this.entityData.get(DATA_plesrage));
      compound.putBoolean("Dataplesrageroar", this.entityData.get(DATA_plesrageroar));
      compound.putBoolean("DataplesWA", this.entityData.get(DATA_plesWA));
      compound.putInt("Dataplesistrength", this.entityData.get(DATA_plesistrength));
      compound.putBoolean("Dataplesitheme", this.entityData.get(DATA_plesitheme));
      compound.putBoolean("Dataplesiroarparticles", this.entityData.get(DATA_plesiroarparticles));
      compound.putBoolean("Dataquestvariant", this.entityData.get(DATA_questvariant));
      compound.putBoolean("Datathemeless", this.entityData.get(DATA_themeless));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("Dataplesattacks")) {
         this.entityData.set(DATA_plesattacks, compound.getBoolean("Dataplesattacks"));
      }

      if (compound.contains("Dataplesroar")) {
         this.entityData.set(DATA_plesroar, compound.getBoolean("Dataplesroar"));
      }

      if (compound.contains("Dataplesrage")) {
         this.entityData.set(DATA_plesrage, compound.getBoolean("Dataplesrage"));
      }

      if (compound.contains("Dataplesrageroar")) {
         this.entityData.set(DATA_plesrageroar, compound.getBoolean("Dataplesrageroar"));
      }

      if (compound.contains("DataplesWA")) {
         this.entityData.set(DATA_plesWA, compound.getBoolean("DataplesWA"));
      }

      if (compound.contains("Dataplesistrength")) {
         this.entityData.set(DATA_plesistrength, compound.getInt("Dataplesistrength"));
      }

      if (compound.contains("Dataplesitheme")) {
         this.entityData.set(DATA_plesitheme, compound.getBoolean("Dataplesitheme"));
      }

      if (compound.contains("Dataplesiroarparticles")) {
         this.entityData.set(DATA_plesiroarparticles, compound.getBoolean("Dataplesiroarparticles"));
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
      PlesiothTimerProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public boolean canBreatheUnderwater() {
      return true;
   }

   public boolean checkSpawnObstruction(LevelReader world) {
      return world.isUnobstructed(this);
   }

   public boolean isPushedByFluid() {
      return false;
   }

   public boolean isPushable() {
      return false;   // GROID: a giant: it pushes players out of its box, a player does not shove it (it slid)
   }



   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.35D);
      builder = builder.add(Attributes.MAX_HEALTH, 1000.0D);   // GROID 0.199: on the pack scale beside the Unnamed beasts
      builder = builder.add(Attributes.ARMOR, 20.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 22.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 40.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 999.0D);
      return builder.add((Attribute)ForgeMod.SWIM_SPEED.get(), 3.2D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("swim"));
      } else if (this.isDeadOrDying()) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("death"));
      } else if (this.isInWaterOrBubble()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("swim"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("swim")) : event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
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
