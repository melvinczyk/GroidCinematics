package com.groid.cinematics.openhand;

import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.openhand.mob.Occultore;
import com.groid.cinematics.openhand.mob.OccultMob;
import com.groid.cinematics.openhand.mob.Seeping;
import com.groid.cinematics.openhand.mob.Weaver;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The Open Hand's own bodies (GeckoLib; only registered with GeckoLib installed): the Occultore, the Seeping and the Weaver, ported from the MIT-licensed mod
 * "Occult" (NOTICE-occult.txt). Models, textures and animations are under assets/groidcinematics/{geo,textures,animations}/entity/hand/&lt;name&gt;.
 */
public final class HandMobs {
    public record Kind(String name, RegistryObject<? extends EntityType<? extends Monster>> type, Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {}

    public static final List<Kind> KINDS = new ArrayList<>();
    public static RegistryObject<EntityType<Occultore>> OCCULTORE;
    public static RegistryObject<EntityType<Seeping>> SEEPING;
    public static RegistryObject<EntityType<Weaver>> WEAVER;

    private HandMobs() {}

    private static <T extends Monster> RegistryObject<EntityType<T>> reg(String name, EntityType.EntityFactory<T> f, float w, float h,
                                                                        Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {
        RegistryObject<EntityType<T>> ro = HostEntities.ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MONSTER)
                .sized(w, h).fireImmune().clientTrackingRange(10).build("groidcinematics:" + name));
        KINDS.add(new Kind(name, ro, attrs, scale, shadow));
        return ro;
    }

    public static void init(IEventBus modBus) {
        OCCULTORE = reg("occultore", Occultore::new, 0.9F, 2.6F, Occultore::attributes, 1.0F, 0.7F);
        SEEPING = reg("seeping", Seeping::new, 1.0F, 3.2F, Seeping::attributes, 1.0F, 0.8F);
        WEAVER = reg("weaver", Weaver::new, 2.4F, 3.4F, Weaver::attributes, 1.0F, 1.4F);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            for (Kind k : KINDS) e.put(k.type().get(), k.attrs().get().build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.openhand.client.HandRenderer.register(modBus));
    }

    /** A cult body by name, for the Calling; null if its mod's GeckoLib body is not registered. */
    public static EntityType<? extends OccultMob> byName(String name) {
        for (Kind k : KINDS) if (k.name().equals(name)) {
            @SuppressWarnings("unchecked")
            EntityType<? extends OccultMob> t = (EntityType<? extends OccultMob>) k.type().get();
            return t;
        }
        return null;
    }
}
