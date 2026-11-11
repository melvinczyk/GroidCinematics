package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.BlockScanEntity;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrOverlordBlockGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrOverlordMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrOverlordSpecialAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.DraugrOverlordSpinGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrOverlordVariant;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import com.groid.cinematics.added.mebahel.draugr.util.PreDamageResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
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

public class DraugrOverlordEntity extends DraugrEntity implements GeoEntity {
   private final ServerBossEvent bossBar;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   private int attackTick = 0;
   private boolean wantsSpin = false;
   private float damageWindowAmount = 0.0F;
   private int damageWindowTicks = 0;
   private int blockReactionCooldownTicks = 0;
   private static final int DAMAGE_WINDOW_MAX_TICKS = 40;
   private static final float DAMAGE_WINDOW_THRESHOLD_FRACTION = 0.15F;
   public static final EntityDataAccessor<Integer> SPECIAL_COOLDOWN = SynchedEntityData.defineId(DraugrOverlordEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SPECIAL = SynchedEntityData.defineId(DraugrOverlordEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SPINNING = SynchedEntityData.defineId(DraugrOverlordEntity.class, EntityDataSerializers.BOOLEAN);
   private int movementLockTicks = 0;
   private Double savedMoveSpeedBase = null;

   public DraugrOverlordEntity(EntityType<? extends Monster> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      this.bossBar = new ServerBossEvent(Component.translatable("entity.mebahelcreaturesdraugr.draugr_overlord"), BossBarColor.RED, BossBarOverlay.NOTCHED_10);
      this.bossBar.setProgress(1.0F);
      this.setPersistenceRequired();
   }

   public boolean wantsSpin() {
      return this.wantsSpin;
   }

   public void requestSpin() {
      this.wantsSpin = true;
   }

   public void clearSpinRequest() {
      this.wantsSpin = false;
   }

   public int incrementAttackTick() {
      return ++this.attackTick;
   }

   public void resetAttackTick() {
      this.attackTick = 0;
   }

   public boolean getSpecial() {
      return this.entityData.get(SPECIAL);
   }

   public void setSpecial(boolean bool) {
      this.entityData.set(SPECIAL, bool);
      if (bool) {
         this.lockMovement(40);
      }

   }

   public int getSpecialCooldown() {
      return this.entityData.get(SPECIAL_COOLDOWN);
   }

   public void setSpecialCooldown(int value) {
      this.entityData.set(SPECIAL_COOLDOWN, value);
   }

   public boolean isSpinning() {
      return this.entityData.get(SPINNING);
   }

   public void setSpinning(boolean spinning) {
      this.entityData.set(SPINNING, spinning);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SPECIAL, false);
      this.entityData.define(SPECIAL_COOLDOWN, 70);
      this.entityData.define(SPINNING, false);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DraugrOverlordSpinGoal(this));
      this.goalSelector.addGoal(3, new DraugrOverlordBlockGoal(this));
      this.goalSelector.addGoal(4, new DraugrOverlordSpecialAttackGoal(this));
      this.goalSelector.addGoal(5, new DraugrOverlordMeleeAttackGoal(this, (double)0.95F));
      this.goalSelector.addGoal(9, new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DraugrEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.draugrOverlordEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.draugrOverlordEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.draugrOverlordEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.9F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState predicate(AnimationState state) {
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (state.isMoving() && !this.getSpecial() && !this.isSwinging() && !this.isSpinning()) {
         this.spawnSwordDraggingParticles();
         state.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!state.isMoving() && !this.isSwinging() && !this.getSpecial() && !this.isSpinning()) {
         state.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 0, this::predicate)).triggerableAnim("block_attack", RawAnimation.begin().then("block_attack", LoopType.PLAY_ONCE)).triggerableAnim("sl_attack_quake", RawAnimation.begin().then("sl_attack_quake", LoopType.PLAY_ONCE)).triggerableAnim("sl_block_spin2", RawAnimation.begin().then("sl_block_spin2", LoopType.PLAY_ONCE)).triggerableAnim("sl_attack_rush", RawAnimation.begin().then("sl_attack_rush", LoopType.PLAY_ONCE)).triggerableAnim("sl_attack_double1", RawAnimation.begin().then("sl_attack_double1", LoopType.PLAY_ONCE)).triggerableAnim("sl_attack_double2", RawAnimation.begin().then("sl_attack_double2", LoopType.PLAY_ONCE)).triggerableAnim("sl_attack_triple", RawAnimation.begin().then("sl_attack_triple", LoopType.PLAY_ONCE))});
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, (state) -> {
         if (!this.getHasSpawned()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
         } else {
            return PlayState.STOP;
         }
      })});
   }

   public DraugrOverlordVariant getOverlordVariant() {
      return DraugrOverlordVariant.byId(this.getTypeVariant() & 255);
   }

   private void setVariant() {
      this.entityData.set(DATA_ID_TYPE_VARIANT, DraugrOverlordVariant.GREATSWORD.getId() & 255);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      SpawnGroupData data = super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
      this.setVariant();
      return data;
   }

   public void tick() {
      super.tick();
      this.tickMovementLock();
      this.updateBossBar();
      this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
      if (this.damageWindowTicks > 0) {
         --this.damageWindowTicks;
         if (this.damageWindowTicks == 0) {
            this.damageWindowAmount = 0.0F;
         }
      }

      if (this.blockReactionCooldownTicks > 0) {
         --this.blockReactionCooldownTicks;
      }

      if (this.isDeadOrDying() || this.isRemoved()) {
         this.bossBar.removeAllPlayers();
      }

   }

   private void updateBossBar() {
      AABB detectionBox = (new AABB(this.blockPosition())).inflate(18.0D);

      for(Player player : this.level().players()) {
         if (player instanceof ServerPlayer serverPlayer) {
            if (detectionBox.contains(player.position())) {
               if (!this.bossBar.getPlayers().contains(serverPlayer)) {
                  this.bossBar.addPlayer(serverPlayer);
               }
            } else if (this.bossBar.getPlayers().contains(serverPlayer)) {
               this.bossBar.removePlayer(serverPlayer);
            }
         }
      }

   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossBar.removePlayer(player);
   }

   public void spawnSwordDraggingParticles() {
      if (!this.isBlocking()) {
         double yawRad = Math.toRadians((double)(-this.yBodyRot));
         double cosYaw = Math.cos(yawRad);
         double sinYaw = Math.sin(yawRad);
         double offsetBackX = -sinYaw;
         double offsetBackZ = -cosYaw;
         double offsetRightX = -cosYaw;
         double particleX = this.getX() + offsetBackX + offsetRightX;
         double particleZ = this.getZ() + offsetBackZ + sinYaw;
         double particleY = this.getY();
         BlockPos blockPos = new BlockPos((int)particleX, (int)(particleY - 1.0D), (int)particleZ);
         BlockState blockState = this.level().getBlockState(blockPos);
         if (blockState.isAir()) {
            return;
         }

         double randomOffsetX = (this.random.nextDouble() - 0.5D) * 0.1D;
         double randomOffsetZ = (this.random.nextDouble() - 0.5D) * 0.1D;
         this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), particleX + randomOffsetX, particleY, particleZ + randomOffsetZ, 0.0D, 0.05D, 0.0D);
      }

   }

   public static void AreaCrackedGround(LivingEntity mob, Level world, BlockPos centerPos, int radius) {
      BlockPos startPos = centerPos.below();

      for(int x = -radius; x <= radius; ++x) {
         for(int z = -radius; z <= radius; ++z) {
            BlockPos targetPos = startPos.offset(x, -1, z);
            if (startPos.distSqr(targetPos) <= (double)(radius * radius)) {
               BlockState blockState = world.getBlockState(targetPos);
               BlockPos spawnPos = targetPos.above();
               spawnBlockScanEntity(world, spawnPos, blockState, mob.getRandom());
            }
         }
      }

   }

   public static void spawnBlockScanEntity(Level world, BlockPos pos, BlockState blockState, RandomSource random) {
      BlockScanEntity blockScanEntity = new BlockScanEntity(ModEntities.BLOCK_SCAN_ENTITY, world);
      float randomYOffset = random.nextFloat() * 0.2F + 0.2F;
      blockScanEntity.setPos((double)pos.getX(), (double)pos.getY() - 0.5D + (double)randomYOffset, (double)pos.getZ());
      blockScanEntity.setBlockState(blockState);
      float randomPitch = random.nextFloat() * 40.0F - 20.0F;
      float randomYaw = random.nextFloat() * 40.0F - 20.0F;
      blockScanEntity.setXRot(randomPitch);
      blockScanEntity.setYRot(randomYaw);
      world.addFreshEntity(blockScanEntity);
   }

   protected PreDamageResult preDamage(DamageSource source, float amount, @Nullable Entity direct, @Nullable Entity attacker) {
      boolean isProjectile = direct instanceof Projectile;
      boolean isMelee = !isProjectile && attacker instanceof LivingEntity;
      if (this.isBlocking() && isMelee) {
         if (!this.level().isClientSide) {
            ServerLevel serverWorld = (ServerLevel)this.level();
            serverWorld.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.5D), this.getZ(), 8, 0.5D, 0.8D, 0.5D, 0.2D);
         }

         this.playSound(ModSounds.WEAPON_SWORD_BLOCK, 0.75F + this.getRandom().nextFloat() * 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
         return PreDamageResult.cancel();
      } else {
         DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, DamageElementUtil.ElementConfig.defaultPriority(1.25F, 0.5F, 1.0F));
         float finalAmount = DamageElementUtil.apply(amount, r);
         if (!this.level().isClientSide && finalAmount > 0.0F && this.isAlive()) {
            try {
               this.handleBurstDamage(finalAmount);
            } catch (Throwable var10) {
            }
         }

         return new PreDamageResult(false, finalAmount, r);
      }
   }

   private void handleBurstDamage(float amount) {
      if (!this.isBlocking() && !this.wantsToBlock() && !this.isSpinning() && !this.getSpecial()) {
         if (this.blockReactionCooldownTicks <= 0) {
            if (this.damageWindowTicks <= 0) {
               this.damageWindowTicks = 40;
               this.damageWindowAmount = 0.0F;
            }

            this.damageWindowAmount += amount;
            float threshold = this.getMaxHealth() * 0.15F;
            if (this.damageWindowAmount >= threshold) {
               this.requestBlock();
               this.damageWindowAmount = 0.0F;
               this.damageWindowTicks = 0;
               this.blockReactionCooldownTicks = 80;
            }

         }
      }
   }

   public void lockMovement(int ticks) {
      if (ticks > 0) {
         if (this.savedMoveSpeedBase == null) {
            AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (inst != null) {
               this.savedMoveSpeedBase = inst.getBaseValue();
            }
         }

         AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (inst != null) {
            inst.setBaseValue(0.0D);
         }

         this.getNavigation().stop();
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.movementLockTicks = Math.max(this.movementLockTicks, ticks);
      }
   }

   private void tickMovementLock() {
      if (this.movementLockTicks > 0) {
         --this.movementLockTicks;
         this.getNavigation().stop();
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.hasImpulse = true;
      } else {
         if (this.savedMoveSpeedBase != null) {
            AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (inst != null) {
               inst.setBaseValue(this.savedMoveSpeedBase);
            }

            this.savedMoveSpeedBase = null;
         }

      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("special", this.getSpecial());
      nbt.putInt("specialCooldown", this.getSpecialCooldown());
      nbt.putBoolean("spinning", this.isSpinning());
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("special")) {
         this.setSpecial(nbt.getBoolean("special"));
      }

      if (nbt.contains("specialCooldown")) {
         this.setSpecialCooldown(nbt.getInt("specialCooldown"));
      }

      if (nbt.contains("spinning")) {
         this.setSpinning(nbt.getBoolean("spinning"));
      }

      this.setHasSpawned(true);
      this.setRaidSpawnIntro(false);
   }
}
