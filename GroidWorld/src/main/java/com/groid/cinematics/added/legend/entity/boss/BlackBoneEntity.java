package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.block.MoltenFloorBlock;
import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.groid.cinematics.added.legend.entity.fx.BlackBoneFx;
import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import com.groid.cinematics.added.legend.event.BlackBoneCrater;
import com.groid.cinematics.added.legend.event.CreationBlocks;
import com.groid.cinematics.added.legend.event.Scorch;
import com.groid.cinematics.added.legend.monument.domain.CrucibleDomain;
import com.groid.cinematics.added.legend.LbNet;
import com.groid.cinematics.added.legend.LbBlocks;
import com.groid.cinematics.added.legend.LbEffects;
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
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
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

public class BlackBoneEntity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_MOUNTED = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_STEED = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_GALLOP = SynchedEntityData.defineId(BlackBoneEntity.class, EntityDataSerializers.BOOLEAN);
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_blackbone_slayer");
   private static final EntityDimensions SIZE_MOUNTED = EntityDimensions.scalable(1.5F, 2.9F);
   private static final EntityDimensions SIZE_ON_FOOT = EntityDimensions.scalable(0.72F, 2.25F);
   private static final float UNHORSED_HEALTH_FRACTION = 0.62F;
   private static final float HELLFIRE_HEALTH_FRACTION = 0.3F;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private static final int BLADE_SCORCH_TICKS = 40;
   private static final int LAVA_SCORCH_TICKS = 60;
   public static final int CUTSCENE_LEAD = 100;
   public static final int[] INTRO_KNOCKS = new int[]{8, 28, 42, 51, 57};
   public static final int INTRO_BURST_TICK = 79;
   public static final int INTRO_LAND_TICK = 101;
   public static final int[] CUTSCENE_KNOCKS = new int[]{12, 40, 60, 74, 84};
   public static final int CUTSCENE_BURST_TICK = 112;
   public static final int CUTSCENE_LAND_TICK = 134;
   private static final double INTRO_LEAP_HEIGHT = 11.0D;
   private static final double CUTSCENE_RANGE = 64.0D;
   private static final int SKIP_RUMBLE = 10;
   private static final DustParticleOptions ORANGE = new DustParticleOptions(new Vector3f(1.0F, 0.42F, 0.08F), 1.4F);
   private static final DustParticleOptions ORANGE_SMALL = new DustParticleOptions(new Vector3f(1.0F, 0.6F, 0.2F), 0.8F);
   private static final RawAnimation R_IDLE = RawAnimation.begin().thenLoop("animation.blackbone.r_idle");
   private static final RawAnimation R_WALK = RawAnimation.begin().thenLoop("animation.blackbone.r_walk");
   private static final RawAnimation R_GALLOP = RawAnimation.begin().thenLoop("animation.blackbone.r_gallop");
   private static final RawAnimation F_IDLE = RawAnimation.begin().thenLoop("animation.blackbone.f_idle");
   private static final RawAnimation F_WALK = RawAnimation.begin().thenLoop("animation.blackbone.f_walk");
   private static final RawAnimation F_RUN = RawAnimation.begin().thenLoop("animation.blackbone.f_run");
   private static final RawAnimation GUARD = RawAnimation.begin().thenLoop("animation.blackbone.guard");
   private static final String[] ACTION_ANIMS = new String[]{"r_cut_r", "r_cut_l", "r_overhand", "r_trample", "r_charge_wind", "r_charge", "r_wheel", "r_trail", "r_split", "r_fling", "r_knock", "r_plant", "r_leap", "r_dive", "r_land", "r_eruption", "r_taunt", "r_sweep", "f_cut_r", "f_cut_l", "f_spin", "f_leap", "f_wave", "f_point", "f_batter", "f_over", "f_plant", "f_coil", "f_rising", "f_hurl", "f_cyclone", "f_knock", "f_taunt", "f_split", "intro", "intro_wait", "intro_out", "unhorse", "remount", "death", "death_foot", "depart", "depart_foot", "cs_bow", "cs_wake", "cs_knock", "cs_knock2", "cs_hammer", "cs_break", "broken", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"r_charge_wind", "r_charge", "r_trail", "r_leap", "r_dive", "r_sweep", "f_over", "f_plant", "f_coil", "f_cyclone", "broken", "executed"};
   private static final int R = 1;
   private static final int U = 2;
   private static final int H = 4;
   private final EnumMap<BlackBoneEntity.Move, Integer> moveCooldowns = new EnumMap(BlackBoneEntity.Move.class);
   private BlackBoneEntity.Move currentMove;
   private BlackBoneEntity.Move lastMove;
   private final CombatFlow flow = new CombatFlow();
   private static final int FAULT_SEGMENTS = 7;
   private static final int FAULT_SEG_TICKS = 8;
   private static final double FAULT_SEG_LENGTH = 3.4D;
   private static final double FAULT_TURN = 50.0D;
   private static final int FAULT_WARN = 11;
   private static final double FAULT_HALF_WIDTH = 1.3D;
   private static final int FAULT_LEAP = 16;
   private static final double FAULT_SLAM_RADIUS = 4.2D;
   private final LegendExecution execution = new LegendExecution(this, LegendExecution.Tier.BLACKBONE);
   private final List<Vec3> faultPoints = new ArrayList();
   private double faultAngle;
   private boolean faultLanded;
   private int moveTick;
   private LivingEntity moveTarget;
   private Vec3 moveAnchor;
   private Vec3 moveDir;
   private int recoveryTicks = 40;
   private BlackBoneEntity.Phase pendingPhase;
   private float cinemaYaw;
   private int pulseSeq;
   private final Set<LivingEntity> moveHits = new HashSet();
   private int passes;
   private int passStart;
   private int blocked;
   private int swingAt = -1;
   private int extraRecovery;
   private int moltenUntil;
   private final List<BlockPos> cell = new ArrayList();
   private BlockPos cellFloor;
   private Direction cellFront = Direction.NORTH;
   private final List<BlockPos> lid = new ArrayList();
   private Vec3 lidCenter;
   private final Map<BlockPos, BlackBoneEntity.Overlay> overlays = new HashMap();
   private @Nullable BlockPos craterFloor;
   private final Set<BlockPos> grass = new HashSet();
   private boolean mountedNow = true;
   private boolean playedEntrance;
   private int introLead;
   private final Set<UUID> cutsceneWatchers = new HashSet();
   private double introGroundY;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private final List<BlackBoneEntity.Effect> effects = new ArrayList();
   private DisplayFx fx;
   private BlackBoneFx dfx;
   private static final int DEATH_CLIMAX_TICK = 110;
   private boolean finishingDeath;
   private DamageSource deathSource;
   private Player deathKiller;
   private static final BlackBoneEntity.Cut[] RIDE_COMBO = new BlackBoneEntity.Cut[]{new BlackBoneEntity.Cut("r_cut_r", 6, 12, true, 1.0F), new BlackBoneEntity.Cut("r_cut_l", 6, 12, false, 1.0F), new BlackBoneEntity.Cut("r_overhand", 9, 18, true, 1.4F)};
   private static final BlackBoneEntity.Cut[] FOOT_COMBO = new BlackBoneEntity.Cut[]{new BlackBoneEntity.Cut("f_cut_r", 7, 14, true, 1.1F), new BlackBoneEntity.Cut("f_cut_l", 7, 14, false, 1.1F), new BlackBoneEntity.Cut("f_spin", 8, 20, true, 1.3F)};
   private double ringAngle;
   private double ringSpin = 1.0D;
   private DisplayFx.Handle boulder;
   private static final int TIDE_RADIUS = 30;
   private static final int TIDE_RINGS_PER_TICK = 2;
   private static final int TIDE_TICKS = 300;
   private static final int TIDE_RIDE_END = 260;
   private static final float TIDE_TURN = 12.0F;
   private int tideLegStart;
   private Vec3 tideCenter = Vec3.ZERO;
   private int tideRadius;
   private int tideReach;
   private final List<BlockPos> tideStones = new ArrayList();

   private static CombatFlow.Role role(BlackBoneEntity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case RIDE_CUTS:
            case GREAT_CUTS:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case CLEAVING_LEAP:
            case CINDER_DASH:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case HELL_RIDE:
            case RIDE_BY:
            case TRAMPLE:
            case MOLTEN_CYCLONE:
               var10000 = CombatFlow.Role.STRIKE;
               break;
            case EARTHSPLITTER:
            case BURNING_FURROW:
            case MAGMA_FLING:
            case LAVA_WAVE:
            case BEDROCK_PILLARS:
            case BEDROCK_HURL:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case FOUR_KNOCKS:
            case BEDROCK_CELL:
            case MAGMA_TIDE:
            case HELLFALL:
            case ERUPTION:
            case THE_LID:
            case FAULT_LINE:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   private double comboReach() {
      return this.isMounted() ? BlackBoneEntity.Move.RIDE_CUTS.maxRange : BlackBoneEntity.Move.GREAT_CUTS.maxRange;
   }

   public BlackBoneEntity(EntityType<? extends BlackBoneEntity> type, Level level) {
      super(type, level);
      this.setBossBarColor(BossBarColor.RED);
      this.setMaxUpStep(1.6F);
      this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
      this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
      this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 3300.0D).add(Attributes.ATTACK_DAMAGE, 22.0D).add(Attributes.MOVEMENT_SPEED, 0.36D).add(Attributes.ARMOR, 60.0D).add(Attributes.ARMOR_TOUGHNESS, 4.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, BlackBoneEntity.Phase.RIDER.ordinal());
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
      this.entityData.define(DATA_MOUNTED, true);
      this.entityData.define(DATA_STEED, true);
      this.entityData.define(DATA_GALLOP, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new BlackBoneEntity.RideGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
         public boolean canUse() {
            return BlackBoneEntity.this.getTarget() == null && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public boolean isMounted() {
      return this.entityData.get(DATA_MOUNTED);
   }

   public boolean isSteedShown() {
      return this.entityData.get(DATA_STEED);
   }

   private void setMounted(boolean mounted) {
      this.entityData.set(DATA_MOUNTED, mounted);
   }

   private void setSteedShown(boolean shown) {
      this.entityData.set(DATA_STEED, shown);
   }

   private void gallop(boolean on) {
      this.entityData.set(DATA_GALLOP, on);
   }

   public EntityDimensions getDimensions(Pose pose) {
      return this.mountedNow ? SIZE_MOUNTED : SIZE_ON_FOOT;
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (DATA_MOUNTED.equals(key)) {
         this.mountedNow = this.entityData.get(DATA_MOUNTED);
         this.refreshDimensions();
      }

   }

   private void animForm(String name) {
      this.anim((this.isMounted() ? "r_" : "f_") + name);
   }

   public boolean canStandOnFluid(FluidState fluid) {
      return fluid.is(FluidTags.LAVA);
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

      BlackBoneEntity.Move move = BlackBoneEntity.Move.valueOf(name);
      if ((move.forms & formBit(this.getPhase())) == 0 && move.forms != 0) {
         this.directorPhase(BlackBoneEntity.Phase.values()[move.firstPhase()]);
      }

      this.startMove(move, this.getTarget());
   }

   public void directorPhase(BlackBoneEntity.Phase phase) {
      this.setPhase(phase);
      this.setMounted(phase != BlackBoneEntity.Phase.UNHORSED);
      this.setSteedShown(phase != BlackBoneEntity.Phase.UNHORSED);
   }

   private static int formBit(BlackBoneEntity.Phase phase) {
      return 1 << phase.ordinal();
   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return BlackBoneEntity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case RIDER:
            var10000 = 0.62F;
            break;
         case UNHORSED:
            var10000 = 0.3F;
            break;
         case HELLFIRE:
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
      return this.currentMove == BlackBoneEntity.Move.DEATH;
   }

   protected String victoryAnim() {
      return this.isMounted() ? "r_taunt" : "f_taunt";
   }

   protected void tickDeparture(ServerLevel level, int k) {
      if (k == 0) {
         this.anim(this.isMounted() ? "depart" : "depart_foot");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      if (k == 18) {
         Vec3 ground = this.groundAt(level, this.position());
         this.pulse(2);
         this.dfx().cracks(ground, 12, 2.0D, 6.0D, 50);
         this.dfx().ring(ground, 0.5F, 7.0F, 10, 4, 0.4F);
         this.moltenPatch(level, ground, 2.6D, 48);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k > 18 && k % 4 == 0) {
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 3, 0.8D, 0.1D, 0.8D, 0.0D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2D, this.getZ(), 2, 0.8D, 0.1D, 0.8D, 0.01D);
      }

   }

   protected void playVanishFx(ServerLevel level) {
      level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 20, 1.0D, 0.2D, 1.0D, 0.0D);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.5F, 0.6F);
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public BlackBoneEntity.Phase getPhase() {
      return BlackBoneEntity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, BlackBoneEntity.Phase.values().length - 1)];
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
   }

   public int flashColor() {
      return 16738842;
   }

   private void pulse(int kind) {
      ++this.pulseSeq;
      this.entityData.set(DATA_PULSE, this.pulseSeq * 4 + kind);
   }

   private void cinema(boolean on) {
      this.entityData.set(DATA_CINEMA, on);
   }

   private void setPhase(BlackBoneEntity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.BLACKBONE;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("BlackBonePhase", this.getPhase().ordinal());
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
      if (this.craterFloor != null) {
         tag.putLong("CraterFloor", this.craterFloor.asLong());
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("BlackBonePhase")) {
         this.directorPhase(BlackBoneEntity.Phase.values()[Mth.clamp(tag.getInt("BlackBonePhase"), 0, BlackBoneEntity.Phase.values().length - 1)]);
      }

      this.playedEntrance = tag.getBoolean("PlayedEntrance");
      this.craterFloor = tag.contains("CraterFloor") ? BlockPos.of(tag.getLong("CraterFloor")) : null;
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   protected SoundEvent getAmbientSound() {
      return this.isMounted() ? SoundEvents.SKELETON_HORSE_AMBIENT : SoundEvents.WITHER_SKELETON_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return this.isMounted() ? SoundEvents.SKELETON_HORSE_HURT : SoundEvents.WITHER_SKELETON_HURT;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      if (this.isMounted()) {
         this.playSound(this.entityData.get(DATA_GALLOP) ? SoundEvents.HORSE_GALLOP : SoundEvents.HORSE_STEP, 0.6F, 0.7F);
      } else {
         this.playSound(SoundEvents.WITHER_SKELETON_STEP, 0.6F, 0.7F);
      }

   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public double getTick(Object animatable) {
      return (double)this.tickCount;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "movement", 5, this::movementPredicate)});
      ActionController<BlackBoneEntity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.blackbone." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", GUARD, this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<BlackBoneEntity> state) {
      boolean fast = state.getLimbSwingAmount() > 0.55F;
      if (!this.isMounted()) {
         return !state.isMoving() ? state.setAndContinue(F_IDLE) : state.setAndContinue(fast ? F_RUN : F_WALK);
      } else {
         return !this.entityData.get(DATA_GALLOP) && (!state.isMoving() || !fast) ? state.setAndContinue(state.isMoving() ? R_WALK : R_IDLE) : state.setAndContinue(R_GALLOP);
      }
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

   private BlackBoneFx dfx() {
      if (this.dfx == null) {
         this.dfx = new BlackBoneFx(this.vfx(), this.random, this.getId());
      }

      return this.dfx;
   }

   public void aiStep() {
      super.aiStep();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         if (!this.isDeadOrDying()) {
            if (!this.playedEntrance) {
               this.playedEntrance = true;
               this.introLead = LegendRules.BLACKBONE_CUTSCENE.get() && !this.cutsceneAudience(serverLevel).isEmpty() ? 100 : 0;
               this.startMove(BlackBoneEntity.Move.INTRO, this.getTarget());
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            if (this.craterFloor != null && this.tickCount % 40 == 0 && !BlackBoneCrater.exists(serverLevel, this.getUUID()) && !BlackBoneCrater.raise(serverLevel, this.getUUID(), this.craterFloor)) {
               this.craterFloor = null;
            }

            this.vfx().tick();
            this.tickEffects(serverLevel);
            this.tickOverlays(serverLevel);
            this.tickBurn(serverLevel);
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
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

            if (!this.isInvisible() && this.tickCount % 4 == 0) {
               serverLevel.sendParticles(ParticleTypes.SMALL_FLAME, this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + 0.5D + this.random.nextDouble() * (double)this.getBbHeight() * 0.6D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 1, 0.0D, 0.02D, 0.0D, 0.0D);
            }

            if (this.isMounted() && !this.isInvisible() && (this.getPhase() == BlackBoneEntity.Phase.HELLFIRE || this.entityData.get(DATA_GALLOP)) && this.tickCount % 2 == 0) {
               serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.1D, this.getZ(), 2, 0.6D, 0.05D, 0.6D, 0.005D);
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
      int form = formBit(this.getPhase());
      List<BlackBoneEntity.Move> candidates = new ArrayList();
      int totalWeight = 0;

      for(BlackBoneEntity.Move move : BlackBoneEntity.Move.values()) {
         if (move.weight > 0 && (move.forms & form) != 0 && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange) && (move != BlackBoneEntity.Move.MAGMA_FLING && move != BlackBoneEntity.Move.BEDROCK_HURL || this.hasLineOfSight(target))) {
            candidates.add(move);
            totalWeight += move.weight;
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
            BlackBoneEntity.Move move = (BlackBoneEntity.Move)candidates.get(i);
            weights[i] = this.flow.weigh(move.weight, role(move), dist, this.comboReach());
            sum += weights[i];
         }

         int roll = this.random.nextInt(sum);

         for(int i = 0; i < weights.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               this.startMove((BlackBoneEntity.Move)candidates.get(i), target);
               return;
            }
         }

      }
   }

   private int cooldown(BlackBoneEntity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(BlackBoneEntity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.moveAnchor = null;
      this.moveDir = null;
      this.passes = 0;
      this.passStart = 0;
      this.blocked = 0;
      this.swingAt = -1;
      this.moveHits.clear();
      this.moveCooldowns.put(move, com.groid.cinematics.memory.Ascend.gap(this, move.cooldown));
      this.flow.start(target);
      this.getNavigation().stop();
      this.getMoveControl().strafe(0.0F, 0.0F);
      if (move.nameKey != null && LegendRules.SHOW_MOVE_NAMES.get()) {
         this.announce(move.nameKey);
      }

   }

   private void announce(String nameKey) {
      ChatFormatting color = this.getPhase() == BlackBoneEntity.Phase.HELLFIRE ? ChatFormatting.RED : ChatFormatting.GOLD;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.blackbone." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tell(String key, ChatFormatting... style) {
      Component text = Component.translatable("message.legendarybosses.blackbone." + key).withStyle(style);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(text);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove.cinematic() || this.currentMove == BlackBoneEntity.Move.BROKEN || this.currentMove == BlackBoneEntity.Move.EXECUTED || target != null && target.isAlive() && !target.isRemoved()) {
         BlackBoneEntity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case RIDE_CUTS:
               var10000 = this.tickRideCuts(level, target, k);
               break;
            case GREAT_CUTS:
               var10000 = this.tickGreatCuts(level, target, k);
               break;
            case CLEAVING_LEAP:
               var10000 = this.tickCleavingLeap(level, target, k);
               break;
            case CINDER_DASH:
               var10000 = this.tickCinderDash(level, target, k);
               break;
            case HELL_RIDE:
               var10000 = this.tickHellRide(level, target, k);
               break;
            case RIDE_BY:
               var10000 = this.tickRideBy(level, target, k);
               break;
            case TRAMPLE:
               var10000 = this.tickTrample(level, target, k);
               break;
            case MOLTEN_CYCLONE:
               var10000 = this.tickMoltenCyclone(level, target, k);
               break;
            case EARTHSPLITTER:
               var10000 = this.tickEarthsplitter(level, target, k);
               break;
            case BURNING_FURROW:
               var10000 = this.tickBurningFurrow(level, target, k);
               break;
            case MAGMA_FLING:
               var10000 = this.tickMagmaFling(level, target, k);
               break;
            case LAVA_WAVE:
               var10000 = this.tickLavaWave(level, target, k);
               break;
            case BEDROCK_PILLARS:
               var10000 = this.tickBedrockPillars(level, target, k);
               break;
            case BEDROCK_HURL:
               var10000 = this.tickBedrockHurl(level, target, k);
               break;
            case FOUR_KNOCKS:
               var10000 = this.tickFourKnocks(level, target, k);
               break;
            case BEDROCK_CELL:
               var10000 = this.tickBedrockCell(level, target, k);
               break;
            case MAGMA_TIDE:
               var10000 = this.tickMagmaTide(level, target, k);
               break;
            case HELLFALL:
               var10000 = this.tickHellfall(level, target, k);
               break;
            case ERUPTION:
               var10000 = this.tickEruption(level, target, k);
               break;
            case THE_LID:
               var10000 = this.tickTheLid(level, target, k);
               break;
            case FAULT_LINE:
               var10000 = this.tickFaultLine(level, target, k);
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
            case UNHORSE:
               var10000 = this.tickUnhorse(level, k);
               break;
            case REMOUNT:
               var10000 = this.tickRemount(level, k);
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
      BlackBoneEntity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      this.gallop(false);
      this.setNoGravity(false);
      this.fallDistance = 0.0F;
      this.cinema(false);
      if (finished == BlackBoneEntity.Move.BEDROCK_CELL) {
         this.breakCell(level);
      }

      if (finished == BlackBoneEntity.Move.THE_LID) {
         this.breakLid(level);
      }

      if (finished == BlackBoneEntity.Move.UNHORSE || finished == BlackBoneEntity.Move.REMOUNT) {
         this.pendingPhase = null;
      }

      LivingEntity foe = this.getTarget();
      int var10001 = this.extraRecovery;
      CombatFlow var10002 = this.flow;
      CombatFlow.Role var10003 = role(finished);
      byte var10004;
      switch (this.getPhase()) {
         case RIDER:
            var10004 = 14;
            break;
         case UNHORSED:
            var10004 = 10;
            break;
         case HELLFIRE:
            var10004 = 6;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001 + var10002.finish(var10003, var10004, foe != null ? (double)this.distanceTo(foe) : Double.MAX_VALUE, this.comboReach());
      this.extraRecovery = 0;
      if (finished == BlackBoneEntity.Move.EXECUTED) {
         this.execution.end();
      }

      if (finished == BlackBoneEntity.Move.FAULT_LINE) {
         this.faultPoints.clear();
         if (this.faultLanded && !this.isDeadOrDying()) {
            this.faultLanded = false;
            this.startMove(BlackBoneEntity.Move.BROKEN, this.getTarget());
         }
      }

   }

   private Vec3 rideAt(Vec3 dest, double speed) {
      Vec3 dir = horizontal(dest.subtract(this.position()));
      dir = dir.lengthSqr() < 1.0E-4D ? this.forward() : dir.normalize();
      this.lockYaw((float)(Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0D));
      this.setDeltaMovement(dir.x * speed, this.getDeltaMovement().y, dir.z * speed);
      this.hasImpulse = true;
      return dir;
   }

   private Vec3 steerAt(Vec3 dest, double speed, float maxTurn) {
      Vec3 to = horizontal(dest.subtract(this.position()));
      float diff = to.lengthSqr() < 1.0E-4D ? 0.0F : Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0D) - this.getYRot());
      this.lockYaw(Mth.wrapDegrees(this.getYRot() + Mth.clamp(diff, -maxTurn, maxTurn)));
      Vec3 dir = this.forward();
      double pace = speed * (0.6D + 0.4D * Math.max(0.0D, Math.cos(Math.toRadians((double)diff))));
      this.setDeltaMovement(dir.x * pace, this.getDeltaMovement().y, dir.z * pace);
      this.hasImpulse = true;
      return dir;
   }

   private void trample(ServerLevel level, float multiplier, double knockback, double lift, Vec3 dir) {
      this.groundBurst(level, this.position(), 3);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(0.9D, 0.3D, 0.9D))) {
         if (this.moveHits.add(victim) && this.strike(victim, multiplier)) {
            this.knock(victim, dir, knockback, lift);
            this.pulse(2);
            level.playSound((Player)null, victim.blockPosition(), SoundEvents.SKELETON_HORSE_HURT, SoundSource.HOSTILE, 1.5F, 0.6F);
         }
      }

      if (this.tickCount % 5 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

   }

   private boolean tickCombo(ServerLevel level, LivingEntity target, int k, BlackBoneEntity.Cut[] cuts, double reach, double step) {
      int start = 0;

      for(BlackBoneEntity.Cut cut : cuts) {
         int local = k - start;
         if (local >= 0 && local < cut.length()) {
            if (local == 0) {
               this.turnToward(target, 45.0F);
               this.anim(cut.anim());
               if ((double)this.distanceTo(target) > reach * 0.6D) {
                  this.lungeToward(target, step);
               }

               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 0.5F);
            } else if (local < cut.hit()) {
               this.turnToward(target, 20.0F);
            }

            if (local == cut.hit()) {
               Vec3 chest = this.position().add(0.0D, (double)this.getBbHeight() * 0.55D, 0.0D);
               if ("f_spin".equals(cut.anim())) {
                  this.dfx().slashArc(chest, this.getYRot(), -6.0F, (float)reach, 0.0F, 360.0F, 6, 5, 0.7F);

                  for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(reach, 1.5D, reach))) {
                     if ((double)victim.distanceTo(this) <= reach + 0.5D && this.strike(victim, cut.power())) {
                        this.knock(victim, victim.position().subtract(this.position()), 1.0D, 0.35D);
                     }
                  }
               } else if ("r_overhand".equals(cut.anim())) {
                  Vec3 ground = this.groundAt(level, this.position().add(this.forward().scale(2.8D)));
                  this.dfx().slashArc(chest, this.getYRot(), 90.0F, (float)reach, 120.0F, 20.0F, 3, 5, 0.7F);
                  this.dfx().cracks(ground, 6, 1.5D, 3.5D, 30);
                  this.groundBurst(level, ground, 12);
                  this.pulse(1);
                  this.coneStrike(reach, 40.0D, cut.power(), 0.8D, 0.5D);
               } else {
                  this.dfx().slashArc(chest, this.getYRot(), cut.fromRight() ? -18.0F : 18.0F, (float)reach * 0.8F, cut.fromRight() ? 10.0F : 170.0F, cut.fromRight() ? 170.0F : 10.0F, 3, 5, 0.7F);
                  this.coneStrike(reach, 80.0D, cut.power(), 0.8D, 0.25D);
               }

               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.3F, 0.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.5F, 1.4F);
            }

            return false;
         }

         start += cut.length();
      }

      return k >= start + 3;
   }

   private boolean tickRideCuts(ServerLevel level, LivingEntity target, int k) {
      return this.tickCombo(level, target, k, RIDE_COMBO, 4.8D, 0.6D);
   }

   private boolean tickHellRide(ServerLevel level, LivingEntity target, int k) {
      int local = k - this.passStart;
      int total = this.getPhase() == BlackBoneEntity.Phase.HELLFIRE ? 3 : 1;
      if (local == 0) {
         this.anim("r_charge_wind");
         this.moveHits.clear();
         this.blocked = 0;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (local < 14) {
         this.faceTowards(target);
         if (local == 8) {
            this.moveDir = horizontal(target.position().add(this.targetVelocity.scale(6.0D)).subtract(this.position()));
            this.moveDir = this.moveDir.lengthSqr() < 1.0E-4D ? this.forward() : this.moveDir.normalize();
            this.moveAnchor = this.position().add(this.moveDir.scale(Math.min(34.0D, (double)this.distanceTo(target) + 8.0D)));
            double length = this.moveAnchor.distanceTo(this.position());
            this.dfx().fissure(this.groundAt(level, this.position()), this.moveDir, (float)length, 0, 6, 22);
         }

         return false;
      } else {
         if (local == 14) {
            this.anim("r_charge");
            this.gallop(true);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.5F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F);
         }

         double left = horizontal(this.moveAnchor.subtract(this.position())).length();
         boolean stuck = (this.blocked = this.horizontalCollision ? this.blocked + 1 : 0) > 3;
         if (left > 1.4D && !stuck && local < 60) {
            Vec3 dir = this.rideAt(this.moveAnchor, 1.0D);
            this.trample(level, 1.4F, 1.5D, 0.6D, dir);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.1D, this.getZ(), 4, 0.5D, 0.1D, 0.5D, 0.01D);
            return false;
         } else {
            this.setDeltaMovement(Vec3.ZERO);
            this.gallop(false);
            if (++this.passes < total) {
               this.stopTriggeredAnimation("action", "r_charge");
               this.anim("r_wheel");
               this.passStart = k + 8;
               return false;
            } else {
               this.anim("r_wheel");
               this.extraRecovery = 12;
               return true;
            }
         }
      }
   }

   private boolean tickRideBy(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.gallop(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0F, 0.7F);
      }

      if (this.swingAt < 0 && ((double)this.distanceTo(target) < 5.0D || k > 30)) {
         this.anim("r_cut_r");
         this.swingAt = k + 6;
      }

      Vec3 side = target.position().add((new Vec3(-(target.getZ() - this.getZ()), 0.0D, target.getX() - this.getX())).normalize().scale(1.8D));
      Vec3 dir = this.rideAt(side, 0.72D);
      this.groundBurst(level, this.position(), 2);
      if (k == this.swingAt) {
         this.faceTowards(target);
         Vec3 chest = this.position().add(0.0D, 1.6D, 0.0D);
         this.dfx().slashArc(chest, this.getYRot(), -14.0F, 4.0F, 10.0F, 170.0F, 3, 5, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.3F, 0.5F);
         this.coneStrike(5.0D, 120.0D, 1.2F, 1.0D, 0.3D);
      }

      if (this.swingAt >= 0 && k >= this.swingAt + 10) {
         this.setDeltaMovement(dir.scale(0.3D));
         return true;
      } else {
         return false;
      }
   }

   private boolean tickTrample(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("r_trample");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 4) {
         this.dfx().mark(this.groundAt(level, this.position().add(this.forward().scale(1.8D))), 5.0F, 12, 4);
      }

      if (k < 12) {
         this.faceTowards(target);
      }

      if (k == 16) {
         Vec3 at = this.groundAt(level, this.position().add(this.forward().scale(1.8D)));
         this.shockwave(level, at, 5.0D, 1.3F, 0.9D, 0.75D);
         this.moltenPatch(level, at, 2.0D, 60);
         this.pulse(2);
      }

      return k >= 30;
   }

   private void shockwave(ServerLevel level, Vec3 at, double radius, float multiplier, double knockback, double lift) {
      level.playSound((Player)null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
      level.playSound((Player)null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 0.5F);
      this.dfx().ring(at, 0.5F, (float)radius, 7, 4, 0.5F);
      this.dfx().cracks(at, 8, radius * 0.4D, radius * 0.9D, 34);
      this.dfx().sparks(at.add(0.0D, 0.3D, 0.0D), 14, 2.0D, 14);
      this.groundBurst(level, at, 24);
      level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2D, at.z, 8, radius * 0.3D, 0.1D, radius * 0.3D, 0.0D);

      for(LivingEntity victim : this.victims((new AABB(at, at)).inflate(radius, 3.0D, radius))) {
         Vec3 away = horizontal(victim.position().subtract(at));
         if (away.length() <= radius + (double)victim.getBbWidth() * 0.5D && this.strike(victim, multiplier)) {
            this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, knockback, lift);
         }
      }

   }

   private boolean tickEarthsplitter(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.animForm("split");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k < 12) {
         this.faceTowards(target);
      }

      if (k == 14) {
         Vec3 dir = horizontal(target.position().add(this.targetVelocity.scale(4.0D)).subtract(this.position()));
         dir = dir.lengthSqr() < 1.0E-4D ? this.forward() : dir.normalize();
         Vec3 from = this.groundAt(level, this.position().add(dir.scale(this.isMounted() ? 2.0D : 1.4D)));
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 0.5F);
         this.dfx().cracks(from, 8, 1.5D, 3.5D, 30);
         this.groundBurst(level, from, 20);
         this.effects.add(new BlackBoneEntity.Fissure(from, dir, 24.0D));
         if (this.getPhase() == BlackBoneEntity.Phase.HELLFIRE) {
            this.effects.add(new BlackBoneEntity.Fissure(from, rotateY(dir, 28.0D), 20.0D));
            this.effects.add(new BlackBoneEntity.Fissure(from, rotateY(dir, -28.0D), 20.0D));
         }
      }

      return k >= 30;
   }

   private boolean tickBurningFurrow(ServerLevel level, LivingEntity target, int k) {
      double radius = 7.5D;
      if (k == 0) {
         this.anim("r_trail");
         this.gallop(true);
         this.moveAnchor = target.position();
         Vec3 off = horizontal(this.position().subtract(this.moveAnchor));
         this.passStart = 0;
         this.ringAngle = Math.atan2(off.z, off.x);
         this.ringSpin = this.random.nextBoolean() ? 1.0D : -1.0D;
         this.dfx().mark(this.groundAt(level, this.moveAnchor), (float)radius, 60, 6);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      Vec3 onRing = this.moveAnchor.add(Math.cos(this.ringAngle) * radius, 0.0D, Math.sin(this.ringAngle) * radius);
      boolean onIt = horizontal(onRing.subtract(this.position())).length() < 2.2D;
      if (this.passes == 0 && !onIt && k < 40) {
         this.rideAt(onRing, 1.1D);
         return false;
      } else if (this.passes >= 64) {
         if (this.passes == 64) {
            ++this.passes;
            this.passStart = k;
            this.setDeltaMovement(Vec3.ZERO);
            this.anim("r_charge_wind");
            this.gallop(false);
            this.moveHits.clear();
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         int local = k - this.passStart;
         if (local < 14) {
            this.faceTowards(target);
            if (local == 8) {
               this.moveDir = horizontal(target.position().subtract(this.position()));
               this.moveDir = this.moveDir.lengthSqr() < 1.0E-4D ? this.forward() : this.moveDir.normalize();
               this.moveAnchor = this.position().add(this.moveDir.scale(radius * 2.0D + 3.0D));
            }

            return false;
         } else {
            if (local == 14) {
               this.anim("r_charge");
               this.gallop(true);
            }

            if (horizontal(this.moveAnchor.subtract(this.position())).length() > 1.4D && local < 44) {
               this.trample(level, 1.4F, 1.5D, 0.6D, this.rideAt(this.moveAnchor, 1.0D));
               return false;
            } else {
               this.anim("r_wheel");
               return true;
            }
         }
      } else {
         if (onIt || this.passes > 0 || k >= 40) {
            ++this.passes;
            this.ringAngle += this.ringSpin * 0.098D;
         }

         Vec3 dir = this.rideAt(onRing, 0.85D);
         this.trample(level, 1.1F, 1.1D, 0.4D, dir);
         Vec3 ground = this.groundAt(level, this.position().subtract(dir.scale(0.8D)));
         this.moltenPatch(level, ground, 1.25D, 170 - this.passes);
         level.sendParticles(ParticleTypes.FLAME, ground.x, ground.y + 0.3D, ground.z, 4, 0.4D, 0.1D, 0.4D, 0.01D);
         if (k % 6 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.7F, 0.6F);
         }

         return false;
      }
   }

   private boolean tickMagmaFling(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("r_fling");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.5F);
      }

      if (k == 7) {
         int count = this.getPhase() == BlackBoneEntity.Phase.HELLFIRE ? 8 : 5;
         Vec3 from = this.position().add(0.0D, 2.6D, 0.0D).add(this.forward().scale(1.0D));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.6F);
         level.sendParticles(ParticleTypes.LAVA, from.x, from.y, from.z, 12, 0.5D, 0.5D, 0.5D, 0.0D);
         Vec3 aim = target.position().add(this.targetVelocity.scale(20.0D));

         for(int i = 0; i < count; ++i) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double d = i == 0 ? 0.0D : 1.5D + this.random.nextDouble() * 5.5D;
            Vec3 land = this.groundAt(level, aim.add(Math.cos(a) * d, 0.0D, Math.sin(a) * d));
            this.effects.add(new BlackBoneEntity.LavaBomb(from, land, 22 + i * 2));
         }
      }

      return k >= 18;
   }

   private boolean tickFourKnocks(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim(this.isMounted() ? "r_knock" : "f_knock");
      }

      if (k % 8 == 0) {
         this.getNavigation().stop();
      }

      for(int beat = 0; beat < 4; ++beat) {
         int stamp = 8 + beat * 16;
         boolean last = beat == 3;
         double radius = last ? 4.6D : 2.3D;
         if (k == stamp) {
            this.moveAnchor = this.groundAt(level, target.position());
            this.dfx().mark(this.moveAnchor, (float)radius, 12, 4);
            this.dfx().cracks(this.moveAnchor, last ? 10 : 5, 0.8D, radius, 22);
            knockSound(level, BlockPos.containing(this.position()), 1.0F + (float)beat * 0.25F);
            this.groundBurst(level, this.position(), 10);
            this.pulse(1);
         }

         if (k == stamp + 10 && this.moveAnchor != null) {
            knockSound(level, BlockPos.containing(this.moveAnchor), 1.3F + (float)beat * 0.25F);
            if (last) {
               this.shockwave(level, this.moveAnchor, radius, 1.6F, 0.7D, 1.1D);
               this.moltenPatch(level, this.moveAnchor, 2.6D, 60);
               this.dfx().lavaColumn(this.moveAnchor, 6.0F, 1.5F, 10);
               this.pulse(2);
            } else {
               this.dfx().lavaColumn(this.moveAnchor, 2.5F, 1.0F, 6);
               this.groundBurst(level, this.moveAnchor, 16);

               for(LivingEntity victim : this.victims((new AABB(this.moveAnchor, this.moveAnchor)).inflate(radius, 2.5D, radius))) {
                  if (horizontal(victim.position().subtract(this.moveAnchor)).length() <= radius && this.strike(victim, 0.7F)) {
                     this.knock(victim, Vec3.ZERO, 0.0D, 0.75D);
                  }
               }
            }
         }
      }

      return k >= 74;
   }

   private static void knockSound(ServerLevel level, BlockPos at, float volume) {
      level.playSound((Player)null, at, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, volume * 0.6F, 0.5F);
      level.playSound((Player)null, at, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.HOSTILE, volume, 0.5F);
      level.playSound((Player)null, at, SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, volume, 0.6F);
   }

   private boolean tickGreatCuts(ServerLevel level, LivingEntity target, int k) {
      return this.tickCombo(level, target, k, FOOT_COMBO, 4.4D, 0.7D);
   }

   private boolean tickCleavingLeap(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_leap");
      }

      if (k == 4) {
         Vec3 land = target.position().add(this.targetVelocity.scale(6.0D));
         Vec3 delta = horizontal(land.subtract(this.position()));
         double dist = Math.min(delta.length(), 11.0D);
         Vec3 dir = dist > 0.01D ? delta.normalize() : this.forward();
         this.setDeltaMovement(dir.x * dist / 7.0D, 0.66D, dir.z * dist / 7.0D);
         this.hasImpulse = true;
         this.moveAnchor = this.position().add(dir.scale(dist));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.5F);
         this.dfx().mark(this.groundAt(level, this.moveAnchor), 4.2F, 12, 4);
      }

      if (k == 10) {
         this.setDeltaMovement(this.getDeltaMovement().x * 0.3D, -1.2D, this.getDeltaMovement().z * 0.3D);
      }

      if (k == 12) {
         Vec3 impact = this.groundAt(level, this.position().add(this.forward().scale(1.2D)));
         this.pulse(2);
         this.dfx().slashArc(this.position().add(0.0D, 1.2D, 0.0D), this.getYRot(), 90.0F, 3.0F, 110.0F, 10.0F, 3, 5, 0.7F);
         this.shockwave(level, impact, 4.2D, 1.5F, 0.8D, 0.6D);
         this.moltenPatch(level, impact, 2.0D, 50);
      }

      return k >= 24;
   }

   private boolean tickFaultLine(ServerLevel level, LivingEntity target, int k) {
      int chaseEnd = 67;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_plant");
         this.cinema(true);
         this.pulse(1);
         this.faultPoints.clear();
         Vec3 start = this.groundAt(level, this.position().add(this.forward().scale(1.4D)));
         this.faultPoints.add(start);
         this.faultAngle = Math.atan2(target.getZ() - start.z, target.getX() - start.x);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.5F);
      }

      if (k < 56) {
         this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
         this.faceTowards(target);
         if (k % 8 == 0) {
            Vec3 head = (Vec3)this.faultPoints.get(this.faultPoints.size() - 1);
            double want = Math.atan2(target.getZ() - head.z, target.getX() - head.x);
            double turn = Mth.wrapDegrees(Math.toDegrees(want - this.faultAngle));
            this.faultAngle += Math.toRadians(Mth.clamp(turn, -50.0D, 50.0D));
            Vec3 dir = new Vec3(Math.cos(this.faultAngle), 0.0D, Math.sin(this.faultAngle));
            Vec3 next = this.groundAt(level, head.add(dir.scale(3.4D)));
            this.faultPoints.add(next);
            this.dfx().fissure(head, dir, 3.4F, 0, 4, 41);
            this.dfx().sparks(next.add(0.0D, 0.2D, 0.0D), 6, 0.6D, 10);
            level.playSound((Player)null, BlockPos.containing(next), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.8F, 0.5F);
         }
      }

      int erupting = k - 11;
      if (erupting >= 0 && erupting % 8 == 0 && erupting / 8 < 7) {
         int seg = erupting / 8;
         Vec3 a = (Vec3)this.faultPoints.get(seg);
         Vec3 b = (Vec3)this.faultPoints.get(seg + 1);
         this.faultErupt(level, a, b, 1.0F);
         if (seg % 2 == 0) {
            this.pulse(1);
         }
      }

      if (k < chaseEnd) {
         return false;
      } else {
         int f = k - chaseEnd;
         Vec3 head = (Vec3)this.faultPoints.get(this.faultPoints.size() - 1);
         if (f == 0) {
            this.faceTowards(target);
            this.anim("f_leap");
            Vec3 land = this.groundAt(level, new Vec3(target.getX(), target.getY(), target.getZ()));
            this.faultPoints.add(land);
            this.moveAnchor = land;
            this.dfx().mark(land, 4.2F, 22, 4);
            this.dfx().fissure(head, horizontal(land.subtract(head)).lengthSqr() < 1.0E-4D ? this.forward() : horizontal(land.subtract(head)).normalize(), (float)Math.max(0.5D, horizontal(land.subtract(head)).length()), 0, 3, 46);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         Vec3 land = this.moveAnchor;
         if (f == 4) {
            Vec3 delta = horizontal(land.subtract(this.position()));
            this.setDeltaMovement(delta.x / 12.0D, 0.85D, delta.z / 12.0D);
            this.hasImpulse = true;
            this.anim("f_over");
         }

         if (f > 4 && f < 16) {
            Vec3 delta = horizontal(land.subtract(this.position()));
            this.setDeltaMovement(delta.x / (double)Math.max(1, 16 - f), this.getDeltaMovement().y, delta.z / (double)Math.max(1, 16 - f));
            if (f >= 13) {
               this.setDeltaMovement(this.getDeltaMovement().x, -1.4D, this.getDeltaMovement().z);
            }

            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0D, this.getZ(), 4, 0.3D, 0.6D, 0.3D, 0.02D);
         }

         if (f != 16) {
            return false;
         } else {
            this.anim("f_split");
            this.setDeltaMovement(Vec3.ZERO);
            this.cinema(false);
            this.pulse(3);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.5F);
            this.shockwave(level, land, 4.2D, 1.7F, 1.3D, 0.7D);
            this.dfx().lavaColumn(land, 6.0F, 2.4F, 24);
            this.moltenPatch(level, land, 2.2D, 70);

            for(int i = 0; i + 1 < this.faultPoints.size(); ++i) {
               this.faultErupt(level, (Vec3)this.faultPoints.get(i), (Vec3)this.faultPoints.get(i + 1), 0.0F);
            }

            this.faultLanded = true;
            return true;
         }
      }
   }

   private void faultErupt(ServerLevel level, Vec3 a, Vec3 b, float multiplier) {
      Vec3 ab = b.subtract(a);
      double length = ab.length();

      for(double d = 0.0D; d <= length; ++d) {
         Vec3 p = a.add(ab.scale(d / Math.max(1.0E-4D, length)));
         this.dfx().lavaColumn(p, multiplier > 0.0F ? 2.6F : 3.6F, 0.9F, 12);
      }

      level.sendParticles(ParticleTypes.LAVA, (a.x + b.x) * 0.5D, a.y + 0.3D, (a.z + b.z) * 0.5D, 6, Math.abs(ab.x) * 0.4D, 0.1D, Math.abs(ab.z) * 0.4D, 0.0D);
      level.playSound((Player)null, BlockPos.containing(a), SoundEvents.LAVA_POP, SoundSource.HOSTILE, 2.0F, 0.6F);
      level.playSound((Player)null, BlockPos.containing(a), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.4F, 0.5F);
      if (!(multiplier <= 0.0F)) {
         for(LivingEntity victim : this.victims((new AABB(a, b)).inflate(1.8D, 3.0D, 1.8D))) {
            Vec3 p = victim.position();
            double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0E-6D, ab.lengthSqr()), 0.0D, 1.0D);
            Vec3 c = a.add(ab.scale(t));
            if (horizontal(p.subtract(c)).length() <= 1.3D + (double)victim.getBbWidth() * 0.5D && p.y - c.y < 2.5D && this.strike(victim, multiplier)) {
               Scorch.add(victim, 80);
               victim.setDeltaMovement(victim.getDeltaMovement().x, 0.7D, victim.getDeltaMovement().z);
               victim.hurtMarked = true;
            }
         }

      }
   }

   private boolean tickBroken(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("broken");
         this.execution.open();
         this.pulse(2);
         this.dfx().mark(this.groundAt(level, this.position()), 1.6F, this.execution.tier.window, 5);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k % 4 == 0) {
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.3D, this.getZ(), 2, 0.4D, 0.1D, 0.4D, 0.01D);
         level.sendParticles(ORANGE_SMALL, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.3D, 0.5D, 0.3D, 0.0D);
      }

      if (k % 13 == 6) {
         Vec3 bite = this.groundAt(level, this.position().add(this.forward().scale(1.2D)));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.0F, 0.4F + (float)k * 0.004F);
         level.sendParticles(ParticleTypes.LAVA, bite.x, bite.y + 0.1D, bite.z, 3, 0.3D, 0.0D, 0.3D, 0.0D);
         this.dfx().chips(bite.add(0.0D, 0.2D, 0.0D), 5, 0.5D, 10);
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
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 2.0F, 0.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         Vec3 away = this.execution.away();
         float yaw = (float)Math.toDegrees(Math.atan2(-away.x, away.z));
         this.dfx().slashArc(chest, yaw, 35.0F, 2.6F, -110.0F, 110.0F, 2, 10, 1.1F);
         this.dfx().sparks(chest, 34, 1.4D, 14);
         this.dfx().chips(chest, 16, 1.2D, 16);
         level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.sendParticles(ParticleTypes.LAVA, chest.x, chest.y, chest.z, 12, 0.5D, 0.5D, 0.5D, 0.0D);
      }

      if (step == LegendExecution.Step.LANDED) {
         Vec3 ground = this.groundAt(level, this.position());
         this.pulse(2);
         this.dfx().ring(ground, 0.4F, 6.5F, 8, 4, 0.5F);
         this.dfx().cracks(ground, 9, 2.0D, 5.5D, 34);
         this.groundBurst(level, ground, 26);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, ground.x, ground.y + 0.3D, ground.z, 20, 1.0D, 0.2D, 1.0D, 0.03D);
      }

      if (k == 28) {
         this.cinema(false);
      }

      if (step == LegendExecution.Step.DOWN && k % 3 == 0) {
         level.sendParticles(ORANGE_SMALL, this.getX(), this.getY() + 0.5D, this.getZ(), 2, 0.4D, 0.2D, 0.4D, 0.0D);
      }

      return k >= 46;
   }

   private boolean tickLavaWave(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_wave");
      }

      if (k < 7) {
         this.faceTowards(target);
      }

      if (k == 9) {
         this.pulse(1);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.effects.add(new BlackBoneEntity.LavaWave(this.position(), this.forward(), 9, 26.0D));
      }

      return k >= 22;
   }

   private boolean tickBedrockCell(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim(this.isMounted() ? "r_taunt" : "f_point");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 1.0F, 0.5F);
      }

      if (k == 8) {
         Vec3 ground = this.groundAt(level, target.position());
         this.cellFloor = BlockPos.containing(ground.x, ground.y, ground.z);
         Vec3 off = this.position().subtract(Vec3.atCenterOf(this.cellFloor));
         this.cellFront = Direction.getNearest(off.x, 0.0D, off.z);
         this.dfx().mark(ground, 2.8F, 26, 6);
      }

      if (k >= 18 && k <= 36 && (k - 18) % 6 == 0) {
         Direction var10000;
         switch ((k - 18) / 6) {
            case 0:
               var10000 = this.cellFront.getOpposite();
               break;
            case 1:
               var10000 = this.cellFront.getClockWise();
               break;
            case 2:
               var10000 = this.cellFront.getCounterClockWise();
               break;
            default:
               var10000 = this.cellFront;
         }

         Direction side = var10000;
         this.raiseWall(level, side);
         this.pulse(1);
         knockSound(level, this.cellFloor, 0.9F);
      }

      if (k >= 40 && k <= 56 && (k - 40) % 4 == 0) {
         this.closeLidRow(level, (k - 40) / 4 - 2);
         level.playSound((Player)null, this.cellFloor, SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k == 60) {
         if (!this.inCell(target)) {
            this.tell("cell_empty", ChatFormatting.GRAY, ChatFormatting.ITALIC);
            return true;
         }

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(2, 30, 10));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.empty()));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.legendarybosses.blackbone.your_turn").withStyle(ChatFormatting.RED)));
         }

         Vec3 stand = Vec3.atBottomCenterOf(this.cellFloor).add((double)this.cellFront.getStepX() * (this.isMounted() ? 5.0D : 3.8D), 0.0D, (double)this.cellFront.getStepZ() * (this.isMounted() ? 5.0D : 3.8D));
         this.blinkTo(level, stand);
         this.lockYaw(this.cellFront.getOpposite().toYRot());
         if (!this.isMounted()) {
            this.anim("f_over");
         }
      }

      for(int blow = 0; blow < 4; ++blow) {
         int at = 74 + blow * 14;
         if (k == at - (this.isMounted() ? 9 : 5)) {
            this.anim(this.isMounted() ? "r_overhand" : "f_batter");
         }

         if (k == at && blow < 3) {
            this.crackWall(level, blow);
            knockSound(level, this.cellFloor, 1.4F + (float)blow * 0.2F);
            this.pulse(2);
            if (blow == 1) {
               this.markBreach(level);
            }
         }
      }

      return k == 116 ? this.breach(level) : false;
   }

   private void raiseWall(ServerLevel level, Direction side) {
      Direction along = side.getClockWise();

      for(int i = -2; i <= 2; ++i) {
         for(int y = -2; y <= 3; ++y) {
            BlockPos pos = this.cellFloor.relative(side, 2).relative(along, i).above(y);
            if (this.bedrock(level, pos, 200)) {
               this.cell.add(pos);
            }
         }
      }

      Vec3 at = Vec3.atBottomCenterOf(this.cellFloor).add((double)side.getStepX() * 2.0D, 1.0D, (double)side.getStepZ() * 2.0D);
      this.dfx().chips(at, 16, 2.0D, 12);
   }

   private void closeLidRow(ServerLevel level, int row) {
      Direction along = this.cellFront.getClockWise();

      for(int i = -2; i <= 2; ++i) {
         BlockPos pos = this.cellFloor.relative(this.cellFront, row).relative(along, i).above(4);
         if (this.bedrock(level, pos, 200)) {
            this.cell.add(pos);
         }
      }

   }

   private boolean inCell(LivingEntity who) {
      if (this.cellFloor == null) {
         return false;
      } else {
         Vec3 c = Vec3.atBottomCenterOf(this.cellFloor);
         return Math.abs(who.getX() - c.x) < 2.0D && Math.abs(who.getZ() - c.z) < 2.0D && who.getY() >= c.y - 2.0D && who.getY() <= c.y + 4.0D;
      }
   }

   private void crackWall(ServerLevel level, int blow) {
      Direction along = this.cellFront.getClockWise();
      int n = 0;

      for(int i = -2; i <= 2; ++i) {
         for(int y = 0; y <= 3; ++y) {
            BlockPos pos = this.cellFloor.relative(this.cellFront, 2).relative(along, i).above(y);
            level.destroyBlockProgress(this.crackId(n++), pos, 2 + blow * 3);
         }
      }

      Vec3 at = Vec3.atBottomCenterOf(this.cellFloor).add((double)this.cellFront.getStepX() * 2.0D, 1.5D, (double)this.cellFront.getStepZ() * 2.0D);
      this.dfx().chips(at, 10, 1.6D, 10);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), at.x, at.y, at.z, 16, 0.6D, 0.8D, 0.6D, 0.1D);
   }

   private int crackId(int n) {
      return -(this.getId() * 64 + n) - 1;
   }

   private void clearCracks(ServerLevel level) {
      for(int n = 0; n < 20; ++n) {
         level.destroyBlockProgress(this.crackId(n), this.cellFloor == null ? this.blockPosition() : this.cellFloor, -1);
      }

   }

   private void markBreach(ServerLevel level) {
      Vec3 from = Vec3.atBottomCenterOf(this.cellFloor).add((double)this.cellFront.getStepX() * 1.4D, 0.0D, (double)this.cellFront.getStepZ() * 1.4D);
      this.dfx().fissure(from, new Vec3((double)(-this.cellFront.getStepX()), 0.0D, (double)(-this.cellFront.getStepZ())), 3.0F, 0, 3, 40);
   }

   private boolean breach(ServerLevel level) {
      Direction along = this.cellFront.getClockWise();
      List<BlockPos> wall = new ArrayList();

      for(int i = -2; i <= 2; ++i) {
         for(int y = -2; y <= 3; ++y) {
            wall.add(this.cellFloor.relative(this.cellFront, 2).relative(along, i).above(y));
         }
      }

      CreationBlocks.restore(level, wall);
      this.clearCracks(level);
      this.pulse(3);
      knockSound(level, this.cellFloor, 2.0F);
      level.playSound((Player)null, this.cellFloor, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.6F);
      Vec3 c = Vec3.atBottomCenterOf(this.cellFloor);
      Vec3 thrust = new Vec3((double)(-this.cellFront.getStepX()), 0.0D, (double)(-this.cellFront.getStepZ()));
      Vec3 from = c.subtract(thrust.scale(2.0D));
      this.dfx().slashArc(from.add(0.0D, 1.3D, 0.0D), this.cellFront.getOpposite().toYRot(), 90.0F, 3.4F, 120.0F, 20.0F, 2, 6, 0.9F);
      this.dfx().chips(from.add(0.0D, 1.4D, 0.0D), 40, 3.5D, 18);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), from.x, from.y + 1.4D, from.z, 60, 1.2D, 1.0D, 1.2D, 0.3D);
      Vec3 side = new Vec3((double)along.getStepX(), 0.0D, (double)along.getStepZ());

      for(LivingEntity victim : this.victims((new AABB(c, c)).inflate(2.6D, 4.0D, 2.6D))) {
         Vec3 off = victim.position().subtract(c);
         if (Math.abs(off.dot(side)) < 0.95D && this.strike(victim, 2.0F)) {
            this.knock(victim, thrust, 1.8D, 0.5D);
         }
      }

      return true;
   }

   private void breakCell(ServerLevel level) {
      if (!this.cell.isEmpty()) {
         this.clearCracks(level);
         if (this.cellFloor != null) {
            Vec3 c = Vec3.atBottomCenterOf(this.cellFloor).add(0.0D, 1.5D, 0.0D);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), c.x, c.y, c.z, 50, 1.6D, 1.2D, 1.6D, 0.2D);
            level.playSound((Player)null, this.cellFloor, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         CreationBlocks.restore(level, this.cell);
         this.cell.clear();
         this.cellFloor = null;
      }
   }

   private boolean tickBedrockPillars(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_plant");
      }

      if (k == 10) {
         this.pulse(1);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
         this.dfx().cracks(this.groundAt(level, this.position().add(this.forward().scale(1.4D))), 8, 1.5D, 4.0D, 40);
      }

      if (k >= 12 && k < 52 && (k - 12) % 8 == 0) {
         Vec3 at = target.position().add(this.targetVelocity.scale(5.0D));
         BlockPos floor = this.floorAt(level, at.x, at.z, this.getY());
         if (floor != null && !level.getBlockState(floor).is(Blocks.BEDROCK)) {
            this.effects.add(new BlackBoneEntity.Pillar(new Vec3(at.x, (double)floor.getY() + 1.0D, at.z)));
         }
      }

      return k >= 66;
   }

   private boolean tickCinderDash(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_coil");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.2F, 0.5F);
      }

      if (k < 10) {
         this.faceTowards(target);
         if (k % 2 == 0) {
            Vec3 dir = horizontal(target.position().subtract(this.position())).normalize();

            for(int i = 1; i < 14; i += 2) {
               Vec3 p = this.position().add(dir.scale((double)i));
               tellParticles(level, ORANGE_SMALL, p.x, this.groundY(level, p.x, p.z, this.getY()) + 0.1D, p.z, 1, 0.1D, 0.0D, 0.1D, 0.0D);
            }
         }
      }

      if (k == 10) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.7F);
      }

      if (k >= 10 && k <= 16) {
         Vec3 f = this.forward();
         this.setDeltaMovement(f.x * 1.5D, -0.05D, f.z * 1.5D);
         this.hasImpulse = true;
         Vec3 p = this.position().add(0.0D, 0.6D, 0.0D);
         level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 6, 0.3D, 0.3D, 0.3D, 0.01D);
         if ((double)this.distanceTo(target) < 3.0D && this.swingAt < 0) {
            this.swingAt = k;
         }
      }

      if (this.swingAt < 0 && k == 17) {
         this.swingAt = k;
      }

      if (k == this.swingAt) {
         this.setDeltaMovement(this.forward().scale(0.3D));
         this.anim("f_rising");
      }

      if (this.swingAt >= 0 && k == this.swingAt + 2) {
         this.faceTowards(target);
         this.dfx().slashArc(this.position().add(0.0D, 1.3D, 0.0D), this.getYRot(), 90.0F, 3.0F, 20.0F, 150.0F, 3, 5, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.3F, 0.5F);
         if (!this.coneStrike(3.8D, 50.0D, 1.3F, 0.3D, 1.0D).isEmpty()) {
            this.pulse(2);
         }
      }

      return this.swingAt >= 0 && k >= this.swingAt + 14;
   }

   private boolean tickBedrockHurl(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("f_hurl");
      }

      if (k < 18) {
         this.faceTowards(target);
      }

      if (k == 6) {
         Vec3 hand = this.position().add(this.forward().scale(0.2D));
         this.groundBurst(level, this.position(), 24);
         this.pulse(1);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.boulder = this.dfx().boulder(hand, 1.7F, 40);
         this.boulder.moveNow(DisplayFx.Pose.box(new Vector3f(0.0F, 4.0F, 0.0F), (new Quaternionf()).rotateY(0.6F).rotateX(0.4F), new Vector3f(1.7F, 1.7F, 1.7F)), 10);
         this.moveAnchor = hand;
      }

      if (k == 20) {
         if (this.boulder != null) {
            this.boulder.kill();
            this.boulder = null;
         }

         Vec3 land = this.groundAt(level, target.position().add(this.targetVelocity.scale(14.0D)));
         this.effects.add(new BlackBoneEntity.Boulder(this.moveAnchor.add(0.0D, 4.0D, 0.0D), land, 16));
         this.dfx().mark(land, 3.4F, 16, 6);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      return k >= 30;
   }

   private boolean tickMoltenCyclone(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("f_cyclone");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (k > 6 && k < 56) {
         this.rideAt(target.position(), 0.2D);
         if (k % 8 == 0) {
            this.dfx().slashArc(this.position().add(0.0D, 1.2D, 0.0D), this.getYRot(), -4.0F, 4.2F, 0.0F, 360.0F, 5, 4, 0.7F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.6F);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.8D, this.getZ(), 12, 1.6D, 0.6D, 1.6D, 0.02D);

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(4.2D, 1.5D, 4.2D))) {
               if ((double)victim.distanceTo(this) <= 4.6D && this.lavaStrike(victim, 0.6F)) {
                  this.knock(victim, this.position().subtract(victim.position()), 0.25D, 0.1D);
               }
            }
         }
      }

      if (k == 56) {
         this.setDeltaMovement(Vec3.ZERO);
         this.stopTriggeredAnimation("action", "f_cyclone");
         this.anim("f_cut_r");
      }

      if (k == 62) {
         this.shockwave(level, this.groundAt(level, this.position()), 6.0D, 1.2F, 1.6D, 0.5D);
         this.pulse(2);
      }

      return k >= 72;
   }

   private boolean tickMagmaTide(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("r_plant");
         this.moveAnchor = this.position();
         this.tideCenter = BlackBoneCrater.center(level, this.getUUID());
         this.tideRadius = this.tideCenter != null ? 47 : 30;
         this.tideReach = this.tideCenter != null ? this.tideRadius + (int)horizontal(this.position().subtract(this.tideCenter)).length() + 2 : this.tideRadius;
         if (this.tideCenter == null) {
            this.tideCenter = this.position();
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 15) {
         this.pulse(3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.HOSTILE, 3.0F, 0.5F);
         this.dfx().ring(this.groundAt(level, this.moveAnchor), 0.5F, (float)this.tideReach, this.tideReach / 2, 4, 0.6F);
         BlockPos under = this.floorAt(level, target.getX(), target.getZ(), target.getY());
         if (under != null) {
            for(BlockPos stone : this.discRing(level, Vec3.atCenterOf(under), 0.0D, 1.8D)) {
               this.tideStones.add(stone);
            }
         }

         this.tell("tide", ChatFormatting.RED, ChatFormatting.ITALIC);
      }

      if (k >= 15 && (k - 15) * 2 < this.tideReach) {
         double inner = (double)((k - 15) * 2);
         int y = BlockPos.containing(this.moveAnchor).getY() - 1;

         for(BlockPos floor : this.discRing(level, this.moveAnchor, inner, inner + 2.0D)) {
            boolean onFloor = Math.abs(floor.getY() - y) <= 1 || this.tideRadius == 30;
            if (onFloor && horizontal(Vec3.atCenterOf(floor).subtract(this.tideCenter)).length() < (double)this.tideRadius) {
               this.moltenAt(level, floor, 300 - (k - 15));
            }
         }

         for(BlockPos stone : this.tideStones) {
            this.obsidianAt(level, stone);
         }

         if (k % 3 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 3.0F, 0.6F);
         }
      }

      if (k == 15 + this.tideReach / 2) {
         this.tideStones.clear();
         int stones = this.tideRadius * this.tideRadius / 28;

         for(int i = 0; i < stones; ++i) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double d = Math.sqrt(this.random.nextDouble()) * ((double)this.tideRadius - 2.0D);
            BlockPos stone = this.floorAt(level, this.tideCenter.x + Math.cos(a) * d, this.tideCenter.z + Math.sin(a) * d, this.moveAnchor.y);
            if (stone != null && level.getBlockState(stone).is((Block)LbBlocks.MOLTEN_FLOOR.get())) {
               for(BlockPos part : this.discRing(level, Vec3.atCenterOf(stone), 0.0D, 1.5D)) {
                  if (level.getBlockState(part).is((Block)LbBlocks.MOLTEN_FLOOR.get())) {
                     this.obsidianAt(level, part);
                  }
               }
            }
         }
      }

      if (k == 30) {
         this.gallop(true);
         this.anim("r_trail");
      }

      if (k >= 30 && k < 260) {
         Vec3 toDest = this.moveDir == null ? Vec3.ZERO : horizontal(this.moveDir.subtract(this.position()));
         boolean ranOut = this.moveDir == null || toDest.length() < 2.5D || toDest.length() < 7.0D && toDest.dot(this.forward()) < toDest.length() * 0.5D;
         if (ranOut || k - this.tideLegStart > 70) {
            Vec3 through = horizontal(target.position().subtract(this.position()));
            through = through.lengthSqr() < 1.0E-4D ? this.forward() : through.normalize();
            Vec3 far = target.position().add(through.scale(8.0D));
            Vec3 fromMiddle = horizontal(far.subtract(this.tideCenter));
            if (fromMiddle.length() > (double)this.tideRadius - 6.0D) {
               far = this.tideCenter.add(fromMiddle.normalize().scale(Math.max(0.0D, (double)this.tideRadius - 6.0D)));
            }

            this.moveDir = far;
            this.tideLegStart = k;
            this.moveHits.clear();
         }

         Vec3 dir = this.steerAt(this.moveDir, 0.9D, 12.0F);
         this.trample(level, 1.3F, 1.2D, 0.5D, dir);

         for(int side = -1; side <= 1; ++side) {
            BlockPos hoof = this.floorAt(level, this.getX() - dir.z * (double)side * 0.9D, this.getZ() + dir.x * (double)side * 0.9D, this.getY());
            if (hoof != null && level.getBlockState(hoof).is((Block)LbBlocks.MOLTEN_FLOOR.get())) {
               this.obsidianAt(level, hoof);
               level.sendParticles(ParticleTypes.LARGE_SMOKE, (double)hoof.getX() + 0.5D, (double)hoof.getY() + 1.0D, (double)hoof.getZ() + 0.5D, 1, 0.2D, 0.05D, 0.2D, 0.01D);
            }
         }

         if (k % 4 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 0.5F, 0.8F);
         }

         if (k % 12 == 0) {
            this.dfx().lavaColumn(this.groundAt(level, target.position().add((this.random.nextDouble() - 0.5D) * 20.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 20.0D)), 5.0F, 1.2F, 8);
         }
      }

      if (k == 260) {
         this.gallop(false);
         this.setDeltaMovement(Vec3.ZERO);
         this.anim("r_wheel");
      }

      return k >= 278;
   }

   private boolean tickHellfall(ServerLevel level, LivingEntity target, int k) {
      int flight = 28;
      double height = 14.0D;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("r_leap");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      if (k == 6) {
         this.moveAnchor = this.position();
         Vec3 aim = target.position().add(this.targetVelocity.scale((double)flight * 0.75D));
         this.moveDir = this.groundAt(level, aim);
         this.dfx().mark(this.moveDir, 6.5F, flight + 2, 4);
         this.setNoGravity(true);
         this.pulse(1);
         this.groundBurst(level, this.position(), 24);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k > 6 && k <= 6 + flight) {
         double t = (double)(k - 6) / (double)flight;
         Vec3 p = this.moveAnchor.add(this.moveDir.subtract(this.moveAnchor).scale(t)).add(0.0D, height * 4.0D * t * (1.0D - t), 0.0D);
         this.setDeltaMovement(p.subtract(this.position()));
         this.hasImpulse = true;
         this.lockYaw((float)(Math.toDegrees(Math.atan2(this.moveDir.z - this.moveAnchor.z, this.moveDir.x - this.moveAnchor.x)) - 90.0D));
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.8D, this.getZ(), 5, 0.6D, 0.5D, 0.6D, 0.01D);
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 1, 0.4D, 0.2D, 0.4D, 0.0D);
         if (k == 6 + flight / 2) {
            this.anim("r_dive");
         }
      }

      if (k == 7 + flight) {
         this.setNoGravity(false);
         this.setDeltaMovement(Vec3.ZERO);
         this.anim("r_land");
         Vec3 at = this.groundAt(level, this.position());
         this.pulse(3);
         this.shockwave(level, at, 6.5D, 1.7F, 1.3D, 0.8D);
         this.moltenPatch(level, at, 3.4D, 70);
         this.dfx().lavaColumn(at, 7.0F, 2.0F, 10);

         for(int i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0D;
            this.dfx().lavaColumn(this.groundAt(level, at.add(Math.cos(a) * 4.0D, 0.0D, Math.sin(a) * 4.0D)), 3.0F, 1.0F, 7);
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
      }

      return k >= flight + 24;
   }

   private boolean tickEruption(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("r_eruption");
      }

      if (k == 12) {
         this.moveAnchor = this.groundAt(level, this.position());
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.6F);
         this.dfx().cracks(this.moveAnchor, 14, 3.0D, 9.0D, 40);

         for(int r = 0; r < 4; ++r) {
            this.effects.add(new BlackBoneEntity.EruptionRing(this.moveAnchor, 3.5D + (double)r * 3.5D, 2 + r * 9, (double)r * 0.9D));
         }
      }

      return k >= 40;
   }

   private boolean tickTheLid(ServerLevel level, LivingEntity target, int k) {
      int radius = 9;
      if (k == 0) {
         this.anim("r_taunt");
         this.lidCenter = this.groundAt(level, target.position());
         this.dfx().mark(this.lidCenter, (float)radius, 40, 6);
         this.tell("lid", ChatFormatting.RED, ChatFormatting.ITALIC);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k >= 10 && k <= 30 && (k - 10) % 4 == 0) {
         int layer = (k - 10) / 4;

         for(int a = 0; a < 360; a += 3) {
            double rad = Math.toRadians((double)a);
            BlockPos pos = BlockPos.containing(this.lidCenter.x + Math.cos(rad) * (double)radius, this.lidCenter.y + (double)layer, this.lidCenter.z + Math.sin(rad) * (double)radius);
            if (this.bedrock(level, pos, 300)) {
               this.lid.add(pos);
            }
         }

         knockSound(level, BlockPos.containing(this.lidCenter), 0.8F);
      }

      if (k >= 32 && k <= 59 && (k - 32) % 3 == 0) {
         int row = (k - 32) / 3;

         for(int side = -1; side <= 1; side += 2) {
            int z = side * (radius - row);

            for(int x = -radius; x <= radius; ++x) {
               if (x * x + z * z <= radius * radius + 2) {
                  BlockPos pos = BlockPos.containing(this.lidCenter.x + (double)x, this.lidCenter.y + 6.0D, this.lidCenter.z + (double)z);
                  if (this.bedrock(level, pos, 300)) {
                     this.lid.add(pos);
                  }
               }
            }
         }

         level.playSound((Player)null, BlockPos.containing(this.lidCenter), SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k == 60) {
         Vec3 c = this.lidCenter;
         if (horizontal(target.position().subtract(c)).length() > (double)radius) {
            this.tell("cell_empty", ChatFormatting.GRAY, ChatFormatting.ITALIC);
            return true;
         }

         this.blinkTo(level, c.add(this.forward().scale((double)(-radius) + 2.5D)));

         for(BlockPos floor : this.discRing(level, c, (double)radius - 2.0D, (double)radius - 0.5D)) {
            this.moltenAt(level, floor, 170);
         }

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(2, 40, 12));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.empty()));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("title.legendarybosses.blackbone.no_one_coming").withStyle(ChatFormatting.DARK_RED)));
         }
      }

      if (k >= 74 && k < 214) {
         int local = (k - 74) % 28;
         if (local == 0) {
            this.moveHits.clear();
            this.gallop(false);
            this.anim("r_charge_wind");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         if (local < 10) {
            this.faceTowards(target);
            this.setDeltaMovement(Vec3.ZERO);
         }

         if (local == 10) {
            Vec3 dir = horizontal(target.position().subtract(this.position()));
            dir = dir.lengthSqr() < 1.0E-4D ? this.forward() : dir.normalize();
            Vec3 far = target.position().add(dir.scale(4.0D));
            Vec3 off = horizontal(far.subtract(this.lidCenter));
            if (off.length() > (double)radius - 2.5D) {
               far = this.lidCenter.add(off.normalize().scale((double)radius - 2.5D));
            }

            this.moveDir = far;
            this.anim("r_charge");
            this.gallop(true);
         }

         if (local > 10) {
            if (horizontal(this.moveDir.subtract(this.position())).length() > 1.2D) {
               this.trample(level, 1.4F, 1.2D, 0.5D, this.rideAt(this.moveDir, 1.0D));
            } else {
               this.setDeltaMovement(Vec3.ZERO);
            }
         }
      }

      if (k == 214) {
         this.gallop(false);
         this.setDeltaMovement(Vec3.ZERO);
         this.anim("r_eruption");
      }

      if (k == 226) {
         this.pulse(3);
         knockSound(level, BlockPos.containing(this.lidCenter), 2.0F);
         level.playSound((Player)null, BlockPos.containing(this.lidCenter), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
         this.shockwave(level, this.groundAt(level, this.position()), 7.0D, 1.5F, 1.4D, 0.8D);
         return true;
      } else {
         return false;
      }
   }

   private void breakLid(ServerLevel level) {
      if (!this.lid.isEmpty()) {
         for(int i = 0; i < this.lid.size(); i += 6) {
            BlockPos pos = (BlockPos)this.lid.get(i);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 6, 0.4D, 0.4D, 0.4D, 0.1D);
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 3.0F, 0.4F);
         CreationBlocks.restore(level, this.lid);
         this.lid.clear();
      }
   }

   private boolean tickIntro(ServerLevel level, int raw) {
      int k = raw - this.introLead;
      boolean cutscene = this.introLead > 0;
      int[] knocks = cutscene ? CUTSCENE_KNOCKS : INTRO_KNOCKS;
      int burstTick = cutscene ? 112 : 79;
      int landTick = cutscene ? 134 : 101;
      int after = k - (burstTick - 79);
      if (raw == 0) {
         LivingEntity look = (LivingEntity)(this.getTarget() != null ? this.getTarget() : level.getNearestPlayer(this, 48.0D));
         if (look != null) {
            this.faceTowards(look);
         }

         this.cinemaYaw = this.getYRot();
         this.moveAnchor = this.groundAt(level, this.position());
         this.anim(this.introLead > 0 ? "intro_wait" : "intro");
         this.cinema(true);
         if (this.introLead > 0) {
            for(ServerPlayer player : this.cutsceneAudience(level)) {
               this.cutsceneWatchers.add(player.getUUID());
            }
         } else {
            this.tell("intro_0", ChatFormatting.GRAY, ChatFormatting.ITALIC);
         }
      }

      if (this.introLead > 0 && k == knocks[0] + 1) {
         this.tell("intro_0", ChatFormatting.GRAY, ChatFormatting.ITALIC);
      }

      if (this.introLead > 0 && k == knocks[1] + 1) {
         this.tell("intro_1", ChatFormatting.GRAY, ChatFormatting.ITALIC);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);

      for(int beat = 0; beat < knocks.length; ++beat) {
         if (k == knocks[beat]) {
            knockSound(level, BlockPos.containing(this.moveAnchor), 1.2F + (float)beat * 0.25F);
            this.pulse(beat < 3 ? 1 : 2);
            this.dfx().cracks(this.moveAnchor, 5 + beat * 3, 1.0D + (double)beat * 0.8D, 2.5D + (double)beat * 1.4D, 90 - beat * 14);
            this.groundBurst(level, this.moveAnchor, 10 + beat * 6);
            level.sendParticles(ParticleTypes.SMOKE, this.moveAnchor.x, this.moveAnchor.y + 0.2D, this.moveAnchor.z, 6 + beat * 6, 0.8D, 0.1D, 0.8D, 0.02D);
            if (beat == 1 && this.introLead == 0) {
               this.tell("intro_1", ChatFormatting.GRAY, ChatFormatting.ITALIC);
            }
         }
      }

      if (k > knocks[knocks.length - 1] && k < burstTick && k % 3 == 0) {
         this.groundBurst(level, this.moveAnchor, 6);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.moveAnchor.x, this.moveAnchor.y + 0.2D, this.moveAnchor.z, 3, 1.0D, 0.1D, 1.0D, 0.02D);
      }

      if (k == burstTick) {
         this.introGroundY = this.getY();
         if (this.introLead > 0) {
            this.anim("intro_out");
         }

         this.introBurst(level);
      }

      if (this.introLead > 0 && k >= burstTick && after <= 160) {
         this.cutsceneAudience(level).forEach(Entity::clearFire);
      }

      if (k > burstTick && k < landTick) {
         float p = (float)(k - burstTick) / (float)(landTick - burstTick);
         this.setPos(this.getX(), this.introGroundY + 44.0D * (double)p * (double)(1.0F - p), this.getZ());
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5D, this.getZ(), 6, 0.5D, 0.5D, 0.5D, 0.04D);
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 2, 0.5D, 0.3D, 0.5D, 0.0D);
      }

      if (k == landTick) {
         this.setPos(this.getX(), this.introGroundY, this.getZ());
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 2.5F, 0.6F);
         this.dfx().ring(this.moveAnchor, 0.5F, 8.0F, 10, 4, 0.5F);
         this.groundBurst(level, this.moveAnchor, 40);
         this.announceName(level);
      }

      if (after == 120) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (after == 148) {
         this.cinema(false);
      }

      return after >= 160;
   }

   public void cutsceneSkipped(ServerPlayer player) {
      if (this.currentMove == BlackBoneEntity.Move.INTRO && this.introLead > 0 && this.cutsceneWatchers.remove(player.getUUID())) {
         Level burstAt = this.level();
         if (burstAt instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)burstAt;
            this.cutsceneWatchers.removeIf((id) -> {
               Player patt115421$temp = level.getPlayerByUUID(id);
               if (patt115421$temp instanceof ServerPlayer watcher) {
                  if (!watcher.isSpectator() && !(watcher.distanceToSqr(this) > 12288.0D)) {
                     return false;
                  }
               }

               return true;
            });
            int var4 = this.introLead + 112 - 10;
            if (this.cutsceneWatchers.isEmpty() && this.moveTick < var4) {
               this.moveTick = var4;
               knockSound(level, BlockPos.containing(this.moveAnchor), 2.2F);
               this.pulse(2);
               this.dfx().cracks(this.moveAnchor, 17, 4.2D, 8.1D, 34);
            }

            return;
         }
      }

   }

   private List<ServerPlayer> cutsceneAudience(ServerLevel level) {
      return level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64.0D), (player) -> !player.isSpectator());
   }

   private void raiseCrater(ServerLevel level, BlockPos floor) {
      if (LegendRules.BLACKBONE_CRATER.get() && level.getEntitiesOfClass(MonumentStatueEntity.class, (new AABB(floor)).inflate(96.0D, 48.0D, 96.0D)).isEmpty()) {
         if (BlackBoneCrater.raise(level, this.getUUID(), floor)) {
            this.craterFloor = floor;
         }

      }
   }

   private void introBurst(ServerLevel level) {
      this.raiseCrater(level, BlockPos.containing(this.moveAnchor.x, this.moveAnchor.y - 0.5D, this.moveAnchor.z));

      for(int i = 0; i < 26; ++i) {
         double a = this.random.nextDouble() * Math.PI * 2.0D;
         double out = 0.35D + this.random.nextDouble() * 0.5D;
         this.dfx().debris(this.moveAnchor.add(Math.cos(a) * 1.5D, 0.5D, Math.sin(a) * 1.5D), new Vec3(Math.cos(a) * out, 0.55D + this.random.nextDouble() * 0.5D, Math.sin(a) * out), i % 5 == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : (i % 2 == 0 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState()), 0.9F + this.random.nextFloat() * 1.6F, 26 + this.random.nextInt(14));
      }

      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
      this.dfx().ring(this.moveAnchor, 0.5F, 14.0F, 12, 4, 0.7F);
      this.dfx().cracks(this.moveAnchor, 16, 4.0D, 11.0D, 90);
      this.dfx().sparks(this.moveAnchor.add(0.0D, 0.5D, 0.0D), 40, 5.0D, 22);
      this.dfx().lavaColumn(this.moveAnchor, 9.0F, 3.0F, 12);
      this.moltenPatch(level, this.moveAnchor, 3.2D, 110);
      this.groundBurst(level, this.moveAnchor, 60);
      level.sendParticles(ParticleTypes.LAVA, this.moveAnchor.x, this.moveAnchor.y + 0.5D, this.moveAnchor.z, 30, 2.0D, 0.5D, 2.0D, 0.0D);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(7.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.4D, 0.5D);
      }

   }

   private void announceName(ServerLevel level) {
      Component joined = Component.translatable("multiplayer.player.joined", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.YELLOW);
      Component title = Component.literal("BlackBone").withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD});
      Component subtitle = Component.translatable("title.legendarybosses.blackbone.subtitle").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.ITALIC});

      for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
         player.sendSystemMessage(joined);
         player.connection.send(new ClientboundSetTitlesAnimationPacket(2, 50, 16));
         player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
         player.connection.send(new ClientboundSetTitleTextPacket(title));
      }

   }

   private void checkPhaseThresholds() {
      if ((this.currentMove == null || !this.currentMove.cinematic()) && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         BlackBoneEntity.Phase phase = this.getPhase();
         if (phase == BlackBoneEntity.Phase.RIDER && healthFraction <= 0.62F) {
            this.beginPhaseShift(BlackBoneEntity.Phase.UNHORSED, BlackBoneEntity.Move.UNHORSE);
         } else if (phase == BlackBoneEntity.Phase.UNHORSED && healthFraction <= 0.3F) {
            this.beginPhaseShift(BlackBoneEntity.Phase.HELLFIRE, BlackBoneEntity.Move.REMOUNT);
         }

      }
   }

   private void beginPhaseShift(BlackBoneEntity.Phase next, BlackBoneEntity.Move shift) {
      if (this.currentMove != null) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var4;
            this.finishMove(serverLevel);
         }
      }

      this.pendingPhase = next;
      this.startMove(shift, this.getTarget());
   }

   private boolean tickUnhorse(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.groundAt(level, this.position());
         this.cinemaYaw = this.getYRot();
         this.cinema(true);
         this.anim("unhorse");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 3.0F, 0.6F);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k == 18) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_HURT, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
         this.dfx().chips(this.position().add(0.0D, 0.8D, 0.0D), 20, 2.6D, 16);
      }

      if (k == 26) {
         this.setMounted(false);
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
         this.groundBurst(level, this.position(), 30);
         this.moltenPatch(level, this.moveAnchor, 3.0D, 110);
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 16, 1.2D, 0.2D, 1.2D, 0.0D);
      }

      if (k == 60) {
         this.phaseBurst(level, BlackBoneEntity.Phase.UNHORSED);
      }

      if (k == 76) {
         this.setSteedShown(false);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.5F, 0.6F);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.moveAnchor.x, this.moveAnchor.y + 0.4D, this.moveAnchor.z, 16, 1.0D, 0.2D, 1.0D, 0.02D);
      }

      return k >= 100;
   }

   private boolean tickRemount(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.groundAt(level, this.position());
         this.cinemaYaw = this.getYRot();
         this.cinema(true);
         this.anim("remount");
         this.tell("phase_hellfire_0", ChatFormatting.RED, ChatFormatting.ITALIC);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);

      for(int beat = 0; beat < 4; ++beat) {
         if (k == 10 + beat * 16) {
            knockSound(level, this.blockPosition(), 1.4F + (float)beat * 0.3F);
            this.pulse(beat < 3 ? 2 : 3);
            this.dfx().cracks(this.moveAnchor, 8 + beat * 4, 2.0D + (double)beat, 4.0D + (double)beat * 2.0D, 70);
            this.dfx().ring(this.moveAnchor, 0.5F, 4.0F + (float)beat * 2.5F, 8, 4, 0.4F);
            this.moltenPatch(level, this.moveAnchor, 1.5D + (double)beat, 130 - k);
            this.groundBurst(level, this.moveAnchor, 16 + beat * 8);
         }
      }

      if (k == 58) {
         this.setSteedShown(true);
         this.titleAll(level, "title.legendarybosses.blackbone.floor", ChatFormatting.GOLD);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.6F);
         this.dfx().lavaColumn(this.moveAnchor.add(this.backward().scale(1.2D)), 6.0F, 2.0F, 14);
      }

      if (k == 72) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 3.0F, 0.4F);
      }

      if (k == 88) {
         this.titleAll(level, "title.legendarybosses.blackbone.lid", ChatFormatting.RED);
      }

      if (k == 100) {
         this.setMounted(true);
         this.phaseBurst(level, BlackBoneEntity.Phase.HELLFIRE);
      }

      if (k == 132) {
         this.pulse(2);
         this.shockwave(level, this.moveAnchor, 9.0D, 0.5F, 2.0D, 0.5D);
      }

      return k >= 140;
   }

   private void titleAll(ServerLevel level, String key, ChatFormatting color) {
      Component title = Component.translatable(key).withStyle(color);

      for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(4, 30, 10));
         player.connection.send(new ClientboundSetSubtitleTextPacket(Component.empty()));
         player.connection.send(new ClientboundSetTitleTextPacket(title));
      }

   }

   private void phaseBurst(ServerLevel level, BlackBoneEntity.Phase next) {
      this.pendingPhase = null;
      this.setPhase(next);
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.6F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.4F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
      level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 1.0D, 0.8D, 1.0D, 0.0D);
      Vec3 ground = this.moveAnchor != null ? this.moveAnchor : this.position();
      this.dfx().ring(ground, 0.5F, 16.0F, 12, 4, 0.6F);
      this.dfx().ring(ground, 0.5F, 11.0F, 16, 5, 0.3F);
      this.tell(next == BlackBoneEntity.Phase.UNHORSED ? "phase_unhorsed" : "phase_hellfire_1", ChatFormatting.RED, ChatFormatting.ITALIC);
      if (next == BlackBoneEntity.Phase.UNHORSED) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
      } else if (next == BlackBoneEntity.Phase.HELLFIRE) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 0, false, false));
      }

   }

   public void die(DamageSource source) {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != BlackBoneEntity.Move.DEATH) {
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
      if (this.currentMove != null) {
         this.finishMove(level);
      }

      this.pendingPhase = null;

      for(BlackBoneEntity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();
      this.vfx().clear();
      this.dfx().cancel(this.position());
      this.startMove(BlackBoneEntity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.groundAt(level, this.position());
         this.cinemaYaw = this.getYRot();
         this.anim(this.isMounted() ? "death" : "death_foot");
         this.cinema(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_HORSE_DEATH, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.tell("death_line_0", ChatFormatting.GRAY, ChatFormatting.ITALIC);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k == 34 && this.isMounted()) {
         this.setMounted(false);
         this.pulse(1);
      }

      if (k == 74) {
         this.setSteedShown(false);
      }

      if (k > 20 && k % 4 == 0) {
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8D, this.getZ(), 1, 0.3D, 0.5D, 0.3D, 0.02D);
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3D, this.getZ(), 1, 0.7D, 0.1D, 0.7D, 0.0D);
      }

      if (k == 20) {
         this.moltenPatch(level, this.moveAnchor, 3.0D, 120);
      }

      if (k == 66) {
         this.tell("death_line_1", ChatFormatting.GRAY, ChatFormatting.ITALIC);
         knockSound(level, this.blockPosition(), 1.0F);
      }

      if (k == 110) {
         this.deathClimax(level);
      }

      return false;
   }

   private void deathClimax(ServerLevel level) {
      this.pulse(3);
      this.cinema(false);
      knockSound(level, this.blockPosition(), 2.0F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.4F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 3.0F, 0.6F);
      level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 50, 1.5D, 0.5D, 1.5D, 0.0D);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 0.8D, 1.0D, 0.8D, 0.05D);
      this.dfx().chips(this.position().add(0.0D, 1.0D, 0.0D), 40, 2.6D, 22);
      this.dfx().ring(this.position(), 0.5F, 14.0F, 14, 4, 0.4F);
      this.dfx().lavaColumn(this.position(), 6.0F, 2.0F, 10);
      this.restoreTerrain(level);
      BlackBoneCrater.fall(level, this.getUUID());
      this.craterFloor = null;
      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable("message.legendarybosses.blackbone.defeated").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_blackbone");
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

   private @Nullable BlockPos floorAt(ServerLevel level, double x, double z, double refY) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int top = Mth.floor(refY) + 3;
      boolean aboveOpen = true;

      for(int y = top; y >= top - 10; --y) {
         cursor.set(Mth.floor(x), y, Mth.floor(z));
         boolean solid = !level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty();
         if (solid && aboveOpen) {
            return cursor.immutable();
         }

         aboveOpen = !solid;
      }

      return null;
   }

   private List<BlockPos> discRing(ServerLevel level, Vec3 center, double inner, double outer) {
      List<BlockPos> out = new ArrayList();
      int r = Mth.ceil(outer);
      int cx = Mth.floor(center.x);
      int cz = Mth.floor(center.z);

      for(int dx = -r; dx <= r; ++dx) {
         for(int dz = -r; dz <= r; ++dz) {
            double d = Math.sqrt((double)(dx * dx + dz * dz));
            if (d >= inner && d < outer) {
               BlockPos floor = this.floorAt(level, (double)(cx + dx) + 0.5D, (double)(cz + dz) + 0.5D, center.y);
               if (floor != null) {
                  out.add(floor);
               }
            }
         }
      }

      return out;
   }

   private void moltenPatch(ServerLevel level, Vec3 ground, double radius, int life) {
      for(BlockPos floor : this.discRing(level, ground, 0.0D, radius)) {
         this.moltenAt(level, floor, life);
      }

   }

   private void moltenAt(ServerLevel level, BlockPos floor, int life) {
      this.terrain(level, floor, ((Block)LbBlocks.MOLTEN_FLOOR.get()).defaultBlockState(), life);
      this.moltenUntil = Math.max(this.moltenUntil, this.tickCount + life);
   }

   private void obsidianAt(ServerLevel level, BlockPos floor) {
      int life = Math.max(10, this.moltenUntil - this.tickCount);
      this.terrain(level, floor, Blocks.OBSIDIAN.defaultBlockState(), life);
   }

   private void terrain(ServerLevel level, BlockPos floor, BlockState state, int life) {
      BlockPos pos = floor.immutable();
      BlockState current = level.getBlockState(pos);
      if (!current.is(CrucibleDomain.VENT_STONE) && (!current.is(CrucibleDomain.VENT_TOP) || !level.getBlockState(pos.below()).is(CrucibleDomain.VENT_STONE))) {
         UUID owner = CreationBlocks.owner(level, pos);
         if (owner != null && !owner.equals(this.getUUID())) {
            BlackBoneEntity.Overlay old = (BlackBoneEntity.Overlay)this.overlays.get(pos);
            this.overlays.put(pos, new BlackBoneEntity.Overlay(old != null ? old.under() : current, this.tickCount + life));
         }

         CreationBlocks.place(level, pos, state, life, this.getUUID(), true, true);
      }
   }

   private boolean bedrock(ServerLevel level, BlockPos pos, int life) {
      boolean placed = CreationBlocks.place(level, pos, Blocks.BEDROCK.defaultBlockState(), life, this.getUUID(), false, true);
      if (placed && level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
         this.grass.add(pos.below().immutable());
      }

      return placed;
   }

   private void regrow(ServerLevel level) {
      Iterator<BlockPos> iterator = this.grass.iterator();

      while(iterator.hasNext()) {
         BlockPos pos = (BlockPos)iterator.next();
         if (!level.getBlockState(pos.above()).is(Blocks.BEDROCK)) {
            if (level.getBlockState(pos).is(Blocks.DIRT)) {
               level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
            }

            iterator.remove();
         }
      }

   }

   private void tickOverlays(ServerLevel level) {
      if (!this.grass.isEmpty() && this.tickCount % 20 == 0) {
         this.regrow(level);
      }

      if (!this.overlays.isEmpty()) {
         Iterator<Map.Entry<BlockPos, BlackBoneEntity.Overlay>> iterator = this.overlays.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<BlockPos, BlackBoneEntity.Overlay> e = (Map.Entry)iterator.next();
            if (this.tickCount >= ((BlackBoneEntity.Overlay)e.getValue()).at()) {
               CreationBlocks.place(level, (BlockPos)e.getKey(), ((BlackBoneEntity.Overlay)e.getValue()).under(), 1, this.getUUID(), true, true);
               iterator.remove();
            }
         }

      }
   }

   private void tickBurn(ServerLevel level) {
      if (this.moltenUntil > this.tickCount && this.tickCount % 10 == 0) {
         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(100.0D, 16.0D, 100.0D))) {
            BlockState feet = level.getBlockState(BlockPos.containing(victim.getX(), victim.getY() + 0.1D, victim.getZ()));
            if (feet.is((Block)LbBlocks.MOLTEN_FLOOR.get()) && !feet.getValue(MoltenFloorBlock.COOLED)) {
               this.strike(victim, 0.14F);
            }
         }

      }
   }

   private void restoreTerrain(ServerLevel level) {
      this.breakCell(level);
      this.breakLid(level);

      for(Map.Entry<BlockPos, BlackBoneEntity.Overlay> e : this.overlays.entrySet()) {
         CreationBlocks.place(level, (BlockPos)e.getKey(), ((BlackBoneEntity.Overlay)e.getValue()).under(), 1, this.getUUID(), true, true);
      }

      this.overlays.clear();
      CreationBlocks.restoreAll(level, this.getUUID());
      this.regrow(level);
   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         for(BlackBoneEntity.Effect effect : this.effects) {
            effect.discard();
         }

         this.effects.clear();
         if (this.fx != null) {
            this.fx.clear();
         }

         this.restoreTerrain(serverLevel);
         if (reason.shouldDestroy()) {
            BlackBoneCrater.fall(serverLevel, this.getUUID());
         }
      }

      super.remove(reason);
   }

   private void tickEffects(ServerLevel level) {
      if (!this.effects.isEmpty()) {
         for(BlackBoneEntity.Effect effect : new ArrayList<BlackBoneEntity.Effect>(this.effects)) {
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

   private Vec3 backward() {
      return this.forward().scale(-1.0D);
   }

   private static Vec3 horizontal(Vec3 v) {
      return new Vec3(v.x, 0.0D, v.z);
   }

   private static Vec3 rotateY(Vec3 v, double degrees) {
      double a = Math.toRadians(degrees);
      return new Vec3(v.x * Math.cos(a) - v.z * Math.sin(a), 0.0D, v.x * Math.sin(a) + v.z * Math.cos(a));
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

   private void lockYaw(float yaw) {
      this.setYRot(yaw);
      this.yRotO = yaw;
      this.yBodyRot = yaw;
      this.yBodyRotO = yaw;
      this.yHeadRot = yaw;
      this.yHeadRotO = yaw;
      this.setXRot(0.0F);
   }

   private void lunge(double speed) {
      Vec3 forward = this.forward();
      this.setDeltaMovement(forward.x * speed, 0.1D, forward.z * speed);
      this.hasImpulse = true;
   }

   private boolean blinkTo(ServerLevel level, Vec3 dest) {
      for(int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) {
         Vec3 candidate = new Vec3(dest.x, Math.floor(dest.y) + (double)dy, dest.z);
         AABB box = this.getDimensions(this.getPose()).makeBoundingBox(candidate);
         BlockPos below = BlockPos.containing(candidate.x, candidate.y - 0.5D, candidate.z);
         if (level.noCollision(this, box) && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0D, this.getZ(), 20, 0.6D, 0.8D, 0.6D, 0.04D);
            this.teleportTo(candidate.x, candidate.y, candidate.z);
            this.getNavigation().stop();
            level.sendParticles(ParticleTypes.FLAME, candidate.x, candidate.y + 1.0D, candidate.z, 20, 0.6D, 0.8D, 0.6D, 0.04D);
            return true;
         }
      }

      return false;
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
      return this.level().getEntitiesOfClass(LivingEntity.class, area, (e) -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof BlackBoneEntity) && !e.getTags().contains("legendarybosses.fx"));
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

         if (hurt && this.getPhase() == BlackBoneEntity.Phase.HELLFIRE) {
            Scorch.add(victim, 40);
         }

         return hurt;
      }
   }

   private boolean lavaStrike(LivingEntity victim, float multiplier) {
      boolean hurt = this.strike(victim, multiplier);
      if (multiplier > 0.0F && victim.isAlive()) {
         Scorch.add(victim, 60);
      }

      return hurt;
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
         if (!(dist > range + (double)victim.getBbWidth() * 0.5D + (double)this.getBbWidth() * 0.5D) && (!(dist > 1.0D) || !(to.normalize().dot(forward) < minDot)) && this.strike(victim, multiplier)) {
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
      BlockPos floor = this.floorAt(level, x, z, refY);
      return floor == null ? refY : (double)floor.getY() + 1.0D;
   }

   private Vec3 groundAt(ServerLevel level, Vec3 p) {
      return new Vec3(p.x, this.groundY(level, p.x, p.z, p.y), p.z);
   }

   private void groundBurst(ServerLevel level, Vec3 at, int count) {
      BlockPos below = BlockPos.containing(at.x, at.y - 0.5D, at.z);
      BlockState state = level.getBlockState(below);
      if (!state.isAir()) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y + 0.1D, at.z, count, 0.5D, 0.1D, 0.5D, 0.15D);
      }

   }

   public boolean hurt(DamageSource source, float amount) {
      Entity attacker = source.getEntity();
      if (attacker == this) {
         return false;
      } else {
         boolean bypass = isUnstoppable(source);
         if (this.currentMove != null && this.currentMove.cinematic() && !bypass) {
            return false;
         } else if (this.guardBlocks(source)) {
            return false;
         } else {
            Player finisher = bypass ? null : this.execution.finisher(source, this.currentMove == BlackBoneEntity.Move.BROKEN, this.moveTick);
            if (finisher != null) {
               amount = this.execution.finishingDamage(amount);
            } else if (this.currentMove == BlackBoneEntity.Move.BROKEN || this.currentMove == BlackBoneEntity.Move.EXECUTED) {
               amount *= 1.5F;
            }

            boolean hurt = super.hurt(source, amount);
            if (hurt && finisher != null && this.currentMove == BlackBoneEntity.Move.BROKEN && !this.isDeadOrDying()) {
               Level var8 = this.level();
               if (var8 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var8;
                  this.finishMove(serverLevel);
                  this.execution.begin(finisher);
                  this.startMove(BlackBoneEntity.Move.EXECUTED, this.getTarget());
               }
            }

            return hurt;
         }
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      level.sendParticles(ORANGE_SMALL, at.x, at.y, at.z, 6, 0.12D, 0.12D, 0.12D, 0.0D);
      level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
      level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, 0.15D, 0.15D, 0.15D, 0.3D);
      if (extras) {
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.7F + this.random.nextFloat() * 0.3F);
      }

   }

   protected boolean isDisplacingPlayers() {
      return this.currentMove == BlackBoneEntity.Move.TRAMPLE || this.currentMove == BlackBoneEntity.Move.FOUR_KNOCKS || this.currentMove == BlackBoneEntity.Move.HELLFALL || this.currentMove == BlackBoneEntity.Move.EARTHSPLITTER || this.currentMove == BlackBoneEntity.Move.BEDROCK_PILLARS || this.currentMove == BlackBoneEntity.Move.CINDER_DASH || this.currentMove == BlackBoneEntity.Move.ERUPTION || this.currentMove == BlackBoneEntity.Move.HELL_RIDE || this.currentMove == BlackBoneEntity.Move.BURNING_FURROW || this.currentMove == BlackBoneEntity.Move.THE_LID;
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
      Level ground = this.level();
      if (ground instanceof ServerLevel serverLevel) {
         this.animForm("taunt");
         Vec3 var4 = this.groundAt(serverLevel, target.position());
         this.dfx().lavaColumn(var4, (float)Mth.clamp(target.getY() - var4.y + 1.0D, 3.0D, 24.0D), 1.4F, 8);
         serverLevel.playSound((Player)null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.5F);
         serverLevel.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY() + 1.0D, target.getZ(), 14, 0.4D, 0.6D, 0.4D, 0.0D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.blackbone.no_fly." + this.random.nextInt(3)));
         if (target.getAbilities().flying) {
            target.getAbilities().flying = false;
            target.onUpdateAbilities();
         }

         target.setDeltaMovement(target.getDeltaMovement().x * 0.3D, -1.4D, target.getDeltaMovement().z * 0.3D);
         target.hurtMarked = true;
         target.fallDistance = 0.0F;
         Scorch.add(target, 60);
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.GROUNDED.get(), Integer.MAX_VALUE, 0));
         target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
      }
   }

   private void punishInfinityGear(ServerPlayer target) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         this.animForm("taunt");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 0.8F, 0.7F);
         serverLevel.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY() + 1.0D, target.getZ(), 12, 0.4D, 0.6D, 0.4D, 0.0D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.blackbone.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
   }

   private final class Boulder extends BlackBoneEntity.Effect {
      private final Vec3 from;
      private final Vec3 to;
      private final int flight;
      private final DisplayFx.Handle rock;

      Boulder(Vec3 from, Vec3 to, int flight) {
         this.from = from;
         this.to = to;
         this.flight = flight;
         this.rock = BlackBoneEntity.this.dfx().boulder(from, 1.7F, flight + 2);
      }

      boolean tick(ServerLevel level) {
         double f = Math.min(1.0D, (double)(this.age + 1) / (double)this.flight);
         double top = Math.max(this.from.y, this.to.y) + 2.5D;
         double y = (1.0D - f) * (1.0D - f) * this.from.y + 2.0D * (1.0D - f) * f * top + f * f * this.to.y;
         Vec3 p = new Vec3(Mth.lerp(f, this.from.x, this.to.x), y, Mth.lerp(f, this.from.z, this.to.z));
         this.rock.moveNow(DisplayFx.Pose.box(DisplayFx.vec(p.subtract(this.from)), (new Quaternionf()).rotateY((float)this.age * 0.5F).rotateX((float)this.age * 0.4F), new Vector3f(1.7F, 1.7F, 1.7F)), 1);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), p.x, p.y, p.z, 3, 0.4D, 0.4D, 0.4D, 0.05D);
         if (this.age >= this.flight) {
            BlackBoneEntity.this.pulse(2);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState()), this.to.x, this.to.y + 0.6D, this.to.z, 60, 1.2D, 0.6D, 1.2D, 0.25D);
            BlackBoneEntity.this.dfx().chips(this.to.add(0.0D, 0.6D, 0.0D), 30, 3.5D, 16);
            BlackBoneEntity.this.shockwave(level, this.to, 3.6D, 1.5F, 1.0D, 0.55D);
            return true;
         } else {
            return false;
         }
      }

      void discard() {
         this.rock.kill();
      }
   }

   private static record Cut(String anim, int hit, int length, boolean fromRight, float power) {
   }

   private abstract static class Effect {
      int age;

      abstract boolean tick(ServerLevel var1);

      void discard() {
      }
   }

   private final class EruptionRing extends BlackBoneEntity.Effect {
      private final Vec3 center;
      private final double radius;
      private final int delay;
      private final double gapAngle;

      EruptionRing(Vec3 center, double radius, int delay, double gapAngle) {
         this.center = center;
         this.radius = radius;
         this.delay = delay;
         this.gapAngle = gapAngle;
      }

      private boolean inGap(double a) {
         double gap = 0.5D;
         double d = Math.abs(Mth.wrapDegrees(Math.toDegrees(a - this.gapAngle))) * (double)((float)Math.PI / 180F);
         return d < gap || Math.abs(d - Math.PI) < gap;
      }

      boolean tick(ServerLevel level) {
         int count = (int)(this.radius * 3.0D);
         if (this.age == 0) {
            for(int i = 0; i < count; ++i) {
               double a = (double)i * Math.PI * 2.0D / (double)count;
               if (!this.inGap(a)) {
                  BlackBoneEntity.this.dfx().cracks(BlackBoneEntity.this.groundAt(level, this.center.add(Math.cos(a) * this.radius, 0.0D, Math.sin(a) * this.radius)), 2, 0.5D, 1.2D, this.delay + 10);
               }
            }
         }

         if (this.age != this.delay + 8) {
            return false;
         } else {
            for(int i = 0; i < count; ++i) {
               double a = (double)i * Math.PI * 2.0D / (double)count;
               if (!this.inGap(a)) {
                  Vec3 p = BlackBoneEntity.this.groundAt(level, this.center.add(Math.cos(a) * this.radius, 0.0D, Math.sin(a) * this.radius));
                  BlackBoneEntity.this.dfx().lavaColumn(p, 3.6F, 1.1F, 8);

                  for(LivingEntity victim : BlackBoneEntity.this.victims((new AABB(p, p)).inflate(1.3D, 3.0D, 1.3D))) {
                     if (BlackBoneEntity.this.moveHits.add(victim) && BlackBoneEntity.this.lavaStrike(victim, 1.1F)) {
                        BlackBoneEntity.this.knock(victim, victim.position().subtract(this.center), 0.7D, 0.7D);
                     }
                  }
               }
            }

            BlackBoneEntity.this.moveHits.clear();
            level.playSound((Player)null, BlockPos.containing(this.center), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
            level.playSound((Player)null, BlockPos.containing(this.center), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);
            return true;
         }
      }
   }

   private final class Fissure extends BlackBoneEntity.Effect {
      private static final int LEAD = 7;
      private final Vec3 origin;
      private final Vec3 dir;
      private final double length;
      private final Set<LivingEntity> hit = new HashSet();

      Fissure(Vec3 origin, Vec3 dir, double length) {
         this.origin = origin;
         this.dir = dir;
         this.length = length;
         BlackBoneEntity.this.dfx().fissure(origin, dir, (float)length, 0, 7 + (int)(length / 2.0D) - 2, 7 + (int)(length / 2.0D) + 28);
      }

      boolean tick(ServerLevel level) {
         if (this.age < 7) {
            return false;
         } else {
            double d = (double)(this.age - 7) * 2.0D + 1.0D;
            if (d > this.length) {
               return true;
            } else {
               Vec3 p = this.origin.add(this.dir.scale(d));
               Vec3 ground = BlackBoneEntity.this.groundAt(level, p);
               BlackBoneEntity.this.moltenPatch(level, ground, 1.6D, 50);
               if (this.age % 2 == 0) {
                  BlackBoneEntity.this.dfx().lavaColumn(ground, 2.6F, 1.0F, 4);
                  level.playSound((Player)null, BlockPos.containing(ground), SoundEvents.LAVA_POP, SoundSource.HOSTILE, 1.5F, 0.6F);
               }

               BlackBoneEntity.this.groundBurst(level, ground, 8);
               level.sendParticles(ParticleTypes.LAVA, ground.x, ground.y + 0.3D, ground.z, 2, 0.3D, 0.2D, 0.3D, 0.0D);

               for(LivingEntity victim : BlackBoneEntity.this.victims((new AABB(ground, ground)).inflate(1.5D, 2.5D, 1.5D))) {
                  if (BlackBoneEntity.horizontal(victim.position().subtract(ground)).length() <= 1.6D && this.hit.add(victim) && BlackBoneEntity.this.lavaStrike(victim, 1.3F)) {
                     BlackBoneEntity.this.knock(victim, this.dir, 0.5D, 0.9D);
                  }
               }

               return false;
            }
         }
      }
   }

   private final class LavaBomb extends BlackBoneEntity.Effect {
      private final Vec3 from;
      private final Vec3 to;
      private final int flight;
      private final DisplayFx.Handle glob;

      LavaBomb(Vec3 from, Vec3 to, int flight) {
         this.from = from;
         this.to = to;
         this.flight = flight;
         this.glob = BlackBoneEntity.this.vfx().block(((Block)LbBlocks.MOLTEN_FLOOR.get()).defaultBlockState(), from, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f(0.7F, 0.7F, 0.7F))).life(flight + 2);
         BlackBoneEntity.this.dfx().mark(to, 2.4F, flight, 4);
      }

      boolean tick(ServerLevel level) {
         double f = Math.min(1.0D, (double)(this.age + 1) / (double)this.flight);
         double top = Math.max(this.from.y, this.to.y) + 6.0D;
         double y = (1.0D - f) * (1.0D - f) * this.from.y + 2.0D * (1.0D - f) * f * top + f * f * this.to.y;
         Vec3 p = new Vec3(Mth.lerp(f, this.from.x, this.to.x), y, Mth.lerp(f, this.from.z, this.to.z));
         this.glob.moveNow(DisplayFx.Pose.box(DisplayFx.vec(p.subtract(this.from)), (new Quaternionf()).rotateY((float)this.age * 0.6F), new Vector3f(0.7F, 0.7F, 0.7F)), 1);
         level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
         if (this.age % 3 == 0) {
            level.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
         }

         if (this.age >= this.flight) {
            BlackBoneEntity.this.moltenPatch(level, this.to, 1.7D, 70);
            BlackBoneEntity.this.dfx().sparks(this.to.add(0.0D, 0.3D, 0.0D), 12, 1.6D, 12);
            BlackBoneEntity.this.dfx().ring(this.to, 0.3F, 2.6F, 5, 4, 0.3F);
            level.playSound((Player)null, BlockPos.containing(this.to), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.0F);

            for(LivingEntity victim : BlackBoneEntity.this.victims((new AABB(this.to, this.to)).inflate(2.4D, 2.5D, 2.4D))) {
               if (BlackBoneEntity.horizontal(victim.position().subtract(this.to)).length() <= 2.4D && BlackBoneEntity.this.lavaStrike(victim, 1.0F)) {
                  BlackBoneEntity.this.knock(victim, victim.position().subtract(this.to), 0.5D, 0.4D);
               }
            }

            return true;
         } else {
            return false;
         }
      }

      void discard() {
         this.glob.kill();
      }
   }

   private final class LavaWave extends BlackBoneEntity.Effect {
      private static final double SPEED = 0.7D;
      private final Vec3 origin;
      private final Vec3 dir;
      private final Vec3 across;
      private final int halfWidth;
      private final double length;
      private final Set<LivingEntity> hit = new HashSet();
      private int lastRow = -1;

      LavaWave(Vec3 origin, Vec3 dir, int width, double length) {
         this.origin = origin;
         this.dir = dir;
         this.across = new Vec3(-dir.z, 0.0D, dir.x);
         this.halfWidth = width / 2;
         this.length = length;
      }

      boolean tick(ServerLevel level) {
         double d = 1.5D + (double)this.age * 0.7D;
         if (d > this.length) {
            return true;
         } else {
            Vec3 middle = this.origin.add(this.dir.scale(d));
            int row = (int)d;
            if (row != this.lastRow) {
               this.lastRow = row;

               for(int i = -this.halfWidth; i <= this.halfWidth; ++i) {
                  Vec3 p = middle.add(this.across.scale((double)i));
                  BlockPos floor = BlackBoneEntity.this.floorAt(level, p.x, p.z, this.origin.y);
                  if (floor != null) {
                     CreationBlocks.place(level, floor.above(), ((Block)LbBlocks.MOLTEN_FLOOR.get()).defaultBlockState(), 4, BlackBoneEntity.this.getUUID(), false, true);
                  }

                  level.sendParticles(ParticleTypes.FLAME, p.x, this.origin.y + 0.6D, p.z, 1, 0.2D, 0.2D, 0.2D, 0.01D);
               }

               if (row % 3 == 0) {
                  level.playSound((Player)null, BlockPos.containing(middle), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.6F);
               }
            }

            for(LivingEntity victim : BlackBoneEntity.this.victims((new AABB(middle, middle)).inflate((double)this.halfWidth + 1.0D, 2.0D, (double)this.halfWidth + 1.0D))) {
               Vec3 off = victim.position().subtract(middle);
               double crest = BlackBoneEntity.this.groundAt(level, victim.position()).y + 0.95D;
               if (Math.abs(off.dot(this.dir)) < 1.3D && Math.abs(off.dot(this.across)) < (double)this.halfWidth + 0.6D && victim.getY() < crest && this.hit.add(victim) && BlackBoneEntity.this.lavaStrike(victim, 1.1F)) {
                  BlackBoneEntity.this.knock(victim, this.dir, 0.9D, 0.5D);
               }
            }

            return false;
         }
      }
   }

   private static enum Move {
      RIDE_CUTS(5, 0.0D, 5.5D, 22, 10, (String)null),
      HELL_RIDE(5, 7.0D, 42.0D, 110, 8, "hell_ride"),
      RIDE_BY(5, 3.5D, 14.0D, 70, 6, "ride_by"),
      TRAMPLE(5, 0.0D, 6.5D, 110, 6, "trample"),
      EARTHSPLITTER(7, 4.0D, 30.0D, 170, 6, "earthsplitter"),
      BURNING_FURROW(5, 5.0D, 30.0D, 320, 4, "burning_furrow"),
      MAGMA_FLING(5, 8.0D, 42.0D, 180, 5, "magma_fling"),
      FOUR_KNOCKS(7, 0.0D, 26.0D, 380, 4, "four_knocks"),
      GREAT_CUTS(2, 0.0D, 5.0D, 24, 10, (String)null),
      CLEAVING_LEAP(2, 3.0D, 13.0D, 90, 7, "cleaving_leap"),
      LAVA_WAVE(2, 3.0D, 24.0D, 140, 6, "lava_wave"),
      BEDROCK_CELL(6, 0.0D, 18.0D, 420, 5, "bedrock_cell"),
      BEDROCK_PILLARS(2, 5.0D, 28.0D, 200, 5, "bedrock_pillars"),
      CINDER_DASH(2, 5.0D, 18.0D, 70, 6, "cinder_dash"),
      BEDROCK_HURL(2, 8.0D, 40.0D, 200, 5, "bedrock_hurl"),
      MOLTEN_CYCLONE(2, 0.0D, 8.0D, 260, 4, "molten_cyclone"),
      MAGMA_TIDE(4, 0.0D, 42.0D, 520, 6, "magma_tide"),
      HELLFALL(4, 7.0D, 40.0D, 240, 5, "hellfall"),
      ERUPTION(4, 0.0D, 32.0D, 300, 4, "eruption"),
      THE_LID(4, 0.0D, 30.0D, 800, 3, "the_lid"),
      FAULT_LINE(2, 4.0D, 30.0D, 680, 4, "fault_line"),
      INTRO(0, 0.0D, 0.0D, 0, 0, (String)null),
      UNHORSE(0, 0.0D, 0.0D, 0, 0, (String)null),
      REMOUNT(0, 0.0D, 0.0D, 0, 0, (String)null),
      DEATH(0, 0.0D, 0.0D, 0, 0, (String)null),
      BROKEN(0, 0.0D, 0.0D, 0, 0, (String)null),
      EXECUTED(0, 0.0D, 0.0D, 0, 0, (String)null);

      final int forms;
      final double minRange;
      final double maxRange;
      final int cooldown;
      final int weight;
      final String nameKey;

      private Move(int forms, double minRange, double maxRange, int cooldown, int weight, String nameKey) {
         this.forms = forms;
         this.minRange = minRange;
         this.maxRange = maxRange;
         this.cooldown = cooldown;
         this.weight = weight;
         this.nameKey = nameKey;
      }

      boolean cinematic() {
         return this == INTRO || this == UNHORSE || this == REMOUNT || this == DEATH;
      }

      int firstPhase() {
         return (this.forms & 1) != 0 ? 0 : ((this.forms & 2) != 0 ? 1 : 2);
      }

      // $FF: synthetic method
      private static BlackBoneEntity.Move[] $values() {
         return new BlackBoneEntity.Move[]{RIDE_CUTS, HELL_RIDE, RIDE_BY, TRAMPLE, EARTHSPLITTER, BURNING_FURROW, MAGMA_FLING, FOUR_KNOCKS, GREAT_CUTS, CLEAVING_LEAP, LAVA_WAVE, BEDROCK_CELL, BEDROCK_PILLARS, CINDER_DASH, BEDROCK_HURL, MOLTEN_CYCLONE, MAGMA_TIDE, HELLFALL, ERUPTION, THE_LID, FAULT_LINE, INTRO, UNHORSE, REMOUNT, DEATH, BROKEN, EXECUTED};
      }
   }

   private static record Overlay(BlockState under, int at) {
   }

   public static enum Phase {
      RIDER,
      UNHORSED,
      HELLFIRE;

      // $FF: synthetic method
      private static BlackBoneEntity.Phase[] $values() {
         return new BlackBoneEntity.Phase[]{RIDER, UNHORSED, HELLFIRE};
      }
   }

   private final class Pillar extends BlackBoneEntity.Effect {
      private static final int DELAY = 8;
      private final Vec3 ground;

      Pillar(Vec3 ground) {
         this.ground = ground;
         BlackBoneEntity.this.dfx().mark(ground, 1.6F, 8, 6);
         BlackBoneEntity.this.dfx().cracks(ground, 5, 0.6D, 1.8D, 16);
      }

      boolean tick(ServerLevel level) {
         if (this.age != 8) {
            return false;
         } else {
            BlockPos base = BlockPos.containing(this.ground);

            for(int y = 0; y < 4; ++y) {
               for(int[] c : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                  if (y < 2 || c[0] == 0 && c[1] == 0) {
                     BlackBoneEntity.this.bedrock(level, base.offset(c[0], y, c[1]), 54);
                  }
               }
            }

            level.playSound((Player)null, base, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
            level.playSound((Player)null, base, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
            BlackBoneEntity.this.dfx().chips(this.ground.add(0.0D, 0.5D, 0.0D), 14, 2.0D, 12);

            for(LivingEntity victim : BlackBoneEntity.this.victims((new AABB(this.ground, this.ground)).inflate(1.8D, 3.0D, 1.8D))) {
               if (BlackBoneEntity.horizontal(victim.position().subtract(this.ground)).length() <= 1.8D && BlackBoneEntity.this.strike(victim, 0.9F)) {
                  victim.teleportTo(victim.getX(), Math.max(victim.getY(), this.ground.y + (Math.abs(victim.getX() - this.ground.x) < 0.8D && Math.abs(victim.getZ() - this.ground.z) < 0.8D ? 4.0D : 2.0D)), victim.getZ());
                  BlackBoneEntity.this.knock(victim, victim.position().subtract(this.ground), 0.7D, 0.8D);
               }
            }

            return true;
         }
      }
   }

   private final class RideGoal extends Goal {
      private int circleTimer;
      private float circleSide = 1.0F;

      RideGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = BlackBoneEntity.this.getTarget();
         return target != null && target.isAlive() && BlackBoneEntity.this.currentMove == null && !BlackBoneEntity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void stop() {
         BlackBoneEntity.this.getNavigation().stop();
         BlackBoneEntity.this.getMoveControl().strafe(0.0F, 0.0F);
      }

      public void tick() {
         LivingEntity target = BlackBoneEntity.this.getTarget();
         if (target != null) {
            BlackBoneEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = (double)BlackBoneEntity.this.distanceTo(target);
            double reach = BlackBoneEntity.this.isMounted() ? 5.5D : 3.6D;
            if (dist > reach) {
               BlackBoneEntity.this.getNavigation().moveTo(target, dist > 12.0D ? (BlackBoneEntity.this.isMounted() ? 1.8D : 1.5D) : 1.15D);
            } else {
               BlackBoneEntity.this.getNavigation().stop();
               if (--this.circleTimer <= 0) {
                  this.circleTimer = 30 + BlackBoneEntity.this.random.nextInt(40);
                  this.circleSide = BlackBoneEntity.this.random.nextBoolean() ? 1.0F : -1.0F;
               }

               BlackBoneEntity.this.turnToward(target, 30.0F);
               BlackBoneEntity.this.getMoveControl().strafe(dist < 2.4D ? -0.4F : 0.0F, 0.5F * this.circleSide);
            }
         }
      }
   }
}
