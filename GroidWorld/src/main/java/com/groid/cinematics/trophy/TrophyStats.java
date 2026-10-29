package com.groid.cinematics.trophy;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** A trophy's right-click: every player's record against its boss (kills, fastest fight, solo), from the pack's fight log and kill ledger. */
public final class TrophyStats {
    private static final int MAX = 12;

    private TrophyStats() {}

    public static void send(ServerPlayer p, ResourceLocation boss) {
        if (com.groid.cinematics.boss.BossRoster.tier(boss.toString()) < 1) return;
        List<SoloBoard.Stat> all = SoloBoard.stats(p.server, boss.toString());
        CineNetwork.send(p, new CineNetwork.BossStats(boss.toString(), all.size(), all.subList(0, Math.min(MAX, all.size()))));
    }
}
