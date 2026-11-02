package com.groid.cinematics.added.slopstrocity.content.entity.base;

import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationPlayPayload;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationStopPayload;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AnimatableEntity
extends Entity
implements WrappedAnimatable {
    private final Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> cachedAnimationStates = new Object2ObjectOpenHashMap();
    private boolean requiresServerAnimTicking = true;

    public AnimatableEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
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
        super.tick();
    }

    protected void defineSynchedData() {
    }

    protected void readAdditionalSaveData(CompoundTag pCompound) {
    }

    protected void addAdditionalSaveData(CompoundTag pCompound) {
    }
}

