package com.groid.cinematics.compat.dnl.client;

import com.groid.cinematics.cinema.dev.AutoShot;

/** Dev: AutoShot's {@code fairkeepers} mode: the Serpent Caller woken on the flat test world and filmed every second or so. */
public final class FairkeeperShots {
    private static final int X = 2000, Y = 100, Z = 2000;

    private FairkeeperShots() {}

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add " + (X - 64) + " " + (Z - 64) + " " + (X + 64) + " " + (Z + 64));
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            return true;
        });
        AutoShot.wait(60);
        // the temple's boss room, as it generates (its Serpent Caller is in the template)
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "place template dungeonnowloading:temple_of_duality/boss_room " + (X - 37) + " -60 " + (Z - 37));
            return true;
        });
        AutoShot.wait(80);
        String caller = "@e[type=dungeonnowloading:fairkeeper_serpent_caller,limit=1]";
        com.groid.cinematics.compat.dnl.FairkeeperBeats.Wake b = new com.groid.cinematics.compat.dnl.FairkeeperBeats.Wake();
        AutoShot.shots(com.groid.cinematics.compat.dnl.FairkeeperBeats.WAKE, 3, 20, 45, b.spawn + 8, b.spawn + 40, b.spawn + 75, b.spawn + 110, b.cross - 20, b.cross + 5,
                b.cross + 25, b.title - 14, b.title + 6, b.title + 40, b.end - 8);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "execute at " + caller + " run tp @s ^ ^-13 ^14 facing entity " + caller + " eyes");
            AutoShot.cmd(p, "groid boss fairkeepers start");
            return true;
        });
        AutoShot.waitScene(com.groid.cinematics.compat.dnl.FairkeeperBeats.WAKE);
        AutoShot.wait(40);
    }
}
