package com.groid.cinematics.added.slopstrocity.content.entity.base;

import com.groid.cinematics.added.slopstrocity.content.entity.ai.controller.body.BandaidBodyRotationControl;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.controller.movement.ReinforcedMoveControl;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.pathnav.DirectGroundPathNavigation;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedMonster;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationPlayPayload;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationStopPayload;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public abstract class AnimatableMonster
extends Monster
implements WrappedAnimatable,
WrappedMonster {
    protected static final EntityDataAccessor<Byte> ATTACK_ID = SynchedEntityData.defineId(AnimatableMonster.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Float> ATTACK_TICK = SynchedEntityData.defineId(AnimatableMonster.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> cachedAnimationStates = new Object2ObjectOpenHashMap();
    public static final byte NO_ATTACK_ID = 0;
    protected int customDeathTime = 0;
    protected float yDeathRot = 0.0f;
    private boolean requiresServerAnimTicking = true;

    protected AnimatableMonster(EntityType<? extends AnimatableMonster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new ReinforcedMoveControl((Mob)this);
    }

    protected abstract void tickClientAnimations();

    protected abstract void tickServerAnimations();

    protected abstract void tickGeneralClient();

    public abstract boolean isFunctionallyAnimatingAttack();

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
        IntObjectImmutablePair targetAnim = this.getCachedAnimationStates().getOrDefault(animationStateName, null);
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
        IntObjectImmutablePair targetAnim = this.getCachedAnimationStates().getOrDefault(animationStateName, null);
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
        String associatedKey = this.getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == this.getCachedAnimationStates().get(animStateName).right()).findFirst().orElse(null);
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
        String associatedKey = this.getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == this.getCachedAnimationStates().get(animStateName).right()).findFirst().orElse(null);
        if (associatedKey == null) {
            return;
        }
        if (!this.level().isClientSide()) {
            com.groid.cinematics.added.slopstrocity.network.SlopNet.tracking(this, new AnimationStopPayload(this.getId(), associatedKey));
        }
        animationState.stop();
    }

    @NotNull
    protected BodyRotationControl createBodyControl() {
        return new BandaidBodyRotationControl((Mob)this);
    }

    @NotNull
    protected PathNavigation createNavigation(Level pLevel) {
        return new DirectGroundPathNavigation((Mob)this, pLevel);
    }

    public boolean canBeKnockedBack() {
        return true;
    }

    public int getDeathDuration() {
        return 20;
    }

    public boolean useCustomDeathTime() {
        return true;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK_ID, (byte)0);
        this.entityData.define(ATTACK_TICK, Float.valueOf(0.0f));
    }

    @Override
    public byte getAttackId() {
        return (Byte)this.entityData.get(ATTACK_ID);
    }

    @Override
    public void setAttackId(byte attackId) {
        this.entityData.set(ATTACK_ID, attackId);
    }

    @Override
    public void resetAttackId() {
        this.setAttackId((byte)0);
    }

    @Override
    public boolean isAttacking() {
        return this.getAttackId() != 0 && !this.isDeadOrDying();
    }

    @Override
    public boolean isAttackingStatically() {
        return this.getAttackId() != 0;
    }

    @Override
    public float getAttackTick() {
        return ((Float)this.entityData.get(ATTACK_TICK)).floatValue();
    }

    @Override
    public void setAttackTick(float attackTick) {
        this.entityData.set(ATTACK_TICK, Float.valueOf(Math.max(0.0f, attackTick)));
    }

    @Override
    public void resetAttackTick() {
        this.setAttackTick(0.0f);
    }

    @Override
    public void incrementAttackTick() {
        this.setAttackTick(this.getAttackTick() + 1.0f);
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

    public double getCustomDeathTime() {
        return this.customDeathTime;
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

    protected void tickDeath() {
        this.setYRot(this.yDeathRot);
        this.setYHeadRot(this.yDeathRot);
        if (this.useCustomDeathTime()) {
            ++this.customDeathTime;
        } else {
            ++this.deathTime;
        }
        if ((this.useCustomDeathTime() ? this.customDeathTime : this.deathTime) >= this.getDeathDuration() && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent((Entity)this, (byte)60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.getEntity() != null && !this.canBeKnockedBack()) {
            super.hurt(pSource, pAmount);
            return false;
        }
        return super.hurt(pSource, pAmount);
    }

    public void die(DamageSource pDamageSource) {
        super.die(pDamageSource);
        this.yDeathRot = this.getYRot();
    }

    public boolean isPushable() {
        return this.canBeKnockedBack();
    }

    public void push(double pX, double pY, double pZ) {
        if (!this.canBeKnockedBack()) {
            return;
        }
        super.push(pX, pY, pZ);
    }

    public void knockback(double pStrength, double pRatioX, double pRatioZ) {
        if (!this.canBeKnockedBack()) {
            return;
        }
        super.knockback(pStrength, pRatioX, pRatioZ);
    }

    @Override
    public Map<String, IntObjectImmutablePair<AnimationState>> getCachedAnimationStates() {
        return this.cachedAnimationStates;
    }

    public double getMeleeAttackReachSqr(Entity targetEntity) {
        return this.getBbWidth() * 2.0f * this.getBbWidth() * 2.0f + targetEntity.getBbWidth();
    }
}

