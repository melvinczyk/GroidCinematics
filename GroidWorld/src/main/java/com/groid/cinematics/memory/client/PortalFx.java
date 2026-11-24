package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryEntities;
import com.groid.cinematics.memory.MemoryPortal;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;

import java.io.IOException;

/**
 * The Memory Hall's portal, Tempad's Timedoor ported (Tempad 2.3.4 by CodexAdrian, in the pack; shaders and renderer rebuilt here with Forge events in place of its
 * two mixins). The doorway is a box of lit edges drawn by a core shader into a side target; a post pass then blurs and shifts the world behind it and adds the box,
 * and a filter pass keeps only what the world's depth does not hide. A doorway opens and closes in {@link MemoryPortal#ANIMATION} ticks.
 */
public final class PortalFx {
    private static final ResourceLocation BLUR = GroidCinematics.id("shaders/post/memory_portal_blur.json");
    private static ShaderInstance shader;
    private static PostChain chain;
    private static PostPass filter;
    private static RenderTarget blurTarget, swapTarget;
    /** Set once a portal has drawn this frame: the passes run only then (an idle hall costs nothing). */
    private static boolean drawn;

    private PortalFx() {}

    public static void register(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(MemoryEntities.PORTAL.get(), Renderer::new));
        bus.addListener((RegisterShadersEvent e) -> {
            try {
                e.registerShader(new ShaderInstance(e.getResourceProvider(), GroidCinematics.id("memory_portal"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP), s -> shader = s);
            } catch (IOException ex) {
                GroidCinematics.LOG.error("[portal] cannot load its shader", ex);
            }
        });
        bus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) PortalFx::reload));
        MinecraftForge.EVENT_BUS.addListener(PortalFx::stage);
    }

    private static void reload(ResourceManager rm) {
        Minecraft mc = Minecraft.getInstance();
        if (chain != null) chain.close();
        if (swapTarget != null) swapTarget.destroyBuffers();
        if (filter != null) filter.close();
        chain = null;
        filter = null;
        blurTarget = swapTarget = null;
        try {
            chain = new PostChain(mc.getTextureManager(), rm, mc.getMainRenderTarget(), BLUR);
            int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
            chain.resize(w, h);
            blurTarget = chain.getTempTarget("blur_target");
            swapTarget = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            filter = new PostPass(rm, GroidCinematics.id("memory_portal_filter").toString(), blurTarget, swapTarget);
            RenderTarget main = mc.getMainRenderTarget();
            filter.addAuxAsset("DiffuseDepthSampler", blurTarget::getDepthTextureId, blurTarget.width, blurTarget.height);
            filter.addAuxAsset("WorldDepthSampler", main::getDepthTextureId, main.width, main.height);
        } catch (IOException | RuntimeException ex) {
            GroidCinematics.LOG.error("[portal] cannot load its blur pass", ex);
            chain = null;
            blurTarget = null;
            filter = null;
        }
    }

    /** The window changed size: the side targets follow (done lazily, before the passes run). */
    private static void fit() {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
        if (blurTarget != null && (blurTarget.width != w || blurTarget.height != h)) reload(mc.getResourceManager());
    }

    /**
     * Tempad ran the filter just before the clouds and the blur chain right after the level, before the screen's own effects. The same here, at the
     * nearest Forge stages: after the particles the box is kept where nothing hides it, after the level the world behind it is blurred.
     */
    private static void stage(RenderLevelStageEvent e) {
        if (chain == null || blurTarget == null || filter == null || !drawn) return;
        Minecraft mc = Minecraft.getInstance();
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            RenderTarget main = mc.getMainRenderTarget();
            filter.setOrthoMatrix(new Matrix4f().setOrtho(0, main.width, main.height, 0, 0.1F, 1000));
            filter.process(mc.getFrameTime());
            main.bindWrite(false);
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            drawn = false;
            chain.process(mc.getFrameTime());
            blurTarget.clear(Minecraft.ON_OSX);
            mc.getMainRenderTarget().bindWrite(false);
        }
    }

    // ---- the draw ----

    /** Tempad's render type: translucent, no cull, drawn into the side target. */
    private static final class Type extends RenderType {
        private Type(String n, VertexFormat f, VertexFormat.Mode m, int b, boolean a, boolean s, Runnable set, Runnable clear) {
            super(n, f, m, b, a, s, set, clear);
        }

        static final RenderType BLUR = create("groidcinematics_memory_portal", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, true,
                CompositeState.builder().setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(NO_LIGHTMAP).setLayeringState(NO_LAYERING)
                        .setShaderState(new ShaderStateShard(() -> shader))
                        .setOutputState(new OutputStateShard("groidcinematics_portal_target", () -> {
                            if (blurTarget != null) blurTarget.bindWrite(false);
                        }, () -> Minecraft.getInstance().getMainRenderTarget().bindWrite(false))).createCompositeState(false));
    }

    private static final int UV00 = LightTexture.pack(0, 0), UV01 = LightTexture.pack(0, 1), UV10 = LightTexture.pack(1, 0), UV11 = LightTexture.pack(1, 1);

    private static final class Renderer extends EntityRenderer<MemoryPortal> {
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public ResourceLocation getTextureLocation(MemoryPortal e) {
            return new ResourceLocation("groidcinematics", "");
        }

        @Override
        public boolean shouldRender(MemoryPortal e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
            return true;
        }

        @Override
        public void render(MemoryPortal e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
            if (chain == null || shader == null) return;
            fit();
            float sz = e.scale(), full = MemoryPortal.HEIGHT * sz;
            float w = MemoryPortal.WIDTH * sz, h = full, d = MemoryPortal.DEPTH * sz, low = 0.2F * full / 2.3F;
            int closing = e.closingTime(), len = MemoryPortal.ANIMATION, half = len / 2, age = e.tickCount;
            float t = (age + pt) / len;
            if (age < half) {                                                         // opens: a thin line widens, then rises
                w = Mth.lerp(t * 2, 0, w);
                h = low;
            }
            if (age >= half && age < len) h = Mth.lerp((t - 0.5F) * 2, low, h);
            if (closing != -1) {
                if (age > closing && age < closing + half) h = Mth.lerp(1 - (t - closing / (float) len) * 2, low, h);
                if (age >= closing + half) {
                    w = Mth.lerp(1 - ((t - closing / (float) len) - 0.5F) * 2, 0, w);
                    h = low;
                }
            }
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
            ps.translate(0, full * 0.5F, 0);
            if (w >= 0) box(ps.last().pose(), buf, w, h, d, e.color());
            float vis = Mth.clamp(age < len ? t : 1F, 0F, 1F);
            if (closing != -1) vis = Mth.clamp(1F - (age + pt - closing) / len, 0F, 1F);
            aura(ps.last().pose(), buf, e.color(), vis, age + pt, sz);
            ps.popPose();
            drawn = true;
        }

        /**
         * The light it throws, drawn into the world (additive, unlit, soft to the rim): a tall backlight behind the doorway and a long pool of it on the floor
         * the delver walks across. In the dark hall this is what lights the way.
         */
        private static void aura(Matrix4f m, MultiBufferSource buf, int rgb, float vis, float time, float sz) {
            if (vis <= 0.01F) return;
            float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F, k = Math.max(0.01F, Math.max(r, Math.max(g, b)));
            r = Math.min(1F, r / k * 0.8F + 0.2F);
            g = Math.min(1F, g / k * 0.8F + 0.2F);
            b = Math.min(1F, b / k * 0.8F + 0.2F);
            float pulse = 0.85F + 0.15F * Mth.sin(time * 0.11F) + 0.05F * Mth.sin(time * 0.37F);
            VertexConsumer c = buf.getBuffer(FxTypes.glow());
            float hh = MemoryPortal.HEIGHT * sz * 0.5F;
            fan(c, m, 0, 0, -0.35F * sz, 4.6F * sz, 0, 0, 0, hh * 1.25F, 0, r, g, b, 0.30F * vis * pulse);                       // backlight
            fan(c, m, 0, -hh + 0.03F, 1.9F * sz, 3.3F * sz, 0, 0, 0, 0, 4.4F * sz, r, g, b, 0.42F * vis * pulse);                      // the pool on the floor in front
            fan(c, m, 0, -hh + 0.04F, 0.2F * sz, 2.6F * sz, 0, 0, 0, 0, 1.6F * sz, 1F, 1F, 1F, 0.16F * vis * pulse);                   // its bright heart at the threshold
        }

        /** An ellipse about {@code c} spanned by the vectors {@code u} and {@code v}: opaque-ish in the middle, nothing at the rim; both faces. */
        private static void fan(VertexConsumer vc, Matrix4f m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, float r, float g, float b, float a) {
            int n = 36;
            for (int i = 0; i < n; i++) {
                float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                float x0 = cx + ux * c0 + vx * s0, y0 = cy + uy * c0 + vy * s0, z0 = cz + uz * c0 + vz * s0;
                float x1 = cx + ux * c1 + vx * s1, y1 = cy + uy * c1 + vy * s1, z1 = cz + uz * c1 + vz * s1;
                vc.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
                vc.vertex(m, x0, y0, z0).color(r, g, b, 0F).endVertex();
                vc.vertex(m, x1, y1, z1).color(r, g, b, 0F).endVertex();
                vc.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
                vc.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
                vc.vertex(m, x1, y1, z1).color(r, g, b, 0F).endVertex();
                vc.vertex(m, x0, y0, z0).color(r, g, b, 0F).endVertex();
                vc.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
            }
        }

        /** A box {@code w x h x d} about the origin, every face a quad whose UV0 carries its half extents and UV2 its corner (the shader lights the edges). */
        private static void box(Matrix4f m, MultiBufferSource buf, float w, float h, float d, int rgb) {
            float x = w * 0.5F, y = h * 0.5F, z = d * 0.5F;
            VertexConsumer c = buf.getBuffer(Type.BLUR);
            float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F, k = Math.max(0.01F, Math.max(r, Math.max(g, b)));
            r /= k;                                                                   // the brightest channel at 1: the blur pass reads the rim off it
            g /= k;
            b /= k;
            face(c, m, r, g, b, x, y, new float[][]{{-x, y, -z}, {-x, -y, -z}, {x, -y, -z}, {x, y, -z}});             // front and back: half width, half height
            face(c, m, r, g, b, x, y, new float[][]{{x, y, z}, {x, -y, z}, {-x, -y, z}, {-x, y, z}});
            face(c, m, r, g, b, z, y, new float[][]{{-x, y, z}, {-x, -y, z}, {-x, -y, -z}, {-x, y, -z}});             // sides: half depth, half height
            face(c, m, r, g, b, z, y, new float[][]{{x, y, -z}, {x, -y, -z}, {x, -y, z}, {x, y, z}});
            face(c, m, r, g, b, x, z, new float[][]{{-x, y, z}, {-x, y, -z}, {x, y, -z}, {x, y, z}});                // top and bottom: half width, half depth
            face(c, m, r, g, b, x, z, new float[][]{{-x, -y, -z}, {-x, -y, z}, {x, -y, z}, {x, -y, -z}});
        }

        private static void face(VertexConsumer c, Matrix4f m, float r, float g, float b, float ua, float ub, float[][] v) {
            int[] corner = {UV00, UV01, UV11, UV10};
            for (int i = 0; i < 4; i++) c.vertex(m, v[i][0], v[i][1], v[i][2]).color(r, g, b, 1F).uv(ua, ub).uv2(corner[i]).endVertex();
        }
    }
}
