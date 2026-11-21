package com.groid.cinematics.added.saintsdragons;

import com.groid.cinematics.added.saintsdragons.client.renderer.draconianswarm.LatcherRenderer;
import com.groid.cinematics.added.saintsdragons.client.renderer.draconianswarm.WhettledRenderer;
import com.groid.cinematics.added.saintsdragons.client.renderer.draconianswarm.WingedRenderer;
import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Latcher;
import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Whettled;
import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Winged;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the Latcher, the Winged and the Whettled, the Draconian Swarm from Saint's Dragons by Leon Saint (MIT, 0.9.88; docs/notices/NOTICE-saintsdragons.txt), ported
 * alone: none of its dragons, items, the Draconian Nucleus that summoned them in waves, nor its config. They belong to the world after Azazel (the null mobs
 * that come through the cracks: docs/proposals/POST_AZAZEL.md). They come through the null cracks ({@link NullCracks}: 3-6 from a crack in the sky, now and then,
 * after Azazel) or by {@code /groid null summon}; {@code /groid null crack} opens a crack near the operator.
 */
public final class SaintsDragonsBoot {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<Latcher>> LATCHER = ENTITIES.register("latcher", () -> EntityType.Builder.of(Latcher::new, MobCategory.MONSTER)
            .sized(1.75F, 1.75F).clientTrackingRange(32).updateInterval(1).build("groidcinematics:latcher"));
    public static final RegistryObject<EntityType<Winged>> WINGED = ENTITIES.register("winged", () -> EntityType.Builder.of(Winged::new, MobCategory.MONSTER)
            .sized(1.5F, 1.5F).clientTrackingRange(32).updateInterval(1).build("groidcinematics:winged"));
    public static final RegistryObject<EntityType<Whettled>> WHETTLED = ENTITIES.register("whettled", () -> EntityType.Builder.of(Whettled::new, MobCategory.MONSTER)
            .sized(1.5F, 1.5F).clientTrackingRange(32).updateInterval(1).build("groidcinematics:whettled"));

    private SaintsDragonsBoot() {}

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        SwarmSounds.SOUND_EVENTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(LATCHER.get(), Latcher.createAttributes().build());
            e.put(WINGED.get(), Winged.createAttributes().build());
            e.put(WHETTLED.get(), Whettled.createAttributes().build());
        });
        CineCommand.branch(NullCommands::command);
        NullCracks.init();                       // the cracks in the sky that let them through (docs/proposals/BEAST_ECOLOGY.md)
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
                e.registerEntityRenderer(LATCHER.get(), LatcherRenderer::new);
                e.registerEntityRenderer(WINGED.get(), WingedRenderer::new);
                e.registerEntityRenderer(WHETTLED.get(), WhettledRenderer::new);
            });
        }
    }
}
