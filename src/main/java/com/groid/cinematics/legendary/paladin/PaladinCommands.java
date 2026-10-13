package com.groid.cinematics.legendary.paladin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;

/** {@code /groidcine paladin wake|short|phase|death|quiet on|off}: his scenes on the nearest Paladin (dev). */
public final class PaladinCommands {
    private PaladinCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("paladin")
                .then(Commands.literal("wake").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && PaladinDirector.wake(e) ? 1 : 0;
                }))
                .then(Commands.literal("short").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && PaladinDirector.wakeShort(e) ? 1 : 0;
                }))
                .then(Commands.literal("phase").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && PaladinDirector.phase(e) ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var src = ctx.getSource();
                    var e = nearest(src);
                    if (e == null) return 0;
                    e.hurt(src.getEntity().damageSources().generic(), Float.MAX_VALUE);
                    return 1;
                }))
                .then(Commands.literal("quiet").then(Commands.literal("on").executes(ctx -> {
                    PaladinDirector.quiet = true;
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] paladin director quiet"), false);
                    return 1;
                })).then(Commands.literal("off").executes(ctx -> {
                    PaladinDirector.quiet = false;
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] paladin director live"), false);
                    return 1;
                }))));
    }

    private static PossessedPaladinEntity nearest(CommandSourceStack src) {
        if (src.getPlayer() == null) return null;
        var p = src.getPlayer();
        var pos = p.position();
        return p.level().getEntitiesOfClass(PossessedPaladinEntity.class, new AABB(pos, pos).inflate(64)).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
    }

    /** Dev: the scene's subject looked for in a box (used by scripts and by hand). */
    static PossessedPaladinEntity in(AABB box, net.minecraft.world.level.Level level) {
        return level.getEntitiesOfClass(PossessedPaladinEntity.class, box).stream().findFirst().orElse(null);
    }
}
