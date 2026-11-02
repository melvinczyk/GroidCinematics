package com.groid.cinematics.added.slopstrocity;

import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityEntityTypes;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * GROID: {@code /groid slopstrocity summon|cleanup|arena} (operators; for testing the fight). The Slopping Arena (data/groidcinematics/worldgen/structure/slopstrocity) is his
 * structure whole, the boss inside, but never generated with the world (no structure set): he is a memory boss, so the arena is placed only on purpose.
 */
final class SlopstrocityCommands {
    private SlopstrocityCommands() {}

    static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("slopstrocity");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            Slopstrocity boss = SlopstrocityEntityTypes.SLOPSTROCITY.get().create(level);
            if (boss == null) {
                src.sendFailure(Component.literal("Could not create the Slopstrocity."));
                return 0;
            }
            Vec3 at = src.getPosition();
            boss.moveTo(at.x, at.y, at.z, src.getRotation().y, 0.0F);
            boss.finalizeSpawn(level, level.getCurrentDifficultyAt(boss.blockPosition()), net.minecraft.world.entity.MobSpawnType.COMMAND, null, null);
            level.addFreshEntity(boss);
            src.sendSuccess(() -> Component.literal("THE SLOPSTROCITY arrives."), true);
            return 1;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof Slopstrocity) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Slopstrocity from this dimension."), true);
            return n;
        }));
        d.then(Commands.literal("arena").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, SlopstrocityMod.prefix("slopstrocity/slopping_arena"));
            var holder = src.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getHolder(key);
            if (holder.isEmpty()) {
                src.sendFailure(Component.literal("No structure " + key.location() + "."));
                return 0;
            }
            return net.minecraft.server.commands.PlaceCommand.placeStructure(src, holder.get(), net.minecraft.core.BlockPos.containing(src.getPosition()));
        }));
        root.then(d);
    }
}
