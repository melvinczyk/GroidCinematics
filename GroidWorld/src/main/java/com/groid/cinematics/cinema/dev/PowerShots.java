package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.armor.power.SoulLedger;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=armorpowers} (ARMOR_SETS=harbinger,helvar to pick sets): a flat test world; each set is put on,
 * a row of still husks stands ahead, and both of the set's moves are used and filmed from the side (and the Harbinger's thrusters, Helvar's
 * harvest and raised kept) to run/screenshots/power_*.png.
 */
final class PowerShots {
    private static ArmorStand cam;

    private PowerShots() {}

    static void plan() {
        AutoShot.wait(100);
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "time set 6000", "weather clear",
                "gamemode creative", "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "kill @e[type=!player]",
                "tp @s 0.5 -60 0.5 -90 0");
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = true;
            return true;
        });
        AutoShot.wait(40);
        String env = System.getenv("ARMOR_SETS");
        String[] sets = env != null ? env.split(",") : new String[] {"harbinger", "roaring", "kaizo", "paladin", "helvar", "nameless", "realm", "lux", "tremor", "twisted", "sandworm", "dragon", "ouros", "boros", "enforcer", "paimon", "paimon_gem"};
        for (String set : sets) {
            boolean head = set.equals("ouros") || set.equals("boros") || set.equals("sandworm");
            if (set.equals("enforcer")) cmd("item replace entity @s armor.head with hadean_breathe:enforcer_hood",
                    "item replace entity @s armor.chest with hadean_breathe:enforcer_chestplate", "item replace entity @s armor.legs with hadean_breathe:enforcer_leggings",
                    "item replace entity @s armor.feet with hadean_breathe:enforcer_boots", "item replace entity @s weapon.mainhand with minecraft:netherite_sword");
            else cmd("item replace entity @s armor.head with groidcinematics:" + set + "_helmet",
                    "item replace entity @s armor.chest with " + (head ? "minecraft:air" : "groidcinematics:" + set + "_chestplate"),
                    "item replace entity @s armor.legs with " + (head ? "minecraft:air" : "groidcinematics:" + set + "_leggings"),
                    "item replace entity @s armor.feet with " + (head ? "minecraft:air" : "groidcinematics:" + set + "_boots"),
                    "item replace entity @s weapon.mainhand with minecraft:netherite_sword");
            String only = System.getenv("POWER_SLOTS");
            for (int slot = 0; slot < Powers.SLOTS; slot++) {
                var power = Powers.get(com.groid.cinematics.gear.armor.GroidArmors.SETS.stream().filter(a -> a.id().equals(set)).findFirst()
                        .map(com.groid.cinematics.gear.armor.ArmorSet::power).orElse(set));
                if (power == null || !power.has(slot) || only != null && !only.contains(String.valueOf(slot + 1))) continue;
                int s = slot;
                targets();
                AutoShot.wait(20);
                side(4.5, -5.5);
                AutoShot.step((mc, p) -> {
                    Powers.cooldown(p, s, 0);
                    p.getServer().execute(() -> Powers.key(p, s));
                    GroidCinematics.LOG.info("[autoshot] {} move {}", set, s);
                    return true;
                });
                int[] at = {3, 8, 14, 22, 32, 46, 62};
                int last = 0;
                for (int t : at) {
                    AutoShot.wait(t - last);
                    last = t;
                    String name = String.format("power_%s_%d_t%02d.png", set, s + 1, t);
                    AutoShot.step((mc, p) -> {
                        if (mc.screen != null) mc.setScreen(null);
                        AutoShot.grab(mc, name);
                        return true;
                    });
                }
                AutoShot.wait(60);
                // what the move took off the row (each husk has 200): the log says how hard it hit, as the frames say how it looked
                AutoShot.step((mc, p) -> {
                    var husks = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, p.getBoundingBox().inflate(40));
                    StringBuilder hp = new StringBuilder();
                    for (var h : husks) hp.append(String.format(" %.0f%s", 200 - h.getHealth(), h.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS) ? "d" : ""));
                    GroidCinematics.LOG.info("[autoshot] {} move {} took:{} (real hit {})", set, s, hp, Powers.realHit(p));
                    return true;
                });
                cmd("tp @s 0.5 -60 0.5 -90 0");
            }
            if (set.equals("harbinger")) thrusters();
            if (set.equals("helvar")) harvest();
            AutoShot.step((mc, p) -> {
                mc.setCameraEntity(mc.player);
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            mc.setCameraEntity(mc.player);
            return true;
        });
    }

    /** Still zombies in a row ahead, and two either side. */
    private static void targets() {
        cmd("kill @e[type=husk]", "kill @e[type=item]");
        String tag = "{NoAI:1b,PersistenceRequired:1b,Silent:1b,Health:200f,Attributes:[{Name:\"generic.max_health\",Base:200}]}";
        for (int i = 0; i < 4; i++) cmd("summon husk " + (5 + i * 2.2) + " -60 " + (0.5 + (i % 2 == 0 ? 0.6 : -0.6)) + " " + tag);
        cmd("summon husk 2.5 -60 4.5 " + tag, "summon husk -2.5 -60 3.5 " + tag);
    }

    /** The camera off to the side ({@code x}, {@code z}), looking across at the wearer and the row. */
    private static void side(double sx, double sz) {
        // POWER_CAM=close: in at the wearer's side, for judging how they move
        boolean close = "close".equals(System.getenv("POWER_CAM"));
        double x = close ? 0.8 : sx, z = close ? -3.4 : sz;
        // POWER_CAM=self: from behind the wearer (third person). The moves that carry the wearer (charges, lunges, dives) only move them while the
        // camera is their own: with the camera on a stand the client applies none of the player's motion, and those moves strike nothing
        if ("self".equals(System.getenv("POWER_CAM"))) {
            AutoShot.step((mc, p) -> {
                mc.setCameraEntity(mc.player);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                return true;
            });
            return;
        }
        AutoShot.step((mc, p) -> {
            if (cam == null || cam.level() != mc.level) cam = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
            cam.moveTo(x, close ? -59.0 : -58.6, z, 0, close ? 4 : 12);
            cam.setYHeadRot(0);
            cam.yRotO = 0;
            cam.xRotO = close ? 4 : 12;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.setCameraEntity(cam);
            return true;
        });
    }

    private static void thrusters() {
        cmd("tp @s 0.5 -55 0.5 -90 0", "gamemode survival", "effect give @s resistance 30 4 true");
        AutoShot.wait(3);
        AutoShot.step((mc, p) -> {
            mc.options.keyJump.setDown(true);
            return true;
        });
        for (int t : new int[] {10, 25, 45}) {
            AutoShot.wait(t == 10 ? 10 : t == 25 ? 15 : 20);
            String name = "power_harbinger_jet_t" + t + ".png";
            AutoShot.step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] jet at y {}", mc.player.getY());
                AutoShot.grab(mc, name);
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            mc.options.keyJump.setDown(false);
            return true;
        });
        AutoShot.wait(60);
        cmd("gamemode creative", "tp @s 0.5 -60 0.5 -90 0");
    }

    private static void harvest() {
        targets();
        AutoShot.wait(20);
        side(4.5, -5.5);
        cmd("kill @e[type=husk]");
        for (int t : new int[] {10, 35, 60, 90}) {
            AutoShot.wait(t == 10 ? 10 : t == 35 ? 25 : 30);
            String name = "power_helvar_harvest_t" + t + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            var ledger = SoulLedger.find(p);
            GroidCinematics.LOG.info("[autoshot] ledger {} souls {}", ledger, ledger == null ? 0 : SoulLedger.entries(ledger));
            if (ledger != null) p.getServer().execute(() -> SoulLedger.RAISE.accept(p, ledger));
            return true;
        });
        for (int t : new int[] {15, 40, 70}) {
            AutoShot.wait(t == 15 ? 15 : t == 40 ? 25 : 30);
            String name = "power_helvar_raise_t" + t + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        cmd("kill @e[type=groidcinematics:soul_zombie]");
    }

    private static void cmd(String... cmds) {
        AutoShot.step((mc, p) -> {
            for (String c : cmds) AutoShot.cmd(p, c);
            return true;
        });
    }
}
