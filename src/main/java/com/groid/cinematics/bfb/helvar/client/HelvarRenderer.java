package com.groid.cinematics.bfb.helvar.client;

import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.SceneCtx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import net.unusual.block_factorys_bosses.geckolib.boss.knight.UnderworldKnightRenderer;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;

/**
 * Block Factory's Helvar renderer (kept: its code reaches for this class), drawing through our {@link HelvarModel} so our
 * scenes can pose him; in a scene that fades or sinks him, he is drawn translucent and lowered. Registered over Block
 * Factory's own (BfbClient).
 */
public final class HelvarRenderer extends UnderworldKnightRenderer {
    private final HelvarModel ours = new HelvarModel();

    public HelvarRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public GeoModel<UnderworldKnightEntity> getGeoModel() {
        return ours;
    }

    @Nullable
    private static HelvarStage.Acting acting(UnderworldKnightEntity e) {
        SceneCtx c = ClientScenes.ctx();
        return c != null && c.subject() == e && ClientScenes.script() instanceof HelvarStage.Acting a ? a : null;
    }

    /** The Echo: Helvar after "Rise" (the server puts him in this team; the team is what every client knows him by). */
    static boolean echo(UnderworldKnightEntity e) {
        var t = e.getTeam();
        return t != null && t.getName().equals(com.groid.cinematics.bfb.helvar.HelvarFight.ECHO_TEAM);
    }

    private static float alpha(UnderworldKnightEntity e, float partial) {
        HelvarStage.Acting a = acting(e);
        SceneCtx c = ClientScenes.ctx();
        return a == null || c == null ? (echo(e) ? HelvarDeathScript.SPECTRAL : 1) : a.alpha(c, c.time(partial));
    }

    @Override
    public void render(UnderworldKnightEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        HelvarStage.Acting a = acting(e);
        SceneCtx c = ClientScenes.ctx();
        float sink = a == null || c == null ? 0 : a.sink(c, c.time(partial));
        if (alpha(e, partial) <= 0.01F) return;
        if (e.isInvisible() && a == null) return;                // the Echo sunk into the floor (his fight's sink): nothing of him, not even his glow
        pose.pushPose();
        pose.translate(0, -sink, 0);
        super.render(e, yaw, partial, pose, buffers, light);
        pose.popPose();
    }

    @Override
    public Color getRenderColor(UnderworldKnightEntity e, float partial, int light) {
        float al = alpha(e, partial);
        HelvarStage.Acting act = acting(e);
        SceneCtx c = ClientScenes.ctx();
        boolean spirit = act != null && c != null ? act.spirit(c, c.time(partial)) : echo(e);
        if (spirit) return Color.ofRGBA(0.45F, 0.78F, 1F, Math.min(0.72F, al * 1.2F));   // his soul: bones under his helmet, see-through, blue
        return al >= 1 ? Color.WHITE : Color.ofRGBA(1F, 1F, 1F, al);
    }

    @Nullable
    @Override
    public RenderType getRenderType(UnderworldKnightEntity e, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partial) {
        if (alpha(e, Minecraft.getInstance().getFrameTime()) < 1) return RenderType.entityTranslucent(texture);
        return super.getRenderType(e, texture, buffers, partial);
    }
}
