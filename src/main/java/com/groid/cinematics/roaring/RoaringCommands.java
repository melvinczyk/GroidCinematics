package com.groid.cinematics.roaring;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groidcine roaring aura|death}: the nearest Knight (within 64 blocks) put through Aura again, or killed. */
public final class RoaringCommands {
    private RoaringCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("roaring")
                .then(Commands.literal("aura").executes(ctx -> {
                    var k = nearest(ctx.getSource());
                    return k != null && RoaringDirector.aura(k, ctx.getSource().getPlayer()) ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var k = nearest(ctx.getSource());
                    if (k == null) return 0;
                    k.kill();
                    return 1;
                })));
    }

    private static RoaringKnightEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var k = src.getLevel().getEntitiesOfClass(RoaringKnightEntity.class, new AABB(pos, pos).inflate(64)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (k == null) src.sendFailure(Component.literal("No Roaring Knight within 64 blocks."));
        return k;
    }
}
