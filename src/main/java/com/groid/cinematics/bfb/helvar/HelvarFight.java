package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.bark.BarkDirector;
import com.groid.cinematics.geckolib.host.Telegraphs;
import com.groid.cinematics.lore.helvar.army.SoulBlows;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.lore.helvar.clone.SoulClone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * What Helvar does in the fight beyond Block Factory's own moves: he is a king with a host, and a clerk with a sword.
 * <ul>
 * <li><b>Muster the Kept.</b> Every so often soul-fire rings mark the floor round him, then his dead climb out of them ("Rise."). Waves grow
 *     with the players present and with his phase, and are capped so the hall is never flooded.</li>
 * <li><b>The Standard.</b> From his second life (and from the start for the Echo) War Banners are raised in his hall. A soul runs from each into
 *     him, and while one stands he takes a fraction of every blow. When the last falls he is knocked down and <i>open</i> for a few seconds,
 *     then raises more.</li>
 * <li><b>False life.</b> While any of his kept dead stand he takes less from every blow, so the host has to be dealt with. A thread of soul runs
 *     from each of them into him, and his bar says what holds him (warded, held, open).</li>
 * <li><b>The Tithe.</b> What dies in his hall feeds him: his own dead a little, a player a great deal (and his host is strengthened).</li>
 * <li><b>"Hold still."</b> He stops and draws on every soul that can see him; when the wind-up ends, each of them pays a share of their life to
 *     him. Break his sight (a pillar, a wall) or hit him hard enough while he draws, and his hold breaks and he falls.</li>
 * <li><b>The Clerk.</b> A Soul Clerk comes to write the challengers into his ledger (three entries is a sentence: {@link
 *     com.groid.cinematics.geckolib.host.SoulClerk}); killing it strikes them out.</li>
 * <li><b>The Kept.</b> A player who falls in his hall stands back up for him: their soul clone ({@link SoulClone}), in their gear.</li>
 * <li><b>Edicts.</b> Once a life, at half his health, a rule for the whole hall: <i>the candles</i> (dark, and his rings burn before his dead
 *     rise), or <i>the column</i> (a Dirge Drummer whose drums quicken his waves until it is silenced).</li>
 * <li><b>The Echo</b> ({@link #ECHO}): the same Helvar after "Rise", harder. He sinks into the floor and stands up behind one of you, and what he
 *     raises rises a second time unless it is cut down while he is open.</li>
 * </ul>
 * All of his are undead of the host ({@link Units}); they carry {@code GroidCamp} = his id so the host's own rules (they are his, they do not
 * harm each other, they turn on whoever strikes a banner) apply to them.
 */
public final class HelvarFight {
    /** Set on a Helvar who has risen as the Echo. */
    public static final String ECHO = "GroidHelvarEcho", ECHO_TEAM = "groid_helvar_echo";
    private static final String CAMP = "GroidCamp", AGAIN = "GroidRisenAgain";
    private static final double ARENA = 48;
    /** "Hold still.": its wind-up, its reach, and the share of his health a challenger's blows must take in it to break his hold. */
    private static final int GRAB_WIND = 50;
    private static final double GRAB_REACH = 22;
    private static final float GRAB_BREAK = 0.04F;
    /** Of what he raises in his waves, these rise a second time for the Echo. */
    private static final Set<String> RISE_AGAIN = Set.of("legionary", "archer", "cav", "charred", "mknight", "zombie");

    private static final Map<UnderworldKnightEntity, Fight> FIGHTS = new WeakHashMap<>();

    private HelvarFight() {}

    /** A body due to rise: one of his wave (made when it rises), or a body made already ({@code ready}: a fallen player's clone). */
    private record Pending(BlockPos at, String kind, long when, boolean again, Mob ready) {}

    private static final class Fight {
        final Set<UUID> adds = new HashSet<>();
        final List<UUID> banners = new ArrayList<>();
        final List<Vec3> bannerAt = new ArrayList<>();
        final List<Pending> pending = new ArrayList<>();
        long lastSeen, nextMuster, nextBanner, openUntil, nextGrab, nextClerk, nextBlink, candlesUntil;
        long grabAt = -1, blinkAt = -1;
        float grabHurt;
        boolean toldAgain;
        int wave, lastPhase = -9, lastWard = -1, edicts;
        UUID clerk, drummer;
        Vec3 blinkTo;
        Component barName;
        String barState;
    }

    // ------------------------------------------------------------------ the fight, once a tick

    /** Called for every tick of a Helvar who is awake and in no scene. */
    static void tick(ServerLevel level, UnderworldKnightEntity h) {
        long now = level.getGameTime();
        List<ServerPlayer> ps = fighters(level, h);
        Fight f = FIGHTS.get(h);
        if (ps.isEmpty()) {
            if (f != null && now - f.lastSeen > 200) end(level, h);
            return;
        }
        boolean echo = echo(h);
        int pc = ps.size(), phase = h.getBossPhase();
        if (f == null) {
            f = new Fight();
            f.nextMuster = now + (echo ? 60 : 120);
            f.nextBanner = now + 40;
            f.nextGrab = now + 20 * (echo ? 10 : 16);
            f.nextClerk = now + 20 * (echo ? 20 : 30);
            f.nextBlink = now + 20 * 8;
            FIGHTS.put(h, f);
        }
        f.lastSeen = now;
        if (phase != f.lastPhase) {
            f.lastPhase = phase;
            f.nextBanner = now + 50;
            f.nextMuster = Math.min(f.nextMuster, now + 80);
        }

        spawnDue(level, h, f, now);

        if (now % 10 == 0) {
            watchBanners(level, h, f, ps, now);
            watchClerk(level, h, f, now, echo);
            bar(h, f, now);
        }
        edicts(level, h, f, ps, pc, echo, phase, now);
        boolean casting = HelvarAttacks.busy(h, now);
        if (!casting) grab(level, h, f, ps, echo, now);
        if (echo && !casting) blink(level, h, f, ps, now);
        HelvarAttacks.tick(level, h, ps, echo, phase, now, f.grabAt < 0 && f.blinkAt < 0);

        if (now >= f.nextMuster && f.pending.isEmpty() && f.grabAt < 0) {
            if (!muster(level, h, f, pc, echo, phase, now)) f.nextMuster = now + 100;
        }
        if ((phase == 2 || echo) && f.banners.isEmpty() && now >= f.nextBanner) raiseBanners(level, h, f, pc, echo, ps);
        if (f.clerk == null && now >= f.nextClerk && f.grabAt < 0 && !HelvarAttacks.busy(h, now)) clerk(level, h, f, ps, pc, echo, now);

        if (now % 5 == 0) wardRing(level, h, f, now);
        if (now % 20 == 0) {
            for (UUID id : f.banners) if (level.getEntity(id) instanceof Mob b && b.isAlive()) SoulFx.stream(level, b, h, 24);
            tethers(level, h, f);
            ward(level, h, f, ps, now);
        }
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

    // ------------------------------------------------------------------ Muster the Kept

    private static boolean muster(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc, boolean echo, int phase, long now) {
        f.adds.removeIf(id -> !(level.getEntity(id) instanceof Mob m) || !m.isAlive());
        int cap = Math.min(24, 8 + 4 * (pc - 1) + (echo ? 4 : 0));
        int n = Math.min(12, (phase == 2 ? 4 : 3) + (echo ? 2 : 0) + 2 * (pc - 1));
        n = Math.min(n, cap - f.adds.size() - f.pending.size());
        // the column's drums quicken the waves while the drummer lives
        double gap = (phase == 2 ? 16 : 24) * 20 * (echo ? 0.7 : 1.0) * Math.max(0.7, 1 - 0.05 * (pc - 1)) * (alive(level, f.drummer) ? 0.6 : 1.0);
        if (n <= 0) return false;
        f.wave++;
        boolean dark = now < f.candlesUntil;
        int made = 0;
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double a = a0 + i * Math.PI * 2 / n, r = 6 + level.random.nextDouble() * 5;
            BlockPos at = floor(level, h, h.getX() + Math.cos(a) * r, h.getZ() + Math.sin(a) * r);
            if (at == null) continue;
            f.pending.add(new Pending(at, kind(i, f.wave, phase, echo), now + 36, false, null));
            SoulFx.decal(level, Vec3.atBottomCenterOf(at), dark ? 2.6F : 1.6F, 36);
            // under the candles' edict the rings burn before the dead climb out of them
            if (dark) Telegraphs.fire(level, h, Vec3.atBottomCenterOf(at), 2.2, 36 + 30);
            made++;
        }
        if (made == 0) return false;
        f.nextMuster = now + (long) gap;
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.5F);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 1, h.getZ(), 60, 1.2, 1, 1.2, 0.08);
        BarkDirector.cue(h, "c_rise1");                       // "Rise."
        tell(level, h, Component.translatable("groidcinematics.fight.helvar.muster"));
        return true;
    }

    private static String kind(int i, int wave, int phase, boolean echo) {
        if (echo && i == 0 && wave % 2 == 0) return "mknight";
        if (phase == 2 && i == 0 && wave % 2 == 1) return "cav";
        if (phase == 2 && i % 4 == 2) return "charred";
        return i % (phase == 2 ? 4 : 3) == (phase == 2 ? 3 : 2) ? "archer" : "legionary";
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
            if (p.again) m.getPersistentData().putBoolean(AGAIN, true);
            ServerPlayer near = level.getNearestPlayer(h, ARENA) instanceof ServerPlayer sp ? sp : null;
            if (near != null && !near.isCreative()) m.setTarget(near);
            level.addFreshEntity(m);
            f.adds.add(m.getUUID());
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.2, m.getZ(), 24, 0.5, 0.2, 0.5, 0.05);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 10, 0.3, 0.8, 0.3, 0.06);
            if (p.ready != null) {
                BarkDirector.cue(h, "f_kept");
                tell(level, h, Component.translatable("groidcinematics.fight.helvar.kept", m.getName()));
            }
        }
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

    /** A floor {@code r} blocks from him, the first of a few tries round the circle that has one. */
    private static BlockPos ringFloor(ServerLevel level, UnderworldKnightEntity h, double r) {
        double a0 = level.random.nextDouble() * Math.PI * 2;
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

    // ------------------------------------------------------------------ the Standard

    private static void raiseBanners(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc, boolean echo, List<ServerPlayer> ps) {
        int n = 1 + (echo ? 1 : 0) + (pc >= 3 ? 1 : 0);
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double a = a0 + i * Math.PI * 2 / n;
            BlockPos at = floor(level, h, h.getX() + Math.cos(a) * 13, h.getZ() + Math.sin(a) * 13);
            if (at == null) continue;
            Mob b = Units.unit(level, "banner", at, h.getUUID());
            if (b == null) continue;
            Units.scale(b, Attributes.MAX_HEALTH, 1.0 + 0.4 * (pc - 1) + (echo ? 0.5 : 0));
            b.setHealth(b.getMaxHealth());
            b.getPersistentData().putString(CAMP, h.getUUID().toString());
            level.addFreshEntity(b);
            f.banners.add(b.getUUID());
            f.bannerAt.add(Vec3.atBottomCenterOf(at));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.getX(), b.getY() + 0.2, b.getZ(), 80, 1, 0.3, 1, 0.1);
            level.playSound(null, at, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.6F);
        }
        if (!f.banners.isEmpty()) {
            BarkDirector.cue(h, "f_banner");
            tell(level, h, Component.translatable("groidcinematics.fight.helvar.banner"));
        }
    }

    /** Which of his banners still stand; the last one falling knocks him down, open. */
    private static void watchBanners(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        if (f.banners.isEmpty()) return;
        boolean echo = echo(h);
        for (int i = f.banners.size() - 1; i >= 0; i--) {
            Mob b = level.getEntity(f.banners.get(i)) instanceof Mob m && m.isAlive() ? m : null;
            if (b != null) {
                f.bannerAt.set(i, b.position());
                continue;
            }
            Vec3 at = f.bannerAt.get(i);
            f.banners.remove(i);
            f.bannerAt.remove(i);
            // the soul in its brazier spills; stay out of it
            Telegraphs.fire(level, null, at, 4.0, 20 * 6);
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1.5, at.z, 40, 0.8, 1, 0.8, 0.08);
        }
        if (f.banners.isEmpty()) {
            f.openUntil = now + (echo ? 100 : 160);
            f.nextBanner = now + (echo ? 20 * 28 : 20 * 40);
            level.playSound(null, h.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 3F, 0.6F);
            knock(h);
            tell(level, h, Component.translatable("groidcinematics.fight.helvar.open"));
        }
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
        HelvarDirector.park(h, "idle", 0);
        var cd = net.unusual.block_factorys_bosses.entity.boss.AbstractBossEntity.DATA_ATTACK_COOLDOWN;
        if (h.getEntityData().get(cd) < 10) h.getEntityData().set(cd, 10);
    }

    // ------------------------------------------------------------------ "Hold still."

    /** He draws on every soul that can see him; when the wind-up ends, each pays. Break his sight, or hit him hard enough, and he falls. */
    private static void grab(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, boolean echo, long now) {
        if (f.grabAt >= 0) {
            long t = now - f.grabAt;
            h.getNavigation().stop();
            still(h);
            if (t % 5 == 0) level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 2.2, h.getZ(), 6, 0.8, 0.6, 0.8, 0.01);
            if (f.grabHurt >= h.getMaxHealth() * GRAB_BREAK) {
                f.grabAt = -1;
                f.nextGrab = now + 20 * (echo ? 20 : 28);
                h.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                level.playSound(null, h.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
                level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 1.6, h.getZ(), 40, 0.8, 1, 0.8, 0.12);
                knock(h);
                tell(level, h, Component.translatable("groidcinematics.fight.helvar.grab_broken"));
                return;
            }
            if (t < GRAB_WIND) return;
            f.grabAt = -1;
            f.nextGrab = now + 20 * (echo ? 20 : 28);
            int took = 0;
            for (ServerPlayer p : ps) {
                if (p.distanceTo(h) > GRAB_REACH || !h.hasLineOfSight(p)) continue;
                if (SoulBlows.drink(h, p, echo ? 0.2F : 0.15F, true) > 0) took++;
            }
            if (took > 0) {
                h.heal(h.getMaxHealth() * 0.025F * took);
                level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2F, 0.6F);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 1.4, h.getZ(), 50, 0.6, 1, 0.6, 0.1);
            }
            return;
        }
        if (now < f.nextGrab || now < f.openUntil || f.blinkAt >= 0) return;
        List<ServerPlayer> seen = new ArrayList<>();
        for (ServerPlayer p : ps) if (!p.isCreative() && p.distanceTo(h) <= GRAB_REACH && h.hasLineOfSight(p)) seen.add(p);
        if (seen.isEmpty()) return;
        f.grabAt = now;
        f.grabHurt = 0;
        settle(h);
        h.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, GRAB_WIND + 5, 6, false, false));
        for (ServerPlayer p : seen) SoulFx.stream(level, p, h, GRAB_WIND);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3F, 0.6F);
        BarkDirector.cue(h, "hold");                          // "Hold still."
        tell(level, h, Component.translatable("groidcinematics.fight.helvar.grab"));
    }

    // ------------------------------------------------------------------ the Clerk

    private static void clerk(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, int pc, boolean echo, long now) {
        BlockPos at = ringFloor(level, h, 12);
        Mob c = at == null ? null : Units.unit(level, "clerk", at, h.getUUID());
        if (c == null) {
            f.nextClerk = now + 20 * 60;
            return;
        }
        Units.scale(c, Attributes.MAX_HEALTH, 0.3 * (pc - 1) + (echo ? 0.5 : 0));
        c.setHealth(c.getMaxHealth());
        c.getPersistentData().putString(CAMP, h.getUUID().toString());
        ServerPlayer prey = ps.get(level.random.nextInt(ps.size()));
        if (!prey.isCreative()) c.setTarget(prey);
        level.addFreshEntity(c);
        f.clerk = c.getUUID();
        f.adds.add(c.getUUID());
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX(), c.getY() + 0.2, c.getZ(), 40, 0.6, 0.3, 0.6, 0.06);
        level.playSound(null, at, SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 2F, 0.6F);
        BarkDirector.cue(h, "f_clerk");
        tell(level, h, Component.translatable("groidcinematics.fight.helvar.clerk"));
    }

    private static void watchClerk(ServerLevel level, UnderworldKnightEntity h, Fight f, long now, boolean echo) {
        if (f.clerk == null || alive(level, f.clerk)) return;
        f.clerk = null;
        f.nextClerk = now + 20 * (echo ? 30 : 40);
    }

    // ------------------------------------------------------------------ Edicts

    /** Once a life at half his health (the Echo: two, at two thirds and a third), a rule for the whole hall. */
    private static void edicts(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, int pc, boolean echo, int phase, long now) {
        float r = h.getHealth() / h.getMaxHealth();
        if (!echo) {
            if (r < 0.5F && (f.edicts & 1) == 0) {
                f.edicts |= 1;
                if (phase == 0) candles(level, h, f, ps, now);
                else column(level, h, f, pc, echo, now);
            }
        } else {
            if (r < 0.66F && (f.edicts & 1) == 0) {
                f.edicts |= 1;
                column(level, h, f, pc, echo, now);
            }
            if (r < 0.33F && (f.edicts & 2) == 0) {
                f.edicts |= 2;
                candles(level, h, f, ps, now);
            }
        }
    }

    /** The candles: the hall goes dark, and for a while his rings burn before his dead climb out of them. */
    private static void candles(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        f.candlesUntil = now + 20 * 25;
        f.nextMuster = Math.min(f.nextMuster, now + 40);
        for (ServerPlayer p : ps) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 25, 0, false, false));
        level.playSound(null, h.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3F, 0.5F);
        level.sendParticles(ParticleTypes.SMOKE, h.getX(), h.getY() + 2, h.getZ(), 120, 8, 2, 8, 0.02);
        BarkDirector.cue(h, "f_candles");
        tell(level, h, Component.translatable("groidcinematics.fight.helvar.candles"));
    }

    /** The column: a Dirge Drummer at the edge of the hall; its drums quicken his waves (and drive his dead: {@code Drums}) until it falls. */
    private static void column(ServerLevel level, UnderworldKnightEntity h, Fight f, int pc, boolean echo, long now) {
        BlockPos at = ringFloor(level, h, 16);
        Mob d = at == null ? null : Units.unit(level, "drummer", at, h.getUUID());
        if (d == null) return;
        Units.scale(d, Attributes.MAX_HEALTH, 0.3 * (pc - 1) + (echo ? 0.5 : 0));
        d.setHealth(d.getMaxHealth());
        d.getPersistentData().putString(CAMP, h.getUUID().toString());
        level.addFreshEntity(d);
        f.drummer = d.getUUID();
        f.adds.add(d.getUUID());
        f.nextMuster = Math.min(f.nextMuster, now + 60);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d.getX(), d.getY() + 0.2, d.getZ(), 40, 0.6, 0.3, 0.6, 0.06);
        BarkDirector.cue(h, "f_column");
        tell(level, h, Component.translatable("groidcinematics.fight.helvar.column"));
    }

    // ------------------------------------------------------------------ the Echo: he sinks, and stands up behind you

    private static void blink(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        if (f.blinkAt >= 0) {
            h.getNavigation().stop();
            still(h);
            if (now == f.blinkAt - 15) h.setInvisible(true);
            if (now % 3 == 0) level.sendParticles(ParticleTypes.SOUL, f.blinkTo.x, f.blinkTo.y + 0.2, f.blinkTo.z, 4, 0.5, 0.1, 0.5, 0.02);
            if (now < f.blinkAt) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 0.3, h.getZ(), 6, 0.5, 0.2, 0.5, 0.01);
                return;
            }
            f.blinkAt = -1;
            level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 0.5, h.getZ(), 30, 0.5, 0.3, 0.5, 0.05);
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
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 0.2, h.getZ(), 60, 0.8, 0.2, 0.8, 0.12);
            level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3F, 0.6F);
            level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.5F, 1.2F);
            HelvarAttacks.arrive(level, h);
            return;
        }
        if (now < f.nextBlink || f.grabAt >= 0 || now < f.openUntil) return;
        ServerPlayer prey = null;
        for (ServerPlayer p : ps) if (!p.isCreative() && (prey == null || level.random.nextBoolean())) prey = p;
        if (prey == null) return;
        Vec3 look = prey.getLookAngle().multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-4) look = new Vec3(0, 0, 1);
        look = look.normalize();
        BlockPos at = floor(level, h, prey.getX() - look.x * 3, prey.getZ() - look.z * 3);
        if (at == null || Math.abs(at.getY() - prey.getY()) > 3) {
            f.nextBlink = now + 40;
            return;
        }
        f.blinkTo = Vec3.atBottomCenterOf(at);
        f.blinkAt = now + 30;
        settle(h);
        f.nextBlink = now + 20 * (16 + level.random.nextInt(8));
        SoulFx.decal(level, f.blinkTo, 1.4F, 30);
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.5F, 0.4F);
        level.playSound(null, at, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 1.2F, 1.3F);
    }

    // ------------------------------------------------------------------ the ward, its threads and its bar

    private static double wardFactor(Fight f, boolean echo, long now) {
        if (now < f.openUntil) return echo ? 1.15 : 1.3;
        if (!f.banners.isEmpty()) return echo ? 0.25 : 0.35;
        if (!f.adds.isEmpty()) return echo ? 0.6 : 0.7;
        return 1.0;
    }

    private static void ward(ServerLevel level, UnderworldKnightEntity h, Fight f, List<ServerPlayer> ps, long now) {
        f.adds.removeIf(id -> !(level.getEntity(id) instanceof Mob m) || !m.isAlive());
        int state = now < f.openUntil ? 3 : !f.banners.isEmpty() ? 2 : !f.adds.isEmpty() ? 1 : 0;
        if (state != f.lastWard) {
            f.lastWard = state;
            if (state == 1) tell(level, h, Component.translatable("groidcinematics.fight.helvar.false_life"));
        }
        if (state >= 1 && state <= 2 && now % 40 == 0) level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 1.4, h.getZ(), 6, 0.5, 0.8, 0.5, 0.02);
    }

    /** What holds him, drawn at his feet (Block Factory's bar draws no name): a ring of soul fire while a banner wards him, a thin ring of souls while his dead hold him. */
    private static void wardRing(ServerLevel level, UnderworldKnightEntity h, Fight f, long now) {
        boolean banner = now >= f.openUntil && !f.banners.isEmpty(), held = now >= f.openUntil && !banner && !f.adds.isEmpty();
        if (!banner && !held) return;
        int n = banner ? 20 : 12;
        double r = banner ? 2.2 : 1.8, turn = now * 0.05;
        for (int i = 0; i < n; i++) {
            double a = turn + i * Math.PI * 2 / n;
            level.sendParticles(banner ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL, h.getX() + Math.cos(a) * r, h.getY() + 0.15, h.getZ() + Math.sin(a) * r, 1, 0, 0.02, 0, 0);
        }
    }

    /** A thread of soul from each of his dead into him (the nearest few): what holds his life, to be seen. */
    private static void tethers(ServerLevel level, UnderworldKnightEntity h, Fight f) {
        List<Mob> held = new ArrayList<>();
        for (UUID id : f.adds) if (level.getEntity(id) instanceof Mob m && m.isAlive() && m.distanceToSqr(h) < ARENA * ARENA) held.add(m);
        held.sort((a, b) -> Double.compare(a.distanceToSqr(h), b.distanceToSqr(h)));
        for (int i = 0; i < Math.min(8, held.size()); i++) SoulFx.stream(level, held.get(i), h, 22);
    }

    /** His bar names what holds him: his banners, his dead, or nothing (open). Block Factory knows the bar by its id, not its name. */
    private static void bar(UnderworldKnightEntity h, Fight f, long now) {
        ServerBossEvent bar = HelvarDirector.bossEvent(h);
        if (bar == null) return;
        if (f.barName == null) f.barName = bar.getName();
        String state = now < f.openUntil ? "open" : !f.banners.isEmpty() ? "warded" : !f.adds.isEmpty() ? "held" : null;
        if (Objects.equals(state, f.barState)) return;
        f.barState = state;
        bar.setName(state == null ? f.barName : f.barName.copy().append(Component.translatable("groidcinematics.fight.helvar.bar." + state)));
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof UnderworldKnightEntity h)) return;
        Fight f = FIGHTS.get(h);
        if (f == null) return;
        if (f.grabAt >= 0) f.grabHurt += e.getAmount();      // what the blow was worth before his ward: the hold breaks on blows, not on what gets through
        e.setAmount((float) (e.getAmount() * wardFactor(f, echo(h), h.level().getGameTime())));
    }

    // ------------------------------------------------------------------ the Tithe, the Kept, and rising again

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
                // the Echo's dead do not stay down: what falls rises once more, unless he was open when it fell
                String kind = dead.getPersistentData().getString(Units.KIND);
                if (echo(h) && now >= f.openUntil && !dead.getPersistentData().getBoolean(AGAIN) && RISE_AGAIN.contains(kind)) {
                    BlockPos at = dead.blockPosition();
                    f.pending.add(new Pending(at, kind, now + 50, true, null));
                    SoulFx.decal(level, Vec3.atBottomCenterOf(at), 1.2F, 50);
                    if (!f.toldAgain) {
                        f.toldAgain = true;
                        tell(level, h, Component.translatable("groidcinematics.fight.helvar.again"));
                    }
                }
            } else if (dead instanceof ServerPlayer sp && dead.distanceTo(h) < ARENA) {
                feed(level, dead, h, 0.08F);
                for (UUID id : f.adds)
                    if (level.getEntity(id) instanceof Mob m && m.isAlive()) m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 0));
                tell(level, h, Component.translatable("groidcinematics.fight.helvar.feast"));
                // the fallen stands back up for him, in their own gear (made now, while they still wear it; their clone drops nothing)
                if (!sp.isCreative() && CineConfig.CLONE_ENABLED.get()) {
                    SoulClone c = SoulClone.make(level, sp.getUUID(), sp.getGameProfile().getName(), SoulClone.snapshot(sp), sp.getX(), sp.getY(), sp.getZ(), false);
                    if (c != null) {
                        f.pending.add(new Pending(sp.blockPosition(), "kept", now + 50, false, c));
                        SoulFx.decal(level, sp.position(), 1.4F, 50);
                    }
                }
            }
        }
    }

    private static void feed(ServerLevel level, LivingEntity from, UnderworldKnightEntity h, float share) {
        SoulFx.stream(level, from, h, 24);
        level.playSound(null, from.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.7F);
        h.heal(h.getMaxHealth() * share);
    }

    // ------------------------------------------------------------------ ending it

    /** The fight is over for this Helvar (a scene begins, nobody is left, he is gone): what he raised burns away. */
    static void end(ServerLevel level, UnderworldKnightEntity h) {
        HelvarAttacks.end(h);
        Fight f = FIGHTS.remove(h);
        if (f == null) return;
        h.setInvisible(false);
        if (f.barName != null) {
            ServerBossEvent bar = HelvarDirector.bossEvent(h);
            if (bar != null) bar.setName(f.barName);
        }
        List<UUID> all = new ArrayList<>(f.adds);
        all.addAll(f.banners);
        for (UUID id : all) {
            if (!(level.getEntity(id) instanceof Mob m) || !m.isAlive()) continue;
            if (h.isAlive()) SoulFx.stream(level, m, h, 20);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.8, 0.3, 0.05);
            m.discard();
        }
    }

    /** Dev ({@code /groidcine helvar fight <move>}): one of his moves now, for testing them one by one. False if there is no fight to do it in. */
    static boolean force(ServerLevel level, UnderworldKnightEntity h, String move, ServerPlayer by) {
        long now = level.getGameTime();
        if (move.equals("start") || move.equals("second") || move.equals("echo")) {
            HelvarFight.end(level, h);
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
        boolean echo = echo(h);
        switch (move) {
            case "muster" -> { f.pending.clear(); f.nextMuster = now; }
            case "grab" -> { f.grabAt = -1; f.nextGrab = now; f.openUntil = 0; }
            case "clerk" -> { f.clerk = null; f.nextClerk = now; }
            case "banners" -> { f.nextBanner = now; }
            case "open" -> { for (UUID id : f.banners) if (level.getEntity(id) instanceof Mob b) b.kill(); }
            case "candles" -> candles(level, h, f, ps, now);
            case "column" -> column(level, h, f, ps.size(), echo, now);
            case "half" -> h.setHealth(h.getMaxHealth() * 0.49F);
            case "blink" -> { f.nextBlink = now; f.openUntil = 0; }
            case "pillars", "lines", "candlefall", "grasp", "nova", "shockwave", "fissure", "blades", "lance" -> {
                return HelvarAttacks.cast(level, h, move, ps, echo, h.getBossPhase());
            }
            case "kept" -> {
                if (by == null) return false;
                SoulClone c = SoulClone.make(level, by.getUUID(), by.getGameProfile().getName(), SoulClone.snapshot(by), by.getX() + 2, by.getY(), by.getZ(), false);
                if (c == null) return false;
                f.pending.add(new Pending(by.blockPosition().east(2), "kept", now + 20, false, c));
            }
            default -> { return false; }
        }
        return true;
    }

    /** Dev: what the fight on this Helvar is doing, for the log. */
    static String describe(ServerLevel level, UnderworldKnightEntity h) {
        Fight f = FIGHTS.get(h);
        long now = level.getGameTime();
        if (f == null) return "no fight (phase " + h.getBossPhase() + ", state " + h.getState().name() + ")";
        return String.format("phase %d state %s hp %.0f/%.0f echo %s adds %d pending %d banners %d clerk %s drummer %s grab %s blink %s open %s ward %.2f bar %s",
                h.getBossPhase(), h.getState().name(), h.getHealth(), h.getMaxHealth(), echo(h), f.adds.size(), f.pending.size(), f.banners.size(),
                alive(level, f.clerk), alive(level, f.drummer), f.grabAt >= 0, f.blinkAt >= 0, now < f.openUntil, wardFactor(f, echo(h), now),
                HelvarDirector.bossEvent(h) == null ? "-" : HelvarDirector.bossEvent(h).getName().getString());
    }

    private static void tell(ServerLevel level, UnderworldKnightEntity h, Component c) {
        for (ServerPlayer p : fighters(level, h)) p.displayClientMessage(c, true);
    }
}
