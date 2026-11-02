package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA03Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** GROID: the back rods swing up as launch tubes and fire a salvo of homing missiles (the boss's own MBA-03) in a rolling volley. */
public final class MissileSalvoAttack implements MechAttack {
    private static final double[][] PODS = {{-1.9, 5.3, -1.1}, {1.9, 5.3, -1.1}, {-1.1, 6.0, -1.1}, {1.1, 6.0, -1.1}};
    private final Random rng = new Random();
    private int fired;

    public String name() { return "salvo"; }
    public int duration() { return 104; }
    public boolean fits(double dist) { return dist >= 8; }
    public int weight(double dist) { return dist >= 12 ? 9 : 5; }

    public void start(MechMonstrosityEntity boss) {
        boss.getNavigation().stop();
        boss.playAnim("salvo");
        fired = 0;
        if (boss.level() instanceof ServerLevel l) MechFx.sound(l, boss.position(), SoundEvents.PISTON_EXTEND, 3.0f, 0.7f);
    }

    public void tick(MechMonstrosityEntity boss, int t) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        LivingEntity target = boss.getTarget();
        if (target != null && t < 70) MechFx.face(boss, target.position(), 4.0f);
        if (t >= 28 && t < 72 && t % 4 == 0 && target != null) {
            double[] p = PODS[fired % PODS.length];
            Vec3 pod = MechFx.at(boss, p[0], p[1], p[2]);
            MBA03Entity m = new MBA03Entity(MechmonstrosityModEntities.MBA_03.get(), level);
            m.setOwner(boss);
            m.setPos(pod);
            m.setBaseDamage(5.0);
            m.pickup = AbstractArrow.Pickup.DISALLOWED;
            m.shoot(rng.nextGaussian() * 0.25, 1.0, rng.nextGaussian() * 0.25, 0.9f, 6.0f);
            m.getPersistentData().putInt("MECHHOME", target.getId());
            level.addFreshEntity(m);
            fired++;
            MechFx.particle(level, ParticleTypes.LARGE_SMOKE, pod, 4, 0.25, 0.05);
            MechFx.particle(level, ParticleTypes.FLAME, pod, 3, 0.15, 0.05);
            MechFx.sound(level, pod, SoundEvents.FIREWORK_ROCKET_LAUNCH, 2.0f, 0.7f + rng.nextFloat() * 0.2f);
        }
        if (t >= 72) MechFx.particle(level, ParticleTypes.SMOKE, MechFx.at(boss, 0, 5.8, -1.1), 2, 0.9, 0.02);
    }
}
