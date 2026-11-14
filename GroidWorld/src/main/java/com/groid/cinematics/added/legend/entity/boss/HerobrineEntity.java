package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.BedrockSkull;
import com.groid.cinematics.added.legend.entity.fx.FxCleanup;
import com.groid.cinematics.added.legend.entity.fx.HerobrineFx;
import com.groid.cinematics.added.legend.event.EqualityHandler;
import com.groid.cinematics.added.legend.LbEffects;
import com.groid.cinematics.added.legend.LbEntities;
import com.groid.cinematics.added.legend.LbItems;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.Display;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class HerobrineEntity extends LegendBoss implements GeoEntity {
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
   private static final ResourceLocation TEXTURE_BASE = new ResourceLocation("groidcinematics", "textures/lb/entity/herobrine.png");
   private static final float PHASE_1_HEALTH_FRACTION = 0.66F;
   private static final float PHASE_2_HEALTH_FRACTION = 0.33F;
   private static final float EXECUTE_TARGET_HEALTH_FRACTION = 0.25F;
   private static final float CLAW_PARRY_CHANCE = 0.15F;
   private static final int FLIGHT_SUSPICION_THRESHOLD = 30;
   private static final int FLIGHT_ABILITY_COOLDOWN = 200;
   private static final int GROUNDED_DURATION = Integer.MAX_VALUE;
   private static final int GEAR_ABILITY_COOLDOWN = 220;
   private static final int BOUND_DURATION = 160;
   private static final int TAUNT_LINE_COUNT = 3;
   private boolean playedEntrance;
   private boolean directorHold;
   private int flightSuspicionTicks;
   private int flightAbilityCooldown;
   private int gearAbilityCooldown;
   private final EnumMap<HerobrineEntity.Move, Integer> moveCooldowns = new EnumMap(HerobrineEntity.Move.class);
   private HerobrineEntity.Move currentMove;
   private HerobrineEntity.Move lastMove;
   private final CombatFlow flow = new CombatFlow();
   private static final int DUEL_DASHES = 5;
   private static final int DUEL_DASH_TICKS = 16;
   private static final int DUEL_WARN = 10;
   private static final double DUEL_REACH = 6.5D;
   private static final int DUEL_CLASH = 22;
   private static final double DUEL_SLAM_RADIUS = 3.2D;
   private final LegendExecution execution = new LegendExecution(this, LegendExecution.Tier.HEROBRINE);
   private final Vec3[] duelLine = new Vec3[2];
   private double duelAngle;
   private boolean clashed;
   private boolean duelBroke;
   private int pulseSeq;
   private int moveTick;
   private LivingEntity moveTarget;
   private int markerTick = -1;
   private Vec3 moveAnchor;
   private int recoveryTicks = 40;
   private HerobrineEntity.Phase pendingPhase;
   private final List<HerobrineEntity.Shard> moveShards = new ArrayList();
   private final List<HerobrineEntity.Effect> effects = new ArrayList();
   private final List<HerobrineEntity.TempBlock> tempBlocks = new ArrayList();
   private static final EntityDataAccessor<Boolean> DATA_EQUALITY = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_PULSE = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_CINEMA = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.BOOLEAN);
   public static final double EQUALITY_RANGE = 64.0D;
   private static final float EQUAL_SWORD_DAMAGE = 8.0F;
   private static final float EQUAL_OTHER_DAMAGE = 4.0F;
   private static final EquipmentSlot[] KIT_SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
   private static final float EQUALITY_HEALTH_PER_FIGHTER = 70.0F;
   private static final float EQUALITY_MAX_HEALTH_SHARE = 0.4F;
   private static final Set<HerobrineEntity.Move> EQUAL_MOVES = EnumSet.of(HerobrineEntity.Move.SLASH_COMBO, HerobrineEntity.Move.SHADOW_STEP, HerobrineEntity.Move.PHANTOM_RUSH, HerobrineEntity.Move.RISING_DRAGON, HerobrineEntity.Move.CRESCENT, HerobrineEntity.Move.EXECUTION, HerobrineEntity.Move.COUNTER);
   private float equalityEndHealth = -1.0F;
   private boolean takingEqualHit;
   private Vec3 lastTargetPos;
   private Vec3 targetVelocity = Vec3.ZERO;
   private static final int BARRAGE_RISE_TICKS = 20;
   private static final int BARRAGE_DURATION_TICKS = 200;
   private static final int BARRAGE_VOLLEY_INTERVAL = 10;
   private static final int BARRAGE_BLUE_SKULL_EVERY = 4;
   private static final double BARRAGE_HEIGHT = 12.0D;
   private static final double SKULL_ACCELERATION = 0.12D;
   private static final double SKULL_LAUNCH_SPEED = 1.2D;
   private boolean inBarrage;
   private int barrageTicks;
   private int barrageVolleyIndex;
   private double barrageStartY;
   private double barrageHoverY;
   private static final float PINCER_DAMAGE = 40.0F;
   private static final int PINCER_START_OFFSET = 4;
   private static final int PINCER_HALF_LENGTH = 3;
   private static final int PINCER_HEIGHT = 3;
   private static final int PINCER_WARNING_TICKS = 12;
   private static final int PINCER_STEP_TICKS = 4;
   private static final int PINCER_HOLD_TICKS = 20;
   private HerobrineEntity.PincerStage pincerStage = HerobrineEntity.PincerStage.IDLE;
   private int pincerTicks;
   private int pincerOffset;
   private BlockPos pincerCenter;
   private Direction pincerCloseDir;
   private Direction pincerLineDir;
   private final List<BlockPos> pincerBlocks = new ArrayList();
   private static final int JUDGMENT_CHANNEL_TICKS = 70;
   private static final double JUDGMENT_RADIUS = 8.0D;
   private static final double JUDGMENT_PULL_RANGE = 22.0D;
   private int counterCooldown;
   private static final String[] ACTION_ANIMS = new String[]{"windup", "cast", "slash_right", "slash_left", "rising_slash", "spin", "slash_wide", "slash_wide_back", "counter", "dragon_ready", "rising_dragon", "dragon_dive", "land_heavy", "leap", "stomp", "slam_raise", "ground_punch", "clap", "lift", "throw", "channel", "volley", "call_down", "slam_down", "roar", "grab", "execute_slam", "dash", "dash_right", "dash_left", "death", "broken", "executed"};
   private static final String[] HELD_ANIMS = new String[]{"channel", "volley", "windup", "dragon_ready", "rising_dragon", "dragon_dive", "leap", "slam_raise", "lift", "grab", "broken", "executed"};
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.herobrine.idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.herobrine.walk");
   private static final RawAnimation COMBAT_IDLE = RawAnimation.begin().thenLoop("animation.herobrine.combat_idle");
   private static final RawAnimation STALK = RawAnimation.begin().thenLoop("animation.herobrine.stalk");
   private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.herobrine.run");
   private static final RawAnimation GUARD = RawAnimation.begin().thenLoop("animation.herobrine.guard");
   private static final int DEATH_CLIMAX_TICK = 110;
   private static final int DEATH_MAX_DEBRIS = 160;
   private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "lb_herobrine_slayer");
   private boolean finishingDeath;
   private boolean debrisAscending;
   private DamageSource deathSource;
   private Player deathKiller;
   private static final double TELL_PARTICLE_RANGE = 64.0D;

   private static CombatFlow.Role role(HerobrineEntity.Move move) {
      if (move == null) {
         return CombatFlow.Role.NONE;
      } else {
         CombatFlow.Role var10000;
         switch (move) {
            case SLASH_COMBO:
               var10000 = CombatFlow.Role.COMBO;
               break;
            case SHADOW_STEP:
               var10000 = CombatFlow.Role.CLOSER;
               break;
            case PHANTOM_RUSH:
            case SHOCKWAVE:
            case RISING_DRAGON:
            case COUNTER:
               var10000 = CombatFlow.Role.STRIKE;
               break;
            case CRESCENT:
            case PINCER:
            case FISSURE:
            case SHARD_STORM:
               var10000 = CombatFlow.Role.RANGED;
               break;
            case METEOR_RAIN:
            case JUDGMENT:
            case DUEL:
            case EXECUTION:
               var10000 = CombatFlow.Role.HEAVY;
               break;
            default:
               var10000 = CombatFlow.Role.NONE;
         }

         return var10000;
      }
   }

   public HerobrineEntity(EntityType<? extends HerobrineEntity> type, Level level) {
      super(type, level);
      this.applyPhaseLook(HerobrineEntity.Phase.BASE);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LegendBoss.createBaseAttributes().add(Attributes.MAX_HEALTH, 3500.0D).add(Attributes.ATTACK_DAMAGE, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.4D).add(Attributes.ARMOR, 75.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_PHASE, HerobrineEntity.Phase.BASE.ordinal());
      this.entityData.define(DATA_EQUALITY, false);
      this.entityData.define(DATA_PULSE, 0);
      this.entityData.define(DATA_CINEMA, false);
   }

   public int getPulse() {
      return this.entityData.get(DATA_PULSE);
   }

   public boolean isCinematic() {
      return this.entityData.get(DATA_CINEMA);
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
      this.goalSelector.addGoal(1, new HerobrineEntity.CombatGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
         public boolean canUse() {
            return HerobrineEntity.this.getTarget() == null && super.canUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public int barPhase() {
      return this.getPhase().ordinal();
   }

   public HerobrineEntity.Phase getPhase() {
      return HerobrineEntity.Phase.values()[Mth.clamp(this.entityData.get(DATA_PHASE), 0, HerobrineEntity.Phase.values().length - 1)];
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

      this.startMove(HerobrineEntity.Move.valueOf(name), this.getTarget());
   }

   public void directorPhase(HerobrineEntity.Phase phase) {
      this.setPhase(phase);
   }

   public boolean directorBusy() {
      return this.currentMove != null;
   }


   public int showcasePhase() {
      return this.getPhase().ordinal();
   }

   public int showcasePhaseCount() {
      return HerobrineEntity.Phase.values().length;
   }

   protected float showcaseNextPhaseHealth() {
      float var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = 0.66F;
            break;
         case PHASE_1:
            var10000 = 0.33F;
            break;
         case PHASE_2:
            var10000 = 0.0F;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected boolean isPerformingMove() {
      return this.currentMove != null || this.inBarrage || this.pendingPhase != null;
   }

   public boolean showcaseLocked() {
      return this.currentMove == HerobrineEntity.Move.PHASE_SHIFT || this.currentMove == HerobrineEntity.Move.DEATH || this.inBarrage || this.pendingPhase != null;
   }

   protected boolean inDeathCinematic() {
      return this.currentMove == HerobrineEntity.Move.DEATH;
   }

   protected ParticleOptions departureParticle() {
      return this.phaseDust(1.6F);
   }

   private void setPhase(HerobrineEntity.Phase phase) {
      this.entityData.set(DATA_PHASE, phase.ordinal());
      this.applyPhaseLook(phase);
   }

   private void applyPhaseLook(HerobrineEntity.Phase phase) {
      Item var10000;
      switch (phase) {
         case BASE:
            var10000 = (Item)LbItems.HEROBRINE_VOID_BLADE.get();
            break;
         case PHASE_1:
            var10000 = (Item)LbItems.HEROBRINE_RUNE_GREATSWORD.get();
            break;
         case PHASE_2:
            var10000 = (Item)LbItems.HEROBRINE_CRIMSON_GREATSWORD.get();
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      Item weapon = var10000;
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
      boolean armored = phase != HerobrineEntity.Phase.BASE;
      boolean awakened = phase == HerobrineEntity.Phase.PHASE_2;
      this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
      this.setItemSlot(EquipmentSlot.CHEST, armored ? this.phaseArmor(Items.NETHERITE_CHESTPLATE, awakened) : ItemStack.EMPTY);
      this.setItemSlot(EquipmentSlot.LEGS, armored ? this.phaseArmor(Items.NETHERITE_LEGGINGS, awakened) : ItemStack.EMPTY);
      this.setItemSlot(EquipmentSlot.FEET, armored ? this.phaseArmor(Items.NETHERITE_BOOTS, awakened) : ItemStack.EMPTY);
      if (this.isEqualityActive()) {
         this.setItemSlot(EquipmentSlot.MAINHAND, statless(EqualityHandler.KIT_SWORD));

         for(int i = 0; i < EqualityHandler.KIT_ARMOR.length; ++i) {
            this.setItemSlot(KIT_SLOTS[i], statless(EqualityHandler.KIT_ARMOR[i]));
         }
      }

      for(EquipmentSlot slot : EquipmentSlot.values()) {
         this.setDropChance(slot, 0.0F);
      }

      BossEvent.BossBarColor var10001;
      switch (phase) {
         case BASE:
            var10001 = BossBarColor.WHITE;
            break;
         case PHASE_1:
            var10001 = BossBarColor.PURPLE;
            break;
         case PHASE_2:
            var10001 = BossBarColor.RED;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.setBossBarColor(var10001);
   }

   private ItemStack phaseArmor(Item item, boolean awakened) {
      ItemStack stack = statless(item);

      try {
         RegistryAccess access = this.level().registryAccess();
         Optional<Holder.Reference<TrimPattern>> pattern = access.registryOrThrow(Registries.TRIM_PATTERN).getHolder(awakened ? TrimPatterns.SILENCE : TrimPatterns.RIB);
         Optional<Holder.Reference<TrimMaterial>> material = access.registryOrThrow(Registries.TRIM_MATERIAL).getHolder(awakened ? TrimMaterials.REDSTONE : TrimMaterials.AMETHYST);
         if (pattern.isPresent() && material.isPresent()) {
            ArmorTrim.setTrim(access, stack, new ArmorTrim((Holder)material.get(), (Holder)pattern.get()));
         }
      } catch (IllegalStateException var7) {
      }

      if (awakened) {
         stack.enchant(Enchantments.UNBREAKING, 1);
      }

      return stack;
   }

   private static ItemStack statless(Item item) {
      ItemStack stack = new ItemStack(item);
      stack.getOrCreateTag().put("AttributeModifiers", new ListTag());
      return stack;
   }

   public ResourceLocation getPhaseTexture() {
      return TEXTURE_BASE;
   }

   protected LegendRules.Boss bossConfig() {
      return LegendRules.HEROBRINE;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("HerobrinePhase", this.getPhase().ordinal());
      tag.putBoolean("PlayedEntrance", this.playedEntrance);
      tag.putFloat("EqualityEndHealth", this.equalityEndHealth);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.equalityEndHealth = tag.contains("EqualityEndHealth") ? tag.getFloat("EqualityEndHealth") : -1.0F;
      this.entityData.set(DATA_EQUALITY, this.equalityEndHealth >= 0.0F);
      if (tag.contains("HerobrinePhase")) {
         this.setPhase(HerobrineEntity.Phase.values()[Mth.clamp(tag.getInt("HerobrinePhase"), 0, HerobrineEntity.Phase.values().length - 1)]);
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
      ActionController<HerobrineEntity> action = new ActionController(this);

      for(String name : ACTION_ANIMS) {
         action.triggerableAnim(name, RawAnimation.begin().thenPlay("animation.herobrine." + name));
      }

      controllers.add(new AnimationController[]{action});
      controllers.add(new AnimationController[]{ActionController.loopWhile(this, "guard", GUARD, this::isGuarding)});
   }

   private PlayState movementPredicate(AnimationState<HerobrineEntity> state) {
      if (!this.isAggressive()) {
         return state.setAndContinue(state.isMoving() ? WALK : IDLE);
      } else {
         return !state.isMoving() ? state.setAndContinue(COMBAT_IDLE) : state.setAndContinue(state.getLimbSwingAmount() > 0.9F ? RUN : STALK);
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

   public void aiStep() {
      super.aiStep();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel serverLevel) {
         if (!this.isDeadOrDying()) {
            if (!this.playedEntrance) {
               this.playedEntrance = true;
               this.playEntrance(serverLevel);
            }

            LivingEntity target = this.getTarget();
            if (target != null) {
               this.trackTargetVelocity(target);
            }

            this.setAggressive(target != null && target.isAlive());
            if (!this.inBarrage && this.currentMove == null && this.isNoGravity()) {
               this.setNoGravity(false);
            }

            this.tickEffects(serverLevel);
            this.tickTempBlocks(serverLevel);
            this.tickPincer();
            this.moveCooldowns.replaceAll((move, ticks) -> Math.max(0, ticks - 1));
            if (this.counterCooldown > 0) {
               --this.counterCooldown;
            }

            if (this.flightAbilityCooldown > 0) {
               --this.flightAbilityCooldown;
            }

            if (this.gearAbilityCooldown > 0) {
               --this.gearAbilityCooldown;
            }

            this.checkPhaseThresholds();
            if (this.isEqualityActive() && this.currentMove != HerobrineEntity.Move.DEATH && this.getHealth() <= this.equalityEndHealth) {
               this.endEquality(serverLevel, true);
            }

            if (this.inBarrage) {
               this.tickBarrage();
            } else if (this.currentMove != null) {
               this.tickCurrentMove(serverLevel);
            } else if (!this.directorHold && target != null && target.isAlive() && --this.recoveryTicks <= 0) {
               this.chooseMove(target);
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
      HerobrineEntity.Phase phase = this.getPhase();
      if (phase == HerobrineEntity.Phase.PHASE_2 && this.cooldown(HerobrineEntity.Move.EXECUTION) == 0 && dist < HerobrineEntity.Move.EXECUTION.maxRange && target.getHealth() / target.getMaxHealth() <= 0.25F) {
         this.startMove(HerobrineEntity.Move.EXECUTION, target);
      } else {
         List<HerobrineEntity.Move> candidates = new ArrayList();
         int totalWeight = 0;

         for(HerobrineEntity.Move move : HerobrineEntity.Move.values()) {
            if (move.weight > 0 && phase.ordinal() >= move.minPhase && this.cooldown(move) <= 0 && !(dist < move.minRange) && !(dist > move.maxRange) && (!this.isEqualityActive() || EQUAL_MOVES.contains(move)) && (move != HerobrineEntity.Move.PINCER || this.pincerStage == HerobrineEntity.PincerStage.IDLE) && (move != HerobrineEntity.Move.CRESCENT && move != HerobrineEntity.Move.SHARD_STORM || this.hasLineOfSight(target))) {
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
               HerobrineEntity.Move move = (HerobrineEntity.Move)candidates.get(i);
               weights[i] = this.flow.weigh(move.weight, role(move), dist, HerobrineEntity.Move.SLASH_COMBO.maxRange);
               sum += weights[i];
            }

            int roll = this.random.nextInt(sum);

            for(int i = 0; i < weights.length; ++i) {
               roll -= weights[i];
               if (roll < 0) {
                  this.startMove((HerobrineEntity.Move)candidates.get(i), target);
                  return;
               }
            }

         }
      }
   }

   private int cooldown(HerobrineEntity.Move move) {
      return this.moveCooldowns.getOrDefault(move, 0);
   }

   private void startMove(HerobrineEntity.Move move, LivingEntity target) {
      this.currentMove = move;
      this.lastMove = move;
      this.moveTick = 0;
      this.moveTarget = target;
      this.markerTick = -1;
      this.moveAnchor = null;
      this.moveCooldowns.put(move, com.groid.cinematics.memory.Ascend.gap(this, move.cooldown));
      this.flow.start(target);
      this.getNavigation().stop();
      this.getMoveControl().strafe(0.0F, 0.0F);
      if (move.nameKey != null && LegendRules.SHOW_MOVE_NAMES.get()) {
         this.announce(move.nameKey);
      }

   }

   private void announce(String nameKey) {
      ChatFormatting var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = ChatFormatting.AQUA;
            break;
         case PHASE_1:
            var10000 = ChatFormatting.LIGHT_PURPLE;
            break;
         case PHASE_2:
            var10000 = ChatFormatting.DARK_RED;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      ChatFormatting color = var10000;
      Component text = Component.literal("« ").append(Component.translatable("move.legendarybosses.herobrine." + nameKey)).append(" »").withStyle(new ChatFormatting[]{color, ChatFormatting.BOLD});

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.displayClientMessage(text, true);
      }

   }

   private void tickCurrentMove(ServerLevel level) {
      LivingEntity target = this.moveTarget;
      if (this.currentMove == HerobrineEntity.Move.PHASE_SHIFT || this.currentMove == HerobrineEntity.Move.DEATH || this.currentMove == HerobrineEntity.Move.EQUALITY || this.currentMove == HerobrineEntity.Move.BROKEN || this.currentMove == HerobrineEntity.Move.EXECUTED || target != null && target.isAlive() && !target.isRemoved()) {
         HerobrineEntity.Move running = this.currentMove;
         int k = this.moveTick;
         boolean var10000;
         switch (this.currentMove) {
            case SLASH_COMBO:
               var10000 = this.tickSlashCombo(level, target, k);
               break;
            case SHADOW_STEP:
               var10000 = this.tickShadowStep(level, target, k);
               break;
            case PHANTOM_RUSH:
               var10000 = this.tickPhantomRush(level, target, k);
               break;
            case SHOCKWAVE:
               var10000 = this.tickShockwave(level, target, k);
               break;
            case RISING_DRAGON:
               var10000 = this.tickRisingDragon(level, target, k);
               break;
            case COUNTER:
               var10000 = this.tickCounter(level, target, k);
               break;
            case CRESCENT:
               var10000 = this.tickCrescent(level, target, k);
               break;
            case PINCER:
               var10000 = this.tickPincerMove(target, k);
               break;
            case FISSURE:
               var10000 = this.tickFissureMove(level, target, k);
               break;
            case SHARD_STORM:
               var10000 = this.tickShardStorm(level, target, k);
               break;
            case METEOR_RAIN:
               var10000 = this.tickMeteorRain(level, target, k);
               break;
            case JUDGMENT:
               var10000 = this.tickJudgment(level, k);
               break;
            case DUEL:
               var10000 = this.tickDuel(level, target, k);
               break;
            case EXECUTION:
               var10000 = this.tickExecution(level, target, k);
               break;
            case BROKEN:
               var10000 = this.tickBroken(level, k);
               break;
            case EXECUTED:
               var10000 = this.tickExecuted(level, k);
               break;
            case EQUALITY:
               var10000 = this.tickEquality(level, k);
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
         if (this.currentMove == HerobrineEntity.Move.JUDGMENT) {
            HerobrineFx.cancel(level, this);
         }

         this.finishMove(level);
      }
   }

   private void finishMove(ServerLevel level) {
      HerobrineEntity.Move finished = this.currentMove;
      this.currentMove = null;

      for(String held : HELD_ANIMS) {
         this.stopTriggeredAnimation("action", held);
      }

      if (!this.inBarrage) {
         this.setNoGravity(false);
      }

      this.fallDistance = 0.0F;

      for(HerobrineEntity.Shard shard : this.moveShards) {
         if (shard.mode == 0) {
            if (this.moveTarget != null && this.moveTarget.isAlive()) {
               shard.launchAt(this.moveTarget);
            } else {
               shard.shatter(level);
            }
         }
      }

      this.moveShards.clear();
      LivingEntity foe = this.getTarget();
      CombatFlow var10001 = this.flow;
      CombatFlow.Role var10002 = role(finished);
      byte var10003;
      switch (this.getPhase()) {
         case BASE:
            var10003 = 26;
            break;
         case PHASE_1:
            var10003 = 18;
            break;
         case PHASE_2:
            var10003 = 12;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      this.recoveryTicks = var10001.finish(var10002, var10003, foe != null ? (double)this.distanceTo(foe) : Double.MAX_VALUE, HerobrineEntity.Move.SLASH_COMBO.maxRange);
      if (finished == HerobrineEntity.Move.PHASE_SHIFT) {
         if (this.getPhase() == HerobrineEntity.Phase.PHASE_1) {
            this.startBedrockBarrage(level);
         } else if (this.getPhase() == HerobrineEntity.Phase.PHASE_2) {
            this.startMove(HerobrineEntity.Move.EQUALITY, this.getTarget());
         }
      }

      this.cinema(false);
      if (finished == HerobrineEntity.Move.EXECUTED) {
         this.execution.end();
      }

      if (finished == HerobrineEntity.Move.DUEL && this.duelBroke && !this.isDeadOrDying()) {
         this.duelBroke = false;
         this.startMove(HerobrineEntity.Move.BROKEN, this.getTarget());
      }

   }

   private boolean tickDuel(ServerLevel level, LivingEntity target, int k) {
      int phase = this.getPhase().ordinal();
      int dashesEnd = 80;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("roar");
         this.cinema(true);
         this.pulse(1);
         HerobrineFx.eyeFlare(level, this, phase, 1.6F, 30);
         HerobrineFx.rays(level, this, phase, 20);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1.6F, 0.6F);
         this.duelAngle = Math.atan2(this.getZ() - target.getZ(), this.getX() - target.getX());
         this.clashed = false;
      }

      if (k < dashesEnd) {
         int dash = k / 16;
         int t = k % 16;
         if (t == 0) {
            if (dash > 0) {
               this.duelAngle += Math.toRadians(130.0D + this.random.nextDouble() * 50.0D);
            }

            Vec3 out = new Vec3(Math.cos(this.duelAngle), 0.0D, Math.sin(this.duelAngle));
            double gy = this.groundY(level, target.getX(), target.getZ(), target.getY());
            Vec3 through = new Vec3(target.getX(), gy, target.getZ());
            Vec3 from = through.add(out.scale(6.5D));
            Vec3 to = through.subtract(out.scale(6.5D));
            this.blinkTo(level, from);
            this.duelLine[0] = this.position();
            this.duelLine[1] = new Vec3(to.x, this.groundY(level, to.x, to.z, gy), to.z);
            this.facePoint(this.duelLine[1]);
            this.anim("windup");
            HerobrineFx.crack(level, this.duelLine[0].add(0.0D, 0.05D, 0.0D), this.duelLine[1].add(0.0D, 0.05D, 0.0D), phase, 0.5F, 18);
            level.playSound((Player)null, BlockPos.containing(through), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.6F, 0.6F + (float)dash * 0.1F);
         }

         if (t < 10) {
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.facePoint(this.duelLine[1]);
            return false;
         } else {
            if (t == 10) {
               Vec3 from = this.duelLine[0];
               Vec3 to = this.duelLine[1];
               this.anim(dash % 2 == 0 ? "slash_right" : "slash_left");
               Vec3 dir = horizontal(to.subtract(from)).normalize();
               if (!this.blinkTo(level, to)) {
                  this.blinkTo(level, from.lerp(to, 0.75D));
               }

               this.facePoint(to.add(dir));
               HerobrineFx.blink(level, this, from, this.position(), phase);
               HerobrineFx.streak(level, from.add(0.0D, 1.1D, 0.0D), this.position().add(0.0D, 1.1D, 0.0D), phase, 0.35F, 10);
               HerobrineFx.slash(level, from.lerp(this.position(), 0.5D).add(0.0D, 1.1D, 0.0D), dir, phase, dash % 2 == 0 ? 20.0F : -20.0F, 3.0F, 1.0F, -60.0F, 60.0F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.8F, 0.6F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.HOSTILE, 1.2F, 1.4F);
               this.pulse(1);
               Vec3 a = from.add(0.0D, 0.9D, 0.0D);
               Vec3 b = this.position().add(0.0D, 0.9D, 0.0D);

               for(LivingEntity victim : this.victims((new AABB(a, b)).inflate(2.0D))) {
                  Vec3 c = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D);
                  Vec3 ab = b.subtract(a);
                  double s = Mth.clamp(c.subtract(a).dot(ab) / Math.max(1.0E-6D, ab.lengthSqr()), 0.0D, 1.0D);
                  if (a.add(ab.scale(s)).distanceTo(c) <= 1.6D + (double)victim.getBbWidth() * 0.5D && this.strike(victim, 1.1F)) {
                     this.knock(victim, (new Vec3(-dir.z, 0.0D, dir.x)).scale(c.subtract(a).dot(new Vec3(-dir.z, 0.0D, dir.x)) < 0.0D ? -1.0D : 1.0D), 0.9D, 0.4D);
                  }
               }
            }

            return false;
         }
      } else {
         int c = k - dashesEnd;
         if (c == 0) {
            Vec3 toTarget = horizontal(this.position().subtract(target.position()));
            Vec3 spot = target.position().add((toTarget.lengthSqr() < 1.0E-4D ? this.forward().scale(-1.0D) : toTarget.normalize()).scale(2.6D));
            Vec3 from = this.position();
            if (this.blinkTo(level, spot)) {
               HerobrineFx.blink(level, this, from, this.position(), phase);
            }

            this.faceTowards(target);
            this.anim("slam_raise");
            HerobrineFx.eyeFlare(level, this, phase, 2.0F, 22);
            Vec3 land = this.position().add(this.forward().scale(2.0D));
            this.moveAnchor = new Vec3(land.x, this.groundY(level, land.x, land.z, this.getY()), land.z);
            HerobrineFx.zone(level, this, this.moveAnchor, phase, 3.2F, 22, 0.6F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

         if (c < 22) {
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.faceTowards(target);
            if (this.clashed) {
               Vec3 at = this.position().add(this.forward().scale(0.9D)).add(0.0D, 1.6D, 0.0D);
               HerobrineFx.flare(level, at, phase, 2.4F, 10);
               HerobrineFx.sparks(level, at, phase, 40, 0.5F, 0.7F);
               HerobrineFx.burst(level, at, phase, 2.5F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 1.2F);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
               this.pulse(1);

               for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(4.0D))) {
                  Vec3 out = horizontal(victim.position().subtract(this.position()));
                  this.knock(victim, out.lengthSqr() < 1.0E-4D ? this.forward() : out, 0.8D, 0.3D);
               }

               this.cinema(false);
               this.duelBroke = true;
               return true;
            } else {
               return false;
            }
         } else {
            if (c == 22) {
               this.anim("slam_down");
               this.cinema(false);
               this.pulse(1);
               level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.6F);
               HerobrineFx.burst(level, this.moveAnchor, phase, 3.2F);
               HerobrineFx.shock(level, this.moveAnchor, phase, 0.8F, 5.2F);

               for(LivingEntity victim : this.victims((new AABB(this.moveAnchor, this.moveAnchor)).inflate(3.2D, 3.0D, 3.2D))) {
                  Vec3 out = horizontal(victim.position().subtract(this.moveAnchor));
                  if (out.length() <= 3.2D && this.strike(victim, 1.8F)) {
                     this.knock(victim, out.lengthSqr() < 1.0E-4D ? this.forward() : out, 1.4D, 0.7D);
                  }
               }
            }

            return c >= 32;
         }
      }
   }

   private boolean tickBroken(ServerLevel level, int k) {
      int phase = this.getPhase().ordinal();
      if (k == 0) {
         this.anim("broken");
         this.execution.open();
         this.pulse(1);
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         HerobrineFx.zone(level, this, ground, phase, 1.6F, this.execution.tier.window, 0.3F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 1.6F);
      }

      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k % 5 == 0) {
         HerobrineFx.embers(level, this.position().add(0.0D, 1.0D, 0.0D), phase, 3, 0.4F, 0.05F);
      }

      return k >= this.execution.tier.window;
   }

   private boolean tickExecuted(ServerLevel level, int k) {
      int phase = this.getPhase().ordinal();
      LegendExecution.Step step = this.execution.tick(level, k);
      Vec3 chest = this.position().add(0.0D, 1.3D, 0.0D);
      if (k == 0) {
         this.anim("executed");
         this.cinema(true);
         this.pulse(1);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.HOSTILE, 1.6F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 2.0F, 0.4F);
         HerobrineFx.slash(level, chest, this.execution.away(), phase, 35.0F, 2.6F, 1.2F, -110.0F, 110.0F);
         HerobrineFx.flare(level, chest, phase, 2.6F, 8);
         HerobrineFx.sparks(level, chest, phase, 40, 0.6F, 0.8F);
      }

      if (step == LegendExecution.Step.LANDED) {
         Vec3 ground = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
         this.pulse(1);
         HerobrineFx.burst(level, ground, phase, 3.5F);
         HerobrineFx.shock(level, ground, phase, 0.7F, 6.0F);
      }

      if (k == 28) {
         this.cinema(false);
      }

      if (step == LegendExecution.Step.DOWN && k % 4 == 0) {
         HerobrineFx.embers(level, this.position().add(0.0D, 0.6D, 0.0D), phase, 3, 0.5F, 0.05F);
      }

      if (k == 46) {
         HerobrineFx.shock(level, new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ()), phase, 0.9F, 5.0F, 1.2F);
         this.execution.retaliate(level, 5.0D, this::canHarm);
      }

      return k >= 46;
   }

   private boolean tickSlashCombo(ServerLevel level, LivingEntity target, int k) {
      HerobrineEntity.Phase phase = this.getPhase();
      int gap = phase == HerobrineEntity.Phase.PHASE_2 ? 12 : 14;
      int hits = phase == HerobrineEntity.Phase.BASE ? 2 : 3;
      int step = k / gap;
      int local = k % gap;
      if (step >= hits) {
         return k >= hits * gap + 4;
      } else {
         boolean finisher = step == 2;
         boolean rightHand = step % 2 == 0;
         if (local == 0) {
            this.turnToward(target, 45.0F);
            this.anim(finisher ? "spin" : (rightHand ? "slash_right" : "slash_left"));
            if (this.distanceTo(target) > 2.2F) {
               this.lungeToward(target, 0.6D);
            }
         } else if (local < (finisher ? 9 : 6)) {
            this.turnToward(target, 20.0F);
         }

         if (finisher && local == 9) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, 0.6F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.8F);
            this.slashArc(level, 3.2D, 0.0D, 360.0D, 1.0D);
            this.coneStrike(4.6D, 180.0D, 1.1F, 1.3D, 0.45D);
         } else if (!finisher && local == 6) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, rightHand ? 0.9F : 1.1F);
            this.slashArc(level, 2.6D, rightHand ? -75.0D : 75.0D, rightHand ? 75.0D : -75.0D, 1.1D);
            this.coneStrike(3.8D, 65.0D, 0.8F, 0.5D, 0.2D);
         }

         return false;
      }
   }

   private boolean tickShadowStep(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("dash");
         this.lunge(0.5D);
      }

      if (k == 3) {
         Vec3 toTarget = horizontal(target.position().subtract(this.position()));
         double dist = toTarget.length();
         if (dist > 4.0D) {
            this.blinkTo(level, this.position().add(toTarget.normalize().scale(dist - 3.5D)));
         }

         this.faceTowards(target);
      }

      return k >= 9;
   }

   private boolean tickPhantomRush(ServerLevel level, LivingEntity target, int k) {
      int blinks = this.getPhase() == HerobrineEntity.Phase.PHASE_2 ? 4 : 3;
      int start = 14;
      int gap = 12;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("windup");
         this.eyeFlash(level);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 0.8F, 0.6F);
      }

      if (k < start) {
         this.faceTowards(target);
         return false;
      } else {
         int i = (k - start) / gap;
         int local = (k - start) % gap;
         if (i >= blinks) {
            return k >= start + blinks * gap + 6;
         } else {
            boolean last = i == blinks - 1;
            if (local == 0) {
               double[] offsets = new double[]{180.0D, 90.0D, -90.0D, 0.0D};
               double yaw = (double)target.getYRot() + offsets[i % offsets.length] + (this.random.nextDouble() - 0.5D) * 30.0D;
               Vec3 dest = target.position().add(facing(yaw).scale(2.3D));
               if (!this.blinkTo(level, dest)) {
                  this.blinkTo(level, target.position().add(horizontal(this.position().subtract(target.position())).normalize().scale(2.0D)));
               }

               this.faceTowards(target);
               this.anim(last ? "rising_slash" : (i % 2 == 0 ? "slash_right" : "slash_left"));
            }

            if (local == 6) {
               level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 1.3F);
               this.slashArc(level, 2.4D, i % 2 == 0 ? -70.0D : 70.0D, i % 2 == 0 ? 70.0D : -70.0D, 1.1D);
               this.coneStrike(3.6D, 75.0D, last ? 0.9F : 0.6F, last ? 0.6D : 0.3D, last ? 1.1D : 0.15D);
               if (last) {
                  level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.3F, 0.7F);
                  HerobrineFx.sparks(level, target.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 22, 0.3F, 0.4F);
               }
            }

            return false;
         }
      }
   }

   private boolean tickShockwave(ServerLevel level, LivingEntity target, int k) {
      int rings = this.getPhase().ordinal() + 1;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("leap");
         this.setDeltaMovement(0.0D, 0.75D, 0.0D);
         this.hasImpulse = true;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.5F, 0.7F);
         HerobrineFx.dust(level, this.position(), 10, 0.7F, 0.55F);
      }

      if (this.markerTick >= 0) {
         int since = k - this.markerTick;
         if (since > 0 && since % 12 == 0 && since / 12 < rings) {
            this.anim("stomp");
            level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 1.2F);
            HerobrineFx.burst(level, this.position(), this.getPhase().ordinal(), 1.6F);
            this.effects.add(new HerobrineEntity.Ring(this.position(), 0.6D + 0.1D * (double)(since / 12), 14.0D, 0.7F));
         }

         return since >= (rings - 1) * 12 + 10;
      } else {
         if (k >= 5 && this.onGround() || k >= 40) {
            this.markerTick = k;
            this.anim("land_heavy");
            this.slamImpact(level, 2.5D, 0.8F);
            this.effects.add(new HerobrineEntity.Ring(this.position(), 0.6D, 14.0D, 0.7F));
         }

         return false;
      }
   }

   private boolean tickRisingDragon(ServerLevel level, LivingEntity target, int k) {
      int jump = 12;
      int spike = 24;
      if (k == 0) {
         this.faceTowards(target);
         this.anim("dragon_ready");
         this.eyeFlash(level);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.0F, 1.4F);
      }

      if (k < 8) {
         this.faceTowards(target);
      }

      if (k == 8) {
         Vec3 toBoss = horizontal(this.position().subtract(target.position()));
         Vec3 offset = toBoss.lengthSqr() < 1.0E-4D ? this.forward().scale(-1.0D) : toBoss.normalize();
         this.blinkTo(level, target.position().add(offset.scale(1.4D)));
         this.faceTowards(target);
         this.anim("rising_dragon");
         this.strike(target, 0.8F);
         target.setDeltaMovement(0.0D, 1.3D, 0.0D);
         target.hurtMarked = true;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.3F, 0.7F);
         HerobrineFx.dust(level, target.position(), 10, 0.6F, 0.55F);
         HerobrineFx.slash(level, this.position().add(0.0D, 1.1D, 0.0D), this.forward(), this.getPhase().ordinal(), 90.0F, 3.0F, 1.5F, -55.0F, 125.0F);
         HerobrineFx.sparks(level, target.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 18, 0.4F, 0.45F);
      }

      if (k > 8 && k < jump) {
         this.faceTowards(target);
      }

      if (k >= jump && k < spike) {
         if (k == jump) {
            this.setNoGravity(true);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.2F, 1.2F);
            HerobrineFx.dust(level, this.position(), 8, 0.6F, 0.5F);
         }

         Vec3 toAbove = target.position().add(0.0D, 2.4D, 0.0D).subtract(this.position());
         Vec3 velocity = toAbove.scale(0.38D);
         if (velocity.length() > 1.8D) {
            velocity = velocity.normalize().scale(1.8D);
         }

         this.setDeltaMovement(velocity);
         this.hasImpulse = true;
         this.fallDistance = 0.0F;
         this.faceTowards(target);
         HerobrineFx.sparks(level, this.position().add(0.0D, 0.9D, 0.0D), this.getPhase().ordinal(), 4, 0.4F, 0.08F);
      }

      if (k == spike) {
         this.anim("dragon_dive");
         this.strike(target, 0.6F);
         target.setDeltaMovement(0.0D, -2.4D, 0.0D);
         target.hurtMarked = true;
         this.setNoGravity(false);
         this.setDeltaMovement(0.0D, -2.6D, 0.0D);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.4F, 0.6F);
         HerobrineFx.slash(level, this.position().add(0.0D, 0.6D, 0.0D), this.forward(), this.getPhase().ordinal(), 90.0F, 2.8F, 1.5F, 125.0F, -35.0F);
      }

      if (k > spike && this.markerTick < 0 && (this.onGround() || k >= spike + 30)) {
         this.markerTick = k;
         this.anim("land_heavy");
         this.slamImpact(level, 3.8D, 0.9F);
         this.effects.add(new HerobrineEntity.Ring(this.position(), 0.8D, 7.0D, 0.3F));
      }

      return this.markerTick >= 0 && k >= this.markerTick + 14;
   }

   private boolean tickCrescent(ServerLevel level, LivingEntity target, int k) {
      HerobrineEntity.Phase phase = this.getPhase();
      int volleys = phase == HerobrineEntity.Phase.PHASE_2 ? 2 : 1;
      byte var10000;
      switch (phase) {
         case BASE:
            var10000 = 1;
            break;
         case PHASE_1:
            var10000 = 3;
            break;
         case PHASE_2:
            var10000 = 5;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      int count = var10000;
      int release = 14;
      if (k == 0) {
         this.anim("windup");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.0F, 1.3F);
      }

      if (k < release) {
         this.faceTowards(target);
         Vec3 hand = this.position().add(this.right().scale(0.5D)).add(0.0D, 2.6D, 0.0D);
         if (k == 1) {
            HerobrineFx.flare(level, hand, this.getPhase().ordinal(), 1.1F, release + 2);
         }

         if (k % 2 == 0) {
            HerobrineFx.sparks(level, hand, this.getPhase().ordinal(), 3, 0.5F, 0.05F);
         }
      }

      for(int v = 0; v < volleys; ++v) {
         if (k == release + v * 10) {
            this.faceTowards(target);
            this.anim(v % 2 == 0 ? "slash_wide" : "slash_wide_back");
            Vec3 aimPoint = target.position().add(this.targetVelocity.scale((double)this.distanceTo(target) / 1.1D));
            Vec3 aim = horizontal(aimPoint.subtract(this.position()));
            aim = aim.lengthSqr() < 1.0E-4D ? this.forward() : aim.normalize();
            double spread = 16.0D;
            double offset = v % 2 == 1 ? spread / 2.0D : 0.0D;

            for(int i = 0; i < count; ++i) {
               double angle = ((double)i - (double)(count - 1) / 2.0D) * spread + offset;
               Vec3 dir = aim.yRot((float)Math.toRadians(angle));
               this.effects.add(new HerobrineEntity.Crescent(this.position().add(0.0D, 1.0D, 0.0D).add(dir), dir, 22, 0.75F));
            }

            level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.6F);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.2F, 0.6F);
         }
      }

      return k >= release + volleys * 10 + 4;
   }

   private boolean tickPincerMove(LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("clap");
         this.level().playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.0F, 0.7F);
      }

      if (k == 12) {
         this.obsidianPincer(target);
      }

      return k >= 16;
   }

   private boolean tickFissureMove(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.faceTowards(target);
         this.anim("slam_raise");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.0F, 0.6F);
      }

      if (k < 10) {
         this.faceTowards(target);
      }

      if (k == 10) {
         this.anim("ground_punch");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), this.getX(), this.getY() + 0.2D, this.getZ(), 40, 0.8D, 0.1D, 0.8D, 0.15D);
         HerobrineFx.burst(level, this.position(), this.getPhase().ordinal(), 2.2F);
         Vec3 aim = horizontal(target.position().subtract(this.position()));
         aim = aim.lengthSqr() < 1.0E-4D ? this.forward() : aim.normalize();
         Vec3 start = this.position().add(aim.scale(1.5D));
         this.effects.add(new HerobrineEntity.Fissure(start, aim, 22, target));
         if (this.getPhase() == HerobrineEntity.Phase.PHASE_2) {
            this.effects.add(new HerobrineEntity.Fissure(start, aim.yRot((float)Math.toRadians(30.0D)), 18, (LivingEntity)null));
            this.effects.add(new HerobrineEntity.Fissure(start, aim.yRot((float)Math.toRadians(-30.0D)), 18, (LivingEntity)null));
         }
      }

      return k >= 16;
   }

   private boolean tickShardStorm(ServerLevel level, LivingEntity target, int k) {
      int count = this.getPhase() == HerobrineEntity.Phase.PHASE_2 ? 8 : 5;
      int first = 22;
      int gap = this.getPhase() == HerobrineEntity.Phase.PHASE_2 ? 3 : 5;
      if (k == 0) {
         this.anim("lift");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.2F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
         this.moveShards.clear();

         for(int i = 0; i < count; ++i) {
            HerobrineEntity.Shard shard = HerobrineEntity.Shard.orbiting(this, level, i, count);
            if (shard != null) {
               this.effects.add(shard);
               this.moveShards.add(shard);
            }
         }
      }

      this.faceTowards(target);
      if (k >= first && (k - first) % gap == 0) {
         int i = (k - first) / gap;
         if (i < this.moveShards.size()) {
            HerobrineEntity.Shard shard = (HerobrineEntity.Shard)this.moveShards.get(i);
            if (shard.mode == 0) {
               shard.launchAt(target);
               HerobrineFx.sparks(level, shard.pos, this.getPhase().ordinal(), 8, 0.2F, 0.35F);
               this.anim("throw");
               level.playSound((Player)null, this.blockPosition(), SoundEvents.SHULKER_SHOOT, SoundSource.HOSTILE, 1.2F, 0.6F);
            }
         }
      }

      return k >= first + count * gap + 4;
   }

   private boolean tickMeteorRain(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         this.anim("channel");
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);
      }

      this.setDeltaMovement(k < 12 ? new Vec3(0.0D, 0.12D, 0.0D) : Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.faceTowards(target);
      Vec3 overhead = new Vec3(this.getX(), this.getY() + 2.4D, this.getZ());
      if (k % 3 == 0) {
         HerobrineFx.embers(level, overhead, this.getPhase().ordinal(), 5, 0.5F, 0.1F);
      }

      for(int wave = 0; wave < 3; ++wave) {
         if (k == 12 + wave * 22) {
            this.anim("call_down");
            HerobrineFx.pillar(level, overhead, this.getPhase().ordinal(), 0.45F, 40.0F, 9);
            this.spawnMeteorWave(level, target, 5 + wave);
            level.playSound((Player)null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.5F);
         }

         if (k == 24 + wave * 22) {
            this.anim("channel");
         }
      }

      if (k == 90) {
         this.stopTriggeredAnimation("action", "channel");
         this.setNoGravity(false);
      }

      return k >= 94;
   }

   private void spawnMeteorWave(ServerLevel level, LivingEntity target, int count) {
      int fallTicks = 26;

      for(int i = 0; i < count; ++i) {
         Vec3 point;
         if (i == 0) {
            point = target.position().add(this.targetVelocity.x * (double)fallTicks, 0.0D, this.targetVelocity.z * (double)fallTicks);
         } else {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.0D + this.random.nextDouble() * 5.0D;
            point = target.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
         }

         Vec3 impact = new Vec3(point.x, this.groundY(level, point.x, point.z, target.getY()), point.z);
         Vec3 start = impact.add((this.random.nextDouble() - 0.5D) * 10.0D, 20.0D, (this.random.nextDouble() - 0.5D) * 10.0D);
         HerobrineEntity.Shard meteor = HerobrineEntity.Shard.meteor(this, level, start, impact, fallTicks);
         if (meteor != null) {
            this.effects.add(meteor);
         }
      }

   }

   private boolean tickJudgment(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.anim("channel");
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3.0F, 0.5F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.judgment").withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD}));
         }
      }

      Vec3 center = this.moveAnchor;
      if (k == 0) {
         HerobrineFx.zone(level, this, center, this.getPhase().ordinal(), 8.0F, 70, 0.9F);
         HerobrineFx.vortex(level, this, center.add(0.0D, 1.5D, 0.0D), this.getPhase().ordinal(), 16.0F, 3.0F, 70);
      }

      this.setDeltaMovement(k < 10 ? new Vec3(0.0D, 0.1D, 0.0D) : Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k < 70) {
         if (k % 3 == 0) {
            for(LivingEntity victim : this.victims(AABB.ofSize(center, 44.0D, 16.0D, 44.0D))) {
               Vec3 toCenter = horizontal(center.subtract(victim.position()));
               double dist = toCenter.length();
               if (!(dist < 1.5D) && !(dist > 22.0D)) {
                  Vec3 pull = toCenter.normalize().scale(0.24D);
                  victim.setDeltaMovement(pull.x, victim.onGround() ? 0.0D : -0.08D, pull.z);
                  victim.hurtMarked = true;
               }
            }
         }

         int beatEvery = k >= 50 ? 5 : 10;
         if (k % beatEvery == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3.0F, 0.6F + (float)k / 70.0F);
         }
      }

      if (k == 70) {
         this.stopTriggeredAnimation("action", "channel");
         this.anim("slam_down");
         this.setNoGravity(false);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.5F);
         int form = this.getPhase().ordinal();
         Vec3 heart = center.add(0.0D, 1.0D, 0.0D);
         HerobrineFx.pillar(level, center, form, 2.6F, 48.0F, 26);
         HerobrineFx.shock(level, center, form, 1.9F, 8.5F, 1.7F);
         HerobrineFx.burst(level, center, form, 6.0F);
         HerobrineFx.flare(level, heart, form, 6.0F, 10);
         HerobrineFx.sparks(level, heart, form, 90, 2.0F, 1.1F);

         for(LivingEntity victim : this.victims(AABB.ofSize(center, 17.0D, 10.0D, 17.0D))) {
            Vec3 away = horizontal(victim.position().subtract(center));
            if (!(away.length() > 8.5D) && this.strike(victim, 1.8F)) {
               this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.0D, 0.9D);
            }
         }
      }

      return k >= 80;
   }

   private boolean tickExecution(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         Vec3 toBoss = horizontal(this.position().subtract(target.position()));
         Vec3 offset = toBoss.lengthSqr() < 1.0E-4D ? this.forward().scale(-1.0D) : toBoss.normalize();
         this.blinkTo(level, target.position().add(offset.scale(1.4D)));
         this.faceTowards(target);
         this.anim("grab");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.3F, 0.6F);
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 40, 0));
         this.strike(target, 0.4F);
      }

      if (k <= 18) {
         Vec3 hold = this.position().add(this.forward().scale(1.3D)).add(0.0D, 0.4D + (double)k / 18.0D * 2.0D, 0.0D);
         target.teleportTo(hold.x, hold.y, hold.z);
         target.setDeltaMovement(Vec3.ZERO);
         target.fallDistance = 0.0F;
         if (k % 2 == 0) {
            HerobrineFx.sparks(level, target.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 3, 0.4F, 0.08F);
         }
      }

      if (k == 18) {
         this.anim("execute_slam");
      }

      if (k == 21) {
         Vec3 front = this.position().add(this.forward().scale(1.3D));
         target.teleportTo(front.x, this.groundY(level, front.x, front.z, this.getY()), front.z);
         this.strike(target, 1.8F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.7F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.3F, 0.5F);
         HerobrineFx.burst(level, new Vec3(front.x, target.getY(), front.z), this.getPhase().ordinal(), 2.6F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), front.x, target.getY() + 0.2D, front.z, 50, 0.8D, 0.1D, 0.8D, 0.2D);
      }

      return k >= 30;
   }

   private boolean tickCounter(ServerLevel level, LivingEntity target, int k) {
      if (k == 0) {
         Vec3 behind = target.position().add(facing((double)target.getYRot()).scale(-1.8D));
         if (!this.blinkTo(level, behind)) {
            this.blinkTo(level, target.position().add(facing((double)(target.getYRot() + 90.0F)).scale(1.8D)));
         }

         this.faceTowards(target);
         this.anim("counter");
      }

      if (k == 6) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 1.4F);
         this.slashArc(level, 2.4D, -70.0D, 70.0D, 1.1D);
         this.coneStrike(3.5D, 70.0D, 0.8F, 0.6D, 0.25D);
      }

      return k >= 14;
   }

   private boolean tickPhaseShift(ServerLevel level, int k) {
      if (k == 0) {
         this.anim("channel");
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
         HerobrineFx.vortex(level, this, this.position().add(0.0D, 2.0D, 0.0D), this.getPhase().ordinal(), 9.0F, 3.5F, 36);
      }

      this.setDeltaMovement(k < 20 ? new Vec3(0.0D, 0.08D, 0.0D) : Vec3.ZERO);
      this.fallDistance = 0.0F;
      if (k % 10 == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.6F, 1.4F - (float)k * 0.01F);
      }

      if (k == 36) {
         this.phaseBurst(level);
      }

      return k >= 52;
   }

   public void die(DamageSource source) {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel serverLevel) {
         if (!this.finishingDeath && !isUnstoppable(source)) {
            this.setHealth(1.0F);
            if (this.currentMove != HerobrineEntity.Move.DEATH) {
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
      this.cinema(false);
      this.currentMove = null;
      this.pendingPhase = null;
      HerobrineFx.cancel(level, this);
      if (this.isEqualityActive()) {
         this.endEquality(level, false);
      }

      if (this.inBarrage) {
         this.inBarrage = false;
         this.stopTriggeredAnimation("action", "channel");
         this.stopTriggeredAnimation("action", "volley");
      }

      for(HerobrineEntity.Shard shard : this.moveShards) {
         shard.shatter(level);
      }

      this.moveShards.clear();

      for(HerobrineEntity.Effect effect : this.effects) {
         effect.discard();
      }

      this.effects.clear();
      this.clearPincerBlocks(level, true);
      this.pincerStage = HerobrineEntity.PincerStage.IDLE;

      for(HerobrineEntity.TempBlock temp : this.tempBlocks) {
         this.removeTempBlock(level, temp.pos(), true);
      }

      this.tempBlocks.clear();
      this.startMove(HerobrineEntity.Move.DEATH, this.getTarget());
   }

   private boolean tickDeathCinematic(ServerLevel level, int k) {
      if (k == 0) {
         this.moveAnchor = this.position();
         this.anim("death");
         this.setNoGravity(true);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 2.5F, 0.6F);
         HerobrineFx.rays(level, this, this.getPhase().ordinal(), 110);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.death_line").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false));
         }
      }

      Vec3 center = this.moveAnchor;
      double rise = Math.min(1.0D, (double)k / 40.0D) * 4.0D;
      double shake = 0.04D + (double)k * 0.0012D;
      this.setPos(center.x + (this.random.nextDouble() - 0.5D) * shake, center.y + rise, center.z + (this.random.nextDouble() - 0.5D) * shake);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      long debris = this.effects.stream().filter((e) -> e instanceof HerobrineEntity.Debris).count();
      if (k < 100 && debris < 160L) {
         int spawns = 1 + k / 18;

         for(int i = 0; i < spawns; ++i) {
            this.spawnDebris(level, center, 3.0D + (double)k * 0.17D);
         }
      }

      if (k == 80) {
         this.debrisAscending = true;
      }

      if (k % 14 == 7) {
         double angle = this.random.nextDouble() * Math.PI * 2.0D;
         double radius = 6.0D + this.random.nextDouble() * 12.0D;
         double x = center.x + Math.cos(angle) * radius;
         double z = center.z + Math.sin(angle) * radius;
         LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
         if (bolt != null) {
            bolt.moveTo(x, this.groundY(level, x, z, center.y), z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
         }
      }

      int beatEvery = Math.max(4, 16 - k / 8);
      if (k % beatEvery == 0) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3.0F, 0.5F + (float)k / 110.0F);
      }

      if (k == 50) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0F, 0.5F);
      }

      if (k == 95) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
      }

      if (k == 110) {
         this.deathClimax(level, center);
      }

      return false;
   }

   private void spawnDebris(ServerLevel level, Vec3 center, double radius) {
      double angle = this.random.nextDouble() * Math.PI * 2.0D;
      double dist = this.random.nextDouble() * radius;
      double x = center.x + Math.cos(angle) * dist;
      double z = center.z + Math.sin(angle) * dist;
      BlockPos pos = BlockPos.containing(x, this.groundY(level, x, z, center.y) - 0.5D, z);
      BlockState state = level.getBlockState(pos);
      if (!state.isAir() && state.getRenderShape() == RenderShape.MODEL) {
         Vec3 at = Vec3.atCenterOf(pos);
         Display.BlockDisplay display = spawnBlockDisplay(level, state, at, 0.55F + this.random.nextFloat() * 0.45F, false);
         if (display != null) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y + 0.5D, at.z, 8, 0.3D, 0.1D, 0.3D, 0.05D);
            this.effects.add(new HerobrineEntity.Debris(this, display, state, at, 0.03D + this.random.nextDouble() * 0.06D, 40 + this.random.nextInt(40), (this.random.nextFloat() - 0.5F) * 20.0F, (this.random.nextFloat() - 0.5F) * 16.0F));
         }
      }
   }

   private void deathClimax(ServerLevel level, Vec3 center) {
      level.globalLevelEvent(1028, this.blockPosition(), 0);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4.0F, 0.5F);
      Vec3 floor = new Vec3(center.x, this.groundY(level, center.x, center.z, center.y), center.z);
      Vec3 heart = this.position().add(0.0D, 1.0D, 0.0D);
      HerobrineFx.pillar(level, floor, 3, 4.0F, 70.0F, 34);
      HerobrineFx.shock(level, floor, 3, 1.3F, 30.0F, 1.8F);
      HerobrineFx.sweep(level, floor, 3, 0.8F, 18.0F);
      HerobrineFx.burst(level, floor, 3, 7.0F);
      HerobrineFx.flare(level, heart, 3, 9.0F, 14);
      HerobrineFx.sparks(level, heart, 3, 220, 1.5F, 1.7F);

      for(HerobrineEntity.Effect effect : this.effects) {
         if (effect instanceof HerobrineEntity.Debris debris) {
            debris.shatter(level);
         } else {
            effect.discard();
         }
      }

      this.effects.clear();
      level.setWeatherParameters(12000, 0, false, false);
      ServerLevel overworld = level.getServer().overworld();
      long time = overworld.getDayTime();
      long timeOfDay = time % 24000L;
      if (timeOfDay < 1000L || timeOfDay > 11000L) {
         overworld.setDayTime(time - timeOfDay + (timeOfDay < 1000L ? 1000L : 25000L));
      }

      Advancement slayer = level.getServer().getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.removeEffect(MobEffects.DARKNESS);
         player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.defeated").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
         if (slayer != null) {
            player.getAdvancements().award(slayer, "slay_herobrine");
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

   private void phaseBurst(ServerLevel level) {
      HerobrineEntity.Phase next = this.pendingPhase != null ? this.pendingPhase : this.getPhase();
      this.pendingPhase = null;
      this.setPhase(next);
      this.stopTriggeredAnimation("action", "channel");
      this.anim("roar");
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null) {
         bolt.moveTo(this.getX(), this.getY(), this.getZ());
         bolt.setVisualOnly(true);
         level.addFreshEntity(bolt);
      }

      level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, next == HerobrineEntity.Phase.PHASE_2 ? 0.5F : 0.8F);
      Vec3 floor = new Vec3(this.getX(), this.groundY(level, this.getX(), this.getZ(), this.getY()), this.getZ());
      HerobrineFx.pillar(level, floor, next.ordinal(), 1.8F, 40.0F, 22);
      HerobrineFx.shock(level, floor, next.ordinal(), 1.0F, 12.0F, 1.2F);
      HerobrineFx.burst(level, floor, next.ordinal(), 4.0F);
      HerobrineFx.sparks(level, this.position().add(0.0D, 1.0D, 0.0D), next.ordinal(), 60, 1.0F, 0.9F);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(8.0D))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         this.strike(victim, 0.3F);
         this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 2.4D, 0.6D);
      }

      String messageKey = next == HerobrineEntity.Phase.PHASE_1 ? "message.legendarybosses.herobrine.phase1" : "message.legendarybosses.herobrine.phase2";

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable(messageKey));
      }

      if (next == HerobrineEntity.Phase.PHASE_1) {
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 0, false, false));
      } else if (next == HerobrineEntity.Phase.PHASE_2) {
         this.triggerBloodMoon(level);
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 1, false, false));
         this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
      }

   }

   private void checkPhaseThresholds() {
      if (this.currentMove != HerobrineEntity.Move.PHASE_SHIFT && this.currentMove != HerobrineEntity.Move.DEATH && !this.inBarrage && this.pendingPhase == null) {
         float healthFraction = this.getHealth() / this.getMaxHealth();
         HerobrineEntity.Phase phase = this.getPhase();
         if (phase == HerobrineEntity.Phase.BASE && healthFraction <= 0.66F) {
            this.beginPhaseShift(HerobrineEntity.Phase.PHASE_1);
         } else if (phase == HerobrineEntity.Phase.PHASE_1 && healthFraction <= 0.33F) {
            this.beginPhaseShift(HerobrineEntity.Phase.PHASE_2);
         }

      }
   }

   private void beginPhaseShift(HerobrineEntity.Phase next) {
      if (this.currentMove != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            this.finishMove(serverLevel);
         }
      }

      this.pendingPhase = next;
      this.startMove(HerobrineEntity.Move.PHASE_SHIFT, this.getTarget());
   }

   private void triggerBloodMoon(ServerLevel serverLevel) {
      serverLevel.setWeatherParameters(0, 6000, true, true);

      for(int i = 0; i < 6; ++i) {
         double ox = (this.random.nextDouble() - 0.5D) * 20.0D;
         double oz = (this.random.nextDouble() - 0.5D) * 20.0D;
         HerobrineFx.embers(serverLevel, new Vec3(this.getX() + ox, this.getY() + 6.0D + this.random.nextDouble() * 6.0D, this.getZ() + oz), HerobrineEntity.Phase.PHASE_2.ordinal(), 24, 2.5F, 0.12F);
      }

   }

   private void playEntrance(ServerLevel serverLevel) {
      LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(serverLevel);
      if (bolt != null) {
         bolt.moveTo(this.getX(), this.getY(), this.getZ());
         bolt.setVisualOnly(true);
         serverLevel.addFreshEntity(bolt);
      }

      serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 0.7F);
      this.eyeFlash(serverLevel);
      HerobrineFx.burst(serverLevel, this.position(), this.getPhase().ordinal(), 3.0F);

      for(Entity entity : serverLevel.getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(4.0D), (e) -> e != this && e instanceof LivingEntity)) {
         Vec3 push = entity.position().subtract(this.position()).normalize().scale(1.2D);
         entity.setDeltaMovement(push.x, 0.4D, push.z);
         entity.hurtMarked = true;
      }

   }

   private boolean tickEquality(ServerLevel level, int k) {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      if (k == 0) {
         this.anim("channel");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.HOSTILE, 2.0F, 0.6F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.equality").withStyle(ChatFormatting.DARK_RED));
         }
      }

      if (k == 0) {
         HerobrineFx.shock(level, this.position(), this.getPhase().ordinal(), 3.5F, 46.0F, 0.6F);
      }

      if (k == 14) {
         this.startEquality(level);
      }

      if (k == 16) {
         this.stopTriggeredAnimation("action", "channel");
         this.anim("roar");
         level.playSound((Player)null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.6F);
      }

      return k >= 36;
   }

   private void startEquality(ServerLevel level) {
      ItemParticleOption shards = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.NETHERITE_CHESTPLATE));
      int fighters = 0;

      for(ServerPlayer player : level.players()) {
         if (player.isAlive() && !player.isCreative() && !player.isSpectator() && !(horizontal(player.position().subtract(this.position())).lengthSqr() > 4096.0D)) {
            ++fighters;
            tellParticles(level, shards, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.3D, 0.5D, 0.3D, 0.1D);
            Vec3 chest = player.position().add(0.0D, 1.0D, 0.0D);
            HerobrineFx.flare(level, chest, this.getPhase().ordinal(), 1.5F, 10);
            HerobrineFx.sparks(level, chest, this.getPhase().ordinal(), 14, 0.5F, 0.25F);
            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 1.5F, 0.8F);
            player.displayClientMessage(Component.translatable("message.legendarybosses.herobrine.equality_you").withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD}), true);
         }
      }

      float lasts = Math.min(70.0F * (float)Math.max(1, fighters), this.getHealth() * 0.4F);
      this.equalityEndHealth = this.getHealth() - lasts;
      this.entityData.set(DATA_EQUALITY, true);
      this.applyPhaseLook(this.getPhase());
      level.sendParticles(shards, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 0.4D, 0.6D, 0.4D, 0.15D);
      HerobrineFx.burst(level, this.position(), this.getPhase().ordinal(), 2.0F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.HOSTILE, 1.6F, 0.6F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 0.7F);
   }

   private void endEquality(ServerLevel level, boolean announced) {
      this.equalityEndHealth = -1.0F;
      this.entityData.set(DATA_EQUALITY, false);
      this.applyPhaseLook(this.getPhase());
      if (announced) {
         level.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.5F, 0.7F);
         level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.NETHERITE_CHESTPLATE)), this.getX(), this.getY() + 1.0D, this.getZ(), 50, 0.5D, 0.7D, 0.5D, 0.25D);
         HerobrineFx.flare(level, this.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 3.0F, 10);
         HerobrineFx.sparks(level, this.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 40, 0.8F, 0.6F);

         for(ServerPlayer player : this.getBossBarPlayers()) {
            player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.equality_end").withStyle(ChatFormatting.DARK_RED));
         }

         if (this.currentMove != null) {
            this.finishMove(level);
         }

         if (this.getTarget() != null && this.getTarget().isAlive()) {
            this.startMove(HerobrineEntity.Move.METEOR_RAIN, this.getTarget());
         }

      }
   }

   public boolean isEqualityActive() {
      return this.entityData.get(DATA_EQUALITY);
   }

   public boolean isTakingEqualHit() {
      return this.takingEqualHit;
   }

   private float equalHitDamage(Player player, DamageSource source) {
      float damage;
      if (source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() == player) {
         damage = EqualityHandler.swingDamage(player, 8.0F);
      } else {
         if (source.is(DamageTypes.THORNS)) {
            return 0.0F;
         }

         damage = 4.0F;
      }

      return EqualityHandler.throughKitArmor(this, source, damage);
   }

   private void startBedrockBarrage(ServerLevel serverLevel) {
      this.inBarrage = true;
      this.barrageTicks = 0;
      this.barrageVolleyIndex = 0;
      this.barrageStartY = this.getY();
      this.barrageHoverY = this.getY() + this.findHoverClearance(serverLevel);
      this.setNoGravity(true);
      this.setDeltaMovement(Vec3.ZERO);
      this.getNavigation().stop();
      serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.6F);
      HerobrineFx.dust(serverLevel, this.position(), 10, 1.2F, 0.6F);
      HerobrineFx.sparks(serverLevel, this.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 16, 0.6F, 0.3F);
      this.anim("channel");

      for(ServerPlayer player : this.getBossBarPlayers()) {
         player.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.barrage"));
      }

   }

   private double findHoverClearance(ServerLevel serverLevel) {
      BlockPos feet = this.blockPosition();
      int clear = 0;

      for(int dy = 1; dy <= 15; clear = dy++) {
         BlockPos pos = feet.above(dy);
         if (!serverLevel.getBlockState(pos).getCollisionShape(serverLevel, pos).isEmpty()) {
            break;
         }
      }

      return Math.max(0.0D, Math.min(12.0D, (double)(clear - 3)));
   }

   private void tickBarrage() {
      Level progress = this.level();
      if (progress instanceof ServerLevel serverLevel) {
         this.getNavigation().stop();
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         double var10 = Math.min(1.0D, (double)this.barrageTicks / 20.0D);
         double eased = 1.0D - (1.0D - var10) * (1.0D - var10);
         this.setPos(this.getX(), this.barrageStartY + (this.barrageHoverY - this.barrageStartY) * eased, this.getZ());
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive()) {
            this.faceTowards(target);
            if (this.barrageTicks >= 20) {
               int firingTick = this.barrageTicks - 20;
               if (firingTick % 3 == 0) {
                  float charge = (float)(firingTick % 10) / 10.0F;

                  for(int i = 0; i < 3; ++i) {
                     HerobrineFx.flare(serverLevel, this.barrageOrigin(i), this.getPhase().ordinal(), 0.45F + 0.6F * charge, 5);
                  }
               }

               if (firingTick % 10 == 0) {
                  this.fireVolley(serverLevel, target);
               }

               if (firingTick >= 200) {
                  this.endBarrage(serverLevel);
                  return;
               }
            }

            ++this.barrageTicks;
         } else {
            this.endBarrage(serverLevel);
         }
      }
   }

   private void fireVolley(ServerLevel serverLevel, LivingEntity target) {
      boolean blueVolley = this.barrageVolleyIndex % 4 == 3;

      for(int i = 0; i < 3; ++i) {
         this.fireWitherSkull(serverLevel, target, this.barrageOrigin(i), blueVolley && i == 2);
      }

      ++this.barrageVolleyIndex;
      this.anim("volley");
      serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.2F, 0.8F + this.random.nextFloat() * 0.3F);
   }

   private Vec3 barrageOrigin(int index) {
      Vec3 forward = this.forward();
      Vec3 right = this.right();
      Vec3 chest = this.position().add(0.0D, 1.5D, 0.0D);
      Vec3 var10000;
      switch (index) {
         case 0:
            var10000 = chest.add(forward.scale(1.5D)).add(right.scale(-2.5D));
            break;
         case 1:
            var10000 = chest.add(forward.scale(1.5D)).add(right.scale(2.5D));
            break;
         default:
            var10000 = chest.add(0.0D, 2.5D, 0.0D);
      }

      return var10000;
   }

   private void fireWitherSkull(ServerLevel serverLevel, LivingEntity target, Vec3 origin, boolean dangerous) {
      Vec3 aimPoint = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
      double flightTicks = aimPoint.distanceTo(origin) / 1.8D;
      aimPoint = aimPoint.add(this.targetVelocity.x * flightTicks, 0.0D, this.targetVelocity.z * flightTicks);
      aimPoint = aimPoint.add((this.random.nextDouble() - 0.5D) * 1.5D, 0.0D, (this.random.nextDouble() - 0.5D) * 1.5D);
      Vec3 dir = aimPoint.subtract(origin).normalize();
      BedrockSkull skull = new BedrockSkull((EntityType)LbEntities.BEDROCK_SKULL.get(), serverLevel);
      skull.setOwner(this);
      skull.moveTo(origin.x, origin.y, origin.z, this.getYRot(), this.getXRot());
      skull.setDeltaMovement(dir.scale(1.2D));
      skull.xPower = dir.x * 0.12D;
      skull.yPower = dir.y * 0.12D;
      skull.zPower = dir.z * 0.12D;
      skull.setDangerous(dangerous);
      serverLevel.addFreshEntity(skull);
      HerobrineFx.sparks(serverLevel, origin, this.getPhase().ordinal(), 6, 0.2F, 0.3F);
   }

   private void endBarrage(ServerLevel serverLevel) {
      this.inBarrage = false;
      this.stopTriggeredAnimation("action", "channel");
      this.stopTriggeredAnimation("action", "volley");
      this.setNoGravity(false);
      this.fallDistance = 0.0F;
      Vec3 hover = this.position();
      this.teleportTo(this.getX(), this.barrageStartY, this.getZ());
      HerobrineFx.blink(serverLevel, this, hover, this.position(), this.getPhase().ordinal());
      this.anim("slam_down");
      serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.0F, 1.2F);
      HerobrineFx.burst(serverLevel, this.position(), this.getPhase().ordinal(), 2.2F);
      this.recoveryTicks = 20;
   }

   private void obsidianPincer(LivingEntity target) {
      Level _pm3 = this.level();
      if (_pm3 instanceof ServerLevel serverLevel) {
         if (this.pincerStage == HerobrineEntity.PincerStage.IDLE) {
            Vec3 toTarget = target.position().subtract(this.position());
            boolean closeAlongX = Math.abs(toTarget.z) >= Math.abs(toTarget.x);
            this.pincerCloseDir = closeAlongX ? Direction.EAST : Direction.SOUTH;
            this.pincerLineDir = closeAlongX ? Direction.SOUTH : Direction.EAST;
            this.pincerCenter = target.blockPosition();
            this.pincerOffset = 4;
            this.pincerTicks = 12;
            this.pincerStage = HerobrineEntity.PincerStage.WARNING;
            serverLevel.playSound((Player)null, this.pincerCenter, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 1.5F, 0.5F);
            this.placePincerWalls(serverLevel);
            this.markPincerZone(serverLevel, this.pincerTicks + 3);
            return;
         }
      }

   }

   private void markPincerZone(ServerLevel serverLevel, int life) {
      float close = (float)this.pincerOffset - 0.5F;
      float line = 3.5F;
      boolean alongX = this.pincerCloseDir.getAxis() == Axis.X;
      HerobrineFx.rect(serverLevel, this, Vec3.atBottomCenterOf(this.pincerCenter), this.getPhase().ordinal(), alongX ? close : line, alongX ? line : close, life);
   }

   private void tickPincer() {
      if (this.pincerStage != HerobrineEntity.PincerStage.IDLE) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var2;
            if (--this.pincerTicks > 0) {
               return;
            }

            switch (this.pincerStage) {
               case WARNING:
               case CLOSING:
                  --this.pincerOffset;
                  this.clearPincerBlocks(serverLevel, false);
                  this.shoveIntoPincer();
                  this.placePincerWalls(serverLevel);
                  serverLevel.playSound((Player)null, this.pincerCenter, SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.4F, 0.5F);
                  if (this.pincerOffset <= 1) {
                     this.crushPincer(serverLevel);
                     this.pincerStage = HerobrineEntity.PincerStage.HOLDING;
                     this.pincerTicks = 20;
                     this.markPincerZone(serverLevel, 3);
                  } else {
                     this.pincerStage = HerobrineEntity.PincerStage.CLOSING;
                     this.pincerTicks = 4;
                     this.markPincerZone(serverLevel, this.pincerTicks + 3);
                  }
                  break;
               case HOLDING:
                  this.endPincer(serverLevel);
            }

            return;
         }
      }

   }

   private BlockPos pincerColumnBase(ServerLevel serverLevel, int k, int a) {
      BlockPos col = this.pincerCenter.relative(this.pincerCloseDir, k).relative(this.pincerLineDir, a);

      for(int dy = 3; dy >= -3; --dy) {
         BlockPos pos = col.above(dy);
         if (serverLevel.getBlockState(pos).isAir() && !serverLevel.getBlockState(pos.below()).isAir()) {
            return pos;
         }
      }

      return col;
   }

   private void placePincerWalls(ServerLevel serverLevel) {
      for(int side : new int[]{-1, 1}) {
         for(int a = -3; a <= 3; ++a) {
            BlockPos base = this.pincerColumnBase(serverLevel, side * this.pincerOffset, a);

            for(int dy = 0; dy < 3; ++dy) {
               BlockPos pos = base.above(dy);
               if (serverLevel.getBlockState(pos).isAir()) {
                  serverLevel.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                  this.pincerBlocks.add(pos);
               }
            }

            if (a % 2 == 0) {
               HerobrineFx.dust(serverLevel, Vec3.atBottomCenterOf(base), 1, 0.3F, 0.5F);
            }
         }
      }

   }

   private void shoveIntoPincer() {
      for(LivingEntity entity : this.pincerVictims(this.pincerOffset + 1)) {
         int k = this.pincerCloseCoord(entity);
         if (Math.abs(k) >= this.pincerOffset) {
            int inward = k > 0 ? -1 : 1;
            Vec3 shift = Vec3.atLowerCornerOf(this.pincerCloseDir.getNormal()).scale((double)(inward * (Math.abs(k) - this.pincerOffset + 1)));
            entity.teleportTo(entity.getX() + shift.x, entity.getY(), entity.getZ() + shift.z);
            entity.hurtMarked = true;
         }
      }

   }

   private void crushPincer(ServerLevel serverLevel) {
      serverLevel.playSound((Player)null, this.pincerCenter, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6F, 0.5F);
      serverLevel.playSound((Player)null, this.pincerCenter, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.4F);
      serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), (double)this.pincerCenter.getX() + 0.5D, (double)this.pincerCenter.getY() + 1.0D, (double)this.pincerCenter.getZ() + 0.5D, 80, 0.4D, 0.8D, 1.7999999999999998D, 0.2D);
      Vec3 clash = Vec3.atBottomCenterOf(this.pincerCenter).add(0.0D, 1.2D, 0.0D);
      HerobrineFx.flare(serverLevel, clash, this.getPhase().ordinal(), 4.0F, 10);
      HerobrineFx.sparks(serverLevel, clash, this.getPhase().ordinal(), 40, 1.0F, 0.6F);

      for(LivingEntity entity : this.pincerVictims(1)) {
         entity.hurt(this.damageSources().mobAttack(this), 40.0F * this.getDamageScale());
         entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
         HerobrineFx.sparks(serverLevel, entity.position().add(0.0D, 1.0D, 0.0D), this.getPhase().ordinal(), 18, 0.3F, 0.4F);
      }

   }

   private List<LivingEntity> pincerVictims(int maxK) {
      Vec3 c = Vec3.atLowerCornerOf(this.pincerCloseDir.getNormal());
      Vec3 l = Vec3.atLowerCornerOf(this.pincerLineDir.getNormal());
      Vec3 center = Vec3.atBottomCenterOf(this.pincerCenter);
      Vec3 halfExtent = c.scale((double)maxK + 0.5D).add(l.scale(3.5D));
      AABB zone = new AABB(center.x - Math.abs(halfExtent.x), center.y - 3.0D, center.z - Math.abs(halfExtent.z), center.x + Math.abs(halfExtent.x), center.y + 3.0D + 3.0D, center.z + Math.abs(halfExtent.z));
      return this.victims(zone);
   }

   private int pincerCloseCoord(Entity entity) {
      BlockPos pos = entity.blockPosition();
      return this.pincerCloseDir.getAxis() == Axis.X ? pos.getX() - this.pincerCenter.getX() : pos.getZ() - this.pincerCenter.getZ();
   }

   private void endPincer(ServerLevel serverLevel) {
      this.clearPincerBlocks(serverLevel, true);
      this.pincerStage = HerobrineEntity.PincerStage.IDLE;
      this.pincerTicks = 0;
   }

   private void clearPincerBlocks(ServerLevel serverLevel, boolean crumble) {
      for(BlockPos pos : this.pincerBlocks) {
         if (serverLevel.isLoaded(pos) && serverLevel.getBlockState(pos).is(Blocks.OBSIDIAN)) {
            serverLevel.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            if (crumble) {
               serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 4, 0.3D, 0.3D, 0.3D, 0.05D);
            }
         }
      }

      this.pincerBlocks.clear();
   }

   private void tickEffects(ServerLevel level) {
      if (!this.effects.isEmpty()) {
         for(HerobrineEntity.Effect effect : new ArrayList<HerobrineEntity.Effect>(this.effects)) {
            boolean done = effect.tick(level);
            ++effect.age;
            if (done) {
               effect.discard();
               this.effects.remove(effect);
            }
         }

      }
   }

   private static Display.BlockDisplay spawnBlockDisplay(ServerLevel level, BlockState state, Vec3 at, float scale, boolean fullBright) {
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
         if (fullBright) {
            CompoundTag brightness = new CompoundTag();
            brightness.putInt("block", 15);
            brightness.putInt("sky", 15);
            tag.put("brightness", brightness);
         }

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

   private void placeTempBlock(ServerLevel level, BlockPos pos, int lifetime) {
      if (level.getBlockState(pos).isAir()) {
         level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
         this.tempBlocks.add(new HerobrineEntity.TempBlock(pos, this.tickCount + lifetime));
      }

   }

   private void tickTempBlocks(ServerLevel level) {
      if (!this.tempBlocks.isEmpty()) {
         Iterator<HerobrineEntity.TempBlock> iterator = this.tempBlocks.iterator();

         while(iterator.hasNext()) {
            HerobrineEntity.TempBlock temp = (HerobrineEntity.TempBlock)iterator.next();
            if (this.tickCount >= temp.expireTick()) {
               this.removeTempBlock(level, temp.pos(), true);
               iterator.remove();
            }
         }

      }
   }

   private void removeTempBlock(ServerLevel level, BlockPos pos, boolean crumble) {
      if (level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.OBSIDIAN)) {
         level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
         if (crumble) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 5, 0.3D, 0.3D, 0.3D, 0.05D);
         }
      }

   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         HerobrineFx.cancel(serverLevel, this);
         this.clearPincerBlocks(serverLevel, false);
         this.pincerStage = HerobrineEntity.PincerStage.IDLE;

         for(HerobrineEntity.TempBlock temp : this.tempBlocks) {
            this.removeTempBlock(serverLevel, temp.pos(), false);
         }

         this.tempBlocks.clear();

         for(HerobrineEntity.Effect effect : this.effects) {
            effect.discard();
         }

         this.effects.clear();
      }

      super.remove(reason);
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
      return this.level().getEntitiesOfClass(LivingEntity.class, area, this::canHarm);
   }

   private boolean canHarm(LivingEntity e) {
      return e != this && e.isAlive() && !e.isSpectator() && !(e instanceof HerobrineEntity);
   }

   private void facePoint(Vec3 point) {
      float yaw = (float)(Math.toDegrees(Math.atan2(point.z - this.getZ(), point.x - this.getX())) - 90.0D);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   private boolean strike(LivingEntity victim, float multiplier) {
      float base = this.isEqualityActive() ? 8.0F : (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      float damage = base * multiplier;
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

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(range, 1.5D, range))) {
         Vec3 to = horizontal(victim.position().subtract(this.position()));
         double dist = to.length();
         if (!(dist > range + (double)victim.getBbWidth() * 0.5D) && (!(dist > 0.8D) || !(to.normalize().dot(forward) < minDot)) && this.strike(victim, multiplier)) {
            this.knock(victim, dist > 0.001D ? to : forward, knockback, lift);
         }
      }

   }

   private void slashArc(ServerLevel level, double radius, double fromDeg, double toDeg, double height) {
      boolean spin = Math.abs(toDeg - fromDeg) > 200.0D;
      float roll = spin ? 7.0F : (toDeg > fromDeg ? -1.0F : 1.0F) * (18.0F + this.random.nextFloat() * 12.0F);
      HerobrineFx.slash(level, this.position().add(0.0D, height, 0.0D), this.forward(), this.getPhase().ordinal(), roll, (float)radius, spin ? 1.5F : 1.35F, (float)fromDeg, (float)toDeg);
   }

   private static void tellParticles(ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(x, y, z) < 4096.0D) {
            level.sendParticles(player, particle, true, x, y, z, count, dx, dy, dz, speed);
         }
      }

   }

   private void slamImpact(ServerLevel level, double radius, float multiplier) {
      level.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.3F, 0.7F);
      level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);
      HerobrineFx.burst(level, this.position(), this.getPhase().ordinal(), (float)radius);
      BlockState ground = level.getBlockState(this.blockPosition().below());
      if (ground.isAir()) {
         ground = Blocks.OBSIDIAN.defaultBlockState();
      }

      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.2D, this.getZ(), 80, radius * 0.4D, 0.2D, radius * 0.4D, 0.2D);

      for(LivingEntity victim : this.victims(this.getBoundingBox().inflate(radius, 2.0D, radius))) {
         Vec3 away = horizontal(victim.position().subtract(this.position()));
         if (!(away.length() > radius) && this.strike(victim, multiplier)) {
            this.knock(victim, away.lengthSqr() < 1.0E-4D ? this.forward() : away, 1.1D, 0.55D);
         }
      }

   }

   private boolean blinkTo(ServerLevel level, Vec3 dest) {
      Vec3 from = this.position();

      for(int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) {
         Vec3 candidate = new Vec3(dest.x, Math.floor(dest.y) + (double)dy, dest.z);
         AABB box = this.getDimensions(this.getPose()).makeBoundingBox(candidate);
         BlockPos below = BlockPos.containing(candidate.x, candidate.y - 0.5D, candidate.z);
         if (level.noCollision(this, box) && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
            this.teleportTo(candidate.x, candidate.y, candidate.z);
            this.getNavigation().stop();
            this.afterimage(level, from, candidate);
            level.playSound((Player)null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 1.5F);
            return true;
         }
      }

      return false;
   }

   private void afterimage(ServerLevel level, Vec3 from, Vec3 to) {
      HerobrineFx.blink(level, this, from, to, this.getPhase().ordinal());
   }

   private void eyeFlash(ServerLevel level) {
      HerobrineFx.eyeFlare(level, this, this.getPhase().ordinal(), 1.0F, 14);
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

   private DustParticleOptions phaseDust(float size) {
      Vector3f var10000;
      switch (this.getPhase()) {
         case BASE:
            var10000 = new Vector3f(0.35F, 0.9F, 1.0F);
            break;
         case PHASE_1:
            var10000 = new Vector3f(0.55F, 0.3F, 1.0F);
            break;
         case PHASE_2:
            var10000 = new Vector3f(0.85F, 0.05F, 0.1F);
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      Vector3f color = var10000;
      return new DustParticleOptions(color, size);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() == this) {
         return false;
      } else if (this.currentMove == HerobrineEntity.Move.DEATH && !isUnstoppable(source)) {
         return false;
      } else if (this.currentMove == HerobrineEntity.Move.PHASE_SHIFT && !isUnstoppable(source)) {
         return false;
      } else if (this.guardBlocks(source)) {
         return false;
      } else if (this.currentMove == HerobrineEntity.Move.DUEL && this.moveTick >= 80 && !this.clashed && !isUnstoppable(source) && source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof Player && source.getDirectEntity() == source.getEntity()) {
         this.clashed = true;
         return false;
      } else {
         boolean opening = this.currentMove == HerobrineEntity.Move.BROKEN || this.currentMove == HerobrineEntity.Move.EXECUTED;
         Player finisher = isUnstoppable(source) ? null : this.execution.finisher(source, this.currentMove == HerobrineEntity.Move.BROKEN, this.moveTick);
         boolean equal = false;
         if (this.isEqualityActive()) {
            Entity _pm4 = source.getEntity();
            if (_pm4 instanceof Player) {
               Player player = (Player)_pm4;
               if (!isUnstoppable(source)) {
                  amount = this.equalHitDamage(player, source);
                  if (amount <= 0.0F) {
                     return false;
                  }

                  equal = true;
               }
            }
         }

         Level _pm5 = this.level();
         if (_pm5 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)_pm5;
            Entity var14 = source.getDirectEntity();
            if (var14 instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)var14;
               if (source.getEntity() == attacker && !isUnstoppable(source)) {
                  float counterChance = 0.15F + 0.05F * (float)this.getPhase().ordinal();
                  if (this.currentMove == null && !this.inBarrage && this.counterCooldown <= 0 && this.distanceTo(attacker) < 5.0F && this.random.nextFloat() < counterChance) {
                     this.counterCooldown = HerobrineEntity.Move.COUNTER.cooldown;
                     this.startMove(HerobrineEntity.Move.COUNTER, attacker);
                     return false;
                  }

                  if (this.getPhase() == HerobrineEntity.Phase.PHASE_2 && !opening && this.random.nextFloat() < 0.15F) {
                     Vec3 caught = this.position().add(0.0D, 1.3D, 0.0D);
                     HerobrineFx.flare(serverLevel, caught, this.getPhase().ordinal(), 1.2F, 8);
                     HerobrineFx.sparks(serverLevel, caught, this.getPhase().ordinal(), 14, 0.25F, 0.4F);
                     serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 1.4F);
                     attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4));
                     return this.takeHit(source, amount * 0.05F, equal);
                  }
               }
            }
         }

         if (this.currentMove == HerobrineEntity.Move.JUDGMENT) {
            amount *= 0.4F;
         }

         if (finisher != null) {
            amount = this.execution.finishingDamage(amount);
         } else if (opening) {
            amount *= 1.5F;
         }

         boolean hurt = this.takeHit(source, amount, equal);
         if (hurt && finisher != null && this.currentMove == HerobrineEntity.Move.BROKEN && !this.isDeadOrDying()) {
            Object _pm7 = this.level();
            if (_pm7 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)_pm7;
               this.finishMove(serverLevel);
               this.execution.begin(finisher);
               this.startMove(HerobrineEntity.Move.EXECUTED, this.getTarget());
            }
         }

         return hurt;
      }
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      HerobrineFx.sparks(level, at, this.getPhase().ordinal(), extras ? 9 : 4, 0.12F, 0.28F);
      if (extras) {
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.9F + this.random.nextFloat() * 0.3F);
      }

   }

   private boolean takeHit(DamageSource source, float amount, boolean equal) {
      this.takingEqualHit = equal;

      boolean var4;
      try {
         var4 = super.hurt(source, amount);
      } finally {
         this.takingEqualHit = false;
      }

      return var4;
   }

   protected boolean isDisplacingPlayers() {
      return this.currentMove == HerobrineEntity.Move.RISING_DRAGON || this.currentMove == HerobrineEntity.Move.EXECUTION;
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
      Level struck = this.level();
      if (struck instanceof ServerLevel serverLevel) {
         this.anim("cast");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6F, 1.3F);
         Vec3 var4 = target.position().add(0.0D, 1.0D, 0.0D);
         HerobrineFx.streak(serverLevel, var4.add(0.0D, 10.0D, 0.0D), var4, this.getPhase().ordinal(), 0.5F, 9);
         HerobrineFx.flare(serverLevel, var4, this.getPhase().ordinal(), 3.0F, 10);
         HerobrineFx.sparks(serverLevel, var4, this.getPhase().ordinal(), 30, 0.5F, 0.7F);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.no_fly." + this.random.nextInt(3)));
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
      Level bound = this.level();
      if (bound instanceof ServerLevel serverLevel) {
         this.anim("cast");
         serverLevel.playSound((Player)null, this.blockPosition(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 0.8F, 0.7F);
         Vec3 var4 = target.position().add(0.0D, 1.0D, 0.0D);
         HerobrineFx.flare(serverLevel, var4, this.getPhase().ordinal(), 2.0F, 12);
         HerobrineFx.sparks(serverLevel, var4, this.getPhase().ordinal(), 18, 0.5F, 0.15F);
         target.sendSystemMessage(Component.translatable("message.legendarybosses.herobrine.gear." + this.random.nextInt(3)));
         target.addEffect(new MobEffectInstance((MobEffect)LbEffects.BOUND.get(), 160, 0));
      }
   }

   protected void onFightEndedFor(ServerPlayer player) {
      player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
      player.removeEffect((MobEffect)LbEffects.BOUND.get());
   }

   private final class CombatGoal extends Goal {
      private int strafeDir = 1;
      private int strafeTimer;
      private int sidestepTimer = 60;

      CombatGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = HerobrineEntity.this.getTarget();
         return target != null && target.isAlive() && HerobrineEntity.this.currentMove == null && !HerobrineEntity.this.inBarrage && !HerobrineEntity.this.directorHold;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void stop() {
         HerobrineEntity.this.getNavigation().stop();
         HerobrineEntity.this.getMoveControl().strafe(0.0F, 0.0F);
      }

      public void tick() {
         LivingEntity target = HerobrineEntity.this.getTarget();
         if (target != null) {
            double dist = (double)HerobrineEntity.this.distanceTo(target);
            HerobrineEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--this.strafeTimer <= 0) {
               this.strafeDir = -this.strafeDir;
               this.strafeTimer = 30 + HerobrineEntity.this.random.nextInt(50);
            }

            if (!(dist > 9.0D) && HerobrineEntity.this.hasLineOfSight(target)) {
               HerobrineEntity.this.getNavigation().stop();
               float forward = dist > 6.5D ? 0.8F : (dist < 3.0D ? -0.7F : 0.15F);
               HerobrineEntity.this.getMoveControl().strafe(forward, (float)this.strafeDir * 0.75F);
               HerobrineEntity.this.lookAt(target, 30.0F, 30.0F);
               if (--this.sidestepTimer <= 0 && HerobrineEntity.this.onGround()) {
                  Level _pm6 = HerobrineEntity.this.level();
                  if (_pm6 instanceof ServerLevel) {
                     ServerLevel serverLevel = (ServerLevel)_pm6;
                     this.sidestepTimer = 50 + HerobrineEntity.this.random.nextInt(60);
                     Vec3 side = HerobrineEntity.this.right().scale((double)this.strafeDir * 1.1D);
                     Vec3 from = HerobrineEntity.this.position();
                     HerobrineEntity.this.setDeltaMovement(side.x, 0.25D, side.z);
                     HerobrineEntity.this.hasImpulse = true;
                     HerobrineEntity.this.anim(this.strafeDir > 0 ? "dash_right" : "dash_left");
                     HerobrineFx.blink(serverLevel, HerobrineEntity.this, from, from.add(side.scale(1.8D)), HerobrineEntity.this.getPhase().ordinal());
                     serverLevel.playSound((Player)null, HerobrineEntity.this.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 0.8F, 1.6F);
                  }
               }

            } else {
               HerobrineEntity.this.getNavigation().moveTo(target, 1.2D);
            }
         }
      }
   }

   private final class Crescent extends HerobrineEntity.Effect {
      private static final double HALF_WIDTH = 2.2D;
      private Vec3 pos;
      private final Vec3 dir;
      private final Vec3 perp;
      private final int life;
      private final float damageMult;
      private final Set<Integer> hit = new HashSet();

      Crescent(Vec3 pos, Vec3 dir, int life, float damageMult) {
         this.pos = pos;
         this.dir = dir;
         this.perp = new Vec3(-dir.z, 0.0D, dir.x);
         this.life = life;
         this.damageMult = damageMult;
      }

      boolean tick(ServerLevel level) {
         Vec3 next = this.pos.add(this.dir.scale(1.1D));
         BlockPos blockAt = BlockPos.containing(next);
         if (!level.getBlockState(blockAt).getCollisionShape(level, blockAt).isEmpty()) {
            HerobrineFx.sparks(level, this.pos, HerobrineEntity.this.getPhase().ordinal(), 24, 0.7F, 0.45F);
            return true;
         } else {
            if (this.age == 0) {
               float roll = (HerobrineEntity.this.random.nextBoolean() ? 1.0F : -1.0F) * (10.0F + HerobrineEntity.this.random.nextFloat() * 14.0F);
               HerobrineFx.crescent(level, this.pos, this.dir, HerobrineEntity.this.getPhase().ordinal(), 1.1F, 2.2F, roll, this.life);
            }

            this.pos = next;

            for(LivingEntity victim : HerobrineEntity.this.victims(AABB.ofSize(this.pos, 5.4D, 3.0D, 5.4D))) {
               if (!this.hit.contains(victim.getId())) {
                  Vec3 rel = victim.position().add(0.0D, (double)victim.getBbHeight() * 0.5D, 0.0D).subtract(this.pos);
                  double along = rel.dot(this.dir);
                  double side = rel.dot(this.perp);
                  if (!(Math.abs(side) > 2.6D) && !(along < -1.2D) && !(along > 1.4D) && !(Math.abs(rel.y) > 1.6D)) {
                     this.hit.add(victim.getId());
                     if (HerobrineEntity.this.strike(victim, this.damageMult)) {
                        HerobrineEntity.this.knock(victim, this.dir, 0.9D, 0.3D);
                     }
                  }
               }
            }

            return this.age >= this.life;
         }
      }
   }

   private static final class Debris extends HerobrineEntity.Effect {
      private final HerobrineEntity owner;
      private final Display.BlockDisplay display;
      private final BlockState state;
      private final int life;
      private final float spinY;
      private final float spinX;
      private Vec3 pos;
      private Vec3 vel;

      Debris(HerobrineEntity owner, Display.BlockDisplay display, BlockState state, Vec3 pos, double riseSpeed, int life, float spinY, float spinX) {
         this.owner = owner;
         this.display = display;
         this.state = state;
         this.pos = pos;
         this.vel = new Vec3(0.0D, riseSpeed, 0.0D);
         this.life = life;
         this.spinY = spinY;
         this.spinX = spinX;
      }

      boolean tick(ServerLevel level) {
         if (this.display.isRemoved()) {
            return true;
         } else {
            this.vel = this.vel.add(0.0D, this.owner.debrisAscending ? 0.02D : 0.004D, 0.0D);
            this.pos = this.pos.add(this.vel);
            this.display.moveTo(this.pos.x, this.pos.y, this.pos.z, this.display.getYRot() + this.spinY, Mth.wrapDegrees(this.display.getXRot() + this.spinX));
            if (this.age >= this.life) {
               this.shatter(level);
               return true;
            } else {
               return false;
            }
         }
      }

      void shatter(ServerLevel level) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.state), this.pos.x, this.pos.y, this.pos.z, 10, 0.3D, 0.3D, 0.3D, 0.1D);
         this.display.discard();
      }

      void discard() {
      double var1;   // GROID: the decompiler left out its declaration
         this.display.discard();
      }
   }

   private abstract static class Effect {
      int age;

      abstract boolean tick(ServerLevel var1);

      void discard() {
      }
   }

   private final class Fissure extends HerobrineEntity.Effect {
      private Vec3 pos;
      private Vec3 dir;
      private int stepsLeft;
      private final LivingEntity homingTarget;
      private final Set<Integer> hit = new HashSet();

      Fissure(Vec3 start, Vec3 dir, int steps, LivingEntity homingTarget) {
         this.pos = start;
         this.dir = dir;
         this.stepsLeft = steps;
         this.homingTarget = homingTarget;
      }

      boolean tick(ServerLevel level) {
         if (this.age % 2 != 0) {
            Vec3 ahead = this.pos.add(this.dir.scale(1.5D));
            double gy = HerobrineEntity.this.groundY(level, ahead.x, ahead.z, this.pos.y);
            BlockPos below = BlockPos.containing(ahead.x, gy - 0.5D, ahead.z);
            BlockState ground = level.getBlockState(below);
            if (!ground.isAir()) {
               HerobrineEntity.tellParticles(level, new BlockParticleOption(ParticleTypes.BLOCK, ground), ahead.x, gy + 0.1D, ahead.z, 6, 0.3D, 0.0D, 0.3D, 0.05D);
            }

            Vec3 next = this.pos.add(this.dir);
            HerobrineFx.crack(level, this.pos, new Vec3(next.x, HerobrineEntity.this.groundY(level, next.x, next.z, this.pos.y), next.z), HerobrineEntity.this.getPhase().ordinal(), 0.75F, 34);
            return false;
         } else {
            if (this.homingTarget != null && this.homingTarget.isAlive()) {
               Vec3 desired = HerobrineEntity.horizontal(this.homingTarget.position().subtract(this.pos));
               if (desired.lengthSqr() > 1.0E-4D) {
                  double current = Math.atan2(this.dir.z, this.dir.x);
                  double wanted = Math.atan2(desired.z, desired.x);
                  double turn = Mth.clamp(Mth.wrapDegrees(Math.toDegrees(wanted - current)), -12.0D, 12.0D);
                  double next = current + Math.toRadians(turn);
                  this.dir = new Vec3(Math.cos(next), 0.0D, Math.sin(next));
               }
            }

            this.pos = this.pos.add(this.dir);
            this.pos = new Vec3(this.pos.x, HerobrineEntity.this.groundY(level, this.pos.x, this.pos.z, this.pos.y), this.pos.z);
            level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
            this.erupt(level, this.pos, 1 + HerobrineEntity.this.random.nextInt(3));
            return --this.stepsLeft <= 0;
         }
      }

      private void erupt(ServerLevel level, Vec3 at, int height) {
         BlockPos base = BlockPos.containing(at);
         AABB column = (new AABB((double)base.getX(), (double)base.getY(), (double)base.getZ(), (double)base.getX() + 1.0D, (double)(base.getY() + height), (double)base.getZ() + 1.0D)).inflate(0.3D);
         List<LivingEntity> inColumn = HerobrineEntity.this.victims(column);

         for(LivingEntity victim : inColumn) {
            if (this.hit.add(victim.getId()) && HerobrineEntity.this.strike(victim, 0.6F)) {
               victim.setDeltaMovement(victim.getDeltaMovement().x * 0.2D, 1.05D, victim.getDeltaMovement().z * 0.2D);
               victim.hurtMarked = true;
            }
         }

         if (inColumn.isEmpty()) {
            for(int dy = 0; dy < height; ++dy) {
               HerobrineEntity.this.placeTempBlock(level, base.above(dy), 30 + HerobrineEntity.this.random.nextInt(10));
            }
         }

         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), at.x, at.y + 0.5D, at.z, 12, 0.3D, 0.4D, 0.3D, 0.1D);
         HerobrineFx.sparks(level, new Vec3(at.x, at.y + (double)height, at.z), HerobrineEntity.this.getPhase().ordinal(), 5, 0.25F, 0.22F);
      }
   }

   private static enum Move {
      SLASH_COMBO(0, 0.0D, 4.5D, 30, 10, (String)null),
      SHADOW_STEP(0, 14.0D, 64.0D, 60, 12, (String)null),
      PHANTOM_RUSH(0, 3.0D, 16.0D, 160, 6, "phantom_rush"),
      SHOCKWAVE(0, 0.0D, 12.0D, 180, 5, "shockwave"),
      RISING_DRAGON(0, 0.0D, 10.0D, 200, 5, "rising_dragon"),
      CRESCENT(0, 5.0D, 26.0D, 110, 6, "crescent"),
      PINCER(0, 3.0D, 18.0D, 240, 4, "pincer"),
      FISSURE(1, 3.0D, 22.0D, 170, 5, "fissure"),
      SHARD_STORM(1, 5.0D, 28.0D, 200, 5, "shard_storm"),
      METEOR_RAIN(2, 0.0D, 40.0D, 360, 4, "meteor_rain"),
      JUDGMENT(2, 0.0D, 30.0D, 700, 3, "judgment"),
      DUEL(1, 2.0D, 22.0D, 620, 3, "duel"),
      EXECUTION(2, 0.0D, 6.0D, 300, 0, "execution"),
      EQUALITY(2, 0.0D, 0.0D, 0, 0, "equality"),
      COUNTER(0, 0.0D, 0.0D, 100, 0, "counter"),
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

      // $FF: synthetic method
      private static HerobrineEntity.Move[] $values() {
         return new HerobrineEntity.Move[]{SLASH_COMBO, SHADOW_STEP, PHANTOM_RUSH, SHOCKWAVE, RISING_DRAGON, CRESCENT, PINCER, FISSURE, SHARD_STORM, METEOR_RAIN, JUDGMENT, DUEL, EXECUTION, EQUALITY, COUNTER, PHASE_SHIFT, DEATH, BROKEN, EXECUTED};
      }
   }

   public static enum Phase {
      BASE,
      PHASE_1,
      PHASE_2;

      // $FF: synthetic method
      private static HerobrineEntity.Phase[] $values() {
         return new HerobrineEntity.Phase[]{BASE, PHASE_1, PHASE_2};
      }
   }

   private static enum PincerStage {
      IDLE,
      WARNING,
      CLOSING,
      HOLDING;

      // $FF: synthetic method
      private static HerobrineEntity.PincerStage[] $values() {
         return new HerobrineEntity.PincerStage[]{IDLE, WARNING, CLOSING, HOLDING};
      }
   }

   private final class Ring extends HerobrineEntity.Effect {
      private final Vec3 center;
      private final double speed;
      private final double maxRadius;
      private final float damageMult;
      private final Set<Integer> hit = new HashSet();
      private double radius = 0.5D;

      Ring(Vec3 center, double speed, double maxRadius, float damageMult) {
         this.center = center;
         this.speed = speed;
         this.maxRadius = maxRadius;
         this.damageMult = damageMult;
      }

      boolean tick(ServerLevel level) {
         double previous = this.radius;
         this.radius += this.speed;
         if (this.age == 0) {
            HerobrineFx.shock(level, this.center, HerobrineEntity.this.getPhase().ordinal(), (float)this.speed, (float)this.maxRadius);
         }

         for(LivingEntity victim : HerobrineEntity.this.victims(AABB.ofSize(this.center, this.radius * 2.0D + 2.0D, 5.0D, this.radius * 2.0D + 2.0D))) {
            if (!this.hit.contains(victim.getId())) {
               double dist = Math.hypot(victim.getX() - this.center.x, victim.getZ() - this.center.z);
               if (!(dist < previous - 0.6D) && !(dist > this.radius + 0.6D) && victim.onGround() && !(Math.abs(victim.getY() - this.center.y) > 1.5D)) {
                  this.hit.add(victim.getId());
                  if (HerobrineEntity.this.strike(victim, this.damageMult)) {
                     HerobrineEntity.this.knock(victim, new Vec3(victim.getX() - this.center.x, 0.0D, victim.getZ() - this.center.z), 0.9D, 0.75D);
                  }
               }
            }
         }

         return this.radius >= this.maxRadius;
      }
   }

   private static final class Shard extends HerobrineEntity.Effect {
      static final int ORBIT = 0;
      static final int FLY = 1;
      static final int METEOR = 2;
      private final HerobrineEntity owner;
      private final Display.BlockDisplay display;
      private Vec3 pos;
      private Vec3 vel = Vec3.ZERO;
      int mode;
      private int index;
      private int count;
      private Vec3 impact;
      private int fallTicks;
      private boolean finished;

      private Shard(HerobrineEntity owner, Display.BlockDisplay display, Vec3 pos, int mode) {
         this.owner = owner;
         this.display = display;
         this.pos = pos;
         this.mode = mode;
      }

      static HerobrineEntity.Shard orbiting(HerobrineEntity owner, ServerLevel level, int index, int count) {
         double angle = (double)index * Math.PI * 2.0D / (double)count;
         Vec3 start = owner.position().add(Math.cos(angle) * 2.4D, 0.0D, Math.sin(angle) * 2.4D);
         Display.BlockDisplay display = HerobrineEntity.spawnBlockDisplay(level, Blocks.OBSIDIAN.defaultBlockState(), start, 0.8F, false);
         if (display == null) {
            return null;
         } else {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), start.x, start.y + 0.2D, start.z, 10, 0.3D, 0.1D, 0.3D, 0.1D);
            HerobrineFx.dust(level, start, 3, 0.4F, 0.45F);
            HerobrineEntity.Shard shard = new HerobrineEntity.Shard(owner, display, start, 0);
            shard.index = index;
            shard.count = count;
            return shard;
         }
      }

      static HerobrineEntity.Shard meteor(HerobrineEntity owner, ServerLevel level, Vec3 start, Vec3 impact, int fallTicks) {
         Display.BlockDisplay display = HerobrineEntity.spawnBlockDisplay(level, Blocks.CRYING_OBSIDIAN.defaultBlockState(), start, 1.6F, true);
         if (display == null) {
            return null;
         } else {
            HerobrineEntity.Shard shard = new HerobrineEntity.Shard(owner, display, start, 2);
            shard.impact = impact;
            shard.fallTicks = fallTicks;
            shard.vel = impact.subtract(start).scale(1.0D / (double)fallTicks);
            int form = owner.getPhase().ordinal();
            HerobrineFx.zone(level, owner, impact, form, 2.2F, fallTicks, 0.35F);
            HerobrineFx.comet(level, owner, start, shard.vel, form, 1.0F, fallTicks);
            return shard;
         }
      }

      void launchAt(LivingEntity target) {
         Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
         double flight = aim.distanceTo(this.pos) / 1.4D;
         aim = aim.add(this.owner.targetVelocity.x * flight, 0.0D, this.owner.targetVelocity.z * flight);
         this.vel = aim.subtract(this.pos).normalize().scale(1.4D);
         this.mode = 1;
         this.age = 0;
      }

      boolean tick(ServerLevel level) {
         if (!this.finished && !this.display.isRemoved()) {
            switch (this.mode) {
               case 0:
                  Vec3 previous = this.pos;
                  double rise = Math.min(1.0D, (double)this.age / 12.0D);
                  double angle = (double)this.index * Math.PI * 2.0D / (double)this.count + (double)this.age * 0.18D;
                  this.pos = this.owner.position().add(Math.cos(angle) * 2.4D, 0.3D + rise * 2.6D + Math.sin((double)this.age * 0.3D + (double)this.index) * 0.15D, Math.sin(angle) * 2.4D);
                  HerobrineFx.streak(level, previous, this.pos, this.owner.getPhase().ordinal(), 0.09F, 7);
                  if (this.age > 120) {
                     LivingEntity target = this.owner.getTarget();
                     if (target == null || !target.isAlive()) {
                        this.shatter(level);
                        return true;
                     }

                     this.launchAt(target);
                  }
                  break;
               case 1:
                  Vec3 previous1 = this.pos;
                  this.vel = this.vel.add(0.0D, -0.012D, 0.0D);
                  this.pos = this.pos.add(this.vel);
                  HitResult blockHit = level.clip(new ClipContext(previous1, this.pos, Block.COLLIDER, Fluid.NONE, this.owner));
                  if (blockHit.getType() != Type.MISS) {
                     this.pos = blockHit.getLocation();
                     this.shatter(level);
                     return true;
                  }

                  Iterator var4 = this.owner.victims(AABB.ofSize(this.pos, 1.3D, 1.3D, 1.3D)).iterator();
                  if (var4.hasNext()) {
                     LivingEntity victim = (LivingEntity)var4.next();
                     if (this.owner.strike(victim, 0.55F)) {
                        this.owner.knock(victim, this.vel, 0.8D, 0.3D);
                     }

                     this.shatter(level);
                     return true;
                  }

                  HerobrineFx.streak(level, previous1, this.pos, this.owner.getPhase().ordinal(), 0.22F, 10);
                  if (this.age > 80) {
                     this.shatter(level);
                     return true;
                  }
                  break;
               case 2:
                  this.pos = this.pos.add(this.vel);
                  if (--this.fallTicks <= 0) {
                     HerobrineFx.quietExplosion(level, this.owner, new Vec3(this.impact.x, this.impact.y + 0.5D, this.impact.z), 2.4F, BlockInteraction.KEEP);
                     HerobrineFx.burst(level, this.impact, this.owner.getPhase().ordinal(), 2.4F, 3);
                     level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CRYING_OBSIDIAN.defaultBlockState()), this.impact.x, this.impact.y + 0.5D, this.impact.z, 40, 0.8D, 0.4D, 0.8D, 0.2D);
                     this.finished = true;
                     return true;
                  }
            }

            this.display.moveTo(this.pos.x, this.pos.y, this.pos.z, this.display.getYRot() + 23.0F, Mth.wrapDegrees(this.display.getXRot() + 17.0F));
            return false;
         } else {
            return true;
         }
      }

      void shatter(ServerLevel level) {
         if (!this.finished) {
            this.finished = true;
            level.playSound((Player)null, BlockPos.containing(this.pos), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.2F, 0.7F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()), this.pos.x, this.pos.y, this.pos.z, 20, 0.3D, 0.3D, 0.3D, 0.15D);
            HerobrineFx.sparks(level, this.pos, this.owner.getPhase().ordinal(), 12, 0.3F, 0.35F);
            this.display.discard();
         }
      }

      void discard() {
         this.finished = true;
         this.display.discard();
      }
   }

   private static record TempBlock(BlockPos pos, int expireTick) {
   }
}
