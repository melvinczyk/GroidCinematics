package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.trophy.Trophies;
import com.groid.cinematics.trophy.TrophyStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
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
 * Dev: {@code ./gradlew runClient -Pautoshot=trophies}: a flat world. Every trophy in rows (trophies_all.png); Paimon's and Evolved
 * Dagonzilla's close (trophies_new.png) beside a solo Ignis that glints (trophies_solo.png); the solo trophy broken and placed again from
 * its drop, which must keep its soloist (logged "[autoshot] solo kept"); Paimon's trophy right-clicked: the stats panel (trophies_stats.png);
 * the solo trophy in hand (trophies_item.png).
 */
final class TrophyShots {
    private TrophyShots() {}

    private static final String SOLO = "{Soloist:\"melvin0czyk\",SoloMs:83412L}";

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            try {
                var dir = mc.gameDirectory.toPath().resolve("kubejs").resolve("exported");
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.writeString(dir.resolve("boss_fights.json"), """
                        {"groidcinematics:paimon":[
                          {"time":"a","finisher":"melvin0czyk","durationMs":312400,"participants":{"melvin0czyk":{"damage":100,"share":1.0}}},
                          {"time":"b","finisher":"Zerobarbecue117","durationMs":401220,"participants":{"Zerobarbecue117":{"damage":60,"share":0.6},"blindhustler":{"damage":40,"share":0.4}}},
                          {"time":"c","finisher":"blindhustler","durationMs":288005,"participants":{"blindhustler":{"damage":70,"share":0.7},"mysteriousmex21":{"damage":30,"share":0.3}}}]}""");
                java.nio.file.Files.writeString(dir.resolve("boss_kills.json"), """
                        {"melvin0czyk":{"uuid":"02433a22-8588-4003-bae0-9deded0cde52","bosses":{"groidcinematics:paimon":{"kills":3}}},
                         "Zerobarbecue117":{"uuid":"6694d52c-0985-4a24-9789-05df23c45059","bosses":{"groidcinematics:paimon":{"kills":1}}},
                         "blindhustler":{"uuid":"8c3c2ce5-c48e-40e3-99fd-a6d83fba4d40","bosses":{"groidcinematics:paimon":{"kills":2}}},
                         "mysteriousmex21":{"uuid":"1c7c89c8-3d83-456a-a3fe-6933ab1d2cd0","bosses":{"groidcinematics:paimon":{"kills":1}}}}""");
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[autoshot] trophy files: {}", e.toString());
            }
            return true;
        });
        List<String> setup = new ArrayList<>(List.of("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "weather clear",
                "gamemode creative", "gamerule sendCommandFeedback false", "kill @e[type=!player]"));
        int i = 0;
        for (String id : Trophies.ROWS.keySet()) {
            setup.add("setblock " + (i % 12) * 2 + " -60 " + (-4 - (i / 12) * 3) + " groidcinematics:" + id + "[facing=south]");
            i++;
        }
        setup.add("setblock 100 -60 0 groidcinematics:groidcinematics_paimon_trophy[facing=south]");
        setup.add("setblock 102 -60 0 groidcinematics:benstitans_dagonzillaevolved_trophy[facing=south]");
        setup.add("setblock 104 -60 0 groidcinematics:cataclysm_ignis_trophy[facing=south]" + SOLO);
        setup.add("setblock 106 -60 0 groidcinematics:cataclysm_ignis_trophy[facing=south]" + SOLO);
        setup.add("tp @s 11 -53 8 180 35");
        cmd(setup.toArray(new String[0]));
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = false;
            return true;
        });
        AutoShot.wait(10);
        grab("trophies_all.png");
        cmd("tp @s 103 -59.5 3.2 180 20");
        AutoShot.wait(60);
        grab("trophies_new.png");
        cmd("tp @s 105 -59.2 1.6 180 30");
        AutoShot.wait(40);
        grab("trophies_solo.png");
        AutoShot.wait(7);
        grab("trophies_solo2.png");
        // break the second solo Ignis (from afar, or the player picks the drop up), then place its drop again: the soloist must survive both
        cmd("tp @s 106 -59 12 180 10", "setblock 106 -60 0 air destroy");
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var drops = p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(106, -60, 0)).inflate(3));
                if (drops.isEmpty()) {
                    GroidCinematics.LOG.warn("[autoshot] solo trophy dropped nothing");
                    return;
                }
                ItemStack stack = drops.get(0).getItem().copy();
                drops.forEach(ItemEntity::discard);
                CompoundTag tag = stack.getTag();
                GroidCinematics.LOG.info("[autoshot] solo drop {} {}", BuiltInRegistries.ITEM.getKey(stack.getItem()), tag);
                p.setItemInHand(InteractionHand.MAIN_HAND, stack);
                BlockPos below = new BlockPos(106, -61, 0);
                stack.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
                var be = p.serverLevel().getBlockEntity(new BlockPos(106, -60, 0));
                GroidCinematics.LOG.info("[autoshot] solo kept {}", be == null ? "no block entity" : be.saveWithoutMetadata());
            });
            return true;
        });
        AutoShot.wait(20);
        cmd("tp @s 101 -59.4 3 180 20");
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> TrophyStats.send(p, new ResourceLocation("groidcinematics", "paimon")));
            return true;
        });
        AutoShot.wait(30);
        grab("trophies_stats.png");
        cmd("give @s groidcinematics:cataclysm_ignis_trophy{BlockEntityTag:" + SOLO + "}", "tp @s 104 -59 6 180 10");
        AutoShot.step((mc, p) -> {
            p.getInventory().selected = 1;
            return true;
        });
        AutoShot.wait(220);
        grab("trophies_item.png");
        AutoShot.step((mc, p) -> {                                                                     // the solo item beside an ordinary one, in the inventory
            p.getInventory().setItem(2, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(GroidCinematics.id("cataclysm_ignis_trophy"))));
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            return true;
        });
        AutoShot.wait(20);
        grab("trophies_inventory.png");
        AutoShot.step((mc, p) -> {
            mc.setScreen(null);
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
