package com.groid.cinematics.compat.eeeab.nameless;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.Locale;

/**
 * {@code /groid nameless wake|madness|combo|move <fan|rupture|lunge|leap|sweep|edges|storm|sky>}: the nearest Nameless Guardian (within
 * 64 blocks) woken (the scene), driven mad (its first madness plays, then its own roar makes it powered), or made to run a combo or one
 * of our moves now, for testing. Its death scene plays when it dies ({@code /kill} it).
 */
public final class NamelessCommands {
    private NamelessCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        var move = Commands.literal("move");
        for (NamelessFight.Move mv : NamelessFight.Move.values()) {
            move.then(Commands.literal(mv.name().toLowerCase(Locale.ROOT)).executes(ctx -> {
                var m = nearest(ctx.getSource());
                if (m == null) return 0;
                NamelessFight.start(ctx.getSource().getLevel(), m, mv, ctx.getSource().getLevel().getGameTime());
                return 1;
            }));
        }
        root.then(Commands.literal("nameless")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    NamelessDirector.wake(ctx.getSource().getLevel(), m);
                    return 1;
                }))
                .then(Commands.literal("madness").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    NamelessDirector.madness(ctx.getSource().getLevel(), m);
                    return 1;
                }))
                .then(Commands.literal("combo").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    NamelessFight.combo(ctx.getSource().getLevel(), m, ctx.getSource().getLevel().getGameTime());
                    return 1;
                }))
                .then(move));
    }

    private static EntityNamelessGuardian nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(EntityNamelessGuardian.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Nameless Guardian within 64 blocks."));
        return m;
    }
}
