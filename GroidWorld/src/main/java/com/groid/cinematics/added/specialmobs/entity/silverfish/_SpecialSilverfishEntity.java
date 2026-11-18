package com.groid.cinematics.added.specialmobs.entity.silverfish;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SilverfishSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.PassiveRangedAttackGoal;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialHurtByTargetGoal;
import com.groid.cinematics.added.specialmobs.entity.projectile.BugSpitEntity;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialSilverfishEntity extends Silverfish implements RangedAttackMob, ISpecialMob<_SpecialSilverfishEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialSilverfishEntity> SPECIES;
   protected static final double DEFAULT_SPIT_CHANCE = 0.05D;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialSilverfishEntity.class, EntityDataSerializers.FLOAT);
   private SpecialMobData<_SpecialSilverfishEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(3158064).modBaseTexture("textures/entity/silverfish/base_silverfish.png").experience(5).spitAttack(1.0D, 1.0D, 30, 60, 10.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SilverfishSpeciesConfig(manager, species, 0.05D);
   }

   public SilverfishSpeciesConfig getConfig() {
      return (SilverfishSpeciesConfig)this.getSpecies().config;
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Silverfish.createAttributes();
   }






   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialSilverfishEntity> getFactory() {
      return _SpecialSilverfishEntity::new;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(4, new PassiveRangedAttackGoal(this));
      AIHelper.replaceHurtByTarget(this, (new SpecialHurtByTargetGoal(this, Silverfish.class)).setAlertOthers());
      this.registerVariantGoals();
   }

   protected void registerVariantGoals() {
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      BugSpitEntity spit = new BugSpitEntity(this, target);
      spit.setColor(this.getVariantSpitColor());
      this.playSound(SoundEvents.SILVERFISH_HURT, 0.6F, this.random.nextFloat() * 0.4F + 1.6F);
      this.level().addFreshEntity(spit);
   }

   protected int getVariantSpitColor() {
      return MapColor.STONE.col;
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

   public _SpecialSilverfishEntity(EntityType<? extends _SpecialSilverfishEntity> entityType, Level level) {
      super(entityType, level);
      if (!this.getConfig().SILVERFISH.spitterChance.rollChance(this.random)) {
         this.getSpecialData().disableRangedAttack();
      }

      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public SpecialMobData<_SpecialSilverfishEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialSilverfishEntity> getSpecies() {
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
      double aggressiveChance = this.getConfig().SILVERFISH.aggressiveChance.get() < 0.0D ? (MobFamily.SILVERFISH.config).SILVERFISH.familyAggressiveChance.get() : this.getConfig().SILVERFISH.aggressiveChance.get();
      if (this.random.nextDouble() < aggressiveChance) {
         if (this.getTarget() == null) {
            double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);

            for(Player player : level.getNearbyPlayers(TargetingConditions.DEFAULT.range(followRange), this, this.getBoundingBox().inflate(followRange, followRange, followRange))) {
               if (player != null && this.hasLineOfSight(player)) {
                  this.setTarget(player);
                  break;
               }
            }
         }

         if (this.getTarget() != null) {
            this.hurt(this.damageSources().magic(), 0.0F);
         }
      }

      this.finalizeVariantSpawn(level, difficulty, spawnType, groupData);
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
   }
}
