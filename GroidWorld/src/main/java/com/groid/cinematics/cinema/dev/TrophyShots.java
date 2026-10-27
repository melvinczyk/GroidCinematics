package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.trophy.Solo;
import com.groid.cinematics.trophy.Trophies;
import com.groid.cinematics.trophy.TrophyStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=trophies}: a flat world.
 * trophies_all.png: every trophy in rows. trophies_solo_N.png: each trophy that has a solo look, plain on the left, solo (its boss's
 * last phase, gilded) on the right. trophies_twilight.png: Twilight Forest's naga and lich trophies, plain and solo.
 * A solo trophy broken and its drop placed again must keep its soloist (logged "[autoshot] solo kept"). Two fights are then logged as
 * the pack logs them: a solo of Paimon and a shared Naga; the player must be given a solo Paimon trophy and a plain Naga trophy
 * (logged "[autoshot] given"). trophies_stats.png: Paimon's trophy right-clicked. trophies_inventory.png: the icons.
 */
final class TrophyShots {
    private TrophyShots() {}

    private static final String MARK = "{ForgeData:{Soloist:\"melvin0czyk\",SoloMs:83412L}}";

    static void plan() {
        AutoShot.wait(100);
        files("");
        List<String> setup = new ArrayList<>(List.of("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "weather clear",
                "gamemode creative", "gamerule sendCommandFeedback false", "kill @e[type=!player]"));
        int i = 0;
        List<String> solos = new ArrayList<>();
        for (var r : Trophies.ROWS.values()) {
            if (r.item() != null) continue;
            setup.add("setblock " + (i % 12) * 2 + " -60 " + (-4 - (i / 12) * 3) + " groidcinematics:" + r.id() + "[facing=south]");
            i++;
            if (Thread.currentThread().getContextClassLoader().getResource("assets/groidcinematics/textures/block/trophy/" + r.id() + "_solo.png") != null) solos.add(r.id());
        }
        cmd(setup.toArray(new String[0]));
        // the solo looks: plain at x 100, solo at x 102, one pair every 4 blocks
        List<String> pairs = new ArrayList<>();
        for (int k = 0; k < solos.size(); k++) {
            int z = -(k % 18) * 4, x = 100 + k / 18 * 10;                                              // two columns, all in loaded chunks
            pairs.add("setblock " + x + " -60 " + z + " groidcinematics:" + solos.get(k) + "[facing=south]");
            pairs.add("setblock " + (x + 2) + " -60 " + z + " groidcinematics:" + solos.get(k) + "[facing=south,solo=true]" + MARK);
        }
        pairs.add("setblock 100 -60 10 twilightforest:naga_trophy");
        pairs.add("setblock 102 -60 10 twilightforest:naga_trophy" + MARK);
        pairs.add("setblock 104 -60 10 twilightforest:lich_trophy");
        pairs.add("setblock 106 -60 10 twilightforest:lich_trophy" + MARK);
        cmd(pairs.toArray(new String[0]));
        cmd("tp @s 11 -53 8 180 35");
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = false;
            return true;
        });
        AutoShot.wait(10);
        grab("trophies_all.png");
        for (int k = 0; k < solos.size(); k++) {
            int z = -(k % 18) * 4, x = 100 + k / 18 * 10;
            cmd("tp @s " + (x + 1) + " -59.3 " + (z + 2.6) + " 180 22");
            AutoShot.wait(k == 0 ? 60 : 25);
            grab("trophies_solo_" + solos.get(k) + ".png");
        }
        cmd("tp @s 103 -59.3 13.2 180 22");
        AutoShot.wait(40);
        grab("trophies_twilight.png");
        // break a solo trophy (from afar, or the player picks the drop up), then place its drop again: the mark must survive both
        cmd("tp @s 102 -59 22 180 10", "setblock 102 -60 0 air destroy");
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var drops = p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(102, -60, 0)).inflate(3));
                if (drops.isEmpty()) {
                    GroidCinematics.LOG.warn("[autoshot] solo trophy dropped nothing");
                    return;
                }
                ItemStack stack = drops.get(0).getItem().copy();
                drops.forEach(ItemEntity::discard);
                GroidCinematics.LOG.info("[autoshot] solo drop {}", stack.getTag());
                p.setItemInHand(InteractionHand.MAIN_HAND, stack);
                BlockPos below = new BlockPos(102, -61, 0);
                stack.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
                var pos = new BlockPos(102, -60, 0);
                GroidCinematics.LOG.info("[autoshot] solo kept {} {}", p.serverLevel().getBlockState(pos), Solo.of(p.serverLevel().getBlockEntity(pos)));
                p.getInventory().clearContent();
            });
            return true;
        });
        AutoShot.wait(10);
        // the pack logs two fights: the player soloed Paimon; the player and melvin0czyk shared the Naga
        AutoShot.step((mc, p) -> {
            String me = p.getGameProfile().getName();
            long t = System.currentTimeMillis();
            write(mc, ",\"groidcinematics:paimon\":[{\"time\":\"" + t + "a\",\"finisher\":\"" + me + "\",\"durationMs\":75123,\"participants\":{\"" + me + "\":{\"damage\":100,\"share\":1.0}}}],"
                    + "\"twilightforest:naga\":[{\"time\":\"" + t + "b\",\"finisher\":\"melvin0czyk\",\"durationMs\":95000,\"participants\":{\"" + me + "\":{\"damage\":40,\"share\":0.4},\"melvin0czyk\":{\"damage\":60,\"share\":0.6}}}]");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                for (ItemStack st : p.getInventory().items)
                    if (!st.isEmpty()) GroidCinematics.LOG.info("[autoshot] given {} {}", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()), Solo.of(st));
            });
            return true;
        });
        cmd("tp @s 101 -59.4 6 180 20", "setblock 100 -60 3 groidcinematics:groidcinematics_paimon_trophy[facing=south]");
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> TrophyStats.send(p, new ResourceLocation("groidcinematics", "paimon")));
            return true;
        });
        AutoShot.wait(30);
        grab("trophies_stats.png");
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);                                   // the player's own inventory
                p.getInventory().clearContent();
                int k = 0;
                for (var r : Trophies.ROWS.values()) {
                    if (k >= 27) break;
                    ItemStack st = r.stack(k % 3 == 1 ? new Solo("melvin0czyk", 83412) : null);
                    if (!st.isEmpty()) p.getInventory().setItem(9 + k++, st);
                }
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            return true;
        });
        AutoShot.wait(30);
        grab("trophies_inventory.png");
        AutoShot.step((mc, p) -> {
            mc.setScreen(null);
            return true;
        });
    }

    /** The pack's fight log and kill ledger, with {@code extra} entries after the husk. */
    private static void files(String extra) {
        AutoShot.step((mc, p) -> {
            write(mc, extra);
            return true;
        });
    }

    private static void write(net.minecraft.client.Minecraft mc, String extra) {
        {
            try {
                var dir = mc.gameDirectory.toPath().resolve("kubejs").resolve("exported");
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.writeString(dir.resolve("boss_fights.json"), "{\"minecraft:husk\":[]" + extra + "}");
                java.nio.file.Files.writeString(dir.resolve("boss_kills.json"), """
                        {"melvin0czyk":{"uuid":"02433a22-8588-4003-bae0-9deded0cde52","bosses":{"groidcinematics:paimon":{"kills":3}}},
                         "blindhustler":{"uuid":"8c3c2ce5-c48e-40e3-99fd-a6d83fba4d40","bosses":{"groidcinematics:paimon":{"kills":2}}}}""");
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[autoshot] trophy files: {}", e.toString());
            }
        }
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
