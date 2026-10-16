package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /groid boss hunt mark <n> | watcher | pursuer | alpha | lance | drone | veil | status}: dev and testing. */
public final class HuntCommands {
    private HuntCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("hunt")
                .then(Commands.literal("mark").then(Commands.argument("n", IntegerArgumentType.integer(0, Mark.MAX)).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    Mark.set(p, IntegerArgumentType.getInteger(ctx, "n"));
                    if (Mark.get(p) > 0) Pursuers.arm(p, p.serverLevel(), Mark.get(p));
                    return say(ctx.getSource(), "Mark " + Mark.get(p));
                })))
                .then(Commands.literal("watcher").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Watchers.spawn(p.serverLevel(), p, 12, 20) != null ? "A Watcher drifts in." : "No room for a Watcher.");
                }))
                .then(Commands.literal("pursuer").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Pursuers.spawn(p.serverLevel(), p, false) != null ? "A Pursuer opens a rift." : "No floor for a Pursuer.");
                }))
                .then(Commands.literal("alpha").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Pursuers.spawn(p.serverLevel(), p, true) != null ? "The Alpha comes." : "No floor for the Alpha.");
                }))
                .then(Commands.literal("lance").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), HuntEntities.spawn(p.serverLevel(), p, HuntEntities.LANCE, 18, 26, false) != null ? "A Sky Lance rises." : "No floor for a Sky Lance (or GeckoLib is missing).");
                }))
                .then(Commands.literal("drone").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), HuntEntities.spawn(p.serverLevel(), p, HuntEntities.DRONE, 8, 12, true) != null ? "A Seeker Drone arrives." : "No room for a Seeker Drone (or GeckoLib is missing).");
                }))
                .then(Commands.literal("veil").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    Mark.veil(p, p.level().getGameTime() + 20 * 60);
                    return say(ctx.getSource(), "Veiled for a minute.");
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), "Mark " + Mark.get(p) + (Mark.veiled(p, p.level().getGameTime()) ? ", veiled" : ""));
                })));
    }

    private static int say(CommandSourceStack src, String text) {
        src.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
