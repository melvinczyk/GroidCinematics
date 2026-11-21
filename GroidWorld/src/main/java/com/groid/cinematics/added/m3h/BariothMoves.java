package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.mhef.BlockProp;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.258: what Barioth's moves do beyond their blows (BeastKits has the moves, tools/barioth_anims.py their clips; docs/beasts/BARIOTH.md). Every
 * effect is a body or a real thing: the ground's own blocks flung ({@link BlockProp#debris}), pillars of ice ({@link BlockProp#icePillar}), its
 * own zones swept through its prey. No particle-only attacks.
 */
public final class BariothMoves {
    private BariothMoves() {}

    /** False (owner, 2026-11-15: keep the originals): the mod's own attack, wild-assault and projectile procedures (and its roar's leap) run; the kit only ADDS. */
    public static final boolean OWNS_FIGHT = false;

    /** Authored seconds to game ticks (moves play at the M3H tempo). */
    private static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / M3hCombat.TEMPO));
    }

    private static Vec3 toTarget(Mob mob) {
        LivingEntity t = mob.getTarget();
        return t == null ? BeastBody.forward(mob) : new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
    }

    private static void faceDir(Mob mob, Vec3 d) {
        float yaw = (float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    private static Vec3 turned(Vec3 d, double deg) {
        double a = Math.toRadians(deg), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(d.x * c - d.z * s, 0, d.x * s + d.z * c);
    }

    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    /** A chunk of the real ground at (x, z) flung with {@code vel}. */
    private static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    private static void burst(ServerLevel level, Mob mob, Vec3 c, int n, double r0, double r1, double up) {
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = r0 + level.random.nextDouble() * (r1 - r0);
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.12 + level.random.nextDouble() * 0.22);
            fling(level, mob, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, out.add(0, up + level.random.nextDouble() * 0.35, 0), 0.5F + level.random.nextFloat() * 0.45F);
        }
    }

    private static void hurtNear(ServerLevel level, Mob mob, Vec3 c, double r, BeastDamage.Move m, double knock, double up) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator())) {
            if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, m) && (knock > 0 || up > 0)) {
                Vec3 out = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z).normalize();
                p.setDeltaMovement(out.x * knock, up, out.z * knock);
                p.hurtMarked = true;
            }
        }
    }

    /** A ring of ice pillars round {@code c}: {@code n} of them at radius {@code r}, rising after {@code delay} ticks. */
    private static void ring(ServerLevel level, Mob mob, Vec3 c, double r, int n, int delay, float size, int stand) {
        double off = level.random.nextDouble() * Math.PI;
        for (int i = 0; i < n; i++) {
            double a = (i + off) * Math.PI * 2 / n;
            Vec3 pt = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BeastKit.later(level, Math.max(1, delay), () -> {
                if (!mob.isAlive()) return;
                BlockPos g = ground(level, pt.x, c.y, pt.z);
                if (g != null) BlockProp.icePillar(level, mob, new Vec3(pt.x, g.getY() + 1, pt.z), size, stand);
            });
        }
    }

    private static void thud(ServerLevel level, Vec3 c, float mag) {
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 28F, mag, 8);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    // ---------------------------------------------------------------------------------------------------------------- ordinary moves

    /** Snow Fling: what its paws dug up is hurled at its prey, a cone of the real ground arcing in. */
    public static void snowFling(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob), side = new Vec3(-dir.z, 0, dir.x);
        LivingEntity t = mob.getTarget();
        double d = t == null ? 8 : Math.min(18, Math.max(3, Math.sqrt(mob.distanceToSqr(t)) - 1));
        Vec3 from = mob.position().add(dir.scale(3.5));
        double v = d / 22.0;   // ~22 ticks in the air at this lift, with the prop's drag
        for (int i = 0; i < 18; i++) {
            double spread = (level.random.nextDouble() - 0.5) * 0.5;
            Vec3 h = dir.scale(v * (0.8 + level.random.nextDouble() * 0.4)).add(side.scale(spread * v));
            fling(level, mob, from.x + side.x * (level.random.nextDouble() - 0.5) * 3, from.z + side.z * (level.random.nextDouble() - 0.5) * 3,
                    h.add(0, 0.62 + level.random.nextDouble() * 0.2, 0), 0.55F + level.random.nextFloat() * 0.5F);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, from.x, mob.getY() + 1.2, from.z, 60, 1.6, 0.8, 1.6, 0.1);
        level.playSound(null, mob.blockPosition(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    /** Rear Crash: it falls on whatever is under it; the ice cracks out from it in a ring of flung ground. */
    public static void rearCrash(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        burst(level, mob, c, 16, 2.5, 5.5, 0.5);
        thud(level, c, 0.8F);
        hurtNear(level, mob, c, 5.0, BeastDamage.Move.SLAM, 1.4, 0.6);
    }

    /** Glacier Line's own run: the ice also throws up the ground where its paws came down. */
    public static void glacierLine(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 f = BeastBody.forward(mob);
        Vec3 c = mob.position().add(f.scale(4.0));
        burst(level, mob, c, 10, 0.5, 2.5, 0.6);
        thud(level, c, 0.7F);
    }

    /** Leap away before the blow (a back-hop). */
    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.75).add(0, 0.35, 0), 5);
    }

    // ---------------------------------------------------------------------------------------------------------------- ultras

    /** Pounces and pins: up and in, at the spot its prey stands. */
    public static void leapIn(Mob mob) {
        LivingEntity t = mob.getTarget();
        double d = t == null ? 8 : Math.min(16, Math.sqrt(mob.distanceToSqr(t)) - 2.5);
        BeastKit.push(mob, toTarget(mob).scale(Math.max(0.4, d / 6)).add(0, 0.55, 0), 6);
    }

    /** Whiteout Pounce: it is gone into a squall; at the end of the glimpses it is above its prey, and it plunges. */
    public static void whiteoutStart(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.SNOWFLAKE, mob.getX(), mob.getY() + 1.5, mob.getZ(), 80, 2.5, 1.2, 2.5, 0.12);
        level.playSound(null, mob.blockPosition(), SoundEvents.POWDER_SNOW_STEP, SoundSource.HOSTILE, 2.0F, 0.5F);
        BeastKit.later(level, at(1.7), () -> {   // unseen, it crosses to its prey: it comes down on the spot it stands on now
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            Vec3 look = toTarget(mob);
            Vec3 land = t.position().subtract(look.scale(2.0));
            BlockPos g = ground(level, land.x, t.getY(), land.z);
            mob.teleportTo(land.x, g == null ? t.getY() : g.getY() + 1.0, land.z);
            faceDir(mob, look);
            level.sendParticles(ParticleTypes.SNOWFLAKE, land.x, land.y + 6, land.z, 70, 3, 2, 3, 0.15);
        });
    }

    /** Whiteout Pounce, the landing: a ring of ice and flung ground, the shock. */
    public static void whiteoutLand(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        thud(level, c, 1.6F);
        burst(level, mob, c, 22, 1.5, 6.0, 0.7);
        ring(level, mob, c, 4.0, 8, 1, 0.8F, 22);
        ring(level, mob, c, 7.0, 12, 6, 0.9F, 22);
        hurtNear(level, mob, c, 6.0, BeastDamage.Move.POUNCE, 1.6, 0.8);
    }

    /** Glacier Roll: three barrel-rolls, each at a new corner of the arena (about 40 degrees off its prey either way), then the finishing slam. */
    public static void glacierRoll(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] start = {0.7, 1.62, 2.54}, turn = {0, 40, -40};
        java.util.Set<java.util.UUID> hit = new java.util.HashSet<>();
        for (int r = 0; r < 3; r++) {
            final double deg = turn[r];
            BeastKit.later(level, at(start[r]), () -> {
                if (!mob.isAlive() || mob.getTarget() == null) return;
                hit.clear();
                Vec3 d = turned(toTarget(mob), deg);
                faceDir(mob, d);
                BeastKit.push(mob, d.scale(0.62), at(0.8));
                for (int k = 0; k < at(0.8); k++) {
                    final int kk = k;
                    BeastKit.later(level, 1 + k, () -> {
                        if (!mob.isAlive()) return;
                        for (String z : new String[] {"body", "hips", "right_arm", "left_arm", "tail"}) {
                            Vec3 b = BeastKit.zone(mob, z);
                            if (b == null) continue;
                            if (kk % 3 == 0) fling(level, mob, b.x, b.z, d.scale(-0.2).add(0, 0.4 + level.random.nextDouble() * 0.3, 0), 0.45F + level.random.nextFloat() * 0.35F);
                            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(b, b).inflate(2.0, 1.6, 2.0), q -> q.isAlive() && !q.isSpectator()))
                                if (hit.add(p.getUUID()) && BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.CHARGE)) {
                                    p.setDeltaMovement(d.x * 1.3, 0.7, d.z * 1.3);
                                    p.hurtMarked = true;
                                }
                        }
                    });
                }
            });
        }
        BeastKit.later(level, at(3.62), () -> {   // the finisher: up onto its fore paws and down
            if (!mob.isAlive()) return;
            Vec3 c = mob.position().add(BeastBody.forward(mob).scale(2.5));
            thud(level, c, 1.0F);
            burst(level, mob, c, 14, 1.0, 4.0, 0.6);
            ring(level, mob, c, 3.0, 6, 1, 0.7F, 18);
            hurtNear(level, mob, c, 4.5, BeastDamage.Move.SLAM, 1.5, 0.7);
        });
    }

    /** Pin and Maul: whoever its paws came down on is pinned under them, raked by its hind claws and bitten, stabbed once, and flung off. */
    public static void pinMaul(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 r = BeastKit.zone(mob, "right_arm"), l = BeastKit.zone(mob, "left_arm");
        if (t == null || r == null || l == null) return;
        Vec3 mid = r.add(l).scale(0.5);
        if (t.position().distanceTo(new Vec3(mid.x, t.getY(), mid.z)) > 3.8) return;
        int hold = at(2.3);
        int[] rakes = {at(0.45), at(0.62), at(0.8), at(0.97), at(1.14), at(1.31)};   // after the land: the hind claws, left and right
        int[] bites = {at(0.35), at(1.55)}, stab = {at(2.27)};
        for (int k = 0; k < hold; k++) {
            int tick = k;
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive() || !t.isAlive()) return;
                Vec3 rr = BeastKit.zone(mob, "right_arm"), ll = BeastKit.zone(mob, "left_arm");
                if (rr == null || ll == null) return;
                Vec3 m = rr.add(ll).scale(0.5);
                BlockPos g = ground(level, m.x, mob.getY(), m.z);
                t.teleportTo(m.x, g == null ? t.getY() : g.getY() + 1.0, m.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                boolean rake = false;
                for (int x : rakes) rake |= x == tick;
                boolean bite = false;
                for (int x : bites) bite |= x == tick;
                if (rake) {
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.CLAW);
                    level.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1, t.getZ(), 6, 0.3, 0.3, 0.3, 0.2);
                }
                if (bite) BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.BITE);
                if (tick == stab[0]) {
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.SPIKE);
                    level.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.8F, 0.5F);
                    thud(level, m, 0.7F);
                }
                if (tick == hold - 1) {   // flung off
                    Vec3 f = BeastBody.forward(mob);
                    t.setDeltaMovement(f.x * 1.6, 0.7, f.z * 1.6);
                    t.hurtMarked = true;
                }
            });
        }
    }

    /** Permafrost Quake: three blows, each with a ring of ice walking out from its paws, each wider than the last. */
    public static void quake(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] when = {1.9, 2.75, 3.85};
        double[] radius = {4.5, 6.5, 9.0};
        int[] pillars = {8, 12, 16};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            BeastKit.later(level, at(when[i]), () -> {
                if (!mob.isAlive()) return;
                Vec3 c = mob.position().add(BeastBody.forward(mob).scale(2.2));
                thud(level, c, 0.9F + 0.4F * k);
                burst(level, mob, c, 12 + 4 * k, 1.0, radius[k], 0.5);
                ring(level, mob, c, radius[k] * 0.6, pillars[k] / 2, 1, 0.8F, 20);
                ring(level, mob, c, radius[k], pillars[k], 5, 0.9F + 0.1F * k, 22);
                hurtNear(level, mob, c, radius[k] + 1.0, BeastDamage.Move.WAVE, 1.3 + 0.2 * k, 0.7);
            });
        }
    }
}
