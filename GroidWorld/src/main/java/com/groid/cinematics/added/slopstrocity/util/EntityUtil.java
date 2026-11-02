package com.groid.cinematics.added.slopstrocity.util;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableMonster;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class EntityUtil {
    private static final double MOUTH_FORWARD_FRACTION = 0.5;
    private static final double MOUTH_HEIGHT_FRACTION = 0.66;

    private EntityUtil() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static <E extends Entity> List<E> getEntitiesAround(Entity user, Class<E> entityClass, double dX, double dY, double dZ, double radius) {
        Predicate<Entity> distPredicate = living -> living != user && (user.getTeam() != null && living.getTeam() != null ? !living.getTeam().equals(user.getTeam()) : living.isAlive()) && living.getClass() != user.getClass() && (double)user.distanceTo(living) <= radius + (double)(living.getBbWidth() / 2.0f);
        return new ObjectArrayList((Collection)user.level().getEntitiesOfClass(entityClass, user.getBoundingBox().inflate(dX, dY, dZ), distPredicate));
    }

    public static <E extends Entity> List<E> getEntitiesAroundNoPredicate(LivingEntity user, Class<E> entityClass, double dX, double dY, double dZ) {
        return new ObjectArrayList((Collection)user.level().getEntitiesOfClass(entityClass, user.getBoundingBox().inflate(dX, dY, dZ)));
    }

    public static <E extends Entity> List<E> getEntitiesAround(Entity user, Class<E> entityClass, double dX, double dY, double dZ, Predicate<E> detectionConditions) {
        return new ObjectArrayList((Collection)user.level().getEntitiesOfClass(entityClass, user.getBoundingBox().inflate(dX, dY, dZ), detectionConditions));
    }

    public static List<LivingEntity> getAllEntitiesAround(Entity user, double dX, double dY, double dZ, double radius) {
        return EntityUtil.getEntitiesAround(user, LivingEntity.class, dX, dY, dZ, radius);
    }

    public static void shoot(Entity target, double xMovement, double yMovement, double zMovement, float velocity, float inaccuracy) {
        Vec3 movementVec = new Vec3(xMovement, yMovement, zMovement).normalize().add(target.level().getRandom().triangle(0.0, 0.0172275 * (double)inaccuracy), target.level().getRandom().triangle(0.0, 0.0172275 * (double)inaccuracy), target.level().getRandom().triangle(0.0, 0.0172275 * (double)inaccuracy)).scale((double)velocity);
        target.setDeltaMovement(movementVec);
        double horizontalMovement = movementVec.horizontalDistance();
        target.setYRot((float)(Mth.atan2((double)movementVec.z, (double)movementVec.x) * 57.29577951308232));
        target.setXRot((float)(Mth.atan2((double)movementVec.y, (double)horizontalMovement) * 57.29577951308232));
        target.yRotO = target.getYRot();
        target.xRotO = target.getXRot();
    }

    public static void launch(Entity owner, Vec3 targetPos, double initialYOffset, double yMovementMultiplier, double horizontalOvershoot, double velocity, double inaccuracy) {
        EntityUtil.launch(owner, targetPos, 0.5, initialYOffset, 0.0, yMovementMultiplier, horizontalOvershoot, velocity, inaccuracy);
    }

    public static void launch(Entity owner, Vec3 targetPos, double initialXOffset, double initialYOffset, double initialZOffset, double yMovementMultiplier, double horizontalOvershoot, double velocity, double inaccuracy) {
        float f;
        Vec3 vec3 = new Vec3(initialXOffset, initialYOffset, initialZOffset);
        if (owner instanceof LivingEntity) {
            LivingEntity livingOwner = (LivingEntity)owner;
            f = -livingOwner.yBodyRot;
        } else {
            f = -owner.getYRot() * ((float)Math.PI / 180) - 1.5707964f;
        }
        Vec3 initialOffsetPos = vec3.yRot(f);
        Vec3 initialPos = owner.position().add(initialOffsetPos.x, initialOffsetPos.y, initialOffsetPos.z);
        Vec3 overshootPos = horizontalOvershoot == 0.0 ? targetPos : targetPos.add(targetPos.subtract(owner.position()).normalize().scale(horizontalOvershoot));
        double xDelta = overshootPos.x - initialPos.x;
        double yDelta = overshootPos.y - initialPos.y;
        double zDelta = overshootPos.z - initialPos.z;
        double horizontalDelta = Math.sqrt(xDelta * xDelta + zDelta * zDelta);
        owner.moveTo(initialPos);
        EntityUtil.shoot(owner, xDelta * Math.max(horizontalOvershoot, 1.0), yDelta + horizontalDelta * yMovementMultiplier, zDelta * Math.max(horizontalOvershoot, 1.0), (float)velocity, (float)inaccuracy);
    }

    public static Vec3 getMouthPos(LivingEntity spitter) {
        double yRotRad = spitter.yBodyRot * ((float)Math.PI / 180);
        Vec3 forward = new Vec3((double)(-Mth.sin((float)((float)yRotRad))), 0.0, (double)Mth.cos((float)((float)yRotRad)));
        return spitter.position().add(forward.scale((double)spitter.getBbWidth() * 0.5)).add(0.0, (double)spitter.getBbHeight() * 0.66, 0.0);
    }

    public static void spitVolley(LivingEntity spitter, int projectileCount, double volleyArc, double volleyRadius, double volleyLift, double yMovementMultiplier, double velocity, double inaccuracy, Function<Vec3, Entity> projectileFactory) {
        if (spitter.level().isClientSide()) {
            return;
        }
        Vec3 launchPos = EntityUtil.getMouthPos(spitter);
        int clampedCount = Mth.clamp((int)projectileCount, (int)1, (int)32);
        float clampedArc = Mth.clamp((float)((float)volleyArc), (float)0.0f, (float)360.0f);
        for (int i = 0; i < clampedCount; ++i) {
            float projectileYaw = clampedCount > 1 ? spitter.yBodyRot + ((float)i / ((float)clampedCount - 1.0f) - 0.5f) * clampedArc : spitter.yBodyRot;
            double projectileYawRadians = projectileYaw * ((float)Math.PI / 180);
            Vec3 aimPos = launchPos.add((double)(-Mth.sin((float)((float)projectileYawRadians))) * volleyRadius, volleyLift, (double)Mth.cos((float)((float)projectileYawRadians)) * volleyRadius);
            EntityUtil.spit(spitter, launchPos, aimPos, yMovementMultiplier, velocity, inaccuracy, projectileFactory);
        }
    }

    public static void spit(LivingEntity spitter, double volleyRadius, double volleyLift, double yMovementMultiplier, double velocity, double inaccuracy, Function<Vec3, Entity> projectileFactory) {
        EntityUtil.spitVolley(spitter, 1, 0.0, volleyRadius, volleyLift, yMovementMultiplier, velocity, inaccuracy, projectileFactory);
    }

    public static void spit(LivingEntity spitter, Vec3 mouthPos, Vec3 aimPos, double yMovementMultiplier, double velocity, double inaccuracy, Function<Vec3, Entity> projectileFactory) {
        Entity potentialProjectile = projectileFactory.apply(mouthPos);
        if (potentialProjectile == null) {
            return;
        }
        double dx = aimPos.x - mouthPos.x;
        double dy = aimPos.y - mouthPos.y;
        double dz = aimPos.z - mouthPos.z;
        double horizontalDelta = Math.sqrt(dx * dx + dz * dz);
        EntityUtil.shoot(potentialProjectile, dx, dy + horizontalDelta * yMovementMultiplier, dz, (float)velocity, (float)inaccuracy);
        spitter.level().addFreshEntity(potentialProjectile);
    }

    public static double getMeleeAttackReachSqr(Mob attackingMob, Entity targetEntity) {
        double d;
        if (attackingMob instanceof AnimatableMonster) {
            AnimatableMonster attackingAnimatableMonster = (AnimatableMonster)attackingMob;
            d = attackingAnimatableMonster.getMeleeAttackReachSqr(targetEntity);
        } else {
            d = attackingMob.getBbWidth() * 2.0f * attackingMob.getBbWidth() * 2.0f + targetEntity.getBbWidth();
        }
        return d;
    }
}

