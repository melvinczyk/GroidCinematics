package com.groid.cinematics.added.soulslike;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorClockRenderer;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorFirePillarRenderer;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorFireWaveRenderer;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorRenderer;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.melkor.item.MelkorItems;
import com.groid.cinematics.added.soulslike.nightlord.ForgeEventHandlers;
import com.groid.cinematics.added.soulslike.nightlord.attack.RosterValidator;
import com.groid.cinematics.added.soulslike.nightlord.client.EffectRenderer;
import com.groid.cinematics.added.soulslike.nightlord.client.NightLordRenderer;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.entity.ModEntities;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.item.ModItems;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * GROID: switches on the ported Souls Like Bosses (the Nightlord and Melkor, Eraser of Time; "Souls Like Bosses" by Johann, ported with his permission, ported from his Animated Java
 * datapack; docs/notices/NOTICE-soulslike.txt). His mod registered everything by annotation; here it is registered from {@code HandMobs.init}, which runs only with GeckoLib installed, so
 * nothing of his is class-loaded without it. His arenas are whole structures, never world-generated (memory bosses: {@code SoulsLikeArenas}).
 */
public final class SoulsLikeBoot {
    /** Whether the Souls Like bosses are registered (GeckoLib is installed). */
    public static boolean active;

    private SoulsLikeBoot() {}

    /** GROID: one of his client resources, kept apart under {@code soulslike/} after its first folder ({@code geo/x} is {@code geo/soulslike/x}: GeckoLib only reads {@code geo/} and {@code animations/}). */
    public static net.minecraft.resources.ResourceLocation res(String path) {
        int i = path.indexOf('/');
        return new net.minecraft.resources.ResourceLocation("groidcinematics", path.substring(0, i + 1) + "soulslike/" + path.substring(i + 1));
    }

    public static void init(IEventBus modBus) {
        active = true;
        ModEntities.ENTITY_TYPES.register(modBus);
        ModSounds.SOUND_EVENTS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        MelkorRegistry.ENTITY_TYPES.register(modBus);
        MelkorItems.ITEMS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NightLordConfig.SPEC, "groidcinematics-soulslike.toml");
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(RosterValidator::validate));
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(ModEntities.NIGHT_LORD.get(), NightLordEntity.createAttributes().build());
            e.put(MelkorRegistry.MELKOR.get(), MelkorEntity.createAttributes().build());
        });
        MinecraftForge.EVENT_BUS.register(ForgeEventHandlers.class);
        com.groid.cinematics.added.soulslike.cinder.CinderBoot.init(modBus);
        CineCommand.branch(SoulsLikeCommands::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
                e.registerEntityRenderer(ModEntities.NIGHT_LORD.get(), NightLordRenderer::new);
                e.registerEntityRenderer(ModEntities.VISUAL_EFFECT.get(), EffectRenderer::new);
                e.registerEntityRenderer(MelkorRegistry.MELKOR.get(), MelkorRenderer::new);
                e.registerEntityRenderer(MelkorRegistry.MELKOR_CLOCK.get(), MelkorClockRenderer::new);
                e.registerEntityRenderer(MelkorRegistry.MELKOR_FIRE_PILLAR.get(), MelkorFirePillarRenderer::new);
                e.registerEntityRenderer(MelkorRegistry.MELKOR_FIRE_WAVE.get(), MelkorFireWaveRenderer::new);
            });
            modBus.addListener((RegisterColorHandlersEvent.Item e) -> {
                e.register((stack, tint) -> -1, ModItems.NIGHTLORD_SPAWN_EGG.get());
                e.register((stack, tint) -> -1, MelkorItems.MELKOR_SPAWN_EGG.get());
            });
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.added.soulslike.melkor.client.MelkorTimeSkipOverlay.class);
        }
    }
}
