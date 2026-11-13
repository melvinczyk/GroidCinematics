package com.groid.cinematics.compat.alexscaves;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/** Alex's Caves' Primal Magma by registry name (no Alex's Caves classes, safe without it): vanilla magma when it is absent. */
public final class PrimalMagma {
    private PrimalMagma() {}

    private static BlockState cached;

    public static BlockState state() {
        if (cached == null) {
            Block b = ModList.get().isLoaded("alexscaves") ? ForgeRegistries.BLOCKS.getValue(new ResourceLocation("alexscaves", "primal_magma")) : null;
            cached = (b == null || b == Blocks.AIR ? Blocks.MAGMA_BLOCK : b).defaultBlockState();
        }
        return cached;
    }
}
