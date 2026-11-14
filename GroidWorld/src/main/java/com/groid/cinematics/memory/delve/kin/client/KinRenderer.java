package com.groid.cinematics.memory.delve.kin.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.delve.kin.Gibbeted;
import com.groid.cinematics.memory.delve.kin.Hollowmaw;
import com.groid.cinematics.memory.delve.kin.KinFoes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws the wave-3 set mobs at their render scale (the geo is never scaled: docs/MOB_ART.md rule 12), with their glowmasks. */
public final class KinRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
    private final float scale;

    public KinRenderer(EntityRendererProvider.Context ctx, String id, float scale, float shadow, boolean glow) {
        super(ctx, new Model<>(id));
        this.scale = scale;
        shadowRadius = shadow;
        if (glow) addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        float s = scale * (entity instanceof Hollowmaw h ? h.growth() : 1f);
        ps.pushPose();
        ps.scale(s, s, s);
        super.render(entity, yaw, partialTick, ps, buffers, light);
        ps.popPose();
    }

    @Override
    public void preRender(PoseStack pose, T e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int light, int overlay, float r, float g, float b, float a) {
        if (e instanceof Gibbeted gb) model.getBone("rope").ifPresent(bone -> bone.setHidden(!gb.hanging()));
        if (e instanceof Hollowmaw h) model.getBone("bodyfed1").ifPresent(bone -> bone.setHidden(h.meals() == 0));
        super.preRender(pose, e, model, buffers, buffer, isReRender, partialTick, light, overlay, r, g, b, a);
    }

    private static final class Model<T extends GeoEntity> extends GeoModel<T> {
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
    }

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(KinFoes.SHRIEKWING.get(), c -> new KinRenderer<>(c, "shriekwing", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.RESONANT_CUSTODIAN.get(), c -> new KinRenderer<>(c, "resonant_custodian", 0.6f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.GIBBETED.get(), c -> new KinRenderer<>(c, "gibbeted", 1.0f, 0.4f, false));
        e.registerEntityRenderer(KinFoes.ECHO_RELIQUARY.get(), c -> new KinRenderer<>(c, "echo_reliquary", 1.5f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.HOLLOWMAW.get(), c -> new KinRenderer<>(c, "hollowmaw", 1.7f, 1.4f, true));
        e.registerEntityRenderer(KinFoes.ASPIS_TWIN_SHIELD.get(), c -> new KinRenderer<>(c, "aspis_twin_shield", 0.62f, 0.6f, false));
        e.registerEntityRenderer(KinFoes.STYMPHALIAN_HARPY.get(), c -> new KinRenderer<>(c, "stymphalian_harpy", 0.75f, 0.4f, false));
        e.registerEntityRenderer(KinFoes.BRONZE_CICADA.get(), c -> new KinRenderer<>(c, "bronze_cicada", 1.2f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.MAZE_SCORPION.get(), c -> new KinRenderer<>(c, "maze_scorpion", 1.2f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.ARACHNE.get(), c -> new KinRenderer<>(c, "arachne", 2.2f, 1.6f, true));
        e.registerEntityRenderer(KinFoes.ARC_SPIDER.get(), c -> new KinRenderer<>(c, "arc_spider", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.COFFER_MIMIC.get(), c -> new KinRenderer<>(c, "coffer_mimic", 1.3f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.DWARVEN_BELLOWS.get(), c -> new KinRenderer<>(c, "dwarven_bellows", 0.85f, 0.5f, true));
        e.registerEntityRenderer(KinFoes.CRUCIBLE_GUARDIAN.get(), c -> new KinRenderer<>(c, "crucible_guardian", 1.0f, 1.0f, true));
        e.registerEntityRenderer(KinFoes.PRESSURE_JUNCTION.get(), c -> new KinRenderer<>(c, "pressure_junction", 1.4f, 0.8f, true));
        e.registerEntityRenderer(KinFoes.ISOTOPE_LUGGER.get(), c -> new KinRenderer<>(c, "isotope_lugger", 1.0f, 0.6f, true));
        e.registerEntityRenderer(KinFoes.ROD_SLINGER.get(), c -> new KinRenderer<>(c, "rod_slinger", 1.0f, 0.4f, true));
        e.registerEntityRenderer(KinFoes.FALLOUT_FLY.get(), c -> new KinRenderer<>(c, "fallout_fly", 1.6f, 0.3f, true));
        e.registerEntityRenderer(KinFoes.SULFUR_SHELLBACK.get(), c -> new KinRenderer<>(c, "sulfur_shellback", 1.0f, 0.7f, true));
        e.registerEntityRenderer(KinFoes.FALLOUT_INCARNATION.get(), c -> new KinRenderer<>(c, "fallout_incarnation", 0.9f, 1.2f, true));
    }
}
