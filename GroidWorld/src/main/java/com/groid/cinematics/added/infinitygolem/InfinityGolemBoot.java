package com.groid.cinematics.added.infinitygolem;

import com.groid.cinematics.added.infinitygolem.entity.InfinityGolemEntity;
import com.groid.cinematics.added.infinitygolem.init.EntityAnimationFactory;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * GROID: switches on the ported Infinity Golem ("InfinityGolem" by gi050, made with MCreator, ported with the author's permission; docs/notices/NOTICE-infinitygolem.txt).
 * The MCreator mod registered everything by annotation from its own {@code @Mod} class; here it is registered from {@code HandMobs.init}, which runs only with
 * GeckoLib installed, so nothing of his is class-loaded without it. Not ported: its creative tab and spawn egg (summon it with {@code /groid infinitygolem summon}).
 */
public final class InfinityGolemBoot {
    /** Whether the Infinity Golem is registered (GeckoLib is installed). */
    public static boolean active;

    private InfinityGolemBoot() {}

    public static void init(IEventBus modBus) {
        active = true;
        InfinitygolemModEntities.REGISTRY.register(modBus);
        InfinitygolemModAttributes.REGISTRY.register(modBus);
        modBus.register(InfinitygolemModEntities.class);            // common setup and attributes
        modBus.register(InfinitygolemModAttributes.class);          // the action-state attribute on the golem
        MinecraftForge.EVENT_BUS.register(EntityAnimationFactory.class);
        CineCommand.branch(InfinityGolemBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    /** {@code /groid infinitygolem summon|cleanup} (operators; for testing the fight). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("infinitygolem");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            Entity golem = InfinitygolemModEntities.INFINITY_GOLEM.get().spawn(level, BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (golem == null) {
                src.sendFailure(Component.literal("Could not spawn the Infinity Golem."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The Infinity Golem rises."), true);
            return 1;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof InfinityGolemEntity) found.add(e);
            for (Entity e : found) e.discard();
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Infinity Golem(s) from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntityRenderers.class);
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.added.infinitygolem.procedures.VisualEffectManagerProcedure.class);
        }
    }
}
