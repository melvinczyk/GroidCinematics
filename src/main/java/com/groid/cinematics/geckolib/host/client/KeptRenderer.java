package com.groid.cinematics.geckolib.host.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.geckolib.host.HostMobs;
import com.groid.cinematics.geckolib.host.KeptMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws one of the kept from its geo/animations/texture under entity/host/&lt;name&gt;, the soul-light from its _glowmask full-bright. */
public final class KeptRenderer<T extends KeptMob> extends GeoEntityRenderer<T> {
    public KeptRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("host/" + name), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        shadowRadius = shadow;
    }

    @Override
    protected float getDeathMaxRotation(T animatable) {
        return 0F;                                    // its own death animation, not vanilla's tipping over
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            for (HostMobs.Kind k : HostMobs.KINDS)
                e.registerEntityRenderer((EntityType<KeptMob>) k.type().get(), ctx -> new KeptRenderer<>(ctx, k.name(), k.scale(), k.shadow()));
        });
    }
}
