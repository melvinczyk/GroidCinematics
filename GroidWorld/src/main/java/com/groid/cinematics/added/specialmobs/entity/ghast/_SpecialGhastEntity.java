package com.groid.cinematics.added.specialmobs.entity.ghast;

import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.SimpleFlyingMovementController;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialGhastFireballAttackGoal;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialGhastLookAroundGoal;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialGhastMeleeAttackGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialGhastEntity extends Ghast implements RangedAttackMob, ISpecialMob<_SpecialGhastEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialGhastEntity> SPECIES;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialGhastEntity.class, EntityDataSerializers.FLOAT);
   private Goal currentAttackAI;
   private SpecialMobData<_SpecialGhastEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(12369084).modBaseTexture("textures/entity/ghast/base_ghast.png").modAnimationTexture("textures/entity/ghast/base_ghast_anim.png").experience(5).fireballAttack(0.0D, 20, 40, 64.0D);
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Ghast.createAttributes().add(Attributes.ATTACK_DAMAGE, 4.0D);
   }






   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialGhastEntity> getFactory() {
      return _SpecialGhastEntity::new;
   }

   protected void registerGoals() {
      super.registerGoals();
      AIHelper.removeGoals(this.goalSelector, 7);
      this.goalSelector.addGoal(7, new SpecialGhastLookAroundGoal(this));
      if ((MobFamily.GHAST.config).GHASTS.allowVerticalTargeting.get()) {
         AIHelper.removeGoals(this.targetSelector, NearestAttackableTargetGoal.class);
         this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
      }

      this.registerVariantGoals();
   }

   protected void registerVariantGoals() {
   }

   protected int getVariantAttackPriority() {
      return 4;
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      LevelEventHelper.GHAST_SHOOT.play(this);
      float accelVariance = Mth.sqrt(this.distanceTo(target)) * 0.5F * this.getSpecialData().getRangedAttackSpread();
      Vec3 lookVec = this.getViewVector(1.0F).scale((double)this.getBbWidth());
      double dX = target.getX() - (this.getX() + lookVec.x) + this.getRandom().nextGaussian() * (double)accelVariance;
      double dY = target.getY(0.5D) - (0.5D + this.getY(0.5D));
      double dZ = target.getZ() - (this.getZ() + lookVec.z) + this.getRandom().nextGaussian() * (double)accelVariance;
      LargeFireball fireball = new LargeFireball(this.level(), this, dX, dY, dZ, this.getVariantExplosionPower(this.getExplosionPower()));
      fireball.setPos(this.getX() + lookVec.x, this.getY(0.5D) + 0.5D, this.getZ() + lookVec.z);
      this.level().addFreshEntity(fireball);
   }

   protected int getVariantExplosionPower(int radius) {
      return radius;
   }

   public void doEnchantDamageEffects(LivingEntity attacker, Entity target) {
      if (target instanceof LivingEntity) {
         this.onVariantAttack((LivingEntity)target);
      }

      super.doEnchantDamageEffects(attacker, target);
   }

   protected void onVariantAttack(LivingEntity target) {
   }

   public void addVariantSaveData(CompoundTag saveTag) {
   }

   public void readVariantSaveData(CompoundTag saveTag) {
   }

   public _SpecialGhastEntity(EntityType<? extends _SpecialGhastEntity> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new SimpleFlyingMovementController(this);
      this.reassessAttackGoal();
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public void reassessAttackGoal() {
      if (this.level() != null && !this.level().isClientSide) {
         if (this.currentAttackAI != null) {
            this.goalSelector.removeGoal(this.currentAttackAI);
         }

         this.currentAttackAI = (Goal)(this.getSpecialData().getRangedAttackMaxRange() > 0.0F ? new SpecialGhastFireballAttackGoal(this) : new SpecialGhastMeleeAttackGoal(this));
         this.goalSelector.addGoal(this.getVariantAttackPriority(), this.currentAttackAI);
      }

   }

   public SpecialMobData<_SpecialGhastEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialGhastEntity> getSpecies() {
      return SPECIES;
   }

   public final int getExperience() {
      return this.xpReward;
   }

   public final void setExperience(int xp) {
      this.xpReward = xp;
   }

   @Nullable
   public <T extends Mob> T convertTo(EntityType<T> entityType, boolean keepEquipment) {
      T replacement = super.convertTo(entityType, keepEquipment);
      if (replacement instanceof ISpecialMob) {
         Level var5 = this.level();
         if (var5 instanceof ServerLevelAccessor) {
            ServerLevelAccessor serverLevel = (ServerLevelAccessor)var5;
            MobHelper.finalizeSpawn(replacement, serverLevel, this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.CONVERSION, (SpawnGroupData)null);
         }
      }

      return replacement;
   }

   @Nullable
   public final SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData groupData, @Nullable CompoundTag eggTag) {
      return MobHelper.finalizeSpawn(this, level, difficulty, spawnType, super.finalizeSpawn(level, difficulty, spawnType, groupData, eggTag));
   }

   public void setSpecialPathfindingMalus(BlockPathTypes types, float malus) {
      this.setPathfindingMalus(types, malus);
   }

   protected final void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      super.populateDefaultEquipmentSlots(random, difficulty);
   }

   public void finalizeSpecialSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      this.finalizeVariantSpawn(level, difficulty, spawnType, groupData);
      this.reassessAttackGoal();
   }

   public void aiStep() {
      super.aiStep();
      this.getSpecialData().tick();
   }

   protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
      return super.getStandingEyeHeight(pose, size) * this.getSpecialData().getHeightScaleByAge();
   }

   public boolean fireImmune() {
      return this.getSpecialData().isImmuneToFire();
   }

   public void setRemainingFireTicks(int ticks) {
      if (!this.getSpecialData().isImmuneToBurning()) {
         super.setRemainingFireTicks(ticks);
      }

   }

   public boolean canBeLeashed(Player player) {
      return !this.isLeashed() && this.getSpecialData().allowLeashing();
   }

   public void makeStuckInBlock(BlockState block, Vec3 speedMulti) {
      if (this.getSpecialData().canBeStuckIn(block)) {
         super.makeStuckInBlock(block, speedMulti);
      }

   }

   public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource damageSource) {
      return super.causeFallDamage(distance, damageMultiplier * this.getSpecialData().getFallDamageMultiplier(), damageSource);
   }

   public boolean isIgnoringBlockTriggers() {
      return this.getSpecialData().ignorePressurePlates();
   }

   public boolean canBreatheUnderwater() {
      return this.getSpecialData().canBreatheInWater();
   }

   public boolean isPushedByFluid() {
      return !this.getSpecialData().ignoreWaterPush();
   }

   public boolean isSensitiveToWater() {
      return this.getSpecialData().isDamagedByWater();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isSensitiveToWater() && source.getDirectEntity() instanceof Snowball) {
         amount = Math.max(3.0F, amount);
      }

      return super.hurt(source, amount);
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return this.getSpecialData().isPotionApplicable(effect);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      this.getSpecialData().writeToNBT(saveTag);
      this.addVariantSaveData(saveTag);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      this.getSpecialData().readFromNBT(saveTag);
      this.readVariantSaveData(saveTag);
      this.reassessAttackGoal();
   }
}
