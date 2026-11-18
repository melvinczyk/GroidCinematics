package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.ZombieSpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialHurtByTargetGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialZombieEntity extends Zombie implements RangedAttackMob, ISpecialMob<_SpecialZombieEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialZombieEntity> SPECIES;
   protected static final double DEFAULT_BOW_CHANCE = 0.05D;
   protected static final double DEFAULT_SHIELD_CHANCE = 0.02D;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialZombieEntity.class, EntityDataSerializers.FLOAT);
   private Goal currentAttackAI;
   private SpecialMobData<_SpecialZombieEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(7969893).modBaseTexture("textures/entity/zombie/base_zombie.png").experience(5).undead().bowAttack(2.0D, 1.4D, 0.8D, 30, 12.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new ZombieSpeciesConfig(manager, species, 0.05D, 0.02D);
   }

   public ZombieSpeciesConfig getConfig() {
      return (ZombieSpeciesConfig)this.getSpecies().config;
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Zombie.createAttributes();
   }





   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialZombieEntity> getFactory() {
      return _SpecialZombieEntity::new;
   }

   protected void registerGoals() {
      super.registerGoals();
      AIHelper.removeGoals(this.goalSelector, ZombieAttackGoal.class);
      AIHelper.replaceHurtByTarget(this, (new SpecialHurtByTargetGoal(this, Zombie.class)).setAlertOthers(ZombifiedPiglin.class));
      this.registerVariantGoals();
   }

   protected void registerVariantGoals() {
   }

   protected int getVariantAttackPriority() {
      return 2;
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
   }

   protected void doUnderWaterConversion() {
      this.convertToZombieType(this.getVariantConversionType());
      LevelEventHelper.ZOMBIE_CONVERTED_TO_DROWNED.play(this);
   }

   /** GROID: the drowned family is not ported; were a zombie ever to convert, it would become a vanilla drowned. It never does: see {@link #convertsInWater}. */
   protected EntityType<? extends Zombie> getVariantConversionType() {
      return EntityType.DROWNED;
   }


   public void performRangedAttack(LivingEntity target, float damageMulti) {
      ItemStack arrowItem = this.getProjectile(this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, (item) -> item instanceof BowItem)));
      AbstractArrow arrow = this.getArrow(arrowItem, damageMulti);
      if (this.getMainHandItem().getItem() instanceof BowItem) {
         arrow = ((BowItem)this.getMainHandItem().getItem()).customArrow(arrow);
      }

      double dX = target.getX() - this.getX();
      double dY = target.getY(0.3333D) - arrow.getY();
      double dZ = target.getZ() - this.getZ();
      double dH = (double)Mth.sqrt((float)(dX * dX + dZ * dZ));
      arrow.shoot(dX, dY + dH * 0.2D, dZ, 1.6F, this.getSpecialData().getRangedAttackSpread() * (float)(14 - 4 * this.level().getDifficulty().getId()));
      this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
      this.level().addFreshEntity(arrow);
   }

   protected AbstractArrow getArrow(ItemStack arrowItem, float damageMulti) {
      return this.getVariantArrow(ProjectileUtil.getMobArrow(this, arrowItem, damageMulti * this.getSpecialData().getRangedAttackDamage() / 2.0F), arrowItem, damageMulti);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      return arrow;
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

   public _SpecialZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
      this.reassessWeaponGoal();
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public void setItemSlot(EquipmentSlot slot, ItemStack item) {
      super.setItemSlot(slot, item);
      if (!this.level().isClientSide) {
         this.reassessWeaponGoal();
      }

   }

   public void reassessWeaponGoal() {
      if (this.level() != null && !this.level().isClientSide) {
         if (this.currentAttackAI != null) {
            this.goalSelector.removeGoal(this.currentAttackAI);
         }

         SpecialMobData<_SpecialZombieEntity> data = this.getSpecialData();
         ItemStack weapon = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, (item) -> item instanceof BowItem));
         if (data.getRangedAttackMaxRange() > 0.0F && weapon.getItem() == Items.BOW) {
            this.currentAttackAI = new RangedBowAttackGoal(this, (double)data.getRangedWalkSpeed(), data.getRangedAttackCooldown(), data.getRangedAttackMaxRange());
         } else {
            this.currentAttackAI = new ZombieAttackGoal(this, 1.0D, false);
         }

         this.goalSelector.addGoal(this.getVariantAttackPriority(), this.currentAttackAI);
      }

   }

   /** GROID: Delve mobs keep their species: no turning into a drowned underwater (was: unless sensitive to water). */
   protected boolean convertsInWater() {
      return false;
   }

   public SpecialMobData<_SpecialZombieEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialZombieEntity> getSpecies() {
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
      if (this.getSpecialData().getRangedAttackMaxRange() > 0.0F && this.getConfig().ZOMBIES.bowEquipChance.rollChance(this.random)) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
      } else if (this.getConfig().ZOMBIES.shieldEquipChance.rollChance(this.random)) {
         this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
      }

      this.finalizeVariantSpawn(level, difficulty, spawnType, groupData);
      this.reassessWeaponGoal();
   }

   public void aiStep() {
      super.aiStep();
      this.getSpecialData().tick();
   }

   protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
      return super.getStandingEyeHeight(pose, size) * this.getSpecialData().getHeightScale();
   }

   public boolean fireImmune() {
      return this.getSpecialData().isImmuneToFire();
   }

   public void setRemainingFireTicks(int ticks) {
      if (!this.getSpecialData().isImmuneToBurning()) {
         super.setRemainingFireTicks(ticks);
      }

   }

   protected boolean isSunSensitive() {
      return !this.getSpecialData().isImmuneToFire() && !this.getSpecialData().isImmuneToBurning();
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
      Entity entity = source.getDirectEntity();
      if (this.isSensitiveToWater() && entity instanceof Snowball) {
         amount = Math.max(3.0F, amount);
      }

      return amount > 0.0F && MobHelper.tryBlockAttack(this, source, true) ? false : super.hurt(source, amount);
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
      this.reassessWeaponGoal();
   }
}
