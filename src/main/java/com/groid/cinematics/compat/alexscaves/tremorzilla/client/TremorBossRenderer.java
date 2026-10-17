package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.model.TremorzillaBeamModel;
import com.github.alexmodguy.alexscaves.client.model.TremorzillaModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.entity.TremorzillaRenderer;
import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Alex's Caves' own Tremorzilla renderer, with two things for the boss: it is drawn {@link TremorBoss#scale()} times larger
 * (the model and its beam together; the beam's end is pulled in by the same factor for the draw, so it still lands where
 * the beam really is), and in Ultra it is black with violet light (body, glow, spines and breath; the textures are Alex's
 * Caves' own, recoloured). Anything not a boss draws exactly as Alex's Caves draws it.
 */
public class TremorBossRenderer extends TremorzillaRenderer {
    private static final ResourceLocation FROZEN = tex("tremorzilla_frozen");
    /** Form 2: dark, violet. Form 3: ash-white. */
    private static final ResourceLocation VIOLET = tex("tremorzilla_violet"), VIOLET_EMPTY = tex("tremorzilla_violet_empty");
    private static final ResourceLocation VIOLET_GLOW = tex("tremorzilla_violet_glow"), VIOLET_GLOW_POWERED = tex("tremorzilla_violet_glow_powered");
    private static final ResourceLocation VIOLET_BEAM_INNER = tex("tremorzilla_violet_beam_inner"), VIOLET_BEAM_OUTER = tex("tremorzilla_violet_beam_outer");
    private static final ResourceLocation[] VIOLET_BEAM_END = {tex("tremorzilla_violet_beam_end_0"), tex("tremorzilla_violet_beam_end_1"), tex("tremorzilla_violet_beam_end_2")};
    private static final ResourceLocation WHITE = tex("tremorzilla_white"), WHITE_EMPTY = tex("tremorzilla_white_empty");
    private static final ResourceLocation WHITE_GLOW = tex("tremorzilla_ash_glow"), WHITE_GLOW_POWERED = tex("tremorzilla_ash_glow_powered");
    private static final ResourceLocation WHITE_BEAM_INNER = tex("tremorzilla_ash_beam_inner"), WHITE_BEAM_OUTER = tex("tremorzilla_ash_beam_outer");
    private static final ResourceLocation[] WHITE_BEAM_END = {tex("tremorzilla_ash_beam_end_0"), tex("tremorzilla_ash_beam_end_1"), tex("tremorzilla_ash_beam_end_2")};
    /** The look whose beam is being drawn (1 violet, 2 ash-white). */
    private int beamLook = 1;
    private static final TremorzillaBeamModel BEAM_END = new TremorzillaBeamModel();

    /**
     * Alex's Caves' walk cycle runs by distance walked (about eight blocks a cycle), tuned for its own size. Drawn
     * {@link TremorBoss#scale()} times larger, a cycle must take that much further to look like steps instead of a scurry.
     */
    private static final class BossModel extends TremorzillaModel {
        @Override
        public void setupAnim(TremorzillaEntity m, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(m, TremorBoss.isBoss(m) ? swing / TremorBoss.scale() : swing, amount, age, yaw, pitch);
        }
    }

    public TremorBossRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new BossModel();
        // Alex's Caves' glow layer, kept for every other Tremorzilla; ours draws violet over the Ultra one
        for (int i = 0; i < layers.size(); i++) {
            RenderLayer<TremorzillaEntity, TremorzillaModel> glow = layers.get(i);
            if (!glow.getClass().getSimpleName().equals("LayerGlow")) continue;
            layers.set(i, new UltraGlow(this, glow));
            break;
        }
        addLayer(new MorphLayer(this));
    }

    private static ResourceLocation tex(String name) {
        return GroidCinematics.id("textures/entity/tremorzilla/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(TremorzillaEntity m) {
        if (!TremorBoss.isBoss(m)) return super.getTextureLocation(m);
        TremorMorph.Morph mo = TremorMorph.get(m.getId());
        return texOf(m, mo != null ? mo.from() : TremorBoss.look(m));
    }

    /** The skin of a look: 0 green (Alex's Caves'), 1 dark violet, 2 ash-white (1 and 2 each have a spent skin with the spines drawn in), 3 frozen. */
    private ResourceLocation texOf(TremorzillaEntity m, int look) {
        return switch (look) {
            case 1 -> m.getClientSpikeDownAmount(1F) > 0.6F ? VIOLET_EMPTY : VIOLET;
            case 2 -> m.getClientSpikeDownAmount(1F) > 0.6F ? WHITE_EMPTY : WHITE;
            case 3 -> FROZEN;
            default -> super.getTextureLocation(m);
        };
    }

    @Override
    public void render(TremorzillaEntity m, float yaw, float partial, PoseStack pose, MultiBufferSource source, int light) {
        if (!TremorBoss.isBoss(m)) {
            super.render(m, yaw, partial, pose, source, light);
            return;
        }
        if (m.isDeadOrDying()) {
            // it stands to the end: no death tilt, no red (the meltdown takes it)
            m.deathTime = 0;
            m.hurtTime = 0;
        }
        float k = TremorBoss.scale();
        int look = TremorBoss.look(m);
        boolean violet = look == 1 || look == 2;
        beamLook = look;
        Vec3 at = m.getPosition(partial);
        Vec3 end = m.clientBeamEndPosition, prevEnd = m.prevClientBeamEndPosition;
        if (violet) {
            // Alex's Caves' green beam not drawn: ours, below
            m.clientBeamEndPosition = null;
            m.prevClientBeamEndPosition = null;
        } else {
            if (end != null) m.clientBeamEndPosition = at.add(end.subtract(at).scale(1F / k));
            if (prevEnd != null) m.prevClientBeamEndPosition = at.add(prevEnd.subtract(at).scale(1F / k));
        }
        pose.pushPose();
        // It Rises: climbing up out of the ground, sunk by what is left to climb, shaking as it comes
        var scene = com.groid.cinematics.cinema.client.ClientScenes.ctx();
        if (scene != null && com.groid.cinematics.cinema.client.ClientScenes.script() instanceof TremorScript ts && scene.subject() == m) {
            float time = scene.time(partial), rise = ts.rise(time);
            if (rise < 1F) {
                float sink = (1F - rise) * m.getBbHeight() * 1.05F;
                pose.translate(0.25F * Mth.sin(time * 1.7F) * (1F - rise), -sink, 0.25F * Mth.cos(time * 1.3F) * (1F - rise));
            }
        }
        pose.scale(k, k, k);
        try {
            super.render(m, yaw, partial, pose, source, light);
            if (violet && end != null) {
                m.clientBeamEndPosition = at.add(end.subtract(at).scale(1F / k));
                m.prevClientBeamEndPosition = prevEnd == null ? null : at.add(prevEnd.subtract(at).scale(1F / k));
                violetBeam(m, partial, pose, source);
            }
        } finally {
            pose.popPose();
            m.clientBeamEndPosition = end;
            m.prevClientBeamEndPosition = prevEnd;
        }
        shadowRadius = 4F * m.getScale() * k;
    }

    /** Alex's Caves' beam, the same shape and motion, in the phase's colour (ash-white, ember red). */
    private void violetBeam(TremorzillaEntity m, float partial, PoseStack pose, MultiBufferSource source) {
        float progress = m.getBeamProgress(partial);
        Vec3 endVec = m.getClientBeamEndPosition(partial);
        if (progress <= 0 || !m.isAlive() || endVec == null) return;
        float bodyYaw = Mth.rotLerp(partial, m.yBodyRotO, m.yBodyRot);
        Vec3 off = getModel().getMouthPosition(new Vec3(0, 0.1F, 0)).yRot((float) (Math.PI - bodyYaw * Mth.DEG_TO_RAD));
        float age = m.tickCount + partial;
        Vec3 raw = endVec.subtract(m.getPosition(partial).add(off));
        float length = (float) raw.length();
        Vec3 dir = raw.normalize();
        float xRot = (float) Math.acos(dir.y), yRot = (float) Math.atan2(dir.z, dir.x);
        float width = progress * 1.5F;
        pose.pushPose();
        pose.translate(off.x + Math.sin(age * 4F) * 0.075F, off.y + Math.sin(age * 4F + 1.2F) * 0.075F, off.z + Math.sin(age * 4F + 2.4F) * 0.075F);
        pose.mulPose(Axis.YP.rotationDegrees((Mth.HALF_PI - yRot) * Mth.RAD_TO_DEG));
        pose.mulPose(Axis.XP.rotationDegrees((-Mth.HALF_PI + xRot) * Mth.RAD_TO_DEG));
        pose.mulPose(Axis.ZP.rotationDegrees(45F));
        beam(m, pose, source, partial, width, length, true, false);
        if (AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get()) beam(m, pose, source, partial, width, length, true, true);
        beam(m, pose, source, partial, width, length, false, false);
        pose.popPose();
    }

    private void beam(TremorzillaEntity m, PoseStack pose, MultiBufferSource source, float partial, float width, float length, boolean inner, boolean glowPass) {
        pose.pushPose();
        float startAlpha = 1F, endAlpha = 1F, speed;
        int vertices;
        VertexConsumer vc;
        boolean glow = AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get();
        if (inner) {
            vertices = 4;
            if (glow && glowPass) {
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
                vc = source.getBuffer(ACRenderTypes.getTremorzillaBeam(beamLook == 1 ? VIOLET_BEAM_INNER : WHITE_BEAM_INNER, true));
                endAlpha = 0.5F;
            } else {
                vc = source.getBuffer(ACRenderTypes.getTremorzillaBeam(beamLook == 1 ? VIOLET_BEAM_INNER : WHITE_BEAM_INNER, false));
            }
            speed = 0.5F;
        } else {
            vertices = 8;
            if (glow) PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
            vc = source.getBuffer(ACRenderTypes.getTremorzillaBeam(beamLook == 1 ? VIOLET_BEAM_OUTER : WHITE_BEAM_OUTER, glow));
            width += 0.25F;
            speed = 1F;
            endAlpha = 0F;
        }
        float v = (m.tickCount + partial) * -0.25F * speed;
        float v1 = v + length * (inner ? 0.5F : 0.15F);
        float f4 = -width, f5 = 0F, f6 = 0F;
        PoseStack.Pose last = pose.last();
        Matrix4f mat = last.pose();
        Matrix3f nrm = last.normal();
        for (int j = 0; j <= vertices; j++) {
            float f7 = Mth.cos(Mth.PI + j * Mth.TWO_PI / vertices) * width;
            float f8 = Mth.sin(Mth.PI + j * Mth.TWO_PI / vertices) * width;
            float f9 = j + 1F;
            vc.vertex(mat, f4 * 0.55F, f5 * 0.55F, 0F).color(1F, 1F, 1F, startAlpha).uv(f6, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(nrm, 0F, -1F, 0F).endVertex();
            vc.vertex(mat, f4, f5, length).color(1F, 1F, 1F, endAlpha).uv(f6, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(nrm, 0F, -1F, 0F).endVertex();
            vc.vertex(mat, f7, f8, length).color(1F, 1F, 1F, endAlpha).uv(f9, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(nrm, 0F, -1F, 0F).endVertex();
            vc.vertex(mat, f7 * 0.55F, f8 * 0.55F, 0F).color(1F, 1F, 1F, startAlpha).uv(f9, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(nrm, 0F, -1F, 0F).endVertex();
            f4 = f7;
            f5 = f8;
            f6 = f9;
        }
        if (inner) {
            ResourceLocation endTex = (beamLook == 1 ? VIOLET_BEAM_END : WHITE_BEAM_END)[m.tickCount / 2 % 3];
            boolean g = glow && glowPass;
            if (g) PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
            VertexConsumer ec = source.getBuffer(ACRenderTypes.getTremorzillaBeam(endTex, g));
            pose.pushPose();
            pose.translate(0F, 0F, length - 1.5F);
            pose.mulPose(Axis.ZP.rotationDegrees(45F));
            pose.mulPose(Axis.XP.rotationDegrees(90F));
            pose.scale(width, width, width);
            BEAM_END.resetToDefaultPose();
            BEAM_END.renderToBuffer(pose, ec, 240, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            pose.popPose();
        }
        pose.popPose();
    }

    /** Alex's Caves' glow (the pulse, the spines lighting as it charges), violet on the Ultra one. */
    private static final class UltraGlow extends RenderLayer<TremorzillaEntity, TremorzillaModel> {
        private final RenderLayer<TremorzillaEntity, TremorzillaModel> green;

        UltraGlow(TremorBossRenderer parent, RenderLayer<TremorzillaEntity, TremorzillaModel> green) {
            super(parent);
            this.green = green;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TremorzillaEntity m, float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            TremorMorph.Morph mo = TremorBoss.isBoss(m) ? TremorMorph.get(m.getId()) : null;
            if (mo == null) {
                glow(pose, buffers, light, m, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch, TremorBoss.look(m), 1F);
                return;
            }
            // mid-crossfade: the old glow dies away as the new one comes up
            float p = mo.progress();
            if (p < 0.98F) glow(pose, buffers, light, m, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch, mo.from(), 1F - p);
            if (p > 0.02F) glow(pose, buffers, light, m, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch, mo.to(), p);
        }

        private void glow(PoseStack pose, MultiBufferSource buffers, int light, TremorzillaEntity m, float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch, int look, float mul) {
            if (look == 0 || look == 3) {
                if (mul > 0.5F || look == 3) green.render(pose, buffers, light, m, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);
                return;
            }
            float alpha = (Mth.sin(age * 0.2F) * 0.15F + 0.6F) * mul;
            float spikes = m.getClientSpikeDownAmount(partial);
            int overlay = LivingEntityRenderer.getOverlayCoords(m, 0F);
            boolean violet = look == 1;
            VertexConsumer normal = buffers.getBuffer(ACRenderTypes.getEyesAlphaEnabled(violet ? (m.isPowered() ? VIOLET_GLOW_POWERED : VIOLET_GLOW) : (m.isPowered() ? WHITE_GLOW_POWERED : WHITE_GLOW)));
            getParentModel().renderToBuffer(pose, normal, light, overlay, 1F, 1F, 1F, alpha);
            if (spikes > 0) {
                VertexConsumer spike = normal;
                if (AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get()) {
                    PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
                    spike = buffers.getBuffer(ACRenderTypes.getTremorzillaBeam(violet ? VIOLET_GLOW_POWERED : WHITE_GLOW_POWERED, true));
                }
                getParentModel().showSpikesBasedOnProgress(spikes, 0F);
                getParentModel().renderToBuffer(pose, spike, light, overlay, 1F, 1F, 1F, mul);
                getParentModel().showAllSpikes();
            }
        }
    }

    /** The skin crossfade: the look being turned into, drawn over the one it is leaving at the scene's progress. */
    private static final class MorphLayer extends RenderLayer<TremorzillaEntity, TremorzillaModel> {
        private final TremorBossRenderer parent;

        MorphLayer(TremorBossRenderer parent) {
            super(parent);
            this.parent = parent;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TremorzillaEntity m, float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            TremorMorph.Morph mo = TremorMorph.get(m.getId());
            if (mo == null || mo.progress() <= 0.01F || !TremorBoss.isBoss(m)) return;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(parent.texOf(m, mo.to())));
            getParentModel().renderToBuffer(pose, vc, light, LivingEntityRenderer.getOverlayCoords(m, 0F), 1F, 1F, 1F, mo.progress());
        }
    }
}
