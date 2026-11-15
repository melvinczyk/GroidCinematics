package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.fx.Cfx;
import com.groid.cinematics.added.beast.theme.ZinogreTheme;
import com.groid.cinematics.added.mhef.BlockProp;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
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
 * GROID 0.256: what Zinogre's moves do beyond their blows (BeastKits has the moves, tools/zinogre_anims.py their clips; docs/beasts/ZINOGRE.md).
 * Every effect is a body or a thing: the ground's own blocks ({@link BlockProp} debris) and lightning (the game's own bolts, which hurt only through
 * {@link ZinogreTheme#bolt}); particles only decorate. Its body travels by {@link BeastKit#push}, timed to its clips at the Unnamed tempo.
 */
public final class ZinogreMoves {
    private ZinogreMoves() {}

    /** Authored seconds to game ticks (its moves play at the Unnamed tempo). */
    private static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / UmCombat.TEMPO));
    }

    private static Vec3 toTarget(Mob mob) {
        LivingEntity t = mob.getTarget();
        Vec3 d = t == null ? BeastBody.forward(mob) : new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ());
        return d.lengthSqr() < 1e-4 ? BeastBody.forward(mob) : d.normalize();
    }

    private static Vec3 zone(Mob mob, String name, double fwd) {
        Vec3 z = BeastKit.zone(mob, name);
        return z != null ? z : mob.position().add(BeastBody.forward(mob).scale(fwd));
    }

    /** The ground's top block at x, z near y (null over a drop or in the air). */
    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    /** A chunk of the real ground at (x, z), flung with {@code vel}. */
    private static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    /** The ground cracked open round {@code c}: n chunks flung out and up from a ring r0..r1. */
    private static void crater(ServerLevel level, Mob mob, Vec3 c, int n, double r0, double r1, double up) {
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = r0 + level.random.nextDouble() * (r1 - r0);
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.12 + level.random.nextDouble() * 0.22);
            fling(level, mob, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, out.add(0, up + level.random.nextDouble() * 0.35, 0), 0.5F + level.random.nextFloat() * 0.45F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 0.55F);
    }

    private static void hurtNear(ServerLevel level, Mob mob, Vec3 c, double r, BeastDamage.Move m, double knock, double up, Set<UUID> once) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator() && !q.isCreative())) {
            if (once != null && !once.add(p.getUUID())) continue;
            if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, m) && (knock > 0 || up > 0)) {
                Vec3 out = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z).normalize();
                p.setDeltaMovement(out.x * knock, up, out.z * knock);
                p.hurtMarked = true;
            }
        }
    }

    /** A bolt on the ground at {@code at}, sparks crawling on the spot first ({@code warn} ticks), hurting within r. */
    private static void bolt(ServerLevel level, Mob mob, Vec3 at, double r, int warn) {
        if (warn <= 0) {
            ZinogreTheme.bolt(level, mob, at, r);
            return;
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 24, r * 0.4, 0.05, r * 0.4, 0.02);
        Cfx.spawn(level, Cfx.Kind.RING, at.add(0, 0.15, 0), 0x9FE8FF, (float) (r * 2), 0);
        BeastKit.later(level, warn, () -> {
            if (mob.isAlive()) ZinogreTheme.bolt(level, mob, at, r);
        });
    }

    // ---------------------------------------------------------------------------------------------------------------- the moves

    /** Paw Slam: the ground cracks under the paw that came down. */
    public static void pawSlam(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 p = zone(mob, "front_right_leg", 4);
        crater(level, mob, p, 9, 0.8, 2.6, 0.45);
    }

    /** Ground Smash: both fore paws come down and the ground bursts round them. */
    public static void smash(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 a = zone(mob, "front_right_leg", 4), b = zone(mob, "front_left_leg", 4);
        crater(level, mob, a.add(b).scale(0.5), 16, 1.0, 4.0, 0.6);
    }

    /** Thunder Flip: carried forward through its somersault (it lands one body length on). */
    public static void flipLaunch(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(0.95), () -> {
            if (mob.isAlive()) BeastKit.push(mob, toTarget(mob).scale(0.42), at(0.7));
        });
    }

    /** ... the tail club comes down: a line of broken ground ahead of it. */
    public static void flipImpact(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 tip = zone(mob, "tail_tip", 5), f = BeastBody.forward(mob);
        for (int i = 0; i < 4; i++) crater(level, mob, tip.add(f.scale(i * 1.4)), 4, 0.2, 1.4, 0.55);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, tip, 30F, 0.8F, 12);
    }

    /** Tail Hammer: the club comes down behind it and breaks the ground. */
    public static void hammer(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        crater(level, mob, zone(mob, "tail_tip", -6), 10, 0.5, 2.8, 0.55);
    }

    /** Back Press: its weight comes down on its back and the ground round it is thrown up. */
    public static void press(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        crater(level, mob, mob.position(), 18, 2.0, 5.0, 0.7);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, mob.position(), 30F, 1.0F, 14);
    }

    /** Thunder Orbs: three thunderbug swarms leave its back and drift at its prey, each breaking into a bolt where its prey was. */
    public static void orbs(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTarget() == null) return;
        Vec3 back = zone(mob, "back", 0).add(0, 1.5, 0);
        LivingEntity t = mob.getTarget();
        for (int i = 0; i < 3; i++) {
            int k = i;
            Vec3 side = new Vec3(-toTarget(mob).z, 0, toTarget(mob).x).scale((i - 1) * 3.0);
            Vec3 end = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(12)).add(side);
            int travel = 18 + i * 4;
            for (int s = 0; s <= travel; s += 2) {
                double f = s / (double) travel;
                Vec3 p = back.lerp(end, f).add(0, Math.sin(f * Math.PI) * 3 + Math.sin(f * 9 + k) * 0.4, 0);
                BeastKit.later(level, s + 1, () -> {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 6, 0.25, 0.25, 0.25, 0.05);
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
                });
            }
            BeastKit.later(level, travel + 2, () -> {
                if (mob.isAlive()) ZinogreTheme.bolt(level, mob, end, 2.2);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.BEEHIVE_WORK, SoundSource.HOSTILE, 2.0F, 1.6F);
    }

    // ---- ultras

    /** Thunderfall Somersault: the spring, carried at its prey through the flip (it comes down on where its prey stood). */
    public static void thunderfallLaunch(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(1.25), () -> {
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            Vec3 d = t == null ? BeastBody.forward(mob).scale(8) : t.position().subtract(mob.position()).multiply(1, 0, 1);
            int n = at(1.2);
            BeastKit.push(mob, d.scale(1.0 / n), n);
            level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 2.5F, 0.6F);
        });
    }

    /** ... the crash: a bolt in its crater, a ring of bolts round it, the ground thrown up. */
    public static void thunderfall(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = zone(mob, "tail_tip", 3);
        ZinogreTheme.bolt(level, mob, c, 3.5);
        crater(level, mob, c, 26, 1.5, 6.0, 0.75);
        hurtNear(level, mob, c, 5.0, BeastDamage.Move.SLAM, 1.8, 0.9, null);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            bolt(level, mob, c.add(Math.cos(a) * 6, 0, Math.sin(a) * 6), 2.4, 6 + i);
        }
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 40F, 1.2F, 18);
    }

    /** Triple Thunder Slam: a bolt and broken ground where each slam lands (this one, and the next two at their own beats). */
    public static void tripleSlam(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] hits = {0.85, 1.6, 2.5};
        String[] paws = {"front_right_leg", "front_left_leg", null};
        for (int i = 0; i < 3; i++) {
            int k = i;
            BeastKit.later(level, i == 0 ? 1 : at(hits[i] - hits[0]), () -> {
                if (!mob.isAlive()) return;
                Vec3 p = paws[k] != null ? zone(mob, paws[k], 4) : zone(mob, "front_right_leg", 4).add(zone(mob, "front_left_leg", 4)).scale(0.5);
                Vec3 f = BeastBody.forward(mob);
                crater(level, mob, p, k == 2 ? 18 : 9, 0.8, k == 2 ? 4.0 : 2.5, 0.55);
                ZinogreTheme.bolt(level, mob, p.add(f.scale(1.5)), k == 2 ? 3.4 : 2.4);
                if (k > 0) hurtNear(level, mob, p, k == 2 ? 3.5 : 2.6, BeastDamage.Move.SLAM, 1.2, 0.6, null);
                if (k < 2) BeastKit.push(mob, toTarget(mob).scale(0.35), 4);   // it marches on into the next
            });
        }
    }

    /** Thunder Storm: lightning walks in on its prey in a closing spiral while it howls; then the great bolt on its prey when it slams. */
    public static void storm(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        int span = at(2.2);
        double a0 = mob.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < 10; i++) {
            int k = i;
            BeastKit.later(level, 2 + i * span / 10, () -> {
                LivingEntity t = mob.getTarget();
                if (t == null || !mob.isAlive()) return;
                double r = 9 - k * 0.8, a = a0 + k * 1.9;
                bolt(level, mob, t.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.4, 8);
            });
        }
        BeastKit.later(level, at(3.7 - 1.0), () -> {
            LivingEntity t = mob.getTarget();
            if (!mob.isAlive()) return;
            Vec3 f = zone(mob, "front_right_leg", 4).add(zone(mob, "front_left_leg", 4)).scale(0.5);
            crater(level, mob, f, 16, 1.0, 4.0, 0.6);
            if (t != null) bolt(level, mob, t.position(), 4.0, 6);
            com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, f, 36F, 1.0F, 14);
        });
    }

    /** Lightning Zigzag: three dashes (diagonals left, right, left of its prey), each blasting whoever it passes and leaving a bolt; then the
     * pouncing slam onto its prey. */
    public static void zigzag(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] dashes = {0.6, 1.3, 2.0};
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            int side = i % 2 == 0 ? -1 : 1;
            int when = Math.max(1, at(dashes[i] - dashes[0]));
            BeastKit.later(level, when, () -> {
                if (!mob.isAlive()) return;
                hit.clear();
                Vec3 to = toTarget(mob);
                Vec3 dir = to.scale(Math.cos(Math.toRadians(40))).add(new Vec3(-to.z, 0, to.x).scale(side * Math.sin(Math.toRadians(40))));
                int n = at(0.3);
                BeastKit.push(mob, dir.scale(1.1), n);
                level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.5F, 1.4F);
                for (int s = 1; s <= n; s++) {
                    BeastKit.later(level, s, () -> {
                        if (!mob.isAlive()) return;
                        Vec3 c = mob.position().add(0, 1.5, 0);
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 12, 1.2, 0.8, 1.2, 0.1);
                        hurtNear(level, mob, mob.position(), 2.8, BeastDamage.Move.CHARGE, 1.4, 0.5, hit);
                    });
                }
                BeastKit.later(level, n + 1, () -> {
                    if (mob.isAlive()) bolt(level, mob, mob.position(), 2.6, 0);
                });
            });
        }
        BeastKit.later(level, at(2.9 - 0.6), () -> {   // the pounce at its prey
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            double d = t == null ? 6 : Math.min(14, Math.sqrt(mob.distanceToSqr(t)) - 2.0);
            BeastKit.push(mob, toTarget(mob).scale(Math.max(0.3, d / at(0.45))).add(0, 0.3, 0), at(0.45));
        });
        BeastKit.later(level, at(2.9 + 0.45 - 0.6), () -> {   // ... and its paws come down
            if (!mob.isAlive()) return;
            Vec3 f = zone(mob, "front_right_leg", 4).add(zone(mob, "front_left_leg", 4)).scale(0.5);
            crater(level, mob, f, 14, 1.0, 3.6, 0.6);
            ZinogreTheme.bolt(level, mob, f, 3.0);
            hurtNear(level, mob, f, 3.2, BeastDamage.Move.POUNCE, 1.4, 0.7, null);
        });
    }
}
