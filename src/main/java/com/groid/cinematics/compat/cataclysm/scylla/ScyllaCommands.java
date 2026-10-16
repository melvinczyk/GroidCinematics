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
 * {@code /groid boss scylla wake|tide|deep|death}: the nearest Scylla (within 64 blocks) woken, put to a phase change, or killed, for testing.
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
                .then(Commands.literal("acropolis").executes(ctx -> acropolis(ctx.getSource(), false))
                        .then(Commands.literal("wet").executes(ctx -> acropolis(ctx.getSource(), true))))
                .then(Commands.literal("lab").executes(ctx -> lab(ctx.getSource())))
                .then(Commands.literal("find").executes(ctx -> find(ctx.getSource())))
                .then(Commands.literal("seek").executes(ctx -> seek(ctx.getSource())))
                .then(Commands.literal("poke").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    return run(ctx.getSource(), m -> m.interact(p, InteractionHand.MAIN_HAND));
                }))
                .then(Commands.literal("respawner").executes(ctx -> respawner(ctx.getSource())))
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

    /** Dev: the Acropolis built where the player stands (with {@code wet}, the sea filled in round it). */
    private static int acropolis(CommandSourceStack src, boolean wet) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition();
        src.getServer().getCommands().performPrefixedCommand(src, "place structure cataclysm:acropolis " + at.getX() + " " + at.getY() + " " + at.getZ());
        var pos = p.position();
        var m = level.getEntitiesOfClass(Scylla_Entity.class, new AABB(pos, pos).inflate(200)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) {
            src.sendFailure(Component.literal("No Scylla in the Acropolis built at " + at.toShortString()));
            return 0;
        }
        BlockPos sp = m.blockPosition();
        // an ocean-floor structure: wet is the hall full of sea (what the structure left as air filled in), dry its own air
        if (wet) flood(level, sp);
        src.sendSuccess(() -> Component.literal("Scylla at " + sp.toShortString() + " act " + m.getAct() + " state " + m.getAttackState()), false);
        return 1;
    }

    /** Dev: sea in every air block round {@code c} (80 blocks each way, 30 below, 70 above). */
    private static void flood(ServerLevel level, BlockPos c) {
        var water = Blocks.WATER.defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-80, -30, -80), c.offset(80, 70, 80))) {
            if (level.getBlockState(q).isAir()) level.setBlock(q, water, 2 | 16);
        }
    }

    /** Dev: the pose lab: the nearest Scylla woken without a scene, held in idle, with an endless scene on her that reads run/lab/lab.json. */
    private static int lab(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        var pos = p.position();
        var m = level.getEntitiesOfClass(Scylla_Entity.class, new AABB(pos, pos).inflate(300)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) {
            src.sendFailure(Component.literal("No Scylla near " + p.blockPosition().toShortString()));
            return 0;
        }
        m.setAct(true);
        m.setAttackState(0);
        m.setNoAi(true);
        m.setInvulnerable(true);
        float yaw = (float) (Math.toDegrees(Math.atan2(pos.z - m.getZ(), pos.x - m.getX())) - 90);
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
        var scene = com.groid.cinematics.cinema.scene.SceneManager.start(level, ScyllaBeats.LAB, m.position(), yaw, 24000 * 4, (s, t) -> {}, null);
        scene.setSubject(m);
        return 1;
    }

    /** Dev (a real, generated world): teleports the player to the nearest Acropolis the world generates. */
    private static int find(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, new net.minecraft.resources.ResourceLocation("cataclysm", "acropolis"));
        var holder = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getHolder(key).orElse(null);
        if (holder == null) {
            src.sendFailure(Component.literal("No such structure"));
            return 0;
        }
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, net.minecraft.core.HolderSet.direct(holder), p.blockPosition(), 100, false);
        if (found == null) {
            src.sendFailure(Component.literal("No Acropolis within 100 chunks"));
            return 0;
        }
        BlockPos at = found.getFirst();
        src.sendSuccess(() -> Component.literal("Acropolis at " + at.toShortString()), false);
        p.teleportTo(level, at.getX() + 0.5, 120, at.getZ() + 0.5, 0F, 0F);
        return 1;
    }

    /** Dev: the player put before the nearest sleeping Scylla (200 blocks), with what the world is like round her. */
    private static int seek(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        var pos = p.position();
        var m = level.getEntitiesOfClass(Scylla_Entity.class, new AABB(pos, pos).inflate(300)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) {
            src.sendFailure(Component.literal("No Scylla near " + p.blockPosition().toShortString()));
            return 0;
        }
        BlockPos sp = m.blockPosition();
        boolean water = level.getFluidState(sp.above(2)).isSource() || level.getFluidState(sp.above(3)).isSource();
        int depth = 0;
        while (depth < 120 && level.getFluidState(sp.above(depth)).isSource()) depth++;
        final int d = depth;
        src.sendSuccess(() -> Component.literal("Scylla at " + sp.toShortString() + " act " + m.getAct() + " state " + m.getAttackState() + " water above " + water + " depth " + d), false);
        p.teleportTo(level, sp.getX() + 0.5, sp.getY() + 3, sp.getZ() + 14.5, 180F, 5F);
        return 1;
    }

    /** Dev: a Boss Respawner with Scylla and her Storm Eye, lit, 6 blocks ahead of the player. */
    private static int respawner(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition().relative(p.getDirection(), 6);
        level.setBlock(at, ModBlocks.BOSS_RESPAWNER.get().defaultBlockState(), 3);
        if (level.getBlockEntity(at) instanceof Boss_Respawn_Spawner_Block_Entity be) {
            be.setEntityId(ModEntities.SCYLLA.get());
            be.setItem(0, ModItems.STORM_EYE.get().getDefaultInstance());
            be.onHit(level);
            return 1;
        }
        src.sendFailure(Component.literal("No respawner block entity at " + at.toShortString()));
        return 0;
    }
}
