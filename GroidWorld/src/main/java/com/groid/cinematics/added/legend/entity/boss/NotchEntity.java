package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.fx.DisplayFx;
import com.groid.cinematics.added.legend.entity.fx.NotchFx;
import com.groid.cinematics.added.legend.event.CreationBlocks;
import com.groid.cinematics.added.legend.LbEffects;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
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

public class NotchEntity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(NotchEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(NotchEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(NotchEntity.class, EntityDataSerializers.BOOLEAN);
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_notch_slayer");
   private static final float ARCHITECT_HEALTH_FRACTION = 0.66F;
   private static final float CREATIVE_HEALTH_FRACTION = 0.33F;
   private static final float PROJECTILE_BLOCK_CHANCE = 0.35F;
   private static final int HOVER_HEIGHT = 2;
   private static final int HOTBAR_SHOT_INTERVAL = 50;
   private static final int HOTBAR_PERIOD = 160;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.82F, 0.25F), 1.4F);
   private static final DustParticleOptions RED_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.05F), 1.2F);
   private static final BlockState[] HOTBAR = new BlockState[]{Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.TNT.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.DIAMOND_BLOCK.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState()};
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.notch.idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.notch.walk");
   private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.notch.run");
   private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.notch.fly");
   private static final RawAnimation HOTBAR_IDLE = RawAnimation.begin().thenLoop("animation.notch.hotbar_idle");
   private static final RawAnimation HOTBAR_FAST = RawAnimation.begin().thenLoop("animation.notch.hotbar_fast");
   private static final RawAnimation GUARD = RawAnimation.begin().thenLoop("animation.notch.guard");
   private static final String[] ACTION_ANIMS = new String[]{"slash_1", "slash_2", "slash_3", "air_slam", "slam", "leap", "surf", "place", "command", "sweep", "raise", "channel", "conduct", "pick", "genesis", "intro", "phase", "death", "broken", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"raise", "channel", "conduct", "leap", "surf", "broken", "executed"};
   private final EnumMap<NotchEntity.Move, Integer> moveCooldowns = new EnumMap(NotchEntity.Move.class);
   private NotchEntity.Move currentMove;
   private NotchEntity.Move lastMove;
   private NotchEntity.Move chainNext;
   private final CombatFlow flow = new CombatFlow();
   private static final int DOOM_BUILD = 22;
   private static final int DOOM_VOLLEYS = 4;
   private static final int DOOM_VOLLEY_GAP = 18;
   private static final int DOOM_FLIGHT = 12;
   private static final int DOOM_FUSE = 10;
   private static final double DOOM_TOWER_RADIUS = 11.0D;
   private static final double DOOM_BLAST_RADIUS = 2.6D;
   private static final int DOOM_IMPACT = 24;
   private static final double DOOM_FINALE_RADIUS = 3.5D;
   private final LegendExecution execution = new LegendExecution(this, LegendExecution.Tier.NOTCH);
   private int moveTick;
   private LivingEntity moveTarget;
   private Vec3 moveAnchor;
   private Vec3 moveDest;
   private Vec3 moveDir;
   private int recoveryTicks = 40;
   private NotchEntity.Phase pendingPhase;
   private float cinemaYaw;
   private int pulseSeq;
   private int hotbarShotTimer = 50;
   private int creativeShieldTicks;
   private int stuckTicks;
   private final List<NotchEntity.Effect> effects = new ArrayList();
   private final List<BlockPos> moveBlocks = new ArrayList();
   private final List<Vec3> moveSpots = new ArrayList();
   private DisplayFx fx;
   private NotchFx nfx;
   private boolean playedEntrance;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private static final int DEATH_CLIMAX_TICK = 150;
   private boolean finishingDeath;
   private DamageSource deathSource;
   private Player deathKiller;
   private static final int CREATIVE_SHIELD_TICKS = 1200;

   private static CombatFlow.Role role(NotchEntity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case PICK_COMBO:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case BLOCK_SURF:
            case PICK_BLOCK:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case GENESIS_SLAM:
               var10000 = CombatFlow.Role.STRIKE;
               break;
            case PILLAR_WAVE:
            case BUILD_CAGE:
            case HOTBAR_VOLLEY:
            case PISTON_CRUSH:
            case TNT_CANNON:
            case DISPENSERS:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case IRON_GOLEM:
            case FILL:
            case ANVIL_RAIN:
            case GENESIS:
            case WORLD_REGEN:
            case DOOMSDAY:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   public NotchEntity(EntityType<? extends NotchEntity> type, Level level) {
      super(type, level);
      this.setBossBarColor(BossBarColor.YELLOW);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 4000.0D).add(Attributes.ATTACK_DAMAGE, 24.0D).add(Attributes.MOVEMENT_SPEED, 0.36D).add(Attributes.ARMOR, 60.0D).add(Attributes.ARMOR_TOUGHNESS, 8.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, NotchEntity.Phase.CREATOR.ordinal());
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new NotchEntity.ApproachGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
         public boolean canUse() {
            return NotchEntity.this.getTarget() == null && !NotchEntity.this.isNoGravity() && super.canUse();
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

      this.startMove(NotchEntity.Move.valueOf(name), this.getTarget());
   }

   public void directorPhase(NotchEntity.Phase phase) {
      this.setPhase(phase);
      this.setNoGravity(phase == NotchEntity.Phase.CREATIVE);
      if (phase == NotchEntity.Phase.CREATIVE) {
         this.setPos(this.getX(), this.getY() + 2.0D, this.getZ());
      }

   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return NotchEntity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case CREATOR:
            var10000 = 0.66F;
            break;
         case ARCHITECT:
            var10000 = 0.33F;
            break;
         case CREATIVE:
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
      return this.currentMove == NotchEntity.Move.DEATH;
   }

   protected ParticleOptions departureParticle() {
      return ParticleTypes.END_ROD;
   }

   protected LegendBoss.Departure departureStyle() {
      return LegendBoss.Departure.ASCEND;
   }

   protected String departureAnim() {
      return "raise";
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public NotchEntity.Phase getPhase() {
      return NotchEntity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, NotchEntity.Phase.values().length - 1)];
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
   }

   public int flashColor() {
      return 16770976;
   }

   private void pulse(int kind) {
      ++this.pulseSeq;
      this.entityData.set(DATA_PULSE, this.pulseSeq * 4 + kind);
   }

   private void cinema(boolean on) {
      this.entityData.set(DATA_CINEMA, on);
   }

   private void setPhase(NotchEntity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
      BossEvent.BossBarColor var10001;
      switch (phase) {
         case CREATOR:
            var10001 = BossBarColor.YELLOW;
            break;
         case ARCHITECT:
            var10001 = BossBarColor.RED;
            break;
         case CREATIVE:
            var10001 = BossBarColor.WHITE;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.setBossBarColor(var10001);
      this.refreshBossBarName();
   }

   private void refreshBossBarName() {
      if (this.getPhase() != NotchEntity.Phase.CREATIVE) {
         this.setBossBarName(this.getDisplayName());
      } else {
         MutableComponent name = this.getDisplayName().copy().append(Component.literal(" [Creative]").withStyle(ChatFormatting.GOLD));
         if (this.creativeShieldTicks > 0) {
            name.append(" ").append(Component.translatable("bossbar.legendarybosses.notch.invulnerable", new Object[]{Mth.ceil((float)this.creativeShieldTicks / 20.0F)}).withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.BOLD}));
         }

         this.setBossBarName(name);
      }
   }

   private boolean creative() {
      return this.getPhase() == NotchEntity.Phase.CREATIVE;
   }

   private boolean architectOrLater() {
      return this.getPhase() != NotchEntity.Phase.CREATOR;
   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.NOTCH;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("NotchPhase", this.getPhase().ordinal());
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
      tag.putInt("CreativeShield", this.creativeShieldTicks);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("NotchPhase")) {
         this.setPhase(NotchEntity.Phase.values()[Mth.clamp(tag.getInt("NotchPhase"), 0, NotchEntity.Phase.values().length - 1)]);
      }

      this.playedEntrance = tag.getBoolean("PlayedEntrance");
      this.creativeShieldTicks = tag.getInt("CreativeShield");
      this.refreshBossBarName();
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
      controllers.add(new AnimationController[]{new AnimationController(this, "hotbar", 20, (state) -> state.setAndContinue(this.getPhase() == NotchEntity.Phase.CREATIVE ? HOTBAR_FAST : HOTBAR_IDLE))});
      ActionController<NotchEntity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.notch." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", GUARD, this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<NotchEntity> state) {
      if (this.isNoGravity() && !this.onGround()) {
         return state.setAndContinue(FLY);
      } else if (!state.isMoving()) {
         return state.setAndContinue(IDLE);
      } else {
         double speed = this.getDeltaMovement().horizontalDistance();
         return state.setAndContinue(speed > 0.22D ? RUN : WALK);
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

   private NotchFx nfx() {
      if (this.nfx == null) {
         this.nfx = new NotchFx(this.vfx(), this.random);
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
               this.startMove(NotchEntity.Move.INTRO, this.getTarget());
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            if (this.currentMove == null) {
               boolean shouldFly = this.creative();
               if (this.isNoGravity() != shouldFly) {
                  this.setNoGravity(shouldFly);
               }

               if (this.isInvisible() && !this.hasEffect(MobEffects.INVISIBILITY)) {
                  this.setInvisible(false);
               }
            }

            this.vfx().tick();
            this.tickEffects(serverLevel);
            this.tickCreativeShield(serverLevel);
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
            if (this.flightAbilityCooldown > 0) {
               --this.flightAbilityCooldown;
            }

            if (this.gearAbilityCooldown > 0) {
               --this.gearAbilityCooldown;
            }

            this.checkPhaseThresholds();
            this.tickHotbarPassive(serverLevel);
            this.tickStuckWatch(serverLevel, target);
            if (this.currentMove != null) {
               this.tickCurrentMove(serverLevel);
            } else if (!this.directorHold && target != null && target.isAlive() && --this.recoveryTicks <= 0) {
               this.chooseMove(target);
            }

            if (!this.isInvisible() && this.tickCount % 5 == 0) {
               serverLevel.sendParticles(GOLD_DUST, this.getX(), this.getY() + 0.8D + this.random.nextDouble() * 0.9D, this.getZ(), 1, 0.35D, 0.4D, 0.35D, 0.0D);
               if (this.creative()) {
                  serverLevel.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.7D, 0.5D, 0.7D, 0.02D);
               } else if (this.getPhase() == NotchEntity.Phase.ARCHITECT) {
                  serverLevel.sendParticles(RED_DUST, this.getX(), this.getY() + 0.8D, this.getZ(), 1, 0.9D, 0.2D, 0.9D, 0.0D);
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

   private void tickHotbarPassive(ServerLevel level) {
      if (this.creative() && (this.currentMove == null || !this.currentMove.setPiece())) {
         if (--this.hotbarShotTimer <= 0) {
            this.hotbarShotTimer = 50;

            for(ServerPlayer player : this.getBossBarPlayers()) {
               if (!player.isCreative() && !player.isSpectator() && player.distanceTo(this) < 28.0F) {
                  int slot = this.random.nextInt(HOTBAR.length);
                  this.launchHotbarBlock(level, slot, player, 10, false);
               }
            }

         }
      }
   }

   private void chooseMove(LivingEntity target) {
      double dist = (double)this.distanceTo(target);
      NotchEntity.Phase phase = this.getPhase();
      List<NotchEntity.Move> candidates = new ArrayList();
      int totalWeight = 0;

      for(NotchEntity.Move move : NotchEntity.Move.values()) {
         if (move.weight > 0 && phase.ordinal() >= move.minPhase && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange) && (move != NotchEntity.Move.HOTBAR_VOLLEY && move != NotchEntity.Move.PICK_BLOCK && move != NotchEntity.Move.TNT_CANNON || this.hasLineOfSight(target))) {
            candidates.add(move);
            totalWeight += move.weight;
         }
      }

      if (candidates.size() > 1 && candidates.remove(this.lastMove)) {
         totalWeight -= this.lastMove.weight;
      }

      if (candidates.isEmpty()) {
         this.recoveryTicks = 4;
      } else {
         int[] weights = new int[candidates.size()];
         int sum = 0;

         for(int i = 0; i < weights.length; ++i) {
            NotchEntity.Move move = (NotchEntity.Move)candidates.get(i);
            weights[i] = this.flow.weigh(move.weight, role(move), dist, NotchEntity.Move.PICK_COMBO.maxRange);
            sum += weights[i];
         }

         int roll = this.random.nextInt(sum);

         for(int i = 0; i < weights.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               this.startMove((NotchEntity.Move)candidates.get(i), target);
               return;
            }
         }

      }
   }

   private int cooldown(NotchEntity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(NotchEntity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.moveAnchor = null;
      this.moveDest = null;
      this.moveDir = null;
      this.moveBlocks.clear();
      this.moveSpots.clear();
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
         case CREATOR:
            var10000 = ChatFormatting.GOLD;
            break;
         case ARCHITECT:
            var10000 = ChatFormatting.RED;
            break;
         case CREATIVE:
            var10000 = ChatFormatting.YELLOW;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      ChatFormatting color = var10000;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.notch." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove.targetless() || target != null && target.isAlive() && !target.isRemoved()) {
         NotchEntity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case PICK_COMBO:
               var10000 = this.tickPickCombo(level, target, k);
               break;
            case BLOCK_SURF:
               var10000 = this.tickBlockSurf(level, target, k);
               break;
            case PICK_BLOCK:
               var10000 = this.tickPickBlock(level, target, k);
               break;
            case GENESIS_SLAM:
               var10000 = this.tickGenesisSlam(level, target, k);
               break;
            case PILLAR_WAVE:
               var10000 = this.tickPillarWave(level, target, k);
               break;
            case BUILD_CAGE:
               var10000 = this.tickCage(level, target, k);
               break;
            case HOTBAR_VOLLEY:
               var10000 = this.tickHotbarVolley(level, target, k);
               break;
            case PISTON_CRUSH:
               var10000 = this.tickPistonCrush(level, target, k);
               break;
            case TNT_CANNON:
               var10000 = this.tickTntCannon(level, target, k);
               break;
            case DISPENSERS:
               var10000 = this.tickDispensers(level, target, k);
               break;
            case IRON_GOLEM:
               var10000 = this.tickIronGolem(level, target, k);
               break;
            case FILL:
               var10000 = this.tickFill(level, k);
               break;
            case ANVIL_RAIN:
               var10000 = this.tickAnvilRain(level, target, k);
               break;
            case GENESIS:
               var10000 = this.tickGenesis(level, target, k);
               break;
            case WORLD_REGEN:
               var10000 = this.tickWorldRegen(level, k);
               break;
            case DOOMSDAY:
               var10000 = this.tickDoomsday(level, target, k);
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
      NotchEntity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      this.setInvisible(false);
      this.setNoGravity(this.creative() && finished != NotchEntity.Move.DOOMSDAY);
      this.fallDistance = 0.0F;
      this.cinema(false);
      if (finished == NotchEntity.Move.EXECUTED) {
         this.execution.end();
      }

      LivingEntity target = this.getTarget();
      CombatFlow var10001 = this.flow;
      CombatFlow.Role var10002 = role(finished);
      byte var10003;
      switch (this.getPhase()) {
         case CREATOR:
            var10003 = 12;
            break;
         case ARCHITECT:
            var10003 = 8;
            break;
         case CREATIVE:
            var10003 = 5;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001.finish(var10002, var10003, target != null ? (double)this.distanceTo(target) : Double.MAX_VALUE, NotchEntity.Move.PICK_COMBO.maxRange);
      NotchEntity.Move next = this.chainNext;
      this.chainNext = null;
      if (finished != null && !finished.cinematic() && target != null && target.isAlive()) {
         if (next == null && !this.directorHold && finished.ranged() && (double)this.distanceTo(target) > 9.0D && this.random.nextFloat() < 0.5F && this.cooldown(NotchEntity.Move.BLOCK_SURF) == 0) {
            next = NotchEntity.Move.BLOCK_SURF;
         }

         if (next != null) {
            this.startMove(next, target);
         }

      }
   }

   private BlockState wallBlock() {
      BlockState var10000;
      switch (this.getPhase()) {
         case CREATOR:
            var10000 = Blocks.COBBLESTONE.defaultBlockState();
            break;
         case ARCHITECT:
            var10000 = Blocks.STONE_BRICKS.defaultBlockState();
            break;
         case CREATIVE:
            var10000 = Blocks.QUARTZ_BRICKS.defaultBlockState();
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private BlockState accentBlock() {
      BlockState var10000;
      switch (this.getPhase()) {
         case CREATOR:
            var10000 = Blocks.OAK_PLANKS.defaultBlockState();
            break;
         case ARCHITECT:
            var10000 = (BlockState)Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true);
            break;
         case CREATIVE:
            var10000 = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private boolean create(ServerLevel level, BlockPos pos, BlockState state, int ticks, boolean replaceSolid) {
      if (LegendRules.NOTCH_CREATION_BLOCKS.get() && CreationBlocks.place(level, pos, state, ticks, this.getUUID(), replaceSolid, false)) {
         if (state.getRenderShape() == RenderShape.MODEL) {
            this.nfx().popBlock(pos, state);
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean tickDoomsday(ServerLevel level, LivingEntity target, int k) {
      int finale = 94;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("conduct");
         this.cinema(true);
         this.pulse(1);
         this.setNoGravity(true);
         Vec3 c = this.onGround(level, target.position());
         this.moveAnchor = c;
         this.moveSpots.clear();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.nfx().gridSigil(c, 4.5F, finale + 30, NotchFx.GOLD);
         int life = finale + 24 + 8;

         for(int i = 0; i < 4; ++i) {
            double a = Math.atan2(this.getZ() - c.z, this.getX() - c.x) + (Math.PI / 4D) + (double)i * Math.PI * 0.5D;
            Vec3 base = this.onGround(level, c.add(Math.cos(a) * 11.0D, 0.0D, Math.sin(a) * 11.0D));
            Vec3 top = base.add(0.0D, 4.6D, 0.0D);
            this.moveSpots.add(top);
            Vector3f facing = DisplayFx.vec(horizontal(c.subtract(base)).normalize());
            int at = 2 + i * 3;
            this.later(at, () -> {
               this.nfx().column(base, 1.6F, 4.0F, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 6, life - at - 12, 6);
               this.nfx().redstoneLine(base, c, 8, 18, life - at);
               level.playSound((Player)null, BlockPos.containing(base), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 2.0F, 0.7F);
            });
            this.later(at + 6, () -> this.nfx().facingBlock(Blocks.DISPENSER.defaultBlockState(), top, facing, 1.6F, life - at - 6));
         }
      }

      if (k < 22) {
         Vec3 over = this.moveAnchor.add(0.0D, 6.0D, 0.0D);
         this.setDeltaMovement(over.subtract(this.position()).scale(0.2D));
         this.hasImpulse = true;
         this.faceTowards(target);
         return false;
      } else {
         this.setDeltaMovement(Vec3.ZERO);
         this.faceTowards(target);
         if (k < finale) {
            int v = k - 22;
            if (v % 18 == 0) {
               int volley = v / 18;
               this.anim("command");

               for(int j = 0; j < 2; ++j) {
                  Vec3 muzzle = (Vec3)this.moveSpots.get((volley + j * 2) % 4);
                  Vec3 land = this.onGround(level, this.lead(target, 12.0D));
                  if (j > 0) {
                     land = this.onGround(level, land.add((this.random.nextDouble() - 0.5D) * 7.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 7.0D));
                  }

                  this.doomShot(level, muzzle, land, 2.6D, 1.0F);
               }
            }

            return false;
         } else {
            int f = k - finale;
            if (f == 0) {
               this.anim("raise");
               Vec3 land = this.onGround(level, target.position());
               this.moveDir = land;
               this.nfx().groundSquare(land, 3.5F, NotchFx.GOLD, 0.2F, 26);
               this.nfx().gridSigil(land, 3.5F, 26, NotchFx.WHITE);
               this.nfx().anvil(land, 16.0F, 20, 3.0F);

               for(Vec3 muzzle : this.moveSpots) {
                  this.nfx().thrownBlock(Blocks.TNT.defaultBlockState(), muzzle, land.add(0.0D, 0.5D, 0.0D), 5.0D, 22, 1.1F);
                  level.sendParticles(ParticleTypes.EXPLOSION, muzzle.x, muzzle.y, muzzle.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }

               level.playSound((Player)null, BlockPos.containing(land), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 2.0F, 0.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 2.0F, 0.8F);
            }

            Vec3 land = this.moveDir;
            if (f < 24) {
               if (f % 2 == 0) {
                  for(int i = 0; i < 4; ++i) {
                     double a = (double)f * 0.2D + (double)i * Math.PI * 0.5D;
                     tellParticles(level, ParticleTypes.END_ROD, land.x + Math.cos(a) * 3.5D, land.y + 0.2D, land.z + Math.sin(a) * 3.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  }
               }

               return false;
            } else {
               if (f == 24) {
                  this.pulse(3);
                  level.playSound((Player)null, BlockPos.containing(land), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
                  level.playSound((Player)null, BlockPos.containing(land), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.5F, 0.4F);
                  level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, land.x, land.y + 0.5D, land.z, 2, 1.0D, 0.2D, 1.0D, 0.0D);
                  this.nfx().ring(land, 0.5F, 7.5F, 10, NotchFx.GOLD, 0.6F);
                  this.nfx().cracks(land, 14, 2.0D, 6.0D, 50);

                  for(LivingEntity victim : this.victims((new AABB(land, land)).inflate(3.5D, 3.0D, 3.5D))) {
                     Vec3 out = horizontal(victim.position().subtract(land));
                     if (Math.abs(out.x) <= 3.5D && Math.abs(out.z) <= 3.5D && this.strike(victim, 1.8F)) {
                        this.knock(victim, out.lengthSqr() < 1.0E-4D ? this.forward() : out, 1.4D, 0.7D);
                     }
                  }
               }

               if (f != 30) {
                  return false;
               } else {
                  this.cinema(false);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.HOSTILE, 2.5F, 0.6F);
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2.0F, 0.6F);
                  BlockState[] rubble = new BlockState[]{Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.DISPENSER.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState()};

                  for(Vec3 top : this.moveSpots) {
                     this.nfx().crumble(top.add(0.0D, -1.5D, 0.0D), rubble, 10, 1.6D, 24);
                     level.sendParticles(ParticleTypes.LARGE_SMOKE, top.x, top.y - 1.0D, top.z, 12, 0.6D, 1.2D, 0.6D, 0.03D);
                  }

                  this.nfx().sparks(this.position().add(0.0D, 1.2D, 0.0D), 24, 1.0D, 14);
                  this.setNoGravity(false);
                  this.chainNext = NotchEntity.Move.BROKEN;
                  return true;
               }
            }
         }
      }
   }

   private void doomShot(ServerLevel level, Vec3 muzzle, Vec3 land, double radius, float multiplier) {
      Vec3 at = land.add(0.0D, 0.5D, 0.0D);
      this.nfx().thrownBlock(Blocks.TNT.defaultBlockState(), muzzle, at, 4.0D, 12, 0.9F);
      this.nfx().groundSquare(land, (float)radius, NotchFx.GOLD, 0.14F, 24);
      this.later(12, () -> {
         this.nfx().tnt(at, 10);
         this.effects.add(new NotchEntity.TntBlast(at, 10, radius, multiplier));
      });
      level.sendParticles(ParticleTypes.EXPLOSION, muzzle.x, muzzle.y, muzzle.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.playSound((Player)null, BlockPos.containing(muzzle), SoundEvents.DISPENSER_LAUNCH, SoundSource.HOSTILE, 2.0F, 0.6F);
      level.playSound((Player)null, BlockPos.containing(muzzle), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.2F, 1.0F);
   }

   private boolean tickBroken(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("broken");
         this.execution.open();
         this.creativeShieldTicks = 0;
         this.setNoGravity(false);
         this.pulse(2);
         Vec3 ground = this.onGround(level, this.position());
         this.nfx().groundSquare(ground, 1.6F, NotchFx.GOLD, 0.1F, this.execution.tier.window);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k % 4 == 0) {
         level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.6D, this.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.01D);
      }

      if (k % 12 == 6) {
         this.nfx().sparks(this.position().add(0.0D, 1.0D, 0.0D), 4, 0.6D, 8);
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
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 0.6F, 1.6F);
         Vec3 away = this.execution.away();
         float yaw = (float)Math.toDegrees(Math.atan2(-away.x, away.z));
         this.nfx().slashArc(chest, yaw, 35.0F, 2.6F, -110.0F, 110.0F, 2, 10, 1.1F);
         this.nfx().sparks(chest, 36, 1.4D, 14);
         this.nfx().crumble(chest, new BlockState[]{NotchFx.GOLD, Blocks.GRASS_BLOCK.defaultBlockState()}, 12, 1.4D, 20);
         level.sendParticles(ParticleTypes.FLASH, chest.x, chest.y, chest.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

      if (step == LegendExecution.Step.LANDED) {
         Vec3 ground = this.onGround(level, this.position());
         this.pulse(2);
         this.nfx().ring(ground, 0.4F, 6.5F, 8, NotchFx.GOLD, 0.5F);
         this.nfx().cracks(ground, 9, 2.0D, 5.5D, 34);
         level.sendParticles(ParticleTypes.EXPLOSION, ground.x, ground.y + 0.4D, ground.z, 3, 0.6D, 0.2D, 0.6D, 0.0D);
      }

      if (k == 28) {
         this.cinema(false);
      }

      if (k == 46) {
         Vec3 ground = this.onGround(level, this.position());
         this.nfx().ring(ground, 0.5F, 6.0F, 7, NotchFx.WHITE, 0.6F);
         this.execution.retaliate(level, 5.0D, (e) -> e != this && e.isAlive() && !e.isSpectator());
      }

      return k >= 46;
   }

   private void later(int delay, Runnable action) {
      this.effects.add(new NotchEntity.Later(delay, action));
   }

   private Vec3 chest() {
      return this.position().add(0.0D, 1.2D, 0.0D).add(this.forward().scale(0.4D));
   }

   private Vec3 lead(LivingEntity target, double ticks) {
      return target.position().add(this.targetVelocity.x * ticks, 0.0D, this.targetVelocity.z * ticks);
   }

   private Vec3 onGround(ServerLevel level, Vec3 at) {
      return new Vec3(at.x, this.groundY(level, at.x, at.z, at.y), at.z);
   }

   private Vec3 hotbarSlot(int slot) {
      double period = this.creative() ? 60.0D : 160.0D;
      double a = Math.toRadians((double)slot * 40.0D + (double)this.tickCount * 360.0D / period);
      Vec3 front = facing((double)this.yBodyRot);
      Vec3 right = new Vec3(-front.z, 0.0D, front.x);
      return this.position().add(front.scale(Math.cos(a) * 0.95D)).add(right.scale(-Math.sin(a) * 0.95D)).add(0.0D, 0.8D, 0.0D);
   }

   private void launchHotbarBlock(ServerLevel level, int slot, LivingEntity target, int flight, boolean place) {
      Vec3 from = this.hotbarSlot(slot);
      Vec3 ground = this.onGround(level, this.lead(target, (double)(flight + 2)));
      BlockState block = HOTBAR[slot];
      this.nfx().thrownBlock(block, from, ground.add(0.0D, 0.5D, 0.0D), 2.5D, flight, 0.8F);
      this.nfx().staticRing(ground, 1.2F, flight + 2, NotchFx.GOLD, 0.08F);
      this.effects.add(new NotchEntity.BlockImpact(ground, block, flight, place));
      level.playSound((Player)null, BlockPos.containing(from), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.2F, 0.6F);
   }

   private boolean tickPickCombo(ServerLevel level, LivingEntity target, int k) {
      NotchEntity.Phase phase = this.getPhase();
      String[] var10000;
      switch (phase) {
         case CREATOR:
            var10000 = new String[]{"slash_1", "slash_2", "slash_3"};
            break;
         case ARCHITECT:
            var10000 = new String[]{"slash_1", "slash_2", "slash_3", "air"};
            break;
         case CREATIVE:
            var10000 = new String[]{"slash_1", "slash_2", "slash_1", "slash_3", "air"};
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      String[] steps = var10000;
      int quick = this.creative() ? 8 : 9;
      int at = 0;

      for(String step : steps) {
         int var15;
         switch (step) {
            case "slash_3":
               var15 = 13;
               break;
            case "air":
               var15 = 20;
               break;
            default:
               var15 = quick;
         }

         int len = var15;
         if (step.equals("air")) {
            if (k >= at) {
               return this.tickAirFollowUp(level, target, k - at, len);
            }
         } else {
            int hitAt = at + (step.equals("slash_3") ? 5 : 4);
            if (k == at) {
               this.turnToward(target, 45.0F);
               this.anim(step);
               if (this.distanceTo(target) > 2.6F) {
                  this.lungeToward(target, 0.7D);
               }
            } else if (k > at && k < hitAt) {
               this.turnToward(target, 20.0F);
            }

            if (k == at + (step.equals("slash_3") ? 5 : 4)) {
               this.slashImpact(level, step);
            }
         }

         at += len;
      }

      return k >= at;
   }

   private void slashImpact(ServerLevel level, String step) {
      Vec3 c = this.chest();
      float yaw = this.getYRot();
      switch (step) {
         case "slash_1":
            this.nfx().slashArc(c, yaw, 40.0F, 2.8F, 5.0F, 178.0F, 3, 5, 0.75F);
            break;
         case "slash_2":
            this.nfx().slashArc(c, yaw, -12.0F, 3.0F, 178.0F, 2.0F, 3, 5, 0.7F);
            break;
         default:
            this.nfx().slashArc(c.add(0.0D, -0.2D, 0.0D), yaw, 90.0F, 2.6F, 165.0F, 8.0F, 3, 6, 0.85F);
      }

      Vec3 tip = this.position().add(this.forward().scale(2.4D)).add(0.0D, 1.0D, 0.0D);
      this.nfx().sparks(tip, 6, 1.6D, 7);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, step.equals("slash_2") ? 0.85F : 0.65F);
      boolean launcher = step.equals("slash_3");
      List<LivingEntity> hit = this.coneStrike(launcher ? 3.6D : 4.0D, launcher ? 50.0D : 75.0D, launcher ? 1.2F : 0.9F, launcher ? 0.2D : 0.6D, 0.25D);

      for(LivingEntity victim : hit) {
         this.mined(level, victim);
         if (launcher) {
            victim.setDeltaMovement(victim.getDeltaMovement().x * 0.2D, 1.15D, victim.getDeltaMovement().z * 0.2D);
            victim.hurtMarked = true;
         }
      }

      if (launcher && !hit.isEmpty()) {
         this.pulse(1);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 1.4F);
      }

   }

   private boolean tickAirFollowUp(ServerLevel level, LivingEntity target, int k, int len) {
      if (k == 0) {
         if (target.onGround() || target.getY() - this.getY() < 1.2D) {
            return true;
         }

         this.anim("leap");
         this.moveAnchor = this.position();
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (this.moveAnchor == null) {
         return true;
      } else {
         if (k <= 6) {
            Vec3 aim = target.position().add(this.forward().scale(-0.8D)).add(0.0D, 0.8D, 0.0D);
            Vec3 p = this.moveAnchor.add(aim.subtract(this.moveAnchor).scale((double)k / 6.0D));
            this.setPos(p.x, p.y, p.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.faceTowards(target);
         }

         if (k == 6) {
            this.stopTriggeredAnimation("action", "leap");
            this.anim("air_slam");
         }

         if (k == 9) {
            this.nfx().slashArc(this.chest(), this.getYRot(), 90.0F, 2.6F, 10.0F, 170.0F, 2, 6, 0.9F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.5F, 0.6F);

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(3.0D))) {
               if (this.strike(victim, 1.4F)) {
                  victim.setDeltaMovement(victim.getDeltaMovement().x * 0.2D, -1.6D, victim.getDeltaMovement().z * 0.2D);
                  victim.hurtMarked = true;
                  this.mined(level, victim);
               }
            }
         }

         if (k > 9 && k <= 13) {
            double gy = this.groundY(level, this.getX(), this.getZ(), this.getY());
            this.setPos(this.getX(), Mth.lerp((double)(k - 9) / 4.0D, this.getY(), gy), this.getZ());
            this.setDeltaMovement(Vec3.ZERO);
         }

         if (k == 13) {
            this.setNoGravity(this.creative());
            Vec3 ground = this.onGround(level, this.position());
            this.pulse(2);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 1.0F);
            this.nfx().ring(ground, 0.4F, 4.0F, 5, NotchFx.GOLD, 0.3F);
            this.nfx().cracks(ground, 8, 1.5D, 3.5D, 26);
            this.groundBurst(level, ground, 10);

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(3.0D, 1.0D, 3.0D))) {
               if (victim.onGround() && this.strike(victim, 0.6F)) {
                  this.knock(victim, horizontal(victim.position().subtract(this.position())), 0.8D, 0.4D);
               }
            }
         }

         return k >= len - 1;
      }
   }

   private void mined(ServerLevel level, LivingEntity victim) {
      victim.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, this.creative() ? 2 : 1));
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), victim.getX(), victim.getY() + 1.0D, victim.getZ(), 10, 0.25D, 0.4D, 0.25D, 0.1D);
   }

   private void groundBurst(ServerLevel level, Vec3 ground, int count) {
      BlockState under = level.getBlockState(BlockPos.containing(ground.x, ground.y - 0.5D, ground.z));
      if (!under.isAir()) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), ground.x, ground.y + 0.2D, ground.z, count * 3, 0.8D, 0.2D, 0.8D, 0.15D);
      }

   }

   private boolean tickBlockSurf(ServerLevel level, LivingEntity target, int k) {
      if (k >= 100) {
         int t = k - 100;
         if (t <= 5) {
            Vec3 land = this.moveDest;
            Vec3 p = NotchFx.parabola(this.moveAnchor, land, Math.max(this.moveAnchor.y, land.y) + 2.5D, (double)t / 5.0D);
            this.setPos(p.x, p.y, p.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.faceTowards(target);
         }

         if (t == 2) {
            this.anim("air_slam");
         }

         if (t == 5) {
            this.setNoGravity(this.creative());
            Vec3 ground = this.onGround(level, this.position());
            this.pulse(2);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.9F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.6F);
            this.nfx().slashArc(this.chest(), this.getYRot(), 90.0F, 2.8F, 10.0F, 170.0F, 2, 6, 0.9F);
            this.nfx().ring(ground, 0.4F, 4.5F, 6, NotchFx.GOLD, 0.35F);
            this.nfx().cracks(ground, 10, 1.5D, 4.0D, 30);
            this.groundBurst(level, ground, 12);

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(3.4D, 1.5D, 3.4D))) {
               if (this.strike(victim, 1.4F)) {
                  this.knock(victim, horizontal(victim.position().subtract(this.position())), 1.0D, 0.6D);
                  this.mined(level, victim);
               }
            }

            if ((double)this.distanceTo(target) < 4.5D && this.cooldown(NotchEntity.Move.PICK_COMBO) == 0) {
               this.chainNext = NotchEntity.Move.PICK_COMBO;
            }
         }

         return t >= 12;
      } else {
         if (k == 0) {
            this.faceTowards(target);
            this.anim("surf");
            this.setNoGravity(true);
            this.moveAnchor = this.position();
            Vec3 to = horizontal(this.lead(target, 6.0D).subtract(this.position()));
            this.moveDir = to.lengthSqr() < 1.0E-4D ? this.forward() : to.normalize();
            this.moveDest = this.position().add(this.moveDir.scale(Math.max(2.0D, to.length() - 3.0D)));
            this.pulse(1);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.4F);
            this.nfx().ring(this.onGround(level, this.position()), 0.4F, 2.5F, 4, NotchFx.GOLD, 0.25F);
         }

         Vec3 dir = this.moveDir;
         double length = horizontal(this.moveDest.subtract(this.moveAnchor)).length();
         double travelled = horizontal(this.position().subtract(this.moveAnchor)).length();
         if (travelled < length && k < 40) {
            double speed = this.creative() ? 1.5D : 1.2D;
            Vec3 next = this.position().add(dir.scale(Math.min(speed, length - travelled + 0.01D)));
            double gy = this.groundY(level, next.x, next.z, this.getY() - 1.0D);
            if (!(gy - (this.getY() - 1.0D) > 1.6D) && level.noCollision(this, this.getBoundingBox().move(next.subtract(this.position()).add(0.0D, gy + 1.0D - this.getY(), 0.0D)))) {
               this.setPos(next.x, gy + 1.0D, next.z);
            } else {
               this.moveDest = this.moveAnchor.add(dir.scale(travelled));
               length = travelled;
            }
         }

         if (travelled < length && k < 40) {
            double gy = this.getY() - 1.0D;
            Vec3 next = this.position();
            this.setDeltaMovement(Vec3.ZERO);
            this.lockYaw((float)(Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0D));
            Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);

            for(int w = -1; w <= 1; ++w) {
               Vec3 c = next.add(side.scale((double)w * 1.0D));
               Vec3 g = this.onGround(level, new Vec3(c.x, gy, c.z));
               BlockState state = level.getBlockState(BlockPos.containing(g.x, g.y - 0.5D, g.z));
               if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) {
                  state = Blocks.DIRT.defaultBlockState();
               }

               this.nfx().column(g.add(0.0D, -0.5D, 0.0D), 1.0F, w == 0 ? 1.6F : 1.1F, state, 2, 2, 4);
            }

            this.groundBurst(level, new Vec3(next.x, gy, next.z), 3);
            if (k % 2 == 0) {
               level.playSound((Player)null, this.blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.4F, 0.6F);
            }

            for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(1.4D, 0.8D, 1.4D))) {
               if (this.strike(victim, 0.9F)) {
                  victim.setDeltaMovement(dir.x * 0.6D + side.x * (this.random.nextBoolean() ? 0.4D : -0.4D), 0.9D, dir.z * 0.6D + side.z * (this.random.nextBoolean() ? 0.4D : -0.4D));
                  victim.hurtMarked = true;
               }
            }

            return false;
         } else {
            this.stopTriggeredAnimation("action", "surf");
            this.anim("leap");
            this.moveAnchor = this.position();
            this.moveDest = this.onGround(level, target.position().add(this.forward().scale(-1.2D)));
            this.moveTick = 99;
            return false;
         }
      }
   }

   private boolean tickPillarWave(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("slam");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.4F, 0.9F);
      }

      if (k < 9) {
         this.faceTowards(target);
      }

      if (k == 9) {
         this.pulse(1);
         Vec3 ground = this.onGround(level, this.position().add(this.forward().scale(2.2D)));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.6F);
         this.nfx().cracks(ground, 6, 1.0D, 3.0D, 24);
         this.nfx().gridSigil(ground, 1.6F, 20, NotchFx.GOLD);
         this.groundBurst(level, ground, 8);
         double[] spreads = this.getPhase() == NotchEntity.Phase.CREATOR ? new double[]{-14.0D, 14.0D} : new double[]{-26.0D, 0.0D, 26.0D};

         for(double spread : spreads) {
            this.effects.add(new NotchEntity.PillarLine(ground, facing((double)this.getYRot() + spread), 22, spread == 0.0D ? target : null));
         }
      }

      return k >= 22;
   }

   private boolean tickGenesisSlam(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("slam");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.4F, 0.6F);
         this.nfx().gridSigil(this.onGround(level, this.position()), 3.5F, 24, NotchFx.GOLD);
      }

      if (k == 9) {
         this.pulse(2);
         Vec3 ground = this.onGround(level, this.position());
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4F, 0.5F);
         this.nfx().cracks(ground, 14, 2.0D, 6.0D, 34);
         this.nfx().sparks(ground.add(0.0D, 0.5D, 0.0D), 20, 3.0D, 10);
         this.nfx().ring(ground, 0.5F, 6.0F, 6, NotchFx.WHITE, 0.3F);
         byte var10000;
         switch (this.getPhase()) {
            case CREATOR:
               var10000 = 7;
               break;
            case ARCHITECT:
               var10000 = 9;
               break;
            case CREATIVE:
               var10000 = 11;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         int max = var10000;
         this.effects.add(new NotchEntity.Ripple(ground, max, 1.3F));
      }

      return k >= 22;
   }

   private boolean tickCage(ServerLevel level, LivingEntity target, int k) {
      int radius = this.getPhase() == NotchEntity.Phase.CREATOR ? 2 : 3;
      int height = 3;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("place");
         BlockPos c = BlockPos.containing(target.getX(), this.groundY(level, target.getX(), target.getZ(), target.getY()), target.getZ());
         this.moveDest = Vec3.atBottomCenterOf(c);

         for(int dx = -radius; dx <= radius; ++dx) {
            for(int dz = -radius; dz <= radius; ++dz) {
               if (Math.abs(dx) == radius || Math.abs(dz) == radius) {
                  for(int dy = 0; dy < height; ++dy) {
                     BlockPos p = c.offset(dx, dy, dz);
                     if (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced()) {
                        this.moveBlocks.add(p);
                     }
                  }
               }
            }
         }

         this.nfx().gridSigil(this.moveDest, (float)radius + 0.5F, 50, NotchFx.GOLD);
         level.playSound((Player)null, c, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 1.4F);
      }

      Vec3 center = this.moveDest;
      if (k == 6 || k == 8 || k == 10) {
         int layer = (k - 6) / 2;
         BlockState wall = this.wallBlock();
         boolean any = false;

         for(BlockPos p : this.moveBlocks) {
            if (p.getY() - BlockPos.containing(center).getY() == layer) {
               BlockState state = (p.getX() + p.getZ() + layer) % 4 == 0 ? this.accentBlock() : wall;
               any |= this.create(level, p, state, 140, false);
            }
         }

         if (any) {
            level.playSound((Player)null, BlockPos.containing(center), wall.getSoundType().getPlaceSound(), SoundSource.HOSTILE, 1.8F, 0.8F + (float)layer * 0.1F);
            this.pulse(1);
         }
      }

      if (k == 12) {
         this.anim("leap");
         this.moveAnchor = this.position();
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5F, 0.5F);
         this.groundBurst(level, this.position(), 6);
      }

      if (k >= 12 && k <= 26) {
         double f = (double)(k - 12) / 14.0D;
         Vec3 top = new Vec3(center.x, center.y + (double)height + 4.0D, center.z);
         Vec3 p = NotchFx.parabola(this.moveAnchor, top, Math.max(this.moveAnchor.y, top.y) + 2.5D, f);
         this.setPos(p.x, p.y, p.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.faceTowards(target);
      }

      if (k == 30) {
         this.stopTriggeredAnimation("action", "leap");
         this.anim("air_slam");
      }

      if (k > 30 && k <= 33) {
         double f = (double)(k - 30) / 3.0D;
         this.setPos(center.x, Mth.lerp(f, center.y + (double)height + 4.0D, center.y), center.z);
         this.setDeltaMovement(Vec3.ZERO);
      }

      if (k == 33) {
         this.setNoGravity(this.creative());
         this.pulse(2);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4F, 0.5F);
         this.nfx().slashArc(this.chest(), this.getYRot(), 90.0F, 3.0F, 10.0F, 170.0F, 2, 6, 1.0F);
         this.nfx().cracks(center, 10, 1.5D, (double)radius + 1.5D, 34);
         this.nfx().ring(center, 0.4F, (float)radius + 2.0F, 6, NotchFx.GOLD, 0.35F);
         this.nfx().sparks(center.add(0.0D, 0.5D, 0.0D), 18, 3.0D, 10);
         this.groundBurst(level, center, 14);

         for(LivingEntity victim : this.victims((new AABB(center, center)).inflate((double)radius + 0.6D, 3.0D, (double)radius + 0.6D))) {
            if (this.strike(victim, 1.8F)) {
               Vec3 away = horizontal(victim.position().subtract(center));
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.4D, 0.7D);
               this.mined(level, victim);
            }
         }
      }

      if (k == 40) {
         for(BlockPos p : this.moveBlocks) {
            if (CreationBlocks.isCreated(level, p) && this.random.nextInt(3) == 0) {
               this.nfx().crumble(Vec3.atCenterOf(p), new BlockState[]{level.getBlockState(p)}, 1, 1.5D, 16);
            }
         }

         CreationBlocks.restore(level, this.moveBlocks);
         level.playSound((Player)null, BlockPos.containing(center), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      return k >= 46;
   }

   private boolean tickHotbarVolley(ServerLevel level, LivingEntity target, int k) {
      byte var10000;
      switch (this.getPhase()) {
         case CREATOR:
            var10000 = 4;
            break;
         case ARCHITECT:
            var10000 = 6;
            break;
         case CREATIVE:
            var10000 = 9;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int gap = this.creative() ? 2 : 3;
      if (k == 0 || k == 16 && count > 5) {
         this.faceTowards(target);
         this.anim("sweep");
      }

      int index = k < 16 ? (k - 3) / gap : 5 + (k - 19) / gap;
      boolean fireTick = k < 16 ? k >= 3 && (k - 3) % gap == 0 && index < Math.min(5, count) : k >= 19 && (k - 19) % gap == 0 && index < count;
      if (fireTick) {
         int slot = (index * 4 + this.tickCount / 4) % HOTBAR.length;
         this.launchHotbarBlock(level, slot, target, this.creative() ? 10 : 12, true);
      }

      return k >= (count > 5 ? 19 + (count - 5) * gap + 6 : 3 + count * gap + 8);
   }

   private boolean tickPistonCrush(ServerLevel level, LivingEntity target, int k) {
      int pairs = this.creative() ? 2 : 1;
      int fire = 26;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         Vec3 t = this.onGround(level, this.lead(target, 10.0D));
         this.moveDest = t;
         Vec3 f = horizontal(t.subtract(this.position()));
         this.moveDir = f.lengthSqr() < 1.0E-4D ? this.forward() : f.normalize();
         level.playSound((Player)null, this.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      for(int pair = 0; pair < pairs; ++pair) {
         int offset = pair * 12;
         Vec3 t = this.moveDest;
         Vec3 f = pair == 0 ? this.moveDir : new Vec3(-this.moveDir.z, 0.0D, this.moveDir.x);
         Vec3 s = new Vec3(-f.z, 0.0D, f.x);
         if (k == offset) {
            for(int side = -1; side <= 1; side += 2) {
               Vec3 at = t.add(s.scale((double)side * 4.5D)).add(0.0D, 1.5D, 0.0D);
               Vector3f facing = DisplayFx.vec(s.scale((double)(-side)));
               this.nfx().piston(at, facing, 3.0F, fire, fire + 12, fire + 22);
               this.nfx().redstoneLine(this.onGround(level, this.position()), this.onGround(level, t.add(s.scale((double)side * 4.5D))), 3, fire - 2, fire + 4);
            }

            for(int i = -1; i <= 1; ++i) {
               this.nfx().tile(t.add(s.scale((double)i * 2.0D)), 1.9F, Blocks.RED_CONCRETE.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState(), fire + 2);
            }

            level.playSound((Player)null, BlockPos.containing(t), SoundEvents.PISTON_CONTRACT, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         if (k == offset + fire - 1) {
            level.playSound((Player)null, BlockPos.containing(t), SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 3.0F, 0.6F);
         }

         if (k == offset + fire + 1) {
            this.pulse(2);
            level.playSound((Player)null, BlockPos.containing(t), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.5F, 0.5F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PISTON.defaultBlockState()), t.x, t.y + 1.5D, t.z, 40, 0.6D, 1.0D, 0.6D, 0.2D);
            this.nfx().sparks(t.add(0.0D, 1.5D, 0.0D), 16, 2.5D, 9);

            for(LivingEntity victim : this.victims((new AABB(t, t)).inflate(4.0D, 3.5D, 4.0D))) {
               Vec3 rel = horizontal(victim.position().subtract(t));
               if (Math.abs(rel.dot(s)) < 3.2D && Math.abs(rel.dot(f)) < 1.8D && victim.getY() < t.y + 3.0D && victim.getY() > t.y - 1.0D && this.strike(victim, 2.0F)) {
                  victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                  victim.setDeltaMovement(0.0D, 0.9D, 0.0D);
                  victim.hurtMarked = true;
               }
            }
         }

         if (k == offset + fire + 12) {
            level.playSound((Player)null, BlockPos.containing(t), SoundEvents.PISTON_CONTRACT, SoundSource.HOSTILE, 2.0F, 0.6F);
         }
      }

      return k >= (pairs - 1) * 12 + fire + 18;
   }

   private boolean tickTntCannon(ServerLevel level, LivingEntity target, int k) {
      int shots = this.creative() ? 5 : 3;
      int first = 12;
      int gap = 9;
      int end = first + shots * gap + 34;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("place");
         this.moveAnchor = this.position().add(this.right().scale(1.8D)).add(0.0D, 0.6D, 0.0D);
         Vec3 aim = horizontal(target.position().subtract(this.moveAnchor));
         aim = (aim.lengthSqr() < 1.0E-4D ? this.forward() : aim.normalize()).add(0.0D, 0.7D, 0.0D).normalize();
         this.moveDir = aim;
         this.nfx().facingBlock(Blocks.DISPENSER.defaultBlockState(), this.moveAnchor, DisplayFx.vec(horizontal(aim)), 1.2F, end);
         this.nfx().hingedBar(Blocks.OBSIDIAN.defaultBlockState(), this.moveAnchor, DisplayFx.vec(aim), DisplayFx.vec(aim), 0.8F, 2.4F, 3, end, 0, end);
         Vec3 under = this.onGround(level, this.moveAnchor);
         this.nfx().part(Blocks.OBSIDIAN.defaultBlockState(), under, new Vector3f(0.0F, 0.3F, 0.0F), new Quaternionf(), new Vector3f(1.4F, 0.6F, 1.4F), 1, end);
         level.playSound((Player)null, BlockPos.containing(this.moveAnchor), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.6F, 0.6F);
      }

      for(int i = 0; i < shots; ++i) {
         if (k == first + i * gap) {
            this.anim("command");
            this.faceTowards(target);
            Vec3 muzzle = this.moveAnchor.add(this.moveDir.scale(2.4D));
            Vec3 land = this.onGround(level, this.lead(target, 18.0D));
            if (i > 0) {
               land = this.onGround(level, land.add((this.random.nextDouble() - 0.5D) * 6.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 6.0D));
            }

            Vec3 at = land.add(0.0D, 0.5D, 0.0D);
            int flight = 16;
            int fuse = 14;
            this.nfx().thrownBlock(Blocks.TNT.defaultBlockState(), muzzle, at, 4.0D, flight, 0.9F);
            this.nfx().staticRing(land, 3.2F, flight + fuse + 2, NotchFx.GOLD, 0.12F);
            this.later(flight, () -> {
               this.nfx().tnt(at, fuse);
               this.effects.add(new NotchEntity.TntBlast(at, fuse, 3.2D, 1.2F));
            });
            level.sendParticles(ParticleTypes.EXPLOSION, muzzle.x, muzzle.y, muzzle.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 8, 0.2D, 0.2D, 0.2D, 0.05D);
            level.playSound((Player)null, BlockPos.containing(muzzle), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 1.6F);
            level.playSound((Player)null, BlockPos.containing(muzzle), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.4F, 1.0F);
         }
      }

      return k >= first + shots * gap + 4;
   }

   private boolean tickDispensers(ServerLevel level, LivingEntity target, int k) {
      int n = this.creative() ? 8 : 6;
      int shots = 3;
      int first = 16;
      int spacing = 14;
      int life = first + n * 2 + shots * spacing + 6;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("command");
         Vec3 c = this.onGround(level, target.position());

         for(int i = 0; i < n; ++i) {
            double a = (double)i * Math.PI * 2.0D / (double)n + this.random.nextDouble() * 0.2D;
            Vec3 at = c.add(Math.cos(a) * 6.5D, 1.4D + (double)(i % 2) * 0.8D, Math.sin(a) * 6.5D);
            this.moveSpots.add(at);
            Vector3f facing = DisplayFx.vec(horizontal(c.subtract(at)).normalize());
            this.later(i * 2, () -> {
               this.nfx().facingBlock(Blocks.DISPENSER.defaultBlockState(), at, facing, 1.0F, life - k);
               level.playSound((Player)null, BlockPos.containing(at), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.2F, 1.0F);
            });
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      for(int i = 0; i < this.moveSpots.size(); ++i) {
         Vec3 at = (Vec3)this.moveSpots.get(i);

         for(int shot = 0; shot < shots; ++shot) {
            int when = first + i * 2 + shot * spacing;
            if (k == when - 4) {
               tellParticles(level, ParticleTypes.SMOKE, at.x, at.y, at.z, 4, 0.15D, 0.15D, 0.15D, 0.01D);
               level.playSound((Player)null, BlockPos.containing(at), SoundEvents.DISPENSER_FAIL, SoundSource.HOSTILE, 1.0F, 1.4F);
            }

            if (k == when) {
               this.fireArrow(level, at, target);
            }
         }
      }

      return k >= first + n * 2 + shots * spacing;
   }

   private void fireArrow(ServerLevel level, Vec3 from, LivingEntity target) {
      Arrow arrow = new Arrow(level, from.x, from.y, from.z);
      arrow.setOwner(this);
      arrow.pickup = Pickup.DISALLOWED;
      arrow.setBaseDamage(3.5D + (double)this.getPhase().ordinal());
      Vec3 aim = this.lead(target, 6.0D).add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D).subtract(from);
      arrow.shoot(aim.x, aim.y + aim.horizontalDistance() * 0.03D, aim.z, 2.4F, 1.5F);
      if (this.creative()) {
         arrow.setSecondsOnFire(100);
      }

      level.addFreshEntity(arrow);
      this.later(90, () -> {
         if (!arrow.isRemoved()) {
            arrow.discard();
         }

      });
      level.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 4, 0.1D, 0.1D, 0.1D, 0.02D);
      level.playSound((Player)null, BlockPos.containing(from), SoundEvents.DISPENSER_LAUNCH, SoundSource.HOSTILE, 1.2F, 1.0F);
   }

   private boolean tickPickBlock(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("pick");
         AABB box = target.getBoundingBox().inflate(1.0D, 0.4D, 1.0D);
         this.moveAnchor = box.getCenter();
         this.nfx().outline(new Vec3(box.minX, box.minY, box.minZ), new Vec3(box.maxX, box.maxY, box.maxZ), NotchFx.OUTLINE, 0.06F, 6, 16);
         level.playSound((Player)null, target.blockPosition(), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
         if (target instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)target;
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.pick_block").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
         }
      }

      if (k < 11) {
         this.faceTowards(target);
      }

      if (k == 11) {
         AABB box = (new AABB(this.moveAnchor, this.moveAnchor)).inflate(1.3D, 1.4D, 1.3D);
         if (box.contains(target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D))) {
            Vec3 to = this.position().add(this.forward().scale(2.3D));
            double y = this.groundY(level, to.x, to.z, this.getY());
            this.nfx().sparks(target.position().add(0.0D, 1.0D, 0.0D), 10, 1.5D, 8);
            target.teleportTo(to.x, y, to.z);
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
            this.nfx().assemble(target.position().add(0.0D, 1.0D, 0.0D), 10, 1.8D, 6);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.HOSTILE, 2.0F, 0.5F);
            this.chainNext = NotchEntity.Move.PICK_COMBO;
            this.moveCooldowns.put(NotchEntity.Move.PICK_COMBO, 0);
         } else {
            level.playSound((Player)null, BlockPos.containing(this.moveAnchor), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.HOSTILE, 2.0F, 1.4F);
         }
      }

      return k >= 18;
   }

   private boolean tickIronGolem(ServerLevel level, LivingEntity target, int k) {
      int life = 92;
      int swingRight = 54;
      int swingLeft = 68;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("conduct");
         Vec3 t = this.onGround(level, target.position());
         Vec3 f = horizontal(t.subtract(this.position()));
         f = f.lengthSqr() < 1.0E-4D ? this.forward() : f.normalize();
         Vec3 s = new Vec3(-f.z, 0.0D, f.x);
         this.moveDir = f;
         Vec3 g = this.onGround(level, t.subtract(f.scale(5.5D)));
         this.moveAnchor = g;
         Quaternionf rot = DisplayFx.lookAlong(DisplayFx.vec(f));
         BlockState iron = Blocks.IRON_BLOCK.defaultBlockState();

         for(int side = -1; side <= 1; side += 2) {
            this.nfx().part(iron, g, DisplayFx.vec(s.scale((double)side * 1.0D)).add(0.0F, 1.6F, 0.0F), rot, new Vector3f(1.4F, 3.2F, 1.4F), 4, life);
         }

         this.nfx().part(iron, g, new Vector3f(0.0F, 4.7F, 0.0F), rot, new Vector3f(4.6F, 3.0F, 2.4F), 14, life);
         Quaternionf face = DisplayFx.lookAlong(DisplayFx.vec(f).negate());
         this.nfx().part(Blocks.CARVED_PUMPKIN.defaultBlockState(), g, new Vector3f(0.0F, 7.1F, 0.0F), face, new Vector3f(1.9F, 1.9F, 1.9F), 32, life);

         for(int side = -1; side <= 1; side += 2) {
            Vec3 pivot = g.add(s.scale((double)side * 2.9D)).add(0.0D, 5.8D, 0.0D);
            Vec3 impact = this.onGround(level, t.add(s.scale((double)side * 1.3D)));
            Vec3 reach = impact.subtract(pivot);
            int swing = side < 0 ? swingRight : swingLeft;
            this.nfx().hingedBar(iron, pivot, (new Vector3f(0.0F, 1.0F, 0.15F)).add(DisplayFx.vec(f.scale(0.2D))), DisplayFx.vec(reach), 1.3F, (float)reach.length(), 22, swing, 4, life);
            this.moveSpots.add(impact);
         }

         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      Vec3 g = this.moveAnchor;
      if (k == 4 || k == 14 || k == 22) {
         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.METAL_PLACE, SoundSource.HOSTILE, 2.5F, 0.6F);
         this.nfx().assemble(g.add(0.0D, (double)k / 4.0D, 0.0D), 10, 4.0D, 6);
         this.pulse(1);
      }

      if (k == 32) {
         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.PUMPKIN_CARVE, SoundSource.HOSTILE, 2.5F, 0.5F);
         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.HOSTILE, 2.5F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.golem").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.ITALIC}));
         }

         for(int i = 0; i < this.moveSpots.size(); ++i) {
            this.nfx().staticRing((Vec3)this.moveSpots.get(i), 2.8F, (i == 0 ? swingRight : swingLeft) + 6 - 32, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0.18F);
         }
      }

      if (k == swingRight - 2 || k == swingLeft - 2) {
         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 3.0F, 0.5F);
      }

      for(int i = 0; i < this.moveSpots.size(); ++i) {
         int impactAt = (i == 0 ? swingRight : swingLeft) + 4;
         if (k == impactAt) {
            Vec3 p = (Vec3)this.moveSpots.get(i);
            this.pulse(2);
            level.playSound((Player)null, BlockPos.containing(p), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
            level.playSound((Player)null, BlockPos.containing(p), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.5F, 0.4F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), p.x, p.y + 0.5D, p.z, 50, 1.2D, 0.4D, 1.2D, 0.2D);
            this.nfx().cracks(p, 12, 2.0D, 5.0D, 40);
            this.nfx().ring(p, 0.5F, 5.0F, 6, NotchFx.WHITE, 0.35F);
            this.effects.add(new NotchEntity.Ripple(p, 5, 0.6F));

            for(LivingEntity victim : this.victims((new AABB(p, p)).inflate(3.0D, 2.5D, 3.0D))) {
               if (horizontal(victim.position().subtract(p)).length() <= 3.0D && this.strike(victim, 2.2F)) {
                  this.knock(victim, horizontal(victim.position().subtract(p)), 1.0D, 1.0D);
               }
            }
         }
      }

      if (k == life - 4) {
         this.nfx().crumble(g.add(0.0D, 4.5D, 0.0D), new BlockState[]{Blocks.IRON_BLOCK.defaultBlockState(), Blocks.CARVED_PUMPKIN.defaultBlockState()}, 30, 5.0D, 26);
         level.playSound((Player)null, BlockPos.containing(g), SoundEvents.IRON_GOLEM_DEATH, SoundSource.HOSTILE, 2.5F, 0.5F);
      }

      return k >= life;
   }

   private boolean tickFill(ServerLevel level, int k) {
      int half = 14;
      int tile = 4;
      int slam = 70;
      if (k == 0) {
         this.anim("channel");
         this.setNoGravity(true);
         this.cinema(true);
         this.moveAnchor = this.onGround(level, this.position());
         Vec3 a = this.moveAnchor;
         Component cmd = Component.literal("<Notch> /fill ~-14 ~ ~-14 ~14 ~3 ~14 minecraft:gold_block").withStyle(ChatFormatting.GRAY);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(cmd);
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.fill_hint").withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.ITALIC}));
         }

         this.nfx().groundSquare(a, (float)half, NotchFx.GOLD, 0.35F, slam + 20);
         this.nfx().gridSigil(a, 4.0F, slam + 10, NotchFx.GOLD);
         int tiles = half * 2 / tile;
         int wanted = this.getBossBarPlayers().size() > 1 ? 3 : 2;
         int guard = 0;

         while(this.moveSpots.size() < wanted && guard++ < 50) {
            int tx = this.random.nextInt(tiles);
            int tz = this.random.nextInt(tiles);
            Vec3 center = a.add((double)(-half + tx * tile) + (double)tile / 2.0D, 0.0D, (double)(-half + tz * tile) + (double)tile / 2.0D);
            if (!(horizontal(center.subtract(a)).length() < 5.0D) && !this.moveSpots.contains(center)) {
               this.moveSpots.add(center);
               Vec3 g = this.onGround(level, center);
               this.nfx().groundSquare(g, (float)tile / 2.0F - 0.2F, NotchFx.WHITE, 0.3F, slam + 6);
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.8F);
      }

      Vec3 anchor = this.moveAnchor;
      this.setPos(this.getX(), Mth.lerp(Math.min(1.0D, (double)k / 16.0D), this.getY(), anchor.y + 4.0D), this.getZ());
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k < slam && k % 6 == 0) {
         for(Vec3 spot : this.moveSpots) {
            tellParticles(level, ParticleTypes.END_ROD, spot.x, this.groundY(level, spot.x, spot.z, anchor.y) + 0.3D, spot.z, 4, 1.2D, 0.2D, 1.2D, 0.0D);
         }
      }

      if (k == 10 || k == 30 || k == 50) {
         int count = 3 - (k - 10) / 20;

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 18, 4));
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("/fill").withStyle(ChatFormatting.GRAY)));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(String.valueOf(count)).withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})));
         }

         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 3.0F, 0.5F + (float)(3 - count) * 0.15F);
      }

      if (k == slam - 14) {
         for(int tx = 0; tx < half * 2 / tile; ++tx) {
            for(int tz = 0; tz < half * 2 / tile; ++tz) {
               Vec3 c = anchor.add((double)(-half + tx * tile) + (double)tile / 2.0D, 0.0D, (double)(-half + tz * tile) + (double)tile / 2.0D);
               if (!this.isSafeTile(c)) {
                  Quaternionf none = new Quaternionf();
                  this.vfx().block(NotchFx.GOLD, c, DisplayFx.Pose.box(new Vector3f(0.0F, 14.0F, 0.0F), none, new Vector3f(0.0F, 0.0F, 0.0F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 14.0F, 0.0F), none, new Vector3f((float)tile, 1.5F, (float)tile)), 6).key(14, DisplayFx.Pose.box(new Vector3f(0.0F, 0.75F, 0.0F), none, new Vector3f((float)tile, 1.5F, (float)tile)), 3).key(40, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), none, new Vector3f((float)tile, 0.0F, (float)tile)), 8).life(50);
               }
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      if (k == slam) {
         this.pulse(3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3.0F, 0.4F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);

         for(LivingEntity victim : this.victims((new AABB(anchor, anchor)).inflate((double)half, 6.0D, (double)half))) {
            if (!this.isSafeTile(victim.position()) && !(victim.getY() > anchor.y + 4.5D) && this.strike(victim, 2.6F)) {
               victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
               victim.setDeltaMovement(0.0D, -0.5D, 0.0D);
               victim.hurtMarked = true;
            }
         }

         for(int i = 0; i < 12; ++i) {
            double x = anchor.x + (this.random.nextDouble() - 0.5D) * (double)half * 2.0D;
            double z = anchor.z + (this.random.nextDouble() - 0.5D) * (double)half * 2.0D;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, NotchFx.GOLD), x, anchor.y + 1.0D, z, 12, 1.5D, 0.3D, 1.5D, 0.2D);
         }
      }

      if (k == slam + 20) {
         this.cinema(false);
      }

      return k >= slam + 26;
   }

   private boolean isSafeTile(Vec3 p) {
      for(Vec3 spot : this.moveSpots) {
         if (Math.abs(p.x - spot.x) <= 2.0D && Math.abs(p.z - spot.z) <= 2.0D) {
            return true;
         }
      }

      return false;
   }

   private boolean tickAnvilRain(ServerLevel level, LivingEntity target, int k) {
      int warn = 20;
      if (k == 0) {
         this.anim("raise");
         this.moveAnchor = this.onGround(level, this.lead(target, 8.0D));
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.8F);
      }

      Vec3 c = this.moveAnchor;

      for(int wave = 0; wave < 3; ++wave) {
         int start = wave * warn;
         if (k == start) {
            List<Vec3> cells = new ArrayList();
            if (wave < 2) {
               for(int i = -3; i <= 3; ++i) {
                  for(int j = -3; j <= 3; ++j) {
                     if ((i + j & 1) == wave) {
                        cells.add(c.add((double)i * 2.0D, 0.0D, (double)j * 2.0D));
                     }
                  }
               }
            } else {
               Vec3 on = target.position();

               for(int i = -1; i <= 1; ++i) {
                  for(int j = -1; j <= 1; ++j) {
                     cells.add(on.add((double)i * 2.0D, 0.0D, (double)j * 2.0D));
                  }
               }
            }

            for(Vec3 cell : cells) {
               Vec3 g = this.onGround(level, cell);
               this.nfx().tile(g, 1.9F, Blocks.RED_CONCRETE.defaultBlockState(), Blocks.ORANGE_CONCRETE.defaultBlockState(), warn + 2);
               this.nfx().anvil(g, 12.0F, warn - 4, 1.8F);
            }

            this.later(warn, () -> this.anvilImpact(level, cells));
         }
      }

      return k >= 3 * warn + 6;
   }

   private void anvilImpact(ServerLevel level, List<Vec3> cells) {
      this.pulse(1);
      Set<Integer> hit = new HashSet();

      for(int i = 0; i < cells.size(); ++i) {
         Vec3 cell = (Vec3)cells.get(i);
         Vec3 g = this.onGround(level, cell);
         if (i % 4 == 0) {
            level.playSound((Player)null, BlockPos.containing(g), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.6F + this.random.nextFloat() * 0.3F);
         }

         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ANVIL.defaultBlockState()), g.x, g.y + 0.3D, g.z, 6, 0.6D, 0.1D, 0.6D, 0.1D);

         for(LivingEntity victim : this.victims(new AABB(g.x - 1.0D, g.y - 0.5D, g.z - 1.0D, g.x + 1.0D, g.y + 3.0D, g.z + 1.0D))) {
            if (hit.add(victim.getId()) && this.strike(victim, 1.7F)) {
               victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
            }
         }
      }

   }

   private boolean tickGenesis(ServerLevel level, LivingEntity target, int k) {
      int swing = 36;
      int impact = 40;
      float reach = 17.0F;
      if (k == 0) {
         this.faceTowards(target);
         this.cinemaYaw = this.getYRot();
         this.anim("genesis");
         this.cinema(true);
         this.moveAnchor = this.onGround(level, this.position());
         this.setPos(this.moveAnchor.x, this.moveAnchor.y, this.moveAnchor.z);
         this.setNoGravity(false);
         Vec3 pivot = this.moveAnchor.add(this.forward().scale(-0.6D)).add(0.0D, 1.2D, 0.0D);
         this.nfx().giantPickaxe(pivot, this.cinemaYaw, 0.9F, -25.0F, 92.0F, 26, swing, 4, 16);
         Vec3 dir = this.forward();
         Quaternionf rot = DisplayFx.lookAlong(DisplayFx.vec(dir));
         Vector3f start = (new Vector3f(0.0F, 0.05F, 0.0F)).add(DisplayFx.vec(dir.scale(1.5D)));
         this.vfx().block(NotchFx.GOLD, this.moveAnchor, DisplayFx.Pose.bar(start, rot, 3.8F, 0.05F, 0.0F)).key(2, DisplayFx.Pose.bar(start, rot, 3.8F, 0.05F, reach), 14).key(impact, DisplayFx.Pose.bar(start, rot, 0.0F, 0.05F, reach), 6).life(impact + 7);
         this.nfx().gridSigil(this.moveAnchor, 3.0F, impact + 10, NotchFx.GOLD);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.genesis").withStyle(ChatFormatting.GOLD));
         }
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      if (k < swing && k % 3 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.5F, 0.6F + (float)k / 50.0F);
      }

      if (k == impact) {
         this.pulse(3);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3.0F, 0.4F);
         Vec3 dir = this.forward();
         Vec3 side = this.right();

         for(int i = 2; i <= (int)reach; i += 2) {
            Vec3 g = this.onGround(level, this.moveAnchor.add(dir.scale((double)i)));
            this.nfx().cracks(g, 3, 1.0D, 2.5D, 40);
            this.groundBurst(level, g, 4);

            for(int s = -1; s <= 1; s += 2) {
               Vec3 q = this.onGround(level, g.add(side.scale((double)s * 2.8D)));
               this.nfx().column(q, 1.0F, 2.0F + this.random.nextFloat() * 2.0F, this.wallBlock(), 2 + i / 3, 20, 6);
            }
         }

         Set<Integer> hit = new HashSet();

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate((double)reach + 1.0D, 4.0D, (double)reach + 1.0D))) {
            Vec3 rel = horizontal(victim.position().subtract(this.moveAnchor));
            double along = rel.dot(dir);
            double across = Math.abs(rel.dot(side));
            if (along > 0.5D && along < (double)reach + 1.0D && across < 2.5D + (double)victim.getBbWidth() * 0.5D && hit.add(victim.getId()) && this.strike(victim, 3.0F)) {
               victim.setDeltaMovement(side.scale(rel.dot(side) >= 0.0D ? 0.8D : -0.8D).add(0.0D, 0.9D, 0.0D));
               victim.hurtMarked = true;
               this.nfx().sparks(victim.position().add(0.0D, 1.0D, 0.0D), 10, 1.6D, 8);
            }
         }
      }

      if (k == impact + 16) {
         this.cinema(false);
      }

      return k >= impact + 22;
   }

   private boolean tickWorldRegen(ServerLevel level, int k) {
      int[] starts = new int[]{30, 50, 66};
      double[] speeds = new double[]{0.5D, 0.62D, 0.75D};
      double max = 26.0D;
      if (k == 0) {
         this.anim("channel");
         this.setNoGravity(true);
         this.cinema(true);
         this.moveAnchor = this.onGround(level, this.position());

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.world_regen").withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.world_regen_hint").withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.ITALIC}));
         }

         this.nfx().gridSigil(this.moveAnchor, 5.0F, 100, NotchFx.GOLD);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.6F);
      }

      Vec3 anchor = this.moveAnchor;
      this.setPos(this.getX(), Mth.lerp(Math.min(1.0D, (double)k / 20.0D), this.getY(), anchor.y + 1.8D), this.getZ());
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k < starts[0] && k % 5 == 0) {
         this.nfx().assemble(this.position().add(0.0D, 1.0D, 0.0D), 6, 6.0D, 8);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2.0F, 0.6F + (float)k / 40.0F);
      }

      for(int i = 0; i < starts.length; ++i) {
         int t = k - starts[i];
         if (t == 0) {
            int ticks = (int)Math.ceil(max / speeds[i]);
            this.pulse(2);
            this.nfx().travellingWall(anchor, 1.0F, (float)max, ticks, Blocks.GRASS_BLOCK.defaultBlockState(), 1.0F, 0.7F);
            this.nfx().travellingWall(anchor.add(0.0D, 1.0D, 0.0D), 1.0F, (float)max, ticks, NotchFx.GOLD, 0.12F, 0.75F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
         }

         if (t >= 0) {
            double r = 1.0D + speeds[i] * (double)t;
            if (!(r > max)) {
               if (t % 3 == 0) {
                  level.playSound((Player)null, BlockPos.containing(anchor.add(r, 0.0D, 0.0D)), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
               }

               for(LivingEntity victim : this.victims((new AABB(anchor, anchor)).inflate(r + 1.5D, 4.0D, r + 1.5D))) {
                  double d = horizontal(victim.position().subtract(anchor)).length();
                  double feet = victim.getY() - this.groundY(level, victim.getX(), victim.getZ(), victim.getY());
                  if (Math.abs(d - r) < 0.75D && feet < 0.6D && this.strike(victim, 1.5F)) {
                     this.knock(victim, horizontal(victim.position().subtract(anchor)), 1.2D, 0.7D);
                  }
               }
            }
         }
      }

      int end = starts[2] + (int)Math.ceil(max / speeds[2]) + 6;
      if (k == end - 10) {
         this.cinema(false);
      }

      return k >= end;
   }

   private boolean tickIntro(ServerLevel level, int k) {
      int built = 46;
      if (k == 0) {
         LivingEntity look = (LivingEntity)(this.getTarget() != null ? this.getTarget() : level.getNearestPlayer(this, 48.0D));
         if (look != null) {
            this.faceTowards(look);
         }

         this.cinemaYaw = this.getYRot();
         this.moveAnchor = this.position();
         this.setInvisible(true);
         this.cinema(true);
         this.buildBody(level, built);
         this.nfx().gridSigil(this.onGround(level, this.position()), 2.5F, built + 70, NotchFx.GOLD);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      this.lockYaw(this.cinemaYaw);
      this.getNavigation().stop();
      if (k < built && k % 3 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.0F, 0.6F + (float)k / 60.0F);
      }

      if (k == built) {
         this.setInvisible(false);
         this.anim("intro");
         this.pulse(1);
         this.nfx().sparks(this.position().add(0.0D, 1.0D, 0.0D), 20, 2.2D, 10);
         level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (k > built + 6 && k < built + 28 && k % 2 == 0) {
         Vec3 hand = this.position().add(this.right().scale(-0.4D)).add(this.forward().scale(0.9D)).add(0.0D, 1.1D, 0.0D);
         this.nfx().assemble(hand, 3, 1.6D, 5);
      }

      if (k == built + 44) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.HOSTILE, 2.0F, 0.6F);
         this.nfx().sparks(this.position().add(0.0D, 0.8D, 0.0D), 14, 1.8D, 8);
      }

      if (k == built + 60) {
         this.introRelease(level);
      }

      if (k == built + 86) {
         this.cinema(false);
      }

      return k >= built + 92;
   }

   private List<NotchEntity.BodyVoxel> bodyVoxels() {
      BlockState legs = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
      BlockState shirt = Blocks.BROWN_TERRACOTTA.defaultBlockState();
      BlockState skin = Blocks.WHITE_TERRACOTTA.defaultBlockState();
      BlockState beard = Blocks.BLACK_CONCRETE.defaultBlockState();
      BlockState cape = Blocks.WHITE_CONCRETE.defaultBlockState();
      Vector3f fwd = DisplayFx.vec(facing((double)this.cinemaYaw));
      Vector3f side = new Vector3f(-fwd.z, 0.0F, fwd.x);
      int[][] parts = new int[][]{{-4, 0, -2, 4, 12, 4}, {0, 0, -2, 4, 12, 4}, {-4, 12, -2, 8, 12, 4}, {-8, 12, -2, 4, 12, 4}, {4, 12, -2, 4, 12, 4}, {-4, 24, -4, 8, 8, 8}, {-5, 8, 2, 10, 16, 2}};
      BlockState[] colors = new BlockState[]{legs, legs, shirt, shirt, shirt, skin, cape};
      List<NotchEntity.BodyVoxel> out = new ArrayList();

      for(int p = 0; p < parts.length; ++p) {
         int[] b = parts[p];

         for(int x = b[0]; x < b[0] + b[3]; x += 2) {
            for(int y = b[1]; y < b[1] + b[4]; y += 2) {
               for(int z = b[2]; z < b[2] + b[5]; z += 2) {
                  boolean surface = x == b[0] || x + 2 >= b[0] + b[3] || y == b[1] || y + 2 >= b[1] + b[4] || z == b[2] || z + 2 >= b[2] + b[5];
                  if (surface) {
                     BlockState color = colors[p];
                     if (p == 5 && y < 28 && z < -2) {
                        color = beard;
                     } else if ((p == 3 || p == 4) && y < 18) {
                        color = skin;
                     } else if (p < 2 && y < 2) {
                        color = beard;
                     }

                     float px = (float)(x + 1) / 16.0F;
                     float py = (float)(y + 1) / 16.0F;
                     float pz = (float)(z + 1) / 16.0F;
                     Vector3f at = (new Vector3f(side)).mul(-px).add((new Vector3f(fwd)).mul(-pz)).add(0.0F, py, 0.0F);
                     out.add(new NotchEntity.BodyVoxel(at, color, y));
                  }
               }
            }
         }
      }

      return out;
   }

   private void buildBody(ServerLevel level, int life) {
      float v = 0.125F;
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-this.cinemaYaw)));

      for(NotchEntity.BodyVoxel voxel : this.bodyVoxels()) {
         Vector3f at = voxel.at();
         Vector3f from = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() * 0.8F, this.random.nextFloat() - 0.5F)).normalize().mul(3.0F + this.random.nextFloat() * 3.0F).add(at);
         int arrive = 2 + voxel.y() * (life - 12) / 32 + this.random.nextInt(4);
         this.vfx().block(voxel.state(), this.position(), DisplayFx.Pose.box(from, rot, new Vector3f(0.0F, 0.0F, 0.0F))).key(arrive, DisplayFx.Pose.box(at, rot, new Vector3f(v, v, v)), 6).life(life + 1);
      }

   }

   private void dissolveBody(ServerLevel level, int spread) {
      float v = 0.125F;
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-this.cinemaYaw)));

      for(NotchEntity.BodyVoxel voxel : this.bodyVoxels()) {
         Vector3f at = voxel.at();
         int release = 3 + voxel.y() * spread / 32 + this.random.nextInt(4);
         Vector3f out = new Vector3f(at.x, 0.0F, at.z);
         if (out.lengthSquared() > 1.0E-4F) {
            out.normalize();
         }

         Vector3f drift = (new Vector3f(at)).add(out.mul(0.6F + this.random.nextFloat() * 1.4F)).add((this.random.nextFloat() - 0.5F) * 0.8F, 2.5F + this.random.nextFloat() * 3.5F, (this.random.nextFloat() - 0.5F) * 0.8F);
         Quaternionf spin = (new Quaternionf()).rotateXYZ(this.random.nextFloat() * 6.28F, this.random.nextFloat() * 6.28F, this.random.nextFloat() * 6.28F);
         this.vfx().block(voxel.state(), this.position(), DisplayFx.Pose.box(at, rot, new Vector3f(v, v, v))).key(release, DisplayFx.Pose.box((new Vector3f(at)).add(0.0F, 0.15F, 0.0F), rot, new Vector3f(v * 1.2F, v * 1.2F, v * 1.2F)), 2).block(release + 2, this.random.nextInt(3) == 0 ? NotchFx.LIGHT : NotchFx.GOLD).key(release + 3, DisplayFx.Pose.box(drift, spin, new Vector3f()), 18).life(release + 22);
      }

   }

   private void introRelease(ServerLevel level) {
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.HOSTILE, 2.0F, 0.8F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
      Vec3 ground = this.onGround(level, this.position());
      this.nfx().ring(ground, 0.5F, 16.0F, 12, NotchFx.GOLD, 0.6F);
      this.nfx().ring(ground, 0.5F, 11.0F, 14, NotchFx.WHITE, 0.3F);
      this.nfx().cracks(ground, 16, 3.0D, 9.0D, 70);
      this.nfx().sparks(this.position().add(0.0D, 1.3D, 0.0D), 36, 5.0D, 14);
      this.nfx().slashArc(this.chest(), this.getYRot(), 90.0F, 3.0F, 5.0F, 175.0F, 3, 8, 1.1F);
      this.effects.add(new NotchEntity.Ripple(ground, 10, 0.0F));

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(7.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.4D, 0.5D);
      }

      Component title = Component.literal("N O T C H").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD});
      Component subtitle = Component.translatable("title.legendarybosses.notch.subtitle").withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.ITALIC});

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

   private void checkPhaseThresholds() {
      if ((this.currentMove == null || !this.currentMove.cinematic()) && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         NotchEntity.Phase phase = this.getPhase();
         if (phase == NotchEntity.Phase.CREATOR && healthFraction <= 0.66F) {
            this.beginPhaseShift(NotchEntity.Phase.ARCHITECT);
         } else if (phase == NotchEntity.Phase.ARCHITECT && healthFraction <= 0.33F) {
            this.beginPhaseShift(NotchEntity.Phase.CREATIVE);
         }

      }
   }

   private void beginPhaseShift(NotchEntity.Phase next) {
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
      this.startMove(NotchEntity.Move.PHASE_SHIFT, this.getTarget());
   }

   private boolean tickPhaseShift(ServerLevel level, int k) {
      NotchEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      if (k == 0) {
         this.moveAnchor = this.onGround(level, this.position());
         this.cinemaYaw = this.getYRot();
         this.anim("phase");
         this.cinema(true);
         this.setNoGravity(false);
         this.setPos(this.moveAnchor.x, this.moveAnchor.y, this.moveAnchor.z);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
         this.nfx().gridSigil(this.moveAnchor, 4.0F, 90, next == NotchEntity.Phase.ARCHITECT ? Blocks.REDSTONE_BLOCK.defaultBlockState() : NotchFx.GOLD);
      }

      Vec3 anchor = this.moveAnchor;
      this.lockYaw(this.cinemaYaw);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k == 8) {
         this.pulse(1);
         Vec3 tip = anchor.add(this.forward().scale(1.6D));
         this.nfx().cracks(new Vec3(tip.x, anchor.y, tip.z), 10, 2.0D, 6.0D, 80);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.6F);
      }

      if (k > 8 && k < 50 && k % 2 == 0) {
         this.nfx().assemble(this.position().add(0.0D, 1.0D, 0.0D), 3, 6.0D, 10);
      }

      if (next == NotchEntity.Phase.ARCHITECT && k == 10) {
         for(int i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0D + (Math.PI / 8D);
            Vec3 base = this.onGround(level, anchor.add(Math.cos(a) * 11.0D, 0.0D, Math.sin(a) * 11.0D));
            this.nfx().redstoneLine(anchor, base, 12, 44, 80);
         }
      }

      if (next == NotchEntity.Phase.ARCHITECT && k >= 12 && k < 48 && k % 4 == 0) {
         int layer = (k - 12) / 4;

         for(int i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0D + (Math.PI / 8D);
            double x = anchor.x + Math.cos(a) * 11.0D;
            double z = anchor.z + Math.sin(a) * 11.0D;
            BlockPos base = BlockPos.containing(x, this.groundY(level, x, z, anchor.y), z);
            BlockState state = layer == 7 ? (BlockState)Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true) : (layer == 6 ? Blocks.REDSTONE_BLOCK.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
            if (layer < 8) {
               this.create(level, base.above(layer), state, 900, false);
            }

            if (layer == 0) {
               this.nfx().selectBlock(base, 30);
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 2.0F, 0.6F + (float)layer * 0.08F);
      }

      if (next == NotchEntity.Phase.CREATIVE && k == 12) {
         Component line = Component.translatable("message.legendarybosses.notch.gamemode").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC});

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(line);
         }

         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.HOSTILE, 2.0F, 1.0F);
      }

      if (next == NotchEntity.Phase.CREATIVE && k > 12 && k < 50 && k % 5 == 0) {
         this.nfx().ring(anchor, 9.0F, 0.5F, 10, NotchFx.WHITE, 0.2F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2.0F, 0.6F + (float)k / 60.0F);
      }

      if (k == 50) {
         this.phaseBurst(level);
      }

      if (k > 50 && next == NotchEntity.Phase.CREATIVE) {
         this.setNoGravity(true);
         this.setPos(anchor.x, anchor.y + Math.min(2.0D, (double)(k - 50) / 12.0D * 2.0D), anchor.z);
      }

      return k >= 90;
   }

   private void phaseBurst(ServerLevel level) {
      NotchEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      this.pendingPhase = null;
      this.setPhase(next);
      this.pulse(3);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.HOSTILE, 2.0F, next == NotchEntity.Phase.CREATIVE ? 1.2F : 0.9F);
      level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
      Vec3 ground = this.moveAnchor != null ? this.moveAnchor : this.position();
      this.nfx().ring(ground, 0.5F, 16.0F, 10, next == NotchEntity.Phase.ARCHITECT ? Blocks.REDSTONE_BLOCK.defaultBlockState() : NotchFx.GOLD, 0.6F);
      this.nfx().ring(ground, 0.5F, 12.0F, 14, NotchFx.WHITE, 0.3F);
      this.nfx().cracks(ground, 16, 3.0D, 9.0D, 60);
      this.nfx().sparks(this.position().add(0.0D, 1.2D, 0.0D), 40, 6.0D, 14);
      this.nfx().slashArc(this.chest(), this.getYRot(), 0.0F, 3.2F, -90.0F, 270.0F, 5, 8, 1.0F);
      this.effects.add(new NotchEntity.Ripple(ground, 8, 0.4F));

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(8.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.2D, 0.55D);
      }

      String messageKey = next == NotchEntity.Phase.ARCHITECT ? "message.legendarybosses.notch.phase_architect" : "message.legendarybosses.notch.phase_creative";

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable(messageKey));
      }

      if (next == NotchEntity.Phase.ARCHITECT) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 0, false, false));
      } else if (next == NotchEntity.Phase.CREATIVE) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 1, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
         this.hotbarShotTimer = 50;
         this.startCreativeShield(level);
      }

   }

   private void startCreativeShield(ServerLevel level) {
      this.creativeShieldTicks = 1200;
      this.refreshBossBarName();
      level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 1.2F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.HOSTILE, 2.0F, 0.8F);
      this.nfx().sparks(this.chest(), 30, 3.0D, 16);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.invulnerable_start").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
      }

   }

   private void tickCreativeShield(ServerLevel level) {
      if (this.creativeShieldTicks > 0) {
         --this.creativeShieldTicks;
         if (this.creativeShieldTicks % 2 == 0) {
            Vec3 center = this.chest();
            double spin = (double)this.tickCount * 0.15D;

            for(int i = 0; i < 6; ++i) {
               double a = spin + (double)i * Math.PI / 3.0D;
               double y = Math.sin(spin * 0.7D + (double)i) * 1.1D;
               double r = Math.sqrt(Math.max(0.0D, 2.5600000000000005D - y * y));
               level.sendParticles(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON, center.x + Math.cos(a) * r, center.y + y, center.z + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
         }

         if (this.creativeShieldTicks % 20 == 0) {
            this.refreshBossBarName();
         }

         if (this.creativeShieldTicks == 0) {
            this.refreshBossBarName();
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 1.0F);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.2D, this.getZ(), 60, 0.8D, 0.9D, 0.8D, 0.15D);
            this.nfx().sparks(this.chest(), 40, 4.0D, 14);

            for(ServerPlayer player : this.getBossBarPlayers()) {
               player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.invulnerable_end").withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.BOLD}));
            }
         }

      }
   }

   private void deflectHit(ServerLevel level, DamageSource source) {
      Entity attacker = source.getDirectEntity() != null ? source.getDirectEntity() : source.getEntity();
      Vec3 at = attacker != null ? this.chest().add(attacker.position().add(0.0D, (double)attacker.getBbHeight() * 0.5D, 0.0D).subtract(this.chest()).normalize().scale(1.4D)) : this.chest();
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 12, 0.15D, 0.15D, 0.15D, 0.25D);
      level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 6, 0.1D, 0.1D, 0.1D, 0.08D);
      level.playSound((Player)null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.8F);
      Entity var6 = source.getEntity();
      if (var6 instanceof ServerPlayer player) {
         player.displayClientMessage(Component.translatable("message.legendarybosses.notch.invulnerable_hit", new Object[]{Mth.ceil((float)this.creativeShieldTicks / 20.0F)}).withStyle(ChatFormatting.GOLD), true);
      }

   }

   public void die(DamageSource source) {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != NotchEntity.Move.DEATH) {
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

      for(NotchEntity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();
      this.vfx().clear();
      this.startMove(NotchEntity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      int slam = 92;
      int dissolve = 104;
      if (k == 0) {
         this.moveAnchor = this.onGround(level, this.position());
         this.cinemaYaw = this.getYRot();
         this.anim("death");
         this.cinema(true);
         this.setNoGravity(false);
         this.setPos(this.moveAnchor.x, this.moveAnchor.y, this.moveAnchor.z);
         this.pulse(3);
         level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.2D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.7F);
         this.nfx().sparks(this.chest(), 24, 3.0D, 10);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.death_line").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.ITALIC}));
         }
      }

      this.lockYaw(this.cinemaYaw);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      Vec3 front = facing((double)this.cinemaYaw);
      if (k > 0 && k <= 10) {
         Vec3 next = this.moveAnchor.add(front.scale(-2.2D * (double)Mth.sin((float)((double)k / 10.0D * Math.PI * 0.5D))));
         Vec3 g = this.onGround(level, next);
         if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(g))) {
            this.setPos(g.x, g.y, g.z);
         }

         if (k >= 6) {
            Vec3 tip = this.onGround(level, this.position().add(front.scale(1.4D)));
            this.groundBurst(level, tip, 3);
            level.sendParticles(ParticleTypes.CRIT, tip.x, tip.y + 0.2D, tip.z, 4, 0.2D, 0.1D, 0.2D, 0.2D);
         }
      }

      if (k == 10) {
         this.pulse(1);
         Vec3 tip = this.onGround(level, this.position().add(front.scale(1.4D)));
         this.nfx().cracks(tip, 9, 1.0D, 3.0D, 80);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      Vec3 ground = this.onGround(level, this.position());
      if (k > 12 && k < 28 && k % 8 == 4) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      Vec3 tip = this.position().add(front.scale(0.3D)).add(0.0D, 3.9D, 0.0D);
      if (k == 28) {
         this.hotbarHalo(level, slam - 28);
         this.nfx().gridSigil(ground, 6.0F, slam - 28 + 16, NotchFx.GOLD);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.6F);
      }

      if (k == 60) {
         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.death_line2").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.ITALIC}));
         }
      }

      if (k >= 32 && k < slam - 4) {
         if (k % 2 == 0) {
            for(CreationBlocks.Taken taken : CreationBlocks.restoreSome(level, this.getUUID(), 6)) {
               this.nfx().thrownBlock(taken.state(), Vec3.atCenterOf(taken.pos()), tip, 2.0D, 12 + this.random.nextInt(8), 0.7F);
            }

            for(int i = 0; i < 2; ++i) {
               double a = this.random.nextDouble() * Math.PI * 2.0D;
               double d = 5.0D + this.random.nextDouble() * 9.0D;
               Vec3 g = this.onGround(level, ground.add(Math.cos(a) * d, 0.0D, Math.sin(a) * d));
               BlockState state = level.getBlockState(BlockPos.containing(g.x, g.y - 0.5D, g.z));
               if (!state.isAir() && state.getRenderShape() == RenderShape.MODEL) {
                  this.nfx().thrownBlock(state, g.add(0.0D, -0.5D, 0.0D), tip, 3.0D, 14 + this.random.nextInt(8), 0.5F);
               }
            }
         }

         if (k % 3 == 0) {
            this.nfx().assemble(tip, 3, 1.6D, 5);
            level.sendParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 2, 0.3D, 0.3D, 0.3D, 0.02D);
         }

         if (k % 4 == 0) {
            level.playSound((Player)null, BlockPos.containing(tip), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2.5F, 0.5F + (float)(k - 32) / 40.0F);
         }
      }

      if (k == slam - 6) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3.0F, 0.5F);
      }

      if (k == slam) {
         this.pulse(3);
         level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 2, 0.3D, 0.3D, 0.3D, 0.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.HOSTILE, 3.0F, 0.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3.0F, 0.6F);
         Vec3 hit = this.onGround(level, this.position().add(front.scale(2.0D)));
         this.nfx().slashArc(this.chest(), this.cinemaYaw, 90.0F, 3.2F, 5.0F, 172.0F, 2, 8, 1.2F);
         this.nfx().ring(ground, 0.5F, 22.0F, 16, NotchFx.GOLD, 0.6F);
         this.nfx().ring(ground, 0.5F, 15.0F, 18, NotchFx.WHITE, 0.3F);
         this.nfx().cracks(hit, 14, 2.0D, 6.0D, 46);
         this.nfx().sparks(hit.add(0.0D, 0.5D, 0.0D), 30, 4.0D, 12);
         this.effects.add(new NotchEntity.Bloom(ground, 16, 48));
         CreationBlocks.restoreAll(level, this.getUUID());

         for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(6.0D))) {
            this.knock(victim, horizontal(victim.position().subtract(this.position())), 0.9D, 0.4D);
         }
      }

      if (k == dissolve) {
         this.setInvisible(true);
         this.dissolveBody(level, 30);
         Vec3 hand = this.position().add(this.right().scale(0.4D)).add(front.scale(0.6D)).add(0.0D, 0.7D, 0.0D);
         this.nfx().crumble(hand, new BlockState[]{NotchFx.GOLD, Blocks.DIAMOND_BLOCK.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState()}, 18, 2.0D, 26);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.5F, 0.8F);
         this.firstBlock(level, this.position().add(0.0D, 1.2D, 0.0D), 44);
      }

      if (k > dissolve && k < dissolve + 34 && k % 3 == 0) {
         level.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 0.3D + (double)(k - dissolve) / 16.0D, this.getZ(), 6, 0.4D, 0.3D, 0.4D, 0.05D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5F, 1.0F + (float)(k - dissolve) / 30.0F);
      }

      if (k == dissolve + 16) {
         Component title = Component.literal("THE END").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD});
         Component subtitle = Component.translatable("title.legendarybosses.notch.end_subtitle").withStyle(new ChatFormatting[]{ChatFormatting.YELLOW, ChatFormatting.ITALIC});

         for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0D))) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 30));
            player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            player.connection.send(new ClientboundSetTitleTextPacket(title));
         }
      }

      if (k == 150) {
         this.deathClimax(level);
      }

      return false;
   }

   private void hotbarHalo(ServerLevel level, int hold) {
      Vec3 center = this.position().add(0.0D, 4.6D, 0.0D);
      Vector3f fwd = DisplayFx.vec(facing((double)this.cinemaYaw));
      Vector3f right = new Vector3f(-fwd.z, 0.0F, fwd.x);

      for(int i = 0; i < HOTBAR.length; ++i) {
         Vec3 start = this.hotbarSlot(i).subtract(center);
         float s = 0.35F;
         DisplayFx.Handle h = this.vfx().block(HOTBAR[i], center, DisplayFx.Pose.box(DisplayFx.vec(start), new Quaternionf(), new Vector3f(0.25F, 0.25F, 0.25F)));

         for(int t = 4; t <= hold; t += 4) {
            double a = Math.toRadians((double)i * 40.0D + (double)t * 6.0D);
            float r = t < 16 ? 1.8F * (float)t / 16.0F + 0.4F : 2.2F;
            Vector3f p = (new Vector3f(fwd)).mul((float)Math.cos(a) * r).add((new Vector3f(right)).mul((float)Math.sin(a) * r));
            h.key(t - 3, DisplayFx.Pose.box(p, (new Quaternionf()).rotateY((float)a), new Vector3f(s, s, s)), 4);
         }

         double a = Math.toRadians((double)i * 40.0D + (double)hold * 6.0D);
         Vector3f burst = (new Vector3f(fwd)).mul((float)Math.cos(a) * 10.0F).add((new Vector3f(right)).mul((float)Math.sin(a) * 10.0F)).add(0.0F, 2.0F, 0.0F);
         h.key(hold + 1, DisplayFx.Pose.box(burst, (new Quaternionf()).rotateXYZ(3.0F, 2.0F, 1.0F), new Vector3f()), 12).life(hold + 14);
      }

   }

   private void firstBlock(ServerLevel level, Vec3 at, int life) {
      BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
      float s = 0.5F;
      DisplayFx.Handle h = this.vfx().block(grass, at, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f())).key(2, DisplayFx.Pose.box(new Vector3f(0.0F, 0.2F, 0.0F), (new Quaternionf()).rotateY(0.3F), new Vector3f(s, s, s)), 8);

      for(int t = 12; t < life - 12; t += 6) {
         h.key(t, DisplayFx.Pose.box(new Vector3f(0.0F, 0.2F + 0.1F * Mth.sin((float)t * 0.2F), 0.0F), (new Quaternionf()).rotateY(0.3F + (float)t * 0.12F).rotateX(0.35F), new Vector3f(s, s, s)), 6);
      }

      double drop = at.y - this.groundY(level, at.x, at.z, at.y);
      h.key(life - 12, DisplayFx.Pose.box(new Vector3f(0.0F, (float)(-drop) + s / 2.0F, 0.0F), (new Quaternionf()).rotateY(0.3F + (float)life * 0.12F), new Vector3f(s, s, s)), 5).key(life - 5, DisplayFx.Pose.box(new Vector3f(0.0F, (float)(-drop), 0.0F), new Quaternionf(), new Vector3f()), 5).life(life);
      this.later(life - 7, () -> {
         level.playSound((Player)null, BlockPos.containing(at), SoundEvents.GRASS_PLACE, SoundSource.HOSTILE, 2.0F, 0.8F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, grass), at.x, at.y - drop + 0.2D, at.z, 16, 0.2D, 0.1D, 0.2D, 0.1D);
      });
   }

   private void deathClimax(ServerLevel level) {
      this.cinema(false);
      CreationBlocks.restoreAll(level, this.getUUID());
      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable("message.legendarybosses.notch.defeated").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_notch");
         }
      }

      level.playSound((Player)null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.HOSTILE, 2.0F, 1.2F);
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

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         CreationBlocks.restoreAll(serverLevel, this.getUUID());

         for(NotchEntity.Effect effect : this.effects) {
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
         for(NotchEntity.Effect effect : new ArrayList<NotchEntity.Effect>(this.effects)) {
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
      return this.level().getEntitiesOfClass(LivingEntity.class, area, (e) -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof NotchEntity));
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

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 2.5D, range))) {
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

   private static double floorBelow(ServerLevel level, double x, double y, double z, int depth) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int start = Mth.floor(y);

      for(int by = start; by >= start - depth; --by) {
         cursor.set(Mth.floor(x), by, Mth.floor(z));
         if (!level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) {
            return (double)by + 1.0D;
         }
      }

      return Double.NaN;
   }

   private void tickStuckWatch(ServerLevel level, LivingEntity target) {
      if (this.currentMove != null && this.currentMove.cinematic()) {
         this.stuckTicks = 0;
      } else {
         boolean inWall = this.isInWall();
         boolean lost = this.currentMove == null && target != null && target.isAlive() && (horizontal(target.position().subtract(this.position())).length() > 40.0D || Math.abs(target.getY() - this.getY()) > 12.0D);
         this.stuckTicks = !inWall && !lost ? 0 : this.stuckTicks + 1;
         if (this.stuckTicks >= (inWall ? 6 : 30)) {
            this.stuckTicks = 0;
            if (inWall && !lost) {
               for(int dy = 1; dy <= 12; ++dy) {
                  if (level.noCollision(this, this.getBoundingBox().move(0.0D, (double)dy, 0.0D))) {
                     this.teleportTo(this.getX(), this.getY() + (double)dy, this.getZ());
                     return;
                  }
               }
            }

            if (target != null) {
               this.rescueBlink(level, target);
            }

         }
      }
   }

   private void rescueBlink(ServerLevel level, LivingEntity target) {
      for(int i = 0; i < 12; ++i) {
         double a = this.random.nextDouble() * Math.PI * 2.0D;
         double d = 3.0D + this.random.nextDouble() * 2.0D;
         double x = target.getX() + Math.cos(a) * d;
         double z = target.getZ() + Math.sin(a) * d;
         double floor = floorBelow(level, x, target.getY() + 2.0D, z, 8);
         if (!Double.isNaN(floor)) {
            double y = floor + (this.creative() ? 2.0D : 0.0D);
            AABB box = this.getDimensions(this.getPose()).makeBoundingBox(new Vec3(x, y, z));
            if (level.noCollision(this, box)) {
               this.nfx().sparks(this.position().add(0.0D, 1.0D, 0.0D), 16, 2.0D, 8);
               this.teleportTo(x, y, z);
               this.setDeltaMovement(Vec3.ZERO);
               this.getNavigation().stop();
               this.nfx().assemble(this.position().add(0.0D, 1.0D, 0.0D), 16, 2.5D, 6);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 1.2F, 1.6F);
               this.faceTowards(target);
               return;
            }
         }
      }

   }

   private double groundY(ServerLevel level, double x, double z, double refY) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int top = Mth.floor(refY) + 3;
      boolean aboveOpen = true;

      for(int y = top; y >= top - 12; --y) {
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
         } else if (this.creativeShieldTicks > 0 && !bypass) {
            Level var11 = this.level();
            if (var11 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var11;
               if (this.invulnerableTime <= 10) {
                  this.invulnerableTime = 20;
                  this.deflectHit(serverLevel, source);
               }
            }

            return false;
         } else if (this.guardBlocks(source)) {
            return false;
         } else {
            Level _pm3 = this.level();
            if (_pm3 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)_pm3;
               Entity var12 = source.getDirectEntity();
               if (var12 instanceof Projectile) {
                  Projectile projectile = (Projectile)var12;
                  if (!bypass && this.random.nextFloat() < 0.35F) {
                     this.placeShotBlocker(serverLevel, projectile.position());
                     return false;
                  }
               }
            }

            Player finisher = bypass ? null : this.execution.finisher(source, this.currentMove == NotchEntity.Move.BROKEN, this.moveTick);
            if (finisher != null) {
               amount = this.execution.finishingDamage(amount);
            } else if (this.currentMove == NotchEntity.Move.BROKEN || this.currentMove == NotchEntity.Move.EXECUTED) {
               amount *= 1.5F;
            }

            boolean hurt = super.hurt(source, amount);
            if (hurt && finisher != null && this.currentMove == NotchEntity.Move.BROKEN && !this.isDeadOrDying()) {
               Level var7 = this.level();
               if (var7 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var7;
                  this.finishMove(serverLevel);
                  this.execution.begin(finisher);
                  this.startMove(NotchEntity.Move.EXECUTED, this.getTarget());
               }
            }

            return hurt;
         }
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 6, 0.15D, 0.15D, 0.15D, 0.2D);
      if (extras) {
         this.placeShotBlocker(level, at);
      }

   }

   private void placeShotBlocker(ServerLevel level, Vec3 at) {
      Quaternionf none = new Quaternionf();
      this.vfx().block(this.wallBlock(), at, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(0.0F, 0.0F, 0.0F))).key(1, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(0.9F, 0.9F, 0.9F)), 2).key(10, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(0.0F, 0.0F, 0.0F)), 4).life(15);
      level.playSound((Player)null, BlockPos.containing(at), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.2F, 1.0F);
   }

   private void tickFlightWatch(ServerPlayer target) {
      boolean airborne = !target.onGround() && !target.isInWater() && !target.isInLava() && !target.onClimbable() && target.getVehicle() == null && !target.hasEffect(MobEffects.SLOW_FALLING) && !target.hasEffect(MobEffects.LEVITATION);
      boolean launchedByUs = this.currentMove != null && this.currentMove != NotchEntity.Move.PICK_BLOCK && this.currentMove != NotchEntity.Move.HOTBAR_VOLLEY;
      if (airborne && !launchedByUs && target.fallDistance <= 0.05F) {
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
         this.anim("place");
         serverLevel.playSound((Player)null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 1.2F);
         this.nfx().popBlock(target.blockPosition().above(2), this.wallBlock());
         target.sendSystemMessage(Component.translatable("message.legendarybosses.notch.no_fly." + this.random.nextInt(3)));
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
         this.anim("place");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.8F, 0.7F);
         this.nfx().outline(target.position().subtract(0.6D, 0.0D, 0.6D), target.position().add(0.6D, 2.0D, 0.6D), NotchFx.OUTLINE, 0.05F, 3, 30);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.notch.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
   }

   private final class ApproachGoal extends Goal {
      ApproachGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = NotchEntity.this.getTarget();
         return target != null && target.isAlive() && NotchEntity.this.currentMove == null && !NotchEntity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void stop() {
         NotchEntity.this.getNavigation().stop();
      }

      public void tick() {
         LivingEntity target = NotchEntity.this.getTarget();
         if (target != null) {
            NotchEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = (double)NotchEntity.this.distanceTo(target);
            if (!NotchEntity.this.creative()) {
               if (dist < 2.8D) {
                  NotchEntity.this.getNavigation().stop();
               } else {
                  NotchEntity.this.getNavigation().moveTo(target, dist > 8.0D ? 1.45D : 1.1D);
               }

            } else {
               NotchEntity.this.getNavigation().stop();
               Vec3 to = NotchEntity.horizontal(target.position().subtract(NotchEntity.this.position()));
               Vec3 want = !(dist < 3.0D) && !(to.lengthSqr() < 1.0E-4D) ? NotchEntity.this.position().add(to.normalize().scale(Math.min(0.7D, (dist - 2.5D) * 0.25D))) : NotchEntity.this.position();
               double floor = NotchEntity.floorBelow((ServerLevel)NotchEntity.this.level(), NotchEntity.this.getX(), NotchEntity.this.getY(), NotchEntity.this.getZ(), 40);
               double y = Double.isNaN(floor) ? target.getY() + 1.0D : Math.max(floor + 2.0D, target.getY() + 1.0D);
               y = Math.min(y, target.getY() + 4.0D);
               NotchEntity.this.setDeltaMovement(new Vec3(want.x - NotchEntity.this.getX(), (y - NotchEntity.this.getY()) * 0.15D, want.z - NotchEntity.this.getZ()));
               NotchEntity.this.turnToward(target, 30.0F);
            }
         }
      }
   }

   private final class BlockImpact extends NotchEntity.Effect {
      private final Vec3 ground;
      private final BlockState block;
      private final int delay;
      private final boolean place;

      BlockImpact(Vec3 ground, BlockState block, int delay, boolean place) {
         this.ground = ground;
         this.block = block;
         this.delay = delay;
         this.place = place;
      }

      boolean tick(ServerLevel level) {
         if (this.age < this.delay) {
            return false;
         } else {
            BlockPos pos = BlockPos.containing(this.ground.x, this.ground.y + 0.1D, this.ground.z);
            if (this.block.is(Blocks.TNT)) {
               NotchEntity.this.effects.add(NotchEntity.this.new TntBlast(this.ground.add(0.0D, 0.5D, 0.0D), 0, 2.6D, 1.0F));
               return true;
            } else {
               level.playSound((Player)null, pos, this.block.getSoundType().getPlaceSound(), SoundSource.HOSTILE, 1.6F, 0.6F);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.block), this.ground.x, this.ground.y + 0.3D, this.ground.z, 20, 0.4D, 0.2D, 0.4D, 0.15D);

               for(LivingEntity victim : NotchEntity.this.victims((new AABB(this.ground, this.ground)).inflate(1.6D, 2.0D, 1.6D))) {
                  if (NotchEntity.this.strike(victim, this.place ? 1.0F : 0.7F)) {
                     Vec3 away = NotchEntity.horizontal(victim.position().subtract(this.ground));
                     NotchEntity.this.knock(victim, away.lengthSqr() < 1.0E-4D ? NotchEntity.this.forward() : away, 0.6D, 0.45D);
                  }
               }

               if (this.place) {
                  NotchEntity.this.create(level, pos, this.block.is(Blocks.CRAFTING_TABLE) ? Blocks.OAK_PLANKS.defaultBlockState() : this.block, 100 + NotchEntity.this.random.nextInt(40), false);
               }

               return true;
            }
         }
      }
   }

   private final class Bloom extends NotchEntity.Effect {
      private final Vec3 center;
      private final int max;
      private final int until;

      Bloom(Vec3 center, int max, int until) {
         this.center = center;
         this.max = max;
         this.until = until;
      }

      boolean tick(ServerLevel level) {
         int r = this.age + 1;
         if (r > this.max) {
            return true;
         } else {
            BlockState[] flowers = new BlockState[]{Blocks.POPPY.defaultBlockState(), Blocks.DANDELION.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(), Blocks.ALLIUM.defaultBlockState(), Blocks.GRASS.defaultBlockState(), Blocks.GRASS.defaultBlockState()};
            int points = Math.max(6, (int)((float)r * 2.5F));
            int life = Math.max(10, this.until - this.age);

            for(int i = 0; i < points; ++i) {
               double a = ((double)i + NotchEntity.this.random.nextDouble() * 0.5D) * Math.PI * 2.0D / (double)points;
               double d = (double)r - 0.5D + NotchEntity.this.random.nextDouble();
               double x = this.center.x + Math.cos(a) * d;
               double z = this.center.z + Math.sin(a) * d;
               double gy = NotchEntity.this.groundY(level, x, z, this.center.y);
               BlockState below = level.getBlockState(BlockPos.containing(x, gy - 0.5D, z));
               if (!below.isAir() && level.getBlockState(BlockPos.containing(x, gy + 0.5D, z)).isAir()) {
                  Vec3 at = new Vec3(x, gy, z);
                  Quaternionf rot = (new Quaternionf()).rotateY(NotchEntity.this.random.nextFloat() * 6.28F);
                  float s = 0.8F + NotchEntity.this.random.nextFloat() * 0.3F;
                  NotchEntity.this.vfx().block(flowers[NotchEntity.this.random.nextInt(flowers.length)], at, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), rot, new Vector3f())).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, s * 0.55F, 0.0F), rot, new Vector3f(s * 1.1F, s * 1.1F, s * 1.1F)), 3).key(4, DisplayFx.Pose.box(new Vector3f(0.0F, s * 0.5F, 0.0F), rot, new Vector3f(s, s, s)), 3).key(life - 6, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), rot, new Vector3f()), 6).life(life);
               }
            }

            if (r % 3 == 0) {
               level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.center.x, this.center.y + 0.3D, this.center.z, r * 3, (double)r * 0.7D, 0.1D, (double)r * 0.7D, 0.0D);
               level.playSound((Player)null, BlockPos.containing(this.center), SoundEvents.AZALEA_PLACE, SoundSource.HOSTILE, 1.5F, 0.8F + (float)r / 20.0F);
            }

            return false;
         }
      }
   }

   private static record BodyVoxel(Vector3f at, BlockState state, int y) {
   }

   private abstract static class Effect {
      int age;

      abstract boolean tick(ServerLevel var1);

      void discard() {
      }
   }

   private static final class Later extends NotchEntity.Effect {
      private final int delay;
      private final Runnable action;

      Later(int delay, Runnable action) {
         this.delay = delay;
         this.action = action;
      }

      boolean tick(ServerLevel level) {
         if (this.age >= this.delay) {
            this.action.run();
            return true;
         } else {
            return false;
         }
      }
   }

   private static enum Move {
      PICK_COMBO(0, 0.0D, 4.8D, 18, 10, (String)null),
      BLOCK_SURF(0, 8.0D, 34.0D, 70, 10, (String)null),
      PILLAR_WAVE(0, 4.0D, 24.0D, 150, 6, "pillar_wave"),
      GENESIS_SLAM(0, 0.0D, 6.5D, 160, 6, "genesis_slam"),
      BUILD_CAGE(0, 0.0D, 18.0D, 240, 5, "cage"),
      HOTBAR_VOLLEY(0, 6.0D, 30.0D, 140, 7, "hotbar_volley"),
      PISTON_CRUSH(1, 0.0D, 24.0D, 220, 6, "piston_crush"),
      TNT_CANNON(1, 6.0D, 30.0D, 260, 5, "tnt_cannon"),
      DISPENSERS(1, 0.0D, 24.0D, 260, 5, "dispensers"),
      PICK_BLOCK(1, 12.0D, 48.0D, 240, 5, "pick_block"),
      IRON_GOLEM(1, 0.0D, 28.0D, 520, 4, "iron_golem"),
      FILL(2, 0.0D, 40.0D, 640, 3, "fill"),
      ANVIL_RAIN(2, 0.0D, 30.0D, 280, 5, "anvil_rain"),
      GENESIS(2, 4.0D, 30.0D, 480, 4, "genesis"),
      WORLD_REGEN(2, 0.0D, 40.0D, 700, 3, "world_regen"),
      DOOMSDAY(1, 0.0D, 30.0D, 700, 3, "doomsday"),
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
         return this.cinematic() || this == FILL || this == WORLD_REGEN || this == BROKEN || this == EXECUTED;
      }

      boolean cinematic() {
         return this == INTRO || this == PHASE_SHIFT || this == DEATH;
      }

      boolean ranged() {
         return this == HOTBAR_VOLLEY || this == PILLAR_WAVE || this == TNT_CANNON || this == DISPENSERS;
      }

      boolean setPiece() {
         return this.cinematic() || this == FILL || this == WORLD_REGEN || this == GENESIS || this == IRON_GOLEM;
      }

      // $FF: synthetic method
      private static NotchEntity.Move[] $values() {
         return new NotchEntity.Move[]{PICK_COMBO, BLOCK_SURF, PILLAR_WAVE, GENESIS_SLAM, BUILD_CAGE, HOTBAR_VOLLEY, PISTON_CRUSH, TNT_CANNON, DISPENSERS, PICK_BLOCK, IRON_GOLEM, FILL, ANVIL_RAIN, GENESIS, WORLD_REGEN, DOOMSDAY, INTRO, PHASE_SHIFT, DEATH, BROKEN, EXECUTED};
      }
   }

   public static enum Phase {
      CREATOR,
      ARCHITECT,
      CREATIVE;

      // $FF: synthetic method
      private static NotchEntity.Phase[] $values() {
         return new NotchEntity.Phase[]{CREATOR, ARCHITECT, CREATIVE};
      }
   }

   private final class PillarLine extends NotchEntity.Effect {
      private final int length;
      private final LivingEntity hunt;
      private final Set<Integer> hit = new HashSet();
      private Vec3 dir;
      private Vec3 head;
      private double refY;

      PillarLine(Vec3 origin, Vec3 dir, int length, LivingEntity hunt) {
         this.dir = dir.normalize();
         this.length = length;
         this.hunt = hunt;
         this.head = origin;
         this.refY = origin.y;
      }

      boolean tick(ServerLevel level) {
         if (this.age >= this.length) {
            return true;
         } else {
            if (this.hunt != null && this.hunt.isAlive() && this.age > 2) {
               Vec3 want = NotchEntity.horizontal(this.hunt.position().subtract(this.head));
               if (want.lengthSqr() > 1.0D) {
                  this.dir = this.dir.add(want.normalize().subtract(this.dir).scale(0.15D)).normalize();
               }
            }

            this.head = this.head.add(this.dir);
            double gy = NotchEntity.this.groundY(level, this.head.x, this.head.z, this.refY);
            if (gy - this.refY > 2.5D) {
               return true;
            } else {
               this.refY = gy;
               Vec3 g = new Vec3(this.head.x, gy, this.head.z);
               int h = 2 + NotchEntity.this.random.nextInt(2);
               BlockState state = this.age % 4 == 3 ? NotchEntity.this.accentBlock() : NotchEntity.this.wallBlock();
               NotchEntity.this.nfx().column(g, 1.2F, (float)h + 0.6F, state, 2, 3, 3);
               NotchEntity.this.groundBurst(level, g, 2);
               if (this.age % 2 == 0) {
                  level.playSound((Player)null, BlockPos.containing(g), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.4F, 0.6F);
               }

               for(LivingEntity victim : NotchEntity.this.victims(new AABB(g.x - 1.0D, gy - 0.5D, g.z - 1.0D, g.x + 1.0D, gy + 2.5D, g.z + 1.0D))) {
                  if (this.hit.add(victim.getId()) && NotchEntity.this.strike(victim, 1.1F)) {
                     victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3D, 0.95D, victim.getDeltaMovement().z * 0.3D);
                     victim.hurtMarked = true;
                  }
               }

               BlockPos base = BlockPos.containing(g.x, gy + 0.1D, g.z);
               NotchEntity.this.later(3, () -> {
                  for(int y = 0; y < h && NotchEntity.this.create(level, base.above(y), state, 70 + NotchEntity.this.random.nextInt(20), false); ++y) {
                  }

               });
               return false;
            }
         }
      }
   }

   private final class Ripple extends NotchEntity.Effect {
      private final Vec3 center;
      private final int max;
      private final float multiplier;
      private final Set<Integer> hit = new HashSet();

      Ripple(Vec3 center, int max, float multiplier) {
         this.center = center;
         this.max = max;
         this.multiplier = multiplier;
      }

      boolean tick(ServerLevel level) {
         int r = this.age + 1;
         if (r > this.max) {
            return true;
         } else {
            Set<BlockPos> done = new HashSet();
            int points = Math.max(8, r * 7);

            for(int i = 0; i < points; ++i) {
               double a = (double)i * Math.PI * 2.0D / (double)points;
               double x = this.center.x + Math.cos(a) * (double)r;
               double z = this.center.z + Math.sin(a) * (double)r;
               BlockPos top = BlockPos.containing(x, NotchEntity.this.groundY(level, x, z, this.center.y) - 0.5D, z);
               if (done.add(top)) {
                  BlockState state = level.getBlockState(top);
                  if (!state.isAir() && state.getRenderShape() == RenderShape.MODEL) {
                     Vec3 c = Vec3.atCenterOf(top);
                     Quaternionf tilt = (new Quaternionf()).rotateY((float)(-a)).rotateZ((float)Math.toRadians(-14.0D));
                     Quaternionf none = new Quaternionf();
                     float lift = 0.8F + NotchEntity.this.random.nextFloat() * 0.4F;
                     NotchEntity.this.vfx().block(state, c, DisplayFx.Pose.box(new Vector3f(0.0F, 0.01F, 0.0F), none, new Vector3f(1.01F, 1.01F, 1.01F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, lift, 0.0F), tilt, new Vector3f(1.01F, 1.01F, 1.01F)), 2).key(3, DisplayFx.Pose.box(new Vector3f(0.0F, 0.01F, 0.0F), none, new Vector3f(1.01F, 1.01F, 1.01F)), 3).life(7);
                  }
               }
            }

            if (r % 2 == 0) {
               level.playSound((Player)null, BlockPos.containing(this.center), SoundEvents.STONE_STEP, SoundSource.HOSTILE, 2.0F, 0.5F);
            }

            if (this.multiplier > 0.0F) {
               for(LivingEntity victim : NotchEntity.this.victims((new AABB(this.center, this.center)).inflate((double)r + 1.0D, 2.5D, (double)r + 1.0D))) {
                  double d = NotchEntity.horizontal(victim.position().subtract(this.center)).length();
                  if (Math.abs(d - (double)r) < 0.9D && victim.onGround() && this.hit.add(victim.getId()) && NotchEntity.this.strike(victim, this.multiplier)) {
                     Vec3 away = NotchEntity.horizontal(victim.position().subtract(this.center));
                     NotchEntity.this.knock(victim, away.lengthSqr() < 1.0E-4D ? NotchEntity.this.forward() : away, 0.6D, 0.85D);
                  }
               }
            }

            return false;
         }
      }
   }

   private final class TntBlast extends NotchEntity.Effect {
      private final Vec3 at;
      private final int fuse;
      private final double radius;
      private final float multiplier;

      TntBlast(Vec3 at, int fuse, double radius, float multiplier) {
         this.at = at;
         this.fuse = fuse;
         this.radius = radius;
         this.multiplier = multiplier;
      }

      boolean tick(ServerLevel level) {
         if (this.age < this.fuse) {
            if (this.age % 4 == 0) {
               level.sendParticles(ParticleTypes.SMOKE, this.at.x, this.at.y + 0.6D, this.at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            return false;
         } else {
            level.playSound((Player)null, BlockPos.containing(this.at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 0.9F + NotchEntity.this.random.nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.at.x, this.at.y, this.at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            NotchEntity.this.nfx().ring(new Vec3(this.at.x, this.at.y - 0.5D, this.at.z), 0.3F, (float)this.radius + 0.5F, 4, NotchFx.WHITE, 0.25F);

            for(LivingEntity victim : NotchEntity.this.victims((new AABB(this.at, this.at)).inflate(this.radius + 0.5D))) {
               Vec3 body = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D);
               if (body.distanceTo(this.at) <= this.radius && victim.hurt(NotchEntity.this.damageSources().explosion(NotchEntity.this, NotchEntity.this), (float)NotchEntity.this.getAttributeValue(Attributes.ATTACK_DAMAGE) * this.multiplier)) {
                  Vec3 away = NotchEntity.horizontal(victim.position().subtract(this.at));
                  NotchEntity.this.knock(victim, away.lengthSqr() < 1.0E-4D ? NotchEntity.this.forward() : away, 1.0D, 0.6D);
               }
            }

            return true;
         }
      }
   }
}
