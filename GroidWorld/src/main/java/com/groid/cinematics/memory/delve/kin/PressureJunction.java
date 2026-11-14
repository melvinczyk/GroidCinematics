package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashMap;
import java.util.Map;

/**
 * Pressure Junction (Dwemer Ruin hazard): a woken junction of the steam mains. It never walks. Its pressure builds (it shivers, both mains
 * puff where the jets will go, the gauge hisses), then it blows: scalding jets out of both mains, seven blocks long and knee high, while
 * it turns where it stands, so the jets sweep the room. Jump a jet as it comes round, or stand in close under it. Its plating turns a third
 * of every blow; strike the gauge on its face (a blow of 4+ from in front) while it builds or blows and it bursts its own valves: it stalls
 * and takes x1.5. Too close and it vents a ring of steam at you.
 */
public class PressureJunction extends Kin {
    private static final double JET = 7, HEIGHT = 0.45;
    private final Map<Integer, Integer> scalded = new HashMap<>();
    private int spin = 1;

    public PressureJunction(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("build", "build", 30, 0, 0, 14, 10, true, e -> true, (tg, t) -> {
            if (t == 0) {
                sound(SoundEvents.FIRE_EXTINGUISH, 1.0f, 0.5f);
                spin = random.nextBoolean() ? 1 : -1;
            }
            if (t % 5 == 0) for (Vec3 d : mains()) particles(ParticleTypes.POOF, position().add(0, HEIGHT, 0).add(d.scale(1.0)), 2, 0.05, 0.03);
        }, "blow");
        move("blow", "blow", 100, 70, 0, 99, 0, true, e -> false, (tg, t) -> {
            float yaw = getYRot() + spin * 1.6f;
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
            if (t % 8 == 0) sound(SoundEvents.FIRE_EXTINGUISH, 0.8f, 0.4f + random.nextFloat() * 0.2f);
            Vec3 c = position().add(0, HEIGHT, 0);
            for (Vec3 d : mains()) {
                if (t % 2 == 0) for (double r = 0.9; r <= JET; r += 0.9) particles(ParticleTypes.CLOUD, c.add(d.scale(r)), 1, 0.08, 0.01);
                scald(c, d);
            }
        });
        move("vent", "build", 20, 60, 0, 2.2, 8, true, e -> true, (tg, t) -> {
            if (t < 14) ring(position(), 2.6, t / 14.0);
            if (t == 14) {
                sound(SoundEvents.LAVA_EXTINGUISH, 1.2f, 0.8f);
                particles(ParticleTypes.CLOUD, position().add(0, 0.5, 0), 20, 1.0, 0.1);
                hitAround(position(), 2.6, 3, 1.0);
            }
        });
        move("stall", "stall", 60, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 3 == 0) particles(ParticleTypes.POOF, position().add(0, 1.3, 0), 2, 0.3, 0.05);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 16);
    }

    /** The two mains' directions (out of its sides). */
    private Vec3[] mains() {
        Vec3 f = facing();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        return new Vec3[]{side, side.scale(-1)};
    }

    private void scald(Vec3 c, Vec3 d) {
        for (LivingEntity e : foes(c.add(d.scale(JET / 2)), JET / 2 + 1)) {
            Vec3 to = e.position().subtract(c).multiply(1, 0, 1);
            double along = to.dot(d);
            if (along < 0.8 || along > JET) continue;
            if (to.subtract(d.scale(along)).length() > 0.5 + e.getBbWidth() / 2) continue;
            if (e.getY() > c.y + 0.2 || e.getY() + e.getBbHeight() < c.y - 0.3) continue;   // jumped it
            Integer last = scalded.get(e.getId());
            if (last != null && tickCount - last < 10) continue;
            scalded.put(e.getId(), tickCount);
            if (e.hurt(damageSources().mobAttack(this), 3)) {
                e.push(d.x * 0.6, 0.25, d.z * 0.6);
                e.hurtMarked = true;
            }
        }
    }

    private boolean fromFront(Entity by) {
        if (by == null) return false;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > 0.5;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide) return super.hurt(src, amount);
        if ("stall".equals(doing())) return super.hurt(src, amount * 1.5f);
        String d = doing();
        if (("build".equals(d) || "blow".equals(d)) && amount >= 4 && fromFront(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity())) {
            sound(SoundEvents.GENERIC_EXPLODE, 0.6f, 1.6f);
            particles(ParticleTypes.CLOUD, position().add(0, 0.8, 0), 30, 0.8, 0.15);
            boolean hit = super.hurt(src, amount * 1.5f);
            start("stall", getTarget());
            return hit;
        }
        return super.hurt(src, amount * 0.67f);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    protected int tint() {
        return 0xE8A33A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLASTFURNACE_FIRE_CRACKLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_EXPLODE;
    }
}
