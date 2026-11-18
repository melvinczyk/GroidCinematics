package com.groid.cinematics.added.specialmobs.core.register;

import com.groid.cinematics.added.specialmobs.block.MeltingIceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: only the melting ice the snow creeper and the ice witch leave (no block item; the infested blocks are cut). */
public class SMBlocks {
   public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
   public static final RegistryObject<Block> MELTING_ICE = REGISTRY.register("sm_melting_ice", MeltingIceBlock::new);
}
