package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.worldgen.thoraxis.ThoraxisUndersideManager;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ScorpionEntity extends Monster implements GeoEntity, GlimmerEcho {
   private static final ResourceKey<Biome> DREAM_DUNES = ResourceKey.create(Registries.BIOME, AntarchyPort.id("dream_dunes"));
   private static final byte ATTACK_ANIM_EVENT = 4;
   private static final EntityDataAccessor<Integer> TEXTURE_VARIANT = SynchedEntityData.defineId(ScorpionEntity.class, EntityDataSerializers.INT);
   private static final String TEXTURE_VARIANT_KEY = "TextureVariant";
   private static final String SUMMON_OWNER_KEY = "SummonOwner";
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(ScorpionEntity.class, EntityDataSerializers.BOOLEAN);
   private static final String GLIMMER_ECHO_OWNER_KEY = "GlimmerEchoOwner";
   private static final int BASE_XP_REWARD = 5;
   public static final int BLUE_VARIANT = 0;
   public static final int GREEN_VARIANT = 1;
   private static final int ATTACK_ANIM_TICKS = 12;
   private static final int ATTACK_HIT_TICK = 6;
   private static final int ATTACK_COOLDOWN_TICKS = 16;
   private static final int POISON_DURATION_TICKS = 80;
   private static final int SUMMON_OWNER_CHECK_TICKS = 20;
   private static final int SUMMON_OWNER_MISSING_GRACE_TICKS = 600;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("Idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int attackAnimTicks = 0;
   private int attackCooldownTicks = 0;
   private boolean attackDamageApplied = false;
   private @Nullable LivingEntity attackTarget;
   private @Nullable UUID summonOwner;
   private @Nullable UUID glimmerEchoOwner;
   private int summonOwnerMissingTicks;

   public ScorpionEntity(EntityType<? extends ScorpionEntity> entityType, Level level) {
      super(entityType, level);
      this.xpReward = 5;
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 0 : 5;
   }

   public void setGlimmerEchoOwner(@Nullable UUID owner) {
      this.glimmerEchoOwner = owner;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.scorpion.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
   }

   public boolean fireImmune() {
      return true;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.scorpionHealth()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.scorpionMovementSpeed()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.scorpionAttackDamage()).add(Attributes.FOLLOW_RANGE, 24.0D).add(Attributes.ARMOR, AntarchySettings.scorpionArmor()).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.scorpionKnockbackResistance());
   }

   public static boolean canSpawn(EntityType<ScorpionEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         if (pos.getY() >= 0 && level.getBiome(pos).is(DREAM_DUNES) && random.nextBoolean()) {
            return false;
         } else if (ThoraxisUndersideManager.isUndersideCeilingSpawn(entityType, level, pos)) {
            return level.getDifficulty() != Difficulty.PEACEFUL;
         } else {
            return level.getDifficulty() != Difficulty.PEACEFUL && Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random);
         }
      } else {
         return true;
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TEXTURE_VARIANT, 0);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new ScorpionEntity.ScorpionMeleeAttackGoal());
      this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
      this.assignRandomTextureVariant();
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.scorpionHealth());
      if (ThoraxisUndersideManager.isUndersideCeilingSpot(level, this.blockPosition(), this.getType())) {
         ThoraxisUndersideManager.applyUndersideInversion(this);
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, dataTag);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isGlimmerEcho()) {
         GlimmerEchoes.tickAmbient(this, 8, 2);
         if (GlimmerEchoes.tickOwnedSummon(this, this.glimmerEchoOwner)) {
            return;
         }
      }

      if (!this.tickSummonOwner()) {
         if (this.attackCooldownTicks > 0) {
            --this.attackCooldownTicks;
         }

         if (this.attackAnimTicks > 0) {
            if (!this.isAlive()) {
               this.resetAttackState();
               return;
            }

            if (!this.level().isClientSide) {
               this.tickAttackWindup();
            }

            --this.attackAnimTicks;
            if (this.attackAnimTicks <= 0) {
               this.resetAttackState();
            }
         }

      }
   }

   private boolean tickSummonOwner() {
      if (this.summonOwner != null && !this.isGlimmerEcho() && this.tickCount % 20 == 0) {
         Level owner$t = this.level();
         if (owner$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)owner$t;
            Entity owner = serverLevel.getEntity(this.summonOwner);
            if (owner != null) {
               this.summonOwnerMissingTicks = 0;
               if (owner.isAlive()) {
                  return false;
               }
            } else {
               this.summonOwnerMissingTicks += 20;
               if (this.summonOwnerMissingTicks < 600) {
                  return false;
               }
            }

            this.discard();
            return true;
         }
      }

      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity attacker = source.getEntity();
      return this.summonOwner != null && attacker != null && this.summonOwner.equals(attacker.getUUID()) ? false : super.hurt(source, amount);
   }

   public boolean doHurtTarget(Entity target) {
      this.syncGlimmerAttackDamage();
      boolean hurt = super.doHurtTarget(target);
      if (hurt && target instanceof LivingEntity living) {
         int duration = this.level().getDifficulty() == Difficulty.HARD ? 160 : 80;
         living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
         this.playSound((SoundEvent)AntarchySoundEvents.SCORPION_ATTACK.get(), 0.65F, 0.95F + this.random.nextFloat() * 0.1F);
      }

      return hurt;
   }

   private void syncGlimmerAttackDamage() {
      if (this.isGlimmerEcho()) {
         AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (attackDamage != null) {
            attackDamage.setBaseValue(AntarchySettings.scorpionAttackDamage() * (double)GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner));
         }

      }
   }

   private int attackCooldownTicks() {
      return !this.isGlimmerEcho() ? 16 : Math.max(1, (int)Math.round(16.0D * AntarchySettings.glimmerEmperorScorpionCooldownMultiplier()));
   }

   private void beginAttack(LivingEntity target) {
      this.attackTarget = target;
      this.attackAnimTicks = 12;
      this.attackCooldownTicks = this.attackCooldownTicks();
      this.attackDamageApplied = false;
      this.getNavigation().stop();
      this.level().broadcastEntityEvent(this, (byte)4);
      this.triggerAnim("main", "attack");
      this.commitLunge(target, 0.48D, 0.12D);
   }

   private void tickAttackWindup() {
      if (this.attackTarget != null && this.attackTarget.isAlive()) {
         this.getLookControl().setLookAt(this.attackTarget, 30.0F, 30.0F);
         if (!this.attackDamageApplied && this.attackAnimTicks > 0 && this.attackAnimTicks <= 6 && this.distanceToSqr(this.attackTarget) <= this.getAttackReachSqr(this.attackTarget)) {
            this.attackDamageApplied = true;
            this.doHurtTarget(this.attackTarget);
         }

         if (this.attackAnimTicks <= 0) {
            this.resetAttackState();
         }

      } else {
         this.resetAttackState();
      }
   }

   private double getAttackReachSqr(LivingEntity target) {
      double reach = (double)this.getBbWidth() * 1.7D + (double)target.getBbWidth();
      return reach * reach + 1.0D;
   }

   private void resetAttackState() {
      this.attackAnimTicks = 0;
      this.attackDamageApplied = false;
      this.attackTarget = null;
   }

   private void commitLunge(LivingEntity target, double horizontalSpeed, double verticalSpeed) {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 localLunge = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(this.position()), direction);
      Vec3 horizontal = new Vec3(localLunge.x, 0.0D, localLunge.z);
      if (!(horizontal.lengthSqr() < 1.0E-4D)) {
         horizontal = horizontal.normalize().scale(horizontalSpeed);
         Vec3 localImpulse = new Vec3(horizontal.x, verticalSpeed, horizontal.z);
         Vec3 worldImpulse = GravityRotationUtil.vecPlayerToWorld(localImpulse, direction);
         this.setDeltaMovement(this.getDeltaMovement().add(worldImpulse.x, worldImpulse.y, worldImpulse.z));
         this.hasImpulse = true;
      }
   }

   private boolean isAttackLocked() {
      return this.attackAnimTicks > 0;
   }

   public void handleEntityEvent(byte id) {
      if (id == 4) {
         this.attackAnimTicks = 12;
         this.attackDamageApplied = false;
      } else {
         super.handleEntityEvent(id);
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main", 3, this::mainController)).triggerableAnim("attack", ATTACK_ANIM)});
   }

   private PlayState mainController(AnimationState<ScorpionEntity> state) {
      if (this.attackAnimTicks > 0) {
         return state.setAndContinue(ATTACK_ANIM);
      } else {
         return state.isMoving() ? state.setAndContinue(WALK_ANIM) : state.setAndContinue(IDLE_ANIM);
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("TextureVariant", this.getTextureVariant());
      if (this.summonOwner != null) {
         tag.putUUID("SummonOwner", this.summonOwner);
      }

      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.glimmerEchoOwner != null) {
         tag.putUUID("GlimmerEchoOwner", this.glimmerEchoOwner);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("TextureVariant")) {
         this.setTextureVariant(tag.getInt("TextureVariant"));
      } else {
         this.assignRandomTextureVariant();
      }

      this.summonOwner = tag.hasUUID("SummonOwner") ? tag.getUUID("SummonOwner") : null;
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.glimmerEchoOwner = tag.hasUUID("GlimmerEchoOwner") ? tag.getUUID("GlimmerEchoOwner") : null;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.SCORPION_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)AntarchySoundEvents.SCORPION_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.SCORPION_HURT.get();
   }

   protected float getSoundVolume() {
      return 0.6F;
   }

   public int getTextureVariant() {
      return this.entityData.get(TEXTURE_VARIANT);
   }

   public void setTextureVariant(int variant) {
      this.entityData.set(TEXTURE_VARIANT, variant == 1 ? 1 : 0);
   }

   public void setSummonOwner(@Nullable UUID summonOwner) {
      this.summonOwner = summonOwner;
   }

   public @Nullable UUID getSummonOwner() {
      return this.summonOwner;
   }

   public boolean isSummonedFor(UUID ownerId) {
      return ownerId.equals(this.summonOwner);
   }

   private void assignRandomTextureVariant() {
      this.setTextureVariant(this.random.nextBoolean() ? 0 : 1);
   }

   private final class ScorpionMeleeAttackGoal extends MeleeAttackGoal {
      private ScorpionMeleeAttackGoal() {
         super(ScorpionEntity.this, 1.15D, true);
      }

      public void tick() {
         if (ScorpionEntity.this.attackTarget != null) {
            ScorpionEntity.this.getLookControl().setLookAt(ScorpionEntity.this.attackTarget, 30.0F, 30.0F);
         }

         if (ScorpionEntity.this.isAttackLocked()) {
            ScorpionEntity.this.getNavigation().stop();
         } else {
            LivingEntity target = ScorpionEntity.this.getTarget();
            if (target != null && ThoraxisUndersideManager.shouldInvertInUnderside(ScorpionEntity.this)) {
               ScorpionEntity.this.getNavigation().stop();
               ScorpionEntity.this.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.15D);
               this.checkAndPerformAttack(target, ScorpionEntity.this.distanceToSqr(target));
            } else {
               super.tick();
            }
         }
      }

      public boolean canContinueToUse() {
         return ScorpionEntity.this.isAttackLocked() || super.canContinueToUse();
      }

      protected void checkAndPerformAttack(LivingEntity enemy, double distToEnemySqr) {
         if (!ScorpionEntity.this.isAttackLocked()) {
            if (this.isTimeToAttack() && distToEnemySqr <= this.getAttackReachSqr(enemy) && ScorpionEntity.this.getSensing().hasLineOfSight(enemy) && ScorpionEntity.this.attackCooldownTicks <= 0) {
               ScorpionEntity.this.beginAttack(enemy);
            } else {
               super.checkAndPerformAttack(enemy, distToEnemySqr);
            }
         }
      }
   }
}
