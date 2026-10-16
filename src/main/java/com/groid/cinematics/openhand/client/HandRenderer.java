package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.HandMobs;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws one of the cult's bodies from its geo, animations and texture under entity/hand/&lt;name&gt;. */
public final class HandRenderer<T extends OccultMob> extends GeoEntityRenderer<T> {
    public HandRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hand/" + name), true));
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
            for (HandMobs.Kind k : HandMobs.KINDS)
                e.registerEntityRenderer((EntityType<OccultMob>) k.type().get(), ctx -> new HandRenderer<>(ctx, k.name(), k.scale(), k.shadow()));
        });
    }
}
