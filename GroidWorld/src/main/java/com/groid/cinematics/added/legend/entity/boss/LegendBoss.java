package com.groid.cinematics.added.legend.entity.boss;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.event.BlackBoneCrater;
import com.groid.cinematics.added.legend.event.FlightLockHandler;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;

/**
 * GROID (by hand, never overwritten by tools/port_legendary.py): the Legendary Bosses' base, in place of the mod's AbstractLegendBoss. Kept from it: the
 * boss bar, the ability clock, the guard against ranged hits (from the second phase), {@code withstand}, turning and lunging, the flight lock and
 * BlackBone's crater leash, the death on zeroed health. Cut: the config's scaling (a memory boss's numbers are the Memory Duel's), the showcase and
 * director tools, the defeat and victory scenes and the departure (a memory just fades: docs/delve/MEMORY_HALL.md).
 */
public abstract class LegendBoss extends Monster {
   private static final double FLIGHT_LOCK_RADIUS = 64.0D;

   private static final EntityDataAccessor<Boolean> DATA_SHOWCASE_HELD = SynchedEntityData.defineId(LegendBoss.class, EntityDataSerializers.BOOLEAN);

   private static final EntityDataAccessor<Boolean> DATA_GUARDING = SynchedEntityData.defineId(LegendBoss.class, EntityDataSerializers.BOOLEAN);

   private static final float GUARD_TURN_SPEED = 40.0F;

   private static final int GUARD_HOLD_TICKS = 16;

   private static final int GUARD_FX_INTERVAL = 3;

   private static final double RANGED_REACH_MARGIN = 2.5D;

   private final ServerBossEvent bossEvent;

   private int abilityCooldown;

   private int guardTicks;

   private int guardFxCooldown;

   private boolean scriptedHit;

   private @Nullable Vec3 preBlockMotion;

   private float guardYaw = Float.NaN;

   private int withstandTicks;

   private @Nullable Vec3 craterCenter;

   private boolean craterRestricted;

   private int craterStrayTicks;

   private int craterLeapTicks;

   private static final double CRATER_EDGE = 46.5D;

   private static final double CRATER_SOFT = 3.0D;

   private static final double CRATER_STRAY = 3.0D;

   private static final int CRATER_STRAY_TICKS = 40;

   private static final double CRATER_FAR = 10.0D;

   private static final int CRATER_FORCE_TICKS = 120;

   private static final int WITHSTAND_TICKS = 30;

   private static final double WITHSTAND_SURGE_LENGTH = 14.0D;

   protected static final int DEPART_TICKS = 60;

