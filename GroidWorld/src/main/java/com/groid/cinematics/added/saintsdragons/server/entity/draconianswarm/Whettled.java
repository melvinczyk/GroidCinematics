package com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm;

import com.groid.cinematics.added.saintsdragons.SwarmSounds;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.WhettledClawAttackGoal;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.WhettledHornChargeGoal;
import com.groid.cinematics.added.saintsdragons.server.entity.controller.CombatBodyFacingLock;
import com.groid.cinematics.added.saintsdragons.util.animation.EntityAnimationController;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class Whettled extends AbstractDraconianSwarmEntity implements CombatBodyFacingLock {
    private static final EntityDataAccessor<Boolean> DATA_COMBAT_FACING = SynchedEntityData.defineId(Whettled.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HORN_CHARGING = SynchedEntityData.defineId(Whettled.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_HORN_CHARGE_YAW = SynchedEntityData.defineId(Whettled.class, EntityDataSerializers.FLOAT);
    private static final String MOVEMENT_CONTROLLER = "movement";
    private static final String ACTION_CONTROLLER = "action";
    private static final String EYE_CONTROLLER = "eyes";
    private static final String CLAW_TRIGGER = "clawattack";
    private static final String HORN_TRIGGER = "movehornattack";
    private static final String DIE_TRIGGER = "die";
    private static final String SPAWN_TRIGGER = "spawn";
    private static final RawAnimation IDLE_MOVE = RawAnimation.begin().thenLoop("whettled.animation.idleandslowmove");
    private static final RawAnimation IDLE_EYE = RawAnimation.begin().thenLoop("whettled.animation.idleeye");
    private static final RawAnimation CLAW = RawAnimation.begin().thenPlay("whettled.animation.clawattack");
    private static final RawAnimation HORN = RawAnimation.begin().thenPlay("whettled.animation.movehornattack");
    private static final RawAnimation DIE = RawAnimation.begin().thenPlay("whettled.animation.die");
    private static final RawAnimation SPAWN = RawAnimation.begin().thenPlay("whettled.animation.spawn");
    private boolean swooping;

    public Whettled(EntityType<? extends Whettled> entityType, Level level) {
        super(entityType, level);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_COMBAT_FACING, false);
        this.entityData.define(DATA_HORN_CHARGING, false);
        this.entityData.define(DATA_HORN_CHARGE_YAW, 0.0F);
    }

    public void tick() {
        if (!this.level().isClientSide) {
            LivingEntity target = this.getTarget();
            this.entityData.set(DATA_COMBAT_FACING, target != null && target.isAlive() && !this.isHornCharging());
        }

        super.tick();
        if (!this.level().isClientSide) {
            LivingEntity target = this.getTarget();
            boolean combatFacing = target != null && target.isAlive() && !this.isHornCharging();
            this.entityData.set(DATA_COMBAT_FACING, combatFacing);
            if (combatFacing) {
                this.lockCombatFacing(target);
            }
        }

    }

    public boolean isCombatBodyFacingLocked() {
        return this.entityData.get(DATA_COMBAT_FACING) || this.isHornCharging();
    }

    public float getCombatBodyFacingYaw() {
        return this.isHornCharging() ? this.entityData.get(DATA_HORN_CHARGE_YAW) : this.getYRot();
    }

    public float getCombatBodyFacingTurnSpeed() {
        return this.isHornCharging() ? 180.0F : 18.0F;
    }

    private void lockCombatFacing(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz > 1.0E-4D) {
            float targetYaw = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
            float lockedYaw = Mth.approachDegrees(this.getYRot(), targetYaw, 14.0F);
            this.setYRot(lockedYaw);
            this.yHeadRot = Mth.approachDegrees(this.yHeadRot, targetYaw, 24.0F);
        }

        this.getLookControl().setLookAt(target, 100.0F, 100.0F);
        this.lookAt(target, 100.0F, 100.0F);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, swarmHealth("whettled", 16.0D)).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.ATTACK_DAMAGE, swarmAbilityDamage("whettled_clawattack", 4.0D)).add(Attributes.ARMOR, swarmArmor("whettled", 0.0D));
    }

    protected double getConfiguredMaxHealth() {
        return swarmHealth("whettled", 16.0D);
    }

    protected double getConfiguredArmor() {
        return swarmArmor("whettled", 0.0D);
    }

    protected double getConfiguredAttackDamage() {
        return swarmAbilityDamage("whettled_clawattack", 4.0D);
    }

    public double getLungeDamage() {
        return swarmAbilityDamage("whettled_movehornattack", 9.0D);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new WhettledHornChargeGoal(this));
        this.goalSelector.addGoal(2, new WhettledClawAttackGoal(this));
    }

    protected double getWanderFlightSpeed() {
        return 0.38D;
    }

    protected double getChaseFlightSpeed() {
        return swarmChaseSpeed("whettled", 0.9D);
    }

    protected boolean retreatsAfterTakingDamage() {
        return true;
    }

    public AbstractDraconianSwarmEntity.CombatStyle getCombatStyle() {
        return AbstractDraconianSwarmEntity.CombatStyle.PRECISE;
    }

    public double getCombatRetreatDistance() {
        return 7.0D;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{(new EntityAnimationController(this, "movement", 4, (state) -> {
            state.setAndContinue(IDLE_MOVE);
            return PlayState.CONTINUE;
        })).triggerableAnim("clawattack", CLAW).triggerableAnim("movehornattack", HORN)});
        controllers.add(new AnimationController[]{(new EntityAnimationController(this, "action", 1, (state) -> PlayState.STOP)).triggerableAnim("spawn", SPAWN).triggerableAnim("die", DIE)});
        controllers.add(new AnimationController[]{new EntityAnimationController(this, "eyes", 1, (state) -> {
            state.setAndContinue(IDLE_EYE);
            return PlayState.CONTINUE;
        })});
    }

    public void performClawAnimation() {
        this.triggerAnim("movement", "clawattack");
        this.playSound((SoundEvent)SwarmSounds.WHETTLED_STRIKE.get(), 1.0F, 0.95F + this.getRandom().nextFloat() * 0.1F);
    }

    public void performSwoopAnimation() {
        this.triggerAnim("movement", "movehornattack");
        this.playSound((SoundEvent)SwarmSounds.WHETTLED_STRIKE_2.get(), 1.0F, 0.95F + this.getRandom().nextFloat() * 0.1F);
    }

    public boolean isSwooping() {
        return this.swooping;
    }

    public void setSwooping(boolean swooping) {
        this.swooping = swooping;
    }

    public boolean isHornCharging() {
        return this.entityData.get(DATA_HORN_CHARGING);
    }

    public void setHornCharging(boolean hornCharging) {
        this.entityData.set(DATA_HORN_CHARGING, hornCharging);
    }

    public void lockHornChargeDirection(Vec3 direction) {
        float yaw = (float)(Mth.atan2(direction.z, direction.x) * (double)(180F / (float)Math.PI)) - 90.0F;
        this.entityData.set(DATA_HORN_CHARGE_YAW, yaw);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    public void playSpawnAnimation() {
        this.triggerAnim("action", "spawn");
    }

    protected void playDeathAnimation() {
        this.triggerAnim("action", "die");
    }
}
