package com.groid.cinematics.memory.delve.draugr.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.delve.draugr.Cairnbearer;
import com.groid.cinematics.memory.delve.draugr.CairnChest;
import com.groid.cinematics.memory.delve.draugr.DraugrFoes;
import com.groid.cinematics.memory.delve.draugr.SkullHerald;
import com.groid.cinematics.memory.delve.foe.Foe;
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

/**
 * Draws the Draugr Barrow's mobs (memory/delve/draugr) at their render scale, with their glowmasks; hides the Skull Herald's head once it has
 * come off and the Cairnbearer's pack while its chest stands in the room. The geo is never scaled (docs/MOB_ART.md rule 12).
 */
public final class BarrowRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
    private final float scale;

    public BarrowRenderer(EntityRendererProvider.Context ctx, GeoModel<T> model, float scale, float shadow, boolean glow) {
        super(ctx, model);
        this.scale = scale;
        shadowRadius = shadow;
        if (glow) addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        ps.pushPose();
        ps.scale(scale, scale, scale);
        super.render(entity, yaw, partialTick, ps, buffers, light);
        ps.popPose();
    }

    @Override
    public void preRender(PoseStack pose, T e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int light, int overlay, float r, float g, float b, float a) {
        if (e instanceof SkullHerald h) model.getBone("Head").ifPresent(bone -> bone.setHidden(h.headless()));
        if (e instanceof Cairnbearer c) model.getBone("cairn_pack").ifPresent(bone -> bone.setHidden(!c.packed()));
        super.preRender(pose, e, model, buffers, buffer, isReRender, partialTick, light, overlay, r, g, b, a);
    }

    /** geo/animations/textures under a namespace and folder. */
    private static final class Model<T extends GeoEntity> extends GeoModel<T> {
        private final ResourceLocation geo, anim, tex;

        Model(ResourceLocation geo, ResourceLocation anim, ResourceLocation tex) {
            this.geo = geo;
            this.anim = anim;
            this.tex = tex;
        }

        static <T extends GeoEntity> Model<T> delve(String id) {
            return new Model<>(GroidCinematics.id("geo/delve/" + id + ".geo.json"), GroidCinematics.id("animations/delve/" + id + ".animation.json"),
                    GroidCinematics.id("textures/entity/delve/" + id + ".png"));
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

    private static <T extends Foe> BarrowRenderer<T> foe(EntityRendererProvider.Context c, String id, float scale, float shadow) {
        return new BarrowRenderer<>(c, Model.delve(id), scale, shadow, true);
    }

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DraugrFoes.DRAUGR_JARL.get(), c -> foe(c, "draugr_jarl", 1.3f, 0.7f));
        e.registerEntityRenderer(DraugrFoes.WRAITH_LORD.get(), c -> foe(c, "wraith_lord", 1.25f, 0.5f));
        e.registerEntityRenderer(DraugrFoes.FROST_VOLVA.get(), c -> foe(c, "frost_volva", 1.15f, 0.6f));
        e.registerEntityRenderer(DraugrFoes.SKULL_HERALD.get(), c -> foe(c, "skull_herald", 1.3f, 0.7f));
        e.registerEntityRenderer(DraugrFoes.HERALD_HEAD.get(), c -> foe(c, "herald_head", 1.3f, 0.3f));
        e.registerEntityRenderer(DraugrFoes.CAIRNBEARER.get(), c -> foe(c, "cairnbearer", 1.45f, 1.0f));
        e.registerEntityRenderer(DraugrFoes.CAIRN_CHEST.get(), c -> new BarrowRenderer<CairnChest>(c, new Model<>(
                new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_chest.geo.json"),
                new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr_chest.animation.json"),
                new ResourceLocation("mebahelcreaturesdraugr", "textures/block/draugr_chest_texture.png")), 1.0f, 0.6f, false));
    }
}
