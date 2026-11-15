package com.groid.cinematics.memory.delve.dwemer.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.delve.dwemer.BrassRoller;
import com.groid.cinematics.memory.delve.dwemer.Construct;
import com.groid.cinematics.memory.delve.dwemer.DwemerConstructs;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** A Dwemer construct: its geo, animations and texture under delve/&lt;id&gt;, its lit parts from the _glowmask; the Arbiter drawn at two thirds, a Roller by its size. */
public final class ConstructRenderer<T extends Construct> extends GeoEntityRenderer<T> {
    private final float scale;

    public ConstructRenderer(EntityRendererProvider.Context ctx, String id, float scale, float shadow) {
        super(ctx, new Model<>(id));
        this.scale = scale;
        shadowRadius = shadow;
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        float s = scale * (entity instanceof BrassRoller r ? 0.35f + 0.3f * r.size() : 1f);
        ps.pushPose();
        ps.scale(s, s, s);
        super.render(entity, yaw, partialTick, ps, buffers, light);
        ps.popPose();
    }

    private static final class Model<T extends Construct> extends GeoModel<T> {
        private final ResourceLocation geo, anim, tex;

        Model(String id) {
            geo = GroidCinematics.id("geo/delve/" + id + ".geo.json");
            anim = GroidCinematics.id("animations/delve/" + id + ".animation.json");
            tex = GroidCinematics.id("textures/entity/delve/" + id + ".png");
        }

        @Override
        public ResourceLocation getModelResource(T a) {
            return geo;
        }

        @Override
        public ResourceLocation getTextureResource(T a) {
            return tex;
        }

        @Override
        public ResourceLocation getAnimationResource(T a) {
            return anim;
        }

        /** A Roller's ball turns by the ground it covers (negative x is a forward roll), on top of whatever its move does. */
        @Override
        public void setCustomAnimations(T a, long id, AnimationState<T> state) {
            super.setCustomAnimations(a, id, state);
            if (!(a instanceof BrassRoller r) || !r.rolling()) return;
            CoreGeoBone body = getAnimationProcessor().getBone("body");
            if (body != null) body.setRotX(body.getRotX() - Mth.lerp(state.getPartialTick(), r.rollO, r.roll));
        }
    }

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DwemerConstructs.SPHERE_PRIME.get(), c -> new ConstructRenderer<>(c, "sphere_prime", 1.0f, 0.6f));
        e.registerEntityRenderer(DwemerConstructs.SPIDER_QUEEN.get(), c -> new ConstructRenderer<>(c, "spider_queen", 1.0f, 1.0f));
        e.registerEntityRenderer(DwemerConstructs.STEAM_BALLISTA.get(), c -> new ConstructRenderer<>(c, "steam_ballista", 1.3f, 0.8f));
        e.registerEntityRenderer(DwemerConstructs.BOLT_THROWER.get(), c -> new ConstructRenderer<>(c, "bolt_thrower", 0.8f, 0.6f));
        e.registerEntityRenderer(DwemerConstructs.ARBITER.get(), c -> new ConstructRenderer<>(c, "arbiter", 0.68f, 0.8f));
        e.registerEntityRenderer(DwemerConstructs.BRASS_ROLLER.get(), c -> new ConstructRenderer<>(c, "brass_roller", 1.0f, 0.5f));
    }
}
