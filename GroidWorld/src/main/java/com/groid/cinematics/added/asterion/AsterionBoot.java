package com.groid.cinematics.added.asterion;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.groid.cinematics.added.asterion.client.AsterionClient;
import com.groid.cinematics.added.asterion.entity.MinotaurAxeEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.worldgen.ArenaBuilder;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import com.groid.cinematics.added.asterion.worldgen.WorldGenerator;
import com.groid.cinematics.core.command.CineCommand;
import com.groid.cinematics.added.asterion.port.compat.AsterionRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: switches on the ported Asterion ("Asterion" 1.6.9 by DarkFox and Kronoz, proprietary, ported with the authors' permission; docs/notices/NOTICE-asterion.txt): the Minotaur,
 * its arena and the blocks of the labyrinth's arena (docs/THIRD_PARTY.md says what was cut). Registered from {@code HandMobs.init}.
 * {@code /groid asterion arena|fight|summon|cleanup}.
 */
public final class AsterionBoot {
    private AsterionBoot() {}

    public static void init(IEventBus modBus) {
        AsterionRegistry.hook(modBus);
        // the first RegisterEvent is the BLOCK one: building Asterion's blocks and items any earlier fails ("Registry is already frozen")
        modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST, (net.minecraftforge.registries.RegisterEvent e) -> {
            if (e.getRegistryKey().equals(net.minecraft.core.registries.Registries.BLOCK)) Asterion.bootstrap();
        });
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(Asterion.MINOTAUR, MinotaurEntity.createAttributes().build()));
        CineCommand.branch(AsterionBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AsterionClient.init(modBus));
    }

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("asterion");
        d.then(Commands.literal("arena").executes(ctx -> { try {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            boolean all = ArenaBuilder.place(level);
            src.sendSuccess(() -> Component.literal(all ? "The Minotaur's arena stands around the origin (x, z within 61; floor y 54)." : "The arena was placed with parts missing (see the log)."), true);
            return all ? 1 : 0;
        } catch (RuntimeException | Error e) { com.groid.cinematics.GroidCinematics.LOG.error("[asterion] arena failed", e); throw e; } }));
        d.then(Commands.literal("fight").executes(ctx -> { try {
            CommandSourceStack src = ctx.getSource();
            ServerPlayer player = src.getPlayerOrException();
            ServerLevel level = src.getLevel();
            if (!WorldGenerator.isBossArenaReady()) {
                ArenaBuilder.place(level);
            }
            player.teleportTo(level, 0.5, 55.0, 30.5, 180.0f, 0.0f);
            MinotaurEntity boss = MinotaurEntity.activateCenterBoss(level, player, null, MinotaurArenaEntrances.PLAYER_ENTRANCE);
            if (boss == null) {
                src.sendFailure(Component.literal("The Minotaur could not be summoned."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The Minotaur comes through the north gate."), true);
            return 1;
        } catch (RuntimeException | Error e) { com.groid.cinematics.GroidCinematics.LOG.error("[asterion] fight failed", e); throw e; } }));
        d.then(Commands.literal("ruins").then(Commands.argument("piece", com.mojang.brigadier.arguments.StringArgumentType.word())
                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(List.of("courtyard", "gatehouse", "collapsed_dwelling"), b))
                .executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    String piece = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "piece");
                    var template = src.getLevel().getStructureManager().get(Asterion.res("ruins/" + piece));
                    if (template.isEmpty()) { src.sendFailure(Component.literal("No such ruin: " + piece)); return 0; }
                    net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(src.getPosition());
                    template.get().placeInWorld(src.getLevel(), at, at, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setIgnoreEntities(true).setKeepLiquids(false), src.getLevel().getRandom(), 2);
                    src.sendSuccess(() -> Component.literal("Placed the " + piece + " ruin at " + at.toShortString() + "."), true);
                    return 1;
                })));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof MinotaurEntity || e instanceof MinotaurAxeEntity) found.add(e);
            for (Entity e : found) e.discard();
            WorldGenerator.disarmBossArena();
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Asterion entit" + (n == 1 ? "y" : "ies") + " from this dimension."), true);
            return n;
        }));
        root.then(d);
    }
}
