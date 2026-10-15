package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.bark.BarkDirector;
import com.groid.cinematics.geckolib.host.Grasp;
import com.groid.cinematics.geckolib.host.Telegraphs;
import com.groid.cinematics.lore.helvar.army.Abilities;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Helvar's own attacks, on top of Block Factory's moveset. Every one is shown on the floor before it lands (a soul decal, closing in).
 * <ul>
 * <li><b>His blows, followed through.</b> Block Factory's swings are his; what they leave behind is ours. A <b>leap</b> lands in a
 *     <i>shockwave</i> of soul fire rolling out along the floor (jump it). A <b>heavy blow</b> splits the floor: a <i>fissure</i> erupts
 *     forward from where his sword went in. A <b>combo</b> looses <i>soul blades</i> at whoever is furthest. A <b>thrust</b> leaves a
 *     spectral <i>lance</i> running on through the line.</li>
 * <li><b>Soul Pillars.</b> Three rings close under each of you in turn, and soul fire erupts from each: keep moving.</li>
 * <li><b>The Ledger Lines.</b> He writes lines of ink across the floor through where you stand; they burn a breath later. Step off them.</li>
 * <li><b>Candlefall.</b> Blue candle-fire falls from the dark onto rings round each of you and across the hall, and keeps burning.</li>
 * <li><b>Grasp of the Kept.</b> A soul tentacle rises under one of you (two, for the Echo), grips, and drinks. Cut it down.</li>
 * <li><b>Soul Nova</b> (his second life and the Echo, below 60%). He stands, the hall's souls pour into him, and a ring as wide as the
 *     blast closes on him: be outside it, or behind something, when it ends.</li>
 * </ul>
 * One cast at a time, every 9 s in his first life, 7 s in his second, 5.5 s as the Echo; he stands for the cast (his own blows wait).
 */
