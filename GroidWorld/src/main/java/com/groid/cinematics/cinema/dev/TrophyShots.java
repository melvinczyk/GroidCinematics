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
 * trophies_all.png: every trophy in rows. trophies_solo_<id>.png: each trophy, plain on the left, solo on the right (gilded, in its
 * boss's last phase when it has one), Twilight Forest's too (placed as a player facing them would: rotation 8).
 * A solo trophy broken and its drop placed again must keep its soloist (logged "[autoshot] solo kept"). Two fights are then logged as
 * the pack logs them: a solo of Paimon and a shared Naga; the player must be given a solo Paimon trophy and a plain Naga trophy
 * (logged "[autoshot] given"). trophies_stats.png: Paimon's trophy right-clicked, five players ranked (gold, silver, bronze, plain).
 * trophies_inventory.png: the icons; in the hotbar, live tiers (logged "[autoshot] live tier"): the player's own plain Paimon trophy
 * gold (they soloed Paimon: records()), their Naga plain, an unowned Paimon left unowned ("[autoshot] stamped": only the solo-marked
 * icons, to their soloist; a dev world tracks no fights, so the ledger has nobody fighting Paimon). trophies_live.png: the same placed.
 */
final class TrophyShots {
    private TrophyShots() {}

    /** Paimon's other fights, for the ranked stats: Zeroeight's fastest solo (gold, a top kill), blindhustler's solo, two shared fights. */
    private static final String RIVALS = "{\"time\":\"r1\",\"finisher\":\"Zeroeight\",\"durationMs\":70250,\"participants\":{\"Zeroeight\":{\"damage\":99,\"share\":0.99}}},"
            + "{\"time\":\"r2\",\"finisher\":\"blindhustler\",\"durationMs\":81904,\"participants\":{\"blindhustler\":{\"damage\":100,\"share\":1.0}}},"
            + "{\"time\":\"r3\",\"finisher\":\"KaizoMain\",\"durationMs\":99010,\"participants\":{\"KaizoMain\":{\"damage\":70,\"share\":0.7},\"melvin0czyk\":{\"damage\":30,\"share\":0.3}}},"
            + "{\"time\":\"r4\",\"finisher\":\"mexdude\",\"durationMs\":121400,\"participants\":{\"mexdude\":{\"damage\":50,\"share\":0.5},\"Zeroeight\":{\"damage\":50,\"share\":0.5}}}";
    private static final String MARK = "{ForgeData:{Soloist:\"melvin0czyk\",SoloMs:83412L}}";

    static void plan() {
        AutoShot.wait(100);
        files("");
        all();
        stats();
    }

    /** {@code -Pautoshot=trophystats}: the fight log, the gifts, the ranked stats panel and the top kills only (no trophy rows). */
    static void statsOnly() {
        AutoShot.wait(100);
        files("");
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "weather clear", "gamemode creative",
                "gamerule sendCommandFeedback false", "kill @e[type=!player]");
        AutoShot.wait(20);
        stats();
    }

    /** Every trophy placed and filmed, plain and solo; a solo trophy broken and placed again. */
    private static void all() {
        List<String> setup = new ArrayList<>(List.of("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 6000", "weather clear",
                "gamemode creative", "gamerule sendCommandFeedback false", "kill @e[type=!player]"));
        int i = 0;
        List<String> solos = new ArrayList<>();
        for (var r : Trophies.ROWS.values()) {
            if (r.item() != null) continue;
            setup.add("setblock " + (i % 12) * 2 + " -60 " + (-4 - (i / 12) * 3) + " groidcinematics:" + r.id() + "[facing=south]");
            i++;
            solos.add("groidcinematics:" + r.id() + "[facing=south");
        }
        cmd(setup.toArray(new String[0]));
        for (var r : Trophies.ROWS.values()) if (r.item() != null) solos.add(r.item() + "[rotation=8");     // Twilight Forest's: no +180, as skulls have
        // the solo looks: plain at x 100, solo at x 102, one pair every 4 blocks
        List<String> pairs = new ArrayList<>(List.of("forceload add 96 -76 " + (104 + solos.size() / 18 * 10) + " 15"));   // far from the player: not loaded
        for (int k = 0; k < solos.size(); k++) {
            int z = -(k % 18) * 4, x = 100 + k / 18 * 10;                                              // two columns
            String b = solos.get(k);
            pairs.add("setblock " + x + " -60 " + z + " " + b + "]");
            pairs.add("setblock " + (x + 2) + " -60 " + z + " " + b + (b.startsWith("groidcinematics:") ? ",solo=true]" : "]") + MARK);
        }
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
            grab("trophies_solo_" + solos.get(k).substring(0, solos.get(k).indexOf('[')).replace("groidcinematics:", "").replace(':', '_') + ".png");
        }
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
    }

    private static void stats() {
        // the pack logs two fights: the player soloed Paimon; the player and melvin0czyk shared the Naga
        AutoShot.step((mc, p) -> {
            String me = p.getGameProfile().getName();
            long t = System.currentTimeMillis();
            write(mc, ",\"groidcinematics:paimon\":[{\"time\":\"" + t + "a\",\"finisher\":\"" + me + "\",\"durationMs\":75123,\"participants\":{\"" + me + "\":{\"damage\":100,\"share\":1.0}}},"
                    + RIVALS + "],"
                    + "\"twilightforest:naga\":[{\"time\":\"" + t + "b\",\"finisher\":\"melvin0czyk\",\"durationMs\":95000,\"participants\":{\"" + me + "\":{\"damage\":40,\"share\":0.4},\"melvin0czyk\":{\"damage\":60,\"share\":0.6}}}]");
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                for (ItemStack st : p.getInventory().items)
                    if (!st.isEmpty()) GroidCinematics.LOG.info("[autoshot] given {} {} {}", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()), Solo.of(st),
                            com.groid.cinematics.trophy.Owner.of(st));
            });
            return true;
        });
        cmd("tp @s 101 -59.4 6 180 20", "setblock 100 -60 3 groidcinematics:groidcinematics_paimon_trophy[facing=south]");
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> TrophyStats.send(p, new ResourceLocation("groidcinematics", "paimon")));
            return true;
        });
        until(() -> com.groid.cinematics.trophy.client.TrophyStatsHud.showing());                      // a dev server can be seconds behind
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
                // live tiers, in the hotbar: the player soloed Paimon above, so their plain Paimon trophy is gold; their shared Naga stays
                // plain; an unowned Paimon trophy becomes theirs when stamped (as at a first login since 0.122.0), then gold too
                var me = new com.groid.cinematics.trophy.Owner(p.getGameProfile().getName(), p.getUUID());
                p.getInventory().setItem(0, Trophies.of(new ResourceLocation("groidcinematics", "paimon")).stack(null, me));
                p.getInventory().setItem(1, Trophies.of(new ResourceLocation("twilightforest", "naga")).stack(null, me));
                p.getInventory().setItem(2, Trophies.of(new ResourceLocation("groidcinematics", "paimon")).stack(null));
                GroidCinematics.LOG.info("[autoshot] stamped {}", com.groid.cinematics.trophy.TrophyRewards.stamp(p));
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
            return true;
        });
        AutoShot.wait(30);
        records();                                                                                    // last: the server's own (empty) records replace them on any change
        AutoShot.wait(2);
        AutoShot.step((mc, p) -> {
            for (int i = 0; i < 3; i++) {
                ItemStack st = mc.player.getInventory().getItem(i);
                GroidCinematics.LOG.info("[autoshot] live tier {} {} owner {} -> {}", i, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()),
                        com.groid.cinematics.trophy.Owner.of(st), com.groid.cinematics.trophy.client.TrophyTier.of(st));
            }
            return true;
        });
        grab("trophies_inventory.png");
        AutoShot.step((mc, p) -> {
            mc.setScreen(null);
            return true;
        });
        live();
    }

    /**
     * The records a client keeps (the projector's): the player soloed Paimon in 01:15:123. A dev world has no boss tags (the Groid Tags
     * datapack), so no fight is tracked and the server sends no boss records of its own; these stand in for them.
     */
    private static void records() {
        AutoShot.step((mc, p) -> {
            var me = mc.player.getGameProfile();
            com.groid.cinematics.board.client.BoardClient.set(new com.groid.cinematics.core.net.CineNetwork.BoardData(List.of(), List.of(
                    new com.groid.cinematics.core.net.CineNetwork.BossBoard("groidcinematics:paimon", "Paimon", 3, 1, 0, 75123, -1, List.of(), -1, 1,
                            List.of(new com.groid.cinematics.solo.SoloBoard.Stat(me.getName(), me.getId(), 1, 75123, 75123)))), List.of()));
            return true;
        });
    }

    /** trophies_live.png: placed, the player's own plain Paimon trophy (gold: they soloed Paimon) and their plain Naga (plain). */
    private static void live() {
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                var me = new com.groid.cinematics.trophy.Owner(p.getGameProfile().getName(), p.getUUID());
                String[] ids = {"groidcinematics:groidcinematics_paimon_trophy[facing=south]", "twilightforest:naga_trophy[rotation=8]"};
                for (int i = 0; i < ids.length; i++) {
                    BlockPos pos = new BlockPos(110 + i * 2, -60, 3);
                    p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "setblock " + pos.getX() + " -60 3 " + ids[i]);
                    var be = p.serverLevel().getBlockEntity(pos);
                    if (be == null) continue;
                    be.getPersistentData().merge(me.tag());
                    be.setChanged();
                    p.serverLevel().sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3);
                }
            });
            return true;
        });
        records();
        cmd("tp @s 111 -59.3 5.6 180 22");
        AutoShot.wait(40);
        grab("trophies_live.png");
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
                         "blindhustler":{"uuid":"8c3c2ce5-c48e-40e3-99fd-a6d83fba4d40","bosses":{"groidcinematics:paimon":{"kills":2}}},
                         "Zeroeight":{"uuid":"5e0e1c2a-0000-4000-8000-000000000008","bosses":{"groidcinematics:paimon":{"kills":4}}}}""");
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[autoshot] trophy files: {}", e.toString());
            }
        }
    }

    /** Holds the plan until {@code done} (or 30 s). */
    private static void until(java.util.function.BooleanSupplier done) {
        int[] left = {600};
        AutoShot.step((mc, p) -> done.getAsBoolean() || --left[0] <= 0);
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
