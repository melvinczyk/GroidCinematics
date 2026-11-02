package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;

import java.util.Map;

/**
 * GROID: the original mod chose its animation on the client every frame from two attributes ({@code mech_monstrosity_data}, set by each attack, and {@code mech_mmm},
 * the loop's stage), which replayed and cut animations. Here the server watches the same attributes and, when the data changes to an attack's number, tells every
 * client once which animation to start ({@link MechMonstrosityEntity#playAnim}). The loops (A04, A06) are ended by the stage attribute as before.
 */
public final class MechAnimBridge {
    private static final Map<Integer, String> NAMES = Map.ofEntries(
            Map.entry(1, "A01"), Map.entry(2, "A02"), Map.entry(3, "A03"), Map.entry(4, "A04"), Map.entry(5, "A05"), Map.entry(6, "A06"),
            Map.entry(7, "A07"), Map.entry(8, "A08"), Map.entry(9, "A09"), Map.entry(10, "A10"), Map.entry(12, "A12"), Map.entry(13, "A13"),
            Map.entry(14, "A14"), Map.entry(16, "A16"), Map.entry(17, "A17"));

    private MechAnimBridge() {}

    public static void tick(MechMonstrosityEntity boss) {
        double data = boss.getAttribute(MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue();
        double stage = boss.getAttribute(MechmonstrosityModAttributes.MMM.get()).getBaseValue();
        String cur = boss.currentAnim();
        if (cur.equals("A04")) {
            if (stage == 1.0) boss.playAnim("A041");
            else if (stage == 2.0) boss.playAnim("idle");
        } else if (cur.equals("A06")) {
            if (stage == 7.0) boss.playAnim("A061");
            else if (stage == 6.0) boss.playAnim("idle");
        }
        if (data != boss.lastAnimData) {
            boss.lastAnimData = data;
            String name = NAMES.get((int) data);
            if (name != null && data == Math.rint(data)) boss.playAnim(name);
        }
    }
}
