package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.block.HologramBlockEntity;
import com.groid.cinematics.added.archaion.block.TeleporterBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ACBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "groidcinematics");
    public static final RegistryObject<BlockEntityType<HologramBlockEntity>> HOLOGRAM = BLOCK_ENTITIES.register("hologram", () -> BlockEntityType.Builder.of(HologramBlockEntity::new, ACBlocks.DEEPSLATE_HOLOGRAM.get()).build(null));
    public static final RegistryObject<BlockEntityType<TeleporterBlockEntity>> TELEPORTER = BLOCK_ENTITIES.register("teleporter", () -> BlockEntityType.Builder.of(TeleporterBlockEntity::new, ACBlocks.DEEPSLATE_TELEPORTER.get()).build(null));
}
