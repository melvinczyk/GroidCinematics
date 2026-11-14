package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Shriekwing (Ancient Keep flyer): a sculk-grown keep bat. It hangs from the ceiling, still, until you pass under it or strike it; then it
 * drops on you. Its shriek (the lit throat swells first) hastens every foe near it and marks you glowing and in darkness for a few seconds.
 * Answer: shoot it while it hangs, or kill it before it shrieks.
 */
public class Shriekwing extends Kin {
    private static final EntityDataAccessor<Boolean> HANGING = SynchedEntityData.defineId(Shriekwing.class, EntityDataSerializers.BOOLEAN);
    private boolean perched;

    public Shriekwing(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl(this, 20, true);
        setNoGravity(true);
        move("dive", "dive", 16, 30, 0, 9, 6, false, e -> true, (tg, t) -> {
            if (tg == null) return;
            if (t < 6) {
                track(tg);
                setDeltaMovement(getDeltaMovement().scale(0.5).add(0, 0.04, 0));
            }
            if (t == 6) {
                Vec3 to = lead(tg, 4).subtract(position()).normalize().scale(0.95);
                setDeltaMovement(to);
                hasImpulse = true;
                play(SoundEvents.PHANTOM_SWOOP, 1.0f, 1.3f);
            }
            if (t >= 7 && t <= 11 && distanceTo(tg) < 1.9) {
                strike(tg, dmg(), 0.4);
                stopMove();
            }
        });
        move("shriek", "shriek", 12, 220, 0, 16, 4, true, e -> true, (tg, t) -> {
            if (t == 1) play(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.6f, 1.25f);
            if (t == 6) {
                particles(ParticleTypes.SONIC_BOOM, position().add(0, 0.4, 0), 1, 0, 0);
                for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(12), m -> m != this && friend(m)))
                    m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0));
                if (tg != null && distanceTo(tg) < 16) {
                    tg.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    tg.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.6).add(Attributes.FOLLOW_RANGE, 28);
    }

    public boolean hanging() {
        return entityData.get(HANGING);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation n = new FlyingPathNavigation(this, level);
        n.setCanOpenDoors(false);
        n.setCanFloat(true);
        return n;
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !perched) {
            perched = true;
            perch();
        }
        if (!level().isClientSide && hanging()) {
            setDeltaMovement(Vec3.ZERO);
            LivingEntity tg = getTarget();
            if (tg != null && Math.abs(tg.getX() - getX()) < 5 && Math.abs(tg.getZ() - getZ()) < 5 && tg.getY() < getY()) wake();
        }
        super.tick();
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (hanging()) return;
        Vec3 to = target.position().add(0, 2.5, 0);
        getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.0);
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        return hanging();
    }

    /** Up to the ceiling above it, if there is one within six blocks: there it hangs. */
    private void perch() {
        BlockPos p = blockPosition();
        for (int i = 1; i <= 6; i++) {
            if (!level().getBlockState(p.above(i)).isAir()) {
                setPos(getX(), p.getY() + i - getBbHeight(), getZ());
                entityData.set(HANGING, true);
                return;
            }
        }
    }

    private void wake() {
        entityData.set(HANGING, false);
        play(SoundEvents.BAT_TAKEOFF, 1.2f, 0.7f);
        if (getTarget() != null) start("dive", getTarget());
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && hanging()) wake();
        return hit;
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HANGING, false);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (hanging()) return raw("idle_hang");
        return raw(getTarget() != null ? "fly_angry" : "fly");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }
}
