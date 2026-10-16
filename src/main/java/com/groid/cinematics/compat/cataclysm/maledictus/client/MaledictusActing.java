package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.client.animation.Maledictus_Animation;
import com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.cinema.perform.Ease;
import com.groid.cinematics.cinema.perform.Performance;
import com.groid.cinematics.cinema.perform.Pose;
import com.groid.cinematics.cinema.perform.Timeline;
import com.groid.cinematics.cinema.scene.VoiceBank;
import net.minecraft.util.Mth;

/**
 * Maledictus's acting, keyed on the scene's beats. A Builder spirit sealed alone for ten thousand years who remembers one name:
 * he is grief that turns to rage. Everything he does is one of those two (the slumped shoulders and the slow head; the clenched
 * hand and the levelled spear), and what he does between his lines is what makes the lines land.
 * <p>
 * Poses are degrees from his rest (arms hanging) and model units; x on a hanging limb is negative forward, on the body and head
 * positive bows; arm z positive opens the right arm out, negative the left ({@link Pose#mirrored} swaps the two sides).
 */
final class MaledictusActing {
    private MaledictusActing() {}

    private static Pose p() {
        return Pose.of();
    }

    /** Calibration: one bone at a time, 45 ticks each, for judging the rig's axes in the contact sheet. */
    static Performance card() {
        Performance perf = new Performance();
        Timeline t = perf.layer();
        Pose[] cards = {
                p(),
                p().rot("right_arm", -70, 0, 0),
                p().rot("right_arm", 0, 0, 60),
                p().rot("right_front_arm", -70, 0, 0),
                p().rot("head", 0, 50, 0),
                p().rot("head", 30, 0, 0),
                p().rot("body", 30, 0, 0),
                p().rot("body", 0, 40, 0),
                p().rot("right_leg", -40, 0, 0).rot("left_leg", 40, 0, 0),
                p().rot("right_leg", 0, 0, 25).rot("right_front_leg", 60, 0, 0),
                p().rot("right_wing", 0, 40, 0).rot("left_wing", 0, 40, 0),
                p().rot("right_wing", 0, 0, 30).rot("left_wing", 0, 0, 30),
                p().rot("halberd", -90, 0, 0),
                p().rot("halberd", 0, 90, 0),
                p().pos("pelvis", 0, 8, 0),
        };
        for (int i = 0; i < cards.length; i++) t.at(i * 45 + 5, Ease.INOUT, cards[i]).at(i * 45 + 40, Ease.SPLINE, cards[i]);
        return perf;
    }

    // ------------------------------------------------------------------ the Rising

