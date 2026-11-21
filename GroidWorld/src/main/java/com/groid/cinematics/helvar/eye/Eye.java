package com.groid.cinematics.helvar.eye;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.Bearers;
import com.groid.cinematics.helvar.army.Land;
import com.groid.cinematics.helvar.army.SoulRiders;
import com.groid.cinematics.helvar.clone.Ledger;
import com.groid.cinematics.wisp.Wisps;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * <b>The Eye Opens</b> (docs/post_enforcer.md, 1, 2 and 9). Some nights (one in four, {@code eyeChance}) Helvar's closed eye, the sigil on his banners, opens over the whole
 * sky of the Overworld. It is the client's to draw ({@code client.EyeFx}: the dark blue sky, the fog, the shaking, an eye the size of the world); this is what it does to the
 * players:
 * <ul>
 * <li><b>It looks at every player who is not under cover</b>, wherever they are: fewer than {@code eyeCover} (3) solid blocks overhead, glass, leaves and water not counting.
 * A seen player gains a point of heat every {@code eyeHeatTicks} (10) ticks, soul-lights gather round them, and they leave faint blue footprints (see below).</li>
 * <li><b>It sends banner-bearers</b> at a seen player every {@code eyeBannerSeconds}, at most two at once, and <b>scent-hounds</b> that follow the footprints (a trail breaks in
 * water, in rain, or within three blocks of soul fire).</li>
 * <li>The Wisp panics when it opens and again when it first sees you.</li>
 * <li>A player who dies under it is entered in the ledger, and their clone rises at the next dusk where they fell ({@link Ledger#secondReading}).</li>
 * </ul>
 * Silent: Helvar never speaks. It rolls once a night a little after dusk and closes at dawn or after {@code eyeSeconds}.
 */
public final class Eye {
    private static final String NAME = "groid_helvar_eye";
    private static final int ROLL_FROM = 12000, DUSK = 13000, ROLL_AT = 13500, ROLL_END = 18500, DAWN = 23000;
    public static final String FOR = "GroidEyeFor", UNTIL = "GroidEyeUntil", SCENT = "GroidScent", SNIFF = "GroidSniffing";
    private static final int TRAIL_MAX = 48, TRAIL_TICKS = 20 * 60;
    /** The Wisp panics this long before the sky begins to open, so its warning is heard first. */
    private static final int MAX_BANNERS = 7;
    private static final int OPEN_DELAY = 20 * 6;
    /** Helvar says "I see you" to a player the Eye finds, but not again for this long, nor unless they had been out of sight this long. */
    private static final int SPEAK_GAP = 20 * 90, HIDDEN_FOR = 20 * 10;

    private Eye() {}

    public static final class Data extends SavedData {
        public boolean active;
        public long startedAt = -1_000_000;
        public long rolledDay = -1;
        /** The day whose night the dusk roll gave the Eye (it opens at {@link #ROLL_AT}); -1 none. */
        public long pendingDay = -1;
        /** The night (by the day its dusk falls on) the Eye last opened. */
        public long nightDay = -1;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.active = t.getBoolean("active");
            d.startedAt = t.getLong("startedAt");
            d.rolledDay = t.getLong("rolledDay");
            d.pendingDay = t.contains("pendingDay") ? t.getLong("pendingDay") : -1;
            d.nightDay = t.getLong("nightDay");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("active", active);
            t.putLong("startedAt", startedAt);
            t.putLong("rolledDay", rolledDay);
            t.putLong("pendingDay", pendingDay);
            t.putLong("nightDay", nightDay);
            return t;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean active(MinecraftServer server) {
        return data(server).active;
    }

    /** The night the clock is in, by the day number its dusk falls on (a morning belongs to the night before). */
    public static long night(ServerLevel level) {
        long t = level.getDayTime();
        return t % 24000L >= 12000L ? t / 24000L : t / 24000L - 1;
    }

    private static long tod(ServerLevel level) {
        return level.getDayTime() % 24000L;
    }

    // ------------------------------------------------------------------ what the Eye keeps of each player

    private static final class St {
        int sent = -1, heatAcc;
        boolean seen, warned;
        long lastSeen = -100000, nextBanner, nextHound, unseenSince = -100000, lastSaid = -100000;
        final List<double[]> trail = new ArrayList<>();       // x, y, z, game time
        int prints;
    }

    private static final Map<UUID, St> STATE = new HashMap<>();
    private static final Set<Mob> HOUNDS = Collections.newSetFromMap(new WeakHashMap<>());

    private static St st(ServerPlayer p) {
        return STATE.computeIfAbsent(p.getUUID(), k -> new St());
    }

    // ------------------------------------------------------------------ the night's roll, the opening and the closing

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 10 != 3 || !CineConfig.ENABLED.get()) return;
        MinecraftServer server = e.getServer();
        ServerLevel level = server.overworld();
        Data d = data(server);
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(server)) {                                                                       // Helvar is gone: the Eye closes and does not open again
            if (d.active) end(server);
            return;
        }
        if (!d.active) {
            if (!CineConfig.EYE_ENABLED.get() || CineConfig.EYE_CHANCE.get() <= 0 || !Regard.gate(server)) return;
            long t = tod(level), day = level.getDayTime() / 24000L;
            if (level.getDifficulty() == Difficulty.PEACEFUL || prey(level).isEmpty()) return;   // not spent until someone is there to see it
            if (d.pendingDay == day && t >= ROLL_AT && t <= ROLL_END) {                       // the night the roll gave it
                d.pendingDay = -1;
                d.setDirty();
                start(server);
                return;
            }
            if (t < ROLL_FROM || t > ROLL_END || d.rolledDay == day) return;               // once a night, from sunset (before anyone can sleep it away)
            d.rolledDay = day;
            if (level.random.nextDouble() < CineConfig.EYE_CHANCE.get()) d.pendingDay = day;
            d.setDirty();
            return;
        }
        long t = tod(level);
        if (!CineConfig.EYE_ENABLED.get() || t < DUSK || t >= DAWN || level.getDifficulty() == Difficulty.PEACEFUL || level.getGameTime() - d.startedAt > 20L * CineConfig.EYE_SECONDS.get()) {
            end(server);
            return;
        }
        if (level.getGameTime() - d.startedAt < OPEN_DELAY) return;                       // the Wisp's alarm first, then the sky
        run(server, level);
    }

    private static List<ServerPlayer> prey(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator() && p.gameMode.getGameModeForPlayer() != GameType.CREATIVE) out.add(p);
        return out;
    }

    /** Opens the Eye now (the night's roll, or a command). */
    public static boolean start(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Data d = data(server);
        if (d.active) return false;
        d.active = true;
        d.startedAt = level.getGameTime();
        d.nightDay = night(level);
        d.setDirty();
        STATE.clear();
        for (ServerPlayer p : level.players()) Wisps.warn(p, Wisps.Kind.EYE);                // the sky follows a few seconds later (OPEN_DELAY)
        return true;
    }

    /** Closes it: the sky clears, what it sent puffs away. */
    public static void end(MinecraftServer server) {
        Data d = data(server);
        if (!d.active) return;
        d.active = false;
        d.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) CineNetwork.send(p, new CineNetwork.EyeState(0));
        STATE.clear();
        for (ServerLevel l : server.getAllLevels()) {
            List<Mob> sent = new ArrayList<>();
            for (var en : l.getAllEntities()) if (en instanceof Mob m && m.isAlive() && m.getPersistentData().contains(FOR) && m.getPersistentData().contains(UNTIL)) sent.add(m);
            for (Mob m : sent) puff(l, m);
        }
        for (Mob h : HOUNDS) h.getPersistentData().putBoolean(SNIFF, false);
        HOUNDS.clear();
    }

    private static void puff(ServerLevel level, Mob m) {
        Bearers.releaseEchoes(level, m);
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 18, 0.35, 0.6, 0.35, 0.08);
        m.discard();
    }

    // ------------------------------------------------------------------ the run of it

    /** Is the player where the Eye can see them? Fewer than {@code eyeCover} solid blocks over their head. */
    public static boolean seenBy(ServerLevel level, ServerPlayer p) {
        if (level.dimension() != Level.OVERWORLD) return false;
        BlockPos head = BlockPos.containing(p.getX(), p.getEyeY(), p.getZ());
        if (level.canSeeSky(head)) return true;
        int need = CineConfig.EYE_COVER.get(), cover = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = head.getY() + 1; y < level.getMaxBuildHeight() && cover < need; y++) {
            m.set(head.getX(), y, head.getZ());
            BlockState s = level.getBlockState(m);
            if (!s.isAir() && s.canOcclude()) cover++;
        }
        return cover < need;
    }

    private static void sync(ServerPlayer p, ServerLevel overworld, boolean force) {
        St s = st(p);
        boolean waiting = overworld.getGameTime() - data(overworld.getServer()).startedAt < OPEN_DELAY;
        int want = p.level().dimension() != Level.OVERWORLD || waiting ? 0 : s.seen ? 2 : 1;
        if (!force && want == s.sent) return;
        s.sent = want;
        CineNetwork.send(p, new CineNetwork.EyeState(want));
    }

    private static void run(MinecraftServer server, ServerLevel level) {
        long now = level.getGameTime();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            St s = st(p);
            boolean here = p.level() == level && p.isAlive() && !p.isSpectator();
            boolean play = here && p.gameMode.getGameModeForPlayer() != GameType.CREATIVE;
            boolean was = s.seen;
            s.seen = here && seenBy(level, p);
            sync(p, level, false);
            if (!s.seen && was) s.unseenSince = now;
            if (!play || !s.seen) continue;
            s.lastSeen = now;
            if (!was && now - s.lastSaid > SPEAK_GAP && now - s.unseenSince >= HIDDEN_FOR) {        // he says it when he finds them, not every time it flickers
                s.lastSaid = now;
                CineNetwork.send(p, new CineNetwork.HelvarSpeak("c_eye1", "", false));
            }
            if (!s.warned && now - data(server).startedAt > 20 * 9) {                 // let the first alarm be heard before the second
                s.warned = true;
                Wisps.warn(p, Wisps.Kind.EYESEEN);
            }
            s.heatAcc += 10;
            int every = CineConfig.EYE_HEAT_TICKS.get();
            for (int i = 0; s.heatAcc >= every && i < 20; i++) {
                s.heatAcc -= every;
                SoulRiders.heat(p, 1);
            }
            level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1.0, p.getZ(), 7, 0.7, 0.9, 0.7, 0.035);
            if (level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.3, p.getZ(), 1, 0.5, 0.2, 0.5, 0.02);
            footprints(level, p, s, now);
            int bs = CineConfig.EYE_BANNER_SECONDS.get();
            if (bs > 0 && now >= s.nextBanner) {
                s.nextBanner = now + 20L * bs / 2 + level.random.nextInt(20 * bs / 2 + 1) + 60;
                int out = sentCount(level, p);
                for (int k = 0; k < 2 && out + k < MAX_BANNERS; k++) sendBanner(level, p);
            }
            int hs = CineConfig.EYE_HOUND_SECONDS.get();
            if (hs > 0 && now >= s.nextHound && s.trail.size() >= 8) {
                s.nextHound = now + 20L * hs;
                sendHound(level, p, s);
            }
        }
        sniff(level);
        if (now % 40 < 10) lapse(level, now);
    }

    // ------------------------------------------------------------------ banner-bearers

    private static int sentCount(ServerLevel level, ServerPlayer p) {
        String me = p.getStringUUID();
        return level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(128), m -> m.isAlive() && me.equals(m.getPersistentData().getString(FOR))).size();
    }

    private static void sendBanner(ServerLevel level, ServerPlayer p) {
        String[] ids = {"minecraft:zombie", "minecraft:skeleton", "minecraft:husk", "minecraft:zombie", "minecraft:skeleton"};
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(ids[level.random.nextInt(ids.length)]));
        if (type == null) return;
        for (int tries = 0; tries < 14; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 24 + level.random.nextDouble() * 14;
            BlockPos at = Land.find(level, p.getX() + Math.cos(a) * r, p.getZ() + Math.sin(a) * r, 6);
            if (at == null || !(type.create(level) instanceof Mob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(p.getZ() - at.getZ(), p.getX() - at.getX())) - 90F, 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
            m.setPersistenceRequired();
            m.getPersistentData().putString(FOR, p.getStringUUID());
            m.getPersistentData().putLong(UNTIL, level.getGameTime() + 20L * 150);
            Bearers.raise(m);
            Bearers.hunt(m, p);
            level.addFreshEntity(m);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.8, m.getZ(), 24, 0.4, 0.8, 0.4, 0.06);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 0.8, m.getZ(), 14, 0.4, 0.8, 0.4, 0.1);
            level.playSound(null, at, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.0F, 0.6F);
            return;
        }
    }

    /** What the Eye sent does not outlast its time (or its player's absence). */
    private static void lapse(ServerLevel level, long now) {
        List<Mob> over = new ArrayList<>();
        for (var en : level.getAllEntities())
            if (en instanceof Mob m && m.isAlive() && m.getPersistentData().contains(UNTIL) && m.getPersistentData().contains(FOR) && now >= m.getPersistentData().getLong(UNTIL)) over.add(m);
        for (Mob m : over) puff(level, m);
    }

    // ------------------------------------------------------------------ footprints and scent-hounds

    private static boolean softFire(ServerLevel level, BlockPos at) {
        for (BlockPos b : BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, 2, 3))) {
            BlockState s = level.getBlockState(b);
            if (s.is(Blocks.SOUL_FIRE) || s.is(Blocks.SOUL_CAMPFIRE) && s.getValue(CampfireBlock.LIT)) return true;
        }
        return false;
    }

    /** A seen player on dry ground leaves a print every step; water, rain or soul fire breaks the trail. */
    private static void footprints(ServerLevel level, ServerPlayer p, St s, long now) {
        BlockPos at = p.blockPosition();
        if (p.isInWaterOrBubble() || level.isRainingAt(at) || softFire(level, at)) {
            s.trail.clear();
            return;
        }
        s.trail.removeIf(t -> now - (long) t[3] > TRAIL_TICKS);
        if (p.onGround()) {
            double[] last = s.trail.isEmpty() ? null : s.trail.get(s.trail.size() - 1);
            if (last == null || Math.hypot(p.getX() - last[0], p.getZ() - last[2]) >= 1.3) {
                s.trail.add(new double[]{p.getX(), p.getY(), p.getZ(), now});
                if (s.trail.size() > TRAIL_MAX) s.trail.remove(0);
            }
        }
        if (now % 20 < 10) {                                                   // the marks glow for a moment each second
            var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.3F, 0.62F, 1F), 0.9F);
            for (int i = 0; i < s.trail.size(); i++) {
                double[] t = s.trail.get(i);
                if (i + 1 < s.trail.size()) {
                    double[] n = s.trail.get(i + 1);
                    double dx = n[0] - t[0], dz = n[2] - t[2], len = Math.max(0.01, Math.hypot(dx, dz)), side = (i % 2 == 0 ? 0.16 : -0.16);
                    level.sendParticles(dust, t[0] - dz / len * side, t[1] + 0.06, t[2] + dx / len * side, 1, 0, 0, 0, 0);
                } else level.sendParticles(dust, t[0], t[1] + 0.06, t[2], 1, 0, 0, 0, 0);
            }
        }
    }

    private static void sendHound(ServerLevel level, ServerPlayer p, St s) {
        double[] head = s.trail.get(0);
        if (Math.hypot(head[0] - p.getX(), head[2] - p.getZ()) < 14) return;
        Mob h = com.groid.cinematics.helvar.army.Hounds.spawn(level, p, 28, 40, 20L * 150, false, true);
        if (h == null) return;
        h.moveTo(head[0], head[1], head[2]);
        h.setTarget(null);
        h.getPersistentData().putString(SCENT, p.getStringUUID());
        h.getPersistentData().putBoolean(SNIFF, true);
        HOUNDS.add(h);
    }

    /** A scent-hound far from its prey follows the prints (the Hound reads {@link #sniffing}); near enough, it hunts. */
    private static void sniff(ServerLevel level) {
        for (Mob h : new ArrayList<>(HOUNDS)) {
            if (!h.isAlive() || h.level() != level) {
                HOUNDS.remove(h);
                continue;
            }
            ServerPlayer owner = null;
            try {
                owner = level.getServer().getPlayerList().getPlayer(UUID.fromString(h.getPersistentData().getString(SCENT)));
            } catch (IllegalArgumentException ignored) {
            }
            St s = owner == null ? null : STATE.get(owner.getUUID());
            if (owner == null || s == null || s.trail.isEmpty() || owner.level() != level || h.distanceToSqr(owner) < 26 * 26) {
                h.getPersistentData().putBoolean(SNIFF, false);
                continue;
            }
            h.getPersistentData().putBoolean(SNIFF, true);
            h.setTarget(null);
            int near = 0;
            double best = Double.MAX_VALUE;
            for (int i = 0; i < s.trail.size(); i++) {
                double[] t = s.trail.get(i);
                double d = h.distanceToSqr(t[0], t[1], t[2]);
                if (d < best) {
                    best = d;
                    near = i;
                }
            }
            double[] goal = s.trail.get(Math.min(near + 2, s.trail.size() - 1));
            h.getNavigation().moveTo(goal[0], goal[1], goal[2], 1.4);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, h.getX(), h.getY() + 1.0, h.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
        }
    }

    /** Is this scent-hound following footprints (and so not to be pointed at its prey)? */
    public static boolean sniffing(Mob hound) {
        return HOUNDS.contains(hound) && hound.getPersistentData().getBoolean(SNIFF);
    }

    // ------------------------------------------------------------------ the second reading

    /** No sleeping through a night its roll has claimed, or while it runs: the roll is made at sunset, before beds work (12542). */
    @SubscribeEvent
    public static void sleep(net.minecraftforge.event.entity.player.PlayerSleepInBedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getServer() == null || p.level() != p.getServer().overworld()) return;
        Data d = data(p.getServer());
        if (d.active || d.pendingDay == p.level().getDayTime() / 24000L) e.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level) || p.getServer() == null) return;
        Data d = data(p.getServer());
        if (!d.active || level.dimension() != Level.OVERWORLD || p.isCreative() || p.isSpectator() || !CineConfig.CLONE_ENABLED.get()) return;
        St s = STATE.get(p.getUUID());
        if (s == null || level.getGameTime() - s.lastSeen > 100) return;                // it must have been looking
        long dt = level.getDayTime(), tod = dt % 24000L, base = dt - tod;
        long rise = (tod < DUSK ? base : base + 24000L) + ROLL_AT;                      // the next dusk
        Ledger.secondReading(p, rise);
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null && data(p.getServer()).active) {
            STATE.remove(p.getUUID());
            sync(p, p.getServer().overworld(), true);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
        STATE.remove(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null && data(p.getServer()).active) sync(p, p.getServer().overworld(), true);
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null && data(p.getServer()).active) {
            STATE.remove(p.getUUID());
            sync(p, p.getServer().overworld(), true);
        }
    }

    // ------------------------------------------------------------------ the status line (the command)

    public static String status(MinecraftServer server) {
        Data d = data(server);
        ServerLevel level = server.overworld();
        if (!d.active) return "The Eye is closed (regard " + (Regard.on(server) ? "on" : "off") + ", chance " + CineConfig.EYE_CHANCE.get() + " a night).";
        int seen = 0;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (STATE.containsKey(p.getUUID()) && STATE.get(p.getUUID()).seen) seen++;
        long left = 20L * CineConfig.EYE_SECONDS.get() - (level.getGameTime() - d.startedAt);
        return "The Eye is OPEN: " + Math.max(0, left / 20) + " s left, " + seen + " player(s) seen.";
    }
}
