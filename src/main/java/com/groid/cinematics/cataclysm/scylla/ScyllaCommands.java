package com.groid.cinematics.cataclysm.scylla;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** {@code /groidcine scylla wake|tide|deep|death}: the nearest Scylla (within 64 blocks) woken, put to a phase change, or killed, for testing. */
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
