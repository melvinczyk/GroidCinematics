package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** A skin and a mob table (data/groidcinematics/memory/delve/themes.json). */
public record Theme(String id, String name, List<Block> floor, List<Block> wall, List<Block> pillar, List<Block> ceiling, Block light, Block accent,
                    List<Block> props, List<Family> families, List<ResourceLocation> elites, List<Blueprint.Layout> layouts, String hole, Hazard.Kind trap,
                    List<String> hazards, Block tile, Block warn, Block crumble, Block slick) {
    public enum Role { MELEE, RANGED, SKIRMISHER, BRUTE, FLYER, SUPPORT }

    /** One entry in a theme's table: what it costs the director, when it first appears and how often it is drawn. */
    public record Family(ResourceLocation entity, Role role, int cost, int min, int weight) {}

    static BlockState pick(List<Block> from, RandomSource r) {
        return (from.isEmpty() ? Blocks.STONE_BRICKS : from.get(r.nextInt(from.size()))).defaultBlockState();
    }
}
