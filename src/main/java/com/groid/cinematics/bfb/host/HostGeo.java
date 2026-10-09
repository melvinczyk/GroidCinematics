package com.groid.cinematics.bfb.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/** The Wither Steed and the Soul Clerk: registered with Block Factory's Bosses (it brings GeckoLib, their models' engine). */
public final class HostGeo {
    public static RegistryObject<EntityType<WitherSteed>> STEED;
    public static RegistryObject<EntityType<SoulClerk>> CLERK;

    private HostGeo() {}

    public static void init(IEventBus modBus) {
        STEED = HostEntities.ENTITIES.register(HostEntities.STEED.getPath(), () -> EntityType.Builder.of(WitherSteed::new, MobCategory.MONSTER)
                .sized(1.5F, 2.1F).clientTrackingRange(10).build(HostEntities.STEED.toString()));
        CLERK = HostEntities.ENTITIES.register(HostEntities.CLERK.getPath(), () -> EntityType.Builder.of(SoulClerk::new, MobCategory.MONSTER)
                .sized(0.8F, 2.8F).clientTrackingRange(10).build(HostEntities.CLERK.toString()));
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(STEED.get(), WitherSteed.attributes().build());
            e.put(CLERK.get(), SoulClerk.attributes().build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.bfb.host.client.HostGeoRenderer.register(modBus));
    }
}
