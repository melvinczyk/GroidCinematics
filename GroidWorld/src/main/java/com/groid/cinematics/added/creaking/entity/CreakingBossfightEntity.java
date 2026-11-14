package com.groid.cinematics.added.creaking.entity;

import javax.annotation.Nullable;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.BossFighLookingConditionsProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingBossfightEntityDiesProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingBossfightOnEntityTickUpdateProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingBossfightOnInitialEntitySpawnProcedure;
import com.groid.cinematics.added.creaking.procedures.LookingconditionProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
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

public class CreakingBossfightEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_Nervs_Damage = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Locating = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Anger_Level = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Death = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Cealing = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Spawning = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Cooldown = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Shild_Down = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Spawnin_Mobs = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Near_Attack = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Shok_wawe = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Attacking = SynchedEntityData.defineId(CreakingBossfightEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), BossBarColor.YELLOW, BossBarOverlay.NOTCHED_10);
   String prevAnim = "empty";

   public CreakingBossfightEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.CREAKING_BOSSFIGHT.get(), world);
   }

   public CreakingBossfightEntity(EntityType<CreakingBossfightEntity> type, Level world) {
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
      this.entityData.define(DATA_Nervs_Damage, false);
      this.entityData.define(DATA_Locating, false);
      this.entityData.define(DATA_Anger_Level, 0);
      this.entityData.define(DATA_Death, false);
      this.entityData.define(DATA_Cealing, false);
      this.entityData.define(DATA_Spawning, false);
      this.entityData.define(DATA_Cooldown, 0);
      this.entityData.define(DATA_Shild_Down, 0);
      this.entityData.define(DATA_Spawnin_Mobs, false);
      this.entityData.define(DATA_Near_Attack, false);
      this.entityData.define(DATA_Shok_wawe, false);
      this.entityData.define(DATA_Attacking, false);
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
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());
         }

         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && BossFighLookingConditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && BossFighLookingConditionsProcedure.execute(entity);
         }
      });
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false, true) {
         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && BossFighLookingConditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && BossFighLookingConditionsProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D) {
         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && BossFighLookingConditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && BossFighLookingConditionsProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F) {
         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && BossFighLookingConditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && BossFighLookingConditionsProcedure.execute(entity);
         }
      });
      this.targetSelector.addGoal(5, new HurtByTargetGoal(this) {
         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && BossFighLookingConditionsProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && BossFighLookingConditionsProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this) {
         public boolean canUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canUse() && LookingconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingBossfightEntity.this.getX();
            double y = CreakingBossfightEntity.this.getY();
            double z = CreakingBossfightEntity.this.getZ();
            Entity entity = CreakingBossfightEntity.this;
            Level world = CreakingBossfightEntity.this.level();
            return super.canContinueToUse() && LookingconditionProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(7, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.death"));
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
      CreakingBossfightEntityDiesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
      CreakingBossfightOnInitialEntitySpawnProcedure.execute(world, this.getX(), this.getY(), this.getZ(), this);
      return retval;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("DataNervs_Damage", this.entityData.get(DATA_Nervs_Damage));
      compound.putBoolean("DataLocating", this.entityData.get(DATA_Locating));
      compound.putInt("DataAnger_Level", this.entityData.get(DATA_Anger_Level));
      compound.putBoolean("DataDeath", this.entityData.get(DATA_Death));
      compound.putBoolean("DataCealing", this.entityData.get(DATA_Cealing));
      compound.putBoolean("DataSpawning", this.entityData.get(DATA_Spawning));
      compound.putInt("DataCooldown", this.entityData.get(DATA_Cooldown));
      compound.putInt("DataShild_Down", this.entityData.get(DATA_Shild_Down));
      compound.putBoolean("DataSpawnin_Mobs", this.entityData.get(DATA_Spawnin_Mobs));
      compound.putBoolean("DataNear_Attack", this.entityData.get(DATA_Near_Attack));
      compound.putBoolean("DataShok_wawe", this.entityData.get(DATA_Shok_wawe));
      compound.putBoolean("DataAttacking", this.entityData.get(DATA_Attacking));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataNervs_Damage")) {
         this.entityData.set(DATA_Nervs_Damage, compound.getBoolean("DataNervs_Damage"));
      }

      if (compound.contains("DataLocating")) {
         this.entityData.set(DATA_Locating, compound.getBoolean("DataLocating"));
      }

      if (compound.contains("DataAnger_Level")) {
         this.entityData.set(DATA_Anger_Level, compound.getInt("DataAnger_Level"));
      }

      if (compound.contains("DataDeath")) {
         this.entityData.set(DATA_Death, compound.getBoolean("DataDeath"));
      }

      if (compound.contains("DataCealing")) {
         this.entityData.set(DATA_Cealing, compound.getBoolean("DataCealing"));
      }

      if (compound.contains("DataSpawning")) {
         this.entityData.set(DATA_Spawning, compound.getBoolean("DataSpawning"));
      }

      if (compound.contains("DataCooldown")) {
         this.entityData.set(DATA_Cooldown, compound.getInt("DataCooldown"));
      }

      if (compound.contains("DataShild_Down")) {
         this.entityData.set(DATA_Shild_Down, compound.getInt("DataShild_Down"));
      }

      if (compound.contains("DataSpawnin_Mobs")) {
         this.entityData.set(DATA_Spawnin_Mobs, compound.getBoolean("DataSpawnin_Mobs"));
      }

      if (compound.contains("DataNear_Attack")) {
         this.entityData.set(DATA_Near_Attack, compound.getBoolean("DataNear_Attack"));
      }

      if (compound.contains("DataShok_wawe")) {
         this.entityData.set(DATA_Shok_wawe, compound.getBoolean("DataShok_wawe"));
      }

      if (compound.contains("DataAttacking")) {
         this.entityData.set(DATA_Attacking, compound.getBoolean("DataAttacking"));
      }

   }

   public void baseTick() {
      super.baseTick();
      CreakingBossfightOnEntityTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.4F);
   }

   public boolean canChangeDimensions() {
      return false;
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   public void customServerAiStep() {
      super.customServerAiStep();
      this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.27D);
      builder = builder.add(Attributes.MAX_HEALTH, 500.0D);
      builder = builder.add(Attributes.ARMOR, 10.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 48.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 4.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk_open"));
      } else if (this.isDeadOrDying()) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.creaking_boss.death"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk_open")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.idle_open"));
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
      if (this.deathTime == 80) {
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
