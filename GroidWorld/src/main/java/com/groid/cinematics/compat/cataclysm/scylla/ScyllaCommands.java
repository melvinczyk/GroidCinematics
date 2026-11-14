package com.groid.cinematics.compat.cataclysm.scylla;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.github.L_Ender.cataclysm.blockentities.Boss_Respawn_Spawner_Block_Entity;
import com.github.L_Ender.cataclysm.blocks.Boss_Respawn_Spawner_Block;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid scylla wake|tide|deep|death}: the nearest Scylla (within 64 blocks) woken, put to a phase change, or killed, for testing.
 * Dev: {@code acropolis} builds the Acropolis where you stand (her own structure, flooded) and puts you before the sleeping anchor;
 * {@code poke} wakes her the way a player does (a right click on the anchor); {@code respawner} sets a lit Boss Respawner (the block
 * Cataclysm leaves where she fell) a few blocks ahead, which spawns her awake.
 */
public final class ScyllaCommands {
    private ScyllaCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("scylla")
                .then(Commands.literal("wake").executes(ctx -> run(ctx.getSource(), ScyllaDirector::wake)))
                .then(Commands.literal("tide").executes(ctx -> run(ctx.getSource(), m -> {
                    m.setAttackState(ScyllaBeats.ENCHANT_1);
                    m.attackTicks = 0;
                })))
                .then(Commands.literal("deep").executes(ctx -> run(ctx.getSource(), m -> {
                    m.setAttackState(ScyllaBeats.ENCHANT_2);
                    m.attackTicks = 0;
                })))
                .then(Commands.literal("death").executes(ctx -> run(ctx.getSource(), Scylla_Entity::kill))));
    }

    private static int run(CommandSourceStack src, java.util.function.Consumer<Scylla_Entity> what) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(Scylla_Entity.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) {
            src.sendFailure(Component.literal("No Scylla within 64 blocks."));
            return 0;
        }
        what.accept(m);
        return 1;
    }

}
