package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.VoiceBank;

/**
 * Paimon's scenes in ticks: the same numbers on the server (which holds him) and every client (which films him), laid out from his recorded lines
 * ({@code voice/paimon.json}, {@code tools/gen_voice.py paimon}; his voice cloned from Dung Eater, Elden Ring, the owner's pick). Lore: the bible, 6.3 (the pack owner, 2026-10-17): he is the ash of gem dust, the world's
 * power that Azazel pressed into stone and that every broken piece of gear gives back; the first of Azazel's hand, the last door to his mind.
 */
public final class PaimonBeats {
    public static final String BANK = "paimon";

    private PaimonBeats() {}

    static int len(String line, int fallback) {
        return VoiceBank.ticks(BANK, line, fallback) + 10;
    }

    /**
     * <b>The Summoning</b> (about 75 s). The rite that calls the Chariot (or the Mansion's door) is answered by him: Azazel's guardian, made of the gem dust the
     * player feeds their gear, there to keep them from his master (the owner, 2026-10-18; he never says "kneel", he is not the last). His body plays
     * {@code ash_form} from {@code curl} (5 s: curled in ash, the bloom at 3.4-3.75 s), then {@code hover}; he is held three blocks up and set down at the end.
     * <pre>
     *  dark     the light goes out of the room; ash comes down thick and starts to turn
     *  call     "Thou speakest his name into the dark..." unseen, from everywhere; the ash a storm
     *  swirl    the storm draws into a column over the rite, shapes of him in it
     *  form     it collapses into him: curled in the air, black as soot, wrapped in his wings
     *  bloom    he throws himself open: wings, arms, the halo lit; the ash blown off the walls
     *  dust     "The dust thou pourest into thy gear..." low, slow, a push up at him
     *  ash      "It was his, long before it was thine..."
     *  name     "I am Paimon. His guardian..." his face, a red flash
     *  power    "Thou thinkest that power thine?..." his arm up: a halo opens behind him and five spears stand in it
     *  show     the spears go, one after another, into the floor before you; each strikes a crater of light
     *  beam     he points: a crimson beam from his hand to the floor between you
     *  pillar   a pillar of fire stands up out of it and a ring of light goes through the hall
     *  never    "Thou hast come for him. Thou wilt never reach him." in the smoke
     *  take     "I will take it back..." in on his eyes
     *  none     "None pass. Not while one grain of me remains!" his roar; the title; he comes down to fight
     * </pre>
     */
    public static final class Door {
        public final int dark = 0, call = 34, swirl, curl, form, bloom, hover, dust, ash, name, power, show, beam, pillar, never, take, none, roar, title, land, end;
        /** The five spears: each launched {@code SPEAR_GAP} after the last, each in the floor {@code SPEAR_FLIGHT} later. */
        public static final int SPEARS = 5, SPEAR_GAP = 7, SPEAR_FLIGHT = 9;

        public Door() {
            swirl = call + len("s_call", 100) + 4;
            form = swirl + 56;
            curl = form - 30;                                                // ash_form starts (curled), seen only in the ash's shapes until form
            bloom = curl + 69;                                               // 3.45 s into ash_form
            hover = curl + 100;
            dust = hover + 6;
            ash = dust + len("s_dust", 110) + 8;
            name = ash + len("s_ash", 120) + 12;
            power = name + len("s_name", 90) + 10;
            show = power + Math.max(len("s_power", 90) - 6, 40);
            beam = show + SPEARS * SPEAR_GAP + SPEAR_FLIGHT + 12;
            pillar = beam + 22;
            never = pillar + 44;
            take = never + len("s_never", 70) + 10;
            none = take + len("s_take", 100) + 14;
            roar = none + len("s_none", 50) - 8;
            title = roar + 8;
            land = title + 30;
            end = title + 70;
        }

        public int launch(int i) {
            return show + i * SPEAR_GAP;
        }

        public int strike(int i) {
            return launch(i) + SPEAR_FLIGHT;
        }
    }

