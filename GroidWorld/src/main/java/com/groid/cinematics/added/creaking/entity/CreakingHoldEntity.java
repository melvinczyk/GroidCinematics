package com.groid.cinematics.added.creaking.entity;

import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.CreakingEntityIsHurtProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingHoldEntityDiesProcedure;
import com.groid.cinematics.added.creaking.procedures.CreakingonentitytickupdateProcedure;
import com.groid.cinematics.added.creaking.procedures.WanderAroundconditionProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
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

public class CreakingHoldEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_Warches = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> DATA_Target_entity = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_X_Block = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Y_Block = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Z_Block = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Hurt = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Spawning = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Hit_Regulator = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Targeting = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Hold = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Attack = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Boss_fight = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Wall_Climb = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Stoped = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Far = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_X_radius = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Z_radius = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Prum_Radius = SynchedEntityData.defineId(CreakingHoldEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public CreakingHoldEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.CREAKING_HOLD.get(), world);
   }

   public CreakingHoldEntity(EntityType<CreakingHoldEntity> type, Level world) {
      super(type, world);
      this.xpReward = 3;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "creaking_hold");
      this.entityData.define(DATA_Warches, 0);
      this.entityData.define(DATA_Target_entity, "null");
      this.entityData.define(DATA_X_Block, 0);
      this.entityData.define(DATA_Y_Block, 0);
      this.entityData.define(DATA_Z_Block, 0);
      this.entityData.define(DATA_Hurt, false);
      this.entityData.define(DATA_Spawning, false);
      this.entityData.define(DATA_Hit_Regulator, false);
      this.entityData.define(DATA_Targeting, false);
      this.entityData.define(DATA_Hold, false);
      this.entityData.define(DATA_Attack, false);
      this.entityData.define(DATA_Boss_fight, false);
      this.entityData.define(DATA_Wall_Climb, false);
      this.entityData.define(DATA_Stoped, false);
      this.entityData.define(DATA_Far, false);
      this.entityData.define(DATA_X_radius, 0);
      this.entityData.define(DATA_Z_radius, 0);
      this.entityData.define(DATA_Prum_Radius, 0);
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
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return 4.0D;
         }
      });
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D) {
         public boolean canUse() {
            double x = CreakingHoldEntity.this.getX();
            double y = CreakingHoldEntity.this.getY();
            double z = CreakingHoldEntity.this.getZ();
            Entity entity = CreakingHoldEntity.this;
            Level world = CreakingHoldEntity.this.level();
            return super.canUse() && WanderAroundconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingHoldEntity.this.getX();
            double y = CreakingHoldEntity.this.getY();
            double z = CreakingHoldEntity.this.getZ();
            Entity entity = CreakingHoldEntity.this;
            Level world = CreakingHoldEntity.this.level();
            return super.canContinueToUse() && WanderAroundconditionProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 64.0F));
      this.goalSelector.addGoal(4, new FloatGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      CreakingEntityIsHurtProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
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
      CreakingHoldEntityDiesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DataWarches", this.entityData.get(DATA_Warches));
      compound.putString("DataTarget_entity", (String)this.entityData.get(DATA_Target_entity));
      compound.putInt("DataX_Block", this.entityData.get(DATA_X_Block));
      compound.putInt("DataY_Block", this.entityData.get(DATA_Y_Block));
      compound.putInt("DataZ_Block", this.entityData.get(DATA_Z_Block));
      compound.putBoolean("DataHurt", this.entityData.get(DATA_Hurt));
      compound.putBoolean("DataSpawning", this.entityData.get(DATA_Spawning));
      compound.putBoolean("DataHit_Regulator", this.entityData.get(DATA_Hit_Regulator));
      compound.putBoolean("DataTargeting", this.entityData.get(DATA_Targeting));
      compound.putBoolean("DataHold", this.entityData.get(DATA_Hold));
      compound.putBoolean("DataAttack", this.entityData.get(DATA_Attack));
      compound.putBoolean("DataBoss_fight", this.entityData.get(DATA_Boss_fight));
      compound.putBoolean("DataWall_Climb", this.entityData.get(DATA_Wall_Climb));
      compound.putBoolean("DataStoped", this.entityData.get(DATA_Stoped));
      compound.putBoolean("DataFar", this.entityData.get(DATA_Far));
      compound.putInt("DataX_radius", this.entityData.get(DATA_X_radius));
      compound.putInt("DataZ_radius", this.entityData.get(DATA_Z_radius));
      compound.putInt("DataPrum_Radius", this.entityData.get(DATA_Prum_Radius));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataWarches")) {
         this.entityData.set(DATA_Warches, compound.getInt("DataWarches"));
      }

      if (compound.contains("DataTarget_entity")) {
         this.entityData.set(DATA_Target_entity, compound.getString("DataTarget_entity"));
      }

      if (compound.contains("DataX_Block")) {
         this.entityData.set(DATA_X_Block, compound.getInt("DataX_Block"));
      }

      if (compound.contains("DataY_Block")) {
         this.entityData.set(DATA_Y_Block, compound.getInt("DataY_Block"));
      }

      if (compound.contains("DataZ_Block")) {
         this.entityData.set(DATA_Z_Block, compound.getInt("DataZ_Block"));
      }

      if (compound.contains("DataHurt")) {
         this.entityData.set(DATA_Hurt, compound.getBoolean("DataHurt"));
      }

      if (compound.contains("DataSpawning")) {
         this.entityData.set(DATA_Spawning, compound.getBoolean("DataSpawning"));
      }

      if (compound.contains("DataHit_Regulator")) {
         this.entityData.set(DATA_Hit_Regulator, compound.getBoolean("DataHit_Regulator"));
      }

      if (compound.contains("DataTargeting")) {
         this.entityData.set(DATA_Targeting, compound.getBoolean("DataTargeting"));
      }

      if (compound.contains("DataHold")) {
         this.entityData.set(DATA_Hold, compound.getBoolean("DataHold"));
      }

      if (compound.contains("DataAttack")) {
         this.entityData.set(DATA_Attack, compound.getBoolean("DataAttack"));
      }

      if (compound.contains("DataBoss_fight")) {
         this.entityData.set(DATA_Boss_fight, compound.getBoolean("DataBoss_fight"));
      }

      if (compound.contains("DataWall_Climb")) {
         this.entityData.set(DATA_Wall_Climb, compound.getBoolean("DataWall_Climb"));
      }

      if (compound.contains("DataStoped")) {
         this.entityData.set(DATA_Stoped, compound.getBoolean("DataStoped"));
      }

      if (compound.contains("DataFar")) {
         this.entityData.set(DATA_Far, compound.getBoolean("DataFar"));
      }

      if (compound.contains("DataX_radius")) {
         this.entityData.set(DATA_X_radius, compound.getInt("DataX_radius"));
      }

      if (compound.contains("DataZ_radius")) {
         this.entityData.set(DATA_Z_radius, compound.getInt("DataZ_radius"));
      }

      if (compound.contains("DataPrum_Radius")) {
         this.entityData.set(DATA_Prum_Radius, compound.getInt("DataPrum_Radius"));
      }

   }

   public void baseTick() {
      super.baseTick();
      CreakingonentitytickupdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.2F);
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 400.0D);
      builder = builder.add(Attributes.ARMOR, 50.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 4.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 40.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 4.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 1.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_hold.walk"));
      } else if (this.isShiftKeyDown()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_hold.hold"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_hold.attack")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_hold.idle"));
      }
   }

   private PlayState attackingPredicate(AnimationState event) {
      double d1 = this.getX() - this.xOld;
      double d0 = this.getZ() - this.zOld;
      float velocity = (float)Math.sqrt(d1 * d1 + d0 * d0);
      if (this.getAttackAnim(event.getPartialTick()) > 0.0F && !this.swinging) {
         this.swinging = true;
         this.lastSwing = this.level().getGameTime();
      }

      if (this.swinging && this.lastSwing + 7L <= this.level().getGameTime()) {
         this.swinging = false;
      }

      if (this.swinging && event.getController().getAnimationState() == State.STOPPED) {
         event.getController().forceAnimationReset();
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.creaking_hold.attack"));
      } else {
         return PlayState.CONTINUE;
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 3, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "attacking", 3, this::attackingPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 3, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
