package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.groid.cinematics.compat.alexscaves.lux.LuxFight.*;

/**
 * The Luxtructosaurus' moves (see {@link LuxFight} for when and how). Each is one of the mod's own animations, its blow timed to that
 * animation's frames (stomp lands at its tick 30, a kick at 8, the tail between 20 and 30, the leap lifts between 15 and 25, the breath runs
 * 10 to 70), and real things: the mod's tephra boulders, falling blocks of magma, basalt and torn-up floor, and the ground itself split,
 * raised or turned to magma for a while ({@link LuxGround}). Each returns how many ticks it runs.
 * <ul>
 * <li><b>Ash Rain</b>: it roars and flings tephra high, arcing down on each of you.</li>
 * <li><b>Fissure Ring</b>: its stomp, and a shockwave rolls out of it; jump it.</li>
 * <li><b>Magma Surge</b>: its tail cracks and the floor under each of you turns to magma.</li>
 * <li><b>Ember Brand</b>: it breathes, one of you is branded and blows up in four seconds; spread out.</li>
 * <li><b>Meteor Fall</b>: it roars and great tephra boulders fall out of the sky on each of you, the ground marked first; craters of magma
 * and flying rock where they land.</li>
 * <li><b>Tail Sweep</b>: it turns its back on you and its tail sweeps a wide arc behind it, splitting the ground; enraged, twice.</li>
 * <li><b>Hoof Kick</b>: it turns to you and kicks, and a crack runs out from its foot along the ground, flinging the floor up and whatever
 * stands on it; enraged, two cracks in a V.</li>
 * <li><b>Magma Geysers</b>: it stomps, vents split open in lines toward you, then erupt one after another, columns of magma blocks thrown
 * up that come back down.</li>
 * <li><b>Primal Flood</b> (enraged only): platforms of basalt rise, then the floor all round becomes magma for five seconds; get up on one.</li>
 * <li><b>Leap Slam</b>: it crouches and leaps onto you; where it lands the ground splits in a ring, and everyone near is stunned.</li>
 * <li><b>Rock Throw</b>: it kicks up chunks of the floor and they fly at you.</li>
 * <li><b>Magma Wave</b>: it stomps and a wall of magma blocks six tall rolls out from it: true damage, no jumping it.</li>
 * <li><b>Lava Spit</b>: its breath, and tephra spat from its jaws in a fan that bends toward you.</li>
 * <li><b>Roar Slam</b>: its roar throws everyone back; those close are struck and stunned.</li>
 * </ul>
 */
final class LuxMoves {
    private LuxMoves() {}

    // ------------------------------------------------------------------ ash rain

    /** It rears and roars, and the mod's own tephra is flung high from it, each arcing down on one of you. */
    static int ashRain(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        hold(s, now, 60);
        int volleys = mad ? 9 : 6;
        for (int i = 0; i < volleys; i++) {
            at(s, now + 14 + i * 5, () -> {
                List<ServerPlayer> alive = players(level, m);
                if (alive.isEmpty()) return;
                for (ServerPlayer p : alive) {
                    TephraEntity t = new TephraEntity(level, m);
                    t.setPos(m.getX() + (level.random.nextDouble() - 0.5) * 3, m.getY() + m.getBbHeight() * 0.8, m.getZ() + (level.random.nextDouble() - 0.5) * 3);
                    t.setMaxScale(1.2F + level.random.nextFloat() * 1.2F);
                    t.setArcingTowards(p.getUUID());
                    t.shoot((level.random.nextDouble() - 0.5) * 0.4, 1, (level.random.nextDouble() - 0.5) * 0.4, 2.2F + level.random.nextFloat() * 0.6F, 3F);
                    level.addFreshEntity(t);
                }
            });
        }
        return 75;
    }

    // ------------------------------------------------------------------ fissure ring