    /**
     * <b>Ash</b> (about 25 s). His last fall, where he fell; he does not go quietly: he rises, comes apart and bursts into the dust he was made of, and it runs
     * straight into the Chariot's Descent.
     * <pre>
     *  stagger  struck through, he reels; the light starts to go
     *  fall     "No... No! Not to thee!..." down on his knees, close, furious
     *  crack    "The dust... it will not hold!..." he is pulled up off the floor, arms thrown wide, light cracking out of him
     *  door     "Master! Forgive me!..." swelling, shaking, the light through every crack
     *  burst    he bursts: a white flash, the dust of him thrown through the whole hall, a pillar and a ring of light
     *  rain     the dust comes down everywhere, glittering
     *  come     "He comes." faint, from the dust; the dark falls for the Descent
     * </pre>
     */
    public static final class Ash {
        public final int stagger = 0, fall = 20, crack, door, burst, come, gone, end;

        public Ash() {
            crack = fall + len("a_fall", 60) + 4;
            door = crack + len("a_crack", 70) + 6;
            burst = door + len("a_door", 70) + 2;
            gone = burst;
            come = burst + 76;
            end = come + len("a_come", 30) + 40;
        }
    }

    /**
     * <b>The Apotheosis</b> (about 41 s; the owner, 2026-10-25, and again: "not dramatic enough... 0 breaks between them"). The True Paimon's first fall,
     * into his second shape: struck down, he pulls the gem dust of the hall (and of the player's gear) back into himself, is lifted, curls in it
     * ({@code ash_form}) and throws himself open as the dust incarnate; his face. Every line is given its silence, the last words most of all.
     * <pre>
     *  kneel    on his knees where he fell ({@code kneel_broken}), breathing, a shudder: two seconds of nothing
     *  broken   "Thou hast broken the shape he gave me..." close, low; then a silence, his head comes up
     *  take     "Then I will take another..." he rises ({@code dust_rise}); the dust of the hall streams in, he is lifted
     *  gear     "Even the dust in thy gear..." it comes off whoever fought him too, cracks of light in him
     *  dissolve his body comes apart into the dust (the owner, 2026-10-25): shells of him thrown off, gone
     *  swirl    nothing of him: a vortex of gem dust turning where he was, roaring, closing in
     *  curl     the dust comes together and forms him, already in his second shape, curled in the air, wrapped in his wings
     *  bloom    he throws himself open: a white flash; his second shape, gem dust incarnate, larger ({@code apo_reveal})
     *  apo1     "Now see me... as he made me." still, wide, in the air
     *  apo2     "I have reached..." closer, from below; a long silence
     *  apo3     "Apotheosis." in on his face; his roar
     *  title    PAIMON, Gem Dust Incarnate; he is set down to fight
     * </pre>
     */
    public static final class Apotheosis {
        public final int kneel = 0, broken = 40, take, gear, dissolve, swirl, curl, bloom, hover, apo1, apo2, apo3, title, land, end;

        public Apotheosis() {
            take = broken + len("p_broken", 64) + 30;
            gear = take + len("p_take", 108) + 36;
            dissolve = gear + len("p_gear", 67) + 6;
            swirl = dissolve + 30;
            curl = swirl + 56;
            bloom = curl + 69;                                               // 3.45 s into ash_form
            hover = curl + 100;
            apo1 = hover + 30;
            apo2 = apo1 + len("p_apo1", 59) + 28;
            apo3 = apo2 + len("p_apo2", 31) + 34;
            title = apo3 + len("p_apo3", 31) + 10;
            land = title + 30;
            end = title + 74;
        }
    }

    /** <b>Rebirth</b> (about 18 s): a full-strength altar's pillar opens and an Echo of him rises. "Thou hast called..." "Only a shadow of me..." */
    public static final class Rebirth {
        public final int call = 56, shadow, title, end;

        public Rebirth() {
            shadow = call + len("r_call", 50) + 12;
            title = shadow + len("r_shadow", 50) + 6;
            end = title + 70;
        }
    }
}
