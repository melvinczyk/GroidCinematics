package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.board.BoardFeed;
import com.groid.cinematics.board.client.BoardClient;
import com.groid.cinematics.board.client.ProjectorScreen;
import com.groid.cinematics.boss.BossRoster;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dev: {@code ./gradlew runClient -Pautoshot=projector}: a flat test world with a champions projector, and sample standings put straight into
 * the client's board (the real ledger is empty here): a champion in diamond with a netherite sword, rivals, you at #14, half the bosses never
 * killed. Frames: the screen at each size, from in front and from behind; the gold flash; the record toasts; kill toasts in three tier colours; each menu tab; a boss's page, a
 * page of a boss nobody has killed (???), a player's page. Frames: run/screenshots/projector_*.png.
 */
final class ProjectorShots {
    private ProjectorShots() {}

    private static final String[][] PLAYERS = {{"Zerobarbecue117", "6694d52c-0985-4a24-9789-05df23c45059"}, {"melvin0czyk", "02433a22-8588-4003-bae0-9deded0cde52"},
            {"blindhustler", "8c3c2ce5-c48e-40e3-99fd-a6d83fba4d40"}, {"Grimwald", "0c4f1d0e-0000-4000-8000-000000000001"}, {"xKaelx", "0c4f1d0e-0000-4000-8000-000000000002"},
            {"Pebblez", "0c4f1d0e-0000-4000-8000-000000000003"}, {"Juno", "0c4f1d0e-0000-4000-8000-000000000004"}, {"Tobyy", "0c4f1d0e-0000-4000-8000-000000000005"},
            {"Ashwick", "0c4f1d0e-0000-4000-8000-000000000006"}, {"MoonPie_", "0c4f1d0e-0000-4000-8000-000000000007"}, {"Hollis", "0c4f1d0e-0000-4000-8000-000000000008"},
            {"Brannoc", "0c4f1d0e-0000-4000-8000-000000000009"}, {"Wrenna", "0c4f1d0e-0000-4000-8000-00000000000a"}};

    private static CineNetwork.BoardData data;

