package com.groid.cinematics.compat.bfb.helvar;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/** {@code /groid helvar intro|fall|death|wait}: Helvar's scenes on the nearest Helvar (within 300 blocks); {@code villain}: the opening, on a Helvar of its own. */
public final class HelvarCommands {
    private HelvarCommands() {}

    @Nullable
    private static UnderworldKnightEntity nearest(CommandSourceStack src) {
        ServerLevel level = src.getLevel();
        return level.getEntitiesOfClass(UnderworldKnightEntity.class, new AABB(src.getPosition(), src.getPosition()).inflate(300)).stream()
                .min(Comparator.comparingDouble(h -> h.distanceToSqr(src.getPosition()))).orElse(null);
    }

    private static int fight(CommandSourceStack src, String move) {
        UnderworldKnightEntity h = nearest(src);
        if (h == null) {
            src.sendFailure(Component.literal("No Helvar within 300 blocks."));
            return 0;
        }
        boolean ok = move.equals("status") || HelvarFight.force(src.getLevel(), h, move, src.getEntity() instanceof net.minecraft.server.level.ServerPlayer p ? p : null);
        String state = HelvarFight.describe(src.getLevel(), h);
        com.groid.cinematics.GroidCinematics.LOG.info("[cine] Helvar fight {}: {} | {}", move, ok ? "done" : "not now", state);
        if (!move.equals("status") || !(src.getEntity() instanceof net.minecraft.server.level.ServerPlayer))      // status: the log only (it would cover the stills)
            src.sendSuccess(() -> Component.literal("Helvar fight " + move + (ok ? "" : " (no fight)") + ": " + state), false);
        return ok ? 1 : 0;
    }

    private static int run(CommandSourceStack src, String what) {
        UnderworldKnightEntity h = nearest(src);
        if (h == null) {
            src.sendFailure(Component.literal("No Helvar within 300 blocks."));
            return 0;
        }
        switch (what) {
            case "intro" -> HelvarDirector.begin(src.getLevel(), h);
            case "fall" -> HelvarDirector.fell(h);
            case "death" -> HelvarDirector.kill(h);
            case "final" -> {
                // the Echo's own death: he is already the Echo
                h.getPersistentData().putBoolean(HelvarFight.ECHO, true);
                HelvarDirector.kill(h);
            }
            case "wait" -> {
                // back on his dais, as the arena made him
                h.getEntityData().get(UnderworldKnightEntity.DATA_HOME).ifPresent(home -> {
                    float yaw = HelvarDirector.frontYaw(h);
                    h.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, yaw, 0);
                    HelvarDirector.face(h, yaw);
                });
                h.setTarget(null);
                h.getPersistentData().remove(HelvarFight.ECHO);
                if (h.getTeam() != null && HelvarFight.ECHO_TEAM.equals(h.getTeam().getName())) h.level().getScoreboard().removePlayerFromTeam(h.getStringUUID(), (net.minecraft.world.scores.PlayerTeam) h.getTeam());
                h.setBossPhase(-1);
                h.setHealth(h.getMaxHealth());
                h.getEntityData().set(UnderworldKnightEntity.DATA_TRANSFORMED, false);
                HelvarDirector.park(h, "idle", 0);
            }
            default -> {}
        }
        src.sendSuccess(() -> Component.literal("Helvar: " + what), true);
        return 1;
    }

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        LiteralArgumentBuilder<CommandSourceStack> h = Commands.literal("helvar");
        for (String w : new String[]{"intro", "fall", "death", "final", "wait"}) h.then(Commands.literal(w).executes(ctx -> run(ctx.getSource(), w)));
        // the pack's opening: its own Helvar, made for the scene and removed after (no Helvar needs to exist)
        // dev: one of his fight's moves now (start: phase 0 without the intro; second: his second life)
        var fight = Commands.literal("fight");
        for (String m : new String[]{"start", "second", "echo", "half", "open", "souls", "kept", "candles", "candlefall", "pillars", "banners", "muster", "legion", "clerk", "grab", "grasp", "sink", "phantom", "rings", "echoes", "halo", "judgement", "nova", "shockwave", "fissure", "blades", "lance", "status"})
            fight.then(Commands.literal(m).executes(ctx -> fight(ctx.getSource(), m)));
        h.then(fight);
        h.then(Commands.literal("farewell").executes(ctx -> {
            com.groid.cinematics.wisp.WispFarewell.start(ctx.getSource().getPlayerOrException());
            return 1;
        }));
        h.then(Commands.literal("villain").executes(ctx -> HelvarVillain.play(ctx.getSource())));
        // the opening once the Hadean Enforcer is dead: the same stage, and he knows
        h.then(Commands.literal("watcher").executes(ctx -> HelvarVillain.play(ctx.getSource(), HelvarBeats.WATCHER, new HelvarBeats.Watcher().end, "watcher")));
        // the opening once the Possessed Paladin is dead: his memory of the sealing, then he knows
        h.then(Commands.literal("paladin").executes(ctx -> HelvarVillain.play(ctx.getSource(), HelvarBeats.PALADIN, new HelvarBeats.Paladin().end, "paladin")));
        // the War Tableau: his whole host at war round a throne, built where the player looks, for panoramas
        h.then(Commands.literal("tableau").executes(ctx -> HelvarTableau.play(ctx.getSource()))
                .then(Commands.literal("clear").executes(ctx -> HelvarTableau.clear(ctx.getSource()))));
        // Reign of Helvar's opening titles, one part at a time where it is run (docs/bosses/HELVAR_OPENING.md)
        var opening = Commands.literal("opening");
        for (HelvarOpening.Part part : HelvarOpening.Part.values()) {
            String w = part.name().toLowerCase(java.util.Locale.ROOT);
            opening.then(Commands.literal(w).executes(ctx -> HelvarOpening.play(ctx.getSource(), part, false))
                    .then(Commands.literal("here").executes(ctx -> HelvarOpening.play(ctx.getSource(), part, true))));
        }
        h.then(opening);
        root.then(h);
    }
}
