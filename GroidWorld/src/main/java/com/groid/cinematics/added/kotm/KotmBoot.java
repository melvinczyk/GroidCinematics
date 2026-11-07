package com.groid.cinematics.added.kotm;

import com.groid.cinematics.added.kotm.grugantuar.GrugantuarReg;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: switches on the ported KOTM mobs, the gem-fed beast picks of docs/proposals/BEAST_CANDIDATES.md (docs/THIRD_PARTY.md): mobs only, all hostile to players, no items, taming, owners,
 * riding, natural spawns or drops. Nothing spawns them yet but {@code /groid kotm summon}. Each mob's package has a {@code <Mob>Reg}; a new mob adds its two lines here.
 */
public final class KotmBoot {
    private KotmBoot() {}

    public static void init(IEventBus modBus) {
        GrugantuarReg.init();
        KotmRegistry.register(modBus);
        CineCommand.branch(KotmBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    /** {@code /groid kotm summon <mob>|move <move>|cleanup} (operators; for testing the fights). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("kotm");
        var summon = Commands.literal("summon");
        KotmRegistry.SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
            return 1;
        })));
        d.then(summon);
        d.then(Commands.literal("move").then(Commands.argument("name", StringArgumentType.word()).suggests((ctx, b) -> {
            KotmBeast n = nearest(ctx.getSource());
            return SharedSuggestionProvider.suggest(n == null ? List.of() : n.moveNames(), b);
        }).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            KotmBeast n = nearest(src);
            String move = StringArgumentType.getString(ctx, "name");
            if (n == null || !n.runMove(move)) {
                src.sendFailure(Component.literal("No KOTM mob near with the move " + move + "."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal(n.getName().getString() + ": " + move), false);
            return 1;
        })));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof KotmBeast) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " KOTM mobs from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static KotmBeast nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        KotmBeast best = null;
        double bestD = Double.MAX_VALUE;
        for (KotmBeast b : src.getLevel().getEntitiesOfClass(KotmBeast.class, new AABB(pos, pos).inflate(128.0D))) {
            double d = b.distanceToSqr(pos);
            if (d < bestD) {
                bestD = d;
                best = b;
            }
        }
        return best;
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            GrugantuarReg.Client.renderers(e);
        }
    }
}
