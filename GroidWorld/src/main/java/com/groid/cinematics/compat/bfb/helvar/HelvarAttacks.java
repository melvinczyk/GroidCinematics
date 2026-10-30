package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.helvar.host.Grasp;
import com.groid.cinematics.helvar.host.Telegraphs;
import com.groid.cinematics.helvar.army.Abilities;
import com.groid.cinematics.helvar.army.SoulFx;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 *     or out of his sight), his combo's <b>soul blades</b> and his thrust's spectral <b>lance</b>; <b>Echoes of the Kept</b> (three Charred
 *     Knights rising round you, striking as one), the <b>Halo of Swords</b> and <b>Judgement</b> (his sword, huge, falling on you).</li>
 * </ul>
 */
public final class HelvarAttacks {
    /** What a blow of soul fire takes, before its own weight: this share of his live attack damage (the datapack's and his level's). */
    static final float SHARE = 0.6F;
    /** ...or this, should he have no attack damage to read. */
    static final float BASE = 9F;
    /** Block Factory's own fixed blows made shares of his attack: his sword wave (5) and his leap's ring along the floor (12). */
    static final float WAVE_SHARE = 0.25F, FLOOR_SHARE = 0.30F;
    /** No blow of his lands for less than this (players' power scales: anything under it is no blow at all). */
    static final float MIN = 60F;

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
        float dmg = damage(h, life);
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

    static float damage(UnderworldKnightEntity h, int life) {
        return base(h) * SHARE * (life == HelvarFight.ECHO_LIFE ? 1.35F : life == HelvarFight.UNDEAD ? 1.2F : 1F);
    }

    /** His attack damage as it stands (0 or less read as {@link #BASE} over {@link #SHARE}, so a blow is BASE). */
    static float base(UnderworldKnightEntity h) {
        double ad = h.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return ad > 1 ? (float) ad : BASE / SHARE;
    }

    /** A ring of soul fire rolls out along the floor from {@code at}; it burns what is standing on the floor where it passes (jump it). */
    static void shockwave(ServerLevel level, UnderworldKnightEntity h, Vec3 at, float dmg, int reach) {
        long now = level.getGameTime();
        Set<UUID> hit = new HashSet<>();
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
        SoulFx.spawn(level, SoulFx.WAVE, at, reach + 4, 1, reach, 0);
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            at(h, now + k, () -> {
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
        int reach = 0;
        for (int k = 0; k < 9; k++) {
            Vec3 at = ground(level, h, from.add(fwd.scale(2.5 + k * 1.8)));
            if (at == null) break;
            reach = k;
            at(h, now + 2 + k * 2, () -> {
                level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.8F, 0.5F);
                for (LivingEntity v : victims(level, h, at, 1.6, 2.5)) if (hit.add(v.getUUID())) hurt(h, v, dmg * 0.9F, at, 0.2, 0.75);
            });
        }
        Vec3 floor = ground(level, h, from);
        SoulFx.spawn(level, SoulFx.FISSURE, floor == null ? from : floor, 2 + 2 * reach + 30, 1, (float) (2.5 + 1.8 * reach), h.getYRot());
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
            // it hangs over him turned to its mark, then flies: the same line on every side (the blade flies itself, the hits are ours)
            Vec3 dir = t.position().add(0, 1.0, 0).subtract(start).normalize();
            int hover = 10 + i * 3;
            SoulFx fx = SoulFx.blade(level, start, dir.scale(1.4), hover + 32);
            fx.setParam(hover);
            at(h, now + hover, () -> {
                level.playSound(null, BlockPos.containing(start), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.4F, 0.6F);
                fly(level, h, fx, start, dir, dmg, 0);
            });
        }
    }