    /** It rears and brings its foot down (the mod's stomp, which splits the ground itself), and a shockwave rolls out of the slam. */
    static int fissureRing(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1F);
        hold(s, now, 50);
        double max = mad ? 28 : 22;
        long go = now + 30;
        Set<UUID> hit = new HashSet<>();
        for (int r = 3; r <= max; r++) {
            final double rad = r;
            at(s, go + (r - 3) * 2L / 3, () -> {
                Vec3 c = m.position();
                if (rad == 3) sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 4F, 1F);
                ring(level, c, rad, ACParticleRegistry.TEPHRA_SMALL.get());
                if (((int) rad) % 3 == 0) ring(level, c, rad, ACParticleRegistry.LUXTRUCTOSAURUS_ASH.get());
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c, c).inflate(rad + 2, 4, rad + 2),
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && !hit.contains(p.getUUID()))) {
                    double d = p.position().subtract(c).horizontalDistance();
                    // the wave runs along the ground: a foot clear of it, you are over it
                    if (Math.abs(d - rad) <= 1.6 && p.getY() - c.y < 0.9) {
                        hit.add(p.getUUID());
                        hurt(level, m, p, mad ? 1.2F : 0.85F);
                        Vec3 away = p.position().subtract(c).multiply(1, 0, 1).normalize().scale(0.7);
                        fling(p, away, 0.6);
                    }
                }
            });
        }
        return 55;
    }

    // ------------------------------------------------------------------ magma surge

    /** Its tail cracks and the floor under each of you, marked first, turns to primordial magma for eight seconds. */
    static int magmaSurge(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 0.8F);
        hold(s, now, 40);
        int warn = 40, rad = mad ? 4 : 3;
        for (ServerPlayer p : ps) {
            BlockPos at = p.blockPosition().below();
            Vec3 c = Vec3.atBottomCenterOf(at).add(0, 1, 0);
            for (long t = now; t < now + warn; t += 4) at(s, t, () -> {
                ring(level, c, rad, ACParticleRegistry.TEPHRA_SMALL.get());
                ring(level, c, rad, ACParticleRegistry.BLACK_VENT_SMOKE.get());
            });
            at(s, now + warn, () -> {
                sound(level, at, ACSoundRegistry.TEPHRA_HIT, 2F, 0.6F);
                LuxGround.scorch(level, at, rad, level.getGameTime() + 160);
            });
        }
        return 55;
    }

    // ------------------------------------------------------------------ ember brand

    /** It breathes, and one of you (two, enraged) is branded: four seconds, then the brand blows up; those beside you take the worst of it. */
    static int emberBrand(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        List<ServerPlayer> pool = new ArrayList<>(ps);
        int n = Math.min(mad ? 2 : 1, pool.size());
        play(m, LuxtructosaurusEntity.ANIMATION_SPEW_FLAMES);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_BREATH, 3F, 1F);
        hold(s, now, 80);
        faceAt(s, nearest(m, ps), 3F);
        for (int i = 0; i < n; i++) {
            ServerPlayer p = pool.remove(level.random.nextInt(pool.size()));
            p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            for (long t = now; t < now + 80; t += 4) {
                long tt = t;
                at(s, t, () -> {
                    if (!p.isAlive()) return;
                    level.sendParticles(RED, p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.6, 0.3, 0.02);
                    ring(level, p.position(), 5 - 4.0 * (tt - now) / 80.0, ACParticleRegistry.TEPHRA_SMALL.get());
                    if ((tt - now) % 20 == 0) sound(level, p.blockPosition(), ACSoundRegistry.TEPHRA_WHISTLE, 1.5F, 0.6F + (tt - now) / 80F);
                });
            }
            at(s, now + 80, () -> {
                if (!p.isAlive()) return;
                Vec3 c = p.position();
                level.sendParticles(ACParticleRegistry.MUSHROOM_CLOUD_EXPLOSION.get(), c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                level.sendParticles(ACParticleRegistry.TEPHRA.get(), c.x, c.y + 1, c.z, 30, 2, 1, 2, 0.3);
                sound(level, p.blockPosition(), ACSoundRegistry.TEPHRA_HIT, 3F, 0.6F);
                for (LivingEntity v : foes(level, c, 5, 3)) {
                    if (v.position().subtract(c).horizontalDistance() > 5) continue;
                    hurt(level, m, v, v == p ? 0.65F : 1.2F);        // the bearer takes less; the ones stood beside them take the blast
                }
            });
        }
        return 85;
    }

    // ------------------------------------------------------------------ meteor fall

    /**
     * It roars and the sky answers: one of the mod's tephra boulders, drawn huge, falls on each of you (twice, thrice enraged; the later ones
     * where you are running to). Where it will land is marked; where it lands is a crater of magma and the rock flies.
     */
    static int meteorFall(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SUMMON, 3F, 0.8F);
        hold(s, now, 60);
        faceAt(s, nearest(m, ps), 6F);
        int waves = mad ? 3 : 2;
        int k = 0;
        for (ServerPlayer p : ps) {
            if (k++ >= 5) break;
            for (int w = 0; w < waves; w++) {
                int lead = w == 0 ? 0 : 12;
                at(s, now + 14 + w * 22L + k * 3L, () -> {
                    if (!p.isAlive() || p.level() != level) return;
                    Vec3 v = p.getDeltaMovement();
                    meteor(level, m, s, Powers.floor(level, p.position().add(v.x * lead, 0, v.z * lead)), mad);
                });
            }
        }
        return 14 + waves * 22 + 15 + 40;
    }

    private static void meteor(ServerLevel level, LuxtructosaurusEntity m, State s, Vec3 land, boolean mad) {
        int h = clearAbove(level, BlockPos.containing(land), 26);
        if (h < 6) return;                                            // under a low roof there is no sky to fall from
        Vec3 away = land.subtract(m.position()).multiply(1, 0, 1);
        Vec3 dir = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        Vec3 from = land.add(dir.scale(-1.5)).add(0, h - 1, 0);
        if (!level.getBlockState(BlockPos.containing(from)).isAir()) from = land.add(0, h - 1, 0);
        boolean[] down = {false};
        long t0 = level.getGameTime();
        for (int t = 0; t < 60; t += 3) {
            int tt = t;
            at(s, t0 + t, () -> {
                if (!down[0]) ring(level, land, Math.max(1.5, 5.5 - tt * 0.12), RED);
            });
        }
        sound(level, BlockPos.containing(land), ACSoundRegistry.TEPHRA_WHISTLE, 3F, 0.6F);
        LuxRocks.tephra(level, m, from, land.subtract(from).normalize(), 1.4F, mad ? 4F : 3.2F, null, (lv, at) -> {
            down[0] = true;
            meteorBlast(lv, m, at, mad);
        });
    }

    private static void meteorBlast(ServerLevel level, LuxtructosaurusEntity m, Vec3 at, boolean mad) {
        if (quiet(m)) return;
        BlockPos pos = BlockPos.containing(at);
        sound(level, pos, ACSoundRegistry.TEPHRA_HIT, 4F, 0.6F);
        sound(level, pos, ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 0.8F);
        Powers.shake(level, at, 22, 1.2F, 30);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ACParticleRegistry.MUSHROOM_CLOUD_EXPLOSION.get(), at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
        for (LivingEntity v : foes(level, at, 6.5, 5)) {
            Vec3 rel = v.position().subtract(at).multiply(1, 0, 1);
            double d = rel.length();
            if (d > 6.5) continue;
            hurt(level, m, v, (float) Math.max(0.85, 1.85 - d * 0.17) + (mad ? 0.35F : 0F));
            fling(v, d < 1e-3 ? Vec3.ZERO : rel.normalize().scale(1.1), 0.9);
        }
        BlockPos floor = LuxGround.floor(level, at.x, at.z, pos.getY());
        if (floor == null) return;
        LuxGround.scorch(level, floor, 2, level.getGameTime() + 110);
        debris(level, floor, 7, 0.8, LuxGround.basalt(), LuxGround.magma());
    }

    /** How many air blocks stand over {@code pos}, up to {@code max}. */
    private static int clearAbove(ServerLevel level, BlockPos pos, int max) {
        int h = 0;
        while (h < max && level.getBlockState(pos.above(h + 1)).isAir()) h++;
        return h;
    }

    // ------------------------------------------------------------------ tail sweep

    /**
     * It turns its back on you, and its tail (the mod's whip, its blow with it) sweeps a wide arc behind it: those in the arc are struck and
     * thrown, and the ground where it came down splits in three cracks and flies. Enraged, it turns and does it again the other way.
     */
    static int tailSweep(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer t = nearest(m, ps);
        hold(s, now, mad ? 105 : 65);
        face(s, yawTo(m, t.position()) + 180F, 9F);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 0.7F);
        boolean left = level.random.nextBoolean();
        whip(level, m, s, now + 20, left, mad);
        if (mad) {
            at(s, now + 58, () -> {
                if (t.isAlive() && t.level() == level) face(s, yawTo(m, t.position()) + 180F, 12F);
            });
            whip(level, m, s, now + 62, !left, true);
        }
        return mad ? 105 : 65;
    }

    private static void whip(ServerLevel level, LuxtructosaurusEntity m, State s, long go, boolean left, boolean mad) {
        at(s, go, () -> {
            play(m, left ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 0.9F);
        });
        at(s, go + 22, () -> {                                        // the mod's own tail blow lands between its ticks 20 and 30: ours with it
            Vec3 c = m.position();
            Vec3 back = facing(m).scale(-1);
            double reach = mad ? 24 : 20, half = Math.toRadians(mad ? 100 : 80);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1.3F);
            Powers.shake(level, c, 20, 1.0F, 16);
            for (LivingEntity v : foes(level, c, reach + 1, 5)) {
                Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
                double d = rel.length();
                if (d < 0.5 || d > reach + 1 || Math.acos(Mth.clamp(rel.normalize().dot(back), -1, 1)) > half) continue;
                hurt(level, m, v, mad ? 1.6F : 1.25F);
                fling(v, rel.normalize().scale(1.6), 0.55);
            }
            long until = level.getGameTime() + 70;
            int y0 = m.getBlockY();
            for (int k = -1; k <= 1; k++) {
                Vec3 d = turn(back, k * half * 0.55);
                for (double r = 5; r <= reach; r += 1) {
                    BlockPos f = LuxGround.floor(level, c.x + d.x * r, c.z + d.z * r, y0);
                    if (f != null) LuxGround.lay(level, f, LuxGround.fissure(), until);
                }
                BlockPos f = LuxGround.floor(level, c.x + d.x * reach * 0.6, c.z + d.z * reach * 0.6, y0);
                if (f != null) debris(level, f, 3, 0.5, LuxGround.basalt(), LuxGround.magma());
            }
        });
    }

    // ------------------------------------------------------------------ hoof kick

    /**
     * It turns to you and kicks (the mod's kick, its blow at the foot), and a crack runs out from the foot along the ground a block a tick,
     * splitting it, throwing the floor up and hurling whatever stands on it. Enraged, two cracks in a V.
     */
    static int hoofKick(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        hold(s, now, 34);
        faceAt(s, nearest(m, ps), 12F);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 0.9F);
        boolean left = level.random.nextBoolean();
        at(s, now + 10, () -> {
            play(m, left ? LuxtructosaurusEntity.ANIMATION_LEFT_KICK : LuxtructosaurusEntity.ANIMATION_RIGHT_KICK);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_KICK, 3F, 1F);
        });
        at(s, now + 18, () -> {                                       // its tick 8
            Vec3 c = m.position();
            Vec3 f = facing(m);
            List<Vec3> lines = mad ? List.of(turn(f, -0.3), turn(f, 0.3)) : List.of(f);
            Set<UUID> hit = new HashSet<>();
            long t0 = level.getGameTime();
            Powers.shake(level, c, 18, 0.8F, 12);
            for (Vec3 d : lines)
                for (int i = 0; i < 24; i++) {
                    int dist = 3 + i;
                    at(s, t0 + i, () -> crackStep(level, m, c, d, dist, hit, mad));
                }
        });
        return 18 + 24 + 20;
    }

    private static void crackStep(ServerLevel level, LuxtructosaurusEntity m, Vec3 c, Vec3 d, int dist, Set<UUID> hit, boolean mad) {
        Vec3 p = c.add(d.scale(dist));
        Vec3 side = new Vec3(-d.z, 0, d.x);
        long until = level.getGameTime() + 60;
        int y0 = Mth.floor(c.y);
        BlockPos mid = null;
        for (int w = -1; w <= 1; w++) {
            BlockPos f = LuxGround.floor(level, p.x + side.x * w, p.z + side.z * w, y0);
            if (f == null) continue;
            LuxGround.lay(level, f, LuxGround.fissure(), until);
            if (w == 0) mid = f;
        }
        if (mid != null && dist % 3 == 0) {
            Vec3 up = new Vec3(d.x * 0.25 + (level.random.nextDouble() - 0.5) * 0.3, 0.6 + level.random.nextDouble() * 0.3, d.z * 0.25 + (level.random.nextDouble() - 0.5) * 0.3);
            LuxRocks.chunk(level, mid.above(), LuxGround.basalt(), up, 0F, 0F, null);
            sound(level, mid, ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 1.5F, 1.4F);
        }
        for (LivingEntity v : foes(level, p, 2.2, 3)) {
            if (v.position().subtract(p).horizontalDistance() > 2.2 || !hit.add(v.getUUID())) continue;
            hurt(level, m, v, mad ? 1.6F : 1.25F);
            fling(v, d.scale(1.6), 0.7);
        }
    }

    // ------------------------------------------------------------------ magma geysers

    /**
     * It stomps, and vents split open in a line toward each of the nearest of you (two; three enraged, three lines each), one after another;
     * each erupts a moment later, a column of magma blocks thrown into the air that comes back down on whoever is under it.
     */
    static int magmaGeysers(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 0.8F);
        hold(s, now, 50);
        faceAt(s, nearest(m, ps), 6F);
        Vec3 c = m.position();
        int y0 = m.getBlockY();
        List<ServerPlayer> pool = new ArrayList<>(ps);
        pool.sort(Comparator.comparingDouble(p -> p.distanceToSqr(m)));
        int targets = Math.min(mad ? 3 : 2, pool.size());
        int longest = 0;
        for (int i = 0; i < targets; i++) {
            Vec3 d = pool.get(i).position().subtract(c).multiply(1, 0, 1);
            if (d.lengthSqr() < 16) d = facing(m);
            Vec3 toward = d.normalize();
            double reach = Math.min(32, d.length() + 6);
            int n = Math.max(1, (int) ((reach - 7) / 3.4) + 1);
            longest = Math.max(longest, n);
            for (int l = 0; l < (mad ? 3 : 1); l++) {
                Vec3 dir = mad ? turn(toward, (l - 1) * 0.28) : toward;
                for (int v = 0; v < n; v++) {
                    Vec3 spot = c.add(dir.scale(7 + v * 3.4));
                    at(s, now + 30 + v * 3L, () -> {
                        BlockPos f = LuxGround.floor(level, spot.x, spot.z, y0);
                        if (f == null || !LuxGround.lay(level, f, LuxGround.fissure(), level.getGameTime() + 70)) return;
                        sound(level, f, ACSoundRegistry.TEPHRA_HIT, 1F, 1.4F);
                        at(s, level.getGameTime() + 16, () -> geyser(level, m, f, mad));
                    });
                }
            }
        }
        return 30 + longest * 3 + 16 + 30;
    }

    private static void geyser(ServerLevel level, LuxtructosaurusEntity m, BlockPos vent, boolean mad) {
        BlockPos top = vent.above();
        sound(level, top, ACSoundRegistry.TEPHRA_HIT, 2F, 0.7F);
        level.playSound(null, top, SoundEvents.LAVA_POP, SoundSource.HOSTILE, 2F, 0.6F);
        for (int i = 0; i < 4; i++) {
            Vec3 up = new Vec3((level.random.nextDouble() - 0.5) * 0.08, 0.75 + i * 0.22, (level.random.nextDouble() - 0.5) * 0.08);
            LuxRocks.chunk(level, top, LuxGround.magma(), up, 0.085F, 0.65F, null);
        }
        level.sendParticles(ParticleTypes.LAVA, top.getX() + 0.5, top.getY() + 0.2, top.getZ() + 0.5, 8, 0.4, 0.2, 0.4, 0);
        Vec3 c = Vec3.atBottomCenterOf(top);
        for (LivingEntity v : foes(level, c, 2.0, 7)) {
            if (v.position().subtract(c).horizontalDistance() > 2.0 || v.getY() < vent.getY() - 0.5 || v.getY() > vent.getY() + 6) continue;
            LuxFight.magmaHurt(level, m, v, mad ? 1.4F : 1.1F);
            v.setDeltaMovement(v.getDeltaMovement().x, 1.1, v.getDeltaMovement().z);
            v.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ primal flood

    /**
     * Enraged only. It roars; platforms of flood basalt rise a block out of the ground, one near each of you and one spare, and then the floor
     * all round it turns to primordial magma for five seconds. Whoever is not up on a platform stands in the deadliest thing in the fight.
     */
    static int primalFlood(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ROAR, 3F, 0.7F);
        hold(s, now, 60);
        faceAt(s, nearest(m, ps), 4F);
        Vec3 c = m.position();
        double R = 22, isle = 3.6;
        List<Vec3> isles = new ArrayList<>();
        for (ServerPlayer p : ps) {
            if (isles.size() >= 5) break;
            isles.add(isleNear(level, c, p.position(), R - isle - 1));
        }
        isles.add(isleNear(level, c, c.add(level.random.nextDouble() * 12 - 6, 0, level.random.nextDouble() * 12 - 6), R - isle - 1));
        long floodAt = now + 48, floodEnd = floodAt + 100;
        for (int r = 0; r <= 3; r++) {
            int rr = r;
            at(s, now + 6 + r * 4L, () -> {
                for (Vec3 i : isles) raiseIsle(level, i, rr, floodEnd + 10);
            });
        }
        at(s, floodAt, () -> {
            sound(level, m.blockPosition(), ACSoundRegistry.TEPHRA_HIT, 4F, 0.5F);
            Powers.shake(level, c, 30, 1.0F, 30);
            BlockPos mid = BlockPos.containing(c);
            for (int dx = (int) -R; dx <= R; dx++) {
                for (int dz = (int) -R; dz <= R; dz++) {
                    if (Math.sqrt(dx * dx + dz * dz) > R) continue;
                    double x = mid.getX() + dx + 0.5, z = mid.getZ() + dz + 0.5;
                    if (isles.stream().anyMatch(i -> (x - i.x) * (x - i.x) + (z - i.z) * (z - i.z) <= isle * isle)) continue;
                    BlockPos f = LuxGround.floor(level, x, z, mid.getY());
                    if (f != null) LuxGround.lay(level, f, LuxGround.magma(), floodEnd);
                }
            }
        });
        return 160;
    }

    /** One ring ({@code r} blocks out) of a platform at {@code c}: flood basalt a block over the floor; whoever stands there is lifted onto it. */
    private static void raiseIsle(ServerLevel level, Vec3 c, int r, long until) {
        BlockPos base = BlockPos.containing(c);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r + 0.5 || r > 0 && d <= r - 0.5) continue;
                BlockPos f = LuxGround.floor(level, base.getX() + dx + 0.5, base.getZ() + dz + 0.5, base.getY());
                if (f == null) continue;
                BlockPos cell = f.above();
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(cell), e -> !(e instanceof LuxtructosaurusEntity)))
                    v.teleportTo(v.getX(), cell.getY() + 1.0, v.getZ());
                LuxGround.raise(level, cell, LuxGround.basalt(), until);
            }
        }
        level.playSound(null, base, SoundEvents.BASALT_PLACE, SoundSource.BLOCKS, 1.6F, 0.6F);
    }

    /** A spot of floor 5 to 9 blocks from {@code near}, kept inside {@code max} of {@code c}. */
    private static Vec3 isleNear(ServerLevel level, Vec3 c, Vec3 near, double max) {
        double a = level.random.nextDouble() * Math.PI * 2, r = 5 + level.random.nextDouble() * 4;
        Vec3 at = near.add(Math.cos(a) * r, 0, Math.sin(a) * r);
        Vec3 off = at.subtract(c).multiply(1, 0, 1);
        if (off.length() > max) at = c.add(off.normalize().scale(max));
        return Powers.floor(level, new Vec3(at.x, near.y, at.z));
    }

    // ------------------------------------------------------------------ leap slam

    /** Someone it can leap onto: 12 to 40 blocks off, near its own height, on the ground. */
    static ServerPlayer leapTarget(LuxtructosaurusEntity m, List<ServerPlayer> ps) {
        if (!m.onGround()) return null;
        for (ServerPlayer p : ps) {
            double d = p.position().subtract(m.position()).horizontalDistance();
            if (d >= 12 && d <= 40 && Math.abs(p.getY() - m.getY()) <= 8 && p.onGround()) return p;
        }
        return null;
    }

    /**
     * It crouches and leaps onto you: the mod's own leap (its jump animation carries it to {@code jumpTarget}), aimed where you are when it
     * lifts off; the spot is marked. Where it lands: {@link #leapLand}.
     */
    static int leap(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer t = leapTarget(m, ps);
        if (t == null) return 20;
        hold(s, now, 55);
        faceAt(s, t, 10F);
        play(m, LuxtructosaurusEntity.ANIMATION_JUMP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_JUMP, 5F, 0.9F);
        m.jumpTarget = t.position();
        at(s, now + 14, () -> {                                       // the mod reads it from its tick 15
            if (t.isAlive() && t.level() == level) m.jumpTarget = t.position();
        });
        for (int k = 0; k < 36; k += 3) {
            at(s, now + k, () -> {
                if (m.jumpTarget != null && s.leapUntil != 0) ring(level, Powers.floor(level, m.jumpTarget), 4.5, RED);
            });
        }
        s.leapUntil = now + 70;
        s.leapAir = false;
        return 75;
    }

    /** It comes down: those near are struck, thrown and stunned, the ground splits in a ring running out from it, and the floor flies. */
    static void leapLand(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        Vec3 c = m.position();
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 5F, 0.8F);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 4F, 0.7F);
        Powers.shake(level, c, 30, 1.6F, 30);
        for (LivingEntity v : foes(level, c, 9, 4)) {
            Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
            if (rel.length() > 9) continue;
            hurt(level, m, v, mad ? 1.65F : 1.35F);
            fling(v, rel.lengthSqr() < 1e-4 ? Vec3.ZERO : rel.normalize().scale(1.4), 0.8);
        }
        stunAround(level, c, 10);
        int y0 = m.getBlockY();
        for (int r = 3; r <= 12; r++) {
            int rr = r;
            at(s, now + (r - 3), () -> crackRing(level, c, rr, y0, level.getGameTime() + 60));
        }
        debris(level, m.blockPosition().below(), 8, 0.9, LuxGround.basalt(), LuxGround.magma());
    }

    /** A ragged ring of fissures {@code r} out from {@code c}. */
    private static void crackRing(ServerLevel level, Vec3 c, int r, int y0, long until) {
        int n = (int) Math.ceil(Math.PI * 2 * r);
        for (int i = 0; i < n; i++) {
            if (level.random.nextInt(3) == 0) continue;
            double a = Math.PI * 2 * i / n;
            BlockPos f = LuxGround.floor(level, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, y0);
            if (f != null) LuxGround.lay(level, f, LuxGround.fissure(), until);
        }
    }

    // ------------------------------------------------------------------ rock throw

    /** Someone to throw at: the nearest 6 to 36 blocks off, within 10 of its height. */
    static ServerPlayer rockTarget(LuxtructosaurusEntity m, List<ServerPlayer> ps) {
        ServerPlayer best = null;
        for (ServerPlayer p : ps) {
            double d = p.position().subtract(m.position()).horizontalDistance();
            if (d < 6 || d > 36 || Math.abs(p.getY() - m.getY()) > 10) continue;
            if (best == null || p.distanceToSqr(m) < best.distanceToSqr(m)) best = p;
        }
        return best;
    }

    /**
     * It turns to you and kicks: its foot tears chunks out of the floor (the real blocks, put back later) and they fly at you, one each to the
     * nearest of you in front (three; five enraged), landing where you are going.
     */
    static int rockThrow(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer t = rockTarget(m, ps);
        if (t == null) return 20;
        hold(s, now, 34);
        faceAt(s, t, 12F);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 1F);
        boolean left = level.random.nextBoolean();
        int n = mad ? 5 : 3;
        at(s, now + 12, () -> {
            play(m, left ? LuxtructosaurusEntity.ANIMATION_LEFT_KICK : LuxtructosaurusEntity.ANIMATION_RIGHT_KICK);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_KICK, 3F, 0.9F);
        });
        at(s, now + 20, () -> {                                       // its tick 8: the foot comes through the ground
            Vec3 c = m.position();
            Vec3 f = facing(m);
            Vec3 foot = c.add(turn(f, left ? -0.4 : 0.4).scale(m.getBbWidth() * 0.5 + 2.5));       // the kicking foot's side (the mod's left kick is its +x)
            List<ServerPlayer> aim = new ArrayList<>();
            if (t.isAlive() && t.level() == level) aim.add(t);
            for (ServerPlayer p : players(level, m)) {
                Vec3 rel = p.position().subtract(c).multiply(1, 0, 1);
                if (p != t && rel.length() > 4 && rel.length() < 40 && rel.normalize().dot(f) > 0.2) aim.add(p);
            }
            if (aim.isEmpty()) return;
            long t0 = level.getGameTime();
            for (int i = 0; i < n; i++) {
                ServerPlayer p = aim.get(i % aim.size());
                at(s, t0 + i * 3L, () -> hurl(level, m, foot, p, mad));
            }
        });
        return 20 + n * 3 + 30;
    }

    /** One chunk: up to two by two blocks torn from the floor by its foot, flying as one, lobbed to land where {@code p} is going. */
    private static void hurl(ServerLevel level, LuxtructosaurusEntity m, Vec3 foot, ServerPlayer p, boolean mad) {
        if (!p.isAlive() || p.level() != level) return;
        BlockPos f0 = LuxGround.floor(level, foot.x + (level.random.nextDouble() - 0.5) * 3, foot.z + (level.random.nextDouble() - 0.5) * 3, m.getBlockY());
        if (f0 == null) return;
        Vec3 to = p.position().add(p.getDeltaMovement().x * 8, 0, p.getDeltaMovement().z * 8);
        double dist = to.subtract(Vec3.atCenterOf(f0)).horizontalDistance();
        int ticks = Mth.clamp((int) (14 + dist * 0.6), 16, 34);
        long back = level.getGameTime() + 160;
        Vec3 vel = null;
        boolean first = true;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos q = f0.offset(dx, 0, dz);
                BlockState st;
                BlockPos start;
                if (LuxGround.liftable(level, q)) {
                    st = LuxGround.tear(level, q, back);              // the block itself comes out of the floor
                    start = q;
                } else if (dx == 0 && dz == 0) {
                    st = LuxGround.basalt();                          // nothing to tear here: a rock of its own volcano
                    start = q.above();
                } else continue;
                if (vel == null) vel = LuxRocks.lob(Vec3.atBottomCenterOf(start), to, ticks);
                LuxRocks.chunk(level, start, st, vel, 0.085F, 0.85F, first ? (lv, at) -> rockLand(lv, m, at, mad) : null);
                first = false;
            }
        }
        sound(level, f0, ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 2F, 1.3F);
    }

    private static void rockLand(ServerLevel level, LuxtructosaurusEntity m, Vec3 at, boolean mad) {
        if (quiet(m)) return;
        sound(level, BlockPos.containing(at), ACSoundRegistry.TEPHRA_HIT, 2F, 0.9F);
        Powers.shake(level, at, 10, 0.5F, 8);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.5, at.z, 6, 0.6, 0.3, 0.6, 0.02);
        for (LivingEntity v : foes(level, at, 2.8, 3)) {
            Vec3 rel = v.position().subtract(at).multiply(1, 0, 1);
            if (rel.length() > 2.8) continue;
            hurt(level, m, v, mad ? 1.25F : 1.0F);
            fling(v, rel.lengthSqr() < 1e-4 ? Vec3.ZERO : rel.normalize().scale(0.8), 0.5);
        }
    }

    // ------------------------------------------------------------------ magma wave

    /**
     * It stomps, and a wall of primordial magma blocks, six tall, rolls out from it along the ground, a block every two ticks; it cannot be jumped, only outrun or climbed over. Enraged, it stomps
     * again and a second wall follows.
     */
    /** How many blocks tall the wall of the wave stands. */
    private static final int WAVE_HEIGHT = 6;

    static int magmaWave(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        int waves = mad ? 2 : 1;
        hold(s, now, waves * 50);
        faceAt(s, nearest(m, ps), 6F);
        int start = (int) Math.ceil(m.getBbWidth() * 0.5) + 2;
        for (int w = 0; w < waves; w++) {
            long stomp = now + w * 50L;
            at(s, stomp, () -> {
                play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
                sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 0.8F);
            });
            at(s, stomp + 30, () -> {                                // the stomp lands at its tick 30
                Vec3 c = m.position();
                Set<UUID> hit = new HashSet<>();
                long t0 = level.getGameTime();
                sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 4F, 0.7F);
                for (int r = start; r <= 26; r++) {
                    int rr = r;
                    at(s, t0 + (r - start) * 2L, () -> waveStep(level, m, c, rr, hit, mad));
                }
            });
        }
        return (waves - 1) * 50 + 30 + (26 - start) * 2 + 15;
    }

    private static void waveStep(ServerLevel level, LuxtructosaurusEntity m, Vec3 c, int r, Set<UUID> hit, boolean mad) {
        long until = level.getGameTime() + 3;
        int y0 = Mth.floor(c.y);
        int n = (int) Math.ceil(Math.PI * 2 * r * 1.2);
        Set<Long> done = new HashSet<>();
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            BlockPos f = LuxGround.floor(level, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, y0);
            if (f == null || !done.add(f.asLong())) continue;
            if (LuxGround.ours(level, f)) LuxGround.put(level, f, LuxGround.magma(), until);        // the last ring still standing here: it stays a moment
            else for (int k = 1; k <= WAVE_HEIGHT; k++) if (!LuxGround.raise(level, f.above(k - 1), LuxGround.magma(), until)) break;
        }
        if (r % 3 == 0) sound(level, BlockPos.containing(c), ACSoundRegistry.LUXTRUCTOSAURUS_STEP, 2F, 0.6F + r / 40F);
        for (LivingEntity v : foes(level, c, r + 1.5, 4)) {
            Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
            if (Math.abs(rel.length() - r) > 1.2 || v.getY() > c.y + WAVE_HEIGHT + 1 || !hit.add(v.getUUID())) continue;   // only above the wall is clear
            LuxFight.magmaHurt(level, m, v, mad ? 1.5F : 1.2F);
            fling(v, rel.lengthSqr() < 1e-4 ? Vec3.ZERO : rel.normalize(), 0.7);
        }
    }

    // ------------------------------------------------------------------ lava spit

    /** Its breath (the mod's own, burning ahead of it), and tephra spat from its jaws in a fan, each bending toward one of you. */
    static int spit(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        play(m, LuxtructosaurusEntity.ANIMATION_SPEW_FLAMES);
        hold(s, now, 80);
        faceAt(s, nearest(m, ps), 4F);
        int shots = mad ? 10 : 7;
        for (int k = 0; k < shots; k++) {
            int kk = k;
            at(s, now + 14 + k * 6L, () -> spitOne(level, m, kk, mad));
        }
        return 85;
    }

    private static void spitOne(ServerLevel level, LuxtructosaurusEntity m, int k, boolean mad) {
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty()) return;
        ServerPlayer p = ps.get(k % ps.size());
        Vec3 f = facing(m);
        Vec3 head = m.headPart.centeredPosition();
        Vec3 dir = turn(f, (level.random.nextDouble() - 0.5) * 0.9).add(0, 0.5, 0).normalize();
        sound(level, BlockPos.containing(head), ACSoundRegistry.TEPHRA_WHISTLE, 2F, 1.2F);
        LuxRocks.tephra(level, m, head.add(f.scale(2)), dir, 1.5F, 1.2F + level.random.nextFloat() * 0.6F, p, (lv, at) -> spitLand(lv, m, at, mad));
    }

    private static void spitLand(ServerLevel level, LuxtructosaurusEntity m, Vec3 at, boolean mad) {
        if (quiet(m)) return;
        sound(level, BlockPos.containing(at), ACSoundRegistry.TEPHRA_HIT, 2F, 1.1F);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(RED, at.x, at.y + 0.4, at.z, 10, 0.6, 0.3, 0.6, 0);
        for (LivingEntity v : foes(level, at, 2.8, 3)) {
            Vec3 rel = v.position().subtract(at);
            if (rel.length() > 3) continue;
            hurt(level, m, v, mad ? 0.9F : 0.65F);
            fling(v, rel.horizontalDistanceSqr() < 1e-4 ? Vec3.ZERO : rel.multiply(1, 0, 1).normalize().scale(0.6), 0.4);
        }
        BlockPos f = LuxGround.floor(level, at.x, at.z, Mth.floor(at.y));
        if (f != null) LuxGround.lay(level, f, LuxGround.magma(), level.getGameTime() + 60);
    }

    // ------------------------------------------------------------------ roar slam

    /** Its roar: at its height the air throws everyone back (harder the nearer), the floor flies, and those within ten are struck and stunned. */
    static int roarSlam(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        hold(s, now, 60);
        faceAt(s, nearest(m, ps), 6F);
        at(s, now + 12, () -> {
            Vec3 c = m.position();
            Powers.shake(level, c, 36, 1.6F, 30);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 4F, 0.6F);
            List<ServerPlayer> close = new ArrayList<>();
            for (LivingEntity v : foes(level, c, 32, 8)) {
                Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
                double d = rel.length();
                if (d > 32) continue;
                double k = 1 - d / 32;
                fling(v, (d < 1e-3 ? new Vec3(1, 0, 0) : rel.normalize()).scale(0.4 + 2.4 * k), 0.35 + 0.45 * k);
                if (d > 10) continue;
                hurt(level, m, v, mad ? 0.9F : 0.65F);
                if (v instanceof ServerPlayer p) close.add(p);
            }
            // stunned once the throw has carried them (a stun holds them still, and would hold them here)
            at(s, level.getGameTime() + 12, () -> close.forEach(p -> {
                if (p.isAlive()) stun(level, p);
            }));
            debris(level, m.blockPosition().below(), 10, 1.1, LuxGround.basalt(), LuxGround.magma());
        });
        return 65;
    }

    // ------------------------------------------------------------------ shared

    /** Dead, or held by a scene: what it threw lands without harm. */
    private static boolean quiet(LuxtructosaurusEntity m) {
        return !m.isAlive() || LuxDirector.busy(m);
    }

    /** Where any tephra of its own comes down (its roar's, Ash Rain's): the mod's blast without the broken blocks, bigger with the rock. */
    static void tephraBlast(ServerLevel level, LuxtructosaurusEntity m, Vec3 at, float scale) {
        double r = 1.0 + scale;
        sound(level, BlockPos.containing(at), ACSoundRegistry.TEPHRA_HIT, 1.5F + scale * 0.5F, 1.0F);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ACParticleRegistry.TEPHRA.get(), at.x, at.y + 0.5, at.z, 8, 0.5, 0.3, 0.5, 0.1);
        if (quiet(m)) return;                                         // under a scene (its roar's rain) it lands, and harms no one
        for (LivingEntity v : foes(level, at, r, r)) {
            Vec3 rel = v.position().subtract(at);
            if (rel.length() > r + 0.5) continue;
            hurt(level, m, v, 0.35F + 0.25F * scale);
            fling(v, rel.horizontalDistanceSqr() < 1e-4 ? Vec3.ZERO : rel.multiply(1, 0, 1).normalize().scale(0.5), 0.35);
        }
    }

    /** {@code n} falling blocks thrown up and out from over the floor block {@code base}, each one of {@code states}. */
    static void debris(ServerLevel level, BlockPos base, int n, double speed, BlockState... states) {
        for (int i = 0; i < n; i++) {
            double a = level.random.nextDouble() * Math.PI * 2;
            BlockPos at = base.offset((int) Math.round(Math.cos(a) * 1.5), 1 + level.random.nextInt(2), (int) Math.round(Math.sin(a) * 1.5));
            double k = speed * (0.6 + level.random.nextDouble() * 0.6);
            Vec3 vel = new Vec3(Math.cos(a) * k, 0.5 + level.random.nextDouble() * 0.5, Math.sin(a) * k);
            LuxRocks.chunk(level, at, states[level.random.nextInt(states.length)], vel, 0F, 0F, null);
        }
    }
}
