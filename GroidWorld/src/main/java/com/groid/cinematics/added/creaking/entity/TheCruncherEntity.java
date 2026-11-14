package com.groid.cinematics.added.creaking.entity;

import javax.annotation.Nullable;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.AttacktargetingProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingbossEntityDiesProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingbossOnEntityTickUpdate2Procedure;
import com.groid.cinematics.added.creaking.procedures.CreakingbossOnInitialEntitySpawnProcedure;
import com.groid.cinematics.added.creaking.procedures.LocatingconditionsProcedure;
import com.groid.cinematics.added.creaking.procedures.LookingconditionProcedure;
import com.groid.cinematics.added.creaking.procedures.TargetingconditionsProcedure;
import com.groid.cinematics.added.creaking.procedures.WalkingconditioProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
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

public class TheCruncherEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_Looked = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Targeting = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Nerves_Damage = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Locating = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Scaring = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Anger_Level = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Block_Locating = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Watching = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Death = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Anger_Player_Locating = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Attacking = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Atrtack_Targeting = SynchedEntityData.defineId(TheCruncherEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public TheCruncherEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.THE_CRUNCHER.get(), world);
   }

   public TheCruncherEntity(EntityType<TheCruncherEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "creaking_boss3");
      this.entityData.define(DATA_Looked, false);
      this.entityData.define(DATA_Targeting, false);
      this.entityData.define(DATA_Nerves_Damage, false);
      this.entityData.define(DATA_Locating, false);
      this.entityData.define(DATA_Scaring, false);
      this.entityData.define(DATA_Anger_Level, 0);
      this.entityData.define(DATA_Block_Locating, 0);
      this.entityData.define(DATA_Watching, false);
      this.entityData.define(DATA_Death, false);
      this.entityData.define(DATA_Anger_Player_Locating, false);
      this.entityData.define(DATA_Attacking, false);
      this.entityData.define(DATA_Atrtack_Targeting, false);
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
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());
         }

         public boolean canUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canUse() && LocatingconditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canContinueToUse() && LocatingconditionsProcedure.execute(entity);
         }
      });
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false, false) {
         public boolean canUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canUse() && AttacktargetingProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canContinueToUse() && AttacktargetingProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D) {
         public boolean canUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canUse() && WalkingconditioProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canContinueToUse() && WalkingconditioProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F) {
         public boolean canUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canUse() && TargetingconditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canContinueToUse() && TargetingconditionsProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this) {
         public boolean canUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canUse() && LookingconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = TheCruncherEntity.this.getX();
            double y = TheCruncherEntity.this.getY();
            double z = TheCruncherEntity.this.getZ();
            Entity entity = TheCruncherEntity.this;
            Level world = TheCruncherEntity.this.level();
            return super.canContinueToUse() && LookingconditionProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(6, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_walk")), 0.15F, 1.0F);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.IN_FIRE)) {
         return false;
      } else if (source.getDirectEntity() instanceof AbstractArrow) {
         return false;
      } else if (source.getDirectEntity() instanceof Player) {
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
         } else if (source.is(DamageTypes.TRIDENT)) {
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
      CreakingbossEntityDiesProcedure.execute(this.level());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
      CreakingbossOnInitialEntitySpawnProcedure.execute(world);
      return retval;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("DataLooked", this.entityData.get(DATA_Looked));
      compound.putBoolean("DataTargeting", this.entityData.get(DATA_Targeting));
      compound.putBoolean("DataNerves_Damage", this.entityData.get(DATA_Nerves_Damage));
      compound.putBoolean("DataLocating", this.entityData.get(DATA_Locating));
      compound.putBoolean("DataScaring", this.entityData.get(DATA_Scaring));
      compound.putInt("DataAnger_Level", this.entityData.get(DATA_Anger_Level));
      compound.putInt("DataBlock_Locating", this.entityData.get(DATA_Block_Locating));
      compound.putBoolean("DataWatching", this.entityData.get(DATA_Watching));
      compound.putBoolean("DataDeath", this.entityData.get(DATA_Death));
      compound.putBoolean("DataAnger_Player_Locating", this.entityData.get(DATA_Anger_Player_Locating));
      compound.putBoolean("DataAttacking", this.entityData.get(DATA_Attacking));
      compound.putBoolean("DataAtrtack_Targeting", this.entityData.get(DATA_Atrtack_Targeting));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataLooked")) {
         this.entityData.set(DATA_Looked, compound.getBoolean("DataLooked"));
      }

      if (compound.contains("DataTargeting")) {
         this.entityData.set(DATA_Targeting, compound.getBoolean("DataTargeting"));
      }

      if (compound.contains("DataNerves_Damage")) {
         this.entityData.set(DATA_Nerves_Damage, compound.getBoolean("DataNerves_Damage"));
      }

      if (compound.contains("DataLocating")) {
         this.entityData.set(DATA_Locating, compound.getBoolean("DataLocating"));
      }

      if (compound.contains("DataScaring")) {
         this.entityData.set(DATA_Scaring, compound.getBoolean("DataScaring"));
      }

      if (compound.contains("DataAnger_Level")) {
         this.entityData.set(DATA_Anger_Level, compound.getInt("DataAnger_Level"));
      }

      if (compound.contains("DataBlock_Locating")) {
         this.entityData.set(DATA_Block_Locating, compound.getInt("DataBlock_Locating"));
      }

      if (compound.contains("DataWatching")) {
         this.entityData.set(DATA_Watching, compound.getBoolean("DataWatching"));
      }

      if (compound.contains("DataDeath")) {
         this.entityData.set(DATA_Death, compound.getBoolean("DataDeath"));
      }

      if (compound.contains("DataAnger_Player_Locating")) {
         this.entityData.set(DATA_Anger_Player_Locating, compound.getBoolean("DataAnger_Player_Locating"));
      }

      if (compound.contains("DataAttacking")) {
         this.entityData.set(DATA_Attacking, compound.getBoolean("DataAttacking"));
      }

      if (compound.contains("DataAtrtack_Targeting")) {
         this.entityData.set(DATA_Atrtack_Targeting, compound.getBoolean("DataAtrtack_Targeting"));
      }

   }

   public void baseTick() {
      super.baseTick();
      CreakingbossOnEntityTickUpdate2Procedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.4F);
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2D);
      builder = builder.add(Attributes.MAX_HEALTH, 600.0D);
      builder = builder.add(Attributes.ARMOR, 10.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 180.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 4.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk"));
      } else if (this.isShiftKeyDown()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.idle_open"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk_open")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.idle"));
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
      if (this.deathTime == 5) {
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 6, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 6, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
