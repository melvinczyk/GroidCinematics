package com.groid.cinematics.added.specialmobs.entity.witch;

import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialWitchEntity extends Witch implements ISpecialMob<_SpecialWitchEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialWitchEntity> SPECIES;
   private static final AttributeModifier DRINKING_SPEED_PENALTY = new AttributeModifier(UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E"), "Drinking speed penalty", -0.25D, Operation.ADDITION);
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialWitchEntity.class, EntityDataSerializers.FLOAT);
   private boolean fakeDrinkingPotion;
   protected int potionDrinkTimer;
   protected int potionUseCooldownTimer;
   public ItemStack sheathedItem = ItemStack.EMPTY;
   private SpecialMobData<_SpecialWitchEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(5349438).modBaseTexture("textures/entity/witch/base_witch.png").experience(5).throwAttack(1.0D, 1.0D, 60, 10.0D);
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Witch.createAttributes();
   }





   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialWitchEntity> getFactory() {
      return _SpecialWitchEntity::new;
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

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      if (!this.isDrinkingPotion()) {
         Vec3 vTarget = target.getDeltaMovement();
         double dX = target.getX() + vTarget.x - this.getX();
         double dY = target.getEyeY() - 1.1D - this.getY();
         double dZ = target.getZ() + vTarget.z - this.getZ();
         float dH = Mth.sqrt((float)(dX * dX + dZ * dZ));
         ItemStack potion = this.pickThrownPotion(target, damageMulti, dH);
         if (!potion.isEmpty()) {
            ThrownPotion thrownPotion = new ThrownPotion(this.level(), this);
            thrownPotion.setItem(potion);
            thrownPotion.setXRot(thrownPotion.getXRot() + 20.0F);
            thrownPotion.shoot(dX, dY + (double)(dH * 0.2F), dZ, 0.75F, 8.0F * this.getSpecialData().getRangedAttackSpread());
            if (!this.isSilent()) {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
            }

            this.level().addFreshEntity(thrownPotion);
         }
      }
   }

   protected ItemStack pickThrownPotion(LivingEntity target, float damageMulti, float distance) {
      if (target instanceof Raider) {
         ItemStack potion;
         if (target.getMobType() == MobType.UNDEAD) {
            potion = this.makeSplashPotion(Potions.HARMING);
         } else if (target.getHealth() <= 4.0F) {
            potion = this.makeSplashPotion(Potions.HEALING);
         } else {
            potion = this.makeSplashPotion(Potions.REGENERATION);
         }

         this.setTarget((LivingEntity)null);
         return this.pickVariantSupportPotion(potion, (Raider)target, distance);
      } else {
         ItemStack potion;
         if (distance >= 8.0F && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            potion = this.makeSplashPotion(Potions.SLOWNESS);
         } else if (target.getHealth() >= 8.0F && !target.hasEffect(MobEffects.POISON)) {
            potion = this.makeSplashPotion(Potions.POISON);
         } else if (distance <= 3.0F && !target.hasEffect(MobEffects.WEAKNESS) && this.random.nextFloat() < 0.25F) {
            potion = this.makeSplashPotion(Potions.WEAKNESS);
         } else if (target.getMobType() == MobType.UNDEAD) {
            potion = this.makeSplashPotion(Potions.HEALING);
         } else {
            potion = this.makeSplashPotion(Potions.HARMING);
         }

         return this.pickVariantThrownPotion(potion, target, damageMulti, distance);
      }
   }

   protected ItemStack pickVariantSupportPotion(ItemStack originalPotion, Raider target, float distance) {
      return originalPotion;
   }

   protected ItemStack pickVariantThrownPotion(ItemStack originalPotion, LivingEntity target, float damageMulti, float distance) {
      return originalPotion;
   }

   protected void tryUsingPotion() {
      if (this.random.nextFloat() < 0.15F && this.isEyeInFluid(FluidTags.WATER) && !this.hasEffect(MobEffects.WATER_BREATHING)) {
         this.usePotion(this.makePotion(Potions.WATER_BREATHING));
      } else if (this.random.nextFloat() < 0.15F && (this.isOnFire() || this.getLastDamageSource() != null && this.getLastDamageSource().is(DamageTypeTags.IS_FIRE)) && !this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         this.usePotion(this.makePotion(Potions.FIRE_RESISTANCE));
      } else if (this.random.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
         this.usePotion(this.makePotion(this.getMobType() == MobType.UNDEAD ? Potions.HARMING : Potions.HEALING));
      } else if (this.random.nextFloat() < 0.5F && this.getTarget() != null && !this.hasEffect(MobEffects.MOVEMENT_SPEED) && this.getTarget().distanceToSqr(this) > 121.0D) {
         this.usePotion((MobFamily.WITCH.config).WITCHES.useSplashSwiftness.get() ? this.makeSplashPotion(Potions.SWIFTNESS) : this.makePotion(Potions.SWIFTNESS));
      } else {
         this.tryVariantUsingPotion();
      }

   }

   protected void tryVariantUsingPotion() {
   }

   public void addVariantSaveData(CompoundTag saveTag) {
   }

   public void readVariantSaveData(CompoundTag saveTag) {
   }

   public _SpecialWitchEntity(EntityType<? extends _SpecialWitchEntity> entityType, Level level) {
      super(entityType, level);
      com.groid.cinematics.added.specialmobs.lib.Access.setUsingTime(this, Integer.MAX_VALUE);   // GROID: Witch.usingTime is private
      this.recalculateAttackGoal();
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
   }

   public void recalculateAttackGoal() {
      if (this.level() != null && !this.level().isClientSide) {
         AIHelper.removeGoals(this.goalSelector, RangedAttackGoal.class);
         this.goalSelector.addGoal(2, new RangedAttackGoal(this, (double)this.getSpecialData().getRangedWalkSpeed(), this.getSpecialData().getRangedAttackCooldown(), this.getSpecialData().getRangedAttackMaxRange()));
      }

   }

   public void drinkPotionUpdate() {
      --this.potionUseCooldownTimer;
      if (this.isDrinkingPotion()) {
         if (this.potionDrinkTimer-- <= 0) {
            ItemStack drinkingItem = this.getMainHandItem();
            this.usePotion(ItemStack.EMPTY);
            if (drinkingItem.getItem() == Items.POTION) {
               for(MobEffectInstance effect : PotionUtils.getMobEffects(drinkingItem)) {
                  this.addEffect(new MobEffectInstance(effect));
               }
            }
         }
      } else if (this.potionUseCooldownTimer <= 0) {
         this.tryUsingPotion();
      }

   }

   public void usePotion(ItemStack potion) {
      if (this.isDrinkingPotion() && !potion.isEmpty()) {
         this.usePotion(ItemStack.EMPTY);
      }

      if (potion.isEmpty()) {
         if (this.isDrinkingPotion()) {
            this.setUsingItem(false);
            this.potionDrinkTimer = 0;
            AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (attribute != null) {
               attribute.removeModifier(DRINKING_SPEED_PENALTY);
            }

            this.setItemSlot(EquipmentSlot.MAINHAND, this.sheathedItem);
            this.sheathedItem = ItemStack.EMPTY;
         }
      } else if (potion.getItem() == Items.POTION) {
         this.sheathedItem = this.getMainHandItem();
         this.setItemSlot(EquipmentSlot.MAINHAND, potion);
         this.setUsingItem(true);
         this.potionDrinkTimer = this.getMainHandItem().getUseDuration();
         if (!this.isSilent()) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         }

         AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (attribute != null) {
            attribute.removeModifier(DRINKING_SPEED_PENALTY);
            attribute.addTransientModifier(DRINKING_SPEED_PENALTY);
         }
      } else if (potion.getItem() != Items.SPLASH_POTION && potion.getItem() != Items.LINGERING_POTION) {
         SpecialMobs.LOG.warn("Witch {} attempted to use '{}' as a potion! Gross!", this.getClass().getSimpleName(), potion);
      } else {
         this.potionUseCooldownTimer = 40;
         ThrownPotion thrownPotion = new ThrownPotion(this.level(), this);
         thrownPotion.setItem(potion);
         thrownPotion.setXRot(thrownPotion.getXRot() + 20.0F);
         thrownPotion.shoot(0.0D, -1.0D, 0.0D, 0.2F, 0.0F);
         if (!this.isSilent()) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
         }

         this.level().addFreshEntity(thrownPotion);
      }

   }

   public ItemStack makePotion(Potion type) {
      return this.newPotion(Items.POTION, type);
   }

   public ItemStack makePotion(Collection<MobEffectInstance> effects) {
      return this.newPotion(Items.POTION, effects);
   }

   public ItemStack makeSplashPotion(Potion type) {
      return this.newPotion(Items.SPLASH_POTION, type);
   }

   public ItemStack makeSplashPotion(Collection<MobEffectInstance> effects) {
      return this.newPotion(Items.SPLASH_POTION, effects);
   }

   public ItemStack makeLingeringPotion(Potion type) {
      return this.newPotion(Items.LINGERING_POTION, type);
   }

   public ItemStack makeLingeringPotion(Collection<MobEffectInstance> effects) {
      return this.newPotion(Items.LINGERING_POTION, effects);
   }

   private ItemStack newPotion(ItemLike item, Potion type) {
      return PotionUtils.setPotion(new ItemStack(item), type);
   }

   private ItemStack newPotion(ItemLike item, Collection<MobEffectInstance> effects) {
      return PotionUtils.setCustomEffects(new ItemStack(item), effects);
   }

   public SpecialMobData<_SpecialWitchEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialWitchEntity> getSpecies() {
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

   public void finalizeSpecialSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnReason, @Nullable SpawnGroupData groupData) {
      this.finalizeVariantSpawn(level, difficulty, spawnReason, groupData);
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.isAlive()) {
         this.drinkPotionUpdate();
         this.fakeDrinkingPotion = true;
      }

      super.aiStep();
      this.getSpecialData().tick();
   }

   public boolean isDrinkingPotion() {
      if (this.fakeDrinkingPotion) {
         this.fakeDrinkingPotion = false;
         return true;
      } else {
         return super.isDrinkingPotion();
      }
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
      CompoundTag itemTag = new CompoundTag();
      if (!this.sheathedItem.isEmpty()) {
         this.sheathedItem.save(itemTag);
      }

      saveTag.put("SheathedItem", itemTag);
      saveTag.putShort("PotionUseTimer", (short)this.potionDrinkTimer);
      this.getSpecialData().writeToNBT(saveTag);
      this.addVariantSaveData(saveTag);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      if (NBTHelper.containsNumber(saveTag, "SheathedItem")) {
         this.sheathedItem = ItemStack.of(saveTag.getCompound("SheathedItem"));
      }

      if (NBTHelper.containsNumber(saveTag, "PotionUseTimer")) {
         this.potionDrinkTimer = saveTag.getShort("PotionUseTimer");
      }

      this.getSpecialData().readFromNBT(saveTag);
      this.readVariantSaveData(saveTag);
      this.recalculateAttackGoal();
   }
}
