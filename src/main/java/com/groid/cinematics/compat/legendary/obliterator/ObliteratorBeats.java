package com.groid.cinematics.compat.legendary.obliterator;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * The Obliterator's scenes in ticks: the same numbers on the server (which holds the Teleport Machine and the boss) and on every
 * client (which films it), laid out from its recorded lines ({@code voice/obliterator.json}).
 * <p>
 * Lore: the tyrant of the End's sea of nothing, jailed there by the Dragon behind the Builders' gate, and waiting for the Dragon to die.
 * It sent its eyes into the Overworld for a warrior to open that gate (that is why anyone ever goes to the End), and it speaks in a
 * machine's voice. It is an <i>eye</i> first (its spawn animation: a lone eye drifts out of the dark and a body assembles round it)
 * and when its body is broken the eye is what is left. Its hounds, the Annihilation Pursuers, are its watch; the Wandering Eye its scout.
 */
public final class ObliteratorBeats {
    public static final String BANK = "obliterator";
    /** The ritual at the machine and the boss's arrival (and the same scene for a boss that joined the world some other way); its second and third forms; its end. */
    public static final String WAKE = "obliterator_wake", WAKE_SHORT = "obliterator_wake_short", PHASE2 = "obliterator_phase2",
            PHASE3 = "obliterator_phase3", DEATH = "obliterator_death";
    /** The Dragon's death, and what is behind it. */
    public static final String FREED = "obliterator_freed";
    /** The lengths of its own animations (state 1 spawn 8.0 s, state 2 4.04 s, state 48 6.58 s, state 60 5.08 s, state 9 roar 5.0 s). */
    public static final int SPAWN_ANIM = 160, P2_ANIM = 81, P3_ANIM = 132, DEATH_ANIM = 102, ROAR_ANIM = 100;
    /** Ticks the machine's own ritual takes from the crystal to the summon (its activeTicks reaches 70). */
    public static final int RITUAL = 70;

    private ObliteratorBeats() {}

    /** A line's length in ticks, with a margin: the next beat waits for it. */
    public static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * The Door. The Eye Crystal (one of its own eyes, sent into the world) is set in the machine; the hall's light dies and the crystal
     * hangs over the machine ({@code crystal}); the machine's beam goes up the dome ({@code beam}); under the crown of the dome an eye
     * opens ({@code eye}) and speaks ({@code answer}); its hounds stand up round the hall ({@code hounds}); the Builders' gate
     * ({@code gate}); the floor lights along its four roads and the machine opens its door ({@code door}) and the Dragon's death is
     * named ({@code dragon}); the boss is summoned ({@code spawn}): first only its eye drifts out, and rises, while it counts its
     * subjects, who come and kneel ({@code realm}); a body is built round it ({@code build}) and stands ({@code stand}); it dismisses the
     * other kingdoms ({@code ignis}); it roars ({@code roar}) and names itself ({@code name}); "Your Doom Approaches." ({@code doom});
     * its title; it comes down ({@code release}).
     */
    public static final class Wake {
        public final boolean full;
        public final int crystal, beam, eye, answer, hounds, gate, door, dragon, spawn, realm, build, stand, ignis, roar, name, doom, title, release, end;

        public Wake(boolean full) {
            this.full = full;
            if (full) {
                crystal = 0;
                beam = 66;
                eye = 92;
                answer = 108;
                hounds = answer + len("door_answer", 90) + 6;
                gate = hounds + 26;
                door = gate + len("door_gate", 100) + 6;
                dragon = door + 8;
                spawn = dragon + len("door_dragon", 110) - 10;
            } else {
                crystal = beam = eye = answer = hounds = gate = door = dragon = -4000;
                spawn = 0;
            }
            realm = spawn + 22;
            build = spawn + 64;
            stand = spawn + SPAWN_ANIM;
            ignis = Math.max(stand + 80, realm + len("door_realm", 150) + 18);
            roar = ignis + len("door_ignis", 160) + 10;
            name = roar + 22;
            doom = name + len("door_name", 80) + 22;
            title = doom + len("door_doom", 70) - 12;
            release = title + 46;
            end = title + 104;
        }

        /** How far the boss hangs above the floor, in blocks, at scene tick {@code t}: it rises out of the beam, hangs in the hall, and comes down at the end. */
        public float lift(int t) {
            float up = smooth((t - (spawn + 14)) / 120F), down = smooth((t - (title + 14)) / 34F);
            return 3.4F * up * (1F - down);
        }
    }

