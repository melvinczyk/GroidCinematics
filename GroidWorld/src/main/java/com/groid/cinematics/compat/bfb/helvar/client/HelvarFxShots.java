package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/**
 * Dev audit of Helvar's fight FX ({@code -Pautoshot=helvarfx}): the test player stands where each move wants them, untouchable (Resistance V,
 * so every attack still targets and lands on them), and the frames are taken from a watcher off to the side (an invisible marker the client
 * looks through), a frame every few ticks of each move. Frames: {@code run/screenshots/cine_helvarfx_<n>_<move>_<tick>.png}.
 */
final class HelvarFxShots {
    private static int moves;

    private HelvarFxShots() {}

    static void fight() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "groid helvar fight start");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            // his soul theft ignores Resistance: a deep well of health instead, filled before every move
            AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 1024");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "wisp off");                       // no Wisp in the frames
            AutoShot.cmd(p, "kill @e[tag=fxcam]");
            AutoShot.cmd(p, "summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:[\"fxcam\"],CustomName:'\"fxcam\"'}");
            return true;
        });
        AutoShot.wait(20);
        // Lord of the Nether
        move("candles", 9, 10, 4, 8, 16, 24, 40);
        move("candlefall", 9, 10, 6, 14, 22, 28, 32, 38, 46);
        move("pillars", 9, 10, 8, 16, 19, 22, 28, 36, 52);
        move("fissure", 6, 9, 2, 6, 10, 14, 20, 30);
        move("open", 9, 10, 4, 12);
        // Undead
        move("second", 9, 10, 40);
        move("muster", 9, 10, 10, 24, 34, 37, 40, 46, 56);
        move("legion", 9, 10, 10, 24, 31, 34, 40, 56);
        move("banners", 12, 10, 4, 10, 20, 40);
        move("shockwave", 8, 9, 2, 5, 9, 14, 20);
        move("clerk", 9, 10, 2, 8, 20);
        // the Echo
        move("echo", 9, 10, 40);
        move("grab", 9, 10, 10, 30, 48, 54);
        move("grasp", 9, 10, 8, 18, 23, 28, 40, 60);
        move("sink", 9, 10, 6, 16, 26, 31, 36);
        move("phantom", 9, 10, 8, 16, 20, 24, 30, 36, 44, 52);
        move("rings", 9, 10, 10, 24, 28, 34, 44, 50, 66);
        move("souls", 9, 10, 10);
        move("nova", 14, 12, 10, 30, 56, 64, 67, 72, 84);
        move("blades", 9, 10, 4, 10, 14, 18, 22, 28);
        move("lance", 7, 9, 2, 6, 9, 12, 18);
        move("haunt", 9, 10, 8, 16, 26, 40, 56, 72);
        move("echoes", 9, 10, 2, 6, 10, 16, 22, 25, 30, 40);
        move("halo", 10, 11, 6, 14, 18, 22, 28, 34, 44, 52);
        move("judgement", 10, 12, 8, 20, 27, 31, 36, 38, 42, 50);
    }

    /** One move: the player put {@code ahead} blocks in front of him, the watcher {@code side} blocks off their line, then a frame at each tick. */
    private static void move(String m, double ahead, double side, int... shots) {
        int n = ++moves;
        AutoShot.step((mc, p) -> {
            Vec3 at = HelvarShots.at;
            if (at == null) return true;
            p.setHealth(p.getMaxHealth());
            // he is put back on his dais (he walks after the player between moves), the player out in front of it facing him; the watcher off
            // to the side and above, looking at the ground between them
            Vec3 h = at;
            AutoShot.cmd(p, String.format("tp @e[type=block_factorys_bosses:underworld_knight] %.2f %.2f %.2f", h.x, h.y, h.z));
            Vec3 f = Vec3.directionFromRotation(0, HelvarShots.yaw), r = new Vec3(-f.z, 0, f.x);
            Vec3 stand = h.add(f.scale(ahead));
            Vec3 mid = h.lerp(stand, 0.5);
            Vec3 eye = mid.add(r.scale(side)).add(f.scale(side * 0.35)).add(0, side * 0.55, 0);
            AutoShot.cmd(p, String.format("tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, h.y, stand.z, h.x, h.y + 2, h.z));
            AutoShot.cmd(p, String.format("tp @e[tag=fxcam,limit=1] %.2f %.2f %.2f facing %.2f %.2f %.2f", eye.x, eye.y, eye.z, mid.x, h.y + 1.2, mid.z));
            return true;
        });
        AutoShot.wait(3);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid helvar fight " + m);
            watch(mc);
            return true;
        });
        int t = 0;
        for (int k : shots) {
            AutoShot.wait(k - t);
            t = k;
            AutoShot.step((mc, p) -> {
                watch(mc);
                GroidCinematics.LOG.info("[autoshot] fx {} +{}", m, k);
                AutoShot.grab(mc, String.format("cine_helvarfx_%02d_%s_%03d.png", n, m, k));
                return true;
            });
        }
        AutoShot.wait(30);
    }

    /** The client looks through the watcher. */
    private static void watch(Minecraft mc) {
        if (mc.level == null) return;
        for (Entity e : mc.level.entitiesForRendering())
            // by its name: tags never reach the client
            if (e instanceof ArmorStand a && a.getCustomName() != null && a.getCustomName().getString().equals("fxcam")) {
                if (mc.getCameraEntity() != a) mc.setCameraEntity(a);
                return;
            }
    }
}
