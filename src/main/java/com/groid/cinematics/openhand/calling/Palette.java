package com.groid.cinematics.openhand.calling;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What the cult makes the ground into. Azazel's own blocks (the Cult of Azazel mod: crimson honey, its mosaic, columns, webs, the eye) are used by registry name
 * when that mod is installed; otherwise the same feeling from the Nether's own: gilded blackstone, crimson nylium, red bricks. Nothing here is compile-linked.
 */
public final class Palette {
    private Palette() {}

    /** A block by registry name, or {@code fallback} if the mod is not there. */
    public static BlockState of(String id, Block fallback) {
        ResourceLocation rl = new ResourceLocation(id);
        if (ForgeRegistries.BLOCKS.containsKey(rl)) {
            Block b = ForgeRegistries.BLOCKS.getValue(rl);
            if (b != null && b != Blocks.AIR) return b.defaultBlockState();
        }
        return fallback.defaultBlockState();
    }

    public static boolean has(String id) {
        return ForgeRegistries.BLOCKS.containsKey(new ResourceLocation(id));
    }

    public static BlockState honey() {
        return of("netherman:crimson_honey_block", Blocks.SHROOMLIGHT);
    }

    public static BlockState mosaic() {
        return of("netherman:mosaic_church", Blocks.GILDED_BLACKSTONE);
    }

    public static BlockState column() {
        return of("netherman:blackstone_column", Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
    }

    public static BlockState web() {
        return of("netherman:crimson_web", Blocks.AIR);
    }

    public static BlockState eye() {
        return of("netherman:eye_block", Blocks.SHROOMLIGHT);
    }
}
