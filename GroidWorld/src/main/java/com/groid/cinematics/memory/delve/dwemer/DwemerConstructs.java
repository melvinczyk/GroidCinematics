package com.groid.cinematics.memory.delve.dwemer;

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

/**
 * The Dwemer Ruin's constructs (docs/delve/SETS.md): four minibosses built on the Mebahel automatons (their models with parts added, their own
 * moves) and the Brass Roller. Models, textures and animations: assets/groidcinematics/{geo,animations,textures/entity}/delve/&lt;id&gt;, made in
 * Blockbench by tools/bb_dwemer.py.
 */
public final class DwemerConstructs {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);

    public static final RegistryObject<EntityType<SpherePrime>> SPHERE_PRIME = TYPES.register("sphere_prime",
            () -> EntityType.Builder.of(SpherePrime::new, MobCategory.MONSTER).sized(0.9f, 2.6f).clientTrackingRange(10).build("sphere_prime"));
    public static final RegistryObject<EntityType<SpiderQueen>> SPIDER_QUEEN = TYPES.register("spider_queen",
            () -> EntityType.Builder.of(SpiderQueen::new, MobCategory.MONSTER).sized(1.8f, 1.9f).clientTrackingRange(10).build("spider_queen"));
    public static final RegistryObject<EntityType<SteamBallista>> STEAM_BALLISTA = TYPES.register("steam_ballista",
            () -> EntityType.Builder.of(SteamBallista::new, MobCategory.MONSTER).sized(1.3f, 1.4f).clientTrackingRange(10).build("steam_ballista"));
    public static final RegistryObject<EntityType<BoltThrower>> BOLT_THROWER = TYPES.register("bolt_thrower",
            () -> EntityType.Builder.of(BoltThrower::new, MobCategory.MONSTER).sized(0.95f, 1.0f).clientTrackingRange(10).build("bolt_thrower"));
    public static final RegistryObject<EntityType<Arbiter>> ARBITER = TYPES.register("arbiter",
            () -> EntityType.Builder.of(Arbiter::new, MobCategory.MONSTER).sized(1.2f, 2.8f).clientTrackingRange(10).build("arbiter"));
    public static final RegistryObject<EntityType<BrassRoller>> BRASS_ROLLER = TYPES.register("brass_roller",
            () -> EntityType.Builder.of(BrassRoller::new, MobCategory.MONSTER).sized(0.8f, 0.75f).clientTrackingRange(8).build("brass_roller"));

    private DwemerConstructs() {}

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(DwemerConstructs::attributes);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.<net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers>addListener(com.groid.cinematics.memory.delve.dwemer.client.ConstructRenderer::register));
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(SPHERE_PRIME.get(), SpherePrime.attributes().build());
        e.put(SPIDER_QUEEN.get(), SpiderQueen.attributes().build());
        e.put(STEAM_BALLISTA.get(), SteamBallista.attributes().build());
        e.put(BOLT_THROWER.get(), BoltThrower.attributes().build());
        e.put(ARBITER.get(), Arbiter.attributes().build());
        e.put(BRASS_ROLLER.get(), BrassRoller.attributes().build());
    }
}
