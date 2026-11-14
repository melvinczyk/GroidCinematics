package com.groid.cinematics.compat.cataclysm.remnant;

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
 * {@code /groid remnant wake|death|pyramid}: the nearest Remnant (within 128 blocks) woken as if the necklace had been given,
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

}
