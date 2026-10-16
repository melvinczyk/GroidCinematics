package com.groid.cinematics.compat.hadean;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

import java.util.Comparator;

/** {@code /groid boss hadean wake|death|quiet on|off}: the Last Oath on the nearest Enforcer, its end by a killing blow, the director silenced (dev). */
public final class HadeanCommands {
    private HadeanCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("hadean")
                .then(Commands.literal("wake").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && HadeanDirector.wake(e) ? 1 : 0;
                }))
                .then(Commands.literal("look").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && HadeanDirector.look(e) ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    if (e == null) return 0;
                    e.setInvulnerable(false);
                    e.setHealth(1F);
                    e.hurt(e.damageSources().genericKill(), 1000F);
                    return 1;
                }))
                .then(Commands.literal("quiet")
                        .then(Commands.literal("on").executes(ctx -> {
                            HadeanDirector.quiet = true;
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(ctx -> {
                            HadeanDirector.quiet = false;
                            return 1;
                        }))));
    }

    private static HadeanEnforcerEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var e = src.getLevel().getEntitiesOfClass(HadeanEnforcerEntity.class, new AABB(pos, pos).inflate(64)).stream().filter(x -> x.isAlive())
                .min(Comparator.comparingDouble(x -> x.distanceToSqr(pos))).orElse(null);
        if (e == null) src.sendFailure(Component.literal("No Hadean Enforcer within 64 blocks."));
        return e;
    }
}
