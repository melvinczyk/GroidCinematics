package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.beast.theme.ZinogreTheme;
import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.ZinogreEntity;

/** GROID: which beasts fight as bodies (the Hunt), with each one's clip prefix, blood and theme (docs/beasts/HUNT.md). */
public final class HuntBeasts {
    private HuntBeasts() {}

    private static boolean done;

    public static void init() {
        if (done) return;
        done = true;
        String z = "animation.zinogre.";
        Hunt.enable(ZinogreEntity.class, z, 0x7A1414, new ZinogreTheme(z), UmCombat.TEMPO);
        // its hunt moves (tools/hunt_anims.py ATTACKS; hit fractions from ATTACK_HITS): the flip, the double slam, the tail hammer, the lunge, the rakes
        var spark = net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK;
        BeastKit.extend(ZinogreEntity.class, java.util.List.of(
                BeastKit.move("Flip Slam", BeastKit.Kind.SHOCK, z + "g_flip_slam", 0, 7.5, 240, 0.62).dmg(BeastDamage.Move.SLAM).a(5.5).from(BeastKit.Origin.BODY).fx(spark).front().weight(10).shake(1.0F),
                BeastKit.move("Double Slam", BeastKit.Kind.SHOCK, z + "g_double_slam", 0, 6.5, 200, 0.78).dmg(BeastDamage.Move.SLAM).a(4.5).from(BeastKit.Origin.MOUTH).fx(spark).front().weight(12),
                BeastKit.move("Tail Hammer", BeastKit.Kind.STRIKE, z + "g_tail_slam", 0, 8, 170, 0.55).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(7.5, 60).behind().n(6).weight(12).knock(0.6, 0.9),
                BeastKit.move("Lunge Bite", BeastKit.Kind.STRIKE, z + "g_lunge_bite", 2.5, 9, 110, 0.48).dmg(BeastDamage.Move.BITE).zones("head").a(0.7).arc(6.5, 45).front().turn(14).n(5).weight(14),
                BeastKit.move("Rake Flurry", BeastKit.Kind.STRIKE, z + "g_claw_combo", 0, 5.5, 140, 0.30).dmg(BeastDamage.Move.CLAW).zones("front").a(0.7).arc(4.8, 60).front().turn(10).n(26).weight(14)));
    }
}
