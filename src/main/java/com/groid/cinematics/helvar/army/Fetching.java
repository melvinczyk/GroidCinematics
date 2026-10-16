package com.groid.cinematics.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Fetching.</b> A small chance each night, and then a long cooldown ({@code fetchingCooldownDays}): at dusk Helvar says one thing, the
 * world goes dark and fills with rising souls, and Soul Hounds are loosed on every player in the Overworld, as many at a time as can be
 * kept running ({@code 12 + 5 per player}, at most 36), until {@code fetchingHounds} (80) have been slain, or the dawn, when what is left
 * of the pack burns away. The sky and the souls are the client's ({@code client.FetchingFx}, told by {@link CineNetwork.Fetching}); there
 * is no title and no banner: the voice and the dark are all the warning.
 */
public final class Fetching {
    private static final String NAME = "groid_helvar_fetching";
    /** Night, by the Overworld clock: dusk is at 13000 and the dawn begins at 23000. The roll comes a little after dusk. */
    private static final int ROLL_FROM = 12000, DUSK = 13000, ROLL_AT = 13500, DAWN = 23000;

    private Fetching() {}

    public static final class Data extends SavedData {
        public boolean active;
        public int kills;
        public long startedAt = -1_000_000, rolledDay = -1;
        /** The day whose night the dusk roll gave the Fetching (it begins at ROLL_AT); -1 none. */
        public long pendingDay = -1;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.active = t.getBoolean("active");
            d.kills = t.getInt("kills");
            d.startedAt = t.getLong("startedAt");
            d.rolledDay = t.getLong("rolledDay");
            d.pendingDay = t.contains("pendingDay") ? t.getLong("pendingDay") : -1;
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("active", active);
            t.putInt("kills", kills);
            t.putLong("startedAt", startedAt);
            t.putLong("rolledDay", rolledDay);
            t.putLong("pendingDay", pendingDay);
            return t;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean active(MinecraftServer server) {
        return data(server).active;
    }

    private static long tod(ServerLevel level) {
        return level.getDayTime() % 24000L;
    }

    private static List<ServerPlayer> prey(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (p.isAlive() && !p.isSpectator() && !p.isCreative()) out.add(p);
        return out;
    }

