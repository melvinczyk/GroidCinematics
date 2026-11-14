package com.groid.cinematics.compat.legendary.obliterator;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.AABB;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;

import java.util.Comparator;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;

/** {@code /groid obliterator state <n>|clear}: dev. */
public final class ObliteratorCommands {
    private ObliteratorCommands() {}

    /** Dev: logs the state and its clocks every 4 ticks while it changes ({@code -Pcinedebug}). */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void watch(net.minecraftforge.event.TickEvent.LevelTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || !(e.level instanceof net.minecraft.server.level.ServerLevel l) || l.getGameTime() % 4 != 0) return;
        for (var m : l.getEntities(net.miauczel.legendary_monsters.entity.ModEntities.THE_OBLITERATOR.get(), x -> true)) {
            com.groid.cinematics.GroidCinematics.LOG.info("[obl] t={} state={} ticks={} death={} hp={}", l.getGameTime(), m.getAttackState(), m.attackTicks, m.deathTime, m.getHealth());
        }
    }

    static TheObliteratorEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        return src.getLevel().getEntitiesOfClass(TheObliteratorEntity.class, new AABB(pos, pos).inflate(96)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
    }

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("obliterator")
                .then(Commands.literal("wake").executes(ctx -> wake(ctx.getSource())))
                .then(Commands.literal("p2").executes(ctx -> phase(ctx.getSource(), 2)))
                .then(Commands.literal("p3").executes(ctx -> phase(ctx.getSource(), 48)))
                .then(Commands.literal("death").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) {
                        ctx.getSource().sendFailure(net.minecraft.network.chat.Component.literal("No Obliterator within 96 blocks."));
                        return 0;
                    }
                    // its health is its own count of damage taken (a plain kill does not move it): add it all
                    m.setInvulnerable(false);
                    m.addDamage(1.0E9F, m.damageSources().genericKill());
                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("hp " + m.getHealth() + " dying " + m.isDeadOrDying() + " state " + m.getAttackState()), false);
                    return 1;
                })));
    }

    private static int phase(CommandSourceStack src, int state) {
        var m = nearest(src);
        if (m == null) return 0;
        m.setAttackState(state);
        m.attackTicks = 0;
        return 1;
    }

    /** The Door at the Teleport Machine within 16 blocks (or one put 8 blocks ahead), the crystal set in it. */
    private static int wake(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = src.getPlayerOrException();
        var level = p.serverLevel();
        net.minecraft.core.BlockPos at = null;
        for (var q : net.minecraft.core.BlockPos.betweenClosed(p.blockPosition().offset(-16, -16, -16), p.blockPosition().offset(16, 16, 16))) {
            if (level.getBlockState(q).getBlock() instanceof net.miauczel.legendary_monsters.block.custom.TeleportMachineBlock
                    && (at == null || q.distSqr(p.blockPosition()) < at.distSqr(p.blockPosition()))) at = q.immutable();
        }
        if (at == null) {
            at = p.blockPosition().relative(p.getDirection(), 8);
            level.setBlock(at, net.miauczel.legendary_monsters.block.ModBlocks.TELEPORT_MACHINE.get().defaultBlockState(), 3);
        }
        ObliteratorDirector.begin(level, at, p);
        return 1;
    }

    // ------------------------------------------------------------------ dev: the real structure

    private static BlockPos lastMachine;

    /** The Teleport Machine the last {@code station} found (dev). */
    public static BlockPos machine() {
        return lastMachine;
    }

    /** The Teleport Machine nearest {@code near} among the loaded chunks round it (a Space Station's roof). */
    static BlockPos findMachine(ServerLevel level, BlockPos near, int chunks) {
        BlockPos best = null;
        int cx = near.getX() >> 4, cz = near.getZ() >> 4;
        for (int x = cx - chunks; x <= cx + chunks; x++) {
            for (int z = cz - chunks; z <= cz + chunks; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values()) {
                    if (be instanceof net.miauczel.legendary_monsters.block.blockentity.TeleportMachineBlockEntity && (best == null || be.getBlockPos().distSqr(near) < best.distSqr(near))) best = be.getBlockPos();
                }
            }
        }
        return best;
    }

}
