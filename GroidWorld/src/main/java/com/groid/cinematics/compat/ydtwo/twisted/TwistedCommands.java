package com.groid.cinematics.compat.ydtwo.twisted;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.Locale;

/**
 * {@code /groid twisted wake|combo|move <pounce|rampage|shriek|quake|lash|barrage|pull>}: the nearest Twisted Warden (within 96 blocks)
 * woken (the intro scene, on the nearest player), or made to run a combo or one of our moves now, for testing.
 */
public final class TwistedCommands {
    private TwistedCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        var move = Commands.literal("move");
        for (TwistedFight.Move mv : TwistedFight.Move.values()) {
            move.then(Commands.literal(mv.name().toLowerCase(Locale.ROOT)).executes(ctx -> {
                var m = nearest(ctx.getSource());
                if (m == null) return 0;
                TwistedFight.start(ctx.getSource().getLevel(), m, mv, ctx.getSource().getLevel().getGameTime());
                return 1;
            }));
        }
        root.then(Commands.literal("twisted")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    Player p = ctx.getSource().getPlayer();
                    if (p == null) p = ctx.getSource().getLevel().getNearestPlayer(m, 96);
                    if (p == null) {
                        ctx.getSource().sendFailure(Component.literal("No player to wake it."));
                        return 0;
                    }
                    TwistedDirector.wake(ctx.getSource().getLevel(), m, p);
                    return 1;
                }))
                .then(Commands.literal("combo").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    TwistedFight.combo(ctx.getSource().getLevel(), m, ctx.getSource().getLevel().getGameTime());
                    return 1;
                }))
                .then(move));
    }

    private static TwistedWardenEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(TwistedWardenEntity.class, new AABB(pos, pos).inflate(96)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Twisted Warden within 96 blocks."));
        return m;
    }
}
