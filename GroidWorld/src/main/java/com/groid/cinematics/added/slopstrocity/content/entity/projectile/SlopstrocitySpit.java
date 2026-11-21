package com.groid.cinematics.added.slopstrocity.content.entity.projectile;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableHurtingProjectile;
import com.groid.cinematics.added.slopstrocity.content.entity.misc.SlopstrocityGoop;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityEntityTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class SlopstrocitySpit
extends AnimatableHurtingProjectile {
    public static final String SPLAT_ANIM = "Splat";
    private final AnimationState splatAnimState = this.wrapState("Splat", 4);

    public SlopstrocitySpit(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public SlopstrocitySpit(double x, double y, double z, Level level) {
        super((EntityType<? extends AbstractHurtingProjectile>)((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_SPIT.get()), x, y, z, level);
    }

    public SlopstrocitySpit(double x, double y, double z, Vec3 movement, Level level) {
        super((EntityType<? extends AbstractHurtingProjectile>)((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_SPIT.get()), x, y, z, movement, level);
    }

    public SlopstrocitySpit(LivingEntity owner, Vec3 movement, Level level) {
        super((EntityType<? extends AbstractHurtingProjectile>)((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_SPIT.get()), owner, movement, level);
    }

    protected double getDefaultGravity() {
        return 0.02;
    }

    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            SlopstrocityGoop goop;
            this.setNoGravity(true);
            this.playAnimation(SPLAT_ANIM, true);
            if (result.getDirection() == Direction.UP && (goop = (SlopstrocityGoop)((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_GOOP.get()).create(this.level())) != null) {
                goop.setLifetime(this.random.nextInt(150, 500));
                goop.setPos(this.position().x, Math.floor(this.position().y), this.position().z);
                this.level().addFreshEntity((Entity)goop);
            }
        }
    }

    protected void onHitEntity(EntityHitResult result) {
        Entity targetEntity = result.getEntity();
        if (!this.level().isClientSide() && targetEntity != null && targetEntity.isAlive()) {
            LivingEntity livingOwner;
            Entity entity;
            targetEntity.hurt(this.level().damageSources().mobProjectile((Entity)this, (entity = this.getOwner()) instanceof LivingEntity ? (livingOwner = (LivingEntity)entity) : null), (float)this.random.nextInt(10, 22));
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        if (amount >= 20.0f) {
            // empty if block
        }
        return super.hurt(source, amount);
    }

    public boolean canBeCollidedWith() {
        return true;
    }

    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected void tickClientAnimations() {
    }

    @Override
    protected void tickServerAnimations() {
        if (this.splatAnimState.getAccumulatedTime() >= 210L) {
            this.discard();
        }
    }

    @Override
    protected void tickGeneralClient() {
    }

    public AnimationState getSplatAnimState() {
        return this.splatAnimState;
    }
}

