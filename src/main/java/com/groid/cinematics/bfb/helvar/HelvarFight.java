package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.bark.BarkDirector;
import com.groid.cinematics.lore.helvar.army.SoulBlows;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.lore.helvar.clone.SoulClone;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * What Helvar does in the fight beyond Block Factory's own blows. Each of his three lives has its own kit and its own ward, and he makes
 * <b>one move at a time</b>, with a rest after each where only his sword is at work. Nothing is said in words but what he says; the floor
 * shows every attack before it lands (see {@link HelvarAttacks}).
 * <ul>
 * <li><b>Lord of the Nether</b> (first life). <i>The Treacherous Candles</i>: blue candles stand up round the hall, each chained to one of
 *     you ("Stay where I put you."): bound, you are slowed and dragged back if you stray. While one burns he is warded; snuff or break them
 *     all and he falls, open. Between them, <i>Candlefall</i> and <i>Soul Pillars</i>; his heavy blow splits the floor.</li>
 * <li><b>Undead</b> (second life, after Not Yet). <i>His legions</i>: the kept climb out of rings round him ("Rise."), or a rank of them
 *     rises across your path and charges; his <i>War Banners</i> ward him (break the last and he falls, open); a <i>Soul Clerk</i> comes to
 *     write you into his ledger; at half his life a <i>Dirge Drummer</i> drives them. While his dead stand he takes less. His leap lands in a
 *     shockwave.</li>
 * <li><b>The Echo</b> (after "Rise"). <i>Soul theft</i>: "Hold still." (he draws on every soul that can see him: break his sight, or strike
 *     him hard enough and he falls, open), <i>Grasp of the Kept</i>, and he <i>sinks</i> and stands up behind one of you. Every soul he
 *     steals circles him and wards him; under half his life he spends them all on a <i>Soul Nova</i>. His combo looses soul blades, his
 *     thrust a lance.</li>
 * </ul>
 * In any life: what dies in his hall feeds him (the Tithe), and a player who falls there stands back up as one of his Kept.
 * All of his are undead of the host ({@link Units}); they carry {@code GroidCamp} = his id, so the host's own rules apply to them.
 */
public final class HelvarFight {
    /** Set on a Helvar who has risen as the Echo. */
    public static final String ECHO = "GroidHelvarEcho", ECHO_TEAM = "groid_helvar_echo";
    /** His lives. */
    static final int LORD = 0, UNDEAD = 1, ECHO_LIFE = 2;
    private static final String CAMP = "GroidCamp";
    private static final double ARENA = 48;
    /** "Hold still.": its wind-up, its reach, and the share of his health a challenger's blows must take in it to break his hold. */
    private static final int GRAB_WIND = 50;
    private static final double GRAB_REACH = 22;
    private static final float GRAB_BREAK = 0.04F;
    /** How long after one of his moves before the next (his first, second, Echo life). */
    private static final int[] REST = {140, 120, 100};
    private static final int MAX_SOULS = 5;

    private static final Map<UnderworldKnightEntity, Fight> FIGHTS = new WeakHashMap<>();

    private HelvarFight() {}

    /** A body due to rise: one of his (made when it rises), or a body made already ({@code ready}: a fallen player's clone). {@code charge}: a rank's. */
    private record Pending(BlockPos at, String kind, long when, boolean charge, Mob ready, UUID prey) {}

    private static final class Fight {
        final Set<UUID> adds = new HashSet<>();
        final List<UUID> banners = new ArrayList<>();
        final List<Vec3> bannerAt = new ArrayList<>();
        final List<Pending> pending = new ArrayList<>();
        final List<BlockPos> candles = new ArrayList<>();
        final Map<UUID, BlockPos> bound = new HashMap<>();
        long lastSeen, nextMove, moveUntil, openUntil, nextCandles, nextBanner, nextClerk, nextNova;
        long grabAt = -1, blinkAt = -1;
        float grabHurt;
        int wave, souls, lastPhase = -9;
        boolean drummed;
        String lastMove = "";
        UUID clerk, drummer;
        Vec3 blinkTo;
    }

    // ------------------------------------------------------------------ the fight, once a tick

    static int life(UnderworldKnightEntity h) {
        return echo(h) ? ECHO_LIFE : h.getBossPhase() >= 2 ? UNDEAD : LORD;
    }

