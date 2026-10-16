package com.groid.cinematics.compat.cataclysm.leviathan;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid boss leviathan wake|death}: {@code wake} makes the Awakening at the Altar of Abyss within 16 blocks (or puts one
 * where you stand) with the sacrifice laid on it, the real summon; {@code death} kills the nearest Leviathan within 96 blocks.
 */
public final class LeviathanCommands {
    private LeviathanCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("leviathan")
                .then(Commands.literal("anim").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var m = ctx.getSource().getLevel().getEntitiesOfClass(The_Leviathan_Entity.class, new AABB(pos, pos).inflate(96)).stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
                    if (m == null) return 0;
                    var a = LeviathanDirector.animation(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name"));
                    if (a == null) return 0;
                    com.github.L_Ender.lionfishapi.server.animation.AnimationHandler.INSTANCE.sendAnimationMessage(m, a);
                    return 1;
                })))
                .then(Commands.literal("clear").executes(ctx -> {
                    // dev: every Leviathan within 300 blocks removed outright (a kill would start its death scene)
                    var pos = ctx.getSource().getPosition();
                    var all = ctx.getSource().getLevel().getEntitiesOfClass(The_Leviathan_Entity.class, new AABB(pos, pos).inflate(300));
                    all.forEach(net.minecraft.world.entity.Entity::discard);
                    return all.size();
                }))
                .then(Commands.literal("wake").executes(ctx -> wake(ctx.getSource())))
                .then(Commands.literal("phase2").executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var m = ctx.getSource().getLevel().getEntitiesOfClass(The_Leviathan_Entity.class, new AABB(pos, pos).inflate(96)).stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
                    if (m == null) return 0;
                    com.github.L_Ender.lionfishapi.server.animation.AnimationHandler.INSTANCE.sendAnimationMessage(m, The_Leviathan_Entity.LEVIATHAN_PHASE2);
                    return 1;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var m = ctx.getSource().getLevel().getEntitiesOfClass(The_Leviathan_Entity.class, new AABB(pos, pos).inflate(96)).stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
                    if (m == null) {
                        ctx.getSource().sendFailure(Component.literal("No Leviathan within 96 blocks."));
                        return 0;
                    }
                    m.kill();
                    return 1;
                })));
    }

    private static int wake(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var level = p.serverLevel();
        BlockPos at = null;
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-16, -16, -16), p.blockPosition().offset(16, 16, 16))) {
            if (level.getBlockState(q).is(ModBlocks.ALTAR_OF_ABYSS.get()) && (at == null || q.distSqr(p.blockPosition()) < at.distSqr(p.blockPosition()))) at = q.immutable();
        }
        if (at == null) {
            at = p.blockPosition().relative(p.getDirection(), 8);
            level.setBlock(at, ModBlocks.ALTAR_OF_ABYSS.get().defaultBlockState(), 3);
        }
        LeviathanDirector.begin(level, at, p);
        return 1;
    }
}
