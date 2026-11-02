package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SentinelChargeAction
extends ManagedAction<DeepslateSentinel> {
    private Vec3 chargeDir = Vec3.ZERO;
    private Vec3 lastPos = Vec3.ZERO;
    private int stuckTicks;

    public SentinelChargeAction(DeepslateSentinel entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        if (((DeepslateSentinel)this.entity).isChargeOnCooldown()) {
            return false;
        }
        LivingEntity target = ((DeepslateSentinel)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!((DeepslateSentinel)this.entity).hasLineOfSight((Entity)target)) {
            return false;
        }
        if (!((DeepslateSentinel)this.entity).getPassengers().isEmpty()) {
            return false;
        }
        return !((DeepslateSentinel)this.entity).hasNearbyRidersToPickup(32.0);
    }

    @Override
    public void onStart() {
        this.timer = 0;
        this.stuckTicks = 0;
        this.lastPos = ((DeepslateSentinel)this.entity).position();
        LivingEntity target = ((DeepslateSentinel)this.entity).getTarget();
        Vec3 desired = target != null ? target.position().subtract(((DeepslateSentinel)this.entity).position()) : SentinelChargeAction.directionFromYaw(((DeepslateSentinel)this.entity).getYRot());
        desired = desired.with(Direction.Axis.Y, 0.0);
        this.chargeDir = desired.lengthSqr() < 1.0E-6 ? SentinelChargeAction.directionFromYaw(((DeepslateSentinel)this.entity).getYRot()) : desired.normalize();
        ((DeepslateSentinel)this.entity).chargeAnim.start();
        ((DeepslateSentinel)this.entity).playSound((SoundEvent)ACSounds.SENTINEL_START_CHARGING.get(), 2.0f, 1.0f);
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        boolean windingUp = this.timer <= 30;
        boolean charging = this.timer > 30 && this.timer <= 120;
        float yaw = SentinelChargeAction.yawOf(this.chargeDir);
        ((DeepslateSentinel)this.entity).setYRot(yaw);
        ((DeepslateSentinel)this.entity).yBodyRot = yaw;
        LivingEntity target = ((DeepslateSentinel)this.entity).getTarget();
        if (windingUp && target != null && target.isAlive()) {
            ((DeepslateSentinel)this.entity).getLookControl().setLookAt((Entity)target, 45.0f, 45.0f);
        }
        if (charging) {
            if (this.isStuck()) {
                return false;
            }
            ((DeepslateSentinel)this.entity).setDeltaMovement(this.chargeDir.scale(this.chargeSpeed()).add(0.0, ((DeepslateSentinel)this.entity).getDeltaMovement().y, 0.0));
            if (this.timer % 4 == 0) {
                this.applyBoom();
            }
            if (this.timer % 2 == 0) {
                ((DeepslateSentinel)this.entity).playSound((SoundEvent)ACSounds.ECHO_STAR_BLAST.get(), 1.0f, 1.4f + ((DeepslateSentinel)this.entity).level().getRandom().nextFloat() * 0.2f);
            }
        } else {
            ((DeepslateSentinel)this.entity).setDeltaMovement(0.0, ((DeepslateSentinel)this.entity).getDeltaMovement().y, 0.0);
        }
        return this.timer < 140;
    }

    private void applyBoom() {
        ServerLevel level = (ServerLevel)((DeepslateSentinel)this.entity).level();
        RandomSource random = level.getRandom();
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("echo_blast_intercept"));
        AAALevel.addParticle((Level)level, (ParticleEmitterInfo)info.position(((DeepslateSentinel)this.entity).position().offsetRandom(random, 0.5f)).rotation(0.0f, random.nextFloat() * 90.0f, 0.0f).scale(1.4f));
        double bbWidth = ((DeepslateSentinel)this.entity).getBbWidth() + 1.0f;
        AABB area = AABB.ofSize((Vec3)((DeepslateSentinel)this.entity).position(), (double)bbWidth, (double)3.0, (double)bbWidth);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((DeepslateSentinel)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            if (!target.hurt(level.damageSources().explosion(this.entity, this.entity), 15.0f)) continue;
            Vec3 knockback = target.position().subtract(((DeepslateSentinel)this.entity).position()).normalize().scale(3.0).add(0.0, 0.4, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    @Override
    public void onStop() {
        ((DeepslateSentinel)this.entity).chargeAnim.stop();
        ((DeepslateSentinel)this.entity).setDeltaMovement(0.0, ((DeepslateSentinel)this.entity).getDeltaMovement().y, 0.0);
        ((DeepslateSentinel)this.entity).startChargeCooldown();
    }

    private double chargeSpeed() {
        float ramp = Mth.clamp((float)((float)(this.timer - 30) / 6.0f), (float)0.0f, (float)1.0f);
        float fade = this.timer > 115 ? (float)(120 - this.timer) / 5.0f : 1.0f;
        return 1.1f * ramp * Mth.clamp((float)fade, (float)0.0f, (float)1.0f);
    }

    private boolean isStuck() {
        double dx = ((DeepslateSentinel)this.entity).getX() - this.lastPos.x;
        double dz = ((DeepslateSentinel)this.entity).getZ() - this.lastPos.z;
        this.lastPos = ((DeepslateSentinel)this.entity).position();
        if (dx * dx + dz * dz < 0.01) {
            return ++this.stuckTicks > 8;
        }
        this.stuckTicks = 0;
        return false;
    }

    private static float yawOf(Vec3 dir) {
        return (float)(Mth.atan2((double)(-dir.x), (double)dir.z) * 57.2957763671875);
    }

    private static Vec3 directionFromYaw(float yaw) {
        float rad = yaw * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)rad)), 0.0, (double)Mth.cos((float)rad));
    }
}

