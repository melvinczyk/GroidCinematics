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

/** {@code /groid boss obliterator state <n>|clear}: dev. */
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
                .then(Commands.literal("state").then(Commands.argument("n", IntegerArgumentType.integer(0, 62)).executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    m.setAttackState(IntegerArgumentType.getInteger(ctx, "n"));
                    return 1;
                })))
                .then(Commands.literal("wake").executes(ctx -> wake(ctx.getSource())))
                // dev: the real Space Station where you stand, the real summon (the Eye Crystal used on the real machine), a re-formed boss, a look at the machine
                .then(Commands.literal("station").executes(ctx -> station(ctx.getSource())))
                .then(Commands.literal("crystal").executes(ctx -> crystal(ctx.getSource())))
                .then(Commands.literal("bare").executes(ctx -> bare(ctx.getSource())))
                .then(Commands.literal("look").then(Commands.argument("dx", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                        .then(Commands.argument("dy", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                                .then(Commands.argument("dz", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg()).executes(ctx -> look(ctx.getSource(),
                                        com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "dx"), com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "dy"),
                                        com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "dz")))))))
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
                }))
                .then(Commands.literal("clear").executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var all = ctx.getSource().getLevel().getEntitiesOfClass(TheObliteratorEntity.class, new AABB(pos, pos).inflate(300));
                    all.forEach(net.minecraft.world.entity.Entity::discard);
                    return all.size();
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

    private static int station(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition();
        src.getServer().getCommands().performPrefixedCommand(src.withPermission(4).withSuppressedOutput(), "place structure legendary_monsters:space_station " + at.getX() + " " + at.getY() + " " + at.getZ());
        lastMachine = findMachine(level, at, 24);
        com.groid.cinematics.GroidCinematics.LOG.info("[obl] station placed at {}, machine {}", at, lastMachine);
        return lastMachine == null ? 0 : 1;
    }

    /** Dev: stands {@code d} from the machine, facing it. */
    private static int look(CommandSourceStack src, double dx, double dy, double dz) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = src.getPlayerOrException();
        BlockPos m = lastMachine != null ? lastMachine : findMachine(p.serverLevel(), p.blockPosition(), 24);
        if (m == null) return 0;
        Vec3 c = Vec3.atCenterOf(m).add(0, 1, 0), eye = c.add(dx, dy, dz), d = c.subtract(eye);
        float yaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        p.teleportTo(p.serverLevel(), eye.x, eye.y - 1.62, eye.z, yaw, pitch);
        return 1;
    }

    /** Dev: the real summon: an Eye Crystal in the hand, used on the machine, as a player does it. */
    private static int crystal(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos m = findMachine(level, p.blockPosition(), 3);
        if (m == null) m = lastMachine;
        if (m == null) {
            src.sendFailure(net.minecraft.network.chat.Component.literal("No Teleport Machine near."));
            return 0;
        }
        ItemStack crystal = new ItemStack(net.miauczel.legendary_monsters.item.ModItems.EYE_CRYSTAL.get(), 2);
        p.setItemInHand(InteractionHand.MAIN_HAND, crystal);
        var r = p.gameMode.useItemOn(p, level, crystal, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(m).add(0, 0.4, 0), Direction.UP, m, false));
        com.groid.cinematics.GroidCinematics.LOG.info("[obl] crystal used on {}: {}", m, r);
        return 1;
    }

    /** Dev: a bare re-formed boss at the machine, as the Entity Respawner makes one (no state, no spawn, tagged). */
    private static int bare(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos m = lastMachine != null ? lastMachine : p.blockPosition();
        var e = net.miauczel.legendary_monsters.entity.ModEntities.THE_OBLITERATOR.get().create(level);
        if (e == null) return 0;
        e.setPos(m.getX() + 0.5, m.getY() + 1, m.getZ() + 0.5);
        e.addTag("create-from-soul-entity");
        level.addFreshEntity(e);
        return 1;
    }
}
