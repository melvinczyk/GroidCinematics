package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.mojang.serialization.Codec;
import java.util.EnumSet;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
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

public class SpringbugEntity extends Monster implements GeoEntity, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final EntityDataAccessor<Boolean> CAMOUFLAGED = SynchedEntityData.defineId(SpringbugEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> CLINGING_TO_CEILING = SynchedEntityData.defineId(SpringbugEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(SpringbugEntity.class, EntityDataSerializers.INT);
   private static final String POUNCE_COOLDOWN_KEY = "PounceCooldown";
   private static final String RECOVERY_TICKS_KEY = "RecoveryTicks";
   private static final String POUNCE_TICKS_KEY = "PounceTicks";
   private static final String LEAPING_TICKS_KEY = "LeapingTicks";
   private static final double DEFAULT_MOVEMENT_SPEED = 0.25D;
   private static final double DEFAULT_FOLLOW_RANGE = 16.0D;
   private static final double MELEE_WALK_RANGE = 4.0D;
   private static final double CHASE_LEAP_RANGE_SQR = 64.0D;
   private static final int DEFAULT_POUNCE_COOLDOWN = 60;
   private static final int POUNCE_PREFERENCE_CHANCE = 7;
   private static final int DEFAULT_RECOVERY_TICKS = 20;
   private static final int CHASE_JUMP_COOLDOWN = 25;
   private static final double POUNCE_HORIZONTAL_SPEED = 0.92D;
   private static final double POUNCE_UPWARD_SPEED = 0.75D;
   private static final double CEILING_DROP_HORIZONTAL_SPEED = 1.08D;
   private static final double CEILING_DROP_UPWARD_SPEED = 0.18D;
   private static final double CHASE_LEAP_HORIZONTAL = 1.5D;
   private static final double CHASE_LEAP_VERTICAL = 0.55D;
   private static final double QUICK_MOVE_SQR = 0.019600000000000003D;
   private static final double POUNCE_LAND_DAMAGE_RANGE = 5.0D;
   private static final int MAX_POUNCE_TICKS = 60;
   private static final int CEILING_HORIZONTAL_SEARCH_RANGE = 6;
   private static final int CEILING_EXTRA_SEARCH_HEIGHT = 8;
   private static final int CEILING_DIRECT_EXTRA_HEIGHT = 2;
   private static final int CEILING_SEARCH_COOLDOWN = 35;
   private static final int CAMOUFLAGE_WARMUP_TICKS = 16;
   private static final double CAMOUFLAGE_PLAYER_RANGE = 24.0D;
   private static final double CEILING_ALIGN_DISTANCE_SQR = 1.8225000000000002D;
   private static final double CEILING_AMBUSH_RANGE_SQR = 49.0D;
   private static final double CEILING_TRIGGER_RANGE_SQR = 25.0D;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation JUMP_ANIM = RawAnimation.begin().thenPlay("jump_start").thenLoop("jump_loop");
   private static final RawAnimation JUMP_END_ANIM = RawAnimation.begin().thenPlay("jump_end");
   private static final RawAnimation HANGING_ANIM = RawAnimation.begin().thenLoop("hanging");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int pounceCooldownTicks;
   private int recoveryTicks;
   private int pounceTicks;
   private int leapingTicks;
   private int chaseJumpCooldownTicks;
   private int ceilingSearchCooldownTicks;
   private int camouflageWarmupTicks;
   private boolean preferPounceThisWindow = true;
   private float visualAlpha = 1.0F;
   private float previousVisualAlpha = 1.0F;
   private int nextChaseRepathTick;
   private @Nullable Vec3 lastChaseTargetPos;

   // GROID: its mind (SpringbugBrain, docs/ANTARCHY_OVERHAUL.md) and its clips, on their own controller
   final SpringbugBrain brain = new SpringbugBrain(this);
   private static final RawAnimation STOMP_ANIM = RawAnimation.begin().thenPlay("stomp");
   private static final RawAnimation HAUL_ANIM = RawAnimation.begin().thenPlay("haul");

   public SpringbugEntity(EntityType<? extends SpringbugEntity> entityType, Level level) {
      super(entityType, level);
      this.xpReward = 6;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.springbugHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.springbugPounceDamage()).add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.FOLLOW_RANGE, 16.0D);
   }

   public static boolean canSpawn(EntityType<SpringbugEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         return level.getDifficulty() != Difficulty.PEACEFUL && Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random);
      } else {
         return true;
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CAMOUFLAGED, false);
      this.entityData.define(CLINGING_TO_CEILING, false);
      this.entityData.define(ATTACK_STATE, SpringbugEntity.AttackState.GROUND.id());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SpringbugEntity.PounceAttackGoal());
      this.goalSelector.addGoal(2, new SpringbugEntity.CloseMeleeGoal());
      this.goalSelector.addGoal(3, new SpringbugEntity.HideOnCeilingGoal());
      this.goalSelector.addGoal(4, new SpringbugEntity.ChaseTargetGoal());
      this.goalSelector.addGoal(5, new SpringbugEntity.WanderGoal());
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   // ---- GROID: the brain's hands (SpringbugBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   boolean brainOnGround() {
      return this.onGround() && !this.isClingingToCeiling() && !this.isPouncing() && !this.isLeapingToCeiling();
   }

   boolean brainClinging() {
      return this.isClingingToCeiling();
   }

   void brainPounce(LivingEntity t) {
      this.beginPounce(t);
   }

   void brainDropFromCeiling() {
      this.stopClinging();
   }

   void brainHopAnim() {
      this.triggerAnim("main_controller", "jump");
      this.playSound((SoundEvent)AntarchySoundEvents.SPRINGBUG_JUMP.get(), 0.9F, 1.1F);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && e.isAlive() && this.canAttack(e) && !(e instanceof SpringbugEntity) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
   }

   DamageSource brainDamage() {
      return this.damageSources().mobAttack(this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 2, this::mainAnimController)).triggerableAnim("attack", ATTACK_ANIM).triggerableAnim("hanging", HANGING_ANIM).triggerableAnim("jump", JUMP_ANIM).triggerableAnim("jump_end", JUMP_END_ANIM)});
      controllers.add(new AnimationController<>(this, "brain_action", 2, state -> PlayState.STOP).triggerableAnim("stomp", STOMP_ANIM).triggerableAnim("haul", HAUL_ANIM));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("PounceCooldown", this.pounceCooldownTicks);
      tag.putInt("RecoveryTicks", this.recoveryTicks);
      tag.putInt("PounceTicks", this.pounceTicks);
      tag.putInt("LeapingTicks", this.leapingTicks);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.pounceCooldownTicks = tag.getInt("PounceCooldown");
      this.recoveryTicks = tag.getInt("RecoveryTicks");
      this.pounceTicks = tag.getInt("PounceTicks");
      this.leapingTicks = tag.getInt("LeapingTicks");
   }

   public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
      AttributeInstance maxHealthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
      if (maxHealthAttribute != null) {
         maxHealthAttribute.setBaseValue(AntarchySettings.springbugHealth());
      }

      this.setHealth((float)AntarchySettings.springbugHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData, dataTag);
   }

   public void tick() {
      this.previousVisualAlpha = this.visualAlpha;
      float targetAlpha = this.getTargetVisualAlpha();
      if (this.visualAlpha != targetAlpha) {
         this.visualAlpha += (targetAlpha - this.visualAlpha) * 0.25F;
      }

      super.tick();
      CavarynBurrowingMobBehavior.moveOutOfBlocks(this);
      if (!this.level().isClientSide) {
         if (this.pounceCooldownTicks > 0) {
            --this.pounceCooldownTicks;
            if (this.pounceCooldownTicks == 0) {
               this.preferPounceThisWindow = this.random.nextInt(10) < 7;
            }
         }

         if (this.recoveryTicks > 0) {
            --this.recoveryTicks;
         }

         if (this.chaseJumpCooldownTicks > 0) {
            --this.chaseJumpCooldownTicks;
         }

         if (this.ceilingSearchCooldownTicks > 0) {
            --this.ceilingSearchCooldownTicks;
         }

         LivingEntity brainTarget = this.getTarget();
         this.brain.tick(brainTarget);
         if (this.brain.busy()) {
            this.brain.tickMove(brainTarget);     // GROID: a brain move has the body
            this.getNavigation().stop();
         } else if (brainTarget != null && brainTarget.isAlive() && !this.isPouncing() && !this.isLeapingToCeiling() && this.recoveryTicks <= 0) {
            this.brain.act(brainTarget);     // GROID: ricochet, stomp, haul (its swing, pounce and drop stay its goals')
         }

         if (this.isClingingToCeiling()) {
            this.tickClinging();
         } else if (this.isPouncing()) {
            this.tickPouncing();
         } else if (this.isLeapingToCeiling()) {
            this.tickLeapingToCeiling();
         } else {
            this.setNoGravity(false);
            this.noPhysics = false;
            if (this.getAttackState() != SpringbugEntity.AttackState.RECOVERING || this.recoveryTicks <= 0) {
               this.setAttackState(SpringbugEntity.AttackState.GROUND);
            }
         }

         this.updateCamouflage();
      }
   }

   public boolean isInWall() {
      return false;
   }

   public void travel(Vec3 travelVector) {
      if (this.isClingingToCeiling()) {
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         super.travel(travelVector);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide) this.brain.hurt(source, amount);     // GROID
      boolean hurt = super.hurt(source, amount);
      if (!hurt) {
         return false;
      } else {
         this.setCamouflaged(false);
         this.recoveryTicks = Math.max(this.recoveryTicks, 20);
         if (this.isClingingToCeiling()) {
            this.stopClinging();
         }

         if (this.isPouncing()) {
            this.finishPounce(false);
         }

         if (this.isLeapingToCeiling()) {
            this.cancelLeap();
         }

         return true;
      }
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean doHurtTarget(Entity target) {
      if (target instanceof LivingEntity livingTarget) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel serverLevel) {
            return livingTarget.hurt(AntarchyDamageSources.springbugJump(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
         }
      }

      return super.doHurtTarget(target);
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.SPRINGBUG_IDLE.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.SPRINGBUG_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.SPRINGBUG_HURT.get();
   }

   protected void playStepSound(BlockPos pos, BlockState blockState) {
      this.playSound(SoundEvents.SPIDER_STEP, 0.12F, 1.1F);
   }

   public boolean isCamouflaged() {
      return this.entityData.get(CAMOUFLAGED);
   }

   public boolean isClingingToCeiling() {
      return this.entityData.get(CLINGING_TO_CEILING);
   }

   public boolean isPouncing() {
      return this.getAttackState() == SpringbugEntity.AttackState.POUNCING;
   }

   public boolean isLeapingToCeiling() {
      return this.getAttackState() == SpringbugEntity.AttackState.LEAPING_TO_CEILING;
   }

   public float getVisualAlpha(float partialTick) {
      return Mth.lerp(partialTick, this.previousVisualAlpha, this.visualAlpha);
   }

   public SpringbugEntity.AttackState getAttackState() {
      return (SpringbugEntity.AttackState)SpringbugEntity.AttackState.BY_ID.apply(this.entityData.get(ATTACK_STATE));
   }

   private void setCamouflaged(boolean value) {
      this.entityData.set(CAMOUFLAGED, value);
   }

   private void setClingingToCeiling(boolean value) {
      this.entityData.set(CLINGING_TO_CEILING, value);
   }

   private void setAttackState(SpringbugEntity.AttackState state) {
      SpringbugEntity.AttackState previous = this.getAttackState();
      if (previous != state) {
         this.entityData.set(ATTACK_STATE, state.id());
         String var10000;
         switch (state) {
            case CLINGING:
               var10000 = "hanging";
               break;
            case POUNCING:
            case LEAPING_TO_CEILING:
               var10000 = "jump";
               break;
            case RECOVERING:
               var10000 = "jump_end";
               break;
            default:
               var10000 = null;
         }

         String trigger = var10000;
         if (trigger != null) {
            this.triggerAnim("main_controller", trigger);
         }

         if (previous == SpringbugEntity.AttackState.CLINGING) {
            this.stopTriggeredAnimation("main_controller", "hanging");
         }

         if ((previous == SpringbugEntity.AttackState.POUNCING || previous == SpringbugEntity.AttackState.LEAPING_TO_CEILING) && state != SpringbugEntity.AttackState.POUNCING && state != SpringbugEntity.AttackState.LEAPING_TO_CEILING) {
            this.stopTriggeredAnimation("main_controller", "jump");
         }

      }
   }

   private float getTargetVisualAlpha() {
      return this.isCamouflaged() ? (float)AntarchySettings.springbugCamouflageAlpha() : 1.0F;
   }

   private PlayState mainAnimController(AnimationState<SpringbugEntity> state) {
      SpringbugEntity.AttackState attackState = this.getAttackState();
      if (attackState == SpringbugEntity.AttackState.CLINGING) {
         return state.setAndContinue(HANGING_ANIM);
      } else if ((attackState == SpringbugEntity.AttackState.POUNCING || attackState == SpringbugEntity.AttackState.LEAPING_TO_CEILING) && !this.onGround()) {
         return state.setAndContinue(JUMP_ANIM);
      } else {
         return attackState == SpringbugEntity.AttackState.RECOVERING ? state.setAndContinue(JUMP_END_ANIM) : state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
      }
   }

   private void tickClinging() {
      BlockPos clingPos = this.findCeilingWithinRange(this.directCeilingSearchHeight());
      if (clingPos == null) {
         this.stopClinging();
      } else {
         this.setAttackState(SpringbugEntity.AttackState.CLINGING);
         this.setCamouflaged(true);
         this.setNoGravity(true);
         this.noPhysics = true;
         this.getNavigation().stop();
         this.setDeltaMovement(Vec3.ZERO);
         this.move(MoverType.SELF, Vec3.ZERO);
         this.setPos(this.getX(), GravityApi.isGravityInverted(this) ? (double)clingPos.getY() + 1.01D : (double)((float)clingPos.getY() - this.getBbHeight()) - 0.01D, this.getZ());
      }
   }

   private void tickPouncing() {
      this.setAttackState(SpringbugEntity.AttackState.POUNCING);
      this.setCamouflaged(false);
      ++this.pounceTicks;
      if (this.onGround() && this.pounceTicks > 8 || this.pounceTicks > 60) {
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive() && this.distanceToSqr(target) <= 25.0D) {
            Level var3 = this.level();
            if (var3 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var3;
               target.hurt(AntarchyDamageSources.springbugJump(serverLevel, this), (float)AntarchySettings.springbugPounceDamage());
            } else {
               target.hurt(this.damageSources().mobAttack(this), (float)AntarchySettings.springbugPounceDamage());
            }
         }

         this.finishPounce(false);
      }

   }

   private void tickLeapingToCeiling() {
      ++this.leapingTicks;
      if (this.leapingTicks > 80) {
         this.cancelLeap();
      } else {
         this.getNavigation().stop();
         BlockPos ceiling = this.findCeilingWithinRange(this.directCeilingSearchHeight());
         if (ceiling != null) {
            this.leapingTicks = 0;
            this.beginClinging();
         }

      }
   }

   private void chaseTarget(LivingEntity target, double speed) {
      if (this.tickCount >= this.nextChaseRepathTick || this.lastChaseTargetPos == null || !(target.distanceToSqr(this.lastChaseTargetPos) <= 1.0D)) {
         this.lastChaseTargetPos = target.position();
         this.nextChaseRepathTick = this.tickCount + (this.getNavigation().moveTo(target, speed) ? 4 : 10);
      }
   }

   private void updateCamouflage() {
      if (!this.isPouncing() && !this.isLeapingToCeiling()) {
         if (this.isClingingToCeiling()) {
            this.setCamouflaged(true);
            this.camouflageWarmupTicks = 16;
         } else {
            boolean idle = this.getTarget() == null && this.recoveryTicks <= 0 && this.toLocal(this.getDeltaMovement()).horizontalDistanceSqr() < 0.003D && this.onGround();
            boolean movingQuickly = this.getDeltaMovement().lengthSqr() > 0.019600000000000003D;
            if (idle && !movingQuickly && this.level().getNearestPlayer(this, 24.0D) != null && this.findCeilingWithinRange(this.directCeilingSearchHeight()) != null) {
               if (this.camouflageWarmupTicks < 16) {
                  ++this.camouflageWarmupTicks;
               }

               this.setCamouflaged(this.camouflageWarmupTicks >= 16);
            } else {
               this.setCamouflaged(false);
               this.camouflageWarmupTicks = 0;
            }
         }
      } else {
         this.setCamouflaged(false);
         this.camouflageWarmupTicks = 0;
      }
   }

   private @Nullable BlockPos findCeilingWithinRange(int maxBlocks) {
      BlockPos origin = this.blockPosition();

      for(int dy = 1; dy <= maxBlocks; ++dy) {
         BlockPos candidate = this.relativeLocal(origin, 0, dy, 0);
         if (this.isUsableCeiling(candidate)) {
            return candidate;
         }
      }

      return null;
   }

   private @Nullable BlockPos findCeilingForLeap() {
      BlockPos origin = this.blockPosition();
      BlockPos best = null;
      double bestScore = Double.MAX_VALUE;
      LivingEntity target = this.getTarget();
      int minHeight = this.minimumCeilingHeight();
      int maxHeight = minHeight + 8;
      int flip = this.gravityDirection().isInverted() ? -1 : 1;
      BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();

      for(int dx = -6; dx <= 6; ++dx) {
         for(int dz = -6; dz <= 6; ++dz) {
            int horizontalDistance = Math.abs(dx) + Math.abs(dz);
            if (horizontalDistance <= 6) {
               for(int dy = minHeight; dy <= maxHeight; ++dy) {
                  candidate.set(origin.getX() + flip * dx, origin.getY() + flip * dy, origin.getZ() + dz);
                  if (this.isUsableCeiling(candidate)) {
                     double score = (double)horizontalDistance * 1.4D + (double)dy * 0.25D;
                     if (target != null) {
                        score += candidate.distSqr(target.blockPosition()) * 0.04D;
                     }

                     if (score < bestScore) {
                        bestScore = score;
                        best = candidate.immutable();
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   private boolean isCeilingBlock(BlockPos pos) {
      return this.level().getBlockState(pos).isFaceSturdy(this.level(), pos, this.gravityDownDirection());
   }

   private int minimumCeilingHeight() {
      return Math.max(2, Mth.ceil(this.getBbHeight()) + 1);
   }

   private int directCeilingSearchHeight() {
      return this.minimumCeilingHeight() + 2;
   }

   private boolean isUsableCeiling(BlockPos pos) {
      if (!this.isCeilingBlock(pos)) {
         return false;
      } else {
         double x = (double)pos.getX() + 0.5D;
         double y = GravityApi.isGravityInverted(this) ? (double)pos.getY() + 1.01D : (double)((float)pos.getY() - this.getBbHeight()) - 0.01D;
         double z = (double)pos.getZ() + 0.5D;
         return this.canOccupy(x, y, z);
      }
   }

   private boolean canOccupy(double x, double y, double z) {
      double halfWidth = (double)this.getBbWidth() * 0.5D;
      AABB box = new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + (double)this.getBbHeight(), z + halfWidth);
      return this.level().noCollision(this, box);
   }

   private boolean isAlignedBelowCeiling(BlockPos ceilingPos) {
      double x = (double)ceilingPos.getX() + 0.5D;
      double z = (double)ceilingPos.getZ() + 0.5D;
      double dx = this.getX() - x;
      double dz = this.getZ() - z;
      return dx * dx + dz * dz <= 1.8225000000000002D;
   }

   private void beginClinging() {
      this.setClingingToCeiling(true);
      this.setAttackState(SpringbugEntity.AttackState.CLINGING);
      this.setNoGravity(true);
      this.noPhysics = true;
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
   }

   private void stopClinging() {
      this.setClingingToCeiling(false);
      this.setAttackState(SpringbugEntity.AttackState.GROUND);
      this.setNoGravity(false);
      this.noPhysics = false;
   }

   private void beginLeapToCeiling(BlockPos ceilingPos) {
      this.setAttackState(SpringbugEntity.AttackState.LEAPING_TO_CEILING);
      this.setCamouflaged(false);
      this.camouflageWarmupTicks = 0;
      this.leapingTicks = 0;
      this.getNavigation().stop();
      Vec3 localDelta = this.toLocal(Vec3.atCenterOf(ceilingPos).subtract(this.position()));
      double dy = localDelta.y;
      double upwardSpeed = Math.min(2.5D, Math.sqrt(0.16D * Math.max(dy, 1.0D)) + 0.4D);
      this.setDeltaMovement(this.toWorld(Mth.clamp(localDelta.x * 0.18D, -0.35D, 0.35D), upwardSpeed, Mth.clamp(localDelta.z * 0.18D, -0.35D, 0.35D)));
      this.hasImpulse = true;
      this.playSound((SoundEvent)AntarchySoundEvents.SPRINGBUG_JUMP.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
   }

   private void cancelLeap() {
      this.leapingTicks = 0;
      this.setAttackState(SpringbugEntity.AttackState.GROUND);
      this.setNoGravity(false);
      this.noPhysics = false;
   }

   private void beginPounce(LivingEntity target) {
      this.stopClinging();
      this.setTarget(target);
      this.setAttackState(SpringbugEntity.AttackState.POUNCING);
      this.setCamouflaged(false);
      this.getNavigation().stop();
      this.pounceCooldownTicks = 60;
      this.pounceTicks = 0;
      Vec3 to = this.toLocal(target.getEyePosition().subtract(this.position()));
      Vec3 horizontal = new Vec3(to.x, 0.0D, to.z);
      Vec3 direction = horizontal.lengthSqr() > 1.0E-4D ? horizontal.normalize() : this.toLocalPlane(target.getLookAngle()).normalize();
      double upward = 0.75D + Mth.clamp(to.y * 0.08D, -0.04D, 0.22D);
      this.setDeltaMovement(this.toWorld(direction.x * 0.92D, upward, direction.z * 0.92D));
      this.hasImpulse = true;
      this.playSound((SoundEvent)AntarchySoundEvents.SPRINGBUG_JUMP.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
   }

   private void beginCeilingDrop(LivingEntity target) {
      this.stopClinging();
      this.setTarget(target);
      this.setAttackState(SpringbugEntity.AttackState.POUNCING);
      this.setCamouflaged(false);
      this.camouflageWarmupTicks = 0;
      this.getNavigation().stop();
      this.pounceCooldownTicks = 60;
      this.pounceTicks = 0;
      Vec3 to = this.toLocal(target.position().add(this.toWorld(0.0D, (double)target.getBbHeight() * 0.35D, 0.0D)).subtract(this.position()));
      Vec3 horizontal = new Vec3(to.x, 0.0D, to.z);
      Vec3 direction = horizontal.lengthSqr() > 1.0E-4D ? horizontal.normalize() : this.toLocalPlane(target.getLookAngle()).normalize();
      this.setDeltaMovement(this.toWorld(direction.x * 1.08D, 0.18D, direction.z * 1.08D));
      this.hasImpulse = true;
      this.playSound((SoundEvent)AntarchySoundEvents.SPRINGBUG_JUMP.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.1F);
   }

   private void finishPounce(boolean keepMomentum) {
      this.pounceTicks = 0;
      if (!keepMomentum) {
         Vec3 movement = this.toLocal(this.getDeltaMovement());
         this.setDeltaMovement(this.toWorld(movement.x * 0.25D, Math.max(0.0D, movement.y), movement.z * 0.25D));
      }

      this.setAttackState(SpringbugEntity.AttackState.RECOVERING);
      this.recoveryTicks = 20;
   }

   private boolean canUseAmbush() {
      return !this.isPouncing() && !this.isLeapingToCeiling() && this.recoveryTicks <= 0;
   }

   private GravityDirection gravityDirection() {
      return GravityApi.getGravityDirection(this);
   }

   private Direction gravityDownDirection() {
      return this.gravityDirection().isInverted() ? Direction.UP : Direction.DOWN;
   }

   private Vec3 toLocal(Vec3 worldVector) {
      return GravityRotationUtil.vecWorldToPlayer(worldVector, this.gravityDirection());
   }

   private Vec3 toWorld(double x, double y, double z) {
      return GravityRotationUtil.vecPlayerToWorld(x, y, z, this.gravityDirection());
   }

   private Vec3 toLocalPlane(Vec3 worldVector) {
      Vec3 local = this.toLocal(worldVector);
      return new Vec3(local.x, 0.0D, local.z);
   }

   private BlockPos relativeLocal(BlockPos origin, int x, int y, int z) {
      Vec3 worldOffset = this.toWorld((double)x, (double)y, (double)z);
      return origin.offset(Mth.floor(worldOffset.x), Mth.floor(worldOffset.y), Mth.floor(worldOffset.z));
   }

   public static enum AttackState implements StringRepresentable {
      GROUND(0, "ground"),
      CLINGING(1, "clinging"),
      POUNCING(2, "pouncing"),
      RECOVERING(3, "recovering"),
      LEAPING_TO_CEILING(4, "leaping_to_ceiling");

      private static final IntFunction<SpringbugEntity.AttackState> BY_ID = ByIdMap.continuous(SpringbugEntity.AttackState::id, values(), OutOfBoundsStrategy.ZERO);
      public static final Codec<SpringbugEntity.AttackState> CODEC = StringRepresentable.fromEnum(SpringbugEntity.AttackState::values);
      private final int id;
      private final String name;

      private AttackState(int id, String name) {
         this.id = id;
         this.name = name;
      }

      public int id() {
         return this.id;
      }

      public String getSerializedName() {
         return this.name;
      }
   }

   private final class ChaseTargetGoal extends Goal {
      private ChaseTargetGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         return target != null && target.isAlive() && !SpringbugEntity.this.isClingingToCeiling() && !SpringbugEntity.this.isPouncing() && !SpringbugEntity.this.isLeapingToCeiling() && SpringbugEntity.this.recoveryTicks <= 0;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public void tick() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         if (target != null) {
            SpringbugEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSqr = SpringbugEntity.this.distanceToSqr(target);
            if (distSqr <= 16.0D) {
               SpringbugEntity.this.chaseTarget(target, 1.05D);
            } else if (distSqr > 64.0D) {
               if (SpringbugEntity.this.onGround() && SpringbugEntity.this.chaseJumpCooldownTicks <= 0) {
                  Vec3 dir = SpringbugEntity.this.toLocalPlane(target.position().subtract(SpringbugEntity.this.position())).normalize();
                  SpringbugEntity.this.setDeltaMovement(SpringbugEntity.this.toWorld(dir.x * 1.5D, 0.55D, dir.z * 1.5D));
                  SpringbugEntity.this.hasImpulse = true;
                  SpringbugEntity.this.chaseJumpCooldownTicks = 25;
               }

               SpringbugEntity.this.getNavigation().stop();
            } else {
               SpringbugEntity.this.chaseTarget(target, 1.05D);
            }

         }
      }
   }

   private final class CloseMeleeGoal extends Goal {
      private static final double MELEE_RANGE_SQR = 25.0D;
      private static final double CONTINUE_RANGE_SQR = 49.0D;
      private static final double HIT_RANGE_SQR = 30.25D;
      private static final int ATTACK_COOLDOWN = 40;
      private static final int SWING_HIT_TICKS = 10;
      private int attackCooldown;
      private int swingTicks;

      private CloseMeleeGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         return target != null && target.isAlive() && !SpringbugEntity.this.isPouncing() && !SpringbugEntity.this.isLeapingToCeiling() && !SpringbugEntity.this.isClingingToCeiling() && SpringbugEntity.this.distanceToSqr(target) <= 25.0D;
      }

      public boolean canContinueToUse() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         return target != null && target.isAlive() && !SpringbugEntity.this.isPouncing() && !SpringbugEntity.this.isLeapingToCeiling() && !SpringbugEntity.this.isClingingToCeiling() && SpringbugEntity.this.distanceToSqr(target) <= 49.0D;
      }

      public void start() {
         this.attackCooldown = 0;
         this.swingTicks = 0;
      }

      public void stop() {
         this.swingTicks = 0;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         if (target != null) {
            SpringbugEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.attackCooldown > 0) {
               --this.attackCooldown;
            }

            if (this.swingTicks > 0) {
               SpringbugEntity.this.getNavigation().stop();
               if (--this.swingTicks == 0) {
                  if (SpringbugEntity.this.distanceToSqr(target) <= 30.25D && SpringbugEntity.this.hasLineOfSight(target)) {
                     SpringbugEntity.this.doHurtTarget(target);
                  }

                  SpringbugEntity.this.nextChaseRepathTick = 0;
               }

            } else {
               SpringbugEntity.this.chaseTarget(target, 1.1D);
               if (this.attackCooldown <= 0 && SpringbugEntity.this.distanceToSqr(target) <= 25.0D && SpringbugEntity.this.hasLineOfSight(target)) {
                  this.swingTicks = 10;
                  this.attackCooldown = 40;
                  SpringbugEntity.this.getNavigation().stop();
                  SpringbugEntity.this.triggerAnim("main_controller", "attack");
               }

            }
         }
      }
   }

   private final class HideOnCeilingGoal extends Goal {
      private @Nullable BlockPos targetCeiling;
      private int nextCeilingRetryTick;

      private HideOnCeilingGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         if (SpringbugEntity.this.canUseAmbush() && !SpringbugEntity.this.isClingingToCeiling()) {
            if (SpringbugEntity.this.ceilingSearchCooldownTicks > 0) {
               return false;
            } else {
               LivingEntity target = SpringbugEntity.this.getTarget();
               boolean targetFarAway = target != null && SpringbugEntity.this.distanceToSqr(target) > 144.0D;
               boolean noTarget = target == null;
               if (!noTarget && !targetFarAway) {
                  return false;
               } else if (SpringbugEntity.this.random.nextInt(noTarget ? 8 : 14) != 0) {
                  return false;
               } else {
                  this.targetCeiling = SpringbugEntity.this.findCeilingForLeap();
                  SpringbugEntity.this.ceilingSearchCooldownTicks = 35;
                  return this.targetCeiling != null;
               }
            }
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         if (!SpringbugEntity.this.isClingingToCeiling() && !SpringbugEntity.this.isLeapingToCeiling()) {
            LivingEntity target = SpringbugEntity.this.getTarget();
            boolean allowedTarget = target == null || SpringbugEntity.this.distanceToSqr(target) > 49.0D;
            return this.targetCeiling != null && allowedTarget && SpringbugEntity.this.canUseAmbush();
         } else {
            return true;
         }
      }

      public void start() {
         if (this.targetCeiling != null) {
            BlockPos ceiling = this.targetCeiling;
            if (SpringbugEntity.this.isAlignedBelowCeiling(ceiling) && (double)ceiling.getY() - SpringbugEntity.this.getY() <= (double)SpringbugEntity.this.directCeilingSearchHeight()) {
               SpringbugEntity.this.beginClinging();
            }
         }

      }

      public void stop() {
         if (SpringbugEntity.this.isClingingToCeiling()) {
            SpringbugEntity.this.stopClinging();
         } else if (SpringbugEntity.this.isLeapingToCeiling()) {
            SpringbugEntity.this.cancelLeap();
         }

         this.targetCeiling = null;
      }

      public void tick() {
         if (SpringbugEntity.this.isClingingToCeiling()) {
            LivingEntity target = SpringbugEntity.this.getTarget();
            if (target != null) {
               SpringbugEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
               if (SpringbugEntity.this.pounceCooldownTicks <= 0 && SpringbugEntity.this.distanceToSqr(target) <= 25.0D && SpringbugEntity.this.getSensing().hasLineOfSight(target)) {
                  SpringbugEntity.this.beginCeilingDrop(target);
               }
            }

         } else if (!SpringbugEntity.this.isLeapingToCeiling() && this.targetCeiling != null) {
            BlockPos ceiling = this.targetCeiling;
            SpringbugEntity.this.getLookControl().setLookAt((double)ceiling.getX() + 0.5D, (double)ceiling.getY() - 1.0D, (double)ceiling.getZ() + 0.5D, 20.0F, 20.0F);
            if (!SpringbugEntity.this.isUsableCeiling(ceiling)) {
               this.targetCeiling = null;
            } else {
               if (SpringbugEntity.this.isAlignedBelowCeiling(ceiling)) {
                  if (SpringbugEntity.this.onGround()) {
                     SpringbugEntity.this.beginLeapToCeiling(ceiling);
                  }
               } else {
                  boolean navDone = SpringbugEntity.this.getNavigation().isDone();
                  if (!navDone || SpringbugEntity.this.tickCount >= this.nextCeilingRetryTick) {
                     SpringbugEntity.this.getNavigation().moveTo((double)ceiling.getX() + 0.5D, SpringbugEntity.this.getY(), (double)ceiling.getZ() + 0.5D, 1.05D);
                     if (navDone) {
                        this.nextCeilingRetryTick = SpringbugEntity.this.tickCount + 20;
                     }
                  }
               }

            }
         }
      }
   }

   private final class PounceAttackGoal extends Goal {
      private PounceAttackGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         return target != null && target.isAlive() && SpringbugEntity.this.canUseAmbush() && SpringbugEntity.this.pounceCooldownTicks <= 0 && SpringbugEntity.this.preferPounceThisWindow && (SpringbugEntity.this.distanceToSqr(target) <= 9.0D || SpringbugEntity.this.getSensing().hasLineOfSight(target));
      }

      public boolean canContinueToUse() {
         return SpringbugEntity.this.isPouncing();
      }

      public void start() {
         LivingEntity target = SpringbugEntity.this.getTarget();
         if (target != null) {
            SpringbugEntity.this.beginPounce(target);
         }

      }
   }

   private final class WanderGoal extends RandomStrollGoal {
      private WanderGoal() {
         super(SpringbugEntity.this, 0.8D);
      }

      public boolean canUse() {
         return !SpringbugEntity.this.isClingingToCeiling() && !SpringbugEntity.this.isPouncing() && !SpringbugEntity.this.isLeapingToCeiling() && SpringbugEntity.this.getTarget() == null && super.canUse();
      }

      public boolean canContinueToUse() {
         return !SpringbugEntity.this.isClingingToCeiling() && !SpringbugEntity.this.isPouncing() && !SpringbugEntity.this.isLeapingToCeiling() && super.canContinueToUse();
      }
   }
}
