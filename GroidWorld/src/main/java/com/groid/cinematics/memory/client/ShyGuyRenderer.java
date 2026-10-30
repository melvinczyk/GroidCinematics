package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryEntities;
import com.groid.cinematics.memory.ShyGuy;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** The Shy Guy's body (assets/groidcinematics/{geo,animations,textures}/entity/labyrinth, tools/gen_shyguy.py): the bag over its head while it stalks, off when it chases. */
public final class ShyGuyRenderer extends GeoEntityRenderer<ShyGuy> {
    private static final ResourceLocation BARE = GroidCinematics.id("textures/entity/labyrinth/shy_guy.png"), BAGGED = GroidCinematics.id("textures/entity/labyrinth/shy_guy_bag.png");

    public ShyGuyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("labyrinth/shy_guy"), true));
        withScale(0.8F);
        shadowRadius = 0.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(ShyGuy e) {
        return e.mode() == 2 ? BARE : BAGGED;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(MemoryEntities.SHY_GUY.get(), ShyGuyRenderer::new));
    }
}
