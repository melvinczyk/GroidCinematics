package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.added.m3h.M3hFx.at;
import static com.groid.cinematics.added.m3h.M3hFx.burst;
import static com.groid.cinematics.added.m3h.M3hFx.faceDir;
import static com.groid.cinematics.added.m3h.M3hFx.fling;
import static com.groid.cinematics.added.m3h.M3hFx.ground;
import static com.groid.cinematics.added.m3h.M3hFx.hurtNear;
import static com.groid.cinematics.added.m3h.M3hFx.thud;
import static com.groid.cinematics.added.m3h.M3hFx.toTarget;

/**
 * GROID 0.259: what Arzuros's moves do beyond their blows (BeastKits has the moves, tools/arzuros_anims.py their clips; docs/beasts/ARZUROS.md).
 * A bear: its blows are its paws and weight; the rest is the ground it tears up (real blocks), never a particle-only attack.
 */
public final class ArzurosMoves {
    private ArzurosMoves() {}

    /** False (owner, 2026-11-15: "keep the originals for every single one"): the mod's own attack and wild-assault procedures keep running; the kit only ADDS. */
    public static final boolean OWNS_FIGHT = false;

    /** Rock Heave: it tears a boulder out of the ground and hurls it: a clump of real ground flung on an arc at its prey. */
    public static void rockHeave(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob), side = new Vec3(-dir.z, 0, dir.x);
        LivingEntity t = mob.getTarget();
        double d = t == null ? 9 : Math.min(20, Math.max(4, Math.sqrt(mob.distanceToSqr(t)) - 1));
        Vec3 from = mob.position().add(dir.scale(3.2));
        double v = d / 22.0;
        for (int i = 0; i < 9; i++) {
            double spread = (level.random.nextDouble() - 0.5) * 0.25;
            Vec3 h = dir.scale(v * (0.9 + level.random.nextDouble() * 0.2)).add(side.scale(spread * v));
            fling(level, mob, from.x + side.x * (level.random.nextDouble() - 0.5), from.z + side.z * (level.random.nextDouble() - 0.5),
                    h.add(0, 0.66 + level.random.nextDouble() * 0.1, 0), 1.0F + level.random.nextFloat() * 0.7F);
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** Stomp: both fists land on whatever is under its chest; the ground breaks out round it. */
    public static void stomp(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.6));
        burst(level, mob, c, 12, 1.5, 4.0, 0.45);
        thud(level, c, 0.7F);
        hurtNear(level, mob, c, 3.8, BeastDamage.Move.SLAM, 1.2, 0.5);
    }

    /** Leap Slam's landing, and Bruiser Rush's: the weight comes down; the ground throws itself outward. */
    public static void land(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position().add(BeastBody.forward(mob).scale(1.5));
        burst(level, mob, c, 14, 1.0, 4.5, 0.5);
        thud(level, c, 0.8F);
        hurtNear(level, mob, c, 4.0, BeastDamage.Move.POUNCE, 1.3, 0.6);
    }

    public static void leapIn(Mob mob) {
        LivingEntity t = mob.getTarget();
        double d = t == null ? 8 : Math.min(16, Math.sqrt(mob.distanceToSqr(t)) - 2.5);
        BeastKit.push(mob, toTarget(mob).scale(Math.max(0.4, d / 6)).add(0, 0.55, 0), 6);
    }

    /** Ground Pound: two hammer blows, each a ring of flung ground walking outward, the second wider; the whole arena shakes. */
    public static void groundPound(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {1.3, 2.0};
        double[] radius = {5.0, 8.5};
        for (int i = 0; i < 2; i++) {
            final int k = i;
            BeastKit.later(level, at(when[i]), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = mob.position().add(BeastBody.forward(mob).scale(2.0));
                thud(level, c, 1.1F + 0.5F * k);
                burst(level, mob, c, 18 + 8 * k, 1.0, radius[k], 0.55);
                burst(level, mob, c, 10 + 6 * k, radius[k] * 0.4, radius[k] * 0.7, 0.8);
                hurtNear(level, mob, c, radius[k] + 1.0, BeastDamage.Move.WAVE, 1.4 + 0.3 * k, 0.7);
            });
        }
    }

    /** Bear Hug: whoever is in its arms when they close is held, squeezed three times, and thrown over its shoulder. */
    public static void bearHug(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        Vec3 f0 = BeastKit.zone(mob, "right_arm"), g0 = BeastKit.zone(mob, "left_arm");
        if (f0 == null || g0 == null) return;
        Vec3 mid0 = f0.add(g0).scale(0.5);
        if (t.position().distanceTo(new Vec3(mid0.x, t.getY(), mid0.z)) > 4.2) return;
        int hold = at(1.7);
        int[] squeeze = {at(0.35), at(0.8), at(1.25)};
        for (int k = 0; k < hold; k++) {
            int tick = k;
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive() || !t.isAlive()) return;
                Vec3 r = BeastKit.zone(mob, "right_arm"), l = BeastKit.zone(mob, "left_arm");
                if (r == null || l == null) return;
                Vec3 m = r.add(l).scale(0.5);
                t.teleportTo(m.x, t.getY(), m.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                for (int x : squeeze)
                    if (x == tick) {
                        BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.CLAW);
                        level.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.6F, 0.5F);
                    }
                if (tick == hold - 1) {
                    Vec3 f = BeastBody.forward(mob);
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.SLAM);
                    t.setDeltaMovement(-f.x * 1.5, 0.8, -f.z * 1.5);
                    t.hurtMarked = true;
                    thud(level, t.position(), 0.8F);
                }
            });
        }
    }

    /** Wild Assault: it is gone over the arena; at the end of the glimpses it is above its prey, and it drops. */
    public static void wildStart(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 1.5, mob.getZ(), 30, 1.5, 1.0, 1.5, 0.05);
        BeastKit.later(level, at(3.3), () -> {
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            Vec3 look = toTarget(mob);
            Vec3 land = t.position().subtract(look.scale(2.0));
            BlockPos g = ground(level, land.x, t.getY(), land.z);
            mob.teleportTo(land.x, g == null ? t.getY() : g.getY() + 1.0, land.z);
            faceDir(mob, look);
        });
    }

    public static void wildLand(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        thud(level, c, 1.6F);
        burst(level, mob, c, 26, 1.5, 7.0, 0.7);
        hurtNear(level, mob, c, 6.5, BeastDamage.Move.POUNCE, 1.7, 0.8);
    }

    /** Rock Juggler: three punches, right, left, right, each flinging a lump of the real ground out of the fist along a lead on its prey. */
    public static void juggle(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.0, 0.42, 0.84};   // from the first punch (this runs at its impact)
        String[] hand = {"right_arm", "left_arm", "right_arm"};
        for (int i = 0; i < 3; i++) {
            final String h = hand[i];
            BeastKit.later(level, i == 0 ? 1 : at(when[i]), () -> {
                LivingEntity t = mob.getTarget();
                if (t == null || !mob.isAlive()) return;
                Vec3 fist = BeastKit.zone(mob, h);
                if (fist == null) return;
                Vec3 to = t.position().add(t.getDeltaMovement().scale(10)).add(0, 0.8, 0).subtract(fist);
                Vec3 v = new Vec3(to.x / 14.0, 0.28 + to.y / 14.0, to.z / 14.0);
                BlockPos g = ground(level, fist.x, mob.getY(), fist.z);
                net.minecraft.world.level.block.state.BlockState st = g == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : level.getBlockState(g);
                com.groid.cinematics.added.mhef.BlockProp.debris(level, mob, st, fist, v, 1.3F);
                thud(level, fist, 0.35F);
            });
        }
    }

    /** Rubble Cyclone: three rings of rubble thrown out of the spin, each wider, each hurting what it reaches. */
    public static void cyclone(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {0.2, 0.8, 1.4};
        double[] radius = {3.8, 5.6, 7.6};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, at(when[i]), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = mob.position();
                thud(level, c, 0.9F + 0.3F * k);
                burst(level, mob, c, 16 + 6 * k, 1.2, radius[k], 0.45);
                hurtNear(level, mob, c, radius[k], BeastDamage.Move.WAVE, 0.8, 0.5);
            });
        }
    }

    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.75).add(0, 0.35, 0), 5);
    }
}
