package com.groid.cinematics.added.soulslike.melkor.item;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.melkor.item.MelkorSpawnEggItem;
import com.groid.cinematics.added.soulslike.melkor.item.SpearOfMelkorItem;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class MelkorItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"groidcinematics");
    public static final RegistryObject<Item> SPEAR_OF_MELKOR = ITEMS.register("spear_of_melkor", SpearOfMelkorItem::new);
    public static final RegistryObject<Item> MELKOR_SPAWN_EGG = ITEMS.register("melkor_spawn_egg", () -> new MelkorSpawnEggItem((Supplier<? extends EntityType<? extends Mob>>)MelkorRegistry.MELKOR));

    private MelkorItems() {
    }
}

