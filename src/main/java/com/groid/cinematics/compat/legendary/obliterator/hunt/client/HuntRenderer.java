package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.legendary.obliterator.hunt.HuntEntities;
import com.groid.cinematics.compat.legendary.obliterator.hunt.HuntMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws a Hunt mob from entity/hunt/&lt;name&gt; (geo, texture, animations), its lantern and iris full-bright from the _glowmask. */
public final class HuntRenderer extends GeoEntityRenderer<HuntMob> {
    public HuntRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hunt/" + name), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        shadowRadius = shadow;
    }

    @Override
    protected float getDeathMaxRotation(HuntMob animatable) {
        return 0F;                                    // its own death animation
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            if (!HuntEntities.available()) return;
            e.registerEntityRenderer((EntityType<HuntMob>) HuntEntities.type(HuntEntities.LANCE), ctx -> new HuntRenderer(ctx, HuntEntities.LANCE, 0.8F, 0.9F));
            e.registerEntityRenderer((EntityType<HuntMob>) HuntEntities.type(HuntEntities.DRONE), ctx -> new HuntRenderer(ctx, HuntEntities.DRONE, 0.9F, 0.3F));
        });
    }
}
