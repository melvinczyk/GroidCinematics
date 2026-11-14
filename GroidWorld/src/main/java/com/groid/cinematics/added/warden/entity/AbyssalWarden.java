package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.WRConfig;
import com.groid.cinematics.added.warden.network.WRNetwork;
import com.groid.cinematics.added.warden.registry.WREffects;
import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRParticles;
import com.groid.cinematics.added.warden.registry.WRSounds;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AbyssalWarden extends Monster implements GeoEntity {
   public static final int NONE = 0;
   public static final int EMERGE = 1;
   public static final int ROAR = 2;
   public static final int SWIPE = 3;
   public static final int SLAM = 4;
   public static final int SONIC = 5;
   public static final int ECHO = 6;
   public static final int SPIKES = 7;
   public static final int SEIZE = 8;
   public static final int BURROW = 9;
   public static final int EMERGE_ATTACK = 10;
   public static final int BEAM = 11;
   public static final int STAGGER = 12;
   public static final int PHASE_ROAR = 13;
   public static final int LEAP = 14;
   public static final int LEAP_LAND = 15;
   public static final int TOTEMS = 16;
   public static final int HARVEST = 17;
   public static final int GRASP = 18;
   private static final int STATE_COUNT = 19;
   public static final double CHEST_HEIGHT = 2.2D;
   private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(AbyssalWarden.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(AbyssalWarden.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_BEAM_YAW = SynchedEntityData.defineId(AbyssalWarden.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_BEAM_PITCH = SynchedEntityData.defineId(AbyssalWarden.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_BEAM_LENGTH = SynchedEntityData.defineId(AbyssalWarden.class, EntityDataSerializers.FLOAT);
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation RUN = RawAnimation.begin().thenLoop("run");
   private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("death");
   private static final RawAnimation[] ATTACK_ANIMS = new RawAnimation[19];
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final ServerBossEvent bossEvent = new ServerBossEvent(Component.translatable("entity.groidcinematics.wr_abyssal_warden"), BossBarColor.BLUE, BossBarOverlay.PROGRESS);
   private int attackTicks;
   private int globalCooldown = 40;
   private final int[] cooldowns = new int[19];
   private final int[] recent = new int[]{-1, -1};
   private boolean emerged;
   private boolean fightStarted;
   private boolean burrowed;
   private Vec3 burrowPos = Vec3.ZERO;
   private SculkMound mound;
   private Vec3 sonicDir = Vec3.ZERO;
   private boolean sonicLocked;
   private boolean bigHit;
   private float beamYaw;
   private float beamSweep = 1.0F;
   private int projectileHits;
   private int projectileDecay;
   private int elevatedTicks;
   private final Map<UUID, Vec3> echoPositions = new HashMap();
   private final List<UUID> heard = new ArrayList();
   private LivingEntity seized;
   private Vec3 leapFrom = Vec3.ZERO;
   private Vec3 leapTo = Vec3.ZERO;
   private final List<SoulOrb> orbs = new ArrayList();
   private final List<Vec3> graspPoints = new ArrayList();
   private long cityKey;
   private float seizeBreakDamage;

   public AbyssalWarden(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.xpReward = WRConfig.xpReward.get();
      this.setPersistenceRequired();
      this.setMaxUpStep(1.25F);
      this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
      this.setPathfindingMalus(BlockPathTypes.LAVA, -1.0F);
      if (!level.isClientSide) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(WRConfig.bossHealth.get());
         this.getAttribute(Attributes.ARMOR).setBaseValue(WRConfig.bossArmor.get());
         this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(WRConfig.bossArmorToughness.get());
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(WRConfig.meleeDamage.get());
         this.setHealth(this.getMaxHealth());
      }

      this.bossEvent.setDarkenScreen(true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 700.0D).add(Attributes.MOVEMENT_SPEED, 0.215D).add(Attributes.ATTACK_DAMAGE, 20.0D).add(Attributes.ARMOR, 14.0D).add(Attributes.ARMOR_TOUGHNESS, 8.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 48.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_STATE, 0);
      this.entityData.define(DATA_PHASE, 1);
      this.entityData.define(DATA_BEAM_YAW, 0.0F);
      this.entityData.define(DATA_BEAM_PITCH, 0.0F);
      this.entityData.define(DATA_BEAM_LENGTH, 0.0F);
   }

   public void setCityKey(long key) {
      this.cityKey = key;
   }

   public int getAttackState() {
      return this.entityData.get(DATA_STATE);
   }

   public int getPhase() {
      return this.entityData.get(DATA_PHASE);
   }

   public float getBeamYaw() {
      return this.entityData.get(DATA_BEAM_YAW);
   }

   public float getBeamPitch() {
      return this.entityData.get(DATA_BEAM_PITCH);
   }

   public float getBeamLength() {
      return this.entityData.get(DATA_BEAM_LENGTH);
   }

   public static Vec3 beamDirection(float yaw, float pitch) {
      float yr = yaw * ((float)Math.PI / 180F);
      float pr = pitch * ((float)Math.PI / 180F);
      return new Vec3((double)(-Mth.sin(yr) * Mth.cos(pr)), (double)(-Mth.sin(pr)), (double)(Mth.cos(yr) * Mth.cos(pr)));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "main", 4, (state) -> {
         if (this.isDeadOrDying()) {
            return state.setAndContinue(DEATH);
         } else {
            int s = this.getAttackState();
            if (s > 0 && s < 19) {
               return state.setAndContinue(ATTACK_ANIMS[s]);
            } else {
               return state.isMoving() ? state.setAndContinue(this.getPhase() >= 3 ? RUN : WALK) : state.setAndContinue(IDLE);
            }
         }
      })});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new AbyssalWarden.ChaseGoal());
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{AbyssalWarden.class, SculkSpawn.class}));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false));
   }

   public boolean canAttack(LivingEntity target) {
      return !(target instanceof SculkSpawn) && super.canAttack(target);
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
      if (!this.emerged) {
         this.emerged = true;
         this.startAttack(1);
      }

      this.decayCooldowns();
      this.updatePhase();
      this.trackCheese();
      int s = this.getAttackState();
      if (s != 0) {
         this.tickAttack(s);
         ++this.attackTicks;
      } else {
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive() && this.globalCooldown <= 0) {
            this.beginFightIfNeeded();
            this.pickNextAttack(target);
         }
      }

   }

   private void decayCooldowns() {
      if (this.globalCooldown > 0) {
         --this.globalCooldown;
      }

      for(int i = 0; i < this.cooldowns.length; ++i) {
         if (this.cooldowns[i] > 0) {
            int var10002 = this.cooldowns[i]--;
         }
      }

      if (this.projectileDecay > 0) {
         --this.projectileDecay;
      } else {
         this.projectileHits = 0;
      }

      if (this.getTarget() != null && this.tickCount % (this.getPhase() == 3 ? 28 : 46) == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_HEARTBEAT.get(), 3.0F, this.getPhase() == 3 ? 1.15F : 0.95F);
      }

   }

   private void updatePhase() {
      float frac = this.getHealth() / this.getMaxHealth();
      int want = frac > 0.7F ? 1 : (frac > 0.35F ? 2 : 3);
      if (want > this.getPhase()) {
         this.entityData.set(DATA_PHASE, want);
         this.bossEvent.setColor(want == 2 ? BossBarColor.GREEN : BossBarColor.WHITE);
         int s = this.getAttackState();
         if (s != 1 && s != 13) {
            this.releaseSeized(false);
            this.surfaceIfBurrowed();
            this.setNoGravity(false);
            this.setBeamLength(0.0F);
            this.startAttack(13);
         }
      }

   }

   private void trackCheese() {
      LivingEntity t = this.getTarget();
      if (t != null && t.getY() - this.getY() > 3.0D && this.distanceToSqr(t) > 16.0D) {
         ++this.elevatedTicks;
      } else {
         this.elevatedTicks = 0;
      }

   }

   private void beginFightIfNeeded() {
      if (!this.fightStarted) {
         this.fightStarted = true;
         double scaling = WRConfig.healthScalingPerPlayer.get();
         int extra = Math.max(0, this.nearbyPlayers(32.0D).size() - 1);
         if (scaling > 0.0D && extra > 0) {
            double base = this.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(base * (1.0D + (double)extra * scaling));
            this.setHealth(this.getMaxHealth());
         }

      }
   }

   private List<Player> nearbyPlayers(double radius) {
      return this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius), (p) -> !p.isSpectator() && !p.isCreative() && p.isAlive());
   }

   private void startAttack(int state) {
      this.attackTicks = 0;
      this.bigHit = false;
      this.sonicLocked = false;
      this.entityData.set(DATA_STATE, state);
      this.getNavigation().stop();
   }

   private void endAttack(int cooldown) {
      int s = this.getAttackState();
      if (s > 0 && s < 19) {
         this.cooldowns[s] = cooldown;
      }

      this.recent[1] = this.recent[0];
      this.recent[0] = s;
      int var10001;
      switch (this.getPhase()) {
         case 1:
            var10001 = 26 + this.random.nextInt(18);
            break;
         case 2:
            var10001 = 18 + this.random.nextInt(14);
            break;
         default:
            var10001 = 12 + this.random.nextInt(10);
      }

      this.globalCooldown = var10001;
      this.entityData.set(DATA_STATE, 0);
   }

   private boolean ready(int s) {
      return this.cooldowns[s] == 0 && this.recent[0] != s && this.recent[1] != s;
   }

   private void pickNextAttack(LivingEntity target) {
      double dist = (double)this.distanceTo(target);
      int phase = this.getPhase();
      List<int[]> c = new ArrayList();
      boolean cheese = this.projectileHits >= 4 || this.elevatedTicks > 60;
      if (cheese) {
         offer(c, 5, 45, this.cooldowns[5] == 0);
         offer(c, 6, 30, phase >= 2 && this.cooldowns[6] == 0);
         offer(c, 9, 60, phase >= 2 && WRConfig.enableBurrow.get() && this.cooldowns[9] == 0);
         offer(c, 14, 40, WRConfig.enableLeap.get() && this.cooldowns[14] == 0);
         offer(c, 18, 30, phase >= 2 && WRConfig.enableGrasp.get() && this.cooldowns[18] == 0);
         this.projectileHits = 0;
         this.elevatedTicks = 0;
      } else if (dist <= 5.0D) {
         offer(c, 3, 40, true);
         offer(c, 4, 22, this.ready(4));
         offer(c, 8, 22, phase >= 2 && WRConfig.enableSeize.get() && this.ready(8));
         offer(c, 7, 10, WRConfig.enableSpikes.get() && this.ready(7));
         offer(c, 2, 30, this.cooldowns[2] == 0 && this.nearbyPlayers(6.0D).size() >= 2);
         offer(c, 11, 12, phase >= 3 && WRConfig.enableBeam.get() && this.ready(11));
         offer(c, 18, 12, phase >= 2 && WRConfig.enableGrasp.get() && this.ready(18));
         offer(c, 17, 12, phase >= 2 && WRConfig.enableHarvest.get() && this.ready(17));
         offer(c, 16, 10, phase >= 2 && WRConfig.enableTotems.get() && this.ready(16) && this.totemsAlive() < 2);
      } else if (dist <= 12.0D) {
         offer(c, 5, 26, this.ready(5));
         offer(c, 7, 26, WRConfig.enableSpikes.get() && this.ready(7));
         offer(c, 4, 16, this.ready(4));
         offer(c, 6, 20, phase >= 2 && WRConfig.enableEcho.get() && this.ready(6));
         offer(c, 8, 14, phase >= 2 && WRConfig.enableSeize.get() && this.ready(8));
         offer(c, 9, 12, phase >= 2 && WRConfig.enableBurrow.get() && this.ready(9));
         offer(c, 11, 22, phase >= 3 && WRConfig.enableBeam.get() && this.ready(11));
         offer(c, 14, 22, WRConfig.enableLeap.get() && this.ready(14));
         offer(c, 18, 18, phase >= 2 && WRConfig.enableGrasp.get() && this.ready(18));
         offer(c, 17, 18, phase >= 2 && WRConfig.enableHarvest.get() && this.ready(17));
         offer(c, 16, 14, phase >= 2 && WRConfig.enableTotems.get() && this.ready(16) && this.totemsAlive() < 2);
      } else {
         offer(c, 5, 35, this.cooldowns[5] == 0);
         offer(c, 6, 25, phase >= 2 && WRConfig.enableEcho.get() && this.cooldowns[6] == 0);
         offer(c, 9, 35, phase >= 2 && WRConfig.enableBurrow.get() && this.cooldowns[9] == 0);
         offer(c, 14, 40, WRConfig.enableLeap.get() && this.cooldowns[14] == 0);
         offer(c, 17, 20, phase >= 2 && WRConfig.enableHarvest.get() && this.cooldowns[17] == 0);
         offer(c, 18, 20, phase >= 2 && WRConfig.enableGrasp.get() && this.cooldowns[18] == 0);
      }

      if (!c.isEmpty()) {
         int total = 0;

         for(int[] o : c) {
            total += o[1];
         }

         int roll = this.random.nextInt(total);

         for(int[] o : c) {
            roll -= o[1];
            if (roll < 0) {
               this.startAttack(o[0]);
               return;
            }
         }

      }
   }

   private static void offer(List<int[]> list, int state, int weight, boolean allowed) {
      if (allowed) {
         list.add(new int[]{state, weight});
      }

   }

   private void tickAttack(int s) {
      LivingEntity target = this.getTarget();
      int t = this.attackTicks;
      switch (s) {
         case 1:
            this.tickEmerge(t);
            break;
         case 2:
            this.tickRoar(t, target);
            break;
         case 3:
            this.tickSwipe(t, target);
            break;
         case 4:
            this.tickSlam(t, target);
            break;
         case 5:
            this.tickSonic(t, target);
            break;
         case 6:
            this.tickEcho(t, target);
            break;
         case 7:
            this.tickSpikes(t, target);
            break;
         case 8:
            this.tickSeize(t, target);
            break;
         case 9:
            this.tickBurrow(t, target);
            break;
         case 10:
            this.tickEmergeAttack(t);
            break;
         case 11:
            this.tickBeam(t, target);
            break;
         case 12:
            this.tickStagger(t);
            break;
         case 13:
            this.tickPhaseRoar(t);
            break;
         case 14:
            this.tickLeap(t, target);
            break;
         case 15:
            this.tickLeapLand(t);
            break;
         case 16:
            this.tickTotems(t, target);
            break;
         case 17:
            this.tickHarvest(t, target);
            break;
         case 18:
            this.tickGrasp(t, target);
            break;
         default:
            this.endAttack(0);
      }

   }

   private void faceTarget(LivingEntity target, float maxTurn) {
      if (target != null) {
         double dx = target.getX() - this.getX();
         double dz = target.getZ() - this.getZ();
         float want = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
         this.setYRot(Mth.approachDegrees(this.getYRot(), want, maxTurn));
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      }
   }

   protected float tickHeadTurn(float yRot, float animStep) {
      if (this.getAttackState() == 0) {
         return super.tickHeadTurn(yRot, animStep);
      } else {
         this.yBodyRot = this.getYRot();
         this.yBodyRotO = this.yRotO;
         this.yHeadRot = this.getYRot();
         return animStep;
      }
   }

   public Vec3 chestPos() {
      return new Vec3(this.getX(), this.getY() + 2.2D, this.getZ());
   }

   private Vec3 forward(double dist) {
      Vec3 f = Vec3.directionFromRotation(0.0F, this.yBodyRot);
      return this.position().add(f.scale(dist));
   }

   private float dmg(double base) {
      return (float)(base * WRConfig.damageMultiplier.get());
   }

   private void shake(float strength, int duration, double radius) {
      Level var6 = this.level();
      if (var6 instanceof ServerLevel server) {
         WRNetwork.sendShake(server, this.getX(), this.getY(), this.getZ(), radius, strength, duration);
      }

   }

   private boolean isAlly(Entity e) {
      return e instanceof AbyssalWarden || e instanceof SculkSpawn;
   }

   private boolean valid(LivingEntity e) {
      if (e != this && !this.isAlly(e) && e.isAlive()) {
         if (!(e instanceof Player)) {
            return true;
         }

         Player p = (Player)e;
         if (!p.isCreative() && !p.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   private void push(LivingEntity e, Vec3 v) {
      e.push(v.x, v.y, v.z);
      e.hurtMarked = true;
      if (e instanceof ServerPlayer sp) {
         sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
      }

   }

   private void groundDebris(int count, double spread) {
      Level lvl = this.level();
      if (lvl instanceof ServerLevel server) {
         BlockState ground = server.getBlockState(this.blockPosition().below());
         if (ground.isAir()) {
            ground = Blocks.SCULK.defaultBlockState();
         }

         server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1D, this.getZ(), count, spread, 0.2D, spread, 0.4D);
      }

   }

   private void tickEmerge(int t) {
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_EMERGE.get(), 4.0F, 1.0F);
         this.shake(0.4F, 70, 32.0D);
      }

      if (t % 4 == 0 && t < 50) {
         this.groundDebris(24, 1.0D);
      }

      if (t == 62) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 4.0F, 0.9F);
         this.shake(0.9F, 25, 40.0D);
         this.spawnEchoPulse(16.0F, 18);
      }

      if (t >= 80) {
         this.endAttack(0);
      }

   }

   private void tickRoar(int t, LivingEntity target) {
      this.faceTarget(target, 10.0F);
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 4.0F, 1.0F);
      }

      if (t == 18) {
         this.shake(0.7F, 20, 30.0D);
         this.spawnEchoPulse(8.0F, 10);

         for(Player p : this.nearbyPlayers(7.0D)) {
            p.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.meleeDamage.get() * 0.5D));
            Vec3 away = p.position().subtract(this.position()).normalize();
            this.push(p, new Vec3(away.x * 1.8D, 0.6D, away.z * 1.8D));
            p.addEffect(new MobEffectInstance((MobEffect)WREffects.SCULK_DAZE.get(), 80, 0));
         }
      }

      if (t >= 40) {
         this.endAttack(300);
      }

   }

   private void tickSwipe(int t, LivingEntity target) {
      this.faceTarget(target, t < 10 ? 20.0F : 6.0F);
      if (t == 3 && target != null && (double)this.distanceTo(target) > 3.5D) {
         Vec3 d = target.position().subtract(this.position()).normalize();
         this.setDeltaMovement(d.x * 0.8D, 0.2D, d.z * 0.8D);
         this.hasImpulse = true;
      }

      if (t == 12) {
         this.playSound((SoundEvent)WRSounds.BOSS_ATTACK.get(), 3.0F, 0.8F);
         this.meleeArc(5.5D, 0.55D, WRConfig.meleeDamage.get() * 1.3D, 0.6D);
         this.shake(0.75F, 12, 20.0D);
      }

      if (t == 26) {
         this.playSound((SoundEvent)WRSounds.BOSS_ATTACK.get(), 3.0F, 1.1F);
         this.meleeArc(5.0D, 0.0D, WRConfig.meleeDamage.get() * 0.8D, 1.3D);
         this.shake(0.3F, 6, 16.0D);
      }

      if (t >= 40) {
         this.endAttack(0);
      }

   }

   private void meleeArc(double range, double minDot, double damage, double knock) {
      Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);

      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 3.0D, range), this::valid)) {
         Vec3 to = e.position().subtract(this.position());
         Vec3 flat = new Vec3(to.x, 0.0D, to.z);
         if (!(flat.length() > range) && !(Math.abs(to.y) > 4.0D) && !(facing.dot(flat.normalize()) < minDot) && e.hurt(this.damageSources().mobAttack(this), this.dmg(damage))) {
            Vec3 n = flat.normalize();
            this.push(e, new Vec3(n.x * knock, 0.35D, n.z * knock));
            this.bigHit = true;
         }
      }

   }

   private void tickSlam(int t, LivingEntity target) {
      if (t < 18) {
         this.faceTarget(target, 14.0F);
      }

      if (t == 2) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 2.5F, 1.4F);
      }

      if (t == 24) {
         this.playSound((SoundEvent)WRSounds.BOSS_SLAM.get(), 4.0F, 1.0F);
         this.shake(1.3F, 26, 32.0D);
         Vec3 hand = this.forward(2.6D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(hand, hand)).inflate(2.2D, 2.0D, 2.2D), this::valid)) {
            if (e.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.slamDamage.get() * 1.4D))) {
               this.push(e, new Vec3(0.0D, 0.8D, 0.0D));
               this.bigHit = true;
            }
         }

         Shockwave wave = new Shockwave(this.level(), this, hand, ((Double)WRConfig.slamRadius.get()).floatValue(), 16, this.dmg(WRConfig.slamDamage.get()));
         this.level().addFreshEntity(wave);
         this.level().addFreshEntity(new EchoPulse(this.level(), hand.add(0.0D, 0.1D, 0.0D), ((Double)WRConfig.slamRadius.get()).floatValue(), 18));
         this.groundDebris(40, 1.6D);
      }

      if (t >= 50) {
         this.finishBigAttack(4, 200, 0.6F);
      }

   }

   private void finishBigAttack(int state, int cooldown, float staggerChance) {
      if (!this.bigHit && this.random.nextFloat() < staggerChance) {
         this.cooldowns[state] = cooldown;
         this.recent[1] = this.recent[0];
         this.recent[0] = state;
         this.startAttack(12);
      } else {
         this.endAttack(cooldown);
      }

   }

   private void tickSonic(int t, LivingEntity target) {
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_SONIC_CHARGE.get(), 3.5F, 1.0F);
      }

      if (t < 24) {
         this.faceTarget(target, 12.0F);
      }

      if (t == 24 && target != null) {
         this.sonicDir = target.getEyePosition().subtract(this.chestPos()).normalize();
         this.sonicLocked = true;
      }

      if (t == 32 && this.sonicLocked) {
         this.playSound((SoundEvent)WRSounds.BOSS_SONIC_BOOM.get(), 4.0F, 1.0F);
         this.shake(0.5F, 12, 30.0D);
         this.fireSonicWave(this.sonicDir, this.dmg(WRConfig.sonicBoomDamage.get()));
      }

      if (t >= 45) {
         this.endAttack(120);
      }

   }

   private void fireSonicWave(Vec3 dir, float damage) {
      SonicWave wave = new SonicWave(this.level(), this, this.chestPos().add(dir.scale(1.2D)), dir, damage);
      this.level().addFreshEntity(wave);
   }

   private void spawnEchoPulse(float radius, int life) {
      EchoPulse pulse = new EchoPulse(this.level(), this.position().add(0.0D, 0.1D, 0.0D), radius, life);
      this.level().addFreshEntity(pulse);
   }

   private void tickEcho(int t, LivingEntity target) {
      this.faceTarget(target, 6.0F);
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_SONIC_CHARGE.get(), 2.5F, 0.6F);
      }

      if (t == 20) {
         this.playSound((SoundEvent)WRSounds.BOSS_ECHO.get(), 4.0F, 1.0F);
         this.spawnEchoPulse(24.0F, 20);
         this.echoPositions.clear();
         this.heard.clear();

         for(Player p : this.nearbyPlayers(26.0D)) {
            this.echoPositions.put(p.getUUID(), p.position());
         }
      }

      if (t > 20 && t < 44) {
         for(Player p : this.nearbyPlayers(26.0D)) {
            Vec3 start = (Vec3)this.echoPositions.get(p.getUUID());
            if (start != null && !this.heard.contains(p.getUUID())) {
               double moved = Math.sqrt(Math.pow(p.getX() - start.x, 2.0D) + Math.pow(p.getZ() - start.z, 2.0D));
               boolean quiet = p.isShiftKeyDown() && moved < 2.5D;
               if (moved > 0.7D && !quiet || p.getDeltaMovement().y > 0.3D) {
                  this.heard.add(p.getUUID());
                  this.playSound((SoundEvent)WRSounds.BOSS_SONIC_CHARGE.get(), 2.0F, 1.6F);
               }
            }
         }
      }

      if (t == 44) {
         for(UUID id : this.heard) {
            Player p = this.level().getPlayerByUUID(id);
            if (p != null && this.valid(p)) {
               this.fireSonicWave(p.getEyePosition().subtract(this.chestPos()).normalize(), this.dmg(WRConfig.sonicBoomDamage.get() * 0.8D));
               p.addEffect(new MobEffectInstance((MobEffect)WREffects.SCULK_DAZE.get(), 100, 0));
            }
         }

         if (!this.heard.isEmpty()) {
            this.playSound((SoundEvent)WRSounds.BOSS_SONIC_BOOM.get(), 4.0F, 0.8F);
         }
      }

      if (t >= 50) {
         this.endAttack(260);
      }

   }

   private void tickSpikes(int t, LivingEntity target) {
      if (t < 14) {
         this.faceTarget(target, 15.0F);
      }

      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_SPIKES.get(), 3.5F, 0.9F);
      }

      if (t == 14 && target != null) {
         boolean trap = this.getPhase() >= 2 && this.random.nextBoolean();
         if (trap) {
            for(Player p : this.nearbyPlayers(18.0D)) {
               for(int i = 0; i < 10; ++i) {
                  double a = (Math.PI * 2D) * (double)i / 10.0D;
                  this.spawnSpike(p.getX() + Math.cos(a) * 3.2D, p.getY(), p.getZ() + Math.sin(a) * 3.2D, 14);
               }

               this.spawnSpike(p.getX(), p.getY(), p.getZ(), 20);
            }
         } else {
            Vec3 d = (new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ())).normalize();

            for(int i = 0; i < 15; ++i) {
               double k = 2.0D + (double)i * 1.35D;
               this.spawnSpike(this.getX() + d.x * k, this.getY(), this.getZ() + d.z * k, 6 + i);
            }
         }
      }

      if (t >= 45) {
         this.endAttack(160);
      }

   }

   private void spawnSpike(double x, double y, double z, int warmup) {
      double ground = this.findGroundY(x, y, z);
      if (!Double.isNaN(ground)) {
         this.level().addFreshEntity(new SculkSpike(this.level(), x, ground, z, warmup, this, this.dmg(WRConfig.spikeDamage.get())));
      }

   }

   private double findGroundY(double x, double y, double z) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + 2.0D), Mth.floor(z));

      for(int i = 0; i < 10; ++i) {
         BlockState here = this.level().getBlockState(pos);
         BlockPos below = pos.below();
         if (here.getCollisionShape(this.level(), pos).isEmpty() && !this.level().getBlockState(below).getCollisionShape(this.level(), below).isEmpty()) {
            return (double)pos.getY();
         }

         pos.move(0, -1, 0);
      }

      return Double.NaN;
   }

   private void tickSeize(int t, LivingEntity target) {
      if (t < 10) {
         this.faceTarget(target, 18.0F);
      }

      if (t == 4) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 2.5F, 1.5F);
         if (target != null && (double)this.distanceTo(target) > 3.0D) {
            Vec3 d = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(d.x * 1.0D, 0.15D, d.z * 1.0D);
            this.hasImpulse = true;
         }
      }

      if (t == 10) {
         Vec3 hand = this.forward(2.4D).add(0.0D, 1.4D, 0.0D);
         LivingEntity best = null;

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(hand, hand)).inflate(1.9D, 1.8D, 1.9D), this::valid)) {
            if (!(e.getBbHeight() > 3.0F) && (best == null || e.distanceToSqr(hand) < best.distanceToSqr(hand))) {
               best = e;
            }
         }

         if (best != null) {
            this.seized = best;
            this.seizeBreakDamage = 0.0F;
            this.playSound((SoundEvent)WRSounds.BOSS_ATTACK.get(), 3.0F, 0.6F);
            if (best instanceof Player) {
               Player p = (Player)best;
            }
         }
      }

      if (this.seized != null) {
         if (this.seized.isAlive() && !this.seized.isRemoved()) {
            if (t > 10 && t < 40) {
               Vec3 hold = this.forward(1.9D).add(0.0D, 2.2D, 0.0D);
               this.seized.teleportTo(hold.x, hold.y - (double)(this.seized.getBbHeight() / 2.0F), hold.z);
               this.seized.setDeltaMovement(Vec3.ZERO);
               this.seized.fallDistance = 0.0F;
               if (t % 4 == 2 && t >= 18) {
                  this.seized.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.meleeDamage.get() * 0.25D));
               }
            } else if (t == 40) {
               Vec3 f = Vec3.directionFromRotation(0.0F, this.yBodyRot + 40.0F);
               this.seized.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.meleeDamage.get() * 0.9D));
               this.push(this.seized, new Vec3(f.x * 2.2D, 0.9D, f.z * 2.2D));
               this.playSound((SoundEvent)WRSounds.BOSS_SLAM.get(), 3.0F, 1.3F);
               this.shake(0.9F, 14, 24.0D);
               this.seized = null;
            }
         } else {
            this.seized = null;
         }
      } else if (t == 30) {
         this.endAttack(240);
         return;
      }

      if (t >= 60) {
         this.endAttack(240);
      }

   }

   private void releaseSeized(boolean stagger) {
      if (this.seized != null) {
         this.push(this.seized, new Vec3(0.0D, 0.3D, 0.0D));
         this.seized = null;
         if (stagger) {
            this.cooldowns[8] = 300;
            this.startAttack(12);
         }
      }

   }

   private void tickBurrow(int t, LivingEntity target) {
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_BURROW.get(), 3.5F, 1.0F);
         this.burrowPos = this.position();
      }

      if (t < 25 && t % 3 == 0) {
         this.groundDebris(16, 0.8D);
      }

      if (t == 25) {
         this.burrowed = true;
         this.setInvisible(true);
         this.mound = new SculkMound(this.level(), this.burrowPos);
         this.level().addFreshEntity(this.mound);
      }

      if (t > 25) {
         if (target == null || !target.isAlive()) {
            this.surfaceAt(this.position());
            return;
         }

         Vec3 to = new Vec3(target.getX() - this.burrowPos.x, 0.0D, target.getZ() - this.burrowPos.z);
         if (to.length() < 1.4D || t > 110) {
            this.surfaceAt(new Vec3(this.burrowPos.x, target.getY(), this.burrowPos.z));
            return;
         }

         double speed = this.getPhase() >= 3 ? 0.55D : 0.45D;
         this.burrowPos = this.burrowPos.add(to.normalize().scale(speed));
         double gy = this.findGroundY(this.burrowPos.x, target.getY(), this.burrowPos.z);
         if (!Double.isNaN(gy)) {
            this.burrowPos = new Vec3(this.burrowPos.x, gy, this.burrowPos.z);
         }

         if (this.mound != null) {
            this.mound.setPos(this.burrowPos.x, this.burrowPos.y, this.burrowPos.z);
         }

         if (t % 8 == 0) {
            this.playSound((SoundEvent)WRSounds.BOSS_BURROW.get(), 1.5F, 1.3F);
         }
      }

   }

   private void surfaceAt(Vec3 pos) {
      double ground = this.findGroundY(pos.x, pos.y, pos.z);
      this.teleportTo(pos.x, Double.isNaN(ground) ? pos.y : ground, pos.z);
      if (this.mound != null) {
         this.mound.discard();
         this.mound = null;
      }

      this.startAttack(10);
   }

   private void surfaceIfBurrowed() {
      this.burrowed = false;
      this.setInvisible(false);
      if (this.mound != null) {
         this.mound.discard();
         this.mound = null;
      }

   }

   private void tickEmergeAttack(int t) {
      if (t == 0) {
         this.level().addFreshEntity(new LeapMarker(this.level(), this.position(), 3.0F, 20));
         this.playSound((SoundEvent)WRSounds.BOSS_BURROW.get(), 3.0F, 0.7F);
         this.shake(0.4F, 18, 24.0D);
      }

      if (t < 10 && t % 2 == 0) {
         this.groundDebris(18 + t * 3, 0.6D + (double)t * 0.08D);
      }

      if (t == 10) {
         this.burrowed = false;
         this.setInvisible(false);
         this.playSound((SoundEvent)WRSounds.BOSS_ERUPT.get(), 4.5F, 1.0F);
         this.shake(0.7F, 10, 26.0D);
         this.groundDebris(60, 1.2D);
      }

      if (t == 18) {
         this.shake(1.4F, 22, 30.0D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5D, 3.0D, 4.5D), this::valid)) {
            if (e.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.slamDamage.get()))) {
               Vec3 away = e.position().subtract(this.position()).normalize();
               this.push(e, new Vec3(away.x * 0.8D, 1.1D, away.z * 0.8D));
            }
         }

         this.level().addFreshEntity(new Shockwave(this.level(), this, this.position(), 6.0F, 10, this.dmg(WRConfig.slamDamage.get() * 0.6D)));
         this.level().addFreshEntity(new EchoPulse(this.level(), this.position().add(0.0D, 0.1D, 0.0D), 8.0F, 16));
         this.groundDebris(80, 2.0D);
      }

      if (t >= 40) {
         this.endAttack(0);
         this.cooldowns[9] = 350;
      }

   }

   private void setBeamLength(float len) {
      this.entityData.set(DATA_BEAM_LENGTH, len);
   }

   private void tickBeam(int t, LivingEntity target) {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.4D, 1.0D, 0.4D));
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_BEAM_CHARGE.get(), 4.0F, 0.7F);
      }

      if (t < 30) {
         this.faceTarget(target, 10.0F);
         if (target != null) {
            Vec3 to = target.getEyePosition().subtract(this.chestPos());
            double horiz = Math.sqrt(to.x * to.x + to.z * to.z);
            float pitch = (float)(-Math.toDegrees(Mth.atan2(to.y, horiz)));
            this.entityData.set(DATA_BEAM_PITCH, Mth.clamp(pitch, -30.0F, 40.0F));
         }
      }

      if (t == 30) {
         this.beamSweep = this.random.nextBoolean() ? 1.0F : -1.0F;
         this.beamYaw = this.yBodyRot - 50.0F * this.beamSweep;
         this.playSound((SoundEvent)WRSounds.BOSS_BEAM_FIRE.get(), 4.0F, 1.0F);
         this.shake(0.35F, 76, 30.0D);
      }

      if (t >= 30 && t <= 105) {
         float yaw = this.beamYaw + 100.0F * ((float)(t - 30) / 75.0F) * this.beamSweep;
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.yHeadRot = yaw;
         this.entityData.set(DATA_BEAM_YAW, yaw);
         this.sweepBeam(yaw, this.getBeamPitch(), t);
      }

      if (t == 106) {
         this.setBeamLength(0.0F);
      }

      if (t >= 120) {
         this.finishBigAttack(11, 500, 1.0F);
      }

   }

   private void sweepBeam(float yaw, float pitch, int t) {
      Vec3 dir = beamDirection(yaw, pitch);
      Vec3 from = this.chestPos();
      Vec3 maxEnd = from.add(dir.scale(26.0D));
      HitResult hit = this.level().clip(new ClipContext(from, maxEnd, Block.COLLIDER, Fluid.NONE, this));
      Vec3 end = hit.getType() == Type.MISS ? maxEnd : hit.getLocation();
      this.setBeamLength((float)from.distanceTo(end));
      if (t % 3 == 0) {
         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(from, end)).inflate(1.5D), this::valid)) {
            if (distanceToSegment(e.getBoundingBox().getCenter(), from, end) < 1.3D && e.hurt(this.damageSources().sonicBoom(this), this.dmg(WRConfig.beamDamage.get()))) {
               this.bigHit = true;
            }
         }
      }

      if (t % 4 == 0) {
         Level var12 = this.level();
         if (var12 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var12;
            server.sendParticles(ParticleTypes.SCULK_SOUL, end.x, end.y, end.z, 3, 0.3D, 0.3D, 0.3D, 0.03D);
         }
      }

   }

   static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double len = ab.lengthSqr();
      if (len < 1.0E-6D) {
         return p.distanceTo(a);
      } else {
         double k = Mth.clamp(p.subtract(a).dot(ab) / len, 0.0D, 1.0D);
         return p.distanceTo(a.add(ab.scale(k)));
      }
   }

   private void tickStagger(int t) {
      this.getNavigation().stop();
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_HURT.get(), 3.0F, 0.6F);
      }

      if (t >= 70) {
         this.endAttack(0);
      }

   }

   private void tickLeap(int t, LivingEntity target) {
      if (t < 10) {
         this.faceTarget(target, 20.0F);
      }

      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 3.0F, 1.3F);
         this.leapFrom = this.position();
         Vec3 aim = target != null ? target.position() : this.position();
         Vec3 flat = new Vec3(aim.x - this.leapFrom.x, 0.0D, aim.z - this.leapFrom.z);
         double d = Math.min(flat.length(), 18.0D);
         Vec3 land = flat.lengthSqr() < 1.0E-4D ? this.leapFrom : this.leapFrom.add(flat.normalize().scale(d));
         double gy = this.findGroundY(land.x, aim.y, land.z);
         this.leapTo = new Vec3(land.x, Double.isNaN(gy) ? aim.y : gy, land.z);
         this.level().addFreshEntity(new LeapMarker(this.level(), this.leapTo, 4.5F, 34));
      }

      if (t == 10) {
         this.setNoGravity(true);
         this.playSound((SoundEvent)WRSounds.BOSS_LEAP.get(), 4.0F, 1.0F);
         this.groundDebris(30, 1.0D);
         this.shake(0.5F, 8, 20.0D);
      }

      if (t >= 10 && t <= 28) {
         double k = (double)(t - 10) / 18.0D;
         double h = 6.0D + this.leapFrom.distanceTo(this.leapTo) * 0.15D;
         Vec3 want = this.leapFrom.lerp(this.leapTo, k).add(0.0D, h * 4.0D * k * (1.0D - k), 0.0D);
         this.setDeltaMovement(want.subtract(this.position()));
         this.hasImpulse = true;
      }

      if (t >= 28) {
         this.setNoGravity(false);
         this.setDeltaMovement(Vec3.ZERO);
         this.startAttack(15);
      }

   }

   private void tickLeapLand(int t) {
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_LAND.get(), 5.0F, 1.0F);
         this.shake(1.7F, 30, 36.0D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5D, 2.5D, 4.5D), this::valid)) {
            if (e.hurt(this.damageSources().mobAttack(this), this.dmg(WRConfig.slamDamage.get() * 1.6D))) {
               Vec3 away = e.position().subtract(this.position()).normalize();
               this.push(e, new Vec3(away.x * 1.2D, 0.9D, away.z * 1.2D));
               this.bigHit = true;
            }
         }

         this.level().addFreshEntity(new Shockwave(this.level(), this, this.position(), 7.5F, 12, this.dmg(WRConfig.slamDamage.get())));
         this.level().addFreshEntity(new EchoPulse(this.level(), this.position().add(0.0D, 0.1D, 0.0D), 10.0F, 18));
         this.groundDebris(60, 2.0D);
      }

      if (t >= 30) {
         this.cooldowns[14] = 260;
         this.finishBigAttack(14, 260, 0.5F);
      }

   }

   private int totemsAlive() {
      return this.level().getEntitiesOfClass(ShriekerTotem.class, this.getBoundingBox().inflate(32.0D)).size();
   }

   private void tickTotems(int t, LivingEntity target) {
      this.faceTarget(target, 8.0F);
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 3.5F, 0.7F);
      }

      if (t == 16) {
         Level lvl = this.level();
         if (lvl instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)lvl;
            this.playSound((SoundEvent)WRSounds.BOSS_SLAM.get(), 3.0F, 1.2F);
            this.shake(0.8F, 14, 24.0D);
            int want = Math.max(0, 3 - this.totemsAlive());

            for(int i = 0; i < want; ++i) {
               for(int attempt = 0; attempt < 10; ++attempt) {
                  double a = (Math.PI * 2D) * ((double)i + this.random.nextDouble() * 0.5D) / (double)Math.max(1, want);
                  double r = 5.0D + this.random.nextDouble() * 4.0D;
                  double x = this.getX() + Math.cos(a) * r;
                  double z = this.getZ() + Math.sin(a) * r;
                  double gy = this.findGroundY(x, this.getY(), z);
                  if (!Double.isNaN(gy)) {
                     ShriekerTotem totem = (ShriekerTotem)((EntityType)WREntities.SHRIEKER_TOTEM.get()).create(server);
                     if (totem == null) {
                        break;
                     }

                     totem.moveTo(x, gy, z, this.random.nextFloat() * 360.0F, 0.0F);
                     if (server.noCollision(totem)) {
                        totem.setup(this, this.dmg(WRConfig.sonicBoomDamage.get() * 0.5D), i * 23);
                        server.addFreshEntity(totem);
                        break;
                     }
                  }
               }
            }
         }
      }

      if (t >= 40) {
         this.endAttack(700);
      }

   }

   private void tickHarvest(int t, LivingEntity target) {
      this.faceTarget(target, 6.0F);
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_BEAM_CHARGE.get(), 3.0F, 1.3F);
         this.orbs.clear();
      }

      if (t == 10) {
         int n = this.getPhase() >= 3 ? 8 : 6;

         for(int i = 0; i < n; ++i) {
            SoulOrb orb = new SoulOrb(this.level(), this, i, n, this.dmg(WRConfig.sonicBoomDamage.get() * 0.45D));
            this.orbs.add(orb);
            this.level().addFreshEntity(orb);
         }

         this.spawnEchoPulse(5.0F, 10);
      }

      if (t >= 40 && (t - 40) % 5 == 0) {
         List<Player> players = this.nearbyPlayers(24.0D);

         for(SoulOrb orb : this.orbs) {
            if (!orb.isRemoved() && !orb.isLaunched()) {
               if (!players.isEmpty()) {
                  orb.launch((LivingEntity)players.get(this.random.nextInt(players.size())));
               } else {
                  orb.discard();
               }
               break;
            }
         }
      }

      if (t >= 85) {
         for(SoulOrb orb : this.orbs) {
            if (!orb.isRemoved() && !orb.isLaunched()) {
               orb.discard();
            }
         }

         this.orbs.clear();
         this.endAttack(380);
      }

   }

   private void tickGrasp(int t, LivingEntity target) {
      this.faceTarget(target, 10.0F);
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_BURROW.get(), 3.0F, 0.8F);
      }

      if (t == 12) {
         this.graspPoints.clear();
         this.shake(0.6F, 10, 22.0D);

         for(Player p : this.nearbyPlayers(22.0D)) {
            this.graspPoints.add(p.position());
            if (this.getPhase() >= 3) {
               Vec3 ahead = p.position().add(p.getDeltaMovement().multiply(18.0D, 0.0D, 18.0D));
               double gy = this.findGroundY(ahead.x, p.getY(), ahead.z);
               if (!Double.isNaN(gy)) {
                  this.graspPoints.add(new Vec3(ahead.x, gy, ahead.z));
               }
            }
         }

         for(Vec3 pt : this.graspPoints) {
            this.level().addFreshEntity(new LeapMarker(this.level(), pt, 1.7F, 24));
         }
      }

      if (t == 34) {
         for(Vec3 pt : this.graspPoints) {
            this.level().addFreshEntity(new SculkHand(this.level(), pt, this.dmg(WRConfig.spikeDamage.get() * 0.35D)));
         }

         this.shake(0.5F, 8, 22.0D);
      }

      if (t >= 60) {
         this.endAttack(300);
      }

   }

   private void tickPhaseRoar(int t) {
      this.getNavigation().stop();
      if (t == 0) {
         this.playSound((SoundEvent)WRSounds.BOSS_PHASE_CHANGE.get(), 4.0F, 1.0F);
      }

      if (t == 20) {
         this.playSound((SoundEvent)WRSounds.BOSS_ROAR.get(), 4.0F, 0.75F);
         this.shake(1.1F, 30, 40.0D);
         this.spawnEchoPulse(12.0F, 14);

         for(Player p : this.nearbyPlayers(9.0D)) {
            Vec3 away = p.position().subtract(this.position()).normalize();
            this.push(p, new Vec3(away.x * 1.6D, 0.5D, away.z * 1.6D));
            p.addEffect(new MobEffectInstance((MobEffect)WREffects.SCULK_DAZE.get(), 100, 0));
         }
      }

      if (t == 25) {
         this.summonMinions();
      }

      if (t >= 50) {
         this.endAttack(0);
      }

   }

   private void summonMinions() {
      if (WRConfig.enableMinions.get() && this.getPhase() >= 2) {
         Level alive = this.level();
         if (alive instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)alive;
            int var11 = server.getEntitiesOfClass(SculkSpawn.class, this.getBoundingBox().inflate(40.0D)).size();
            int toSpawn = Math.min(WRConfig.minionsPerSummon.get(), WRConfig.maxMinions.get() - var11);
            if (toSpawn > 0) {
               this.playSound((SoundEvent)WRSounds.BOSS_SUMMON.get(), 4.0F, 1.0F);
            }

            for(int i = 0; i < toSpawn; ++i) {
               SculkSpawn minion = (SculkSpawn)((EntityType)WREntities.SCULK_SPAWN.get()).create(server);
               if (minion != null) {
                  for(int attempt = 0; attempt < 8; ++attempt) {
                     double a = this.random.nextDouble() * Math.PI * 2.0D;
                     double d = 2.5D + this.random.nextDouble() * 2.5D;
                     minion.moveTo(this.getX() + Math.cos(a) * d, this.getY() + 0.5D, this.getZ() + Math.sin(a) * d, this.random.nextFloat() * 360.0F, 0.0F);
                     if (server.noCollision(minion)) {
                        break;
                     }
                  }

                  minion.setOwner(this);
                  minion.finalizeSpawn(server, server.getCurrentDifficultyAt(minion.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                  server.addFreshEntity(minion);
               }
            }

            return;
         }
      }

   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide) {
         return false;
      } else if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      } else {
         int s = this.getAttackState();
         if (s != 1 && s != 13 && !this.burrowed) {
            if (!(source.getEntity() instanceof SculkSpawn) && !(source.getEntity() instanceof AbyssalWarden)) {
               if (source.is(DamageTypeTags.IS_PROJECTILE)) {
                  amount *= (float)(1.0D - WRConfig.projectileDamageReduction.get());
                  ++this.projectileHits;
                  this.projectileDecay = 100;
               }

               if (s == 12) {
                  amount *= ((Double)WRConfig.staggerDamageMultiplier.get()).floatValue();
               }

               float cap = (float)((double)this.getMaxHealth() * WRConfig.maxSingleHitFraction.get());
               amount = Math.min(amount, cap);
               boolean result = super.hurt(source, amount);
               if (result && this.seized != null && s == 8) {
                  this.seizeBreakDamage += amount;
                  if (this.seizeBreakDamage >= this.getMaxHealth() * 0.04F) {
                     this.releaseSeized(true);
                  }
               }

               return result;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return effect.getEffect() != MobEffects.DARKNESS && effect.getEffect() != MobEffects.LEVITATION && effect.getEffect() != MobEffects.WITHER ? super.canBeAffected(effect) : false;
   }

   public void knockback(double strength, double x, double z) {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean canBreatheUnderwater() {
      return true;
   }

   protected boolean canRide(Entity vehicle) {
      return false;
   }

   public boolean canChangeDimensions() {
      return false;
   }

   public void die(DamageSource source) {
      this.releaseSeized(false);
      this.surfaceIfBurrowed();
      this.setBeamLength(0.0F);
      super.die(source);

      if (!this.level().isClientSide && WRConfig.creditVanillaWardenKill.get()) {
         Entity var6 = source.getEntity();
         if (var6 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var6;
            Warden proxy = (Warden)EntityType.WARDEN.create(this.level());
            if (proxy != null) {
               proxy.moveTo(this.getX(), this.getY(), this.getZ());
               CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(player, proxy, source);
            }

            player.awardStat(Stats.ENTITY_KILLED.get(EntityType.WARDEN));
         }
      }

   }

   protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
      super.dropFromLootTable(source, causedByPlayer);
      if (WRConfig.rollVanillaWardenLoot.get()) {
         Level lvl = this.level();
         if (lvl instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)lvl;
            Warden proxy = (Warden)EntityType.WARDEN.create(server);
            if (proxy == null) {
               return;
            }

            proxy.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            ResourceLocation id = EntityType.WARDEN.getDefaultLootTable();
            LootTable table = server.getServer().getLootData().getLootTable(id);
            LootParams.Builder params = (new LootParams.Builder(server)).withParameter(LootContextParams.THIS_ENTITY, proxy).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.DAMAGE_SOURCE, source).withOptionalParameter(LootContextParams.KILLER_ENTITY, source.getEntity()).withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, source.getDirectEntity());
            if (causedByPlayer && this.lastHurtByPlayer != null) {
               params = params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, this.lastHurtByPlayer).withLuck(this.lastHurtByPlayer.getLuck());
            }

            table.getRandomItems(params.create(LootContextParamSets.ENTITY), this.getLootTableSeed(), this::spawnAtLocation);
            return;
         }
      }

   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1 && !this.level().isClientSide) {
         this.playSound((SoundEvent)WRSounds.BOSS_DEATH.get(), 5.0F, 1.0F);
         this.shake(0.5F, 90, 40.0D);
         this.bossEvent.setProgress(0.0F);
      }

      if (!this.level().isClientSide) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var2;
            if (this.deathTime % 4 == 0) {
               server.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1.5D + this.random.nextDouble(), this.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.03D);
            }

            if (this.deathTime == 96) {
               this.spawnEchoPulse(10.0F, 16);
               server.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 1.5D, this.getZ(), 40, 0.8D, 1.2D, 0.8D, 0.12D);
               this.playSound((SoundEvent)WRSounds.BOSS_SONIC_BOOM.get(), 4.0F, 0.6F);
            }
         }
      }

      if (this.deathTime >= 100 && !this.level().isClientSide() && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Emerged", this.emerged);
      tag.putBoolean("FightStarted", this.fightStarted);
      tag.putInt("Phase", this.getPhase());
      tag.putLong("City", this.cityKey);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.emerged = tag.getBoolean("Emerged");
      this.fightStarted = tag.getBoolean("FightStarted");
      this.cityKey = tag.getLong("City");
      int phase = Math.max(1, tag.getInt("Phase"));
      this.entityData.set(DATA_PHASE, phase);
      this.bossEvent.setColor(phase == 1 ? BossBarColor.BLUE : (phase == 2 ? BossBarColor.GREEN : BossBarColor.WHITE));
      this.burrowed = false;
      this.setInvisible(false);
      this.setNoGravity(false);
      this.entityData.set(DATA_STATE, 0);
   }

   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide && !this.isInvisible() && this.getAttackState() != 1) {
         int chance = this.getPhase() == 3 ? 2 : (this.getPhase() == 2 ? 4 : 7);
         if (this.random.nextInt(chance) == 0) {
            Vec3 c = this.chestPos();
            this.level().addParticle((ParticleOptions)WRParticles.SOUL_WISP.get(), c.x + (this.random.nextDouble() - 0.5D) * 1.2D, c.y + (this.random.nextDouble() - 0.3D), c.z + (this.random.nextDouble() - 0.5D) * 1.2D, 0.0D, 0.03D, 0.0D);
         }
      }

   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)WRSounds.BOSS_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)WRSounds.BOSS_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)WRSounds.BOSS_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound((SoundEvent)WRSounds.BOSS_STEP.get(), 1.4F, 1.0F);
   }

   protected float getSoundVolume() {
      return 3.0F;
   }

   public void playAmbientSound() {
      if (this.getAttackState() == 0) {
         super.playAmbientSound();
      }

   }

   static {
      String[] names = new String[]{null, "emerge", "roar", "swipe", "slam", "sonic", "echo", "spikes", "seize", "burrow", "emerge_attack", "beam", "stagger", "phase_roar", "leap", "leap_land", "totems", "harvest", "grasp"};

      for(int i = 1; i < names.length; ++i) {
         ATTACK_ANIMS[i] = RawAnimation.begin().thenPlayAndHold(names[i]);
      }

   }

   private class ChaseGoal extends Goal {
      ChaseGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         LivingEntity t = AbyssalWarden.this.getTarget();
         return t != null && t.isAlive() && AbyssalWarden.this.getAttackState() == 0;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         LivingEntity t = AbyssalWarden.this.getTarget();
         if (t != null) {
            double var10000;
            switch (AbyssalWarden.this.getPhase()) {
               case 2:
                  var10000 = 1.12D;
                  break;
               case 3:
                  var10000 = 1.4D;
                  break;
               default:
                  var10000 = 1.0D;
            }

            double speed = var10000;
            AbyssalWarden.this.getNavigation().moveTo(t, speed);
            AbyssalWarden.this.getLookControl().setLookAt(t, 30.0F, 30.0F);
         }
      }

      public void stop() {
         AbyssalWarden.this.getNavigation().stop();
      }
   }
}
