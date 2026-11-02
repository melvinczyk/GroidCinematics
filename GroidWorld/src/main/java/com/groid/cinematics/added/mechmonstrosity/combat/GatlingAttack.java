package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechBulletEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** GROID: two gatling guns unfold from the forearms, the barrels spin up, and a stream of real bullets ({@link MechBulletEntity}) is sprayed at the target, led and tracked. */
public final class GatlingAttack implements MechAttack {
    private static final int FIRE_START = 30, FIRE_END = 96;
    private static final double SPEED = 2.8;
    private final Random rng = new Random();
    private int shots;

    public String name() { return "gatling"; }
    public int duration() { return 112; }
    public boolean fits(double dist) { return dist >= 5; }
    public int weight(double dist) { return dist >= 9 ? 10 : 5; }

    public void start(MechMonstrosityEntity boss) {
        boss.getNavigation().stop();
        boss.playAnim("gatling");
        shots = 0;
        if (boss.level() instanceof ServerLevel l) MechFx.sound(l, boss.position(), SoundEvents.PISTON_EXTEND, 3.0f, 0.5f);
    }

    /** Where the muzzle of the left (0) or right (1) gun is with the arms raised: the shoulder plus the arm and the gun along the raised arm (model units, scaled to blocks). */
    static Vec3 muzzle(MechMonstrosityEntity boss, int side) {
        double k = 2.1 / 16.0;
        double sx = side == 0 ? -22.4 : 18.1, sz = side == 0 ? 0.1 : -1.1;
        double dx = side == 0 ? -0.17 : 0.17;
        double len = 46.6;
        double mx = sx + len * dx, my = 34.6 + len * -0.30, mz = sz + len * -0.94;
        return MechFx.at(boss, mx * k, my * k, -mz * k);
    }

    public void tick(MechMonstrosityEntity boss, int t) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        LivingEntity target = boss.getTarget();
        if (target != null && t < FIRE_END) MechFx.face(boss, target.position(), t < FIRE_START ? 8.0f : 3.2f);
        if (t < FIRE_START) {
            if (t % 4 == 0) MechFx.sound(level, boss.position(), SoundEvents.PISTON_CONTRACT, 1.5f, 0.6f + t / 30.0f);
            return;
        }
        if (t >= FIRE_END) {
            if (t % 3 == 0) for (int s = 0; s < 2; s++) MechFx.particle(level, ParticleTypes.LARGE_SMOKE, muzzle(boss, s), 1, 0.2, 0.02);
            return;
        }
        if (target == null || t % 2 != 0) return;
        int gun = shots++ % 2;
        Vec3 from = muzzle(boss, gun);
        Vec3 aim = target.getBoundingBox().getCenter().add(target.getDeltaMovement().scale(from.distanceTo(target.position()) / SPEED * 0.8));
        Vec3 d = aim.subtract(from).normalize().add(rng.nextGaussian() * 0.022, rng.nextGaussian() * 0.022, rng.nextGaussian() * 0.022);
        MechBulletEntity.fire(level, boss, from, d, SPEED, 3.0f);
        MechFx.sound(level, from, SoundEvents.DISPENSER_LAUNCH, 1.2f, 1.6f + rng.nextFloat() * 0.3f);
        if (shots % 3 == 0) MechFx.sound(level, from, SoundEvents.IRON_GOLEM_ATTACK, 0.5f, 1.9f);
    }
}
