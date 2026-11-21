package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the four fire blocks the bosses set (energy, wither, venom, despair), as {@code groidcinematics:cf_<original id>}. No items. */
public final class CfBlocks {
    static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    public static final RegistryObject<Block> ENERGYFLAME = REGISTRY.register("cf_energyflame", EnergyflameBlock::new);
    public static final RegistryObject<Block> DESPAIRFIRE = REGISTRY.register("cf_despairfire", DespairfireBlock::new);
    public static final RegistryObject<Block> VENOMFIRE = REGISTRY.register("cf_venomfire", VenomfireBlock::new);
    public static final RegistryObject<Block> WITHERFLAME = REGISTRY.register("cf_witherflame", WitherflameBlock::new);

    private CfBlocks() {}
}
