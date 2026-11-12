package com.groid.cinematics.added.morebosses.entity;

import java.util.concurrent.ThreadLocalRandom;
import javax.annotation.Nullable;
import com.groid.cinematics.added.morebosses.WaveEffect;
import com.groid.cinematics.added.morebosses.MbEntities;
import com.groid.cinematics.added.morebosses.procedures.AnimaMonstruosidadeGerarProcedure;
import com.groid.cinematics.added.morebosses.procedures.MonstruosidadeQuebraBlocosProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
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

public class CopperMonstrosityEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> WAKING_UP = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(CopperMonstrosityEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private int strikeInvulnerableTicks = 0;
   private int strikeCooldown = 0;
   private int rangedCooldown = 0;
   private int areaAttackCooldown = 0;
   private int slapCooldown = 0;
   private int summonCooldown = 0;
   private boolean isPerformingStrike = false;
   private boolean isPerformingRanged = false;
   private boolean isPerformingAreaAttack = false;
   private boolean isPerformingSlap = false;
   private boolean isPerformingSummon = false;
   private long lastSwing;
   public String animationprocedure = "empty";
   private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), BossBarColor.BLUE, BossBarOverlay.PROGRESS);
   private int strikeEffectTimer = 0;
   private int rangedEffectTimer = 0;
   private int areaAttackEffectTimer = 0;
   private int slapEffectTimer = 0;
   private int summonEffectTimer = 0;
   private int wakeUpTimer = 0;
   private static final int WAKE_UP_DURATION = 40;
   private static final int STRIKE_COOLDOWN_TIME = 100;
   private static final int RANGED_COOLDOWN_TIME = 80;
   private static final int AREA_COOLDOWN_TIME = 140;
   private static final int SLAP_COOLDOWN_TIME = 60;
   private static final int SUMMON_COOLDOWN_TIME = 400;
   String prevAnim = "empty";

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public CopperMonstrosityEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)MbEntities.COPPER_MONSTROSITY.get(), world);
   }

   public CopperMonstrosityEntity(EntityType type, Level world) {
      super(type, world);
      this.xpReward = 35;
      this.setNoAi(false);
      this.setMaxUpStep(1.0F);
      this.setPersistenceRequired();
   }

   protected float getStandingEyeHeight(Pose poseIn, EntityDimensions sizeIn) {
      return 5.0F;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "copper_monstrosity");
      this.entityData.define(DORMANT, true);
      this.entityData.define(WAKING_UP, false);
      this.entityData.define(ATTACKING, false);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public boolean isDormant() {
      return this.entityData.get(DORMANT);
   }

   public void setDormant(boolean dormant) {
      this.entityData.set(DORMANT, dormant);
   }

   public boolean isWakingUp() {
      return this.entityData.get(WAKING_UP);
   }

   public void setWakingUp(boolean waking) {
      this.entityData.set(WAKING_UP, waking);
   }

   public boolean isAttacking() {
      return this.entityData.get(ATTACKING);
   }

   public void setAttacking(boolean attacking) {
      this.entityData.set(ATTACKING, attacking);
   }

   public boolean isBusy() {
      return this.isPerformingStrike || this.isPerformingRanged || this.isPerformingAreaAttack || this.isPerformingSlap || this.isPerformingSummon || this.isDormant() || this.isWakingUp();
   }

   public boolean canCollideWith(Entity entity) {
      return true;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(0, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, true));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * 1.5F * this.mob.getBbWidth() * 1.5F + entity.getBbWidth());
         }

         public boolean canUse() {
            return super.canUse() && !CopperMonstrosityEntity.this.isBusy();
         }

         public boolean canContinueToUse() {
            return super.canContinueToUse() && !CopperMonstrosityEntity.this.isBusy();
         }
      });
      this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.8D));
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

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.death"));
   }

   public boolean isPushable() {
      return !this.isDormant() && !this.isWakingUp() && !this.isBusy() ? super.isPushable() : false;
   }

   public void push(Entity entity) {
      if (entity == null || !entity.getTags().contains("shockwave")) {
         super.push(entity);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isAttacking()) {
         amount *= 0.5F;
      }

      ResourceKey damageTypeKey = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "mb_shock"));
      if (source.is(damageTypeKey)) {
         return false;
      } else if (source.is(DamageTypes.LIGHTNING_BOLT)) {
         return false;
      } else if (this.strikeInvulnerableTicks > 0) {
         return false;
      } else if (source.is(DamageTypes.FALL)) {
         return false;
      } else if (source.is(DamageTypes.EXPLOSION)) {
         return false;
      } else {
         if (this.isDormant()) {
            this.triggerWakeUp();
         }

         return super.hurt(source, amount);
      }
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
      AnimaMonstruosidadeGerarProcedure.execute(this);
      this.setDormant(true);
      this.setWakingUp(false);
      return retval;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("StrikeCooldown", this.strikeCooldown);
      compound.putInt("RangedCooldown", this.rangedCooldown);
      compound.putInt("AreaCooldown", this.areaAttackCooldown);
      compound.putInt("SlapCooldown", this.slapCooldown);
      compound.putInt("SummonCooldown", this.summonCooldown);
      compound.putBoolean("Dormant", this.isDormant());
      compound.putBoolean("WakingUp", this.isWakingUp());
      compound.putInt("WakeUpTimer", this.wakeUpTimer);
      compound.putBoolean("Attacking", this.isAttacking());
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("StrikeCooldown")) {
         this.strikeCooldown = compound.getInt("StrikeCooldown");
      }

      if (compound.contains("RangedCooldown")) {
         this.rangedCooldown = compound.getInt("RangedCooldown");
      }

      if (compound.contains("AreaCooldown")) {
         this.areaAttackCooldown = compound.getInt("AreaCooldown");
      }

      if (compound.contains("SlapCooldown")) {
         this.slapCooldown = compound.getInt("SlapCooldown");
      }

      if (compound.contains("SummonCooldown")) {
         this.summonCooldown = compound.getInt("SummonCooldown");
      }

      if (compound.contains("Dormant")) {
         this.setDormant(compound.getBoolean("Dormant"));
      }

      if (compound.contains("WakingUp")) {
         this.setWakingUp(compound.getBoolean("WakingUp"));
      }

      if (compound.contains("WakeUpTimer")) {
         this.wakeUpTimer = compound.getInt("WakeUpTimer");
      }

      if (compound.contains("Attacking")) {
         this.setAttacking(compound.getBoolean("Attacking"));
      }

   }

   private void triggerWakeUp() {
      if (this.isDormant()) {
         this.setDormant(false);
         this.setWakingUp(true);
         this.wakeUpTimer = 40;
         SoundEvent wakeSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.emerge"));
         if (wakeSound != null) {
            this.playSound(wakeSound, 1.0F, 0.5F);
         }
      }

   }

   public void baseTick() {
      super.baseTick();
      MonstruosidadeQuebraBlocosProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         if (this.strikeCooldown > 0) {
            --this.strikeCooldown;
         }

         if (this.rangedCooldown > 0) {
            --this.rangedCooldown;
         }

         if (this.areaAttackCooldown > 0) {
            --this.areaAttackCooldown;
         }

         if (this.slapCooldown > 0) {
            --this.slapCooldown;
         }

         if (this.summonCooldown > 0) {
            --this.summonCooldown;
         }

         if (this.strikeInvulnerableTicks > 0) {
            --this.strikeInvulnerableTicks;
         }

         if (this.strikeEffectTimer > 0) {
            --this.strikeEffectTimer;
            if (this.strikeEffectTimer == 10 && this.animationprocedure.equals("strike")) {
               this.executeStrikeEffects();
            }

            if (this.strikeEffectTimer == 0) {
               this.animationprocedure = "empty";
               this.isPerformingStrike = false;
               this.setAttacking(false);
            }
         }

         if (this.rangedEffectTimer > 0) {
            --this.rangedEffectTimer;
            if (this.rangedEffectTimer == 15 && this.animationprocedure.equals("shoot")) {
               this.executeRangedAttack();
            }

            if (this.rangedEffectTimer == 0) {
               this.animationprocedure = "empty";
               this.isPerformingRanged = false;
            }
         }

         if (this.areaAttackEffectTimer > 0) {
            --this.areaAttackEffectTimer;
            if (this.areaAttackEffectTimer == 15 && this.animationprocedure.equals("attackarea")) {
               this.executeAreaAttack();
            }

            if (this.areaAttackEffectTimer == 0) {
               this.animationprocedure = "empty";
               this.isPerformingAreaAttack = false;
               this.setAttacking(false);
            }
         }

         if (this.slapEffectTimer > 0) {
            --this.slapEffectTimer;
            if (this.slapEffectTimer == 10 && this.animationprocedure.equals("slap")) {
               this.executeSlapAttack();
            }

            if (this.slapEffectTimer == 0) {
               this.animationprocedure = "empty";
               this.isPerformingSlap = false;
               this.setAttacking(false);
            }
         }

         if (this.summonEffectTimer > 0) {
            --this.summonEffectTimer;
            if (this.summonEffectTimer == 15 && this.animationprocedure.equals("summon")) {
               this.executeSummon();
            }

            if (this.summonEffectTimer == 0) {
               this.animationprocedure = "empty";
               this.isPerformingSummon = false;
            }
         }
      }

   }

   public void customServerAiStep() {
      if (this.isDormant()) {
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.getNavigation().stop();
         this.getLookControl().setLookAt(this.getX(), this.getY(), this.getZ());
         boolean trigger = false;
         LivingEntity sleepTarget = this.getTarget();
         if (sleepTarget != null && this.distanceToSqr(sleepTarget) <= 225.0D) {
            trigger = true;
         } else {
            Player nearestPlayer = this.level().getNearestPlayer(this, 15.0D);
            if (nearestPlayer != null && !nearestPlayer.isCreative() && !nearestPlayer.isSpectator()) {
               trigger = true;
            }
         }

         if (trigger) {
            this.triggerWakeUp();
         }

         this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
      } else if (!this.isWakingUp()) {
         if (this.isBusy() && !this.isDormant() && !this.isWakingUp()) {
            this.getNavigation().stop();
            if (this.getTarget() != null) {
               this.getLookControl().setLookAt(this.getTarget(), 100.0F, 100.0F);
               this.setYBodyRot(this.yHeadRot);
               this.yBodyRot = this.yHeadRot;
            }
         }

         super.customServerAiStep();
         this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
         if (!this.level().isClientSide() && this.getTarget() != null && this.rangedCooldown <= 0 && !this.isBusy()) {
            LivingEntity target = this.getTarget();
            double distance = this.distanceToSqr(target);
            if (distance > 64.0D && distance < 256.0D && this.hasLineOfSight(target) && ThreadLocalRandom.current().nextDouble() < 0.4D) {
               this.performRangedAttack();
            }
         }

         LivingEntity target = this.getTarget();
         if (target != null) {
            this.getLookControl().setLookAt(target, 100.0F, 100.0F);
            this.setYBodyRot(this.yHeadRot);
            this.yBodyRot = this.yHeadRot;
            this.yBodyRotO = this.yBodyRot;
         }

      } else {
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.getNavigation().stop();
         --this.wakeUpTimer;
         if (this.wakeUpTimer <= 0) {
            this.setWakingUp(false);
            if (!this.level().isClientSide()) {
               for(Player player : this.level().players()) {
                  if (player instanceof ServerPlayer) {
                     ServerPlayer serverPlayer = (ServerPlayer)player;
                     if (serverPlayer.hasLineOfSight(this)) {
                        this.bossInfo.addPlayer(serverPlayer);
                     }
                  }
               }
            }
         }

         this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
      }
   }

   private PlayState movementPredicate(AnimationState event) {
      if (this.isWakingUp()) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("spawn"));
      } else if (this.isDormant()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("sleep"));
      } else if (this.animationprocedure.equals("empty")) {
         if (!event.isMoving() && event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F) {
            return this.isDeadOrDying() ? event.setAndContinue(RawAnimation.begin().thenPlay("death")) : event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
         } else {
            return this.getTarget() != null ? event.setAndContinue(RawAnimation.begin().thenLoop("sprint")) : event.setAndContinue(RawAnimation.begin().thenLoop("walk"));
         }
      } else {
         return PlayState.STOP;
      }
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.25D);
      builder = builder.add(Attributes.MAX_HEALTH, 800.0D);
      builder = builder.add(Attributes.ARMOR, 20.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 20.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 64.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 100.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 1.0D);
   }

   private PlayState attackingPredicate(AnimationState event) {
      double d1 = this.getX() - this.xOld;
      double d0 = this.getZ() - this.zOld;
      if (this.getAttackAnim(event.getPartialTick()) > 0.0F && !this.swinging) {
         this.swinging = true;
         this.lastSwing = this.level().getGameTime();
      }

      if (this.swinging && this.lastSwing + 7L <= this.level().getGameTime()) {
         this.swinging = false;
      }

      if (this.swinging && event.getController().getAnimationState() == State.STOPPED) {
         event.getController().forceAnimationReset();
         return event.setAndContinue(RawAnimation.begin().thenPlay("attack"));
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
      if (this.deathTime == 40) {
         this.bossInfo.removeAllPlayers();
         this.remove(RemovalReason.KILLED);
         this.dropExperience();
      }

   }

   public void remove(Entity.RemovalReason reason) {
      this.bossInfo.removeAllPlayers();
      super.remove(reason);
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 4, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "attacking", 4, this::attackingPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 4, this::procedurePredicate)});
   }

   public boolean doHurtTarget(Entity target) {
      if (this.isBusy()) {
         return false;
      } else if (target instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)target;
         this.getNavigation().stop();
         double rand = ThreadLocalRandom.current().nextDouble();
         double distSqr = this.distanceToSqr(target);
         if (this.summonCooldown <= 0 && rand < 0.1D) {
            this.performSummon();
            return true;
         } else if (this.areaAttackCooldown <= 0 && distSqr < 36.0D && rand < 0.4D) {
            this.performAreaAttack();
            return true;
         } else if (this.strikeCooldown <= 0 && rand < 0.3D) {
            this.startStrike();
            return true;
         } else if (this.slapCooldown <= 0 && rand < 0.5D) {
            this.performSlap();
            return true;
         } else {
            this.animationprocedure = "attack";
            this.setAnimation("attack");
            this.setAttacking(true);
            float damage = 15.0F;
            boolean hit = living.hurt(this.damageSources().mobAttack(this), damage);
            if (hit) {
               living.knockback(0.6D, living.getX() - this.getX(), living.getZ() - this.getZ());
               SoundEvent attackSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.attack"));
               if (attackSound != null) {
                  this.playSound(attackSound, 1.0F, 0.7F);
               }
            }

            this.setAttacking(false);
            return hit;
         }
      } else {
         return super.doHurtTarget(target);
      }
   }

   private void startStrike() {
      this.getNavigation().stop();
      this.animationprocedure = "strike";
      this.setAnimation("strike");
      this.isPerformingStrike = true;
      this.setAttacking(true);
      this.strikeEffectTimer = 20;
      this.strikeInvulnerableTicks = 30;
      this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 2, false, false));
      if (ForgeRegistries.MOB_EFFECTS.containsKey(new ResourceLocation("groidcinematics", "mb_heavy"))) {
         this.addEffect(new MobEffectInstance((MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("groidcinematics", "mb_heavy")), 60, 255, false, false));
      }

      SoundEvent preparationSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.attack"));
      if (preparationSound != null) {
         this.playSound(preparationSound, 1.5F, 0.8F);
      }

      this.strikeCooldown = 100;
   }

   private void performRangedAttack() {
      this.getNavigation().stop();
      this.animationprocedure = "shoot";
      this.setAnimation("shoot");
      this.isPerformingRanged = true;
      this.rangedEffectTimer = 25;
      this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 3, false, true));
      SoundEvent windSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.trident.throw"));
      if (windSound != null) {
         this.playSound(windSound, 1.0F, 0.5F);
      }

      this.rangedCooldown = 80;
   }

   private void performAreaAttack() {
      this.getNavigation().stop();
      this.animationprocedure = "attackarea";
      this.setAnimation("attackarea");
      this.isPerformingAreaAttack = true;
      this.setAttacking(true);
      this.areaAttackEffectTimer = 20;
      this.areaAttackCooldown = 140;
   }

   private void performSlap() {
      this.getNavigation().stop();
      this.animationprocedure = "slap";
      this.setAnimation("slap");
      this.isPerformingSlap = true;
      this.setAttacking(true);
      this.slapEffectTimer = 15;
      this.slapCooldown = 60;
   }

   private void performSummon() {
      this.getNavigation().stop();
      this.animationprocedure = "summon";
      this.setAnimation("summon");
      this.isPerformingSummon = true;
      this.summonEffectTimer = 25;
      this.summonCooldown = 400;
      SoundEvent summonSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker.prepare_summon"));
      if (summonSound != null) {
         this.playSound(summonSound, 1.0F, 1.0F);
      }

   }

   private void executeStrikeEffects() {
      try {
         BlockPos center = new BlockPos((int)this.getX(), (int)this.getY() - 1, (int)this.getZ());
         WaveEffect.createShockwave(this.level(), center, 8, 12);
         this.playSound((SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), 1.0F, 1.5F);
      } catch (Exception var2) {
      }

   }

   private void executeSummon() {
      if (!this.level().isClientSide()) {
         Vec3 look = this.getLookAngle();
         Vec3 right = (new Vec3(-look.z, 0.0D, look.x)).normalize();
         Vec3 left = right.scale(-1.0D);
         BlockPos rightPos = this.blockPosition().offset((int)right.x, 0, (int)right.z);
         BlockPos leftPos = this.blockPosition().offset((int)left.x, 0, (int)left.z);
         this.spawnEngineer(rightPos);
         this.spawnEngineer(leftPos);
      }
   }

   private void spawnEngineer(BlockPos pos) {
      Entity entity = ((EntityType)MbEntities.OIL_ENGINEER.get()).create(this.level());
      if (entity instanceof Mob mob) {
         mob.moveTo((double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D, this.getYRot(), 0.0F);
         mob.finalizeSpawn((ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
         if (this.getTarget() != null) {
            mob.setTarget(this.getTarget());
         }

         this.level().addFreshEntity(mob);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 1.0D, mob.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.1D);
      }

   }

   private void executeSlapAttack() {
      if (this.getTarget() != null) {
         Entity target = this.getTarget();
         if (this.distanceToSqr(target) < 30.0D) {
            float damage = 15.0F;
            if (target.hurt(this.damageSources().mobAttack(this), damage)) {
               if (target instanceof LivingEntity) {
                  LivingEntity living = (LivingEntity)target;
                  double d0 = living.getX() - this.getX();
                  double d1 = living.getZ() - this.getZ();
                  living.knockback(3.0D, -d0, -d1);
               }

               SoundEvent slapSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.knockback"));
               if (slapSound != null) {
                  this.playSound(slapSound, 1.0F, 0.5F);
               }
            }
         }
      }

   }

   private void executeAreaAttack() {
      double range = 6.0D;
      double coneAngle = 120.0D;
      float damage = 22.0F;
      Vec3 lookDir = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();

      for(LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 2.0D, range))) {
         if (entity != this) {
            double yDiff = entity.getY() - this.getY();
            if (!(yDiff < -1.0D) && !(yDiff > 2.5D)) {
               Vec3 targetDir = entity.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
               double dotProduct = lookDir.dot(targetDir);
               double angleThreshold = Math.cos(Math.toRadians(coneAngle / 2.0D));
               if (dotProduct > angleThreshold && (double)this.distanceTo(entity) <= range) {
                  entity.hurt(this.damageSources().mobAttack(this), damage);
                  ((ServerLevel)this.level()).sendParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY(), entity.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }
         }
      }

      SoundEvent smashSound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode"));
      if (smashSound != null) {
         this.playSound(smashSound, 1.0F, 1.2F);
      }

   }

   private void executeRangedAttack() {
      LivingEntity target = this.getTarget();
      if (target != null) {
         double targetX = target.getX();
         double targetY = target.getY() + (double)target.getEyeHeight() * 0.5D;
         double targetZ = target.getZ();
         double spawnX = this.getX() + this.getLookAngle().x * 4.0D;
         double spawnY = this.getY() + 4.0D;
         double spawnZ = this.getZ() + this.getLookAngle().z * 4.0D;

         for(int i = 0; i < 2; ++i) {
            WindBurstEntity projectile = new WindBurstEntity((EntityType)MbEntities.WIND_BURST.get(), this.level());
            projectile.setOwner(this);
            projectile.setPos(spawnX, spawnY, spawnZ);
            double dx = targetX - spawnX;
            double dy = targetY - spawnY;
            double dz = targetZ - spawnZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > 0.0D) {
               dx /= distance;
               dy /= distance;
               dz /= distance;
            }

            double variationX = (ThreadLocalRandom.current().nextDouble() - 0.5D) * 0.1D;
            double variationY = (ThreadLocalRandom.current().nextDouble() - 0.5D) * 0.05D;
            double variationZ = (ThreadLocalRandom.current().nextDouble() - 0.5D) * 0.1D;
            double finalDx = dx * 0.9D + variationX;
            double finalDy = dy * 0.9D + variationY;
            double finalDz = dz * 0.9D + variationZ;
            double finalDistance = Math.sqrt(finalDx * finalDx + finalDy * finalDy + finalDz * finalDz);
            if (finalDistance > 0.0D) {
               finalDx /= finalDistance;
               finalDy /= finalDistance;
               finalDz /= finalDistance;
            }

            projectile.shoot(finalDx, finalDy, finalDz, 2.0F, 0.0F);
            projectile.setNoGravity(true);
            this.level().addFreshEntity(projectile);

            try {
               Thread.sleep(10L);
            } catch (InterruptedException var39) {
            }
         }

      }
   }
}
