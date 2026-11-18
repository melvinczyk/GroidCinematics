package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Access;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.CreeperSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import com.groid.cinematics.added.specialmobs.entity.ai.IExplodingMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class _SpecialCreeperEntity extends Creeper implements IExplodingMob, ISpecialMob<_SpecialCreeperEntity> {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<_SpecialCreeperEntity> SPECIES;
   private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(_SpecialCreeperEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Byte> EXPLODE_FLAGS = SynchedEntityData.defineId(_SpecialCreeperEntity.class, EntityDataSerializers.BYTE);
   private static final byte EXPLODE_FLAG_SUPERCHARGED = 1;
   private static final byte EXPLODE_FLAG_DEFUSE_IN_WATER = 2;
   private static final byte EXPLODE_FLAG_ON_FIRE = 4;
   private static final byte EXPLODE_FLAG_WHEN_SHOT = 8;
   private SpecialMobData<_SpecialCreeperEntity> specialData;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(0).modBaseTexture("textures/entity/creeper/base_creeper.png").experience(5);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new CreeperSpeciesConfig(manager, species, false, false, false);
   }

   public CreeperSpeciesConfig getConfig() {
      return (CreeperSpeciesConfig)this.getSpecies().config;
   }

   @SpecialMob.AttributeSupplier
   public static AttributeSupplier.Builder createAttributes() {
      return Creeper.createAttributes();
   }





   @SpecialMob.Factory
   public static EntityType.EntityFactory<_SpecialCreeperEntity> getFactory() {
      return _SpecialCreeperEntity::new;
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

   /** GROID: Creeper's own explodeCreeper is private (the original opened it with an access transformer), so {@link #tick} calls this one in its place. */
   protected void explodeCreeper() {
      if (!this.level().isClientSide) {
         this.dead = true;
         this.makeVariantExplosion(this.getVariantExplosionPower((float)this.explosionRadius()));
         this.discard();
         this.spawnLingeringCloud();
      }

   }

   protected float getVariantExplosionPower(float radius) {
      return radius * (this.isSupercharged() ? 3.5F : (this.isPowered() ? 2.0F : 1.0F));
   }

   protected void makeVariantExplosion(float explosionPower) {
      ExplosionHelper.explode(this, explosionPower, true, false);
   }

   protected void spawnLingeringCloud() {
      List<MobEffectInstance> effects = new ArrayList(this.getActiveEffects());
      this.modifyVariantLingeringCloudEffects(effects);
      if (!effects.isEmpty()) {
         AreaEffectCloud potionCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
         potionCloud.setRadius(this.getVariantExplosionPower((float)this.explosionRadius() - 0.5F));
         potionCloud.setRadiusOnUse(-0.5F);
         potionCloud.setWaitTime(10);
         potionCloud.setDuration(potionCloud.getDuration() / 2);
         potionCloud.setRadiusPerTick(-potionCloud.getRadius() / (float)potionCloud.getDuration());

         for(MobEffectInstance effect : effects) {
            potionCloud.addEffect(new MobEffectInstance(effect));
         }

         this.modifyVariantLingeringCloud(potionCloud);
         this.level().addFreshEntity(potionCloud);
      }

   }

   protected void modifyVariantLingeringCloudEffects(List<MobEffectInstance> potions) {
   }

   protected void modifyVariantLingeringCloud(AreaEffectCloud potionCloud) {
   }

   public void addVariantSaveData(CompoundTag saveTag) {
   }

   public void readVariantSaveData(CompoundTag saveTag) {
   }

   public _SpecialCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
      this.setCannotExplodeWhileWet(!this.getConfig().CREEPERS.canExplodeWhileWet.get());
      this.setExplodesWhileBurning(this.getConfig().CREEPERS.explodesWhileBurning.get());
      this.setExplodesWhenShot(this.getConfig().CREEPERS.explodesWhenShot.get());
      this.getSpecialData().initialize();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.specialData = new SpecialMobData(this, SCALE);
      this.entityData.define(EXPLODE_FLAGS, (byte)0);
   }

   public void tick() {
      if (this.isAlive()) {
         if (this.isInWaterRainOrBubble() && this.cannotExplodeWhileWet()) {
            if (this.isIgnited()) {
               this.entityData.set(Access.creeperIgnited(), false);
            }

            this.setSwellDir(-1);
         } else if (this.isOnFire() && this.explodesWhileBurning()) {
            this.setSwellDir(1);
         }

         // GROID: Creeper.tick would now swell to its fuse and call its private explodeCreeper (the vanilla blast). One tick early we explode
         // the species' way instead, which discards the creeper, so Creeper.tick finds it dead and does nothing.
         if (!this.level().isClientSide) {
            int dir = this.isIgnited() ? 1 : this.getSwellDir();
            if (dir > 0 && Access.swell(this) + dir >= Access.maxSwell(this)) {
               this.explodeCreeper();
            }
         }
      }

      super.tick();
   }

   /** GROID: Creeper's explosionRadius is private; read through {@link Access}. */
   protected int explosionRadius() {
      return Access.explosionRadius(this);
   }

   public void thunderHit(ServerLevel level, LightningBolt lightningBolt) {
      this.charge();
      super.thunderHit(level, lightningBolt);
      if (this.explodesWhileBurning()) {
         this.clearFire();
      }

   }

   public void charge() {
      if (!this.isPowered()) {
         this.setPowered(true);
         if ((MobFamily.CREEPER.config).CREEPERS.superchargeChance.rollChance(this.random)) {
            this.setSupercharged(true);
         }
      }

   }

   public void copyChargedState(_SpecialCreeperEntity other) {
      this.setPowered(other.isPowered());
      this.setSupercharged(other.isSupercharged());
   }

   private void setPowered(boolean charged) {
      this.entityData.set(Access.creeperPowered(), charged);
   }

   public boolean isSupercharged() {
      return this.getExplodeFlag((byte)1);
   }

   private void setSupercharged(boolean value) {
      if (value && !this.isPowered()) {
         this.setPowered(true);
      }

      this.setExplodeFlag((byte)1, value);
   }

   public boolean cannotExplodeWhileWet() {
      return this.getExplodeFlag((byte)2);
   }

   private void setCannotExplodeWhileWet(boolean value) {
      this.setExplodeFlag((byte)2, value);
      this.setPathfindingMalus(BlockPathTypes.WATER, value ? BlockPathTypes.LAVA.getMalus() : BlockPathTypes.WATER.getMalus());
   }

   public boolean explodesWhileBurning() {
      return this.getExplodeFlag((byte)4);
   }

   private void setExplodesWhileBurning(boolean value) {
      this.setExplodeFlag((byte)4, value);
      if (value) {
         this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, BlockPathTypes.DAMAGE_FIRE.getMalus());
         this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.BLOCKED.getMalus());
      } else {
         this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, BlockPathTypes.DANGER_FIRE.getMalus());
         this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, BlockPathTypes.DAMAGE_FIRE.getMalus());
      }

   }

   public boolean explodesWhenShot() {
      return this.getExplodeFlag((byte)8);
   }

   private void setExplodesWhenShot(boolean value) {
      this.setExplodeFlag((byte)8, value);
   }

   private boolean getExplodeFlag(byte flag) {
      return (this.entityData.get(EXPLODE_FLAGS) & flag) != 0;
   }

   private void setExplodeFlag(byte flag, boolean value) {
      byte allFlags = this.entityData.get(EXPLODE_FLAGS);
      if (value == ((allFlags & flag) == 0)) {
         this.entityData.set(EXPLODE_FLAGS, (byte)(allFlags ^ flag));
      }

   }

   public SpecialMobData<_SpecialCreeperEntity> getSpecialData() {
      return this.specialData;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends _SpecialCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public final int getExperience() {
      return this.xpReward;
   }

   public final void setExperience(int xp) {
      this.xpReward = xp;
   }

   public void setSpecialPathfindingMalus(BlockPathTypes type, float malus) {
      this.setPathfindingMalus(type, malus);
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
      if (level.getLevelData().isThundering()) {
         double chargedChance = this.getConfig().CREEPERS.stormChargeChance.get() < 0.0D ? (MobFamily.CREEPER.config).CREEPERS.familyStormChargeChance.get() : this.getConfig().CREEPERS.stormChargeChance.get();
         if (this.random.nextDouble() < chargedChance) {
            this.charge();
         }
      }

      this.finalizeVariantSpawn(level, difficulty, spawnType, groupData);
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
      if (this.isSensitiveToWater() && source.getDirectEntity() instanceof Snowball) {
         amount = Math.max(3.0F, amount);
      }

      if (super.hurt(source, amount)) {
         if (source.getDirectEntity() != source.getEntity() && this.explodesWhenShot()) {
            this.ignite();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return this.getSpecialData().isPotionApplicable(effect);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      saveTag.putBoolean("Supercharged", this.isSupercharged());
      saveTag.putBoolean("CannotExplodeWhileWet", this.cannotExplodeWhileWet());
      saveTag.putBoolean("ExplodesWhileBurning", this.explodesWhileBurning());
      saveTag.putBoolean("ExplodesWhenShot", this.explodesWhenShot());
      this.getSpecialData().writeToNBT(saveTag);
      this.addVariantSaveData(saveTag);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      CompoundTag saveTag = SpecialMobData.getSaveLocation(tag);
      if (NBTHelper.containsNumber(saveTag, "Supercharged")) {
         this.setSupercharged(saveTag.getBoolean("Supercharged"));
      }

      if (NBTHelper.containsNumber(saveTag, "CannotExplodeWhileWet")) {
         this.setCannotExplodeWhileWet(saveTag.getBoolean("CannotExplodeWhileWet"));
      }

      if (NBTHelper.containsNumber(saveTag, "ExplodesWhileBurning")) {
         this.setExplodesWhileBurning(saveTag.getBoolean("ExplodesWhileBurning"));
      }

      if (NBTHelper.containsNumber(saveTag, "ExplodesWhenShot")) {
         this.setExplodesWhenShot(saveTag.getBoolean("ExplodesWhenShot"));
      }

      this.getSpecialData().readFromNBT(saveTag);
      this.readVariantSaveData(saveTag);
   }
}
