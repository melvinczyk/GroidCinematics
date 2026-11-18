package com.groid.cinematics.added.specialmobs.entity.magmacube;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialMagmaCubeEntity extends MagmaCube implements ISpecialMob<_SpecialMagmaCubeEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialMagmaCubeEntity> SPECIES;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialMagmaCubeEntity.class, EntityDataSerializers.FLOAT);
   private static ListTag magmaCubeAttributeSnapshot;
   private int slimeExperienceValue = 0;
   private SpecialMobData<_SpecialMagmaCubeEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16579584).modBaseTexture("textures/entity/magma_cube/base_magmacube.png").experience(0);
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return MagmaCube.createAttributes();
   }






   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialMagmaCubeEntity> getFactory() {
      return _SpecialMagmaCubeEntity::new;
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

   private static ListTag getAttributeSnapshot() {
      if (magmaCubeAttributeSnapshot == null) {
         magmaCubeAttributeSnapshot = (new AttributeMap(createAttributes().build())).save();
      }

      return magmaCubeAttributeSnapshot;
   }

   public _SpecialMagmaCubeEntity(EntityType<? extends _SpecialMagmaCubeEntity> entityType, Level level) {
      super(entityType, level);
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public void setSize(int size, boolean resetHealth) {
      this.getAttributes().load(getAttributeSnapshot());
      super.setSize(size, resetHealth);
      this.getSpecies().config.GENERAL.attributeChanges.apply(this);
      if (resetHealth) {
         this.setHealth(this.getMaxHealth());
      }

      this.setExperience(this.getExperience());
   }

   public SpecialMobData<_SpecialMagmaCubeEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialMagmaCubeEntity> getSpecies() {
      return SPECIES;
   }

   public final int getExperience() {
      return this.slimeExperienceValue;
   }

   public final void setExperience(int xp) {
      this.slimeExperienceValue = xp;
      this.xpReward = this.getSize() + xp;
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

   public void finalizeSpecialSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnReason, @Nullable SpawnGroupData groupData) {
      this.finalizeVariantSpawn(level, difficulty, spawnReason, groupData);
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
      float modifiedDistance = this.getSize() == 1 ? distance : Math.max(0.0F, distance - (float)this.getSize());
      return super.causeFallDamage(modifiedDistance, damageMultiplier * this.getSpecialData().getFallDamageMultiplier(), damageSource);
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
