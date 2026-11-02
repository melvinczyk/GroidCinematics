package com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm;

import com.groid.cinematics.added.saintsdragons.SwarmSounds;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.SuspendedFloatWanderGoal;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.DraconianSwarmCombatMovementGoal;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.DraconianSwarmCoordinator;
import com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.explicit.AsyncSwarmFlightController;
import com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.explicit.AsyncSwarmFlightMoveControl;
import com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.explicit.AsyncSwarmFlyingPathNavigation;
import com.groid.cinematics.added.saintsdragons.server.entity.controller.DragonBodyControl;
import com.groid.cinematics.added.saintsdragons.server.entity.controller.GenericLookControl;
import com.groid.cinematics.added.saintsdragons.util.animation.TickingGeoEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

public abstract class AbstractDraconianSwarmEntity extends Monster implements TickingGeoEntity {
    private static final double VISUAL_PITCH_MIN_SPEED_SQ = 0.0025D;
    private static final double VISUAL_PITCH_VERTICAL_DEADZONE = 0.015D;
    private static final float VISUAL_PITCH_LERP = 0.28F;
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private final AsyncSwarmFlightController swarmFlightController = new AsyncSwarmFlightController(this);
    private float prevFlightPitchRad;
    private float flightPitchRad;
    private float prevTailDragYawDeg;
    private float tailDragYawDeg;
    private boolean deathAnimationStarted;
    private boolean combatAttackWindow;
    private boolean combatRetreatRequested;
    private double combatRetreatDistance;
    private @Nullable BlockPos nucleusPos;
    private @Nullable UUID encounterId;
    private int encounterWave;
    private boolean nucleusDeathReported;
    private boolean controllerSummoned;
    private boolean initialConfiguredAttributesApplied;

    protected AbstractDraconianSwarmEntity(EntityType<? extends AbstractDraconianSwarmEntity> entityType, Level level) {
        super(entityType, level);
        this.lookControl = new GenericLookControl(this);
        this.navigation = this.createSwarmNavigation(level);
        this.moveControl = new AsyncSwarmFlightMoveControl(this, this.swarmFlightController);
        this.setNoGravity(true);
        this.setPathfindingMalus(BlockPathTypes.WALKABLE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.FENCE, -1.0F);
    }

    // GROID: their per-creature stats came from a datapack config (DragonAttributeConfigLoader); the defaults it shipped are the fallbacks, used as is.
    protected static double swarmHealth(String creatureKey, double fallback) {
        return fallback;
    }

    protected static double swarmArmor(String creatureKey, double fallback) {
        return fallback;
    }

    protected static double swarmAbilityDamage(String abilityKey, double fallback) {
        return fallback;
    }

    protected static double swarmChaseSpeed(String creatureKey, double fallback) {
        return fallback;
    }

    public void applyConfiguredAttributes() {
        this.applyConfiguredAttributes(false);
    }

    private void applyInitialConfiguredAttributes() {
        if (!this.initialConfiguredAttributesApplied) {
            this.initialConfiguredAttributesApplied = true;
            this.applyConfiguredAttributes(true);
        }
    }

