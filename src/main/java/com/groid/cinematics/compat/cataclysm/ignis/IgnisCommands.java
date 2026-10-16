package com.groid.cinematics.compat.cataclysm.ignis;

import com.github.L_Ender.cataclysm.blockentities.AltarOfFire_Block_Entity;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.lionfishapi.server.animation.Animation;
import com.github.L_Ender.lionfishapi.server.animation.AnimationHandler;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * {@code /groid boss ignis ...}: his scenes on demand, for testing.
 * <ul>
 * <li>{@code intro}: the nearest Altar of Fire within 24 blocks (or one put down 6 ahead of you) given Burning Ashes, the
 *     Rekindling with you as the summoner.</li>
 * <li>{@code soulfire} / {@code berserk}: the nearest Ignis into his PHASE_2 / PHASE_3 (the scene follows on its own).</li>
 * <li>{@code death}: the nearest Ignis killed.</li>
 * </ul>
 */
public final class IgnisCommands {
    private IgnisCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("ignis")
                .then(Commands.literal("intro").executes(ctx -> intro(ctx.getSource())))
                .then(Commands.literal("bare").executes(ctx -> bare(ctx.getSource())))
                .then(Commands.literal("soulfire").executes(ctx -> phase(ctx.getSource(), Ignis_Entity.PHASE_2, "soul")))
                .then(Commands.literal("berserk").executes(ctx -> phase(ctx.getSource(), Ignis_Entity.PHASE_3, "berserk")))
                .then(Commands.literal("death").executes(ctx -> {
                    Ignis_Entity i = nearest(ctx.getSource());
                    if (i == null) return 0;
                    i.kill();
                    return 1;
                })));
    }

    /** Dev: an Ignis put into the world with no altar, as the boss respawner, an egg or /summon make one. */
    private static int bare(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        net.minecraft.world.phys.Vec3 at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(10));
        net.minecraft.world.entity.Entity e = com.github.L_Ender.cataclysm.init.ModEntities.IGNIS.get().create(level);
        if (e == null) return 0;
        e.moveTo(at.x, p.getY(), at.z, 0, 0);
        level.addFreshEntity(e);
        return 1;
    }

    private static int intro(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos altar = null;
        double best = Double.MAX_VALUE;
        BlockPos at = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-24, -8, -24), at.offset(24, 8, 24))) {
            if (level.getBlockState(q).is(ModBlocks.ALTAR_OF_FIRE.get())) {
                double d = q.distSqr(at);
                if (d < best) {
                    best = d;
                    altar = q.immutable();
                }
            }
        }
        if (altar == null) {
            altar = BlockPos.containing(p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(6)));
            level.setBlockAndUpdate(altar, ModBlocks.ALTAR_OF_FIRE.get().defaultBlockState());
        }
        if (!(level.getBlockEntity(altar) instanceof AltarOfFire_Block_Entity be)) {
            var st = level.getBlockState(altar);
            var found = level.getBlockEntity(altar);
            String why = "No altar there: " + altar.toShortString() + " is " + st + ", block entity " + (found == null ? "none" : found.getClass().getName());
            src.sendFailure(Component.literal(why));
            return 0;
        }
        be.setItem(0, new ItemStack(ModItems.BURNING_ASHES.get()));
        IgnisDirector.begin(level, altar, p);
        BlockPos shown = altar;
        src.sendSuccess(() -> Component.literal("The Rekindling at " + shown.toShortString()), true);
        return 1;
    }

    private static int phase(CommandSourceStack src, Animation anim, String what) {
        Ignis_Entity i = nearest(src);
        if (i == null) return 0;
        // a test can play a scene again
        i.getPersistentData().getCompound("GroidCineDone").remove(what);
        AnimationHandler.INSTANCE.sendAnimationMessage(i, anim);
        return 1;
    }

    @Nullable
    private static Ignis_Entity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        Ignis_Entity i = src.getLevel().getEntitiesOfClass(Ignis_Entity.class, new net.minecraft.world.phys.AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (i == null) src.sendFailure(Component.literal("No Ignis within 64 blocks."));
        return i;
    }
}