    static Performance rise(MaledictusBeats.Rise b, boolean full) {
        Performance perf = new Performance();
        Timeline stance = perf.layer(), arms = perf.layer(), head = perf.layer(), shake = perf.layer(), wings = perf.layer(), weapon = perf.layer();
        float e = b.emerge;

        // ---- the body
        Pose coil = p().rot("body", 16, 0, 0).rot("right_leg", 6, 0, 0).rot("left_leg", 6, 0, 0).rot("right_front_leg", 16, 0, 0).rot("left_front_leg", 16, 0, 0);
        Pose roar = p().rot("body", -20, 0, 0).rot("right_leg", 12, 0, 8).rot("left_leg", 12, 0, -8).rot("right_front_leg", 28, 0, 0).rot("left_front_leg", 28, 0, 0);
        Pose hang = p().rot("body", 8, 0, 0).rot("right_leg", 8, 0, 4).rot("left_leg", 8, 0, -4).rot("right_front_leg", 20, 0, 0).rot("left_front_leg", 20, 0, 0);
        Pose reach = p().rot("body", 6, 0, 0).rot("right_leg", -10, 0, 0).rot("left_leg", -4, 0, 0).rot("right_front_leg", 8, 0, 0).rot("left_front_leg", 4, 0, 0);
        Pose land = p().rot("body", 18, 0, 0).rot("right_leg", -14, 0, 0).rot("left_leg", -10, 0, 0).rot("right_front_leg", 22, 0, 0).rot("left_front_leg", 20, 0, 0).pos("pelvis", 0, 2.5F, 0);
        Pose bowed = p().rot("body", 24, 0, 0);
        Pose upright = p().rot("body", 4, 0, 0);
        Pose lean = p().rot("body", 9, 0, 0);
        Pose back = p().rot("body", -6, 0, 0);
        stance.at(e - 8, coil).at(e + 4, Ease.SNAP, roar).at(e + 28, Ease.SPLINE, roar).at(b.down + 10, Ease.INOUT, hang)
                .at(b.settle - 12, Ease.SPLINE, reach).at(b.settle, Ease.OUT, land).at(b.settle + 16, Ease.INOUT, bowed)
                .at(b.notyou + 14, Ease.INOUT, upright).at(b.walk + 10, Ease.INOUT, lean).at(b.dead - 6, Ease.INOUT, lean)
                .at(b.dead + 30, Ease.INOUT, upright).at(b.dead + 90, Ease.INOUT, back).at(b.away, Ease.INOUT, lean)
                .at(b.away + 40, Ease.INOUT, bowed).at(b.atStone - 16, Ease.SPLINE, bowed)
                .at(b.spin, Ease.SNAP, back).at(b.spin + 40, Ease.INOUT, upright).at(b.stride + 10, Ease.INOUT, lean)
                .at(b.point, Ease.INOUT, back).at(b.leap - 6, Ease.SPLINE, back)
                .at(b.leap + 6, Ease.OUT, p().rot("body", 16, 0, 0)).at(b.land, Ease.IN, p().rot("body", 26, 0, 0).pos("pelvis", 0, 3, 0))
                .at(b.land + 12, Ease.OUT, p().rot("body", 22, 0, 0).pos("pelvis", 0, 3, 0)).at(b.witness + 6, Ease.INOUT, p().rot("body", -22, 0, 0))
                .at(b.title, Ease.INOUT, p().rot("body", -10, 0, 0)).at(b.end, Ease.INOUT, p().rot("body", -6, 0, 0));

        // ---- the arms and the halberd in his right hand
        Pose armsRoar = p().rot("right_arm", -28, 0, 58).rot("left_arm", -28, 0, -58).rot("right_front_arm", -20, 0, 0).rot("left_front_arm", -20, 0, 0);
        Pose armsHang = p().rot("right_arm", -6, 0, 22).rot("left_arm", -6, 0, -22).rot("right_front_arm", -12, 0, 0).rot("left_front_arm", -12, 0, 0);
        Pose armsSlack = p().rot("right_arm", 8, 0, 6).rot("left_arm", 8, 0, -6).rot("right_front_arm", -6, 0, 0).rot("left_front_arm", -6, 0, 0);
        Pose armsCarry = p().rot("right_arm", -14, 0, 8).rot("left_arm", 4, 0, -10).rot("right_front_arm", -22, 0, 0).rot("left_front_arm", -10, 0, 0);
        Pose armsSmell = p().rot("right_arm", -14, 0, 8).rot("right_front_arm", -22, 0, 0).rot("left_arm", -50, 0, -12).rot("left_front_arm", -70, 0, 0);
        Pose armsFist = p().rot("right_arm", -30, 0, 10).rot("right_front_arm", -40, 0, 0).rot("left_arm", -34, 0, -10).rot("left_front_arm", -62, 0, 0);
        Pose armsWall = p().rot("right_arm", -14, 0, 8).rot("right_front_arm", -22, 0, 0).rot("left_arm", -76, 0, -14).rot("left_front_arm", -12, 0, 0);
        Pose armsLevel = p().rot("right_arm", -88, 0, 4).rot("right_front_arm", -6, 0, 0).rot("left_arm", -14, 0, -16).rot("left_front_arm", -22, 0, 0);
        Pose armsOpen = p().rot("right_arm", -30, 0, 6).rot("right_front_arm", -30, 0, 0).rot("left_arm", -60, 0, -20).rot("left_front_arm", -30, 0, 0);
        Pose armsCall = p().rot("right_arm", -158, 0, 8).rot("left_arm", -40, 0, -24).rot("right_front_arm", -10, 0, 0).rot("left_front_arm", -20, 0, 0);
        arms.at(e - 8, p().rot("right_arm", -10, 0, -8).rot("left_arm", -10, 0, 8).rot("right_front_arm", -50, 0, 0).rot("left_front_arm", -50, 0, 0))
                .at(e + 4, Ease.SNAP, armsRoar).at(e + 28, Ease.SPLINE, armsRoar).at(b.down + 10, Ease.INOUT, armsHang)
                .at(b.settle, Ease.INOUT, armsSlack).at(b.notyou + 10, Ease.INOUT, armsSlack)
                .at(b.walk + 14, Ease.INOUT, armsCarry).at(b.dead, Ease.INOUT, armsCarry)
                .at(b.dead + 16, Ease.INOUT, armsSmell).at(b.dead + MaledictusBeats.Rise.DEAD_2 + 10, Ease.SPLINE, armsSmell)
                .at(b.dead + MaledictusBeats.Rise.DEAD_3, Ease.INOUT, armsFist).at(b.away, Ease.INOUT, armsFist)
                .at(b.away + 30, Ease.INOUT, armsCarry).at(b.atStone - 20, Ease.INOUT, armsCarry)
                .at(b.atStone, Ease.INOUT, armsWall).at(b.spin - 4, Ease.SPLINE, armsWall)
                .at(b.spin + 6, Ease.SNAP, armsFist).at(b.rise - 6, Ease.SPLINE, armsFist)
                .at(b.rise + 18, Ease.INOUT, armsOpen).at(b.point - 2, Ease.SPLINE, armsOpen)
                .at(b.point + 12, Ease.SNAP, armsLevel).at(b.leap - 4, Ease.SPLINE, armsLevel)
                .at(b.land, Ease.OUT, armsCarry).at(b.witness - 4, Ease.INOUT, armsCarry)
                .at(b.witness + 14, Ease.SNAP, armsCall).at(b.title + 20, Ease.SPLINE, armsCall)
                .at(b.end, Ease.INOUT, armsCarry);

        // the halberd: held low at first, carried across him, levelled, raised
        Pose halLow = p().rot("halberd", -90, 0, 0).pos("halberd", 0, 12, 0);
        Pose halCarry = p().rot("halberd", -62, 0, 0).pos("halberd", 0, 8, 0);
        Pose halLevel = p().rot("halberd", 0, 0, 0);
        Pose halUp = p().rot("halberd", -84, 0, 0).pos("halberd", 0, 6, 0);
        weapon.at(e, halLow).at(b.walk, Ease.INOUT, halLow).at(b.walk + 24, Ease.INOUT, halCarry).at(b.point, Ease.SPLINE, halCarry)
                .at(b.point + 12, Ease.SNAP, halLevel).at(b.leap - 4, Ease.SPLINE, halLevel).at(b.land, Ease.OUT, halCarry)
                .at(b.witness + 14, Ease.SNAP, halUp).at(b.end, Ease.INOUT, halUp);

        // ---- the head: searching, finding you, the slow lift
        Pose hRoar = p().rot("head", -34, 0, 0), hSearchL = p().rot("head", 4, -42, 0), hSearchR = p().rot("head", 4, 42, 0), hDown = p().rot("head", 36, 0, 0),
                hYou = p().rot("head", 2, 0, -8), hLook = p().rot("head", 10, 0, 0), hSniff = p().rot("head", 18, 8, -10), hRage = p().rot("head", 8, 0, 0);
        head.at(e - 8, p().rot("head", 22, 0, 0)).at(e + 4, Ease.SNAP, hRoar).at(e + 28, Ease.SPLINE, hRoar).at(b.scan + 6, Ease.INOUT, hSearchL)
                .at(b.scan + 22, Ease.INOUT, hSearchR).at(b.settle - 4, Ease.INOUT, hDown).at(b.notyou - 8, Ease.SPLINE, hDown)
                .at(b.notyou + 2, Ease.INOUT, hYou).at(b.notyou + 30, Ease.INOUT, hLook).at(b.dead - 4, Ease.INOUT, hLook)
                .at(b.dead + 18, Ease.INOUT, hSniff).at(b.dead + MaledictusBeats.Rise.DEAD_2, Ease.SPLINE, hSniff).at(b.dead + MaledictusBeats.Rise.DEAD_3, Ease.INOUT, hRage)
                .at(b.away, Ease.INOUT, p().rot("head", 20, 0, 0)).at(b.atStone, Ease.INOUT, p().rot("head", 30, 0, 0))
                .at(b.spin + 4, Ease.SNAP, hRage).at(b.rise, Ease.INOUT, hRage).at(b.witness + 10, Ease.SNAP, p().rot("head", -26, 0, 0))
                .at(b.title + 20, Ease.INOUT, p().rot("head", -8, 0, 0));
        // not him: the head turning from side to side
        shake.at(b.notyou + 4, Ease.INOUT, p()).at(b.notyou + 12, Ease.INOUT, p().rot("head", 0, 24, 0)).at(b.notyou + 22, Ease.INOUT, p().rot("head", 0, -24, 0))
                .at(b.notyou + 32, Ease.INOUT, p());

        // ---- the wings: wide in the roar, folding as the grief takes him, flaring as the rage does
        Pose wRoar = p().rot("left_wing", 0, 30, 14).rot("right_wing", 0, -30, -14).rot("left_wing2", 0, 24, 10).rot("right_wing2", 0, -24, -10);
        Pose wHalf = wRoar.scaled(0.35F), wFold = wRoar.scaled(-0.4F), wFlare = wRoar.scaled(0.85F);
        wings.at(e - 8, wFold).at(e + 4, Ease.SNAP, wRoar).at(e + 28, Ease.SPLINE, wRoar).at(b.down + 10, Ease.INOUT, wHalf)
                .at(b.settle, Ease.INOUT, wFold).at(b.dead + 60, Ease.INOUT, wFold).at(b.away + 20, Ease.INOUT, wFold.scaled(1.4F))
                .at(b.spin, Ease.SNAP, wFlare).at(b.rise, Ease.INOUT, wHalf).at(b.point + 12, Ease.SNAP, wFlare)
                .at(b.leap + 6, Ease.OUT, wFold).at(b.land, Ease.OUT, wRoar).at(b.witness + 14, Ease.SNAP, wRoar.scaled(1.1F))
                .at(b.title + 30, Ease.INOUT, wHalf);

        // his own landing, over the top of the spring back
        perf.clip(Maledictus_Animation.FALL_END, b.land - 2, 1.4F, 2, 14, 10, 0.55F);

        perf.procedural((time, sink) -> {
            // breath, wings stirring, the cloth
            float k = Mth.sin(time * 0.12F);
            sink.rot("body", 0.9F * k, 0, 0);
            sink.rot("head", -0.5F * k, 0, 0);
            sink.rot("left_wing", 0, 1.6F * Mth.sin(time * 0.07F), 0);
            sink.rot("right_wing", 0, -1.6F * Mth.sin(time * 0.07F + 0.8F), 0);
            sink.rot("front_cloth1", 3F * Mth.sin(time * 0.09F), 0, 0);
            // speech: the head and shoulders move with the loudness of each line
            talk(sink, time, "mal_helvar", b.helvar);
            talk(sink, time, "mal_notyou", b.notyou);
            talk(sink, time, "mal_dead", b.dead);
            talk(sink, time, "mal_debt", b.debt);
            talk(sink, time, "mal_rise", b.rise);
            talk(sink, time, "mal_come", b.come);
        });
        return perf;
    }

