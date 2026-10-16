package com.groid.cinematics.compat.eeeab.immortal;

import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groid boss immortal wake|stage|death}: the nearest Immortal (within 64 blocks) woken, pushed to stage two, or killed, for testing. */
public final class ImmortalCommands {
    private ImmortalCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("immortal")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setActive(false);
                    m.playAnimation(EntityImmortalBoss.SPAWN_ANIMATION);
                    return 1;
                }))
                .then(Commands.literal("stage").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.playAnimation(EntityImmortalBoss.SWITCH_STAGE_ANIMATION);
                    return 1;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.kill();
                    return 1;
                })));
    }

    private static EntityImmortalBoss nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(EntityImmortalBoss.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Immortal within 64 blocks."));
        return m;
    }
}
