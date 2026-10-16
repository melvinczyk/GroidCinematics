package com.groid.cinematics.compat.cataclysm.harbinger;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groid boss harbinger boot|death}: the nearest Harbinger (within 64 blocks), booted as if a star had been offered, or killed. */
public final class HarbingerCommands {
    private HarbingerCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("harbinger")
                .then(Commands.literal("boot").executes(ctx -> {
                    var h = nearest(ctx.getSource());
                    if (h == null) return 0;
                    return HarbingerDirector.boot(h, ctx.getSource().getPlayer(), true) ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var h = nearest(ctx.getSource());
                    if (h == null) return 0;
                    h.kill();
                    return 1;
                })));
    }

    private static The_Harbinger_Entity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var h = src.getLevel().getEntitiesOfClass(The_Harbinger_Entity.class, new AABB(pos, pos).inflate(64)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (h == null) src.sendFailure(Component.literal("No Harbinger within 64 blocks."));
        return h;
    }
}
