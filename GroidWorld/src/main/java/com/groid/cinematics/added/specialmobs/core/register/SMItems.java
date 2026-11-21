package com.groid.cinematics.added.specialmobs.core.register;

import com.groid.cinematics.added.specialmobs.item.SyringeItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: only the mad scientist's syringe (it holds one; with its charges spent it stops charging creepers). No spawn eggs, no fire charges. */
public class SMItems {
   public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, "groidcinematics");
   public static final RegistryObject<Item> SYRINGE = REGISTRY.register("sm_syringe", SyringeItem::new);
}
