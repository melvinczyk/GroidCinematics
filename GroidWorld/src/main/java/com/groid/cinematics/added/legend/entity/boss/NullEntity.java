package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import com.groid.cinematics.added.legend.entity.fx.FxCleanup;
import com.groid.cinematics.added.legend.entity.fx.NullFx;
import com.groid.cinematics.added.legend.event.ForcedDeath;
import com.groid.cinematics.added.legend.event.NullStash;
import com.groid.cinematics.added.legend.LbEffects;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import com.groid.cinematics.added.legend.util.TotemCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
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
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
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

public class NullEntity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(NullEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(NullEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(NullEntity.class, EntityDataSerializers.BOOLEAN);
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_null_slayer");
   private static final float VOID_HEALTH_FRACTION = 0.66F;
   private static final float ABSENT_HEALTH_FRACTION = 0.33F;
   private static final float PROJECTILE_PASS_CHANCE = 0.3F;
   private static final int HAND_DELETE_TICKS = 50;
   private static final int HAND_DELETE_TICKS_HEAVY = 80;
   private static final int HAND_DELETE_COOLDOWN = 400;
   private static final int ARMOR_DELETE_TICKS = 100;
   private static final int PALM_ERASE_TICKS = 50;
   private static final int FORMAT_ERASE_TICKS = 120;
   private static final int SEGFAULT_INTERVAL = 140;
   private static final int SIGKILL_FIRE = 24;
   private static final double SIGKILL_RANGE = 48.0D;
   private static final int SIGKILL_MAX_TICKS = 1200;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private static final int MAX_ERASED_BLOCKS = 1200;
   private static final int ERASE_FLAGS = 18;
   private static final DustParticleOptions BLACK = new DustParticleOptions(new Vector3f(0.02F, 0.02F, 0.02F), 1.6F);
   private static final DustParticleOptions WHITE = new DustParticleOptions(new Vector3f(1.0F, 1.0F, 1.0F), 1.2F);
   private static final DustParticleOptions WHITE_SMALL = new DustParticleOptions(new Vector3f(1.0F, 1.0F, 1.0F), 0.7F);
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.null.idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.null.walk");
   private static final RawAnimation HOVER = RawAnimation.begin().thenLoop("animation.null.hover");
   private static final RawAnimation ORBIT = RawAnimation.begin().thenLoop("animation.null.orbit");
   private static final RawAnimation HALO_IDLE = RawAnimation.begin().thenLoop("animation.null.halo_idle");
   private static final RawAnimation HALO_FAST = RawAnimation.begin().thenLoop("animation.null.halo_fast");
   private static final RawAnimation GUARD = RawAnimation.begin().thenLoop("animation.null.guard");
   private static final double HALO_UP = 1.8125D;
   private static final double HALO_BACK = 0.5D;
   private static final float HALO_RADIUS = 0.8125F;
   private static final String[] ACTION_ANIMS = new String[]{"palm_right", "palm_left", "double_palm", "swipe", "point", "raise", "clap", "channel", "twitch", "vanish", "appear", "phase", "death", "intro", "halo_cast", "broken", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"raise", "channel", "vanish", "broken", "executed"};
   private final EnumMap<NullEntity.Move, Integer> moveCooldowns = new EnumMap(NullEntity.Move.class);
   private NullEntity.Move currentMove;
   private NullEntity.Move lastMove;
   private NullEntity.Move chainNext;
   private final CombatFlow flow = new CombatFlow();
   private static final int RMRF_RISE = 16;
   private static final int RMRF_WAVES = 3;
   private static final int RMRF_WAVE_TICKS = 24;
   private static final int RMRF_WARN = 12;
   private static final double RMRF_RADIUS = 10.5D;
   private static final double RMRF_TILE = 2.0D;
   private static final int RMRF_ENTER = 18;
   private static final double RMRF_BURST_RADIUS = 6.0D;
   private final LegendExecution execution = new LegendExecution(this, LegendExecution.Tier.NULL);
   private final List<Vec3> rmrfTiles = new ArrayList();
   private int moveTick;
   private LivingEntity moveTarget;
   private Vec3 moveAnchor;
   private int recoveryTicks = 40;
   private NullEntity.Phase pendingPhase;
   private boolean vanished;
   private int segfaultTimer = 140;
   private final List<NullEntity.UndoMark> undoMarks = new ArrayList();
   private final List<Vec3[]> haloRays = new ArrayList();
   private float cinemaYaw;
   private int pulseSeq;
   private final List<NullEntity.Effect> effects = new ArrayList();
   private DisplayFx fx;
   private NullFx nfx;
   private final Map<BlockPos, NullEntity.Erasure> erased = new LinkedHashMap();
   private boolean playedEntrance;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private int handDeleteCooldown;
   private final Map<ServerPlayer, Vec3> sigkillPinned = new LinkedHashMap();
   private final Map<ServerPlayer, Integer> sigkillNext = new LinkedHashMap();
   private boolean sigkillDone;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private static final int DEATH_CLIMAX_TICK = 100;
   private boolean finishingDeath;
   private DamageSource deathSource;
   private Player deathKiller;

   private static CombatFlow.Role role(NullEntity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case PALM_COMBO:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case NOT_THERE:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case NONEXISTENT:
            case COLLAPSE:
               var10000 = CombatFlow.Role.STRIKE;
               break;
            case ERASE_LINE:
            case NULL_POINTER:
            case VOID_ORB:
            case COPY_PASTE:
            case GRASP:
            case VOID_HALO:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case FORMAT:
            case UNDO:
            case RETURN_NULL:
            case RM_RF:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   public NullEntity(EntityType<? extends NullEntity> type, Level level) {
      super(type, level);
      this.setBossBarColor(BossBarColor.WHITE);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 2950.0D).add(Attributes.ATTACK_DAMAGE, 22.0D).add(Attributes.MOVEMENT_SPEED, 0.36D).add(Attributes.ARMOR, 60.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, NullEntity.Phase.BASE.ordinal());
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new NullEntity.StalkGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
         public boolean canUse() {
            return NullEntity.this.getTarget() == null && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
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

      this.startMove(NullEntity.Move.valueOf(name), this.getTarget());
   }

   public void directorPhase(NullEntity.Phase phase) {
      this.setPhase(phase);
   }

   public boolean directorBusy() {
      return this.currentMove != null;
   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return NullEntity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 0.66F;
            break;
         case VOID:
            var10000 = 0.33F;
            break;
         case ABSENT:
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
      return this.currentMove == NullEntity.Move.DEATH;
   }

   protected String victoryAnim() {
      return "point";
   }

   protected void tickDeparture(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("vanish");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 0.8F);
      }

      if (k == 6) {
         this.vanish(level);
      }

      if (k > 6 && k % 5 == 0) {
         Vec3 p = this.departurePoint((double)((k - 6) / 5) * 1.2D);
         this.footprint(level, p);
         level.playSound((Player)null, p.x, p.y, p.z, SoundEvents.STONE_STEP, SoundSource.HOSTILE, 1.0F, 0.5F);
      }

   }

   protected void playVanishFx(ServerLevel level) {
      Vec3 p = this.departurePoint(12.0D);
      level.playSound((Player)null, p.x, p.y, p.z, SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 1.4F, 0.5F);
   }

   private Vec3 departurePoint(double distance) {
      Vec3 away = this.position().subtract(this.victoryFocus()).multiply(1.0D, 0.0D, 1.0D);
      if (away.lengthSqr() < 1.0E-4D) {
         away = this.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
      }

      return this.position().add(away.normalize().scale(distance));
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public NullEntity.Phase getPhase() {
      return NullEntity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, NullEntity.Phase.values().length - 1)];
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
   }

   public boolean invertsImpactFrames() {
      return true;
   }

   private void pulse(int kind) {
      ++this.pulseSeq;
      this.entityData.set(DATA_PULSE, this.pulseSeq * 4 + kind);
   }

   private void cinema(boolean on) {
      this.entityData.set(DATA_CINEMA, on);
   }

   private void setPhase(NullEntity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
      this.applyPhaseLook(phase);
   }

   private void applyPhaseLook(NullEntity.Phase phase) {
      this.setBossBarColor(phase == NullEntity.Phase.VOID ? BossBarColor.PURPLE : BossBarColor.WHITE);
      if (phase == NullEntity.Phase.ABSENT) {
         this.setBossBarName(Component.literal("N").append(Component.literal("ul").withStyle(ChatFormatting.OBFUSCATED)).append("l"));
      } else {
         this.setBossBarName(this.getDisplayName());
      }

   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.NULL;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("NullPhase", this.getPhase().ordinal());
      tag.putBoolean("NullSigkillDone", this.sigkillDone);
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
      ListTag list = new ListTag();

      for(Map.Entry<BlockPos, NullEntity.Erasure> entry : this.erased.entrySet()) {
         CompoundTag e = new CompoundTag();
         e.put("Pos", NbtUtils.writeBlockPos((BlockPos)entry.getKey()));
         e.put("State", NbtUtils.writeBlockState(((NullEntity.Erasure)entry.getValue()).state()));
         list.add(e);
      }

      tag.put("ErasedBlocks", list);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.sigkillDone = tag.getBoolean("NullSigkillDone");
      if (tag.contains("NullPhase")) {
         this.setPhase(NullEntity.Phase.values()[Mth.clamp(tag.getInt("NullPhase"), 0, NullEntity.Phase.values().length - 1)]);
      }

      this.playedEntrance = tag.getBoolean("PlayedEntrance");
      ListTag list = tag.getList("ErasedBlocks", 10);

      for(int i = 0; i < list.size(); ++i) {
         CompoundTag e = list.getCompound(i);
         BlockState state = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), e.getCompound("State"));
         this.erased.put(NbtUtils.readBlockPos(e.getCompound("Pos")), new NullEntity.Erasure(state, 0, false));
      }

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
      controllers.add(new AnimationController[]{new AnimationController(this, "fragments", 0, (state) -> state.setAndContinue(ORBIT))});
      controllers.add(new AnimationController[]{new AnimationController(this, "halo", 20, (state) -> state.setAndContinue(this.getPhase() == NullEntity.Phase.ABSENT ? HALO_FAST : HALO_IDLE))});
      ActionController<NullEntity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.null." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", GUARD, this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<NullEntity> state) {
      return this.isNoGravity() && !this.onGround() ? state.setAndContinue(HOVER) : state.setAndContinue(state.isMoving() ? WALK : IDLE);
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

   private NullFx nfx() {
      if (this.nfx == null) {
         this.nfx = new NullFx(this.vfx(), this.random);
      }

      return this.nfx;
   }

   public void aiStep() {
      super.aiStep();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         if (!this.isDeadOrDying()) {
            if (!this.playedEntrance) {
               this.playedEntrance = true;
               this.startMove(NullEntity.Move.INTRO, this.getTarget());
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            if (this.currentMove == null && !this.isDeparting()) {
               if (this.isNoGravity()) {
                  this.setNoGravity(false);
               }

               if (this.isInvisible() && !this.hasEffect(MobEffects.INVISIBILITY)) {
                  this.setInvisible(false);
                  this.vanished = false;
               }
            }

            this.vfx().tick();
            this.tickEffects(serverLevel);
            this.tickErasures(serverLevel);
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
            if (this.flightAbilityCooldown > 0) {
               --this.flightAbilityCooldown;
            }

            if (this.gearAbilityCooldown > 0) {
               --this.gearAbilityCooldown;
            }

            if (this.handDeleteCooldown > 0) {
               --this.handDeleteCooldown;
            }

            if (this.tickCount % 5 == 0) {
               this.unstick();
            }

            this.checkPhaseThresholds();
            this.tickSegfault(serverLevel);
            if (this.currentMove == null && !this.directorHold && this.getPhase() == NullEntity.Phase.ABSENT && !this.sigkillDone) {
               this.sigkillDone = true;
               if (!this.totemCarriers().isEmpty()) {
                  this.startMove(NullEntity.Move.SIGKILL, (LivingEntity)null);
               }
            }

            if (this.currentMove != null) {
               this.tickCurrentMove(serverLevel);
            } else if (!this.directorHold && target != null && target.isAlive() && --this.recoveryTicks <= 0) {
               this.chooseMove(target);
            }

            if (!this.vanished && this.tickCount % 4 == 0) {
               serverLevel.sendParticles(BLACK, this.getX(), this.getY() + 1.0D + this.random.nextDouble() * 0.8D, this.getZ(), 1, 0.3D, 0.3D, 0.3D, 0.0D);
               if (this.getPhase() == NullEntity.Phase.ABSENT) {
                  serverLevel.sendParticles(WHITE_SMALL, this.getX(), this.getY() + 1.0D, this.getZ(), 1, 0.4D, 0.7D, 0.4D, 0.0D);
               }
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

   private void tickSegfault(ServerLevel level) {
      if (this.getPhase() == NullEntity.Phase.ABSENT && (this.currentMove == null || !this.currentMove.cinematic()) && this.currentMove != NullEntity.Move.RETURN_NULL) {
         if (--this.segfaultTimer <= 0) {
            this.segfaultTimer = 140;

            for(ServerPlayer player : this.getBossBarPlayers()) {
               if (!player.isCreative() && !player.isSpectator() && player.distanceTo(this) < 32.0F) {
                  this.markPointer(level, player.position(), 22);
               }
            }

         }
      }
   }

   private boolean isWatchedBy(LivingEntity viewer) {
      Vec3 look = viewer.getViewVector(1.0F).normalize();
      Vec3 to = this.getEyePosition().subtract(viewer.getEyePosition()).normalize();
      return look.dot(to) > 0.6D;
   }

   private void chooseMove(LivingEntity target) {
      double dist = (double)this.distanceTo(target);
      NullEntity.Phase phase = this.getPhase();
      List<NullEntity.Move> candidates = new ArrayList();
      int totalWeight = 0;

      for(NullEntity.Move move : NullEntity.Move.values()) {
         if (move.weight > 0 && phase.ordinal() >= move.minPhase && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange) && (move != NullEntity.Move.VOID_ORB || this.hasLineOfSight(target))) {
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
            NullEntity.Move move = (NullEntity.Move)candidates.get(i);
            weights[i] = this.flow.weigh(move.weight, role(move), dist, NullEntity.Move.PALM_COMBO.maxRange);
            sum += weights[i];
         }

         int roll = this.random.nextInt(sum);

         for(int i = 0; i < weights.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               this.startMove((NullEntity.Move)candidates.get(i), target);
               return;
            }
         }

      }
   }

   private int cooldown(NullEntity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(NullEntity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.moveAnchor = null;
      this.moveCooldowns.put(move, com.groid.cinematics.memory.Ascend.gap(this, move.cooldown));
      this.flow.start(target);
      this.getNavigation().stop();
      if (move.nameKey != null && LegendRules.SHOW_MOVE_NAMES.get()) {
         this.announce(move.nameKey);
      }

   }

   private void announce(String nameKey) {
      ChatFormatting color = this.getPhase() == NullEntity.Phase.VOID ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.WHITE;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.null." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove.targetless() || target != null && target.isAlive() && !target.isRemoved()) {
         NullEntity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case PALM_COMBO:
               var10000 = this.tickPalmCombo(level, target, k);
               break;
            case NOT_THERE:
               var10000 = this.tickNotThere(level, target, k);
               break;
            case NONEXISTENT:
               var10000 = this.tickNonexistent(level, target, k);
               break;
            case COLLAPSE:
               var10000 = this.tickCollapse(level, k);
               break;
            case ERASE_LINE:
               var10000 = this.tickEraseLine(level, target, k);
               break;
            case NULL_POINTER:
               var10000 = this.tickNullPointer(level, target, k);
               break;
            case VOID_ORB:
               var10000 = this.tickVoidOrb(level, target, k);
               break;
            case COPY_PASTE:
               var10000 = this.tickCopyPaste(level, target, k);
               break;
            case GRASP:
               var10000 = this.tickGrasp(level, target, k);
               break;
            case VOID_HALO:
               var10000 = this.tickVoidHalo(level, target, k);
               break;
            case FORMAT:
               var10000 = this.tickFormat(level, k);
               break;
            case UNDO:
               var10000 = this.tickUndo(level, k);
               break;
            case RETURN_NULL:
               var10000 = this.tickReturnNull(level, k);
               break;
            case RM_RF:
               var10000 = this.tickRmRf(level, k);
               break;
            case SIGKILL:
               var10000 = this.tickSigkill(level, k);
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
            case BROKEN:
               var10000 = this.tickBroken(level, k);
               break;
            case EXECUTED:
               var10000 = this.tickExecuted(level, k);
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
      NullEntity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      if (this.vanished) {
         this.reappear(level);
      }

      this.setNoGravity(false);
      this.fallDistance = 0.0F;
      this.undoMarks.clear();
      this.haloRays.clear();
      this.releaseSigkill();
      this.cinema(false);
      this.rmrfTiles.clear();
      if (finished == NullEntity.Move.EXECUTED) {
         this.execution.end();
      }

      LivingEntity target = this.getTarget();
      CombatFlow var10001 = this.flow;
      CombatFlow.Role var10002 = role(finished);
      byte var10003;
      switch (this.getPhase()) {
         case BASE:
            var10003 = 16;
            break;
         case VOID:
            var10003 = 10;
            break;
         case ABSENT:
            var10003 = 6;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001.finish(var10002, var10003, target != null ? (double)this.distanceTo(target) : Double.MAX_VALUE, NullEntity.Move.PALM_COMBO.maxRange);
      NullEntity.Move next = this.chainNext;
      this.chainNext = null;
      if (finished != null && !finished.cinematic() && target != null && target.isAlive()) {
         if (next == null && !this.directorHold && finished.ranged() && this.getPhase() != NullEntity.Phase.BASE && (double)this.distanceTo(target) > 10.0D && this.random.nextFloat() < 0.45F) {
            next = NullEntity.Move.NOT_THERE;
         }

         if (next != null) {
            this.startMove(next, target);
         }

      }
   }

   private boolean tickPalmCombo(ServerLevel level, LivingEntity target, int k) {
      NullEntity.Phase phase = this.getPhase();
      int gap = phase == NullEntity.Phase.ABSENT ? 11 : 13;
      int hits = phase == NullEntity.Phase.BASE ? 2 : 3;
      int step = k / gap;
      int local = k % gap;
      if (step >= hits) {
         return k >= hits * gap + 4;
      } else {
         boolean finisher = phase != NullEntity.Phase.BASE && step == hits - 1;
         if (local == 0) {
            this.turnToward(target, 45.0F);
            this.anim(finisher ? "double_palm" : (step % 2 == 0 ? "palm_right" : "palm_left"));
            if (this.distanceTo(target) > 2.2F) {
               this.lungeToward(target, finisher ? 0.85D : 0.6D);
            }
         } else if (local < (finisher ? 8 : 5)) {
            this.turnToward(target, 20.0F);
         }

         if (local == (finisher ? 8 : 5)) {
            this.palmImpact(level, finisher, finisher ? 1.5F : 1.0F, finisher ? 1.8D : 0.6D);
         }

         return false;
      }
   }

   private void palmImpact(ServerLevel level, boolean heavy, float multiplier, double knockback) {
      Vec3 palm = this.position().add(this.forward().scale(1.3D)).add(0.0D, 1.35D, 0.0D);
      this.nfx().pixels(palm, heavy ? 16 : 7, heavy ? 2.2D : 1.3D, heavy ? 9 : 6);
      this.nfx().shockPanel(palm, this.forward(), heavy ? 2.6F : 1.4F, heavy ? 9 : 7);
      level.sendParticles(ParticleTypes.SQUID_INK, palm.x, palm.y, palm.z, heavy ? 14 : 6, 0.15D, 0.15D, 0.15D, 0.08D);
      level.playSound((Player)null, this.blockPosition(), heavy ? SoundEvents.WARDEN_ATTACK_IMPACT : SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.2F, heavy ? 0.6F : 0.5F);
      if (heavy) {
         this.nfx().ring(this.position(), 0.5F, 3.5F, 5, NullFx.WHITE, 0.25F);
      }

      List<LivingEntity> hit = this.coneStrike(heavy ? 3.4D : 3.2D, heavy ? 70.0D : 60.0D, multiplier, knockback, heavy ? 0.5D : 0.2D);

      for(LivingEntity victim : hit) {
         this.erasePalmTouch(victim, heavy);
      }

      if (heavy) {
         this.pulse(hit.isEmpty() ? 1 : 2);
      }

   }

   private void erasePalmTouch(LivingEntity victim, boolean heavy) {
      if (victim instanceof ServerPlayer player) {
         if (this.handDeleteCooldown <= 0 && LegendRules.NULL_DELETES_ITEMS.get() && NullStash.delete(player, EquipmentSlot.MAINHAND, heavy ? 80 : 50)) {
            this.handDeleteCooldown = 400;
         }
      }

      if (this.getPhase() == NullEntity.Phase.ABSENT) {
         victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.ERASED.get(), 50, 0, false, false, true));
      }

   }

   private boolean tickNotThere(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("vanish");
         this.moveAnchor = this.position();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.8F, 1.6F);
      }

      if (k == 5) {
         this.vanish(level);
      }

      if (k > 5 && k < 15 && k % 2 == 0) {
         Vec3 dest = behind(target, 2.2D);
         Vec3 p = this.moveAnchor.add(dest.subtract(this.moveAnchor).scale((double)(k - 5) / 10.0D));
         this.footprint(level, p);
      }

      if (k == 15) {
         if (!this.blinkTo(level, behind(target, 2.2D))) {
            this.blinkTo(level, target.position().add(this.right().scale(2.0D)));
         }

         this.nfx().streak(this.moveAnchor.add(0.0D, 1.0D, 0.0D), this.position().add(0.0D, 1.0D, 0.0D), 7);
         this.nfx().slit(this.position(), 2.6F, 8);
         this.reappear(level);
         this.faceTowards(target);
         if ((double)this.distanceTo(target) < 4.0D && this.cooldown(NullEntity.Move.PALM_COMBO) == 0) {
            this.chainNext = NullEntity.Move.PALM_COMBO;
         }
      }

      return k >= 22;
   }

   private boolean tickNonexistent(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("vanish");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 0.8F);
      }

      if (k == 5) {
         this.vanish(level);
      }

      if (k > 5 && k < 46 && k % 6 == 0) {
         double radius = 6.0D - (double)(k - 6) / 40.0D * 3.5D;
         double angle = (double)k * 0.35D + (double)target.getId();
         Vec3 p = target.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
         this.footprint(level, p);
         level.playSound((Player)null, p.x, p.y, p.z, SoundEvents.STONE_STEP, SoundSource.HOSTILE, 1.2F, 0.5F);
      }

      if (k == 46) {
         this.moveAnchor = behind(target, 1.8D);
         tellParticles(level, ParticleTypes.END_ROD, this.moveAnchor.x, this.moveAnchor.y + 1.6D, this.moveAnchor.z, 8, 0.1D, 0.1D, 0.1D, 0.01D);
         tellParticles(level, WHITE, this.moveAnchor.x, this.moveAnchor.y + 1.6D, this.moveAnchor.z, 6, 0.15D, 0.1D, 0.15D, 0.0D);
         level.playSound((Player)null, this.moveAnchor.x, this.moveAnchor.y, this.moveAnchor.z, SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 1.6F, 0.5F);
      }

      if (k == 54) {
         if (!this.blinkTo(level, this.moveAnchor)) {
            this.blinkTo(level, behind(target, 1.8D));
         }

         this.nfx().slit(this.position(), 2.8F, 10);
         this.nfx().haloForm(this.haloCenter(1.0D), this.getYRot(), 0.8125F, 12, 2.5D, 3);
         this.reappear(level);
      }

      if (k == 57) {
         this.faceTowards(target);
         this.anim("double_palm");
      }

      if (k == 65) {
         this.palmImpact(level, true, 1.7F, 2.0D);
         this.chainNext = NullEntity.Move.PALM_COMBO;
         this.moveCooldowns.put(NullEntity.Move.PALM_COMBO, 0);
      }

      return k >= 74;
   }

   private boolean tickEraseLine(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("swipe");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.8F, 0.6F);
      }

      NullEntity.Phase phase = this.getPhase();
      double[] spreads = phase == NullEntity.Phase.BASE ? new double[]{0.0D} : (phase == NullEntity.Phase.VOID ? new double[]{-20.0D, 20.0D} : new double[]{-30.0D, 0.0D, 30.0D});
      if (k < 11 && k % 2 == 0) {
         for(double spread : spreads) {
            Vec3 dir = facing((double)this.getYRot() + spread);

            for(int i = 2; i < 24; i += 2) {
               Vec3 p = this.position().add(dir.scale((double)i));
               tellParticles(level, WHITE_SMALL, p.x, this.groundY(level, p.x, p.z, this.getY()) + 0.15D, p.z, 1, 0.3D, 0.0D, 0.3D, 0.0D);
            }
         }
      }

      if (k == 11) {
         for(double spread : spreads) {
            this.effects.add(new NullEntity.EraseLine(this.position(), facing((double)this.getYRot() + spread), 24, phase == NullEntity.Phase.BASE ? null : target));
         }

         this.nfx().cracks(this.position(), 6, 1.5D, 3.0D, 30);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      return k >= 22;
   }

   private boolean tickNullPointer(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 3;
            break;
         case VOID:
            var10000 = 5;
            break;
         case ABSENT:
            var10000 = 7;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int gap = this.getPhase() == NullEntity.Phase.BASE ? 10 : 7;
      if (k % gap == 0 && k / gap < count) {
         this.faceTowards(target);
         this.anim("point");
         Vec3 lead = target.position().add(this.targetVelocity.x * 14.0D, 0.0D, this.targetVelocity.z * 14.0D);
         if (k / gap >= 3) {
            lead = lead.add((this.random.nextDouble() - 0.5D) * 6.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 6.0D);
         }

         this.markPointer(level, lead, 22);
      }

      return k >= count * gap + 6;
   }

   private void markPointer(ServerLevel level, Vec3 at, int delay) {
      Vec3 ground = new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
      this.effects.add(new NullEntity.CubeDrop(ground, 2.0F, delay, 1.2F, true));
      level.playSound((Player)null, ground.x, ground.y, ground.z, (SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 1.5F, 0.5F);
   }

   private boolean tickVoidOrb(ServerLevel level, LivingEntity target, int k) {
      int count = this.getPhase().ordinal() + 1;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("raise");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      Vec3 hand = this.position().add(0.0D, 3.4D, 0.0D);
      if (k < 12) {
         if (k % 3 == 0) {
            this.nfx().implodePixels(hand, 6, 2.0D, 6);
         }

         level.sendParticles(ParticleTypes.SQUID_INK, hand.x, hand.y, hand.z, 3, 0.3D, 0.3D, 0.3D, 0.0D);
      }

      if (k >= 12 && (k - 12) % 8 == 0 && (k - 12) / 8 < count) {
         int index = (k - 12) / 8;
         Vec3 from = hand.add(this.right().scale(((double)index - (double)(count - 1) / 2.0D) * 1.5D));
         Display.BlockDisplay display = spawnBlockDisplay(level, Blocks.BLACK_CONCRETE.defaultBlockState(), from, 1.0F);
         if (display != null) {
            this.effects.add(new NullEntity.VoidOrb(display, from, target));
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.0F, 1.4F);
      }

      return k >= 12 + count * 8 + 6;
   }

   private boolean tickCollapse(ServerLevel level, int k) {
      double range = 18.0D;
      if (k == 0) {
         this.anim("raise");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.nfx().staticRing(this.position(), 5.5F, 50, NullFx.WHITE, 0.15F);
      }

      if (k < 44) {
         if (k % 14 == 0) {
            this.nfx().ring(this.position(), (float)range, 1.0F, 14, NullFx.BLACK, 0.4F);
         }

         if (k % 3 == 0) {
            this.nfx().implodePixels(this.position().add(0.0D, 1.2D, 0.0D), 4, 5.0D, 8);
         }

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 6.0D, range))) {
            Vec3 in = horizontal(this.position().subtract(victim.position()));
            double dist = in.length();
            if (!(dist < 1.0D) && !(dist > range)) {
               Vec3 pull = in.normalize().scale(0.08D + 0.025D * (double)this.getPhase().ordinal());
               victim.setDeltaMovement(victim.getDeltaMovement().add(pull));
               victim.hurtMarked = true;
            }
         }

         if (k % 10 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F + (float)k / 60.0F);
         }
      }

      if (k == 44) {
         this.anim("clap");
      }

      if (k == 48) {
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.4D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 80, 0.3D, 0.3D, 0.3D, 0.45D);
         this.nfx().ring(this.position(), 0.5F, 7.0F, 6, NullFx.WHITE, 0.45F);
         this.nfx().ring(this.position(), 0.5F, 5.0F, 8, NullFx.BLACK, 0.3F);
         this.nfx().cracks(this.position(), 12, 2.5D, 6.0D, 40);
         this.nfx().pixels(this.position().add(0.0D, 1.3D, 0.0D), 30, 4.0D, 12);
         this.deletionWave(level, this.position(), 1.5D, 5.5D, 30, 50);

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(5.5D, 3.0D, 5.5D))) {
            Vec3 away = horizontal(victim.position().subtract(this.position()));
            if (!(away.length() > 5.5D) && this.strike(victim, 1.7F)) {
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.2D, 0.65D);
            }
         }
      }

      return k >= 60;
   }

   private boolean tickFormat(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("channel");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.null.format").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }
      }

      if (k < 30 && k % 3 == 0) {
         for(ServerPlayer player : this.getBossBarPlayers()) {
            double angle = (double)k * 0.5D;
            tellParticles(level, ParticleTypes.END_ROD, player.getX() + Math.cos(angle) * 1.2D, player.getY() + 0.2D + (double)k / 15.0D, player.getZ() + Math.sin(angle) * 1.2D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

      if (k == 30) {
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.5F, 0.5F);
         this.nfx().ring(this.position(), 0.5F, 24.0F, 12, NullFx.WHITE, 0.3F);
         this.nfx().haloShatter(this.haloCenter(1.7D), this.getYRot(), 1.625F, 12, 5.0D, 10);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            if (player.distanceTo(this) < 40.0F && !player.isCreative() && !player.isSpectator()) {
               player.addEffect(new MobEffectInstance((MobEffect)LbEffects.ERASED.get(), 120, 0, false, false, true));
               this.deleteRandomArmor(player);
               this.nfx().pixels(player.position().add(0.0D, 1.0D, 0.0D), 14, 2.0D, 8);
            }
         }
      }

      if (k == 34 || k == 44 || k == 54) {
         for(ServerPlayer player : this.getBossBarPlayers()) {
            if (player.distanceTo(this) < 40.0F && !player.isSpectator() && !player.isCreative()) {
               this.markPointer(level, player.position(), 20);
            }
         }
      }

      return k >= 60;
   }

   private boolean tickRmRf(ServerLevel level, int k) {
      LivingEntity target = this.moveTarget;
      int wavesEnd = 88;
      if (k == 0) {
         this.anim("raise");
         this.cinema(true);
         this.pulse(1);
         this.setNoGravity(true);
         Vec3 at = target != null ? target.position() : this.position();
         this.moveAnchor = new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 0.6F);
         this.nfx().glyph(this.moveAnchor, 10.5F, this.getYRot(), wavesEnd + 18 + 6);
         this.terminalLine(Component.literal("$ sudo rm -rf /").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), this.moveAnchor.add(0.0D, 8.0D, 0.0D), 2.2F, wavesEnd);
      }

      Vec3 center = this.moveAnchor;
      if (k < 16) {
         Vec3 over = center.add(0.0D, 4.5D, 0.0D);
         this.setDeltaMovement(over.subtract(this.position()).scale(0.2D));
         this.hasImpulse = true;
         if (target != null) {
            this.faceTowards(target);
         }

         return false;
      } else if (k < wavesEnd) {
         this.setDeltaMovement(Vec3.ZERO);
         int wave = (k - 16) / 24;
         int t = (k - 16) % 24;
         if (t == 0) {
            if (wave == 0) {
               this.anim("channel");
            }

            this.rmrfTiles.clear();
            int cells = (int)Math.ceil(5.25D);

            for(int cx = -cells; cx <= cells; ++cx) {
               for(int cz = -cells; cz <= cells; ++cz) {
                  double x = center.x + (double)cx * 2.0D;
                  double z = center.z + (double)cz * 2.0D;
                  double dx = x - center.x;
                  double dz = z - center.z;
                  if (Math.floorMod(cx + cz + wave, 3) != 0 && !(dx * dx + dz * dz > 110.25D)) {
                     Vec3 tile = new Vec3(x, this.groundY(level, x, z, center.y), z);
                     this.rmrfTiles.add(tile);
                     this.nfx().deletionTile(tile, 1.0F, 12);
                  }
               }
            }

            level.playSound((Player)null, center.x, center.y, center.z, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2.5F, 0.6F + (float)wave * 0.2F);
         }

         if (t == 12) {
            this.pulse(1);
            level.playSound((Player)null, center.x, center.y, center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.5F, 0.8F + (float)wave * 0.15F);
            level.playSound((Player)null, center.x, center.y, center.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
            double half = 1.0D;

            for(LivingEntity victim : this.victims((new AABB(center, center)).inflate(11.5D, 4.0D, 11.5D))) {
               for(Vec3 tile : this.rmrfTiles) {
                  if (Math.abs(victim.getX() - tile.x) <= half && Math.abs(victim.getZ() - tile.z) <= half && victim.getY() - tile.y < 2.5D && victim.getY() - tile.y > -1.0D) {
                     if (this.strike(victim, 1.0F)) {
                        victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3D, 0.45D, victim.getDeltaMovement().z * 0.3D);
                        victim.hurtMarked = true;
                        this.nfx().pixels(victim.position().add(0.0D, 1.0D, 0.0D), 10, 1.2D, 8);
                     }
                     break;
                  }
               }
            }

            for(int i = 0; i < this.rmrfTiles.size(); i += 3) {
               Vec3 tile = (Vec3)this.rmrfTiles.get(i);
               level.sendParticles(BLACK, tile.x, tile.y + 0.2D, tile.z, 2, 0.5D, 0.1D, 0.5D, 0.0D);
            }
         }

         return false;
      } else {
         int e = k - wavesEnd;
         if (e == 0) {
            this.anim("double_palm");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.4F);
            this.nfx().staticRing(center, 6.0F, 22, NullFx.WHITE, 0.4F);
            this.nfx().staticRing(center, 5.3999996F, 22, NullFx.BLACK, 0.25F);
            this.nfx().implodePixels(center.add(0.0D, 1.0D, 0.0D), 40, 6.0D, 18);
         }

         if (e < 18) {
            Vec3 over = center.add(0.0D, 1.5D, 0.0D);
            this.setDeltaMovement(over.subtract(this.position()).scale(0.25D));
            this.hasImpulse = true;
            if (e % 2 == 0) {
               for(LivingEntity victim : this.victims((new AABB(center, center)).inflate(14.5D, 4.0D, 14.5D))) {
                  Vec3 in = center.subtract(victim.position());
                  in = new Vec3(in.x, 0.0D, in.z);
                  if (in.lengthSqr() > 1.0D) {
                     Vec3 pull = in.normalize().scale(0.13D);
                     victim.setDeltaMovement(victim.getDeltaMovement().add(pull.x, 0.0D, pull.z));
                     victim.hurtMarked = true;
                  }
               }
            }

            return false;
         } else {
            if (e == 18) {
               this.anim("clap");
               this.cinema(false);
               this.pulse(3);
               this.setNoGravity(false);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.2F, 0.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.4F);
               this.nfx().ring(center, 0.5F, 9.0F, 8, NullFx.WHITE, 0.6F);
               this.nfx().ring(center, 0.3F, 6.0F, 6, NullFx.BLACK, 0.4F);
               this.nfx().cracks(center, 10, 2.0D, 6.0D, 40);

               for(LivingEntity victim : this.victims((new AABB(center, center)).inflate(6.0D, 3.0D, 6.0D))) {
                  Vec3 out = victim.position().subtract(center);
                  out = new Vec3(out.x, 0.0D, out.z);
                  if (out.length() <= 6.0D && this.strike(victim, 1.6F)) {
                     this.knock(victim, out.lengthSqr() < 1.0E-4D ? this.forward() : out, 1.3D, 0.6D);
                  }
               }
            }

            if (e == 24) {
               this.terminalLine(Component.literal("Segmentation fault (core dumped)").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), this.position().add(0.0D, 2.8D, 0.0D), 1.4F, 50);
               this.chainNext = NullEntity.Move.BROKEN;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private void terminalLine(Component text, Vec3 at, float scale, int life) {
      this.vfx().text(text, at, DisplayFx.Pose.at(new Vector3f(), new Quaternionf(), scale), true, -872415232).life(life);
   }

   private boolean tickBroken(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("broken");
         this.execution.open();
         this.setNoGravity(false);
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 0.4F);
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.nfx().staticRing(ground, 1.6F, this.execution.tier.window, NullFx.WHITE, 0.2F);
         this.nfx().pixels(this.position().add(0.0D, 1.0D, 0.0D), 20, 1.6D, 10);
      }

      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k % 4 == 0) {
         level.sendParticles(this.random.nextBoolean() ? BLACK : WHITE_SMALL, this.getX(), this.getY() + 1.0D, this.getZ(), 3, 0.35D, 0.6D, 0.35D, 0.0D);
      }

      if (k % 17 == 9) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.0F, 0.5F + this.random.nextFloat() * 0.3F);
         this.nfx().pixels(this.position().add(0.0D, 1.6D, 0.0D), 6, 0.8D, 6);
      }

      return k >= this.execution.tier.window;
   }

   private boolean tickExecuted(ServerLevel level, int k) {
      LegendExecution.Step step = this.execution.tick(level, k);
      Vec3 chest = this.position().add(0.0D, 1.2D, 0.0D);
      if (k == 0) {
         this.anim("executed");
         this.cinema(true);
         this.pulse(3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 1.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         this.nfx().shockPanel(chest, this.execution.away(), 3.2F, 8);
         this.nfx().haloShatter(this.haloCenter(1.7D), this.getYRot(), 1.7875F, 12, 6.0D, 14);
         this.nfx().pixels(chest, 40, 2.6D, 14);
         this.terminalLine(Component.literal("java.lang.NullPointerException").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}), chest.add(0.0D, 1.6D, 0.0D), 1.7F, 40);
         level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

      if (step == LegendExecution.Step.LANDED) {
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.pulse(2);
         this.nfx().ring(ground, 0.4F, 6.5F, 8, NullFx.WHITE, 0.45F);
         this.nfx().cracks(ground, 9, 2.0D, 5.5D, 34);
         this.nfx().implodePixels(ground.add(0.0D, 0.6D, 0.0D), 26, 3.0D, 10);
         level.sendParticles(ParticleTypes.SQUID_INK, ground.x, ground.y + 0.3D, ground.z, 30, 1.0D, 0.2D, 1.0D, 0.05D);
      }

      if (k == 28) {
         this.cinema(false);
      }

      if (step == LegendExecution.Step.DOWN && k % 3 == 0) {
         level.sendParticles(this.random.nextBoolean() ? BLACK : WHITE_SMALL, this.getX(), this.getY() + 0.5D, this.getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
      }

      return k >= 46;
   }

   private void deleteRandomArmor(ServerPlayer player) {
      List<EquipmentSlot> worn = new ArrayList();

      for(EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         if (!player.getItemBySlot(slot).isEmpty()) {
            worn.add(slot);
         }
      }

      if (!worn.isEmpty() && LegendRules.NULL_DELETES_ITEMS.get()) {
         NullStash.delete(player, (EquipmentSlot)worn.get(this.random.nextInt(worn.size())), 100);
      }

   }

   private boolean tickUndo(ServerLevel level, int k) {
      int rewindTick = 50;
      if (k == 0) {
         this.anim("raise");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.7F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            if (!player.isCreative() && !player.isSpectator() && player.level() == level && !(player.distanceTo(this) > 40.0F)) {
               Vec3 at = player.position();
               this.undoMarks.add(new NullEntity.UndoMark(player, at, player.getYRot(), player.getXRot()));
               this.nfx().ghost(at, rewindTick + 4);
               Vec3 ground = new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
               this.effects.add(new NullEntity.CubeDrop(ground, 2.0F, rewindTick + 9, 1.6F, true));
               player.sendSystemMessage(Component.translatable("message.legendarybosses.null.undo").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
            }
         }
      }

      if (k < rewindTick && k % 10 == 0) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 2.5F, 0.5F + (float)k / 100.0F);
      }

      if (k == rewindTick - 4) {
         this.anim("clap");
      }

      if (k == rewindTick) {
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(NullEntity.UndoMark mark : this.undoMarks) {
            ServerPlayer player = mark.player();
            if (player.isAlive() && player.level() == level && !(player.position().distanceTo(mark.pos()) > 64.0D)) {
               this.nfx().afterimage(player.position(), player.getYRot());
               player.teleportTo(level, mark.pos().x, mark.pos().y, mark.pos().z, mark.yRot(), mark.xRot());
               player.setDeltaMovement(Vec3.ZERO);
               player.hurtMarked = true;
               this.nfx().implodePixels(mark.pos().add(0.0D, 1.0D, 0.0D), 12, 2.0D, 6);
            }
         }
      }

      return k >= rewindTick + 12;
   }

   private boolean tickCopyPaste(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("point");
         this.effects.add(new NullEntity.PasteDrop(level, target.blockPosition(), 35));
         level.playSound((Player)null, target.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.8F, 1.2F);
      }

      if (k == 16 && this.getPhase() == NullEntity.Phase.ABSENT) {
         this.faceTowards(target);
         this.anim("point");
         this.effects.add(new NullEntity.PasteDrop(level, target.blockPosition(), 35));
      }

      return k >= (this.getPhase() == NullEntity.Phase.ABSENT ? 54 : 38);
   }

   private boolean tickGrasp(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("point");
         this.effects.add(new NullEntity.GraspHand(target.position().add(this.targetVelocity.scale(10.0D))));

         for(int i = 0; i < 3; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double dist = 2.5D + this.random.nextDouble() * 3.0D;
            Vec3 at = target.position().add(Math.cos(angle) * dist, 0.0D, Math.sin(angle) * dist);
            this.effects.add(new NullEntity.GraspHand(at));
         }

         level.playSound((Player)null, target.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.4F, 0.5F);
      }

      if (k == 28) {
         this.anim("clap");
      }

      return k >= 36;
   }

   private boolean tickReturnNull(ServerLevel level, int k) {
      double safeRadius = 4.5D;
      double range = 40.0D;
      if (k == 0) {
         this.moveAnchor = this.position();
         this.anim("channel");
         this.setNoGravity(true);
         this.cinema(true);
         this.nfx().staticRing(this.moveAnchor, (float)safeRadius, 72, NullFx.WHITE, 0.35F);
         this.nfx().glyph(this.moveAnchor, (float)safeRadius + 1.5F, this.getYRot(), 72);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.null.return_null").withStyle(ChatFormatting.WHITE));
            player.sendSystemMessage(Component.translatable("message.legendarybosses.null.return_null_hint").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }
      }

      Vec3 anchor = this.moveAnchor;
      double lift = k < 16 ? (double)k / 16.0D * 2.2D : (k < 76 ? 2.2D : Math.max(0.0D, 2.2D * (1.0D - (double)(k - 76) / 14.0D)));
      this.setPos(anchor.x, anchor.y + lift, anchor.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k < 70) {
         if (k % 6 == 0) {
            for(int i = 0; i < 8; ++i) {
               double angle = (double)i * Math.PI / 4.0D + (double)k * 0.05D;
               tellParticles(level, ParticleTypes.END_ROD, anchor.x + Math.cos(angle) * safeRadius, anchor.y + 0.2D, anchor.z + Math.sin(angle) * safeRadius, 1, 0.0D, 0.4D, 0.0D, 0.0D);
            }

            for(ServerPlayer player : this.getBossBarPlayers()) {
               if (horizontal(player.position().subtract(anchor)).length() > safeRadius) {
                  level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 0.2D, player.getZ(), 6, 1.2D, 0.1D, 1.2D, 0.02D);
               }
            }
         }

         if (k % 20 == 10) {
            this.nfx().implodePixels(this.position().add(0.0D, 1.2D, 0.0D), 12, 6.0D, 12);
         }

         if (k == 10 || k == 30 || k == 50) {
            int count = 3 - (k - 10) / 20;
            this.countdown(Component.literal(String.valueOf(count)).withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
            level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.HOSTILE, 3.0F, 0.5F + (float)(3 - count) * 0.1F);
         }
      }

      if (k == 66) {
         this.anim("clap");
      }

      if (k == 70) {
         this.pulse(3);
         this.countdown(Component.literal("0").withStyle(new ChatFormatting[]{ChatFormatting.BLACK, ChatFormatting.BOLD}));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
         this.nfx().ring(anchor, (float)safeRadius + 0.5F, 26.0F, 10, NullFx.BLACK, 0.8F);
         this.nfx().cracks(anchor, 16, 6.0D, 14.0D, 50);
         this.deletionWave(level, anchor, safeRadius + 1.0D, 18.0D, 140, 60);

         for(LivingEntity victim : this.victims((new AABB(anchor, anchor)).inflate(range))) {
            double dist = horizontal(victim.position().subtract(anchor)).length();
            if ((!(dist <= safeRadius) || !(Math.abs(victim.getY() - anchor.y) <= 4.0D)) && !(victim.position().distanceTo(anchor) > range)) {
               Vec3 feet = victim.position();
               float height = victim.getBbHeight();
               if (victim instanceof LegendBoss) {
                  LegendBoss legend = (LegendBoss)victim;
                  legend.withstand(this);
                  Vec3 back = horizontal(anchor.subtract(feet));
                  this.nfx().pixels(feet.add(0.0D, (double)height * 0.5D, 0.0D), 20, 2.0D, 10);
                  this.nfx().shockPanel(feet.add(0.0D, (double)height * 0.5D, 0.0D), back.lengthSqr() < 1.0E-4D ? this.forward() : back, height + 0.6F, 10);
               } else {
                  float yaw = victim.getYRot();
                  if (ForcedDeath.kill(victim, ForcedDeath.deleted(this))) {
                     this.nfx().afterimage(feet, yaw);
                     this.nfx().slit(feet, height + 0.8F, 12);
                     this.nfx().pixels(feet.add(0.0D, (double)height * 0.5D, 0.0D), 26, 2.6D, 12);
                     this.nfx().cracks(new Vec3(feet.x, this.groundY(level, feet.x, feet.z, feet.y), feet.z), 5, 1.0D, 2.5D, 30);
                     level.playSound((Player)null, victim.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 0.5F);
                     level.playSound((Player)null, victim.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 1.2F, 0.4F);
                     if (victim instanceof ServerPlayer) {
                        ServerPlayer player = (ServerPlayer)victim;
                        player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 30, 10));
                        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("return null;").withStyle(ChatFormatting.GRAY)));
                        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("NULL").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD})));
                     }
                  }
               }
            }
         }
      }

      return k >= 92;
   }

   private void countdown(Component title) {
      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 18, 4));
         player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("return null;").withStyle(ChatFormatting.GRAY)));
         player.connection.send(new ClientboundSetTitleTextPacket(title));
      }

   }

   private boolean tickVoidHalo(ServerLevel level, LivingEntity target, int k) {
      boolean twice = this.getPhase() == NullEntity.Phase.ABSENT;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("halo_cast");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      if (k < 30) {
         this.faceTowards(target);
         if (k % 3 == 0) {
            this.nfx().implodePixels(this.haloCenter(1.6D), 4, 2.5D, 6);
         }
      }

      if (k == 10) {
         this.aimHaloRays(level, target, this.getPhase() == NullEntity.Phase.BASE ? 3 : 5, 20);
      }

      if (k == 30) {
         this.fireHaloRays(level);
      }

      if (twice && k == 32) {
         this.aimHaloRays(level, target, 4, 12);
      }

      if (twice && k == 44) {
         this.fireHaloRays(level);
      }

      return k >= (twice ? 56 : 52);
   }

   private boolean tickSigkill(ServerLevel level, int k) {
      if (k == 0) {
         this.sigkillPinned.clear();
         this.sigkillNext.clear();

         for(ServerPlayer player : this.totemCarriers()) {
            this.sigkillPinned.put(player, player.position());
            this.sigkillNext.put(player, 24);
         }

         if (this.sigkillPinned.isEmpty()) {
            return true;
         }

         this.anim("point");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.5F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 2.0F, 1.4F);
         Component title = Component.translatable("message.legendarybosses.null.no_totems_title").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD});
         Component subtitle = Component.translatable("message.legendarybosses.null.no_totems_subtitle").withStyle(ChatFormatting.GRAY);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.null.no_totems").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
            if (this.sigkillPinned.containsKey(player)) {
               player.connection.send(new ClientboundSetTitlesAnimationPacket(4, 50, 10));
               player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
               player.connection.send(new ClientboundSetTitleTextPacket(title));
            }
         }
      }

      Iterator<Map.Entry<ServerPlayer, Vec3>> it = this.sigkillPinned.entrySet().iterator();

      while(it.hasNext()) {
         Map.Entry<ServerPlayer, Vec3> entry = (Map.Entry)it.next();
         ServerPlayer player = (ServerPlayer)entry.getKey();
         if (player.isAlive() && !player.isRemoved() && player.level() == level && !player.isCreative() && !player.isSpectator()) {
            Vec3 pin = (Vec3)entry.getValue();
            if (player.position().distanceToSqr(pin) > 0.01D) {
               player.connection.teleport(pin.x, pin.y, pin.z, player.getYRot(), player.getXRot());
            }

            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 10, 0, false, false, true));
         } else {
            player.removeEffect((MobEffect)LbEffects.BOUND.get());
            this.sigkillNext.remove(player);
            it.remove();
         }
      }

      if (this.sigkillPinned.isEmpty()) {
         return k >= 24;
      } else {
         ServerPlayer first = (ServerPlayer)this.sigkillPinned.keySet().iterator().next();
         this.faceTowards(first);
         Vec3 from = this.sigkillOrigin();
         if (k < 24) {
            if (k % 2 == 0) {
               this.nfx().implodePixels(from, 4, 1.6D, 5);
            }

            if (k == 4) {
               for(ServerPlayer player : this.sigkillPinned.keySet()) {
                  this.nfx().beam(from, sigkillBody(player), 20);
               }
            }

            return false;
         } else {
            if (k == 24) {
               this.pulse(2);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.5F, 0.7F);
            }

            Iterator<Map.Entry<ServerPlayer, Integer>> next = this.sigkillNext.entrySet().iterator();

            while(next.hasNext()) {
               Map.Entry<ServerPlayer, Integer> entry = (Map.Entry)next.next();
               ServerPlayer player = (ServerPlayer)entry.getKey();
               Vec3 body = sigkillBody(player);
               if (k % 4 == 0) {
                  this.nfx().streak(from, body, 5);
               }

               if (k % 2 == 0) {
                  Vec3 step = body.subtract(from).scale(0.1D);

                  for(int i = 1; i <= 10; ++i) {
                     Vec3 p = from.add(step.scale((double)i));
                     level.sendParticles(WHITE_SMALL, p.x, p.y, p.z, 1, 0.08D, 0.08D, 0.08D, 0.0D);
                  }
               }

               if (k % 10 == 0) {
                  level.playSound((Player)null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 1.5F, 1.8F);
               }

               if (k >= entry.getValue()) {
                  if (this.shatterTotem(level, player)) {
                     entry.setValue(k + (TotemCompat.countTotems(player) > 16 ? 2 : 5));
                  } else {
                     player.removeEffect((MobEffect)LbEffects.BOUND.get());
                     player.displayClientMessage(Component.translatable("message.legendarybosses.null.no_totems_done").withStyle(ChatFormatting.GRAY), true);
                     this.nfx().pixels(body, 16, 2.0D, 10);
                     this.sigkillPinned.remove(player);
                     next.remove();
                  }
               }
            }

            return this.sigkillPinned.isEmpty() || k >= 1200;
         }
      }
   }

   private List<ServerPlayer> totemCarriers() {
      List<ServerPlayer> carriers = new ArrayList();

      for(ServerPlayer player : this.getBossBarPlayers()) {
         if (!player.isCreative() && !player.isSpectator() && player.isAlive() && (double)player.distanceTo(this) < 48.0D && TotemCompat.countTotems(player) > 0) {
            carriers.add(player);
         }
      }

      return carriers;
   }

   private void releaseSigkill() {
      for(ServerPlayer player : this.sigkillPinned.keySet()) {
         player.removeEffect((MobEffect)LbEffects.BOUND.get());
      }

      this.sigkillPinned.clear();
      this.sigkillNext.clear();
   }

   private Vec3 sigkillOrigin() {
      return this.getEyePosition().add(this.forward().scale(0.8D)).add(0.0D, -0.35D, 0.0D);
   }

   private static Vec3 sigkillBody(LivingEntity victim) {
      return victim.position().add(0.0D, (double)victim.getBbHeight() * 0.55D, 0.0D);
   }

   private boolean shatterTotem(ServerLevel level, ServerPlayer player) {
      ItemStack spent = TotemCompat.consumeTotem(player);
      if (spent.isEmpty()) {
         return false;
      } else {
         player.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
         CriteriaTriggers.USED_TOTEM.trigger(player, spent);
         player.setHealth(1.0F);
         player.removeAllEffects();
         player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
         player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
         player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
         level.broadcastEntityEvent(player, (byte)35);
         Vec3 body = player.position().add(0.0D, 1.0D, 0.0D);
         level.sendParticles(ParticleTypes.SQUID_INK, body.x, body.y, body.z, 10, 0.3D, 0.5D, 0.3D, 0.05D);
         this.nfx().pixels(body, 8, 1.4D, 6);
         player.displayClientMessage(Component.translatable("message.legendarybosses.null.sigkill", new Object[]{TotemCompat.countTotems(player)}).withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), true);
         return true;
      }
   }

   private void aimHaloRays(ServerLevel level, LivingEntity target, int count, int tell) {
      this.haloRays.clear();
      Vec3 center = this.haloCenter(1.6D);
      Vec3 lead = target.position().add(this.targetVelocity.x * 12.0D, 0.0D, this.targetVelocity.z * 12.0D);
      Vec3 toTarget = horizontal(lead.subtract(this.position()));
      Vec3 dir = toTarget.lengthSqr() < 1.0E-4D ? this.forward() : toTarget.normalize();
      Vec3 across = new Vec3(-dir.z, 0.0D, dir.x);
      Vector3f side = NullFx.sideAxis(this.getYRot());
      double radius = 1.3D;

      for(int i = 0; i < count; ++i) {
         double offset = (double)i - (double)(count - 1) / 2.0D;
         double along = (this.random.nextDouble() - 0.5D) * 3.0D;
         Vec3 aim = lead.add(across.scale(offset * 2.4D)).add(dir.scale(along));
         Vec3 end = new Vec3(aim.x, this.groundY(level, aim.x, aim.z, aim.y), aim.z);
         double a = (Math.PI / 2D) + offset * 0.45D;
         Vec3 from = center.add((double)side.x() * Math.cos(a) * radius, Math.sin(a) * radius, (double)side.z() * Math.cos(a) * radius);
         this.haloRays.add(new Vec3[]{from, end});
         this.nfx().beam(from, end, tell);
         this.nfx().staticRing(end, 1.3F, tell + 2, NullFx.WHITE, 0.08F);
      }

      level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 2.0F, 0.6F);
   }

   private void fireHaloRays(ServerLevel level) {
      if (!this.haloRays.isEmpty()) {
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.0F, 1.1F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 1.4F);
         Set<Integer> hit = new HashSet();

         for(Vec3[] ray : this.haloRays) {
            Vec3 from = ray[0];
            Vec3 end = ray[1];
            this.nfx().cracks(end, 7, 1.2D, 3.0D, 36);
            this.nfx().pixels(end.add(0.0D, 0.3D, 0.0D), 10, 2.2D, 8);
            this.nfx().ring(end, 0.3F, 2.6F, 5, NullFx.WHITE, 0.2F);
            level.sendParticles(ParticleTypes.SQUID_INK, end.x, end.y + 0.2D, end.z, 14, 0.5D, 0.2D, 0.5D, 0.08D);
            BlockPos center = BlockPos.containing(end.x, end.y - 0.5D, end.z);
            this.eraseBlock(level, center.below(), 55, false);

            for(int dx = -1; dx <= 1; ++dx) {
               for(int dz = -1; dz <= 1; ++dz) {
                  this.eraseBlock(level, center.offset(dx, 0, dz), 60 + this.random.nextInt(15), true);
               }
            }

            for(LivingEntity victim : this.victims((new AABB(from, end)).inflate(2.0D))) {
               Vec3 body = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D);
               boolean onLine = distanceToSegment(body, from, end) < 0.6D + (double)victim.getBbWidth() * 0.5D;
               boolean atEnd = horizontal(victim.position().subtract(end)).length() < 1.6D && Math.abs(victim.getY() - end.y) < 2.5D;
               if ((onLine || atEnd) && hit.add(victim.getId()) && this.strike(victim, 1.3F)) {
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                  this.nfx().pixels(body, 8, 1.5D, 6);
               }
            }
         }

         this.haloRays.clear();
      }
   }

   private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double t = ab.lengthSqr() < 1.0E-6D ? 0.0D : Mth.clamp(p.subtract(a).dot(ab) / ab.lengthSqr(), 0.0D, 1.0D);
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
         this.vanished = true;
         this.setInvisible(true);
         this.cinema(true);
         this.nfx().doorway(this.position().subtract(this.forward().scale(1.4D)), this.cinemaYaw, 3.4F, 2.0F, 20, 74);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      Vec3 door = this.moveAnchor.subtract(this.forward().scale(1.4D)).add(0.0D, 1.7D, 0.0D);
      if (k < 20 && k % 3 == 0) {
         this.nfx().implodePixels(door, 3, 2.5D, 6);
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 1.0F, 0.5F + (float)k / 40.0F);
      }

      if (k == 20) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.6F, 2.0F);
         this.nfx().pixels(door, 24, 3.0D, 10);
         this.nfx().cracks(this.moveAnchor, 10, 2.0D, 5.0D, 100);
         this.pulse(1);
      }

      if (k > 20 && k < 40 && k % 2 == 0) {
         level.sendParticles(ParticleTypes.SQUID_INK, door.x, door.y, door.z, 3, 0.4D, 0.8D, 0.4D, 0.01D);
      }

      if (k == 30) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.5F);
      }

      if (k == 40) {
         this.vanished = false;
         this.setInvisible(false);
         this.anim("intro");
      }

      if (k == 45 || k == 55 || k == 65) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.STONE_STEP, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 74) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5F, 1.2F);
      }

      if (k == 75) {
         this.nfx().haloForm(this.haloCenter(1.1D), this.cinemaYaw, 0.89375F, 16, 4.0D, 9);
      }

      if (k >= 75 && k <= 87 && k % 2 == 1) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 1.6F, 0.6F + (float)(k - 75) / 15.0F);
      }

      if (k == 87) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 1.4F);
      }

      if (k == 92) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == 100) {
         this.introRelease(level);
      }

      if (k == 130) {
         this.cinema(false);
      }

      return k >= 140;
   }

   private void introRelease(ServerLevel level) {
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.4D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 100, 0.3D, 0.5D, 0.3D, 0.5D);
      this.nfx().ring(this.position(), 0.5F, 18.0F, 10, NullFx.BLACK, 0.7F);
      this.nfx().ring(this.position(), 0.5F, 13.0F, 14, NullFx.WHITE, 0.35F);
      this.nfx().cracks(this.position(), 16, 4.0D, 11.0D, 70);
      this.nfx().pixels(this.position().add(0.0D, 1.3D, 0.0D), 40, 6.0D, 14);
      this.nfx().haloShatter(this.haloCenter(1.9D), this.cinemaYaw, 1.7875F, 12, 6.0D, 10);
      this.deletionWave(level, this.position(), 2.5D, 11.0D, 70, 70);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(7.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.6D, 0.5D);
      }

      Component title = Component.literal("N U L L").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD});
      Component subtitle = Component.translatable("title.legendarybosses.null.subtitle").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC});

      for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(2, 46, 16));
         player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
         player.connection.send(new ClientboundSetTitleTextPacket(title));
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

   private Vec3 haloCenter(double scale) {
      double lift = scale >= 1.5D ? 0.37D : (scale > 1.2D ? 0.19D : 0.0D);
      return this.position().add(this.forward().scale(-0.5D)).add(0.0D, 1.8125D + lift, 0.0D);
   }

   private void checkPhaseThresholds() {
      if ((this.currentMove == null || !this.currentMove.cinematic()) && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         NullEntity.Phase phase = this.getPhase();
         if (phase == NullEntity.Phase.BASE && healthFraction <= 0.66F) {
            this.beginPhaseShift(NullEntity.Phase.VOID);
         } else if (phase == NullEntity.Phase.VOID && healthFraction <= 0.33F) {
            this.beginPhaseShift(NullEntity.Phase.ABSENT);
         }

      }
   }

   private void beginPhaseShift(NullEntity.Phase next) {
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
      this.startMove(NullEntity.Move.PHASE_SHIFT, this.getTarget());
   }

   private boolean tickPhaseShift(ServerLevel level, int k) {
      NullEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      if (k == 0) {
         this.moveAnchor = this.position();
         this.cinemaYaw = this.getYRot();
         this.anim("phase");
         this.cinema(true);
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      Vec3 anchor = this.moveAnchor;
      double lift = k < 50 ? (double)Mth.sin((float)((double)k / 50.0D * Math.PI * 0.5D)) * 1.6D : (k < 80 ? 1.6D : 1.6D * (1.0D - (double)(k - 80) / 10.0D));
      this.setPos(anchor.x, anchor.y + lift, anchor.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.lockYaw(this.cinemaYaw);
      this.fallDistance = 0.0F;
      if (k == 3) {
         this.nfx().haloShatter(this.haloCenter(1.3D), this.cinemaYaw, 1.05625F, 16, 5.0D, 18);
         this.nfx().pixels(this.haloCenter(1.0D), 20, 3.0D, 12);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.pulse(1);
      }

      if (k < 50) {
         if (k % 2 == 0) {
            this.nfx().implodePixels(this.position().add(0.0D, 1.0D, 0.0D), 4 + k / 10, 7.0D, 10);
         }

         if (k % 10 == 0) {
            this.nfx().ring(anchor, 14.0F, 0.5F, 10, NullFx.BLACK, 0.35F);
         }

         int beat = Math.max(4, 12 - k / 6);
         if (k % beat == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.5F + (float)k / 120.0F);
         }
      }

      if (k == 10 && next == NullEntity.Phase.VOID) {
         for(int i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0D + (Math.PI / 8D);
            double x = anchor.x + Math.cos(a) * 9.0D;
            double z = anchor.z + Math.sin(a) * 9.0D;
            Vec3 ground = new Vec3(x, this.groundY(level, x, z, anchor.y), z);
            this.nfx().monolith(ground, 1.6F, 5.0F + this.random.nextFloat() * 3.0F, 14 + i * 2, 56 - i * 2, 12);
            this.nfx().cracks(ground, 5, 1.0D, 2.5D, 70);
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      if (k == 10 && next == NullEntity.Phase.ABSENT) {
         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));
         }

         this.nfx().glyph(anchor, 9.0F, this.cinemaYaw, 76);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 2.0F, 0.4F);
      }

      if (k == 44) {
         this.nfx().haloForm(this.haloCenter(2.2D), this.cinemaYaw, 1.7875F, 18, 8.0D, 6);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.5F, 1.2F);
      }

      if (k == 50) {
         this.phaseBurst(level);
      }

      return k >= 90;
   }

   private void phaseBurst(ServerLevel level) {
      NullEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      this.pendingPhase = null;
      this.setPhase(next);
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.5F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.6F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
      level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 120, 0.4D, 0.6D, 0.4D, 0.5D);
      Vec3 ground = this.moveAnchor != null ? this.moveAnchor : this.position();
      this.nfx().ring(ground, 0.5F, 16.0F, 10, NullFx.BLACK, 0.7F);
      this.nfx().ring(ground, 0.5F, 12.0F, 14, NullFx.WHITE, 0.3F);
      this.nfx().ring(ground, 0.5F, 22.0F, 18, NullFx.WHITE, 0.15F);
      this.nfx().cracks(ground, 18, 4.0D, 10.0D, 60);
      this.nfx().pixels(this.position().add(0.0D, 1.2D, 0.0D), 50, 6.0D, 14);
      this.nfx().haloShatter(this.haloCenter(2.2D), this.getYRot(), 2.1125F, 12, 6.0D, 10);
      this.deletionWave(level, ground, 2.5D, 10.0D, 70, 60);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(8.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.strike(victim, 0.4F);
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.4D, 0.55D);
      }

      String messageKey = next == NullEntity.Phase.VOID ? "message.legendarybosses.null.phase_void" : "message.legendarybosses.null.phase_absent";

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable(messageKey));
         player.addEffect(new MobEffectInstance((MobEffect)LbEffects.ERASED.get(), 60, 0, false, false, true));
      }

      if (next == NullEntity.Phase.VOID) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 0, false, false));
      } else if (next == NullEntity.Phase.ABSENT) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 1, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
         this.segfaultTimer = 140;
      }

   }

   public void die(DamageSource source) {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != NullEntity.Move.DEATH) {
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

      for(NullEntity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();
      this.vfx().clear();
      this.startMove(NullEntity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.anim("death");
         this.cinema(true);
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.3F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.null.death_line").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }
      }

      Vec3 center = this.moveAnchor;
      this.setPos(center.x, center.y + Math.min(1.0D, (double)k / 60.0D) * 1.5D, center.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k % 2 == 0) {
         this.nfx().pixels(this.position().add(0.0D, 1.0D, 0.0D), 2 + k / 15, 2.5D + (double)k / 30.0D, 14);
      }

      if (k % 25 == 0) {
         this.nfx().ring(center, 0.5F, 6.0F + (float)k / 10.0F, 12, k % 50 == 0 ? NullFx.BLACK : NullFx.WHITE, 0.3F);
      }

      level.sendParticles(BLACK, this.getX(), this.getY() + 1.0D, this.getZ(), 2 + k / 15, 0.35D, 0.7D, 0.35D, 0.0D);
      this.restoreSome(level, 12);
      int beatEvery = Math.max(5, 18 - k / 8);
      if (k % beatEvery == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.5F, 0.4F + (float)k / 160.0F);
      }

      if (k == 70) {
         this.nfx().haloShatter(this.haloCenter(1.8D), this.getYRot(), 1.4625F, 18, 6.0D, 20);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         this.pulse(1);
      }

      if (k == 54) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 2.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.literal("null").withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.OBFUSCATED}));
         }
      }

      if (k == 100) {
         this.deathClimax(level, center);
      }

      return false;
   }

   private void deathClimax(ServerLevel level, Vec3 center) {
      this.pulse(3);
      this.cinema(false);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.4F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.3D, 0.3D, 0.3D, 0.0D);
      level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 200, 0.1D, 0.1D, 0.1D, 0.6D);
      this.nfx().pixels(this.position().add(0.0D, 1.0D, 0.0D), 70, 8.0D, 20);
      this.nfx().ring(center, 0.5F, 20.0F, 14, NullFx.WHITE, 0.5F);
      this.restoreSome(level, Integer.MAX_VALUE);
      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.removeEffect((MobEffect)LbEffects.ERASED.get());
         player.sendSystemMessage(Component.translatable("message.legendarybosses.null.defeated").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_null");
         }
      }

      this.setInvisible(true);
      this.setNoGravity(false);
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
      return super.isPickable() && !this.isInvisible();
   }

   private void vanish(ServerLevel level) {
      this.vanished = true;
      this.nfx().afterimage(this.position(), this.yBodyRot);
      this.nfx().pixels(this.position().add(0.0D, 1.0D, 0.0D), 10, 1.8D, 8);
      this.setInvisible(true);
      this.getNavigation().stop();
      level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 25, 0.2D, 0.8D, 0.2D, 0.03D);
   }

   private void reappear(ServerLevel level) {
      this.vanished = false;
      this.setInvisible(false);
      this.anim("appear");
      this.nfx().implodePixels(this.position().add(0.0D, 1.0D, 0.0D), 14, 2.2D, 6);
      level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 20, 0.1D, 0.8D, 0.1D, 0.05D);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.8F, 2.0F);
   }

   private void footprint(ServerLevel level, Vec3 at) {
      double y = this.groundY(level, at.x, at.z, at.y);
      tellParticles(level, ParticleTypes.SQUID_INK, at.x, y + 0.05D, at.z, 3, 0.12D, 0.0D, 0.12D, 0.0D);
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 6.28F);
      this.vfx().block(NullFx.BLACK, new Vec3(at.x, y, at.z), DisplayFx.Pose.box(new Vector3f(0.0F, 0.02F, 0.0F), rot, new Vector3f(0.3F, 0.02F, 0.45F))).key(20, DisplayFx.Pose.box(new Vector3f(0.0F, 0.02F, 0.0F), rot, new Vector3f(0.0F, 0.02F, 0.0F)), 10).life(31);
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

   private boolean eraseBlock(ServerLevel level, BlockPos pos, int ticks, boolean visible) {
      if (LegendRules.NULL_ERASES_BLOCKS.get() && this.erased.size() < 1200 && !this.erased.containsKey(pos) && level.isLoaded(pos)) {
         BlockState state = level.getBlockState(pos);
         if (!state.isAir() && !state.hasBlockEntity() && state.getFluidState().isEmpty() && !(state.getDestroySpeed(level, pos) < 0.0F)) {
            for(Direction direction : Direction.values()) {
               if (!level.getFluidState(pos.relative(direction)).isEmpty()) {
                  return false;
               }
            }

            BlockState above = level.getBlockState(pos.above());
            if (above.getBlock() instanceof FallingBlock && !this.erased.containsKey(pos.above())) {
               return false;
            } else {
               BlockPos key = pos.immutable();
               this.erased.put(key, new NullEntity.Erasure(state, this.tickCount + ticks, visible));
               level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
               if (visible && state.getRenderShape() == RenderShape.MODEL) {
                  this.nfx().deleteBlock(key, state);
               }

               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void deletionWave(ServerLevel level, Vec3 center, double minRadius, double maxRadius, int count, int ticks) {
      for(int i = 0; i < count; ++i) {
         double angle = this.random.nextDouble() * Math.PI * 2.0D;
         double dist = minRadius + this.random.nextDouble() * (maxRadius - minRadius);
         double x = center.x + Math.cos(angle) * dist;
         double z = center.z + Math.sin(angle) * dist;
         BlockPos top = BlockPos.containing(x, this.groundY(level, x, z, center.y) - 0.5D, z);
         this.eraseBlock(level, top, ticks + (int)(dist * 2.0D) + this.random.nextInt(10), true);
      }

   }

   private void tickErasures(ServerLevel level) {
      if (!this.erased.isEmpty()) {
         Iterator<Map.Entry<BlockPos, NullEntity.Erasure>> iterator = this.erased.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<BlockPos, NullEntity.Erasure> entry = (Map.Entry)iterator.next();
            if (this.tickCount >= ((NullEntity.Erasure)entry.getValue()).restoreTick()) {
               this.restoreBlock(level, (BlockPos)entry.getKey(), (NullEntity.Erasure)entry.getValue(), true);
               iterator.remove();
            }
         }

      }
   }

   private void restoreSome(ServerLevel level, int max) {
      Iterator<Map.Entry<BlockPos, NullEntity.Erasure>> iterator = this.erased.entrySet().iterator();

      for(int restored = 0; iterator.hasNext() && restored < max; ++restored) {
         Map.Entry<BlockPos, NullEntity.Erasure> entry = (Map.Entry)iterator.next();
         this.restoreBlock(level, (BlockPos)entry.getKey(), (NullEntity.Erasure)entry.getValue(), true);
         iterator.remove();
      }

   }

   private void restoreBlock(ServerLevel level, BlockPos pos, NullEntity.Erasure erasure, boolean animate) {
      if (level.isLoaded(pos) && level.getBlockState(pos).isAir()) {
         AABB cell = new AABB(pos);
         double top = (double)pos.getY() + 1.0D;

         for(LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, cell)) {
            double rise = top - entity.getY();
            if (!(rise <= 0.0D)) {
               entity.teleportTo(entity.getX(), top, entity.getZ());
               if (entity == this) {
                  this.raiseHeldAnchor(rise);
               } else if (entity instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)entity;
                  this.sigkillPinned.computeIfPresent(player, (p, pin) -> pin.y < top ? new Vec3(pin.x, top, pin.z) : pin);
               }
            }
         }

         level.setBlock(pos, erasure.state(), 18);
         if (animate && erasure.visible()) {
            this.nfx().restoreFlash(pos);
         }

      }
   }

   private void raiseHeldAnchor(double rise) {
      if (this.currentMove != null && this.moveAnchor != null && (this.currentMove.cinematic() || this.currentMove == NullEntity.Move.RETURN_NULL)) {
         this.moveAnchor = this.moveAnchor.add(0.0D, rise, 0.0D);
      }

   }

   private void unstick() {
      if (!this.vanished && !this.level().noCollision(this, this.getBoundingBox().deflate(0.1D))) {
         for(int dy = 1; dy <= 12; ++dy) {
            if (this.level().noCollision(this, this.getBoundingBox().move(0.0D, (double)dy, 0.0D).deflate(0.1D))) {
               this.setPos(this.getX(), this.getY() + (double)dy, this.getZ());
               this.raiseHeldAnchor((double)dy);
               this.fallDistance = 0.0F;
               return;
            }
         }

      }
   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         for(Map.Entry<BlockPos, NullEntity.Erasure> entry : this.erased.entrySet()) {
            this.restoreBlock(serverLevel, (BlockPos)entry.getKey(), (NullEntity.Erasure)entry.getValue(), false);
         }

         this.erased.clear();

         for(NullEntity.Effect effect : this.effects) {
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
         for(NullEntity.Effect effect : new ArrayList<NullEntity.Effect>(this.effects)) {
            boolean done = effect.tick(level);
            ++effect.age;
            if (done) {
               effect.discard();
               this.effects.remove(effect);
            }
         }

      }
   }

   private static Display.BlockDisplay spawnBlockDisplay(ServerLevel level, BlockState state, Vec3 at, float scale) {
      Display.BlockDisplay display = (Display.BlockDisplay)EntityType.BLOCK_DISPLAY.create(level);
      if (display == null) {
         return null;
      } else {
         CompoundTag tag = new CompoundTag();
         tag.put("Tags", FxCleanup.tagList());
         tag.put("block_state", NbtUtils.writeBlockState(state));
         CompoundTag transformation = new CompoundTag();
         transformation.put("translation", floatList(-scale / 2.0F, -scale / 2.0F, -scale / 2.0F));
         transformation.put("scale", floatList(scale, scale, scale));
         transformation.put("left_rotation", floatList(0.0F, 0.0F, 0.0F, 1.0F));
         transformation.put("right_rotation", floatList(0.0F, 0.0F, 0.0F, 1.0F));
         tag.put("transformation", transformation);
         CompoundTag brightness = new CompoundTag();
         brightness.putInt("block", 15);
         brightness.putInt("sky", 15);
         tag.put("brightness", brightness);
         display.load(tag);
         display.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
         level.addFreshEntity(display);
         return display;
      }
   }

   private static ListTag floatList(float... values) {
      ListTag list = new ListTag();

      for(float value : values) {
         list.add(FloatTag.valueOf(value));
      }

      return list;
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
      return this.level().getEntitiesOfClass(LivingEntity.class, area, (e) -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof NullEntity));
   }

   private boolean strike(LivingEntity victim, float multiplier) {
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplier;
      boolean hurt = victim.hurt(this.damageSources().mobAttack(this), damage);
      if (hurt) {
         this.flow.hit(victim);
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

   private void drawGroundRing(ServerLevel level, Vec3 center, double radius, ParticleOptions particle, int points) {
      for(int i = 0; i < points; ++i) {
         double angle = (double)i * Math.PI * 2.0D / (double)points;
         tellParticles(level, particle, center.x + Math.cos(angle) * radius, center.y + 0.15D, center.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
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
      if (source.getEntity() == this) {
         return false;
      } else {
         boolean bypass = isUnstoppable(source);
         if (this.currentMove != null && this.currentMove.cinematic() && !bypass) {
            return false;
         } else if (this.vanished && !bypass) {
            return false;
         } else if (this.guardBlocks(source)) {
            return false;
         } else {
            Level _pm3 = this.level();
            if (_pm3 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)_pm3;
               if (source.getDirectEntity() instanceof Projectile && !bypass && this.random.nextFloat() < 0.3F) {
                  serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.0D, this.getZ(), 10, 0.2D, 0.5D, 0.2D, 0.02D);
                  return false;
               }
            }

            Player finisher = bypass ? null : this.execution.finisher(source, this.currentMove == NullEntity.Move.BROKEN, this.moveTick);
            if (finisher != null) {
               amount = this.execution.finishingDamage(amount);
            } else if (this.currentMove == NullEntity.Move.BROKEN || this.currentMove == NullEntity.Move.EXECUTED) {
               amount *= 1.5F;
            }

            boolean hurt = super.hurt(source, amount);
            if (hurt && finisher != null && this.currentMove == NullEntity.Move.BROKEN && !this.isDeadOrDying()) {
               Level var7 = this.level();
               if (var7 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var7;
                  this.finishMove(serverLevel);
                  this.execution.begin(finisher);
                  this.startMove(NullEntity.Move.EXECUTED, this.getTarget());
               }
            }

            return hurt;
         }
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 6, 0.12D, 0.12D, 0.12D, 0.02D);
      level.sendParticles(BLACK, at.x, at.y, at.z, 4, 0.15D, 0.15D, 0.15D, 0.0D);
      if (extras) {
         level.sendParticles(WHITE_SMALL, at.x, at.y, at.z, 3, 0.2D, 0.2D, 0.2D, 0.0D);
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.6F, 1.8F + this.random.nextFloat() * 0.2F);
      }

   }

   protected boolean isDisplacingPlayers() {
      return this.currentMove == NullEntity.Move.COLLAPSE || this.currentMove == NullEntity.Move.NULL_POINTER || this.currentMove == NullEntity.Move.VOID_ORB || this.currentMove == NullEntity.Move.UNDO;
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
         this.anim("point");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 1.4F);
         this.nfx().pixels(target.position().add(0.0D, 1.0D, 0.0D), 14, 2.0D, 8);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.null.no_fly." + this.random.nextInt(3)));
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
         this.anim("point");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 0.8F, 0.7F);
         serverLevel.sendParticles(ParticleTypes.SQUID_INK, target.getX(), target.getY() + 1.0D, target.getZ(), 25, 0.4D, 0.6D, 0.4D, 0.01D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.null.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
      player.removeEffect((MobEffect)LbEffects.ERASED.get());
   }

   private final class CubeDrop extends NullEntity.Effect {
      private static final int FALL = 3;
      private final Vec3 ground;
      private final float size;
      private final int delay;
      private final float multiplier;
      private final boolean ring;

      CubeDrop(Vec3 ground, float size, int delay, float multiplier, boolean ring) {
         this.ground = ground;
         this.size = size;
         this.delay = delay;
         this.multiplier = multiplier;
         this.ring = ring;
         NullEntity.this.nfx().fallingCube(ground, size, 7.0F, delay, 3);
      }

      boolean tick(ServerLevel level) {
      double var1;   // GROID: the decompiler left out its declaration
         if (this.age < this.delay + 3) {
            if (this.ring && this.age % 3 == 0) {
               NullEntity.this.drawGroundRing(level, this.ground, (double)this.size * 0.75D, NullEntity.WHITE_SMALL, 16);
               NullEntity.tellParticles(level, ParticleTypes.SQUID_INK, this.ground.x, this.ground.y + 0.1D, this.ground.z, 2, (double)this.size * 0.3D, 0.0D, (double)this.size * 0.3D, 0.0D);
            }

            return false;
         } else {
            level.playSound((Player)null, BlockPos.containing(this.ground), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.5F);
            level.playSound((Player)null, BlockPos.containing(this.ground), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 1.3F, 0.5F);
            NullEntity.this.nfx().cracks(this.ground, 7, 1.0D, 2.8D, 34);
            NullEntity.this.nfx().pixels(this.ground.add(0.0D, 0.4D, 0.0D), 10, 2.2D, 8);
            BlockPos center = BlockPos.containing(this.ground.x, this.ground.y - 0.5D, this.ground.z);

            for(int dx = -1; dx <= 1; ++dx) {
               for(int dz = -1; dz <= 1; ++dz) {
                  NullEntity.this.eraseBlock(level, center.offset(dx, 0, dz), 45 + NullEntity.this.random.nextInt(10), true);
               }
            }

            double reach = (double)this.size * 0.5D + 0.5D;

            for(LivingEntity victim : NullEntity.this.victims(new AABB(this.ground.x - reach, this.ground.y - 1.0D, this.ground.z - reach, this.ground.x + reach, this.ground.y + 3.0D, this.ground.z + reach))) {
               if (NullEntity.this.strike(victim, this.multiplier)) {
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                  victim.setDeltaMovement(victim.getDeltaMovement().x * 0.2D, -0.5D, victim.getDeltaMovement().z * 0.2D);
                  victim.hurtMarked = true;
               }
            }

            return true;
         }
      }
   }

   private abstract static class Effect {
      int age;

      abstract boolean tick(ServerLevel var1);

      void discard() {
      }
   }

   private final class EraseLine extends NullEntity.Effect {
      private final Vec3 origin;
      private final int length;
      private final LivingEntity hunt;
      private final Set<Integer> hit = new HashSet();
      private Vec3 dir;
      private Vec3 head;
      private double refY;

      EraseLine(Vec3 origin, Vec3 dir, int length, LivingEntity hunt) {
         this.origin = origin;
         this.dir = dir.normalize();
         this.length = length;
         this.hunt = hunt;
         this.head = origin.add(this.dir.scale(1.5D));
         this.refY = origin.y;
      }

      boolean tick(ServerLevel level) {
         if (this.age >= this.length) {
            return true;
         } else {
            if (this.hunt != null && this.hunt.isAlive() && this.age > 3) {
               Vec3 want = NullEntity.horizontal(this.hunt.position().subtract(this.head));
               if (want.lengthSqr() > 1.0D) {
                  this.dir = this.dir.add(want.normalize().subtract(this.dir).scale(0.12D)).normalize();
               }
            }

            this.head = this.head.add(this.dir);
            Vec3 p = this.head;
            Vec3 side = new Vec3(-this.dir.z, 0.0D, this.dir.x);
            double gy = NullEntity.this.groundY(level, p.x, p.z, this.refY);
            if (gy - this.refY > 2.5D) {
               return true;
            } else {
               this.refY = gy;
               int restoreAt = 100 + this.age * 2;

               for(int w = -1; w <= 1; ++w) {
                  Vec3 c = p.add(side.scale((double)w));
                  BlockPos top = BlockPos.containing(c.x, gy - 0.5D, c.z);
                  NullEntity.this.eraseBlock(level, top.below(2), restoreAt - 6, false);
                  NullEntity.this.eraseBlock(level, top.below(), restoreAt - 3, false);
                  NullEntity.this.eraseBlock(level, top, restoreAt, true);
               }

               level.sendParticles(ParticleTypes.SQUID_INK, p.x, gy - 0.5D, p.z, 6, 0.8D, 0.3D, 0.8D, 0.04D);
               if (this.age % 2 == 0) {
                  NullEntity.this.nfx().pixels(new Vec3(p.x, gy, p.z), 3, 1.6D, 7);
               }

               if (this.age % 3 == 0) {
                  level.playSound((Player)null, BlockPos.containing(p), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.0F, 0.5F);
               }

               for(LivingEntity victim : NullEntity.this.victims(new AABB(p.x - 1.8D, gy - 3.5D, p.z - 1.8D, p.x + 1.8D, gy + 2.5D, p.z + 1.8D))) {
                  if (this.hit.add(victim.getId()) && NullEntity.this.strike(victim, 1.1F)) {
                     victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                     victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3D, 0.2D, victim.getDeltaMovement().z * 0.3D);
                     victim.hurtMarked = true;
                  }
               }

               return false;
            }
         }
      }
   }

   private static record Erasure(BlockState state, int restoreTick, boolean visible) {
   }

   private final class GraspHand extends NullEntity.Effect {
      private static final int WARN = 24;
      private static final int GRIP = 30;
      private static final int RELEASE = 56;
      private static final double RADIUS = 1.7D;
      private final Vec3 at;
      private final Set<Integer> held = new HashSet();

      GraspHand(Vec3 near) {
         ServerLevel level = (ServerLevel)NullEntity.this.level();
         this.at = new Vec3(near.x, NullEntity.this.groundY(level, near.x, near.z, near.y), near.z);
         NullEntity.this.nfx().staticRing(this.at, 1.7F, 26, NullFx.BLACK, 0.2F);
      }

      boolean tick(ServerLevel level) {
         if (this.age < 24) {
            if (this.age % 2 == 0) {
               NullEntity.tellParticles(level, ParticleTypes.SQUID_INK, this.at.x, this.at.y + 0.1D, this.at.z, 2, 0.6D, 0.0D, 0.6D, 0.02D);
            }

            return false;
         } else {
            if (this.age == 24) {
               level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
               level.sendParticles(ParticleTypes.SQUID_INK, this.at.x, this.at.y + 0.5D, this.at.z, 30, 0.8D, 0.4D, 0.8D, 0.08D);
               NullEntity.this.nfx().cracks(this.at, 8, 1.8D, 3.5D, 38);
               NullEntity.this.nfx().pixels(this.at.add(0.0D, 0.3D, 0.0D), 10, 2.0D, 8);
               NullEntity.this.vfx().block(NullFx.BLACK, this.at, DisplayFx.Pose.box(new Vector3f(0.0F, -0.8F, 0.0F), new Quaternionf(), new Vector3f(3.0F, 0.5F, 3.0F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.1F, 0.0F), new Quaternionf(), new Vector3f(3.0F, 0.5F, 3.0F)), 4).key(32, DisplayFx.Pose.box(new Vector3f(0.0F, -0.8F, 0.0F), new Quaternionf(), new Vector3f(3.0F, 0.5F, 3.0F)), 8).life(42);

               for(int i = 0; i < 5; ++i) {
                  double angle = (double)i * Math.PI * 2.0D / 5.0D;
                  Vector3f base = new Vector3f((float)(Math.cos(angle) * 1.7D), -0.6F, (float)(Math.sin(angle) * 1.7D));
                  Vector3f out = new Vector3f((float)Math.cos(angle), 0.0F, (float)Math.sin(angle));
                  Quaternionf open = DisplayFx.lookAlong((new Vector3f(out)).mul(0.45F).add(0.0F, 1.0F, 0.0F));
                  Quaternionf closed = DisplayFx.lookAlong((new Vector3f(out)).mul(-0.9F).add(0.0F, 1.0F, 0.0F));
                  NullEntity.this.vfx().block(NullFx.BLACK, this.at, DisplayFx.Pose.bar(base, open, 0.5F, 0.5F, 0.1F)).key(1, DisplayFx.Pose.bar(base, open, 0.5F, 0.5F, 3.6F), 4).key(6, DisplayFx.Pose.bar(base, closed, 0.55F, 0.55F, 3.0F), 3).key(32, DisplayFx.Pose.bar(base, closed, 0.55F, 0.55F, 0.0F), 8).life(42);
               }
            }

            if (this.age == 30) {
               level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 1.5F, 0.6F);

               for(LivingEntity victim : NullEntity.this.victims(new AABB(this.at.x - 1.7D, this.at.y - 1.0D, this.at.z - 1.7D, this.at.x + 1.7D, this.at.y + 3.0D, this.at.z + 1.7D))) {
                  if (NullEntity.horizontal(victim.position().subtract(this.at)).length() <= 2.0D) {
                     this.held.add(victim.getId());
                     NullEntity.this.strike(victim, 0.8F);
                     victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 26, 0, false, false, true));
                  }
               }
            }

            if (this.age > 30 && this.age < 56) {
               for(LivingEntity victim : NullEntity.this.victims((new AABB(this.at, this.at)).inflate(3.0D))) {
                  if (this.held.contains(victim.getId())) {
                     victim.teleportTo(Mth.lerp(0.4D, victim.getX(), this.at.x), victim.getY(), Mth.lerp(0.4D, victim.getZ(), this.at.z));
                     if ((this.age - 30) % 10 == 0) {
                        NullEntity.this.strike(victim, 0.5F);
                        level.sendParticles(ParticleTypes.SQUID_INK, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 6, 0.3D, 0.4D, 0.3D, 0.02D);
                     }
                  }
               }
            }

            if (this.age == 56) {
               for(LivingEntity victim : NullEntity.this.victims((new AABB(this.at, this.at)).inflate(3.0D))) {
                  if (this.held.contains(victim.getId())) {
                     victim.removeEffect((MobEffect)LbEffects.BOUND.get());
                  }
               }
            }

            return this.age >= 66;
         }
      }
   }

   private static enum Move {
      PALM_COMBO(0, 0.0D, 4.5D, 24, 10, (String)null),
      NOT_THERE(0, 10.0D, 64.0D, 50, 12, (String)null),
      NONEXISTENT(0, 3.0D, 16.0D, 200, 6, "nonexistent"),
      ERASE_LINE(0, 4.0D, 24.0D, 140, 6, "erase_line"),
      NULL_POINTER(0, 0.0D, 30.0D, 150, 6, "null_pointer"),
      VOID_ORB(0, 6.0D, 30.0D, 180, 5, "void_orb"),
      COLLAPSE(1, 0.0D, 16.0D, 220, 5, "collapse"),
      FORMAT(1, 0.0D, 24.0D, 380, 4, "format"),
      UNDO(1, 0.0D, 32.0D, 300, 4, "undo"),
      COPY_PASTE(1, 3.0D, 30.0D, 200, 5, "copy_paste"),
      GRASP(2, 0.0D, 28.0D, 200, 5, "grasp"),
      RETURN_NULL(2, 0.0D, 40.0D, 700, 3, "return_null"),
      VOID_HALO(0, 5.0D, 28.0D, 240, 6, "void_halo"),
      RM_RF(2, 0.0D, 30.0D, 760, 3, "rm_rf"),
      SIGKILL(2, 0.0D, 0.0D, 0, 0, "sigkill"),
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

      boolean targetless() {
         return this.cinematic() || this == RETURN_NULL || this == FORMAT || this == UNDO || this == RM_RF || this == BROKEN || this == EXECUTED;
      }

      boolean cinematic() {
         return this == INTRO || this == PHASE_SHIFT || this == DEATH || this == SIGKILL;
      }

      boolean ranged() {
         return this == ERASE_LINE || this == NULL_POINTER || this == VOID_ORB || this == COPY_PASTE || this == VOID_HALO;
      }

      // $FF: synthetic method
      private static NullEntity.Move[] $values() {
         return new NullEntity.Move[]{PALM_COMBO, NOT_THERE, NONEXISTENT, ERASE_LINE, NULL_POINTER, VOID_ORB, COLLAPSE, FORMAT, UNDO, COPY_PASTE, GRASP, RETURN_NULL, VOID_HALO, RM_RF, SIGKILL, INTRO, PHASE_SHIFT, DEATH, BROKEN, EXECUTED};
      }
   }

   private final class PasteDrop extends NullEntity.Effect {
      private static final int RISE = 14;
      private final BlockPos center;
      private final int impact;
      private final double topY;
      private BlockState sample = Blocks.STONE.defaultBlockState();

      PasteDrop(ServerLevel level, BlockPos near, int impact) {
         this.impact = impact;
         double gy = NullEntity.this.groundY(level, (double)near.getX() + 0.5D, (double)near.getZ() + 0.5D, (double)near.getY());
         this.center = BlockPos.containing((double)near.getX() + 0.5D, gy - 0.5D, (double)near.getZ() + 0.5D);
         this.topY = gy;
         int hang = impact - 14 - 5;

         for(int dx = -2; dx <= 2; ++dx) {
            for(int dz = -2; dz <= 2; ++dz) {
               BlockPos column = this.center.offset(dx, 0, dz);
               double cy = NullEntity.this.groundY(level, (double)column.getX() + 0.5D, (double)column.getZ() + 0.5D, this.topY);
               BlockPos block = BlockPos.containing((double)column.getX() + 0.5D, cy - 0.5D, (double)column.getZ() + 0.5D);
               BlockState state = level.getBlockState(block);
               if (!state.isAir() && !state.hasBlockEntity() && state.getRenderShape() == RenderShape.MODEL) {
                  if (dx == 0 && dz == 0) {
                     this.sample = state;
                  }
               } else {
                  state = Blocks.BLACK_CONCRETE.defaultBlockState();
               }

               NullEntity.this.nfx().pastedBlock(block, state, (float)(this.topY + 7.0D - cy), 14, hang, 5);
            }
         }

      }

      boolean tick(ServerLevel level) {
         if (this.age >= this.impact) {
            Vec3 c = new Vec3((double)this.center.getX() + 0.5D, this.topY, (double)this.center.getZ() + 0.5D);
            NullEntity.this.pulse(1);
            level.playSound((Player)null, this.center, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.4F);
            level.playSound((Player)null, this.center, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.7F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.sample), c.x, c.y + 0.5D, c.z, 80, 1.5D, 0.4D, 1.5D, 0.2D);
            NullEntity.this.nfx().cracks(c, 10, 2.0D, 4.5D, 40);

            for(LivingEntity victim : NullEntity.this.victims(new AABB(c.x - 2.7D, c.y - 1.0D, c.z - 2.7D, c.x + 2.7D, c.y + 4.0D, c.z + 2.7D))) {
               if (NullEntity.this.strike(victim, 1.8F)) {
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                  victim.setDeltaMovement(0.0D, -0.6D, 0.0D);
                  victim.hurtMarked = true;
               }
            }

            return true;
         } else {
            if (this.age % 3 == 0) {
               for(int i = -2; i <= 2; ++i) {
                  for(int[] edge : new int[][]{{i, -3}, {i, 3}, {-3, i}, {3, i}}) {
                     double x = (double)this.center.getX() + 0.5D + (double)edge[0] * 0.83D;
                     double z = (double)this.center.getZ() + 0.5D + (double)edge[1] * 0.83D;
                     NullEntity.tellParticles(level, NullEntity.WHITE_SMALL, x, this.topY + 0.1D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  }
               }

               NullEntity.tellParticles(level, ParticleTypes.SQUID_INK, (double)this.center.getX() + 0.5D, this.topY + 0.1D, (double)this.center.getZ() + 0.5D, 4, 1.2D, 0.0D, 1.2D, 0.0D);
            }

            return false;
         }
      }
   }

   public static enum Phase {
      BASE,
      VOID,
      ABSENT;

      // $FF: synthetic method
      private static NullEntity.Phase[] $values() {
         return new NullEntity.Phase[]{BASE, VOID, ABSENT};
      }
   }

   private final class StalkGoal extends Goal {
      private int twitchTimer = 80;

      StalkGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = NullEntity.this.getTarget();
         return target != null && target.isAlive() && NullEntity.this.currentMove == null && !NullEntity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void stop() {
         NullEntity.this.getNavigation().stop();
      }

      public void tick() {
         LivingEntity target = NullEntity.this.getTarget();
         if (target != null) {
            NullEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = (double)NullEntity.this.distanceTo(target);
            if (dist < 2.5D) {
               NullEntity.this.getNavigation().stop();
            } else {
               NullEntity.this.getNavigation().moveTo(target, NullEntity.this.isWatchedBy(target) ? 1.0D : 1.75D);
            }

            if (--this.twitchTimer <= 0) {
               this.twitchTimer = 60 + NullEntity.this.random.nextInt(100);
               NullEntity.this.anim("twitch");
            }

         }
      }
   }

   private static record UndoMark(ServerPlayer player, Vec3 pos, float yRot, float xRot) {
   }

   private final class VoidOrb extends NullEntity.Effect {
      private final Display.BlockDisplay display;
      private final LivingEntity target;
      private Vec3 pos;
      private Vec3 vel;
      private boolean done;

      VoidOrb(Display.BlockDisplay display, Vec3 pos, LivingEntity target) {
         this.display = display;
         this.pos = pos;
         this.target = target;
         this.vel = new Vec3(0.0D, 0.15D, 0.0D);
      }

      boolean tick(ServerLevel level) {
         if (!this.done && !this.display.isRemoved()) {
            double speed = 0.34D + 0.06D * (double)NullEntity.this.getPhase().ordinal();
            if (this.target != null && this.target.isAlive() && this.age > 6) {
               Vec3 want = this.target.position().add(0.0D, (double)this.target.getBbHeight() * 0.5D, 0.0D).subtract(this.pos).normalize().scale(speed);
               this.vel = this.vel.add(want.subtract(this.vel).scale(0.09D));
            }

            this.pos = this.pos.add(this.vel);
            this.display.moveTo(this.pos.x, this.pos.y, this.pos.z, this.display.getYRot() + 13.0F, Mth.wrapDegrees(this.display.getXRot() + 9.0F));
            level.sendParticles(ParticleTypes.SQUID_INK, this.pos.x, this.pos.y, this.pos.z, 2, 0.15D, 0.15D, 0.15D, 0.01D);
            if (this.age % 3 == 0) {
               NullEntity.this.nfx().implodePixels(this.pos, 3, 1.4D, 5);
            }

            if (this.age % 20 == 0) {
               level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
            }

            BlockPos cell = BlockPos.containing(this.pos);
            boolean blocked = !level.getBlockState(cell).getCollisionShape(level, cell).isEmpty();
            boolean touching = !NullEntity.this.victims((new AABB(this.pos, this.pos)).inflate(1.2D)).isEmpty();
            if (!blocked && !touching && this.age < 160) {
               return false;
            } else {
               this.implode(level);
               return true;
            }
         } else {
            return true;
         }
      }

      private void implode(ServerLevel level) {
         this.done = true;
         NullEntity.this.pulse(1);
         this.display.discard();
         level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.2F, 1.2F);
         level.sendParticles(ParticleTypes.SQUID_INK, this.pos.x, this.pos.y, this.pos.z, 40, 0.1D, 0.1D, 0.1D, 0.35D);
         NullEntity.this.nfx().implodePixels(this.pos, 24, 4.0D, 6);
         NullEntity.this.nfx().pixels(this.pos, 16, 3.0D, 10);
         NullEntity.this.nfx().ring(new Vec3(this.pos.x, NullEntity.this.groundY(level, this.pos.x, this.pos.z, this.pos.y), this.pos.z), 5.0F, 0.3F, 6, NullFx.BLACK, 0.4F);

         for(LivingEntity victim : NullEntity.this.victims((new AABB(this.pos, this.pos)).inflate(5.0D))) {
            Vec3 in = this.pos.subtract(victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D));
            double dist = in.length();
            if (!(dist > 5.0D)) {
               if (dist <= 3.0D) {
                  NullEntity.this.strike(victim, 1.3F);
               }

               Vec3 pull = dist < 0.1D ? Vec3.ZERO : in.normalize().scale(0.75D);
               victim.setDeltaMovement(pull.x, Math.max(0.2D, pull.y), pull.z);
               victim.hurtMarked = true;
            }
         }

         BlockPos center = BlockPos.containing(this.pos);

         for(BlockPos p : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
            if (p.distSqr(center) <= 4.5D) {
               NullEntity.this.eraseBlock(level, p, 80 + NullEntity.this.random.nextInt(20) - (p.getY() - center.getY()) * 3, true);
            }
         }

      }

      void discard() {
         this.done = true;
         this.display.discard();
      }
   }
}
