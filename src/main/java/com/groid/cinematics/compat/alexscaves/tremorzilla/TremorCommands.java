package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid tremor spawn|wake|ultra|death|move <tail|stomp|rush|grab|beam|snap|cross|roar|swipe|quake|rake|volley>|hp <percent>}: one risen near you as a natural spawn would; the nearest boss
 * Tremorzilla (within 160 blocks) made to rise again, pushed into Ultra, or killed, for testing.
 */
public final class TremorCommands {
    private TremorCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("tremor")
                .then(Commands.literal("spawn").executes(ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    if (TremorSpawner.spawnNear(ctx.getSource().getLevel(), p, p.getRandom()) == null) {
                        ctx.getSource().sendFailure(Component.literal("No place for a Tremorzilla found."));
                        return 0;
                    }
                    return 1;
                }))
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    TremorBoss.startWake(ctx.getSource().getLevel(), m);
                    return 1;
                }))
                .then(Commands.literal("ultra").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    TremorBoss.startUltra(ctx.getSource().getLevel(), m);
                    return 1;
                }))
                .then(Commands.literal("move").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    return TremorAttacks.force(m, com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")) ? 1 : 0;
                })))
                .then(Commands.literal("topple").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    return m != null && com.groid.cinematics.core.titan.Titans.forceTopple(m) ? 1 : 0;
                }))
                .then(Commands.literal("walkto").then(Commands.argument("x", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg()).then(Commands.argument("z", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg()).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.getPersistentData().putDouble("GroidTzWalkTo", com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "x"));
                    m.getPersistentData().putDouble("GroidTzWalkToZ", com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "z"));
                    return 1;
                }))))
                .then(Commands.literal("hp").then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setHealth(m.getMaxHealth() * com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "percent") / 100F);
                    return 1;
                })))
                .then(Commands.literal("death").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.kill();
                    return 1;
                })));
    }

    private static TremorzillaEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(TremorzillaEntity.class, new AABB(pos, pos).inflate(160), TremorBoss::isBoss).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No boss Tremorzilla within 160 blocks."));
        return m;
    }
}
