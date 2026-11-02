package com.groid.cinematics.added.slopstrocity.content.entity.base;

import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationPlayPayload;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationStopPayload;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class AnimatableHurtingProjectile
extends AbstractHurtingProjectile
implements WrappedAnimatable {
    private final Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> cachedAnimationStates = new Object2ObjectOpenHashMap();
    private boolean requiresServerAnimTicking = true;
    /** GROID: 1.21's AbstractHurtingProjectile#accelerationPower; applied each tick along the velocity (1.20.1 has a fixed power vector instead). */
    protected double accelerationPower = 0.1;

    protected AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(false);
    }

    protected AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Level level) {
        super(entityType, x, y, z, 0.0, 0.0, 0.0, level);
    }

    public AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Vec3 movement, Level level) {
        super(entityType, x, y, z, movement.x, movement.y, movement.z, level);
    }

    public AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, LivingEntity owner, Vec3 movement, Level level) {
        super(entityType, owner, movement.x, movement.y, movement.z, level);
    }

    protected abstract void tickClientAnimations();

    protected abstract void tickServerAnimations();

    protected abstract void tickGeneralClient();

    @Override
    public boolean requiresServerAnimationTicking() {
        return this.requiresServerAnimTicking;
    }

    @Override
    public AnimationState wrapState(String animationName, int tickDuration) {
        return (AnimationState)((IntObjectImmutablePair)this.cachedAnimationStates.computeIfAbsent(animationName, v -> IntObjectImmutablePair.of((int)tickDuration, new AnimationState()))).right();
    }

    @Override
    public void playAnimation(String animationStateName, boolean forcePose) {
        IntObjectImmutablePair targetAnim = (IntObjectImmutablePair)this.getCachedAnimationStates().getOrDefault(animationStateName, null);
        if (targetAnim == null) {
            return;
        }
        if (!this.level().isClientSide()) {
            ((AnimationState)targetAnim.second()).startIfStopped(this.tickCount);
            com.groid.cinematics.added.slopstrocity.network.SlopNet.tracking(this, new AnimationPlayPayload(this.getId(), animationStateName, forcePose));
        }
        if (targetAnim.right() != null) {
            if (forcePose) {
                this.getCachedAnimationStates().keySet().stream().filter(animName -> !animName.equals(animationStateName)).forEach(this::stopAnimation);
            }
            ((AnimationState)targetAnim.right()).startIfStopped(this.tickCount);
        }
    }

    @Override
    public void stopAnimation(String animationStateName) {
        IntObjectImmutablePair targetAnim = (IntObjectImmutablePair)this.getCachedAnimationStates().getOrDefault(animationStateName, null);
        if (targetAnim == null) {
            return;
        }
        if (!this.level().isClientSide()) {
            com.groid.cinematics.added.slopstrocity.network.SlopNet.tracking(this, new AnimationStopPayload(this.getId(), animationStateName));
        }
        if (targetAnim.right() != null) {
            ((AnimationState)targetAnim.right()).stop();
        }
    }

    @Override
    public void playAnimation(AnimationState animationState, boolean forcePose) {
        String associatedKey = this.getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == ((IntObjectImmutablePair)this.getCachedAnimationStates().get(animStateName)).right()).findFirst().orElse(null);
        if (associatedKey == null) {
            return;
        }
        if (!this.level().isClientSide()) {
            com.groid.cinematics.added.slopstrocity.network.SlopNet.tracking(this, new AnimationPlayPayload(this.getId(), associatedKey, forcePose));
        }
        if (forcePose) {
            this.getCachedAnimationStates().keySet().stream().filter(animName -> !animName.equals(associatedKey)).forEach(this::stopAnimation);
        }
        animationState.startIfStopped(this.tickCount);
    }

    @Override
    public void stopAnimation(AnimationState animationState) {
        String associatedKey = this.getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == ((IntObjectImmutablePair)this.getCachedAnimationStates().get(animStateName)).right()).findFirst().orElse(null);
        if (associatedKey == null) {
            return;
        }
        if (!this.level().isClientSide()) {
            com.groid.cinematics.added.slopstrocity.network.SlopNet.tracking(this, new AnimationStopPayload(this.getId(), associatedKey));
        }
        animationState.stop();
    }

    public Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> getCachedAnimationStates() {
        return this.cachedAnimationStates;
    }

    protected double getDefaultGravity() {
        return 0.04;
    }

    public boolean isStuck() {
        double dz;
        double dzSqr;
        double dx = this.getX() - this.xo;
        double dxSqr = dx * dx;
        return dxSqr + (dzSqr = (dz = this.getZ() - this.zo) * dz) < this.getMovementThreshold();
    }

    public boolean isMoving() {
        return !this.isStuck();
    }

    public double getMovementThreshold() {
        return 2.500000277905201E-7;
    }

    public void tick() {
        if (this.level().isClientSide()) {
            this.tickClientAnimations();
            this.tickGeneralClient();
        } else {
            if (this.requiresServerAnimationTicking()) {
                if (this.cachedAnimationStates.entrySet().stream().noneMatch(curEntry -> ((IntObjectImmutablePair)curEntry.getValue()).leftInt() > 0)) {
                    this.requiresServerAnimTicking = false;
                }
                this.cachedAnimationStates.entrySet().stream().filter(curEntry -> ((IntObjectImmutablePair)curEntry.getValue()).leftInt() > 0 && ((AnimationState)((IntObjectImmutablePair)curEntry.getValue()).right()).isStarted()).peek(curEntry -> {
                    if (((AnimationState)((IntObjectImmutablePair)curEntry.getValue()).right()).getAccumulatedTime() / 1000L * 20L >= (long)((IntObjectImmutablePair)curEntry.getValue()).leftInt()) {
                        this.stopAnimation((String)curEntry.getKey());
                    }
                }).forEach(curEntry -> ((AnimationState)((IntObjectImmutablePair)curEntry.getValue()).right()).updateTime((float)this.tickCount, 1.0f));
            }
            this.tickServerAnimations();
        }
        if (!this.isNoGravity()) {   // GROID: 1.21's Entity#applyGravity
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -this.getDefaultGravity(), 0.0));
        }
        Vec3 heading = this.getDeltaMovement();   // GROID: 1.21 accelerates along the velocity; 1.20.1's power vector is fixed, so refresh it
        if (heading.lengthSqr() > 1.0E-7) {
            Vec3 push = heading.normalize().scale(this.accelerationPower);
            this.xPower = push.x;
            this.yPower = push.y;
            this.zPower = push.z;
        }
        super.tick();
    }

    public void handleInitialMovement(Entity shooter, double xOffset, double yOffset, double zOffset) {
        this.handleInitialMovement(shooter, xOffset, yOffset, zOffset, true);
    }

    public void handleInitialMovement(Entity shooter, double xOffset, double yOffset, double zOffset, boolean affectPower) {
        double totalOffsetDelta;
        this.reapplyPosition();
        if (affectPower && (totalOffsetDelta = Math.sqrt(xOffset * xOffset + yOffset * yOffset + zOffset * zOffset)) != 0.0) {
            this.accelerationPower = totalOffsetDelta * 0.1;
        }
        this.moveTo(shooter.getX(), shooter.getEyeY(), shooter.getZ(), shooter.getYRot(), shooter.getXRot());
        this.setOwner(shooter);
        this.setRot(shooter.getYRot(), shooter.getXRot());
    }
}

