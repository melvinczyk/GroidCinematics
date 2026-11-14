package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.Entity303MinionEntity;
import com.groid.cinematics.added.legend.entity.ThrownScythe;
import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import com.groid.cinematics.added.legend.entity.fx.Entity303Fx;
import com.groid.cinematics.added.legend.event.ForcedDeath;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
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
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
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

public class Entity303Entity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(Entity303Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(Entity303Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(Entity303Entity.class, EntityDataSerializers.BOOLEAN);
   private static final ResourceLocation TEXTURE_BASE = new ResourceLocation("groidcinematics", "textures/lb/entity/entity_303.png");
   private static final ResourceLocation TEXTURE_INFERNO = new ResourceLocation("groidcinematics", "textures/lb/entity/entity_303_inferno.png");
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_entity_303_slayer");
   private static final float VIRUS_HEALTH_FRACTION = 0.66F;
   private static final float INFERNO_HEALTH_FRACTION = 0.33F;
   private static final double HOVER_HEIGHT = 1.7D;
   private static final int MAX_MINIS = 5;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GROUNDED_DURATION = Integer.MAX_VALUE;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private static final int FAKE_MESSAGE_COUNT = 4;
   private boolean playedEntrance;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private int fakeMessageTimer = 400;
   private static final float EXECUTION_DAMAGE_MULTIPLIER = 3.0F;
   private static final float EXECUTION_MAX_HEALTH_SHARE = 0.05F;
   private static final int EXECUTION_TICKS = 46;
   private static final int EXECUTION_FREEZE = 6;
   private static final int DESCENT_RISE = 18;
   private static final int DESCENT_DIVES = 4;
   private static final int DESCENT_DIVE_TICKS = 22;
   private static final int DESCENT_WARN = 14;
   private static final int DESCENT_DASH = 4;
   private static final double DESCENT_REACH = 7.0D;
   private static final int DESCENT_FOLLOW = 12;
   private static final int DESCENT_LOCK = 18;
   private static final double DESCENT_SLAM_RADIUS = 4.5D;
   private static final int DESCENT_STUCK = 70;
   private int pulseSeq;
   private String staggerAnim = "stagger";
   private boolean executedThisStagger;
   private Player executioner;
   private double descentAngle;
   private boolean descentLanded;
   private final Set<Integer> descentHits = new HashSet();
   private final EnumMap<Entity303Entity.Move, Integer> moveCooldowns = new EnumMap(Entity303Entity.Move.class);
   private Entity303Entity.Move currentMove;
   private Entity303Entity.Move lastMove;
   private final CombatFlow flow = new CombatFlow();
   private int moveTick;
   private LivingEntity moveTarget;
   private Vec3 moveAnchor;
   private int markerTick = -1;
   private final List<Vec3> movePoints = new ArrayList();
   private int recoveryTicks = 40;
   private Entity303Entity.Phase pendingPhase;
   private int staggerTicks;
   private final List<Entity303Entity.Effect> effects = new ArrayList();
   private final List<Entity303MinionEntity> minions = new ArrayList();
   private ThrownScythe thrownScythe;
   private final List<Entity303Entity.PhantomScythe> phantoms = new ArrayList();
   private DisplayFx displayFx;
   private Entity303Fx vfx;
   private Entity303Fx.Laser laser;
   private Entity303Fx.Laser beamHalo;
   private Entity303Fx.Laser beamCore;
   private Vec3 beamDir = Vec3.ZERO;
   private Vec3 beamScar;
   private final Map<Integer, Integer> beamHits = new HashMap();
   private DisplayFx.Handle deleteHologram;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private static final int DELETE_CHANNEL_TICKS = 100;
   private static final double DELETE_RANGE = 48.0D;
   private static final int DELETE_KILL_DELAY = 10;
   private final List<LivingEntity> deleteVictims = new ArrayList();
   private int interruptHits;
   private int interruptNeeded;
   private int lastInterruptTick = -1;
   private static final String[] ACTION_ANIMS = new String[]{"reap_right", "reap_overhead", "reap_hook", "spin", "cast", "channel", "conjure", "throw_left", "throw", "catch", "beam_charge", "beam_fire", "summon", "dash", "rift_slash", "call_lightning", "corrupt", "raise", "barrage", "delete_channel", "stagger", "transform", "arrive", "death", "descent_rise", "descent_dive", "descent_slam", "stuck", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"spin", "channel", "conjure", "beam_charge", "barrage", "delete_channel", "stagger", "transform", "throw_left", "descent_rise", "descent_dive", "descent_slam", "stuck", "executed"};
   private static final double DEBUG_RANGE = 48.0D;
   private static final float DEBUG_HEALTH = 20.0F;
   private static final float DEBUG_MAX_HEALTH_FRACTION = 0.5F;
   private static final float DEBUG_DRAIN_HEAL_FRACTION = 0.5F;
   private static final int DEBUG_DRAIN_TRAVEL_TICKS = 10;
   private static final double DEBUG_SCAN_SPEED = 1.2D;
   private final Map<Integer, Integer> debugFlash = new HashMap();
   private static final int DEATH_CLIMAX_TICK = 90;
   private static final String[] CRASH_LINES = new String[]{"java.lang.IllegalStateException: Entity303 is not responding", "    at net.minecraft.world.entity.Entity303.tick(Entity303.java:303)", "    at net.minecraft.server.level.ServerLevel.tickNonPassenger(ServerLevel.java:303)", "Caused by: java.lang.OutOfMemoryError: 303"};
   private boolean finishingDeath;
   private DisplayFx.Handle deathDialog;
   private DamageSource deathSource;
   private Player deathKiller;

   private static CombatFlow.Role role(Entity303Entity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case REAP_COMBO:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case GLITCH_BLINK:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case PHANTOM_SCYTHES:
            case HELLFIRE:
            case DATA_BEAM:
            case LIGHTNING_MARK:
            case CODE_RIFT:
            case CORRUPTION:
            case SCYTHE_THROW:
            case LAVA_GEYSER:
            case SKULL_BARRAGE:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case CLONE_SWARM:
            case MINI_303:
            case DELETE_WORLD:
            case REAPER_DESCENT:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   public Entity303Entity(EntityType<? extends Entity303Entity> type, Level level) {
      super(type, level);
      this.applyPhaseLook(Entity303Entity.Phase.BASE);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 2800.0D).add(Attributes.ATTACK_DAMAGE, 18.0D).add(Attributes.MOVEMENT_SPEED, 0.36D).add(Attributes.ARMOR, 60.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, Entity303Entity.Phase.BASE.ordinal());
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
   }

   public int flashColor() {
      int var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 16719920;
            break;
         case VIRUS:
            var10000 = 16724974;
            break;
         case INFERNO:
            var10000 = 16747034;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private void pulse(int kind) {
      ++this.pulseSeq;
      this.entityData.set(DATA_PULSE, this.pulseSeq * 4 + kind);
   }

   private void cinema(boolean on) {
      if (this.isCinematic() != on) {
         this.entityData.set(DATA_CINEMA, on);
      }

   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new Entity303Entity.HoverGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
         public boolean canUse() {
            return Entity303Entity.this.getTarget() == null && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public Entity303Entity.Phase getPhase() {
      return Entity303Entity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, Entity303Entity.Phase.values().length - 1)];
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

      this.startMove(Entity303Entity.Move.valueOf(name), this.getTarget());
   }

   public void directorPhase(Entity303Entity.Phase phase) {
      this.setPhase(phase);
   }

   public boolean directorBusy() {
      return this.currentMove != null;
   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return Entity303Entity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 0.66F;
            break;
         case VIRUS:
            var10000 = 0.33F;
            break;
         case INFERNO:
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
      return this.currentMove == Entity303Entity.Move.PHASE_SHIFT || this.currentMove == Entity303Entity.Move.DEATH || this.pendingPhase != null;
   }

   protected boolean inDeathCinematic() {
      return this.currentMove == Entity303Entity.Move.DEATH;
   }

   protected ParticleOptions departureParticle() {
      return ParticleTypes.FLAME;
   }

   protected LegendBoss.Departure departureStyle() {
      return LegendBoss.Departure.BLINK;
   }

   protected String departureAnim() {
      return "cast";
   }

   private void setPhase(Entity303Entity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
      this.applyPhaseLook(phase);
   }

   private void applyPhaseLook(Entity303Entity.Phase phase) {
      this.setItemSlot(EquipmentSlot.MAINHAND, this.thrownScythe != null ? ItemStack.EMPTY : heldScythe(phase == Entity303Entity.Phase.INFERNO));

      for(EquipmentSlot slot : EquipmentSlot.values()) {
         this.setDropChance(slot, 0.0F);
      }

      BossEvent.BossBarColor var10001;
      switch (phase) {
         case BASE:
            var10001 = BossBarColor.WHITE;
            break;
         case VIRUS:
            var10001 = BossBarColor.PURPLE;
            break;
         case INFERNO:
            var10001 = BossBarColor.YELLOW;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.setBossBarColor(var10001);
   }

   public static ItemStack heldScythe(boolean inferno) {
      Item item = inferno ? (Item)LbItems.ENTITY_303_INFERNO_SCYTHE.get() : (Item)LbItems.ENTITY_303_SCYTHE.get();
      ItemStack stack = new ItemStack(item);
      stack.getOrCreateTag().put("AttributeModifiers", new ListTag());
      return stack;
   }

   public ResourceLocation getPhaseTexture() {
      return this.getPhase() == Entity303Entity.Phase.INFERNO ? TEXTURE_INFERNO : TEXTURE_BASE;
   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.ENTITY_303;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Entity303Phase", this.getPhase().ordinal());
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Entity303Phase")) {
         this.setPhase(Entity303Entity.Phase.values()[Mth.clamp(tag.getInt("Entity303Phase"), 0, Entity303Entity.Phase.values().length - 1)]);
      }

      this.playedEntrance = tag.getBoolean("PlayedEntrance");
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean isAlliedTo(Entity other) {
      return other instanceof Entity303MinionEntity || super.isAlliedTo(other);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public double getTick(Object animatable) {
      return (double)this.tickCount;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "movement", 5, this::movementPredicate)});
      ActionController<Entity303Entity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.entity_303." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", RawAnimation.begin().thenLoop("animation.entity_303.guard"), this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<Entity303Entity> state) {
      boolean hovering = this.isNoGravity() && !this.onGround();
      return hovering ? state.setAndContinue(RawAnimation.begin().thenLoop(state.isMoving() ? "animation.entity_303.fly" : "animation.entity_303.hover")) : state.setAndContinue(RawAnimation.begin().thenLoop(state.isMoving() ? "animation.entity_303.walk" : "animation.entity_303.idle"));
   }

   private void anim(String name) {
      this.triggerAnim("action", name);
   }

   protected int getAbilityInterval() {
      return 100;
   }

   protected void performSpecialAbility() {
   }

   public void aiStep() {
      super.aiStep();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         this.vfx();
         this.displayFx.tick();
         if (!this.isDeadOrDying()) {
            if (!this.playedEntrance) {
               this.playedEntrance = true;
               this.playEntrance(serverLevel);
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            if (this.currentMove == null) {
               this.setNoGravity(this.shouldHover());
            }

            this.tickEffects(serverLevel);
            this.tickThrownScythe(serverLevel);
            this.minions.removeIf((minion) -> !minion.isAlive() || minion.isRemoved());
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
            if (this.flightAbilityCooldown > 0) {
               --this.flightAbilityCooldown;
            }

            if (this.gearAbilityCooldown > 0) {
               --this.gearAbilityCooldown;
            }

            this.tickAura(serverLevel);
            if (this.getPhase() == Entity303Entity.Phase.INFERNO && this.effects.stream().noneMatch(Entity303Entity.DebugScan.class::isInstance)) {
               this.tickDebug(serverLevel);
            }

            this.checkPhaseThresholds();
            if (this.currentMove != null) {
               this.tickCurrentMove(serverLevel);
            } else if (!this.directorHold && target != null && target.isAlive() && --this.recoveryTicks <= 0) {
               this.chooseMove(target);
            }

            if (target != null && this.getPhase() != Entity303Entity.Phase.BASE && this.currentMove != Entity303Entity.Move.DEATH && --this.fakeMessageTimer <= 0) {
               this.fakeMessageTimer = 500 + this.random.nextInt(300);
               this.sendFakeMessage(target);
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
         }
      }
   }

   private boolean shouldHover() {
      LivingEntity target = this.getTarget();
      return target != null && target.isAlive();
   }

   private void tickAura(ServerLevel level) {
      switch (this.getPhase()) {
         case VIRUS:
            if (this.tickCount % 3 == 0) {
               level.sendParticles(this.random.nextBoolean() ? glitchMagenta(1.0F) : glitchBlack(1.0F), this.getX(), this.getY() + 1.0D, this.getZ(), 1, 0.35D, 0.7D, 0.35D, 0.0D);
            }
            break;
         case INFERNO:
            if (this.tickCount % 2 == 0) {
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.9D, this.getZ(), 2, 0.3D, 0.7D, 0.3D, 0.01D);
            }

            if (this.tickCount % 5 == 0) {
               level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.8D, this.getZ(), 1, 0.2D, 0.2D, 0.2D, 0.01D);
            }

            if (this.tickCount % 13 == 0) {
               level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }
      }

   }

   private void steerTowards(Vec3 dest, double maxSpeed, double responsiveness) {
      Vec3 want = dest.subtract(this.position()).scale(0.18D);
      if (want.length() > maxSpeed) {
         want = want.normalize().scale(maxSpeed);
      }

      Vec3 v = this.getDeltaMovement();
      this.setDeltaMovement(v.add(want.subtract(v).scale(responsiveness)));
   }

   private void chooseMove(LivingEntity target) {
      double dist = (double)this.distanceTo(target);
      Entity303Entity.Phase phase = this.getPhase();
      List<Entity303Entity.Move> candidates = new ArrayList();
      int totalWeight = 0;

      for(Entity303Entity.Move move : Entity303Entity.Move.values()) {
         if (move.weight > 0 && phase.ordinal() >= move.minPhase && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange)) {
            boolean needsSight = move == Entity303Entity.Move.HELLFIRE || move == Entity303Entity.Move.DATA_BEAM || move == Entity303Entity.Move.SCYTHE_THROW || move == Entity303Entity.Move.SKULL_BARRAGE || move == Entity303Entity.Move.PHANTOM_SCYTHES;
            if ((!needsSight || this.hasLineOfSight(target)) && (move != Entity303Entity.Move.SCYTHE_THROW || this.thrownScythe == null) && (move != Entity303Entity.Move.CLONE_SWARM || !this.minions.stream().anyMatch(Entity303MinionEntity::isClone)) && (move != Entity303Entity.Move.MINI_303 || this.minions.stream().filter((m) -> !m.isClone()).count() < 4L)) {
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
            Entity303Entity.Move move = (Entity303Entity.Move)candidates.get(i);
            weights[i] = this.flow.weigh(move.weight, role(move), dist, Entity303Entity.Move.REAP_COMBO.maxRange);
            sum += weights[i];
         }

         int roll = this.random.nextInt(sum);

         for(int i = 0; i < weights.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               this.startMove((Entity303Entity.Move)candidates.get(i), target);
               return;
            }
         }

      }
   }

   private int cooldown(Entity303Entity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(Entity303Entity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.moveAnchor = null;
      this.markerTick = -1;
      this.movePoints.clear();
      this.moveCooldowns.put(move, com.groid.cinematics.memory.Ascend.gap(this, move.cooldown));
      this.flow.start(target);
      this.getNavigation().stop();
      if (move.nameKey != null && LegendRules.SHOW_MOVE_NAMES.get()) {
         this.announce(move.nameKey);
      }

   }

   private void announce(String nameKey) {
      ChatFormatting var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = ChatFormatting.RED;
            break;
         case VIRUS:
            var10000 = ChatFormatting.LIGHT_PURPLE;
            break;
         case INFERNO:
            var10000 = ChatFormatting.GOLD;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      ChatFormatting color = var10000;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.entity_303." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove.targetless() || target != null && target.isAlive() && !target.isRemoved()) {
         if (this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
         }

         Entity303Entity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case REAP_COMBO:
               var10000 = this.tickReapCombo(level, target, k);
               break;
            case GLITCH_BLINK:
               var10000 = this.tickGlitchBlink(level, target, k);
               break;
            case PHANTOM_SCYTHES:
               var10000 = this.tickPhantomScythes(level, target, k);
               break;
            case HELLFIRE:
               var10000 = this.tickHellfire(level, target, k);
               break;
            case DATA_BEAM:
               var10000 = this.tickDataBeam(level, target, k);
               break;
            case LIGHTNING_MARK:
               var10000 = this.tickLightningMark(level, target, k);
               break;
            case CODE_RIFT:
               var10000 = this.tickCodeRift(level, target, k);
               break;
            case CORRUPTION:
               var10000 = this.tickCorruption(level, target, k);
               break;
            case SCYTHE_THROW:
               var10000 = this.tickScytheThrow(level, target, k);
               break;
            case LAVA_GEYSER:
               var10000 = this.tickLavaGeyser(level, target, k);
               break;
            case SKULL_BARRAGE:
               var10000 = this.tickSkullBarrage(level, target, k);
               break;
            case CLONE_SWARM:
               var10000 = this.tickCloneSwarm(level, target, k);
               break;
            case MINI_303:
               var10000 = this.tickMini303(level, target, k);
               break;
            case DELETE_WORLD:
               var10000 = this.tickDeleteWorld(level, k);
               break;
            case REAPER_DESCENT:
               var10000 = this.tickReaperDescent(level, target, k);
               break;
            case STAGGER:
               var10000 = this.tickStagger(level, k);
               break;
            case EXECUTION:
               var10000 = this.tickExecution(level, k);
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
      Entity303Entity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      this.setInvisible(false);
      this.noPhysics = false;
      this.cinema(false);
      if (finished == Entity303Entity.Move.STAGGER || finished == Entity303Entity.Move.EXECUTION) {
         this.staggerAnim = "stagger";
         this.executioner = null;
      }

      this.setNoGravity(this.shouldHover());
      this.fallDistance = 0.0F;
      if (this.laser != null) {
         this.laser.remove();
         this.laser = null;
      }

      if (this.beamHalo != null) {
         this.beamHalo.remove();
         this.beamHalo = null;
      }

      if (this.beamCore != null) {
         this.beamCore.remove();
         this.beamCore = null;
      }

      for(Entity303Entity.PhantomScythe phantom : this.phantoms) {
         if (phantom.orbiting()) {
            if (this.moveTarget != null && this.moveTarget.isAlive()) {
               phantom.launch(this.moveTarget);
            } else {
               phantom.dissolve();
            }
         }
      }

      this.phantoms.clear();
      LivingEntity foe = this.getTarget();
      CombatFlow var10001 = this.flow;
      CombatFlow.Role var10002 = role(finished);
      byte var10003;
      switch (this.getPhase()) {
         case BASE:
            var10003 = 24;
            break;
         case VIRUS:
            var10003 = 18;
            break;
         case INFERNO:
            var10003 = 12;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001.finish(var10002, var10003, foe != null ? (double)this.distanceTo(foe) : Double.MAX_VALUE, Entity303Entity.Move.REAP_COMBO.maxRange);
      if (finished == Entity303Entity.Move.PHASE_SHIFT && this.getTarget() != null) {
         if (this.getPhase() == Entity303Entity.Phase.VIRUS) {
            this.startMove(Entity303Entity.Move.CLONE_SWARM, this.getTarget());
         } else if (this.getPhase() == Entity303Entity.Phase.INFERNO) {
            this.startMove(Entity303Entity.Move.LAVA_GEYSER, this.getTarget());
         }
      }

      if (finished == Entity303Entity.Move.REAPER_DESCENT && this.descentLanded) {
         this.descentLanded = false;
         this.staggerAnim = "stuck";
         this.startStagger(70);
      }

   }

   private boolean tickReapCombo(ServerLevel level, LivingEntity target, int k) {
      int gap = this.getPhase() == Entity303Entity.Phase.INFERNO ? 12 : 15;
      int step = k / gap;
      int local = k % gap;
      if (step >= 3) {
         return k >= 3 * gap + 4;
      } else {
         if (local == 0) {
            this.turnToward(target, 45.0F);
            String var10001;
            switch (step) {
               case 0:
                  var10001 = "reap_right";
                  break;
               case 1:
                  var10001 = "reap_overhead";
                  break;
               default:
                  var10001 = "reap_hook";
            }

            this.anim(var10001);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.0F, 0.6F + (float)step * 0.15F);
         }

         int hit = 6 + step;
         if (local > 0 && local < hit) {
            this.turnToward(target, 20.0F);
         }

         if (local == hit - 2) {
            this.lungeAt(target, 0.9D);
         }

         if (local == hit) {
            Vec3 chest = this.position().add(0.0D, 1.1D, 0.0D);
            switch (step) {
               case 0:
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.6F);
                  this.vfx().slash(this.palette(), chest, this.forward(), 3.0D, 95.0D, -95.0D, 12.0D, 0.9F, 3);
                  this.coneStrike(4.8D, 75.0D, 0.8F, 0.5D, 0.2D);
                  break;
               case 1:
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.4F, 0.5F);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 0.6F);
                  this.vfx().slash(this.palette(), chest.add(0.0D, 0.4D, 0.0D), this.forward(), 3.2D, -80.0D, 80.0D, 90.0D, 1.0F, 3);
                  Vec3 impact = this.position().add(this.forward().scale(2.8D));
                  Vec3 ground = new Vec3(impact.x, this.groundY(level, impact.x, impact.z, this.getY()), impact.z);
                  this.vfx().shockRing(this.palette(), ground, 0.4F, 3.5F, 7);
                  level.sendParticles(ParticleTypes.EXPLOSION, ground.x, ground.y + 0.3D, ground.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  this.pulse(1);
                  this.coneStrike(5.0D, 45.0D, 1.0F, 0.2D, -0.3D);
                  break;
               default:
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 0.45F);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.3F, 0.6F);
                  this.vfx().slash(this.palette(), chest, this.forward(), 3.6D, -100.0D, 100.0D, -18.0D, 1.1F, 4);
                  this.hookStrike(level, 5.2D, 85.0D, 1.1F);
            }
         }

         return false;
      }
   }

   private boolean tickGlitchBlink(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("dash");

         for(int attempt = 0; attempt < 8; ++attempt) {
            double yaw = this.random.nextDouble() * Math.PI * 2.0D;
            Vec3 dest = target.position().add(Math.cos(yaw) * 4.5D, 2.2D, Math.sin(yaw) * 4.5D);
            if (this.glitchTo(level, dest)) {
               break;
            }
         }

         this.faceTowards(target);
      }

      return k >= 8;
   }

   private boolean tickPhantomScythes(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 3;
            break;
         case VIRUS:
            var10000 = 4;
            break;
         case INFERNO:
            var10000 = 5;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int first = 22;
      int gap = 7;
      int total = first + count * gap + 6;
      if (k == 0) {
         this.anim("conjure");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.2F, 0.7F);
         Vec3 back = this.position().add(this.forward().scale(-1.3D)).add(0.0D, 2.1D, 0.0D);
         this.vfx().sigil(this.palette(), back, this.forward(), 2.0F, total);
      }

      if (k == 4) {
         this.phantoms.clear();

         for(int i = 0; i < count; ++i) {
            Entity303Entity.PhantomScythe phantom = new Entity303Entity.PhantomScythe(this.position(), (double)i * Math.PI * 2.0D / (double)count);
            this.phantoms.add(phantom);
            this.effects.add(phantom);
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, SoundSource.HOSTILE, 1.3F, 0.8F);
      }

      this.faceTowards(target);

      for(int i = 0; i < this.phantoms.size(); ++i) {
         int at = first + i * gap;
         if (k == at - 3) {
            this.anim("throw_left");
         }

         if (k == at) {
            ((Entity303Entity.PhantomScythe)this.phantoms.get(i)).launch(target);
         }
      }

      if (k == total - 1) {
         this.stopTriggeredAnimation("action", "conjure");
      }

      return k >= total;
   }

   private boolean tickHellfire(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 3;
            break;
         case VIRUS:
            var10000 = 4;
            break;
         case INFERNO:
            var10000 = 5;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int first = 16;
      int gap = 10;
      int total = first + count * gap + 6;
      if (k == 0) {
         this.anim("conjure");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 1.4F, 0.8F);
         Vec3 back = this.position().add(this.forward().scale(-1.4D)).add(0.0D, 2.0D, 0.0D);
         this.vfx().sigil(Entity303Fx.Palette.ORANGE, back, this.forward(), 1.9F, total);
      }

      if (k < 10) {
         this.setDeltaMovement(this.getDeltaMovement().x, 0.14D, this.getDeltaMovement().z);
      }

      this.faceTowards(target);
      Vec3 hand = this.position().add(this.forward().scale(0.5D)).add(this.right().scale(-0.6D)).add(0.0D, 2.9D, 0.0D);

      for(int i = 0; i < count; ++i) {
         int at = first + i * gap;
         if (k == at - 8) {
            this.vfx().orb(Entity303Fx.Palette.ORANGE, hand, 0.8F, 7, 8);
         }

         if (k == at - 3) {
            this.anim("throw_left");
         }

         if (k == at) {
            Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
            double flight = aim.distanceTo(hand) / 1.3D;
            aim = aim.add(this.targetVelocity.x * flight, 0.0D, this.targetVelocity.z * flight);
            Entity303Entity.Entity303Fireball fireball = new Entity303Entity.Entity303Fireball(this, level);
            fireball.launch(hand, aim.subtract(hand).normalize());
            level.addFreshEntity(fireball);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.2F, 0.8F);
            level.sendParticles(ParticleTypes.FLAME, hand.x, hand.y, hand.z, 12, 0.2D, 0.2D, 0.2D, 0.08D);
         }
      }

      if (k == total - 1) {
         this.stopTriggeredAnimation("action", "conjure");
      }

      return k >= total;
   }

   private boolean tickDataBeam(ServerLevel level, LivingEntity target, int k) {
      int charge = this.getPhase() == Entity303Entity.Phase.INFERNO ? 16 : 20;
      byte var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 30;
            break;
         case VIRUS:
            var10000 = 36;
            break;
         case INFERNO:
            var10000 = 44;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int fire = var10000;
      double var19;
      switch (this.getPhase()) {
         case BASE:
            var19 = 2.2D;
            break;
         case VIRUS:
            var19 = 2.8D;
            break;
         case INFERNO:
            var19 = 3.5D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double maxTurn = Math.toRadians(var19);
      Vec3 eyes = this.getEyePosition().add(this.forward().scale(0.6D));
      Vec3 chest = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
      if (k == 0) {
         this.anim("beam_charge");
         this.eyeFlash(level);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.4F, 1.6F);
         this.vfx().sigil(this.palette(), eyes, chest.subtract(eyes), 1.1F, charge + fire + 4);
         this.vfx().orb(this.palette(), eyes, 0.55F, charge, charge + fire);
         if (this.laser != null) {
            this.laser.remove();
         }

         this.laser = this.vfx().laser(this.palette().halo(), eyes, chest);
         this.beamDir = chest.subtract(eyes).normalize();
         this.beamHits.clear();
         this.beamScar = null;
      }

      if (k < charge) {
         this.beamDir = chest.add(this.targetVelocity.scale(3.0D)).subtract(eyes).normalize();
         this.facePoint(eyes.add(this.beamDir));
         if (this.laser != null && k % 2 == 0) {
            this.laser.aim(eyes, this.beamEnd(level, eyes), k > charge - 6 ? 0.1F : 0.04F, 2);
         }

         return false;
      } else {
         if (k == charge) {
            if (this.laser != null) {
               this.laser.remove();
               this.laser = null;
            }

            this.anim("beam_fire");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.0F, 1.4F);
            this.beamHalo = this.vfx().laser(this.palette().halo(), eyes, this.beamEnd(level, eyes));
            this.beamCore = this.vfx().laser(this.palette().core(), eyes, this.beamEnd(level, eyes));
         }

         if (k == charge + 8) {
            this.anim("beam_charge");
         }

         if (k < charge + fire) {
            Vec3 desired = chest.subtract(eyes).normalize();
            double angle = Math.acos(Mth.clamp(this.beamDir.dot(desired), -1.0D, 1.0D));
            if (angle <= maxTurn) {
               this.beamDir = desired;
            } else {
               this.beamDir = this.beamDir.scale(Math.sin(angle - maxTurn)).add(desired.scale(Math.sin(maxTurn))).normalize();
            }

            Vec3 end = this.beamEnd(level, eyes);
            this.facePoint(eyes.add(this.beamDir));
            float pulse = (float)Math.sin((double)k * 0.9D) * 0.03F;
            if (this.beamHalo != null) {
               this.beamHalo.aim(eyes, end, 0.42F + pulse * 2.0F, 1);
            }

            if (this.beamCore != null) {
               this.beamCore.aim(eyes, end, 0.16F + pulse, 1);
            }

            if (k % 3 == 0) {
               this.vfx().dataPulse(this.palette(), eyes, end);
            }

            if (k % 10 == 0) {
               level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 2.0F, 1.8F);
            }

            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 3, 0.2D, 0.2D, 0.2D, 0.15D);
            level.sendParticles(this.phaseDust(1.4F), end.x, end.y, end.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
            double floor = this.groundY(level, end.x, end.z, end.y);
            Vec3 scarPoint = end.y - floor < 1.2D ? new Vec3(end.x, floor, end.z) : null;
            if (scarPoint != null && k % 3 == 0) {
               if (this.beamScar != null && this.beamScar.distanceTo(scarPoint) > 0.4D && this.beamScar.distanceTo(scarPoint) < 4.0D) {
                  this.vfx().crack(this.palette(), List.of(this.beamScar, scarPoint), 1, 24);
               }

               this.beamScar = scarPoint;
            } else if (scarPoint == null) {
               this.beamScar = null;
            }

            this.burnAlongBeam(eyes, end);
            return false;
         } else {
            if (k == charge + fire) {
               if (this.beamHalo != null) {
                  this.beamHalo.remove();
                  this.beamHalo = null;
               }

               if (this.beamCore != null) {
                  this.beamCore.remove();
                  this.beamCore = null;
               }

               this.stopTriggeredAnimation("action", "beam_charge");
               Vec3 end = this.beamEnd(level, eyes);
               this.vfx().sigil(this.palette(), end.subtract(this.beamDir.scale(0.3D)), this.beamDir.scale(-1.0D), 1.3F, 10);
               this.vfx().pixels(end.subtract(0.0D, 1.0D, 0.0D), 16, 2.5F, this.palette());
               level.playSound((Player)null, BlockPos.containing(end), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.6F);
            }

            return k >= charge + fire + 6;
         }
      }
   }

   private Vec3 beamEnd(ServerLevel level, Vec3 eyes) {
      Vec3 end = eyes.add(this.beamDir.scale(36.0D));
      HitResult wall = level.clip(new ClipContext(eyes, end, Block.COLLIDER, Fluid.NONE, this));
      return wall.getType() != Type.MISS ? wall.getLocation() : end;
   }

   private void burnAlongBeam(Vec3 from, Vec3 end) {
      Vec3 seg = end.subtract(from);
      double len = seg.length();
      if (!(len < 0.001D)) {
         for(LivingEntity victim : this.victims((new AABB(from, end)).inflate(1.0D))) {
            Vec3 center = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D);
            double t = Mth.clamp(center.subtract(from).dot(seg) / (len * len), 0.0D, 1.0D);
            if (!(center.distanceTo(from.add(seg.scale(t))) > 0.7D + (double)victim.getBbWidth() * 0.5D)) {
               int last = this.beamHits.getOrDefault(victim.getId(), -100);
               if (this.tickCount - last >= 10) {
                  this.beamHits.put(victim.getId(), this.tickCount);
                  if (this.strike(victim, 1.0F)) {
                     this.knock(victim, this.beamDir, 0.35D, 0.1D);
                     victim.setSecondsOnFire(this.getPhase() == Entity303Entity.Phase.INFERNO ? 3 : 0);
                  }
               }
            }
         }

      }
   }

   private boolean tickLightningMark(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 3;
            break;
         case VIRUS:
            var10000 = 5;
            break;
         case INFERNO:
            var10000 = 7;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int delay = this.getPhase() == Entity303Entity.Phase.INFERNO ? 26 : 32;
      if (k == 0) {
         this.anim("call_lightning");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.2F, 0.7F);

         for(int i = 0; i < count; ++i) {
            Vec3 p;
            if (i == 0) {
               p = target.position().add(this.targetVelocity.x * (double)delay * 0.6D, 0.0D, this.targetVelocity.z * (double)delay * 0.6D);
            } else {
               double angle = this.random.nextDouble() * Math.PI * 2.0D;
               double radius = 2.0D + this.random.nextDouble() * 4.5D;
               p = target.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
            }

            Vec3 ground = new Vec3(p.x, this.groundY(level, p.x, p.z, target.getY()) + 0.02D, p.z);
            this.movePoints.add(ground);
            this.vfx().sigil(this.palette(), ground, new Vec3(0.0D, 1.0D, 0.0D), 1.8F, delay);
         }

         Vec3 tip = this.position().add(0.0D, 4.0D, 0.0D);
         this.vfx().orb(this.palette(), tip, 0.7F, 8, delay);
      }

      this.faceTowards(target);
      if (k < delay && k % 4 == 0) {
         for(Vec3 p : this.movePoints) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.2D, p.z, 3, 0.6D, 0.1D, 0.6D, 0.05D);
         }
      }

      if (k == delay) {
         for(Vec3 p : this.movePoints) {
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
               bolt.moveTo(p.x, p.y, p.z);
               bolt.setVisualOnly(true);
               level.addFreshEntity(bolt);
            }

            this.vfx().starburst(this.palette(), p, 6, 1.4D, 2.8D, 18, (x, z) -> this.groundY(level, x, z, p.y));
            this.vfx().shockRing(this.palette(), p, 0.3F, 2.6F, 6);
            this.vfx().pixels(p, 8, 2.0F, this.palette());

            for(LivingEntity victim : this.victims(AABB.ofSize(p, 4.0D, 6.0D, 4.0D))) {
               if (Math.hypot(victim.getX() - p.x, victim.getZ() - p.z) <= 1.9D && this.strike(victim, 0.95F)) {
                  victim.setSecondsOnFire(this.getPhase() == Entity303Entity.Phase.INFERNO ? 5 : 2);
               }
            }
         }

         level.playSound((Player)null, BlockPos.containing((Position)this.movePoints.get(0)), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.0F, 1.2F);
      }

      return k >= delay + 8;
   }

   private boolean tickCloneSwarm(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("summon");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.HOSTILE, 1.5F, 0.8F);
         this.vfx().errorStorm(this.position(), 8, 2.5D, this.palette());
         this.vfx().pixels(this.position(), 24, 3.0F, this.palette());
      }

      if (k == 12) {
         this.popClones(level);
         int count = this.getPhase() == Entity303Entity.Phase.INFERNO ? 4 : 3;
         int slots = count + 1;
         int mine = this.random.nextInt(slots);
         double offset = this.random.nextDouble() * Math.PI * 2.0D;

         for(int i = 0; i < slots; ++i) {
            double angle = offset + (double)i * Math.PI * 2.0D / (double)slots;
            Vec3 slot = target.position().add(Math.cos(angle) * 5.0D, 1.7D, Math.sin(angle) * 5.0D);
            this.vfx().scanline(this.palette(), slot, 1.4F, 2.2F);
            if (i == mine) {
               this.glitchTo(level, slot);
            } else {
               Entity303MinionEntity clone = Entity303MinionEntity.summon((EntityType)LbEntities.ENTITY_303_CLONE.get(), this, level, slot, this.getPhase() == Entity303Entity.Phase.INFERNO);
               if (clone != null) {
                  this.minions.add(clone);
                  this.vfx().pixels(slot, 10, 1.5F, this.palette());
               }
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.5F, 0.7F);
         this.faceTowards(target);
      }

      return k >= 22;
   }

   private boolean tickMini303(ServerLevel level, LivingEntity target, int k) {
      Vec3 gate = this.position().add(0.0D, 3.6D, 0.0D);
      if (k == 0) {
         this.anim("summon");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.3F, 1.2F);
         this.vfx().sigil(this.palette(), gate, new Vec3(0.0D, -1.0D, 0.0D), 1.8F, 26);
      }

      this.faceTowards(target);
      if (k == 14) {
         long alive = this.minions.stream().filter((m) -> !m.isClone()).count();
         int count = (int)Math.min(this.getPhase() == Entity303Entity.Phase.INFERNO ? 3L : 2L, 5L - alive);

         for(int i = 0; i < count; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            Vec3 at = gate.add(Math.cos(angle) * 1.0D, -0.8D, Math.sin(angle) * 1.0D);
            Entity303MinionEntity mini = Entity303MinionEntity.summon((EntityType)LbEntities.ENTITY_303_MINI.get(), this, level, at, this.getPhase() == Entity303Entity.Phase.INFERNO);
            if (mini != null) {
               this.minions.add(mini);
               this.vfx().pixels(at, 8, 1.2F, this.palette());
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 1.3F, 0.6F);
      }

      return k >= 22;
   }

   private boolean tickCodeRift(ServerLevel level, LivingEntity target, int k) {
      int impact = 8;
      if (k == 0) {
         this.anim("rift_slash");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.2F, 0.8F);
         Vec3 aim = horizontal(target.position().subtract(this.position()));
         this.moveAnchor = aim.lengthSqr() < 1.0E-4D ? this.forward() : aim.normalize();
      }

      if (k < impact) {
         this.faceTowards(target);
         return false;
      } else {
         Vec3 dir = this.moveAnchor;
         if (k == impact) {
            Vec3 start = this.position().add(dir.scale(1.2D));
            start = new Vec3(start.x, this.groundY(level, start.x, start.z, target.getY()), start.z);
            List<Vec3> path = this.vfx().jaggedPath(start, dir, 16, 1.25D, 0.45D, (xx, zx) -> this.groundY(level, xx, zx, target.getY()));
            this.vfx().crack(this.palette(), path, 1, 26);
            this.vfx().shockRing(this.palette(), start, 0.3F, 2.5F, 6);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.6F, 0.5F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.3F, 0.6F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(BlockPos.containing(start.x, start.y - 0.5D, start.z))), start.x, start.y + 0.2D, start.z, 30, 0.5D, 0.1D, 0.5D, 0.15D);

            for(int i = 1; i < path.size(); ++i) {
               Vec3 p = (Vec3)path.get(i);
               Vec3 side = (new Vec3(-dir.z, 0.0D, dir.x)).scale((this.random.nextDouble() - 0.5D) * 0.6D);
               this.vfx().spike(this.palette(), p.add(side), i + 3, 1.6F + this.random.nextFloat() * 0.9F, Blocks.BLACK_CONCRETE.defaultBlockState(), 10);
               if (i % 2 == 0) {
                  this.vfx().spike(this.palette(), p.subtract(side), i + 4, 1.0F + this.random.nextFloat() * 0.6F, Blocks.BLACK_CONCRETE.defaultBlockState(), 9);
               }

               this.effects.add(new Entity303Entity.SpikeStrike(p, i + 4, 1.1D, 0.7F));
            }

            if (this.getPhase() == Entity303Entity.Phase.INFERNO) {
               Vec3 c = target.position();

               for(int i = 0; i < 8; ++i) {
                  double angle = (double)i * Math.PI * 2.0D / 8.0D;
                  Vec3 out = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
                  Vec3 from = new Vec3(c.x + out.x * 3.2D, 0.0D, c.z + out.z * 3.2D);
                  from = new Vec3(from.x, this.groundY(level, from.x, from.z, target.getY()), from.z);
                  this.vfx().crack(this.palette(), this.vfx().jaggedPath(from, out.scale(-1.0D), 2, 0.8D, 0.25D, (xx, zx) -> this.groundY(level, xx, zx, target.getY())), 2, 20);
                  double x = c.x + out.x * 2.4D;
                  double z = c.z + out.z * 2.4D;
                  Vec3 spot = new Vec3(x, this.groundY(level, x, z, target.getY()), z);
                  this.vfx().spike(this.palette(), spot, 10, 2.0F, Blocks.BLACK_CONCRETE.defaultBlockState(), 10);
                  this.effects.add(new Entity303Entity.SpikeStrike(spot, 11, 1.1D, 0.7F));
               }
            }
         }

         return k >= impact + 14;
      }
   }

   private boolean tickCorruption(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("corrupt");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 0.5F);
      }

      if (k == 10) {
         level.playSound((Player)null, target.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
         this.vfx().errorStorm(target.position(), 6, 5.0D, this.palette());
         BlockPos center = target.blockPosition();
         double chance = this.getPhase() == Entity303Entity.Phase.INFERNO ? 0.45D : 0.35D;
         int life = this.getPhase() == Entity303Entity.Phase.INFERNO ? 160 : 130;

         for(int dx = -6; dx <= 6; ++dx) {
            for(int dz = -6; dz <= 6; ++dz) {
               if (dx * dx + dz * dz <= 36) {
                  boolean forced = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                  if (forced || !(this.random.nextDouble() > chance)) {
                     double x = (double)(center.getX() + dx) + 0.5D;
                     double z = (double)(center.getZ() + dz) + 0.5D;
                     double top = this.groundY(level, x, z, target.getY());
                     BlockPos tile = BlockPos.containing(x, top - 0.5D, z);
                     if (!level.getBlockState(tile).isAir()) {
                        int warn = 14 + (int)Math.sqrt((double)(dx * dx + dz * dz)) * 2;
                        this.vfx().corruptTile(new Vec3((double)tile.getX(), top, (double)tile.getZ()), warn, life, (tile.getX() + tile.getZ() & 1) == 0);
                        this.effects.add(new Entity303Entity.CorruptTile(tile, warn, life));
                     }
                  }
               }
            }
         }
      }

      this.faceTowards(target);
      return k >= 30;
   }

   private boolean tickScytheThrow(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("throw");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.2F, 0.6F);
      }

      int release = 8;
      if (k < release) {
         this.faceTowards(target);
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4D, this.getZ(), 6, 0.9D, 0.4D, 0.9D, 0.02D);
      }

      if (k == 3) {
         this.vfx().slash(Entity303Fx.Palette.ORANGE, this.position().add(0.0D, 1.2D, 0.0D), this.forward(), 2.2D, 180.0D, -170.0D, 8.0D, 0.5F, 4);
      }

      if (k == release && this.thrownScythe == null) {
         Vec3 hand = this.position().add(this.forward().scale(0.8D)).add(0.0D, 1.6D, 0.0D);
         Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D).add(this.targetVelocity.scale(8.0D));
         this.thrownScythe = ThrownScythe.launch(level, this, heldScythe(true), 2.2F, 3, hand, aim, 24.0D, 1.15D, (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.9F, true, this::canHarm);
         if (this.thrownScythe != null) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.vfx().shockRing(Entity303Fx.Palette.ORANGE, hand, 0.3F, 2.0F, 5);
         }
      }

      if (k > release) {
         this.faceTowards(target);
      }

      return k > release && (this.thrownScythe == null || this.thrownScythe.isCaught() || k > 112);
   }

   private void tickThrownScythe(ServerLevel level) {
      if (this.thrownScythe != null) {
         boolean wasCaught = this.thrownScythe.isCaught();
         boolean finished = this.thrownScythe.tick();
         if (!wasCaught && this.thrownScythe.isCaught()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, heldScythe(this.getPhase() == Entity303Entity.Phase.INFERNO));
            if (this.currentMove != Entity303Entity.Move.DEATH) {
               this.anim("catch");
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4D, this.getZ(), 20, 0.4D, 0.4D, 0.4D, 0.08D);
            }
         }

         if (finished) {
            this.thrownScythe = null;
         }

      }
   }

   private boolean tickLavaGeyser(ServerLevel level, LivingEntity target, int k) {
      int count = 6;
      int warn = 26;
      int stagger = 4;
      if (k == 0) {
         this.anim("raise");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.playSound((Player)null, target.blockPosition(), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);

         for(int i = 0; i < count; ++i) {
            Vec3 p;
            if (i == 0) {
               p = target.position().add(this.targetVelocity.scale((double)warn * 0.5D));
            } else {
               double angle = this.random.nextDouble() * Math.PI * 2.0D;
               double radius = 2.5D + this.random.nextDouble() * 5.0D;
               p = target.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
            }

            Vec3 ground = new Vec3(p.x, this.groundY(level, p.x, p.z, target.getY()), p.z);
            this.movePoints.add(ground);
            this.vfx().sigil(Entity303Fx.Palette.ORANGE, ground.add(0.0D, 0.02D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 1.7F, warn + i * stagger);
         }
      }

      this.faceTowards(target);

      for(int i = 0; i < this.movePoints.size(); ++i) {
         Vec3 p = (Vec3)this.movePoints.get(i);
         int at = warn + i * stagger;
         if (k < at && k % 3 == 0) {
            level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.1D, p.z, 1, 0.6D, 0.0D, 0.6D, 0.0D);
            level.sendParticles(ParticleTypes.SMOKE, p.x, p.y + 0.1D, p.z, 2, 0.6D, 0.05D, 0.6D, 0.01D);
         }

         if (k == at) {
            this.vfx().magmaEruption(p, (x, z) -> this.groundY(level, x, z, p.y));
            this.vfx().shockRing(Entity303Fx.Palette.ORANGE, p, 0.5F, 3.0F, 6);
            this.effects.add(new Entity303Entity.MagmaGeyser(p));
         }
      }

      return k >= warn + count * stagger + 12;
   }

   private boolean tickSkullBarrage(ServerLevel level, LivingEntity target, int k) {
      int volleys = 4;
      int first = 16;
      int gap = 12;
      int total = first + volleys * gap + 6;
      if (k == 0) {
         this.anim("barrage");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.7F);
      }

      if (k < 12) {
         this.setDeltaMovement(this.getDeltaMovement().x, 0.12D, this.getDeltaMovement().z);
      }

      this.faceTowards(target);
      Vec3 chest = this.position().add(0.0D, 1.5D, 0.0D);
      Vec3[] origins = new Vec3[]{chest.add(this.forward().scale(1.2D)).add(this.right().scale(-2.2D)), chest.add(this.forward().scale(1.2D)).add(this.right().scale(2.2D)), chest.add(0.0D, 2.2D, 0.0D)};
      if (k == 12) {
         for(Vec3 origin : origins) {
            this.vfx().sigil(this.palette(), origin, target.position().subtract(origin), 0.9F, total - 12);
         }
      }

      if (k >= first && (k - first) % gap == 0 && (k - first) / gap < volleys) {
         int volley = (k - first) / gap;

         for(int i = 0; i < origins.length; ++i) {
            Entity303Entity.HomingSkull skull = new Entity303Entity.HomingSkull(this, level, target);
            skull.launch(origins[i], target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D).subtract(origins[i]).normalize());
            skull.setDangerous(i == 2 && volley % 2 == 1);
            level.addFreshEntity(skull);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, origins[i].x, origins[i].y, origins[i].z, 4, 0.1D, 0.1D, 0.1D, 0.02D);
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.2F, 0.8F + this.random.nextFloat() * 0.3F);
      }

      if (k == total - 1) {
         this.stopTriggeredAnimation("action", "barrage");
      }

      return k >= total;
   }

   private boolean tickDeleteWorld(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.anim("delete_channel");
         this.interruptHits = 0;
         this.lastInterruptTick = -1;
         int players = Math.max(1, this.getBossBarPlayers().size());
         this.interruptNeeded = Math.min(15, 6 + (players - 1) * 3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.delete_world").withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD}));
            player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.delete_world_hint", new Object[]{this.interruptNeeded}).withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }

         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()) + 0.03D, this.getZ());
         this.vfx().sigil(this.palette(), ground, new Vec3(0.0D, 1.0D, 0.0D), 7.0F, 106);
         this.vfx().sigil(Entity303Fx.Palette.MAGENTA, ground.add(0.0D, 0.05D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 4.0F, 106);
         this.deleteHologram = this.vfx().hologram(this.position().add(0.0D, 4.2D, 0.0D), this.deleteHologramText(0), 1.6F, -872415232, 108);
      }

      Vec3 center = this.moveAnchor;
      double hoverY = this.groundY(level, center.x, center.z, center.y) + 2.6D;
      this.setDeltaMovement(0.0D, Mth.clamp((hoverY - this.getY()) * 0.2D, -0.2D, 0.2D), 0.0D);
      this.fallDistance = 0.0F;
      if (k < 100) {
         for(int i = 0; i < 12; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 3.0D + this.random.nextDouble() * 10.0D;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.ENCHANT, this.getX() + ox, this.getY() + this.random.nextDouble() * 3.0D, this.getZ() + oz, 0, -ox, 1.0D, -oz, 1.0D);
         }

         if (k % 6 == 0) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 4.0D + this.random.nextDouble() * 6.0D;
            Vec3 p = new Vec3(center.x + Math.cos(angle) * radius, hoverY - 2.4D, center.z + Math.sin(angle) * radius);
            this.vfx().glyph(p, this.random.nextBoolean() ? "1010" : "0110", this.palette().rgb(), 3.0D, 1, 16);
         }

         if (k % 20 == 10) {
            this.vfx().errorStorm(this.position(), 3, 4.0D, this.palette());
         }

         if (k % 10 == 0) {
            level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 2.0F, 0.5F + (float)k / 80.0F);
         }

         if (k % 5 == 0) {
            this.sendDeleteProgress(k);
         }

         return false;
      } else {
         if (k == 100) {
            this.stopTriggeredAnimation("action", "delete_channel");
            this.anim("summon");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.5F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
            level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 0.5D, this.getZ(), 3, 2.0D, 0.5D, 2.0D, 0.0D);
            Vec3 ground = new Vec3(this.getX(), hoverY - 2.6D, this.getZ());
            this.vfx().sigil(this.palette(), ground.add(0.0D, 0.06D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 10.0F, 14);
            this.vfx().starburst(this.palette(), ground, 12, 4.0D, 9.0D, 30, (x, z) -> this.groundY(level, x, z, ground.y));
            this.vfx().shockRing(this.palette(), ground, 1.0F, 32.0F, 14);
            this.vfx().shockRing(Entity303Fx.Palette.MAGENTA, ground, 0.5F, 22.0F, 12);
            this.vfx().pixels(this.position(), 40, 6.0F, this.palette());
            this.glitchBurst(level, this.position(), 150);

            for(ServerPlayer player : this.getBossBarPlayers()) {
               player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.delete_world_done").withStyle(ChatFormatting.DARK_RED));
            }

            this.deleteVictims.clear();
            Component title = Component.literal("DELETED").withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD});
            Component subtitle = Component.literal("rm -rf ./world").withStyle(ChatFormatting.GRAY);

            for(LivingEntity victim : this.inRange(48.0D)) {
               if (victim instanceof Player) {
                  Player _pm2 = (Player)victim;
                  if (_pm2.isCreative() || _pm2.isSpectator()) {
                     continue;
                  }
               }

               this.deleteVictims.add(victim);
               Vec3 feet = victim.position();
               this.vfx().scanline(this.palette(), feet, victim.getBbWidth() + 0.6F, victim.getBbHeight() + 0.4F);
               this.vfx().hologram(feet.add(0.0D, (double)victim.getBbHeight() + 0.7D, 0.0D), Component.literal("DELETING...").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}), 0.9F, -872415232, 14);
               this.vfx().pixels(feet, 8, 1.5F, this.palette());
               if (victim instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)victim;
                  player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 30, 10));
                  player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
                  player.connection.send(new ClientboundSetTitleTextPacket(title));
               }
            }
         }

         if (k == 110) {
            for(LivingEntity victim : this.deleteVictims) {
               Vec3 at = victim.position();
               if (victim instanceof LegendBoss) {
                  LegendBoss legend = (LegendBoss)victim;
                  if (legend.isAlive() && victim.level() == level) {
                     legend.withstand(this);
                     this.vfx().glyph(at.add(0.0D, (double)victim.getBbHeight() + 0.6D, 0.0D), "PERMISSION DENIED", 5635925, 1.5D, 0, 30);
                     this.vfx().errorStorm(at.add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D), 4, 1.5D, Entity303Fx.Palette.MAGENTA);
                     continue;
                  }
               }

               if (victim.level() == level && ForcedDeath.kill(victim, ForcedDeath.deleted(this))) {
                  this.vfx().pixels(at.add(0.0D, 0.2D, 0.0D), 28, 3.0F, this.palette());
                  this.vfx().errorStorm(at, 4, 1.5D, this.palette());
                  this.vfx().glyph(at.add(0.0D, (double)victim.getBbHeight() + 0.6D, 0.0D), "DELETED", 16720418, 1.5D, 0, 30);
                  level.sendParticles(ParticleTypes.FLASH, at.x, at.y + 1.0D, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  level.playSound((Player)null, victim.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
                  LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
                  if (bolt != null) {
                     bolt.moveTo(at.x, at.y, at.z);
                     bolt.setVisualOnly(true);
                     level.addFreshEntity(bolt);
                  }
               }
            }

            this.deleteVictims.clear();
         }

         return k >= 118;
      }
   }

   private Component deleteHologramText(int percent) {
      int filled = percent / 10;
      return Component.literal("DELETING WORLD\n").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}).append(Component.literal("█".repeat(filled)).withStyle(ChatFormatting.DARK_RED)).append(Component.literal("░".repeat(10 - filled)).withStyle(ChatFormatting.DARK_GRAY)).append(Component.literal(" " + percent + "%\n").withStyle(ChatFormatting.WHITE)).append(Component.literal("INTERRUPT " + this.interruptHits + "/" + this.interruptNeeded).withStyle(ChatFormatting.GREEN));
   }

   private void sendDeleteProgress(int k) {
      int percent = Math.min(100, k * 100 / 100);
      int filled = percent / 10;
      MutableComponent bar = Component.literal("[").append(Component.literal("█".repeat(filled)).withStyle(ChatFormatting.DARK_RED)).append(Component.literal("░".repeat(10 - filled)).withStyle(ChatFormatting.DARK_GRAY)).append("] " + percent + "%");
      Component text = Component.translatable("message.legendarybosses.entity_303.delete_progress", new Object[]{bar, this.interruptHits, this.interruptNeeded}).withStyle(ChatFormatting.RED);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

      if (this.deleteHologram != null && this.deleteHologram.alive()) {
         this.deleteHologram.setText(this.deleteHologramText(percent));
      }

   }

   private void countInterruptHit() {
      if (this.tickCount != this.lastInterruptTick && this.invulnerableTime <= 10) {
         this.lastInterruptTick = this.tickCount;
         ++this.interruptHits;
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var2;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.2D, this.getZ(), 12, 0.4D, 0.5D, 0.4D, 0.2D);
            level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.5F, 1.8F);
            this.vfx().pixels(this.position(), 8, 2.0F, this.palette());
            this.sendDeleteProgress(this.moveTick);
            if (this.interruptHits >= this.interruptNeeded) {
               for(ServerPlayer player : this.getBossBarPlayers()) {
                  player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.delete_interrupted").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}));
               }

               level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
               if (this.deleteHologram != null) {
                  this.deleteHologram.setText(Component.literal("PROCESS CRASHED").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}));
               }

               this.vfx().errorStorm(this.position(), 10, 3.0D, Entity303Fx.Palette.MAGENTA);
               this.glitchBurst(level, this.position(), 80);
               this.startStagger(80);
            }
         }

      }
   }

   private boolean tickStagger(ServerLevel level, int k) {
      boolean stuck = "stuck".equals(this.staggerAnim);
      if (k == 0) {
         this.executedThisStagger = false;
         this.anim(this.staggerAnim);
         this.setNoGravity(false);
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 1.8F);
         this.vfx().pixels(this.position(), 16, 2.5F, this.palette());
         this.vfx().hologram(this.position().add(0.0D, 2.6D, 0.0D), Entity303Fx.colored(stuck ? "STUCK" : "ERROR", 16724016), 1.2F, -1442840576, Math.min(this.staggerTicks, 40));
         Vec3 ground = this.groundBelow(level);
         this.vfx().sigil(this.palette(), ground, new Vec3(0.0D, 1.0D, 0.0D), 1.6F, this.staggerTicks);
      }

      this.setNoGravity(false);
      if (k % 4 == 0) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 2.1D, this.getZ(), 3, 0.3D, 0.1D, 0.3D, 0.05D);
         level.sendParticles(this.random.nextBoolean() ? glitchMagenta(1.0F) : glitchBlack(1.0F), this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.3D, 0.6D, 0.3D, 0.0D);
      }

      if (stuck && k % 14 == 7) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.0F, 0.5F + (float)k * 0.005F);
         Vec3 bite = this.groundBelow(level).add(this.forward().scale(1.2D));
         level.sendParticles(ParticleTypes.LAVA, bite.x, bite.y + 0.1D, bite.z, 3, 0.3D, 0.0D, 0.3D, 0.0D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, bite.x, bite.y + 0.2D, bite.z, 4, 0.3D, 0.1D, 0.3D, 0.02D);
      }

      if (stuck && k == this.staggerTicks - 4) {
         Vec3 bite = this.groundBelow(level).add(this.forward().scale(1.2D));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.4F);
         level.sendParticles(ParticleTypes.FLAME, bite.x, bite.y + 0.3D, bite.z, 30, 0.4D, 0.4D, 0.4D, 0.12D);
         this.vfx().shockRing(Entity303Fx.Palette.ORANGE, bite, 0.3F, 2.5F, 5);
      }

      return k >= this.staggerTicks;
   }

   private void startExecution(ServerLevel level, Player player) {
      if (this.currentMove == Entity303Entity.Move.STAGGER && !this.isDeadOrDying()) {
         this.executedThisStagger = true;
         this.finishMove(level);
         this.executioner = player;
         this.startMove(Entity303Entity.Move.EXECUTION, this.getTarget());
      }
   }

   private boolean tickExecution(ServerLevel level, int k) {
      Vec3 chest = this.position().add(0.0D, 1.2D, 0.0D);
      Vec3 away = this.executioner != null ? horizontal(this.position().subtract(this.executioner.position())) : Vec3.ZERO;
      away = away.lengthSqr() < 1.0E-4D ? this.forward().scale(-1.0D) : away.normalize();
      if (k == 0) {
         this.anim("executed");
         this.cinema(true);
         this.pulse(3);
         this.setNoGravity(true);
         this.setDeltaMovement(Vec3.ZERO);
         this.moveAnchor = null;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.4F, 0.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         this.vfx().slash(this.palette(), chest, away, 2.6D, -115.0D, 115.0D, 35.0D, 1.3F, 2);
         this.vfx().slash(Entity303Fx.Palette.RED, chest, away, 2.2D, 110.0D, -110.0D, -40.0D, 0.9F, 3);
         this.vfx().hologram(chest.add(0.0D, 1.7D, 0.0D), Entity303Fx.colored("FATAL ERROR", 16719904), 1.7F, -872415232, 40);
         this.vfx().errorStorm(this.position(), 14, 2.8D, this.palette());
         this.vfx().pixels(chest, 34, 3.2F, this.palette());
         level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.sendParticles(ParticleTypes.CRIT, chest.x, chest.y, chest.z, 40, 0.4D, 0.5D, 0.4D, 0.6D);
         this.glitchBurst(level, this.position(), 60);
      }

      if (k < 6) {
         this.setDeltaMovement(Vec3.ZERO);
         return false;
      } else {
         if (k == 6) {
            this.setNoGravity(false);
            this.setDeltaMovement(away.x * 0.9D, this.onGround() ? 0.35D : -1.3D, away.z * 0.9D);
            this.hasImpulse = true;
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5F, 0.5F);
         }

         if (k > 6 && this.moveAnchor == null && (this.onGround() || k >= 18)) {
            Vec3 ground = this.groundBelow(level);
            this.moveAnchor = ground;
            this.setDeltaMovement(Vec3.ZERO);
            this.pulse(2);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.7F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.4F);
            this.vfx().shockRing(this.palette(), ground, 0.5F, 6.5F, 8);
            this.vfx().starburst(this.palette(), ground, 9, 2.0D, 5.5D, 30, (x, z) -> this.groundY(level, x, z, ground.y));
            level.sendParticles(ParticleTypes.EXPLOSION, ground.x, ground.y + 0.4D, ground.z, 3, 0.6D, 0.2D, 0.6D, 0.0D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, ground.x, ground.y + 0.3D, ground.z, 20, 1.0D, 0.2D, 1.0D, 0.03D);
         }

         if (k == 28) {
            this.cinema(false);
         }

         if (this.moveAnchor != null && k % 3 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.6D, this.getZ(), 4, 0.5D, 0.3D, 0.5D, 0.08D);
            level.sendParticles(this.random.nextBoolean() ? glitchMagenta(1.2F) : glitchBlack(1.2F), this.getX(), this.getY() + 0.5D, this.getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
         }

         return k >= 46;
      }
   }

   private boolean tickReaperDescent(ServerLevel level, LivingEntity target, int k) {
      Entity303Fx.Palette fire = Entity303Fx.Palette.ORANGE;
      int divesEnd = 106;
      if (k == 0) {
         this.anim("descent_rise");
         this.cinema(true);
         this.pulse(1);
         this.setNoGravity(true);
         this.noPhysics = true;
         this.descentLanded = false;
         Vec3 center = new Vec3(target.getX(), this.groundY(level, target.getX(), target.getZ(), target.getY()) + 0.03D, target.getZ());
         this.vfx().sigil(fire, center, new Vec3(0.0D, 1.0D, 0.0D), 8.0F, divesEnd + 12 + 4);
         this.descentAngle = Math.atan2(target.getZ() - this.getZ(), target.getX() - this.getX());
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.8F, 1.6F);
         this.vfx().shockRing(fire, this.groundBelow(level), 0.4F, 4.0F, 6);
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3D, this.getZ(), 40, 0.5D, 0.2D, 0.5D, 0.15D);
      }

      if (k < 18) {
         this.faceTowards(target);
         this.setDeltaMovement(0.0D, 0.15D + 0.85D * (1.0D - (double)k / 18.0D), 0.0D);
         this.hasImpulse = true;
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5D, this.getZ(), 4, 0.25D, 0.4D, 0.25D, 0.02D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2D, this.getZ(), 1, 0.2D, 0.2D, 0.2D, 0.01D);
         return false;
      } else if (k < divesEnd) {
         int d = k - 18;
         int dive = d / 22;
         int t = d % 22;
         if (t == 0) {
            if (dive > 0) {
               this.descentAngle += Math.toRadians(112.0D + this.random.nextDouble() * 36.0D);
            }

            Vec3 dir = new Vec3(Math.cos(this.descentAngle), 0.0D, Math.sin(this.descentAngle));
            double groundAtTarget = this.groundY(level, target.getX(), target.getZ(), target.getY());
            Vec3 through = new Vec3(target.getX(), groundAtTarget, target.getZ());
            Vec3 start = through.subtract(dir.scale(7.0D)).add(0.0D, 6.5D, 0.0D);
            Vec3 endFlat = through.add(dir.scale(7.0D));
            Vec3 end = new Vec3(endFlat.x, this.groundY(level, endFlat.x, endFlat.z, groundAtTarget) + 0.1D, endFlat.z);
            this.movePoints.clear();
            this.movePoints.add(start);
            this.movePoints.add(through.add(0.0D, 0.1D, 0.0D));
            this.movePoints.add(end);
            this.descentHits.clear();
            Vec3 from = this.position();
            this.teleportTo(start.x, start.y, start.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.glitchBurst(level, from, 20);
            this.glitchBurst(level, start, 12);
            this.vfx().pixels(start, 10, 1.5F, fire);
            this.facePoint(end);
            this.anim("descent_dive");
            Vec3 lineStart = through.subtract(dir.scale(7.0D));
            lineStart = new Vec3(lineStart.x, this.groundY(level, lineStart.x, lineStart.z, groundAtTarget), lineStart.z);
            this.vfx().crack(fire, this.vfx().jaggedPath(lineStart, dir, 14, 1.0D, 0.18D, (x, z) -> this.groundY(level, x, z, groundAtTarget)), 0, 36);
            level.playSound((Player)null, start.x, start.y, start.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.5F);
            level.playSound((Player)null, through.x, through.y, through.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F + (float)dive * 0.12F);
         }

         Vec3 start = (Vec3)this.movePoints.get(0);
         Vec3 end = (Vec3)this.movePoints.get(2);
         if (t < 14) {
            this.setDeltaMovement(Vec3.ZERO);
            if (t % 3 == 0) {
               Vec3 a = new Vec3(start.x, end.y + 0.1D, start.z);
               this.drawLine(level, a, end, t > 8 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, 0.8D, 32.0D);
            }

            if (t == 11) {
               level.playSound((Player)null, start.x, start.y, start.z, SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.4F, 0.5F);
            }
         } else if (t < 18) {
            int s = t - 14;
            Vec3 a = this.divePoint((double)s / 4.0D);
            Vec3 b = this.divePoint((double)(s + 1) / 4.0D);
            this.setDeltaMovement(b.subtract(this.position()));
            this.hasImpulse = true;
            if (s == 0) {
               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.8F, 0.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.4F, 0.8F);
               Vec3 dir = horizontal(end.subtract(start));
               Vec3 mid = start.lerp(end, 0.55D).add(0.0D, 1.0D, 0.0D);
               this.vfx().slash(fire, mid, dir, 3.4D, -70.0D, 80.0D, 90.0D, 1.2F, 2);
            }

            this.descentCut(level, a.add(0.0D, 0.8D, 0.0D), b.add(0.0D, 0.8D, 0.0D));
            this.drawLine(level, a.add(0.0D, 1.0D, 0.0D), b.add(0.0D, 1.0D, 0.0D), ParticleTypes.FLAME, 0.5D, 8.0D);
            this.drawLine(level, a.add(0.0D, 1.0D, 0.0D), b.add(0.0D, 1.0D, 0.0D), this.phaseDust(1.6F), 0.6D, 8.0D);
         } else if (t == 18) {
            this.setDeltaMovement(Vec3.ZERO);
            this.pulse(1);
            this.vfx().shockRing(fire, end, 0.4F, 3.2F, 6);
            level.sendParticles(ParticleTypes.EXPLOSION, end.x, end.y + 0.3D, end.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.LAVA, end.x, end.y + 0.2D, end.z, 6, 0.5D, 0.1D, 0.5D, 0.0D);
            level.playSound((Player)null, end.x, end.y, end.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.3F);
         } else {
            this.setDeltaMovement(Vec3.ZERO);
         }

         return false;
      } else {
         int f = k - divesEnd;
         if (f == 0) {
            this.anim("descent_slam");
            Vec3 above = target.position().add(0.0D, 9.0D, 0.0D);
            Vec3 from = this.position();
            this.teleportTo(above.x, above.y, above.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.glitchBurst(level, from, 25);
            this.glitchBurst(level, above, 25);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.2F, 0.6F);
            level.playSound((Player)null, target.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.4F);
         }

         if (f < 12) {
            this.steerTowards(target.position().add(0.0D, 9.0D, 0.0D), 0.6D, 0.5D);
            this.faceTowards(target);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2.6D, this.getZ(), 5, 0.4D, 0.3D, 0.4D, 0.03D);
            return false;
         } else {
            if (f == 12) {
               this.setDeltaMovement(Vec3.ZERO);
               Vec3 anchor = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), target.getY()) + 0.03D, this.getZ());
               this.moveAnchor = anchor;
               this.vfx().sigil(fire, anchor, new Vec3(0.0D, 1.0D, 0.0D), 4.5F, 22);
               this.vfx().sigil(Entity303Fx.Palette.RED, anchor.add(0.0D, 0.02D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 2.4750001F, 22);
               level.playSound((Player)null, anchor.x, anchor.y, anchor.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
               this.eyeFlash(level);
            }

            Vec3 anchor = this.moveAnchor;
            if (f < 28) {
               this.setDeltaMovement(Vec3.ZERO);
               if (f % 2 == 0) {
                  this.drawRing(level, anchor, 4.5D, f % 4 == 0 ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME, 40);
               }

               return false;
            } else if (f < 30) {
               Vec3 down = (new Vec3(anchor.x, anchor.y, anchor.z)).subtract(this.position()).scale(0.5D);
               this.setDeltaMovement(down);
               this.hasImpulse = true;
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0D, this.getZ(), 20, 0.3D, 1.5D, 0.3D, 0.02D);
               return false;
            } else {
               if (f == 30) {
                  this.noPhysics = false;
                  this.setDeltaMovement(Vec3.ZERO);
                  if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(anchor))) {
                     this.teleportTo(anchor.x, anchor.y, anchor.z);
                  }

                  this.descentLanded = true;
                  this.cinema(false);
                  this.pulse(3);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.2F, 0.55F);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.4F);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.6F, 0.6F);
                  this.vfx().shockRing(fire, anchor, 0.5F, 9.0F, 10);
                  this.vfx().shockRing(Entity303Fx.Palette.RED, anchor, 0.3F, 5.5F, 7);
                  this.vfx().starburst(fire, anchor, 12, 3.0D, 8.0D, 60, (x, z) -> this.groundY(level, x, z, anchor.y));
                  this.vfx().magmaEruption(anchor, (x, z) -> this.groundY(level, x, z, anchor.y));
                  level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, anchor.x, anchor.y + 0.5D, anchor.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  level.sendParticles(ParticleTypes.LAVA, anchor.x, anchor.y + 0.3D, anchor.z, 30, 1.5D, 0.2D, 1.5D, 0.0D);
                  level.sendParticles(ParticleTypes.FLAME, anchor.x, anchor.y + 0.3D, anchor.z, 80, 2.0D, 0.3D, 2.0D, 0.15D);

                  for(LivingEntity victim : this.inRange(anchor, 4.5D)) {
                     if (this.strike(victim, 1.7F)) {
                        Vec3 out = horizontal(victim.position().subtract(anchor));
                        this.knock(victim, out.lengthSqr() < 1.0E-4D ? this.forward() : out, 1.2D, 0.6D);
                        victim.setSecondsOnFire(4);
                     }
                  }
               }

               return f >= 32;
            }
         }
      }
   }

   private Vec3 divePoint(double f) {
      Vec3 start = (Vec3)this.movePoints.get(0);
      Vec3 meet = (Vec3)this.movePoints.get(1);
      Vec3 end = (Vec3)this.movePoints.get(2);
      return f <= 0.5D ? start.lerp(meet, f * 2.0D) : meet.lerp(end, (f - 0.5D) * 2.0D);
   }

   private void descentCut(ServerLevel level, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double lengthSqr = Math.max(ab.lengthSqr(), 1.0E-6D);
      AABB box = (new AABB(a, b)).inflate(2.0D);

      for(LivingEntity victim : this.victims(box)) {
         if (!this.descentHits.contains(victim.getId())) {
            Vec3 c = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D);
            double t = Mth.clamp(c.subtract(a).dot(ab) / lengthSqr, 0.0D, 1.0D);
            Vec3 closest = a.add(ab.scale(t));
            if (!(closest.distanceTo(c) > 1.7D + (double)victim.getBbWidth() * 0.5D)) {
               this.descentHits.add(victim.getId());
               if (this.strike(victim, 1.0F)) {
                  Vec3 side = new Vec3(-ab.z, 0.0D, ab.x);
                  if (side.dot(c.subtract(a)) < 0.0D) {
                     side = side.scale(-1.0D);
                  }

                  this.knock(victim, side, 0.9D, 0.45D);
                  victim.setSecondsOnFire(3);
                  level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 12, 0.3D, 0.3D, 0.3D, 0.3D);
               }
            }
         }
      }

   }

   private void startStagger(int ticks) {
      if (this.currentMove != Entity303Entity.Move.DEATH && this.currentMove != Entity303Entity.Move.PHASE_SHIFT) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            if (this.currentMove != null) {
               this.finishMove(level);
            }

            this.staggerTicks = ticks;
            this.startMove(Entity303Entity.Move.STAGGER, this.getTarget());
            return;
         }
      }

   }

   private boolean tickPhaseShift(ServerLevel level, int k) {
      Entity303Entity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      Entity303Fx.Palette pal = next == Entity303Entity.Phase.INFERNO ? Entity303Fx.Palette.ORANGE : Entity303Fx.Palette.MAGENTA;
      if (k == 0) {
         this.cinema(true);
         this.anim("transform");
         level.playSound((Player)null, this.blockPosition(), next == Entity303Entity.Phase.INFERNO ? SoundEvents.BLAZE_AMBIENT : SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
         Vec3 ground = this.groundBelow(level);
         this.vfx().sigil(pal, ground, new Vec3(0.0D, 1.0D, 0.0D), 4.5F, 40);
         this.vfx().sigil(pal, ground.add(0.0D, 0.05D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 2.5F, 40);
      }

      this.setDeltaMovement(k < 20 ? new Vec3(0.0D, 0.06D, 0.0D) : Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k >= 36) {
         if (k == 36) {
            this.setInvisible(false);
            this.phaseBurst(level, next);
         }

         return k >= 50;
      } else {
         for(int i = 0; i < 10; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 3.0D + this.random.nextDouble() * 4.0D;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            ParticleOptions particle = (ParticleOptions)(next == Entity303Entity.Phase.INFERNO ? ParticleTypes.FLAME : (i % 2 == 0 ? glitchMagenta(1.4F) : ParticleTypes.REVERSE_PORTAL));
            level.sendParticles(particle, this.getX() + ox, this.getY() + this.random.nextDouble() * 3.0D, this.getZ() + oz, 0, -ox, 0.4D, -oz, 0.12D);
         }

         if (next == Entity303Entity.Phase.VIRUS) {
            this.setInvisible(k % 6 < 2);
            if (k % 4 == 0) {
               level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.5F, 0.5F + this.random.nextFloat());
            }

            if (k % 7 == 0) {
               this.vfx().errorStorm(this.position(), 4, 3.0D, pal);
            }
         } else {
            if (k % 8 == 0) {
               level.playSound((Player)null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.2F, 0.5F + (float)k * 0.01F);
            }

            if (k % 6 == 0 && k <= 24) {
               this.vfx().orb(pal, this.position().add(0.0D, 1.2D, 0.0D), 1.0F + (float)k * 0.05F, 3, 7);
            }
         }

         return false;
      }
   }

   private void phaseBurst(ServerLevel level, Entity303Entity.Phase next) {
      this.pendingPhase = null;
      this.setPhase(next);
      this.pulse(3);
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null) {
         bolt.moveTo(this.getX(), this.getY(), this.getZ());
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
      }

      Vec3 ground = this.groundBelow(level);
      this.vfx().starburst(this.palette(), ground, 9, 2.5D, 5.5D, 26, (x, z) -> this.groundY(level, x, z, ground.y));
      this.vfx().shockRing(this.palette(), ground, 0.8F, 14.0F, 10);
      this.vfx().pixels(this.position(), 30, 5.0F, this.palette());
      level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, next == Entity303Entity.Phase.INFERNO ? 0.5F : 0.9F);
      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
      if (next == Entity303Entity.Phase.INFERNO) {
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0D, this.getZ(), 160, 1.5D, 1.5D, 1.5D, 0.15D);
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 1.0D, this.getZ(), 30, 1.5D, 1.0D, 1.5D, 0.0D);
      } else {
         this.glitchBurst(level, this.position(), 140);
         this.vfx().errorStorm(this.position(), 12, 4.0D, this.palette());
      }

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(8.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.strike(victim, 0.3F);
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.2D, 0.6D);
         if (next == Entity303Entity.Phase.INFERNO) {
            victim.setSecondsOnFire(5);
         }
      }

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable(next == Entity303Entity.Phase.INFERNO ? "message.legendarybosses.entity_303.phase_inferno" : "message.legendarybosses.entity_303.phase_virus"));
      }

      if (next == Entity303Entity.Phase.VIRUS) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
         this.fakeMessageTimer = 200;
      } else if (next == Entity303Entity.Phase.INFERNO) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
         this.moveCooldowns.put(Entity303Entity.Move.DELETE_WORLD, 400);
         this.startDebug(level);
      }

   }

   private void startDebug(ServerLevel level) {
      Vec3 ground = this.groundBelow(level);
      this.effects.add(new Entity303Entity.DebugScan(ground));
      this.vfx().shockRing(this.palette(), ground, 1.0F, 48.0F, 40);
      this.vfx().shockRing(Entity303Fx.Palette.MAGENTA, ground, 0.5F, 43.199997F, 40);
      this.vfx().sigil(this.palette(), ground.add(0.0D, 0.04D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), 5.0F, 40);
      this.vfx().hologram(this.position().add(0.0D, 3.6D, 0.0D), Component.literal("DEBUG MODE\n").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}).append(Component.literal("hp = min(hp, max(20, maxHp / 2));  absorption = 0;").withStyle(ChatFormatting.WHITE)), 1.2F, -872415232, 70);
      this.vfx().errorStorm(this.position(), 8, 4.0D, this.palette());
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 1.4F);
      level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 2.5F, 0.5F);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.debug").withStyle(ChatFormatting.GOLD));
      }

   }

   private void debugEntity(ServerLevel level, LivingEntity victim) {
      if (victim instanceof LegendBoss legend) {
         Vec3 feet = victim.position();
         this.vfx().scanline(this.palette(), feet, victim.getBbWidth() + 0.6F, victim.getBbHeight() + 0.4F);
         this.vfx().glyph(feet.add(0.0D, (double)victim.getBbHeight() + 0.6D, 0.0D), "ACCESS DENIED", 5635925, 1.2D, 0, 34);
         legend.withstand(this);
      } else {
         int before = Mth.ceil(victim.getHealth() + victim.getAbsorptionAmount());
         float cap = debugCap(victim);
         float drained = Math.max(0.0F, victim.getHealth() - cap);
         victim.setAbsorptionAmount(0.0F);
         if (drained > 0.0F) {
            victim.setHealth(cap);
         }

         int after = Mth.ceil(victim.getHealth());
         Vec3 feet = victim.position();
         this.vfx().scanline(this.palette(), feet, victim.getBbWidth() + 0.6F, victim.getBbHeight() + 0.4F);
         this.vfx().glyph(feet.add(0.0D, (double)victim.getBbHeight() + 0.6D, 0.0D), "HP " + before + " → " + after, Entity303Fx.Palette.ORANGE.rgb(), 1.2D, 0, 34);
         this.vfx().pixels(feet, 6, 1.2F, this.palette());
         level.playSound((Player)null, victim.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.4F, 0.7F);
         if (victim instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("[DEBUG] HP ≤ " + Mth.ceil(cap)).withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), true);
         }

         this.debugFlash.put(victim.getId(), this.tickCount);
         if (drained > 0.0F) {
            this.drain(level, victim, drained);
         }

      }
   }

   private void drain(ServerLevel level, LivingEntity victim, float drained) {
      Vec3 feet = victim.position();
      float width = victim.getBbWidth();
      float height = victim.getBbHeight();
      Vec3 chest = feet.add(0.0D, (double)height * 0.5D, 0.0D);
      this.vfx().sigil(Entity303Fx.Palette.RED, feet.add(0.0D, 0.05D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), width + 1.2F, 30);
      this.vfx().hologram(feet.add(0.0D, (double)height + 1.3D, 0.0D), Component.literal("-" + Mth.ceil(drained) + " HP").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}), 1.5F, -2013265920, 40);
      level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, chest.x, chest.y, chest.z, 14, (double)width * 0.4D, (double)height * 0.3D, (double)width * 0.4D, 0.2D);
      this.vfx().dataStream(Entity303Fx.Palette.RED, chest, this.position().add(0.0D, 1.5D, 0.0D));
      level.playSound((Player)null, victim.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.6F, 0.6F);
      this.effects.add(new Entity303Entity.DrainArrival(drained * 0.5F));
   }

   private void absorbDrain(ServerLevel level, float amount) {
      if (this.isAlive() && !this.isRemoved() && this.currentMove != Entity303Entity.Move.DEATH) {
         float before = this.getHealth();
         this.heal(amount);
         float healed = this.getHealth() - before;
         if (!(healed <= 0.0F)) {
            Vec3 feet = this.position();
            this.vfx().hologram(feet.add(0.0D, (double)this.getBbHeight() + 1.4D, 0.0D), Component.literal("+" + Mth.ceil(healed) + " HP").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}), 1.7F, -2013265920, 40);
            this.vfx().shockRing(Entity303Fx.Palette.LIME, feet, this.getBbWidth() + 1.6F, 0.4F, 10);
            this.vfx().scanline(Entity303Fx.Palette.LIME, feet, this.getBbWidth() + 0.6F, this.getBbHeight() + 0.4F);
            level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + (double)this.getBbHeight() * 0.6D, this.getZ(), 8, 0.6D, 0.6D, 0.6D, 0.1D);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0D, this.getZ(), 16, 0.7D, 0.9D, 0.7D, 0.0D);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.6F, 1.4F);
         }
      }
   }

   private static float debugCap(LivingEntity victim) {
      return Math.max(20.0F, victim.getMaxHealth() * 0.5F);
   }

   private void tickDebug(ServerLevel level) {
      for(LivingEntity victim : this.inRange(this.position(), 48.0D)) {
         if (!(victim instanceof LegendBoss)) {
            float cap = debugCap(victim);
            if (!(victim.getHealth() <= cap) || !(victim.getAbsorptionAmount() <= 0.0F)) {
               victim.setAbsorptionAmount(0.0F);
               if (victim.getHealth() > cap) {
                  victim.setHealth(cap);
               }

               Integer last = (Integer)this.debugFlash.get(victim.getId());
               if (last == null || this.tickCount - last >= 10) {
                  this.debugFlash.put(victim.getId(), this.tickCount);
                  Vec3 feet = victim.position();
                  this.vfx().scanline(this.palette(), feet, victim.getBbWidth() + 0.6F, victim.getBbHeight() + 0.4F);
                  this.vfx().glyph(feet.add(0.0D, (double)victim.getBbHeight() + 0.5D, 0.0D), "HP ≤ " + Mth.ceil(cap), Entity303Fx.Palette.ORANGE.rgb(), 0.8D, 0, 20);
                  this.vfx().pixels(feet, 4, 1.0F, this.palette());
                  level.playSound((Player)null, victim.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.0F, 1.6F);
                  if (victim instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)victim;
                     player.displayClientMessage(Component.literal("[DEBUG] HP ≤ " + Mth.ceil(cap)).withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), true);
                  }
               }
            }
         }
      }

      if (this.tickCount % 200 == 0) {
         this.debugFlash.values().removeIf((t) -> this.tickCount - t > 200);
      }

   }

   private List<LivingEntity> inRange(double range) {
      return this.inRange(this.position(), range);
   }

   private List<LivingEntity> inRange(Vec3 center, double range) {
      double rangeSq = range * range;
      List<LivingEntity> found = this.victims((new AABB(center, center)).inflate(range));
      found.removeIf((e) -> e.position().distanceToSqr(center) > rangeSq);
      return found;
   }

   private void checkPhaseThresholds() {
      if (this.currentMove != Entity303Entity.Move.PHASE_SHIFT && this.currentMove != Entity303Entity.Move.DEATH && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         Entity303Entity.Phase phase = this.getPhase();
         if (phase == Entity303Entity.Phase.BASE && healthFraction <= 0.66F) {
            this.beginPhaseShift(Entity303Entity.Phase.VIRUS);
         } else if (phase == Entity303Entity.Phase.VIRUS && healthFraction <= 0.33F) {
            this.beginPhaseShift(Entity303Entity.Phase.INFERNO);
         }

      }
   }

   private void beginPhaseShift(Entity303Entity.Phase next) {
      if (this.currentMove != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            this.finishMove(serverLevel);
         }
      }

      this.pendingPhase = next;
      this.startMove(Entity303Entity.Move.PHASE_SHIFT, this.getTarget());
   }

   private void playEntrance(ServerLevel level) {
      this.pulse(2);
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null) {
         bolt.moveTo(this.getX(), this.getY(), this.getZ());
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
      }

      this.anim("arrive");
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.7F);
      this.eyeFlash(level);
      this.glitchBurst(level, this.position(), 40);
      Vec3 ground = this.groundBelow(level);
      this.vfx().sigil(this.palette(), ground, new Vec3(0.0D, 1.0D, 0.0D), 3.2F, 40);
      this.vfx().starburst(this.palette(), ground, 7, 2.0D, 4.0D, 30, (x, z) -> this.groundY(level, x, z, ground.y));
      this.vfx().shockRing(this.palette(), ground, 0.5F, 8.0F, 10);
      this.vfx().pixels(this.position(), 24, 3.0F, this.palette());
      Component joined = Component.translatable("multiplayer.player.joined", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.YELLOW);
      this.vfx().hologram(this.position().add(0.0D, 3.0D, 0.0D), joined, 1.3F, -2013265920, 60);

      for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
         player.sendSystemMessage(joined);
      }

      for(Entity entity : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0D), (e) -> e != this)) {
         Vec3 push = entity.position().subtract(this.position()).normalize().scale(1.2D);
         entity.setDeltaMovement(push.x, 0.4D, push.z);
         entity.hurtMarked = true;
      }

   }

   private void popClones(ServerLevel level) {
      for(Entity303MinionEntity minion : this.minions) {
         if (minion.isClone() && minion.isAlive()) {
            minion.vanish(level);
         }
      }

      this.minions.removeIf((minionx) -> !minionx.isAlive() || minionx.isRemoved());
   }

   private void exposeClones(ServerLevel level, Player attacker) {
      if (!this.minions.stream().noneMatch((m) -> m.isClone() && m.isAlive())) {
         this.popClones(level);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.5F, 0.5F);
         attacker.displayClientMessage(Component.translatable("message.legendarybosses.entity_303.exposed").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}), true);
         if (this.currentMove == null || this.currentMove.weight > 0) {
            this.startStagger(25);
         }

      }
   }

   private void sendFakeMessage(LivingEntity target) {
      MutableComponent var10000;
      switch (this.random.nextInt(4)) {
         case 0:
            var10000 = Component.translatable("multiplayer.player.left", new Object[]{target.getDisplayName()}).withStyle(ChatFormatting.YELLOW);
            break;
         case 1:
            var10000 = Component.translatable("death.attack.mob", new Object[]{target.getDisplayName(), this.getDisplayName()});
            break;
         case 2:
            var10000 = Component.translatable("commands.message.display.incoming", new Object[]{this.getDisplayName(), Component.translatable("message.legendarybosses.entity_303.whisper." + this.random.nextInt(3))}).withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC});
            break;
         default:
            var10000 = Component.translatable("message.legendarybosses.entity_303.fake." + this.random.nextInt(4));
      }

      Component message = var10000;

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(message);
      }

   }

   public void die(DamageSource source) {
      Level _pm3 = this.level();
      if (_pm3 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != Entity303Entity.Move.DEATH) {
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
      this.currentMove = null;
      this.noPhysics = false;
      this.cinema(false);
      this.pendingPhase = null;
      this.clearFightLeftovers(level);
      this.startMove(Entity303Entity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.cinema(true);
         this.anim("death");
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 2.0F, 1.4F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.death_line").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }

         this.deathDialog = this.vfx().hologram(this.position().add(0.0D, 5.2D, 0.0D), this.notRespondingText(false), 1.4F, -299884512, 94);
      }

      if (k == 55 && this.deathDialog != null) {
         this.deathDialog.setText(this.notRespondingText(true));
      }

      if (k % 12 == 6) {
         this.vfx().errorStorm(this.position(), 3, 3.0D, this.palette());
      }

      if (k % 9 == 0) {
         this.vfx().pixels(this.position(), 6, 2.5F, this.palette());
      }

      Vec3 center = this.moveAnchor;
      double rise = Math.min(1.0D, (double)k / 30.0D) * 3.0D;
      double shake = 0.05D + (double)k * 0.002D;
      this.setPos(center.x + (this.random.nextDouble() - 0.5D) * shake, center.y + rise, center.z + (this.random.nextDouble() - 0.5D) * shake);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      int flickerEvery = Math.max(2, 10 - k / 10);
      this.setInvisible(k > 10 && k % flickerEvery == 0);
      level.sendParticles(this.random.nextBoolean() ? glitchMagenta(1.3F) : glitchBlack(1.3F), this.getX(), this.getY() + 1.0D, this.getZ(), 2 + k / 10, 0.4D, 0.8D, 0.4D, 0.0D);
      if (k % 3 == 0) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.5F, 0.5F + this.random.nextFloat() * 1.5F);
      }

      int line = (k - 20) / 14;
      if (k >= 20 && (k - 20) % 14 == 0 && line < CRASH_LINES.length) {
         Component text = Component.literal(CRASH_LINES[line]).withStyle(ChatFormatting.RED);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(text);
         }
      }

      if (k == 90) {
         this.deathClimax(level);
      }

      return false;
   }

   private Component notRespondingText(boolean closing) {
      MutableComponent text = Component.translatable("message.legendarybosses.entity_303.not_responding", new Object[]{this.getDisplayName()}).withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}).append(Component.literal("\n"));
      return closing ? text.append(Component.translatable("message.legendarybosses.entity_303.not_responding_closing").withStyle(ChatFormatting.RED)) : text.append(Component.translatable("message.legendarybosses.entity_303.not_responding_wait").withStyle(ChatFormatting.GRAY));
   }

   private void deathClimax(ServerLevel level) {
      this.setInvisible(false);
      this.pulse(3);
      Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.moveAnchor.y), this.getZ());
      this.vfx().starburst(this.palette(), ground, 12, 3.0D, 7.0D, 30, (x, z) -> this.groundY(level, x, z, ground.y));
      this.vfx().shockRing(this.palette(), ground, 1.0F, 24.0F, 14);
      this.vfx().pixels(this.position(), 60, 7.0F, this.palette());
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.0D);
      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 1.0D, 1.0D, 1.0D, 0.0D);
      this.glitchBurst(level, this.position(), 250);
      Component left = Component.translatable("multiplayer.player.left", new Object[]{this.getDisplayName()}).withStyle(ChatFormatting.YELLOW);
      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(left);
         player.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.defeated").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_entity_303");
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

   private void tickEffects(ServerLevel level) {
      if (!this.effects.isEmpty()) {
         for(Entity303Entity.Effect effect : new ArrayList<Entity303Entity.Effect>(this.effects)) {
            boolean done = effect.tick(level);
            ++effect.age;
            if (done) {
               effect.discard();
               this.effects.remove(effect);
            }
         }

      }
   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         this.clearFightLeftovers(serverLevel);
      }

      super.remove(reason);
   }

   private void clearFightLeftovers(ServerLevel level) {
      if (this.displayFx != null) {
         this.displayFx.clear();
      }

      this.laser = null;
      this.beamHalo = null;
      this.beamCore = null;
      this.deleteHologram = null;

      for(Entity303Entity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();

      for(Entity303MinionEntity minion : this.minions) {
         if (minion.isAlive()) {
            minion.vanish(level);
         }
      }

      this.minions.clear();
      if (this.thrownScythe != null) {
         this.thrownScythe.discard();
         this.thrownScythe = null;
         this.setItemSlot(EquipmentSlot.MAINHAND, heldScythe(this.getPhase() == Entity303Entity.Phase.INFERNO));
      }

   }

   private void onFireballReturned(Player player) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel level) {
         this.hurtUnguarded(this.damageSources().playerAttack(player), this.getMaxHealth() * 0.02F);
         player.displayClientMessage(Component.translatable("message.legendarybosses.entity_303.fireball_returned").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}), true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GHAST_HURT, SoundSource.HOSTILE, 1.5F, 0.6F);
         if (this.currentMove == null || this.currentMove.weight > 0) {
            this.startStagger(30);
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
      this.facePoint(target.position());
      this.getLookControl().setLookAt(target, 30.0F, 30.0F);
   }

   private void facePoint(Vec3 point) {
      float yaw = (float)(Math.toDegrees(Math.atan2(point.z - this.getZ(), point.x - this.getX())) - 90.0D);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   private void lungeAt(LivingEntity target, double speed) {
      Vec3 to = target.position().add(0.0D, 0.3D, 0.0D).subtract(this.position());
      double dist = to.length();
      if (!(dist < 2.2D)) {
         this.setDeltaMovement(to.normalize().scale(Math.min(speed, (dist - 1.8D) * 0.5D)));
         this.hasImpulse = true;
      }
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
      return this.level().getEntitiesOfClass(LivingEntity.class, area, this::canHarm);
   }

   private boolean canHarm(LivingEntity e) {
      return e != this && e.isAlive() && !e.isSpectator() && !(e instanceof Entity303Entity) && !(e instanceof Entity303MinionEntity);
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

   private void coneStrike(double range, double halfAngleDeg, float multiplier, double knockback, double lift) {
      Vec3 forward = this.forward();
      double minDot = Math.cos(Math.toRadians(halfAngleDeg));

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 2.5D, range))) {
         Vec3 to = horizontal(victim.position().subtract(this.position()));
         double dist = to.length();
         if (!(dist > range + (double)victim.getBbWidth() * 0.5D) && (!(dist > 0.8D) || !(to.normalize().dot(forward) < minDot)) && this.strike(victim, multiplier)) {
            this.knock(victim, dist > 0.001D ? to : forward, knockback, lift);
         }
      }

   }

   private void hookStrike(ServerLevel level, double range, double halfAngleDeg, float multiplier) {
      Vec3 forward = this.forward();
      double minDot = Math.cos(Math.toRadians(halfAngleDeg));

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 2.5D, range))) {
         Vec3 to = horizontal(victim.position().subtract(this.position()));
         double dist = to.length();
         if (!(dist > range + (double)victim.getBbWidth() * 0.5D) && (!(dist > 0.8D) || !(to.normalize().dot(forward) < minDot)) && this.strike(victim, multiplier) && dist > 1.5D) {
            Vec3 pull = to.normalize().scale(-Math.min(1.1D, dist * 0.3D));
            victim.setDeltaMovement(pull.x, 0.35D, pull.z);
            victim.hurtMarked = true;
            level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 15, 0.3D, 0.4D, 0.3D, 0.2D);
         }
      }

   }

   private void drawRing(ServerLevel level, Vec3 center, double radius, ParticleOptions particle, int points) {
      for(int i = 0; i < points; ++i) {
         double angle = (double)i * Math.PI * 2.0D / (double)points;
         level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + 0.15D, center.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   private void drawLine(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle, double spacing, double maxLength) {
      Vec3 delta = to.subtract(from);
      double length = Math.min(delta.length(), maxLength);
      if (!(length < 0.001D)) {
         Vec3 dir = delta.normalize();

         for(double d = 0.0D; d <= length; d += spacing) {
            Vec3 p = from.add(dir.scale(d));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }

      }
   }

   private boolean glitchTo(ServerLevel level, Vec3 dest) {
      Vec3 from = this.position();

      for(int dy : new int[]{0, 1, -1, 2}) {
         Vec3 candidate = dest.add(0.0D, (double)dy, 0.0D);
         if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(candidate))) {
            this.teleportTo(candidate.x, candidate.y, candidate.z);
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.glitchBurst(level, from, 25);
            this.glitchBurst(level, candidate, 15);
            this.vfx().pixels(from, 18, 3.0F, this.palette());
            this.vfx().pixels(candidate, 10, 1.5F, this.palette());
            this.vfx().scanline(this.palette(), candidate, 1.3F, 2.2F);
            level.playSound((Player)null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 0.5F);
            level.playSound((Player)null, candidate.x, candidate.y, candidate.z, (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.HOSTILE, 1.2F, 0.5F + this.random.nextFloat() * 0.5F);
            return true;
         }
      }

      return false;
   }

   private void glitchBurst(ServerLevel level, Vec3 at, int count) {
      level.sendParticles(glitchMagenta(1.4F), at.x, at.y + 1.0D, at.z, count, 0.35D, 0.8D, 0.35D, 0.0D);
      level.sendParticles(glitchBlack(1.4F), at.x, at.y + 1.0D, at.z, count / 2, 0.35D, 0.8D, 0.35D, 0.0D);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 1.0D, at.z, count / 3, 0.35D, 0.8D, 0.35D, 0.1D);
   }

   private void eyeFlash(ServerLevel level) {
      Vec3 eyes = this.getEyePosition().add(this.forward().scale(0.3D));
      level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F), eyes.x, eyes.y, eyes.z, 10, 0.15D, 0.05D, 0.15D, 0.0D);
      level.sendParticles(ParticleTypes.FLASH, eyes.x, eyes.y, eyes.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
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

   public void drawMinionSlash(Vec3 center, Vec3 toward) {
      if (this.level() instanceof ServerLevel) {
         this.vfx().slash(this.palette(), center, toward, 2.4D, 90.0D, -90.0D, 10.0D, 0.6F, 3);
      }

   }

   private Entity303Fx vfx() {
      if (this.vfx == null) {
         this.displayFx = new DisplayFx((ServerLevel)this.level());
         this.vfx = new Entity303Fx(this.displayFx, this.random);
      }

      return this.vfx;
   }

   private Entity303Fx.Palette palette() {
      Entity303Fx.Palette var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = Entity303Fx.Palette.RED;
            break;
         case VIRUS:
            var10000 = Entity303Fx.Palette.MAGENTA;
            break;
         case INFERNO:
            var10000 = Entity303Fx.Palette.ORANGE;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private Vec3 groundBelow(ServerLevel level) {
      return new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()) + 0.02D, this.getZ());
   }

   private DustParticleOptions phaseDust(float size) {
      Vector3f var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = new Vector3f(0.85F, 0.05F, 0.05F);
            break;
         case VIRUS:
            var10000 = new Vector3f(0.9F, 0.1F, 0.85F);
            break;
         case INFERNO:
            var10000 = new Vector3f(1.0F, 0.45F, 0.05F);
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      Vector3f color = var10000;
      return new DustParticleOptions(color, size);
   }

   private static DustParticleOptions glitchMagenta(float size) {
      return new DustParticleOptions(new Vector3f(0.95F, 0.1F, 0.85F), size);
   }

   private static DustParticleOptions glitchBlack(float size) {
      return new DustParticleOptions(new Vector3f(0.02F, 0.02F, 0.02F), size);
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity attacker = source.getEntity();
      if (attacker != this && !(attacker instanceof Entity303MinionEntity)) {
         boolean bypass = isUnstoppable(source);
         if ((this.currentMove == Entity303Entity.Move.DEATH || this.currentMove == Entity303Entity.Move.PHASE_SHIFT) && !bypass) {
            return false;
         } else if ((this.currentMove != Entity303Entity.Move.DELETE_WORLD || this.moveTick >= 100) && this.guardBlocks(source)) {
            return false;
         } else {
            if (this.currentMove == Entity303Entity.Move.DELETE_WORLD && this.moveTick < 100 && attacker instanceof LivingEntity && !bypass) {
               this.countInterruptHit();
            } else if (attacker instanceof Player) {
               Player _pm4 = (Player)attacker;
               if (!bypass) {
                  Level _pm5 = this.level();
                  if (_pm5 instanceof ServerLevel) {
                     ServerLevel serverLevel = (ServerLevel)_pm5;
                     this.exposeClones(serverLevel, _pm4);
                  }
               }
            }

            Player var10000;
            label69: {
               if (this.currentMove == Entity303Entity.Move.STAGGER && !this.executedThisStagger && this.moveTick >= 2 && !bypass && source.is(DamageTypes.PLAYER_ATTACK) && attacker instanceof Player) {
                  Player player = (Player)attacker;
                  if (source.getDirectEntity() == player) {
                     var10000 = player;
                     break label69;
                  }
               }

               var10000 = null;
            }

            Player finisher = var10000;
            if (this.currentMove == Entity303Entity.Move.DELETE_WORLD) {
               amount *= 0.5F;
            } else if (finisher != null) {
               amount = Math.max(amount * 1.5F, Math.min(amount * 3.0F, this.getMaxHealth() * 0.05F));
            } else if (this.currentMove == Entity303Entity.Move.STAGGER || this.currentMove == Entity303Entity.Move.EXECUTION) {
               amount *= 1.5F;
            }

            boolean hurt = super.hurt(source, amount);
            if (hurt && finisher != null) {
               Level var8 = this.level();
               if (var8 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var8;
                  this.startExecution(serverLevel, finisher);
               }
            }

            return hurt;
         }
      } else {
         return false;
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.2D, 0.2D, 0.2D, 0.3D);
      level.sendParticles(glitchMagenta(0.9F), at.x, at.y, at.z, 3, 0.15D, 0.15D, 0.15D, 0.0D);
      if (extras) {
         level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 3, 0.1D, 0.1D, 0.1D, 0.03D);
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.8F, 1.3F + this.random.nextFloat() * 0.3F);
      }

   }

   protected boolean isReturnedShot(Entity direct) {
      return direct instanceof Entity303Entity.Entity303Fireball;
   }

   protected boolean isDisplacingPlayers() {
      return this.currentMove == Entity303Entity.Move.LAVA_GEYSER || this.currentMove == Entity303Entity.Move.REAP_COMBO;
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
      Level _pm6 = this.level();
      if (_pm6 instanceof ServerLevel level) {
         this.anim("cast");
         LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
         if (bolt != null) {
            bolt.moveTo(target.getX(), target.getY(), target.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
         }

         target.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.no_fly." + this.random.nextInt(3)));
         if (target.getAbilities().flying) {
            target.getAbilities().flying = false;
            target.onUpdateAbilities();
         }

         this.strike(target, 0.4F);
         target.setDeltaMovement(target.getDeltaMovement().x * 0.3D, -1.4D, target.getDeltaMovement().z * 0.3D);
         target.hurtMarked = true;
         target.fallDistance = 0.0F;
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.GROUNDED.get(), Integer.MAX_VALUE, 0));
         target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
      }
   }

   private void punishInfinityGear(ServerPlayer target) {
      Level sound = this.level();
      if (sound instanceof ServerLevel level) {
         this.anim("cast");
         SoundEvent var4 = (SoundEvent)SoundEvents.NOTE_BLOCK_BIT.value();
         level.playSound((Player)null, target.blockPosition(), var4, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.sendParticles(glitchMagenta(1.4F), target.getX(), target.getY() + 1.0D, target.getZ(), 30, 0.4D, 0.6D, 0.4D, 0.0D);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.entity_303.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
   }

   private final class CorruptTile extends Entity303Entity.Effect {
      private final BlockPos tile;
      private final int warn;
      private final int life;

      CorruptTile(BlockPos tile, int warn, int life) {
         this.tile = tile;
         this.warn = warn;
         this.life = life;
      }

      boolean tick(ServerLevel level) {
         double top = (double)this.tile.getY() + 1.0D;
         if (this.age < this.warn) {
            return false;
         } else {
            if (this.age == this.warn) {
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, (double)this.tile.getX() + 0.5D, top + 0.2D, (double)this.tile.getZ() + 0.5D, 3, 0.3D, 0.1D, 0.3D, 0.05D);
            }

            if (this.age % 10 == 0) {
               AABB onTop = new AABB((double)this.tile.getX(), top - 0.1D, (double)this.tile.getZ(), (double)this.tile.getX() + 1.0D, top + 0.6D, (double)this.tile.getZ() + 1.0D);

               for(LivingEntity victim : Entity303Entity.this.victims(onTop)) {
                  Entity303Entity.this.strike(victim, 0.25F);
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                  victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0));
                  level.sendParticles(Entity303Entity.glitchMagenta(1.2F), victim.getX(), victim.getY() + 0.3D, victim.getZ(), 6, 0.3D, 0.2D, 0.3D, 0.0D);
               }
            }

            return this.age >= this.warn + this.life;
         }
      }
   }

   private final class DebugScan extends Entity303Entity.Effect {
      private final Vec3 center;
      private final Set<Integer> scanned = new HashSet();
      private double radius;

      DebugScan(Vec3 center) {
         this.center = center;
      }

      boolean tick(ServerLevel level) {
         this.radius = Math.min(48.0D, this.radius + 1.2D);

         for(LivingEntity victim : Entity303Entity.this.inRange(this.center, this.radius)) {
            if (this.scanned.add(victim.getId())) {
               Entity303Entity.this.debugEntity(level, victim);
            }
         }

         return this.radius >= 48.0D;
      }
   }

   private final class DrainArrival extends Entity303Entity.Effect {
      private final float amount;

      DrainArrival(float amount) {
         this.amount = amount;
      }

      boolean tick(ServerLevel level) {
      double var1;   // GROID: the decompiler left out its declaration
         if (this.age < 10) {
            return false;
         } else {
            Entity303Entity.this.absorbDrain(level, this.amount);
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

   private static final class Entity303Fireball extends LargeFireball {
      private final Entity303Entity boss;

      Entity303Fireball(Entity303Entity boss, Level level) {
         super(EntityType.FIREBALL, level);
         this.boss = boss;
         this.setOwner(boss);
      }

      void launch(Vec3 from, Vec3 dir) {
         this.moveTo(from.x, from.y, from.z, this.boss.getYRot(), this.boss.getXRot());
         this.setDeltaMovement(dir.scale(0.5D));
         this.xPower = dir.x * 0.1D;
         this.yPower = dir.y * 0.1D;
         this.zPower = dir.z * 0.1D;
      }

      protected void onHit(HitResult result) {
         if (!this.level().isClientSide) {
            if (result.getType() == Type.ENTITY) {
               this.onHitEntity((EntityHitResult)result);
            }

            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.6F, false, ExplosionInteraction.NONE);
            Entity var3 = this.getOwner();
            if (var3 instanceof Player) {
               Player player = (Player)var3;
               if (this.boss.isAlive() && this.boss.distanceToSqr(this) < 20.25D) {
                  this.boss.onFireballReturned(player);
               }
            }

            this.discard();
         }
      }

      public boolean shouldBeSaved() {
         return false;
      }
   }

   private static final class HomingSkull extends WitherSkull {
      private static final int HOMING_TICKS = 30;
      private static final double MAX_TURN = Math.toRadians(7.0D);
      private final LivingEntity target;

      HomingSkull(Entity303Entity owner, Level level, LivingEntity target) {
         super(EntityType.WITHER_SKULL, level);
         this.target = target;
         this.setOwner(owner);
      }

      void launch(Vec3 from, Vec3 dir) {
         this.moveTo(from.x, from.y, from.z, 0.0F, 0.0F);
         this.setDeltaMovement(dir.scale(0.9D));
         this.setPower(dir);
      }

      private void setPower(Vec3 dir) {
         this.xPower = dir.x * 0.09D;
         this.yPower = dir.y * 0.09D;
         this.zPower = dir.z * 0.09D;
      }

      public void tick() {
         super.tick();
         if (!this.level().isClientSide && this.tickCount <= 30 && this.target != null && this.target.isAlive()) {
            Vec3 velocity = this.getDeltaMovement();
            if (!(velocity.lengthSqr() < 1.0E-4D)) {
               Vec3 current = velocity.normalize();
               Vec3 desired = this.target.position().add(0.0D, (double)this.target.getBbHeight() * 0.5D, 0.0D).subtract(this.position()).normalize();
               double angle = Math.acos(Mth.clamp(current.dot(desired), -1.0D, 1.0D));
               Vec3 dir = angle <= MAX_TURN ? desired : current.scale(Math.sin(angle - MAX_TURN)).add(desired.scale(Math.sin(MAX_TURN))).normalize();
               this.setDeltaMovement(dir.scale(velocity.length()));
               this.setPower(dir);
            }
         }
      }

      protected void onHit(HitResult result) {
         if (!this.level().isClientSide) {
            if (result.getType() == Type.ENTITY) {
               this.onHitEntity((EntityHitResult)result);
            }

            this.level().explode(this, this.getX(), this.getY(), this.getZ(), this.isDangerous() ? 1.8F : 1.2F, false, ExplosionInteraction.NONE);
            this.discard();
         }
      }

      public boolean shouldBeSaved() {
         return false;
      }
   }

   private final class HoverGoal extends Goal {
      private int orbitDir = 1;
      private int flipTimer;
      private double orbitAngle;

      HoverGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = Entity303Entity.this.getTarget();
         return target != null && target.isAlive() && Entity303Entity.this.currentMove == null && !Entity303Entity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void start() {
         LivingEntity target = Entity303Entity.this.getTarget();
         if (target != null) {
            Vec3 from = Entity303Entity.this.position().subtract(target.position());
            this.orbitAngle = Math.atan2(from.z, from.x);
         }

      }

      public void stop() {
         Entity303Entity.this.getNavigation().stop();
      }

      public void tick() {
         LivingEntity target = Entity303Entity.this.getTarget();
         if (target != null) {
            Entity303Entity.this.getNavigation().stop();
            Entity303Entity.this.turnToward(target, 30.0F);
            if (--this.flipTimer <= 0) {
               this.orbitDir = -this.orbitDir;
               this.flipTimer = 40 + Entity303Entity.this.random.nextInt(60);
            }

            Vec3 dest;
            if (!((double)Entity303Entity.this.distanceTo(target) > 16.0D) && Entity303Entity.this.hasLineOfSight(target)) {
               double radius = Entity303Entity.this.getPhase() == Entity303Entity.Phase.INFERNO ? 5.0D : 6.0D;
               this.orbitAngle += (double)this.orbitDir * 0.035D;
               dest = target.position().add(Math.cos(this.orbitAngle) * radius, 0.0D, Math.sin(this.orbitAngle) * radius);
            } else {
               Vec3 toBoss = Entity303Entity.horizontal(Entity303Entity.this.position().subtract(target.position()));
               dest = target.position().add(toBoss.lengthSqr() < 1.0E-4D ? Vec3.ZERO : toBoss.normalize().scale(3.0D));
               this.orbitAngle = Math.atan2(toBoss.z, toBoss.x);
            }

            double hoverY = Entity303Entity.this.groundY(Entity303Entity.this.serverLevel(), dest.x, dest.z, target.getY()) + 1.7D + Math.sin((double)Entity303Entity.this.tickCount * 0.07D) * 0.25D;
            Entity303Entity.this.steerTowards(new Vec3(dest.x, hoverY, dest.z), 0.42D, 0.25D);
         }
      }
   }

   private final class MagmaGeyser extends Entity303Entity.Effect {
      private final Vec3 at;

      MagmaGeyser(Vec3 at) {
         this.at = at;
      }

      boolean tick(ServerLevel level) {
         if (this.age == 0) {
            level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.6F);
            level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.LAVA_POP, SoundSource.HOSTILE, 2.0F, 0.6F);
            level.sendParticles(ParticleTypes.LAVA, this.at.x, this.at.y + 0.5D, this.at.z, 20, 0.6D, 0.4D, 0.6D, 0.0D);
            level.sendParticles(ParticleTypes.FLAME, this.at.x, this.at.y + 1.5D, this.at.z, 60, 0.5D, 1.5D, 0.5D, 0.08D);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), this.at.x, this.at.y + 0.5D, this.at.z, 30, 0.6D, 0.3D, 0.6D, 0.2D);

            for(LivingEntity victim : Entity303Entity.this.victims(AABB.ofSize(this.at.add(0.0D, 2.0D, 0.0D), 3.6D, 5.0D, 3.6D))) {
               if (!(Math.hypot(victim.getX() - this.at.x, victim.getZ() - this.at.z) > 1.8D) && Entity303Entity.this.strike(victim, 1.0F)) {
                  victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3D, 1.15D, victim.getDeltaMovement().z * 0.3D);
                  victim.hurtMarked = true;
                  victim.setSecondsOnFire(5);
               }
            }
         }

         if (this.age <= 18 && this.age % 2 == 0) {
            level.sendParticles(ParticleTypes.FLAME, this.at.x, this.at.y + 3.0D, this.at.z, 4, 0.5D, 0.3D, 0.5D, 0.03D);
         }

         return this.age >= 27;
      }
   }

   private static enum Move {
      REAP_COMBO(0, 0.0D, 5.5D, 30, 10, (String)null),
      GLITCH_BLINK(0, 14.0D, 64.0D, 60, 12, (String)null),
      PHANTOM_SCYTHES(0, 4.0D, 30.0D, 170, 6, "phantom_scythes"),
      HELLFIRE(0, 7.0D, 34.0D, 140, 6, "hellfire"),
      DATA_BEAM(0, 6.0D, 32.0D, 220, 6, "data_beam"),
      LIGHTNING_MARK(0, 0.0D, 30.0D, 200, 5, "lightning_mark"),
      CLONE_SWARM(1, 0.0D, 40.0D, 520, 4, "clone_swarm"),
      MINI_303(1, 0.0D, 40.0D, 420, 4, "mini_303"),
      CODE_RIFT(1, 3.0D, 24.0D, 160, 5, "code_rift"),
      CORRUPTION(1, 0.0D, 20.0D, 300, 4, "corruption"),
      SCYTHE_THROW(2, 4.0D, 26.0D, 130, 6, "scythe_throw"),
      LAVA_GEYSER(2, 0.0D, 28.0D, 220, 5, "lava_geyser"),
      SKULL_BARRAGE(2, 6.0D, 36.0D, 260, 4, "skull_barrage"),
      DELETE_WORLD(2, 0.0D, 40.0D, 900, 3, "delete_world"),
      REAPER_DESCENT(2, 0.0D, 30.0D, 720, 4, "reaper_descent"),
      STAGGER(0, 0.0D, 0.0D, 0, 0, (String)null),
      EXECUTION(0, 0.0D, 0.0D, 0, 0, (String)null),
      PHASE_SHIFT(0, 0.0D, 0.0D, 0, 0, (String)null),
      DEATH(0, 0.0D, 0.0D, 0, 0, (String)null);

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
         return this == STAGGER || this == EXECUTION || this == PHASE_SHIFT || this == DEATH || this == DELETE_WORLD;
      }

      // $FF: synthetic method
      private static Entity303Entity.Move[] $values() {
         return new Entity303Entity.Move[]{REAP_COMBO, GLITCH_BLINK, PHANTOM_SCYTHES, HELLFIRE, DATA_BEAM, LIGHTNING_MARK, CLONE_SWARM, MINI_303, CODE_RIFT, CORRUPTION, SCYTHE_THROW, LAVA_GEYSER, SKULL_BARRAGE, DELETE_WORLD, REAPER_DESCENT, STAGGER, EXECUTION, PHASE_SHIFT, DEATH};
      }
   }

   private final class PhantomScythe extends Entity303Entity.Effect {
      private static final int ORBIT = 0;
      private static final int FLY = 1;
      private static final int STUCK = 2;
      private static final int FUSE = 18;
      private final Vec3 anchor;
      private final double baseAngle;
      private final DisplayFx.Handle blade;
      private final Set<Integer> hit = new HashSet();
      private int mode = 0;
      private Vec3 pos;
      private Vec3 vel = Vec3.ZERO;
      private float spin;
      private int flyAge;
      private int stuckAge;
      private boolean dissolved;

      PhantomScythe(Vec3 anchor, double baseAngle) {
         this.anchor = anchor;
         this.baseAngle = baseAngle;
         this.pos = anchor.add(0.0D, 2.3D, 0.0D);
         Entity303Entity.this.vfx();
         this.blade = Entity303Entity.this.displayFx.item(Entity303Entity.heldScythe(Entity303Entity.this.getPhase() == Entity303Entity.Phase.INFERNO), anchor, DisplayFx.Pose.at(DisplayFx.vec(this.pos.subtract(anchor)), new Quaternionf(), 0.0F)).forever();
      }

      boolean orbiting() {
         return this.mode == 0 && !this.dissolved;
      }

      void launch(LivingEntity target) {
         if (this.mode == 0) {
            Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.4D, 0.0D);
            double flight = aim.distanceTo(this.pos) / 1.25D;
            aim = aim.add(Entity303Entity.this.targetVelocity.x * flight, 0.0D, Entity303Entity.this.targetVelocity.z * flight);
            this.vel = aim.subtract(this.pos).normalize().scale(1.25D);
            this.mode = 1;
            Entity303Entity.this.level().playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.2F, 0.7F);
         }
      }

      void dissolve() {
         this.dissolved = true;
      }

      private void poseFlat(float spinDeg, float scale) {
         this.blade.moveNow(DisplayFx.Pose.at(DisplayFx.vec(this.pos.subtract(this.anchor)), DisplayFx.flatSpin(spinDeg), scale), 1);
      }

      private void pose(Vec3 facing, float spinDeg, float scale) {
         Quaternionf rot = DisplayFx.lookAlong(DisplayFx.vec(facing)).rotateZ((float)Math.toRadians((double)spinDeg));
         this.blade.moveNow(DisplayFx.Pose.at(DisplayFx.vec(this.pos.subtract(this.anchor)), rot, scale), 1);
      }

      boolean tick(ServerLevel level) {
         if (this.dissolved) {
            Entity303Entity.this.vfx().pixels(this.pos.subtract(0.0D, 0.9D, 0.0D), 10, 1.5F, Entity303Entity.this.palette());
            return true;
         } else {
            switch (this.mode) {
               case 0:
                  double a = this.baseAngle + (double)this.age * 0.1D;
                  Vec3 radial = new Vec3(Math.cos(a), 0.0D, Math.sin(a));
                  this.pos = Entity303Entity.this.position().add(radial.scale(2.4D)).add(0.0D, 2.4D + Math.sin((double)this.age * 0.25D + this.baseAngle) * 0.25D, 0.0D);
                  this.spin += 30.0F;
                  this.poseFlat(this.spin, Math.min(1.0F, (float)this.age / 5.0F) * 1.4F);
                  if (this.age % 3 == 0) {
                     level.sendParticles(Entity303Entity.this.phaseDust(1.0F), this.pos.x, this.pos.y, this.pos.z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
                  }

                  if (this.age > 200) {
                     this.dissolved = true;
                  }
                  break;
               case 1:
                  ++this.flyAge;
                  Vec3 next = this.pos.add(this.vel);
                  HitResult wall = level.clip(new ClipContext(this.pos, next, Block.COLLIDER, Fluid.NONE, Entity303Entity.this));
                  if (wall.getType() == Type.MISS && this.flyAge <= 40) {
                     Vec3 previous = this.pos;
                     this.pos = next;
                     this.spin += 55.0F;
                     this.poseFlat(this.spin, 1.4F);
                     level.sendParticles(Entity303Entity.this.phaseDust(1.2F), this.pos.x, this.pos.y, this.pos.z, 2, 0.15D, 0.15D, 0.15D, 0.0D);

                     for(LivingEntity victim : Entity303Entity.this.victims((new AABB(previous, this.pos)).inflate(1.1D))) {
                        if (this.hit.add(victim.getId()) && Entity303Entity.this.strike(victim, 0.55F)) {
                           Entity303Entity.this.knock(victim, this.vel, 0.5D, 0.25D);
                        }
                     }
                     break;
                  }

                  this.pos = wall.getType() != Type.MISS ? wall.getLocation() : next;
                  this.stick(level);
                  return false;
               default:
                  ++this.stuckAge;
                  if (this.stuckAge % 4 == 0) {
                     level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.pos.x, this.pos.y + 0.3D, this.pos.z, 3, 0.3D, 0.2D, 0.3D, 0.05D);
                  }

                  if (this.stuckAge >= 18) {
                     this.detonate(level);
                     return true;
                  }
            }

            return false;
         }
      }

      private void stick(ServerLevel level) {
         this.mode = 2;
         Vec3 flat = new Vec3(this.vel.x, 0.0D, this.vel.z);
         Vec3 facing = flat.lengthSqr() < 1.0E-4D ? Entity303Entity.this.forward() : flat.normalize();
         double floor = Entity303Entity.this.groundY(level, this.pos.x, this.pos.z, this.pos.y + 0.5D);
         this.pos = new Vec3(this.pos.x, Math.max(floor + 0.45D, Math.min(this.pos.y, floor + 0.9D)), this.pos.z);
         this.pose(facing, 200.0F, 1.4F);
         Vec3 ground = new Vec3(this.pos.x, floor, this.pos.z);
         Entity303Entity.this.vfx().starburst(Entity303Entity.this.palette(), ground, 5, 1.2D, 2.4D, 26, (x, z) -> Entity303Entity.this.groundY(level, x, z, floor));
         level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.4F, 0.6F);
         level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
      }

      private void detonate(ServerLevel level) {
         double floor = Entity303Entity.this.groundY(level, this.pos.x, this.pos.z, this.pos.y + 0.5D);
         Vec3 ground = new Vec3(this.pos.x, floor, this.pos.z);
         Entity303Entity.this.vfx().shockRing(Entity303Entity.this.palette(), ground, 0.3F, 3.0F, 6);
         Entity303Entity.this.vfx().pixels(this.pos.subtract(0.0D, 0.8D, 0.0D), 18, 3.0F, Entity303Entity.this.palette());
         level.sendParticles(ParticleTypes.EXPLOSION, this.pos.x, this.pos.y, this.pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 1.3F);

         for(LivingEntity victim : Entity303Entity.this.victims(AABB.ofSize(ground.add(0.0D, 1.0D, 0.0D), 5.4D, 4.0D, 5.4D))) {
            Vec3 away = Entity303Entity.horizontal(victim.position().subtract(ground));
            if (away.length() <= 2.6D && Entity303Entity.this.strike(victim, 0.8F)) {
               Entity303Entity.this.knock(victim, away.lengthSqr() < 1.0E-4D ? Entity303Entity.this.forward() : away, 0.8D, 0.6D);
            }
         }

      }

      void discard() {
         this.blade.kill();
      }
   }

   public static enum Phase {
      BASE,
      VIRUS,
      INFERNO;

      // $FF: synthetic method
      private static Entity303Entity.Phase[] $values() {
         return new Entity303Entity.Phase[]{BASE, VIRUS, INFERNO};
      }
   }

   private final class SpikeStrike extends Entity303Entity.Effect {
      private final Vec3 at;
      private final int delay;
      private final double radius;
      private final float multiplier;

      SpikeStrike(Vec3 at, int delay, double radius, float multiplier) {
         this.at = at;
         this.delay = delay;
         this.radius = radius;
         this.multiplier = multiplier;
      }

      boolean tick(ServerLevel level) {
         if (this.age < this.delay) {
            return false;
         } else {
            level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.HOSTILE, 1.0F, 0.6F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACK_CONCRETE.defaultBlockState()), this.at.x, this.at.y + 0.3D, this.at.z, 8, 0.25D, 0.2D, 0.25D, 0.1D);

            for(LivingEntity victim : Entity303Entity.this.victims(new AABB(this.at.x - this.radius, this.at.y - 0.5D, this.at.z - this.radius, this.at.x + this.radius, this.at.y + 2.5D, this.at.z + this.radius))) {
               if (Math.hypot(victim.getX() - this.at.x, victim.getZ() - this.at.z) <= this.radius && Entity303Entity.this.strike(victim, this.multiplier)) {
                  victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3D, 0.9D, victim.getDeltaMovement().z * 0.3D);
                  victim.hurtMarked = true;
               }
            }

            return true;
         }
      }
   }
}
