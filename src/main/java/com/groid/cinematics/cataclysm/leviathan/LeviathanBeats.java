package com.groid.cinematics.cataclysm.leviathan;

import com.groid.cinematics.scene.VoiceBank;

/**
 * The Leviathan's scenes in ticks, from the lengths of the Deep's whispers ({@code voice/leviathan.json}): the same numbers on
 * the server (which holds the Altar of Abyss and the Titan, and flies him) and every client (which films it).
 * <p>
 * Lore: a Titan of the Abyss, "a multidimensional predator", sealed by Scylla with Helvar's help; its influence reached the
 * surface through the Deep Ones and Captain Cornelia. Helvar is dead, and his half of the seal died with him.
 */
public final class LeviathanBeats {
    public static final String BANK = "leviathan";
    /** The Awakening at the Altar of Abyss; the same scene without the altar (it joined the world some other way); its death. */
    public static final String WAKE = "leviathan_wake", WAKE_SHORT = "leviathan_wake_short", DEATH = "leviathan_death";
    /** Ticks the Titan takes to come through the rift and settle over the altar. */
    public static final int GLIDE = 130;

    private LeviathanBeats() {}

    /** The rift: behind the altar (away from the summoner, {@code front}) and above it. */
    public static net.minecraft.world.phys.Vec3 riftAt(net.minecraft.world.phys.Vec3 a, net.minecraft.world.phys.Vec3 front) {
        return a.add(front.scale(-34)).add(0, 20, 0);
    }

    /** Where the Titan hangs when he has come through: over the altar. */
    public static net.minecraft.world.phys.Vec3 endAt(net.minecraft.world.phys.Vec3 a) {
        return a.add(0, 10, 0);
    }

    /** A line's length, and a margin: nothing is cut off by the next. */
    static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 6;
    }

    /**
     * The Awakening. The Abyssal Sacrifice is laid on the altar; in the dark water two seals light round it, Helvar's blue and
     * Scylla's gold. "The clerk is dead." ({@code clerk}); "And his seal dies with him." ({@code sealdie}: the blue seal cracks and
     * breaks); "Ten thousand tides. I counted every one." ({@code tides}: the gold seal strains, the Titan's sigils burn into the
     * floor); the gold breaks ({@code shatter}) and a rift tears open in the water ({@code rift}); the Titan comes through it
     * ({@code emerge}) and glides over the altar ("The sea was mine. It will be mine again.", {@code sea}); settles ({@code arrive});
     * "Every wave will kneel." ({@code kneel}, its roar); its name ({@code title}).
     */
    public static final class Wake {
        public final int seals, clerk, sealdie, tides, shatter, rift, emerge, sea, arrive, kneel, title, release, end;

        public Wake(boolean full) {
            if (full) {
                seals = 40;
                clerk = seals + 70;
                sealdie = clerk + len("wake_clerk", 90) + 14;
                tides = sealdie + len("wake_seal", 100) + 14;
                shatter = tides + len("wake_tides", 110) + 20;
                rift = shatter + 6;
            } else {
                seals = clerk = sealdie = tides = shatter = -4000;
                rift = 30;
            }
            emerge = rift + 50;
            sea = emerge + 36;
            arrive = emerge + GLIDE;
            kneel = Math.max(arrive + 8, sea + len("wake_sea", 120) + 12);
            title = kneel + len("wake_kneel", 90) + 30;
            release = title + 40;
            end = title + 120;
        }
    }
}
