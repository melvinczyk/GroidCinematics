package com.groid.cinematics.added.abyssal.init;

import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class EntityInit {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<TideSourcerEntity>> ABYSSAL_CORRUPTER = ENTITY_TYPES.register("abyssal_corrupter", () -> EntityType.Builder.of(TideSourcerEntity::new, (MobCategory)MobCategory.MONSTER).sized(0.9375f, 2.46875f).build("groidcinematics:abyssal_corrupter"));
}

