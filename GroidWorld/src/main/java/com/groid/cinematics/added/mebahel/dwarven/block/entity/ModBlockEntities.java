package com.groid.cinematics.added.mebahel.dwarven.block.entity;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import com.groid.cinematics.added.mebahel.dwarven.block.block.ModBlocks;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerMetalPipeGearBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** GROID: groidcinematics:mb_&lt;original id&gt;, built when the block-entity registry fires. */
public class ModBlockEntities {
   public static BlockEntityType<DwemerMetalPipeGearBlockEntity> DWARVEN_METAL_PIPE_GEAR;

   public static void register(MebahelBoot.Reg<BlockEntityType<?>> r) {
      DWARVEN_METAL_PIPE_GEAR = r.add("dwemer_metal_pipe_gear", BlockEntityType.Builder.of(DwemerMetalPipeGearBlockEntity::new, ModBlocks.DWEMER_METAL_PIPE_GEAR).build(null));
   }
}
