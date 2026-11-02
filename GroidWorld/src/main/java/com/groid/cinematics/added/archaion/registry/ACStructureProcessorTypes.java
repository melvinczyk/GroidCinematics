package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.worldgen.DeepslateVaultProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ACStructureProcessorTypes {
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, "groidcinematics");
    public static final RegistryObject<StructureProcessorType<DeepslateVaultProcessor>> DEEPSLATE_VAULT = STRUCTURE_PROCESSOR.register("archaion_deepslate_vault", () -> () -> DeepslateVaultProcessor.CODEC);
}