    /**
     * Its second form (its own tumble, 81 ticks): portals open all round the arena and the hounds come through them
     * ({@code portals}); it re-forms; its name ({@code title}).
     */
    public static final class Phase2 {
        public final int portals = 6, hounds = 30, title = 52, end = P2_ANIM + 40;
    }

    /**
     * Its third form (its own collapse and re-forming, 132 ticks): the arena's light is taken, then the sky ({@code dark}); its
     * silence; the green ring of the power it keeps ({@code ring}); its name ({@code title}).
     */
    public static final class Phase3 {
        public final int dark = 8, ring = 92, title = 84, end = P3_ANIM + 40;
    }

    /**
     * Its end (its death animation, 102 ticks, its wreck held at {@link #HOLD} while ours plays): the body falls; its eye rises out
     * of the wreck ({@code eye}) and looks at you; the green light of the arena drains ({@code drain}); the eye closes ({@code close}, the
     * dark takes the screen from the edges, full at {@code black}, and it is removed in it at {@code release}); the sky returns ({@code title}).
     */
    public static final class Death {
        public static final int HOLD = 100;
        public final int eye = 66, drain = 112, close = 160, black = 192, release = 196, title = 236, end = 300;
    }

    /**
     * The Seal Breaks: the Ender Dragon dies (its own death, 200 ticks, its dissolve held at {@link Freed#HOLD} while ours plays) and the
     * Builders' seal goes with it. The camera follows the Dragon's light up and out over the islands into the black ({@code climb}, {@code voidAt});
     * far off a seal of rings round a lone eye ({@code seal}); "The jailer is dead" ({@code dead}), the seal cracks ({@code crack}), the eye opens
     * ({@code open}) and speaks ({@code thanks}); the seal breaks ({@code shatter}); a body builds itself round the eye as it claims the End
     * ({@code rule}); a small eye (its scout, the Wandering Eye) leaves the vision and crosses the void ({@code scout}), comes out over the island at
     * the one who killed the Titan and stares ({@code arrive}, {@code stare}): "I see all." ({@code see}); a hall of the Space Station far off: a
     * hound asleep on its floor wakes ({@code hound}, {@code wake}) at its master's order ({@code order}), looks up, and goes ({@code hunt}); the
     * Dragon's last light, the island, the portal ({@code home}).
     */
    public static final class Freed {
        /** The Dragon's own death clock is held here while the scene plays (it begins to burst at 180 and ends at 200). */
        public static final int HOLD = 150;
        public final int climb, voidAt, seal, dead, crack, open, thanks, shatter, rule, scout, arrive, stare, see, skyLook, pov, weak, lock, mark, hound, quarry, face, ignite, wake, order, hunt, home, release, end;

        public Freed() {
            climb = 96;
            voidAt = climb + 120;
            seal = voidAt + 14;
            dead = seal + 26;
            crack = dead + 30;
            open = dead + len("free_dead", 70) + 4;
            thanks = open + 14;
            shatter = thanks + len("free_thanks", 112) - 36;
            rule = thanks + len("free_thanks", 112) + 10;
            scout = rule + len("free_rule", 130) + 10;
            arrive = scout + 74;
            stare = arrive + 18;
            see = stare + 14;
            // it analyses you: the sky eye paints you with its beam ({@code skyLook}), then the lens itself, its view of you ({@code pov}): it reads you
            // ({@code weak}), locks on ({@code lock}) and marks you ({@code mark}); then the vision
            skyLook = see + len("free_see", 40) + 24;
            pov = skyLook + 40 + len("free_scan", 30) + 20;
            weak = pov + 40;
            lock = weak + len("free_weak", 80) + 14;
            mark = lock + 26;
            hound = mark + len("free_mark", 50) + 50;
            face = hound + 46;
            ignite = face + 44;
            wake = ignite + 10;
            quarry = wake + 56;
            order = quarry + len("free_quarry", 80) + 36;
            hunt = Math.max(wake + 100, order + len("free_pursuer", 100) + 6);
            home = hunt + 92;
            release = home + 10;
            end = release + 110;
        }
    }

    static float smooth(float k) {
        k = Math.max(0F, Math.min(1F, k));
        return k * k * (3 - 2 * k);
    }
}