   protected LegendBoss(EntityType<? extends LegendBoss> type, Level level) {
      super(type, level);
      this.xpReward = 100;
      this.bossEvent = new ServerBossEvent(this.getDisplayName(), BossBarColor.RED, BossBarOverlay.NOTCHED_10);
      this.abilityCooldown = this.getAbilityInterval();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_SHOWCASE_HELD, false);
      this.entityData.define(DATA_GUARDING, false);
   }

   protected void setBossBarColor(BossEvent.BossBarColor color) {
      this.bossEvent.setColor(color);
   }

   public int barPhase() {
      return 0;
   }

   protected void setBossBarName(Component name) {
      this.bossEvent.setName(name);
   }

   public static AttributeSupplier.Builder createBaseAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200.0D).add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.ATTACK_DAMAGE, 8.0D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ARMOR, 6.0D);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public float getDamageScale() {
      return 1.0F;   // GROID: the config scaled every hit; a memory boss's numbers are the Memory Duel's
   }

   public void tick() {
      if (this.preBlockMotion != null) {
         this.setDeltaMovement(this.preBlockMotion);
         this.preBlockMotion = null;
      }

      if (!this.level().isClientSide && !this.dead && (this.getHealth() <= 0.0F || Float.isNaN(this.getHealth()))) {
         this.dieFromZeroedHealth();
      }

      super.tick();
   }

   private void dieFromZeroedHealth() {
      DamageSource source;
      if (this.lastHurtByPlayer != null) {
         source = this.damageSources().playerAttack(this.lastHurtByPlayer);
      } else if (this.getLastDamageSource() != null) {
         source = this.getLastDamageSource();
      } else {
         source = this.damageSources().generic();
      }

      if (isUnstoppable(source)) {
         source = this.damageSources().generic();
      }

      if (Float.isNaN(this.getHealth())) {
         this.setHealth(0.0F);
      }

      this.deathTime = 0;
      this.die(source);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
   }

   protected abstract int getAbilityInterval();

   protected abstract void performSpecialAbility();

   public void directorHold(boolean hold) {
   }

   public void directorMove(String name) {
   }

   public int showcasePhase() {
      return 0;
   }

   public int showcasePhaseCount() {
      return 1;
   }

   protected float showcaseNextPhaseHealth() {
      return 0.0F;
   }

   protected boolean isPerformingMove() {
      return false;
   }

   public boolean isMidMove() {
      return this.isPerformingMove() || this.showcaseLocked();
   }

   public boolean showcaseLocked() {
      return false;
   }

   public boolean isShowcaseHeld() {
      return this.entityData.get(DATA_SHOWCASE_HELD);
   }

   public void setShowcaseHeld(boolean held) {
      this.entityData.set(DATA_SHOWCASE_HELD, held);
      this.directorHold(held);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         LivingEntity var2 = this.getTarget();
         if (var2 instanceof Player) {
            Player player = (Player)var2;
            if ((player.isCreative() || player.isSpectator()) && !this.isPerformingMove()) {
               this.setTarget((LivingEntity)null);
            }
         }
      }

      if (!this.level().isClientSide) {
         if (this.guardTicks > 0) {
            --this.guardTicks;
         }

         if (this.guardFxCooldown > 0) {
            --this.guardFxCooldown;
         }

         if (this.withstandTicks > 0) {
            --this.withstandTicks;
         }

         this.entityData.set(DATA_GUARDING, !this.showcaseLocked() && (this.withstandTicks > 0 || this.guardTicks > 0 && !this.isPerformingMove()));
      }

      if (!this.level().isClientSide && this.getTarget() != null && --this.abilityCooldown <= 0) {
         this.abilityCooldown = this.getAbilityInterval();
         this.performSpecialAbility();
      }

   }

   public void customServerAiStep() {
      super.customServerAiStep();
      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
      this.lockFightersFlight();
      this.holdToCrater();
   }

   private void holdToCrater() {
      if (this.tickCount % 10 == 0) {
         this.craterCenter = !this.isPassenger() && !this.inDeathCinematic() ? BlackBoneCrater.arenaAround(this.serverLevel(), this.position()) : null;
         if (this.craterCenter != null) {
            this.restrictTo(BlockPos.containing(this.craterCenter), 42);
            this.craterRestricted = true;
         } else if (this.craterRestricted) {
            this.clearRestriction();
            this.craterRestricted = false;
         }
      }

      if (this.craterCenter == null) {
         this.craterStrayTicks = 0;
         this.craterLeapTicks = 0;
      } else if (this.craterLeapTicks > 0) {
         --this.craterLeapTicks;
         this.fallDistance = 0.0F;
      } else {
         double dx = this.getX() - this.craterCenter.x;
         double dz = this.getZ() - this.craterCenter.z;
         double r = Math.sqrt(dx * dx + dz * dz);
         double past = r - 46.5D;
         this.craterStrayTicks = past > 3.0D ? this.craterStrayTicks + 1 : 0;
         if (!this.showcaseLocked() && !this.isShowcaseHeld()) {
            boolean due = past > 10.0D || this.craterStrayTicks >= 40;
            if (due && (!this.isPerformingMove() || this.craterStrayTicks >= 120)) {
               this.leapIntoCrater(dx / r, dz / r, r);
            }

         }
      }
   }

   private void leapIntoCrater(double nx, double nz, double r) {
      double dist = r - 38.5D;
      double drop = this.craterCenter.y - this.getY();
      int air;
      double vy;
      if (this.isNoGravity()) {
         vy = Mth.clamp(drop * 0.06D, -0.5D, 0.5D);
         air = 20;
      } else {
         vy = Mth.clamp(0.6D + dist * 0.015D, 0.6D, 1.2D);
         double y = 0.0D;
         double v = vy;
         air = 0;

         while(air < 80) {
            y += v;
            v = (v - 0.08D) * 0.98D;
            ++air;
            if (v < 0.0D && y <= drop + 0.5D) {
               break;
            }
         }
      }

      double reach = (1.0D - Math.pow(0.91D, (double)air)) / 0.09D;
      double speed = Math.min(dist / reach, 3.5D);
      this.getNavigation().stop();
      this.setDeltaMovement(-nx * speed, vy, -nz * speed);
      this.hasImpulse = true;
      this.fallDistance = 0.0F;
      this.craterLeapTicks = air + 10;
      this.craterStrayTicks = 0;
      ServerLevel level = this.serverLevel();
      BlockState under = level.getBlockState(this.getOnPos());
      if (!under.isAir()) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.1D, this.getZ(), 30, 0.6D, 0.1D, 0.6D, 0.2D);
      }

      level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2D, this.getZ(), 10, 0.5D, 0.1D, 0.5D, 0.03D);
      level.playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GOAT_LONG_JUMP, SoundSource.HOSTILE, 1.5F, 0.6F);
   }

   public void move(MoverType type, Vec3 delta) {
      if (type == MoverType.SELF && this.craterCenter != null && !this.level().isClientSide) {
         delta = this.clipToCrater(delta);
      }

      super.move(type, delta);
   }

   private Vec3 clipToCrater(Vec3 delta) {
      double rx = this.getX() - this.craterCenter.x;
      double rz = this.getZ() - this.craterCenter.z;
      double r = Math.sqrt(rx * rx + rz * rz);
      if (!(r < 43.5D) && !(r < 1.0E-4D)) {
         double nx = rx / r;
         double nz = rz / r;
         double out = delta.x * nx + delta.z * nz;
         if (out <= 0.0D) {
            return delta;
         } else {
            double keep = Mth.clamp((46.5D - r) / 3.0D, 0.0D, 1.0D);
            double cut = out - Math.min(out * keep, Math.max(0.0D, 46.5D - r));
            Vec3 motion = this.getDeltaMovement();
            double outMotion = motion.x * nx + motion.z * nz;
            if (outMotion > 0.0D) {
               this.setDeltaMovement(motion.x - nx * outMotion * (1.0D - keep), motion.y, motion.z - nz * outMotion * (1.0D - keep));
            }

            return new Vec3(delta.x - nx * cut, delta.y, delta.z - nz * cut);
         }
      } else {
         return delta;
      }
   }

   private void lockFightersFlight() {
      LivingEntity target = this.getTarget();
      if (target != null && target.isAlive() && LegendRules.FLIGHT_LOCK.get()) {
         boolean displacing = this.isDisplacingPlayers();

         for(ServerPlayer player : this.serverLevel().players()) {
            if (player.isAlive() && !player.isCreative() && !player.isSpectator()) {
               double dx = player.getX() - this.getX();
               double dz = player.getZ() - this.getZ();
               if (player == target || dx * dx + dz * dz <= 4096.0D) {
                  FlightLockHandler.lockFlight(player, displacing);
               }
            }
         }

      }
   }

   protected boolean isDisplacingPlayers() {
      return false;
   }

   protected boolean guardsAgainstShots() {
      return this.showcasePhase() >= 1;
   }

   protected boolean isReturnedShot(Entity direct) {
      return false;
   }

   protected boolean hurtUnguarded(DamageSource source, float amount) {
      this.scriptedHit = true;

      boolean var3;
      try {
         var3 = this.hurt(source, amount);
      } finally {
         this.scriptedHit = false;
      }

      return var3;
   }

   protected static boolean isUnstoppable(DamageSource source) {
      return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.getEntity() == null;
   }

   protected boolean guardBlocks(DamageSource source) {
      if (!this.scriptedHit && this.guardsAgainstShots()) {
         Entity shot = this.incomingShot(source);
         if (!this.isRangedHit(source, shot)) {
            return false;
         } else {
            Level lvl = this.level();
            if (lvl instanceof ServerLevel) {
               ServerLevel level = (ServerLevel)lvl;
               this.guardTicks = 16;
               if (this.preBlockMotion == null) {
                  this.preBlockMotion = this.getDeltaMovement();
               }

               Vec3 at = this.guardPoint(source, shot);
               boolean extras = this.guardFxCooldown <= 0;
               if (extras) {
                  this.guardFxCooldown = 3;
               }

               this.playGuardFx(level, at, extras);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   protected float tickHeadTurn(float yRot, float animStep) {
      if (!this.isGuarding()) {
         return super.tickHeadTurn(yRot, animStep);
      } else {
         if (!this.level().isClientSide && !Float.isNaN(this.guardYaw)) {
            this.setYHeadRot(Mth.approachDegrees(this.getYHeadRot(), this.guardYaw, 40.0F));
         }

         this.yBodyRot = this.getYHeadRot();
         return animStep;
      }
   }

   protected float turnToward(Entity target, float maxDegrees) {
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      if (dx * dx + dz * dz < 1.0E-4D) {
         return 0.0F;
      } else {
         float want = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
         float yaw = Mth.approachDegrees(this.getYRot(), want, maxDegrees);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.yHeadRot = yaw;
         if (target instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)target;
            this.getLookControl().setLookAt(living, 30.0F, 30.0F);
         }

         return Math.abs(Mth.wrapDegrees(want - yaw));
      }
   }

   protected void lungeToward(Entity target, double speed) {
      Vec3 to = target.position().subtract(this.position());
      Vec3 flat = new Vec3(to.x, 0.0D, to.z);
      if (!(flat.lengthSqr() < 1.0E-4D)) {
         flat = flat.normalize().scale(speed);
         this.setDeltaMovement(flat.x, 0.1D, flat.z);
         this.hasImpulse = true;
      }
   }

   private Vec3 guardPoint(DamageSource source, @Nullable Entity shot) {
      Entity attacker = source.getEntity();
      Vec3 chest = this.position().add(0.0D, (double)this.getBbHeight() * 0.6D, 0.0D);
      Vec3 from = null;
      Vec3 dir = null;
      if (shot != null && shot.getDeltaMovement().lengthSqr() > 1.0E-4D) {
         from = shot.position();
         dir = shot.getDeltaMovement().normalize();
      } else if (shot == null && attacker instanceof LivingEntity) {
         LivingEntity shooter = (LivingEntity)attacker;
         from = shooter.getEyePosition();
         dir = shooter.getLookAngle();
      }

      AABB box = this.getBoundingBox().inflate(0.15D);
      Vec3 hit = null;
      if (dir != null) {
         hit = (Vec3)box.clip(from.subtract(dir.scale(8.0D)), from.add(dir.scale(64.0D))).orElse(null);
      }

      if (hit == null) {
         Vec3 origin = from != null ? from : source.getSourcePosition();
         if (origin == null || origin.distanceToSqr(chest) < 1.0E-4D) {
            return chest.add(this.getLookAngle().scale((double)this.getBbWidth() * 0.5D + 0.6D));
         }

         dir = chest.subtract(origin).normalize();
         hit = (Vec3)box.clip(chest.subtract(dir.scale(16.0D)), chest).orElse(chest);
      }

      this.guardYaw = (float)(Mth.atan2(-dir.z, -dir.x) * (double)(180F / (float)Math.PI)) - 90.0F;
      return hit.subtract(dir.scale(0.6D));
   }

   protected void playGuardFx(ServerLevel level, Vec3 at, boolean extras) {
      level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.15D, 0.15D, 0.15D, 0.3D);
      if (extras) {
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.9F + this.random.nextFloat() * 0.3F);
      }

   }

   private @Nullable Entity incomingShot(DamageSource source) {
      Entity direct = source.getDirectEntity();
      Entity attacker = source.getEntity();
      if (direct == null || direct == attacker && !(direct instanceof Projectile)) {
         if (attacker == null) {
            return null;
         } else {
            AABB box = this.getBoundingBox().inflate(0.3D);

            for(Projectile projectile : this.level().getEntitiesOfClass(Projectile.class, box.inflate(8.0D), (projectilex) -> projectilex.isAlive() && projectilex.getOwner() == attacker)) {
               Vec3 pos = projectile.position();
               if (box.contains(pos) || box.clip(pos, pos.add(projectile.getDeltaMovement())).isPresent()) {
                  return projectile;
               }
            }

            return null;
         }
      } else {
         return direct;
      }
   }

   private boolean isRangedHit(DamageSource source, @Nullable Entity shot) {
      Entity attacker = source.getEntity();
      if (shot != null && this.isReturnedShot(shot)) {
         return false;
      } else if (!source.is(DamageTypeTags.IS_PROJECTILE) && !(shot instanceof Projectile)) {
         if (shot != null && !(shot instanceof LivingEntity)) {
            return true;
         } else if (attacker != null && source.is(DamageTypeTags.IS_EXPLOSION)) {
            return true;
         } else {
            if (shot == null && attacker instanceof Player) {
               Player player = (Player)attacker;
               if (!source.is(DamageTypes.THORNS) && !this.getBoundingBox().inflate(player.getEntityReach() + 2.5D).contains(player.getEyePosition())) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   public boolean isGuarding() {
      return this.entityData.get(DATA_GUARDING);
   }

   public void withstand(LivingEntity caster) {
      Level center = this.level();
      if (center instanceof ServerLevel level) {
         this.withstandTicks = 30;
         Vec3 var17 = this.position().add(0.0D, (double)this.getBbHeight() * 0.55D, 0.0D);
         Vec3 toCaster = caster.getEyePosition().subtract(var17);
         if (toCaster.horizontalDistanceSqr() > 1.0E-4D) {
            this.guardYaw = (float)(Mth.atan2(toCaster.z, toCaster.x) * (double)(180F / (float)Math.PI)) - 90.0F;
         }

         double radius = (double)Math.max(this.getBbWidth(), this.getBbHeight()) * 0.7D + 0.4D;
         int points = 80;
         double golden = Math.PI * (3.0D - Math.sqrt(5.0D));

         for(int i = 0; i < points; ++i) {
            double y = 1.0D - ((double)i + 0.5D) * 2.0D / (double)points;
            double ring = Math.sqrt(1.0D - y * y);
            double angle = (double)i * golden;
            level.sendParticles(ParticleTypes.END_ROD, var17.x + Math.cos(angle) * ring * radius, var17.y + y * radius, var17.z + Math.sin(angle) * ring * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }

         level.sendParticles(ParticleTypes.FLASH, var17.x, var17.y, var17.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var17.x, var17.y, var17.z, 60, 0.3D, 0.5D, 0.3D, 0.6D);
         level.sendParticles(ParticleTypes.ENCHANTED_HIT, var17.x, var17.y, var17.z, 30, radius * 0.5D, radius * 0.5D, radius * 0.5D, 0.4D);
         double length = Math.min(toCaster.length(), 14.0D);
         if (length > 0.5D) {
            Vec3 dir = toCaster.normalize();

            for(double d = radius; d < length; d += 0.5D) {
               Vec3 p = var17.add(dir.scale(d));
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.08D, 0.08D, 0.08D, 0.02D);
            }
         }

         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.5F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.playSound((Player)null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.6F);
         Component message = Component.translatable("message.legendarybosses.withstand", new Object[]{this.getDisplayName(), caster.getDisplayName()}).withStyle(ChatFormatting.GOLD);
         Set<ServerPlayer> told = new HashSet(this.getBossBarPlayers());
         if (caster instanceof LegendBoss boss) {
            told.addAll(boss.getBossBarPlayers());
         }

         for(ServerPlayer player : told) {
            player.sendSystemMessage(message);
         }

      }
   }

   protected boolean inDeathCinematic() {
      return false;
   }

   public boolean isFighting(ServerPlayer player) {
      if (this.getTarget() == player) {
         return true;
      } else {
         double dx = player.getX() - this.getX();
         double dz = player.getZ() - this.getZ();
         return dx * dx + dz * dz <= 4096.0D && this.bossEvent.getPlayers().contains(player);
      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      super.setTarget(target);
   }

   protected boolean isDeparting() {
      return false;
   }

   protected @Nullable String victoryAnim() {
      return null;
   }

   protected @Nullable String departureAnim() {
      return null;
   }

   protected LegendBoss.Departure departureStyle() {
      return LegendBoss.Departure.WALK_AWAY;
   }

   protected ParticleOptions departureParticle() {
      return ParticleTypes.LARGE_SMOKE;
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public void die(DamageSource source) {
      for(ServerPlayer player : this.bossEvent.getPlayers()) {
         this.onFightEndedFor(player);
         FlightLockHandler.release(player);
      }

      super.die(source);
      this.bossEvent.removeAllPlayers();
   }

   protected void onFightEndedFor(ServerPlayer player) {
   }

   public void checkDespawn() {
      this.noActionTime = 0;
   }

   protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
   }

   public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag tag) {
      this.setPersistenceRequired();
      return super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
   }

   protected ServerLevel serverLevel() {
      return (ServerLevel)this.level();
   }

   protected Collection<ServerPlayer> getBossBarPlayers() {
      return this.bossEvent.getPlayers();
   }

   protected static enum Departure {
      WALK_AWAY,
      BLINK,
      SINK,
      ASCEND;

      // $FF: synthetic method
      private static LegendBoss.Departure[] $values() {
         return new LegendBoss.Departure[]{WALK_AWAY, BLINK, SINK, ASCEND};
      }
   }

   /** Where a boss looked when it had won; there is no victory scene here (a memory just fades). */
   protected Vec3 victoryFocus() {
      return this.position();
   }
}
