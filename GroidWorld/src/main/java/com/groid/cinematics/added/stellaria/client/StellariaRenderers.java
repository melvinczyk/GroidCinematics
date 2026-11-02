package com.groid.cinematics.added.stellaria.client;

import com.groid.cinematics.added.stellaria.StellariaEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.function.Supplier;

/**
 * GROID: every Stellaria body is drawn by one table instead of their 57 renderer and model classes. Their shader work (skies, clouds, laser screens, trails,
 * Veil lights and particles) is not ported: each entity is its GeckoLib model, at their scale and offset, lit full bright as theirs were. Effect-only
 * entities (shatters, warnings, the invisible Messier) draw nothing; the stars are a flat billboard of their star texture.
 */
public final class StellariaRenderers {
    private StellariaRenderers() {}

    /** How a body turns: by its body yaw (mobs), or by its yaw and pitch (things in flight). */
    enum Turn { BODY, AIM }

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        geo(e, StellariaEntities.ZREGOS, "zregos_head", "zregos_head", "zregos_head", 3, 1.5F, Turn.AIM);
        geo(e, StellariaEntities.ZREGOS_BODY, "zregos_body", "zregos_body", null, 3, 0, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_TAIL, "zregos_tail", "zregos_tail", null, 3, 0, Turn.BODY);
        geo(e, StellariaEntities.CRYSTALIUS, "crystalius", "crystalius", "crystalius", 2, 0.5F, Turn.BODY);
        geo(e, StellariaEntities.COSMIC_SPIDER, "cosmic_spider", "cosmic_spider", "cosmic_spider", 2, 0.5F, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_SERVANT, "zregos_servant", "zregos_servant", "zregos_servant", 2, 0.5F, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_BOULDER_NORMAL, "zregos_boulders_normal", "zregos_boulders", "zregos_boulders_normal", 1, 4, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_BOULDER_SHATTERED, "zregos_boulders", "zregos_boulders", "zregos_boulders", 1, -1, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_MACE, "zregos_mace", "zregos_mace", "zregos_mace", 2, 2.5F, Turn.BODY);
        geo(e, StellariaEntities.EINFARBIG_STATUE, "einfarbig_statue", "einfarbig_statue", "einfarbig_statue", 3, 0, Turn.BODY);
        geo(e, StellariaEntities.EINFARBIG, "einfarbig", a -> a.getPhase() == 2 ? "einfarbig_mono" : "einfarbig", "einfarbig", 2, -4, Turn.BODY);   // monochrome in phase 2
        geo(e, StellariaEntities.STAR_PHANTOM, "star_phantom", "star_phantom", "star_phantom", 3, 5, Turn.BODY);
        geo(e, StellariaEntities.VOID_DEALER, "void_dealer", "void_dealer", "void_dealer", 5, 0, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_PROJECTILE, "zregos_projectile", "zregos_projectile", null, 1, 0, Turn.AIM);
        geo(e, StellariaEntities.ZREGOS_GHOST, "zregos_head", "zregos_head", "zergos_ghost", 4, 0, Turn.BODY);
        geo(e, StellariaEntities.ZREGOS_BOULDERS_CHAINS, "zregos_boulders_chains", "zregos_boulders_chains", "zregos_boulders_chains", 1, 0, Turn.AIM);
        geo(e, StellariaEntities.MACE_PROJECTILE, "mace_projectile", "mace_projectile", null, 1, 0, Turn.AIM);
        geo(e, StellariaEntities.ZREGOS_SERVANT_PROJECTILE, "zregos_servant_projectile", "zregos_servant_projectile", null, 3, 2.4F, Turn.AIM);
        geo(e, StellariaEntities.PLAYING_CARD_PROJECTILE, "playing_card_projectile", "playing_card_projectile", null, 1, 0, Turn.AIM);
        geo(e, StellariaEntities.BUNNY_HAT, "bunny_hat", "bunny_hat", "bunny_hat", 5, 0, Turn.BODY);
        geo(e, StellariaEntities.TNT_BUNNY, "tnt_bunny", "tnt_bunny", null, 1, 0, Turn.AIM);
        geo(e, StellariaEntities.HOLE_VORTEX, "bunny_hat", "hole_vortex", "bunny_hat", 1, 0, Turn.BODY);
        geo(e, StellariaEntities.VOID_SWORD, "void_sword", "void_sword", "void_sword", 1, 0, Turn.AIM);
        star(e, StellariaEntities.MESSIER_STAR, 1.5F);
        star(e, StellariaEntities.VOID_STAR, 2.5F);
        for (var t : new Supplier[] {StellariaEntities.MESSIER, StellariaEntities.ZREGOS_SHATTER, StellariaEntities.SPAWN_SHATTER, StellariaEntities.ZREGOS_PROJECTILE_LASER,
                StellariaEntities.VOID_LASER, StellariaEntities.VOID_LASER_WARN}) {
            @SuppressWarnings("unchecked") EntityType<Entity> type = (EntityType<Entity>) t.get();
            e.registerEntityRenderer(type, NoopRenderer::new);
        }
    }

    private static ResourceLocation rl(String path) {
        return new ResourceLocation("groidcinematics", path);
    }

    private static <T extends Entity & GeoAnimatable> void geo(EntityRenderersEvent.RegisterRenderers e, Supplier<EntityType<T>> type, String geo, String tex,
                                                            @Nullable String anim, float scale, float lift, Turn turn) {
        geo(e, type, geo, a -> tex, anim, scale, lift, turn);
    }

    private static <T extends Entity & GeoAnimatable> void geo(EntityRenderersEvent.RegisterRenderers e, Supplier<EntityType<T>> type, String geo,
                                                            java.util.function.Function<T, String> tex, @Nullable String anim, float scale, float lift, Turn turn) {
        GeoModel<T> model = new GeoModel<>() {
            public ResourceLocation getModelResource(T a) { return rl("geo/stellaria/" + geo + ".geo.json"); }
            public ResourceLocation getTextureResource(T a) { return rl("textures/stellaria/entity/" + tex.apply(a) + ".png"); }
            public ResourceLocation getAnimationResource(T a) { return anim == null ? null : rl("animations/stellaria/" + anim + ".animation.json"); }
        };
        e.registerEntityRenderer(type.get(), ctx -> new Body<>(ctx, model, scale, lift, turn));
    }

    static final class Body<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
        private final float scale, lift;
        private final Turn turn;

        Body(EntityRendererProvider.Context ctx, GeoModel<T> model, float scale, float lift, Turn turn) {
            super(ctx, model);
            this.scale = scale;
            this.lift = lift;
            this.turn = turn;
        }

        @Override
        protected void applyRotations(T a, PoseStack pose, float ageInTicks, float rotationYaw, float partialTick) {
            if (turn == Turn.BODY) {
                super.applyRotations(a, pose, ageInTicks, rotationYaw, partialTick);
                return;
            }
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.lerp(partialTick, a.yRotO, a.getYRot())));
            pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, a.xRotO, a.getXRot())));
        }

        @Override
        public void preRender(PoseStack pose, T a, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender, float partialTick,
                              int light, int overlay, float r, float g, float b, float alpha) {
            if (!isReRender) {
                pose.translate(0, lift, 0);
                pose.scale(scale, scale, scale);
            }
            super.preRender(pose, a, model, buffers, buffer, isReRender, partialTick, LightTexture.FULL_BRIGHT, overlay, r, g, b, alpha);
        }

        @Override
        public RenderType getRenderType(T a, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partialTick) {
            return RenderType.entityTranslucent(texture);
        }

        @Override
        public boolean shouldRender(T a, Frustum frustum, double x, double y, double z) {
            return true;                                                // theirs drew their giants however far off-screen their middle went
        }
    }

    private static <T extends Entity> void star(EntityRenderersEvent.RegisterRenderers e, Supplier<EntityType<T>> type, float size) {
        e.registerEntityRenderer(type.get(), ctx -> new Star<>(ctx, size));
    }

    /** A camera-facing quad of their star texture, full bright. */
    static final class Star<T extends Entity> extends EntityRenderer<T> {
        private static final ResourceLocation TEX = rl("textures/stellaria/entity/star_burst_1.png");
        private final float size;

        Star(EntityRendererProvider.Context ctx, float size) {
            super(ctx);
            this.size = size;
        }

        @Override
        public void render(T a, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.scale(size, size, size);
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            VertexConsumer v = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEX));
            corner(v, m, n, -0.5F, -0.5F, 0, 1);
            corner(v, m, n, 0.5F, -0.5F, 1, 1);
            corner(v, m, n, 0.5F, 0.5F, 1, 0);
            corner(v, m, n, -0.5F, 0.5F, 0, 0);
            pose.popPose();
        }

        private static void corner(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float u, float w) {
            v.vertex(m, x, y, 0).color(255, 255, 255, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(n, 0, 1, 0).endVertex();
        }

        @Override
        public ResourceLocation getTextureLocation(T a) {
            return TEX;
        }
    }
}
