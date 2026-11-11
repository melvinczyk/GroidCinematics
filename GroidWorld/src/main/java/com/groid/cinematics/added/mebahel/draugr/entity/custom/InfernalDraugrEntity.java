package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import java.util.Optional;
import java.util.UUID;
import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrBlockGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrDrinkPotionGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.InfernalDraugrDodgeFireboltGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.InfernalDraugrMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.InfernalDraugrSummonAtronachGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.InfernalDraugrVariant;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import com.groid.cinematics.added.mebahel.draugr.util.PreDamageResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.damagesource.DamageTypes;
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
import software.bernie.geckolib.util.ClientUtils;

public class InfernalDraugrEntity extends DraugrEntity implements GeoEntity {
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<Integer> COOLDOWN = SynchedEntityData.defineId(InfernalDraugrEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(InfernalDraugrEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(InfernalDraugrEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Optional<UUID>> SUMMONED_ATRONACH_UUID = SynchedEntityData.defineId(InfernalDraugrEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Boolean> DODGING = SynchedEntityData.defineId(InfernalDraugrEntity.class, EntityDataSerializers.BOOLEAN);

   public InfernalDraugrEntity(EntityType<? extends Monster> entityType, Level world) {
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

   public void setSummonedAtronachUuid(@Nullable UUID id) {
      this.entityData.set(SUMMONED_ATRONACH_UUID, Optional.ofNullable(id));
   }

   public @Nullable UUID getSummonedAtronachUuid() {
      return (UUID)((Optional)this.entityData.get(SUMMONED_ATRONACH_UUID)).orElse((Object)null);
   }

   public boolean isDodging() {
      return this.entityData.get(DODGING);
   }

   public void setDodging(boolean v) {
      this.entityData.set(DODGING, v);
   }

   public boolean canTriggerDodge() {
      return this.isAlive() && this.getHasSpawned() && !this.isDodging() && !this.isShooting();
   }

   public int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   private void setVariant(InfernalDraugrVariant variant) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
   }

   public InfernalDraugrVariant getWightVariant() {
      return InfernalDraugrVariant.byId(this.getTypeVariant() & 255);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(COOLDOWN, 80);
      this.entityData.define(SHOOTING, false);
      this.entityData.define(SUMMONED_ATRONACH_UUID, Optional.empty());
      this.entityData.define(DODGING, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DraugrDrinkPotionGoal(this));
      this.goalSelector.addGoal(3, new DraugrBlockGoal(this));
      this.goalSelector.addGoal(4, new InfernalDraugrDodgeFireboltGoal(this, ModEntityDamageConfig.infernalDraugrEntityFireBoltDamage));
      this.goalSelector.addGoal(5, new InfernalDraugrSummonAtronachGoal(this));
      this.goalSelector.addGoal(6, new InfernalDraugrMeleeAttackGoal(this, 1.0D, 25, 12));
      this.goalSelector.addGoal(9, new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DraugrEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.infernalDraugrEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.infernalDraugrEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.infernalDraugrEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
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
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 0, (state) -> PlayState.CONTINUE)).triggerableAnim("attack", RawAnimation.begin().then("attack", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo1", RawAnimation.begin().then("attack_combo1", LoopType.PLAY_ONCE)).triggerableAnim("attack_combo2", RawAnimation.begin().then("attack_combo2", LoopType.PLAY_ONCE)).triggerableAnim("frostbite", RawAnimation.begin().then("frostbite", LoopType.PLAY_ONCE)).triggerableAnim("block_attack", RawAnimation.begin().then("block_attack", LoopType.PLAY_ONCE)).triggerableAnim("summoning", RawAnimation.begin().then("summoning", LoopType.PLAY_ONCE)).triggerableAnim("jumpback_shoot", RawAnimation.begin().then("jumpback_shoot", LoopType.PLAY_ONCE)).triggerableAnim("drink_potion", RawAnimation.begin().then("drink_potion", LoopType.PLAY_ONCE))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "spawning", 0, this::spawnPredicate)).setSoundKeyframeHandler((state) -> {
         Player player = ClientUtils.getClientPlayer();
         if (player != null) {
            this.level().playSound(player, this.getX(), this.getY(), this.getZ(), ModSounds.MUMMY_SPAWN, this.getSoundSource(), 0.65F, 1.0F);
         }

      })});
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      int roll = this.random.nextInt(2);
      InfernalDraugrVariant variant = roll == 0 ? InfernalDraugrVariant.VARIANT_1 : InfernalDraugrVariant.VARIANT_2;
      this.setVariant(variant);
      if (this.random.nextFloat() < ModCombatBalancingConfig.draugrSpawnWithPotionProbability / 100.0F) {
         this.giveRandomMeleePotion();
      }

      float randomScale = 1.0F + this.random.nextFloat() * 0.15F;
      this.setDraugrScale(randomScale);
      return entityData;
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

   }

   protected PreDamageResult preDamage(DamageSource source, float amount, @Nullable Entity direct, @Nullable Entity attacker) {
      if (this.level().isClientSide) {
         return PreDamageResult.cancel();
      } else if (this.isDodging()) {
         return PreDamageResult.cancel();
      } else {
         boolean isMelee;
         boolean var10000;
         label53: {
            boolean isProjectile = direct instanceof Projectile;
            isMelee = !isProjectile && attacker instanceof LivingEntity;
            if (attacker instanceof Player) {
               Player p = (Player)attacker;
               if (p.getAbilities().instabuild) {
                  var10000 = true;
                  break label53;
               }
            }

            var10000 = false;
         }

         boolean attackerIsCreativePlayer = var10000;
         if (source.is(DamageTypes.HOT_FLOOR)) {
            return PreDamageResult.cancel();
         } else if (this.isBlocking() && isMelee) {
            ServerLevel sw = (ServerLevel)this.level();
            sw.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.5D), this.getZ(), 8, 0.5D, 0.8D, 0.5D, 0.2D);
            this.playSound(ModSounds.WEAPON_SWORD_BLOCK, 0.75F + this.getRandom().nextFloat() * 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
            return PreDamageResult.cancel();
         } else if (!attackerIsCreativePlayer && isMelee && this.canTriggerDodge() && ModCombatBalancingConfig.infernalDraugrMeleeDodgeProbability > 0 && this.getRandom().nextInt(100) < ModCombatBalancingConfig.infernalDraugrMeleeDodgeProbability) {
            this.setDodging(true);
            if (attacker instanceof LivingEntity) {
               LivingEntity le = (LivingEntity)attacker;
               if (this.getTarget() == null || !this.getTarget().isAlive()) {
                  this.setTarget(le);
               }
            }

            return PreDamageResult.cancel();
         } else {
            DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, DamageElementUtil.ElementConfig.defaultPriority(0.5F, 1.25F, 2.0F));
            float finalAmount = DamageElementUtil.apply(amount, r);
            return new PreDamageResult(false, finalAmount, r);
         }
      }
   }

   public static boolean canMobSpawnWithRate(EntityType<? extends Monster> type, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.EVENT) {
         if (!world.getBiome(pos).is(Biomes.MUSHROOM_FIELDS) && !world.getBiome(pos).is(BiomeTags.HAS_ANCIENT_CITY)) {
            int randomValue = random.nextInt(10);
            return world.getDifficulty() != Difficulty.PEACEFUL && isDarkEnoughToSpawn(world, pos, random) && checkMobSpawnRules(type, world, spawnReason, pos, random) && randomValue < ModSpawnRateConfig.infernalDraugrSpawnRate;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("InfernalCooldown", this.getCooldown());
      UUID id = this.getSummonedAtronachUuid();
      if (id != null) {
         nbt.putUUID("SummonedAtronach", id);
      }

   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("InfernalCooldown")) {
         this.setCooldown(nbt.getInt("InfernalCooldown"));
      }

      if (nbt.hasUUID("SummonedAtronach")) {
         this.setSummonedAtronachUuid(nbt.getUUID("SummonedAtronach"));
      } else {
         this.setSummonedAtronachUuid((UUID)null);
      }

   }
}
