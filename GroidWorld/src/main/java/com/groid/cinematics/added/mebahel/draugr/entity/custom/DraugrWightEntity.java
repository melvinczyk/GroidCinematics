package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrBlockGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrDrinkPotionGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrSpellGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrWightMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrWightVariant;
import com.groid.cinematics.added.mebahel.draugr.particle.ModParticles;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;

public class DraugrWightEntity extends DraugrEntity implements GeoEntity {
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<Integer> COOLDOWN = SynchedEntityData.defineId(DraugrWightEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DraugrWightEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DraugrWightEntity.class, EntityDataSerializers.INT);

   public DraugrWightEntity(EntityType<? extends Monster> entityType, Level world) {
      super(entityType, world);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public boolean isShooting() {
      return this.entityData.get(SHOOTING);
   }

   public void setShooting(boolean shooting) {
      this.entityData.set(SHOOTING, shooting);
   }

   public void setCooldown(int cooldown) {
      this.entityData.set(COOLDOWN, cooldown);
   }

   public int getCooldown() {
      return this.entityData.get(COOLDOWN);
   }

   public int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   private void setVariant(DraugrWightVariant variant) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
   }

   public DraugrWightVariant getWightVariant() {
      return DraugrWightVariant.byId(this.getTypeVariant() & 255);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(COOLDOWN, 80);
      this.entityData.define(SHOOTING, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DraugrDrinkPotionGoal(this));
      this.goalSelector.addGoal(3, new DraugrBlockGoal(this));
      this.goalSelector.addGoal(4, new DraugrSpellGoal(this, ModEntityDamageConfig.draugrWightEntityFrostbiteDamage));
      this.goalSelector.addGoal(5, new DraugrWightMeleeAttackGoal(this, 1.0D, 25, 15));
      this.goalSelector.addGoal(9, new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DraugrEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.draugrWightEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.draugrWightEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.draugrWightEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> animationState) {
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

   private <E extends GeoAnimatable> PlayState spawnPredicate(AnimationState<E> state) {
      if (!this.getHasSpawned()) {
         state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
         if (state.getController().getAnimationState() != State.STOPPED) {
            this.spawnHoveringParticles();
         } else {
            this.setHasSpawned(true);
         }
      }

      return PlayState.CONTINUE;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 0, (state) -> PlayState.CONTINUE)).triggerableAnim("attack", RawAnimation.begin().then("attack", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo1", RawAnimation.begin().then("attack_combo1", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo2", RawAnimation.begin().then("attack_combo2", LoopType.PLAY_ONCE)).triggerableAnim("frostbite", RawAnimation.begin().then("frostbite", LoopType.PLAY_ONCE)).triggerableAnim("block_attack", RawAnimation.begin().then("block_attack", LoopType.PLAY_ONCE)).triggerableAnim("drink_potion", RawAnimation.begin().then("drink_potion", LoopType.PLAY_ONCE))});
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, (state) -> {
         if (!this.getHasSpawned()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
         } else {
            return PlayState.STOP;
         }
      })});
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      Holder<Biome> biome = world.getBiome(this.blockPosition());
      boolean useAxeVariant = this.random.nextBoolean();
      DraugrWightVariant variant;
      if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_DESERT) && !biome.is(net.minecraft.tags.BiomeTags.IS_BADLANDS)) {
         if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_COLD) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraft.tags.BiomeTags.IS_TAIGA)) {
            variant = useAxeVariant ? DraugrWightVariant.TEMPERATE_AXE : DraugrWightVariant.TEMPERATE;
         } else {
            variant = useAxeVariant ? DraugrWightVariant.COLD_AXE : DraugrWightVariant.COLD;
         }
      } else {
         variant = useAxeVariant ? DraugrWightVariant.HOT_AXE : DraugrWightVariant.HOT;
      }

      this.setVariant(variant);
      if (this.random.nextFloat() < ModCombatBalancingConfig.draugrSpawnWithPotionProbability / 100.0F) {
         this.giveRandomMeleePotion();
      }

      float randomScale = 1.0F + this.random.nextFloat() * 0.15F;
      this.setDraugrScale(randomScale);
      this.setHasSpawned(!this.raidSpawnIntro);
      return entityData;
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

      if (this.tickCount % 7 == 0 && !this.isShooting() && !this.isSwinging()) {
         this.generateLeftHandParticles();
      }

   }

   private void generateLeftHandParticles() {
      Vec3 leftHandOffset = new Vec3(-0.42D, 0.85D, -0.075D);
      Vec3 lookDirection = this.getViewVector(1.0F);
      Vec3 leftHandPosition = this.position().add(lookDirection.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize().scale(leftHandOffset.x)).add(0.0D, leftHandOffset.y, 0.0D);
      if (this.level().isClientSide) {
         this.level().addParticle(ModParticles.SNOWFLAKE_HAND_PARTICLE, leftHandPosition.x, leftHandPosition.y, leftHandPosition.z, 0.0D, -0.05D, 0.0D);
      }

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
                  return randomValue < ModSpawnRateConfig.draugrWightSpawnRate;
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
}
