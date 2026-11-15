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

    /** Lightning Orbs (MH): each spin's tail slam flings two thunderbug orbs out to one side (this slam, then the other side at the second);
     * each orb curves out, then homes on where its prey will be and breaks into a bolt. */
    public static void orbs(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        orbPair(level, mob, 1);
        BeastKit.later(level, at(1.8 - 0.85), () -> {
            if (mob.isAlive()) orbPair(level, mob, -1);
        });
    }

    private static void orbPair(ServerLevel level, Mob mob, int side) {
        LivingEntity t = mob.getTarget();
        Vec3 from = zone(mob, "tail_tip", -4).add(0, 0.6, 0);
        Vec3 to = toTarget(mob), perp = new Vec3(-to.z, 0, to.x).scale(side);
        level.playSound(null, mob.blockPosition(), SoundEvents.BEEHIVE_WORK, SoundSource.HOSTILE, 2.0F, 1.6F);
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.7F);
        crater(level, mob, from.subtract(0, 0.6, 0), 6, 0.5, 2.0, 0.45);
        for (int i = 0; i < 2; i++) {
            int k = i, travel = 22 + i * 6;
            Vec3 out = from.add(perp.scale(5 + i * 3)).add(to.scale(2 - i * 3)).add(0, 2.5, 0);
            Vec3 end = t == null ? from.add(perp.scale(9)).add(to.scale(6)) : t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(14)).add(perp.scale(i * 2.5));
            for (int st = 0; st <= travel; st += 2) {
                double f = st / (double) travel;
                // a quadratic curve: out to the side first, then in on its prey
                Vec3 p = from.scale((1 - f) * (1 - f)).add(out.scale(2 * f * (1 - f))).add(end.add(0, 1.0, 0).scale(f * f)).add(0, Math.sin(f * 11 + k) * 0.3, 0);
                BeastKit.later(level, st + 1, () -> {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 8, 0.3, 0.3, 0.3, 0.06);
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.12, 0.12, 0.12, 0.0);
                    if (k == 0 && level.random.nextInt(3) == 0) Cfx.spawn(level, Cfx.Kind.BOLT, p, 0x9FE8FF, 1.2F, level.random.nextFloat() * 360F);
                });
            }
            BeastKit.later(level, travel + 2, () -> {
                if (mob.isAlive()) ZinogreTheme.bolt(level, mob, end, 2.4);
            });
        }
    }

    /** Rising Claw (MH, enraged): the uppercut tears three lines of lightning out of the ground ahead of the raking paw, marching out fast;
     * what they catch is thrown up. */
    public static void risingClaw(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 f = BeastBody.forward(mob), side = new Vec3(-f.z, 0, f.x);
        Vec3 o = zone(mob, "front_right_leg", 3);
        o = new Vec3(o.x, mob.getY(), o.z).add(f.scale(1.5));
        Set<UUID> once = new HashSet<>();
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.2F, 1.3F);
        for (int line = -1; line <= 1; line++) {
            for (int step = 0; step < 8; step++) {
                Vec3 p = o.add(side.scale(line * 1.6 + step * 0.12 * line)).add(f.scale(step * 1.6));
                int when = 1 + step;
                boolean big = step % 3 == 2 && line == 0;
                BeastKit.later(level, when, () -> {
                    if (!mob.isAlive()) return;
                    Cfx.spawn(level, Cfx.Kind.BOLT, p.add(0, 0.8, 0), 0x9FE8FF, 2.4F, level.random.nextFloat() * 360F);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.4, p.z, 10, 0.3, 0.6, 0.3, 0.12);
                    fling(level, mob, p.x, p.z, new Vec3(0, 0.45 + level.random.nextDouble() * 0.2, 0), 0.45F);
                    if (big) ZinogreTheme.bolt(level, mob, p, 0);
                    hurtNear(level, mob, p, 1.5, BeastDamage.Move.CLAW, 0.6, 1.0, once);
                });
            }
        }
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

    /** Faces the body along a flat direction. */
    private static void faceAlong(Mob mob, Vec3 d) {
        if (d.lengthSqr() < 1e-6) return;
        mob.setYRot((float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90F);
        mob.yBodyRot = mob.getYRot();
        mob.yHeadRot = mob.getYRot();
    }

    /** A dash at thunder speed to {@code to} over n ticks: faced along it, blasting whoever it passes, sparks in its wake; a bolt where it
     * ends ({@code boltR} 0: none). */
    private static void dash(ServerLevel level, Mob mob, Vec3 to, int n, double maxPerTick, double boltR) {
        Vec3 d = new Vec3(to.x - mob.getX(), 0, to.z - mob.getZ());
        double len = d.length();
        if (len < 0.5) return;
        Vec3 v = d.scale(Math.min(maxPerTick, len / n) / len);
        BeastKit.push(mob, v, n);
        Set<UUID> hit = new HashSet<>();
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.5F, 1.4F);
        for (int s = 0; s <= n; s++) {
            BeastKit.later(level, s + 1, () -> {
                if (!mob.isAlive()) return;
                faceAlong(mob, v);
                Vec3 c = mob.position().add(0, 1.4, 0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 14, 1.2, 0.8, 1.2, 0.12);
                Cfx.spawn(level, Cfx.Kind.BOLT, c.subtract(v.scale(2)), 0x9FE8FF, 2.0F, level.random.nextFloat() * 360F);
                hurtNear(level, mob, mob.position(), 2.8, BeastDamage.Move.CHARGE, 1.5, 0.5, hit);
            });
        }
        if (boltR > 0) BeastKit.later(level, n + 2, () -> {
            if (mob.isAlive()) bolt(level, mob, mob.position(), boltR, 0);
        });
    }

    /** Lightning Zigzag (the Wild Assault's idiom): a back-hop, then four ricochets round its prey at ~35 b/s (left of it, across behind it, its
     * right, back across in front), a bolt at each corner; then a high leap and a plunge onto its prey, lightning bursting out round it. */
    public static void zigzag(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        double[] dashes = {0.5, 0.88, 1.26, 1.64};
        double[][] corners = {{-6.5, 1.5}, {6.5, -4.5}, {-6.5, -4.5}, {6.5, 3.0}};   // (side, along) round its prey, along: + toward the beast
        for (int i = 0; i < 4; i++) {
            double[] c = corners[i];
            BeastKit.later(level, Math.max(1, at(dashes[i] - dashes[0])), () -> {
                if (!mob.isAlive()) return;
                LivingEntity t = mob.getTarget();
                Vec3 to = toTarget(mob), side = new Vec3(-to.z, 0, to.x);
                Vec3 base = t == null ? mob.position().add(to.scale(8)) : t.position();
                dash(level, mob, base.add(side.scale(c[0])).subtract(to.scale(c[1])), at(0.3), 2.2, 2.6);
            });
        }
        BeastKit.later(level, at(2.2 - 0.5), () -> {   // the leap at its prey
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            Vec3 d = t == null ? BeastBody.forward(mob).scale(6) : t.position().subtract(mob.position()).multiply(1, 0, 1);
            d = d.lengthSqr() > 4 ? d.subtract(d.normalize().scale(1.5)) : d;
            faceAlong(mob, d);
            int n = at(0.55);
            BeastKit.push(mob, d.scale(1.0 / n), n);
            level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 2.0F, 0.8F);
        });
        BeastKit.later(level, at(2.75 - 0.5), () -> {   // ... and the plunge
            if (!mob.isAlive()) return;
            Vec3 f = zone(mob, "front_right_leg", 4).add(zone(mob, "front_left_leg", 4)).scale(0.5);
            f = new Vec3(f.x, mob.getY(), f.z);
            crater(level, mob, f, 18, 1.0, 4.2, 0.65);
            ZinogreTheme.bolt(level, mob, f, 3.2);
            hurtNear(level, mob, f, 3.6, BeastDamage.Move.POUNCE, 1.6, 0.8, null);
            for (int i = 0; i < 5; i++) {
                double a = i * Math.PI * 2 / 5 + level.random.nextDouble();
                bolt(level, mob, f.add(Math.cos(a) * 5, 0, Math.sin(a) * 5), 2.2, 6 + i * 2);
            }
            com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, f, 36F, 1.1F, 14);
        });
    }

    /** Thunderbomb (MH, supercharged finisher), from its start: the roar; the lightning dash straight through its prey, bolts falling in its
     * wake; the skid as it slews round to face its prey again; the somersault leap carried onto its prey. The dive-bomb is {@link #thunderbomb}. */
    public static void thunderbombStart(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(0.3), () -> {
            if (!mob.isAlive()) return;
            level.playSound(null, mob.blockPosition(), SoundEvents.WOLF_HOWL, SoundSource.HOSTILE, 3.0F, 0.5F);
            level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.5F, 0.8F);
            Vec3 c = zone(mob, "back", 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 80, 2.0, 1.5, 2.0, 0.5);
            for (int i = 0; i < 4; i++) {
                double a = i * Math.PI / 2 + 0.4;
                bolt(level, mob, mob.position().add(Math.cos(a) * 7, 0, Math.sin(a) * 7), 0, 0);
            }
        });
        BeastKit.later(level, at(1.0), () -> {   // the dash: through its prey and on past it
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            Vec3 to = toTarget(mob);
            double d = t == null ? 10 : Math.sqrt(mob.distanceToSqr(t));
            int n = at(0.9);
            dash(level, mob, mob.position().add(to.scale(d + 8)), n, 2.4, 0);
            for (int i = 2; i < n; i += 3)
                BeastKit.later(level, i, () -> {
                    if (mob.isAlive()) bolt(level, mob, mob.position(), 2.2, 10);   // bolts fall in its wake
                });
        });
        BeastKit.later(level, at(1.9), () -> {   // the skid: slewed round to face its prey
            int n = Math.max(2, at(0.4));
            for (int i = 1; i <= n; i++) {
                int k = i;
                BeastKit.later(level, i, () -> {
                    LivingEntity t = mob.getTarget();
                    if (!mob.isAlive() || t == null) return;
                    float want = (float) (Math.atan2(t.getZ() - mob.getZ(), t.getX() - mob.getX()) * 180 / Math.PI) - 90F;
                    float yaw = net.minecraft.util.Mth.approachDegrees(mob.getYRot(), want, 180F / n + 4F);
                    mob.setYRot(yaw);
                    mob.yBodyRot = yaw;
                    mob.yHeadRot = yaw;
                    if (k % 2 == 0) {
                        Vec3 c = mob.position();
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 0.3, c.z, 20, 1.5, 0.2, 1.5, 0.2);
                    }
                });
            }
        });
        BeastKit.later(level, at(2.75), () -> {   // the somersault leap onto its prey
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            Vec3 d = t == null ? BeastBody.forward(mob).scale(6) : t.position().subtract(mob.position()).multiply(1, 0, 1);
            faceAlong(mob, d);
            int n = at(0.85);
            BeastKit.push(mob, d.scale(1.0 / n), n);
            level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 2.5F, 0.5F);
        });
    }

    /** ... the dive-bomb, back first: the ground explodes in lightning, a bolt at its middle, two rings of bolts walking out beyond it. */
    public static void thunderbomb(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = zone(mob, "back", 0);
        c = new Vec3(c.x, mob.getY(), c.z);
        ZinogreTheme.bolt(level, mob, c, 4.5);
        hurtNear(level, mob, c, 6.5, BeastDamage.Move.SLAM, 2.2, 1.1, null);
        crater(level, mob, c, 34, 1.5, 7.0, 0.85);
        Cfx.spawn(level, Cfx.Kind.RING, c.add(0, 0.3, 0), 0x9FE8FF, 16F, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1, c.z, 160, 4, 1.5, 4, 0.8);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            bolt(level, mob, c.add(Math.cos(a) * 5.5, 0, Math.sin(a) * 5.5), 2.4, 4);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6 + 0.26;
            bolt(level, mob, c.add(Math.cos(a) * 10, 0, Math.sin(a) * 10), 2.4, 12);
        }
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 48F, 1.5F, 22);
    }
}
