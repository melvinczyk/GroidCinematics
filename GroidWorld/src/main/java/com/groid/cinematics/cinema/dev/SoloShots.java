package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.monster.Husk;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=solo}: a flat test world; a fight log in run/kubejs/exported says melvin0czyk (01:23:412),
 * blindhustler (02:00:500), Zerobarbecue117 (09:09:800) and Alex_K (untimed, no real account: default skin) soloed the husk; the others' uuids are real, so their own skins load (plus a 94% fight that must NOT count).
 * An unhit husk shows nothing; once hit (groid_last_hit stamped as boss_rewards.js does) the list slides in ranked gold, silver, bronze,
 * white, and is gone 8 s later; killing it brings it back. Then the player's own solo, then a two-player fight, are appended to the log:
 * "SOLOED" punches in 5 s later, then the time and damage share panel. Frames: run/screenshots/solo_*.png.
 */
final class SoloShots {
    private SoloShots() {}

    /** Fresh fight stamps each run: the run dir keeps the last run's log, whose fights the board has already seen. */
    private static final long RUN = System.currentTimeMillis();

    private static final String FIGHTS = """
            {"minecraft:husk":[
              {"finisher":"melvin0czyk","durationMs":83412,"participants":{"melvin0czyk":{"damage":100,"share":1.0}}},
              {"finisher":"Zerobarbecue117","durationSeconds":549.8,"participants":{"Zerobarbecue117":{"damage":96,"share":0.96},"melvin0czyk":{"damage":4,"share":0.04}}},
              {"finisher":"mysteriousmex21","durationMs":1000,"participants":{"mysteriousmex21":{"damage":94,"share":0.94},"melvin0czyk":{"damage":6,"share":0.06}}},
              {"finisher":"Alex_K","participants":{"Alex_K":{"damage":100,"share":1.0}}},
              {"finisher":"blindhustler","durationMs":120500,"participants":{"blindhustler":{"damage":100,"share":1.0}}}%s],
             "minecraft:zombie":[
              {"finisher":"a","participants":{"a":{"damage":50,"share":0.5},"b":{"damage":50,"share":0.5}}}]}""";

    static void plan() {
        AutoShot.wait(100);
        fights("");
        AutoShot.step((mc, p) -> {
            try {
                java.nio.file.Files.writeString(dir(mc).resolve("boss_kills.json"), """
                        {"melvin0czyk":{"uuid":"02433a22-8588-4003-bae0-9deded0cde52"},"Zerobarbecue117":{"uuid":"6694d52c-0985-4a24-9789-05df23c45059"},
                         "blindhustler":{"uuid":"8c3c2ce5-c48e-40e3-99fd-a6d83fba4d40"},"Alex_K":{"uuid":"0c4f1d0e-0000-4000-8000-000000000004"}}""");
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
        grab("solo_idle_none.png");                                                                    // near, but nobody is fighting it
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> p.serverLevel().getEntitiesOfClass(Husk.class, p.getBoundingBox().inflate(20))
                    .forEach(h -> h.getPersistentData().putDouble("groid_last_hit", System.currentTimeMillis())));
            return true;
        });
        for (int i = 1; i <= 6; i++) {
            AutoShot.wait(8);
            grab("solo_fight_start" + i + ".png");
        }
        AutoShot.wait(180);
        grab("solo_fight_hidden.png");
        cmd("kill @e[type=husk]");
        AutoShot.wait(30);
        grab("solo_fight_end.png");
        AutoShot.step((mc, p) -> {
            String me = p.getGameProfile().getName();
            write(mc, FIGHTS.formatted(",\n{\"time\":\"" + RUN + "a\",\"finisher\":\"" + me + "\",\"durationMs\":75123,\"participants\":{\"" + me + "\":{\"damage\":100,\"share\":1.0}}}"));
            return true;
        });
        AutoShot.wait(90);
        grab("solo_result_none_yet.png");                                                              // still inside the 5 s
        AutoShot.wait(60);
        grab("solo_result_soloed.png");
        AutoShot.step((mc, p) -> {
            String me = p.getGameProfile().getName();
            write(mc, FIGHTS.formatted(",\n{\"time\":\"" + RUN + "a\",\"finisher\":\"" + me + "\",\"durationMs\":75123,\"participants\":{\"" + me + "\":{\"damage\":100,\"share\":1.0}}}"
                    + ",\n{\"time\":\"" + RUN + "b\",\"finisher\":\"melvin0czyk\",\"durationMs\":184007,\"participants\":{\"" + me + "\":{\"damage\":43.2,\"share\":0.432},\"melvin0czyk\":{\"damage\":56.8,\"share\":0.568}}}"));
            return true;
        });
        AutoShot.wait(160);
        grab("solo_result_group.png");
    }

    private static java.nio.file.Path dir(net.minecraft.client.Minecraft mc) throws java.io.IOException {
        var dir = mc.gameDirectory.toPath().resolve("kubejs").resolve("exported");
        java.nio.file.Files.createDirectories(dir);
        return dir;
    }

    private static void write(net.minecraft.client.Minecraft mc, String json) {
        try {
            java.nio.file.Files.writeString(dir(mc).resolve("boss_fights.json"), json);
        } catch (Exception e) {
            GroidCinematics.LOG.warn("[autoshot] solo files: {}", e.toString());
        }
    }

    private static void fights(String extra) {
        AutoShot.step((mc, p) -> {
            write(mc, FIGHTS.formatted(extra));
            return true;
        });
    }

    private static void grab(String name) {
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, name);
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
