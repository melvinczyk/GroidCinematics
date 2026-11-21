package com.groid.cinematics.helvar.eye;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * <b>Ledger at dawn</b> and <b>the dreams of the ledger</b> (docs/post_enforcer.md, 6 and 22). Every one of Helvar's that falls in the night is counted
 * ({@link #kept}, called where the fall is written in his ledger). At the next dawn, if any fell or the Eye opened, faint blue script drifts across the clouds
 * for a minute with a tally of that count and no name ({@code client.LedgerDawnFx}). A player who wakes after an Eye night dreams, once, of a page with their own name half
 * written ({@code client.DreamFx}); never in the same night twice.
 */
public final class Dawn {
    private static final String NAME = "groid_helvar_dawn", DREAM = "GroidLedgerDream";

    private Dawn() {}

    public static final class Data extends SavedData {
        public long keptNight = -1, shownNight = -1;
        public int kept;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.keptNight = t.getLong("keptNight");
            d.shownNight = t.getLong("shownNight");
            d.kept = t.getInt("kept");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putLong("keptNight", keptNight);
            t.putLong("shownNight", shownNight);
            t.putInt("kept", kept);
            return t;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    /** One of his has fallen: counted for this night if it is night in the Overworld. */
    public static void kept(ServerLevel level) {
        if (level.getServer() == null || !CineConfig.DAWN_LEDGER.get()) return;
        ServerLevel ow = level.getServer().overworld();
        if (ow.getDayTime() % 24000L < 12000L) return;
        Data d = data(level.getServer());
        long night = Eye.night(ow);
        if (d.keptNight != night) {
            d.keptNight = night;
            d.kept = 0;
        }
        d.kept++;
        d.setDirty();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 40 != 29 || !CineConfig.ENABLED.get() || !CineConfig.DAWN_LEDGER.get()) return;
        MinecraftServer server = e.getServer();
        ServerLevel level = server.overworld();
        long t = level.getDayTime() % 24000L;
        if (t < 23000L && t > 1500L) return;                                    // the dawn (a night slept through shows it on waking)
        if (!Regard.gate(server)) return;
        Data d = data(server);
        long night = Eye.night(level);
        if (d.shownNight == night) return;
        boolean eye = Eye.data(server).nightDay == night;
        int kept = d.keptNight == night ? d.kept : 0;
        if (kept <= 0 && !eye) return;
        d.shownNight = night;
        d.setDirty();
        show(server, kept);
    }

    /** Draws the script over every player in the Overworld. */
    public static void show(MinecraftServer server, int kept) {
        for (ServerPlayer p : server.getPlayerList().getPlayers())
            if (p.level().dimension() == Level.OVERWORLD) CineNetwork.send(p, new CineNetwork.DawnLedger(kept));
    }

    @SubscribeEvent
    public static void woke(PlayerWakeUpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getServer() == null || !CineConfig.LEDGER_DREAMS.get() || !CineConfig.ENABLED.get()) return;
        ServerLevel level = p.getServer().overworld();
        if (level.getDayTime() % 24000L > 5000L || !Regard.gate(p.getServer())) return;
        long night = Eye.night(level);
        if (Eye.data(p.getServer()).nightDay != night || p.getPersistentData().getLong(DREAM) == night + 1) return;       // once a night
        p.getPersistentData().putLong(DREAM, night + 1);
        CineNetwork.send(p, new CineNetwork.LedgerDream(p.getGameProfile().getName()));
    }
}
