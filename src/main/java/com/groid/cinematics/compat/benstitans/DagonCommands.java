package com.groid.cinematics.compat.benstitans;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/** {@code /groid dagon spawn|awake <on|off>|hp <percent>|move <rake|erupt|hunt>|topple|kill}: one risen near you (any floor), the sleeper's flag, and the nearest one hurt or killed, for testing. */
public final class DagonCommands {
    private DagonCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("dagon")
                .then(Commands.literal("spawn").executes(ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    if (DagonSpawner.spawnNear(ctx.getSource().getLevel(), p, p.getRandom(), false) == null) {
                        ctx.getSource().sendFailure(Component.literal("No place for Dagonzilla found (is Ben's Titans installed?)."));
                        return 0;
                    }
                    return 1;
                }))
                .then(Commands.literal("awake").then(Commands.argument("on", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(ctx -> {
                    DagonAwake.set(ctx.getSource().getLevel(), com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx, "on"));
                    return 1;
                })))
                .then(Commands.literal("hp").then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setHealth(m.getMaxHealth() * com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "percent") / 100F);
                    return 1;
                })))
                .then(Commands.literal("move").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    return m != null && DagonAttacks.force(m, com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")) ? 1 : 0;
                })))
                .then(Commands.literal("topple").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    return m != null && com.groid.cinematics.core.titan.Titans.forceTopple(m) ? 1 : 0;
                }))
                .then(Commands.literal("kill").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.kill();
                    return 1;
                })));
    }

    private static LivingEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(400), DagonBoss::isDagon).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Dagonzilla within 400 blocks."));
        return m;
    }
}
