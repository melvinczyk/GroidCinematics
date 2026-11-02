package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity;
import com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GROID: the back antennas open like a crown and charge (arcs jump between their tips), then it arcs lightning into everyone near, who is chained on to whoever
 * stands next to them, and calls strikes down on marked ground: a ring closes in on the spot (the warning), then a bolt from the sky ({@link MechArcEntity}) lands
 * with a blast ring ({@link MechWaveEntity}).
 */
public final class TeslaAttack implements MechAttack {
    private static final double[][] TIPS = {{-1.7, 5.7, -1.0}, {1.7, 5.7, -1.0}, {-0.8, 6.3, -1.0}, {0.8, 6.3, -1.0}};
    private final Random rng = new Random();
    private final List<double[]> strikes = new ArrayList<>();

    public String name() { return "tesla"; }
    public int duration() { return 124; }
    public boolean fits(double dist) { return dist <= 32; }
    public int weight(double dist) { return dist <= 18 ? 8 : 4; }

    public void start(MechMonstrosityEntity boss) {
        boss.getNavigation().stop();
        boss.playAnim("tesla");
        strikes.clear();
        if (boss.level() instanceof ServerLevel l) MechFx.sound(l, boss.position(), SoundEvents.RESPAWN_ANCHOR_CHARGE, 4.0f, 1.3f);
    }

    private Vec3 tip(MechMonstrosityEntity boss, int i) {
        double[] p = TIPS[i % TIPS.length];
        return MechFx.at(boss, p[0], p[1], p[2]);
    }

    public void tick(MechMonstrosityEntity boss, int t) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        LivingEntity target = boss.getTarget();
        if (target != null && t < 36) MechFx.face(boss, target.position(), 6.0f);
        if (t >= 14 && t < 102 && t % 3 == 0) {
            int a = rng.nextInt(4), b = (a + 1 + rng.nextInt(3)) % 4;
            MechArcEntity.spawn(level, tip(boss, a), tip(boss, b), 0.14f, 3);
        }
        if (t == 20 || t == 36) MechFx.sound(level, boss.position(), SoundEvents.TRIDENT_THUNDER, 1.4f, 1.9f);
        if (t >= 40 && t < 100 && (t - 40) % 14 == 0)                       // a wave of ground strikes round every victim in range
            for (LivingEntity v : MechFx.victimsAround(level, boss, boss.position(), 36))
                for (int i = 0; i < 3; i++) {
                    Vec3 lead = v.position().add(v.getDeltaMovement().scale(14));
                    double[] s = {lead.x + rng.nextGaussian() * 3.2, v.getY(), lead.z + rng.nextGaussian() * 3.2, t + 20};
                    strikes.add(s);
                    MechWaveEntity.spawn(level, new Vec3(s[0], s[1], s[2]), 3.4f, 20, true);
                }
        for (int i = strikes.size() - 1; i >= 0; i--) {
            double[] s = strikes.get(i);
            if (t < s[3]) continue;
            strikes.remove(i);
            Vec3 p = new Vec3(s[0], s[1], s[2]);
            MechArcEntity.spawn(level, p.add(rng.nextGaussian() * 3, 48, rng.nextGaussian() * 3), p, 1.0f, 9);
            MechWaveEntity.spawn(level, p, 4.6f, 9, false);
            MechFx.sound(level, p, SoundEvents.LIGHTNING_BOLT_THUNDER, 3.0f, 1.3f);
            MechFx.sound(level, p, SoundEvents.LIGHTNING_BOLT_IMPACT, 3.0f, 1.2f);
            for (LivingEntity v : MechFx.victimsAround(level, boss, p, 3.5)) {
                MechFx.hurt(boss, v, 11.0f);
                v.setDeltaMovement(v.getDeltaMovement().add(0, 0.5, 0));
                v.hurtMarked = true;
            }
        }
        if (t >= 44 && t < 100 && t % 8 == 0)                                // arcs from the antennas into everyone near, jumping on to whoever stands by them
            for (LivingEntity v : MechFx.victimsAround(level, boss, boss.position(), 20)) {
                Vec3 chest = v.getBoundingBox().getCenter();
                MechArcEntity.spawn(level, tip(boss, rng.nextInt(4)), chest, 0.3f, 5);
                MechFx.hurt(boss, v, 4.0f);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 0));
                for (LivingEntity n : MechFx.victimsAround(level, boss, v.position(), 6.0))
                    if (n != v) {
                        MechArcEntity.spawn(level, chest, n.getBoundingBox().getCenter(), 0.2f, 4);
                        MechFx.hurt(boss, n, 3.0f);
                    }
                MechFx.sound(level, v.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7f, 2.0f);
            }
    }
}
