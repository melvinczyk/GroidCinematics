package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.DreadSkeletonEntity;
import com.groid.cinematics.added.legend.entity.NaeusGraspEntity;
import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import com.groid.cinematics.added.legend.entity.fx.NaeusFx;
import com.groid.cinematics.added.legend.event.DreadDisarm;
import com.groid.cinematics.added.legend.event.SoulBurn;
import com.groid.cinematics.added.legend.LbEffects;
import com.groid.cinematics.added.legend.LbEntities;
import com.groid.cinematics.added.legend.LbItems;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NaeusEntity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(NaeusEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(NaeusEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(NaeusEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_SHADOW = SynchedEntityData.defineId(NaeusEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_WARDED = SynchedEntityData.defineId(NaeusEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int WARD_TICKS = 20;
   private static final int WARD_FADE_TICKS = 5;
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_naeus_slayer");
   private static final float GENERAL_HEALTH_FRACTION = 0.66F;
   private static final float DREAD_HEALTH_FRACTION = 0.33F;
   private static final int MINION_CAP = 8;
   private static final int DISARM_COOLDOWN = 700;
   private static final int SUMMON_COOLDOWN = 1400;
   private static final int SOUL_EATER_HITS = 4;
   private static final float SOUL_EATER_HEAL = 0.01F;
   private static final int SOUL_EATER_COOLDOWN = 80;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.58F, 0.24F, 0.92F), 1.4F);
   private static final DustParticleOptions VIOLET_SMALL = new DustParticleOptions(new Vector3f(0.7F, 0.42F, 1.0F), 0.8F);
   private static final DustParticleOptions SHADOW = new DustParticleOptions(new Vector3f(0.08F, 0.03F, 0.14F), 1.8F);
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.naeus.idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.naeus.walk");
   private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.naeus.run");
   private static final RawAnimation CAPE_IDLE = RawAnimation.begin().thenLoop("animation.naeus.cape_idle");
   private static final RawAnimation CAPE_WALK = RawAnimation.begin().thenLoop("animation.naeus.cape_walk");
   private static final RawAnimation CAPE_RUN = RawAnimation.begin().thenLoop("animation.naeus.cape_run");
   private static final RawAnimation GUARD = RawAnimation.begin().thenLoop("animation.naeus.guard");
   private static final String[] ACTION_ANIMS = new String[]{"slash_right", "slash_left", "thrust", "overhead", "stance", "riposte", "disarm", "lunge", "sink", "emerge", "raise_dead", "command", "burst", "sky", "execute", "taunt", "intro", "phase_general", "phase_dread", "death", "iai", "iai_cut", "throw", "plunge", "pull", "siphon", "broken", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"stance", "sink", "raise_dead", "sky", "iai", "siphon", "broken", "executed"};
   private final EnumMap<NaeusEntity.Move, Integer> moveCooldowns = new EnumMap(NaeusEntity.Move.class);
   private NaeusEntity.Move currentMove;
   private NaeusEntity.Move lastMove;
   private NaeusEntity.Move chainNext;
   private final CombatFlow flow = new CombatFlow();
   private static final int MARCH_LANES = 3;
   private static final int MARCH_LANE_GAP = 18;
   private static final int MARCH_WARN = 12;
   private static final int MARCH_CHARGE = 12;
   private static final double MARCH_LENGTH = 26.0D;
   private static final double MARCH_HALF_WIDTH = 1.5D;
   private static final int MARCH_PLUNGE = 16;
   private static final double MARCH_BURST_RADIUS = 7.0D;
   private static final double MARCH_SAFE_RADIUS = 2.0D;
   private final LegendExecution execution = new LegendExecution(this, LegendExecution.Tier.NAEUS);
   private final List<Vec3[]> marchLanes = new ArrayList();
   private final Set<Integer> marchHits = new HashSet();
   private double marchAngle;
   private int moveTick;
   private LivingEntity moveTarget;
   private Vec3 moveAnchor;
   private int recoveryTicks = 40;
   private NaeusEntity.Phase pendingPhase;
   private float cinemaYaw;
   private int pulseSeq;
   private final Set<LivingEntity> moveHits = new HashSet();
   private int stanceTicks;
   private int wardTicks;
   private int wardGlow;
   private int wardGlowOld;
   private LivingEntity parried;
   private int parryAt = -1;
   private int strikeAt = -1;
   private int landedHits;
   private int soulEaterCooldown;
   private final List<Vec3[]> cutLines = new ArrayList();
   private LivingEntity chained;
   private final List<DisplayFx.Handle> chainLinks = new ArrayList();
   private Vec3 chainAnchor;
   private final List<ServerPlayer> siphoned = new ArrayList();
   private NaeusEntity.Rally rally;
   private final List<Vec3> graves = new ArrayList();
   private NaeusFx.GiantBlade requiemSword;
   private Vec3 requiemOrigin;
   private int disarmCooldown;
   private int summonCooldown;
   private boolean shadowed;
   private boolean playedEntrance;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private final List<NaeusEntity.Effect> effects = new ArrayList();
   private DisplayFx fx;
   private NaeusFx dfx;
   private static final int DEATH_CLIMAX_TICK = 200;
   private static final int THROES_HANDS_AT = 30;
   private static final int THROES_HAND_EVERY = 8;
   private static final int THROES_HAND_COUNT = 10;
   private static final double GRASP_REACH = 16.0D;
   private static final double GRASP_LET_GO = 20.0D;
   private static final int GRASPS_PER_PLAYER = 2;
   private static final double GRASP_SPEED = 0.9D;
   private static final double GRASP_PULL_ONE = 0.2D;
   private static final double GRASP_PULL_TWO = 0.3D;
   private static final double GRASP_HELD_AT = 1.4D;
   private static final int GRASP_BLEED_EVERY = 30;
   private static final float GRASP_BLEED = 1.0F;
   private static final int GRASP_SLOW_TICKS = 40;
   private static final double BLAST_CORE = 3.0D;
   private static final double BLAST_RADIUS = 10.0D;
   private static final float BLAST_DAMAGE = 2.1052632F;
   private static final ResourceKey<DamageType> GRASP_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "lb_grasp"));
   private final List<NaeusGraspEntity> grasps = new ArrayList();
   private final Map<ServerPlayer, Integer> graspBleed = new HashMap();
   private int graspsOut;
   private int nextBeat;
   private boolean finishingDeath;
   private DamageSource deathSource;
   private Player deathKiller;
   private static final NaeusEntity.Cut SLASH_R = new NaeusEntity.Cut("slash_right", 5, 11);
   private static final NaeusEntity.Cut SLASH_L = new NaeusEntity.Cut("slash_left", 5, 11);
   private static final NaeusEntity.Cut THRUST = new NaeusEntity.Cut("thrust", 7, 15);

   private static CombatFlow.Role role(NaeusEntity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case SLASH_COMBO:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case LUNGE:
            case SHADOW_STEP:
            case DEATH_CHARGE:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case RIPOSTE:
            case OVERHEAD:
            case DISARM:
            case PHANTOM_CUTS:
               var10000 = CombatFlow.Role.STRIKE;
               break;
            case SOUL_BURST:
            case VOLLEY:
            case SOUL_PEARL:
            case SOUL_CHAINS:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case RAISE_DEAD:
            case FORMATION:
            case RALLY:
            case SOUL_SIPHON:
            case DREAD:
            case SOUL_PRISON:
            case EXECUTION:
            case GRAVEYARD:
            case REQUIEM:
            case MARCH:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   public NaeusEntity(EntityType<? extends NaeusEntity> type, Level level) {
      super(type, level);
      this.setBossBarColor(BossBarColor.PURPLE);
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)LbItems.DREAD_BLADE.get()));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 3050.0D).add(Attributes.ATTACK_DAMAGE, 19.0D).add(Attributes.MOVEMENT_SPEED, 0.36D).add(Attributes.ARMOR, 60.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, NaeusEntity.Phase.DUELIST.ordinal());
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
      this.entityData.define(DATA_SHADOW, false);
      this.entityData.define(DATA_WARDED, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new NaeusEntity.DuelGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
         public boolean canUse() {
            return NaeusEntity.this.getTarget() == null && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{DreadSkeletonEntity.class}));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public void directorHold(boolean hold) {
      this.directorHold = hold;
      if (hold) {
         this.playedEntrance = true;
         this.getNavigation().stop();
      }

   }

   public void directorMove(String name) {
      if (this.currentMove != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            this.finishMove(serverLevel);
         }
      }

      this.startMove(NaeusEntity.Move.valueOf(name), this.getTarget());
   }

   public void directorPhase(NaeusEntity.Phase phase) {
      this.setPhase(phase);
   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return NaeusEntity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case DUELIST:
            var10000 = 0.66F;
            break;
         case GENERAL:
            var10000 = 0.33F;
            break;
         case DREAD:
            var10000 = 0.0F;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected boolean isPerformingMove() {
      return this.currentMove != null || this.pendingPhase != null;
   }

   public boolean showcaseLocked() {
      return this.currentMove != null && this.currentMove.cinematic() || this.pendingPhase != null;
   }

   protected boolean inDeathCinematic() {
      return this.currentMove == NaeusEntity.Move.DEATH;
   }

   protected String victoryAnim() {
      return "taunt";
   }

   protected void tickDeparture(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("sink");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k < 10) {
         level.sendParticles(SHADOW, this.getX(), this.getY() + 0.2D, this.getZ(), 6, 0.5D, 0.1D, 0.5D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.3D, this.getZ(), 2, 0.4D, 0.1D, 0.4D, 0.02D);
      }

      if (k == 10) {
         this.sink(level);
      }

      if (k > 10) {
         Vec3 p = this.shadowTrail(level, (double)(k - 10) / 50.0D);
         level.sendParticles(SHADOW, p.x, p.y, p.z, 8, 0.5D, 0.02D, 0.5D, 0.0D);
         if (k % 4 == 0) {
            level.sendParticles(ParticleTypes.SOUL, p.x, p.y + 0.2D, p.z, 1, 0.3D, 0.1D, 0.3D, 0.02D);
         }
      }

   }

   protected void playVanishFx(ServerLevel level) {
      Vec3 p = this.shadowTrail(level, 1.0D);
      level.sendParticles(ParticleTypes.SOUL, p.x, p.y + 0.5D, p.z, 20, 0.4D, 0.6D, 0.4D, 0.05D);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y + 0.2D, p.z, 30, 0.5D, 0.3D, 0.5D, 0.05D);
      level.playSound((Player)null, p.x, p.y, p.z, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.6F);
   }

   private Vec3 shadowTrail(ServerLevel level, double progress) {
      Vec3 away = this.position().subtract(this.victoryFocus()).multiply(1.0D, 0.0D, 1.0D);
      if (away.lengthSqr() < 1.0E-4D) {
         away = this.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
      }

      Vec3 p = this.position().add(away.normalize().scale(12.0D * progress));
      return new Vec3(p.x, this.groundY(level, p.x, p.z, p.y) + 0.05D, p.z);
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public NaeusEntity.Phase getPhase() {
      return NaeusEntity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, NaeusEntity.Phase.values().length - 1)];
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
   }

   public int flashColor() {
      return 11824383;
   }

   public boolean isShadowed() {
      return this.entityData.get(DATA_SHADOW);
   }

   public float wardGlow(float partialTick) {
      return Mth.lerp(partialTick, (float)this.wardGlowOld, (float)this.wardGlow) / 5.0F;
   }

   private void ward() {
      this.wardTicks = 20;
      this.entityData.set(DATA_WARDED, true);
   }

   private void tickWard() {
      if (this.level().isClientSide) {
         this.wardGlowOld = this.wardGlow;
         this.wardGlow = Mth.clamp(this.wardGlow + (this.entityData.get(DATA_WARDED) ? 1 : -1), 0, 5);
      } else if (this.wardTicks > 0 && --this.wardTicks == 0) {
         this.entityData.set(DATA_WARDED, false);
      }

   }

   private void pulse(int kind) {
      ++this.pulseSeq;
      this.entityData.set(DATA_PULSE, this.pulseSeq * 4 + kind);
   }

   private void cinema(boolean on) {
      this.entityData.set(DATA_CINEMA, on);
   }

   private void setPhase(NaeusEntity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.NAEUS;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("DreadPhase", this.getPhase().ordinal());
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("DreadPhase")) {
         this.setPhase(NaeusEntity.Phase.values()[Mth.clamp(tag.getInt("DreadPhase"), 0, NaeusEntity.Phase.values().length - 1)]);
      }

      this.playedEntrance = tag.getBoolean("PlayedEntrance");
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public double getTick(Object animatable) {
      return (double)this.tickCount;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "movement", 5, this::movementPredicate)});
      controllers.add(new AnimationController[]{new AnimationController(this, "cape", 8, this::capePredicate)});
      ActionController<NaeusEntity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.naeus." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", GUARD, this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<NaeusEntity> state) {
      return !state.isMoving() ? state.setAndContinue(IDLE) : state.setAndContinue(state.getLimbSwingAmount() > 0.55F ? RUN : WALK);
   }

   private PlayState capePredicate(AnimationState<NaeusEntity> state) {
      return !state.isMoving() ? state.setAndContinue(CAPE_IDLE) : state.setAndContinue(state.getLimbSwingAmount() > 0.55F ? CAPE_RUN : CAPE_WALK);
   }

   private void anim(String name) {
      this.triggerAnim("action", name);
   }

   protected int getAbilityInterval() {
      return 100;
   }

   protected void performSpecialAbility() {
   }

   private DisplayFx vfx() {
      if (this.fx == null) {
         this.fx = new DisplayFx((ServerLevel)this.level());
      }

      return this.fx;
   }

   private NaeusFx dfx() {
      if (this.dfx == null) {
         this.dfx = new NaeusFx(this.vfx(), this.random, this.getId());
      }

      return this.dfx;
   }

   public void aiStep() {
      super.aiStep();
      this.tickWard();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         if (!this.isDeadOrDying()) {
            if (!this.playedEntrance) {
               this.playedEntrance = true;
               this.startMove(NaeusEntity.Move.INTRO, this.getTarget());
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            if (this.currentMove == null && !this.isDeparting()) {
               if (this.isInvisible() && !this.hasEffect(MobEffects.INVISIBILITY)) {
                  this.setInvisible(false);
               }

               if (this.shadowed) {
                  this.rise(serverLevel);
               }
            }

            if (this.stanceTicks > 0) {
               --this.stanceTicks;
            }

            this.vfx().tick();
            this.tickEffects(serverLevel);
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
            if (this.disarmCooldown > 0) {
               --this.disarmCooldown;
            }

            if (this.soulEaterCooldown > 0) {
               --this.soulEaterCooldown;
            }

            if (this.summonCooldown > 0) {
               --this.summonCooldown;
            }

            if (this.flightAbilityCooldown > 0) {
               --this.flightAbilityCooldown;
            }

            if (this.gearAbilityCooldown > 0) {
               --this.gearAbilityCooldown;
            }

            this.checkPhaseThresholds();
            if (this.currentMove != null) {
               this.tickCurrentMove(serverLevel);
            } else if (!this.directorHold && target != null && target.isAlive() && --this.recoveryTicks <= 0) {
               this.chooseMove(target);
            }

            if (!this.shadowed && !this.isInvisible() && this.tickCount % 5 == 0) {
               serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.3D + this.random.nextDouble() * 1.4D, this.getZ(), 1, 0.3D, 0.2D, 0.3D, 0.0D);
            }

            if (!this.shadowed && this.getPhase() == NaeusEntity.Phase.DREAD && this.tickCount % 2 == 0) {
               Vec3 eyes = this.getEyePosition().add(this.forward().scale(0.3D));
               serverLevel.sendParticles(VIOLET_SMALL, eyes.x, eyes.y, eyes.z, 1, 0.05D, 0.02D, 0.05D, 0.0D);
            }

            LivingEntity var4 = this.getTarget();
            if (var4 instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)var4;
               if (!player.isCreative() && !player.isSpectator()) {
                  this.tickFlightWatch(player);
                  this.tickGearWatch(player);
                  return;
               }
            }

            this.flightSuspicionTicks = 0;
            return;
         }
      }

   }

   private void chooseMove(LivingEntity target) {
      double dist = (double)this.distanceTo(target);
      NaeusEntity.Phase phase = this.getPhase();
      List<NaeusEntity.Move> candidates = new ArrayList();
      int totalWeight = 0;

      for(NaeusEntity.Move move : NaeusEntity.Move.values()) {
         if (move.weight > 0 && phase.ordinal() >= move.minPhase && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange)) {
            if (move == NaeusEntity.Move.DISARM) {
               if (this.disarmCooldown > 0 || !(target instanceof ServerPlayer)) {
                  continue;
               }

               ServerPlayer player = (ServerPlayer)target;
               if (!DreadDisarm.canDisarm(player)) {
                  continue;
               }
            }

            if ((move != NaeusEntity.Move.SOUL_BURST || this.hasLineOfSight(target)) && (move != NaeusEntity.Move.RAISE_DEAD && move != NaeusEntity.Move.FORMATION || this.summonCooldown <= 0 && this.minionCount() <= 2) && (move != NaeusEntity.Move.RALLY || this.rally == null && this.minionCount() >= 2)) {
               candidates.add(move);
               totalWeight += move.weight;
            }
         }
      }

      if (candidates.size() > 1 && candidates.remove(this.lastMove)) {
         totalWeight -= this.lastMove.weight;
      }

      if (candidates.isEmpty()) {
         this.recoveryTicks = 5;
      } else {
         int[] weights = new int[candidates.size()];
         int sum = 0;

         for(int i = 0; i < weights.length; ++i) {
            NaeusEntity.Move move = (NaeusEntity.Move)candidates.get(i);
            weights[i] = this.flow.weigh(move.weight, role(move), dist, NaeusEntity.Move.SLASH_COMBO.maxRange);
            sum += weights[i];
         }

         int roll = this.random.nextInt(sum);

         for(int i = 0; i < weights.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               this.startMove((NaeusEntity.Move)candidates.get(i), target);
               return;
            }
         }

      }
   }

   private int cooldown(NaeusEntity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(NaeusEntity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.moveAnchor = null;
      this.moveHits.clear();
      this.parried = null;
      this.parryAt = -1;
      this.strikeAt = -1;
      this.moveCooldowns.put(move, com.groid.cinematics.memory.Ascend.gap(this, move.cooldown));
      this.flow.start(target);
      this.getNavigation().stop();
      this.getMoveControl().strafe(0.0F, 0.0F);
      if (move.nameKey != null && LegendRules.SHOW_MOVE_NAMES.get()) {
         this.announce(move.nameKey);
      }

   }

   private void announce(String nameKey) {
      ChatFormatting color = this.getPhase() == NaeusEntity.Phase.DREAD ? ChatFormatting.DARK_PURPLE : ChatFormatting.LIGHT_PURPLE;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.naeus." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove.cinematic() || this.currentMove == NaeusEntity.Move.BROKEN || this.currentMove == NaeusEntity.Move.EXECUTED || target != null && target.isAlive() && !target.isRemoved()) {
         NaeusEntity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case SLASH_COMBO:
               var10000 = this.tickSlashCombo(level, target, k);
               break;
            case LUNGE:
               var10000 = this.tickLunge(level, target, k);
               break;
            case SHADOW_STEP:
               var10000 = this.tickShadowStep(level, target, k);
               break;
            case DEATH_CHARGE:
               var10000 = this.tickDeathCharge(level, target, k);
               break;
            case RIPOSTE:
               var10000 = this.tickRiposte(level, target, k);
               break;
            case OVERHEAD:
               var10000 = this.tickOverhead(level, target, k);
               break;
            case DISARM:
               var10000 = this.tickDisarm(level, target, k);
               break;
            case PHANTOM_CUTS:
               var10000 = this.tickPhantomCuts(level, target, k);
               break;
            case SOUL_BURST:
               var10000 = this.tickSoulBurst(level, target, k);
               break;
            case VOLLEY:
               var10000 = this.tickVolley(level, target, k);
               break;
            case SOUL_PEARL:
               var10000 = this.tickSoulPearl(level, target, k);
               break;
            case SOUL_CHAINS:
               var10000 = this.tickSoulChains(level, target, k);
               break;
            case RAISE_DEAD:
               var10000 = this.tickRaiseDead(level, target, k);
               break;
            case FORMATION:
               var10000 = this.tickFormation(level, target, k);
               break;
            case RALLY:
               var10000 = this.tickRally(level, target, k);
               break;
            case SOUL_SIPHON:
               var10000 = this.tickSoulSiphon(level, target, k);
               break;
            case DREAD:
               var10000 = this.tickDread(level, target, k);
               break;
            case SOUL_PRISON:
               var10000 = this.tickSoulPrison(level, target, k);
               break;
            case EXECUTION:
               var10000 = this.tickExecution(level, target, k);
               break;
            case GRAVEYARD:
               var10000 = this.tickGraveyard(level, target, k);
               break;
            case REQUIEM:
               var10000 = this.tickRequiem(level, target, k);
               break;
            case MARCH:
               var10000 = this.tickMarch(level, target, k);
               break;
            case BROKEN:
               var10000 = this.tickBroken(level, k);
               break;
            case EXECUTED:
               var10000 = this.tickExecuted(level, k);
               break;
            case INTRO:
               var10000 = this.tickIntro(level, k);
               break;
            case PHASE_SHIFT:
               var10000 = this.tickPhaseShift(level, k);
               break;
            case DEATH:
               var10000 = this.tickDeathCinematic(level, k);
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         boolean done = var10000;
         if (this.currentMove == running) {
            ++this.moveTick;
            if (done) {
               this.finishMove(level);
            }

         }
      } else {
         this.finishMove(level);
      }
   }

   private void finishMove(ServerLevel level) {
      NaeusEntity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      this.stanceTicks = 0;
      if (this.shadowed) {
         this.rise(level);
      }

      this.releaseChain();
      this.siphoned.clear();
      this.marchLanes.clear();
      this.marchHits.clear();
      if (finished == NaeusEntity.Move.EXECUTED) {
         this.execution.end();
      }

      if (this.isInvisible()) {
         this.setInvisible(false);
      }

      this.setNoGravity(false);
      this.fallDistance = 0.0F;
      this.cinema(false);
      LivingEntity target = this.getTarget();
      CombatFlow var10001 = this.flow;
      CombatFlow.Role var10002 = role(finished);
      byte var10003;
      switch (this.getPhase()) {
         case DUELIST:
            var10003 = 14;
            break;
         case GENERAL:
            var10003 = 10;
            break;
         case DREAD:
            var10003 = 6;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001.finish(var10002, var10003, target != null ? (double)this.distanceTo(target) : Double.MAX_VALUE, NaeusEntity.Move.SLASH_COMBO.maxRange);
      NaeusEntity.Move next = this.chainNext;
      this.chainNext = null;
      if (finished != null && !finished.cinematic() && target != null && target.isAlive()) {
         if (next == null && !this.directorHold && finished.ranged() && this.getPhase() != NaeusEntity.Phase.DUELIST && (double)this.distanceTo(target) > 10.0D && this.random.nextFloat() < 0.45F) {
            next = NaeusEntity.Move.SHADOW_STEP;
         }

         if (next != null) {
            this.startMove(next, target);
         }

      }
   }

   private boolean tickSlashCombo(ServerLevel level, LivingEntity target, int k) {
      NaeusEntity.Cut[] cuts = this.getPhase() == NaeusEntity.Phase.DREAD ? new NaeusEntity.Cut[]{SLASH_R, SLASH_L, THRUST, SLASH_R} : new NaeusEntity.Cut[]{SLASH_R, SLASH_L, THRUST};
      int start = 0;

      for(int i = 0; i < cuts.length; ++i) {
         NaeusEntity.Cut cut = cuts[i];
         int local = k - start;
         if (local >= 0 && local < cut.length()) {
            if (local == 0) {
               this.turnToward(target, 45.0F);
               this.anim(cut.anim());
               if ((double)this.distanceTo(target) > 2.4D) {
                  this.lungeToward(target, cut == THRUST ? 0.75D : 0.55D);
               }

               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 0.6F);
            } else if (local < cut.hit()) {
               this.turnToward(target, 20.0F);
            }

            if (local == cut.hit()) {
               if (cut == THRUST) {
                  this.thrustImpact(level, 1.25F);
               } else {
                  this.slashImpact(level, cut == SLASH_R, 1.0F);
               }
            }

            return false;
         }

         start += cut.length();
      }

      return k >= start + 3;
   }

   private void slashImpact(ServerLevel level, boolean fromRight, float multiplier) {
      Vec3 chest = this.position().add(0.0D, 1.2D, 0.0D);
      this.dfx().slashArc(chest, this.getYRot(), fromRight ? -18.0F : 18.0F, 2.6F, fromRight ? 15.0F : 165.0F, fromRight ? 165.0F : 15.0F, 3, 5, 0.55F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.2F, 0.6F);
      this.coneStrike(3.6D, 75.0D, multiplier, 0.7D, 0.25D);
   }

   private void thrustImpact(ServerLevel level, float multiplier) {
      Vec3 tip = this.position().add(0.0D, 1.25D, 0.0D).add(this.forward().scale(1.0D));
      this.dfx().lance(tip, this.forward(), 3.6F, 4);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.2F, 0.7F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.2F, 0.7F);
      this.coneStrike(4.6D, 22.0D, multiplier, 1.1D, 0.2D);
   }

   private boolean tickRiposte(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case DUELIST:
            var10000 = 40;
            break;
         case GENERAL:
            var10000 = 34;
            break;
         case DREAD:
            var10000 = 28;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int window = var10000;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("stance");
         this.stanceTicks = window;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.5F, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (this.parried != null && this.parryAt >= 0) {
         int p = k - this.parryAt;
         if (p == 0) {
            this.stanceTicks = 0;
            this.faceTowards(this.parried);
            this.anim("riposte");
            Vec3 blade = this.position().add(0.0D, 1.6D, 0.0D).add(this.forward().scale(0.8D));
            this.dfx().sparks(blade, 14, 1.6D, 6);
            level.sendParticles(ParticleTypes.FLASH, blade.x, blade.y, blade.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 2.0F, 0.6F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 1.8F);
            this.pulse(1);
            LivingEntity var8 = this.parried;
            if (var8 instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)var8;
               player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.riposte").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
            }
         }

         if (p == 5) {
            this.faceTowards(this.parried);
            this.slashImpact(level, true, 0.0F);
            if (this.parried.isAlive() && this.parried.distanceTo(this) < 5.5F) {
               if (this.strike(this.parried, 1.7F)) {
                  this.knock(this.parried, horizontal(this.parried.position().subtract(this.position())), 1.2D, 0.35D);
                  this.parried.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                  this.parried.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
               }

               LivingEntity var11 = this.parried;
               if (var11 instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)var11;
                  this.tryDisarm(player);
               }

               this.pulse(2);
            }
         }

         return p >= 16;
      } else if (k < window) {
         if (target != null) {
            this.faceTowards(target);
         }

         if (k % 4 == 0) {
            Vec3 blade = this.position().add(0.0D, 1.9D + (double)(k % 12) / 24.0D, 0.0D).add(this.forward().scale(0.7D)).add(this.right().scale(-0.2D));
            tellParticles(level, VIOLET_SMALL, blade.x, blade.y, blade.z, 2, 0.04D, 0.15D, 0.04D, 0.0D);
            tellParticles(level, ParticleTypes.ENCHANT, blade.x, blade.y, blade.z, 3, 0.1D, 0.3D, 0.1D, 0.4D);
         }

         return false;
      } else {
         if (target != null && target.isAlive() && (double)this.distanceTo(target) < 16.0D) {
            this.moveCooldowns.put(NaeusEntity.Move.LUNGE, 0);
            this.chainNext = (double)this.distanceTo(target) > 3.5D ? NaeusEntity.Move.LUNGE : NaeusEntity.Move.SLASH_COMBO;
         }

         return true;
      }
   }

   private boolean tryDisarm(ServerPlayer player) {
      if (this.disarmCooldown <= 0 && DreadDisarm.disarm(player, this)) {
         this.disarmCooldown = 700;
         this.moveCooldowns.put(NaeusEntity.Move.DISARM, NaeusEntity.Move.DISARM.cooldown);
         return true;
      } else {
         return false;
      }
   }

   private boolean parry(DamageSource source) {
      if (this.stanceTicks > 0 && this.currentMove == NaeusEntity.Move.RIPOSTE && this.parryAt < 0 && !isUnstoppable(source)) {
         Entity direct = source.getDirectEntity();
         if (direct instanceof Projectile) {
            Level var6 = this.level();
            if (var6 instanceof ServerLevel) {
               ServerLevel level = (ServerLevel)var6;
               this.ward();
               Vec3 at = this.position().add(0.0D, 1.6D, 0.0D).add(this.forward().scale(0.7D));
               this.dfx().sparks(at, 6, 1.0D, 5);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 1.3F);
            }

            return true;
         } else {
            Entity at = source.getEntity();
            if (at instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)at;
               if (direct == attacker && !(attacker.distanceTo(this) > 6.0F) && !source.is(DamageTypeTags.IS_EXPLOSION)) {
                  this.parried = attacker;
                  this.parryAt = this.moveTick;
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private boolean tickLunge(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("lunge");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.2F, 0.5F);
      }

      if (k < 11) {
         this.faceTowards(target);
         if (k % 2 == 0) {
            Vec3 dir = horizontal(target.position().subtract(this.position())).normalize();

            for(int i = 1; i < 14; i += 2) {
               Vec3 p = this.position().add(dir.scale((double)i));
               tellParticles(level, VIOLET_SMALL, p.x, this.groundY(level, p.x, p.z, this.getY()) + 0.1D, p.z, 1, 0.1D, 0.0D, 0.1D, 0.0D);
            }
         }
      }

      if (k == 11) {
         this.moveAnchor = this.position();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.HOSTILE, 1.2F, 0.8F);
      }

      if (k >= 11 && k <= 15) {
         Vec3 f = this.forward();
         this.setDeltaMovement(f.x * 1.7D, -0.05D, f.z * 1.7D);
         this.hasImpulse = true;
         Vec3 p = this.position().add(0.0D, 1.1D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 6, 0.3D, 0.4D, 0.3D, 0.01D);
         level.sendParticles(VIOLET, p.x, p.y, p.z, 4, 0.3D, 0.4D, 0.3D, 0.0D);

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(1.2D, 0.5D, 1.2D))) {
            if (this.moveHits.add(victim) && this.strike(victim, 1.4F)) {
               this.knock(victim, f, 1.3D, 0.35D);
               this.pulse(2);
            }
         }
      }

      if (k == 16) {
         this.setDeltaMovement(Vec3.ZERO);
         if (this.moveAnchor != null) {
            this.dfx().lance(this.moveAnchor.add(0.0D, 1.2D, 0.0D), this.position().subtract(this.moveAnchor), (float)this.position().distanceTo(this.moveAnchor), 4);
         }
      }

      return k >= 26;
   }

   private boolean tickOverhead(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("overhead");
      }

      if (k == 4) {
         Vec3 land = target.position().add(this.targetVelocity.scale(6.0D));
         Vec3 delta = horizontal(land.subtract(this.position()));
         double dist = Math.min(delta.length(), 9.0D);
         Vec3 dir = dist > 0.01D ? delta.normalize() : this.forward();
         this.setDeltaMovement(dir.x * dist / 7.0D, 0.62D, dir.z * dist / 7.0D);
         this.hasImpulse = true;
         this.moveAnchor = this.position().add(dir.scale(dist));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.5F);
         this.dfx().staticRing(new Vec3(this.moveAnchor.x, this.groundY(level, this.moveAnchor.x, this.moveAnchor.z, this.moveAnchor.y), this.moveAnchor.z), 3.8F, 12, 0, 0.12F);
      }

      if (k == 10) {
         this.setDeltaMovement(this.getDeltaMovement().x * 0.3D, -1.2D, this.getDeltaMovement().z * 0.3D);
      }

      if (k == 12) {
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         Vec3 impact = ground.add(this.forward().scale(1.2D));
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.6F);
         this.dfx().slashArc(this.position().add(0.0D, 1.2D, 0.0D), this.getYRot(), 90.0F, 2.4F, 110.0F, 10.0F, 3, 5, 0.6F);
         this.dfx().ring(impact, 0.5F, 5.0F, 7, 0, 0.4F);
         this.dfx().cracks(impact, 8, 1.5D, 3.5D, 30);
         this.dfx().soulFlames(impact, 8, 3.5D, 14);
         this.groundBurst(level, impact, 18);

         for(LivingEntity victim : this.victims((new AABB(impact, impact)).inflate(4.0D, 2.5D, 4.0D))) {
            double d = horizontal(victim.position().subtract(impact)).length();
            if (!(d > 4.0D) && this.strike(victim, d < 1.8D ? 1.6F : 1.1F)) {
               Vec3 away = horizontal(victim.position().subtract(impact));
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 0.8D, 0.6D);
            }
         }
      }

      return k >= 22;
   }

   private boolean tickDisarm(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("disarm");
         if ((double)this.distanceTo(target) > 2.6D) {
            this.lunge(0.6D);
         }
      }

      if (k == 4) {
         Vec3 blade = this.position().add(0.0D, 0.7D, 0.0D).add(this.forward().scale(1.0D));
         tellParticles(level, ParticleTypes.ENCHANTED_HIT, blade.x, blade.y, blade.z, 6, 0.2D, 0.1D, 0.2D, 0.1D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (k == 7) {
         this.faceTowards(target);
         Vec3 blade = this.position().add(0.0D, 1.5D, 0.0D).add(this.forward().scale(1.2D));
         this.dfx().slashArc(this.position().add(0.0D, 1.1D, 0.0D), this.getYRot(), 80.0F, 2.0F, 120.0F, 30.0F, 2, 4, 0.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 2.0F);
         boolean took = false;

         for(LivingEntity victim : this.coneStrike(3.8D, 50.0D, 0.6F, 0.3D, 0.2D)) {
            if (victim instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)victim;
               took |= this.tryDisarm(player);
            }
         }

         if (took) {
            this.dfx().sparks(blade, 12, 1.4D, 6);
            this.pulse(2);
         }
      }

      return k >= 18;
   }

   private boolean tickShadowStep(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("sink");
         this.moveAnchor = this.position();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k < 10) {
         level.sendParticles(SHADOW, this.getX(), this.getY() + 0.2D, this.getZ(), 6, 0.5D, 0.1D, 0.5D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.3D, this.getZ(), 2, 0.4D, 0.1D, 0.4D, 0.02D);
      }

      if (k == 10) {
         this.sink(level);
      }

      if (k > 10 && k < 22) {
         Vec3 dest = behind(target, 2.0D);
         Vec3 p = this.moveAnchor.add(dest.subtract(this.moveAnchor).scale((double)(k - 10) / 12.0D));
         double y = this.groundY(level, p.x, p.z, p.y) + 0.05D;
         level.sendParticles(SHADOW, p.x, y, p.z, 8, 0.5D, 0.02D, 0.5D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, y, p.z, 1, 0.3D, 0.05D, 0.3D, 0.01D);
      }

      if (k == 20) {
         Vec3 dest = behind(target, 2.0D);
         tellParticles(level, ParticleTypes.SOUL, dest.x, dest.y + 0.2D, dest.z, 10, 0.3D, 0.1D, 0.3D, 0.05D);
         level.playSound((Player)null, dest.x, dest.y, dest.z, SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 22) {
         if (!this.blinkTo(level, behind(target, 2.0D))) {
            this.blinkTo(level, target.position().add(this.right().scale(2.0D)));
         }

         this.faceTowards(target);
         this.rise(level);
         this.anim("emerge");
         this.groundBurst(level, this.position(), 14);
         this.dfx().soulFlames(this.position(), 5, 1.6D, 10);
      }

      if (k == 28) {
         this.faceTowards(target);
         this.dfx().slashArc(this.position().add(0.0D, 1.2D, 0.0D), this.getYRot(), 75.0F, 2.6F, 160.0F, 40.0F, 3, 5, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.4F, 0.6F);
         if (!this.coneStrike(3.6D, 70.0D, 1.3F, 0.4D, 0.85D).isEmpty()) {
            this.pulse(2);
         }
      }

      return k >= 38;
   }

   private boolean tickSoulBurst(ServerLevel level, LivingEntity target, int k) {
      int bolts = this.getPhase() == NaeusEntity.Phase.DUELIST ? 3 : 5;
      boolean twice = this.getPhase() == NaeusEntity.Phase.DREAD;
      if (k == 0 || twice && k == 16) {
         this.faceTowards(target);
         this.anim("burst");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.7F);
      }

      if (k == 6 || twice && k == 22) {
         Vec3 from = this.position().add(0.0D, 1.3D, 0.0D).add(this.forward().scale(1.0D));
         Vec3 aim = target.getEyePosition().add(this.targetVelocity.scale(8.0D)).subtract(0.0D, 0.4D, 0.0D);
         double baseYaw = Math.toDegrees(Math.atan2(aim.z - from.z, aim.x - from.x)) - 90.0D;
         double pitch = Math.atan2(aim.y - from.y, horizontal(aim.subtract(from)).length());

         for(int i = 0; i < bolts; ++i) {
            double yaw = baseYaw + ((double)i - (double)(bolts - 1) / 2.0D) * 16.0D;
            Vec3 dir = facing(yaw).scale(Math.cos(pitch)).add(0.0D, Math.sin(pitch), 0.0D);
            this.effects.add(new NaeusEntity.SoulBolt(from, dir, twice ? target : null));
         }

         this.dfx().slashArc(this.position().add(0.0D, 1.3D, 0.0D), this.getYRot(), 0.0F, 2.4F, 160.0F, 20.0F, 3, 5, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      return k >= (twice ? 34 : 18);
   }

   private int minionCount() {
      return this.level().getEntitiesOfClass(DreadSkeletonEntity.class, this.getBoundingBox().inflate(64.0D), (s) -> s.isAlive() && this.getUUID().equals(s.master()) && s.role() != DreadSkeletonEntity.Role.FOLLOWER).size();
   }

   private void raiseMinion(ServerLevel level, Vec3 at, DreadSkeletonEntity.Role role) {
      DreadSkeletonEntity skeleton = (DreadSkeletonEntity)((EntityType)LbEntities.DREAD_SKELETON.get()).create(level);
      if (skeleton != null) {
         Vec3 ground = new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
         skeleton.moveTo(ground.x, ground.y, ground.z, this.getYRot(), 0.0F);
         skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(ground)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
         skeleton.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
         skeleton.setCanPickUpLoot(false);
         skeleton.serve(this, role);
         if (this.getTarget() != null) {
            skeleton.setTarget(this.getTarget());
         }

         level.addFreshEntity(skeleton);
         this.groundBurst(level, ground, 10);
         level.sendParticles(ParticleTypes.SOUL, ground.x, ground.y + 0.5D, ground.z, 6, 0.3D, 0.4D, 0.3D, 0.03D);
         this.dfx().soulFlame(ground, 0.8F, 0, 10);
         level.playSound((Player)null, BlockPos.containing(ground), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
      }
   }

   public boolean raiseFromGrave(ServerLevel level, Vec3 at) {
      if (!this.isDeadOrDying() && this.minionCount() < 8) {
         this.raiseMinion(level, at, this.random.nextBoolean() ? DreadSkeletonEntity.Role.ARCHER : DreadSkeletonEntity.Role.SWORDSMAN);
         return true;
      } else {
         return false;
      }
   }

   private boolean tickRaiseDead(ServerLevel level, LivingEntity target, int k) {
      this.summonCooldown = 1400;
      int count = Math.max(0, 8 - this.minionCount());
      if (k == 0) {
         this.anim("raise_dead");
         this.moveAnchor = this.position();
         this.cinemaYaw = this.getYRot();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      this.lockYaw(this.cinemaYaw);
      if (k == 6) {
         this.pulse(1);
         Vec3 tip = this.moveAnchor.add(facing((double)this.cinemaYaw).scale(1.0D));
         this.dfx().cracks(new Vec3(tip.x, this.groundY(level, tip.x, tip.z, tip.y), tip.z), 10, 2.0D, 6.0D, 40);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 0.6F);
      }

      if (k == 8) {
         for(int i = 0; i < count; ++i) {
            Vec3 spot = this.minionSpot(level, i, count, 4.0D, 7.5D);
            this.dfx().boneHand(spot, this.cinemaYaw + (float)this.random.nextInt(360), 0, 26);
         }
      }

      if (k > 8 && k < 30 && k % 5 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k == 30) {
         for(int i = 0; i < count; ++i) {
            this.raiseMinion(level, this.minionSpot(level, i, count, 4.0D, 7.5D), i % 2 == 0 ? DreadSkeletonEntity.Role.ARCHER : DreadSkeletonEntity.Role.SWORDSMAN);
         }

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.rise").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
         }
      }

      return k >= 42;
   }

   private Vec3 minionSpot(ServerLevel level, int i, int count, double min, double max) {
      double angle = (double)i * Math.PI * 2.0D / (double)Math.max(1, count) + (double)this.cinemaYaw * 0.017D;
      double dist = min + (max - min) * ((double)(i * 37 % 10) / 10.0D);
      Vec3 at = this.moveAnchor.add(Math.cos(angle) * dist, 0.0D, Math.sin(angle) * dist);
      return new Vec3(at.x, this.groundY(level, at.x, at.z, this.moveAnchor.y), at.z);
   }

   private boolean tickVolley(ServerLevel level, LivingEntity target, int k) {
      int circles = this.getPhase() == NaeusEntity.Phase.DREAD ? 5 : 4;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         this.moveAnchor = target.position();
         List<Vec3> marks = new ArrayList();
         marks.add(target.position().add(this.targetVelocity.scale(18.0D)));

         for(int i = 1; i < circles; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            marks.add(target.position().add(Math.cos(angle) * (2.5D + this.random.nextDouble() * 3.0D), 0.0D, Math.sin(angle) * (2.5D + this.random.nextDouble() * 3.0D)));
         }

         for(Vec3 mark : marks) {
            Vec3 ground = new Vec3(mark.x, this.groundY(level, mark.x, mark.z, target.getY()), mark.z);
            this.dfx().staticRing(ground, 2.0F, 30, 0, 0.1F);
            this.effects.add(new NaeusEntity.ArrowRain(ground, 26));
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      if (k == 6) {
         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.loose").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
         }

         for(DreadSkeletonEntity archer : level.getEntitiesOfClass(DreadSkeletonEntity.class, this.getBoundingBox().inflate(32.0D), (s) -> s.isAlive() && this.getUUID().equals(s.master()) && s.role() == DreadSkeletonEntity.Role.ARCHER)) {
            if (archer.hasLineOfSight(target)) {
               archer.setTarget(target);
               archer.performRangedAttack(target, 1.0F);
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      return k >= 32;
   }

   private boolean tickFormation(ServerLevel level, LivingEntity target, int k) {
      this.summonCooldown = 1400;
      int count = Math.min(5, Math.max(2, 8 - this.minionCount()));
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         Vec3 away = horizontal(target.position().subtract(this.position()));
         away = away.lengthSqr() < 1.0E-4D ? this.forward() : away.normalize();
         this.moveAnchor = target.position().add(away.scale(4.5D));
         this.cinemaYaw = (float)(Math.toDegrees(Math.atan2(away.z, away.x)) - 90.0D);
         Vec3 side = new Vec3(-away.z, 0.0D, away.x);

         for(int i = 0; i < count; ++i) {
            Vec3 spot = this.moveAnchor.add(side.scale(((double)i - (double)(count - 1) / 2.0D) * 1.6D));
            Vec3 ground = new Vec3(spot.x, this.groundY(level, spot.x, spot.z, target.getY()), spot.z);
            this.dfx().boneHand(ground, this.cinemaYaw + 180.0F, 0, 20);
            tellParticles(level, ParticleTypes.SOUL, ground.x, ground.y + 0.2D, ground.z, 4, 0.3D, 0.05D, 0.3D, 0.02D);
         }

         level.playSound((Player)null, target.blockPosition(), SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      if (k == 18) {
         Vec3 away = facing((double)this.cinemaYaw);
         Vec3 side = new Vec3(-away.z, 0.0D, away.x);

         for(int i = 0; i < count; ++i) {
            this.raiseMinion(level, this.moveAnchor.add(side.scale(((double)i - (double)(count - 1) / 2.0D) * 1.6D)), DreadSkeletonEntity.Role.SWORDSMAN);
         }

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.formation").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
         }
      }

      if (k == 22) {
         this.moveCooldowns.put(NaeusEntity.Move.LUNGE, 0);
         this.chainNext = (double)this.distanceTo(target) > 4.0D ? NaeusEntity.Move.LUNGE : NaeusEntity.Move.SLASH_COMBO;
      }

      return k >= 22;
   }

   private boolean tickDread(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("taunt");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.5F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            if (player.distanceTo(this) < 48.0F) {
               player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 150, 0, false, false));
               player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.dread").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
            }
         }

         this.dfx().ring(this.position(), 0.5F, 20.0F, 14, 2, 0.6F);
      }

      if (k == 14) {
         this.setInvisible(true);
         level.sendParticles(SHADOW, this.getX(), this.getY() + 1.0D, this.getZ(), 30, 0.3D, 0.8D, 0.3D, 0.0D);
      }

      if (k > 14 && this.moveAnchor == null) {
         if (k % 10 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F + (float)k / 200.0F);
         }

         if (k % 3 == 0) {
            level.sendParticles(SHADOW, this.getX(), this.getY() + 0.05D, this.getZ(), 2, 0.2D, 0.0D, 0.2D, 0.0D);
         }

         this.getNavigation().moveTo(target, 1.35D);
         this.getLookControl().setLookAt(target, 30.0F, 30.0F);
         if ((double)this.distanceTo(target) < 2.6D || k >= 100) {
            this.getNavigation().stop();
            this.moveAnchor = this.position();
            this.faceTowards(target);
            this.setInvisible(false);
            this.anim("slash_right");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
            this.strikeAt = k;
         }
      }

      if (this.moveAnchor != null && k == this.strikeAt + 5) {
         Vec3 chest = this.position().add(0.0D, 1.2D, 0.0D);
         this.dfx().slashArc(chest, this.getYRot(), -18.0F, 3.0F, 10.0F, 170.0F, 3, 6, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.5F, 0.5F);
         if (!this.coneStrike(3.8D, 80.0D, 1.6F, 1.0D, 0.4D).isEmpty()) {
            this.pulse(2);
         }
      }

      return this.moveAnchor != null && k >= this.strikeAt + 14;
   }

   private boolean tickSoulPrison(ServerLevel level, LivingEntity target, int k) {
      float radius = 7.0F;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         Vec3 center = new Vec3(target.getX(), this.groundY(level, target.getX(), target.getZ(), target.getY()), target.getZ());
         this.moveAnchor = center;
         this.dfx().soulFireRing(center, radius, 160);
         this.dfx().staticRing(center, radius, 160, 1, 0.15F);
         this.effects.add(new NaeusEntity.SoulPrison(center, radius, 160));
         level.playSound((Player)null, BlockPos.containing(center), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.4F);
         level.playSound((Player)null, BlockPos.containing(center), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      if (k == 10 && horizontal(this.position().subtract(this.moveAnchor)).length() > (double)radius - 1.0D) {
         Vec3 in = this.moveAnchor.add(horizontal(this.position().subtract(this.moveAnchor)).normalize().scale((double)radius - 2.0D));
         this.groundBurst(level, this.position(), 10);
         this.blinkTo(level, in);
         this.groundBurst(level, this.position(), 10);
         this.dfx().soulFlames(this.position(), 5, 1.2D, 10);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 14) {
         this.moveCooldowns.put(NaeusEntity.Move.SLASH_COMBO, 0);
         this.moveCooldowns.put(NaeusEntity.Move.LUNGE, 0);
         this.chainNext = (double)this.distanceTo(target) > 4.5D ? NaeusEntity.Move.LUNGE : NaeusEntity.Move.SLASH_COMBO;
      }

      return k >= 14;
   }

   private boolean tickExecution(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("sky");
         this.cinemaYaw = this.getYRot();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k < 40) {
         this.faceTowards(target);
         this.cinemaYaw = this.getYRot();
      }

      if (k == 18) {
         Vec3 tip = this.position().add(0.0D, 4.2D, 0.0D);
         this.lightning(level, tip, true);
         this.pulse(2);
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 30, 0.3D, 0.5D, 0.3D, 0.3D);
      }

      if (k > 18 && k < 40 && k % 2 == 0) {
         Vec3 tip = this.position().add(0.0D, 3.8D, 0.0D);
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 4, 0.2D, 0.6D, 0.2D, 0.1D);
         level.sendParticles(VIOLET, tip.x, tip.y, tip.z, 3, 0.2D, 0.6D, 0.2D, 0.0D);

         for(double spread : new double[]{-40.0D, 0.0D, 40.0D}) {
            Vec3 dir = facing((double)this.cinemaYaw + spread);

            for(int i = 2; i < 22; i += 2) {
               Vec3 p = this.position().add(dir.scale((double)i));
               tellParticles(level, VIOLET_SMALL, p.x, this.groundY(level, p.x, p.z, this.getY()) + 0.15D, p.z, 1, 0.2D, 0.0D, 0.2D, 0.0D);
            }
         }
      }

      if (k == 40) {
         this.lockYaw(this.cinemaYaw);
         this.anim("execute");
      }

      if (k == 45) {
         this.pulse(3);
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.5F, 0.8F);
         this.dfx().ring(ground, 0.5F, 6.0F, 8, 0, 0.5F);
         this.dfx().cracks(ground, 12, 2.0D, 5.0D, 40);

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(3.5D, 2.0D, 3.5D))) {
            if (this.strike(victim, 1.2F)) {
               this.knock(victim, horizontal(victim.position().subtract(this.position())), 1.0D, 0.6D);
            }
         }

         for(double spread : new double[]{-40.0D, 0.0D, 40.0D}) {
            this.effects.add(new NaeusEntity.TearLine(ground, facing((double)this.cinemaYaw + spread), 22));
         }
      }

      return k >= 66;
   }

   private boolean tickPhantomCuts(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case DUELIST:
            var10000 = 3;
            break;
         case GENERAL:
            var10000 = 4;
            break;
         case DREAD:
            var10000 = 5;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int cuts = var10000;
      int tell = 18;
      int first = tell + 2;
      int sheath = first + cuts * 3;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("iai");
         this.cutLines.clear();
         Vec3 c = target.position().add(this.targetVelocity.scale(8.0D));
         double base = this.random.nextDouble() * 180.0D;

         for(int i = 0; i < cuts; ++i) {
            Vec3 dir = facing(base + (double)i * 180.0D / (double)cuts + (this.random.nextDouble() - 0.5D) * 20.0D);
            Vec3 a = c.subtract(dir.scale(5.5D));
            Vec3 b = c.add(dir.scale(5.5D));
            if (i % 2 == 1) {
               Vec3 swap = a;
               a = b;
               b = swap;
            }

            this.cutLines.add(new Vec3[]{new Vec3(a.x, this.groundY(level, a.x, a.z, c.y), a.z), new Vec3(b.x, this.groundY(level, b.x, b.z, c.y), b.z)});
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k < tell && k % 2 == 0) {
         for(Vec3[] line : this.cutLines) {
            Vec3 d = line[1].subtract(line[0]);

            for(double f = 0.0D; f <= 1.0D; f += 0.07D) {
               Vec3 p = line[0].add(d.scale(f));
               tellParticles(level, VIOLET_SMALL, p.x, p.y + 0.15D, p.z, 1, 0.03D, 0.0D, 0.03D, 0.0D);
            }
         }
      }

      if (k == tell) {
         this.sink(level);
      }

      for(int i = 0; i < cuts; ++i) {
         if (k == first + i * 3) {
            Vec3[] line = (Vec3[])this.cutLines.get(i);
            this.dfx().cut(line[0].add(0.0D, 1.1D, 0.0D), line[1].add(0.0D, 1.1D, 0.0D), 0.12F, 2);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, line[1].x, line[1].y + 1.0D, line[1].z, 6, 0.2D, 0.4D, 0.2D, 0.02D);
            level.playSound((Player)null, BlockPos.containing(line[1]), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 1.3F + (float)i * 0.1F);
            this.teleportTo(line[1].x, line[1].y, line[1].z);
         }
      }

      if (k == sheath) {
         Vec3[] last = (Vec3[])this.cutLines.get(cuts - 1);
         this.blinkTo(level, last[1]);
         this.rise(level);
         this.faceTowards(target);
         this.anim("iai_cut");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.HOSTILE, 2.0F, 1.6F);
      }

      if (k == sheath + 5) {
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 0.5F);

         for(Vec3[] line : this.cutLines) {
            Vec3 a = line[0].add(0.0D, 1.1D, 0.0D);
            Vec3 b = line[1].add(0.0D, 1.1D, 0.0D);
            this.dfx().cut(a, b, 0.55F, 4);
            this.dfx().sparks(a.add(b).scale(0.5D), 6, 1.6D, 6);

            for(LivingEntity victim : this.victims((new AABB(a, b)).inflate(1.5D, 2.0D, 1.5D))) {
               Vec3 at = victim.position().add(0.0D, 1.1D, 0.0D);
               if (distanceToSegment(at, a, b) < 1.2D && this.moveHits.add(victim)) {
                  this.strike(victim, 1.3F);
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
               }
            }
         }
      }

      return k >= sheath + 18;
   }

   private boolean tickSoulPearl(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("throw");
      }

      if (k == 6) {
         Vec3 land = target.position().add(this.targetVelocity.scale(14.0D));
         this.moveAnchor = new Vec3(land.x, this.groundY(level, land.x, land.z, target.getY()), land.z);
         Vec3 hand = this.position().add(0.0D, 2.2D, 0.0D).add(this.right().scale(-0.4D));
         this.effects.add(new NaeusEntity.PearlFlight(hand, this.moveAnchor.add(0.0D, 0.4D, 0.0D), 14));
         this.dfx().staticRing(this.moveAnchor, 3.2F, 28, 0, 0.12F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_PEARL_THROW, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (k == 20) {
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 30, 0.3D, 0.8D, 0.3D, 0.1D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.5F, 0.6F);
         this.teleportTo(this.moveAnchor.x, this.moveAnchor.y + 3.5D, this.moveAnchor.z);
         this.faceTowards(target);
         this.anim("plunge");
         this.setDeltaMovement(0.0D, -0.4D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D, this.getZ(), 16, 0.3D, 0.6D, 0.3D, 0.05D);
      }

      if (k > 20 && k < 26) {
         this.setDeltaMovement(0.0D, -1.0D, 0.0D);
      }

      if (k == 26) {
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.dfx().ring(ground, 0.5F, 4.5F, 7, 0, 0.4F);
         this.dfx().cracks(ground, 10, 1.5D, 4.0D, 30);
         this.dfx().soulFlames(ground, 8, 3.0D, 14);
         this.groundBurst(level, ground, 20);

         for(LivingEntity victim : this.victims((new AABB(ground, ground)).inflate(3.4D, 2.5D, 3.4D))) {
            double d = horizontal(victim.position().subtract(ground)).length();
            if (d <= 3.4D && this.strike(victim, d < 1.6D ? 1.8F : 1.3F)) {
               Vec3 away = horizontal(victim.position().subtract(ground));
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 0.9D, 0.6D);
            }
         }
      }

      return k >= 38;
   }

   private boolean tickSoulChains(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("pull");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k < 10) {
         this.faceTowards(target);
         double angle = (double)k * 0.9D;

         for(int i = 0; i < 3; ++i) {
            double a = angle + (double)i * Math.PI * 2.0D / 3.0D;
            tellParticles(level, ParticleTypes.SOUL_FIRE_FLAME, target.getX() + Math.cos(a) * 0.9D, target.getY() + 0.1D + (double)k * 0.08D, target.getZ() + Math.sin(a) * 0.9D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

      if (k == 10) {
         if (!this.hasLineOfSight(target) || (double)this.distanceTo(target) > 20.0D) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5F, 0.7F);
            return true;
         }

         this.chained = target;
         this.chainAnchor = this.chainHand();
         int links = Mth.clamp((int)(this.chainAnchor.distanceTo(chainEnd(target)) / 0.75D), 2, 28);

         for(int i = 0; i < links; ++i) {
            this.chainLinks.add(this.vfx().block(Blocks.CHAIN.defaultBlockState(), this.chainAnchor, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f())).forever());
         }

         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
         level.playSound((Player)null, target.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (this.chained == null) {
         return false;
      } else {
         this.layChain();
         if (k >= 16) {
            Vec3 to = this.position().add(this.forward().scale(1.6D)).subtract(this.chained.position());
            if (horizontal(to).length() < 2.4D || k >= 34 || !this.chained.isAlive()) {
               this.chained.setDeltaMovement(Vec3.ZERO);
               this.chained.hurtMarked = true;
               this.releaseChain();
               this.moveCooldowns.put(NaeusEntity.Move.SLASH_COMBO, 0);
               this.chainNext = NaeusEntity.Move.SLASH_COMBO;
               return true;
            }

            Vec3 pull = to.normalize().scale(1.05D);
            this.chained.setDeltaMovement(pull.x, Math.max(0.12D, pull.y), pull.z);
            this.chained.hurtMarked = true;
            this.chained.fallDistance = 0.0F;
            if (k % 3 == 0) {
               level.playSound((Player)null, this.chained.blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
         }

         return false;
      }
   }

   private Vec3 chainHand() {
      return this.position().add(0.0D, 1.5D, 0.0D).add(this.forward().scale(0.6D)).add(this.right().scale(-0.35D));
   }

   private static Vec3 chainEnd(LivingEntity victim) {
      return victim.position().add(0.0D, (double)victim.getBbHeight() * 0.55D, 0.0D);
   }

   private void layChain() {
      if (this.chained != null && !this.chainLinks.isEmpty() && this.chainAnchor != null) {
         Vec3 from = this.chainHand();
         Vec3 to = chainEnd(this.chained);
         Vec3 d = to.subtract(from);
         double length = d.length();
         if (!(length < 0.001D)) {
            Vector3f y = DisplayFx.vec(d.normalize());
            Vector3f x = (new Vector3f(y)).cross(Math.abs(y.y) > 0.95F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
            Vector3f z = (new Vector3f(x)).cross(y).normalize();
            Quaternionf rot = DisplayFx.basis(x, y, z);
            float step = (float)(length / (double)this.chainLinks.size());

            for(int i = 0; i < this.chainLinks.size(); ++i) {
               Vec3 center = from.add(d.scale(((double)i + 0.5D) / (double)this.chainLinks.size())).subtract(this.chainAnchor);
               Quaternionf twist = (new Quaternionf(rot)).rotateY(i % 2 == 0 ? 0.0F : ((float)Math.PI / 2F));
               ((DisplayFx.Handle)this.chainLinks.get(i)).moveNow(DisplayFx.Pose.box(DisplayFx.vec(center), twist, new Vector3f(1.0F, step * 1.05F, 1.0F)), 1);
            }

         }
      }
   }

   private void releaseChain() {
      for(DisplayFx.Handle link : this.chainLinks) {
         link.kill();
      }

      this.chainLinks.clear();
      if (this.chained != null) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var4;
            level.sendParticles(ParticleTypes.SOUL, this.chained.getX(), this.chained.getY() + 1.0D, this.chained.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.03D);
         }
      }

      this.chained = null;
      this.chainAnchor = null;
   }

   private boolean tickDeathCharge(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         Vec3 dir = horizontal(target.position().subtract(this.position()));
         dir = dir.lengthSqr() < 1.0E-4D ? this.forward() : dir.normalize();
         this.moveAnchor = this.position().subtract(dir.scale(4.0D));
         this.cinemaYaw = (float)(Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.charge").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}), true);
         }
      }

      Vec3 dir = facing((double)this.cinemaYaw);
      Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);
      if (k < 22 && k % 2 == 0) {
         for(int edge = -1; edge <= 1; edge += 2) {
            for(int i = 0; i < 34; i += 2) {
               Vec3 p = this.moveAnchor.add(dir.scale((double)i)).add(side.scale((double)edge * 3.0D));
               tellParticles(level, ParticleTypes.SOUL, p.x, this.groundY(level, p.x, p.z, this.moveAnchor.y) + 0.1D, p.z, 1, 0.1D, 0.0D, 0.1D, 0.0D);
            }
         }

         if (k % 6 == 0) {
            level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0F, 0.5F);
         }
      }

      if (k == 22) {
         List<SkeletonHorse> horses = new ArrayList();
         List<DreadSkeletonEntity> riders = new ArrayList();

         for(double off : new double[]{-1.8D, 0.0D, 1.8D}) {
            Vec3 at = this.moveAnchor.add(side.scale(off)).subtract(dir.scale(Math.abs(off) * 0.5D));
            SkeletonHorse horse = (SkeletonHorse)EntityType.SKELETON_HORSE.create(level);
            DreadSkeletonEntity rider = (DreadSkeletonEntity)((EntityType)LbEntities.DREAD_SKELETON.get()).create(level);
            if (horse != null && rider != null) {
               double y = this.groundY(level, at.x, at.z, this.moveAnchor.y);
               horse.moveTo(at.x, y, at.z, this.cinemaYaw, 0.0F);
               horse.setNoAi(true);
               horse.setInvulnerable(true);
               horse.addTag("legendarybosses.fx");
               level.addFreshEntity(horse);
               rider.moveTo(at.x, y, at.z, this.cinemaYaw, 0.0F);
               rider.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(at)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
               rider.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
               rider.serve(this, DreadSkeletonEntity.Role.SWORDSMAN);
               rider.setNoAi(true);
               rider.setInvulnerable(true);
               rider.addTag("legendarybosses.fx");
               level.addFreshEntity(rider);
               rider.startRiding(horse, true);
               horses.add(horse);
               riders.add(rider);
               level.sendParticles(ParticleTypes.SOUL, at.x, y + 1.0D, at.z, 12, 0.4D, 0.6D, 0.4D, 0.05D);
            }
         }

         this.effects.add(new NaeusEntity.Cavalry(horses, riders, dir, 40));
         level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      return k >= 26;
   }

   private boolean tickRally(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("command");
         Vec3 spot = this.position().subtract(this.forward().scale(3.0D));
         this.moveAnchor = new Vec3(spot.x, this.groundY(level, spot.x, spot.z, this.getY()), spot.z);
         this.dfx().boneHand(this.moveAnchor, this.getYRot(), 0, 14);
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.5F, 0.7F);
      }

      if (k == 10) {
         DreadSkeletonEntity bearer = (DreadSkeletonEntity)((EntityType)LbEntities.DREAD_SKELETON.get()).create(level);
         if (bearer == null) {
            return true;
         }

         bearer.moveTo(this.moveAnchor.x, this.moveAnchor.y, this.moveAnchor.z, this.getYRot(), 0.0F);
         bearer.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(this.moveAnchor)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
         bearer.setCanPickUpLoot(false);
         bearer.serve(this, DreadSkeletonEntity.Role.BANNER);
         level.addFreshEntity(bearer);
         this.groundBurst(level, this.moveAnchor, 14);
         this.dfx().soulFlames(this.moveAnchor, 6, 1.5D, 16);
         this.rally = new NaeusEntity.Rally(bearer, 400);
         this.effects.add(this.rally);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.rally").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      return k >= 18;
   }

   private boolean tickSoulSiphon(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("siphon");
         this.siphoned.clear();

         for(ServerPlayer player : this.getBossBarPlayers()) {
            if (!player.isCreative() && !player.isSpectator() && player.distanceTo(this) < 14.0F && this.hasLineOfSight(player)) {
               this.siphoned.add(player);
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 0.5F);
         if (this.siphoned.isEmpty()) {
            return true;
         }
      }

      Vec3 chest = this.position().add(0.0D, 1.4D, 0.0D);
      Iterator<ServerPlayer> it = this.siphoned.iterator();

      while(it.hasNext()) {
         ServerPlayer player = (ServerPlayer)it.next();
         if (player.isAlive() && player.level() == level && !(player.distanceTo(this) > 18.0F) && this.hasLineOfSight(player)) {
            Vec3 from = player.position().add(0.0D, 1.1D, 0.0D);
            if (k % 2 == 0) {
               Vec3 d = chest.subtract(from);

               for(int i = 0; i < 12; ++i) {
                  double f = ((double)i + (double)k * 0.35D) % 12.0D / 12.0D;
                  Vec3 p = from.add(d.scale(f)).add(0.0D, Math.sin(f * Math.PI) * 0.4D, 0.0D);
                  level.sendParticles((ParticleOptions)(i % 3 == 0 ? VIOLET_SMALL : ParticleTypes.SOUL_FIRE_FLAME), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (k > 0 && k % 10 == 0 && player.hurt(this.damageSources().mobAttack(this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.2F)) {
               this.heal(this.getMaxHealth() * 0.002F);
               level.sendParticles(ParticleTypes.SOUL, chest.x, chest.y, chest.z, 4, 0.3D, 0.3D, 0.3D, 0.02D);
            }
         } else {
            level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.05D);
            level.playSound((Player)null, player.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5F, 1.2F);
            player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.siphon_broken").withStyle(ChatFormatting.GRAY), true);
            it.remove();
         }
      }

      if (k % 12 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F, 0.7F);
      }

      return k > 4 && this.siphoned.isEmpty() || k >= 70;
   }

   private boolean tickGraveyard(ServerLevel level, LivingEntity target, int k) {
      int count = 8;
      int first = 22;
      if (k == 0) {
         this.anim("raise_dead");
         this.graves.clear();
         Vec3 c = target.position().add(this.targetVelocity.scale(10.0D));
         this.graves.add(c);

         for(int tries = 0; this.graves.size() < count && tries < 60; ++tries) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double d = 2.5D + this.random.nextDouble() * 6.5D;
            Vec3 p = c.add(Math.cos(a) * d, 0.0D, Math.sin(a) * d);
            if (this.graves.stream().allMatch((gx) -> horizontal(gx.subtract(p)).length() > 2.3D)) {
               this.graves.add(p);
            }
         }

         for(int i = 0; i < this.graves.size(); ++i) {
            Vec3 p = (Vec3)this.graves.get(i);
            Vec3 ground = new Vec3(p.x, this.groundY(level, p.x, p.z, target.getY()), p.z);
            this.graves.set(i, ground);
            this.dfx().tombstone(ground, (float)this.random.nextInt(360), i * 2, first + i * 4 + 14);
         }

         level.playSound((Player)null, target.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      for(int i = 0; i < this.graves.size(); ++i) {
         Vec3 g = (Vec3)this.graves.get(i);
         int at = first + i * 4;
         if (k < at && k > i * 2 + 6 && k % 3 == 0) {
            tellParticles(level, ParticleTypes.SOUL, g.x, g.y + 0.2D, g.z, 2, 0.6D, 0.05D, 0.6D, 0.01D);
         }

         if (k == at) {
            this.dfx().geyser(g, 4.0F, 8);
            this.groundBurst(level, g, 12);
            level.playSound((Player)null, BlockPos.containing(g), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.7F);
            level.playSound((Player)null, BlockPos.containing(g), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.2F, 0.5F);

            for(LivingEntity victim : this.victims((new AABB(g, g)).inflate(1.9D, 3.0D, 1.9D))) {
               if (horizontal(victim.position().subtract(g)).length() <= 1.9D && this.strike(victim, 1.1F)) {
                  this.soulBurn(victim);
                  victim.setDeltaMovement(victim.getDeltaMovement().x, 0.9D, victim.getDeltaMovement().z);
                  victim.hurtMarked = true;
               }
            }

            if (i == 0) {
               this.pulse(1);
            }
         }
      }

      return k >= first + this.graves.size() * 4 + 6;
   }

   private boolean tickRequiem(ServerLevel level, LivingEntity target, int k) {
      float scale = 14.0F;
      float sky = 22.0F;
      float radius = 4.6F;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("sky");
         this.cinemaYaw = this.getYRot();
         this.requiemOrigin = new Vec3(target.getX(), this.groundY(level, target.getX(), target.getZ(), target.getY()), target.getZ());
         this.moveAnchor = this.requiemOrigin;
         this.requiemSword = this.dfx().giantBlade(this.bladeStack(), this.requiemOrigin, this.cinemaYaw, new Vec3(0.0D, (double)sky, 0.0D), scale, 16, 120);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2.5F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.requiem").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      if (k < 40) {
         this.faceTowards(target);
         if (k % 3 == 0) {
            this.moveAnchor = new Vec3(target.getX(), this.groundY(level, target.getX(), target.getZ(), target.getY()), target.getZ());
            if (k >= 18) {
               this.requiemSword.place(this.moveAnchor.subtract(this.requiemOrigin).add(0.0D, (double)sky, 0.0D), scale, 3);
            }

            for(int i = 0; i < 24; ++i) {
               double a = (double)i * Math.PI / 12.0D;
               tellParticles(level, VIOLET_SMALL, this.moveAnchor.x + Math.cos(a) * (double)radius, this.moveAnchor.y + 0.15D, this.moveAnchor.z + Math.sin(a) * (double)radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
         }
      }

      if (k == 40) {
         this.dfx().staticRing(this.moveAnchor, radius, 26, 0, 0.18F);
         this.dfx().staticRing(this.moveAnchor, radius * 0.45F, 26, 1, 0.12F);
         level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3.0F, 0.5F);
      }

      if (k > 54 && k < 60) {
         for(int i = 0; i < 6; ++i) {
            double y = this.moveAnchor.y + (double)(60 - k) * 3.6D + this.random.nextDouble() * 10.0D;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.moveAnchor.x, y, this.moveAnchor.z, 3, 0.6D, 0.8D, 0.6D, 0.02D);
         }
      }

      if (k == 54) {
         this.anim("execute");
         this.requiemSword.place(this.moveAnchor.subtract(this.requiemOrigin).add(0.0D, -1.4D, 0.0D), scale, 6);
      }

      if (k == 60) {
         this.pulse(3);
         this.lightning(level, this.moveAnchor, true);
         level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
         level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.dfx().ring(this.moveAnchor, 0.5F, 10.0F, 10, 0, 0.6F);
         this.dfx().cracks(this.moveAnchor, 16, 3.0D, 8.0D, 60);
         this.dfx().soulFlames(this.moveAnchor, 14, 5.0D, 30);
         this.groundBurst(level, this.moveAnchor, 40);

         for(LivingEntity victim : this.victims((new AABB(this.moveAnchor, this.moveAnchor)).inflate((double)radius, 4.0D, (double)radius))) {
            Vec3 away = horizontal(victim.position().subtract(this.moveAnchor));
            double d = away.length();
            if (d <= (double)radius && this.strike(victim, d < 2.0D ? 2.4F : 1.6F)) {
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.4D, 0.7D);
            }
         }
      }

      if (k == 100 && this.requiemSword != null) {
         this.requiemSword.place(this.moveAnchor.subtract(this.requiemOrigin).add(0.0D, -1.4D, 0.0D), 0.0F, 12);
      }

      return k >= 72;
   }

   private boolean tickMarch(ServerLevel level, LivingEntity target, int k) {
      int lanesEnd = 78;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         this.cinema(true);
         this.pulse(1);
         this.marchAngle = Math.atan2(target.getZ() - this.getZ(), target.getX() - this.getX());
         this.marchLanes.clear();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2.5F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.march").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      if (k < lanesEnd) {
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.faceTowards(target);
         if (k % 18 == 0 && k / 18 < 3) {
            int lane = k / 18;
            if (lane > 0) {
               this.marchAngle += Math.toRadians(55.0D + this.random.nextDouble() * 25.0D) * (lane % 2 == 0 ? 1.0D : -1.0D);
            }

            Vec3 dir = new Vec3(Math.cos(this.marchAngle), 0.0D, Math.sin(this.marchAngle));
            double gy = this.groundY(level, target.getX(), target.getZ(), target.getY());
            Vec3 through = new Vec3(target.getX(), gy, target.getZ());
            Vec3 from = through.subtract(dir.scale(13.0D));
            Vec3 to = through.add(dir.scale(13.0D));
            this.marchLanes.add(new Vec3[]{from, to, new Vec3((double)k, 0.0D, 0.0D)});
            Vec3 side = (new Vec3(-dir.z, 0.0D, dir.x)).scale(1.5D);
            this.dfx().cut(from.add(side).add(0.0D, 0.05D, 0.0D), to.add(side).add(0.0D, 0.05D, 0.0D), 0.18F, 28);
            this.dfx().cut(from.subtract(side).add(0.0D, 0.05D, 0.0D), to.subtract(side).add(0.0D, 0.05D, 0.0D), 0.18F, 28);
            level.playSound((Player)null, BlockPos.containing(from), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.6F + (float)lane * 0.15F);
         }

         for(Vec3[] lane : this.marchLanes) {
            int t = k - (int)lane[2].x;
            Vec3 from = lane[0];
            Vec3 to = lane[1];
            Vec3 dir = to.subtract(from).normalize();
            if (t >= 0 && t < 12 && t % 3 == 0) {
               for(double d = 0.0D; d <= 26.0D; d += 2.0D) {
                  Vec3 p = from.add(dir.scale(d));
                  tellParticles(level, ParticleTypes.SOUL_FIRE_FLAME, p.x, this.groundY(level, p.x, p.z, p.y) + 0.15D, p.z, 1, 0.4D, 0.0D, 0.4D, 0.0D);
               }
            }

            if (t == 12) {
               level.playSound((Player)null, BlockPos.containing(from), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.5F, 0.6F);
               level.playSound((Player)null, BlockPos.containing(from), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 3.0F, 0.6F);
               this.pulse(1);
            }

            if (t >= 12 && t < 24) {
               double front0 = 26.0D * (double)(t - 12) / 12.0D;
               double front1 = 26.0D * (double)(t - 12 + 1) / 12.0D;
               Vec3 a = from.add(dir.scale(front0));
               Vec3 b = from.add(dir.scale(front1));
               Vec3 g = new Vec3(b.x, this.groundY(level, b.x, b.z, b.y), b.z);
               this.dfx().geyser(g, 3.2F, 10);
               this.dfx().boneBurst(g.add(0.0D, 1.2D, 0.0D), 3, 0.8D, 10);
               level.sendParticles(ParticleTypes.SOUL, g.x, g.y + 1.0D, g.z, 6, 0.8D, 0.6D, 0.8D, 0.04D);
               if ((t - 12) % 3 == 0) {
                  level.playSound((Player)null, BlockPos.containing(g), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0F, 0.5F);
               }

               for(LivingEntity victim : this.victims((new AABB(a, b)).inflate(2.5D, 3.0D, 2.5D))) {
                  if (!this.marchHits.contains(victim.getId() * 8 + this.marchLanes.indexOf(lane))) {
                     Vec3 rel = victim.position().subtract(from);
                     double along = rel.x * dir.x + rel.z * dir.z;
                     double across = Math.abs(rel.x * -dir.z + rel.z * dir.x);
                     if (across <= 1.5D + (double)victim.getBbWidth() * 0.5D && along >= front0 - 1.5D && along <= front1 + 1.0D) {
                        this.marchHits.add(victim.getId() * 8 + this.marchLanes.indexOf(lane));
                        if (this.strike(victim, 1.0F)) {
                           this.soulBurn(victim);
                           this.knock(victim, dir, 1.1D, 0.5D);
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         int f = k - lanesEnd;
         if (f == 0) {
            this.anim("plunge");
            Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
            this.moveAnchor = ground;
            this.dfx().staticRing(ground, 7.0F, 20, 0, 0.22F);
            this.dfx().staticRing(ground, 2.0F, 26, 1, 0.2F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3.0F, 0.5F);
         }

         Vec3 ground = this.moveAnchor;
         if (f >= 16) {
            if (f == 16) {
               this.cinema(false);
               this.pulse(3);
               this.lightning(level, ground, true);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3.0F, 0.5F);
               this.dfx().ring(ground, 2.0F, 9.0F, 9, 1, 0.7F);
               this.dfx().soulFlames(ground, 18, 7.0D, 30);
               this.dfx().cracks(ground, 14, 2.5D, 7.0D, 70);
               this.groundBurst(level, ground, 40);

               for(LivingEntity victim : this.victims((new AABB(ground, ground)).inflate(7.0D, 4.0D, 7.0D))) {
                  Vec3 away = horizontal(victim.position().subtract(ground));
                  double d = away.length();
                  if (d > 2.0D && d <= 7.0D && this.strike(victim, 1.7F)) {
                     this.soulBurn(victim);
                     this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.3D, 0.7D);
                  }
               }

               this.chainNext = NaeusEntity.Move.BROKEN;
               return true;
            } else {
               return false;
            }
         } else {
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            if (f % 2 == 0) {
               for(int i = 0; i < 30; ++i) {
                  double a = (double)i * Math.PI / 15.0D + (double)f * 0.1D;
                  tellParticles(level, VIOLET_SMALL, ground.x + Math.cos(a) * 7.0D, ground.y + 0.15D, ground.z + Math.sin(a) * 7.0D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            return false;
         }
      }
   }

   private boolean tickBroken(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("broken");
         this.execution.open();
         this.pulse(2);
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.dfx().staticRing(ground, 1.6F, this.execution.tier.window, 0, 0.12F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k % 4 == 0) {
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.4D, this.getZ(), 2, 0.4D, 0.2D, 0.4D, 0.02D);
         level.sendParticles(VIOLET_SMALL, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.3D, 0.5D, 0.3D, 0.0D);
      }

      if (k % 15 == 7) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.0F, 0.4F + (float)k * 0.004F);
         this.dfx().sparks(this.position().add(this.forward().scale(0.9D)).add(0.0D, 0.2D, 0.0D), 6, 0.4D, 8);
      }

      return k >= this.execution.tier.window;
   }

   private boolean tickExecuted(ServerLevel level, int k) {
      LegendExecution.Step step = this.execution.tick(level, k);
      Vec3 chest = this.position().add(0.0D, 1.3D, 0.0D);
      if (k == 0) {
         this.anim("executed");
         this.cinema(true);
         this.pulse(3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2.0F, 1.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_HURT, SoundSource.HOSTILE, 2.0F, 0.5F);
         Vec3 away = this.execution.away();
         float yaw = (float)Math.toDegrees(Math.atan2(-away.x, away.z));
         this.dfx().slashArc(chest, yaw, 35.0F, 2.6F, -110.0F, 110.0F, 2, 10, 1.1F);
         this.dfx().sparks(chest, 30, 1.2D, 12);
         this.dfx().boneBurst(chest, 14, 1.6D, 16);
         level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.sendParticles(ParticleTypes.SOUL, chest.x, chest.y, chest.z, 30, 0.6D, 0.6D, 0.6D, 0.08D);
      }

      if (step == LegendExecution.Step.LANDED) {
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.pulse(2);
         this.dfx().ring(ground, 0.4F, 6.5F, 8, 0, 0.5F);
         this.dfx().cracks(ground, 9, 2.0D, 5.5D, 34);
         this.dfx().soulFlames(ground, 8, 2.5D, 24);
         this.groundBurst(level, ground, 24);
      }

      if (k == 28) {
         this.cinema(false);
      }

      if (step == LegendExecution.Step.DOWN && k % 3 == 0) {
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.5D, this.getZ(), 2, 0.4D, 0.2D, 0.4D, 0.03D);
      }

      return k >= 46;
   }

   private ItemStack bladeStack() {
      return this.getMainHandItem().isEmpty() ? new ItemStack((ItemLike)LbItems.DREAD_BLADE.get()) : this.getMainHandItem().copy();
   }

   private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0E-6D, ab.lengthSqr()), 0.0D, 1.0D);
      return p.distanceTo(a.add(ab.scale(t)));
   }

   private boolean tickIntro(ServerLevel level, int k) {
      if (k == 0) {
         LivingEntity look = (LivingEntity)(this.getTarget() != null ? this.getTarget() : level.getNearestPlayer(this, 48.0D));
         if (look != null) {
            this.faceTowards(look);
         }

         this.cinemaYaw = this.getYRot();
         this.moveAnchor = this.position();
         this.anim("intro");
         this.cinema(true);
         this.dfx().cracks(this.position(), 12, 1.5D, 4.5D, 120);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      if (k < 48) {
         if (k % 3 == 0) {
            this.groundBurst(level, this.position(), 4);
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.3D, this.getZ(), 2, 0.4D, 0.1D, 0.4D, 0.03D);
         }

         if (k % 12 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
            this.dfx().soulFlames(this.position(), 3, 2.5D, 14);
         }
      }

      if (k == 24 || k == 48) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 72) {
         Vec3 eyes = this.getEyePosition().add(this.forward().scale(0.3D));
         level.sendParticles(VIOLET, eyes.x, eyes.y, eyes.z, 10, 0.15D, 0.05D, 0.15D, 0.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.0F, 0.6F);
         this.pulse(1);
      }

      if (k == 88) {
         this.introRelease(level);
      }

      if (k == 120) {
         this.cinema(false);
      }

      return k >= 140;
   }

   private void introRelease(ServerLevel level) {
      this.pulse(3);
      this.lightning(level, this.position(), true);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
      this.dfx().ring(this.position(), 0.5F, 14.0F, 10, 0, 0.6F);
      this.dfx().ring(this.position(), 0.5F, 10.0F, 14, 1, 0.3F);
      this.dfx().soulFlames(this.position(), 16, 6.0D, 30);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(6.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.2D, 0.4D);
      }

      Component title = Component.literal("NAEUS").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD});
      Component subtitle = Component.translatable("title.legendarybosses.naeus.subtitle").withStyle(new ChatFormatting[]{ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC});

      for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(2, 50, 16));
         player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
         player.connection.send(new ClientboundSetTitleTextPacket(title));
      }

   }

   private void checkPhaseThresholds() {
      if ((this.currentMove == null || !this.currentMove.cinematic()) && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         NaeusEntity.Phase phase = this.getPhase();
         if (phase == NaeusEntity.Phase.DUELIST && healthFraction <= 0.66F) {
            this.beginPhaseShift(NaeusEntity.Phase.GENERAL);
         } else if (phase == NaeusEntity.Phase.GENERAL && healthFraction <= 0.33F) {
            this.beginPhaseShift(NaeusEntity.Phase.DREAD);
         }

      }
   }

   private void beginPhaseShift(NaeusEntity.Phase next) {
      if (this.currentMove != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            this.chainNext = null;
            this.finishMove(serverLevel);
         }
      }

      this.chainNext = null;
      this.pendingPhase = next;
      this.startMove(NaeusEntity.Move.PHASE_SHIFT, this.getTarget());
   }

   private boolean tickPhaseShift(ServerLevel level, int k) {
      NaeusEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      if (k == 0) {
         this.moveAnchor = this.position();
         this.cinemaYaw = this.getYRot();
         this.cinema(true);
         this.anim(next == NaeusEntity.Phase.DREAD ? "phase_dread" : "phase_general");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      if (next == NaeusEntity.Phase.GENERAL) {
         if (k == 8) {
            this.pulse(2);
            Vec3 tip = this.moveAnchor.add(facing((double)this.cinemaYaw).scale(1.0D));
            Vec3 ground = new Vec3(tip.x, this.groundY(level, tip.x, tip.z, tip.y), tip.z);
            this.dfx().cracks(ground, 16, 3.0D, 9.0D, 70);
            this.dfx().ring(ground, 0.5F, 10.0F, 12, 0, 0.4F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.6F);
         }

         if (k == 12) {
            for(int i = 0; i < 12; ++i) {
               double a = ((double)i + this.random.nextDouble() * 0.7D) * Math.PI / 6.0D;
               double r = 4.0D + this.random.nextDouble() * 4.5D;
               Vec3 at = this.moveAnchor.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r);
               this.dfx().boneHand(new Vec3(at.x, this.groundY(level, at.x, at.z, this.moveAnchor.y), at.z), (float)Math.toDegrees(a) + 90.0F, this.random.nextInt(18), 26 + this.random.nextInt(14));
            }
         }

         if (k > 12 && k < 50 && k % 6 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.4F + (float)k / 100.0F);
            this.groundBurst(level, this.moveAnchor.add((this.random.nextDouble() - 0.5D) * 12.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 12.0D), 6);
         }

         if (k == 50) {
            this.summonCooldown = 1400;
            this.phaseBurst(level, next);
            int count = Math.min(6, 8 - this.minionCount());

            for(int i = 0; i < count; ++i) {
               this.raiseMinion(level, this.minionSpot(level, i, count, 5.0D, 7.0D), i % 2 == 0 ? DreadSkeletonEntity.Role.ARCHER : DreadSkeletonEntity.Role.SWORDSMAN);
            }
         }

         return k >= 90;
      } else {
         if (k == 4) {
            for(ServerPlayer player : this.getBossBarPlayers()) {
               player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 110, 0, false, false));
            }

            level.playSound((Player)null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5F, 0.5F);
         }

         if (k < 52 && k % 10 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.5F + (float)k / 120.0F);
            this.dfx().soulFlames(this.moveAnchor, 3, 4.0D, 14);
         }

         if (k == 41) {
            Vec3 eyes = this.getEyePosition().add(this.forward().scale(0.3D));
            level.sendParticles(VIOLET, eyes.x, eyes.y, eyes.z, 14, 0.15D, 0.05D, 0.15D, 0.0D);
         }

         if (k == 60) {
            Vec3 tip = this.position().add(0.0D, 4.0D, 0.0D);
            this.lightning(level, tip, false);
            this.lightning(level, this.position(), true);
            this.phaseBurst(level, next);
         }

         if (k == 76) {
            this.pulse(2);
            Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
            this.dfx().ring(ground, 0.5F, 9.0F, 10, 1, 0.5F);
            this.dfx().cracks(ground, 14, 3.0D, 8.0D, 60);

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(8.0D))) {
               Vec3 away = horizontal(victim.position().subtract(this.position()));
               this.strike(victim, 0.4F);
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.0D, 0.5D);
            }
         }

         return k >= 100;
      }
   }

   private void phaseBurst(ServerLevel level, NaeusEntity.Phase next) {
      this.pendingPhase = null;
      this.setPhase(next);
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.4F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
      level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D, this.getZ(), 60, 0.4D, 0.8D, 0.4D, 0.15D);
      Vec3 ground = this.moveAnchor != null ? this.moveAnchor : this.position();
      this.dfx().ring(ground, 0.5F, 16.0F, 12, 0, 0.6F);
      this.dfx().ring(ground, 0.5F, 11.0F, 16, 1, 0.3F);
      this.dfx().soulFlames(ground, 14, 7.0D, 30);
      String messageKey = next == NaeusEntity.Phase.GENERAL ? "message.legendarybosses.naeus.phase_general" : "message.legendarybosses.naeus.phase_dread";

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable(messageKey));
      }

      if (next == NaeusEntity.Phase.GENERAL) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
      } else if (next == NaeusEntity.Phase.DREAD) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 0, false, false));
      }

   }

   public void die(DamageSource source) {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != NaeusEntity.Move.DEATH) {
               this.deathSource = source;
               Entity var4 = source.getEntity();
               Player var10001;
               if (var4 instanceof Player) {
                  Player player = (Player)var4;
                  var10001 = player;
               } else {
                  var10001 = this.lastHurtByPlayer;
               }

               this.deathKiller = var10001;
               this.beginDeathCinematic(serverLevel);
            }

            return;
         }
      }

      super.die(source);
   }

   private void beginDeathCinematic(ServerLevel level) {
      this.chainNext = null;
      if (this.currentMove != null) {
         this.finishMove(level);
      }

      this.chainNext = null;
      this.pendingPhase = null;

      for(NaeusEntity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();
      this.vfx().clear();
      this.dfx().cancel(this.position());
      this.startMove(NaeusEntity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.cinemaYaw = this.getYRot();
         this.anim("death");
         this.cinema(true);
         this.releaseGrasps();
         this.graspsOut = 0;
         this.nextBeat = 30;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_DEATH, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(DreadSkeletonEntity skeleton : level.getEntitiesOfClass(DreadSkeletonEntity.class, this.getBoundingBox().inflate(96.0D), (s) -> this.getUUID().equals(s.master()) && s.role() != DreadSkeletonEntity.Role.FOLLOWER)) {
            this.dfx().boneBurst(skeleton.position().add(0.0D, 1.0D, 0.0D), 10, 1.5D, 16);
            skeleton.crumble();
         }

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.death_line_0").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k == 20) {
         boolean held = !this.getMainHandItem().isEmpty();
         ItemStack sword = this.bladeStack();
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
         if (held) {
            Vec3 at = this.moveAnchor.add(facing((double)this.cinemaYaw).scale(1.6D));
            Vec3 ground = new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
            this.dfx().plantedSword(sword, ground, this.cinemaYaw, 6, 200);
            level.playSound((Player)null, BlockPos.containing(ground), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 0.6F);
         }
      }

      if (k > 20 && k % 4 == 0) {
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.8D, this.getZ(), 2 + k / 30, 0.3D, 0.6D, 0.3D, 0.03D);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.2D, this.getZ(), 2, 0.6D, 0.1D, 0.6D, 0.01D);
      }

      if (k > 40 && k % 15 == 0) {
         this.dfx().boneBurst(this.position().add(0.0D, 1.0D, 0.0D), 3 + k / 30, 1.2D, 14);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 1.0F, 0.5F);
      }

      if (k >= 30 && k < 200) {
         this.tickThroes(level, k);
      }

      if (k == 150) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.4F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.death_line_1").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      if (k == 200) {
         this.throesBlast(level);
         this.deathClimax(level);
      }

      return false;
   }

   private void tickThroes(ServerLevel level, int k) {
      Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
      int left = 200 - k;
      if (k == 30) {
         this.cinema(false);
         this.pulse(2);
         this.dfx().staticRing(ground, 10.0F, left, 0, 0.35F);
         this.dfx().cracks(ground, 10, 1.5D, 4.0D, left);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.4F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.death_line_throes").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC}));
         }
      }

      if (k >= this.nextBeat) {
         this.nextBeat = k + Math.max(4, left / 8);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.6F + (float)(k - 30) / 300.0F);
      }

      if (k % 2 == 0) {
         int count = 1 + (k - 30) / 40;
         level.sendParticles(VIOLET_SMALL, this.getX(), this.getY() + 1.0D, this.getZ(), count, 0.3D, 0.4D, 0.3D, 0.0D);
      }

      if (this.graspsOut < 10 && (k - 30) % 8 == 0) {
         this.spawnGrasp(level);
      }

      this.tickGrasps(level);
      if (left == 40) {
         this.dfx().ring(ground, 10.0F, 0.5F, 40, 0, 0.5F);
      }

      if (left <= 40 && left % 10 == 0) {
         this.pulse(1);
         level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D, this.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.08D);
      }

   }

   private void spawnGrasp(ServerLevel level) {
      NaeusGraspEntity hand = (NaeusGraspEntity)((EntityType)LbEntities.NAEUS_GRASP.get()).create(level);
      if (hand != null) {
         ++this.graspsOut;
         hand.setOwner(this);
         hand.born = this.tickCount;
         Vec3 root = this.graspRoot(hand);
         hand.moveTo(root.x, root.y - (double)hand.getBbHeight() * 0.5D, root.z, 0.0F, 0.0F);
         level.addFreshEntity(hand);
         this.grasps.add(hand);
         level.sendParticles(VIOLET, root.x, root.y, root.z, 6, 0.1D, 0.1D, 0.1D, 0.0D);
         level.playSound((Player)null, BlockPos.containing(root), SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.4F + this.random.nextFloat() * 0.2F);
         level.playSound((Player)null, BlockPos.containing(root), SoundEvents.BONE_BLOCK_HIT, SoundSource.HOSTILE, 1.5F, 0.6F);
      }
   }

   private Vec3 graspRoot(NaeusGraspEntity hand) {
      double angle = (double)hand.getId() * 2.3999632D;
      int seed = hand.getId() * -1640531535;
      double height = 0.75D + (double)Math.floorMod(seed >>> 8, 100) / 100.0D * 0.65D;
      return this.position().add(Math.cos(angle) * 0.32D, height, Math.sin(angle) * 0.32D);
   }

   private Vec3 graspRest(NaeusGraspEntity hand) {
      double angle = (double)hand.getId() * 2.3999632D;
      double t = (double)this.tickCount + (double)hand.getId() * 7.0D;
      double r = 1.9D + 0.3D * Math.sin(t * 0.12D);
      return this.position().add(Math.cos(angle) * r, 1.3D + 0.35D * Math.sin(t * 0.1D + angle), Math.sin(angle) * r);
   }

   private Vec3 holdPoint(ServerPlayer player) {
      Vec3 toward = horizontal(this.position().subtract(player.position()));
      toward = toward.lengthSqr() < 1.0E-4D ? Vec3.ZERO : toward.normalize();
      return player.position().add(toward.scale(0.8D)).add(0.0D, 0.95D, 0.0D);
   }

   private boolean canGrasp(ServerPlayer player, double range) {
      return player.isAlive() && !player.isRemoved() && !player.isSpectator() && !player.isCreative() && player.level() == this.level() && player.distanceToSqr(this) <= range * range;
   }

   private void tickGrasps(ServerLevel level) {
      this.grasps.removeIf((handx) -> !handx.isAlive() || handx.isRemoved());
      Map<ServerPlayer, Integer> taken = new HashMap();

      for(NaeusGraspEntity hand : this.grasps) {
         if (hand.victim != null) {
            taken.merge(hand.victim, 1, Integer::sum);
         }
      }

      Map<ServerPlayer, Integer> held = new HashMap();

      for(NaeusGraspEntity hand : this.grasps) {
         ServerPlayer victim = hand.victim;
         if (victim != null && !this.canGrasp(victim, 20.0D)) {
            taken.merge(victim, -1, Integer::sum);
            hand.setVictim((ServerPlayer)null, false);
            victim = null;
         }

         boolean out = this.tickCount - hand.born >= 8;
         if (victim == null && out) {
            victim = this.nearestGraspable(level, hand, taken);
            if (victim != null) {
               taken.merge(victim, 1, Integer::sum);
               hand.setVictim(victim, false);
            }
         }

         Vec3 center = hand.position().add(0.0D, (double)hand.getBbHeight() * 0.5D, 0.0D);
         if (victim != null && hand.gripping()) {
            center = this.holdPoint(victim);
            held.merge(victim, 1, Integer::sum);
            MobEffectInstance slow = victim.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (slow == null || slow.getDuration() < 30) {
               victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, true));
            }
         } else {
            Vec3 goal = victim != null ? this.holdPoint(victim) : this.graspRest(hand);
            double speed = out ? 0.9D : 0.25D;
            Vec3 step = goal.subtract(center);
            double d = step.length();
            center = d <= speed ? goal : center.add(step.scale(speed / d));
            if (victim != null && center.distanceToSqr(goal) < 0.36D) {
               hand.setVictim(victim, true);
               level.playSound((Player)null, victim.blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 1.5F, 0.5F);
               level.playSound((Player)null, victim.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5F, 0.6F);
               level.sendParticles(VIOLET, goal.x, goal.y, goal.z, 8, 0.2D, 0.2D, 0.2D, 0.0D);
            }
         }

         hand.drive(center.subtract(0.0D, (double)hand.getBbHeight() * 0.5D, 0.0D));
      }

      this.graspBleed.keySet().retainAll(held.keySet());

      for(Map.Entry<ServerPlayer, Integer> entry : held.entrySet()) {
         ServerPlayer player = (ServerPlayer)entry.getKey();
         if (this.graspBleed.merge(player, 1, Integer::sum) >= 30) {
            this.graspBleed.put(player, 0);
            player.invulnerableTime = 0;
            player.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(GRASP_DAMAGE), this), 1.0F);
         }

         Vec3 to = horizontal(this.position().subtract(player.position()));
         double d = to.length();
         Vec3 motion = player.getDeltaMovement();
         double y = Math.min(motion.y, 0.42D);
         if (d > 1.4D) {
            double pull = Math.min(d - 1.4D, entry.getValue() >= 2 ? 0.3D : 0.2D);
            Vec3 v = to.scale(pull / d);
            player.setDeltaMovement(v.x, y, v.z);
         } else {
            player.setDeltaMovement(0.0D, y, 0.0D);
         }

         player.hurtMarked = true;
      }

   }

   private ServerPlayer nearestGraspable(ServerLevel level, NaeusGraspEntity hand, Map<ServerPlayer, Integer> taken) {
      ServerPlayer best = null;
      double bestDist = Double.MAX_VALUE;

      for(ServerPlayer player : level.players()) {
         if (this.canGrasp(player, 16.0D) && taken.getOrDefault(player, 0) < 2) {
            double d = player.distanceToSqr(hand);
            if (d < bestDist) {
               bestDist = d;
               best = player;
            }
         }
      }

      return best;
   }

   private void releaseGrasps() {
      this.graspBleed.clear();

      for(NaeusGraspEntity hand : this.grasps) {
         if (hand.isAlive()) {
            hand.crumble();
         }
      }

      this.grasps.clear();
   }

   private void throesBlast(ServerLevel level) {
      this.releaseGrasps();
      Vec3 core = this.position().add(0.0D, 1.0D, 0.0D);
      float full = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2.1052632F;

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(11.0D))) {
         double d = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D).distanceTo(core);
         if (!(d > 10.0D)) {
            float near = d <= 3.0D ? 1.0F : (float)(1.0D - (d - 3.0D) / 7.0D);
            victim.invulnerableTime = 0;
            victim.hurt(this.damageSources().explosion(this, this), full * near);
            Vec3 away = horizontal(victim.position().subtract(this.position()));
            this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 0.8D + 1.4D * (double)near, 0.35D + 0.35D * (double)near);
         }
      }

      Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, core.x, core.y, core.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, core.x, core.y, core.z, 80, 1.2D, 0.8D, 1.2D, 0.25D);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.5F);
      this.dfx().ring(ground, 0.5F, 12.0F, 10, 0, 0.8F);
      this.dfx().ring(ground, 0.5F, 10.0F, 14, 1, 0.5F);
      this.dfx().cracks(ground, 18, 3.0D, 10.0D, 60);
   }

   private void deathClimax(ServerLevel level) {
      this.pulse(3);
      this.cinema(false);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3.0F, 0.3F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_DEATH, SoundSource.HOSTILE, 2.0F, 0.4F);
      level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D, this.getZ(), 80, 0.3D, 0.6D, 0.3D, 0.2D);
      this.dfx().boneBurst(this.position().add(0.0D, 1.0D, 0.0D), 40, 2.6D, 22);
      this.dfx().ring(this.position(), 0.5F, 14.0F, 14, 0, 0.4F);
      this.dfx().soulFlames(this.position(), 10, 3.0D, 30);
      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.removeEffect(MobEffects.DARKNESS);
         player.removeEffect((MobEffect)LbEffects.SOUL_BURN.get());
         player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.defeated").withStyle(new ChatFormatting[]{ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_naeus");
         }
      }

      this.setInvisible(true);
      this.finishingDeath = true;
      DamageSource source;
      if (this.deathKiller != null) {
         this.lastHurtByPlayer = this.deathKiller;
         this.lastHurtByPlayerTime = 100;
         source = this.damageSources().playerAttack(this.deathKiller);
      } else {
         source = this.deathSource != null ? this.deathSource : this.damageSources().generic();
      }

      this.setHealth(0.0F);
      this.die(source);
   }

   public boolean isPickable() {
      return super.isPickable() && !this.shadowed;
   }

   private void sink(ServerLevel level) {
      this.shadowed = true;
      this.entityData.set(DATA_SHADOW, true);
      this.getNavigation().stop();
      level.sendParticles(SHADOW, this.getX(), this.getY() + 0.2D, this.getZ(), 20, 0.4D, 0.1D, 0.4D, 0.0D);
   }

   private void rise(ServerLevel level) {
      this.shadowed = false;
      this.entityData.set(DATA_SHADOW, false);
      level.sendParticles(SHADOW, this.getX(), this.getY() + 0.2D, this.getZ(), 20, 0.4D, 0.1D, 0.4D, 0.0D);
      level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.5D, this.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.05D);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.8F);
   }

   private void lightning(ServerLevel level, Vec3 at, boolean loud) {
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null) {
         bolt.moveTo(at.x, at.y, at.z);
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
      }

      if (!loud) {
         level.playSound((Player)null, BlockPos.containing(at), SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 2.0F, 0.8F);
      }

   }

   private void groundBurst(ServerLevel level, Vec3 at, int count) {
      BlockPos below = BlockPos.containing(at.x, at.y - 0.5D, at.z);
      BlockState state = level.getBlockState(below);
      if (!state.isAir()) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y + 0.1D, at.z, count, 0.4D, 0.1D, 0.4D, 0.15D);
      }

   }

   private void lockYaw(float yaw) {
      this.setYRot(yaw);
      this.yRotO = yaw;
      this.yBodyRot = yaw;
      this.yBodyRotO = yaw;
      this.yHeadRot = yaw;
      this.yHeadRotO = yaw;
      this.setXRot(0.0F);
   }

   private static Vec3 behind(LivingEntity target, double dist) {
      Vec3 look = horizontal(target.getViewVector(1.0F));
      look = look.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : look.normalize();
      return target.position().subtract(look.scale(dist));
   }

   private boolean blinkTo(ServerLevel level, Vec3 dest) {
      for(int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) {
         Vec3 candidate = new Vec3(dest.x, Math.floor(dest.y) + (double)dy, dest.z);
         AABB box = this.getDimensions(this.getPose()).makeBoundingBox(candidate);
         BlockPos below = BlockPos.containing(candidate.x, candidate.y - 0.5D, candidate.z);
         if (level.noCollision(this, box) && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
            this.teleportTo(candidate.x, candidate.y, candidate.z);
            this.getNavigation().stop();
            return true;
         }
      }

      return false;
   }

   public void remove(Entity.RemovalReason reason) {
      if (this.level() instanceof ServerLevel) {
         this.releaseGrasps();

         for(NaeusEntity.Effect effect : this.effects) {
            effect.discard();
         }

         this.effects.clear();
         if (this.fx != null) {
            this.fx.clear();
         }
      }

      super.remove(reason);
   }

   private void tickEffects(ServerLevel level) {
      if (!this.effects.isEmpty()) {
         for(NaeusEntity.Effect effect : new ArrayList<NaeusEntity.Effect>(this.effects)) {
            boolean done = effect.tick(level);
            ++effect.age;
            if (done) {
               effect.discard();
               this.effects.remove(effect);
            }
         }

      }
   }

   private static Vec3 facing(double yawDegrees) {
      double yaw = Math.toRadians(yawDegrees);
      return new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
   }

   private Vec3 forward() {
      return facing((double)this.getYRot());
   }

   private Vec3 right() {
      Vec3 forward = this.forward();
      return new Vec3(-forward.z, 0.0D, forward.x);
   }

   private static Vec3 horizontal(Vec3 v) {
      return new Vec3(v.x, 0.0D, v.z);
   }

   private void faceTowards(LivingEntity target) {
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
      this.getLookControl().setLookAt(target, 30.0F, 30.0F);
   }

   private void lunge(double speed) {
      Vec3 forward = this.forward();
      this.setDeltaMovement(forward.x * speed, 0.1D, forward.z * speed);
      this.hasImpulse = true;
   }

   private void trackTargetVelocity(LivingEntity target) {
      Vec3 now = target.position();
      if (this.lastTargetPos != null) {
         Vec3 delta = now.subtract(this.lastTargetPos);
         if (delta.lengthSqr() > 4.0D) {
            delta = Vec3.ZERO;
         }

         this.targetVelocity = this.targetVelocity.scale(0.6D).add(delta.scale(0.4D));
      }

      this.lastTargetPos = now;
   }

   private List<LivingEntity> victims(AABB area) {
      return this.level().getEntitiesOfClass(LivingEntity.class, area, (e) -> {
         if (e != this && e.isAlive() && !e.isSpectator() && !(e instanceof NaeusEntity) && !e.getTags().contains("legendarybosses.fx")) {
            if (!(e instanceof DreadSkeletonEntity)) {
               return true;
            }

            DreadSkeletonEntity skeleton = (DreadSkeletonEntity)e;
            if (skeleton.role() == DreadSkeletonEntity.Role.FOLLOWER) {
               return true;
            }
         }

         return false;
      });
   }

   private boolean strike(LivingEntity victim, float multiplier) {
      if (multiplier <= 0.0F) {
         return false;
      } else {
         float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier;
         boolean hurt = victim.hurt(this.damageSources().mobAttack(this), damage);
         if (hurt) {
            this.flow.hit(victim);
         }

         if (hurt && this.getPhase() != NaeusEntity.Phase.DUELIST && victim instanceof Player) {
            Level _pm3 = this.level();
            if (_pm3 instanceof ServerLevel) {
               ServerLevel level = (ServerLevel)_pm3;
               if (++this.landedHits % 4 == 0 && this.soulEaterCooldown <= 0) {
                  this.soulEaterCooldown = 80;
                  this.heal(this.getMaxHealth() * 0.01F);
                  Vec3 from = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.6D, 0.0D);
                  Vec3 to = this.position().add(0.0D, 1.2D, 0.0D);

                  for(int i = 0; i <= 8; ++i) {
                     Vec3 p = from.add(to.subtract(from).scale((double)i / 8.0D));
                     level.sendParticles(ParticleTypes.SOUL, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                  }

                  level.sendParticles(VIOLET, to.x, to.y, to.z, 10, 0.3D, 0.5D, 0.3D, 0.0D);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 1.4F);
               }
            }
         }

         if (hurt && this.getPhase() == NaeusEntity.Phase.DREAD) {
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0, false, false));
         }

         return hurt;
      }
   }

   private void soulBurn(LivingEntity victim) {
      if (victim instanceof Player) {
         SoulBurn.add(victim);
      } else {
         victim.setSecondsOnFire(3);
      }

   }

   private void knock(LivingEntity victim, Vec3 direction, double strength, double lift) {
      Vec3 push = horizontal(direction);
      push = push.lengthSqr() < 1.0E-4D ? Vec3.ZERO : push.normalize().scale(strength);
      victim.setDeltaMovement(push.x, lift, push.z);
      victim.hurtMarked = true;
   }

   private List<LivingEntity> coneStrike(double range, double halfAngleDeg, float multiplier, double knockback, double lift) {
      Vec3 forward = this.forward();
      double minDot = Math.cos(Math.toRadians(halfAngleDeg));
      List<LivingEntity> hurt = new ArrayList();

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 1.5D, range))) {
         Vec3 to = horizontal(victim.position().subtract(this.position()));
         double dist = to.length();
         if (!(dist > range + (double)victim.getBbWidth() * 0.5D) && (!(dist > 0.8D) || !(to.normalize().dot(forward) < minDot)) && this.strike(victim, multiplier)) {
            this.knock(victim, dist > 0.001D ? to : forward, knockback, lift);
            hurt.add(victim);
         }
      }

      return hurt;
   }

   private static void tellParticles(ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(x, y, z) < 4096.0D) {
            level.sendParticles(player, particle, true, x, y, z, count, dx, dy, dz, speed);
         }
      }

   }

   private double groundY(ServerLevel level, double x, double z, double refY) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int top = Mth.floor(refY) + 3;
      boolean aboveOpen = true;

      for(int y = top; y >= top - 10; --y) {
         cursor.set(Mth.floor(x), y, Mth.floor(z));
         boolean solid = !level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty();
         if (solid && aboveOpen) {
            return (double)y + 1.0D;
         }

         aboveOpen = !solid;
      }

      return refY;
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity attacker = source.getEntity();
      if (attacker != this) {
         if (attacker instanceof DreadSkeletonEntity) {
            DreadSkeletonEntity skeleton = (DreadSkeletonEntity)attacker;
            if (skeleton.role() != DreadSkeletonEntity.Role.FOLLOWER) {
               return false;
            }
         }

         boolean bypass = isUnstoppable(source);
         if (this.currentMove != null && this.currentMove.cinematic() && !bypass) {
            return false;
         } else if (this.shadowed && !bypass) {
            return false;
         } else if (this.parry(source)) {
            return false;
         } else if (this.guardBlocks(source)) {
            return false;
         } else {
            Player finisher = bypass ? null : this.execution.finisher(source, this.currentMove == NaeusEntity.Move.BROKEN, this.moveTick);
            if (finisher != null) {
               amount = this.execution.finishingDamage(amount);
            } else if (this.currentMove == NaeusEntity.Move.BROKEN || this.currentMove == NaeusEntity.Move.EXECUTED) {
               amount *= 1.5F;
            }

            boolean hurt = super.hurt(source, amount);
            if (hurt && finisher != null && this.currentMove == NaeusEntity.Move.BROKEN && !this.isDeadOrDying()) {
               Level var8 = this.level();
               if (var8 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var8;
                  this.finishMove(serverLevel);
                  this.execution.begin(finisher);
                  this.startMove(NaeusEntity.Move.EXECUTED, this.getTarget());
               }
            }

            return hurt;
         }
      } else {
         return false;
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      this.ward();
      level.sendParticles(VIOLET_SMALL, at.x, at.y, at.z, 6, 0.12D, 0.12D, 0.12D, 0.0D);
      level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, 0.15D, 0.15D, 0.15D, 0.3D);
      if (extras) {
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.8F + this.random.nextFloat() * 0.3F);
      }

   }

   protected boolean isDisplacingPlayers() {
      return this.currentMove == NaeusEntity.Move.OVERHEAD || this.currentMove == NaeusEntity.Move.SHADOW_STEP || this.currentMove == NaeusEntity.Move.SOUL_PRISON || this.currentMove == NaeusEntity.Move.EXECUTION || this.currentMove == NaeusEntity.Move.SOUL_CHAINS || this.currentMove == NaeusEntity.Move.SOUL_PEARL || this.currentMove == NaeusEntity.Move.GRAVEYARD || this.currentMove == NaeusEntity.Move.REQUIEM || this.currentMove == NaeusEntity.Move.DEATH_CHARGE || this.currentMove == NaeusEntity.Move.PHANTOM_CUTS;
   }

   private void tickFlightWatch(ServerPlayer target) {
      boolean airborne = !target.onGround() && !target.isInWater() && !target.isInLava() && !target.onClimbable() && target.getVehicle() == null && !target.hasEffect(MobEffects.SLOW_FALLING) && !target.hasEffect(MobEffects.LEVITATION);
      if (airborne && !this.isDisplacingPlayers() && target.fallDistance <= 0.05F) {
         ++this.flightSuspicionTicks;
      } else {
         this.flightSuspicionTicks = 0;
      }

      if (this.flightSuspicionTicks >= 30 && this.flightAbilityCooldown <= 0) {
         this.flightSuspicionTicks = 0;
         this.flightAbilityCooldown = 200;
         this.punishFlight(target);
      }

   }

   private void tickGearWatch(ServerPlayer target) {
      if (this.gearAbilityCooldown <= 0 && AvaritiaCompat.isWieldingInfinityGear(target)) {
         this.gearAbilityCooldown = 220;
         this.punishInfinityGear(target);
      }

   }

   private void punishFlight(ServerPlayer target) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         this.anim("taunt");
         serverLevel.playSound((Player)null, target.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.5F);
         serverLevel.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.4D, 0.6D, 0.4D, 0.05D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.no_fly." + this.random.nextInt(3)));
         if (target.getAbilities().flying) {
            target.getAbilities().flying = false;
            target.onUpdateAbilities();
         }

         target.setDeltaMovement(target.getDeltaMovement().x * 0.3D, -1.4D, target.getDeltaMovement().z * 0.3D);
         target.hurtMarked = true;
         target.fallDistance = 0.0F;
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.GROUNDED.get(), Integer.MAX_VALUE, 0));
         target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
      }
   }

   private void punishInfinityGear(ServerPlayer target) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         this.anim("taunt");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 0.8F, 0.7F);
         serverLevel.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 1.0D, target.getZ(), 25, 0.4D, 0.6D, 0.4D, 0.01D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
   }

   private final class ArrowRain extends NaeusEntity.Effect {
      private static final int ARROWS = 5;
      private final Vec3 ground;
      private final int delay;
      private final List<Arrow> arrows = new ArrayList();

      ArrowRain(Vec3 ground, int delay) {
         this.ground = ground;
         this.delay = delay;
      }

      boolean tick(ServerLevel level) {
         if (this.age < this.delay && this.age % 4 == 0) {
            NaeusEntity.tellParticles(level, ParticleTypes.SOUL, this.ground.x, this.ground.y + 0.2D, this.ground.z, 3, 0.8D, 0.05D, 0.8D, 0.01D);
         }

         if (this.age == this.delay) {
            for(int i = 0; i < 5; ++i) {
               Vec3 at = this.ground.add((NaeusEntity.this.random.nextDouble() - 0.5D) * 3.0D, 14.0D + NaeusEntity.this.random.nextDouble() * 2.0D, (NaeusEntity.this.random.nextDouble() - 0.5D) * 3.0D);
               Arrow arrow = new Arrow(level, NaeusEntity.this);
               arrow.setPos(at.x, at.y, at.z);
               arrow.shoot(0.0D, -1.0D, 0.0D, 2.4F, 6.0F);
               arrow.setBaseDamage(NaeusEntity.this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.18D);
               arrow.pickup = Pickup.DISALLOWED;
               level.addFreshEntity(arrow);
               this.arrows.add(arrow);
            }

            level.playSound((Player)null, BlockPos.containing(this.ground), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.5F, 0.6F);
         }

         return this.age >= this.delay + 50;
      }

      void discard() {
         for(Arrow arrow : this.arrows) {
            arrow.discard();
         }

      }
   }

   private final class Cavalry extends NaeusEntity.Effect {
      private static final double SPEED = 0.95D;
      private final List<SkeletonHorse> horses;
      private final List<DreadSkeletonEntity> riders;
      private final Vec3 dir;
      private final int life;
      private final Set<LivingEntity> trampled = new HashSet();

      Cavalry(List<SkeletonHorse> horses, List<DreadSkeletonEntity> riders, Vec3 dir, int life) {
         this.horses = horses;
         this.riders = riders;
         this.dir = dir;
         this.life = life;
      }

      boolean tick(ServerLevel level) {
         float yaw = (float)(Math.toDegrees(Math.atan2(this.dir.z, this.dir.x)) - 90.0D);

         for(SkeletonHorse horse : this.horses) {
            if (!horse.isRemoved()) {
               Vec3 next = horse.position().add(this.dir.scale(0.95D));
               double y = NaeusEntity.this.groundY(level, next.x, next.z, horse.getY() + 1.0D);
               horse.setPos(next.x, y, next.z);
               horse.setDeltaMovement(this.dir.scale(0.95D));
               horse.setYRot(yaw);
               horse.yBodyRot = yaw;
               horse.yHeadRot = yaw;
               if (this.age % 2 == 0) {
                  level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, next.x, y + 0.2D, next.z, 3, 0.3D, 0.1D, 0.3D, 0.01D);
                  NaeusEntity.this.groundBurst(level, new Vec3(next.x, y, next.z), 3);
               }

               for(LivingEntity victim : NaeusEntity.this.victims(horse.getBoundingBox().inflate(0.6D, 0.3D, 0.6D))) {
                  if (victim.getVehicle() != horse && this.trampled.add(victim) && NaeusEntity.this.strike(victim, 1.2F)) {
                     NaeusEntity.this.knock(victim, this.dir, 1.4D, 0.55D);
                     level.playSound((Player)null, victim.blockPosition(), SoundEvents.SKELETON_HORSE_HURT, SoundSource.HOSTILE, 1.5F, 0.6F);
                  }
               }
            }
         }

         if (this.age % 5 == 0 && !this.horses.isEmpty()) {
            SkeletonHorse lead = (SkeletonHorse)this.horses.get(this.horses.size() / 2);
            level.playSound((Player)null, lead.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0F, 0.6F);
         }

         return this.age >= this.life;
      }

      void discard() {
         for(DreadSkeletonEntity rider : this.riders) {
            rider.stopRiding();
            Level var4 = rider.level();
            if (var4 instanceof ServerLevel level) {
               level.sendParticles(ParticleTypes.SOUL, rider.getX(), rider.getY() + 1.0D, rider.getZ(), 10, 0.3D, 0.6D, 0.3D, 0.04D);
            }

            rider.discard();
         }

         for(SkeletonHorse horse : this.horses) {
            Level var8 = horse.level();
            if (var8 instanceof ServerLevel level) {
               level.sendParticles(ParticleTypes.SOUL, horse.getX(), horse.getY() + 1.0D, horse.getZ(), 12, 0.5D, 0.6D, 0.5D, 0.04D);
               NaeusEntity.this.dfx().boneBurst(horse.position().add(0.0D, 1.0D, 0.0D), 8, 1.4D, 14);
            }

            horse.discard();
         }

      }
   }

   private static record Cut(String anim, int hit, int length) {
   }

   private final class DuelGoal extends Goal {
      private int circleTimer;
      private float circleSide = 1.0F;

      DuelGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = NaeusEntity.this.getTarget();
         return target != null && target.isAlive() && NaeusEntity.this.currentMove == null && !NaeusEntity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void stop() {
         NaeusEntity.this.getNavigation().stop();
         NaeusEntity.this.getMoveControl().strafe(0.0F, 0.0F);
      }

      public void tick() {
      double var1;   // GROID: the decompiler left out its declaration
         LivingEntity target = NaeusEntity.this.getTarget();
         if (target != null) {
            NaeusEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = (double)NaeusEntity.this.distanceTo(target);
            if (dist > 4.0D) {
               NaeusEntity.this.getNavigation().moveTo(target, dist > 10.0D ? 1.45D : 1.0D);
            } else {
               NaeusEntity.this.getNavigation().stop();
               if (--this.circleTimer <= 0) {
                  this.circleTimer = 30 + NaeusEntity.this.random.nextInt(40);
                  this.circleSide = NaeusEntity.this.random.nextBoolean() ? 1.0F : -1.0F;
               }

               NaeusEntity.this.turnToward(target, 30.0F);
               NaeusEntity.this.getMoveControl().strafe(dist < 2.2D ? -0.4F : 0.0F, 0.45F * this.circleSide);
            }
         }
      }
   }

   private abstract static class Effect {
      int age;

      abstract boolean tick(ServerLevel var1);

      void discard() {
      }
   }

   private static enum Move {
      SLASH_COMBO(0, 0.0D, 4.5D, 22, 10, (String)null),
      RIPOSTE(0, 0.0D, 7.0D, 150, 6, "riposte"),
      LUNGE(0, 5.0D, 16.0D, 90, 7, "lunge"),
      OVERHEAD(0, 2.0D, 9.0D, 120, 5, "overhead"),
      DISARM(0, 0.0D, 4.0D, 700, 2, "disarm"),
      SHADOW_STEP(0, 9.0D, 48.0D, 90, 8, "shadow_step"),
      SOUL_BURST(0, 6.0D, 28.0D, 150, 5, "soul_burst"),
      RAISE_DEAD(1, 0.0D, 40.0D, 1400, 5, "raise_dead"),
      VOLLEY(1, 6.0D, 40.0D, 240, 5, "volley"),
      FORMATION(1, 4.0D, 30.0D, 1400, 3, "formation"),
      PHANTOM_CUTS(0, 0.0D, 12.0D, 260, 6, "phantom_cuts"),
      SOUL_PEARL(0, 8.0D, 30.0D, 220, 5, "soul_pearl"),
      SOUL_CHAINS(0, 5.0D, 18.0D, 300, 4, "soul_chains"),
      DEATH_CHARGE(1, 4.0D, 36.0D, 340, 4, "death_charge"),
      RALLY(1, 0.0D, 40.0D, 900, 3, "rally"),
      SOUL_SIPHON(1, 0.0D, 14.0D, 560, 3, "soul_siphon"),
      DREAD(2, 0.0D, 40.0D, 360, 4, "dread"),
      SOUL_PRISON(2, 0.0D, 24.0D, 320, 4, "soul_prison"),
      EXECUTION(2, 0.0D, 30.0D, 440, 3, "execution"),
      GRAVEYARD(2, 0.0D, 30.0D, 380, 4, "graveyard"),
      REQUIEM(2, 0.0D, 36.0D, 600, 3, "requiem"),
      MARCH(1, 0.0D, 26.0D, 720, 3, "march"),
      INTRO(0, 0.0D, 0.0D, 0, 0, (String)null),
      PHASE_SHIFT(0, 0.0D, 0.0D, 0, 0, (String)null),
      DEATH(0, 0.0D, 0.0D, 0, 0, (String)null),
      BROKEN(0, 0.0D, 0.0D, 0, 0, (String)null),
      EXECUTED(0, 0.0D, 0.0D, 0, 0, (String)null);

      final int minPhase;
      final double minRange;
      final double maxRange;
      final int cooldown;
      final int weight;
      final String nameKey;

      private Move(int minPhase, double minRange, double maxRange, int cooldown, int weight, String nameKey) {
         this.minPhase = minPhase;
         this.minRange = minRange;
         this.maxRange = maxRange;
         this.cooldown = cooldown;
         this.weight = weight;
         this.nameKey = nameKey;
      }

      boolean cinematic() {
         return this == INTRO || this == PHASE_SHIFT || this == DEATH;
      }

      boolean ranged() {
         return this == SOUL_BURST || this == VOLLEY || this == SOUL_PEARL || this == DEATH_CHARGE;
      }

      // $FF: synthetic method
      private static NaeusEntity.Move[] $values() {
         return new NaeusEntity.Move[]{SLASH_COMBO, RIPOSTE, LUNGE, OVERHEAD, DISARM, SHADOW_STEP, SOUL_BURST, RAISE_DEAD, VOLLEY, FORMATION, PHANTOM_CUTS, SOUL_PEARL, SOUL_CHAINS, DEATH_CHARGE, RALLY, SOUL_SIPHON, DREAD, SOUL_PRISON, EXECUTION, GRAVEYARD, REQUIEM, MARCH, INTRO, PHASE_SHIFT, DEATH, BROKEN, EXECUTED};
      }
   }

   private final class PearlFlight extends NaeusEntity.Effect {
      private final Vec3 from;
      private final Vec3 to;
      private final int flight;
      private final DisplayFx.Handle pearl;

      PearlFlight(Vec3 from, Vec3 to, int flight) {
         this.from = from;
         this.to = to;
         this.flight = flight;
         this.pearl = NaeusEntity.this.vfx().item(new ItemStack(Items.ENDER_PEARL), from, DisplayFx.Pose.at(new Vector3f(), new Quaternionf(), 0.7F)).life(flight + 2);
      }

      boolean tick(ServerLevel level) {
         double f = Math.min(1.0D, (double)(this.age + 1) / (double)this.flight);
         double top = Math.max(this.from.y, this.to.y) + 5.0D;
         double y = (1.0D - f) * (1.0D - f) * this.from.y + 2.0D * (1.0D - f) * f * top + f * f * this.to.y;
         Vec3 p = new Vec3(Mth.lerp(f, this.from.x, this.to.x), y, Mth.lerp(f, this.from.z, this.to.z));
         this.pearl.moveNow(DisplayFx.Pose.at(DisplayFx.vec(p.subtract(this.from)), (new Quaternionf()).rotateY((float)this.age * 0.6F), 0.7F), 1);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.05D, 0.05D, 0.05D, 0.01D);
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.02D);
         return this.age >= this.flight;
      }

      void discard() {
         this.pearl.kill();
      }
   }

   public static enum Phase {
      DUELIST,
      GENERAL,
      DREAD;

      // $FF: synthetic method
      private static NaeusEntity.Phase[] $values() {
         return new NaeusEntity.Phase[]{DUELIST, GENERAL, DREAD};
      }
   }

   private final class Rally extends NaeusEntity.Effect {
      private final DreadSkeletonEntity bearer;
      private final int life;

      Rally(DreadSkeletonEntity bearer, int life) {
         this.bearer = bearer;
         this.life = life;
      }

      boolean tick(ServerLevel level) {
         if (this.bearer.isAlive() && !this.bearer.isRemoved()) {
            if (this.age % 20 == 0) {
               NaeusEntity.this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, false, false));

               for(DreadSkeletonEntity skeleton : level.getEntitiesOfClass(DreadSkeletonEntity.class, NaeusEntity.this.getBoundingBox().inflate(48.0D), (s) -> s.isAlive() && NaeusEntity.this.getUUID().equals(s.master()) && s.role() != DreadSkeletonEntity.Role.BANNER)) {
                  skeleton.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, false, false));
                  skeleton.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, false));
               }
            }

            if (this.age % 4 == 0) {
               Vec3 from = this.bearer.position().add(0.0D, 2.4D, 0.0D);
               Vec3 d = NaeusEntity.this.position().add(0.0D, 1.4D, 0.0D).subtract(from);

               for(int i = 0; i <= 10; ++i) {
                  Vec3 p = from.add(d.scale((double)i / 10.0D));
                  level.sendParticles(NaeusEntity.VIOLET_SMALL, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.age >= this.life) {
               this.bearer.crumble();
               return true;
            } else {
               return false;
            }
         } else {
            for(ServerPlayer player : NaeusEntity.this.getBossBarPlayers()) {
               player.sendSystemMessage(Component.translatable("message.legendarybosses.naeus.rally_broken").withStyle(ChatFormatting.LIGHT_PURPLE));
            }

            NaeusEntity.this.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            level.playSound((Player)null, this.bearer.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 1.2F);
            return true;
         }
      }

      void discard() {
         if (NaeusEntity.this.rally == this) {
            NaeusEntity.this.rally = null;
         }

      }
   }

   private final class SoulBolt extends NaeusEntity.Effect {
      private static final double SPEED = 0.85D;
      private static final int LIFE = 40;
      private Vec3 pos;
      private Vec3 dir;
      private final LivingEntity homing;

      SoulBolt(Vec3 from, Vec3 dir, LivingEntity homing) {
         this.pos = from;
         this.dir = dir.normalize();
         this.homing = homing;
      }

      boolean tick(ServerLevel level) {
         if (this.homing != null && this.homing.isAlive() && this.age > 4) {
            Vec3 want = this.homing.position().add(0.0D, (double)this.homing.getBbHeight() * 0.5D, 0.0D).subtract(this.pos).normalize();
            this.dir = this.dir.add(want.subtract(this.dir).scale(0.08D)).normalize();
         }

         for(int step = 0; step < 2; ++step) {
            this.pos = this.pos.add(this.dir.scale(0.425D));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.pos.x, this.pos.y, this.pos.z, 2, 0.06D, 0.06D, 0.06D, 0.0D);
            level.sendParticles(NaeusEntity.VIOLET_SMALL, this.pos.x, this.pos.y, this.pos.z, 1, 0.08D, 0.08D, 0.08D, 0.0D);
            BlockPos block = BlockPos.containing(this.pos);
            if (!level.getBlockState(block).getCollisionShape(level, block).isEmpty()) {
               this.burst(level);
               return true;
            }

            Iterator var4 = NaeusEntity.this.victims((new AABB(this.pos, this.pos)).inflate(0.7D)).iterator();
            if (var4.hasNext()) {
               LivingEntity victim = (LivingEntity)var4.next();
               if (NaeusEntity.this.strike(victim, 0.9F)) {
                  NaeusEntity.this.soulBurn(victim);
                  NaeusEntity.this.knock(victim, this.dir, 0.6D, 0.25D);
               }

               this.burst(level);
               return true;
            }
         }

         if (this.age % 5 == 0) {
            level.playSound((Player)null, this.pos.x, this.pos.y, this.pos.z, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 0.5F, 1.4F);
         }

         return this.age >= 40;
      }

      private void burst(ServerLevel level) {
         level.sendParticles(ParticleTypes.SOUL, this.pos.x, this.pos.y, this.pos.z, 8, 0.2D, 0.2D, 0.2D, 0.05D);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.pos.x, this.pos.y, this.pos.z, 10, 0.2D, 0.2D, 0.2D, 0.05D);
         level.playSound((Player)null, this.pos.x, this.pos.y, this.pos.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.8F, 0.6F);
      }
   }

   private final class SoulPrison extends NaeusEntity.Effect {
      private final Vec3 center;
      private final float radius;
      private final int life;
      private final Map<LivingEntity, Integer> lastBurn = new HashMap();

      SoulPrison(Vec3 center, float radius, int life) {
         this.center = center;
         this.radius = radius;
         this.life = life;
      }

      boolean tick(ServerLevel level) {
         if (this.age % 3 == 0) {
            for(int i = 0; i < 6; ++i) {
               double a = NaeusEntity.this.random.nextDouble() * Math.PI * 2.0D;
               level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.center.x + Math.cos(a) * (double)this.radius, this.center.y + 0.3D + NaeusEntity.this.random.nextDouble() * 1.5D, this.center.z + Math.sin(a) * (double)this.radius, 1, 0.05D, 0.1D, 0.05D, 0.01D);
            }
         }

         if (this.age > 6) {
            for(LivingEntity victim : NaeusEntity.this.victims((new AABB(this.center, this.center)).inflate((double)this.radius + 2.0D, 4.0D, (double)this.radius + 2.0D))) {
               Vec3 off = NaeusEntity.horizontal(victim.position().subtract(this.center));
               double d = off.length();
               if (!(d < (double)this.radius - 0.8D) && !(d > (double)this.radius + 1.2D)) {
                  Integer last = (Integer)this.lastBurn.get(victim);
                  if (last == null || this.age - last >= 10) {
                     this.lastBurn.put(victim, this.age);
                     NaeusEntity.this.strike(victim, 0.5F);
                     NaeusEntity.this.soulBurn(victim);
                     NaeusEntity.this.knock(victim, off.lengthSqr() < 1.0E-4D ? NaeusEntity.this.forward() : off.scale(-1.0D), 1.0D, 0.35D);
                     level.sendParticles(ParticleTypes.SOUL, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.04D);
                     level.playSound((Player)null, victim.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.0F, 0.6F);
                  }
               }
            }
         }

         return this.age >= this.life;
      }
   }

   private final class TearLine extends NaeusEntity.Effect {
      private static final int STEP = 2;
      private final Vec3 origin;
      private final Vec3 dir;
      private final int length;

      TearLine(Vec3 origin, Vec3 dir, int length) {
         this.origin = origin;
         this.dir = dir.normalize();
         this.length = length;
      }

      boolean tick(ServerLevel level) {
         int dist = 2 + this.age * 2;
         if (dist > this.length) {
            return true;
         } else {
            Vec3 p = this.origin.add(this.dir.scale((double)dist));
            Vec3 ground = new Vec3(p.x, NaeusEntity.this.groundY(level, p.x, p.z, this.origin.y), p.z);
            NaeusEntity.this.dfx().soulFlame(ground, 1.3F, 0, 10);
            NaeusEntity.this.dfx().cracks(ground, 3, 0.6D, 1.4D, 24);
            NaeusEntity.this.groundBurst(level, ground, 8);
            level.sendParticles(NaeusEntity.VIOLET, ground.x, ground.y + 1.0D, ground.z, 6, 0.3D, 0.8D, 0.3D, 0.0D);
            if (dist + 2 > this.length) {
               NaeusEntity.this.lightning(level, ground, this.age % 2 == 0);
            } else if (this.age % 2 == 0) {
               level.playSound((Player)null, BlockPos.containing(ground), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.6F);
            }

            for(LivingEntity victim : NaeusEntity.this.victims((new AABB(ground, ground)).inflate(1.5D, 2.5D, 1.5D))) {
               if (NaeusEntity.horizontal(victim.position().subtract(ground)).length() <= 1.6D && NaeusEntity.this.strike(victim, 1.2F)) {
                  NaeusEntity.this.soulBurn(victim);
                  NaeusEntity.this.knock(victim, this.dir, 0.5D, 0.8D);
               }
            }

            return false;
         }
      }
   }
}
