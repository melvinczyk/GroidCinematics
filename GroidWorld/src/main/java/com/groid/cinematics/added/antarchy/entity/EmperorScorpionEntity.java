package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.boss.EntityLinkedServerBossEvent;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.worldgen.thoraxis.ThoraxisUndersideManager;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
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

public class EmperorScorpionEntity extends Monster implements GeoEntity, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(EmperorScorpionEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HARDEN_PHASE = SynchedEntityData.defineId(EmperorScorpionEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(EmperorScorpionEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> ACTION_SERIAL = SynchedEntityData.defineId(EmperorScorpionEntity.class, EntityDataSerializers.INT);
   private static final int DEATH_ANIM_TICKS = 40;
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_WALK = 1;
   private static final int ANIM_CLAW_ATTACK = 2;
   private static final int ANIM_STING_ATTACK = 3;
   private static final int ANIM_DEATH = 4;
   private static final int ANIM_HARDEN_START = 5;
   private static final int ANIM_HARDEN_ACTIVE = 6;
   private static final int ANIM_HARDEN_END = 7;
   private static final int ANIM_PHASE_ROAR = 8;
   private static final int ANIM_HARDEN_CAST = 9;
   private static final double WALK_ANIM_SPEED_SQR = 0.001D;
   private static final double CLAW_LUNGE_SPEED = 0.12D;
   private static final double CLAW_LUNGE_LIFT = 0.02D;
   private static final double STING_LUNGE_SPEED = 0.08D;
   private static final double STING_LUNGE_LIFT = 0.01D;
   private static final double CLAW_REACH = 5.0D;
   private static final double STING_REACH = 6.0D;
   private static final double CLAW_HIT_REACH = 6.25D;
   private static final double STING_HIT_REACH = 7.5D;
   private static final double DIRECT_APPROACH_RANGE = 12.0D;
   private static final float DIRECT_APPROACH_TURN_RATE = 7.0F;
   private static final double DIRECT_APPROACH_SPEED_SCALE = 0.77D;
   private static final int DIRECT_APPROACH_BLOCKED_TICKS = 20;
   private static final float MELEE_TURN_RATE = 8.0F;
   private static final float MELEE_FACING_DEADBAND = 5.0F;
   private static final int ATTACK_COMMIT_LEAD_TICKS = 6;
   private static final double ATTACK_ARC_COS = -0.34D;
   private static final int ATTACK_RECOVERY_TICKS = 6;
   private static final int PHASE_TWO_ATTACK_RECOVERY_TICKS = 4;
   private static final double PHASE_TWO_ATTACK_COOLDOWN_MULTIPLIER = 0.8D;
   private static final double PHASE_TWO_HARDEN_COOLDOWN_MULTIPLIER = 0.7D;
   private static final int PHASE_TWO_EXTRA_SCORPIONS = 1;
   private static final int PHASE_TRANSITION_TICKS = 30;
   private static final int PHASE_TRANSITION_SHOVE_TICK = 18;
   private static final double PHASE_TRANSITION_SHOVE_RADIUS = 8.0D;
   private static final int PHASE_TRANSITION_SUMMONS = 2;
   private static final int PHASE_TRANSITION_HARDEN_COOLDOWN_TICKS = 600;
   private static final int HARDEN_CAST_WINDUP_TICKS = 20;
   private static final int HARDEN_CAST_CAPPED_TICKS = 30;
   private static final double HARDEN_CAST_MAX_RANGE = 32.0D;
   private static final double HARDEN_END_BURST_RADIUS = 7.0D;
   private static final float HARDEN_END_BURST_DAMAGE_FRACTION = 0.5F;
   private static final int VENOM_AIM_TICKS = 15;
   private static final int VENOM_LOCK_LEAD_TICKS = 8;
   private static final int VENOM_COOLDOWN_TICKS = 140;
   private static final int VENOM_PRESSURE_THRESHOLD_TICKS = 60;
   private static final int VENOM_PRESSURE_MAX_TICKS = 200;
   private static final double VENOM_ELEVATION_THRESHOLD = 3.0D;
   private static final double VENOM_MAX_RANGE = 32.0D;
   private static final float VENOM_SPEED = 1.4F;
   private static final double VENOM_GRAVITY = 0.03D;
   private static final double RANGE_FALLOFF_MAX_RATIO = 1.6666666666666667D;
   private static final int RANGE_FEEDBACK_INTERVAL_TICKS = 20;
   private static final float DIRECT_APPROACH_ALIGN_THRESHOLD = 45.0F;
   private static final int HARDEN_START_TICKS = 11;
   private static final int HARDEN_END_TICKS = 20;
   private static final int HARDEN_HEAL_INTERVAL_TICKS = 20;
   private static final float HARDEN_HEAL_AMOUNT = 2.0F;
   private static final int HARDEN_MIN_DURATION_TICKS = 100;
   private static final int HARDEN_MAX_DURATION_TICKS = 200;
   private static final double ENCOUNTER_HOME_RADIUS = 72.0D;
   private static final double ENCOUNTER_LEASH_RADIUS = 96.0D;
   private static final double HOME_REACHED_RADIUS = 9.0D;
   private static final double IDLE_HOME_DRIFT_RADIUS = 16.0D;
   private static final double RESET_PARTICIPANT_RADIUS = 32.0D;
   private static final int RESET_DELAY_TICKS = 240;
   private static final double HOME_RETURN_SPEED = 1.0D;
   private static final int HOME_REPATH_INTERVAL_TICKS = 20;
   private static final double NEARBY_SCORPION_CHECK_RADIUS = 32.0D;
   private static final int GLIMMER_XP_MULTIPLIER = 5;
   private static final int GLIMMER_EXTRA_SCORPIONS = 2;
   private static final int GLIMMER_PULSE_INTERVAL_TICKS = 40;
   private static final int GLIMMER_PULSE_TELEGRAPH_TICKS = 15;
   private static final double GLIMMER_PULSE_RADIUS = 6.0D;
   private static final float GLIMMER_PULSE_DAMAGE_FRACTION = 0.4F;
   private static final double GLIMMER_EFFECT_DURATION_MULTIPLIER = 1.5D;
   private static final double GLIMMER_ABANDON_RANGE = 48.0D;
   private static final int GLIMMER_ABANDON_TICKS = 600;
   private static final ResourceLocation GLIMMER_LOOT_TABLE = AntarchyPort.id("entities/emperor_scorpion_glimmer");
   private static final ResourceKey<Level> THORAXIS_KEY = ResourceKey.create(Registries.DIMENSION, AntarchyPort.id("thoraxis"));
   private static final ResourceKey<Biome> DREAM_DUNES = ResourceKey.create(Registries.BIOME, AntarchyPort.id("dream_dunes"));
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   // GROID: the brain's clips (EmperorScorpionBrain, docs/ANTARCHY_OVERHAUL.md), on their own controller
   private static final RawAnimation PIN_ANIM = RawAnimation.begin().thenPlay("pin");
   private static final RawAnimation SWEEP_L_ANIM = RawAnimation.begin().thenPlay("tail_sweep_l");
   private static final RawAnimation SWEEP_R_ANIM = RawAnimation.begin().thenPlay("tail_sweep_r");
   private static final RawAnimation BURROW_ANIM = RawAnimation.begin().thenPlay("burrow");
   private static final RawAnimation EMERGE_ANIM = RawAnimation.begin().thenPlay("emerge");
   private static final RawAnimation RIPOSTE_ANIM = RawAnimation.begin().thenPlay("snap");
   final EmperorScorpionBrain brain = new EmperorScorpionBrain(this);
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation CLAW_ATTACK_ANIM = RawAnimation.begin().thenPlay("snap");
   private static final RawAnimation STING_ATTACK_ANIM = RawAnimation.begin().thenPlay("sting");
   private static final RawAnimation HARDEN_START_ANIM = RawAnimation.begin().thenPlay("harden");
   private static final RawAnimation HARDEN_ACTIVE_ANIM = RawAnimation.begin().thenLoop("harden_state");
   private static final RawAnimation HARDEN_END_ANIM = RawAnimation.begin().thenPlay("end_of_harden_state");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlay("death");
   private static final RawAnimation PHASE_ROAR_ANIM = RawAnimation.begin().thenPlay("agro");
   private static final RawAnimation HARDEN_CAST_ANIM = RawAnimation.begin().thenLoop("agro");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int animatedActionSerial;
   private final ServerBossEvent bossEvent = new EntityLinkedServerBossEvent(this, this.getDisplayName(), BossBarColor.PURPLE, BossBarOverlay.PROGRESS);
   private int attackAnimTicks;
   private int clawCooldownTicks;
   private int stingCooldownTicks;
   private int hardenCooldownTicks = AntarchySettings.emperorScorpionHardenCooldownTicks();
   private int hardenCastTicks;
   private int hardenCastTotalTicks;
   private int hardenCastSpawnTicks;
   private int hardenStateTicks;
   private int hardenDurationTicks;
   private int hardenHealTicks;
   private int hardenSummonedScorpions;
   private int disengageTicks;
   private int homeRepathCooldown;
   private boolean attackDamageApplied;
   private EmperorScorpionEntity.AttackType currentAttack = EmperorScorpionEntity.AttackType.NONE;
   private EmperorScorpionEntity.HardenPhase hardenPhase = EmperorScorpionEntity.HardenPhase.NONE;
   private EmperorScorpionEntity.AttackType previousAttack = EmperorScorpionEntity.AttackType.NONE;
   private @Nullable BlockPos encounterHome;
   private @Nullable LivingEntity attackTarget;
   private final Set<UUID> summonedScorpionIds = new HashSet();
   private boolean hasTakenDamage;
   private int glimmerPulseTicks;
   private int glimmerAbandonTicks;
   private boolean phaseTwo;
   private int phaseTransitionTicks;
   private int attackRecoveryTicks;
   private int venomCooldownTicks;
   private int venomPressureTicks;
   private boolean venomAimLocked;
   private @Nullable Vec3 venomAimPoint;
   private int lastRangeFeedbackTick = -20;
   private boolean encounterActive;
   private boolean leashReturning;

   public EmperorScorpionEntity(EntityType<? extends EmperorScorpionEntity> entityType, Level level) {
      super(entityType, level);
      this.xpReward = AntarchySettings.emperorScorpionXpReward();
      this.bossEvent.setDarkenScreen(false);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.emperorScorpionHealth()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.emperorScorpionMovementSpeed()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.emperorScorpionAttackDamage()).add(Attributes.ARMOR, AntarchySettings.emperorScorpionArmor()).add(Attributes.ARMOR_TOUGHNESS, 10.0D).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.emperorScorpionKnockbackResistance()).add(Attributes.FOLLOW_RANGE, AntarchySettings.emperorScorpionFollowRange());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      double health = AntarchySettings.emperorScorpionHealth();
      if (this.isGlimmerEcho()) {
         health *= AntarchySettings.glimmerEmperorScorpionHealthMultiplier();
      }

      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, health);
      if (ThoraxisUndersideManager.isUndersideCeilingSpot(level, this.blockPosition(), this.getType())) {
         ThoraxisUndersideManager.applyUndersideInversion(this);
      }

      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(HARDEN_PHASE, EmperorScorpionEntity.HardenPhase.NONE.ordinal());
      this.entityData.define(GLIMMER_ECHO, false);
      this.entityData.define(ACTION_SERIAL, 0);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      boolean wasGlimmerEcho = this.isGlimmerEcho();
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      int baseXpReward = AntarchySettings.emperorScorpionXpReward();
      this.xpReward = glimmerEcho ? baseXpReward * 5 : baseXpReward;
      if (glimmerEcho || wasGlimmerEcho) {
         AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (attackDamage != null) {
            attackDamage.setBaseValue(AntarchySettings.emperorScorpionAttackDamage() * (double)this.glimmerEchoDamageMultiplier());
         }
      }

      this.bossEvent.setName(this.getDisplayName());
      this.bossEvent.setColor(glimmerEcho ? BossBarColor.BLUE : BossBarColor.PURPLE);
   }

   public float glimmerEchoDamageMultiplier() {
      return this.isGlimmerEcho() ? (float)AntarchySettings.glimmerEmperorScorpionDamageMultiplier() : 1.0F;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.emperor_scorpion.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? GLIMMER_LOOT_TABLE : super.getDefaultLootTable();
   }

   private int scaledCooldown(int ticks) {
      return !this.isGlimmerEcho() ? ticks : Math.max(10, (int)Math.round((double)ticks * AntarchySettings.glimmerEmperorScorpionCooldownMultiplier()));
   }

   private int maxSummonedScorpions() {
      return AntarchySettings.emperorScorpionMaxSummonedScorpions() + this.extraScorpions();
   }

   private int maxNearbyScorpions() {
      return AntarchySettings.emperorScorpionMaxNearbyScorpions() + this.extraScorpions();
   }

   private int extraScorpions() {
      return (this.isGlimmerEcho() ? 2 : 0) + (this.phaseTwo ? 1 : 0);
   }

   private int attackCooldown(int ticks) {
      return this.scaledCooldown(this.phaseTwo ? (int)Math.round((double)ticks * 0.8D) : ticks);
   }

   private int hardenCooldown() {
      int ticks = Math.max(1, AntarchySettings.emperorScorpionHardenCooldownTicks());
      return this.phaseTwo ? Math.max(1, (int)Math.round((double)ticks * 0.7D)) : ticks;
   }

   private boolean tickGlimmerAbandonment() {
      if (this.tickCount % 20 != 0) {
         return false;
      } else if (GlimmerEchoes.hasPlayerWithin(this, 48.0D)) {
         this.glimmerAbandonTicks = 0;
         return false;
      } else {
         this.glimmerAbandonTicks += 20;
         if (this.glimmerAbandonTicks < 600) {
            return false;
         } else {
            GlimmerEchoes.fadeAway(this);
            return true;
         }
      }
   }

   private void tickGlimmerPulse() {
      if (this.glimmerPulseTicks <= 0) {
         this.glimmerPulseTicks = 40;
      }

      --this.glimmerPulseTicks;
      Level progress$t = this.level();
      if (progress$t instanceof ServerLevel serverLevel) {
         if (this.glimmerPulseTicks > 0 && this.glimmerPulseTicks <= 15 && this.glimmerPulseTicks % 5 == 0) {
            double progress = 1.0D - (double)this.glimmerPulseTicks / 15.0D;
            GlimmerEchoes.ring(serverLevel, this.position(), 1.5D + 6.0D * progress, 32);
         }
      }

      if (this.glimmerPulseTicks == 0) {
         this.applyGlimmerPulse();
      }

   }

   private void applyGlimmerPulse() {
      Level damage = this.level();
      if (damage instanceof ServerLevel serverLevel) {
         float var9 = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4F;
         double rangeSqr = 36.0D;

         for(ServerPlayer player : serverLevel.players()) {
            if (player.isAlive() && !player.isSpectator() && !player.isCreative() && !(player.distanceToSqr(this) > rangeSqr) && player.hurt(AntarchyDamageSources.emperorScorpionSting(serverLevel, this), var9)) {
               Vec3 offset = player.position().subtract(this.position());
               Vec3 horizontal = new Vec3(offset.x, 0.0D, offset.z);
               if (horizontal.lengthSqr() > 1.0E-4D) {
                  horizontal = horizontal.normalize();
                  player.push(horizontal.x * 1.1D, 0.4D, horizontal.z * 1.1D);
                  player.hurtMarked = true;
               }
            }
         }

         GlimmerEchoes.ring(serverLevel, this.position(), 6.0D, 48);
         this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.6F);
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new EmperorScorpionEntity.EmperorScorpionCombatGoal());
      this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8D) {
         public boolean canUse() {
            return !EmperorScorpionEntity.this.encounterActive && super.canUse();
         }

         public boolean canContinueToUse() {
            return !EmperorScorpionEntity.this.encounterActive && super.canContinueToUse();
         }
      });
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (BossCombatUtil.isMagicWarded(this) && BossCombatUtil.isMagicBurstSource(source)) {
         amount *= 1.0F - (float)AntarchySettings.bossMagicWardReductionFraction();
      }

      if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.brain.under()) return false;     // GROID: under the ground
         if (this.isHardenedStateActive() || this.phaseTransitionTicks > 0) {
            this.playResistFeedback();
            if (this.isHardenedStateActive() && source.getEntity() instanceof LivingEntity attacker) this.brain.riposte(attacker);     // GROID: the shell bites back
            return false;
         }
         if (this.brain.exposed()) amount *= 1.5F;     // GROID: its claw shut on air, or its pin broken

         double fullRange = AntarchySettings.emperorScorpionDamageRange();
         float falloff = BossCombatUtil.damageRangeMultiplier(this, source, fullRange, fullRange * 1.6666666666666667D);
         if (falloff < 1.0F) {
            this.playResistFeedback();
            if (falloff <= 0.0F) {
               return false;
            }

            amount *= falloff;
         }
      }

      float preBrain = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (hurt) this.brain.hurt(source, Math.max(0.0F, preBrain - this.getHealth()));
      if (hurt) {
         this.hasTakenDamage = true;
         this.tryBeginPhaseTransition();
      }

      return hurt;
   }

   protected void actuallyHurt(DamageSource source, float amount) {
      float preHealth = this.getHealth();
      super.actuallyHurt(source, amount);
      if (!this.phaseTwo) {
         BossCombatUtil.clampHalfHealthCrossing(this, preHealth, source);
      }

   }

   public boolean isInvulnerableTo(DamageSource source) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.isInvulnerableTo(source);
      } else {
         return this.isHardenedStateActive() || this.phaseTransitionTicks > 0 || super.isInvulnerableTo(source);
      }
   }

   private void playResistFeedback() {
      if (this.tickCount - this.lastRangeFeedbackTick >= 20) {
         this.lastRangeFeedbackTick = this.tickCount;
         this.playSound(SoundEvents.SHIELD_BLOCK, 1.5F, 0.6F);
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var2;
            serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.ENCHANTED_HIT), this.getX(), this.getY() + (double)this.getBbHeight() * 0.6D, this.getZ(), 10, (double)this.getBbWidth() * 0.4D, (double)this.getBbHeight() * 0.3D, (double)this.getBbWidth() * 0.4D, 0.1D);
         }

      }
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) this.brain.clearAll();
      if (!this.level().isClientSide) {
         this.resetAttackState();
         this.setHardenPhase(EmperorScorpionEntity.HardenPhase.NONE);
         this.phaseTransitionTicks = 0;
         this.getNavigation().stop();
      }

      super.die(damageSource);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return !this.isGlimmerEcho() && !this.hasTakenDamage && this.tickCount >= AntarchySettings.emperorScorpionMinDespawnTicks() ? super.removeWhenFarAway(distanceToClosestPlayer) : false;
   }

   public void lavaHurt() {
   }

   public static boolean canSpawn(EntityType<EmperorScorpionEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         if (!level.getLevel().dimension().equals(THORAXIS_KEY)) {
            return false;
         } else if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
         } else if (ThoraxisUndersideManager.isUndersideCeilingSpawn(entityType, level, pos)) {
            return true;
         } else if (pos.getY() < 0 && level.getBiome(pos).is(DREAM_DUNES) && level.isEmptyBlock(pos)) {
            BlockState below = level.getBlockState(pos.below());
            return !below.is(Blocks.BEDROCK) && below.isFaceSturdy(level, pos.below(), Direction.UP);
         } else {
            return Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random);
         }
      } else {
         return true;
      }
   }

   public float maxUpStep() {
      return 1.5F;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.isDeadOrDying()) {
            this.bossEvent.setProgress(0.0F);
            this.updateAnimationState();
         } else {
            if (this.isGlimmerEcho()) {
               GlimmerEchoes.tickAmbient(this, 3, 4);
               if (this.tickGlimmerAbandonment()) {
                  return;
               }
            }

            this.tickEncounterState();
            this.brain.tick(this.getTarget());
            if (this.brain.busy()) this.brain.tickMove(this.getTarget());
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.bossEvent.setVisible(this.shouldShowBossBar());
            if (this.clawCooldownTicks > 0) {
               --this.clawCooldownTicks;
            }

            if (this.stingCooldownTicks > 0) {
               --this.stingCooldownTicks;
            }

            if (this.venomCooldownTicks > 0) {
               --this.venomCooldownTicks;
            }

            if (this.attackRecoveryTicks > 0) {
               --this.attackRecoveryTicks;
            }

            if (this.attackAnimTicks > 0) {
               this.tickActiveAttack();
               if (this.attackAnimTicks > 0 && --this.attackAnimTicks <= 0) {
                  this.resetAttackState();
                  this.attackRecoveryTicks = this.phaseTwo ? 4 : 6;
               }
            }

            this.tryBeginPhaseTransition();
            this.tickPhaseTransition();
            this.tickHardenState();
            this.updateAnimationState();
         }
      }
   }

   private void tryBeginPhaseTransition() {
      if (!this.level().isClientSide && !this.phaseTwo && !this.isDeadOrDying() && !(this.getHealth() > this.getMaxHealth() * 0.5F) && !this.isHardenedStateActive()) {
         this.phaseTwo = true;
         this.phaseTransitionTicks = 30;
         this.resetAttackState();
         this.attackRecoveryTicks = 0;
         this.setHardenPhase(EmperorScorpionEntity.HardenPhase.NONE);
         this.getNavigation().stop();
         this.setAggressive(false);
         this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 2.0F, 0.7F);
      }
   }

   private void tickPhaseTransition() {
      if (this.phaseTransitionTicks > 0) {
         this.haltHorizontalMovement();
         --this.phaseTransitionTicks;
         if (this.phaseTransitionTicks == 18) {
            this.applyPhaseTransitionShove();
         }

         if (this.phaseTransitionTicks == 0) {
            this.hardenCooldownTicks = Math.min(this.hardenCooldown(), 600);

            for(int i = 0; i < 2 && this.countOwnedNearbyScorpionMinions() < this.maxNearbyScorpions(); ++i) {
               this.summonScorpionMinion();
            }
         }

      }
   }

   private void applyPhaseTransitionShove() {
      Level rangeSqr = this.level();
      if (rangeSqr instanceof ServerLevel serverLevel) {
         double var6 = 64.0D;

         for(ServerPlayer player : serverLevel.players()) {
            if (player.isAlive() && !player.isSpectator() && !player.isCreative() && !(player.distanceToSqr(this) > var6) && this.hasLineOfSight(player)) {
               this.pushAway(player, 1.1D, 0.35D);
            }
         }

         this.sendRing(serverLevel, ParticleTypes.CRIT, 8.0D);
      }
   }

   private void pushAway(ServerPlayer player, double horizontalStrength, double lift) {
      Vec3 offset = player.position().subtract(this.position());
      Vec3 horizontal = new Vec3(offset.x, 0.0D, offset.z);
      if (horizontal.lengthSqr() > 1.0E-4D) {
         horizontal = horizontal.normalize();
         player.push(horizontal.x * horizontalStrength, lift, horizontal.z * horizontalStrength);
         player.hurtMarked = true;
      }

   }

   private void sendRing(ServerLevel serverLevel, ParticleOptions particle, double radius) {
      ParticleOptions resolved = GlimmerEchoes.particle(this, particle);

      for(int i = 0; i < 8; ++i) {
         double angle = (Math.PI * 2D) * (double)i / 8.0D;
         serverLevel.sendParticles(resolved, this.getX() + Math.cos(angle) * radius, this.getY() + 0.2D, this.getZ() + Math.sin(angle) * radius, 3, 0.6D, 0.05D, 0.6D, 0.0D);
      }

   }

   private void haltHorizontalMovement() {
      this.getNavigation().stop();
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 motion = GravityRotationUtil.vecWorldToPlayer(this.getDeltaMovement(), direction);
      this.setDeltaMovement(GravityRotationUtil.vecPlayerToWorld(0.0D, motion.y, 0.0D, direction));
   }

   private void faceTarget(LivingEntity target, float maxTurn) {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 localDelta = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(this.position()), direction);
      if (!(localDelta.x * localDelta.x + localDelta.z * localDelta.z < 1.0D)) {
         float targetYaw = (float)(Mth.atan2(localDelta.z, localDelta.x) * (180D / Math.PI)) - 90.0F;
         float currentYaw = this.getYRot();
         if (!(Math.abs(Mth.wrapDegrees(targetYaw - currentYaw)) <= 5.0F)) {
            float newYaw = this.approachYaw(currentYaw, targetYaw, maxTurn);
            this.setYRot(newYaw);
            this.setYHeadRot(newYaw);
            this.yBodyRot = newYaw;
            this.yBodyRotO = newYaw;
         }
      }
   }

   private boolean isInFrontArc(LivingEntity target) {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 localDelta = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(this.position()), direction);
      Vec3 horizontal = new Vec3(localDelta.x, 0.0D, localDelta.z);
      if (horizontal.lengthSqr() < 1.0E-4D) {
         return true;
      } else {
         return Vec3.directionFromRotation(0.0F, this.getYRot()).dot(horizontal.normalize()) >= -0.34D;
      }
   }

   public boolean doHurtTarget(Entity target) {
      boolean hurt = super.doHurtTarget(target);
      if (!hurt) {
         return false;
      } else {
         this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ATTACK.get(), 0.9F, 0.95F + this.random.nextFloat() * 0.08F);
         return true;
      }
   }

   private boolean doStingAttack(LivingEntity target) {
      Level weaknessDuration$t = this.level();
      boolean hurt;
      if (weaknessDuration$t instanceof ServerLevel serverLevel) {
         hurt = target.hurt(AntarchyDamageSources.emperorScorpionSting(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
      } else {
         hurt = target.hurt(this.damageSources().mobAttack(this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
      }

      if (!hurt) {
         return false;
      } else {
         int poisonDuration = this.level().getDifficulty() == Difficulty.HARD ? AntarchySettings.emperorScorpionPoisonTicks() * 2 : AntarchySettings.emperorScorpionPoisonTicks();
         int weaknessDuration = AntarchySettings.emperorScorpionWeaknessTicks();
         if (this.isGlimmerEcho()) {
            poisonDuration = (int)Math.round((double)poisonDuration * 1.5D);
            weaknessDuration = (int)Math.round((double)weaknessDuration * 1.5D);
         }

         target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonDuration, 1));
         target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weaknessDuration, 0));
         this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ATTACK.get(), 1.0F, 0.88F + this.random.nextFloat() * 0.08F);
         return true;
      }
   }

   private void beginAttack(LivingEntity target, EmperorScorpionEntity.AttackType attackType) {
      if (!this.isHardenSequenceActive() && this.phaseTransitionTicks <= 0) {
         this.attackTarget = target;
         this.currentAttack = attackType;
         this.previousAttack = attackType;
         this.attackAnimTicks = attackType.animTicks();
         this.attackDamageApplied = false;
         this.venomAimLocked = false;
         this.venomAimPoint = null;
         this.getNavigation().stop();
         if (attackType == EmperorScorpionEntity.AttackType.CLAW) {
            this.clawCooldownTicks = this.attackCooldown(AntarchySettings.emperorScorpionClawCooldownTicks());
            this.commitLunge(target, 0.12D, 0.02D);
         } else if (attackType == EmperorScorpionEntity.AttackType.STING) {
            this.stingCooldownTicks = this.attackCooldown(AntarchySettings.emperorScorpionStingCooldownTicks());
            this.commitLunge(target, 0.08D, 0.01D);
         } else if (attackType == EmperorScorpionEntity.AttackType.VENOM) {
            this.venomCooldownTicks = this.attackCooldown(140);
            this.venomPressureTicks = 0;
            this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 1.4F, 1.2F);
         }

      }
   }

   private void tickActiveAttack() {
      LivingEntity target = this.attackTarget;
      if (target != null && target.isAlive() && !this.isHardenSequenceActive() && this.phaseTransitionTicks <= 0) {
         if (this.currentAttack == EmperorScorpionEntity.AttackType.VENOM) {
            this.tickVenomAttack(target);
         } else {
            if (this.attackAnimTicks > this.currentAttack.hitTick() + 6) {
               this.faceTarget(target, 8.0F);
            }

            if (!this.attackDamageApplied && this.attackAnimTicks == this.currentAttack.hitTick() && this.canHitAttackTarget(target, this.currentAttack)) {
               this.attackDamageApplied = true;
               if (this.currentAttack == EmperorScorpionEntity.AttackType.STING) {
                  this.doStingAttack(target);
               } else {
                  this.doHurtTarget(target);
               }
            }

         }
      } else {
         this.resetAttackState();
      }
   }

   private void tickVenomAttack(LivingEntity target) {
      this.haltHorizontalMovement();
      int hitTick = EmperorScorpionEntity.AttackType.VENOM.hitTick();
      if (!this.venomAimLocked) {
         this.faceTarget(target, 8.0F);
         if (this.attackAnimTicks <= hitTick + 8) {
            this.venomAimLocked = true;
            this.venomAimPoint = target.getEyePosition();
         }
      }

      Level origin = this.level();
      if (origin instanceof ServerLevel serverLevel) {
         Vec3 var9 = this.venomOrigin();
         if (this.attackAnimTicks % 3 == 0) {
            serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.ITEM_SLIME), var9.x, var9.y, var9.z, 6, 0.4D, 0.4D, 0.4D, 0.02D);
         }

         Vec3 aimPoint = this.venomAimPoint;
         if (aimPoint != null) {
            if (this.attackAnimTicks == hitTick + 8) {
               Vec3 step = aimPoint.subtract(var9).scale(0.08333333333333333D);

               for(int i = 1; i <= 12; ++i) {
                  Vec3 point = var9.add(step.scale((double)i));
                  serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.ITEM_SLIME), point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (!this.attackDamageApplied && this.attackAnimTicks == hitTick) {
               this.attackDamageApplied = true;
               this.fireVenom(serverLevel, var9, aimPoint);
            }

         }
      }
   }

   private Vec3 venomOrigin() {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 up = GravityRotationUtil.vecPlayerToWorld(0.0D, (double)this.getBbHeight() + 0.4D, 0.0D, direction);
      return this.position().add(up);
   }

   private void fireVenom(ServerLevel serverLevel, Vec3 origin, Vec3 aimPoint) {
      EntityType<SpitBugProjectileEntity> projectileType = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(AntarchyPort.id("spit_bug_projectile")).orElse(null);
      if (projectileType != null) {
         SpitBugProjectileEntity projectile = new SpitBugProjectileEntity(projectileType, this, serverLevel);
         double flightTicks = aimPoint.distanceTo(origin) / (double)1.4F;
         Vec3 direction = aimPoint.add(0.0D, 0.015D * flightTicks * flightTicks, 0.0D).subtract(origin).normalize();
         projectile.setDirectHitDamage(8.0F * this.glimmerEchoDamageMultiplier());
         projectile.setPos(origin.x, origin.y, origin.z);
         projectile.shoot(direction.x, direction.y, direction.z, 1.4F, 0.0F);
         serverLevel.addFreshEntity(projectile);
         this.brain.venomFired(origin, aimPoint);     // GROID: a pool where it lands
         this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ATTACK.get(), 1.2F, 0.75F + this.random.nextFloat() * 0.08F);
      }
   }

   private boolean canHitAttackTarget(LivingEntity target, EmperorScorpionEntity.AttackType attackType) {
      if (target.isAlive() && this.isInFrontArc(target) && this.hasLineOfSight(target)) {
         double reach = attackType == EmperorScorpionEntity.AttackType.STING ? 7.5D : 6.25D;
         return this.distanceToSqr(target) <= reach * reach;
      } else {
         return false;
      }
   }

   private void resetAttackState() {
      this.attackAnimTicks = 0;
      this.attackDamageApplied = false;
      this.currentAttack = EmperorScorpionEntity.AttackType.NONE;
      this.attackTarget = null;
      this.venomAimLocked = false;
      this.venomAimPoint = null;
   }

   private float approachYaw(float current, float target, float maxDeltaPerTick) {
      float delta = Mth.wrapDegrees(target - current);
      delta = Math.max(-maxDeltaPerTick, Math.min(maxDeltaPerTick, delta));
      return current + delta;
   }

   private void tickHardenState() {
      if (this.phaseTransitionTicks <= 0) {
         if (this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.NONE) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
               if (this.hardenCooldownTicks > 0) {
                  --this.hardenCooldownTicks;
               } else {
                  if (!this.isAttackLocked() && this.distanceToSqr(target) <= 1024.0D) {
                     this.beginHardenCast();
                  }

               }
            }
         } else {
            this.getNavigation().stop();
            this.setSpeed(0.0F);
            this.setZza(0.0F);
            switch (this.getHardenPhase()) {
               case CASTING:
                  int elapsed = this.hardenCastTotalTicks - this.hardenCastTicks;
                  boolean atCap = this.countOwnedNearbyScorpionMinions() >= this.maxNearbyScorpions();
                  if (atCap && elapsed >= 30) {
                     this.beginHardening();
                     return;
                  }

                  if (elapsed >= 20 && (elapsed - 20) % this.hardenCastSpawnTicks == 0 && this.hardenSummonedScorpions < this.maxSummonedScorpions() && !atCap) {
                     if (this.summonScorpionMinion()) {
                        ++this.hardenSummonedScorpions;
                     }

                     if (this.hardenSummonedScorpions >= this.maxSummonedScorpions()) {
                        this.beginHardening();
                        return;
                     }
                  }

                  if (--this.hardenCastTicks <= 0) {
                     this.beginHardening();
                  }
                  break;
               case START:
                  if (--this.hardenStateTicks <= 0) {
                     this.beginHardened();
                  }
                  break;
               case ACTIVE:
                  GravityDirection direction$t = GravityApi.getGravityDirection(this);
                  Vec3 motion$t = GravityRotationUtil.vecWorldToPlayer(this.getDeltaMovement(), direction$t);
                  this.setDeltaMovement(GravityRotationUtil.vecPlayerToWorld(0.0D, motion$t.y, 0.0D, direction$t));
                  if (--this.hardenDurationTicks <= 0) {
                     this.beginHardeningEnd();
                     return;
                  }

                  if (--this.hardenHealTicks <= 0) {
                     this.hardenHealTicks = 20;
                     this.heal(2.0F);
                  }

                  if (this.isGlimmerEcho()) {
                     this.tickGlimmerPulse();
                  }
                  break;
               case END:
                  GravityDirection direction = GravityApi.getGravityDirection(this);
                  Vec3 motion = GravityRotationUtil.vecWorldToPlayer(this.getDeltaMovement(), direction);
                  this.setDeltaMovement(GravityRotationUtil.vecPlayerToWorld(0.0D, motion.y, 0.0D, direction));
                  this.tickHardenEndBurst();
                  if (--this.hardenStateTicks <= 0) {
                     this.setHardenPhase(EmperorScorpionEntity.HardenPhase.NONE);
                     this.hardenCooldownTicks = this.hardenCooldown();
                  }
            }

         }
      }
   }

   private void tickHardenEndBurst() {
      if (this.phaseTwo) {
         Level damage$t = this.level();
         if (damage$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)damage$t;
            if (this.hardenStateTicks > 1 && this.hardenStateTicks % 5 == 0) {
               double progress = 1.0D - (double)this.hardenStateTicks / 20.0D;
               this.sendRing(serverLevel, ParticleTypes.CRIT, 1.5D + 5.5D * progress);
            }

            if (this.hardenStateTicks != 1) {
               return;
            }

            float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
            double rangeSqr = 49.0D;

            for(ServerPlayer player : serverLevel.players()) {
               if (player.isAlive() && !player.isSpectator() && !player.isCreative() && !(player.distanceToSqr(this) > rangeSqr) && this.hasLineOfSight(player) && player.hurt(AntarchyDamageSources.emperorScorpionSting(serverLevel, this), damage)) {
                  this.pushAway(player, 1.1D, 0.4D);
               }
            }

            this.sendRing(serverLevel, ParticleTypes.CRIT, 7.0D);
            this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ATTACK.get(), 1.6F, 0.6F);
            return;
         }
      }

   }

   private void beginHardenCast() {
      this.setHardenPhase(EmperorScorpionEntity.HardenPhase.CASTING);
      this.hardenCastTotalTicks = Math.max(21, AntarchySettings.emperorScorpionSummonIntervalTicks());
      this.hardenCastTicks = this.hardenCastTotalTicks;
      this.hardenCastSpawnTicks = Math.max(1, (this.hardenCastTotalTicks - 20) / Math.max(1, this.maxSummonedScorpions()));
      this.hardenStateTicks = 0;
      this.hardenDurationTicks = 0;
      this.hardenHealTicks = 0;
      this.hardenSummonedScorpions = 0;
      this.resetAttackState();
      this.previousAttack = EmperorScorpionEntity.AttackType.NONE;
      this.getNavigation().stop();
      this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 1.5F, 0.75F);
   }

   private void beginHardening() {
      this.setHardenPhase(EmperorScorpionEntity.HardenPhase.START);
      this.hardenStateTicks = 11;
      this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.05F);
      this.setAggressive(false);
   }

   private void beginHardened() {
      this.setHardenPhase(EmperorScorpionEntity.HardenPhase.ACTIVE);
      this.hardenDurationTicks = 100 + this.random.nextInt(101);
      this.hardenHealTicks = 20;
      this.glimmerPulseTicks = 40;
   }

   private void beginHardeningEnd() {
      this.setHardenPhase(EmperorScorpionEntity.HardenPhase.END);
      this.hardenStateTicks = 20;
      this.setAggressive(false);
   }

   private int countOwnedNearbyScorpionMinions() {
      UUID ownerId = this.getUUID();
      return this.level().getEntitiesOfClass(ScorpionEntity.class, this.getBoundingBox().inflate(32.0D), (scorpion) -> scorpion.isAlive() && scorpion.isSummonedFor(ownerId)).size();
   }

   private boolean summonScorpionMinion() {
      Level scorpion$t = this.level();
      if (scorpion$t instanceof ServerLevel serverLevel) {
         ScorpionEntity scorpion = (ScorpionEntity)((EntityType)AntarchyObjects.SCORPION.get()).create(serverLevel);
         if (scorpion == null) {
            return false;
         } else {
            BlockPos spawnPos = this.findSummonSpawnPos(scorpion);
            if (spawnPos == null) {
               scorpion.discard();
               return false;
            } else {
               Vec3 spawnCenter = Vec3.atCenterOf(spawnPos);
               scorpion.moveTo(spawnCenter.x, spawnCenter.y, spawnCenter.z, this.random.nextFloat() * 360.0F, 0.0F);
               GlimmerEchoes.markSummon(this, scorpion);
               scorpion.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
               scorpion.setPersistenceRequired();
               scorpion.setSummonOwner(this.getUUID());
               LivingEntity target = this.getTarget();
               if (target != null) {
                  scorpion.setTarget(target);
               }

               serverLevel.addFreshEntity(scorpion);
               this.summonedScorpionIds.add(scorpion.getUUID());
               serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.POOF), spawnCenter.x, spawnCenter.y, spawnCenter.z, 12, 0.5D, 0.3D, 0.5D, 0.02D);
               this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 0.8F, 1.3F);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void commitLunge(LivingEntity target, double horizontalSpeed, double verticalSpeed) {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      Vec3 localLunge = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(this.position()), direction);
      Vec3 horizontal = new Vec3(localLunge.x, 0.0D, localLunge.z);
      if (!(horizontal.lengthSqr() < 1.0E-4D)) {
         horizontal = horizontal.normalize().scale(horizontalSpeed);
         Vec3 localImpulse = new Vec3(horizontal.x, verticalSpeed, horizontal.z);
         Vec3 worldImpulse = GravityRotationUtil.vecPlayerToWorld(localImpulse, direction);
         this.setDeltaMovement(this.getDeltaMovement().add(worldImpulse.x, worldImpulse.y, worldImpulse.z));
         this.hasImpulse = true;
      }
   }

   private @Nullable BlockPos findSummonSpawnPos(ScorpionEntity scorpion) {
      GravityDirection direction = GravityApi.getGravityDirection(this);
      LivingEntity target = this.getTarget();
      Vec3[] anchors = target != null ? new Vec3[]{target.position(), this.position()} : new Vec3[]{this.position()};

      for(Vec3 anchor : anchors) {
         for(int attempt = 0; attempt < 4; ++attempt) {
            Vec3 localRing = Vec3.directionFromRotation(0.0F, this.random.nextFloat() * 360.0F).scale(2.75D + this.random.nextDouble() * 1.75D);
            BlockPos found = this.findSummonFloor(scorpion, anchor.add(GravityRotationUtil.vecPlayerToWorld(localRing, direction)));
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   private @Nullable BlockPos findSummonFloor(ScorpionEntity scorpion, Vec3 center) {
      BlockPos base = BlockPos.containing(center);
      if (!this.level().hasChunkAt(base)) {
         return null;
      } else {
         Direction gravityDown = GravityRotationUtil.getGravityDownDirection(this);
         Direction gravityUp = gravityDown.getOpposite();

         for(int step = -2; step <= 2; ++step) {
            BlockPos candidate = base.relative(gravityUp, step);
            BlockPos support = candidate.relative(gravityDown);
            if (this.level().isEmptyBlock(candidate) && this.level().isEmptyBlock(candidate.relative(gravityUp)) && this.level().getBlockState(support).isFaceSturdy(this.level(), support, gravityUp)) {
               Vec3 candidateCenter = Vec3.atCenterOf(candidate);
               if (this.level().noCollision(scorpion, scorpion.getType().getAABB(candidateCenter.x, candidateCenter.y, candidateCenter.z))) {
                  return candidate;
               }
            }
         }

         return null;
      }
   }

   // ---- GROID: the brain's hands (EmperorScorpionBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   private boolean brainFree() {
      return this.attackAnimTicks <= 0 && !this.isActionBlocked() && this.attackRecoveryTicks <= 0;
   }

   boolean brainCanSnap(@Nullable LivingEntity t) {
      return t != null && this.brainFree() && this.clawCooldownTicks <= 0 && this.distanceToSqr(t) <= 25.0D && this.isInFrontArc(t) && this.hasLineOfSight(t);
   }

   void brainSnap(@Nullable LivingEntity t) {
      if (t != null) this.beginAttack(t, EmperorScorpionEntity.AttackType.CLAW);
   }

   boolean brainCanSting(@Nullable LivingEntity t) {
      return t != null && this.brainFree() && this.stingCooldownTicks <= 0 && this.distanceToSqr(t) <= 36.0D && this.isInFrontArc(t) && this.hasLineOfSight(t);
   }

   void brainSting(@Nullable LivingEntity t) {
      if (t != null) this.beginAttack(t, EmperorScorpionEntity.AttackType.STING);
   }

   boolean brainCanVenom(@Nullable LivingEntity t) {
      return t != null && this.brainFree() && this.venomCooldownTicks <= 0 && this.distanceToSqr(t) >= 25.0D && this.distanceToSqr(t) <= 1024.0D && this.hasLineOfSight(t);
   }

   void brainVenom(@Nullable LivingEntity t) {
      if (t != null) {
         this.haltHorizontalMovement();
         this.beginAttack(t, EmperorScorpionEntity.AttackType.VENOM);
      }
   }

   boolean brainUnreachable() {
      return this.venomPressureTicks >= 40;
   }

   boolean brainInFront(LivingEntity t) {
      return this.isInFrontArc(t);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   void brainStop() {
      this.haltHorizontalMovement();
      this.getNavigation().stop();
   }

   void brainYaw(float yaw) {
      this.setYRot(yaw);
      this.setYHeadRot(yaw);
      this.yBodyRot = yaw;
      this.yBodyRotO = yaw;
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && e.isAlive() && this.canAttack(e) && !(e instanceof ScorpionEntity) && !(e instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator()));
   }

   DamageSource brainDamage() {
      return this.damageSources().mobAttack(this);
   }

   DamageSource brainStingDamage() {
      return AntarchyDamageSources.emperorScorpionSting((ServerLevel)this.level(), this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   void brainKnock(LivingEntity v, double h, double up) {
      Vec3 d = v.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
      if (d.lengthSqr() < 1.0E-4D) d = new Vec3(0.0D, 0.0D, 1.0D);
      v.setDeltaMovement(d.normalize().scale(h).add(0.0D, up, 0.0D));
      v.hurtMarked = true;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "main", 3, this::mainController)});
      controllers.add(new AnimationController<>(this, "brain_action", 3, state -> PlayState.STOP).triggerableAnim("pin", PIN_ANIM).triggerableAnim("tail_sweep_l", SWEEP_L_ANIM)
            .triggerableAnim("tail_sweep_r", SWEEP_R_ANIM).triggerableAnim("burrow", BURROW_ANIM).triggerableAnim("emerge", EMERGE_ANIM).triggerableAnim("snap", RIPOSTE_ANIM));
   }

   private PlayState mainController(AnimationState<EmperorScorpionEntity> state) {
      int actionSerial = this.entityData.get(ACTION_SERIAL);
      if (actionSerial != this.animatedActionSerial) {
         this.animatedActionSerial = actionSerial;
         state.getController().forceAnimationReset();
      }

      PlayState var10000;
      switch (this.getAnimationState()) {
         case 1:
            var10000 = state.setAndContinue(WALK_ANIM);
            break;
         case 2:
            var10000 = state.setAndContinue(CLAW_ATTACK_ANIM);
            break;
         case 3:
            var10000 = state.setAndContinue(STING_ATTACK_ANIM);
            break;
         case 4:
            var10000 = state.setAndContinue(DEATH_ANIM);
            break;
         case 5:
            var10000 = state.setAndContinue(HARDEN_START_ANIM);
            break;
         case 6:
            var10000 = state.setAndContinue(HARDEN_ACTIVE_ANIM);
            break;
         case 7:
            var10000 = state.setAndContinue(HARDEN_END_ANIM);
            break;
         case 8:
            var10000 = state.setAndContinue(PHASE_ROAR_ANIM);
            break;
         case 9:
            var10000 = state.setAndContinue(HARDEN_CAST_ANIM);
            break;
         default:
            var10000 = state.setAndContinue(IDLE_ANIM);
      }

      return var10000;
   }

   private int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private EmperorScorpionEntity.HardenPhase getHardenPhase() {
      EmperorScorpionEntity.HardenPhase[] phases = EmperorScorpionEntity.HardenPhase.values();
      int phaseOrdinal = this.entityData.get(HARDEN_PHASE);
      return phaseOrdinal >= 0 && phaseOrdinal < phases.length ? phases[phaseOrdinal] : EmperorScorpionEntity.HardenPhase.NONE;
   }

   public int getHardenPhaseIndex() {
      return this.entityData.get(HARDEN_PHASE);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
         if (animationState != 0 && animationState != 1) {
            this.entityData.set(ACTION_SERIAL, this.entityData.get(ACTION_SERIAL) + 1);
         }
      }

   }

   private void setHardenPhase(EmperorScorpionEntity.HardenPhase phase) {
      this.hardenPhase = phase;
      this.entityData.set(HARDEN_PHASE, phase.ordinal());
   }

   private void updateAnimationState() {
      if (this.isDeadOrDying()) {
         this.setAnimationState(4);
      } else if (this.phaseTransitionTicks > 0) {
         this.setAnimationState(8);
      } else {
         EmperorScorpionEntity.HardenPhase currentHardenPhase = this.getHardenPhase();
         if (currentHardenPhase == EmperorScorpionEntity.HardenPhase.START) {
            this.setAnimationState(5);
         } else if (currentHardenPhase == EmperorScorpionEntity.HardenPhase.ACTIVE) {
            this.setAnimationState(6);
         } else if (currentHardenPhase == EmperorScorpionEntity.HardenPhase.END) {
            this.setAnimationState(7);
         } else if (currentHardenPhase == EmperorScorpionEntity.HardenPhase.CASTING) {
            this.setAnimationState(9);
         } else if (this.attackAnimTicks <= 0) {
            if (this.getDeltaMovement().horizontalDistanceSqr() > 0.001D) {
               this.setAnimationState(1);
            } else {
               this.setAnimationState(0);
            }
         } else {
            if (this.currentAttack == EmperorScorpionEntity.AttackType.VENOM && this.attackAnimTicks > AntarchySettings.emperorScorpionStingAnimTicks()) {
               this.setAnimationState(0);
            } else {
               this.setAnimationState(this.currentAttack == EmperorScorpionEntity.AttackType.CLAW ? 2 : 3);
            }

         }
      }
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime >= 40 && !this.level().isClientSide && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_HURT.get();
   }

   protected float getSoundVolume() {
      return 0.8F;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("HardenPhase", this.hardenPhase.ordinal());
      tag.putInt("HardenCooldownTicks", this.hardenCooldownTicks);
      tag.putInt("HardenCastTicks", this.hardenCastTicks);
      tag.putInt("HardenCastSpawnTicks", this.hardenCastSpawnTicks);
      tag.putInt("HardenStateTicks", this.hardenStateTicks);
      tag.putInt("HardenDurationTicks", this.hardenDurationTicks);
      tag.putInt("HardenHealTicks", this.hardenHealTicks);
      tag.putInt("HardenSummonedScorpions", this.hardenSummonedScorpions);
      tag.putBoolean("HasTakenDamage", this.hasTakenDamage);
      tag.putBoolean("PhaseTwo", this.phaseTwo);
      tag.putInt("PhaseTransitionTicks", this.phaseTransitionTicks);
      tag.putBoolean("EncounterActive", this.encounterActive);
      tag.putBoolean("LeashReturning", this.leashReturning);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.encounterHome != null) {
         tag.putInt("EncounterHomeX", this.encounterHome.getX());
         tag.putInt("EncounterHomeY", this.encounterHome.getY());
         tag.putInt("EncounterHomeZ", this.encounterHome.getZ());
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      if (tag.contains("HardenPhase")) {
         int phaseOrdinal = tag.getInt("HardenPhase");
         EmperorScorpionEntity.HardenPhase[] phases = EmperorScorpionEntity.HardenPhase.values();
         this.setHardenPhase(phaseOrdinal >= 0 && phaseOrdinal < phases.length ? phases[phaseOrdinal] : EmperorScorpionEntity.HardenPhase.NONE);
      }

      if (tag.contains("HardenCooldownTicks")) {
         this.hardenCooldownTicks = Math.min(tag.getInt("HardenCooldownTicks"), Math.max(1, AntarchySettings.emperorScorpionHardenCooldownTicks()));
      }

      if (tag.contains("HardenCastTicks")) {
         this.hardenCastTicks = tag.getInt("HardenCastTicks");
      }

      if (tag.contains("HardenCastSpawnTicks")) {
         this.hardenCastSpawnTicks = tag.getInt("HardenCastSpawnTicks");
      }

      if (tag.contains("HardenStateTicks")) {
         this.hardenStateTicks = tag.getInt("HardenStateTicks");
      }

      if (tag.contains("HardenDurationTicks")) {
         this.hardenDurationTicks = tag.getInt("HardenDurationTicks");
      }

      if (tag.contains("HardenHealTicks")) {
         this.hardenHealTicks = tag.getInt("HardenHealTicks");
      }

      if (tag.contains("HardenSummonedScorpions")) {
         this.hardenSummonedScorpions = tag.getInt("HardenSummonedScorpions");
      }

      if (tag.contains("HasTakenDamage")) {
         this.hasTakenDamage = tag.getBoolean("HasTakenDamage");
      }

      if (tag.contains("EncounterHomeX") && tag.contains("EncounterHomeY") && tag.contains("EncounterHomeZ")) {
         this.encounterHome = new BlockPos(tag.getInt("EncounterHomeX"), tag.getInt("EncounterHomeY"), tag.getInt("EncounterHomeZ"));
      }

      this.phaseTwo = tag.getBoolean("PhaseTwo");
      this.phaseTransitionTicks = Math.max(0, Math.min(30, tag.getInt("PhaseTransitionTicks")));
      this.encounterActive = tag.contains("EncounterActive") ? tag.getBoolean("EncounterActive") : this.getHealth() < this.getMaxHealth();
      this.leashReturning = tag.getBoolean("LeashReturning");
      this.resetAttackState();
      this.attackRecoveryTicks = 0;
      this.venomPressureTicks = 0;
      if (this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.CASTING) {
         this.setHardenPhase(EmperorScorpionEntity.HardenPhase.NONE);
      }

      this.disengageTicks = 0;
      this.summonedScorpionIds.clear();
   }

   public void setCustomName(@Nullable Component name) {
      super.setCustomName(name);
      this.bossEvent.setName(this.getDisplayName());
   }

   public void startSeenByPlayer(ServerPlayer serverPlayer) {
      super.startSeenByPlayer(serverPlayer);
      this.bossEvent.addPlayer(serverPlayer);
   }

   public void stopSeenByPlayer(ServerPlayer serverPlayer) {
      super.stopSeenByPlayer(serverPlayer);
      this.bossEvent.removePlayer(serverPlayer);
   }

   public void remove(Entity.RemovalReason reason) {
      if (!this.level().isClientSide) this.brain.clearAll();
      if (!this.level().isClientSide) {
         this.discardOwnedScorpions();
      }

      super.remove(reason);
      this.bossEvent.removeAllPlayers();
   }

   private boolean isAttackLocked() {
      return this.attackAnimTicks > 0 || this.brain.busy();
   }

   private void tickEncounterState() {
      if (this.encounterHome == null) {
         this.encounterHome = this.blockPosition();
      }

      LivingEntity target = this.getTarget();
      if (this.leashReturning || !this.isValidEncounterTarget(target)) {
         if (target != null) {
            this.setTarget((LivingEntity)null);
         }

         target = null;
      }

      if (target != null) {
         this.encounterActive = true;
         this.disengageTicks = 0;
         this.homeRepathCooldown = 0;
         if (this.isOutsideLeashRadius() && !this.isAttackLocked() && !this.isActionBlocked()) {
            this.leashReturning = true;
            this.setTarget((LivingEntity)null);
            this.getNavigation().stop();
            this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 1.5F, 0.8F);
         }

      } else if (!this.isAttackLocked() && !this.isActionBlocked()) {
         if (!this.encounterActive) {
            this.disengageTicks = 0;
            if (this.distanceToSqr(Vec3.atCenterOf(this.encounterHome)) > 256.0D) {
               this.navigateHome();
            }

         } else {
            boolean atHome = this.isAtEncounterHome();
            if (!atHome) {
               this.navigateHome();
            }

            if (!this.leashReturning && this.hasResetBlockingPlayerNearby()) {
               this.disengageTicks = 0;
            } else {
               ++this.disengageTicks;
               if (this.disengageTicks >= 240 || this.leashReturning && atHome) {
                  this.resetEncounter(true);
               }

            }
         }
      }
   }

   public boolean canAttack(LivingEntity target) {
      return !this.leashReturning && this.isValidEncounterTarget(target) && super.canAttack(target);
   }

   private boolean hasResetBlockingPlayerNearby() {
      double rangeSqr = 1024.0D;

      for(Player player : this.level().players()) {
         if (player.isAlive() && !player.isSpectator() && !player.isCreative() && player.distanceToSqr(this) <= rangeSqr) {
            return true;
         }
      }

      return false;
   }

   private boolean isValidEncounterTarget(@Nullable LivingEntity target) {
      if (target != null && target.isAlive() && target.level().equals(this.level())) {
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         if (this.encounterHome == null) {
            return true;
         } else {
            return target.distanceToSqr(Vec3.atCenterOf(this.encounterHome)) <= 9216.0D;
         }
      } else {
         return false;
      }
   }

   private boolean shouldShowBossBar() {
      return this.getTarget() != null || this.isAttackLocked() || this.isHardenSequenceActive() || this.phaseTransitionTicks > 0 || this.encounterActive;
   }

   private boolean isAtEncounterHome() {
      if (this.encounterHome == null) {
         return true;
      } else {
         return this.distanceToSqr(Vec3.atCenterOf(this.encounterHome)) <= 9.0D;
      }
   }

   private boolean isOutsideLeashRadius() {
      if (this.encounterHome == null) {
         return false;
      } else {
         return this.distanceToSqr(Vec3.atCenterOf(this.encounterHome)) > 9216.0D;
      }
   }

   private void navigateHome() {
      if (this.encounterHome != null) {
         Vec3 homeCenter = Vec3.atCenterOf(this.encounterHome);
         if (this.homeRepathCooldown > 0) {
            --this.homeRepathCooldown;
         } else {
            this.homeRepathCooldown = 20;
            this.getNavigation().moveTo(homeCenter.x, homeCenter.y, homeCenter.z, 1.0D);
         }
      }
   }

   private void resetEncounter(boolean restoreHealth) {
      this.resetAttackState();
      this.getNavigation().stop();
      this.setTarget((LivingEntity)null);
      this.setAggressive(false);
      this.setHardenPhase(EmperorScorpionEntity.HardenPhase.NONE);
      this.hardenCastTicks = 0;
      this.hardenCastTotalTicks = 0;
      this.hardenCastSpawnTicks = 0;
      this.hardenStateTicks = 0;
      this.hardenDurationTicks = 0;
      this.hardenHealTicks = 0;
      this.hardenSummonedScorpions = 0;
      this.disengageTicks = 0;
      this.previousAttack = EmperorScorpionEntity.AttackType.NONE;
      this.phaseTwo = false;
      this.phaseTransitionTicks = 0;
      this.attackRecoveryTicks = 0;
      this.venomCooldownTicks = 0;
      this.venomPressureTicks = 0;
      this.encounterActive = false;
      this.leashReturning = false;
      this.hasTakenDamage = false;
      this.hardenCooldownTicks = this.hardenCooldown();
      this.playReturnEffects();
      if (restoreHealth) {
         this.setHealth(this.getMaxHealth());
      }

      this.discardOwnedScorpions();
      if (this.encounterHome != null && !this.isAtEncounterHome()) {
         Vec3 homeCenter = Vec3.atCenterOf(this.encounterHome);
         this.moveTo(homeCenter.x, homeCenter.y, homeCenter.z, this.getYRot(), this.getXRot());
         this.setDeltaMovement(Vec3.ZERO);
         this.playReturnEffects();
      }

   }

   private void playReturnEffects() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.HAPPY_VILLAGER), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 30, (double)this.getBbWidth() * 0.4D, (double)this.getBbHeight() * 0.4D, (double)this.getBbWidth() * 0.4D, 0.02D);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.POOF), this.getX(), this.getY() + 0.5D, this.getZ(), 30, (double)this.getBbWidth() * 0.4D, 0.3D, (double)this.getBbWidth() * 0.4D, 0.03D);
      }

      this.playSound((SoundEvent)AntarchySoundEvents.EMPEROR_SCORPION_ROAR.get(), 1.5F, 0.6F);
   }

   private void discardOwnedScorpions() {
      Level ownerId = this.level();
      if (ownerId instanceof ServerLevel serverLevel) {
         UUID var7 = this.getUUID();

         for(UUID scorpionId : Set.copyOf(this.summonedScorpionIds)) {
            Entity entity = serverLevel.getEntity(scorpionId);
            if (entity instanceof ScorpionEntity scorpion) {
               if (scorpion.isAlive() && scorpion.isSummonedFor(var7)) {
                  scorpion.remove(RemovalReason.DISCARDED);
               }
            }
         }

         this.level().getEntitiesOfClass(ScorpionEntity.class, this.getBoundingBox().inflate(64.0D), (scorpionx) -> scorpionx.isAlive() && scorpionx.isSummonedFor(var7)).forEach((scorpionx) -> scorpionx.remove(RemovalReason.DISCARDED));
         this.summonedScorpionIds.clear();
      } else {
         this.summonedScorpionIds.clear();
      }
   }

   public boolean isHardenSequenceActive() {
      return this.getHardenPhase() != EmperorScorpionEntity.HardenPhase.NONE;
   }

   public boolean isHardenedStateActive() {
      EmperorScorpionEntity.HardenPhase currentHardenPhase = this.getHardenPhase();
      return currentHardenPhase == EmperorScorpionEntity.HardenPhase.START || currentHardenPhase == EmperorScorpionEntity.HardenPhase.ACTIVE || currentHardenPhase == EmperorScorpionEntity.HardenPhase.END;
   }

   public boolean isHardened() {
      return this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.ACTIVE;
   }

   public boolean shouldUseHardenTexture() {
      return this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.START || this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.ACTIVE || this.getHardenPhase() == EmperorScorpionEntity.HardenPhase.END;
   }

   private boolean isActionBlocked() {
      return this.isHardenSequenceActive() || this.phaseTransitionTicks > 0;
   }

   private boolean isWithinStrikeRange(double distSqr) {
      return distSqr <= 25.0D || this.stingCooldownTicks <= 0 && distSqr <= 36.0D;
   }

   private boolean canFireVenom(double distSqr) {
      return this.venomPressureTicks >= 60 && this.venomCooldownTicks <= 0 && this.attackRecoveryTicks <= 0 && distSqr <= 1024.0D;
   }

   public boolean isWithinMeleeAttackRange(LivingEntity target) {
      return this.distanceToSqr(target) <= 36.0D;
   }

   private EmperorScorpionEntity.AttackType selectAttack(double distSqr) {
      boolean canClaw = this.clawCooldownTicks <= 0 && distSqr <= 25.0D;
      boolean canSting = this.stingCooldownTicks <= 0 && distSqr <= 36.0D;
      if (canClaw && canSting) {
         float stingChance = this.previousAttack == EmperorScorpionEntity.AttackType.CLAW ? 0.6F : (this.previousAttack == EmperorScorpionEntity.AttackType.STING ? 0.2F : 0.35F);
         return this.random.nextFloat() < stingChance ? EmperorScorpionEntity.AttackType.STING : EmperorScorpionEntity.AttackType.CLAW;
      } else if (canSting) {
         return EmperorScorpionEntity.AttackType.STING;
      } else {
         return canClaw ? EmperorScorpionEntity.AttackType.CLAW : EmperorScorpionEntity.AttackType.NONE;
      }
   }

   private static enum AttackType {
      NONE,
      CLAW,
      STING,
      VENOM;

      private int animTicks() {
         int var10000;
         switch (this) {
            case CLAW:
               var10000 = AntarchySettings.emperorScorpionClawAnimTicks();
               break;
            case STING:
               var10000 = AntarchySettings.emperorScorpionStingAnimTicks();
               break;
            case VENOM:
               var10000 = AntarchySettings.emperorScorpionStingAnimTicks() + 15;
               break;
            default:
               var10000 = 0;
         }

         return var10000;
      }

      private int hitTick() {
         int var10000;
         switch (this) {
            case CLAW:
               var10000 = Mth.clamp(AntarchySettings.emperorScorpionClawHitTick(), 1, Math.max(1, AntarchySettings.emperorScorpionClawAnimTicks()));
               break;
            case STING:
            case VENOM:
               var10000 = Mth.clamp(AntarchySettings.emperorScorpionStingHitTick(), 1, Math.max(1, AntarchySettings.emperorScorpionStingAnimTicks()));
               break;
            default:
               var10000 = 0;
         }

         return var10000;
      }
   }

   private final class EmperorScorpionCombatGoal extends Goal {
      private static final double CHASE_SPEED = 1.15D;
      private int repathCooldownTicks;
      private double repathTargetX;
      private double repathTargetY;
      private double repathTargetZ;
      private int directApproachBlockedTicks;
      private boolean pathFallback;
      private boolean pathFailed;

      private EmperorScorpionCombatGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public boolean canUse() {
         LivingEntity target = EmperorScorpionEntity.this.getTarget();
         return target != null && target.isAlive() && !EmperorScorpionEntity.this.isActionBlocked();
      }

      public boolean canContinueToUse() {
         LivingEntity target = EmperorScorpionEntity.this.getTarget();
         return EmperorScorpionEntity.this.isAttackLocked() || target != null && target.isAlive() && !EmperorScorpionEntity.this.isActionBlocked();
      }

      public void start() {
         EmperorScorpionEntity.this.setAggressive(true);
         this.repathCooldownTicks = 0;
         this.directApproachBlockedTicks = 0;
         this.pathFallback = false;
         this.pathFailed = false;
      }

      public void stop() {
         EmperorScorpionEntity.this.setAggressive(false);
         EmperorScorpionEntity.this.getNavigation().stop();
      }

      public void tick() {
         if (!EmperorScorpionEntity.this.isAttackLocked() && !EmperorScorpionEntity.this.isActionBlocked()) {
            LivingEntity target = EmperorScorpionEntity.this.getTarget();
            if (target != null) {
               double distSqr = EmperorScorpionEntity.this.distanceToSqr(target);
               boolean lineOfSight = EmperorScorpionEntity.this.hasLineOfSight(target);
               boolean strikeRange = EmperorScorpionEntity.this.isWithinStrikeRange(distSqr);
               this.updateVenomPressure(target, distSqr, strikeRange);
               // GROID: the brain picks every move (snap, sting, venom, pin, sweep, burrow); the goal only moves it
               if (EmperorScorpionEntity.this.attackRecoveryTicks <= 0 && EmperorScorpionEntity.this.brain.act(target)) {
                  return;
               }
               if (strikeRange && lineOfSight) {
                  this.pathFailed = false;
                  this.pathFallback = false;
                  this.directApproachBlockedTicks = 0;
                  EmperorScorpionEntity.this.haltHorizontalMovement();
                  EmperorScorpionEntity.this.faceTarget(target, 8.0F);

               } else {
                  if (this.pathFallback) {
                     if (this.directApproachBlockedTicks > 0) {
                        --this.directApproachBlockedTicks;
                     }

                     if (this.directApproachBlockedTicks > 0 || lineOfSight && !EmperorScorpionEntity.this.getNavigation().isDone()) {
                        this.tryRepath(target);
                        return;
                     }

                     this.pathFallback = false;
                  }

                  if (distSqr <= 144.0D && lineOfSight) {
                     if (EmperorScorpionEntity.this.horizontalCollision) {
                        this.pathFallback = true;
                        this.directApproachBlockedTicks = 20;
                        this.repathCooldownTicks = 0;
                        this.tryRepath(target);
                     } else {
                        this.pathFailed = false;
                        EmperorScorpionEntity.this.getNavigation().stop();
                        this.approachDirectly(target);
                     }
                  } else {
                     this.tryRepath(target);
                  }
               }
            }
         }
      }

      private void updateVenomPressure(LivingEntity target, double distSqr, boolean strikeRange) {
         GravityDirection direction = GravityApi.getGravityDirection(EmperorScorpionEntity.this);
         double localDeltaY = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(EmperorScorpionEntity.this.position()), direction).y;
         boolean elevated = Math.abs(localDeltaY) > 3.0D && distSqr > 25.0D;
         boolean unreachable = !strikeRange && (elevated || this.pathFailed || this.pathFallback);
         EmperorScorpionEntity.this.venomPressureTicks = unreachable ? Math.min(200, EmperorScorpionEntity.this.venomPressureTicks + 1) : Math.max(0, EmperorScorpionEntity.this.venomPressureTicks - 2);
      }

      private void approachDirectly(LivingEntity target) {
         GravityDirection direction = GravityApi.getGravityDirection(EmperorScorpionEntity.this);
         Vec3 localDelta = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(EmperorScorpionEntity.this.position()), direction);
         double dx = localDelta.x;
         double dz = localDelta.z;
         if (!(dx * dx + dz * dz < 1.0E-4D)) {
            float targetYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
            float currentYaw = EmperorScorpionEntity.this.getYRot();
            float newYaw = EmperorScorpionEntity.this.approachYaw(currentYaw, targetYaw, 7.0F);
            EmperorScorpionEntity.this.setYRot(newYaw);
            EmperorScorpionEntity.this.setYHeadRot(newYaw);
            EmperorScorpionEntity.this.yBodyRot = newYaw;
            EmperorScorpionEntity.this.yBodyRotO = newYaw;
            Vec3 currentMotion = GravityRotationUtil.vecWorldToPlayer(EmperorScorpionEntity.this.getDeltaMovement(), direction);
            float headingError = Math.abs(Mth.wrapDegrees(targetYaw - currentYaw));
            if (headingError <= 45.0F) {
               double speed = EmperorScorpionEntity.this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.15D * 0.77D;
               Vec3 forward = Vec3.directionFromRotation(0.0F, newYaw).scale(speed);
               Vec3 worldForward = GravityRotationUtil.vecPlayerToWorld(forward.x, currentMotion.y, forward.z, direction);
               EmperorScorpionEntity.this.setDeltaMovement(worldForward);
            } else {
               EmperorScorpionEntity.this.setDeltaMovement(GravityRotationUtil.vecPlayerToWorld(0.0D, currentMotion.y, 0.0D, direction));
            }

         }
      }

      private void tryRepath(LivingEntity target) {
         if (--this.repathCooldownTicks <= 0 || !(target.distanceToSqr(this.repathTargetX, this.repathTargetY, this.repathTargetZ) < 1.0D)) {
            this.repathTargetX = target.getX();
            this.repathTargetY = target.getY();
            this.repathTargetZ = target.getZ();
            this.repathCooldownTicks = 4 + EmperorScorpionEntity.this.random.nextInt(7);
            boolean started = EmperorScorpionEntity.this.getNavigation().moveTo(target, 1.15D);
            if (!started) {
               this.repathCooldownTicks += 15;
            }

            Path path = EmperorScorpionEntity.this.getNavigation().getPath();
            this.pathFailed = !started || path == null || !path.canReach();
         }
      }
   }

   private static enum HardenPhase {
      NONE,
      CASTING,
      START,
      ACTIVE,
      END;
   }
}
