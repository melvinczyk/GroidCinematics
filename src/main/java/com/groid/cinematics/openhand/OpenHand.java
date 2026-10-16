package com.groid.cinematics.openhand;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.AzazelLedger;
import net.minecraft.server.MinecraftServer;

/**
 * <b>The Age of the Open Hand</b> (docs/AGE_OF_THE_OPEN_HAND.md): the one place that says which stage of Azazel's age the world is in, read from the
 * ledger flags that already exist so there is nothing more to save.
 * <ul>
 * <li>{@link #helvarGone}: Helvar's first Entered has played (flag {@link AzazelLedger#HELVAR_ENTERED}). For the world he is dead: the arena boss may be fought
 *     again for his drops, but nothing in the world is his any more. Stage 1, <b>the Closed Door</b>.</li>
 * <li>{@link #chariotDead}: the Divine Chariot has fallen (the Gilding): the new tiers and gems, every Mythic open. Stage 2.</li>
 * <li>{@link #azazelDead}: the True Azazel has fallen (the Hand Opens). Stage 3, the age ends.</li>
 * </ul>
 */
public final class OpenHand {
    private OpenHand() {}

    public static boolean helvarGone(MinecraftServer server) {
        return AzazelLedger.has(server, AzazelLedger.HELVAR_ENTERED);
    }

    public static boolean chariotDead(MinecraftServer server) {
        return AzazelLedger.has(server, AzazelLedger.CHARIOT_DEAD);
    }

    public static boolean azazelDead(MinecraftServer server) {
        return AzazelLedger.has(server, AzazelLedger.TRUE_DEAD);
    }

    /** 0 = Helvar still reigns, 1 = the Closed Door, 2 = the Gilding, 3 = the Hand Opens. Later stages imply earlier ones. */
    public static int stage(MinecraftServer server) {
        if (azazelDead(server)) return 3;
        if (chariotDead(server)) return 2;
        return helvarGone(server) ? 1 : 0;
    }

    /** Is the age under way at all (Helvar gone, or the Chariot or Azazel already fallen)? */
    public static boolean on(MinecraftServer server) {
        return stage(server) >= 1;
    }

    /** Helvar's first Entered has played: written once, ever. A re-formed arena Helvar's fall calls this again and changes nothing. */
    public static void helvarEntered(MinecraftServer server) {
        if (server == null) return;
        if (AzazelLedger.set(server, AzazelLedger.HELVAR_ENTERED)) GroidCinematics.LOG.info("[cine] Helvar is dead to the world: the Closed Door");
    }
}
