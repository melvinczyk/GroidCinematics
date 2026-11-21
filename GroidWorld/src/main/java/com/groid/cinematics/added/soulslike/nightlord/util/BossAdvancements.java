package com.groid.cinematics.added.soulslike.nightlord.util;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class BossAdvancements {
    private static final double RADIUS = 75.0;

    private BossAdvancements() {
    }

    public static void grant(Entity boss, String advancement, String criterion) {
        Level level = boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        Advancement holder = level2.getServer().getAdvancements().getAdvancement(new ResourceLocation("groidcinematics", "soulslike/" + advancement));
        if (holder == null) {
            return;
        }
        for (ServerPlayer player : level2.players()) {
            if (player.isCreative() || player.isSpectator() || (double)player.distanceTo(boss) > 75.0) continue;
            player.getAdvancements().award(holder, criterion);
        }
    }
}

