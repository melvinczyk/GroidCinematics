package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Hazmat Trooper (Toxic Caves ranged): a containment trooper with a ray rifle. It shoulders the rifle and a thin green sight line runs
 * from the emitter to you, sliding after you as you move (slower than you can run). After a second and a half the line brightens and the
 * beam fires down it: everything on the line is burned and poisoned. Answer: sidestep as the line brightens, or break its line of sight.
 * It keeps its distance and backs off when you close in.
 */
public class HazmatTrooper extends Kin {
    private static final double RANGE = 18;
    private static final DustParticleOptions SIGHT = new DustParticleOptions(new Vector3f(0.55f, 0.95f, 0.3f), 0.6f);
    private static final DustParticleOptions BEAM = new DustParticleOptions(new Vector3f(0.75f, 1f, 0.45f), 1.6f);
    private Vec3 aim;

    public HazmatTrooper(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("beam", "aim", 46, 50, 3, 16, 10, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (tg == null) return;
            Vec3 want = tg.position().add(0, tg.getBbHeight() * 0.55, 0);
            if (t == 0) {
                aim = want;
                sound(SoundEvents.BEACON_POWER_SELECT, 0.8f, 1.6f);
            }
            if (t < 30) {
                Vec3 d = want.subtract(aim);
                aim = aim.add(d.length() > 0.22 ? d.normalize().scale(0.22) : d);           // the sight slides after you, slower than a run
                turnTowards(aim, 12);
            }
            Vec3 from = muzzle(), end = endOf(from, aim);
            if (t < 30 && t % 2 == 0) line(SIGHT, from, end, 0.5);
            if (t >= 30 && t < 36) {
                line(BEAM, from, end, 0.6);
                if (t == 30) sound(SoundEvents.BEACON_ACTIVATE, 1.2f, 2.0f);
            }
            if (t == 36) fire(from, end);
        });
        move("fire", "fire", 10, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 24);
    }

    private Vec3 muzzle() {
        Vec3 f = facing();
        Vec3 side = new Vec3(f.z, 0, -f.x);
        return position().add(0, 1.35, 0).add(f.scale(0.9)).add(side.scale(0.35));
    }

    /** Where the line from the muzzle through the aim point stops: its range, or the first block. */
    private Vec3 endOf(Vec3 from, Vec3 through) {
        Vec3 dir = through.subtract(from);
        if (dir.lengthSqr() < 1e-4) dir = facing();
        Vec3 to = from.add(dir.normalize().scale(RANGE));
        var hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    private void fire(Vec3 from, Vec3 end) {
        start("fire", getTarget());
        sound(SoundEvents.FIRECHARGE_USE, 1.4f, 1.6f);
        particles(ParticleTypes.FLASH, from, 1, 0, 0);
        Vec3 ab = end.subtract(from);
        double len2 = Math.max(1e-4, ab.lengthSqr());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(1.0), e -> e != this && e.isAlive() && !friend(e))) {
            Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
            double k = Math.max(0, Math.min(1, c.subtract(from).dot(ab) / len2));
            Vec3 near = from.add(ab.scale(k));
            if (near.distanceTo(c) > e.getBbWidth() * 0.5 + 0.45 + e.getBbHeight() * 0.35) continue;
            if (e.hurt(damageSources().mobAttack(this), dmg())) {
                e.setSecondsOnFire(2);
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            }
        }
        particles(ParticleTypes.HAPPY_VILLAGER, end, 10, 0.3, 0.05);
    }

    @Override
    protected double preferredRange() {
        return 10;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 5) {
            Vec3 away = position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4);
            getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.1);
            return;
        }
        super.approach(target, dist);
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }
}
