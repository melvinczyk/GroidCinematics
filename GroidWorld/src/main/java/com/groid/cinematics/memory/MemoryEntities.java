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

    /** The blacksmith, in the Memory Hall and the Delve (Dark Souls Expansion's model and idle). */
    public static final RegistryObject<EntityType<SmithNpc>> SMITH = ENTITIES.register("smith", () -> EntityType.Builder.<SmithNpc>of(SmithNpc::new, MobCategory.MISC)
            .sized(0.6F, 1.95F).fireImmune().clientTrackingRange(10).updateInterval(20).build("groidcinematics:smith"));

    /** The hall's portal (Tempad's Timedoor, ported): a picture only. */
    public static final RegistryObject<EntityType<MemoryPortal>> PORTAL = ENTITIES.register("memory_portal", () -> EntityType.Builder.<MemoryPortal>of(MemoryPortal::new, MobCategory.MISC)
            .sized(0.4F, 2.3F).fireImmune().noSave().clientTrackingRange(10).updateInterval(20).build("groidcinematics:memory_portal"));

    /** The orb laid on a hall altar: a picture only (OrbFx draws it turning in its tier's light). */
    public static final RegistryObject<EntityType<OrbDisplay>> ORB = ENTITIES.register("memory_orb_display", () -> EntityType.Builder.<OrbDisplay>of(OrbDisplay::new, MobCategory.MISC)
            .sized(0.4F, 0.8F).fireImmune().noSave().clientTrackingRange(10).updateInterval(20).build("groidcinematics:memory_orb_display"));

    private static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GroidCinematics.MOD_ID);
    /** A Memory Hall fight's daylight (docs/delve/MEMORY_HALL.md): no icon, no effect of its own; the client lights the world as by day while it lasts. */
    public static final RegistryObject<net.minecraft.world.effect.MobEffect> DAYLIGHT = EFFECTS.register("memory_daylight",
            () -> new net.minecraft.world.effect.MobEffect(net.minecraft.world.effect.MobEffectCategory.NEUTRAL, 0xF2C46D) {
                @Override
                public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() {
                    return new java.util.ArrayList<>();
                }
            });

    private MemoryEntities() {}

    static void init(IEventBus bus) {
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(SHY_GUY.get(), ShyGuy.attributes().build()));
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(SMITH.get(), SmithNpc.attributes().build()));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.SmithRenderer.register(bus));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.ShyGuyRenderer.register(bus));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.PortalFx.register(bus));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.OrbFx.register(bus));
    }
}
