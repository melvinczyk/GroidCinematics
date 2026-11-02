package com.groid.cinematics.added.slopstrocity.events.client;

import com.groid.cinematics.added.slopstrocity.content.client.model.boss.SlopstrocityModel;
import com.groid.cinematics.added.slopstrocity.content.client.model.misc.SlopstrocityGoopModel;
import com.groid.cinematics.added.slopstrocity.content.client.model.projectile.SlopstrocitySpitModel;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.boss.SlopstrocityRenderer;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.misc.SlopstrocityGoopRenderer;
import com.groid.cinematics.added.slopstrocity.content.client.renderer.projectile.SlopstrocitySpitRenderer;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;

public class SlopstrocityClientSetupEvents {
    @SubscribeEvent
    public static void onRegisterEntityLayerDefinitionsEvent(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SlopstrocityModel.LAYER_LOCATION, SlopstrocityModel::createBodyLayer);
        event.registerLayerDefinition(SlopstrocitySpitModel.LAYER_LOCATION, SlopstrocitySpitModel::createBodyLayer);
        event.registerLayerDefinition(SlopstrocityGoopModel.LAYER_LOCATION, SlopstrocityGoopModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterEntityRenderersEvent(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY.get(), SlopstrocityRenderer::new);
        event.registerEntityRenderer((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_SPIT.get(), SlopstrocitySpitRenderer::new);
        event.registerEntityRenderer((EntityType)SlopstrocityEntityTypes.SLOPSTROCITY_GOOP.get(), SlopstrocityGoopRenderer::new);
    }
}

