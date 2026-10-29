package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /groid hunt mark <n> | watcher | pursuer | alpha | laser | leave | lance | drone | veil | gate open|shut | end | status}: dev and testing. */
public final class HuntCommands {
    private HuntCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("hunt")
                .then(Commands.literal("mark").then(Commands.argument("n", IntegerArgumentType.integer(0, Mark.MAX)).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    Mark.set(p, IntegerArgumentType.getInteger(ctx, "n"));
                    if (Mark.hunted(p)) Pursuers.due(p, 5);
                    return say(ctx.getSource(), "Mark " + Mark.get(p));
                })))
                .then(Commands.literal("watcher").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Watchers.spawn(p.serverLevel(), p, 12, 20) != null ? "A Watcher drifts in." : "No room for a Watcher.");
                }))
                .then(Commands.literal("pursuer").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Pursuers.spawn(p.serverLevel(), p, false, 18, 26) != null ? "A Pursuer opens a rift." : "No floor for a Pursuer.");
                }))
                .then(Commands.literal("alpha").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return say(ctx.getSource(), Pursuers.spawn(p.serverLevel(), p, true, 18, 26) != null ? "The Alpha comes." : "No floor for the Alpha.");
                }))
                .then(Commands.literal("laser").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var m = Pursuers.hunter(p.getServer(), p);
                    boolean alpha = m != null && m.getPersistentData().getBoolean(Pursuers.ALPHA);
                    if (alpha) AlphaLaser.soon(m);
                    return say(ctx.getSource(), alpha ? "The Alpha's eyes turn on you." : "No Alpha hunts you.");
                }))
                .then(Commands.literal("leave").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var m = Pursuers.hunter(p.getServer(), p);
                    if (m != null) Pursuers.leave(m);
                    return say(ctx.getSource(), m != null ? "It goes." : "Nothing hunts you.");
                }))
                .then(Commands.literal("gate")
                        .then(Commands.literal("open").executes(ctx -> {
                            HuntState.set(ctx.getSource().getServer(), true);
                            return say(ctx.getSource(), "The gate is open: the Hunt is on.");
                        }))
                        .then(Commands.literal("shut").executes(ctx -> {
                            HuntState.set(ctx.getSource().getServer(), false);
                            return say(ctx.getSource(), "The gate is shut (it opens again if this world's Dragon has ever died).");
                        })))
                .then(Commands.literal("end").executes(ctx -> {
                    HuntState.end(ctx.getSource().getServer());
                    Pursuers.endAll(ctx.getSource().getServer());
                    return say(ctx.getSource(), "The Obliterator is dead (as far as the Hunt knows): it is over.");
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
                    var m = Pursuers.hunter(p.getServer(), p);
                    return say(ctx.getSource(), "Mark " + Mark.get(p) + (Mark.veiled(p, p.level().getGameTime()) ? ", veiled" : "")
                            + (HuntState.over(p.getServer()) ? ", the Hunt is over" : HuntState.on(p.getServer()) ? ", the Hunt is on" : ", the gate is shut")
                            + (m == null ? "" : ", hunted by " + (Pursuers.isAlpha(m) ? "the Alpha" : "a Pursuer") + " " + (int) m.distanceTo(p) + " blocks off" + (m.level() != p.level() ? " (in another world)" : "")));
                })));
    }

    private static int say(CommandSourceStack src, String text) {
        src.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
