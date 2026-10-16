package com.groid.cinematics.helvar.eye;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * <b>Regard.</b> The world flag every post-Enforcer mechanic reads (docs/post_enforcer.md): once a Hadean Enforcer has fallen, Helvar stops treating the
 * living as "not yet entered" and starts reading them. Set by the Enforcer's death ({@code hadean.HadeanDirector}) or {@code /groid world regard on}, saved
 * with the world, and told to every client (the death and loading quotes change with it). With {@link CineConfig#REGARD_REQUIRED} off the mechanics ignore it.
 */
public final class Regard {
    private static final String NAME = "groid_helvar_regard";

    private Regard() {}

    public static final class Data extends SavedData {
        public boolean on;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.on = t.getBoolean("on");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("on", on);
            return t;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean on(MinecraftServer server) {
        return data(server).on;
    }

    /** Do the post-Enforcer mechanics run? (Regard is on, or the config says they do not need it.) */
    public static boolean gate(MinecraftServer server) {
        return !CineConfig.REGARD_REQUIRED.get() || on(server);
    }

    public static void set(MinecraftServer server, boolean on) {
        Data d = data(server);
        if (d.on == on) return;
        d.on = on;
        d.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) CineNetwork.send(p, new CineNetwork.RegardState(on));
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null) CineNetwork.send(p, new CineNetwork.RegardState(on(p.getServer())));
    }
}
