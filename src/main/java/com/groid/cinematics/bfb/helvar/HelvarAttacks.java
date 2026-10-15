package com.groid.cinematics.bfb.helvar;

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
 * The shapes Helvar's attacks take: soul fire on the floor, shown first (a soul decal closing in), landing a breath later. {@link HelvarFight}
 * decides which of them each of his lives uses and when; this holds their timelines and what they hit.
 * <ul>
 * <li>Lord of the Nether: <b>Candlefall</b> (blue fire falling on and round each of you), <b>Soul Pillars</b> (rings closing under each of
 *     you in turn, erupting), and his heavy blow's <b>fissure</b>.</li>
 * <li>Undead: his leap lands in a rolling <b>shockwave</b> (jump it).</li>
 * <li>The Echo: <b>Grasp</b> (a soul tentacle under one of you), <b>Soul Nova</b> (a ring as wide as the blast closing on him; be out of it
 *     or out of his sight), his combo's <b>soul blades</b> and his thrust's spectral <b>lance</b>.</li>
 * </ul>
 */
public final class HelvarAttacks {
    /** What a blow of soul fire takes, before its own weight. */
    static final float BASE = 9F;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long nextFollow;
        String body = "";
    }

    private static final Map<UnderworldKnightEntity, State> STATES = new WeakHashMap<>();

    private HelvarAttacks() {}

    private static State state(UnderworldKnightEntity h) {
        return STATES.computeIfAbsent(h, k -> new State());
    }

    static void end(UnderworldKnightEntity h) {
        STATES.remove(h);
    }

    /** Once a tick in the fight: what is due lands. */
    static void tick(UnderworldKnightEntity h, long now) {
        State s = state(h);
        for (int i = 0; i < s.tasks.size(); ) {
            Task t = s.tasks.get(i);
            if (now >= t.at) {
                s.tasks.remove(i);
                if (h.isAlive()) t.run.run();
            } else i++;
        }
    }

    private static void at(UnderworldKnightEntity h, long when, Runnable r) {
        state(h).tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ his own blows, followed through

    /**
     * Block Factory's state machine says what he just did; when one of the life's blows ends, what it leaves behind begins (one every
     * few seconds at most). {@code life}: {@link HelvarFight#LORD}, {@link HelvarFight#UNDEAD} or {@link HelvarFight#ECHO_LIFE}.
     */
    static void followThrough(ServerLevel level, UnderworldKnightEntity h, int life, List<ServerPlayer> ps, boolean allowed, long now) {
        State s = state(h);
        String was = s.body, now_ = h.getState().name();
        if (now_.equals(was)) return;
        s.body = now_;
        if (!allowed || now < s.nextFollow || ps.isEmpty()) return;
        float dmg = damage(life);
        boolean fired = false;
        if (life == HelvarFight.LORD && (was.equals("heavy_attack") || was.equals("light_heavy_attack"))) {
            fissure(level, h, dmg);
            fired = true;
        } else if (life == HelvarFight.UNDEAD && was.startsWith("jump_attack") && !now_.startsWith("jump_attack")) {
            shockwave(level, h, h.position(), dmg * 0.8F, 18);
            fired = true;
        } else if (life == HelvarFight.ECHO_LIFE && was.startsWith("combo_attack") && !now_.startsWith("combo_attack")) {
            blades(level, h, ps, dmg * 0.7F, 3);
            fired = true;
        } else if (life == HelvarFight.ECHO_LIFE && was.equals("thrust_attack")) {
            lance(level, h, dmg);
            fired = true;
        }
        if (fired) s.nextFollow = now + 160;
    }

    static float damage(int life) {
        return BASE * (life == HelvarFight.ECHO_LIFE ? 1.35F : life == HelvarFight.UNDEAD ? 1.2F : 1F);
    }

    /** A ring of soul fire rolls out along the floor from {@code at}; it burns what is standing on the floor where it passes (jump it). */
    static void shockwave(ServerLevel level, UnderworldKnightEntity h, Vec3 at, float dmg, int reach) {
        long now = level.getGameTime();
        Set<UUID> hit = new HashSet<>();
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            at(h, now + k, () -> {
                int n = Math.max(12, (int) (r * 4));
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x + Math.cos(a) * r, at.y + 0.15, at.z + Math.sin(a) * r, 1, 0, 0.1, 0, 0.01);
                }
                for (LivingEntity v : victims(level, h, at, r + 0.8, 1.6)) {
                    double d = v.position().subtract(at).horizontalDistance();
                    if (d < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    hurt(h, v, dmg, at, 0.5, 0.55);
                }
            });
        }
    }

    /** From where his sword went into the floor, the floor splits forward: soul fire erupting in a line. */
    static void fissure(ServerLevel level, UnderworldKnightEntity h, float dmg) {
        long now = level.getGameTime();
        Vec3 fwd = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 from = h.position();
        Set<UUID> hit = new HashSet<>();
        for (int k = 0; k < 9; k++) {
            Vec3 at = ground(level, h, from.add(fwd.scale(2.5 + k * 1.8)));
            if (at == null) break;
            at(h, now + 2 + k * 2, () -> {
                column(level, at, 2.8, 20);
                level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.8F, 0.5F);
                for (LivingEntity v : victims(level, h, at, 1.6, 2.5)) if (hit.add(v.getUUID())) hurt(h, v, dmg * 0.9F, at, 0.2, 0.75);
            });
        }
    }

    /** Soul blades, shown over his head for a moment, then thrown at the furthest of you. */
    static void blades(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg, int n) {
        long now = level.getGameTime();
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return;
        targets.sort((a, b) -> Double.compare(b.distanceToSqr(h), a.distanceToSqr(h)));
        level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 2F, 0.5F);
        for (int i = 0; i < n; i++) {
            ServerPlayer t = targets.get(i % targets.size());
            double a = (i - (n - 1) / 2.0) * 0.6;
            Vec3 start = h.position().add(Vec3.directionFromRotation(0, h.getYRot() + 90).scale(Math.sin(a) * 2.2)).add(0, 4.2 + Math.cos(a) * 0.6, 0);
            for (int w = 0; w < 10; w += 2)
                at(h, now + w, () -> level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, start.x, start.y, start.z, 3, 0.08, 0.3, 0.08, 0.0));
            at(h, now + 10 + i * 3, () -> {
                Vec3 aim = t.isAlive() ? t.position().add(0, 1.0, 0) : start.add(Vec3.directionFromRotation(0, h.getYRot()).scale(10));
                level.playSound(null, BlockPos.containing(start), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.4F, 0.6F);
                fly(level, h, start, aim.subtract(start).normalize(), dmg, 0);
            });
        }
    }

    /** One soul blade in flight: 1.4 blocks a tick, until it strikes something or a wall, or has gone 40 blocks. */
    private static void fly(ServerLevel level, UnderworldKnightEntity h, Vec3 at, Vec3 dir, float dmg, int step) {
        Vec3 next = at.add(dir.scale(1.4));
        if (step > 28 || !level.getBlockState(BlockPos.containing(next)).getCollisionShape(level, BlockPos.containing(next)).isEmpty()) {
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 8, 0.2, 0.2, 0.2, 0.04);
            return;
        }
        for (int i = 0; i < 4; i++) {
            Vec3 p = at.add(dir.scale(0.35 * i));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(next, next).inflate(0.9), v -> isFoe(h, v))) {
            hurt(h, v, dmg, at, 0.4, 0.2);
            level.sendParticles(ParticleTypes.SOUL, next.x, next.y, next.z, 12, 0.3, 0.3, 0.3, 0.06);
            return;
        }
        at(h, level.getGameTime() + 1, () -> fly(level, h, next, dir, dmg, step + 1));
    }

    /** His thrust runs on as a spectral lance: the line ahead of him, shown for a breath, then struck through. */
    static void lance(ServerLevel level, UnderworldKnightEntity h, float dmg) {
        Vec3 fwd = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 from = h.position().add(0, 1.6, 0);
        for (int k = 2; k <= 16; k += 2) {
            Vec3 at = from.add(fwd.scale(k));
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.0);
        }
        at(h, level.getGameTime() + 8, () -> {
            Set<UUID> hit = new HashSet<>();
            level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 1.6F, 0.6F);
            for (double k = 1.5; k <= 18; k += 0.5) {
                Vec3 at = from.add(fwd.scale(k));
                if (!level.getBlockState(BlockPos.containing(at)).getCollisionShape(level, BlockPos.containing(at)).isEmpty()) break;
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.01);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.9), v -> isFoe(h, v)))
                    if (hit.add(v.getUUID())) hurt(h, v, dmg, h.position(), 0.9, 0.2);
            }
        });
    }

    // ------------------------------------------------------------------ his casts (each returns how long he stands for it)

    /** Three rings close under each of you in turn; soul fire erupts from each. */
    static int pillars(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        long now = level.getGameTime();
        level.playSound(null, h.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 2F, 0.5F);
        for (ServerPlayer p : ps) {
            if (p.isCreative()) continue;
            for (int w = 0; w < 3; w++) {
                at(h, now + w * 16, () -> {
                    if (!p.isAlive()) return;
                    Vec3 at = ground(level, h, p.position());
                    if (at == null) return;
                    SoulFx.decal(level, at, 1.7F, 18);
                    at(h, level.getGameTime() + 18, () -> {
                        column(level, at, 4.5, 36);
                        level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.4F);
                        for (LivingEntity v : victims(level, h, at, 1.7, 3.5)) hurt(h, v, dmg * 0.8F, at, 0.1, 0.85);
                    });
                });
            }
        }
        return 24;
    }

    /** Blue candle-fire falls from the dark: on and round each of you, and here and there across the hall; where it lands it burns a while. */
    static int candlefall(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        long now = level.getGameTime();
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3F, 0.6F);
        List<Vec3> spots = new ArrayList<>();
        for (ServerPlayer p : ps) {
            if (p.isCreative()) continue;
            spots.add(p.position());
            Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(16);
            spots.add(p.position().add(lead).add((level.random.nextDouble() - 0.5) * 5, 0, (level.random.nextDouble() - 0.5) * 5));
        }
        for (int i = 0; i < 5; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 4 + level.random.nextDouble() * 14;
            spots.add(h.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
        }
        for (int i = 0; i < spots.size(); i++) {
            Vec3 at = ground(level, h, spots.get(i));
            if (at == null) continue;
            int land = 26 + i * 3;
            SoulFx.decal(level, at, 1.8F, land);
            for (int f = 5; f >= 1; f--) {
                int ff = f;
                at(h, now + land - ff, () -> level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + ff * 1.8, at.z, 4, 0.12, 0.3, 0.12, 0.0));
            }
            at(h, now + land, () -> {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.2, at.z, 20, 0.5, 0.2, 0.5, 0.1);
                level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.6F, 1.5F);
                Telegraphs.fire(level, h, at, 1.4, 20 * 3);
                for (LivingEntity v : victims(level, h, at, 1.8, 2.5)) hurt(h, v, dmg * 0.9F, at, 0.3, 0.3);
            });
        }
        return 20;
    }

    /** A soul tentacle rises under one of you (shown first: step off the ring and it grips nothing); it grips and drinks until cut down. */
    static int grasp(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps) {
        if (!Grasp.available()) return 0;
        long now = level.getGameTime();
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return 0;
        ServerPlayer p = targets.get(level.random.nextInt(targets.size()));
        Vec3 at = ground(level, h, p.position());
        if (at == null) return 0;
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 2F, 0.7F);
        SoulFx.decal(level, at, 1.6F, 22);
        at(h, now + 22, () -> {
            if (!p.isAlive() || p.position().subtract(at).horizontalDistance() > 1.9) {
                column(level, at, 2.5, 16);
                return;
            }
            Grasp.grab(level, h, p, at, 20 * 4, 0.04F);
            HelvarFight.stole(level, h, p);
        });
        return 20;
    }

    /**
     * He stands; the hall's souls pour into him; a ring as wide as the blast closes on him. Outside it, or out of his sight, when it ends.
     * {@code souls}: the stolen souls he spends on it (each makes it heavier).
     */
    static int nova(ServerLevel level, UnderworldKnightEntity h, float dmg, int souls) {
        long now = level.getGameTime();
        int wind = 64;
        double reach = 12;
        SoulFx.decal(level, h.position(), (float) reach, wind);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.5F);
        Vec3 c = h.position();
        for (int t = 0; t < wind; t += 4) {
            at(h, now + t, () -> {
                for (int i = 0; i < 6; i++) {
                    double a = level.random.nextDouble() * Math.PI * 2, r = reach + 2;
                    Vec3 from = c.add(Math.cos(a) * r, 0.5 + level.random.nextDouble() * 4, Math.sin(a) * r);
                    Vec3 dir = c.add(0, 2.2, 0).subtract(from).normalize();
                    level.sendParticles(ParticleTypes.SOUL, from.x, from.y, from.z, 0, dir.x, dir.y, dir.z, 0.9);
                }
            });
        }
        float blast = dmg * 2.2F * (1 + 0.25F * souls);
        at(h, now + wind, () -> {
            level.playSound(null, h.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
            level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3F, 0.5F);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 1.5, c.z, 200, reach * 0.5, 1.2, reach * 0.5, 0.2);
            for (LivingEntity v : victims(level, h, c, reach, 6)) {
                if (!h.hasLineOfSight(v)) continue;           // behind a pillar: spared
                hurt(h, v, blast, c, 1.6, 0.6);
            }
        });
        return wind + 10;
    }

    // ------------------------------------------------------------------ what they share

    /** A pillar of soul fire standing {@code height} blocks over {@code at}. */
    static void column(ServerLevel level, Vec3 at, double height, int n) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + height * 0.5, at.z, n, 0.25, height * 0.35, 0.25, 0.04);
        level.sendParticles(ParticleTypes.SOUL, at.x, at.y + height * 0.8, at.z, Math.max(2, n / 6), 0.3, 0.4, 0.3, 0.05);
    }

    /** The floor under {@code p} (his hall's floor, near his feet), or null if there is none. */
    static Vec3 ground(ServerLevel level, UnderworldKnightEntity h, Vec3 p) {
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
    }
}
