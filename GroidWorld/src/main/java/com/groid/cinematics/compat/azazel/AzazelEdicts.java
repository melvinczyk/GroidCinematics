package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.compat.azazel.AzazelFight.State;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.groid.cinematics.compat.azazel.AzazelFight.*;

/**
 * His edicts (the owner's picks, 2026-10-30): grand blows on Paimon's meshes ({@link AzazelPaimonFx}, his workings' blades, sun and pillar in
 * Azazel's gold), each shown on the floor first with the fight's own gold ({@link AzazelFx}), each hit exactly where it is drawn.
 * <ul>
 * <li><b>Halo of Swords</b> ({@link #halo}, from the Mask Cracks): a halo opens over him, swords stand in it, and one by one they are thrown
 *     down onto where each of you is going (a ring marks each), staying in the floor until the halo closes.</li>
 * <li><b>Gilded Sun</b> ({@link #sun}, the Mask Falls): a sun gathers over him, follows one of you with its ring, locks, and comes down slowly
 *     on it; the whole ring burns. Run out of it.</li>
 * <li><b>Edict Blade</b> ({@link #edict}, all phases): a colossal blade rises over him and is brought down along a lane at one of you; the
 *     lane is cut, the end bursts, and a wall of gold fire stands along it a while.</li>
 * <li><b>Pillar of Heaven</b> ({@link #pillar}, his last breath): the hall's light gathers in him, a column of it goes up through him, and
 *     three rings run out across the floor: jump them, or be behind something.</li>
 * </ul>
 * Without Paimon (no GeckoLib) the meshes are not sent; the floor warnings and every hit are the same.
 */
final class AzazelEdicts {
    private AzazelEdicts() {}

    private static SoundEvent mod(String name) {
        return SoundEvent.createVariableRangeEvent(new ResourceLocation("netherman", name));
    }

    private static Vec3 lerp(Vec3 a, Vec3 b, double t) {
        return a.add(b.subtract(a).scale(t));
    }

    private static double smooth(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** Whether {@code v}'s body is within {@code half} of the segment {@code p}-{@code q} (on the floor's plane). */
    static boolean onSegment(LivingEntity v, Vec3 p, Vec3 q, double half) {
        Vec3 d = q.subtract(p).multiply(1, 0, 1);
        Vec3 w = v.position().subtract(p).multiply(1, 0, 1);
        double l2 = d.lengthSqr();
        double k = l2 < 1e-6 ? 0 : Math.max(0, Math.min(1, w.dot(d) / l2));
        return w.subtract(d.scale(k)).length() <= half + v.getBbWidth() / 2;
    }

    // ------------------------------------------------------------------ Halo of Swords

