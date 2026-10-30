package com.groid.cinematics.compat.holyhell;

import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.openhand.calling.Calling;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * HolyHell (only loaded with it installed): its mobs, subclassed, recoloured at run time in the cult's crimson and gold (nothing of HolyHell's art is shipped:
 * {@code client/CultSkins}), with behaviour of the cult's own: the Seraph, the Zealot, the Offering, the Veilkeeper and the Penitent. They give the altars their
 * veil ({@link Veil}) and their land ({@link Region}). docs/AGE_OF_THE_OPEN_HAND.md section 10.
 */
public final class HolyHellCompat {
    public static RegistryObject<EntityType<Seraph>> SERAPH;
    public static RegistryObject<EntityType<Zealot>> ZEALOT;
    public static RegistryObject<EntityType<Offering>> OFFERING;
    public static RegistryObject<EntityType<Veilkeeper>> VEILKEEPER;
    public static RegistryObject<EntityType<Penitent>> PENITENT;

    private HolyHellCompat() {}

    private static <T extends Mob> RegistryObject<EntityType<T>> reg(String name, EntityType.EntityFactory<T> f, float w, float h, int range) {
        return HostEntities.ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MONSTER).sized(w, h).fireImmune().clientTrackingRange(range)
                .build("groidcinematics:" + name));
    }

    public static void init(IEventBus modBus) {
        SERAPH = reg("seraph", Seraph::new, 1.6F, 2.4F, 16);
        ZEALOT = reg("zealot", Zealot::new, 1.3F, 1.6F, 10);
        OFFERING = reg("offering", Offering::new, 0.9F, 0.9F, 12);
        VEILKEEPER = reg("veilkeeper", Veilkeeper::new, 1.2F, 1.6F, 12);
        PENITENT = reg("penitent", Penitent::new, 1.0F, 2.8F, 10);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SERAPH.get(), Seraph.attributes().build());
            e.put(ZEALOT.get(), Zealot.attributes().build());
            e.put(OFFERING.get(), Offering.attributes().build());
            e.put(VEILKEEPER.get(), Veilkeeper.attributes().build());
            e.put(PENITENT.get(), Penitent.attributes().build());
        });
        Calling.hooks = Veil.INSTANCE;
        CultCommands.init();
        MinecraftForge.EVENT_BUS.register(Veil.class);
        MinecraftForge.EVENT_BUS.register(Region.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.holyhell.client.CultRenderers.register(modBus));
    }
}
