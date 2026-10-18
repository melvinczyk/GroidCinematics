package com.groid.cinematics.compat.roaring;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid roaring unseal|death|health <percent>|anim <name>|quiet on|off}: the Unsealing at the player's feet (the mod's own intro
 * entity, as the Dark World makes it), the nearest Knight killed, its animation set (dev), the director silenced (dev).
 */
public final class RoaringCommands {
    private RoaringCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("roaring")
                .then(Commands.literal("unseal").executes(ctx -> {
                    var src = ctx.getSource();
                    var at = src.getPosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, src.getRotation().y).scale(10));
                    return RoaringDirector.summonIntro(src.getLevel(), at, src.getRotation().y + 180F) ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var k = nearest(ctx.getSource());
                    if (k == null) return 0;
                    k.kill();
                    return 1;
                }))
                .then(Commands.literal("anim").then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                    var k = nearest(ctx.getSource());
                    if (k == null) return 0;
                    String n = StringArgumentType.getString(ctx, "name");
                    k.setAnimation(n.startsWith("animation.") ? n : "animation.roaring_knight." + n);
                    return 1;
                })))
                .then(Commands.literal("health").then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                    var k = nearest(ctx.getSource());
                    if (k == null) return 0;
                    k.setHealth(k.getMaxHealth() * com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "percent") / 100F);
                    return 1;
                })))
                .then(Commands.literal("quiet")
                        .then(Commands.literal("on").executes(ctx -> {
                            RoaringDirector.quiet = true;
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(ctx -> {
                            RoaringDirector.quiet = false;
                            return 1;
                        }))));
    }

    private static RoaringKnightEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var k = src.getLevel().getEntitiesOfClass(RoaringKnightEntity.class, new AABB(pos, pos).inflate(64)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (k == null) src.sendFailure(Component.literal("No Roaring Knight within 64 blocks."));
        return k;
    }
}
