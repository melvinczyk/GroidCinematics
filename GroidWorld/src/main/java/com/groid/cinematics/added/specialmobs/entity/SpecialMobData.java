package com.groid.cinematics.added.specialmobs.entity;

import com.groid.cinematics.added.specialmobs.lib.Cfg.RegistryEntryList;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.SpecialMobs;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class SpecialMobData<T extends Mob & ISpecialMob<T>> {
   private final T theEntity;
   private final EntityDataAccessor<Float> renderScale;
   private int healTimeMax;
   private int healTime;
   private float fallDamageMultiplier;
   private boolean isImmuneToFire;
   private boolean isImmuneToBurning;
   private boolean canBreatheInWater;
   private boolean ignoreWaterPush;
   private boolean isDamagedByWater;
   private boolean allowLeashing;
   private boolean ignorePressurePlates;
   private final HashSet<Block> immuneToStickyBlocks = new HashSet();
   private final HashSet<MobEffect> immuneToPotions = new HashSet();
   private float rangedAttackDamage;
   private float rangedAttackSpread;
   private float rangedWalkSpeed;
   private int rangedAttackCooldown;
   private int rangedAttackMaxCooldown;
   private float rangedAttackMaxRange;

   public static CompoundTag getSaveLocation(CompoundTag tag) {
      CompoundTag forgeTag = NBTHelper.getOrCreateCompound(tag, "ForgeData");
      return NBTHelper.getOrCreateCompound(forgeTag, "SpecialMobsData");
   }

   public SpecialMobData(T entity, EntityDataAccessor<Float> scale) {
      this.theEntity = entity;
      this.renderScale = scale;
      entity.getEntityData().define(this.renderScale, 0.0F);
      entity.getEntityData().set(this.renderScale, this.nextScale());
      SpeciesConfig.General config = this.theEntity.getSpecies().config.GENERAL;
      this.setRangedAttackDamage(config.rangedAttackDamage == null ? -1.0F : (float)config.rangedAttackDamage.get());
      this.setRangedAttackSpread(config.rangedAttackSpread == null ? -1.0F : (float)config.rangedAttackSpread.get());
      this.setRangedWalkSpeed(config.rangedWalkSpeed == null ? -1.0F : (float)config.rangedWalkSpeed.get());
      this.setRangedAttackCooldown(config.rangedAttackCooldown == null ? -1 : config.rangedAttackCooldown.get());
      this.setRangedAttackMaxCooldown(config.rangedAttackMaxCooldown == null ? -1 : config.rangedAttackMaxCooldown.get());
      this.setRangedAttackMaxRange(config.rangedAttackMaxRange == null ? -1.0F : (float)config.rangedAttackMaxRange.get());
   }

   public void initialize() {
      SpeciesConfig.General config = this.theEntity.getSpecies().config.GENERAL;
      this.theEntity.setExperience(config.experience.get());
      this.setRegenerationTime(config.healTime.get());
      this.setFallDamageMultiplier((float)config.fallDamageMultiplier.get());
      this.setImmuneToFire(config.isImmuneToFire.get());
      this.setImmuneToBurning(config.isImmuneToBurning.get());
      this.setCanBreatheInWater(config.canBreatheInWater.get());
      this.setIgnoreWaterPush(config.ignoreWaterPush.get());
      this.setDamagedByWater(config.isDamagedByWater.get());
      this.setAllowLeashing(config.allowLeashing.get());
      this.setIgnorePressurePlates(config.ignorePressurePlates.get());
      this.addStickyBlockImmunity(((RegistryEntryList)config.immuneToStickyBlocks.get()).getEntries());
      this.addPotionImmunity(((RegistryEntryList)config.immuneToPotions.get()).getEntries());
   }

   public void tick() {
      if (!this.theEntity.level().isClientSide && this.theEntity.isAlive() && this.healTimeMax > 0 && ++this.healTime >= this.healTimeMax) {
         this.healTime = 0;
         this.theEntity.heal(1.0F);
      }

   }

   public ResourceLocation getTexture() {
      return this.theEntity.getSpecies().bestiaryInfo.texture;
   }

   @Nullable
   public ResourceLocation getTextureEyes() {
      return this.theEntity.getSpecies().bestiaryInfo.eyesTexture;
   }

   @Nullable
   public ResourceLocation getTextureOverlay() {
      return this.theEntity.getSpecies().bestiaryInfo.overlayTexture;
   }

   @Nullable
   public ResourceLocation getTextureAnimation() {
      return this.theEntity.getSpecies().bestiaryInfo.animationTexture;
   }

   public float getRenderScale() {
      return this.theEntity.getEntityData().get(this.renderScale);
   }

   public void setRenderScale(float scale) {
      if (!this.theEntity.level().isClientSide) {
         this.theEntity.getEntityData().set(this.renderScale, scale);
      }

   }

   public float getHeightScale() {
      return this.theEntity.getSpecies().getHeightScale();
   }

   public float getHeightScaleByAge() {
      return this.getHeightScale() * (this.theEntity.isBaby() ? 0.53448F : 1.0F);
   }

   private float getBaseScale() {
      return this.theEntity.getSpecies().bestiaryInfo.baseScale;
   }

   private float nextScale() {
      if (this.theEntity.level() != null && !this.theEntity.level().isClientSide()) {
         MobFamily.Species<? extends T> species = this.theEntity.getSpecies();
         double randomScaling;
         if (species.config.GENERAL.randomScaling.get() >= 0.0D) {
            randomScaling = species.config.GENERAL.randomScaling.get();
         } else if (species.family.config.GENERAL.familyRandomScaling.get() >= 0.0D) {
            randomScaling = species.family.config.GENERAL.familyRandomScaling.get();
         } else {
            randomScaling = Config.MAIN.GENERAL.masterRandomScaling.get();
         }

         return randomScaling <= 0.0D ? this.getBaseScale() : this.getBaseScale() * (1.0F + (this.theEntity.getRandom().nextFloat() - 0.5F) * 2.0F * (float)randomScaling);
      } else {
         return this.getBaseScale();
      }
   }

   private void setRegenerationTime(int ticks) {
      this.healTimeMax = ticks;
   }

   public float getFallDamageMultiplier() {
      return this.fallDamageMultiplier;
   }

   private void setFallDamageMultiplier(float value) {
      this.fallDamageMultiplier = value;
   }

   public boolean isImmuneToFire() {
      return this.isImmuneToFire;
   }

   private void setImmuneToFire(boolean value) {
      this.isImmuneToFire = value;
      if (value) {
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.LAVA, BlockPathTypes.WATER.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DANGER_FIRE, BlockPathTypes.OPEN.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.OPEN.getMalus());
      } else {
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.LAVA, BlockPathTypes.LAVA.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DANGER_FIRE, BlockPathTypes.DANGER_FIRE.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.DAMAGE_FIRE.getMalus());
      }

   }

   public boolean isImmuneToBurning() {
      return this.isImmuneToBurning;
   }

   private void setImmuneToBurning(boolean value) {
      this.theEntity.clearFire();
      this.isImmuneToBurning = value;
      if (value) {
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.OPEN.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.DANGER_FIRE.getMalus());
      } else {
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DANGER_FIRE, BlockPathTypes.DANGER_FIRE.getMalus());
         this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.DAMAGE_FIRE.getMalus());
      }

   }

   public boolean allowLeashing() {
      return this.allowLeashing;
   }

   private void setAllowLeashing(boolean value) {
      this.allowLeashing = value;
   }

   public boolean ignorePressurePlates() {
      return this.ignorePressurePlates;
   }

   private void setIgnorePressurePlates(boolean value) {
      this.ignorePressurePlates = value;
   }

   public boolean canBreatheInWater() {
      return this.canBreatheInWater;
   }

   private void setCanBreatheInWater(boolean value) {
      this.canBreatheInWater = value;
   }

   public boolean ignoreWaterPush() {
      return this.ignoreWaterPush;
   }

   private void setIgnoreWaterPush(boolean value) {
      this.ignoreWaterPush = value;
   }

   public boolean isDamagedByWater() {
      return this.isDamagedByWater;
   }

   private void setDamagedByWater(boolean value) {
      this.isDamagedByWater = value;
      this.theEntity.setSpecialPathfindingMalus(BlockPathTypes.WATER, value ? BlockPathTypes.LAVA.getMalus() : BlockPathTypes.WATER.getMalus());
   }

   public boolean canBeStuckIn(@Nullable BlockState block) {
      return block != null && !this.immuneToStickyBlocks.contains(block.getBlock());
   }

   private void addStickyBlockImmunity(Collection<Block> blocks) {
      this.immuneToStickyBlocks.addAll(blocks);
   }

   public boolean isPotionApplicable(MobEffectInstance effect) {
      MobEffectEvent.Applicable event = new MobEffectEvent.Applicable(this.theEntity, effect);
      MinecraftForge.EVENT_BUS.post(event);
      boolean var10000;
      switch (event.getResult()) {
         case DENY:
            var10000 = false;
            break;
         case ALLOW:
            var10000 = true;
            break;
         default:
            var10000 = !this.immuneToPotions.contains(effect.getEffect());
      }

      return var10000;
   }

   private void addPotionImmunity(Collection<MobEffect> effects) {
      this.immuneToPotions.addAll(effects);
   }

   public float getRangedAttackDamage() {
      return this.rangedAttackDamage;
   }

   public void setRangedAttackDamage(float value) {
      this.rangedAttackDamage = value;
   }

   public float getRangedAttackSpread() {
      return this.rangedAttackSpread;
   }

   public void setRangedAttackSpread(float value) {
      this.rangedAttackSpread = value;
   }

   public float getRangedWalkSpeed() {
      return this.rangedWalkSpeed;
   }

   public void setRangedWalkSpeed(float value) {
      this.rangedWalkSpeed = value;
   }

   public int getRangedAttackCooldown() {
      return this.rangedAttackCooldown;
   }

   public void setRangedAttackCooldown(int value) {
      this.rangedAttackCooldown = value;
   }

   public int getRangedAttackMaxCooldown() {
      return this.rangedAttackMaxCooldown;
   }

   public void setRangedAttackMaxCooldown(int value) {
      this.rangedAttackMaxCooldown = value;
   }

   public float getRangedAttackMaxRange() {
      return this.rangedAttackMaxRange;
   }

   public void setRangedAttackMaxRange(float value) {
      this.rangedAttackMaxRange = value;
   }

   public void disableRangedAttack() {
      this.setRangedAttackMaxRange(0.0F);
   }

   public void writeToNBT(CompoundTag tag) {
      tag.putFloat("RenderScale", this.getRenderScale());
      tag.putInt("Experience", this.theEntity.getExperience());
      tag.putByte("Regeneration", (byte)this.healTimeMax);
      tag.putFloat("FallMulti", this.getFallDamageMultiplier());
      tag.putBoolean("FireImmune", this.isImmuneToFire());
      tag.putBoolean("BurningImmune", this.isImmuneToBurning());
      tag.putBoolean("Leashable", this.allowLeashing());
      tag.putBoolean("UnderPressure", this.ignorePressurePlates());
      tag.putBoolean("DrownImmune", this.canBreatheInWater());
      tag.putBoolean("WaterPushImmune", this.ignoreWaterPush());
      tag.putBoolean("WaterDamage", this.isDamagedByWater());
      ListTag stickyBlocksTag = new ListTag();

      for(Block block : this.immuneToStickyBlocks) {
         ResourceLocation regKey = ForgeRegistries.BLOCKS.getKey(block);
         if (regKey != null) {
            stickyBlocksTag.add(StringTag.valueOf(SpecialMobs.toString(regKey)));
         }
      }

      tag.put("StickyImmune", stickyBlocksTag);
      ListTag potionsTag = new ListTag();

      for(MobEffect effect : this.immuneToPotions) {
         ResourceLocation regKey = ForgeRegistries.MOB_EFFECTS.getKey(effect);
         if (regKey != null) {
            potionsTag.add(StringTag.valueOf(SpecialMobs.toString(regKey)));
         }
      }

      tag.put("PotionImmune", potionsTag);
      if (this.getRangedAttackDamage() >= 0.0F) {
         tag.putFloat("RangedDamage", this.getRangedAttackDamage());
      }

      if (this.getRangedAttackSpread() >= 0.0F) {
         tag.putFloat("RangedSpread", this.getRangedAttackSpread());
      }

      if (this.getRangedWalkSpeed() >= 0.0F) {
         tag.putFloat("RangedWalkSpeed", this.getRangedWalkSpeed());
      }

      if (this.getRangedAttackCooldown() >= 0) {
         tag.putShort("RangedCDMin", (short)this.getRangedAttackCooldown());
      }

      if (this.getRangedAttackMaxCooldown() >= 0) {
         tag.putShort("RangedCDMax", (short)this.getRangedAttackMaxCooldown());
      }

      if (this.getRangedAttackMaxRange() >= 0.0F) {
         tag.putFloat("MaxRange", this.getRangedAttackMaxRange());
      }

   }

   public void readFromNBT(CompoundTag tag) {
      if (NBTHelper.containsNumber(tag, "RenderScale")) {
         this.setRenderScale(tag.getFloat("RenderScale"));
      }

      if (NBTHelper.containsNumber(tag, "Experience")) {
         this.theEntity.setExperience(tag.getInt("Experience"));
      }

      if (NBTHelper.containsNumber(tag, "Regeneration")) {
         this.healTimeMax = tag.getByte("Regeneration");
      }

      if (NBTHelper.containsNumber(tag, "FallMulti")) {
         this.setFallDamageMultiplier(tag.getFloat("FallMulti"));
      }

      if (NBTHelper.containsNumber(tag, "FireImmune")) {
         this.setImmuneToFire(tag.getBoolean("FireImmune"));
      }

      if (NBTHelper.containsNumber(tag, "BurningImmune")) {
         this.setImmuneToBurning(tag.getBoolean("BurningImmune"));
      }

      if (NBTHelper.containsNumber(tag, "DrownImmune")) {
         this.setCanBreatheInWater(tag.getBoolean("DrownImmune"));
      }

      if (NBTHelper.containsNumber(tag, "WaterPushImmune")) {
         this.setIgnoreWaterPush(tag.getBoolean("WaterPushImmune"));
      }

      if (NBTHelper.containsNumber(tag, "WaterDamage")) {
         this.setDamagedByWater(tag.getBoolean("WaterDamage"));
      }

      if (NBTHelper.containsNumber(tag, "Leashable")) {
         this.setAllowLeashing(tag.getBoolean("Leashable"));
      }

      if (NBTHelper.containsNumber(tag, "UnderPressure")) {
         this.setIgnorePressurePlates(tag.getBoolean("UnderPressure"));
      }

      if (NBTHelper.containsList(tag, "StickyImmune")) {
         List<String> blockIds = NBTHelper.getStringList(tag, "StickyImmune");
         this.immuneToStickyBlocks.clear();

         for(String id : blockIds) {
            Block block = (Block)ForgeRegistries.BLOCKS.getValue(ResourceLocation.tryParse(id));
            if (block != null && !block.defaultBlockState().is(Blocks.AIR)) {
               this.immuneToStickyBlocks.add(block);
            }
         }
      }

      if (NBTHelper.containsList(tag, "PotionImmune")) {
         List<String> mobEffectIds = NBTHelper.getStringList(tag, "PotionImmune");
         this.immuneToPotions.clear();

         for(String id : mobEffectIds) {
            MobEffect effect = (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(ResourceLocation.tryParse(id));
            if (effect != null) {
               this.immuneToPotions.add(effect);
            }
         }
      }

      if (NBTHelper.containsNumber(tag, "RangedDamage")) {
         this.setRangedAttackDamage(tag.getFloat("RangedDamage"));
      }

      if (NBTHelper.containsNumber(tag, "RangedSpread")) {
         this.setRangedAttackSpread(tag.getFloat("RangedSpread"));
      }

      if (NBTHelper.containsNumber(tag, "RangedWalkSpeed")) {
         this.setRangedWalkSpeed(tag.getFloat("RangedWalkSpeed"));
      }

      if (NBTHelper.containsNumber(tag, "RangedCDMin")) {
         this.setRangedAttackCooldown(tag.getShort("RangedCDMin"));
      }

      if (NBTHelper.containsNumber(tag, "RangedCDMax")) {
         this.setRangedAttackMaxCooldown(tag.getShort("RangedCDMax"));
      }

      if (NBTHelper.containsNumber(tag, "MaxRange")) {
         this.setRangedAttackMaxRange(tag.getFloat("MaxRange"));
      }

   }
}
