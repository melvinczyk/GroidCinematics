package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.BlazeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialBlazeAttackGoal;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialHurtByTargetGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialBlazeEntity extends Blaze implements RangedAttackMob, ISpecialMob<_SpecialBlazeEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialBlazeEntity> SPECIES;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialBlazeEntity.class, EntityDataSerializers.FLOAT);
   public int fireballBurstCount = this.getConfig().BLAZES.fireballBurstCount.get();
   public int fireballBurstDelay = this.getConfig().BLAZES.fireballBurstDelay.get();
   private SpecialMobData<_SpecialBlazeEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16775294).modBaseTexture("textures/entity/blaze/base_blaze.png").experience(10).waterSensitive().fallImmune().fireballAttack(1.0D, 60, 100, 48.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new BlazeSpeciesConfig(manager, species, 3, 6);
   }

   public BlazeSpeciesConfig getConfig() {
      return (BlazeSpeciesConfig)this.getSpecies().config;
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Blaze.createAttributes();
   }





   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialBlazeEntity> getFactory() {
      return _SpecialBlazeEntity::new;
   }

   protected void registerGoals() {
      super.registerGoals();
      AIHelper.removeGoals(this.goalSelector, 4);
      this.goalSelector.addGoal(4, new SpecialBlazeAttackGoal(this));
      AIHelper.replaceHurtByTarget(this, (new SpecialHurtByTargetGoal(this, Blaze.class)).setAlertOthers());
      this.registerVariantGoals();
   }

   protected void registerVariantGoals() {
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
   }

   public void doEnchantDamageEffects(LivingEntity attacker, Entity target) {
      if (target instanceof LivingEntity) {
         this.onVariantAttack((LivingEntity)target);
      }

      super.doEnchantDamageEffects(attacker, target);
   }

   protected void onVariantAttack(LivingEntity target) {
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      LevelEventHelper.BLAZE_SHOOT.play(this);
      float accelVariance = Mth.sqrt(this.distanceTo(target)) * 0.5F * this.getSpecialData().getRangedAttackSpread();
      double dX = target.getX() - this.getX() + this.getRandom().nextGaussian() * (double)accelVariance;
      double dY = target.getY(0.5D) - this.getY(0.5D);
      double dZ = target.getZ() - this.getZ() + this.getRandom().nextGaussian() * (double)accelVariance;
      SmallFireball fireball = new SmallFireball(this.level(), this, dX, dY, dZ);
      fireball.setPos(this.getX(), this.getY(0.5D) + 0.5D, this.getZ());
      this.level().addFreshEntity(fireball);
   }

   public void addVariantSaveData(CompoundTag saveTag) {
   }

   public void readVariantSaveData(CompoundTag saveTag) {
   }

   public _SpecialBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public final SpecialMobData<_SpecialBlazeEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialBlazeEntity> getSpecies() {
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

   protected final void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      super.populateDefaultEquipmentSlots(random, difficulty);
   }

   public void finalizeSpecialSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      this.finalizeVariantSpawn(level, difficulty, spawnType, groupData);
   }

   public void setSpecialPathfindingMalus(BlockPathTypes type, float malus) {
      this.setPathfindingMalus(type, malus);
   }

   public void aiStep() {
      super.aiStep();
      this.getSpecialData().tick();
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
      if (source.getDirectEntity() instanceof Snowball) {
         if (this.isSensitiveToWater()) {
            amount = Math.max(3.0F, amount);
         } else {
            amount = 0.0F;
         }
      }

      return super.hurt(source, amount);
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return this.getSpecialData().isPotionApplicable(effect);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      saveTag.putByte("FireballBurstCount", (byte)this.fireballBurstCount);
      saveTag.putByte("FireballBurstDelay", (byte)this.fireballBurstDelay);
      this.getSpecialData().writeToNBT(saveTag);
      this.addVariantSaveData(saveTag);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      if (NBTHelper.containsNumber(saveTag, "FireballBurstCount")) {
         this.fireballBurstCount = saveTag.getByte("FireballBurstCount");
      }

      if (NBTHelper.containsNumber(saveTag, "FireballBurstDelay")) {
         this.fireballBurstDelay = saveTag.getByte("FireballBurstDelay");
      }

      this.getSpecialData().readFromNBT(saveTag);
      this.readVariantSaveData(saveTag);
   }
}
