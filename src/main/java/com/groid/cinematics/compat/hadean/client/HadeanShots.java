package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.hadean.HadeanBeats;
import net.minecraft.server.level.ServerPlayer;

/**
 * Dev: AutoShot's {@code hadean*} modes. The Enforcer lives in his arena in the Nether (Hadean Breathe's {@code enforcer_arena}, 115 x 68 x 113,
 * its altar at +57 +31 +56), so that is where he is filmed: the real structure, placed in the Nether, a Hadean Echo dropped over the real
 * altar (the mod's own trigger).
 * <ul>
 * <li>{@code hadean}: the altar summon and the Last Oath, a command summon (the other way in), then the Gate Holds (a killing blow),
 *     then the altar summon again (it was remade) and the second death by command.</li>
 * <li>{@code hadeanwake}: the altar summon and the Last Oath.</li>
 * <li>{@code hadeandeath}: a quiet Enforcer made at the altar, then killed (the Gate Holds alone).</li>
 * <li>{@code hadeanspawn}: a command summon.</li>
 * </ul>
 */
public final class HadeanShots {
    static final int X = 4000, Y = 40, Z = 4000;
    static final int AX = X + 57, AY = Y + 31, AZ = Z + 56;

    private HadeanShots() {}

    private static void cmd(ServerPlayer p, String c) {
        AutoShot.cmd(p, "execute in minecraft:the_nether run " + c);
    }

    public static void plan() {
        String mode = AutoShot.mode();
        arrive();
        switch (mode) {
            case "hadeanwake" -> altarWake(1);
            case "hadeanspawn" -> commandWake(1);
            case "hadeanlook" -> look();
            case "hadeandeath" -> {
                quietEnforcer();
                death(1);
            }
            default -> {
                altarWake(1);
                death(1);
                commandWake(2);
                death(2);
                altarWake(3);
            }
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] hadean filmed");
            return true;
        });
    }

    private static void arrive() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule screenShake false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + AX + " " + (AY + 20) + " " + AZ + " 0 90");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            cmd(p, "forceload add " + X + " " + Z + " " + (X + 115) + " " + (Z + 113));
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss hadean quiet on");
            cmd(p, "kill @e[type=hadean_breathe:hadean_enforcer]");
            cmd(p, "place template hadean_breathe:enforcer_arena " + X + " " + Y + " " + Z);
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            // the structure's own mobs and decoration (flame guardians, armor stands, paintings) are hundreds of ticking entities: out of the way
            cmd(p, "kill @e[type=!minecraft:player]");
            var state = mc.level.getBlockState(new net.minecraft.core.BlockPos(AX, AY, AZ));
            GroidCinematics.LOG.info("[autoshot] the altar spot {} {} {} is {}", AX, AY, AZ, state);
            // the player ten blocks off, facing the altar, safe
            AutoShot.cmd(p, "groid boss hadean quiet off");
            cmd(p, "tp @s " + AX + ".5 " + (AY + 1) + " " + (AZ + 11) + ".5 180 10");
            cmd(p, "gamemode survival");
            cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hd_arena.png");
            return true;
        });
    }

    private static void ensureAltar(ServerPlayer p) {
        cmd(p, "setblock " + AX + " " + AY + " " + AZ + " hadean_breathe:enforcer_altar");
    }

    /** A Hadean Echo over the altar, the mod's own trigger: 120 ticks later it makes him. */
    private static void altarWake(int n) {
        HadeanBeats.Wake b = new HadeanBeats.Wake();
        AutoShot.shots(HadeanBeats.WAKE, shotTicks(b));
        AutoShot.step((mc, p) -> {
            ensureAltar(p);
            cmd(p, "tp @s " + AX + ".5 " + (AY + 1) + " " + (AZ + 11) + ".5 180 10");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            cmd(p, "summon item " + AX + ".5 " + (AY + 1.0) + " " + AZ + ".5 {Item:{id:\"hadean_breathe:hadean_echo\",Count:1b},NoGravity:1b,PickupDelay:32767s,Motion:[0.0,0.0,0.0]}");
            return true;
        });
        AutoShot.waitScene(HadeanBeats.WAKE);
        AutoShot.wait(80);
    }

    /** What a respawner, an egg or a command makes. */
    private static void commandWake(int n) {
        HadeanBeats.Wake b = new HadeanBeats.Wake();
        AutoShot.shots(HadeanBeats.WAKE, shotTicks(b));
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + AX + ".5 " + (AY + 1) + " " + (AZ + 11) + ".5 180 10");
            cmd(p, "summon hadean_breathe:hadean_enforcer " + AX + ".5 " + AY + " " + AZ + ".5");
            return true;
        });
        AutoShot.waitScene(HadeanBeats.WAKE);
        AutoShot.wait(80);
    }

    /** His own clips, scrubbed for the camera, a frame every second (night vision on: the arena is black). */
    private static void look() {
        int[] at = new int[(HadeanLookScript.LENGTH - 10) / 20];
        for (int i = 0; i < at.length; i++) at[i] = 18 + i * 20;
        AutoShot.shots(HadeanLookScript.KEY, at);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss hadean quiet on");
            cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            cmd(p, "summon hadean_breathe:hadean_enforcer " + AX + ".5 " + AY + " " + AZ + ".5");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss hadean look");
            return true;
        });
        AutoShot.waitScene(HadeanLookScript.KEY);
        AutoShot.wait(40);
    }

    private static void quietEnforcer() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss hadean quiet on");
            cmd(p, "summon hadean_breathe:hadean_enforcer " + AX + ".5 " + AY + " " + AZ + ".5");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid boss hadean quiet off");
            return true;
        });
    }

    private static void death(int n) {
        HadeanBeats.Death b = new HadeanBeats.Death();
        AutoShot.shots(HadeanBeats.DEATH, new int[]{4, 20, 44, b.weight + 20, b.souls + 10, b.souls + 50, b.gate + 8, b.gate + 40, b.fire + 10, b.fire + 40,
                b.blast - 6, b.blast + 8, b.blast + 30, b.ember + 20, b.ember + 60, b.title + 12, b.title + 50, b.release});
        AutoShot.step((mc, p) -> {
            cmd(p, "tp @s " + AX + ".5 " + (AY + 1) + " " + (AZ + 11) + ".5 180 10");
            AutoShot.cmd(p, "groid boss hadean death");
            return true;
        });
        AutoShot.waitScene(HadeanBeats.DEATH);
        AutoShot.wait(100);
    }

    static int[] shotTicks(HadeanBeats.Wake b) {
        int[] fight = {10, 30, 46, 70, 96, 114, 138, 150, 171, 196, 212, 236, 258, 276, 289, 296, 310, 334};
        int[] rest = {12, 60, 120, b.candle + 50, b.souls + 100, b.gutter + 30, b.out + 6, b.out + 70, b.wake + 30, b.king + 40, b.stranger + 40,
                b.kept + 40, b.sanctum + 20, b.sanctum + 90, b.oath + 40, b.stand + 12, b.stand + 40, b.stand + 100, b.challenge + 20, b.challenge + 60,
                b.fire + 10, b.fire + 30, b.fire + 80, b.title + 30, b.title + 76};
        int[] all = new int[fight.length + rest.length];
        for (int i = 0; i < fight.length; i++) all[i] = b.gate + fight[i];
        System.arraycopy(rest, 0, all, fight.length, rest.length);
        java.util.Arrays.sort(all);
        return all;
    }
}
