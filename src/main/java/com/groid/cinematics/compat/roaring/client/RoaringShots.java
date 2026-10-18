package com.groid.cinematics.compat.roaring.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.roaring.RoaringBeats;

/**
 * Dev: AutoShot's {@code roaring*} modes. The Knight lives in the Dark World, so that is where it is filmed: the player steps
 * into a real Dark Fountain (the Knife's door) in a dark chamber of the overworld, and the mod's own sequence does the rest.
 * <ul>
 * <li>{@code roaringlook}: the mod's own intro entity, unfilmed by us, from the front every 20 ticks (to learn its animations).</li>
 * </ul>
 */
public final class RoaringShots {
    private static final int X = 2000, Y = 3, Z = 2000;

    private RoaringShots() {}

    public static void plan(String mode) {
        if (mode.equals("roaringlook")) {
            look();
        } else if (mode.equals("roaringanims")) {
            anims();
        } else if (mode.equals("roaringkaizo")) {
            kaizo();
        } else if (mode.equals("roaringegg")) {
            egg();
        } else {
            fountain(mode.equals("roaringrepeat"));
        }
    }

    private static void arriveInDarkWorld() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "execute in roaring:dark_world run tp @s " + X + ".5 " + Y + " " + (Z + 9) + ".5 0 5");
            mc.options.hideGui = true;
            return true;
        });
        AutoShot.wait(60);
    }

    /** The intro entity alone (no director for it yet): its spawn animation, from the front. */
    private static void look() {
        arriveInDarkWorld();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in roaring:dark_world run kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "execute in roaring:dark_world run summon roaring:roaring_knight_intro " + X + ".5 " + Y + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 2) + " " + (Z + 13) + ".5 180 12");
            return true;
        });
        for (int k = 0; k < 28; k++) {
            final int n = k;
            AutoShot.wait(10);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, String.format("rk_lookb_%02d.png", n));
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] roaring look filmed");
    }

    /** name, length in ticks, ticks between frames */
    private static final Object[][] ANIMS = {{"attack", 20, 4}, {"shoot", 36, 6}, {"point", 140, 14}, {"slash", 20, 4}, {"summon", 200, 20}, {"slash_prepare", 20, 4},
            {"teleport", 10, 2}, {"swing", 40, 5}, {"swing2", 40, 5}, {"prism_summon", 46, 6}, {"aura_farm", 140, 14}, {"ultra_slash_prepare", 180, 18}, {"finale", 400, 20},
            {"spawn_idle", 60, 10}};

    /** The real Knight, held, put through each of its own animations from the front (every frame is a file: rk_anim_<name>_<n>). */
    private static void anims() {
        arriveInDarkWorld();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid roaring quiet on");
            AutoShot.cmd(p, "execute in roaring:dark_world run summon roaring:roaring_knight " + X + ".5 " + Y + " " + Z + ".5 {NoAI:1b,Invulnerable:1b}");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 10) + ".5 180 4");
            return true;
        });
        AutoShot.wait(30);
        for (Object[] a : ANIMS) {
            final String name = (String) a[0];
            final int len = (Integer) a[1], step = (Integer) a[2];
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid roaring anim " + name);
                return true;
            });
            for (int k = 0; k * step <= len; k++) {
                final int n = k;
                AutoShot.wait(step);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, String.format("rk_anim_%s_%02d.png", name, n));
                    return true;
                });
            }
            AutoShot.wait(20);
        }
    }

    /** The second phase: a Knight let loose on the player in the Dark World, taken to 51% and then 49% of its health; frames through the change and the fight after. */
    private static void kaizo() {
        arriveInDarkWorld();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid roaring quiet on");
            AutoShot.cmd(p, "gamemode survival");   // the Knight fights only a player it can hurt
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "execute in roaring:dark_world run summon roaring:roaring_knight " + X + ".5 " + Y + " " + Z + ".5");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 12) + ".5 180 4");
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid roaring health 49");
            return true;
        });
        for (int k = 0; k < 16; k++) {
            final int n = k;
            AutoShot.wait(24);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, String.format("rk_kaizo_%02d.png", n));
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid roaring health 30");
            return true;
        });
        for (int k = 0; k < 40; k++) {
            final int n = k;
            AutoShot.wait(16);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s ~ ~ ~ facing entity @e[type=roaring:roaring_knight,limit=1] eyes");
                AutoShot.grab(mc, String.format("rk_kaizo_ultra_%02d.png", n));
                return true;
            });
        }
    }

    private static final int CX = 2000, CY = 36, CZ = 2000;

    private static void shots() {
        RoaringBeats.Unseal b = new RoaringBeats.Unseal();
        AutoShot.shots(RoaringBeats.UNSEAL, 4, 30, 60, 90, 120, 150, b.bow - 2, b.bow + 20, b.crack + 18, b.snap - 2, b.snap + 2, b.snap + 8, b.snap + 20, b.orbit + 10, b.orbit + 40,
                b.turn + 10, b.draw + 15, b.drawn, b.free + 4, b.free + 20, b.free + 34, b.free + 48, b.free + 62, b.free + 76, b.lift + 10, b.lift + 30, b.fall + 1, b.fall + 5,
                b.fall + 12, b.land + 6, b.point + 10, b.title + 20, b.release - 20);
    }

    /** The real way in: a Dark Fountain in a lightless room of the overworld, the player stood in it; the mod's own sequence, then the scene. */
    private static void fountain(boolean repeat) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "tp @s " + CX + " 70 " + CZ);
            mc.options.hideGui = false;
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "fill " + (CX - 12) + " " + (CY - 1) + " " + (CZ - 12) + " " + (CX + 12) + " " + (CY + 10) + " " + (CZ + 12) + " minecraft:stone hollow");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon roaring:dark_fountain " + CX + ".5 " + CY + " " + CZ + ".5");
            AutoShot.cmd(p, "tp @s " + CX + ".5 " + CY + " " + CZ + ".5");
            return true;
        });
        shots();
        // the fountain takes 60 ticks to carry us, the Dark World 100 + 100 more before its intro
        AutoShot.wait(330);
        AutoShot.waitScene(RoaringBeats.UNSEAL);
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "rk_after.png");
            return true;
        });
        if (repeat) {
            // beat it (a real kill, so the mod sets its day's cooldown), let the day turn, and the Dark World begins again
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute in roaring:dark_world run damage @e[type=roaring:roaring_knight,limit=1] 99999 minecraft:player_attack by @p");
                return true;
            });
            AutoShot.wait(260);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute in minecraft:overworld run time add 24000");
                return true;
            });
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "rk_again_wait.png");
                return true;
            });
            AutoShot.wait(240);
            AutoShot.waitScene(RoaringBeats.UNSEAL);
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "rk_again_after.png");
                return true;
            });
        }
    }

    /** A Knight that simply joins the world (egg, command): in the Dark World, no fountain. */
    private static void egg() {
        arriveInDarkWorld();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in roaring:dark_world run summon roaring:roaring_knight " + X + ".5 " + Y + " " + Z + ".5");
            return true;
        });
        shots();
        AutoShot.waitScene(RoaringBeats.UNSEAL);
        AutoShot.wait(40);
    }
}
