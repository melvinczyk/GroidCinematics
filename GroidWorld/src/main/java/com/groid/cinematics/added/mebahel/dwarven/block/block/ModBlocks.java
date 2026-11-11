package com.groid.cinematics.added.mebahel.dwarven.block.block;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwarvenMetalPipeBlock;
import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwemerMetalPipeGearBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** GROID: the blocks the Dwemer ruins are built of (their chests and the spider block are not ported: the structures get plain stand-ins), as groidcinematics:mb_&lt;original id&gt; (block items too). Built when the block registry fires. */
public class ModBlocks {
   public static Block DWEMER_METAL_PIPE;
   public static Block DWEMER_METAL_PIPE_GEAR;
   public static Block DWEMER_METAL_BLOCK;

   public static void register(MebahelBoot.Reg<Block> r) {
      DWEMER_METAL_PIPE = r.add("dwemer_metal_pipe", new DwarvenMetalPipeBlock(Properties.copy(Blocks.COPPER_BLOCK).noOcclusion()));
      DWEMER_METAL_PIPE_GEAR = r.add("dwemer_metal_pipe_gear", new DwemerMetalPipeGearBlock(Properties.copy(Blocks.COPPER_BLOCK).noOcclusion()));
      DWEMER_METAL_BLOCK = r.add("dwemer_metal_block", new Block(Properties.copy(Blocks.COPPER_BLOCK)));
   }
}
