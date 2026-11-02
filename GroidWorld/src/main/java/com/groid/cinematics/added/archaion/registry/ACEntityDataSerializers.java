package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.entities.GrimorayType;
import com.groid.cinematics.added.archaion.entities.ai.SleepingState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ACEntityDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, "groidcinematics");
    public static final RegistryObject<EntityDataSerializer<SleepingState>> SLEEPING_STATE = ENTITY_DATA_SERIALIZERS.register("sleeping_state", () -> EntityDataSerializer.simple(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(SleepingState.class)));
    public static final RegistryObject<EntityDataSerializer<GrimorayType>> GRIMORAY_TYPE = ENTITY_DATA_SERIALIZERS.register("grimoray_type", () -> EntityDataSerializer.simple(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(GrimorayType.class)));
}