public final class HelvarAttacks {
    /** What one of his casts or follow-throughs takes, before its own weight: a little more each life. */
    private static final float BASE = 9F;
    private static final String[] CASTS = {"pillars", "lines", "candlefall", "grasp", "nova"};

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next, busyUntil, nextNova, nextFollow;
        String last = "", body = "";
    }

    private static final Map<UnderworldKnightEntity, State> STATES = new WeakHashMap<>();

    private HelvarAttacks() {}

    /** Mid-cast: he stands, and no other move of ours starts. */
    static boolean busy(UnderworldKnightEntity h, long now) {
        State s = STATES.get(h);
        return s != null && now < s.busyUntil;
    }

    /** The Echo stands up out of the floor: a short shockwave where he lands. */
    static void arrive(ServerLevel level, UnderworldKnightEntity h) {
        State s = STATES.computeIfAbsent(h, k -> new State());
        shockwave(level, h, s, h.position(), BASE * 1.35F * 0.6F, 8, level.getGameTime());
    }

    static void end(UnderworldKnightEntity h) {
        STATES.remove(h);
    }

    /** Once a tick in the fight. {@code free}: no other move of ours is under way, a cast may start. */
    static void tick(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, boolean echo, int phase, long now, boolean free) {
        State s = STATES.computeIfAbsent(h, k -> {
            State n = new State();
            n.next = now + 20 * 6;
            return n;
        });
        for (int i = 0; i < s.tasks.size(); ) {
            Task t = s.tasks.get(i);
            if (now >= t.at) {
                s.tasks.remove(i);
                if (h.isAlive()) t.run.run();
            } else i++;
        }
        followThrough(level, h, s, ps, echo, phase, now);
        if (now < s.busyUntil) {
            HelvarFight.still(h);
            return;
        }
        if (!free || now < s.next || ps.isEmpty()) return;
        String pick = pick(level, h, s, echo, phase, now);
        if (pick == null) return;
        cast(level, h, s, pick, ps, echo, phase, now);
        s.next = now + (echo ? 110 : phase == 2 || phase == 3 ? 140 : 180) + level.random.nextInt(40);
    }

    private static String pick(ServerLevel level, UnderworldKnightEntity h, State s, boolean echo, int phase, long now) {
        List<String> can = new ArrayList<>();
        for (String c : CASTS) {
            if (c.equals(s.last)) continue;
            if (c.equals("grasp") && !Grasp.available()) continue;
            if (c.equals("nova") && (!(echo || phase >= 2) || h.getHealth() > h.getMaxHealth() * 0.6F || now < s.nextNova)) continue;
            if (c.equals("candlefall") && !(echo || phase >= 2) && level.random.nextBoolean()) continue;     // rarer in his first life
            can.add(c);
        }
        if (can.contains("nova")) return "nova";                     // the moment it is open to him, he takes it
        return can.isEmpty() ? null : can.get(level.random.nextInt(can.size()));
    }

    /** Dev and the scheduler: one cast now. */
    static boolean cast(ServerLevel level, UnderworldKnightEntity h, String what, List<ServerPlayer> ps, boolean echo, int phase) {
        long now = level.getGameTime();
        State s = STATES.computeIfAbsent(h, k -> new State());
        return cast(level, h, s, what, ps, echo, phase, now);
    }

    private static boolean cast(ServerLevel level, UnderworldKnightEntity h, State s, String what, List<ServerPlayer> ps, boolean echo, int phase, long now) {
        if (ps.isEmpty()) return false;
        float dmg = BASE * (echo ? 1.35F : phase >= 2 ? 1.2F : 1F);
        s.last = what;
        switch (what) {
            case "pillars" -> pillars(level, h, s, ps, dmg, echo, now);
            case "lines" -> lines(level, h, s, ps, dmg, echo || phase >= 2, now);
            case "candlefall" -> candlefall(level, h, s, ps, dmg, echo || phase >= 2, now);
            case "grasp" -> grasp(level, h, s, ps, echo, now);
            case "nova" -> nova(level, h, s, ps, dmg, now);
            case "shockwave" -> shockwave(level, h, s, h.position(), dmg * 0.8F, 20, now);
            case "fissure" -> fissure(level, h, s, dmg, now);
            case "blades" -> blades(level, h, s, ps, dmg * 0.7F, echo ? 5 : 3, now);
            case "lance" -> lance(level, h, s, dmg, now);
            default -> {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ his own blows, followed through

    /** Block Factory's state machine says what he just did; when a blow ends, what it leaves behind begins. */
    private static void followThrough(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, boolean echo, int phase, long now) {
        String was = s.body, state = h.getState().name();
        if (state.equals(was)) return;
        s.body = state;
        if (now < s.nextFollow || ps.isEmpty()) return;
        boolean late = echo || phase >= 2;
        float dmg = BASE * (echo ? 1.35F : late ? 1.2F : 1F);
        String fired = null;
        if (was.startsWith("jump_attack") && !state.startsWith("jump_attack")) {
            shockwave(level, h, s, h.position(), dmg * 0.8F, echo ? 24 : 18, now);
            fired = "shockwave";
        } else if (was.equals("heavy_attack") || was.equals("light_heavy_attack")) {
            fissure(level, h, s, dmg, now);
            fired = "fissure";
        } else if (late && was.startsWith("combo_attack") && !state.startsWith("combo_attack")) {
            blades(level, h, s, ps, dmg * 0.7F, echo ? 5 : 3, now);
            fired = "blades";
        } else if (late && was.equals("thrust_attack")) {
            lance(level, h, s, dmg, now);
            fired = "lance";
        }
        if (fired != null) s.nextFollow = now + (echo ? 40 : 60);
    }

    /** A ring of soul fire rolls out along the floor from {@code at}; it burns what is standing on the floor where it passes (jump it). */
    static void shockwave(ServerLevel level, UnderworldKnightEntity h, State s, Vec3 at, float dmg, int reach, long now) {
        Set<UUID> hit = new HashSet<>();
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 0.6F);
        level.playSound(null, BlockPos.containing(at), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.8F, 1.6F);
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            s.tasks.add(new Task(now + k, () -> {
                int n = Math.max(12, (int) (r * 5));
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x + Math.cos(a) * r, at.y + 0.15, at.z + Math.sin(a) * r, 1, 0, 0.12, 0, 0.01);
                }
                for (LivingEntity v : victims(level, h, at, r + 0.8, 1.6)) {
                    double d = v.position().subtract(at).horizontalDistance();
                    if (d < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    hurt(h, v, dmg, at, 0.5, 0.55);
                }
            }));
        }
    }

    /** From where his sword went into the floor, the floor splits forward: soul fire erupting in a line. */
    private static void fissure(ServerLevel level, UnderworldKnightEntity h, State s, float dmg, long now) {
        Vec3 fwd = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 from = h.position();
        Set<UUID> hit = new HashSet<>();
        for (int k = 0; k < 9; k++) {
            Vec3 at = ground(level, h, from.add(fwd.scale(2.5 + k * 1.8)));
            if (at == null) break;
            s.tasks.add(new Task(now + 2 + k * 2, () -> {
                column(level, at, 2.8, 26);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 4, 0.4, 0.2, 0.4, 0.02);
                level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.9F, 0.5F);
                for (LivingEntity v : victims(level, h, at, 1.6, 2.5)) if (hit.add(v.getUUID())) hurt(h, v, dmg * 0.9F, at, 0.2, 0.75);
            }));
        }
    }

    /** Soul blades, shown over his head for a moment, then thrown at the furthest of you. */
    private static void blades(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, float dmg, int n, long now) {
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return;
        targets.sort((a, b) -> Double.compare(b.distanceToSqr(h), a.distanceToSqr(h)));
        level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 2F, 0.5F);
        for (int i = 0; i < n; i++) {
            ServerPlayer t = targets.get(i % targets.size());
            double a = (i - (n - 1) / 2.0) * 0.6;
            Vec3 start = h.position().add(Vec3.directionFromRotation(0, h.getYRot() + 90).scale(Math.sin(a) * 2.2)).add(0, 4.2 + Math.cos(a) * 0.6, 0);
            for (int w = 0; w < 10; w += 2) {
                int ww = w;
                s.tasks.add(new Task(now + ww, () -> level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, start.x, start.y, start.z, 3, 0.08, 0.3, 0.08, 0.0)));
            }
            s.tasks.add(new Task(now + 10 + i * 3, () -> {
                Vec3 aim = t.isAlive() ? t.position().add(0, 1.0, 0) : start.add(Vec3.directionFromRotation(0, h.getYRot()).scale(10));
                Vec3 dir = aim.subtract(start).normalize();
                level.playSound(null, BlockPos.containing(start), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.4F, 0.6F);
                fly(level, h, s, start, dir, dmg, level.getGameTime(), 0);
            }));
        }
    }

    /** One soul blade in flight: 1.4 blocks a tick, until it strikes something or a wall, or has gone 40 blocks. */
    private static void fly(ServerLevel level, UnderworldKnightEntity h, State s, Vec3 at, Vec3 dir, float dmg, long now, int step) {
        Vec3 next = at.add(dir.scale(1.4));
        if (step > 28 || !level.getBlockState(BlockPos.containing(next)).getCollisionShape(level, BlockPos.containing(next)).isEmpty()) {
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 8, 0.2, 0.2, 0.2, 0.04);
            return;
        }
        for (int i = 0; i < 4; i++) {
            Vec3 p = at.add(dir.scale(0.35 * i));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, next.x, next.y, next.z, 1, 0, 0, 0, 0);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(next, next).inflate(0.9), v -> isFoe(h, v))) {
            hurt(h, v, dmg, at, 0.4, 0.2);
            level.sendParticles(ParticleTypes.SOUL, next.x, next.y, next.z, 12, 0.3, 0.3, 0.3, 0.06);
            return;
        }
        s.tasks.add(new Task(now + 1, () -> fly(level, h, s, next, dir, dmg, now + 1, step + 1)));
    }

    /** His thrust runs on as a spectral lance: the line ahead of him, shown for a breath, then struck through. */
    private static void lance(ServerLevel level, UnderworldKnightEntity h, State s, float dmg, long now) {
        Vec3 fwd = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 from = h.position().add(0, 1.6, 0);
        for (int k = 2; k <= 16; k += 2) {
            Vec3 at = from.add(fwd.scale(k));
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.0);
        }
        s.tasks.add(new Task(now + 8, () -> {
            Set<UUID> hit = new HashSet<>();
            level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 1.6F, 0.6F);
            for (double k = 1.5; k <= 18; k += 0.5) {
                Vec3 at = from.add(fwd.scale(k));
                if (!level.getBlockState(BlockPos.containing(at)).getCollisionShape(level, BlockPos.containing(at)).isEmpty()) break;
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.01);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.9), v -> isFoe(h, v)))
                    if (hit.add(v.getUUID())) hurt(h, v, dmg, h.position(), 0.9, 0.2);
            }
        }));
    }

    // ------------------------------------------------------------------ his casts

    /** Three rings close under each of you in turn; soul fire erupts from each. */
    private static void pillars(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, float dmg, boolean echo, long now) {
        s.busyUntil = now + 24;
        HelvarFight.settle(h);
        level.playSound(null, h.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 2F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 3, h.getZ(), 40, 0.5, 1.2, 0.5, 0.05);
        int waves = echo ? 4 : 3;
        for (ServerPlayer p : ps) {
            if (p.isCreative()) continue;
            for (int w = 0; w < waves; w++) {
                s.tasks.add(new Task(now + w * 14, () -> {
                    if (!p.isAlive()) return;
                    Vec3 at = ground(level, h, p.position());
                    if (at == null) return;
                    SoulFx.decal(level, at, 1.7F, 18);
                    level.playSound(null, BlockPos.containing(at), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.6F);
                    s.tasks.add(new Task(level.getGameTime() + 18, () -> {
                        column(level, at, 4.5, 40);
                        SoulFx.flame(level, at, 1.2F, 14);
                        level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.4F, 0.4F);
                        for (LivingEntity v : victims(level, h, at, 1.7, 3.5)) hurt(h, v, dmg * 0.8F, at, 0.1, 0.85);
                    }));
                }));
            }
        }
    }

    /** He writes lines of ink across the floor through where you stand; a breath later they burn. */
    private static void lines(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, float dmg, boolean late, long now) {
        s.busyUntil = now + 36;
        HelvarFight.settle(h);
        BarkDirector.cue(h, "f_lines");
        level.playSound(null, h.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 3F, 0.5F);
        int n = (late ? 4 : 3) + (ps.size() > 2 ? 1 : 0);
        List<Vec3> spots = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ServerPlayer p = ps.get(i % ps.size());
            double a = level.random.nextDouble() * Math.PI;
            Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
            for (double k = -18; k <= 18; k += 2.4) {
                Vec3 at = ground(level, h, p.position().add(dir.scale(k + level.random.nextDouble() * 0.4)));
                if (at == null || at.subtract(h.position()).horizontalDistance() > 40) continue;
                spots.add(at);
                SoulFx.decal(level, at, 1.3F, 34);
                level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.1, at.z, 2, 0.4, 0.02, 0.4, 0.0);
            }
        }
        s.tasks.add(new Task(now + 34, () -> {
            Set<UUID> hit = new HashSet<>();
            level.playSound(null, h.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3F, 0.5F);
            for (Vec3 at : spots) {
                column(level, at, 2.2, 10);
                for (LivingEntity v : victims(level, h, at, 1.4, 2.5)) if (hit.add(v.getUUID())) hurt(h, v, dmg, at, 0.2, 0.5);
            }
        }));
    }

    /** Blue candle-fire falls from the dark: on and round each of you, and across the hall; where it lands it keeps burning a while. */
    private static void candlefall(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, float dmg, boolean late, long now) {
        s.busyUntil = now + 20;
        HelvarFight.settle(h);
        BarkDirector.cue(h, "f_candlefall");
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3F, 0.6F);
        List<Vec3> spots = new ArrayList<>();
        for (ServerPlayer p : ps) {
            if (p.isCreative()) continue;
            spots.add(p.position());
            Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(16);
            spots.add(p.position().add(lead).add((level.random.nextDouble() - 0.5) * 5, 0, (level.random.nextDouble() - 0.5) * 5));
        }
        int scatter = late ? 12 : 8;
        for (int i = 0; i < scatter; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 4 + level.random.nextDouble() * 16;
            spots.add(h.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
        }
        for (int i = 0; i < spots.size(); i++) {
            Vec3 at = ground(level, h, spots.get(i));
            if (at == null) continue;
            int land = 26 + i * 3;
            SoulFx.decal(level, at, 1.8F, land);
            // the flame seen falling for the last half second
            for (int f = 6; f >= 1; f--) {
                int ff = f;
                s.tasks.add(new Task(now + land - ff, () -> level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + ff * 1.6, at.z, 6, 0.15, 0.3, 0.15, 0.0)));
            }
            s.tasks.add(new Task(now + land, () -> {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.2, at.z, 30, 0.6, 0.2, 0.6, 0.12);
                level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5, at.z, 8, 0.4, 0.3, 0.4, 0.05);
                level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.7F, 1.5F);
                Telegraphs.fire(level, h, at, 1.4, 20 * 4);
                for (LivingEntity v : victims(level, h, at, 1.8, 2.5)) hurt(h, v, dmg * 0.9F, at, 0.3, 0.3);
            }));
        }
    }

    /** A soul tentacle rises under one of you (two for the Echo): shown first, then it grips and drinks until it is cut down. */
    private static void grasp(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, boolean echo, long now) {
        s.busyUntil = now + 20;
        HelvarFight.settle(h);
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        java.util.Collections.shuffle(targets, new java.util.Random(level.random.nextLong()));
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 2F, 0.7F);
        for (int i = 0; i < Math.min(echo ? 2 : 1, targets.size()); i++) {
            ServerPlayer p = targets.get(i);
            Vec3 at = ground(level, h, p.position());
            if (at == null) continue;
            SoulFx.decal(level, at, 1.6F, 22);
            s.tasks.add(new Task(now + 22, () -> {
                // it rises where it was shown: step off the ring and it grips nothing
                if (!p.isAlive() || p.position().subtract(at).horizontalDistance() > 1.9) {
                    column(level, at, 2.5, 20);
                    return;
                }
                Grasp.grab(level, h, p, at, 20 * 4, 0.04F);
            }));
        }
    }

    /** He stands; the hall's souls pour into him; a ring as wide as the blast closes on him. Outside it, or out of his sight, when it ends. */
    private static void nova(ServerLevel level, UnderworldKnightEntity h, State s, List<ServerPlayer> ps, float dmg, long now) {
        int wind = 64;
        double reach = 12;
        s.busyUntil = now + wind + 10;
        s.nextNova = now + 20 * 40;
        HelvarFight.settle(h);
        BarkDirector.cue(h, "nothing");                       // "I told you. Nothing that comes to me ever leaves."
        SoulFx.decal(level, h.position(), (float) reach, wind);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.5F);
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3F, 0.5F);
        Vec3 c = h.position();
        for (int t = 0; t < wind; t += 3) {
            int tt = t;
            s.tasks.add(new Task(now + t, () -> {
                // souls drawn in from the edge of the blast
                for (int i = 0; i < 10; i++) {
                    double a = level.random.nextDouble() * Math.PI * 2, r = reach + 2;
                    Vec3 from = c.add(Math.cos(a) * r, 0.5 + level.random.nextDouble() * 4, Math.sin(a) * r);
                    Vec3 dir = c.add(0, 2.2, 0).subtract(from).normalize();
                    level.sendParticles(ParticleTypes.SOUL, from.x, from.y, from.z, 0, dir.x, dir.y, dir.z, 0.9);
                }
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 2.2, c.z, 4 + tt / 4, 0.3 + tt * 0.01, 0.3 + tt * 0.01, 0.3 + tt * 0.01, 0.01);
            }));
        }
        s.tasks.add(new Task(now + wind, () -> {
            level.playSound(null, h.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
            level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3F, 0.5F);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 1.5, c.z, 300, reach * 0.5, 1.5, reach * 0.5, 0.25);
            level.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 2, c.z, 1, 0, 0, 0, 0);
            for (LivingEntity v : victims(level, h, c, reach, 6)) {
                if (!h.hasLineOfSight(v)) continue;           // behind a pillar, behind a banner: spared
                hurt(h, v, dmg * 2.4F, c, 1.6, 0.6);
            }
        }));
    }

    // ------------------------------------------------------------------ what they share

    /** A pillar of soul fire standing {@code height} blocks over {@code at}. */
    private static void column(ServerLevel level, Vec3 at, double height, int n) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + height * 0.5, at.z, n, 0.25, height * 0.35, 0.25, 0.04);
        level.sendParticles(ParticleTypes.SOUL, at.x, at.y + height * 0.8, at.z, Math.max(2, n / 6), 0.3, 0.4, 0.3, 0.05);
    }

    /** The floor under {@code p} (his hall's floor, near his feet), or null if there is none. */
    private static Vec3 ground(ServerLevel level, UnderworldKnightEntity h, Vec3 p) {
        BlockPos at = HelvarFight.floor(level, h, p.x, p.z);
        return at == null ? null : new Vec3(p.x, at.getY(), p.z);
    }

    private static boolean isFoe(UnderworldKnightEntity h, LivingEntity v) {
        if (v == h || !v.isAlive() || Abilities.helvars(v)) return false;
        return !(v instanceof Player p) || !(p.isCreative() || p.isSpectator());
    }

    /** Who stands within {@code r} (across the floor) and {@code up} (above and below) of {@code at}: not his, not a creative player. */
    private static List<LivingEntity> victims(ServerLevel level, UnderworldKnightEntity h, Vec3 at, double r, double up) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, up, r),
                v -> isFoe(h, v) && v.position().subtract(at).horizontalDistance() <= r);
    }

    /** One of his blows by soul fire: armour counts; each of his hazards strikes through the last one's grace. */
    private static void hurt(UnderworldKnightEntity h, LivingEntity v, float dmg, Vec3 from, double push, double lift) {
        v.invulnerableTime = 0;
        if (!v.hurt(h.damageSources().mobAttack(h), dmg)) return;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        v.push(away.x, lift, away.z);
        v.hurtMarked = true;
        v.setSecondsOnFire(0);
    }
}
