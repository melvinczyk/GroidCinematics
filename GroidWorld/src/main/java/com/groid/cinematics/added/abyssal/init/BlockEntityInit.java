package com.groid.cinematics.added.abyssal.init;

import com.groid.cinematics.added.abyssal.block.entity.AbyssalSummoningAltarBlockEntity;
import com.groid.cinematics.added.abyssal.init.BlockInit;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class BlockEntityInit {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCK_ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<BlockEntityType<AbyssalSummoningAltarBlockEntity>> ABYSSAL_SUMMONING_ALTAR = BLOCK_ENTITY_TYPES.register("abyssal_summoning_altar", () -> BlockEntityType.Builder.of(AbyssalSummoningAltarBlockEntity::new, (Block[])new Block[]{(Block)BlockInit.ABYSSAL_SUMMONING_ALTAR.get()}).build(null));

    private BlockEntityInit() {
    }
}

