package com.groid.cinematics.added.saintsdragons;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.AbstractDraconianSwarmEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** GROID: {@code /groid null summon latcher|winged|whettled [count]|crack|cleanup} (operators): summon null mobs, open a null crack near you ({@link NullCracks}), clear them. */
final class NullCommands {
    private NullCommands() {}

    static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var summon = Commands.literal("summon");
        kind(summon, "latcher", SaintsDragonsBoot.LATCHER::get);
        kind(summon, "winged", SaintsDragonsBoot.WINGED::get);
        kind(summon, "whettled", SaintsDragonsBoot.WHETTLED::get);
        var crack = Commands.literal("crack").executes(ctx -> {
            var p = ctx.getSource().getPlayerOrException();
            boolean ok = NullCracks.open(p, ctx.getSource().getServer().getTickCount());
            ctx.getSource().sendSuccess(() -> Component.literal(ok ? "A crack opens in the sky." : "No open sky near you for a crack."), true);
            return ok ? 1 : 0;
        });
        root.then(Commands.literal("null").then(summon).then(crack).then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof AbstractDraconianSwarmEntity) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " null mobs from this dimension."), true);
            return n;
        })));
    }

    private static void kind(LiteralArgumentBuilder<CommandSourceStack> summon, String name, Supplier<? extends EntityType<? extends Mob>> type) {
        summon.then(Commands.literal(name)
                .executes(ctx -> spawn(ctx.getSource(), type.get(), 1))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 32)).executes(ctx -> spawn(ctx.getSource(), type.get(), IntegerArgumentType.getInteger(ctx, "count")))));
    }

    private static int spawn(CommandSourceStack src, EntityType<? extends Mob> type, int count) {
        ServerLevel level = src.getLevel();
        Vec3 at = src.getPosition();
        for (int i = 0; i < count; i++) {
            Mob m = type.create(level);
            if (m == null) return 0;
            m.moveTo(at.x + level.random.nextGaussian(), at.y + 2, at.z + level.random.nextGaussian(), level.random.nextFloat() * 360F, 0F);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
            level.addFreshEntity(m);
        }
        src.sendSuccess(() -> Component.literal("Summoned " + count + " " + type.getDescription().getString() + "."), true);
        return count;
    }
}
