package com.groid.cinematics.geckolib.host.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.geckolib.host.HostMobs;
import com.groid.cinematics.geckolib.host.KeptMob;
import com.groid.cinematics.geckolib.host.RiderBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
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
        super(ctx, model(name));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        shadowRadius = shadow;
    }

    /** The rider and its knight have a pale skin (and glow) for the Pale Rider: textures/entity/host/&lt;name&gt;_pale(.png|_glowmask.png). */
    private static <T extends KeptMob> DefaultedEntityGeoModel<T> model(String name) {
        String base = name.startsWith("pale_") ? name.substring(5) : name;                  // the pale entities share the rider's and the knight's geo and animations
        boolean riders = base.equals("soul_rider") || base.equals("soul_rider_knight");
        return new DefaultedEntityGeoModel<T>(GroidCinematics.id("host/" + base), true) {
            @Override
            public ResourceLocation getTextureResource(T a) {
                return riders && a instanceof RiderBoss b && b.isPale() ? GroidCinematics.id("textures/entity/host/" + base + "_pale.png") : super.getTextureResource(a);
            }
        };
    }

    /** The Pale Rider is a quarter larger than a Soul Rider (its hitbox with it). */
    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        boolean pale = entity instanceof RiderBoss b && b.isPale();
        if (pale) {
            poseStack.pushPose();
            poseStack.scale(1.25F, 1.25F, 1.25F);
        }
        if (pale) light = LightTexture.pack(Math.max(LightTexture.block(light), 10), Math.max(LightTexture.sky(light), 10));          // it is never lost in the dark
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
        if (pale) poseStack.popPose();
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
