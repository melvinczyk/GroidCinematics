package com.groid.cinematics.memory.client;

import com.groid.cinematics.memory.MemoryEntities;
import com.groid.cinematics.memory.OrbDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The orb laid on a Memory Hall altar ({@link OrbDisplay}), drawn the way a relic should be: it rises off the stone with a small overshoot, then floats, bobs and
 * sways facing the viewer, in a soft halo of its tier's light with a pool of the same light on the stone, two thin rings turning round it (an armillary) each
 * carrying a bead, and motes drifting up. Taken back it lifts and flares out. Everything but the item is additive and unlit, so it reads in the dark hall.
 * An <b>Unquiet</b> orb is grander: a larger halo breathing slowly inside a wide corona, a third ring, a larger orb, twice the motes and a spiral of sparks.
 */
public final class OrbFx {
    private OrbFx() {}

    public static void register(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(MemoryEntities.ORB.get(), Renderer::new));
    }

    /** Overshoots 1 and settles (the rise off the stone). */
    private static float back(float t) {
        float c = 1.9F, u = t - 1F;
        return 1F + (c + 1F) * u * u * u + c * u * u;
    }

    /** An Unquiet orb: drawn grander. */
    private static boolean grand(OrbDisplay e) {
        return e.item().getItem() instanceof com.groid.cinematics.memory.MemoryOrb o && o.unquiet;
    }

    /** The orb's centre above its feet: the rise, the float, and the lift when it is taken back. */
    private static float lift(OrbDisplay e, float age, float vt) {
        float rise = back(Mth.clamp(age / OrbDisplay.RISE, 0F, 1F));
        return 0.12F + 0.72F * rise + Mth.sin(age * 0.07F) * 0.06F + vt * vt * 0.7F;
    }

    // ---- motes: client particles round the orb, tier-coloured, a burst on arrival and on leaving ----

    public static void motes(OrbDisplay e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        var r = mc.level.random;
        int age = e.tickCount, end = e.endingAt();
        int rgb = e.color();
        Vector3f col = new Vector3f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
        double cx = e.getX(), cy = e.getY() + lift(e, age, end < 0 ? 0F : Mth.clamp((age - end) / (float) OrbDisplay.VANISH, 0F, 1F)) + 0.1, cz = e.getZ();
        boolean grand = grand(e);
        if (age == 1 || age == end + 1) {
            for (int i = 0; i < (grand ? 52 : 26); i++) {
                double a = r.nextDouble() * Math.PI * 2, s = 0.03 + r.nextDouble() * 0.05;
                mc.level.addParticle(ParticleTypes.END_ROD, cx, cy, cz, Math.cos(a) * s, (r.nextDouble() - 0.3) * 0.04, Math.sin(a) * s);
            }
        }
        if (end >= 0) return;
        if (grand) {                                                                       // Unquiet: a spiral of sparks winding up round it, and a mote every tick
            double a = age * 0.35;
            mc.level.addParticle(ParticleTypes.END_ROD, cx + Math.cos(a) * 0.7, cy - 0.35, cz + Math.sin(a) * 0.7, -Math.sin(a) * 0.02, 0.035, Math.cos(a) * 0.02);
            if (age % 3 == 0) mc.level.addParticle(ParticleTypes.REVERSE_PORTAL, cx + (r.nextDouble() - 0.5) * 0.8, cy + (r.nextDouble() - 0.5) * 0.6, cz + (r.nextDouble() - 0.5) * 0.8, 0, 0.01, 0);
        }
        if (grand || age % 2 == 0) {                                                       // a mote lifts off the ring and climbs
            double a = r.nextDouble() * Math.PI * 2, rad = 0.35 + r.nextDouble() * 0.3;
            mc.level.addParticle(new DustParticleOptions(col, 0.7F + r.nextFloat() * 0.5F), cx + Math.cos(a) * rad, cy - 0.4 + r.nextDouble() * 0.2, cz + Math.sin(a) * rad, 0, 0.02 + r.nextDouble() * 0.02, 0);
        }
        if (age % 9 == 0) mc.level.addParticle(ParticleTypes.END_ROD, cx + (r.nextDouble() - 0.5) * 0.6, cy - 0.3, cz + (r.nextDouble() - 0.5) * 0.6, 0, 0.012, 0);
    }

    // ---- the draw ----

    private static final class Renderer extends EntityRenderer<OrbDisplay> {
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public ResourceLocation getTextureLocation(OrbDisplay e) {
            return new ResourceLocation("groidcinematics", "");
        }

        @Override
        public boolean shouldRender(OrbDisplay e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
            return true;
        }

        @Override
        public void render(OrbDisplay e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
            if (e.item().isEmpty()) return;                                                       // its data (item, colour) has not arrived: drawing now flashes the default lavender
            float age = e.tickCount + pt;
            int end = e.endingAt();
            float vt = end < 0 ? 0F : Mth.clamp((age - end) / OrbDisplay.VANISH, 0F, 1F);
            int rgb = e.color();
            float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F;
            float k = Math.max(0.01F, Math.max(r, Math.max(g, b)));
            r = Math.min(1F, r / k * 0.85F + 0.15F);                                              // the colour at full strength, a little lifted toward white
            g = Math.min(1F, g / k * 0.85F + 0.15F);
            b = Math.min(1F, b / k * 0.85F + 0.15F);
            float arrive = Mth.clamp(age / OrbDisplay.RISE, 0F, 1F);
            float fade = (1F - vt) * (0.4F + 0.6F * arrive);                                      // dim when it lands, full once it floats; out as it goes
            float flare = vt > 0F ? Mth.sin(vt * Mth.PI) : 0F;                                    // a brief flash as it leaves
            boolean grand = grand(e);
            float pulse = grand ? 0.82F + 0.18F * Mth.sin(age * 0.09F) + 0.05F * Mth.sin(age * 0.31F) : 0.88F + 0.12F * Mth.sin(age * 0.17F);   // Unquiet: a slow deep breath
            float big = grand ? 1.35F : 1F;
            float y = lift(e, age, vt);
            VertexConsumer glow = buf.getBuffer(FxTypes.glow());

            ps.pushPose();                                                                        // the pool of light on the stone
            ps.translate(0, 0.03, 0);
            disc(glow, ps.last().pose(), 0.95F * big * pulse * (1F + flare * 0.6F), r, g, b, 0.38F * fade + flare * 0.3F);
            ps.popPose();

            ps.pushPose();
            ps.translate(0, y, 0);
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());                          // halo and the orb face the viewer
            if (grand) disc(glow, ps.last().pose(), 1.7F * (1.1F - 0.1F * pulse) * (1F + flare), r, g, b, 0.22F * fade + flare * 0.3F);   // the corona, breathing against the halo
            disc(glow, ps.last().pose(), (0.78F + flare * 1.1F) * big * pulse, r, g, b, 0.5F * fade + flare * 0.5F);
            disc(glow, ps.last().pose(), 0.34F * pulse, 1F, 1F, 1F, 0.28F * fade + flare * 0.4F);
            ps.popPose();

            for (int i = 0; i < (grand ? 3 : 2); i++) {                                           // two rings, tilted against each other, turning opposite ways; Unquiet: a third, wide and near level
                ps.pushPose();
                ps.translate(0, y, 0);
                ps.mulPose(Axis.YP.rotationDegrees((i == 1 ? -1 : 1) * age * (i == 0 ? 2.6F : i == 1 ? 3.4F : 1.5F)));
                ps.mulPose(Axis.XP.rotationDegrees(i == 0 ? 68F : i == 1 ? -52F : 14F));
                float rad = (i == 0 ? 0.62F : i == 1 ? 0.5F : 0.86F) * (grand ? 1.12F : 1F) * (1F + flare * 0.8F);
                ring(glow, ps.last().pose(), rad, grand ? 0.03F : 0.022F, r, g, b, (grand ? 0.75F : 0.55F) * fade + flare * 0.4F);
                ps.mulPose(Axis.YP.rotationDegrees(age * (i == 0 ? 7F : i == 1 ? -9F : 4F)));     // a bead riding the ring
                ps.translate(rad, 0, 0);
                ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
                disc(glow, ps.last().pose(), 0.075F, 1F, 1F, 1F, 0.9F * fade);
                disc(glow, ps.last().pose(), 0.2F, r, g, b, 0.35F * fade);
                ps.popPose();
            }

            ps.pushPose();                                                                        // the orb itself: faces the viewer, sways, breathes
            ps.translate(0, y, 0);
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            ps.mulPose(Axis.YP.rotationDegrees(Mth.sin(age * 0.06F) * 22F));
            ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.045F + 1F) * 7F + vt * 200F));
            float s = (grand ? 1.15F : 1F) * (0.45F + 0.4F * back(arrive)) * (1F + 0.035F * Mth.sin(age * 0.2F)) * (1F - vt * vt) * (1F + flare * 0.25F);
            ps.scale(s, s, s);
            if (!e.item().isEmpty())
                Minecraft.getInstance().getItemRenderer().renderStatic(e.item(), ItemDisplayContext.NONE, 0xF000F0, OverlayTexture.NO_OVERLAY, ps, buf, e.level(), e.getId());
            ps.popPose();

            ps.pushPose();                                                                        // a light over the sprite, so the orb burns from within even in the dark hall
            ps.translate(0, y, 0);
            ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
            ps.translate(0, 0, 0.1F);
            glow = buf.getBuffer(FxTypes.glow());                                         // a fresh consumer: the item's draw ended the old one, and writing to it breaks the frame (the portal's veil vanished)
            disc(glow, ps.last().pose(), 0.46F * big * pulse * (1F - vt), r, g, b, 0.62F * fade);
            disc(glow, ps.last().pose(), 0.24F * pulse * (1F - vt), 1F, 1F, 1F, 0.5F * fade);
            ps.popPose();
        }

        /** A soft disc facing +Z, bright in the middle and gone at the rim; drawn double-sided. */
        private static void disc(VertexConsumer c, Matrix4f m, float rad, float r, float g, float b, float a) {
            if (a <= 0.003F) return;
            int n = 28;
            for (int i = 0; i < n; i++) {
                float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
                float x0 = Mth.cos(a0) * rad, y0 = Mth.sin(a0) * rad, x1 = Mth.cos(a1) * rad, y1 = Mth.sin(a1) * rad;
                c.vertex(m, 0, 0, 0).color(r, g, b, a).endVertex();
                c.vertex(m, x0, y0, 0).color(r, g, b, 0F).endVertex();
                c.vertex(m, x1, y1, 0).color(r, g, b, 0F).endVertex();
                c.vertex(m, 0, 0, 0).color(r, g, b, a).endVertex();
                c.vertex(m, 0, 0, 0).color(r, g, b, a).endVertex();                              // the back
                c.vertex(m, x1, y1, 0).color(r, g, b, 0F).endVertex();
                c.vertex(m, x0, y0, 0).color(r, g, b, 0F).endVertex();
                c.vertex(m, 0, 0, 0).color(r, g, b, a).endVertex();
            }
        }

        /** A thin ring of half-width {@code w} in the XZ plane, brightest on its line and soft to both edges; double-sided. */
        private static void ring(VertexConsumer c, Matrix4f m, float rad, float w, float r, float g, float b, float a) {
            if (a <= 0.003F) return;
            int n = 48;
            for (int i = 0; i < n; i++) {
                float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
                float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                float tw = 0.55F + 0.45F * Mth.sin(a0 * 3F);                                     // it shimmers round its length
                for (int side = -1; side <= 1; side += 2) {
                    float in = rad + (side < 0 ? -w : 0), out = rad + (side < 0 ? 0 : w);
                    float ai = side < 0 ? 0F : a * tw, ao = side < 0 ? a * tw : 0F;
                    c.vertex(m, c0 * in, 0, s0 * in).color(r, g, b, ai).endVertex();
                    c.vertex(m, c1 * in, 0, s1 * in).color(r, g, b, ai).endVertex();
                    c.vertex(m, c1 * out, 0, s1 * out).color(r, g, b, ao).endVertex();
                    c.vertex(m, c0 * out, 0, s0 * out).color(r, g, b, ao).endVertex();
                    c.vertex(m, c0 * out, 0, s0 * out).color(r, g, b, ao).endVertex();           // the back
                    c.vertex(m, c1 * out, 0, s1 * out).color(r, g, b, ao).endVertex();
                    c.vertex(m, c1 * in, 0, s1 * in).color(r, g, b, ai).endVertex();
                    c.vertex(m, c0 * in, 0, s0 * in).color(r, g, b, ai).endVertex();
                }
            }
        }
    }
}
