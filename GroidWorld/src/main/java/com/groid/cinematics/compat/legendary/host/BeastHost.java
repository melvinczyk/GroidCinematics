package com.groid.cinematics.compat.legendary.host;

import com.groid.cinematics.helvar.army.HostEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/** The Withered Beast: registered with Legendary Monsters (it wears that mod's Withered Abomination). */
public final class BeastHost {
    public static RegistryObject<EntityType<WitheredBeast>> BEAST;

    private BeastHost() {}

    public static void init(IEventBus modBus) {
        BEAST = HostEntities.ENTITIES.register(HostEntities.BEAST.getPath(), () -> EntityType.Builder.of(WitheredBeast::new, MobCategory.MONSTER)
                .sized(2.4F, 3.2F).clientTrackingRange(10).build(HostEntities.BEAST.toString()));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BEAST.get(), WitheredBeast.attributes().build()));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BeastRenderer.register(modBus));
    }
}
