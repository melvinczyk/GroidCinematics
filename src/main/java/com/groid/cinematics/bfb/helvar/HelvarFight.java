package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.lore.helvar.army.SoulFx;
import com.groid.cinematics.lore.helvar.army.Units;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * What Helvar does in the fight beyond Block Factory's own moves: he is a king with a host.
 * <ul>
 * <li><b>Muster the Kept.</b> Every so often soul-fire rings mark the floor round him, then his dead climb out of them. Waves grow with the
 *     players present and with his phase, and are capped so the hall is never flooded.</li>
 * <li><b>The Standard.</b> From his second life (and from the start for the Echo) War Banners are raised in his hall. A soul runs from each into
 *     him, and while one stands he takes a fraction of every blow. When the last falls he is <i>open</i> for a few seconds, then raises more.</li>
 * <li><b>False life.</b> While any of his kept dead stand he takes less from every blow, so the host has to be dealt with.</li>
 * <li><b>The Tithe.</b> What dies in his hall feeds him: his own dead a little, a player a great deal (and his host is strengthened).</li>
 * </ul>
 * All of his are undead of the host ({@link Units}); they carry {@code GroidCamp} = his id so the host's own rules (they are his, they do not
 * harm each other, they turn on whoever strikes a banner) apply to them. The Echo ({@link #ECHO}) is the same Helvar after "Rise": the same
 * tuning, harder.
 */
public final class HelvarFight {
    /** Set on a Helvar who has risen as the Echo. */
    public static final String ECHO = "GroidHelvarEcho", ECHO_TEAM = "groid_helvar_echo";
    private static final String CAMP = "GroidCamp";
    private static final double ARENA = 48;

    private static final Map<UnderworldKnightEntity, Fight> FIGHTS = new WeakHashMap<>();

    private HelvarFight() {}

    private record Pending(BlockPos at, String kind, long when) {}

    private static final class Fight {
        final Set<UUID> adds = new HashSet<>();
        final List<UUID> banners = new ArrayList<>();
        final List<Vec3> bannerAt = new ArrayList<>();
        final List<Pending> pending = new ArrayList<>();
        long lastSeen, nextMuster, nextBanner, openUntil;
        int wave, lastPhase = -9, lastWard = -1;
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
            FIGHTS.put(h, f);
        }
        f.lastSeen = now;
        if (phase != f.lastPhase) {
            f.lastPhase = phase;
            f.nextBanner = now + 50;
            f.nextMuster = Math.min(f.nextMuster, now + 80);
        }

        spawnDue(level, h, f, now);

        if (now % 10 == 0) watchBanners(level, h, f, ps, now);

        if (now >= f.nextMuster && f.pending.isEmpty()) {
            if (!muster(level, h, f, pc, echo, phase, now)) f.nextMuster = now + 100;
        }
        if ((phase == 2 || echo) && f.banners.isEmpty() && now >= f.nextBanner) raiseBanners(level, h, f, pc, echo, ps);

        if (now % 20 == 0) {
            for (UUID id : f.banners) if (level.getEntity(id) instanceof Mob b && b.isAlive()) SoulFx.stream(level, b, h, 24);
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
        double gap = (phase == 2 ? 16 : 24) * 20 * (echo ? 0.7 : 1.0) * Math.max(0.7, 1 - 0.05 * (pc - 1));
        if (n <= 0) return false;
        f.wave++;
        int made = 0;
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double a = a0 + i * Math.PI * 2 / n, r = 6 + level.random.nextDouble() * 5;
            BlockPos at = floor(level, h, h.getX() + Math.cos(a) * r, h.getZ() + Math.sin(a) * r);
            if (at == null) continue;
            f.pending.add(new Pending(at, kind(i, f.wave, phase, echo), now + 36));
            SoulFx.decal(level, Vec3.atBottomCenterOf(at), 1.6F, 36);
            made++;
        }
        if (made == 0) return false;
        f.nextMuster = now + (long) gap;
        level.playSound(null, h.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.5F);
        level.playSound(null, h.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 1, h.getZ(), 60, 1.2, 1, 1.2, 0.08);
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
            Mob m = Units.unit(level, p.kind, p.at, h.getUUID());
            if (m == null) m = Units.unit(level, "zombie", p.at, h.getUUID());
            if (m == null) continue;
            m.getPersistentData().putString(CAMP, h.getUUID().toString());
            ServerPlayer near = level.getNearestPlayer(h, ARENA) instanceof ServerPlayer sp ? sp : null;
            if (near != null && !near.isCreative()) m.setTarget(near);
            level.addFreshEntity(m);
            f.adds.add(m.getUUID());
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.2, m.getZ(), 24, 0.5, 0.2, 0.5, 0.05);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 10, 0.3, 0.8, 0.3, 0.06);
        }
    }

    /** A standable floor near {@code hy} at (x, z): his hall has a roof, so the heightmap is no use. */
    private static BlockPos floor(ServerLevel level, UnderworldKnightEntity h, double x, double z) {
        int bx = Mth.floor(x), bz = Mth.floor(z), top = Mth.floor(h.getY()) + 3;
        for (int y = top; y > top - 8; y--) {
            BlockPos p = new BlockPos(bx, y, bz);
            if (level.getBlockState(p.below()).isSolid() && level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                    && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                    && level.getFluidState(p).isEmpty()) return p;
        }
        return null;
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
        if (!f.banners.isEmpty()) tell(level, h, Component.translatable("groidcinematics.fight.helvar.banner"));
    }

    /** Which of his banners still stand; the last one falling opens him. */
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
            com.groid.cinematics.geckolib.host.Telegraphs.fire(level, null, at, 4.0, 20 * 6);
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1.5, at.z, 40, 0.8, 1, 0.8, 0.08);
        }
        if (f.banners.isEmpty()) {
            f.openUntil = now + (echo ? 100 : 160);
            f.nextBanner = now + (echo ? 20 * 28 : 20 * 40);
            level.playSound(null, h.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 3F, 0.6F);
            tell(level, h, Component.translatable("groidcinematics.fight.helvar.open"));
        }
    }

    // ------------------------------------------------------------------ the ward and its message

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

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof UnderworldKnightEntity h)) return;
        Fight f = FIGHTS.get(h);
        if (f == null) return;
        e.setAmount((float) (e.getAmount() * wardFactor(f, echo(h), h.level().getGameTime())));
    }

    // ------------------------------------------------------------------ the Tithe

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        for (var en : new ArrayList<>(FIGHTS.entrySet())) {
            UnderworldKnightEntity h = en.getKey();
            Fight f = en.getValue();
            if (h.level() != level || !h.isAlive()) continue;
            if (f.adds.remove(dead.getUUID())) {
                feed(level, dead, h, 0.012F);
            } else if (dead instanceof ServerPlayer && dead.distanceTo(h) < ARENA) {
                feed(level, dead, h, 0.08F);
                for (UUID id : f.adds)
                    if (level.getEntity(id) instanceof Mob m && m.isAlive()) m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 0));
                tell(level, h, Component.translatable("groidcinematics.fight.helvar.feast"));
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
        Fight f = FIGHTS.remove(h);
        if (f == null) return;
        List<UUID> all = new ArrayList<>(f.adds);
        all.addAll(f.banners);
        for (UUID id : all) {
            if (!(level.getEntity(id) instanceof Mob m) || !m.isAlive()) continue;
            if (h.isAlive()) SoulFx.stream(level, m, h, 20);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.8, 0.3, 0.05);
            m.discard();
        }
    }

    private static void tell(ServerLevel level, UnderworldKnightEntity h, Component c) {
        for (ServerPlayer p : fighters(level, h)) p.displayClientMessage(c, true);
    }
}
