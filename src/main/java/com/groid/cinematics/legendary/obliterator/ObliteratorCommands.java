package com.groid.cinematics.legendary.obliterator;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.AABB;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;

import java.util.Comparator;

/** {@code /groidcine obliterator state <n>|clear}: dev. */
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
                .then(Commands.literal("clear").executes(ctx -> {
                    var pos = ctx.getSource().getPosition();
                    var all = ctx.getSource().getLevel().getEntitiesOfClass(TheObliteratorEntity.class, new AABB(pos, pos).inflate(300));
                    all.forEach(net.minecraft.world.entity.Entity::discard);
                    return all.size();
                })));
    }
}
