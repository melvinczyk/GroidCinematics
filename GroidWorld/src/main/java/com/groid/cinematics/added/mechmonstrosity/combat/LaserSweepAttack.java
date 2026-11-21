package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechBeamEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/**
 * GROID: the death laser. The eye cannon charges (a flare swells at the muzzle), locks on, then fires a huge blue beam ({@link MechBeamEntity}) that sweeps across
 * the arena in about 3 seconds, stopping where it hits the ground or a wall, burning everything it crosses.
 */
public final class LaserSweepAttack implements MechAttack {
    private static final int CHARGE = 34, FIRE = 62;
    private final Random rng = new Random();
    private int dir = 1;
    private float lockYaw;
    private double aimDist = 16;
    private MechBeamEntity beam;

    public String name() { return "laser"; }
    public int duration() { return 124; }
    public boolean fits(double dist) { return dist >= 8; }
    public int weight(double dist) { return dist >= 14 ? 10 : 6; }

    public void start(MechMonstrosityEntity boss) {
        boss.getNavigation().stop();
        dir = rng.nextBoolean() ? 1 : -1;
        boss.playAnim(dir > 0 ? "laser" : "laserR");
        if (boss.level() instanceof ServerLevel l) {
            beam = MechBeamEntity.spawn(l, boss, boss.getYRot(), 0);
            beam.damage = 2.5f;
            MechFx.sound(l, boss.position(), SoundEvents.WARDEN_SONIC_CHARGE, 4.0f, 0.8f);
        }
    }

    public void tick(MechMonstrosityEntity boss, int t) {
        if (!(boss.level() instanceof ServerLevel level) || beam == null) return;
        LivingEntity target = boss.getTarget();
        Vec3 eye = MechFx.eye(boss);
        if (t < CHARGE) {
            if (target != null) MechFx.face(boss, target.position(), 7.0f);
            beam.aim(boss.getYRot(), 20);
            if (t % 6 == 0) MechFx.sound(level, eye, SoundEvents.BEACON_AMBIENT, 2.5f, 0.6f + t / 40f);
            if (t == CHARGE - 1) {
                lockYaw = boss.getYRot();
                aimDist = target == null ? 16 : Mth.clamp(boss.distanceTo(target), 12, 34);
            }
        } else if (t < CHARGE + FIRE) {
            if (t == CHARGE) {
                beam.fire();
                MechFx.sound(level, boss.position(), SoundEvents.WARDEN_SONIC_BOOM, 5.0f, 0.7f);
                MechFx.sound(level, boss.position(), SoundEvents.GENERIC_EXPLODE, 2.5f, 0.5f);
            }
            double f = (t - CHARGE) / (double) FIRE;
            double ease = f * f * (3 - 2 * f);
            float yaw = lockYaw + (float) (dir * (-48 + 96 * ease));
            double pitch = Math.toDegrees(Math.atan2(eye.y - (boss.getY() + 0.2), aimDist));
            beam.aim(yaw, (float) pitch);
            if (t % 6 == 0) MechFx.sound(level, eye, SoundEvents.BEACON_AMBIENT, 4.0f, 1.9f);
            if (t % 4 == 0) MechFx.sound(level, beam.end(beam.length()), SoundEvents.FIRECHARGE_USE, 2.0f, 0.6f);
        } else {
            if (t == CHARGE + FIRE) {
                beam.fade();
                MechFx.sound(level, boss.position(), SoundEvents.BEACON_DEACTIVATE, 4.0f, 1.2f);
            }
            MechFx.particle(level, ParticleTypes.LARGE_SMOKE, eye, 2, 0.4, 0.03);
        }
    }

    public void end(MechMonstrosityEntity boss) {
        if (beam != null && beam.isAlive()) beam.fade();
        beam = null;
    }
}
