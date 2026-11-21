package com.groid.cinematics.added.kotm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the shared registers of the ported KOTM mobs. A mob's {@code <Mob>Reg} class declares its entity types and sounds through this, as static finals, and
 * {@link KotmBoot} touches each Reg before {@link #register} runs. Registry names are {@code kotm_<name>}, sounds {@code kotm_<modkey>_<event>} (tools/port_kotm_assets.py
 * scans for the {@code sound("...")} calls here and copies only those files).
 */
public final class KotmRegistry {
    private static final String NS = "groidcinematics";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NS);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NS);
    private static final Map<String, RegistryObject<SoundEvent>> SOUND_OBJECTS = new LinkedHashMap<>();   // two mobs of one mod may share a sound
    private static final List<Attrs<?>> ATTRS = new ArrayList<>();
    /** What {@code /groid kotm summon} can name: short name to type. */
    public static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    private record Attrs<T extends LivingEntity>(RegistryObject<EntityType<T>> type, Supplier<AttributeSupplier.Builder> attrs) {
        void put(EntityAttributeCreationEvent e) {
            e.put(type.get(), attrs.get().build());
        }
    }

    private KotmRegistry() {}

    /** A summonable monster: {@code kotm_<name>}, sized as the original was. */
    public static <T extends KotmBeast> RegistryObject<EntityType<T>> mob(String name, EntityType.EntityFactory<T> factory, float width, float height, Supplier<AttributeSupplier.Builder> attrs) {
        RegistryObject<EntityType<T>> t = living("kotm_" + name, factory, width, height, attrs, false);
        SUMMONABLE.put(name, t);
        return t;
    }

    /** The same, fire immune (the original's {@code fireImmune()}). */
    public static <T extends KotmBeast> RegistryObject<EntityType<T>> fireImmuneMob(String name, EntityType.EntityFactory<T> factory, float width, float height, Supplier<AttributeSupplier.Builder> attrs) {
        RegistryObject<EntityType<T>> t = living("kotm_" + name, factory, width, height, attrs, true);
        SUMMONABLE.put(name, t);
        return t;
    }

    /** A living helper the command does not list (a hitbox part, a phase that only hatches from another). */
    public static <T extends LivingEntity> RegistryObject<EntityType<T>> helperLiving(String name, EntityType.EntityFactory<T> factory, float width, float height, Supplier<AttributeSupplier.Builder> attrs) {
        return living("kotm_" + name, factory, width, height, attrs, true);
    }

    /** A projectile or other non-living helper. */
    public static <T extends Entity> RegistryObject<EntityType<T>> projectile(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register("kotm_" + name, () -> EntityType.Builder.of(factory, MobCategory.MISC).sized(width, height).clientTrackingRange(64).updateInterval(1).build("kotm_" + name));
    }

    private static <T extends LivingEntity> RegistryObject<EntityType<T>> living(String id, EntityType.EntityFactory<T> factory, float width, float height, Supplier<AttributeSupplier.Builder> attrs, boolean fireImmune) {
        RegistryObject<EntityType<T>> t = ENTITIES.register(id, () -> {
            EntityType.Builder<T> b = EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height).clientTrackingRange(16).updateInterval(3).setShouldReceiveVelocityUpdates(true);
            if (fireImmune) b.fireImmune();
            return b.build(id);
        });
        ATTRS.add(new Attrs<>(t, attrs));
        return t;
    }

    /** A sound event of one of the original mods: {@code sound("kc", "lucimus_roar")} is {@code kotm_kc_lucimus_roar}. The modkey is grug, sharp, earth, kc or gum. */
    public static RegistryObject<SoundEvent> sound(String modkey, String event) {
        String id = "kotm_" + modkey + "_" + event;
        return SOUND_OBJECTS.computeIfAbsent(id, k -> SOUNDS.register(k, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(NS, k))));
    }

    static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        SOUNDS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> ATTRS.forEach(a -> a.put(e)));
    }
}