    /**
     * The Echo's Phantom Blades: ghosts of his sword hang high over marks of soul fire, then drop: a line of them from him through one of you and
     * past, or a ring closing round one of you with the last blade on the spot they stood. Step off the marks.
     */
    static int phantomBlades(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        long now = level.getGameTime();
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return 0;
        ServerPlayer t = targets.get(level.random.nextInt(targets.size()));
        List<Vec3> spots = new ArrayList<>();
        List<Integer> lands = new ArrayList<>();
        if (level.random.nextBoolean()) {
            Vec3 dir = t.position().subtract(h.position()).multiply(1, 0, 1);
            dir = dir.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, h.getYRot()) : dir.normalize();
            for (int k = 0; k < 12; k++) {
                spots.add(h.position().add(dir.scale(3 + k * 2)));
                lands.add(26 + k * 2);
            }
        } else {
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4;
                spots.add(t.position().add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5));
                lands.add(30);
            }
            spots.add(t.position());
            lands.add(42);
        }
        level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 2.5F, 0.4F);
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3F, 0.6F);
        Vec3 down = new Vec3(0, -1, 0);
        int last = 0;
        for (int i = 0; i < spots.size(); i++) {
            Vec3 at = ground(level, h, spots.get(i));
            if (at == null) continue;
            int land = lands.get(i);
            last = Math.max(last, land);
            Vec3 top = at.add(0, 9, 0);
            // the mark on the floor, and the blade hanging point-down over it until it drops (9 blocks: 7 ticks of fall)
            SoulFx.spawn(level, SoulFx.SEAL, at, land, 1.3F, 0, 0);
            SoulFx fx = SoulFx.blade(level, top, down.scale(1.4), land + 12);
            fx.setParam(land - 7);
            fx.setRadius(1.5F);                         // his sword at its own size, near enough
            at(h, now + land - 7, () -> {
                level.playSound(null, BlockPos.containing(top), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 0.9F, 0.5F);
                fly(level, h, fx, top, down, dmg, 0);
            });
        }
        return last > 0 ? 24 : 0;
    }

    /**
     * The Echo's Spirit Rings: his hand slammed to the floor (a seal of soul fire round him, a beat to see it), then three rings of spirit fire
     * roll out of him one after another, each wider than the last. Each burns only what stands on the floor: jump them, or dash through.
     */
    static int spiritRings(ServerLevel level, UnderworldKnightEntity h, float dmg) {
        long now = level.getGameTime();
        int wind = 26, gap = 16;
        Vec3 g = ground(level, h, h.position());
        Vec3 c = g == null ? h.position() : g;
        SoulFx.spawn(level, SoulFx.SEAL, c, wind + 4, 3.2F, 0, 0);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.7F);
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3F, 0.5F);
        for (int i = 0; i < 3; i++) {
            int reach = 14 + i * 5;
            at(h, now + wind + i * gap, () -> {
                level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.6F, 0.6F);
                shockwave(level, h, c, dmg * 0.8F, reach);
            });
        }
        return wind + 2 * gap + 12;
    }

    /**
     * The Echo's Echoes of the Kept: three of his Charred Knights tear up out of the floor round one of you, already swinging, and uppercut
     * together into the ring they close (shown under you from the first moment: be out of it when they strike). Then they go back to smoke.
     */
    static int echoes(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("legendary_monsters")) return 0;
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return 0;
        ServerPlayer t = targets.get(level.random.nextInt(targets.size()));
        Vec3 c = ground(level, h, t.position());
        if (c == null) return 0;
        long now = level.getGameTime();
        int climb = 6, strike = climb + com.groid.cinematics.compat.legendary.host.Charred.UPPERCUT_HIT;
        double ring = 2.4;
        SoulFx.spawn(level, SoulFx.SEAL, c, strike, (float) ring, 0, 0);
        level.playSound(null, BlockPos.containing(c), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3F, 0.5F);
        level.playSound(null, BlockPos.containing(c), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.5F, 1.4F);
        List<net.minecraft.world.entity.Mob> knights = new ArrayList<>();
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double a = a0 + i * Math.PI * 2 / 3;
            Vec3 at = ground(level, h, c.add(Math.cos(a) * (ring + 0.6), 0, Math.sin(a) * (ring + 0.6)));
            if (at == null) continue;
            var k = com.groid.cinematics.helvar.army.Units.unit(level, "charred", BlockPos.containing(at), h.getUUID());
            if (k == null) continue;
            float yaw = (float) (Math.atan2(c.z - at.z, c.x - at.x) * (180 / Math.PI)) - 90F;
            k.moveTo(at.x, at.y, at.z, yaw, 0);
            k.setYHeadRot(yaw);
            k.yBodyRot = yaw;
            var ad = k.getAttribute(Attributes.ATTACK_DAMAGE);
            if (ad != null) ad.setBaseValue(0);           // the strike is ours (below), on the ring it showed
            k.getPersistentData().putString("GroidCamp", h.getUUID().toString());
            level.addFreshEntity(k);
            com.groid.cinematics.helvar.army.Rising.up(level, k, climb);
            knights.add(k);
        }
        if (knights.isEmpty()) return 0;
        at(h, now + climb, () -> {
            for (var k : knights) if (k.isAlive()) com.groid.cinematics.compat.legendary.host.Charred.uppercut(k);
        });
        at(h, now + strike, () -> {
            level.playSound(null, BlockPos.containing(c), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2F, 0.5F);
            level.playSound(null, BlockPos.containing(c), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 2F, 0.7F);
            SoulFx.spawn(level, SoulFx.PILLAR, c, 18, 1.4F, 3.5F, 0);
            for (LivingEntity v : victims(level, h, c, ring, 2.5)) hurt(h, v, dmg, c, 0.2, 0.9);
        });
        at(h, now + strike + 16, () -> {
            for (var k : knights) {
                if (!k.isAlive()) continue;
                SoulFx.spawn(level, SoulFx.BURST, k.position().add(0, 1.2, 0), 16, 1.2F, 0, 0);
                SoulFx.spawn(level, SoulFx.RIFT, k.position(), 16, 1.0F, 0, 0);
                k.discard();
            }
        });
        return strike + 20;
    }

    /**
     * The Echo's Halo of Swords: ghosts of his sword stand up in a halo behind him, points turned on one of you, and are loosed one after
     * another, each along the line to where you stood when it turned (keep moving).
     */
    static int halo(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return 0;
        ServerPlayer t = targets.get(level.random.nextInt(targets.size()));
        long now = level.getGameTime();
        int n = 8, first = 18, gap = 4;
        level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 3F, 0.4F);
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2F, 0.5F);
        Vec3 back = Vec3.directionFromRotation(0, h.getYRot()).scale(-1.2), right = Vec3.directionFromRotation(0, h.getYRot() + 90);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * (0.12 + 0.76 * i / (n - 1));            // a half-circle over his shoulders
            Vec3 start = h.position().add(back).add(right.scale(Math.cos(a) * 3.2)).add(0, 2.6 + Math.sin(a) * 2.6, 0);
            int hover = first + i * gap;
            int k = i;
            // each turns to its mark a moment before it goes; drawn hanging until then
            Vec3 aim = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(hover * 0.5)).add(0, 1.0, 0);
            Vec3 dir = aim.subtract(start).normalize();
            SoulFx fx = SoulFx.blade(level, start, dir.scale(1.4), hover + 32);
            fx.setParam(hover);
            fx.setRadius(1.15F);
            at(h, now + hover, () -> {
                level.playSound(null, BlockPos.containing(start), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 1.4F, 0.5F + 0.05F * k);
                fly(level, h, fx, start, dir, dmg, 0);
            });
        }
        return first + n * gap + 8;
    }

    /**
     * The Echo's Judgement: a ghost of his sword, as tall as the hall's pillars, hangs point-down over one of you and falls on the seal it
     * burns there; where it strikes, the floor erupts and a ring of soul fire rolls out (jump it).
     */
    static int judgement(ServerLevel level, UnderworldKnightEntity h, List<ServerPlayer> ps, float dmg) {
        List<ServerPlayer> targets = new ArrayList<>(ps);
        targets.removeIf(Player::isCreative);
        if (targets.isEmpty()) return 0;
        ServerPlayer t = targets.get(level.random.nextInt(targets.size()));
        Vec3 c = ground(level, h, t.position());
        if (c == null) return 0;
        long now = level.getGameTime();
        int land = 36, fall = 9;
        double r = 3.2, tip = 5.0;                         // the drawn blade's point is this far ahead of its middle (client/PhantomSword at 2x)
        Vec3 top = c.add(0, 1.6 * fall + tip, 0);
        SoulFx.spawn(level, SoulFx.SEAL, c, land, (float) r, 0, 0);
        SoulFx blade = SoulFx.blade(level, top, new Vec3(0, -1.6, 0), land + 2);
        blade.setParam(land - fall);
        blade.setRadius(4F);
        level.playSound(null, BlockPos.containing(c), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.4F);
        at(h, now + land - fall, () -> level.playSound(null, BlockPos.containing(top), SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 2F, 0.7F));
        at(h, now + land, () -> {
            blade.discard();
            // it stands in the floor a moment where it struck (stilled, point down)
            SoulFx stuck = SoulFx.blade(level, c.add(0, tip - 0.8, 0), new Vec3(0, -0.01, 0), 24);
            stuck.setParam(SoulFx.FOREVER);
            stuck.setRadius(4F);
            level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
            level.playSound(null, BlockPos.containing(c), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2F, 0.8F);
            SoulFx.spawn(level, SoulFx.RISE, c, 26, (float) r, 10, 0);
            SoulFx.spawn(level, SoulFx.PILLAR, c, 20, 2.2F, 6F, 0);
            for (LivingEntity v : victims(level, h, c, r, 4)) hurt(h, v, dmg * 1.6F, c, 1.2, 0.7);
            shockwave(level, h, c, dmg * 0.7F, 10);
        });
        return land + 16;
    }

    /** One soul blade in flight: 1.4 blocks a tick, until it strikes something or a wall, or has gone 40 blocks. */
    private static void fly(ServerLevel level, UnderworldKnightEntity h, SoulFx fx, Vec3 at, Vec3 dir, float dmg, int step) {
        Vec3 next = at.add(dir.scale(1.4));
        if (step > 28 || !level.getBlockState(BlockPos.containing(next)).getCollisionShape(level, BlockPos.containing(next)).isEmpty()) {
            fx.discard();
            SoulFx.spawn(level, SoulFx.BURST, at, 12, 0.6F, 0, 0);
            return;
        }
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(next, next).inflate(0.9), v -> isFoe(h, v))) {
            hurt(h, v, dmg, at, 0.4, 0.2);
            fx.discard();
            SoulFx.spawn(level, SoulFx.BURST, next, 14, 0.9F, 0, 0);
            return;
        }
        at(h, level.getGameTime() + 1, () -> fly(level, h, fx, next, dir, dmg, step + 1));
    }

    /** His thrust runs on as a spectral lance: the line ahead of him, shown along the floor for {@link SoulFx#LANCE_WIND} ticks, then struck through. */
    static void lance(ServerLevel level, UnderworldKnightEntity h, float dmg) {
        Vec3 fwd = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 from = h.position().add(0, 1.6, 0);
        double len = 1.5;
        while (len < 18 && level.getBlockState(BlockPos.containing(from.add(fwd.scale(len + 0.5)))).getCollisionShape(level, BlockPos.containing(from.add(fwd.scale(len + 0.5)))).isEmpty()) len += 0.5;
        SoulFx.spawn(level, SoulFx.LANCE, from, SoulFx.LANCE_WIND + 10, SoulFx.LANCE_WIND, (float) len, h.getYRot());
        at(h, level.getGameTime() + SoulFx.LANCE_WIND, () -> {
            Set<UUID> hit = new HashSet<>();
            level.playSound(null, h.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.HOSTILE, 1.6F, 0.6F);
            for (double k = 1.5; k <= 18; k += 0.5) {
                Vec3 at = from.add(fwd.scale(k));
                if (!level.getBlockState(BlockPos.containing(at)).getCollisionShape(level, BlockPos.containing(at)).isEmpty()) break;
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
                    SoulFx.spawn(level, SoulFx.SEAL, at, 18, 1.7F, 0, 0);
                    at(h, level.getGameTime() + 18, () -> {
                        SoulFx.spawn(level, SoulFx.PILLAR, at, 20, 1.5F, 4.8F, 0);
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
            SoulFx.spawn(level, SoulFx.SEAL, at, land, 1.8F, 0, 0);
            SoulFx.spawn(level, SoulFx.METEOR, at, land + 14, 1.8F, land, 0);
            at(h, now + land, () -> {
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
        SoulFx.spawn(level, SoulFx.SEAL, at, 22, 1.6F, 0, 0);
        at(h, now + 22, () -> {
            if (!p.isAlive() || p.position().subtract(at).horizontalDistance() > 1.9) {
                SoulFx.spawn(level, SoulFx.RISE, at, 16, 1, 0, 0);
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
        Vec3 c = h.position();
        SoulFx.spawn(level, SoulFx.NOVA, c, wind + 32, (float) reach, wind, 0);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.5F);
        float blast = dmg * 2.2F * (1 + 0.25F * souls);
        at(h, now + wind, () -> {
            level.playSound(null, h.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
            level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3F, 0.5F);
            for (LivingEntity v : victims(level, h, c, reach, 6)) {
                if (!h.hasLineOfSight(v)) continue;           // behind a pillar: spared
                hurt(h, v, blast, c, 1.6, 0.6);
            }
        });
        return wind + 10;
    }

    // ------------------------------------------------------------------ what they share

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
        if (!v.hurt(h.damageSources().mobAttack(h), Math.max(MIN, dmg))) return;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        v.push(away.x, lift, away.z);
        v.hurtMarked = true;
    }
}