    static int halo(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int n = phase >= 2 ? 7 : 5, gap = phase >= 2 ? 9 : 12, open = 36, flight = 8;
        float dmg = damage(a, phase) * 0.75F;
        double r = 2.2, len = 4.6;
        Vec3 fwd = flat(nearest(a, ps).position().subtract(a.position()));
        face(a, fwd);
        anim(a, "f_summon", open + 10);
        Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
        Vec3 c = a.position().add(0, a.getBbHeight() + 3.2, 0).subtract(fwd.scale(0.8));
        int life = open + n * gap + flight + 24;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4F, 0.7F);
        level.playSound(null, a.blockPosition(), mod("summon1"), SoundSource.HOSTILE, 4F, 1.1F);
        AzazelPaimonFx.cast(a, AzazelPaimonFx.HALO, AzazelPaimonFx.SPECIAL, c, c.add(fwd), 4.6F, life - 16, 860);
        for (int i = 0; i < n; i++) {
            double ang = Math.PI / 2 + Math.PI * 2 * i / n;
            Vec3 radial = side.scale(Math.cos(ang)).add(0, Math.sin(ang), 0);
            Vec3 at = c.add(radial.scale(3.4));
            int id = AzazelPaimonFx.cast(a, AzazelPaimonFx.HALO, AzazelPaimonFx.FOLLOW, at.subtract(radial.scale(len / 2)), at.add(radial.scale(len / 2)), 1F, life, 900 + i);
            final int k = i;
            long launch = now + open + (long) i * gap;
            at(s, launch - 18, () -> {
                List<Player> fs = foes(level, a);
                if (fs.isEmpty()) return;
                Player p = fs.get(k % fs.size());
                Vec3 land = floor(level, p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(10)));
                fx(level, AzazelFx.SIGIL, land, 18 + flight, (float) r, 0, 0);
                Set<UUID> hit = new HashSet<>();
                at(s, launch, () -> level.playSound(null, BlockPos.containing(at), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 3F, 0.6F));
                for (int t = 1; t <= flight; t++) {
                    final int tt = t;
                    at(s, launch + t, () -> {
                        Vec3 axis = land.subtract(at).normalize();
                        Vec3 head = lerp(at, land.add(axis.scale(-len / 2 + 1.2)), smooth(tt / (double) flight));
                        AzazelPaimonFx.move(a, id, head.subtract(axis.scale(len / 2)), head.add(axis.scale(len / 2)));
                        for (LivingEntity v : near(level, a, head, 1.2, 2.5)) if (hit.add(v.getUUID())) hit(a, v, dmg * 0.5F, head, 0.4, 0.2);
                    });
                }
                at(s, launch + flight, () -> {
                    level.playSound(null, BlockPos.containing(land), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 3F, 0.5F);
                    level.playSound(null, BlockPos.containing(land), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 1.3F);
                    AzazelPaimonFx.cast(a, AzazelPaimonFx.HALO, AzazelPaimonFx.IMPACT, land.add(0, 0.1, 0), land.add(0, 3, 0), (float) r + 0.4F, 14, 980 + k);
                    for (LivingEntity v : near(level, a, land, r, 3)) if (hit.add(v.getUUID())) hit(a, v, dmg, land, 0.7, 0.45);
                });
            });
        }
        return open + n * gap + flight + 12;
    }

    // ------------------------------------------------------------------ Gilded Sun

    /** Paimon's sun draws its ring at this radius, gathering and falling: it is what burns. */
    private static final double SUN_RING = 10.5;

    static int sun(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int gather = 50, fall = 54;
        float dmg = damage(a, phase) * 2.2F;
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 o = a.position().add(0, a.getBbHeight() + 7, 0);
        Vec3[] target = {floor(level, p.position())};
        anim(a, "f_gather", gather);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 6F, 0.45F);
        level.playSound(null, a.blockPosition(), mod("weakness"), SoundSource.HOSTILE, 4F, 0.6F);
        AzazelFx.follow(level, AzazelFx.ORB, a, gather, 12F, 0);
        int gid = AzazelPaimonFx.cast(a, AzazelPaimonFx.SUN, AzazelPaimonFx.SPECIAL, o, target[0].add(0, 0.2, 0), 7.5F, gather + 2, AzazelPaimonFx.SUN_GATHER);
        // the ring follows its mark while the sun gathers, then locks
        for (int t = 4; t < gather - 12; t += 4) {
            at(s, now + t, () -> {
                if (!p.isAlive()) return;
                target[0] = floor(level, p.position());
                AzazelPaimonFx.move(a, gid, o, target[0].add(0, 0.2, 0));
            });
        }
        at(s, now + gather - 12, () -> {
            fx(level, AzazelFx.SIGIL, target[0], fall + 12, (float) SUN_RING, 0, 0);
            level.playSound(null, BlockPos.containing(target[0]), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.5F);
        });
        at(s, now + gather, () -> {
            AzazelPaimonFx.remove(a, gid);
            anim(a, "f_cast", 30);
            level.playSound(null, a.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 5F, 0.5F);
            AzazelPaimonFx.cast(a, AzazelPaimonFx.SUN, AzazelPaimonFx.FOLLOW, o, target[0].add(0, 0.28, 0), 7.5F, fall + 2, AzazelPaimonFx.SUN_FALL);
        });
        at(s, now + gather + fall, () -> {
            Vec3 c = target[0];
            level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 8F, 0.4F);
            level.playSound(null, BlockPos.containing(c), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 4F, 0.6F);
            AzazelPaimonFx.cast(a, AzazelPaimonFx.SUN, AzazelPaimonFx.IMPACT, c.add(0, 0.15, 0), c.add(0, 18, 0), (float) SUN_RING, 60, AzazelPaimonFx.SUN_BURST);
            fx(level, AzazelFx.WAVE, c, 22, 0, (float) SUN_RING + 2, 0);
            for (LivingEntity v : near(level, a, c, SUN_RING, 7)) {
                if (hit(a, v, dmg, c, 1.6, 0.6)) v.setSecondsOnFire(4);
            }
        });
        return gather + fall + 20;
    }

    // ------------------------------------------------------------------ Edict Blade

    static int edict(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int slam = 44, wallLife = 70 + 15 * phase;
        float dmg = damage(a, phase);
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 from = floor(level, a.position());
        Vec3 imp = floor(level, p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(9)));
        Vec3 dir = flat(imp.subtract(from));
        double reach = Math.max(6, imp.subtract(from).horizontalDistance());
        imp = floor(level, from.add(dir.scale(reach)));
        final Vec3 end = imp;
        double burst = 3.8 + 0.4 * phase, lane = 1.4, wallHalf = 9 + 2 * phase, wallH = 5.8 + 0.7 * phase;
        face(a, dir);
        for (int t = 0; t < slam; t += 3) at(s, now + t, () -> face(a, dir));
        anim(a, "f_charge", slam + 10);
        Vec3 origin = a.position().add(0, a.getBbHeight() * 0.9, 0).add(dir.scale(0.8));
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.6F);
        at(s, now + 12, () -> level.playSound(null, a.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 4F, 0.6F));
        at(s, now + 23, () -> level.playSound(null, a.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 5F, 0.5F));
        int sword = AzazelPaimonFx.cast(a, AzazelPaimonFx.EDICT, AzazelPaimonFx.SPECIAL, origin, end, 12.5F + phase, slam + 8, 4200 + a.getId());
        fx(level, AzazelFx.LANE, from, slam, (float) lane, (float) reach, angle(dir));
        fx(level, AzazelFx.SIGIL, end, slam, (float) burst, 0, 0);
        at(s, now + slam, () -> {
            AzazelPaimonFx.remove(a, sword);
            level.playSound(null, BlockPos.containing(end), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 6F, 0.55F);
            level.playSound(null, BlockPos.containing(end), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3F, 0.4F);
            AzazelPaimonFx.cast(a, AzazelPaimonFx.EDICT, AzazelPaimonFx.IMPACT, end.add(0, 0.68, 0), end.add(0, 5.2, 0), (float) burst, 26, 5200 + a.getId());
            fx(level, AzazelFx.LANE_FLASH, from, 10, (float) lane, (float) reach, angle(dir));
            Set<UUID> hit = new HashSet<>();
            for (LivingEntity v : near(level, a, end, burst, 3.5)) if (hit.add(v.getUUID())) hit(a, v, dmg * 1.5F, end, 1.2, 0.55);
            for (LivingEntity v : near(level, a, from.add(end).scale(0.5), reach / 2 + lane + 1, 3.5)) {
                if (onSegment(v, from, end, lane) && hit.add(v.getUUID())) hit(a, v, dmg, end.subtract(dir.scale(reach)), 0.8, 0.4);
            }
            // a wall of gold fire stands along the lane, through where it struck
            Vec3 wa = floor(level, end.subtract(dir.scale(wallHalf))), wb = floor(level, end.add(dir.scale(wallHalf)));
            AzazelPaimonFx.cast(a, AzazelPaimonFx.EDICT, AzazelPaimonFx.FOLLOW, wa.add(0, 0.08, 0), wb.add(0, 0.08, 0), (float) wallH, wallLife, 6100 + level.random.nextInt(8000));
            for (int t = 10; t < wallLife; t += 10) {
                at(s, level.getGameTime() + t, () -> {
                    for (LivingEntity v : near(level, a, end, wallHalf + 2, wallH)) {
                        if (v.getY() > end.y + wallH || !onSegment(v, wa, wb, 1.35)) continue;
                        if (hit(a, v, dmg * 0.3F, v.position().subtract(dir.scale(0.1)), 0.6, 0.1)) v.setSecondsOnFire(3);
                    }
                });
            }
        });
        return slam + 22;
    }

    // ------------------------------------------------------------------ Pillar of Heaven

    /** Paimon's pillar's rings, their growth (the client's): out to 4.6 times the pillar's radius in 30 ticks, each two ticks after the last. */
    private static final double COLUMN = 6;

    static double ringAt(double age, int i) {
        double q = Math.max(0, Math.min(1, (age - i * 2) / 30.0));
        return COLUMN * (0.4 + 4.2 * (1 - Math.pow(1 - q, 3)));
    }

    static int pillar(ServerLevel level, AzazelEntity a, State s, List<Player> ps) {
        long now = level.getGameTime();
        int warn = 60;
        float dmg = damage(a, 2);
        Vec3 c = floor(level, a.position());
        double reach = ringAt(99, 2);
        anim(a, "f_gather", warn + 10);
        level.playSound(null, a.blockPosition(), mod("giant_bell"), SoundSource.HOSTILE, 6F, 0.7F);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 6F, 0.4F);
        AzazelFx.follow(level, AzazelFx.ORB, a, warn, (float) reach, 0);
        fx(level, AzazelFx.SIGIL, c, warn, (float) reach, 0, 0);
        fx(level, AzazelFx.SIGIL, c, warn, (float) COLUMN, 0, 0);
        AzazelPaimonFx.at(a, AzazelPaimonFx.THRONE, AzazelPaimonFx.SPECIAL, c.add(0, a.getBbHeight() * 0.6, 0), 4F, warn, 6400);
        for (int t = 20; t < warn; t += 20) {
            final int tt = t;
            at(s, now + t, () -> level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 6F, 0.4F + tt / 100F));
        }
        at(s, now + warn, () -> {
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 8F, 0.35F);
            level.playSound(null, a.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 6F, 0.5F);
            AzazelPaimonFx.cast(a, AzazelPaimonFx.THRONE, AzazelPaimonFx.IMPACT, c, c.add(0, 44, 0), (float) COLUMN, 110, AzazelPaimonFx.PILLAR);
            fx(level, AzazelFx.PILLAR, c, 40, (float) COLUMN, 40F, 0);
            Set<UUID> rung = new HashSet<>();
            Vec3 eye = c.add(0, 1.5, 0);
            for (int t = 0; t <= 36; t++) {
                final int tt = t;
                at(s, level.getGameTime() + t, () -> {
                    // the column itself: stay out of the light
                    if (tt % 10 == 0) for (LivingEntity v : near(level, a, c, COLUMN, 40)) hit(a, v, dmg * 1.2F, c, 1.8, 0.4);
                    // its rings, running out across the floor: jumped, or behind something
                    for (int i = 0; i < 3; i++) {
                        double r0 = ringAt(tt - 1, i), r1 = ringAt(tt, i);
                        if (r1 - r0 < 1e-3) continue;
                        for (LivingEntity v : near(level, a, c, r1 + 0.6, 3)) {
                            double d = v.position().subtract(c).horizontalDistance();
                            if (d < r0 - 0.6 - v.getBbWidth() / 2 || !v.onGround() || rung.contains(v.getUUID())) continue;
                            Vec3 body = v.position().add(0, v.getBbHeight() * 0.5, 0);
                            if (level.clip(new ClipContext(eye, body, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() != HitResult.Type.MISS) continue;
                            rung.add(v.getUUID());
                            if (hit(a, v, dmg * 1.4F, c, 1.4, 0.5)) v.setSecondsOnFire(3);
                        }
                    }
                });
            }
        });
        return warn + 40;
    }
}