    // ------------------------------------------------------------------ beginning and ending

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 7 || !CineConfig.ENABLED.get() || !CineConfig.HELVAR_WATCH.get()) return;
        MinecraftServer server = e.getServer();
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(server)) {
            end(server, false);
            return;
        }
        ServerLevel level = server.overworld();
        Data d = data(server);
        if (d.active) {
            run(server, level, d);
            return;
        }
        if (!CineConfig.FETCHING_ENABLED.get() || CineConfig.FETCHING_CHANCE.get() <= 0) return;
        long t = tod(level), day = level.getDayTime() / 24000L;
        if (level.getDifficulty() == Difficulty.PEACEFUL || prey(level).isEmpty()) return;  // not spent until someone is there to hunt
        if (d.pendingDay == day && t >= ROLL_AT && t <= DAWN - 2000) {                      // the night the roll gave it
            d.pendingDay = -1;
            d.setDirty();
            start(server);
            return;
        }
        if (t < ROLL_FROM || t > DAWN - 2000 || d.rolledDay == day) return;              // once a night, from sunset (before anyone can sleep it away)
        d.rolledDay = day;
        d.setDirty();
        if (level.getGameTime() - d.startedAt < 24000L * CineConfig.FETCHING_COOLDOWN_DAYS.get()) return;
        if (level.random.nextDouble() < CineConfig.FETCHING_CHANCE.get()) d.pendingDay = day;
    }

    /** Begins it now (the dusk's roll, or a command). */
    public static boolean start(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Data d = data(server);
        if (d.active || !com.groid.cinematics.helvar.army.Hounds.available()) return false;
        d.active = true;
        d.kills = 0;
        d.startedAt = level.getGameTime();
        d.setDirty();
        for (ServerPlayer p : level.players()) {
            CineNetwork.send(p, new CineNetwork.HelvarSpeak("c_fetch1", "", false));
            CineNetwork.send(p, new CineNetwork.Fetching(true));
            com.groid.cinematics.wisp.Wisps.warn(p, com.groid.cinematics.wisp.Wisps.Kind.HOUNDS);
        }
        return true;
    }

    /** Ends it: the dark lifts, and what is left of the pack burns away. {@code victory}: the count was reached. */
    public static void end(MinecraftServer server, boolean victory) {
        ServerLevel level = server.overworld();
        Data d = data(server);
        if (!d.active) return;
        d.active = false;
        d.setDirty();
        for (ServerPlayer p : level.players()) CineNetwork.send(p, new CineNetwork.Fetching(false));
        for (ServerLevel l : server.getAllLevels())
            for (Mob m : hounds(l)) {
                l.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 24, 0.5, 0.7, 0.5, 0.06);
                m.discard();
            }
    }

    /** Every loaded hound of the Fetching in {@code level}. */
    private static List<Mob> hounds(ServerLevel level) {
        List<Mob> out = new ArrayList<>();
        for (var en : level.getAllEntities()) if (en instanceof Mob m && m.isAlive() && m.getPersistentData().getBoolean(Hounds.EVENT)) out.add(m);
        return out;
    }

    // ------------------------------------------------------------------ the run of it

    private static void run(MinecraftServer server, ServerLevel level, Data d) {
        long t = tod(level);
        List<ServerPlayer> prey = prey(level);
        if (d.kills >= CineConfig.FETCHING_HOUNDS.get()) {
            end(server, true);
            return;
        }
        if (t < DUSK || t >= DAWN || level.getDifficulty() == Difficulty.PEACEFUL) {          // it is day
            end(server, false);
            return;
        }
        if (prey.isEmpty()) return;
        List<Mob> pack = hounds(level);
        int cap = Math.min(36, 12 + 5 * prey.size()), target = CineConfig.FETCHING_HOUNDS.get();
        // a hound left behind comes back to the hunt: out of the ground near whoever is nearest to nobody
        for (Mob m : pack) {
            double best = Double.MAX_VALUE;
            for (ServerPlayer p : prey) best = Math.min(best, p.distanceToSqr(m));
            if (best > 80 * 80) {
                ServerPlayer p = prey.get(level.random.nextInt(prey.size()));
                m.discard();
                Hounds.spawn(level, p, 30, 44, 0, true, false);
            }
        }
        int room = Math.min(3, cap - pack.size()), left = target - d.kills - pack.size();
        for (int i = 0; i < room && i < left; i++) Hounds.spawn(level, prey.get(level.random.nextInt(prey.size())), 26, 42, 0, true, false);
        // a far howl now and then
        if (level.random.nextInt(8) == 0) {
            ServerPlayer p = prey.get(level.random.nextInt(prey.size()));
            double a = level.random.nextDouble() * Math.PI * 2;
            BlockPos at = BlockPos.containing(p.getX() + Math.cos(a) * 34, p.getY(), p.getZ() + Math.sin(a) * 34);
            level.playSound(null, at, SoundEvents.WOLF_GROWL, SoundSource.HOSTILE, 2.0F, 0.32F);
            level.playSound(null, at, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.5F);
        }
    }

    /** No sleeping through a night its roll has claimed, or while it runs: the roll is made at sunset, before beds work (12542). */
    @SubscribeEvent
    public static void sleep(net.minecraftforge.event.entity.player.PlayerSleepInBedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getServer() == null || p.level() != p.getServer().overworld()) return;
        Data d = data(p.getServer());
        if (d.active || d.pendingDay == p.level().getDayTime() / 24000L) e.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide() || !v.getPersistentData().getBoolean(Hounds.EVENT) || v.getServer() == null) return;
        Data d = data(v.getServer());
        if (!d.active) return;
        d.kills++;
        d.setDirty();
    }

    // ------------------------------------------------------------------ telling the clients

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        sync(e.getEntity());
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        sync(e.getEntity());
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        sync(e.getEntity());
    }

    private static void sync(net.minecraft.world.entity.player.Player pl) {
        if (pl instanceof ServerPlayer p && p.getServer() != null) CineNetwork.send(p, new CineNetwork.Fetching(data(p.getServer()).active));
    }
}
