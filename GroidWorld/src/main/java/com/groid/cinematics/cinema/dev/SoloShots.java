package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=solo}: a flat test world; a fight log in run/kubejs/exported says melvin0czyk and Zerobarbecue117
 * soloed the husk (best times 01:23:412 and 09:09:800; plus a 94% fight that must NOT count). Beside a husk the "Soloed by" list shows top left; beside a zombie (nobody soloed it) nothing.
 * Frames: run/screenshots/solo_*.png.
 */
final class SoloShots {
    private SoloShots() {}

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            try {
                var dir = mc.gameDirectory.toPath().resolve("kubejs").resolve("exported");
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.writeString(dir.resolve("boss_fights.json"), """
                        {"minecraft:husk":[
                          {"finisher":"melvin0czyk","durationMs":83412,"participants":{"melvin0czyk":{"damage":100,"share":1.0}}},
                          {"finisher":"Zerobarbecue117","durationSeconds":549.8,"participants":{"Zerobarbecue117":{"damage":96,"share":0.96},"melvin0czyk":{"damage":4,"share":0.04}}},
                          {"finisher":"mysteriousmex21","durationMs":1000,"participants":{"mysteriousmex21":{"damage":94,"share":0.94},"melvin0czyk":{"damage":6,"share":0.06}}}],
                         "minecraft:zombie":[
                          {"finisher":"a","participants":{"a":{"damage":50,"share":0.5},"b":{"damage":50,"share":0.5}}}]}""");
                java.nio.file.Files.writeString(dir.resolve("boss_kills.json"), """
                        {"melvin0czyk":{"uuid":"0c4f1d0e-0000-4000-8000-000000000001"},"Zerobarbecue117":{"uuid":"0c4f1d0e-0000-4000-8000-000000000002"}}""");
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[autoshot] solo files: {}", e.toString());
            }
            return true;
        });
        String still = "{NoAI:1b,PersistenceRequired:1b,Silent:1b}";
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "weather clear", "gamemode creative",
                "gamerule sendCommandFeedback false", "kill @e[type=!player]", "tp @s 0.5 -60 0.5 -90 0", "summon husk 6 -60 0.5 " + still);
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = false;
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "solo_husk_near.png");
            return true;
        });
        cmd("kill @e[type=husk]", "summon zombie 6 -60 0.5 " + still);
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "solo_zombie_none.png");
            return true;
        });
        cmd("kill @e[type=zombie]", "summon husk 6 -60 0.5 " + still, "tp @s 0.5 -60 0.5 -90 0");
        AutoShot.wait(40);
        cmd("tp @s 200 -60 0.5");
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "solo_far_none.png");
            return true;
        });
    }

    private static void cmd(String... cmds) {
        AutoShot.step((mc, p) -> {
            for (String c : cmds) AutoShot.cmd(p, c);
            return true;
        });
    }
}
