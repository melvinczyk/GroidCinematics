package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrBlockGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrDrinkPotionGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrVariant;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import com.groid.cinematics.added.mebahel.draugr.util.PreDamageResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class DraugrEntity extends Monster implements GeoEntity {
   boolean raidSpawnIntro = false;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<Integer> POTION_TYPE = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.INT);
   public static final int POTION_NONE = 0;
   public static final int POTION_HEAL = 1;
   public static final int POTION_STRENGTH = 2;
   public static final int POTION_RESISTANCE = 3;
   public static final int POTION_SPEED = 4;
   public static final int POTION_INVISIBILITY = 5;
   private boolean wantsToDrinkPotion = false;
   private boolean wantsToBlock = false;
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> IS_PART_OF_RAID = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> HAS_SPAWNED = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> BLOCKING = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> HAS_HEAL_POTION = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> USING_POTION = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> HEAL_TICKS = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.FLOAT);
   public double speed;

   public DraugrEntity(EntityType<? extends Monster> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      this.speed = ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).getValue();
   }

   public void setRaidSpawnIntro(boolean value) {
      this.raidSpawnIntro = value;
   }

   public boolean isInSpawnIntro() {
      return this.raidSpawnIntro && !this.getHasSpawned();
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public void setPotionType(int type) {
      this.entityData.set(POTION_TYPE, type);
   }

   public int getPotionType() {
      return this.entityData.get(POTION_TYPE);
   }

   public void setHasPotion(boolean value) {
      this.entityData.set(HAS_HEAL_POTION, value);
   }

   public boolean hasPotion() {
      return this.entityData.get(HAS_HEAL_POTION);
   }

   public boolean wantsToDrinkPotion() {
      return this.wantsToDrinkPotion;
   }

   public void requestPotionUse() {
      this.wantsToDrinkPotion = true;
   }

   public void clearPotionUseRequest() {
      this.wantsToDrinkPotion = false;
   }

   public boolean wantsToBlock() {
      return this.wantsToBlock;
   }

   public void requestBlock() {
      this.wantsToBlock = true;
   }

   public void clearBlockRequest() {
      this.wantsToBlock = false;
   }

   public boolean shouldDespawnInPeaceful() {
      return this.level().getDifficulty() == Difficulty.PEACEFUL;
   }

   public void setHealTicks(int value) {
      this.entityData.set(HEAL_TICKS, value);
   }

   public int getHealTicks() {
      return this.entityData.get(HEAL_TICKS);
   }

   public boolean isUsingPotion() {
      return this.entityData.get(USING_POTION);
   }

   public void setUsingPotion(boolean value) {
      this.entityData.set(USING_POTION, value);
   }

   public void setBlocking(boolean blocking) {
      this.entityData.set(BLOCKING, blocking);
   }

   public boolean isBlocking() {
      return this.entityData.get(BLOCKING);
   }

   public boolean getHasSpawned() {
      return this.entityData.get(HAS_SPAWNED);
   }

   public void setHasSpawned(boolean bool) {
      this.entityData.set(HAS_SPAWNED, bool);
   }

   public boolean isPartOfRaid() {
      return this.entityData.get(IS_PART_OF_RAID);
   }

   public void setPartOfRaid(Boolean isPartOfRaid) {
      this.entityData.set(IS_PART_OF_RAID, isPartOfRaid);
   }

   public void setSwinging(boolean swinging) {
      this.entityData.set(SWINGING, swinging);
   }

   public boolean isSwinging() {
      return this.entityData.get(SWINGING);
   }

   public void setAttackName(String attackName) {
      this.entityData.set(ATTACK_NAME, attackName);
   }

   public String getAttackName() {
      return (String)this.entityData.get(ATTACK_NAME);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SWINGING, false);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(IS_PART_OF_RAID, false);
      this.entityData.define(ATTACK_NAME, "attack");
      this.entityData.define(HAS_SPAWNED, false);
      this.entityData.define(BLOCKING, false);
      this.entityData.define(HAS_HEAL_POTION, false);
      this.entityData.define(USING_POTION, false);
      this.entityData.define(POTION_TYPE, 0);
      this.entityData.define(HEAL_TICKS, 0);
      this.entityData.define(SCALE, 1.0F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DraugrDrinkPotionGoal(this));
      this.goalSelector.addGoal(3, new DraugrBlockGoal(this));
      this.goalSelector.addGoal(4, new DraugrMeleeAttackGoal(this, 1.0D, 25, 15, 10));
      this.goalSelector.addGoal(9, new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DraugrEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.draugrEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.draugrEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.draugrEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState predicate(AnimationState animationState) {
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (animationState.isMoving()) {
         animationState.getController().setAnimation(RawAnimation.begin().then("transition_walk", LoopType.PLAY_ONCE).then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!animationState.isMoving() && !this.isSwinging()) {
         animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 0, (state) -> PlayState.CONTINUE)).triggerableAnim("attack", RawAnimation.begin().then("attack", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo1", RawAnimation.begin().then("attack_combo1", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo2", RawAnimation.begin().then("attack_combo2", LoopType.PLAY_ONCE)).triggerableAnim("block_attack", RawAnimation.begin().then("block_attack", LoopType.PLAY_ONCE)).triggerableAnim("drink_potion", RawAnimation.begin().then("drink_potion", LoopType.PLAY_ONCE))});
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, (state) -> {
         if (!this.getHasSpawned()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
         } else {
            return PlayState.STOP;
         }
      })});
   }

   public DraugrVariant getVariant() {
      return DraugrVariant.byId(this.getTypeVariant() & 255);
   }

   public int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   private void setVariant(DraugrVariant variant) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      Holder<Biome> biome = world.getBiome(this.blockPosition());
      boolean useAxeVariant = this.random.nextBoolean();
      DraugrVariant variant;
      if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_DESERT) && !biome.is(net.minecraft.tags.BiomeTags.IS_BADLANDS)) {
         if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_COLD) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraft.tags.BiomeTags.IS_TAIGA)) {
            variant = useAxeVariant ? DraugrVariant.TEMPERATE_AXE : DraugrVariant.TEMPERATE;
         } else {
            variant = useAxeVariant ? DraugrVariant.COLD_AXE : DraugrVariant.COLD;
         }
      } else {
         variant = useAxeVariant ? DraugrVariant.HOT_AXE : DraugrVariant.HOT;
      }

      this.setVariant(variant);
      if (this.random.nextFloat() < ModCombatBalancingConfig.draugrSpawnWithPotionProbability / 100.0F) {
         this.giveRandomMeleePotion();
      }

      float randomScale = 1.0F + this.random.nextFloat() * 0.15F;
      this.setDraugrScale(randomScale);
      this.setHasSpawned(!this.raidSpawnIntro);
      return super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
   }

   public float getDraugrScale() {
      return this.entityData.get(SCALE);
   }

   public void setDraugrScale(float scale) {
      this.entityData.set(SCALE, scale);
   }

   public void giveRandomMeleePotion() {
      int roll = this.random.nextInt(3);
      int type;
      switch (roll) {
         case 0:
            type = 1;
            break;
         case 1:
            type = 2;
            break;
         default:
            type = 3;
      }

      this.setPotionType(type);
      this.setHasPotion(true);
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      double rand = Math.random();
      if (rand < 0.25D) {
         return ModSounds.DRAUGR_HURT_1;
      } else if (rand < 0.5D) {
         return ModSounds.DRAUGR_HURT_2;
      } else {
         return rand < 0.75D ? ModSounds.DRAUGR_HURT_3 : ModSounds.DRAUGR_HURT_4;
      }
   }

   protected SoundEvent getDeathSound() {
      return ModSounds.DRAUGR_DEATH_1;
   }

   protected SoundEvent getAmbientSound() {
      double rand = Math.random();
      if (rand < 0.2D) {
         return ModSounds.DRAUGR_AMBIENT_1;
      } else if (rand < 0.4D) {
         return ModSounds.DRAUGR_AMBIENT_2;
      } else if (rand < 0.6D) {
         return ModSounds.DRAUGR_AMBIENT_3;
      } else {
         return rand < 0.8D ? ModSounds.DRAUGR_AMBIENT_4 : ModSounds.DRAUGR_AMBIENT_5;
      }
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.8F, 1.0F);
      }

   }

   public int getAmbientSoundInterval() {
      return 160 + this.getRandom().nextInt(60);
   }

   public final boolean hurt(DamageSource source, float amount) {
      Entity direct = source.getDirectEntity();
      Entity attacker = source.getEntity();
      PreDamageResult pre = this.preDamage(source, amount, direct, attacker);
      return pre.cancel ? false : super.hurt(source, pre.finalAmount);
   }

   protected PreDamageResult preDamage(DamageSource source, float amount, @Nullable Entity direct, @Nullable Entity attacker) {
      boolean isProjectile = direct instanceof Projectile;
      boolean isMelee = !isProjectile && attacker instanceof LivingEntity;
      if (this.isBlocking() && isMelee) {
         if (!this.level().isClientSide) {
            ServerLevel sw = (ServerLevel)this.level();
            sw.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.5D), this.getZ(), 8, 0.5D, 0.8D, 0.5D, 0.2D);
         }

         this.playSound(ModSounds.WEAPON_SWORD_BLOCK, 0.75F + this.getRandom().nextFloat() * 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
         return PreDamageResult.cancel();
      } else {
         DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, DamageElementUtil.ElementConfig.defaultPriority(1.5F, 0.75F, 1.0F));
         float finalAmount = DamageElementUtil.apply(amount, r);
         if (!this.level().isClientSide && r != null && r.frostLike) {
            int add = 40;
            this.setTicksFrozen(Math.min(this.getTicksFrozen() + add, 200));
         }

         return new PreDamageResult(false, finalAmount, r);
      }
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

      if (this.isPartOfRaid() && this.tickCount >= 1000 && !this.isCurrentlyGlowing()) {
         this.setGlowingTag(true);
      }

      if (!(this instanceof SkeletonWarriorHeadEntity)) {
         if (!this.getHasSpawned() && this.raidSpawnIntro) {
            this.spawnHoveringParticles();
         }

         if (!this.getHasSpawned() && this.raidSpawnIntro) {
            this.spawnHoveringParticles();
            if (this.tickCount == 1) {
               ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
               this.playSound(ModSounds.MUMMY_SPAWN, 0.75F + this.getRandom().nextFloat() * 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
            } else if (this.tickCount == 40) {
               this.setHasSpawned(true);
               this.raidSpawnIntro = false;
               ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(this.speed);
            }
         }
      }

   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Variant", this.getTypeVariant());
      nbt.putBoolean("PartOfRaid", this.isPartOfRaid());
      nbt.putBoolean("raidSpawnIntro", this.raidSpawnIntro);
      nbt.putInt("PotionType", this.getPotionType());
      nbt.putBoolean("HasPotion", this.hasPotion());
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
      this.entityData.set(IS_PART_OF_RAID, nbt.getBoolean("PartOfRaid"));
      this.raidSpawnIntro = nbt.getBoolean("raidSpawnIntro");
      this.entityData.set(HAS_SPAWNED, true);
      if (nbt.contains("PotionType")) {
         this.setPotionType(nbt.getInt("PotionType"));
      }

      if (nbt.contains("HasPotion")) {
         this.setHasPotion(nbt.getBoolean("HasPotion"));
      }

   }

   public void die(DamageSource damageSource) {
      super.die(damageSource);
   }

   public static boolean canMobSpawnWithRate(EntityType<? extends Monster> type, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random, Boolean draugrCanSpawnInDark) {
      if (spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.EVENT) {
         if (!world.getBiome(pos).is(Biomes.MUSHROOM_FIELDS) && !world.getBiome(pos).is(BiomeTags.HAS_ANCIENT_CITY)) {
            if (draugrCanSpawnInDark) {
               BlockPos blockPos = pos.below();
               if (!world.getBlockState(blockPos).isValidSpawn(world, blockPos, type)) {
                  return false;
               } else {
                  int randomValue = random.nextInt(10);
                  return randomValue < ModSpawnRateConfig.draugrSpawnRate;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   void spawnHoveringParticles() {
      double posX = this.getX();
      double posY = this.getY() - 0.1D;
      double posZ = this.getZ();
      BlockPos blockPos = new BlockPos((int)posX, (int)(this.getY() - 0.5D), (int)posZ);
      BlockState blockState = this.level().getBlockState(blockPos);
      if (!blockState.isAir()) {
         for(int i = 0; i < 3; ++i) {
            double offsetX = (this.random.nextDouble() - 0.5D) * 0.1D;
            double offsetZ = (this.random.nextDouble() - 0.5D) * 0.1D;
            double velocityY = 0.1D;
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), posX + offsetX, posY, posZ + offsetZ, 0.0D, velocityY, 0.0D);
         }
      }

   }

   public void giveRandomRangedPotion() {
      int roll = this.random.nextInt(2);
      int type = roll == 0 ? 4 : 5;
      this.setPotionType(type);
      this.setHasPotion(true);
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.DRAUGR_WALK_1, 0.4F + this.getRandom().nextFloat() * 0.2F, 0.9F + this.getRandom().nextFloat() * 0.4F);
   }
}
