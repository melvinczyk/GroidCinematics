package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dev test for the ported bosses ({@code -Pautoshot=ported}, docs/THIRD_PARTY.md): on a flat world each one is summoned in front of a survival player
 * who cannot die, left to fight for a while (frames {@code ported_<boss>_a|b}), its health logged, then removed; then each ported arena is placed
 * and framed. Read it with {@code grep porttest run/logs/latest.log}.
 */
final class PortShots {
    /** id, summon command (relative to the player), frame name, extra ticks before the first frame (the Devourer's summon ritual runs 410). */
    private static final String[][] BOSSES = {
            {"groidcinematics:infinity_golem", "summon groidcinematics:infinity_golem 0.5 -60 4.5", "golem"},
            {"groidcinematics:nightlord", "groid soulslike nightlord spawn", "nightlord"},
            {"groidcinematics:melkor", "groid soulslike melkor spawn", "melkor"},
            {"groidcinematics:slopstrocity", "summon groidcinematics:slopstrocity 0.5 -60 6.5", "slopstrocity"},
            {"groidcinematics:abyssal_corrupter", "summon groidcinematics:abyssal_corrupter 0.5 -60 4.5", "abyssal"},
            {"groidcinematics:devourer_head", "groid devourer summon", "devourer", "460"},
    };

    private PortShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[porttest] {}", s);
    }

    private static void hp(net.minecraft.server.level.ServerPlayer p, String id, String when) {
        p.getServer().execute(() -> {
            int n = 0;
            StringBuilder sb = new StringBuilder(id + " " + when + ":");
            for (var level : p.getServer().getAllLevels())
                for (var e : level.getAllEntities())
                    if (e instanceof LivingEntity l && id.equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(l.getType())))) {
                        n++;
                        sb.append(String.format(" %.0f/%.0f%s", l.getHealth(), l.getMaxHealth(), l.isAlive() ? "" : " dead"));
                    }
            log(sb.append(n == 0 ? " NONE" : "").toString());
        });
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @s regeneration infinite 255 true");
            AutoShot.cmd(p, "effect give @s saturation infinite 255 true");
            return true;
        });
        for (String[] b : AutoShot.mode().equals("portedarenas") ? new String[0][] : BOSSES) {
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> { log("summon " + b[2]); AutoShot.cmd(p, b[1]); return true; });
            AutoShot.wait(5);
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "tp @s 0.5 -60 -14.5 0 10"); return true; });
            AutoShot.wait(55 + (b.length > 3 ? Integer.parseInt(b[3]) : 0));
            AutoShot.step((mc, p) -> { hp(p, b[0], "3s"); AutoShot.grab(mc, "ported_" + b[2] + "_a.png"); return true; });
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> { hp(p, b[0], "13s"); AutoShot.grab(mc, "ported_" + b[2] + "_b.png"); return true; });
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "kill @e[type=!player]");
                return true;
            });
            AutoShot.wait(60);
        }
        String[][] arenas = {{"groid slopstrocity arena", "slop"}, {"groid soulslike arena keep", "keep"}, {"groid soulslike arena tree", "tree"}};
        int x = 400;
        for (String[] a : arenas) {
            int ax = x;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "time set noon");
                AutoShot.cmd(p, "forceload add " + (ax - 96) + " -96 " + (ax + 96) + " 96");     // the placement needs its chunks loaded
                AutoShot.cmd(p, "tp @s " + ax + " -50 0");
                return true;
            });
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> { log("arena " + a[1]); AutoShot.cmd(p, a[0]); return true; });
            AutoShot.wait(400);
            boolean tree = a[1].equals("tree");                                                       // the Tree's crown is 210 across: frame it from afar
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, tree ? "tp @s " + (ax + 120) + " 60 " + 120 + " 135 25" : "tp @s " + (ax - 45) + " -20 -45 -45 25"); return true; });
            AutoShot.wait(tree ? 300 : 120);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ported_arena_" + a[1] + ".png"); return true; });
            x += 400;
        }
    }
}
