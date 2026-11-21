package com.groid.cinematics.compat.cataclysm.maledictus;

import com.github.L_Ender.cataclysm.blocks.Cursed_Tombstone_Block;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid maledictus rise|death}: {@code rise} puts a Cursed Tombstone 8 blocks ahead of you (facing you) and lights
 * it, the real summon; {@code death} kills the nearest Maledictus within 64 blocks.
 */
public final class MaledictusCommands {
    private MaledictusCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("maledictus")
                .then(Commands.literal("rise").executes(ctx -> rise(ctx.getSource())))
                .then(Commands.literal("death").executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var m = ctx.getSource().getLevel().getEntitiesOfClass(Maledictus_Entity.class, new AABB(pos, pos).inflate(64)).stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
                    if (m == null) {
                        ctx.getSource().sendFailure(Component.literal("No Maledictus within 64 blocks."));
                        return 0;
                    }
                    m.kill();
                    return 1;
                })));
    }

    private static int rise(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var level = p.serverLevel();
        Direction face = p.getDirection().getOpposite();
        BlockPos at = p.blockPosition().relative(p.getDirection(), 8);
        // stand it on the ground
        for (int i = 0; i < 6 && level.getBlockState(at).isAir() && level.getBlockState(at.below()).isAir(); i++) at = at.below();
        level.setBlock(at, ModBlocks.CURSED_TOMBSTONE.get().defaultBlockState().setValue(Cursed_Tombstone_Block.FACING, face), 3);
        MaledictusDirector.light(level, at);
        return 1;
    }
}
