package com.groid.cinematics.added.infinitygolem.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** GROID: the scoreboard-team copy that MCreator inlined into the Golem's attack procedures (a spawned blast joins its owner's team). */
final class IGTeams {
    private IGTeams() {}

    private static String scoreName(Entity e) {
        return e instanceof Player p ? p.getGameProfile().getName() : e.getStringUUID();
    }

    private static String teamName(Entity owner) {
        if (!(owner instanceof LivingEntity le)) return "";
        PlayerTeam team = le.level().getScoreboard().getPlayersTeam(scoreName(le));
        return team != null ? team.getName() : "";
    }

    /** Puts {@code spawned} on the same scoreboard team as {@code owner}, if the owner has one. */
    static void copyTeam(Entity owner, Entity spawned) {
        String name = teamName(owner);
        if (name.isEmpty()) return;
        Scoreboard sb = spawned.level().getScoreboard();
        PlayerTeam pt = sb.getPlayerTeam(name);
        if (pt != null) sb.addPlayerToTeam(scoreName(spawned), pt);
    }
}
