package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Crucible Guardian (Dwemer Ruin elite): a Spider Guardian carrying the forge's crucible. It rears and tips it: a cone of molten brass
 * pours ahead (the floor's outline smokes first) and the floor there burns for five seconds. While the crucible is tipped, strike it (any
 * arrow, or a blow of 5+) and the melt spills on the guardian itself: it burns and reels. Otherwise it fights with its fore-claws and leaps.
 * Answer: step out of the cone, or punish the tip.
 */
public class CrucibleGuardian extends Kin {
    private Vec3 pool;
    private int poolUntil;

    public CrucibleGuardian(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("pour", "pour", 30, 140, 1.5, 7, 7, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t < 17 && t % 3 == 0) cone(ParticleTypes.SMOKE);
            if (t == 6) sound(SoundEvents.LAVA_AMBIENT, 1.4f, 0.8f);
            if (t == 17) {
                sound(SoundEvents.LAVA_POP, 1.6f, 0.6f);
                cone(ParticleTypes.LAVA);
                for (LivingEntity e : foes(position(), 7)) {
                    if (!inCone(e.position())) continue;
                    if (strike(e, dmg() * 0.8f, 0.2)) e.setSecondsOnFire(4);
                }
                pool = position().add(facing().scale(3.5));
                poolUntil = tickCount + 100;
            }
        });
        move("stagger", "stagger", 50, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 5 == 0) particles(ParticleTypes.LAVA, position().add(0, getBbHeight() * 0.9, 0), 1, 0.4, 0);
        });
        move("claw", "attack1", 30, 20, 0, 3.0, 8, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 15) hitArc(3.0, 60, dmg(), 0.6);
        });
        move("leap", "jump_attack", 35, 120, 5, 11, 4, false, e -> true, (tg, t) -> {
            if (t < 8) track(tg);
            if (t == 10) {
                dashTowards(lead(tg, 10).subtract(position()), 0.9);
                setDeltaMovement(getDeltaMovement().add(0, 0.45, 0));
            }
            if (t == 20) {
                sound(SoundEvents.ANVIL_LAND, 1.0f, 0.6f);
                hitAround(position(), 2.6, dmg(), 0.8);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 24);
    }

    private boolean inCone(Vec3 p) {
        Vec3 to = p.subtract(position()).multiply(1, 0, 1);
        return to.length() < 6.5 && to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > Math.cos(Math.toRadians(32));
    }

    private void cone(net.minecraft.core.particles.ParticleOptions p) {
        Vec3 f = facing();
        for (int i = -3; i <= 3; i++) {
            double a = Math.toRadians(i * 10);
            Vec3 d = new Vec3(f.x * Math.cos(a) - f.z * Math.sin(a), 0, f.x * Math.sin(a) + f.z * Math.cos(a));
            for (double r = 1.5; r <= 6; r += 1.5) particles(p, position().add(d.scale(r)).add(0, 0.1, 0), 1, 0.1, 0);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || pool == null) return;
        if (tickCount >= poolUntil) {
            pool = null;
            return;
        }
        if (tickCount % 4 == 0) particles(ParticleTypes.FLAME, pool.add(0, 0.1, 0), 5, 1.2, 0.01);
        if (tickCount % 10 == 0)
            for (LivingEntity e : foes(pool, 2.4))
                if (e.onGround() && e.hurt(damageSources().inFire(), 2)) e.setSecondsOnFire(2);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        int t = moveTick();
        if (!level().isClientSide && "pour".equals(doing()) && t >= 6 && t < 17
                && (src.getDirectEntity() instanceof Projectile || amount >= 5)) {
            sound(SoundEvents.LAVA_POP, 1.6f, 1.2f);
            particles(ParticleTypes.LAVA, position().add(0, getBbHeight(), 0), 12, 0.5, 0);
            setSecondsOnFire(5);
            boolean hit = super.hurt(src, amount);
            super.hurt(damageSources().onFire(), 6);
            stagger(50);
            cool("pour", 100);
            return hit;
        }
        return super.hurt(src, amount);
    }

    @Override
    public boolean fireImmune() {
        return false;
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    @Override
    protected int tint() {
        return 0xF0742A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.LAVA_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.ANVIL_LAND;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ANVIL_DESTROY;
    }
}