    static void plan() {
        cmd("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set 18000", "weather clear", "gamemode creative",
                "gamerule sendCommandFeedback false", "kill @e[type=!player]", "setblock 0 -60 8 groidcinematics:bulletin_board[facing=north]",
                "tp @s 0.5 -60 -9.5 0 -8");
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            data = sample(mc.player.getUUID(), mc.player.getGameProfile().getName());
            BoardClient.set(data);
            return true;
        });
        AutoShot.wait(40);
        String[] sizes = {"5x3", "7x4", "9x5", "12x7"};
        for (int i = 0; i < sizes.length; i++) {
            int s = i;
            AutoShot.step((mc, p) -> {
                BoardClient.set(data);                                                                  // in case the server's own data came in
                return true;
            });
            cmd("data merge block 0 -60 8 {size:" + s + "}", "tp @s 0.5 -60 " + (-1.5 - s * 3.5) + " 0 " + (-8 - s * 2));
            AutoShot.wait(40);
            grab("projector_world_" + sizes[i] + ".png");
        }
        cmd("tp @s 3.5 -60 2.5 27 -22");
        AutoShot.wait(30);
        grab("projector_world_close.png");
        cmd("tp @s 0.5 -60 22.5 180 -12");
        AutoShot.wait(30);
        grab("projector_world_behind.png");
        cmd("data merge block 0 -60 8 {size:2}", "tp @s 0.5 -60 -8.5 0 -12");
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = false;
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.FLASH, "", "", ""));
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.PACE, "RECORD PACE", "Wither 50%   0:12 ahead", "minecraft:wither"));
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.FELL, "YOUR RECORD FELL", "Pebblez took The Warden   -16", "minecraft:warden"));
            return true;
        });
        AutoShot.wait(6);
        grab("projector_flash_toasts.png");
        AutoShot.step((mc, p) -> {
            mc.getToasts().clear();                                                                     // the rivalry toasts gone, so the kills take the top slots
            return true;
        });
        AutoShot.wait(2);
        AutoShot.step((mc, p) -> {
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.KILL, "Wither   SOLO", "Zerobarbecue117   3:20", "minecraft:wither"));
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.KILL, "Ender Dragon   NEW RECORD", "blindhustler   3:34", "minecraft:ender_dragon"));
            BoardClient.note(new CineNetwork.BoardNote(CineNetwork.BoardNote.KILL, "Ravager   FIRST BLOOD", "melvin0czyk, Pebblez +2   4:12", "minecraft:ravager"));
            return true;
        });
        AutoShot.wait(20);
        grab("projector_kill_toasts.png");
        for (int t = 0; t < 4; t++) {
            int tab = t;
            AutoShot.step((mc, p) -> {
                BoardClient.set(data);
                mc.setScreen(new ProjectorScreen(null).dev(tab, null, null));
                return true;
            });
            AutoShot.wait(40);
            grab("projector_menu_tab" + t + ".png");
        }
        AutoShot.step((mc, p) -> {
            mc.setScreen(new ProjectorScreen(null).dev(0, data.bosses().get(0), null));
            return true;
        });
        AutoShot.wait(40);
        grab("projector_menu_boss.png");
        AutoShot.step((mc, p) -> {
            mc.setScreen(new ProjectorScreen(null).dev(1, data.bosses().get(data.bosses().size() - 1), null));
            return true;
        });
        AutoShot.wait(40);
        grab("projector_menu_boss_unknown.png");
        AutoShot.step((mc, p) -> {
            mc.setScreen(new ProjectorScreen(null).dev(0, null, data.standings().get(1)));
            return true;
        });
        AutoShot.wait(40);
        grab("projector_menu_player.png");
    }

    /** Thirteen players and you, every roster boss of tiers 1 to 5 (or a few vanilla ones), the first half killed and soloed. */
    private static CineNetwork.BoardData sample(UUID me, String myName) {
        List<String> ids = new ArrayList<>();
        for (String id : BossRoster.ids()) if (BossRoster.tier(id) >= 1) ids.add(id);
        if (ids.size() < 6) ids = new ArrayList<>(List.of("minecraft:wither", "minecraft:warden", "minecraft:ender_dragon", "minecraft:elder_guardian", "minecraft:ravager", "minecraft:evoker"));
        long now = System.currentTimeMillis(), day = 86_400_000L;
        List<CineNetwork.BossBoard> bosses = new ArrayList<>();
        List<BoardFeed.Event> feed = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            int tier = Math.max(1, BossRoster.tier(id) < 1 ? 1 + i % 5 : BossRoster.tier(id));
            boolean killed = i < (ids.size() + 1) / 2;
            List<SoloBoard.Stat> rows = new ArrayList<>();
            if (killed) {
                for (int k = 0; k < 4; k++) {
                    String[] pl = PLAYERS[(i + k) % 4];
                    rows.add(new SoloBoard.Stat(pl[0], UUID.fromString(pl[1]), 3 + k, 180_000L + i * 7_000 + k * 9_000, 200_000L + i * 7_000 + k * 11_000));
                }
                rows.add(new SoloBoard.Stat(myName, me, 2, 230_000L + i * 8_000, i % 2 == 0 ? 225_000L + i * 8_000 : -1));
                feed.add(new BoardFeed.Event(BoardFeed.RECORD, rows.get(0).name(), rows.get(0).id(), id, rows.get(0).solo(), i % 3 == 0 ? PLAYERS[9][0] : "", 260_000L, now - i * day / 3));
                if (i % 2 == 1) feed.add(new BoardFeed.Event(BoardFeed.FIRST, PLAYERS[3][0], UUID.fromString(PLAYERS[3][1]), id, -1, "", -1, now - i * day / 2));
            }
            bosses.add(new CineNetwork.BossBoard(id, BossRoster.name(id), tier, killed ? 12 + i : 0, killed ? i % 3 : 0, killed ? 150_000L + i * 5000 : -1,
                    killed ? now - i * day : -1, killed ? List.of(PLAYERS[3][0]) : List.of(), killed ? now - 30 * day : -1, rows.size(), rows));
        }
        feed.sort(java.util.Comparator.comparingLong(e -> -e.at()));
        feed.add(0, new BoardFeed.Event(BoardFeed.CHAMPION, PLAYERS[0][0], UUID.fromString(PLAYERS[0][1]), "", -1, PLAYERS[9][0], -1, now - 41 * day));
        List<ItemStack> gear = List.of(new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS),
                new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.NETHERITE_SWORD), new ItemStack(Items.SHIELD));
        int[] scores = {222, 188, 141, 115, 97, 88, 61, 52, 47, 40, 38, 36, 35};
        List<CineNetwork.Standing> st = new ArrayList<>();
        for (int i = 0; i < PLAYERS.length; i++)
            st.add(new CineNetwork.Standing(PLAYERS[i][0], UUID.fromString(PLAYERS[i][1]), i + 1, scores[i], 37 - i * 2, 577 - i * 30, 61 - i * 3, 45 - i * 3,
                    4, 30 - i, new int[]{1, 6, 5, 4, 3, 2}, i == 0 ? gear : List.of()));
        st.add(new CineNetwork.Standing(myName, me, 14, 31, 4, 96, 11, 2, 1, 9, new int[]{0, 3, 2, 1, 0, 0}, List.of()));
        return new CineNetwork.BoardData(st, bosses, feed);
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