    // ------------------------------------------------------------------ his death

    /**
     * The end: struck down, he sinks to one knee on the halberd. "Brother... I kept my oath to you." (the head lifts to
     * someone who is not there, a hand reaches), "I only wish... I remembered my name." (the hand falls, the head with it), and
     * the one name he kept goes out of him: he lets go and falls, as his own death animation (blended in from the kneel).
     */
    static Performance death(MaledictusBeats.Death d) {
        Performance perf = new Performance();
        Timeline stance = perf.layer(), arms = perf.layer(), head = perf.layer(), wings = perf.layer(), weapon = perf.layer();
        float one = d.end1, two = d.end2;
        Pose kneel = p().rot("body", 14, 0, 0).rot("right_leg", -80, 0, 6).rot("right_front_leg", 82, 0, 0).rot("left_leg", -8, 0, -8).rot("left_front_leg", 84, 0, 0).pos("pelvis", 0, 10.5F, 0);
        Pose struck = p().rot("body", -26, 0, 0).rot("right_leg", 4, 0, 6).rot("left_leg", -10, 0, -6).rot("right_front_leg", 24, 0, 0).rot("left_front_leg", 10, 0, 0);
        Pose stagger = p().rot("body", 10, 0, 0).rot("right_leg", -22, 0, 4).rot("left_leg", 12, 0, -4).rot("right_front_leg", 30, 0, 0).rot("left_front_leg", 24, 0, 0).pos("pelvis", 0, 4, 0);
        stance.at(0, p()).at(5, Ease.SNAP, struck).at(24, Ease.INOUT, stagger).at(one - 6, Ease.INOUT, kneel)
                .at(two + 20, Ease.SPLINE, kneel.plus(p().rot("body", 8, 0, 0))).at(d.title + 6, Ease.INOUT, kneel.plus(p().rot("body", 20, 0, 0))).at(d.title + 24, Ease.INOUT, p());
        Pose aStruck = p().rot("right_arm", -30, 0, 54).rot("left_arm", -30, 0, -54).rot("right_front_arm", -20, 0, 0).rot("left_front_arm", -20, 0, 0);
        Pose aHold = p().rot("right_arm", -42, 0, 8).rot("right_front_arm", -36, 0, 0).rot("left_arm", -30, 0, -8).rot("left_front_arm", -44, 0, 0);
        Pose aReach = p().rot("right_arm", -42, 0, 8).rot("right_front_arm", -36, 0, 0).rot("left_arm", -86, 0, -10).rot("left_front_arm", -8, 0, 0);
        Pose aFall = p().rot("right_arm", 8, 0, 8).rot("right_front_arm", -6, 0, 0).rot("left_arm", 14, 0, -6).rot("left_front_arm", -6, 0, 0);
        arms.at(0, p()).at(5, Ease.SNAP, aStruck).at(24, Ease.INOUT, aHold).at(one + 14, Ease.SPLINE, aHold).at(one + 34, Ease.INOUT, aReach)
                .at(two - 8, Ease.SPLINE, aReach).at(two + 24, Ease.INOUT, aFall).at(d.title + 10, Ease.SPLINE, aFall).at(d.title + 24, Ease.INOUT, p());
        head.at(0, p()).at(5, Ease.SNAP, p().rot("head", -30, 0, 0)).at(26, Ease.INOUT, p().rot("head", 34, 0, 0)).at(one - 4, Ease.SPLINE, p().rot("head", 34, 0, 0))
                .at(one + 22, Ease.INOUT, p().rot("head", -6, 8, 0)).at(two - 4, Ease.SPLINE, p().rot("head", -6, 8, 0)).at(two + 34, Ease.INOUT, p().rot("head", 40, 0, 0))
                .at(d.title + 10, Ease.SPLINE, p().rot("head", 40, 0, 0)).at(d.title + 24, Ease.INOUT, p());
        Pose wOpen = p().rot("left_wing", 0, 30, 14).rot("right_wing", 0, -30, -14).rot("left_wing2", 0, 24, 10).rot("right_wing2", 0, -24, -10);
        wings.at(0, p()).at(5, Ease.SNAP, wOpen).at(30, Ease.INOUT, wOpen.scaled(-0.3F)).at(two + 20, Ease.SPLINE, wOpen.scaled(-0.5F)).at(d.title + 10, Ease.INOUT, wOpen.scaled(-0.9F)).at(d.title + 24, Ease.INOUT, p());
        weapon.at(0, p().rot("halberd", -90, 0, 0).pos("halberd", 0, 12, 0)).at(d.title + 20, Ease.SPLINE, p().rot("halberd", -90, 0, 0).pos("halberd", 0, 12, 0));
        // he lets go and falls: his own death animation takes over from the kneel
        perf.clip(Maledictus_Animation.DEATH, d.title + 6, 1F, 14, 4000, 0, 1F);
        perf.procedural((time, sink) -> {
            float k = Mth.sin(time * 0.1F);
            sink.rot("body", 0.8F * k, 0, 0);
            sink.rot("front_cloth1", 3F * Mth.sin(time * 0.09F), 0, 0);
            talk(sink, time, "mal_end1", d.end1);
            talk(sink, time, "mal_end2", d.end2);
        });
        return perf;
    }

    private static void talk(Performance.Sink sink, float time, String line, int start) {
        float lvl = VoiceBank.level(MaledictusBeats.BANK, line, time - start);
        if (lvl <= 0F) return;
        float a = lvl * lvl;
        sink.rot("head", 2.6F * a * Mth.sin(time * 0.9F), 1.4F * a * Mth.sin(time * 0.53F + 1F), 0);
        sink.rot("body", 1.1F * a, 0, 0);
        sink.rot("right_shoulder", 0, 0, 1.2F * a * Mth.sin(time * 0.7F));
    }
}
