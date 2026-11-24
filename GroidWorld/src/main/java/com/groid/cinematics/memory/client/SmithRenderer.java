package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryEntities;
import com.groid.cinematics.memory.SmithNpc;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** The blacksmith's body: Dark Souls Expansion's blacksmith model and idle (assets/groidcinematics/.../entity/memory/smith). */
public final class SmithRenderer extends GeoEntityRenderer<SmithNpc> {
    public SmithRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("memory/smith"), false));
        shadowRadius = 0.5F;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(MemoryEntities.SMITH.get(), SmithRenderer::new));
    }
}