    private void applyConfiguredAttributes(boolean fillHealth) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getConfiguredMaxHealth());
        this.getAttribute(Attributes.ARMOR).setBaseValue(this.getConfiguredArmor());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.getConfiguredAttackDamage());
        if (fillHealth) {
            this.setHealth(this.getMaxHealth());
        } else if (this.getHealth() > this.getMaxHealth()) {
            this.setHealth(this.getMaxHealth());
        }

    }

    protected abstract double getConfiguredMaxHealth();

    protected abstract double getConfiguredArmor();

    protected abstract double getConfiguredAttackDamage();

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, this.createCombatMovementGoal());
        this.goalSelector.addGoal(7, new SuspendedFloatWanderGoal(this, new SuspendedFloatWanderGoal.Movement() {
            public boolean isIdle() {
                return AbstractDraconianSwarmEntity.this.swarmFlightController.isIdle();
            }

            public void moveTo(Vec3 target, double speed) {
                AbstractDraconianSwarmEntity.this.swarmFlightController.setWaypoint(target, speed);
            }

            public void stop() {
                AbstractDraconianSwarmEntity.this.swarmFlightController.clearWaypoint();
            }
        }, () -> this.isAlive() && this.getTarget() == null, this.getWanderFlightSpeed(), 32));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::canTargetFromSwarm));
    }

    protected Goal createCombatMovementGoal() {
        return new DraconianSwarmCombatMovementGoal(this);
    }

    public @NotNull SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        this.applyInitialConfiguredAttributes();
        return data;
    }

    public void tick() {
        if (!this.level().isClientSide) {
            this.applyInitialConfiguredAttributes();
            this.clearPacifiedPlayerTarget();
        }

        super.tick();
        this.tickVisualFlightPitch();
        this.tickTailDragYaw();
        this.setNoGravity(true);
        if (!this.level().isClientSide) {
            this.clearPacifiedPlayerTarget();
            this.tickNucleusLeash();
            this.swarmFlightController.serverTick();
        }

    }

    private void clearPacifiedPlayerTarget() {
        LivingEntity target = this.getTarget();
        if (this.isNeutralToward(target)) {
            this.setTarget((LivingEntity)null);
            this.setCombatAttackWindow(false);
            this.releaseCombatAttack();
            this.swarmFlightController.clearWaypoint();
        }
    }

    protected @NotNull BodyRotationControl createBodyControl() {
        return new DragonBodyControl(this, this.getBodyTurnSpeed());
    }

    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanPassDoors(false);
        navigation.setCanFloat(false);
        return navigation;
    }

    protected PathNavigation createSwarmNavigation(Level level) {
        AsyncSwarmFlyingPathNavigation navigation = new AsyncSwarmFlyingPathNavigation(this, level, this.swarmFlightController);
        navigation.setCanOpenDoors(false);
        navigation.setCanPassDoors(false);
        navigation.setCanFloat(false);
        return navigation;
    }

    public float getWalkTargetValue(@NotNull BlockPos pos, @NotNull LevelReader level) {
        return level.getBlockState(pos).isAir() ? 10.0F : 0.0F;
    }

    public boolean causeFallDamage(float distance, float damageMultiplier, @NotNull DamageSource source) {
        return false;
    }

    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return (SoundEvent)SwarmSounds.DRACONIAN_SWARM_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent)SwarmSounds.DRACONIAN_SWARM_DEATH.get();
    }

    protected SoundEvent getAmbientSound() {
        SoundEvent var10000;
        switch (this.getRandom().nextInt(3)) {
            case 0:
                var10000 = (SoundEvent)SwarmSounds.DRACONIAN_SWARM_IDLE_0.get();
                break;
            case 1:
                var10000 = (SoundEvent)SwarmSounds.DRACONIAN_SWARM_IDLE_1.get();
                break;
            default:
                var10000 = (SoundEvent)SwarmSounds.DRACONIAN_SWARM_IDLE_2.get();
        }

        return var10000;
    }

    public void die(@NotNull DamageSource source) {
        super.die(source);
        this.reportDefeatToNucleus();
        if (!this.deathAnimationStarted) {
            this.deathAnimationStarted = true;
            this.releaseCombatAttack();
            this.playDeathAnimation();
            this.swarmFlightController.clearWaypoint();
            this.setDeltaMovement(Vec3.ZERO);
        }

    }

    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.isAlive() && this.retreatsAfterTakingDamage()) {
            this.requestCombatRetreat();
        }

        return hurt;
    }

    protected boolean retreatsAfterTakingDamage() {
        return false;
    }

    protected void playDeathAnimation() {
    }

    public void playSpawnAnimation() {
    }

    public void assignNucleusEncounter(BlockPos nucleusPos, UUID encounterId, int wave, boolean controllerSummoned) {
        this.nucleusPos = nucleusPos.immutable();
        this.encounterId = encounterId;
        this.encounterWave = wave;
        this.nucleusDeathReported = false;
        this.controllerSummoned = controllerSummoned;
        this.setPersistenceRequired();
    }

    public @Nullable BlockPos getNucleusPos() {
        return this.nucleusPos;
    }

    public boolean belongsToEncounter(BlockPos nucleusPos, UUID encounterId) {
        return nucleusPos.equals(this.nucleusPos) && encounterId.equals(this.encounterId);
    }

    // GROID: no Draconian Nucleus here (their summoning block); the encounter fields stay so the swarm's own logic is unchanged, but nothing sets them.
    private void tickNucleusLeash() {
    }

    private void reportDefeatToNucleus() {
    }

    public boolean canAttack(@NotNull LivingEntity target) {
        if (this.isNeutralToward(target)) {
            return false;
        } else if (!this.canHitWithSwarmAttack(target)) {
            return false;
        } else if (this.nucleusPos != null && target.distanceToSqr(Vec3.atCenterOf(this.nucleusPos)) > 4096.0D) {
            return false;
        } else {
            return !(target instanceof AbstractDraconianSwarmEntity) && super.canAttack(target);
        }
    }

    public boolean canHitWithSwarmAttack(LivingEntity target) {
        return target.isAlive() && target != this && !(target instanceof AbstractDraconianSwarmEntity) && !(target instanceof EnderMan) && !this.isNeutralToward(target);
    }

    public boolean doHurtTarget(@NotNull Entity target) {
        if (target instanceof LivingEntity livingEntity) {
            if (this.canHitWithSwarmAttack(livingEntity) && super.doHurtTarget(target)) {
                return true;
            }
        }

        return false;
    }

    private boolean isNeutralToward(@Nullable LivingEntity target) {
        return false;                                                   // GROID: their Draconian armour pacified the swarm; not ported
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.encounterId == null && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    protected void dropFromLootTable(@NotNull DamageSource source, boolean recentlyHit) {
        if (!this.controllerSummoned) {
            super.dropFromLootTable(source, recentlyHit);
        }

    }

    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.nucleusPos != null && this.encounterId != null) {
            tag.putLong("NucleusPos", this.nucleusPos.asLong());
            tag.putUUID("NucleusEncounter", this.encounterId);
            tag.putInt("NucleusWave", this.encounterWave);
            tag.putBoolean("NucleusDeathReported", this.nucleusDeathReported);
            tag.putBoolean("ControllerSummoned", this.controllerSummoned);
        }

    }

    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.initialConfiguredAttributesApplied = true;
        this.applyConfiguredAttributes();
        if (tag.contains("NucleusPos") && tag.hasUUID("NucleusEncounter")) {
            this.nucleusPos = BlockPos.of(tag.getLong("NucleusPos"));
            this.encounterId = tag.getUUID("NucleusEncounter");
            this.encounterWave = tag.getInt("NucleusWave");
            this.nucleusDeathReported = tag.getBoolean("NucleusDeathReported");
            this.controllerSummoned = tag.getBoolean("ControllerSummoned");
            this.setPersistenceRequired();
        }

    }

    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
    }

    public boolean onClimbable() {
        return false;
    }

    public AsyncSwarmFlightController getSwarmFlightController() {
        return this.swarmFlightController;
    }

    protected double getWanderFlightSpeed() {
        return 0.2D;
    }

    protected double getChaseFlightSpeed() {
        return 0.28D;
    }

    public double getChaseSpeed() {
        return this.getChaseFlightSpeed();
    }

    public AbstractDraconianSwarmEntity.CombatStyle getCombatStyle() {
        return AbstractDraconianSwarmEntity.CombatStyle.ORBIT_THEN_ATTACK;
    }

    public double getCombatOrbitRadius() {
        return 6.0D;
    }

    public double getCombatOrbitHeight() {
        return 1.5D;
    }

    public int getOrbitDurationTicks() {
        return 35 + this.getRandom().nextInt(25);
    }

    public double getOrbitSpeed() {
        return this.getChaseSpeed() * 0.85D;
    }

    public double getRetreatSpeed() {
        return this.getChaseSpeed() * 1.1D;
    }

    public double getCombatRetreatDistance() {
        return 8.0D;
    }

    public boolean canStartCombatAttack() {
        return this.combatAttackWindow;
    }

    public boolean tryClaimCombatAttack() {
        LivingEntity target = this.getTarget();
        return this.combatAttackWindow && target != null && DraconianSwarmCoordinator.tryClaimAttack(this, target);
    }

    public void releaseCombatAttack() {
        DraconianSwarmCoordinator.releaseAttack(this);
    }

    public void setCombatAttackWindow(boolean attackWindow) {
        this.combatAttackWindow = attackWindow;
    }

    public void requestCombatRetreat() {
        this.releaseCombatAttack();
        this.combatRetreatRequested = true;
        this.combatRetreatDistance = this.getCombatRetreatDistance();
    }

    public boolean hasCombatRetreatRequest() {
        return this.combatRetreatRequested;
    }

    public double consumeCombatRetreatDistance() {
        this.combatRetreatRequested = false;
        return this.combatRetreatDistance > 0.0D ? this.combatRetreatDistance : this.getCombatRetreatDistance();
    }

    protected float getBodyTurnSpeed() {
        return 0.35F;
    }

    protected boolean canTargetFromSwarm(LivingEntity target) {
        if (this.canHitWithSwarmAttack(target)) {
            if (!(target instanceof Mob)) {
                return true;
            }

            Mob mob = (Mob)target;
            if (mob.getType() != this.getType()) {
                return true;
            }
        }

        return false;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    public float getFlightPitchRadians(float partialTick) {
        return Mth.lerp(partialTick, this.prevFlightPitchRad, this.flightPitchRad);
    }

    public float getTailDragYawRadians(float partialTick) {
        return Mth.lerp(partialTick, this.prevTailDragYawDeg, this.tailDragYawDeg) * ((float)Math.PI / 180F);
    }

    private void tickVisualFlightPitch() {
        this.prevFlightPitchRad = this.flightPitchRad;
        Vec3 velocity = this.getDeltaMovement();
        if (velocity.lengthSqr() < 0.0025D) {
            this.flightPitchRad = Mth.lerp(0.28F, this.flightPitchRad, 0.0F);
        } else {
            double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            double verticalSpeed = Math.abs(velocity.y) < 0.015D ? 0.0D : velocity.y;
            float targetPitchRad = horizontalSpeed <= 1.0E-4D ? (verticalSpeed > 0.0D ? ((float)Math.PI / 2F) : (-(float)Math.PI / 2F)) : (float)Math.atan2(verticalSpeed, horizontalSpeed);
            targetPitchRad = Mth.clamp(targetPitchRad, -0.95F, 0.95F);
            this.flightPitchRad = Mth.lerp(0.28F, this.flightPitchRad, targetPitchRad);
            if (Math.abs(this.flightPitchRad) < 0.001F) {
                this.flightPitchRad = 0.0F;
            }

        }
    }

    private void tickTailDragYaw() {
        this.prevTailDragYawDeg = this.tailDragYawDeg;
        float bodyYawDelta = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
        float entityYawDelta = Mth.wrapDegrees(this.getYRot() - this.yRotO);
        float targetDelta = Math.abs(bodyYawDelta) > 0.01F ? bodyYawDelta : entityYawDelta;
        float targetYaw = Mth.clamp(targetDelta * 4.0F, -55.0F, 55.0F);
        this.tailDragYawDeg = Mth.lerp(0.32F, this.tailDragYawDeg, targetYaw);
        if (Math.abs(this.tailDragYawDeg) < 0.01F) {
            this.tailDragYawDeg = 0.0F;
        }

    }

    public static enum CombatStyle {
        ORBIT_THEN_ATTACK,
        PRECISE;
    }
}
