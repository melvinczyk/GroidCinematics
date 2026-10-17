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
    /** Bodies whose glow mask has no lit pixel (the Believer's): drawn without the glow layer. */
    private static final java.util.Set<String> NO_GLOW = java.util.Set.of("believer");

    public HandRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hand/" + name), true));
        if (!NO_GLOW.contains(name)) addRenderLayer(new AutoGlowingGeoLayer<>(this));   // GeckoLib refuses (crashes on) an empty glow mask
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
            e.registerEntityRenderer(HandMobs.STATUE.get(), AltarStatueRenderer::new);
            e.registerEntityRenderer(HandMobs.CHARIOT.get(), ChariotRenderer::new);
            for (HandMobs.Kind k : HandMobs.KINDS)
                e.registerEntityRenderer((EntityType<OccultMob>) k.type().get(), ctx -> new HandRenderer<>(ctx, k.name(), k.scale(), k.shadow()));
        });
    }
}
