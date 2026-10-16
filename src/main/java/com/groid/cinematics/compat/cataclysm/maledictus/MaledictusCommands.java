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
 * {@code /groid boss maledictus rise|death}: {@code rise} puts a Cursed Tombstone 8 blocks ahead of you (facing you) and lights
 * it, the real summon; {@code death} kills the nearest Maledictus within 64 blocks.
 */
public final class MaledictusCommands {
    private MaledictusCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("maledictus")
                .then(Commands.literal("rise").executes(ctx -> rise(ctx.getSource())))
                .then(Commands.literal("prison").executes(ctx -> prison(ctx.getSource())))
                .then(Commands.literal("respawner").executes(ctx -> respawner(ctx.getSource())))
                .then(Commands.literal("relight").executes(ctx -> relight(ctx.getSource())))
                .then(Commands.literal("pose").then(Commands.argument("ticks", com.mojang.brigadier.arguments.IntegerArgumentType.integer(10, 6000))
                        .executes(ctx -> pose(ctx.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "ticks")))))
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

    /**
     * Dev: builds the Frosted Prison (his own arena) where you stand, finds its Cursed Tombstone, puts you in front of it and
     * lights it: the real Rising, in the real place.
     */
    private static int prison(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var level = p.serverLevel();
        BlockPos at = p.blockPosition();
        src.getServer().getCommands().performPrefixedCommand(src, "place structure cataclysm:frosted_prison " + at.getX() + " " + at.getY() + " " + at.getZ());
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-100, -140, -100), at.offset(100, 30, 100))) {
            if (level.getBlockState(q).getBlock() instanceof Cursed_Tombstone_Block && (best == null || q.distSqr(at) < best.distSqr(at))) best = q.immutable();
        }
        if (best == null) {
            src.sendFailure(Component.literal("No Cursed Tombstone in the prison built at " + at.toShortString()));
            return 0;
        }
        var state = level.getBlockState(best);
        Direction face = state.getValue(Cursed_Tombstone_Block.FACING);
        BlockPos stand = best.relative(face, 8);
        // the nearest open spot in front of the stone
        for (int i = 8; i >= 3; i--) {
            BlockPos c = best.relative(face, i);
            if (level.getBlockState(c).isAir() && level.getBlockState(c.above()).isAir()) {
                stand = c;
                break;
            }
        }
        p.teleportTo(level, stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, face.toYRot(), 5F);
        final BlockPos found = best;
        src.sendSuccess(() -> Component.literal("Tombstone at " + found.toShortString()), false);
        MaledictusDirector.light(level, found);
        return 1;
    }

    /**
     * Dev: holds the nearest Maledictus (no AI, unhurt) and starts the preview scene on him: his performance, played fast,
     * from a fixed camera ({@code MaledictusPreview}).
     */
    private static int pose(CommandSourceStack src, int ticks) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(Maledictus_Entity.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) {
            src.sendFailure(Component.literal("No Maledictus within 64 blocks."));
            return 0;
        }
        m.setNoAi(true);
        m.setInvulnerable(true);
        var scene = com.groid.cinematics.cinema.scene.SceneManager.start(src.getLevel(), "maledictus_pose", m.position(), m.getYRot(), ticks, null, null);
        scene.setSubject(m);
        return 1;
    }

    /**
     * Dev: Cataclysm's Boss Respawner (the block that re-summons a boss, here Maledictus) 8 blocks ahead of you, lit: it spawns
     * him about a second later, in the world with no tombstone ({@code MaledictusDirector#startShort}).
     */
    private static int respawner(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var level = p.serverLevel();
        BlockPos at = p.blockPosition().relative(p.getDirection(), 8), tomb = null;
        // where the stone stands (or stood: he leaves a new one when he dies), if there is one near
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-40, -20, -40), p.blockPosition().offset(40, 20, 40))) {
            if (level.getBlockState(q).getBlock() instanceof Cursed_Tombstone_Block && (tomb == null || q.distSqr(p.blockPosition()) < tomb.distSqr(p.blockPosition()))) tomb = q.immutable();
        }
        if (tomb != null) at = tomb;
        else for (int i = 0; i < 6 && level.getBlockState(at).isAir() && level.getBlockState(at.below()).isAir(); i++) at = at.below();
        src.getServer().getCommands().performPrefixedCommand(src, "setblock " + at.getX() + " " + at.getY() + " " + at.getZ()
                + " cataclysm:boss_respawner[lit=true]{EntityType:\"cataclysm:maledictus\"}");
        return 1;
    }

    /** Dev: the nearest Cursed Tombstone within 40 blocks (the one he leaves behind when he dies) powered and lit again: the Rising again. */
    private static int relight(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var level = p.serverLevel();
        BlockPos at = p.blockPosition(), best = null;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-40, -20, -40), at.offset(40, 20, 40))) {
            if (level.getBlockState(q).getBlock() instanceof Cursed_Tombstone_Block && (best == null || q.distSqr(at) < best.distSqr(at))) best = q.immutable();
        }
        if (best == null) {
            src.sendFailure(Component.literal("No Cursed Tombstone within 40 blocks."));
            return 0;
        }
        MaledictusDirector.light(level, best);
        return 1;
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
