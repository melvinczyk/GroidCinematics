package com.groid.cinematics.cataclysm.remnant;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Ancient_Remnant.Ancient_Remnant_Entity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groidcine remnant wake|death|pyramid}: the nearest Remnant (within 128 blocks) woken as if the necklace had been given,
 * or killed; {@code pyramid} (dev) builds the Cursed Pyramid where you stand, finds its sleeping Remnant and puts you before it.
 */
public final class RemnantCommands {
    private RemnantCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("remnant")
                .then(Commands.literal("wake").executes(ctx -> {
                    var r = nearest(ctx.getSource());
                    if (r == null) return 0;
                    return RemnantDirector.wake(r, ctx.getSource().getPlayer(), true) ? 1 : 0;
                }))
                .then(Commands.literal("pyramid").executes(ctx -> pyramid(ctx.getSource())))
                .then(Commands.literal("death").executes(ctx -> {
                    var r = nearest(ctx.getSource());
                    if (r == null) return 0;
                    r.kill();
                    return 1;
                })));
    }

    static Ancient_Remnant_Entity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var r = src.getLevel().getEntitiesOfClass(Ancient_Remnant_Entity.class, new AABB(pos, pos).inflate(128)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (r == null) src.sendFailure(Component.literal("No Ancient Remnant within 128 blocks."));
        return r;
    }

    private static int pyramid(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition();
        // the Remnant's own chamber, its template placed alone (the structure itself only generates in desert biomes), and the
        // Titan summoned where the structure's data marker puts it
        src.getServer().getCommands().performPrefixedCommand(src, "place template cataclysm:cursed_pyramid_lower2 " + at.getX() + " " + at.getY() + " " + at.getZ());
        src.getServer().getCommands().performPrefixedCommand(src, "summon cataclysm:ancient_remnant " + (at.getX() + 44.5) + " " + (at.getY() + 8) + " " + (at.getZ() + 33.5));
        var r = nearest(src);
        if (r == null) return 0;
        // before it: the nearest open spot ten or so blocks off, with the floor under it
        BlockPos rp = r.blockPosition();
        BlockPos best = null;
        double bestD = 1e9;
        for (BlockPos q : BlockPos.betweenClosed(rp.offset(-16, -3, -16), rp.offset(16, 3, 16))) {
            if (!level.getBlockState(q).isAir() || !level.getBlockState(q.above()).isAir() || level.getBlockState(q.below()).isAir()) continue;
            double d = Math.abs(Math.sqrt(q.distSqr(rp)) - 11);
            if (d < bestD) {
                bestD = d;
                best = q.immutable();
            }
        }
        if (best == null) best = rp.above(2);
        double dx = rp.getX() - best.getX(), dz = rp.getZ() - best.getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90);
        p.teleportTo(level, best.getX() + 0.5, best.getY(), best.getZ() + 0.5, yaw, 5F);
        final BlockPos fr = rp;
        src.sendSuccess(() -> Component.literal("Remnant at " + fr.toShortString() + " size " + r.getBbWidth() + " x " + r.getBbHeight() + " eye " + r.getEyeHeight()), false);
        return 1;
    }
}
