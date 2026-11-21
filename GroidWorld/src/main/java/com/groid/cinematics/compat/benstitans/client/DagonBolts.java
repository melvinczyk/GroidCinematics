package com.groid.cinematics.compat.benstitans.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.titan.client.TitanBolts;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.benstitans.DagonzillaEntity;
import net.mcreator.benstitans.DagonzillaEvolvedEntity;
import net.mcreator.benstitans.DagonzillaEvolvedRegistry;
import net.mcreator.benstitans.DagonzillaEvolvedRenderer;
import net.mcreator.benstitans.DagonzillaRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Dagonzilla's pillars drawn with its own beam: Ben's Titans' renderer draws it ({@code renderBeam}, private, reached by name),
 * with its own textures and end model, in the same five passes its renderer draws the breath from its jaw. Nothing of ours
 * but where the beam stands.
 */
public final class DagonBolts {
    private static final ResourceLocation[] EVOLVED = textures("dagonzillaevolved"), FIRST = textures("dagonzilla");
    private static final Map<Class<?>, Method> BEAMS = new HashMap<>();
    private static boolean warned;

    private DagonBolts() {}

    public static void register() {
        TitanBolts.look(TitanBolts.DAGON, DagonBolts::draw);
    }

    /** Its beam's inner, outer and three end frames, as its renderer names them. */
    private static ResourceLocation[] textures(String body) {
        String p = "textures/entities/" + body + "_beam_";
        return new ResourceLocation[]{rl(p + "inner.png"), rl(p + "outer.png"), rl(p + "end_0.png"), rl(p + "end_1.png"), rl(p + "end_2.png")};
    }

    @SuppressWarnings("removal")
    private static ResourceLocation rl(String path) {
        return new ResourceLocation("benstitans", path);
    }

    private static DagonzillaEvolvedEntity loan;

    /**
     * Evolved Dagonzilla's own beam, drawn for something that is not it (the Ender Dragon's breath, its crystals' bolts): its renderer only reads
     * the entity's age, so a Dagonzilla that never joins the world stands in. Along +Z of the pose, as {@link TitanBolts} places it.
     */
    public static void drawLoaned(PoseStack pose, MultiBufferSource source, float time, float width, float length) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (loan == null || loan.level() != level) loan = new DagonzillaEvolvedEntity(DagonzillaEvolvedRegistry.DAGONZILLAEVOLVED, level);
        loan.tickCount = (int) time;
        draw(loan, pose, source, time - (int) time, width, length);
    }

    private static void draw(Entity by, PoseStack pose, MultiBufferSource source, float partial, float width, float length) {
        boolean evolved = by instanceof DagonzillaEvolvedEntity;
        if (!evolved && !(by instanceof DagonzillaEntity)) return;
        EntityRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(by);
        Method beam = beam(renderer.getClass(), evolved ? DagonzillaEvolvedEntity.class : DagonzillaEntity.class);
        if (beam == null) return;
        ResourceLocation[] tex = evolved ? EVOLVED : FIRST;
        ResourceLocation end = tex[2 + by.tickCount / 2 % 3];
        RenderType solidInner = evolved ? DagonzillaEvolvedRenderer.BeamRenderTypes.getSolidEmissive(tex[0]) : DagonzillaRenderer.BeamRenderTypes.getSolidEmissive(tex[0]);
        RenderType solidEnd = evolved ? DagonzillaEvolvedRenderer.BeamRenderTypes.getSolidEmissive(end) : DagonzillaRenderer.BeamRenderTypes.getSolidEmissive(end);
        RenderType outer = evolved ? DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(tex[1]) : DagonzillaRenderer.BeamRenderTypes.getAlphaAdditive(tex[1]);
        // its renderer's own passes: the solid core and end, the glow over them, a wider glow, then the outer sheath twice
        call(beam, renderer, by, pose, source, partial, width, length, true, 1F, solidInner, solidEnd);
        call(beam, renderer, by, pose, source, partial, width, length, true, 1F, RenderType.eyes(tex[0]), RenderType.eyes(end));
        pose.pushPose();
        pose.scale(1.15F, 1.15F, 1F);
        call(beam, renderer, by, pose, source, partial, width, length, true, 1F, RenderType.eyes(tex[0]), null);
        pose.popPose();
        call(beam, renderer, by, pose, source, partial, width, length, false, 0.5F, outer, null);
        pose.pushPose();
        pose.scale(1.3F, 1.3F, 1F);
        call(beam, renderer, by, pose, source, partial, width, length, false, 0.25F, outer, null);
        pose.popPose();
    }

    private static Method beam(Class<?> renderer, Class<?> entity) {
        return BEAMS.computeIfAbsent(renderer, r -> {
            for (Class<?> c = r; c != null; c = c.getSuperclass()) {
                try {
                    Method m = c.getDeclaredMethod("renderBeam", entity, PoseStack.class, MultiBufferSource.class, float.class, float.class, float.class,
                            boolean.class, float.class, RenderType.class, RenderType.class);
                    m.setAccessible(true);
                    return m;
                } catch (NoSuchMethodException ignored) {
                } catch (Throwable e) {
                    break;
                }
            }
            if (!warned) GroidCinematics.LOG.warn("[cine] Ben's Titans' beam renderer out of reach on {}: Dagonzilla's pillars will not be drawn", r.getName());
            warned = true;
            return null;
        });
    }

    private static void call(Method beam, Object renderer, Entity by, PoseStack pose, MultiBufferSource source, float partial, float width, float length,
                             boolean inner, float alpha, RenderType type, RenderType end) {
        try {
            beam.invoke(renderer, by, pose, source, partial, width, length, inner, alpha, type, end);
        } catch (Throwable e) {
            if (!warned) GroidCinematics.LOG.warn("[cine] Ben's Titans' beam renderer failed: {}", e.toString());
            warned = true;
        }
    }
}
