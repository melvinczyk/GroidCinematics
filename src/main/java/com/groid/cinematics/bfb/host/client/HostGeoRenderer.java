package com.groid.cinematics.bfb.host.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.bfb.host.HostGeo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Draws a host body from tools/host_mobs' output: geo/entity/host/&lt;name&gt;.geo.json, its animations and texture, the soul-light
 * from the _glowmask full-bright. Its own death animation replaces vanilla's tipping over.
 */
public final class HostGeoRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    public HostGeoRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("host/" + name), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        shadowRadius = shadow;
    }

    @Override
    protected float getDeathMaxRotation(T animatable) {
        return 0F;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(HostGeo.STEED.get(), ctx -> new HostGeoRenderer<>(ctx, "wither_steed", 1.15F, 1.0F));
            e.registerEntityRenderer(HostGeo.CLERK.get(), ctx -> new HostGeoRenderer<>(ctx, "soul_clerk", 1.05F, 0.6F));
        });
    }
}