    /** Called for every tick of a Helvar who is awake and in no scene. */
    static void tick(ServerLevel level, UnderworldKnightEntity h) {
        long now = level.getGameTime();
        List<ServerPlayer> ps = fighters(level, h);
        Fight f = FIGHTS.get(h);
        if (ps.isEmpty()) {
            if (f != null && now - f.lastSeen > 200) end(level, h);
            return;
        }
        int life = life(h), phase = h.getBossPhase();
        if (f == null) {
            f = new Fight();
            f.nextMove = now + 80;
            f.nextBanner = f.nextCandles = now;
            f.nextClerk = now + 20 * 30;
            FIGHTS.put(h, f);
        }
        f.lastSeen = now;
        if (phase != f.lastPhase) {
            f.lastPhase = phase;
            if (life != LORD) snuff(level, f);
            f.nextMove = Math.min(f.nextMove, now + 60);
        }

        HelvarAttacks.tick(h, now);
        spawnDue(level, h, f, now);
        if (now % 10 == 0) {
            watchBanners(level, h, f, now);
            if (f.clerk != null && !alive(level, f.clerk)) {
                f.clerk = null;
                f.nextClerk = now + 20 * 45;
            }
        }
        if (now % 2 == 0) watchCandles(level, h, f, ps, now);
        if (life == ECHO_LIFE && now % 3 == 0) orbit(level, h, f, now);
        if (f.grabAt >= 0) grabbing(level, h, f, ps, now);
        if (f.blinkAt >= 0) sinking(level, h, f, ps, now);

        boolean ours = now < f.moveUntil || f.grabAt >= 0 || f.blinkAt >= 0;
        if (ours) still(h);
        HelvarAttacks.followThrough(level, h, life, ps, !ours, now);
        if (life == UNDEAD && !f.drummed && h.getHealth() < h.getMaxHealth() * 0.5F && !ours) {
            f.drummed = true;
            column(level, h, f, ps.size(), now);
            f.nextMove = Math.max(f.nextMove, now + 60);
        }
        if (!ours && now >= f.nextMove) {
            int took = move(level, h, f, ps, life, now, null);
            f.nextMove = now + (took > 0 ? took + REST[life] : 20);
        }

        if (now % 5 == 0) wardRing(level, h, f, life, now);
        if (now % 20 == 0) for (UUID id : f.banners) if (level.getEntity(id) instanceof Mob b && b.isAlive()) SoulFx.stream(level, b, h, 24);
    }

    /** His next move (or {@code force}d one): returns how long he stands for it (0: nothing was done). */
    private static int move(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, int life, long now, String force) {
        String m = force != null ? force : pick(level, h, f, life, now);
        if (m == null) return 0;
        float dmg = HelvarAttacks.damage(life);
        settle(h);
        int took = switch (m) {
            case "candles" -> raiseCandles(level, h, f, ps, now);
            case "candlefall" -> HelvarAttacks.candlefall(level, h, ps, dmg);
            case "pillars" -> HelvarAttacks.pillars(level, h, ps, dmg);
            case "banners" -> raiseBanners(level, h, f, ps.size());
            case "muster" -> muster(level, h, f, ps.size(), now);
            case "legion" -> legion(level, h, f, ps, now);
            case "clerk" -> clerk(level, h, f, ps, now);
            case "grab" -> startGrab(level, h, f, ps, now);
            case "grasp" -> HelvarAttacks.grasp(level, h, ps);
            case "sink" -> startSink(level, h, f, ps, now);
            case "nova" -> {
                BarkDirector.cue(h, "nothing");               // "I told you. Nothing that comes to me ever leaves."
                int t = HelvarAttacks.nova(level, h, dmg, f.souls);
                releaseSouls(level, h, f, false);
                f.nextNova = now + 20 * 40;
                yield t;
            }
            default -> 0;
        };
        if (took > 0) {
            f.lastMove = m;
            if (!m.equals("grab") && !m.equals("sink")) f.moveUntil = now + took;
        }
        return took;
    }

    private static String pick(ServerLevel level, UnderworldKnightEntity h, Fight f, int life, long now) {
        List<String> can = new ArrayList<>();
        switch (life) {
            case LORD -> {
                if (f.candles.isEmpty() && now >= f.nextCandles) return "candles";
                can.add("candlefall");
                can.add("pillars");
            }
            case UNDEAD -> {
                if (f.banners.isEmpty() && now >= f.nextBanner) return "banners";
                if (f.clerk == null && now >= f.nextClerk && level.random.nextInt(3) == 0) return "clerk";
                can.add("muster");
                can.add("legion");
            }
            default -> {
                if (h.getHealth() < h.getMaxHealth() * 0.5F && now >= f.nextNova) return "nova";
                can.add("grab");
                can.add("grasp");
                can.add("sink");
            }
        }
        can.remove(f.lastMove);
        return can.isEmpty() ? null : can.get(level.random.nextInt(can.size()));
    }

