package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groid boss lux wake|rage|death}: the nearest Luxtructosaurus (within 96 blocks) summoned (re-risen), made to roar, or killed, for testing. */
public final class LuxCommands {
    private LuxCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("lux")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setInvisible(true);
                    m.setAnimation(LuxtructosaurusEntity.ANIMATION_SUMMON);
                    m.setAnimationTick(0);
                    return 1;
                }))
                .then(Commands.literal("rage").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setAnimation(LuxtructosaurusEntity.ANIMATION_ROAR);
                    m.setAnimationTick(0);
                    return 1;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.kill();
                    return 1;
                })));
    }

    private static LuxtructosaurusEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(LuxtructosaurusEntity.class, new AABB(pos, pos).inflate(96)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Luxtructosaurus within 96 blocks."));
        return m;
    }
}
