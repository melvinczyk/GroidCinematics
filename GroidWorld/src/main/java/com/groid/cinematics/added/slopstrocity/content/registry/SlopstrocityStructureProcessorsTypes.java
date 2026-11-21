package com.groid.cinematics.added.slopstrocity.content.registry;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.worldgen.structure_processor.SloppingArenaMossifierProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Forge's DeferredRegister over the structure-processor registry. */
public class SlopstrocityStructureProcessorsTypes {
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR_TYPES = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, SlopstrocityMod.MOD_ID);
    public static final RegistryObject<StructureProcessorType<SloppingArenaMossifierProcessor>> SLOPPING_ARENA_MOSSIFIER = STRUCTURE_PROCESSOR_TYPES.register("slopping_arena_mossifier", () -> () -> SloppingArenaMossifierProcessor.CODEC);
}
