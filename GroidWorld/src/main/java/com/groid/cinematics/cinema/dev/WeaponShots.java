package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.client.CameraType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.TooltipFlag;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=weapons} (WEAPONS=helvar,helvar_soul,roaring,ember to pick): a flat test world; each boss
 * weapon is put in hand and filmed held (first person, from the side, from the front), then each of its moves is used on a row of still
 * husks and filmed from the side, to run/screenshots/weapon_*.png. Its tooltip goes to the log. WEAPON_MOVES=1 or 2 limits the moves.
 */
final class WeaponShots {
    private static ArmorStand cam;
    private static final String[][] WEAPONS = {
            {"helvar", "block_factorys_bosses:knight_sword", "0"}, {"helvar_soul", "block_factorys_bosses:knight_sword", "1"},
            {"roaring", "roaring:roaring_blade_tool", "0"}, {"roaring_full", "roaring:roaring_blade_tool{roaring_blade_charge_px:40}", "0"},
            {"ember", "hadean_breathe:ember", "0"}, {"soulsword", "legendary_monsters:soul_great_sword", "0"},
            {"omen", "legendary_monsters:soul_great_sword", "1"}, {"knight", "legendary_monsters:knights_sword", "0"}};

    private WeaponShots() {}

    static void plan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "time set 6000", "weather clear",
                "gamemode creative", "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "kill @e[type=!player]",
                "tp @s 0.5 -60 0.5 -90 0");
        AutoShot.wait(40);
        String env = System.getenv("WEAPONS");
        String only = System.getenv("WEAPON_MOVES");
        for (String[] w : WEAPONS) {
            String name = w[0];
            if (env != null && !java.util.Arrays.asList(env.split(",")).contains(name)) continue;
            int form = Integer.parseInt(w[2]);
            cmd("item replace entity @s weapon.mainhand with " + w[1], "tp @s 0.5 -60 0.5 -90 0");
            AutoShot.step((mc, p) -> {
                if (form > 0) p.getMainHandItem().getOrCreateTag().putInt(Weapons.FORM, form);
                for (Component line : p.getMainHandItem().getTooltipLines(p, TooltipFlag.NORMAL))
                    GroidCinematics.LOG.info("[autoshot] {} tip: {}", name, line.getString());
                return true;
            });
            held(name);
            for (int move = 0; move < Weapons.MOVES; move++) {
                if (only != null && !only.contains(String.valueOf(move + 1))) continue;
                int m = move;
                targets();
                AutoShot.wait(20);
                side(4.5, -6.5);
                AutoShot.step((mc, p) -> {
                    Powers.use(p).data.keySet().removeIf(k -> k.startsWith("weapon:"));
                    p.getServer().execute(() -> GroidCinematics.LOG.info("[autoshot] {} move {} began {}", name, m, Weapons.use(p, p.getMainHandItem(), m)));
                    return true;
                });
                int[] at = {3, 8, 12, 16, 22, 30, 40, 52, 66};
                int last = 0;
                for (int t : at) {
                    AutoShot.wait(t - last);
                    last = t;
                    String shot = String.format("weapon_%s_%d_t%02d.png", name, m + 1, t);
                    AutoShot.step((mc, p) -> {
                        if (mc.screen != null) mc.setScreen(null);
                        AutoShot.grab(mc, shot);
                        return true;
                    });
                }
                AutoShot.wait(50);
                cmd("tp @s 0.5 -60 0.5 -90 0");
            }
            if (name.equals("helvar")) {
                // the turn to souls, from the side
                side(3, -3.5);
                AutoShot.step((mc, p) -> {
                    p.getServer().execute(() -> Weapons.turn(p));
                    return true;
                });
                for (int t : new int[] {4, 12, 24}) {
                    AutoShot.wait(t == 4 ? 4 : t == 12 ? 8 : 12);
                    String shot = "weapon_helvar_turn_t" + t + ".png";
                    AutoShot.step((mc, p) -> {
                        AutoShot.grab(mc, shot);
                        return true;
                    });
                }
                AutoShot.step((mc, p) -> {
                    GroidCinematics.LOG.info("[autoshot] form after turn: {}", Weapons.form(p.getMainHandItem()));
                    return true;
                });
            }
        }
        AutoShot.step((mc, p) -> {
            mc.setCameraEntity(mc.player);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            return true;
        });
    }

    /** The weapon held, standing: in first person (with the HUD), from the side, from the front. */
    private static void held(String name) {
        cmd("kill @e[type=husk]");
        AutoShot.step((mc, p) -> {
            mc.setCameraEntity(mc.player);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            return true;
        });
        AutoShot.wait(10);
        grab("weapon_" + name + "_hold_fp.png");
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = true;
            return true;
        });
        side(0.6, -3.2);
        AutoShot.wait(4);
        grab("weapon_" + name + "_hold_side.png");
        AutoShot.step((mc, p) -> {
            mc.setCameraEntity(mc.player);
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            return true;
        });
        AutoShot.wait(6);
        grab("weapon_" + name + "_hold_front.png");
        AutoShot.step((mc, p) -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            return true;
        });
    }

    private static void grab(String shot) {
        AutoShot.step((mc, p) -> {
            if (mc.screen != null) mc.setScreen(null);
            AutoShot.grab(mc, shot);
            return true;
        });
    }

    /** Still husks in a row ahead, and two either side. */
    private static void targets() {
        cmd("kill @e[type=husk]", "kill @e[type=item]");
        String tag = "{NoAI:1b,PersistenceRequired:1b,Silent:1b,Health:300f,Attributes:[{Name:\"generic.max_health\",Base:300}]}";
        for (int i = 0; i < 4; i++) cmd("summon husk " + (5 + i * 2.2) + " -60 " + (0.5 + (i % 2 == 0 ? 0.6 : -0.6)) + " " + tag);
        cmd("summon husk 2.5 -60 4.5 " + tag, "summon husk -2.5 -60 3.5 " + tag);
    }

    /** The camera off to the side ({@code x}, {@code z}), looking across at the holder and the row. */
    private static void side(double x, double z) {
        AutoShot.step((mc, p) -> {
            if (cam == null || cam.level() != mc.level) cam = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
            boolean close = z > -4;
            cam.moveTo(x, close ? -59.0 : -58.4, z, 0, close ? 6 : 14);
            cam.setYHeadRot(0);
            cam.yRotO = 0;
            cam.xRotO = close ? 6 : 14;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            mc.setCameraEntity(cam);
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
