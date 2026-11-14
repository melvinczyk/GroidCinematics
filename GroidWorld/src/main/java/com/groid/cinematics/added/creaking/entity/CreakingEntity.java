package com.groid.cinematics.added.creaking.entity;

import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.CreakingEntityIsHurtProcedure;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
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

public class CreakingEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_Warches = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> DATA_Target_entity = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_X_Block = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Y_Block = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Z_Block = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Hurt = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Spawning = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Hit_Regulator = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Attack = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Boss_Fight = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Stoped = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Far = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_X_radius = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Y_radius = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Z_radius = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_Prum_Radius = SynchedEntityData.defineId(CreakingEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public CreakingEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.CREAKING.get(), world);
   }

   public CreakingEntity(EntityType<CreakingEntity> type, Level world) {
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
      this.entityData.define(TEXTURE, "creaking");
      this.entityData.define(DATA_Warches, 0);
      this.entityData.define(DATA_Target_entity, "null");
      this.entityData.define(DATA_X_Block, 0);
      this.entityData.define(DATA_Y_Block, 0);
      this.entityData.define(DATA_Z_Block, 0);
      this.entityData.define(DATA_Hurt, false);
      this.entityData.define(DATA_Spawning, false);
      this.entityData.define(DATA_Hit_Regulator, false);
      this.entityData.define(DATA_Attack, false);
      this.entityData.define(DATA_Boss_Fight, false);
      this.entityData.define(DATA_Stoped, false);
      this.entityData.define(DATA_Far, false);
      this.entityData.define(DATA_X_radius, 0);
      this.entityData.define(DATA_Y_radius, 0);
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
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, false, true));
      this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D) {
         public boolean canUse() {
            double x = CreakingEntity.this.getX();
            double y = CreakingEntity.this.getY();
            double z = CreakingEntity.this.getZ();
            Entity entity = CreakingEntity.this;
            Level world = CreakingEntity.this.level();
            return super.canUse() && WanderAroundconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = CreakingEntity.this.getX();
            double y = CreakingEntity.this.getY();
            double z = CreakingEntity.this.getZ();
            Entity entity = CreakingEntity.this;
            Level world = CreakingEntity.this.level();
            return super.canContinueToUse() && WanderAroundconditionProcedure.execute(entity);
         }
      });
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this, new Class[0]));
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
      compound.putBoolean("DataAttack", this.entityData.get(DATA_Attack));
      compound.putBoolean("DataBoss_Fight", this.entityData.get(DATA_Boss_Fight));
      compound.putBoolean("DataStoped", this.entityData.get(DATA_Stoped));
      compound.putBoolean("DataFar", this.entityData.get(DATA_Far));
      compound.putInt("DataX_radius", this.entityData.get(DATA_X_radius));
      compound.putInt("DataY_radius", this.entityData.get(DATA_Y_radius));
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

      if (compound.contains("DataAttack")) {
         this.entityData.set(DATA_Attack, compound.getBoolean("DataAttack"));
      }

      if (compound.contains("DataBoss_Fight")) {
         this.entityData.set(DATA_Boss_Fight, compound.getBoolean("DataBoss_Fight"));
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

      if (compound.contains("DataY_radius")) {
         this.entityData.set(DATA_Y_radius, compound.getInt("DataY_radius"));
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
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking.run"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking.run")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking.idle"));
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
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.creaking.attack"));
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
