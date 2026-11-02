package com.groid.cinematics.added.abyssal.entity.custom;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.SunkenTitanCombatGoal;
import com.groid.cinematics.added.abyssal.entity.ai.SunkenTitanCombatManager;
import com.groid.cinematics.added.abyssal.entity.ai.SunkenTitanSpeechManager;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.ai.module.epic.EchoingPulseDomain;
import com.groid.cinematics.added.abyssal.entity.ai.module.terrain.AbyssalTrench;
import com.groid.cinematics.added.abyssal.world.AbyssalRitualSite;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TideSourcerEntity
extends Monster
implements GeoEntity {
    private static final double BASE_MAX_HEALTH = 1800.0;
    private static final double BASE_ATTACK_DAMAGE = 32.0;
    private static final int RITUAL_DISENGAGE_HEAL_DELAY = 140;
    private static final int RITUAL_DROP_CLEAR_INTERVAL = 40;
    private static final double RITUAL_HARD_ESCAPE_MARGIN = 6.0;
    private static final double RITUAL_EDGE_RECOVERY_INSET = 8.0;
    public static final int FOLLOW_UP_NONE = 0;
    public static final int FOLLOW_UP_CLOSE = 1;
    public static final int FOLLOW_UP_CHASE = 2;
    public static final int FOLLOW_UP_RANGED = 3;
    public static final int FOLLOW_UP_EXECUTE = 4;
    private static final EntityDataAccessor<Integer> DATA_ATTACK_STATE = SynchedEntityData.defineId(TideSourcerEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICK = SynchedEntityData.defineId(TideSourcerEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PHASE_TWO = SynchedEntityData.defineId(TideSourcerEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ENTRANCE_TICKS = SynchedEntityData.defineId(TideSourcerEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final Set<TideSourcerEntity> ACTIVE_INSTANCES = Collections.newSetFromMap(new WeakHashMap());
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    public final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent((Component)Component.translatable((String)"entity.groidcinematics.abyssal_corrupter"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_6).setDarkenScreen(true);
    public int attackState = 0;
    public int attackVariant = 1;
    public int attackTick = 0;
    public int cdGlobalEpic = 200;
    public int cdSlash = 0;
    public int cdCombo = 0;
    public int cdWave = 0;
    public int cdLeap = 0;
    public int cdEruption = 0;
    public int cdSkyfall = 0;
    public int cdVortex = 0;
    public int cdRepulsion = 0;
    public int cdPrison = 0;
    public int cdHook = 0;
    public int cdBreath = 0;
    public int cdRay = 0;
    public int cdDash = 0;
    public int cdTaunt = 0;
    public int cdDomain = 0;
    public int cdMirage = 0;
    public int cdArmory = 0;
    public int cdNova = 0;
    public int cdSingularity = 0;
    public double geyserX;
    public double geyserY;
    public double geyserZ;
    public Map<BlockPos, BlockState> savedEchoDomainBlocks = new HashMap<BlockPos, BlockState>();
    public boolean isClone = false;
    public TideSourcerEntity mainBoss = null;
    public boolean mirageFailed = false;
    public boolean mirageSuccess = false;
    public boolean mirageFinalShotFired = false;
    public List<TideSourcerEntity> activeClones = new ArrayList<TideSourcerEntity>();
    public int armoryActiveTick = 0;
    public List<AbstractArrow> activeArmoryWeapons = new ArrayList<AbstractArrow>();
    public int echoDomainActiveTick = 0;
    public int echoDomainConfusionTick = 0;
    public Vec3 echoDomainCenter = null;
    public int singularityActiveTick = 0;
    public Vec3 singularityPos = null;
    public double coralBaseAngle = 0.0;
    public Map<UUID, Integer> coralHitTicks = new HashMap<UUID, Integer>();
    public boolean manualTestMode = false;
    public UUID trackedTargetId = null;
    public double trackedTargetDistanceSqr = -1.0;
    public int targetRetreatTicks = 0;
    public int targetApproachTicks = 0;
    public int targetStrafeTicks = 0;
    public int targetStraightRunTicks = 0;
    public int targetCloseTicks = 0;
    public int targetFarTicks = 0;
    public int targetNoSightTicks = 0;
    public int targetAirTicks = 0;
    private int pursuitAssistCooldown = 0;
    private int pursuitRecoveryCooldown = 0;
    private int pursuitStuckTicks = 0;
    private Vec3 lastPursuitSamplePos = null;
    public int followUpIntent = 0;
    public int followUpTicks = 0;
    public int lastAttackStateUsed = 0;
    public int lastAttackVariantUsed = 0;
    public int repeatedAttackCount = 0;
    public boolean phase90 = false;
    public boolean phase80 = false;
    public boolean phase70 = false;
    public boolean phase60 = false;
    public int pendingPhaseEpic = 0;
    private int entranceTicks = 0;
    private boolean configAttributesApplied = false;
    private AbyssalRitualSite summoningRitualSite = null;
    private BlockPos summoningRitualCenter = null;
    private int summoningRitualRadius = 0;
    private int ritualReturnCooldown = 0;
    private int ritualDisengagedTicks = 0;

    public TideSourcerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        ACTIVE_INSTANCES.add(this);
        this.cdDash = this.scaleCooldown(20);
        this.cdRay = this.scaleCooldown(60);
        this.cdSkyfall = this.scaleCooldown(80);
        this.cdMirage = this.scaleCooldown(100);
        this.cdArmory = this.scaleCooldown(160);
        this.cdNova = this.scaleCooldown(120);
        this.cdSingularity = this.scaleCooldown(140);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1800.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 32.0).add(Attributes.ATTACK_KNOCKBACK, 3.0).add(Attributes.FOLLOW_RANGE, 80.0).add(Attributes.ARMOR, 14.0).add(Attributes.ARMOR_TOUGHNESS, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public static List<TideSourcerEntity> getActiveInstances(Level level) {
        ArrayList<TideSourcerEntity> matches = new ArrayList<TideSourcerEntity>();
        for (TideSourcerEntity entity : ACTIVE_INSTANCES) {
            if (entity == null || entity.level() != level || entity.isRemoved()) continue;
            matches.add(entity);
        }
        return matches;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ATTACK_STATE, 0);
        this.entityData.define(DATA_ATTACK_TICK, 0);
        this.entityData.define(DATA_PHASE_TWO, false);
        this.entityData.define(DATA_ENTRANCE_TICKS, 0);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("IsClone", this.isClone);
        compound.putInt("EntranceTicks", this.entranceTicks);
        compound.putBoolean("Phase60", this.phase60);
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.isClone = compound.getBoolean("IsClone");
        this.entranceTicks = compound.getInt("EntranceTicks");
        this.phase60 = compound.getBoolean("Phase60");
        if (this.phase60) {
            this.phase70 = true;
            this.phase80 = true;
            this.phase90 = true;
        }
        this.syncCombatData();
    }

    protected void registerGoals() {
        if (!this.isClone) {
            this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
            this.goalSelector.addGoal(1, (Goal)new SunkenTitanCombatGoal(this));
            this.goalSelector.addGoal(7, (Goal)new WaterAvoidingRandomStrollGoal((PathfinderMob)this, 1.0));
            this.goalSelector.addGoal(8, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 8.0f));
            this.goalSelector.addGoal(9, (Goal)new RandomLookAroundGoal((Mob)this));
            this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
            this.targetSelector.addGoal(2, (Goal)new NearestAttackableTargetGoal((Mob)this, LivingEntity.class, true));
        }
    }

    public void setTarget(LivingEntity target) {
        if (target != null && this.isBoundToSummoningRitual() && !this.isInsideSummoningRitual(target.position(), 0.0)) {
            super.setTarget(null);
            return;
        }
        super.setTarget(target);
    }

    public void tick() {
        ServerLevel sl;
        Level level;
        if (!this.level().isClientSide() && !this.isClone) {
            this.limitRitualMovementBeforeTick();
        }
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        this.applyConfiguredAttributes();
        if (this.entranceTicks > 0) {
            this.tickEntrance((ServerLevel)this.level());
            this.syncCombatData();
            return;
        }
        if (!this.isClone && this.hasTemporaryEncounterState() && this.isEncounterTargetInvalid()) {
            this.interruptEncounter();
        }
        if (this.isClone) {
            if (this.mainBoss == null || !this.mainBoss.isAlive() || this.mainBoss.attackState != 7) {
                this.discard();
                return;
            }
            if (this.tickCount % 3 == 0) {
                AbyssalEffects.spawnInfectionCloud((ServerLevel)this.level(), this.position().add(0.0, 1.0, 0.0), 0.12, 0.25);
            }
            this.syncCombatData();
            return;
        }
        if (this.pursuitRecoveryCooldown > 0) {
            --this.pursuitRecoveryCooldown;
        }
        if (this.pursuitAssistCooldown > 0) {
            --this.pursuitAssistCooldown;
        }
        if (this.ritualReturnCooldown > 0) {
            --this.ritualReturnCooldown;
        }
        if (this.isBoundToSummoningRitual() && this.tickCount % 40 == 0) {
            this.clearRitualDrops((ServerLevel)this.level());
        }
        if (this.echoDomainConfusionTick > 0) {
            --this.echoDomainConfusionTick;
        }
        if (this.echoDomainActiveTick > 0) {
            --this.echoDomainActiveTick;
            level = this.level();
            if (level instanceof ServerLevel) {
                sl = (ServerLevel)level;
                EchoingPulseDomain.tickActiveDomain(this, sl);
            }
        }
        if (this.singularityActiveTick > 0) {
            --this.singularityActiveTick;
            level = this.level();
            if (level instanceof ServerLevel) {
                sl = (ServerLevel)level;
                AbyssalTrench.tickActiveTrench(this, sl);
            }
        }
        if (this.enforceSummoningRitualBounds((ServerLevel)this.level())) {
            this.syncCombatData();
            return;
        }
        if (this.attackState == 100) {
            ++this.attackTick;
            if (this.attackTick == 1) {
                SunkenTitanSpeechManager.announceSkill(this, 100, 1);
                this.playSound(SoundEvents.WITHER_DEATH, 3.0f, 0.5f);
                this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 5.0f, 0.5f);
                this.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 0, false, false, false));
                this.setDeltaMovement(0.0, 0.0, 0.0);
            }
            if ((level = this.level()) instanceof ServerLevel) {
                sl = (ServerLevel)level;
                Vec3 pos = this.position().add(0.0, 1.0, 0.0);
                AbyssalEffects.spawnCharge(sl, pos, 2.0, 2.0);
                AbyssalEffects.spawnInfectionCloud(sl, pos, 2.0, 2.0);
            }
            if (this.attackTick >= 60) {
                this.removeEffect(MobEffects.LEVITATION);
                int nextEpic = this.pendingPhaseEpic;
                this.attackState = 0;
                this.attackTick = 0;
                this.pendingPhaseEpic = 0;
                if (nextEpic != 0) {
                    this.startEpicAttack(nextEpic);
                }
            }
            this.syncCombatData();
            return;
        }
        if (this.armoryActiveTick > 0) {
            --this.armoryActiveTick;
            if (this.armoryActiveTick == 0) {
                for (AbstractArrow weapon : this.activeArmoryWeapons) {
                    if (weapon == null || !weapon.isAlive()) continue;
                    Level level2 = this.level();
                    if (level2 instanceof ServerLevel) {
                        ServerLevel sl2 = (ServerLevel)level2;
                        AbyssalEffects.spawnImpact(sl2, weapon.position(), 0.3, 0.3);
                    }
                    weapon.discard();
                }
                this.activeArmoryWeapons.clear();
            }
        }
        SunkenTitanCombatManager.handleCooldowns(this);
        if (this.attackState != 0 && this.attackState != 100) {
            ++this.attackTick;
            SunkenTitanCombatManager.handleAttacks(this);
        }
        if (this.enforceSummoningRitualBounds((ServerLevel)this.level())) {
            this.syncCombatData();
            return;
        }
        this.syncCombatData();
    }

    public void forceRestoreBlocks() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            for (Map.Entry entry : this.savedEchoDomainBlocks.entrySet()) {
                sl.setBlock((BlockPos)entry.getKey(), (BlockState)entry.getValue(), 3);
            }
            this.savedEchoDomainBlocks.clear();
        }
    }

    public void claimSummoningRitual(AbyssalRitualSite ritualSite) {
        if (ritualSite != null && !ritualSite.isEmpty()) {
            this.summoningRitualSite = ritualSite;
            this.summoningRitualCenter = ritualSite.center();
            this.summoningRitualRadius = ritualSite.radius();
        }
    }

    public void restoreSummoningRitual() {
        Level level;
        if (this.summoningRitualSite != null && (level = this.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            int restoredRadius = this.summoningRitualRadius;
            this.summoningRitualSite.restore(sl);
            this.summoningRitualSite = null;
            this.summoningRitualCenter = null;
            this.summoningRitualRadius = 0;
            this.ritualDisengagedTicks = 0;
            AbyssalEffects.spawnAftershock(sl, this.position().add(0.0, 0.2, 0.0), Math.max(30.0, (double)restoredRadius));
            this.playSound(SoundEvents.BEACON_DEACTIVATE, 2.2f, 0.55f);
        }
    }

    private boolean enforceSummoningRitualBounds(ServerLevel sl) {
        LivingEntity target;
        if (!this.isBoundToSummoningRitual() || this.isDeadOrDying()) {
            return false;
        }
        if (!this.isInsideSummoningRitual(this.position(), 6.0)) {
            this.interruptEncounter();
            this.setHealth(this.getMaxHealth());
            this.returnToSummoningRitualCenter(sl, true);
            return true;
        }
        if (!this.isInsideSummoningRitual(this.position(), 0.0)) {
            this.interruptEncounter();
            this.returnToNearestRitualInterior(sl);
            return true;
        }
        if (!this.isInsideSummoningRitual(this.position().add(this.getDeltaMovement()), -0.5)) {
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.hasImpulse = true;
            this.hurtMarked = true;
        }
        if ((target = this.getTarget()) != null && !this.isInsideSummoningRitual(target.position(), 0.0)) {
            this.ritualDisengagedTicks = 0;
            this.setTarget(null);
            this.interruptEncounter();
            this.setTarget(null);
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            return true;
        }
        if (target == null) {
            this.tickRitualDisengagedHealing(sl);
        } else {
            this.ritualDisengagedTicks = 0;
        }
        return false;
    }

    private void tickRitualDisengagedHealing(ServerLevel sl) {
        ++this.ritualDisengagedTicks;
        if (this.ritualDisengagedTicks == 140) {
            this.interruptEncounter();
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            AbyssalEffects.spawnControlMist(sl, this.position().add(0.0, 1.0, 0.0), 0.9, 0.6);
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.8f, 0.48f);
        }
        if (this.ritualDisengagedTicks >= 140 && this.tickCount % 20 == 0) {
            float amount = Math.max(40.0f, this.getMaxHealth() * 0.04f);
            this.heal(amount);
            if (this.tickCount % 40 == 0) {
                AbyssalEffects.spawnInfectionCloud(sl, this.position().add(0.0, 1.0, 0.0), 0.8, 0.45);
            }
        }
    }

    private void limitRitualMovementBeforeTick() {
        if (!this.isBoundToSummoningRitual()) {
            return;
        }
        Vec3 movement = this.getDeltaMovement();
        if (movement.lengthSqr() <= 1.0E-6 || this.isInsideSummoningRitual(this.position().add(movement), -0.5)) {
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = true;
        this.hurtMarked = true;
    }

    private boolean isBoundToSummoningRitual() {
        return this.summoningRitualCenter != null && this.summoningRitualRadius > 0;
    }

    private void clearRitualDrops(ServerLevel sl) {
        if (!this.isBoundToSummoningRitual()) {
            return;
        }
        double radius = (double)this.summoningRitualRadius + 2.0;
        double radiusSquared = radius * radius;
        AABB area = new AABB(this.summoningRitualCenter).inflate(radius, 48.0, radius);
        Vec3 center = Vec3.atCenterOf((Vec3i)this.summoningRitualCenter);
        for (ItemEntity itemEntity : sl.getEntitiesOfClass(ItemEntity.class, area)) {
            if (!(this.ritualHorizontalDistanceSquared(center, itemEntity.position()) <= radiusSquared)) continue;
            itemEntity.discard();
        }
        for (ExperienceOrb orb : sl.getEntitiesOfClass(ExperienceOrb.class, area)) {
            if (!(this.ritualHorizontalDistanceSquared(center, orb.position()) <= radiusSquared)) continue;
            orb.discard();
        }
    }

    private double ritualHorizontalDistanceSquared(Vec3 center, Vec3 pos) {
        double dx = pos.x - center.x;
        double dz = pos.z - center.z;
        return dx * dx + dz * dz;
    }

    private void returnToSummoningRitualCenter(ServerLevel sl, boolean escapedTarget) {
        Vec3 destination = this.findSummoningRitualCenter(sl);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.teleportTo(destination.x, destination.y, destination.z);
        this.hasImpulse = true;
        this.hurtMarked = true;
        if (this.ritualReturnCooldown <= 0) {
            AbyssalEffects.spawnInfectionCloud(sl, destination.add(0.0, 1.0, 0.0), escapedTarget ? 2.6 : 1.6, 0.85);
            AbyssalEffects.spawnAftershock(sl, destination.add(0.0, 0.2, 0.0), escapedTarget ? 8.0 : 4.0);
            this.playSound(escapedTarget ? SoundEvents.WARDEN_HEARTBEAT : SoundEvents.ENDERMAN_TELEPORT, 2.2f, escapedTarget ? 0.48f : 0.62f);
            this.ritualReturnCooldown = 40;
        }
    }

    private void returnToNearestRitualInterior(ServerLevel sl) {
        Vec3 destination = this.findNearestRitualInterior(sl);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.teleportTo(destination.x, destination.y, destination.z);
        this.hasImpulse = true;
        this.hurtMarked = true;
        if (this.ritualReturnCooldown <= 0) {
            AbyssalEffects.spawnControlMist(sl, destination.add(0.0, 1.0, 0.0), 0.55, 0.35);
            this.playSound(SoundEvents.SCULK_SHRIEKER_HIT, 1.4f, 0.55f);
            this.ritualReturnCooldown = 30;
        }
    }

    private Vec3 findSummoningRitualCenter(ServerLevel sl) {
        Vec3 center = Vec3.atCenterOf((Vec3i)this.summoningRitualCenter).add(0.0, 1.0, 0.0);
        Vec3 standable = SkillCastHelper.findStandablePosition(this, sl, center.x, center.y, center.z, 8);
        return standable == null ? center : standable;
    }

    private Vec3 findNearestRitualInterior(ServerLevel sl) {
        double z;
        Vec3 center = Vec3.atCenterOf((Vec3i)this.summoningRitualCenter);
        Vec3 current = this.position();
        double dx = current.x - center.x;
        double dz = current.z - center.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        double safeRadius = Math.max(4.0, (double)this.summoningRitualRadius - 8.0);
        if (distance < 1.0E-4) {
            return this.findSummoningRitualCenter(sl);
        }
        double scale = Math.min(distance, safeRadius) / distance;
        double x = center.x + dx * scale;
        Vec3 standable = SkillCastHelper.findStandablePosition(this, sl, x, current.y, z = center.z + dz * scale, 8);
        return standable == null ? this.findSummoningRitualCenter(sl) : standable;
    }

    private boolean isInsideSummoningRitual(Vec3 position, double margin) {
        double radius = (double)this.summoningRitualRadius + margin;
        return this.summoningRitualDistanceSqr(position) <= radius * radius;
    }

    private double summoningRitualDistanceSqr(Vec3 position) {
        double centerX = (double)this.summoningRitualCenter.getX() + 0.5;
        double centerZ = (double)this.summoningRitualCenter.getZ() + 0.5;
        double dx = position.x - centerX;
        double dz = position.z - centerZ;
        return dx * dx + dz * dz;
    }

    public boolean hasPersistentEpicActive() {
        return this.echoDomainActiveTick > 0 || this.singularityActiveTick > 0 || this.armoryActiveTick > 0;
    }

    public boolean hasTemporaryEncounterState() {
        return this.attackState >= 6 && this.attackState <= 10 || this.echoDomainActiveTick > 0 || this.singularityActiveTick > 0 || this.armoryActiveTick > 0 || !this.savedEchoDomainBlocks.isEmpty() || !this.activeClones.isEmpty() || !this.activeArmoryWeapons.isEmpty() || this.isInvisible();
    }

    public boolean isTrackingTarget(LivingEntity target) {
        return target != null && this.getTarget() == target;
    }

    public void interruptEncounter() {
        this.cleanupMirageClones();
        this.cleanupArmoryWeapons();
        this.forceRestoreBlocks();
        this.echoDomainActiveTick = 0;
        this.echoDomainConfusionTick = 0;
        this.echoDomainCenter = null;
        this.singularityActiveTick = 0;
        this.singularityPos = null;
        this.armoryActiveTick = 0;
        this.mirageFailed = false;
        this.mirageSuccess = false;
        this.mirageFinalShotFired = false;
        this.coralBaseAngle = 0.0;
        this.coralHitTicks.clear();
        this.resetCombatMemory();
        this.resetPursuitRecoveryState();
        this.setInvisible(false);
        this.attackState = 0;
        this.attackTick = 0;
        this.entranceTicks = 0;
        this.setInvulnerable(false);
        this.syncCombatData();
        this.getNavigation().stop();
    }

    public void cleanupMirageClones() {
        for (TideSourcerEntity clone : this.activeClones) {
            if (clone == null || !clone.isAlive()) continue;
            clone.discard();
        }
        this.activeClones.clear();
        this.mirageFinalShotFired = false;
    }

    public void cleanupArmoryWeapons() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            for (AbstractArrow weapon : this.activeArmoryWeapons) {
                if (weapon == null || !weapon.isAlive()) continue;
                AbyssalEffects.spawnImpact(sl, weapon.position(), 0.3, 0.3);
                weapon.discard();
            }
        } else {
            for (AbstractArrow weapon : this.activeArmoryWeapons) {
                if (weapon == null || !weapon.isAlive()) continue;
                weapon.discard();
            }
        }
        this.activeArmoryWeapons.clear();
    }

    public void clearCombatCooldowns() {
        this.cdGlobalEpic = 0;
        this.cdSlash = 0;
        this.cdCombo = 0;
        this.cdWave = 0;
        this.cdLeap = 0;
        this.cdEruption = 0;
        this.cdSkyfall = 0;
        this.cdVortex = 0;
        this.cdRepulsion = 0;
        this.cdPrison = 0;
        this.cdHook = 0;
        this.cdBreath = 0;
        this.cdRay = 0;
        this.cdDash = 0;
        this.cdTaunt = 0;
        this.cdDomain = 0;
        this.cdMirage = 0;
        this.cdArmory = 0;
        this.cdNova = 0;
        this.cdSingularity = 0;
        this.pendingPhaseEpic = 0;
        this.resetCombatMemory();
    }

    public void enableManualTestMode() {
        this.manualTestMode = true;
    }

    public void disableManualTestMode() {
        this.manualTestMode = false;
    }

    public boolean isManualTestMode() {
        return this.manualTestMode;
    }

    public void updateCombatMemory(LivingEntity target) {
        if (this.followUpTicks > 0) {
            --this.followUpTicks;
            if (this.followUpTicks == 0) {
                this.followUpIntent = 0;
            }
        }
        if (target == null || !target.isAlive() || target.level() != this.level()) {
            this.resetCombatMemory();
            return;
        }
        UUID targetId = target.getUUID();
        if (!targetId.equals(this.trackedTargetId)) {
            this.resetCombatMemory();
            this.trackedTargetId = targetId;
        }
        double distSqr = this.distanceToSqr((Entity)target);
        Vec3 toTarget = target.position().subtract(this.position());
        Vec3 horizontalToTarget = new Vec3(toTarget.x, 0.0, toTarget.z);
        Vec3 targetVelocity = target.getDeltaMovement().multiply(1.0, 0.0, 1.0);
        double radialDot = 0.0;
        double strafeDot = 0.0;
        if (horizontalToTarget.lengthSqr() > 1.0E-4 && targetVelocity.lengthSqr() > 1.0E-4) {
            Vec3 radial = horizontalToTarget.normalize();
            Vec3 tangent = new Vec3(-radial.z, 0.0, radial.x);
            Vec3 movementDir = targetVelocity.normalize();
            radialDot = movementDir.dot(radial);
            strafeDot = Math.abs(movementDir.dot(tangent));
        }
        this.targetRetreatTicks = TideSourcerEntity.updateCombatCounter(this.targetRetreatTicks, radialDot > 0.35 && distSqr > 36.0, 3, 2, 60);
        this.targetApproachTicks = TideSourcerEntity.updateCombatCounter(this.targetApproachTicks, radialDot < -0.3, 3, 2, 60);
        this.targetStrafeTicks = TideSourcerEntity.updateCombatCounter(this.targetStrafeTicks, strafeDot > 0.55, 2, 1, 60);
        this.targetStraightRunTicks = TideSourcerEntity.updateCombatCounter(this.targetStraightRunTicks, radialDot > 0.75 && strafeDot < 0.35, 3, 2, 60);
        this.targetCloseTicks = TideSourcerEntity.updateCombatCounter(this.targetCloseTicks, distSqr <= 36.0, 2, 3, 60);
        this.targetFarTicks = TideSourcerEntity.updateCombatCounter(this.targetFarTicks, distSqr >= 225.0, 2, 2, 60);
        this.targetNoSightTicks = TideSourcerEntity.updateCombatCounter(this.targetNoSightTicks, !this.hasLineOfSight((Entity)target), 2, 2, 60);
        this.targetAirTicks = TideSourcerEntity.updateCombatCounter(this.targetAirTicks, !target.onGround(), 2, 2, 40);
        this.trackedTargetDistanceSqr = distSqr;
    }

    public void resetCombatMemory() {
        this.trackedTargetId = null;
        this.trackedTargetDistanceSqr = -1.0;
        this.targetRetreatTicks = 0;
        this.targetApproachTicks = 0;
        this.targetStrafeTicks = 0;
        this.targetStraightRunTicks = 0;
        this.targetCloseTicks = 0;
        this.targetFarTicks = 0;
        this.targetNoSightTicks = 0;
        this.targetAirTicks = 0;
        this.followUpIntent = 0;
        this.followUpTicks = 0;
        this.lastAttackStateUsed = 0;
        this.lastAttackVariantUsed = 0;
        this.repeatedAttackCount = 0;
        this.resetPursuitRecoveryState();
    }

    public void setFollowUpIntent(int intent, int ticks) {
        this.followUpIntent = intent;
        this.followUpTicks = ticks;
    }

    public boolean shouldBeSaved() {
        return !this.isClone && super.shouldBeSaved();
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.isClone && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    public boolean requiresCustomPersistence() {
        return !this.isClone || super.requiresCustomPersistence();
    }

    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide()) {
            this.triggerAnim("attack_controller", "death");
            this.dropAbyssalVictoryRewards(damageSource);
        }
        this.interruptEncounter();
        super.die(damageSource);
    }

    protected void dropAbyssalVictoryRewards(DamageSource damageSource) {
    }

    protected void tickDeath() {
        Level level;
        if (!this.level().isClientSide() && !this.isClone && (level = this.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            this.spawnAbyssalDeathEffect(sl);
            if (this.deathTime >= 18) {
                this.restoreSummoningRitual();
            }
        }
        super.tickDeath();
    }

    public void remove(Entity.RemovalReason reason) {
        ACTIVE_INSTANCES.remove((Object)this);
        this.interruptEncounter();
        if (!this.isClone) {
            this.restoreSummoningRitual();
        }
        super.remove(reason);
    }

    public boolean hurt(DamageSource source, float amount) {
        if (this.attackState == 100 || this.entranceTicks > 0) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.FALL) || source.is(DamageTypes.IN_WALL)) {
            return false;
        }
        if (this.isClone) {
            Level level;
            if (this.mainBoss != null && this.mainBoss.isAlive()) {
                this.mainBoss.mirageFailed = true;
            }
            if ((level = this.level()) instanceof ServerLevel) {
                ServerLevel sl = (ServerLevel)level;
                AbyssalEffects.spawnImpact(sl, this.position().add(0.0, 1.0, 0.0), 0.5, 0.5);
            }
            return true;
        }
        if (this.attackState == 7 && !this.mirageFailed && !this.mirageSuccess && this.attackTick < 60) {
            this.mirageSuccess = true;
        }
        return super.hurt(source, amount);
    }

    public void jumpFromGround() {
        super.jumpFromGround();
        Vec3 vec = this.getDeltaMovement();
        this.setDeltaMovement(vec.x, vec.y + 0.2, vec.z);
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (!this.isClone) {
            this.bossEvent.addPlayer(player);
        }
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (!this.isClone) {
            this.bossEvent.removePlayer(player);
        }
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.isClone) {
            ServerLevel sl;
            Level level;
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.bossEvent.setColor(this.isPhaseTwoActive() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.BLUE);
            this.bossEvent.setOverlay(this.isPhaseTwoActive() ? BossEvent.BossBarOverlay.NOTCHED_10 : BossEvent.BossBarOverlay.NOTCHED_6);
            if (this.isPhaseTwoActive() && this.tickCount % 80 == 0) {
                this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.9f, 0.52f);
                level = this.level();
                if (level instanceof ServerLevel) {
                    sl = (ServerLevel)level;
                    AbyssalEffects.spawnControlMist(sl, this.position().add(0.0, 1.0, 0.0), 0.75, 0.55);
                }
            }
            if ((level = this.level()) instanceof ServerLevel) {
                sl = (ServerLevel)level;
                this.tryRecoverLostTarget(sl);
            }
        }
    }

    public void startAttack(int state, int variant) {
        if (state != 100) {
            this.repeatedAttackCount = this.lastAttackStateUsed == state && this.lastAttackVariantUsed == variant ? Math.min(this.repeatedAttackCount + 1, 3) : 0;
            this.lastAttackStateUsed = state;
            this.lastAttackVariantUsed = variant;
        }
        this.attackState = state;
        this.attackVariant = variant;
        this.attackTick = 0;
        this.syncCombatData();
        SunkenTitanSpeechManager.announceSkill(this, state, variant);
        this.triggerAttackAnimation(state, variant);
    }

    public void startEpicAttack(int state) {
        this.startAttack(state, 1);
        this.cdGlobalEpic = this.scaleCooldown(420);
        switch (state) {
            case 6: {
                this.cdDomain = this.scaleCooldown(1450);
                break;
            }
            case 7: {
                this.cdMirage = this.scaleCooldown(980);
                break;
            }
            case 8: {
                this.cdArmory = this.scaleCooldown(1120);
                break;
            }
            case 9: {
                this.cdNova = this.scaleCooldown(820);
                break;
            }
            case 10: {
                this.cdSingularity = this.scaleCooldown(960);
                break;
            }
        }
    }

    public void resetAttack() {
        if (this.manualTestMode) {
            this.attackState = 0;
            this.attackTick = 0;
            this.syncCombatData();
            return;
        }
        this.applyFollowUpFromFinishedAttack(this.attackState, this.attackVariant);
        this.attackState = 0;
        this.attackTick = 0;
        this.syncCombatData();
    }

    public int scaleCooldown(int baseCooldown) {
        return AbyssalConfig.scaledCooldown(baseCooldown, this.isPhaseTwoActive());
    }

    public void beginEntrance(int ticks) {
        this.entranceTicks = Math.max(0, ticks);
        if (this.entranceTicks > 0) {
            this.attackState = 0;
            this.attackTick = 0;
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.setInvulnerable(true);
        }
        this.syncCombatData();
    }

    public boolean isPhaseTwoActive() {
        return this.phase60 || this.getHealth() <= this.getMaxHealth() * 0.6f;
    }

    public int getSyncedAttackState() {
        return this.level().isClientSide() ? (Integer)this.entityData.get(DATA_ATTACK_STATE) : this.attackState;
    }

    public int getSyncedAttackTick() {
        return this.level().isClientSide() ? (Integer)this.entityData.get(DATA_ATTACK_TICK) : this.attackTick;
    }

    public boolean isSyncedPhaseTwo() {
        return this.level().isClientSide() ? ((Boolean)this.entityData.get(DATA_PHASE_TWO)).booleanValue() : this.isPhaseTwoActive();
    }

    public int getSyncedEntranceTicks() {
        return this.level().isClientSide() ? (Integer)this.entityData.get(DATA_ENTRANCE_TICKS) : this.entranceTicks;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "controller", 5, state -> {
            if (this.isDeadOrDying()) {
                return PlayState.STOP;
            }
            if (this.attackState != 0 && this.attackState != 5 && this.attackState != 100) {
                return PlayState.STOP;
            }
            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        })});
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "attack_controller", 0, state -> PlayState.STOP).triggerableAnim("attack", RawAnimation.begin().thenPlay("attack")).triggerableAnim("attack2", RawAnimation.begin().thenPlay("attack2")).triggerableAnim("attack3", RawAnimation.begin().thenPlay("attack3")).triggerableAnim("attack4", RawAnimation.begin().thenPlay("attack4")).triggerableAnim("attack5", RawAnimation.begin().thenPlay("attack5")).triggerableAnim("attack6", RawAnimation.begin().thenPlay("attack6")).triggerableAnim("attack7", RawAnimation.begin().thenPlay("attack7")).triggerableAnim("death", RawAnimation.begin().thenPlay("death"))});
    }

    private void triggerAttackAnimation(int state, int variant) {
        switch (state) {
            case 1: {
                this.triggerAnim("attack_controller", "attack");
                break;
            }
            case 2: 
            case 5: {
                this.triggerAnim("attack_controller", "attack2");
                break;
            }
            case 3: {
                if (variant == 1 || variant == 2) {
                    this.triggerAnim("attack_controller", "attack3");
                    break;
                }
                this.triggerAnim("attack_controller", "attack6");
                break;
            }
            case 4: {
                if (variant == 1) {
                    this.triggerAnim("attack_controller", "attack4");
                    break;
                }
                this.triggerAnim("attack_controller", "attack5");
                break;
            }
            case 6: {
                this.triggerAnim("attack_controller", "attack6");
                break;
            }
            case 7: 
            case 11: {
                this.triggerAnim("attack_controller", "attack7");
                break;
            }
            case 8: 
            case 10: {
                this.triggerAnim("attack_controller", "attack6");
                break;
            }
            case 9: {
                this.triggerAnim("attack_controller", "attack5");
                break;
            }
        }
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    private boolean isEncounterTargetInvalid() {
        LivingEntity target = this.getTarget();
        return target == null || !target.isAlive() || target.isRemoved() || target.level() != this.level();
    }

    private void tryRecoverLostTarget(ServerLevel sl) {
        boolean fullyStranded;
        if (this.attackState != 0 || this.isManualTestMode() || this.hasPersistentEpicActive()) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.level() != this.level()) {
            this.resetPursuitRecoveryState();
            return;
        }
        if (this.isBoundToSummoningRitual() && !this.isInsideSummoningRitual(target.position(), 0.0)) {
            this.setTarget(null);
            this.resetPursuitRecoveryState();
            return;
        }
        double distanceSqr = this.distanceToSqr((Entity)target);
        double verticalGap = Math.abs(target.getY() - this.getY());
        if (distanceSqr < 36.0 && verticalGap < 3.0 && this.targetNoSightTicks < 6) {
            this.pursuitStuckTicks = Math.max(0, this.pursuitStuckTicks - 4);
            return;
        }
        if (this.tickCount % 12 == 0) {
            this.samplePursuitStuckState(distanceSqr, verticalGap);
        }
        if (this.tryNaturalPursuitAssist(sl, target, distanceSqr, verticalGap)) {
            return;
        }
        if (this.pursuitRecoveryCooldown > 0) {
            return;
        }
        boolean severeLayerSplit = verticalGap > 6.0 && this.targetNoSightTicks > 10 && distanceSqr > 49.0;
        boolean bl = fullyStranded = distanceSqr > 256.0 && this.targetNoSightTicks > 18 && this.targetFarTicks > 10;
        if (!severeLayerSplit && !fullyStranded && this.pursuitStuckTicks < 24) {
            return;
        }
        Vec3 recoveryAnchor = this.findRecoveryAnchor(sl, target);
        if (recoveryAnchor == null || this.isBoundToSummoningRitual() && !this.isInsideSummoningRitual(recoveryAnchor, -1.0)) {
            return;
        }
        Vec3 origin = this.position().add(0.0, 1.0, 0.0);
        AbyssalEffects.spawnInfectionCloud(sl, origin, 0.45, 0.55);
        sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, origin.x, origin.y, origin.z, 8, 0.28, 0.45, 0.28, 0.03);
        this.teleportTo(recoveryAnchor.x, recoveryAnchor.y, recoveryAnchor.z);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = true;
        this.hurtMarked = true;
        this.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.6f, 0.64f);
        Vec3 arrival = recoveryAnchor.add(0.0, 1.0, 0.0);
        AbyssalEffects.spawnInfectionCloud(sl, arrival, 0.65, 0.55);
        sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, arrival.x, arrival.y, arrival.z, 8, 0.25, 0.35, 0.25, 0.01);
        this.pursuitRecoveryCooldown = 90;
        this.pursuitStuckTicks = 0;
        this.lastPursuitSamplePos = this.position();
    }

    private boolean tryNaturalPursuitAssist(ServerLevel sl, LivingEntity target, double distanceSqr, double verticalGap) {
        boolean downwardChase;
        if (this.pursuitAssistCooldown > 0 || !this.onGround() || distanceSqr < 16.0 || distanceSqr > 324.0) {
            return false;
        }
        double deltaY = target.getY() - this.getY();
        boolean lostSight = this.targetNoSightTicks > 6;
        Vec3 toTarget = target.position().subtract(this.position());
        Vec3 horizontal = new Vec3(toTarget.x, 0.0, toTarget.z);
        if (horizontal.lengthSqr() < 1.0E-4) {
            return false;
        }
        Vec3 forward = horizontal.normalize();
        boolean upwardChase = deltaY > 2.75 && verticalGap < 10.0 && (lostSight || this.targetFarTicks > 6);
        boolean bl = downwardChase = deltaY < -3.0 && verticalGap < 16.0 && (lostSight || this.pursuitStuckTicks > 8);
        if (!upwardChase && !downwardChase) {
            return false;
        }
        double horizontalSpeed = upwardChase ? 0.95 : 1.2;
        double verticalSpeed = upwardChase ? 0.72 : 0.16;
        Vec3 assistVelocity = forward.scale(horizontalSpeed).add(0.0, verticalSpeed, 0.0);
        if (this.isBoundToSummoningRitual() && !this.isInsideSummoningRitual(this.position().add(assistVelocity), -1.0)) {
            return false;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(assistVelocity);
        this.hasImpulse = true;
        this.hurtMarked = true;
        this.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        this.playSound(SoundEvents.PHANTOM_SWOOP, 1.3f, upwardChase ? 0.78f : 0.92f);
        Vec3 effectPos = this.position().add(0.0, 0.8, 0.0);
        AbyssalEffects.spawnFearBurst(sl, effectPos, 0.35, 0.25);
        AbyssalEffects.spawnInfectionCloud(sl, effectPos, 0.28, 0.3);
        this.pursuitAssistCooldown = upwardChase ? 20 : 16;
        this.lastPursuitSamplePos = this.position();
        return true;
    }

    private void samplePursuitStuckState(double distanceSqr, double verticalGap) {
        Vec3 samplePos = this.position();
        if (this.lastPursuitSamplePos == null) {
            this.lastPursuitSamplePos = samplePos;
            return;
        }
        double dx = samplePos.x - this.lastPursuitSamplePos.x;
        double dz = samplePos.z - this.lastPursuitSamplePos.z;
        double movedHorizontalSqr = dx * dx + dz * dz;
        boolean trouble = distanceSqr > 64.0 && (this.targetNoSightTicks > 10 || verticalGap > 4.0 || this.targetFarTicks > 10);
        this.pursuitStuckTicks = trouble && movedHorizontalSqr < 0.49 ? Math.min(40, this.pursuitStuckTicks + 6) : Math.max(0, this.pursuitStuckTicks - 4);
        this.lastPursuitSamplePos = samplePos;
    }

    private Vec3 findRecoveryAnchor(ServerLevel sl, LivingEntity target) {
        Vec3 away = this.position().subtract(target.position());
        Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
        if (horizontal.lengthSqr() < 1.0E-4) {
            Vec3 targetLook = target.getLookAngle().multiply(-1.0, 0.0, -1.0);
            horizontal = new Vec3(targetLook.x, 0.0, targetLook.z);
        }
        if (horizontal.lengthSqr() < 1.0E-4) {
            horizontal = new Vec3(1.0, 0.0, 0.0);
        }
        double baseAngle = Math.atan2(horizontal.z, horizontal.x);
        double[] radii = new double[]{6.5, 7.5, 4.5};
        double[] angleOffsets = new double[]{0.0, 0.7853981633974483, -0.7853981633974483, 1.2566370614359172, -1.2566370614359172, Math.PI};
        for (double radius : radii) {
            for (double angleOffset : angleOffsets) {
                double angle = baseAngle + angleOffset;
                double x = target.getX() + Math.cos(angle) * radius;
                double z = target.getZ() + Math.sin(angle) * radius;
                Vec3 candidate = SkillCastHelper.findStandablePosition(this, sl, x, target.getY(), z, 8);
                if (candidate == null || !(candidate.distanceToSqr(target.position()) >= 12.25) || this.isBoundToSummoningRitual() && !this.isInsideSummoningRitual(candidate, -1.0)) continue;
                return candidate;
            }
        }
        return null;
    }

    private void resetPursuitRecoveryState() {
        this.pursuitAssistCooldown = 0;
        this.pursuitRecoveryCooldown = 0;
        this.pursuitStuckTicks = 0;
        this.lastPursuitSamplePos = null;
    }

    private void tickEntrance(ServerLevel sl) {
        int totalTicks = Math.max(1, (Integer)AbyssalConfig.COMMON.entranceInvulnerableTicks.get());
        int elapsed = Math.max(0, totalTicks - this.entranceTicks);
        Vec3 center = this.position().add(0.0, 1.1, 0.0);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = true;
        this.setInvulnerable(true);
        if (elapsed == 0) {
            this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.5f, 0.55f);
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 2.4f, 0.62f);
        }
        if (elapsed == totalTicks / 2) {
            this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.1f, 0.58f);
        }
        if (AbyssalConfig.shouldEmitDetailParticle(sl.getGameTime(), 2)) {
            double radius = 1.2 + (double)elapsed * 0.035;
            AbyssalEffects.spawnInfectionCloud(sl, center, radius, 0.45);
            AbyssalEffects.spawnCharge(sl, center.add(0.0, 0.7, 0.0), 0.35 + radius * 0.2, 0.55);
        }
        --this.entranceTicks;
        if (this.entranceTicks <= 0) {
            this.entranceTicks = 0;
            this.setInvulnerable(false);
            this.playSound(SoundEvents.WARDEN_ROAR, 3.0f, 0.72f);
            this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 3.2f, 0.58f);
            AbyssalEffects.spawnImpact(sl, center, 1.8, 0.85);
        }
    }

    private void applyConfiguredAttributes() {
        AttributeInstance attackDamage;
        double scaledAttackDamage;
        double scaledMaxHealth;
        if (this.configAttributesApplied) {
            return;
        }
        try {
            scaledMaxHealth = AbyssalConfig.scaledHealth(1800.0);
            scaledAttackDamage = AbyssalConfig.scaledDamage(32.0f);
        }
        catch (IllegalStateException ignored) {
            return;
        }
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            double previousMaxHealth = Math.max(1.0, (double)this.getMaxHealth());
            float healthRatio = this.getHealth() / (float)previousMaxHealth;
            boolean wasFullHealth = (double)this.getHealth() >= previousMaxHealth - 0.01;
            maxHealth.setBaseValue(scaledMaxHealth);
            if (!this.isDeadOrDying()) {
                if (wasFullHealth || this.tickCount <= 1) {
                    this.setHealth(this.getMaxHealth());
                } else {
                    float adjustedHealth = this.getMaxHealth() * Math.max(0.05f, Math.min(1.0f, healthRatio));
                    this.setHealth(adjustedHealth);
                }
            }
        }
        if ((attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null) {
            attackDamage.setBaseValue(scaledAttackDamage);
        }
        this.configAttributesApplied = true;
    }

    private void syncCombatData() {
        if (this.level().isClientSide()) {
            return;
        }
        this.entityData.set(DATA_ATTACK_STATE, this.attackState);
        this.entityData.set(DATA_ATTACK_TICK, this.attackTick);
        this.entityData.set(DATA_PHASE_TWO, this.isPhaseTwoActive());
        this.entityData.set(DATA_ENTRANCE_TICKS, this.entranceTicks);
    }

    private static int updateCombatCounter(int current, boolean active, int gain, int decay, int cap) {
        if (active) {
            return Math.min(cap, current + gain);
        }
        return Math.max(0, current - decay);
    }

    private void applyFollowUpFromFinishedAttack(int state, int variant) {
        switch (state) {
            case 2: {
                if (variant == 1) {
                    this.setFollowUpIntent(1, 20);
                    break;
                }
                this.setFollowUpIntent(3, 24);
                break;
            }
            case 3: {
                if (variant == 1) {
                    this.setFollowUpIntent(1, 28);
                    break;
                }
                if (variant == 2) {
                    this.setFollowUpIntent(3, 26);
                    break;
                }
                this.setFollowUpIntent(4, 24);
                break;
            }
            case 4: {
                if (variant == 1) {
                    this.setFollowUpIntent(4, 30);
                    break;
                }
                if (variant == 2) {
                    this.setFollowUpIntent(2, 20);
                    break;
                }
                this.setFollowUpIntent(2, 16);
                break;
            }
            case 5: {
                this.setFollowUpIntent(1, 24);
                break;
            }
            case 11: {
                this.setFollowUpIntent(3, 22);
                break;
            }
            default: {
                if (this.followUpTicks >= 6) break;
                this.setFollowUpIntent(0, 0);
            }
        }
    }

    private void spawnAbyssalDeathEffect(ServerLevel sl) {
        Vec3 center = this.position().add(0.0, (double)this.getBbHeight() * 0.58, 0.0);
        double width = (double)this.getBbWidth() * 0.75;
        if (this.deathTime == 1) {
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 2.8f, 0.58f);
            this.playSound(SoundEvents.ENDERMAN_SCREAM, 2.4f, 0.45f);
            sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, center.x, center.y, center.z, 18, width, 0.65, width, 0.01);
            sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 12, width, 0.8, width, 0.04);
        }
        if (this.deathTime <= 16 && this.deathTime % 4 == 0) {
            float pitch = 0.54f + (float)this.deathTime * 0.02f;
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.8f, pitch);
        }
        if (this.deathTime == 10) {
            this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.6f, 0.72f);
        }
        if (this.deathTime == 18) {
            this.playSound(SoundEvents.SOUL_ESCAPE, 2.7f, 0.72f);
            this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 3.0f, 0.82f);
        }
        if (this.deathTime % 2 == 0) {
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, center.x, center.y - 0.55, center.z, 6, width, 0.85, width, 0.02);
            sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, center.x, center.y - 0.2, center.z, 4, width * 0.8, 0.7, width * 0.8, 0.01);
            sl.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, center.x, center.y, center.z, 4, width, 0.75, width, 0.01);
        }
        if (this.deathTime % 3 == 0) {
            double radius = 0.45 + (double)this.deathTime * 0.04;
            for (int i = 0; i < 3; ++i) {
                double angle = this.getRandom().nextDouble() * Math.PI * 2.0;
                double x = center.x + Math.cos(angle) * radius;
                double y = center.y - 0.45 + this.getRandom().nextDouble() * (double)this.getBbHeight();
                double z = center.z + Math.sin(angle) * radius;
                sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, x, y, z, 1, 0.04, 0.08, 0.04, 0.01);
                sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.02, 0.03, 0.02, 0.005);
            }
        }
        if (this.deathTime >= 16) {
            sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, center.x, center.y + 0.1, center.z, 14, width * 0.9, 0.9, width * 0.9, 0.1);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.15, center.z, 8, 0.55, 0.6, 0.55, 0.01);
        }
    }
}

