package com.groid.cinematics.added.infinitygolem.init;

import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class InfinitygolemModAttributes {
    public static final DeferredRegister<Attribute> REGISTRY = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ATTRIBUTES, (String)"groidcinematics");
    public static final RegistryObject<Attribute> ACTION_STATE = REGISTRY.register("infinity_golem_action_state", () -> new RangedAttribute("attribute.groidcinematics.infinity_golem_action_state", 0.0, 0.0, 1024.0).setSyncable(true));

    @SubscribeEvent
    public static void addAttributes(EntityAttributeModificationEvent event) {
        List.of((EntityType)InfinitygolemModEntities.INFINITY_GOLEM.get()).stream().filter(DefaultAttributes::hasSupplier).map(entityType -> entityType).collect(Collectors.toList()).forEach(entity -> event.add(entity, (Attribute)ACTION_STATE.get()));
    }
}

