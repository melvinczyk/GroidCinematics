package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;

/**
 * Dev test for BossFix ({@code -Pautoshot=bossfix}): the pack's Groid Tags are loaded into the fresh world, two bosses are summoned already at
 * 1 hp (a summon heals that boss), then both are hurt and one is healed by a targeted {@code fixstats heal}. Read it with
 * {@code grep fixtest run/logs/latest.log}.
 */
final class FixShots {
    private static String A = "cataclysm:the_harbinger", B = "cataclysm:ancient_remnant";

    private FixShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[fixtest] {}", s);
    }

    private static void hp(net.minecraft.server.level.ServerPlayer p, String when) {
        p.getServer().execute(() -> {
            StringBuilder sb = new StringBuilder(when + ":");
            for (String t : new String[] {A, B})
                for (var e : p.serverLevel().getAllEntities())
                    if (e instanceof net.minecraft.world.entity.LivingEntity l && net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(l.getType()).toString().equals(t))
                        sb.append(String.format(" %s %.0f/%.0f", t.substring(t.indexOf(':') + 1), l.getHealth(), l.getMaxHealth()));
            log(sb.toString());
        });
    }

    /** {@code hunt} (-Pautoshot=bossfixhunt): the Obliterator's hounds instead, the Annihilation Pursuer and the Alpha. */
    static void plan(boolean hunt) {
        if (hunt) {
            A = "legendary_monsters:annihilation_pursuer";
            B = "groidcinematics:annihilation_alpha";
        }
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s 0.5 -59 -16.5 0 0");
            try {                                                                                      // the tags that make a mob a boss: the pack's own, put in this fresh world
                java.nio.file.Path dir = p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR);
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.copy(java.nio.file.Path.of(System.getProperty("user.home"),
                        "Documents/curseforge/minecraft/Instances/Groid Pack OG/global_packs/required_data/Groid Tags.zip"), dir.resolve("GroidTags.zip"),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.io.IOException e) {
                log("could not copy Groid Tags.zip: " + e);
            }
            AutoShot.cmd(p, "reload");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "datapack enable \"file/GroidTags.zip\""); return true; });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon " + A + " -20.5 -60 0.5 {Health:1f}");
            AutoShot.cmd(p, "summon " + B + " 20.5 -60 0.5 {Health:1f}");
            return true;
        });
        AutoShot.wait(2);
        AutoShot.step((mc, p) -> { hp(p, "right after summon (should still be hurt)"); return true; });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> { hp(p, "40 ticks later (both should be full)"); return true; });
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "data merge entity @e[type=" + A + ",limit=1] {Health:50f}");
            AutoShot.cmd(p, "data merge entity @e[type=" + B + ",limit=1] {Health:50f}");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> { hp(p, "both hurt"); return true; });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "groid bosses fixstats heal @e[type=" + A + ",limit=1]"); return true; });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> { hp(p, "after targeted heal (" + A + " full, " + B + " still hurt)"); return true; });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "groid bosses fixstats heal @e[type=" + B + ",limit=1]"); return true; });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> { hp(p, "after healing " + B + " too (both full)"); return true; });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> { hp(p, "3 seconds later (both still full)"); return true; });
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
    }
}
