package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.config.client.ConfigScreen;
import com.groid.cinematics.gear.armor.power.MoveDamage;

/**
 * Dev test for the operator's settings screen ({@code -Pautoshot=configgui}): opens it with {@code /groid config}, films its sections, and changes things through
 * it the way a click would (a number, a number out of range, a switch, a whole group of moves), logging what the server holds after each.
 */
final class ConfigShots {
    private ConfigShots() {}

    private static ConfigScreen screen(net.minecraft.client.Minecraft mc) {
        return mc.screen instanceof ConfigScreen s ? s : null;
    }

    private static void log(String s) {
        GroidCinematics.LOG.info("[cfgtest] {}", s);
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid config");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            var s = screen(mc);
            log("screen " + (s == null ? "NOT OPEN" : "open, sections " + s.sections()));
            AutoShot.grab(mc, "cfg_1_first.png");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            var s = screen(mc);
            if (s != null) {
                s.open("Armor & weapons");
                s.unfold();
            }
            return true;
        });
        AutoShot.wait(15);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "cfg_2_armor_powers.png");
            return true;
        });
        AutoShot.step((mc, p) -> {   // a number
            var s = screen(mc);
            if (s != null) s.enter("armor_powers.powerReference", "10");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> log("powerReference 10 -> server holds " + CineConfig.POWER_REFERENCE.get()));
            var s = screen(mc);
            if (s != null) log("foot says: " + s.status());
            return true;
        });
        AutoShot.step((mc, p) -> {   // out of range
            var s = screen(mc);
            if (s != null) s.enter("armor_powers.powerReference", "5000");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> log("powerReference 5000 (allowed 1 to 1000) -> server holds " + CineConfig.POWER_REFERENCE.get()));
            var s = screen(mc);
            if (s != null) log("foot says: " + s.status());
            return true;
        });
        AutoShot.step((mc, p) -> {   // a switch
            var s = screen(mc);
            if (s != null) s.enter("armor_powers.powerScaling", "false");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> log("powerScaling false -> server holds " + CineConfig.POWER_SCALING.get()));
            return true;
        });
        AutoShot.step((mc, p) -> {   // back to the default, as the reset button does
            var s = screen(mc);
            if (s != null) {
                s.enter("armor_powers.powerReference", "8.0");
                s.enter("armor_powers.powerScaling", "true");
            }
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> log("reset -> reference " + CineConfig.POWER_REFERENCE.get() + ", scaling " + CineConfig.POWER_SCALING.get()));
            var s = screen(mc);
            if (s != null) s.open("Helvar's world");
            return true;
        });
        AutoShot.wait(15);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "cfg_3_moves.png");
            var s = screen(mc);
            if (s != null) s.enter("moves.*armor.orion.", "150");   // every Orion move at once
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> log("every Orion move to 150 -> primary " + MoveDamage.percent("armor.orion.primary") + ", third " + MoveDamage.percent("armor.orion.third")
                    + ", Paladin third (untouched) " + MoveDamage.percent("armor.paladin.third")));
            var s = screen(mc);
            if (s != null) {
                s.scrollTo(260);
                log("foot says: " + s.status());
            }
            return true;
        });
        AutoShot.wait(15);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "cfg_4_moves_scrolled.png");
            var s = screen(mc);
            if (s != null) s.enter("moves.*armor.orion.", "-1");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            var s = screen(mc);
            if (s != null) s.open("Cinematics");
            return true;
        });
        AutoShot.wait(15);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "cfg_5_legendary.png");
            return true;
        });
        // every tab as it opens (its groups folded where it is long), then unfolded
        for (String[] t : com.groid.cinematics.core.config.ConfigSync.TABS) {
            String name = t[0].toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", "_");
            AutoShot.step((mc, p) -> {
                var s = screen(mc);
                if (s != null && s.sections().contains(t[0])) s.open(t[0]);
                return true;
            });
            AutoShot.wait(8);
            AutoShot.step((mc, p) -> {
                var s = screen(mc);
                if (s != null && s.sections().contains(t[0])) {
                    AutoShot.grab(mc, "cfg_tab_" + name + ".png");
                    s.unfold();
                }
                return true;
            });
            AutoShot.wait(8);
            AutoShot.step((mc, p) -> {
                var s = screen(mc);
                if (s != null && s.sections().contains(t[0])) AutoShot.grab(mc, "cfg_tab_" + name + "_open.png");
                return true;
            });
        }
    }
}
