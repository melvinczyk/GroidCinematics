package com.groid.cinematics.compat.cataclysm.monstrosity;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.NewNetherite_Monstrosity.Netherite_Monstrosity_Entity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groid boss monstrosity wake|death}: the nearest Netherite Monstrosity (within 64 blocks) woken, or killed, for testing. */
public final class MonstrosityCommands {
    private MonstrosityCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("monstrosity")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    MonstrosityDirector.wake(m);
                    return 1;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.kill();
                    return 1;
                })));
    }

    private static Netherite_Monstrosity_Entity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(Netherite_Monstrosity_Entity.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Netherite Monstrosity within 64 blocks."));
        return m;
    }
}
