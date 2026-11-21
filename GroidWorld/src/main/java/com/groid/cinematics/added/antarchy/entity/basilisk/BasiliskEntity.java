package com.groid.cinematics.added.antarchy.entity.basilisk;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.compat.AutoPlayingSoundKeyframeHandlerCompat;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.entity.ConfiguredMobSpawnUtil;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BasiliskEntity extends Monster implements GeoEntity, com.groid.cinematics.added.antarchy.brain.BrainBoss, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder, com.groid.cinematics.added.beast.HuntActor {
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(BasiliskEntity.class, EntityDataSerializers.INT);
   private static final ResourceKey<Biome> FUNGAL_RESERVE = ResourceKey.create(Registries.BIOME, AntarchyPort.id("fungal_reserve"));
   private static final int DEATH_TICKS = 25;
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_WALK = 1;
   private static final int ANIM_ATTACK = 2;
   private static final int ANIM_DEATH = 3;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlay("death");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int attackAnimTicks = 0;
   private boolean attackDamagePending = false;
   private int attackCooldown = 0;
   private float committedAttackYaw = Float.NaN;
   private int hissCooldown = 80;     // GROID: the first gaze comes early in a fight (was a full cooldown)
   private int hissChargeTimer = 0;
   private @Nullable UUID pendingTargetId;
   private int preyPetrifyCooldown = AntarchySettings.basiliskPreyPetrifyCooldownTicks();
   final BasiliskBrain brain = new BasiliskBrain(this);     // GROID: docs/beasts/ANTARCHY.md
   private static final RawAnimation STRIKE_ANIM = RawAnimation.begin().thenPlay("strike");
   private static final RawAnimation COIL_ANIM = RawAnimation.begin().thenPlay("coil");
   private static final RawAnimation SHED_ANIM = RawAnimation.begin().thenPlay("shed");

   public BasiliskEntity(EntityType<? extends BasiliskEntity> entityType, Level level) {
      super(entityType, level);
      this.xpReward = AntarchySettings.basiliskXpReward();
      this.moveControl = new BasiliskEntity.BasiliskMoveControl(this);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.basiliskHealth()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.basiliskMovementSpeed()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.basiliskAttackDamage()).add(Attributes.ARMOR, AntarchySettings.basiliskArmor()).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.basiliskKnockbackResistance()).add(Attributes.FOLLOW_RANGE, AntarchySettings.basiliskFollowRange()).add(Attributes.ARMOR_TOUGHNESS, AntarchySettings.basiliskArmorToughness());
   }

   public boolean hurt(DamageSource source, float amount) {
      if (BossCombatUtil.isMagicWarded(this) && BossCombatUtil.isMagicBurstSource(source)) {
         amount *= 1.0F - (float)AntarchySettings.bossMagicWardReductionFraction();
      }

      if (!this.level().isClientSide && this.brain.exposed()) amount *= 1.5F;     // GROID: hung out after a strike, or let go of a coil
      float pre = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (!this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
      return hurt;
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.basiliskHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<BasiliskEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         return level.getDifficulty() != Difficulty.PEACEFUL && (pos.getY() >= 100 && pos.getY() <= 140 || level.getBiome(pos).is(FUNGAL_RESERVE)) && level.getMaxLocalRawBrightness(pos) <= AntarchySettings.basiliskSpawnMaxLightLevel() && Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random) && level.getEntitiesOfClass(BasiliskEntity.class, (new AABB(pos)).inflate(36.0D), Entity::isAlive).isEmpty();
      } else {
         return true;
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new BasiliskEntity.BasiliskMeleeAttackGoal());
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new BasiliskEntity.PersistentNearestAttackableTargetGoal<>(Player.class, 5, (entity) -> {
         if (entity instanceof Player player) {
            if (this.canTargetPlayer(player)) {
               return true;
            }
         }

         return false;
      }));
      this.targetSelector.addGoal(3, new BasiliskEntity.PersistentNearestAttackableTargetGoal<>(LivingEntity.class, 20, (entity) -> entity != this && entity.getType().is(AntarchyTags.Entities.BASILISK_PREY)));
   }

   public boolean doHurtTarget(Entity target) {
      Level var4 = this.level();
      boolean hurt;
      if (var4 instanceof ServerLevel serverLevel) {
         hurt = target.hurt(AntarchyDamageSources.basiliskBite(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
      } else {
         hurt = super.doHurtTarget(target);
      }

      if (hurt) {
         this.level().broadcastEntityEvent(this, (byte)4);
      }

      return hurt;
   }

   private void performAoeAttack() {
      if (!this.level().isClientSide) {
         this.committedAttackYaw = this.resolveCommittedAttackYaw();
         this.attackAnimTicks = AntarchySettings.basiliskAttackAnimTicks();
         this.attackDamagePending = true;
         this.stopActiveMovement();
         this.lockBodyYaw(this.committedAttackYaw);
         this.setAnimationState(2);
         this.level().broadcastEntityEvent(this, (byte)4);
      }
   }

   private void tickAoeDamage() {
      if (this.attackDamagePending) {
         if (this.attackAnimTicks <= AntarchySettings.basiliskAttackDamageTick()) {
            Level attackYaw$t = this.level();
            if (attackYaw$t instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)attackYaw$t;
               this.attackDamagePending = false;
               float attackYaw = Float.isNaN(this.committedAttackYaw) ? this.yBodyRot : this.committedAttackYaw;
               Vec3 forward = Vec3.directionFromRotation(0.0F, attackYaw);
               Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
               Vec3 attackOrigin = this.position();
               double attackReach = AntarchySettings.basiliskAttackReach() + 4.0D;
               double verticalMin = attackOrigin.y - 0.9D;
               double verticalMax = attackOrigin.y + 2.6D;

               for(LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(attackOrigin, attackOrigin)).inflate(attackReach + 1.5D, 3.0D, attackReach + 1.5D), (e) -> e != this && e.isAlive())) {
                  if (this.canAttack(entity) && !this.isAlliedTo(entity) && this.hasLineOfSight(entity)) {
                     AABB entityBox = entity.getBoundingBox();
                     if (!(entityBox.maxY < verticalMin) && !(entityBox.minY > verticalMax)) {
                        Vec3 toEntity = entityBox.getCenter().subtract(attackOrigin);
                        double fwdDist = toEntity.dot(forward);
                        double sideDist = toEntity.dot(right);
                        double sideAllowance = 1.35D + (double)entity.getBbWidth() * 0.5D + Math.max(0.0D, fwdDist * 0.2D);
                        if (!(fwdDist < 1.0D) && !(fwdDist > attackReach) && !(Math.abs(sideDist) > sideAllowance)) {
                           entity.hurt(AntarchyDamageSources.basiliskBite(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                        }
                     }
                  }
               }

            }
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.attackAnimTicks > 0) {
         --this.attackAnimTicks;
      }

      if (this.level() instanceof ServerLevel && this.attackAnimTicks > 0 && !Float.isNaN(this.committedAttackYaw)) {
         this.lockBodyYaw(this.committedAttackYaw);
      }

      if (this.attackAnimTicks <= 0) {
         this.committedAttackYaw = Float.NaN;
      }

      if (this.isDeadOrDying()) {
         this.updateAnimationState();
      } else if (!this.level().isClientSide) {
         if (this.attackCooldown > 0) {
            --this.attackCooldown;
         }

         this.brain.tick(this.getTarget());
         if (this.brain.busy()) this.brain.tickMove(this.getTarget());
         this.tickPlayerPetrification();
         this.tickPreyPetrification();
         this.tickAoeDamage();
         this.updateAnimationState();
      }
   }

   private void tickPlayerPetrification() {
      if (!this.isCommittedAttackActive()) {
         if (this.hissChargeTimer > 0) {
            Player target = this.getPendingPlayerTarget();
            if (!this.canMaintainGazeOn(target)) {
               this.pendingTargetId = null;
               this.hissChargeTimer = 0;
               this.brain.gazeStopped();
            } else {
               Vec3 toPlayer = target.position().subtract(this.position());
               this.lockBodyYaw(Mth.approachDegrees(this.getYRot(), (float)(Mth.atan2(toPlayer.z, toPlayer.x) * (180D / Math.PI)) - 90.0F, 18.0F));     // GROID: it turns to stare
               this.brain.gazeCharging(target, this.hissChargeTimer);
               this.stopActiveMovement();
               this.getLookControl().setLookAt(target, 30.0F, 30.0F);
               --this.hissChargeTimer;
               if (this.hissChargeTimer == 0) {
                  this.pendingTargetId = null;
                  target.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.PARALYZED_EFFECT.get(), AntarchySettings.basiliskPlayerParalyzeTicks(), 0, false, true, true));
                  this.brain.gazeLanded(target);
               }

            }
         } else if (this.hissCooldown > 0) {
            --this.hissCooldown;
         } else if (!AntarchySettings.basiliskPetrifyingGazeEnabled()) {
            this.hissCooldown = AntarchySettings.basiliskHissCooldownTicks();
         } else {
            Player target = this.findGazingPlayer();
            if (target == null) {
               this.hissCooldown = AntarchySettings.basiliskHissCooldownTicks();
            } else {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)AntarchySoundEvents.BASILISK_HISS.get(), this.getSoundSource(), 1.4F, 0.92F);
               this.pendingTargetId = target.getUUID();
               this.hissChargeTimer = AntarchySettings.basiliskHissChargeTicks();
               this.hissCooldown = AntarchySettings.basiliskHissCooldownTicks();
               this.stopActiveMovement();
               this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
         }
      }
   }

   private void tickPreyPetrification() {
      if (this.preyPetrifyCooldown > 0) {
         --this.preyPetrifyCooldown;
      } else if (this.getTarget() == null && this.hissChargeTimer <= 0 && !this.isCommittedAttackActive()) {
         this.preyPetrifyCooldown = AntarchySettings.basiliskPreyPetrifyCooldownTicks();
         LivingEntity prey = this.findNearestPrey();
         if (prey != null) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)AntarchySoundEvents.BASILISK_HISS.get(), this.getSoundSource(), 1.35F, 0.95F);
            this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
            prey.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.PARALYZED_EFFECT.get(), AntarchySettings.basiliskPreyPetrifyTicks(), 0, false, true, true));
         }
      }
   }

   private @Nullable Player getPendingPlayerTarget() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel serverLevel) {
         if (this.pendingTargetId != null) {
            return serverLevel.getPlayerByUUID(this.pendingTargetId);
         }
      }

      return null;
   }

   private @Nullable Player findGazingPlayer() {
      LivingEntity currentTarget = this.getTarget();
      if (currentTarget instanceof Player player) {
         if (this.canMaintainGazeOn(player)) {
            return player;
         }
      }

      Player nearest = null;
      double nearestDistance = Double.MAX_VALUE;

      for(Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(AntarchySettings.basiliskGazeRange()))) {
         if (this.canMaintainGazeOn(player)) {
            double distance = player.distanceToSqr(this);
            if (distance < nearestDistance) {
               nearestDistance = distance;
               nearest = player;
            }
         }
      }

      return nearest;
   }

   private boolean canMaintainGazeOn(@Nullable Player player) {
      if (!this.canTargetPlayer(player)) {
         return false;
      } else if (player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
         return false;
      } else if (player.distanceToSqr(this) > AntarchySettings.basiliskGazeRange() * AntarchySettings.basiliskGazeRange()) {
         return false;
      } else {
         // GROID: meeting its eyes is enough to start the hiss; it turns to stare back while it charges (the first half second forgiven)
         boolean turning = this.hissChargeTimer <= 0 || this.hissChargeTimer > AntarchySettings.basiliskHissChargeTicks() - 10;
         return this.isPlayerGazingAtMe(player) && (turning || this.isFacingPlayerForGaze(player)) && this.hasLineOfSight(player);
      }
   }

   private boolean isPlayerGazingAtMe(Player player) {
      Vec3 eye = player.getEyePosition();
      Vec3 toMe = this.getEyePosition().subtract(eye).normalize();
      return player.getLookAngle().dot(toMe) >= AntarchySettings.basiliskGazeDotThreshold();
   }

   private boolean isFacingPlayerForGaze(Player player) {
      Vec3 toPlayer = player.getEyePosition().subtract(this.getEyePosition());
      if (toPlayer.lengthSqr() < 1.0E-6D) {
         return true;
      } else {
         return this.getViewVector(1.0F).normalize().dot(toPlayer.normalize()) >= AntarchySettings.basiliskGazeFacingThreshold();
      }
   }

   private boolean canTargetPlayer(@Nullable Player player) {
      return player != null && player.isAlive() && !player.isDeadOrDying() && !player.isSpectator() && !player.isCreative();
   }

   private @Nullable LivingEntity findNearestPrey() {
      LivingEntity nearest = null;
      double nearestDistance = Double.MAX_VALUE;

      for(LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(AntarchySettings.basiliskPreyPetrifyRange()))) {
         if (entity != this && !(entity instanceof Player) && !entity.isDeadOrDying() && entity.getType().is(AntarchyTags.Entities.BASILISK_PREY) && !entity.getType().is(AntarchyTags.Entities.PARALYSIS_IMMUNE) && this.hasLineOfSight(entity)) {
            double distance = entity.distanceToSqr(this);
            if (distance < nearestDistance) {
               nearestDistance = distance;
               nearest = entity;
            }
         }
      }

      return nearest;
   }

   // ---- GROID: the brain's hands (BasiliskBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   boolean brainCanBite(@Nullable LivingEntity t) {
      return t != null && this.attackCooldown <= 0 && this.attackAnimTicks <= 0 && this.isWithinMeleeAttackRange(t) && this.getSensing().hasLineOfSight(t);
   }

   /** Dev: the gaze is checked next tick (cooldown cleared). */
   void brainGazeNow() {
      this.hissCooldown = 0;
   }

   void brainBite() {
      this.attackCooldown = 20;
      this.performAoeAttack();
   }

   void brainClip(String name) {
      this.stopActiveMovement();
      this.triggerAnim("brain_action", name);
   }

   void brainYaw(float yaw) {
      this.lockBodyYaw(yaw);
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && e.isAlive() && this.canAttack(e) && !this.isAlliedTo(e);
   }

   DamageSource brainDamage() {
      return AntarchyDamageSources.basiliskBite((ServerLevel)this.level(), this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   void brainKnock(LivingEntity v, double strength) {
      Vec3 d = v.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
      if (d.lengthSqr() < 1.0E-4D) d = new Vec3(0.0D, 0.0D, 1.0D);
      v.setDeltaMovement(d.normalize().scale(strength).add(0.0D, 0.35D, 0.0D));
      v.hurtMarked = true;
   }

   /** Its eyes, roughly: the raised head two and a half blocks ahead and three up. */
   Vec3 brainEye() {
      return this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(2.6D)).add(0.0D, 3.2D, 0.0D);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main", 3, this::mainController)).setSoundKeyframeHandler(AutoPlayingSoundKeyframeHandlerCompat.create()).triggerableAnim("attack", ATTACK_ANIM)});
      controllers.add(new AnimationController<>(this, "brain_action", 3, state -> PlayState.STOP).triggerableAnim("strike", STRIKE_ANIM).triggerableAnim("coil", COIL_ANIM).triggerableAnim("shed", SHED_ANIM));
         com.groid.cinematics.added.beast.HuntActor.register(this, controllers);
   }

   private PlayState mainController(AnimationState<BasiliskEntity> state) {
      if (this.isDeadOrDying()) {
         return state.setAndContinue(DEATH_ANIM);
      } else if (this.attackAnimTicks > 0) {
         return state.setAndContinue(ATTACK_ANIM);
      } else {
         return this.getAnimationState() != 1 && !state.isMoving() ? state.setAndContinue(IDLE_ANIM) : state.setAndContinue(WALK_ANIM);
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void handleEntityEvent(byte id) {
      if (id == 4) {
         this.attackAnimTicks = AntarchySettings.basiliskAttackAnimTicks();
         this.setAnimationState(2);
      } else {
         super.handleEntityEvent(id);
      }
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         this.brain.restoreAll();
         this.setAnimationState(3);
         this.resetTransientCombatState();
         this.hissCooldown = AntarchySettings.basiliskHissCooldownTicks();
         this.preyPetrifyCooldown = AntarchySettings.basiliskPreyPetrifyCooldownTicks();
         this.setDeltaMovement(Vec3.ZERO);
      }

      super.die(damageSource);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("BasiliskHissCooldown", this.hissCooldown);
      tag.putInt("BasiliskPreyPetrifyCooldown", this.preyPetrifyCooldown);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.hissCooldown = tag.contains("BasiliskHissCooldown") ? Math.max(0, tag.getInt("BasiliskHissCooldown")) : AntarchySettings.basiliskHissCooldownTicks();
      this.preyPetrifyCooldown = tag.contains("BasiliskPreyPetrifyCooldown") ? Math.max(0, tag.getInt("BasiliskPreyPetrifyCooldown")) : AntarchySettings.basiliskPreyPetrifyCooldownTicks();
      this.resetTransientCombatState();
      this.setAnimationState(0);
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1) {
         this.setAnimationState(3);
      }

      if (this.deathTime >= 25) {
         this.remove(RemovalReason.KILLED);
      }

   }

   private void updateAnimationState() {
      if (this.isDeadOrDying()) {
         this.setAnimationState(3);
      } else if (this.attackAnimTicks > 0) {
         this.setAnimationState(2);
      } else if (this.getTarget() == null && this.hissChargeTimer <= 0 && this.pendingTargetId == null) {
         if (this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D) {
            this.setAnimationState(1);
         } else {
            this.setAnimationState(0);
         }
      } else {
         this.setAnimationState(1);
      }
   }

   private int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setAnimationState(int state) {
      if (this.entityData.get(ANIMATION_STATE) != state) {
         this.entityData.set(ANIMATION_STATE, state);
         if (state == 2) {
            this.triggerAnim("main", "attack");
         }
      }

   }

   public int getMaxHeadYRot() {
      return 20;
   }

   public boolean canAttack(LivingEntity target) {
      if (!(target instanceof Player player)) {
         return super.canAttack(target);
      } else {
         return this.canTargetPlayer(player) && super.canAttack(target);
      }
   }

   public float maxUpStep() {
      return 1.5F;
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      MobEffect effect = effectInstance.getEffect();
      if (effect == MobEffects.POISON) {
         return false;
      } else {
         return effect == AntarchyObjects.PARALYZED_EFFECT.get() ? false : super.canBeAffected(effectInstance);
      }
   }

   public boolean isWithinMeleeAttackRange(LivingEntity target) {
      double reach = AntarchySettings.basiliskAttackReach() + 4.0D;
      return this.distanceToSqr(target) <= reach * reach;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected @Nullable SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)AntarchySoundEvents.BASILISK_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.BASILISK_DEATH.get();
   }

   protected float getSoundVolume() {
      return 0.7F;
   }

   private boolean isCommittedAttackActive() {
      return this.attackAnimTicks > 0;
   }

   private boolean isBusyWithAction() {
      return this.hissChargeTimer > 0 || this.isCommittedAttackActive() || this.brain.busy();
   }

   private float resolveCommittedAttackYaw() {
      LivingEntity target = this.getTarget();
      if (target != null) {
         Vec3 toTarget = target.position().subtract(this.position());
         if (toTarget.horizontalDistanceSqr() > 1.0E-6D) {
            return (float)(Mth.atan2(toTarget.z, toTarget.x) * (180D / Math.PI)) - 90.0F;
         }
      }

      return this.yBodyRot;
   }

   private void lockBodyYaw(float yaw) {
      this.setYRot(yaw);
      this.yRotO = yaw;
      this.yBodyRot = yaw;
      this.yBodyRotO = yaw;
      this.yHeadRot = yaw;
      this.yHeadRotO = yaw;
   }

   private void stopActiveMovement() {
      this.getNavigation().stop();
      MoveControl var2 = this.getMoveControl();
      if (var2 instanceof BasiliskEntity.BasiliskMoveControl moveControl) {
         moveControl.halt();
      }

      this.setSpeed(0.0F);
      this.setZza(0.0F);
   }

   private void resetTransientCombatState() {
      this.attackAnimTicks = 0;
      this.attackDamagePending = false;
      this.attackCooldown = 0;
      this.committedAttackYaw = Float.NaN;
      this.hissChargeTimer = 0;
      this.pendingTargetId = null;
      this.stopActiveMovement();
   }

   private final class BasiliskMeleeAttackGoal extends MeleeAttackGoal {
      private boolean wasInMeleeRange;

      private BasiliskMeleeAttackGoal() {
         super(BasiliskEntity.this, 1.2D, true);
      }

      public void tick() {
         if (BasiliskEntity.this.hissChargeTimer <= 0 && BasiliskEntity.this.attackAnimTicks <= 0) {
            LivingEntity target = BasiliskEntity.this.getTarget();
            if (target != null) {
               BasiliskEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }

            if (target != null && BasiliskEntity.this.isWithinMeleeAttackRange(target)) {
               this.wasInMeleeRange = true;
               this.stopMovement();
               this.checkAndPerformAttack(target, this.mob.distanceToSqr(target));
            } else {
               if (this.wasInMeleeRange && target != null) {
                  this.wasInMeleeRange = false;
                  BasiliskEntity.this.getNavigation().moveTo(target, 1.2D);
               }

               super.tick();
            }
         } else {
            this.stopMovement();
         }
      }

      private void stopMovement() {
         BasiliskEntity.this.stopActiveMovement();
      }

      public boolean canUse() {
         if (BasiliskEntity.this.isBusyWithAction()) {
            return false;
         } else {
            LivingEntity target = BasiliskEntity.this.getTarget();
            if (target != null && target.isAlive()) {
               if (target instanceof Player) {
                  Player p = (Player)target;
                  if (p.isCreative() || p.isSpectator()) {
                     return false;
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      }

      public void start() {
         this.wasInMeleeRange = false;
         LivingEntity target = BasiliskEntity.this.getTarget();
         if (target != null && !BasiliskEntity.this.isBusyWithAction()) {
            BasiliskEntity.this.getNavigation().moveTo(target, 1.2D);
         }

         BasiliskEntity.this.setAggressive(true);
      }

      public boolean canContinueToUse() {
         return BasiliskEntity.this.isBusyWithAction() || super.canContinueToUse();
      }

      public void stop() {
         super.stop();
         BasiliskEntity.this.setAggressive(false);
         this.stopMovement();
      }

      protected void checkAndPerformAttack(LivingEntity target, double distToEnemySqr) {
         if (BasiliskEntity.this.attackAnimTicks <= 0 && BasiliskEntity.this.hissChargeTimer <= 0) {
            BasiliskEntity.this.brain.act(target);      // GROID: the brain picks (bite, strike, coil)
         }
      }
   }

   private static final class BasiliskMoveControl extends MoveControl {
      private BasiliskMoveControl(Mob mob) {
         super(mob);
      }

      public void halt() {
         this.operation = MoveControl.Operation.WAIT;
      }

      public void tick() {
         if (((BasiliskEntity)this.mob).isBusyWithAction()) {
            this.mob.setZza(0.0F);
         } else {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
               this.operation = MoveControl.Operation.WAIT;
               double dx = this.wantedX - this.mob.getX();
               double dz = this.wantedZ - this.mob.getZ();
               double dy = this.wantedY - this.mob.getY();
               if (dx * dx + dy * dy + dz * dz < 2.5E-7D) {
                  this.mob.setZza(0.0F);
                  return;
               }

               float turnRate = this.getDynamicTurnRate();
               float targetYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
               this.mob.setYRot(this.rotlerp(this.mob.getYRot(), targetYaw, turnRate));
               this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
               this.mob.setZza(1.0F);
            }

         }
      }

      private float getDynamicTurnRate() {
         double baseSpeed = Math.max(0.01D, this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
         double intendedSpeed = Math.max(0.0D, this.speedModifier * baseSpeed);
         double normalizedSpeed = Mth.clamp(intendedSpeed / (baseSpeed * 1.2D), 0.0D, 1.0D);
         return Mth.lerp((float)normalizedSpeed, 13.5F, 5.5F);
      }
   }

   private final class PersistentNearestAttackableTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
      PersistentNearestAttackableTargetGoal(Class<T> targetType, int randomInterval, Predicate<LivingEntity> predicate) {
         super(BasiliskEntity.this, targetType, randomInterval, true, false, predicate);
         this.unseenMemoryTicks = 200;
      }
   }

   // GROID: hit zones on the model's own bones (added/beast/BeastParts), wounds and breaks (added/beast/Hunt): docs/beasts/ANTARCHY.md, "The Hunt for the small ten"
   private final com.groid.cinematics.added.beast.BeastParts groidParts = com.groid.cinematics.added.beast.BeastParts.of(this);

   public com.groid.cinematics.added.beast.BeastParts groid$parts() {
      return this.groidParts;
   }

   @Override
   public boolean isMultipartEntity() {
      return this.groidParts != null;
   }

   @Override
   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groidParts == null ? null : this.groidParts.parts();
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.groidParts != null) this.groidParts.setIds(id);
   }

   @Override
   public boolean isPickable() {
      return this.groidParts == null && super.isPickable();   // the zones take the hits
   }
}
