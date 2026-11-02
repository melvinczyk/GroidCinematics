package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Brave;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BraveJumpOnAction
extends ManagedAction<Brave> {
    public BraveJumpOnAction(Brave entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((Brave)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!((Brave)this.entity).hasLineOfSight((Entity)target)) {
            return false;
        }
        return !((Brave)this.entity).mustRetreat(target.position());
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((Brave)this.entity).jumpingAnim.start();
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (((Brave)this.entity).getTarget() != null) {
            ((Brave)this.entity).getLookControl().setLookAt((Entity)((Brave)this.entity).getTarget(), 180.0f, 180.0f);
        }
        LivingEntity target = ((Brave)this.entity).getTarget();
        if (this.timer == 15 && target != null) {
            ((Brave)this.entity).playSound((SoundEvent)ACSounds.BRAVE_JUMP.get(), 3.0f, 1.0f);
            this.jumpTowards(target);
        }
        if (((Brave)this.entity).onGround() && this.timer >= 30) {
            ((Brave)this.entity).setDeltaMovement(((Brave)this.entity).getDeltaMovement().multiply((double)0.1f, 1.0, (double)0.1f));
            this.applyLandingDamage();
            return false;
        }
        return this.timer < 80;
    }

    @Override
    public void onStop() {
        ((Brave)this.entity).setDiscardFriction(false);
        ((Brave)this.entity).jumpingAnim.stop();
    }

    private void jumpTowards(LivingEntity target) {
        float range = 0.6f * (float)((Brave)this.entity).getAttributeValue(Attributes.FOLLOW_RANGE);
        this.jumpVector(target.position(), range, 65).ifPresentOrElse(this::launch, () -> this.launch(this.fallbackJumpVector(target)));
    }

    /** GROID: LongJumpUtil.calculateJumpVectorForAngle is 1.21 only; a plain ballistic solve (0.08 gravity per tick) for a jump at the given angle. */
    private java.util.Optional<Vec3> jumpVector(Vec3 to, float range, int angleDeg) {
        Vec3 from = ((Brave)this.entity).position();
        double dx = to.x - from.x, dz = to.z - from.z, dy = to.y - from.y;
        double d = Math.sqrt(dx * dx + dz * dz);
        double th = Math.toRadians(angleDeg);
        double denom = 2.0 * Math.cos(th) * Math.cos(th) * (d * Math.tan(th) - dy);
        if (d < 1.0E-4 || d > range || denom <= 0.0) {
            return java.util.Optional.empty();
        }
        double v = Math.sqrt(0.08 * d * d / denom);
        double h = v * Math.cos(th);
        return java.util.Optional.of(new Vec3(dx / d * h, v * Math.sin(th), dz / d * h));
    }

    private void launch(Vec3 velocity) {
        if (velocity.lengthSqr() < 1.0E-8) {
            return;
        }
        ((Brave)this.entity).setYRot(((Brave)this.entity).yBodyRot);
        ((Brave)this.entity).setDiscardFriction(true);
        ((Brave)this.entity).setDeltaMovement(velocity);
    }

    private Vec3 fallbackJumpVector(LivingEntity target) {
        Vec3 delta = target.position().subtract(((Brave)this.entity).position());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horizontal < 1.0E-4) {
            return Vec3.ZERO;
        }
        double horizontalSpeed = Mth.clamp((double)(horizontal * (double)0.08f), (double)0.5, (double)1.1f);
        return new Vec3(delta.x / horizontal * horizontalSpeed, 0.75, delta.z / horizontal * horizontalSpeed);
    }

    private void applyLandingDamage() {
        Level level = ((Brave)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Vec3 center = ((Brave)this.entity).position();
        int radius = 4;
        AABB area = AABB.ofSize((Vec3)center, (double)(radius * 2), (double)6.0, (double)(radius * 2));
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((Brave)this.entity).canAttack((LivingEntity)e));
        ((Brave)this.entity).playSound(SoundEvents.GENERIC_EXPLODE, 2.0f, 1.1f);
        ((Brave)this.entity).level().levelEvent(2013, ((Brave)this.entity).getOnPos(), 750);
        for (LivingEntity target : targets) {
            if (!((Brave)this.entity).attackTarget((Entity)target, 1.0f, ACEntity.Operation.MULTIPLY)) continue;
            Vec3 knockback = target.position().subtract(center).normalize().scale(1.8);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }
}

