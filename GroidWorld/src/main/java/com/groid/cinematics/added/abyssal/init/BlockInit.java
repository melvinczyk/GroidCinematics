package com.groid.cinematics.added.abyssal.init;

import com.groid.cinematics.added.abyssal.block.AbyssalSummoningAltarBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class BlockInit {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCKS, (String)"groidcinematics");
    public static final RegistryObject<AbyssalSummoningAltarBlock> ABYSSAL_SUMMONING_ALTAR = BLOCKS.register("abyssal_summoning_altar", () -> new AbyssalSummoningAltarBlock(BlockBehaviour.Properties.of().strength(8.0f, 1200.0f).sound(SoundType.SCULK).lightLevel(state -> (Boolean)state.getValue((Property)AbyssalSummoningAltarBlock.ACTIVE) != false ? 8 : 2).noOcclusion()));

    private BlockInit() {
    }
}

