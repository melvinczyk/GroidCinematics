package com.groid.cinematics.cataclysm.ignis;

import com.groid.cinematics.scene.VoiceBank;

/**
 * Ignis's four scenes laid out in ticks, from his recorded lines' lengths ({@code voice/ignis.json}): the same numbers on the
 * server (which holds him and the altar to them) and every client (which films them).
 */
public final class IgnisBeats {
    public static final String BANK = "ignis";
    public static final String INTRO = "ignis_intro", SOULFIRE = "ignis_soulfire", BERSERK = "ignis_berserk", DEATH = "ignis_death";

    private IgnisBeats() {}

    public static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback);
    }

    /**
     * The Rekindling: the ashes laid on the Altar of Fire. The arena's fires die; lava veins race in down the four roads; an
     * ember vortex; a pillar of fire, and in it Ignis, slumped and white-hot, cooling; his eyes light; he rises, lifts his
     * sword, levels it at you and slams his shield down; his name.
     */
    public static final class Intro {
        /** Ashes flare on the altar (0), the fires gutter out. */
        public final int offer = 0, dark = 34;
        public final int ashes, veins, age, vortex, feed, ignite, forged, eyes, rise, raise, king, domain, awe, point, burn, slam, title, end;

        public Intro() {
            ashes = 62;
            veins = ashes + len("intro_ashes", 48) + 10;
            age = veins + 18;
            vortex = Math.max(veins + 100, age + len("intro_age", 110) + 4);
            feed = vortex + 36;
            ignite = Math.max(vortex + 86, feed + len("intro_feed", 40) + 8);
            forged = ignite + 10;
            eyes = forged + 66;
            rise = eyes + 34;
            raise = rise + 34;
            // the King's return: "I am Ignis..." (the chains' last links part), "Every flame..." (the Nether answers: pillars of
            // fire standing up round the horizon), "Hear it, Nether..." (the halo, the whole realm roaring), then to you
            king = raise + 12;
            domain = king + len("intro_king", 120) + 22;
            awe = domain + len("intro_domain", 70) + 40;
            point = awe + len("intro_return", 70) + 70;
            burn = point + len("intro_rise", 32) + 8;
            // the shield hits the floor on "with me!"
            slam = burn + Math.max(12, len("intro_burn", 28) - 10);
            title = slam + 10;
            end = title + 110;
        }
    }

    /**
     * Soulfire, at two thirds of his health (his own PHASE_2, held at tick {@link #HOLD} while ours plays): his fire dies
     * to embers, a heartbeat in the dark; souls stream in off the walls to the cold blue spark at his heart; then his own
     * burst, blue, and the rest of his roar.
     */
    public static final class Soulfire {
        /** His animation is held here (a still pose, before his burst at 29). */
        public static final int HOLD = 20;
        public final int dimmed, behold, release, end;

        public Soulfire() {
            dimmed = 26;
            behold = dimmed + len("soul_dimmed", 35) + 24;
            release = behold + len("soul_behold", 65) + 6;
            // his PHASE_2 runs on from HOLD; its burst is 9 ticks after release, its roar settles by 55
            end = release + (56 - HOLD);
        }

        /** His animation tick at scene tick t. */
        public int animTick(int t) {
            return t < HOLD ? t : t < release ? HOLD : HOLD + (t - release);
        }
    }

    /**
     * No Quarter, at a third (his PHASE_3, held at {@link #HOLD}): "Enough!"; the shield glowing and cracking in close-up; he
     * casts it aside: his own shield-burst at 58, a red flash; "Now... burn!" over his turn.
     */
    public static final class Berserk {
        public static final int HOLD = 20;
        public final int enough, cast, release, burn, end;

        public Berserk() {
            enough = 18;
            cast = enough + len("berserk_enough", 11) + 18;
            release = cast + len("berserk_cast", 59) + 4;
            // the shield bursts at his tick 58
            burn = release + (58 - HOLD) + 12;
            end = Math.max(release + (86 - HOLD), burn + len("berserk_burn", 25) + 6);
        }

        public int animTick(int t) {
            return t < HOLD ? t : t < release ? HOLD : HOLD + (t - release);
        }
    }

    /**
     * The Extinguished Fire: his death, his collapse held at its end while his flames gutter, his armour cools grey and the
     * ash blows off him; his last words; the title.
     */
    public static final class Death {
        /** His death animation is held here (collapsed, the static tail of IGNIS_DEATH). */
        public static final int HOLD = 50;
        /** Cataclysm removes him when his death clock reaches this (IGNIS_DEATH's length less 20). */
        public static final int REMOVED_AT = 104;
        /** Ticks from the release to his removal (his death clock held at REMOVED_AT less this until then). */
        public static final int FADE = 60;
        public final int quiet, thanks, title, release, end;

        public Death() {
            quiet = 56;
            thanks = quiet + len("death_quiet", 56) + 22;
            title = thanks + len("death_thanks", 17) + 16;
            release = title + 30;
            end = release + FADE + 16;
        }

        public int animTick(int t) {
            return Math.min(t, HOLD);
        }
    }
}
