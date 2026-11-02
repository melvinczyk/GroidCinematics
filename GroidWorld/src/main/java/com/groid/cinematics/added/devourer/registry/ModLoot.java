package com.groid.cinematics.added.devourer.registry;

import com.groid.cinematics.added.devourer.loot.FirstDevourerKillCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModLoot {
    public static final DeferredRegister<LootItemConditionType> CONDITIONS = DeferredRegister.create((ResourceKey)Registries.LOOT_CONDITION_TYPE, (String)"groidcinematics");
    public static final RegistryObject<LootItemConditionType> FIRST_KILL = CONDITIONS.register("devourer_first_kill", () -> new LootItemConditionType((Serializer)new FirstDevourerKillCondition.Serializer()));

    private ModLoot() {
    }

    public static void register(IEventBus modEventBus) {
        CONDITIONS.register(modEventBus);
    }
}

