package com.groid.cinematics.added.specialmobs.entity.enderman;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialEndermanEntity extends EnderMan implements ISpecialMob<_SpecialEndermanEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialEndermanEntity> SPECIES;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialEndermanEntity.class, EntityDataSerializers.FLOAT);
   private SpecialMobData<_SpecialEndermanEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(0).modBaseTexture("textures/entity/enderman/base_enderman.png").modEyesTexture("textures/entity/enderman/base_enderman_eyes.png").experience(5).waterSensitive();
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return EnderMan.createAttributes();
   }





   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialEndermanEntity> getFactory() {
      return _SpecialEndermanEntity::new;
   }

   protected void registerGoals() {
      super.registerGoals();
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

   public void addVariantSaveData(CompoundTag saveTag) {
   }

   public void readVariantSaveData(CompoundTag saveTag) {
   }

   /**
    * GROID: EnderMan's teleport(x, y, z) is private (the original opened it with an access transformer, so the icy and mirage endermen's overrides ran
    * on every teleport). Here {@link #teleport()} (EnderMan's random hop, which its hurt and AI call) is copied so it lands on ours; the base is
    * EnderMan's own, by reflection. EnderMan's teleportTowards (staring players far off) still calls the private one: those hops are plain.
    */
   protected boolean teleport() {
      if (!this.level().isClientSide() && this.isAlive()) {
         double x = this.getX() + (this.random.nextDouble() - 0.5D) * 64.0D;
         double y = this.getY() + (double)(this.random.nextInt(64) - 32);
         double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 64.0D;
         return this.teleport(x, y, z);
      } else {
         return false;
      }
   }

   protected boolean teleport(double x, double y, double z) {
      return com.groid.cinematics.added.specialmobs.lib.Access.enderTeleport(this, x, y, z);
   }

   public _SpecialEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public SpecialMobData<_SpecialEndermanEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialEndermanEntity> getSpecies() {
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

   public void setSpecialPathfindingMalus(BlockPathTypes type, float malus) {
      this.setPathfindingMalus(type, malus);
   }

   protected final void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
      super.populateDefaultEquipmentSlots(random, difficulty);
   }

   public void finalizeSpecialSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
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
