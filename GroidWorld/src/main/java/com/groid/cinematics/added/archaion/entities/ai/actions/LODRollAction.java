package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LODRollAction
extends ManagedAction<LastOfDeepslate> {
    private Vec3 rollDir = Vec3.ZERO;
    private Vec3 lastPos = Vec3.ZERO;
    private LivingEntity lockedTarget;
    private int stuckTicks;
    private int escapeSide = 1;
    private boolean huggingWall;

    public LODRollAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((LastOfDeepslate)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (((LastOfDeepslate)this.entity).getY() + (double)((LastOfDeepslate)this.entity).getBbHeight() < target.getY()) {
            return false;
        }
        return ((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 1;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        this.rollDir = LODRollAction.directionFromYaw(((LastOfDeepslate)this.entity).getYRot());
        this.lastPos = ((LastOfDeepslate)this.entity).position();
        this.stuckTicks = 0;
        this.escapeSide = 1;
        this.huggingWall = false;
        this.lockedTarget = ((LastOfDeepslate)this.entity).getTarget();
        ((LastOfDeepslate)this.entity).rollingAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
    }

    @Override
    public boolean onTick() {
        boolean charging;
        ++this.timer;
        boolean bl = charging = this.timer > 32 && this.timer < 120;
        if (this.lockedTarget == null || !this.lockedTarget.isAlive()) {
            return false;
        }
        if (this.lockedTarget != null && this.lockedTarget.isAlive()) {
            if (charging && this.isStuck()) {
                this.rollDir = LODRollAction.directionFromYaw(LODRollAction.yawOf(this.rollDir) + (float)this.escapeSide * 30.0f);
            } else {
                this.steerHeading(this.lockedTarget);
            }
            if (charging) {
                this.rollDir = this.avoidWalls(this.rollDir);
                if (this.timer % 4 == 0) {
                    this.applyBoom();
                }
                if (this.timer % 2 == 0) {
                    ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.ECHO_STAR_BLAST.get(), 2.0f, 0.6f + ((LastOfDeepslate)this.entity).level().getRandom().nextFloat() * 0.2f);
                }
            }
            this.applyRotation();
        }
        double rollVy = ((LastOfDeepslate)this.entity).getDeltaMovement().y;
        if (charging) {
            ((LastOfDeepslate)this.entity).setDeltaMovement(this.rollDir.scale(this.rollSpeed()).add(0.0, rollVy, 0.0));
        } else {
            ((LastOfDeepslate)this.entity).setDeltaMovement(0.0, rollVy, 0.0);
        }
        return this.timer < 140;
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).rollingAnim.stop();
        this.lockedTarget = null;
    }

    private void applyBoom() {
        ServerLevel level = (ServerLevel)((LastOfDeepslate)this.entity).level();
        RandomSource random = level.getRandom();
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("echo_blast_intercept"));
        AAALevel.addParticle((Level)level, (ParticleEmitterInfo)info.position(((LastOfDeepslate)this.entity).position().offsetRandom(random, 0.5f)).rotation(0.0f, random.nextFloat() * 90.0f, 0.0f).scale(2.0f));
        double bbWidth = ((LastOfDeepslate)this.entity).getBbWidth();
        AABB area = AABB.ofSize((Vec3)((LastOfDeepslate)this.entity).position(), (double)bbWidth, (double)3.0, (double)bbWidth);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((LastOfDeepslate)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            if (!((LastOfDeepslate)this.entity).attackTarget((Entity)target, 0.6f, ACEntity.Operation.MULTIPLY)) continue;
            Vec3 knockback = target.position().subtract(((LastOfDeepslate)this.entity).position()).normalize().scale(3.0).add(0.0, 0.35, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    private void steerHeading(LivingEntity target) {
        float headingSmoothing = 0.4f;
        float maxTurnRate = 1.75f;
        Vec3 desired = target.position().subtract(((LastOfDeepslate)this.entity).position()).with(Direction.Axis.Y, 0.0);
        double length = desired.length();
        if (length < 1.0E-4) {
            return;
        }
        desired = desired.normalize();
        float currentYaw = LODRollAction.yawOf(this.rollDir);
        float easedYaw = Mth.rotLerp((float)headingSmoothing, (float)currentYaw, (float)LODRollAction.yawOf(desired));
        float turn = Mth.clamp((float)Mth.degreesDifference((float)currentYaw, (float)easedYaw), (float)(-maxTurnRate), (float)maxTurnRate);
        this.rollDir = LODRollAction.directionFromYaw(currentYaw + turn);
    }

    private Vec3 avoidWalls(Vec3 dir) {
        float wallTurnRate = 22.0f;
        float wallProbeMargin = 1.5f;
        this.huggingWall = false;
        Vec3 from = ((LastOfDeepslate)this.entity).position().add(0.0, (double)((LastOfDeepslate)this.entity).getBbHeight() * 0.5, 0.0);
        double probe = (double)((LastOfDeepslate)this.entity).getBbWidth() * 0.5 + (double)wallProbeMargin;
        BlockHitResult hit = ((LastOfDeepslate)this.entity).level().clip(new ClipContext(from, from.add(dir.scale(probe)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.entity));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection().getAxis().isHorizontal()) {
            Vec3 normal = Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal());
            Vec3 tangent = dir.subtract(normal.scale(dir.dot(normal)));
            tangent = tangent.lengthSqr() < 1.0E-6 ? new Vec3(-normal.z, 0.0, normal.x) : tangent.normalize();
            this.huggingWall = true;
            float currentYaw = LODRollAction.yawOf(dir);
            float slide = Mth.clamp((float)Mth.degreesDifference((float)currentYaw, (float)LODRollAction.yawOf(tangent)), (float)(-wallTurnRate), (float)wallTurnRate);
            return LODRollAction.directionFromYaw(currentYaw + slide);
        }
        return dir;
    }

    private boolean isStuck() {
        double dx = ((LastOfDeepslate)this.entity).getX() - this.lastPos.x;
        double dz = ((LastOfDeepslate)this.entity).getZ() - this.lastPos.z;
        this.lastPos = ((LastOfDeepslate)this.entity).position();
        if (this.timer > 40 && this.timer <= 115 && dx * dx + dz * dz < 9.0E-4) {
            ++this.stuckTicks;
            if (this.stuckTicks % 8 == 0) {
                this.escapeSide = -this.escapeSide;
            }
            return true;
        }
        this.stuckTicks = 0;
        return false;
    }

    private void applyRotation() {
        float headingYaw = LODRollAction.yawOf(this.rollDir);
        ((LastOfDeepslate)this.entity).setYRot(headingYaw);
        ((LastOfDeepslate)this.entity).yBodyRot = headingYaw;
        ((LastOfDeepslate)this.entity).setXRot(Mth.rotLerp((float)0.3f, (float)((LastOfDeepslate)this.entity).getXRot(), (float)0.0f));
    }

    private double rollSpeed() {
        float maxSpeed = 1.2f;
        float ramp = Mth.clamp((float)((float)(this.timer - 30) / 8.0f), (float)0.0f, (float)1.0f);
        float fade = this.timer > 115 ? (float)(140 - this.timer) / 25.0f : 1.0f;
        float speed = maxSpeed * ramp * Mth.clamp((float)fade, (float)0.0f, (float)1.0f);
        if (this.huggingWall) {
            speed *= 0.8f;
        }
        return speed;
    }

    private static float yawOf(Vec3 dir) {
        return (float)(Mth.atan2((double)(-dir.x), (double)dir.z) * 57.2957763671875);
    }

    private static Vec3 directionFromYaw(float yaw) {
        float rad = yaw * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)rad)), 0.0, (double)Mth.cos((float)rad));
    }
}

