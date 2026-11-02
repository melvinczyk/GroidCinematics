package com.groid.cinematics.added.devourer.client;

import com.groid.cinematics.added.devourer.client.overlay.BossQuoteOverlay;
import com.groid.cinematics.added.devourer.client.overlay.BossRadarOverlay;
import com.groid.cinematics.added.devourer.client.overlay.CosmicBossBar;
import com.groid.cinematics.added.devourer.client.overlay.CosmicFlameHudOverlay;
import com.groid.cinematics.added.devourer.client.overlay.SpaceFractureOverlay;
import com.groid.cinematics.added.devourer.client.overlay.VoidVignetteOverlay;
import com.groid.cinematics.added.devourer.client.render.CosmicWormRitualRenderer;
import com.groid.cinematics.added.devourer.client.render.DevourerHeadRenderer;
import com.groid.cinematics.added.devourer.client.render.DevourerSegmentRenderer;
import com.groid.cinematics.added.devourer.client.render.DevourerTailRenderer;
import com.groid.cinematics.added.devourer.client.render.DogFireballRenderer;
import com.groid.cinematics.added.devourer.client.render.DraconicSoulFragmentRenderer;
import com.groid.cinematics.added.devourer.client.render.LaserVolleyRenderer;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            EntityRenderers.register((EntityType)((EntityType)ModEntities.HEAD.get()), DevourerHeadRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.SEGMENT.get()), DevourerSegmentRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.TAIL.get()), DevourerTailRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.VOLLEY.get()), LaserVolleyRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.FIREBALL.get()), DogFireballRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.RITUAL.get()), CosmicWormRitualRenderer::new);
            EntityRenderers.register((EntityType)((EntityType)ModEntities.SOUL_FRAGMENT.get()), DraconicSoulFragmentRenderer::new);
        });
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("void_vignette", (IGuiOverlay)VoidVignetteOverlay.INSTANCE);
        event.registerAboveAll("cosmic_boss_bar", (IGuiOverlay)CosmicBossBar.INSTANCE);
        event.registerAboveAll("cosmic_flame", (IGuiOverlay)CosmicFlameHudOverlay.INSTANCE);
        event.registerAboveAll("boss_radar", (IGuiOverlay)BossRadarOverlay.INSTANCE);
        event.registerAboveAll("space_fracture", (IGuiOverlay)SpaceFractureOverlay.INSTANCE);
        event.registerAboveAll("boss_quote", (IGuiOverlay)BossQuoteOverlay.INSTANCE);
    }
}

