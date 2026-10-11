package com.groid.cinematics.lore.helvar.eye;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.wisp.Wisps;
import com.groid.cinematics.net.CineNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The King stirs</b> (docs/post_enforcer.md, 19). Now and then, with a player in the Nether, the whole Nether shakes and ash falls under a slow red pulse
 * ({@code client.KingStirFx}), and the Wisp says what it thinks is happening. Ignis is <b>not</b> awake (the Sanctums still hold him): it is only a sign that the
 * Enforcer's last word, "tell the King the gate held", has reached something. No mobs, no mechanic. About {@code kingStirMinutes} apart, not saved (a restart re-rolls it).
 */
public final class KingStirs {
    public static final int DURATION = 20 * 50;
    private static long nextAt = -1;

    private KingStirs() {}

    private static List<ServerPlayer> below(MinecraftServer server) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (p.level().dimension() == Level.NETHER && p.isAlive() && !p.isSpectator()) out.add(p);
        return out;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 100 != 41 || !CineConfig.ENABLED.get() || !CineConfig.KING_STIRS.get()) return;
        MinecraftServer server = e.getServer();
        long now = server.overworld().getGameTime();
        int mean = CineConfig.KING_MINUTES.get() * 60 * 20;
        if (nextAt < 0) nextAt = now + mean / 2 + server.overworld().random.nextInt(mean + 1);
        if (now < nextAt || !Regard.gate(server)) return;
        List<ServerPlayer> in = below(server);
        if (in.isEmpty()) {
            nextAt = now + 20 * 60;                                              // wait for someone to be there to feel it
            return;
        }
        stir(server);
        nextAt = now + mean / 2 + server.overworld().random.nextInt(mean + 1);
    }

    /** The King stirs now, for everyone in the Nether (the roll, or a command). False if no one is there. */
    public static boolean stir(MinecraftServer server) {
        List<ServerPlayer> in = below(server);
        for (ServerPlayer p : in) {
            CineNetwork.send(p, new CineNetwork.KingStir(DURATION));
            Wisps.warn(p, Wisps.Kind.KING);
        }
        return !in.isEmpty();
    }
}
