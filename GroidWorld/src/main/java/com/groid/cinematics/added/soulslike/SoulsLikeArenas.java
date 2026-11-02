package com.groid.cinematics.added.soulslike;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * GROID: his two arenas, Melkor's Keep and the Tree of Light (data/groidcinematics/worldgen/structure/soulslike). They are whole structures as he made them, but never
 * generated with the world (no structure set): the bosses are memory bosses, so the arenas are placed only on purpose, by a memory or {@code /groid soulslike arena}.
 * Placed as a structure (not a bare template), so his arena checks ({@code ForgeEventHandlers}: the Keep's fight bounds, the Tree's protected area) find them.
 */
public final class SoulsLikeArenas {
    public static final ResourceKey<Structure> MELKORS_KEEP = key("melkors_keep"), TREE_OF_LIGHT = key("tree_of_light");

    private SoulsLikeArenas() {}

    private static ResourceKey<Structure> key(String name) {
        return ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("groidcinematics", "soulslike/" + name));
    }

    /** Places {@code which} with its start at {@code at}, as {@code /place structure} does. */
    public static int place(CommandSourceStack src, ResourceKey<Structure> which, BlockPos at) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var holder = src.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(which);
        if (holder.isEmpty()) {
            src.sendFailure(Component.literal("No structure " + which.location() + "."));
            return 0;
        }
        return PlaceCommand.placeStructure(src, holder.get(), at);
    }

    static void commands(LiteralArgumentBuilder<CommandSourceStack> d) {
        d.then(Commands.literal("arena")
                .then(Commands.literal("keep").executes(ctx -> place(ctx.getSource(), MELKORS_KEEP, BlockPos.containing(ctx.getSource().getPosition()))))
                .then(Commands.literal("tree").executes(ctx -> place(ctx.getSource(), TREE_OF_LIGHT, BlockPos.containing(ctx.getSource().getPosition())))));
    }
}
