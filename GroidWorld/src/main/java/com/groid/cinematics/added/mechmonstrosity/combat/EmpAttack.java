package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** GROID: it crouches, overloads, and slams out an EMP ring along the ground: it hurts, throws back and cripples whatever it crosses; jump it. */
public final class EmpAttack implements MechAttack {
    private static final int CHARGE = 30, SPREAD = 26;
    private static final double RADIUS = 17;
    private final Random rng = new Random();
    private final Set<Integer> hit = new HashSet<>();

    public String name() { return "emp"; }
    public int duration() { return 84; }
    public boolean fits(double dist) { return dist <= 18; }
    public int weight(double dist) { return dist <= 10 ? 10 : 4; }

    public void start(MechMonstrosityEntity boss) {
        boss.getNavigation().stop();
        boss.playAnim("emp");
        hit.clear();
        if (boss.level() instanceof ServerLevel l) MechFx.sound(l, boss.position(), SoundEvents.RESPAWN_ANCHOR_CHARGE, 4.0f, 0.6f);
    }

    public void tick(MechMonstrosityEntity boss, int t) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        Vec3 c = boss.position();
        LivingEntity target = boss.getTarget();
        if (t == 0) MechWaveEntity.spawn(level, c, 8f, CHARGE, true);        // the ring that closes in on its feet as it overloads
        if (t < CHARGE) {
            if (target != null) MechFx.face(boss, target.position(), 6.0f);
            if (t % 3 == 0)
                MechArcEntity.spawn(level, MechFx.at(boss, rng.nextBoolean() ? -2.9 : 2.9, 1.3, 0.3), MechFx.at(boss, 0, 3.0 + rng.nextDouble(), 1.0), 0.16f, 3);
        } else if (t == CHARGE) {
            MechFx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 4.0f, 0.7f);
            MechFx.sound(level, c, SoundEvents.LIGHTNING_BOLT_IMPACT, 3.0f, 1.3f);
            MechFx.sound(level, c, SoundEvents.BEACON_DEACTIVATE, 4.0f, 0.8f);
            MechWaveEntity.spawn(level, c, (float) RADIUS, SPREAD, false);
            for (int i = 0; i < 6; i++) MechArcEntity.spawn(level, MechFx.at(boss, 0, 3.0, 0.5), c.add(rng.nextGaussian() * 6, 0.2, rng.nextGaussian() * 6), 0.35f, 5);
        } else if (t == CHARGE + 5) {
            MechWaveEntity.spawn(level, c, (float) RADIUS * 0.78f, SPREAD - 3, false);
        }
        if (t >= CHARGE && t < CHARGE + SPREAD) {
            double r = RADIUS * (t - CHARGE + 1) / SPREAD;
            for (LivingEntity v : MechFx.victimsAround(level, boss, c, r + 1.5)) {
                double d = Math.hypot(v.getX() - c.x, v.getZ() - c.z);
                if (d < r - 1.6 || hit.contains(v.getId()) || v.getY() > boss.getY() + 1.4) continue;
                hit.add(v.getId());
                MechFx.hurt(boss, v, 9.0f);
                Vec3 away = new Vec3(v.getX() - c.x, 0, v.getZ() - c.z).normalize();
                v.setDeltaMovement(away.x * 1.3, 0.55, away.z * 1.3);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1));
                MechFx.particle(level, ParticleTypes.ELECTRIC_SPARK, v.getBoundingBox().getCenter(), 14, 0.5, 0.4);
            }
        }
    }
}
