package com.groid.cinematics.added.soulslike.cinder;

import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public abstract class CinderBossEntity extends Monster implements GeoEntity, FightScores.Fight {
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final int POOL = 500000;
   private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> ANIMATION_GEN = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> VARIANT = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> FRAME = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> HITBOX = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> TELEPORTS = SynchedEntityData.defineId(CinderBossEntity.class, EntityDataSerializers.INT);
   protected final CinderScript script;
   protected float poolHealth = 500000.0F;
   private boolean recordingDamage;
   private boolean initialized;
   protected Vec3 jumpMarker;
   private int battleKind;
   private static final int BATTLE_UNDECIDED = 0;
   private static final int BATTLE_PLAYERS = 1;
   private static final int BATTLE_MOB = 2;
   private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
   private int lastSeenAnimationGen = -1;
   private static final double SNAP_DISTANCE_SQR = 64.0D;
   private double slbLerpX;
   private double slbLerpY;
   private double slbLerpZ;
   private float slbLerpYaw;
   private float slbLerpPitch;
   private long lastStepTick = Long.MIN_VALUE;
   private float damageBudget;
   public static final TagKey<MobEffect> EFFECTIVE_FOR_BOSSES = TagKey.create(Registries.MOB_EFFECT, new ResourceLocation("groidcinematics", "cinder/effective_for_bosses"));
   private UUID lastAttacker;
   private Vec3 deathDropPos;
   private static final Set<LivingEntity> MOB_FIGHTERS = Collections.newSetFromMap(new WeakHashMap());
   protected boolean retreating;
   private int retreatTicks;
   private int retreatBackTicks;
   private static final int RETREAT_BACKWARDS = 100;
   private static final int RETREAT_GIVE_UP = 600;
   private int snapUntilTick = -1;
   private int snappedAtTick = -1;

   protected CinderBossEntity(EntityType<? extends Monster> type, Level level, CinderScript.ClipTable clips) {
      super(type, level);
      this.setPersistenceRequired();
      this.setNoGravity(true);
      this.script = this.createScript(clips);
   }

   protected abstract CinderScript createScript(CinderScript.ClipTable var1);

   public static AttributeSupplier.Builder createCinderAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1024.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ARMOR_TOUGHNESS, 10.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 100.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION, "");
      this.entityData.define(ANIMATION_GEN, 0);
      this.entityData.define(VARIANT, "default");
      this.entityData.define(FRAME, 0);
      this.entityData.define(HITBOX, false);
      this.entityData.define(TELEPORTS, 0);
   }

   protected void registerGoals() {
   }

   public abstract String sourceBoss();

   public String assetName() {
      return this.sourceBoss().equals("aw") ? "abyss_watcher" : "soul_of_cinder";
   }

   public boolean isWatcher() {
      return false;
   }

   public float visualScale() {
      return 1.0F;
   }

   public boolean isWatcherModel() {
      return this.sourceBoss().equals("aw");
   }

   public CinderScript script() {
      return this.script;
   }

   protected float tickHeadTurn(float yaw, float distance) {
      this.yBodyRot = this.getYRot();
      this.yHeadRot = this.getYRot();
      return distance;
   }

   protected void showClip(String clip) {
      this.entityData.set(ANIMATION_GEN, this.entityData.get(ANIMATION_GEN) + 1);
      this.entityData.set(ANIMATION, clip);
   }

   public String currentAnimationName() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      AnimationController<CinderBossEntity> controller = new AnimationController(this, "main", 0, this::mainPredicate);
      controller.setSoundKeyframeHandler((event) -> {
      });
      controller.setParticleKeyframeHandler((event) -> {
      });
      controller.setCustomInstructionKeyframeHandler((event) -> {
      });
      controllers.add(new AnimationController[]{controller});
   }

   private PlayState mainPredicate(AnimationState<CinderBossEntity> state) {
      AnimationController<CinderBossEntity> controller = state.getController();
      int gen = this.entityData.get(ANIMATION_GEN);
      String anim = (String)this.entityData.get(ANIMATION);
      if (gen != this.lastSeenAnimationGen) {
         this.lastSeenAnimationGen = gen;
         String next = anim.isEmpty() ? "idle" : anim;
         String current = controller.getCurrentAnimation() == null ? "" : controller.getCurrentAnimation().animation().name();
         controller.setTransitionLength(this.animationTransitionTicks(current, next));
         controller.forceAnimationReset();
         controller.stop();
      }

      return state.setAndContinue(RawAnimation.begin().thenPlay(anim.isEmpty() ? "idle" : anim));
   }

   protected int animationTransitionTicks(String from, String to) {
      return 0;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.animatableCache;
   }

   public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
      boolean announced = this.tickCount <= this.snapUntilTick;
      this.snapUntilTick = -1;
      if (!announced && !(this.distanceToSqr(x, y, z) > 64.0D)) {
         this.slbLerpX = x;
         this.slbLerpY = y;
         this.slbLerpZ = z;
         this.slbLerpYaw = yaw;
         this.slbLerpPitch = pitch;
         super.lerpTo(x, y, z, yaw, pitch, this.glideSteps(steps), teleport);
      } else {
         this.snapTo(x, y, z, yaw, pitch);
         this.snappedAtTick = this.tickCount;
      }
   }

   protected int glideSteps(int steps) {
      return steps;
   }

   private void snapTo(double x, double y, double z, float yaw, float pitch) {
      this.lerpSteps = 0;
      this.setPos(x, y, z);
      this.setYRot(yaw);
      this.setXRot(pitch);
      this.setYHeadRot(yaw);
      this.setYBodyRot(yaw);
      this.setOldPosAndRot();
      this.yBodyRotO = yaw;
      this.yHeadRotO = yaw;
   }

   public AABB getBoundingBoxForCulling() {
      return "gigant_lightning_bolt".equals(this.currentAnimationName()) ? super.getBoundingBoxForCulling().expandTowards(0.0D, 36.0D, 0.0D).inflate(4.0D, 0.0D, 4.0D) : super.getBoundingBoxForCulling();
   }

   public boolean isNoGravity() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public void customServerAiStep() {
   }

   float limitDamage(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return amount;
      } else {
         CinderConfig.Boss cfg = this.configBoss();
         float cap = cfg.hitCap();
         if (cap > 0.0F) {
            amount = Math.min(cap, amount);
         }

         double range = cfg.rangeCap();
         if (range > 0.0D && source.getEntity() != null && source.getEntity() != this) {
            double d = Math.sqrt(this.distanceToSqr(source.getEntity()));
            double max = range * 1.5D;
            if (d >= max) {
               return 0.0F;
            }

            if (d > range) {
               amount *= (float)((max - d) / (max - range));
            }
         }

         if (cap > 0.0F && cfg.dpsCap() > 0.0F) {
            float room = cap - this.damageBudget;
            if (amount > room) {
               amount = room > 0.0F ? room : 0.1F;
               this.damageBudget = Math.max(this.damageBudget, cap);
            } else {
               this.damageBudget += amount;
            }
         }

         return amount;
      }
   }

   public float damageBudget() {
      return this.damageBudget;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide() && !this.isRemoved() && !this.isDeadOrDying()) {
         long now = this.level().getGameTime();
         if (now != this.lastStepTick) {
            this.lastStepTick = now;
            if (this.damageBudget > 0.0F) {
               this.damageBudget = Math.max(0.0F, this.damageBudget - this.configBoss().dpsCap() / 20.0F);
            }

            FightScores.act(this, this::serverStep);
         }
      }
   }

   static boolean effectAllowed(MobEffectInstance instance) {
      Registry<MobEffect> registry = BuiltInRegistries.MOB_EFFECT;
      return registry.getResourceKey(instance.getEffect()).flatMap(registry::getHolder).map((h) -> h.is(EFFECTIVE_FOR_BOSSES)).orElse(false);
   }

   public boolean canBeAffected(MobEffectInstance instance) {
      return !effectAllowed(instance) ? false : super.canBeAffected(instance);
   }

   public boolean canFreeze() {
      return false;
   }

   public void setTicksFrozen(int ticks) {
      super.setTicksFrozen(0);
   }

   private void serverStep() {
      if (!this.initialized) {
         this.initialized = true;
         AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
         if (armor != null) {
            armor.setBaseValue(this.configBoss().armor());
         }

         AttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
         if (toughness != null) {
            toughness.setBaseValue(this.configBoss().toughness);
         }

         if (this.vanillaHealthSpan() > 0) {
            this.applyHealthBase();
            super.setHealth(this.getMaxHealth());
         }

         this.onFirstTick();
      }

      this.entityData.set(FRAME, (int)this.level().getGameTime());
      this.script.tickClips();
      this.script.resetContext();
      this.mainTick();
   }

   public abstract CinderConfig.Boss configBoss();

   protected abstract void onFirstTick();

   protected abstract void mainTick();

   public void setHitbox(boolean active) {
      this.entityData.set(HITBOX, active);
   }

   protected int vanillaHealthSpan() {
      return 0;
   }

   public void newHitbox() {
      this.poolHealth = 500000.0F;
      if (this.vanillaHealthSpan() > 0) {
         this.applyHealthBase();
         super.setHealth(this.getMaxHealth());
      }

      this.setHitbox(true);
   }

   protected void applyHealthBase() {
      AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
      if (attribute != null && attribute.getBaseValue() != (double)this.vanillaHealthSpan()) {
         attribute.setBaseValue((double)this.vanillaHealthSpan());
      }

   }

   public boolean hitboxActive() {
      return this.entityData.get(HITBOX);
   }

   private int healthSpan() {
      AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
      return attribute == null ? this.vanillaHealthSpan() : (int)attribute.getBaseValue();
   }

   public int poolHealth() {
      if (this.vanillaHealthSpan() <= 0) {
         return (int)Math.floor((double)this.poolHealth);
      } else {
         int span = this.healthSpan();
         float max = this.getMaxHealth();
         return max <= 1.0F ? 500000 - span : (int)Math.floor((double)(500000.0F - (float)span * (max - this.getHealth()) / (max - 1.0F)));
      }
   }

   public void setPoolHealth(int value) {
      if (this.vanillaHealthSpan() <= 0) {
         this.poolHealth = (float)value;
      } else {
         int span = this.healthSpan();
         float max = this.getMaxHealth();
         super.setHealth(Math.max(1.0F, Math.min(max, max - (float)(500000 - value) * (max - 1.0F) / (float)span)));
      }
   }

   public boolean isPickable() {
      return !this.originalVariant().equals("invisible");
   }

   public void setHealth(float health) {
      if (this.recordingDamage && this.vanillaHealthSpan() <= 0) {
         this.poolHealth -= Math.max(0.0F, this.getHealth() - health);
      }

      super.setHealth(Math.max(1.0F, health));
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.GENERIC_KILL) && this.killByCommand()) {
         return true;
      } else if (!source.is(DamageTypes.GENERIC_KILL) && !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
         Entity attackerEntity = source.getEntity();
         if (attackerEntity instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)attackerEntity;
            if (!(attacker instanceof Player) && attacker != this) {
               this.enlist(attacker);
            }
         }

         if (!this.hitboxActive()) {
            return false;
         } else if (!source.is(DamageTypes.IN_WALL) && !source.is(DamageTypes.FALL)) {
            if (source.getEntity() == this) {
               return false;
            } else if (!this.acceptDamageFrom(source)) {
               return false;
            } else {
               float budgetBefore = this.damageBudget;
               amount = this.limitDamage(source, amount);
               if (amount <= 0.0F) {
                  return false;
               } else {
                  this.recordingDamage = true;
                  boolean hit;

                  try {
                     hit = super.hurt(source, amount);
                  } finally {
                     this.recordingDamage = false;
                     if (this.vanillaHealthSpan() <= 0) {
                        super.setHealth(this.getMaxHealth());
                     }

                  }

                  if (!hit) {
                     this.damageBudget = budgetBefore;
                  }

                  if (hit) {
                     Entity var6 = source.getEntity();
                     if (var6 instanceof Player) {
                        Player player = (Player)var6;
                        this.lastAttacker = player.getUUID();
                     }
                  }

                  if (hit) {
                     this.onHitboxDamaged(source);
                  }

                  return hit;
               }
            }
         } else {
            return false;
         }
      } else {
         this.onRemovedByCommand();
         this.discard();
         return true;
      }
   }

   public void scriptedDeath(@Nullable Vec3 dropPos) {
      if (!this.isRemoved() && !this.isDeadOrDying()) {
         Player killer = this.lastAttacker == null ? null : this.level().getPlayerByUUID(this.lastAttacker);
         if (killer != null && !killer.isAlive()) {
            killer = null;
         }

         if (killer != null) {
            this.setLastHurtByPlayer(killer);
         }

         DamageSource source = killer != null ? this.damageSources().playerAttack(killer) : this.damageSources().generic();
         this.deathDropPos = dropPos;
         super.setHealth(0.0F);
         this.die(source);
         this.deathDropPos = null;
         if (this.dead) {
            this.remove(RemovalReason.KILLED);
         }

      }
   }

   public ItemEntity spawnAtLocation(ItemStack stack, float yOffset) {
      if (this.deathDropPos != null && !stack.isEmpty() && !this.level().isClientSide()) {
         ItemEntity item = new ItemEntity(this.level(), this.deathDropPos.x, this.deathDropPos.y + (double)yOffset, this.deathDropPos.z, stack);
         item.setDefaultPickUpDelay();
         this.level().addFreshEntity(item);
         return item;
      } else {
         return super.spawnAtLocation(stack, yOffset);
      }
   }

   protected void tickDeath() {
      if (!this.level().isClientSide() && !this.isRemoved()) {
         this.remove(RemovalReason.KILLED);
      }

   }

   protected boolean isAlwaysExperienceDropper() {
      return true;
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   protected boolean acceptDamageFrom(DamageSource source) {
      return true;
   }

   protected void onHitboxDamaged(DamageSource source) {
   }

   protected void onRemovedByCommand() {
   }

   protected boolean killByCommand() {
      return false;
   }

   public void knockback(double strength, double x, double z) {
   }

   public static void syncBar(ServerBossEvent bar, ServerLevel level, Predicate<ServerPlayer> show) {
      for(ServerPlayer p : List.copyOf(bar.getPlayers())) {
         if (p.serverLevel() != level || !p.isAlive() || p.hasDisconnected() || !show.test(p)) {
            bar.removePlayer(p);
         }
      }

      for(ServerPlayer p : level.players()) {
         if (p.isAlive() && show.test(p)) {
            bar.addPlayer(p);
         }
      }

   }

   public static float healthProgress(int currentHealth, int maximumHealth) {
      return maximumHealth <= 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, (float)currentHealth / (float)maximumHealth));
   }

   public static float byDifficulty(float... originalValues) {
      return originalValues[Math.min(1, originalValues.length - 1)];
   }

   public List<LivingEntity> playersNear(Vec3 center, double radius) {
      return this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate(radius), (e) -> e != this && isVictim(e) && e.position().distanceTo(center) <= radius);
   }

   public static boolean isVictim(Entity e) {
      if (e instanceof LivingEntity l) {
         if (l.isAlive() && !(e instanceof ArmorStand)) {
            if (!(e instanceof Player)) {
               return true;
            }

            Player p = (Player)e;
            if (!p.isSpectator()) {
               return true;
            }
         }
      }

      return false;
   }

   public List<LivingEntity> fightersNear(Vec3 center, double radius) {
      return fightersIn(this.level(), (new AABB(center, center)).inflate(radius), (e) -> e != this && e.position().distanceTo(center) <= radius);
   }

   public static List<LivingEntity> fightersIn(Level level, AABB box, Predicate<LivingEntity> filter) {
      List<LivingEntity> out = new ArrayList();

      for(Player p : level.players()) {
         if (p.isAlive() && box.intersects(p.getBoundingBox()) && filter.test(p)) {
            out.add(p);
         }
      }

      if (!MOB_FIGHTERS.isEmpty()) {
         for(LivingEntity e : List.copyOf(MOB_FIGHTERS)) {
            if (!e.isRemoved() && e.isAlive()) {
               if (e.level() == level && box.intersects(e.getBoundingBox()) && isMobFighter(e) && filter.test(e)) {
                  out.add(e);
               }
            } else {
               MOB_FIGHTERS.remove(e);
            }
         }
      }

      return out;
   }

   public static boolean isMobFighter(Entity e) {
      if (e instanceof LivingEntity l) {
         if (!(e instanceof Player) && l.isAlive()) {
            int fight = FightScores.get(e, "slb_mob_fighter");
            int acting = FightScores.actingFight();
            return acting != 0 ? fight == acting : fight != 0;
         }
      }

      return false;
   }

   protected String targetObjective() {
      return "boss_target";
   }

   protected final void lockBattleKind() {
      boolean hasPlayer = this.level().players().stream().anyMatch((p) -> canFight(p) && FightScores.get(p, "in_boss_fight") == this.fightId());
      this.battleKind = hasPlayer ? 1 : 2;
      if (hasPlayer) {
         for(LivingEntity mob : List.copyOf(MOB_FIGHTERS)) {
            if (FightScores.get(mob, "slb_mob_fighter") == this.fightId()) {
               FightScores.set(mob, this.targetObjective(), 0);
               FightScores.set(mob, "in_boss_fight", 0);
               FightScores.set(mob, "slb_mob_fighter", 0);
               MOB_FIGHTERS.remove(mob);
            }
         }

      } else {
         List<LivingEntity> mobs = List.copyOf(MOB_FIGHTERS).stream().filter((m) -> m.isAlive() && FightScores.get(m, "slb_mob_fighter") == this.fightId()).toList();
         LivingEntity chosen = (LivingEntity)mobs.stream().filter((m) -> FightScores.get(m, this.targetObjective()) >= 1).findFirst().orElseGet(() -> this.getTarget() != null && mobs.contains(this.getTarget()) ? this.getTarget() : (LivingEntity)mobs.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null));

         for(LivingEntity mob : mobs) {
            if (mob != chosen) {
               FightScores.set(mob, this.targetObjective(), 0);
               FightScores.set(mob, "in_boss_fight", 0);
               FightScores.set(mob, "slb_mob_fighter", 0);
               MOB_FIGHTERS.remove(mob);
            }
         }

      }
   }

   public final boolean allowsPlayerJoin() {
      return this.battleKind != 2;
   }

   public final void unlockBattleKind() {
      this.battleKind = 0;
   }

   private boolean acceptsTarget(LivingEntity target) {
      if (this.battleKind == 0) {
         return true;
      } else if (this.battleKind == 1) {
         return target instanceof Player;
      } else {
         return !(target instanceof Player) && FightScores.get(target, "slb_mob_fighter") == this.fightId() && FightScores.get(target, this.targetObjective()) >= 1;
      }
   }

   public void enlist(LivingEntity e) {
      if (e != this && !(e instanceof Player) && isVictim(e) && this.level() instanceof ServerLevel) {
         if (this.isWatcher() && e instanceof CinderBossEntity) {
            CinderBossEntity b = (CinderBossEntity)e;
            if (b.isWatcher()) {
               return;
            }
         }

         FightScores.act(this, () -> {
            if (this.battleKind != 1) {
               boolean wasTarget = FightScores.get(e, this.targetObjective()) >= 1 && FightScores.get(e, "slb_mob_fighter") == this.fightId();
               if (this.battleKind != 2 || wasTarget) {
                  FightScores.set(e, "slb_mob_fighter", this.fightId());
                  MOB_FIGHTERS.add(e);
                  FightScores.set(e, "in_boss_fight", this.fightId());
                  if (!wasTarget) {
                     for(LivingEntity o : this.fightersNear(this.position(), 100.0D)) {
                        FightScores.set(o, this.targetObjective(), 0);
                     }

                     FightScores.set(e, this.targetObjective(), this.targetObjective().equals("boss_target") ? 5000 : '썐');
                  }
               }
            }
         });
      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (target == null || this.acceptsTarget(target)) {
         super.setTarget(target);
         if (target != null) {
            this.enlist(target);
         }

      }
   }

   public boolean anyoneToFight(double radius) {
      return !fightersIn(this.level(), this.getBoundingBox().inflate(radius), (e) -> e != this && (double)e.distanceTo(this) <= radius && canFight(e) && (this.battleKind != 2 || !(e instanceof Player))).isEmpty();
   }

   public List<LivingEntity> livingNear(Vec3 center, double radius, Predicate<LivingEntity> filter) {
      return this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate(radius), (e) -> e != this && e.isAlive() && e.position().distanceTo(center) <= radius && filter.test(e));
   }

   public void hit(LivingEntity victim, float amount) {
      victim.hurt(this.damageSources().mobAttack(this), amount);
   }

   public void hitWithFire(LivingEntity victim, float amount) {
      victim.hurt(this.damageSources().onFire(), amount);
   }

   public static int hitFlag(Entity e) {
      return FightScores.get(e, "boss_damage_hitbox");
   }

   public static void setHitFlag(Entity e, int v) {
      FightScores.set(e, "boss_damage_hitbox", v);
   }

   public void resetHitFlags(Vec3 center, double radius) {
      for(LivingEntity p : this.playersNear(center, radius)) {
         setHitFlag(p, 0);
      }

   }

   public void jumpTo(Vec3 marker) {
      this.jumpMarker = marker;
   }

   public boolean retreating() {
      return this.retreating;
   }

   public boolean updateRetreat(boolean anyone, String toRunning) {
      if (anyone) {
         if (this.retreating) {
            this.retreating = false;
            if (toRunning != null && this.script.isPlaying("backwards") && !this.script.isPlaying("backwards_to_idle")) {
               this.script.fn(toRunning);
            }
         }

         return false;
      } else {
         if (!this.retreating) {
            this.retreating = true;
            this.retreatTicks = 0;
            this.retreatBackTicks = 0;
         }

         this.retreatTicks += 10;
         return this.retreatTicks >= 600;
      }
   }

   protected void endRetreat() {
      this.retreating = false;
   }

   protected void retreatWalkOff() {
      if (this.retreating && !this.script.isPlaying("backwards_to_idle")) {
         if (this.script.isPlaying("running") && !this.script.isPlaying("running_to_backwards")) {
            this.script.set("movement_mode", 0);
            this.script.play("running_to_backwards");
         }

         if (this.script.isPlaying("backwards") && (++this.retreatBackTicks >= 100 || this.script.in("movement_active", 0, 0))) {
            this.script.pauseClip("backwards");
            this.script.set("movement_mode", 0);
            this.script.play("backwards_to_idle");
         }

      }
   }

   protected boolean retreatIntercepts(String name, String afterAttack, String toRecovery, boolean walkingOff) {
      if (this.retreating && name.equals(afterAttack)) {
         if (walkingOff) {
            this.script.set("recovery_meter", 0);
            this.script.set("damage_taken", 0);
         } else {
            this.script.fn(toRecovery);
         }

         return true;
      } else {
         return false;
      }
   }

   public void markTeleport() {
      this.entityData.set(TELEPORTS, this.entityData.get(TELEPORTS) + 1);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (TELEPORTS.equals(key) && this.level().isClientSide) {
         if (this.lerpSteps > 0) {
            this.snapTo(this.slbLerpX, this.slbLerpY, this.slbLerpZ, this.slbLerpYaw, this.slbLerpPitch);
         } else if (this.snappedAtTick != this.tickCount) {
            this.snapUntilTick = this.tickCount + 2;
         }

      }
   }

   public void turnTowards(Entity target, boolean eyes) {
      if (target != null) {
         this.script.faceBlended(eyes ? target.getEyePosition() : target.position(), 5.0D, 5.0D, false);
      }
   }

   public Sel fighters(double radius) {
      return Sel.players().dist(0.0D, radius).gm("!creative").gm("!spectator").score("in_boss_fight", this.fightId(), this.fightId());
   }

   public abstract int fightId();

   public static boolean canFight(Player p) {
      return p.isAlive() && !p.isCreative() && !p.isSpectator();
   }

   public static boolean canFight(LivingEntity e) {
      boolean var10000;
      if (e instanceof Player p) {
         var10000 = canFight(p);
      } else {
         var10000 = isMobFighter(e);
      }

      return var10000;
   }

   protected CinderRigEntity.Rig lightningRig() {
      return CinderRigEntity.Rig.LIGHTNING;
   }

   protected CinderRigEntity.Rig orbRig() {
      return CinderRigEntity.Rig.ORB;
   }

   protected void summonLightning(String clip) {
      Level rig = this.level();
      if (rig instanceof ServerLevel sl) {
         CinderRigEntity rig2 = CinderRigEntity.spawn(sl, this.lightningRig(), this, this.script.contextPos(), 0.0F, 0.0F);
         rig2.dropToSurface();
         rig2.play(clip);
      }
   }

   protected void lightningRain() {
      int meter = this.script.get("lightning_meter");
      if (meter == 140) {
         this.script.sound("slb.soc.lightning_jump.5", "hostile", 200.0D, 50.0D, 10.0F, 1.0F);
      }

      if (meter == 120) {
         this.spreadRainRigs();
      }

      if (meter == 110 || meter == 100 || meter == 90 || meter == 80 || meter == 70 || meter == 60 || meter == 51) {
         List<CinderRigEntity> idle = this.level().getEntitiesOfClass(CinderRigEntity.class, this.getBoundingBox().inflate(100.0D), (r) -> r.rig() == this.lightningRig() && !r.hasStarted());
         if (!idle.isEmpty()) {
            ((CinderRigEntity)idle.get(this.random.nextInt(idle.size()))).play("delayed_lightning");
         }
      }

      if (meter == 51) {
         this.script.set("lightning_meter", 1);
      }

      this.script.sub("lightning_meter", 1);
   }

   private void spreadRainRigs() {
      List<CinderRigEntity> rigs = this.level().getEntitiesOfClass(CinderRigEntity.class, this.getBoundingBox().inflate(100.0D), (r) -> r.rig() == this.lightningRig() && !r.hasStarted());
      List<Vec3> placed = new ArrayList();

      for(CinderRigEntity rig : rigs) {
         Vec3 best = null;

         for(int attempt = 0; attempt < 24; ++attempt) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double d = Math.sqrt(this.random.nextDouble()) * 15.0D;
            Vec3 c = new Vec3(this.getX() + Math.cos(a) * d, this.getY(), this.getZ() + Math.sin(a) * d);
            best = c;
            if (placed.stream().allMatch((p) -> p.distanceTo(c) >= 10.0D)) {
               break;
            }
         }

         placed.add(best);
         rig.moveTo(best.x, best.y, best.z, 0.0F, 0.0F);
         rig.dropToSurface();
      }

   }

   protected void summonOrbs() {
      Level n = this.level();
      if (n instanceof ServerLevel sl) {
         for(CinderRigEntity old : sl.getEntitiesOfClass(CinderRigEntity.class, this.getBoundingBox().inflate(10.0D), (r) -> r.rig() == this.orbRig())) {
            old.discard();
         }

         for(int n2 = 1; n2 <= 7; ++n2) {
            CinderRigEntity.spawn(sl, this.orbRig(), this, this.position(), this.getYRot(), 0.0F).setOrbNumber(n2);
         }

      }
   }

   public String originalVariant() {
      return (String)this.entityData.get(VARIANT);
   }

   public int originalFrame() {
      return this.entityData.get(FRAME);
   }

   public void originalVariant(String value) {
      this.entityData.set(VARIANT, value);
   }

   public boolean originalHitboxActive() {
      return this.hitboxActive();
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("CinderInitialized", this.initialized);
      tag.putBoolean("CinderHitbox", this.hitboxActive());
      tag.putFloat("CinderPool", this.poolHealth);
      tag.putInt("CinderBattleKind", this.battleKind);
      tag.putString("CinderVariant", this.originalVariant());
      tag.put("CinderScores", FightScores.save(this));
      CompoundTag clips = new CompoundTag();

      for(String clip : this.script.activeClips()) {
         clips.putInt(clip, this.script.clipTime(clip));
      }

      tag.put("CinderClips", clips);
      if (this.jumpMarker != null) {
         tag.putDouble("CinderJumpX", this.jumpMarker.x);
         tag.putDouble("CinderJumpY", this.jumpMarker.y);
         tag.putDouble("CinderJumpZ", this.jumpMarker.z);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.initialized = tag.getBoolean("CinderInitialized");
      this.setHitbox(tag.getBoolean("CinderHitbox"));
      this.poolHealth = tag.contains("CinderPool") ? tag.getFloat("CinderPool") : 500000.0F;
      this.battleKind = tag.getInt("CinderBattleKind");
      if (tag.contains("CinderVariant")) {
         this.originalVariant(tag.getString("CinderVariant"));
      }

      FightScores.load(this, tag.getCompound("CinderScores"));
      CompoundTag clips = tag.getCompound("CinderClips");

      for(String clip : clips.getAllKeys()) {
         this.script.restore(clip, clips.getInt(clip));
      }

      if (tag.contains("CinderJumpX")) {
         this.jumpMarker = new Vec3(tag.getDouble("CinderJumpX"), tag.getDouble("CinderJumpY"), tag.getDouble("CinderJumpZ"));
      }

   }
}
