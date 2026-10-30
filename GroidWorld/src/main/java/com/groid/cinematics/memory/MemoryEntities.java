package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The memory realm's own bodies. */
public final class MemoryEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    public static final RegistryObject<EntityType<ShyGuy>> SHY_GUY = ENTITIES.register("shy_guy", () -> EntityType.Builder.<ShyGuy>of(ShyGuy::new, MobCategory.MONSTER)
            .sized(0.9F, 3.0F).fireImmune().noSave().clientTrackingRange(12).updateInterval(2).build("groidcinematics:shy_guy"));

    private MemoryEntities() {}

    static void init(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(SHY_GUY.get(), ShyGuy.attributes().build()));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ShyGuyRenderer.register(bus));
    }
}