    private static boolean echo(UnderworldKnightEntity h) {
        return h.getPersistentData().getBoolean(ECHO);
    }

    private static List<ServerPlayer> fighters(ServerLevel level, UnderworldKnightEntity h) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (Math.abs(p.getY() - h.getY()) > 20 || p.position().subtract(h.position()).horizontalDistance() > ARENA) continue;
            out.add(p);
        }
        return out;
    }

    /** Breaks off whatever blow he is in (unless he is down, or in something that must not be cut): he stands, for a move of ours. */
    static void settle(UnderworldKnightEntity h) {
        String state = h.getState().name();
        for (String busy : new String[]{"knock", "dead", "fake", "intro", "resurrect", "stuck", "cinematic"})
            if (state.contains(busy)) return;
        if (!state.equals("idle")) h.setState("idle");
        still(h);
    }

    /** Keeps him standing: his idle's timer (it counts up) held at its start and his attack cooldown kept up, so he starts no blow while ours plays. */
    static void still(UnderworldKnightEntity h) {
        if (!h.getState().name().equals("idle")) return;
        h.getNavigation().stop();
        HelvarDirector.park(h, "idle", 0);
        var cd = net.unusual.block_factorys_bosses.entity.boss.AbstractBossEntity.DATA_ATTACK_COOLDOWN;
        if (h.getEntityData().get(cd) < 10) h.getEntityData().set(cd, 10);
    }

    /** Block Factory's own knockdown (its fall, its time on the floor, its getting up), unless he is already down or in something that must not be cut. */
    private static void knock(UnderworldKnightEntity h) {
        String state = h.getState().name();
        for (String busy : new String[]{"knock", "dead", "fake", "intro", "resurrect", "stuck", "stagger", "cinematic"})
            if (state.contains(busy)) return;
        String s = h.getBossPhase() == 3 ? "revenge_knocked_down" : "idle_to_knocked_down";
        if (!h.getStates().containsKey(s)) s = "stagger";
        if (h.getStates().containsKey(s)) h.setState(s);
    }

    /** His ward is broken: he falls, and is open for a while. */
    private static void open(ServerLevel level, UnderworldKnightEntity h, Fight f, long now) {
        f.openUntil = now + (echo(h) ? 100 : 160);
        f.moveUntil = 0;
        f.nextMove = Math.max(f.nextMove, f.openUntil + 40);
        level.playSound(null, h.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 3F, 0.6F);
        knock(h);
    }

    /** A standable floor near {@code hy} at (x, z): his hall has a roof, so the heightmap is no use. */
    static BlockPos floor(ServerLevel level, UnderworldKnightEntity h, double x, double z) {
        int bx = Mth.floor(x), bz = Mth.floor(z), top = Mth.floor(h.getY()) + 3;
        for (int y = top; y > top - 8; y--) {
            BlockPos p = new BlockPos(bx, y, bz);
            if (level.getBlockState(p.below()).isSolid() && level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                    && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                    && level.getFluidState(p).isEmpty()) return p;
        }
        return null;
    }

    /** A floor {@code r} blocks from him toward angle {@code a0}, or the first of a few tries round the circle that has one. */
    private static BlockPos ringFloor(ServerLevel level, UnderworldKnightEntity h, double r, double a0) {
        for (int i = 0; i < 8; i++) {
            double a = a0 + i * Math.PI / 4;
            BlockPos at = floor(level, h, h.getX() + Math.cos(a) * r, h.getZ() + Math.sin(a) * r);
            if (at != null) return at;
        }
        return null;
    }

    private static boolean alive(ServerLevel level, UUID id) {
        return id != null && level.getEntity(id) instanceof Mob m && m.isAlive();
    }

    // ------------------------------------------------------------------ Lord of the Nether: the Treacherous Candles

    private static BlockState candle() {
        return Blocks.BLUE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 4).setValue(CandleBlock.LIT, true);
    }

    private static boolean burning(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.is(Blocks.BLUE_CANDLE) && s.getValue(CandleBlock.LIT);
    }

    /** Blue candles stand up round the hall, each chained to one of you. */
    private static int raiseCandles(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        int n = Math.min(5, 2 + ps.size());
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            BlockPos at = ringFloor(level, h, 9 + level.random.nextDouble() * 4, a0 + i * Math.PI * 2 / n);
            if (at == null || !level.getBlockState(at).canBeReplaced() || !level.getFluidState(at).isEmpty() || f.candles.contains(at)) continue;
            level.setBlock(at, candle(), 3);
            f.candles.add(at);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 30, 0.3, 0.6, 0.3, 0.05);
        }
        if (f.candles.isEmpty()) {
            f.nextCandles = now + 20 * 10;
            return 0;
        }
        // each of you chained to the nearest candle not already holding someone (with fewer candles than you, to the nearest at all)
        for (ServerPlayer p : ps) {
            if (p.isCreative()) continue;
            BlockPos best = null;
            for (BlockPos c : f.candles) {
                if (best == null) {
                    best = c;
                    continue;
                }
                boolean freeC = !f.bound.containsValue(c), freeB = !f.bound.containsValue(best);
                if (freeC && !freeB || freeC == freeB && c.distSqr(p.blockPosition()) < best.distSqr(p.blockPosition())) best = c;
            }
            f.bound.put(p.getUUID(), best);
        }
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.5F);
        level.playSound(null, h.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 3F, 0.5F);
        BarkDirector.cue(h, "f_candles");
        return 30;
    }

    /** The candles: burning, chaining their players to them; snuffed or broken, letting them go; all out, and he falls. */
    private static void watchCandles(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        if (f.candles.isEmpty()) return;
        for (int i = f.candles.size() - 1; i >= 0; i--) {
            BlockPos c = f.candles.get(i);
            if (burning(level, c)) {
                if (now % 6 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX() + 0.5, c.getY() + 0.6, c.getZ() + 0.5, 2, 0.12, 0.1, 0.12, 0.01);
                continue;
            }
            f.candles.remove(i);
            f.bound.values().removeIf(c::equals);
            level.sendParticles(ParticleTypes.SOUL, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5, 20, 0.3, 0.4, 0.3, 0.06);
            level.playSound(null, c, SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
            if (level.getBlockState(c).is(Blocks.BLUE_CANDLE)) level.removeBlock(c, false);
            if (f.candles.isEmpty()) {
                f.bound.clear();
                f.nextCandles = now + 20 * 30;
                open(level, h, f, now);
                return;
            }
        }
        for (var it = f.bound.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(e.getKey());
            if (p == null || !p.isAlive() || p.level() != level || !ps.contains(p)) {
                it.remove();
                continue;
            }
            Vec3 c = Vec3.atBottomCenterOf(e.getValue()).add(0, 0.6, 0), at = p.position().add(0, 1.0, 0);
            if (now % 4 == 0) {
                Vec3 d = at.subtract(c);
                for (int k = 1; k < 10; k++) {
                    Vec3 q = c.add(d.scale(k / 10.0));
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                }
            }
            if (now % 20 == 0) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, false));
            double dist = at.subtract(c).horizontalDistance();
            if (dist > 6) {
                Vec3 back = c.subtract(at).multiply(1, 0, 1).normalize().scale(Math.min(0.6, 0.12 * (dist - 6)));
                p.push(back.x, 0, back.z);
                p.hurtMarked = true;
            }
        }
    }

    /** The candles out (his first life over, the fight over): no blocks of ours are left in his hall. */
    private static void snuff(ServerLevel level, Fight f) {
        for (BlockPos c : f.candles) if (level.getBlockState(c).is(Blocks.BLUE_CANDLE)) level.removeBlock(c, false);
        f.candles.clear();
        f.bound.clear();
    }

    // ------------------------------------------------------------------ Undead: his legions

    private static int muster(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc, long now) {
        f.adds.removeIf(id -> !alive(level, id));
        int cap = Math.min(20, 8 + 4 * (pc - 1));
        int n = Math.min(Math.min(10, 4 + 2 * (pc - 1)), cap - f.adds.size() - f.pending.size());
        if (n <= 0) return 0;
        f.wave++;
        int made = 0;
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double a = a0 + i * Math.PI * 2 / n, r = 6 + level.random.nextDouble() * 5;
            BlockPos at = floor(level, h, h.getX() + Math.cos(a) * r, h.getZ() + Math.sin(a) * r);
            if (at == null) continue;
            f.pending.add(new Pending(at, kind(i, f.wave), now + 36, false, null, null));
            SoulFx.decal(level, Vec3.atBottomCenterOf(at), 1.6F, 36);
            made++;
        }
        if (made == 0) return 0;
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3F, 0.6F);
        BarkDirector.cue(h, "c_rise1");                       // "Rise."
        return 36;
    }

    private static String kind(int i, int wave) {
        if (i == 0 && wave % 2 == 1) return "cav";
        if (i % 4 == 2) return "charred";
        return i % 4 == 3 ? "archer" : "legionary";
    }

    /** A rank of his legionaries rises across one of your paths, then charges. */
    private static int legion(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        f.adds.removeIf(id -> !alive(level, id));
        List<ServerPlayer> can = new ArrayList<>(ps);
        can.removeIf(ServerPlayer::isCreative);
        if (can.isEmpty() || f.adds.size() > 14) return 0;
        ServerPlayer prey = can.get(level.random.nextInt(can.size()));
        Vec3 toward = prey.position().subtract(h.position()).multiply(1, 0, 1);
        toward = toward.lengthSqr() < 1 ? new Vec3(0, 0, 1) : toward.normalize();
        Vec3 side = new Vec3(-toward.z, 0, toward.x), mid = prey.position().subtract(toward.scale(7));
        int n = Math.min(9, 5 + 2 * (ps.size() - 1)), made = 0;
        for (int i = 0; i < n; i++) {
            Vec3 at = mid.add(side.scale((i - (n - 1) / 2.0) * 1.7));
            BlockPos b = floor(level, h, at.x, at.z);
            if (b == null) continue;
            f.pending.add(new Pending(b, i % 3 == 1 ? "charred" : "legionary", now + 30, true, null, prey.getUUID()));
            SoulFx.decal(level, Vec3.atBottomCenterOf(b), 1.2F, 30);
            made++;
        }
        if (made == 0) return 0;
        level.playSound(null, h.blockPosition(), SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 2F, 0.6F);
        BarkDirector.cue(h, "c_rise1");
        return 30;
    }

    private static void spawnDue(ServerLevel level, UnderworldKnightEntity h, Fight f, long now) {
        for (var it = f.pending.iterator(); it.hasNext(); ) {
            Pending p = it.next();
            if (now < p.when) continue;
            it.remove();
            Mob m = p.ready;
            if (m == null) {
                m = Units.unit(level, p.kind, p.at, h.getUUID());
                if (m == null) m = Units.unit(level, "zombie", p.at, h.getUUID());
            }
            if (m == null) continue;
            m.getPersistentData().putString(CAMP, h.getUUID().toString());
            ServerPlayer prey = p.prey != null ? level.getServer().getPlayerList().getPlayer(p.prey) : null;
            if (prey == null || !prey.isAlive()) prey = level.getNearestPlayer(h, ARENA) instanceof ServerPlayer sp ? sp : null;
            if (prey != null && !prey.isCreative()) m.setTarget(prey);
            if (p.charge) m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 5, 1, false, false));
            level.addFreshEntity(m);
            f.adds.add(m.getUUID());
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.2, m.getZ(), 16, 0.4, 0.2, 0.4, 0.05);
            if (p.ready != null) BarkDirector.cue(h, "f_kept");
        }
    }

    private static int raiseBanners(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc) {
        int n = 1 + (pc >= 3 ? 1 : 0);
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            BlockPos at = ringFloor(level, h, 13, a0 + i * Math.PI * 2 / n);
            if (at == null) continue;
            Mob b = Units.unit(level, "banner", at, h.getUUID());
            if (b == null) continue;
            Units.scale(b, Attributes.MAX_HEALTH, 1.0 + 0.4 * (pc - 1));
            b.setHealth(b.getMaxHealth());
            b.getPersistentData().putString(CAMP, h.getUUID().toString());
            level.addFreshEntity(b);
            f.banners.add(b.getUUID());
            f.bannerAt.add(Vec3.atBottomCenterOf(at));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.getX(), b.getY() + 0.2, b.getZ(), 60, 1, 0.3, 1, 0.1);
            level.playSound(null, at, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.2F, 0.6F);
        }
        if (f.banners.isEmpty()) {
            f.nextBanner = level.getGameTime() + 20 * 20;
            return 0;
        }
        BarkDirector.cue(h, "f_banner");
        return 24;
    }

    /** Which of his banners still stand; the last one falling knocks him down, open. */
    private static void watchBanners(ServerLevel level, UnderworldKnightEntity h, Fight f, long now) {
        if (f.banners.isEmpty()) return;
        for (int i = f.banners.size() - 1; i >= 0; i--) {
            if (level.getEntity(f.banners.get(i)) instanceof Mob m && m.isAlive()) {
                f.bannerAt.set(i, m.position());
                continue;
            }
            Vec3 at = f.bannerAt.get(i);
            f.banners.remove(i);
            f.bannerAt.remove(i);
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1.5, at.z, 30, 0.8, 1, 0.8, 0.08);
        }
        if (f.banners.isEmpty()) {
            f.nextBanner = now + 20 * 40;
            open(level, h, f, now);
        }
    }

    private static int clerk(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        BlockPos at = ringFloor(level, h, 12, level.random.nextDouble() * Math.PI * 2);
        Mob c = at == null ? null : Units.unit(level, "clerk", at, h.getUUID());
        if (c == null) {
            f.nextClerk = now + 20 * 60;
            return 0;
        }
        Units.scale(c, Attributes.MAX_HEALTH, 0.3 * (ps.size() - 1));
        c.setHealth(c.getMaxHealth());
        c.getPersistentData().putString(CAMP, h.getUUID().toString());
        ServerPlayer prey = ps.get(level.random.nextInt(ps.size()));
        if (!prey.isCreative()) c.setTarget(prey);
        level.addFreshEntity(c);
        f.clerk = c.getUUID();
        f.adds.add(c.getUUID());
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX(), c.getY() + 0.2, c.getZ(), 30, 0.6, 0.3, 0.6, 0.06);
        level.playSound(null, at, SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 2F, 0.6F);
        return 15;
    }

    /** At half his second life, a Dirge Drummer at the edge of the hall: its drums drive his dead ({@code Drums}) until it falls. */
    private static void column(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc, long now) {
        BlockPos at = ringFloor(level, h, 16, level.random.nextDouble() * Math.PI * 2);
        Mob d = at == null ? null : Units.unit(level, "drummer", at, h.getUUID());
        if (d == null) return;
        Units.scale(d, Attributes.MAX_HEALTH, 0.3 * (pc - 1));
        d.setHealth(d.getMaxHealth());
        d.getPersistentData().putString(CAMP, h.getUUID().toString());
        level.addFreshEntity(d);
        f.drummer = d.getUUID();
        f.adds.add(d.getUUID());
        BarkDirector.cue(h, "f_column");
    }

    // ------------------------------------------------------------------ the Echo: soul theft

    /** "Hold still.": he draws on every soul that can see him; when the wind-up ends, each pays. Break his sight, or hit him hard enough, and he falls. */
    private static int startGrab(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        List<ServerPlayer> seen = new ArrayList<>();
        for (ServerPlayer p : ps) if (!p.isCreative() && p.distanceTo(h) <= GRAB_REACH && h.hasLineOfSight(p)) seen.add(p);
        if (seen.isEmpty()) return 0;
        f.grabAt = now;
        f.grabHurt = 0;
        for (ServerPlayer p : seen) SoulFx.stream(level, p, h, GRAB_WIND);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.6F);
        BarkDirector.cue(h, "hold");                          // "Hold still."
        return GRAB_WIND;
    }

    private static void grabbing(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        if (f.grabHurt >= h.getMaxHealth() * GRAB_BREAK) {
            f.grabAt = -1;
            level.playSound(null, h.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
            releaseSouls(level, h, f, true);
            open(level, h, f, now);
            return;
        }
        if (now - f.grabAt < GRAB_WIND) return;
        f.grabAt = -1;
        for (ServerPlayer p : ps) {
            if (p.distanceTo(h) > GRAB_REACH || !h.hasLineOfSight(p)) continue;
            if (SoulBlows.drink(h, p, 0.18F, true) > 0) {
                h.heal(h.getMaxHealth() * 0.025F);
                stole(level, h, p);
            }
        }
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2F, 0.6F);
    }

    /** A soul taken from {@code from}: it circles him, and wards him, until he spends it or falls. */
    static void stole(ServerLevel level, UnderworldKnightEntity h, LivingEntity from) {
        Fight f = FIGHTS.get(h);
        if (f == null || !echo(h)) return;
        f.souls = Math.min(MAX_SOULS, f.souls + 1);
        SoulFx.stream(level, from, h, 16);
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.8F);
    }

    /** His stolen souls let go: burst from him when he falls ({@code scatter}), spent in the nova otherwise. */
    private static void releaseSouls(ServerLevel level, UnderworldKnightEntity h, Fight f, boolean scatter) {
        if (f.souls > 0 && scatter) level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 2.2, h.getZ(), 12 * f.souls, 1.2, 0.8, 1.2, 0.12);
        f.souls = 0;
    }

    /** The souls he has stolen, circling his head. */
    private static void orbit(ServerLevel level, UnderworldKnightEntity h, Fight f, long now) {
        for (int i = 0; i < f.souls; i++) {
            double a = now * 0.12 + i * Math.PI * 2 / f.souls;
            level.sendParticles(ParticleTypes.SOUL, h.getX() + Math.cos(a) * 1.7, h.getY() + 2.6, h.getZ() + Math.sin(a) * 1.7, 1, 0, 0, 0, 0);
        }
    }

    /** He sinks into the floor (a soul ring where he will stand) and stands up behind one of you. */
    private static int startSink(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        ServerPlayer prey = null;
        for (ServerPlayer p : ps) if (!p.isCreative() && (prey == null || level.random.nextBoolean())) prey = p;
        if (prey == null) return 0;
        Vec3 look = prey.getLookAngle().multiply(1, 0, 1);
        look = look.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : look.normalize();
        BlockPos at = floor(level, h, prey.getX() - look.x * 3, prey.getZ() - look.z * 3);
        if (at == null || Math.abs(at.getY() - prey.getY()) > 3) return 0;
        f.blinkTo = Vec3.atBottomCenterOf(at);
        f.blinkAt = now + 30;
        SoulFx.decal(level, f.blinkTo, 1.4F, 30);
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.5F, 0.4F);
        level.playSound(null, at, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 1.2F, 1.3F);
        return 30;
    }

    private static void sinking(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        if (now == f.blinkAt - 15) h.setInvisible(true);
        if (now < f.blinkAt) {
            if (now % 3 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 0.3, h.getZ(), 4, 0.5, 0.2, 0.5, 0.01);
            return;
        }
        f.blinkAt = -1;
        h.teleportTo(f.blinkTo.x, f.blinkTo.y, f.blinkTo.z);
        h.setInvisible(false);
        ServerPlayer near = null;
        for (ServerPlayer p : ps) if (near == null || p.distanceToSqr(h) < near.distanceToSqr(h)) near = p;
        if (near != null) {
            float yaw = (float) (Mth.atan2(near.getZ() - h.getZ(), near.getX() - h.getX()) * (180 / Math.PI)) - 90F;
            h.setYRot(yaw);
            h.setYHeadRot(yaw);
            h.yBodyRot = yaw;
            if (!near.isCreative()) h.setTarget(near);
        }
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.5F, 1.2F);
        HelvarAttacks.shockwave(level, h, h.position(), HelvarAttacks.damage(ECHO_LIFE) * 0.6F, 8);
    }

    // ------------------------------------------------------------------ the ward

    private static double wardFactor(Fight f, int life, long now) {
        if (now < f.openUntil) return life == ECHO_LIFE ? 1.15 : 1.3;
        return switch (life) {
            case LORD -> f.candles.isEmpty() ? 1.0 : 0.4;
            case UNDEAD -> !f.banners.isEmpty() ? 0.35 : !f.adds.isEmpty() ? 0.7 : 1.0;
            default -> 1.0 - 0.12 * f.souls;
        };
    }

    /** What holds him, drawn at his feet (the Echo's souls are drawn circling him instead). */
    private static void wardRing(ServerLevel level, UnderworldKnightEntity h, Fight f, int life, long now) {
        if (life == ECHO_LIFE || now < f.openUntil || wardFactor(f, life, now) >= 1.0) return;
        boolean strong = !f.candles.isEmpty() || !f.banners.isEmpty();
        int n = strong ? 16 : 10;
        double r = strong ? 2.2 : 1.8, turn = now * 0.05;
        for (int i = 0; i < n; i++) {
            double a = turn + i * Math.PI * 2 / n;
            level.sendParticles(strong ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL, h.getX() + Math.cos(a) * r, h.getY() + 0.15, h.getZ() + Math.sin(a) * r, 1, 0, 0.02, 0, 0);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof UnderworldKnightEntity h) || !(h.level() instanceof ServerLevel level)) return;
        Fight f = FIGHTS.get(h);
        if (f == null) return;
        if (f.grabAt >= 0) f.grabHurt += e.getAmount();      // what the blow was worth before his ward: the hold breaks on blows, not on what gets through
        f.adds.removeIf(id -> !alive(level, id));
        e.setAmount((float) (e.getAmount() * wardFactor(f, life(h), level.getGameTime())));
    }

    // ------------------------------------------------------------------ the Tithe, and the Kept

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        for (var en : new ArrayList<>(FIGHTS.entrySet())) {
            UnderworldKnightEntity h = en.getKey();
            Fight f = en.getValue();
            if (h.level() != level || !h.isAlive()) continue;
            if (f.adds.remove(dead.getUUID())) {
                feed(level, dead, h, 0.012F);
            } else if (dead instanceof ServerPlayer sp && dead.distanceTo(h) < ARENA) {
                feed(level, dead, h, 0.08F);
                f.bound.remove(sp.getUUID());
                // the fallen stands back up for him, in their own gear (made now, while they still wear it; their clone drops nothing)
                if (!sp.isCreative() && CineConfig.CLONE_ENABLED.get()) {
                    SoulClone c = SoulClone.make(level, sp.getUUID(), sp.getGameProfile().getName(), SoulClone.snapshot(sp), sp.getX(), sp.getY(), sp.getZ(), false);
                    if (c != null) {
                        f.pending.add(new Pending(sp.blockPosition(), "kept", now + 50, false, c, null));
                        SoulFx.decal(level, sp.position(), 1.4F, 50);
                    }
                }
            }
        }
    }

    private static void feed(ServerLevel level, LivingEntity from, UnderworldKnightEntity h, float share) {
        SoulFx.stream(level, from, h, 24);
        h.heal(h.getMaxHealth() * share);
    }

    // ------------------------------------------------------------------ ending it

    /** The fight is over for this Helvar (a scene begins, nobody is left, he is gone): what he raised burns away. */
    static void end(ServerLevel level, UnderworldKnightEntity h) {
        HelvarAttacks.end(h);
        Fight f = FIGHTS.remove(h);
        if (f == null) return;
        h.setInvisible(false);
        snuff(level, f);
        List<UUID> all = new ArrayList<>(f.adds);
        all.addAll(f.banners);
        for (UUID id : all) {
            if (!(level.getEntity(id) instanceof Mob m) || !m.isAlive()) continue;
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.8, 0.3, 0.05);
            m.discard();
        }
    }

    // ------------------------------------------------------------------ dev

    /** Dev ({@code /groidcine helvar fight <move>}): a life begun, or one of his moves now. False if there is no fight to do it in. */
    static boolean force(ServerLevel level, UnderworldKnightEntity h, String move, ServerPlayer by) {
        long now = level.getGameTime();
        if (move.equals("start") || move.equals("second") || move.equals("echo")) {
            end(level, h);
            boolean second = !move.equals("start");
            if (move.equals("echo")) {
                h.getPersistentData().putBoolean(ECHO, true);
                Units.team(h, ECHO_TEAM);
            }
            h.setBossPhase(second ? 2 : 0);
            h.getEntityData().set(UnderworldKnightEntity.DATA_TRANSFORMED, second);
            h.setHealth(h.getMaxHealth());
            h.setState("idle");
            if (by != null && !by.isCreative()) h.setTarget(by);
            return true;
        }
        Fight f = FIGHTS.get(h);
        if (f == null) return false;
        List<ServerPlayer> ps = fighters(level, h);
        int life = life(h);
        switch (move) {
            case "half" -> h.setHealth(h.getMaxHealth() * 0.49F);
            case "open" -> {
                // his ward broken, whatever it is in this life
                for (BlockPos c : f.candles) if (level.getBlockState(c).is(Blocks.BLUE_CANDLE)) level.removeBlock(c, false);
                for (UUID id : f.banners) if (level.getEntity(id) instanceof Mob b) b.kill();
                if (life == ECHO_LIFE) {
                    releaseSouls(level, h, f, true);
                    open(level, h, f, now);
                }
            }
            case "souls" -> f.souls = MAX_SOULS;
            case "kept" -> {
                if (by == null) return false;
                SoulClone c = SoulClone.make(level, by.getUUID(), by.getGameProfile().getName(), SoulClone.snapshot(by), by.getX() + 2, by.getY(), by.getZ(), false);
                if (c == null) return false;
                f.pending.add(new Pending(by.blockPosition().east(2), "kept", now + 20, false, c, null));
            }
            case "shockwave" -> HelvarAttacks.shockwave(level, h, h.position(), HelvarAttacks.damage(life), 18);
            case "fissure" -> HelvarAttacks.fissure(level, h, HelvarAttacks.damage(life));
            case "blades" -> HelvarAttacks.blades(level, h, ps, HelvarAttacks.damage(life) * 0.7F, 3);
            case "lance" -> HelvarAttacks.lance(level, h, HelvarAttacks.damage(life));
            default -> {
                f.moveUntil = 0;
                f.grabAt = f.blinkAt = -1;
                int took = move(level, h, f, ps, life, now, move);
                if (took <= 0) return false;
                f.nextMove = now + took + REST[life];
            }
        }
        return true;
    }

    /** Dev: what the fight on this Helvar is doing, for the log. */
    static String describe(ServerLevel level, UnderworldKnightEntity h) {
        Fight f = FIGHTS.get(h);
        long now = level.getGameTime();
        if (f == null) return "no fight (phase " + h.getBossPhase() + ", state " + h.getState().name() + ")";
        return String.format("life %d phase %d state %s hp %.0f/%.0f last %s next %d candles %d bound %d adds %d pending %d banners %d souls %d open %s ward %.2f",
                life(h), h.getBossPhase(), h.getState().name(), h.getHealth(), h.getMaxHealth(), f.lastMove, f.nextMove - now, f.candles.size(),
                f.bound.size(), f.adds.size(), f.pending.size(), f.banners.size(), f.souls, now < f.openUntil, wardFactor(f, life(h), now));
    }
}
