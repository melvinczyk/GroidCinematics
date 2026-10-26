package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.SceneCtx;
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
        return t != null && t.getName().equals(com.groid.cinematics.compat.bfb.helvar.HelvarFight.ECHO_TEAM);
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
        if ((echo(e) || HelvarStage.summonedForm(e)) && sink <= 0) spirits(e);
        // his soul's aura: his own shape again, a little larger, in a slow swirl of soul-light
        if (HelvarModel.soul(e)) {
            pose.pushPose();
            pose.translate(0, -sink, 0);
            pose.scale(1.03F, 1F, 1.03F);                    // never taller: the helmet and the shell must stay one head
            aura = true;
            try {
                super.render(e, yaw, partial, pose, buffers, light);
            } finally {
                aura = false;
            }
            pose.popPose();
        }
    }

    /** The tick each Echo last shed spirits on (the renderer runs every frame; they are shed once a tick). */
    private static final java.util.Map<UnderworldKnightEntity, Integer> SHED = new java.util.WeakHashMap<>();

    /**
     * The Echo is a summoned spirit: souls drift up off him, soul fire licks round his feet and hands, and now and then a wisp circles him.
     * Client-side only, once a tick, never while the game is paused.
     */
    private static void spirits(UnderworldKnightEntity e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || mc.level == null || SHED.getOrDefault(e, -1) == e.tickCount) return;
        SHED.put(e, e.tickCount);
        var r = e.getRandom();
        double w = e.getBbWidth() * 0.6, hgt = e.getBbHeight();
        for (int i = 0; i < 3; i++) {
            double x = e.getX() + (r.nextDouble() - 0.5) * 2 * w, z = e.getZ() + (r.nextDouble() - 0.5) * 2 * w, y = e.getY() + r.nextDouble() * hgt;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL, x, y, z, 0, 0.03 + r.nextDouble() * 0.04, 0);
        }
        if (e.tickCount % 2 == 0) {
            double a = r.nextDouble() * Math.PI * 2;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, e.getX() + Math.cos(a) * w, e.getY() + 0.1, e.getZ() + Math.sin(a) * w,
                    0, 0.02, 0);
        }
        // a wisp on a slow circle round him
        double a = e.tickCount * 0.15;
        mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL, e.getX() + Math.cos(a) * (w + 1.2), e.getY() + hgt * 0.55 + Math.sin(a * 0.7) * 0.6,
                e.getZ() + Math.sin(a) * (w + 1.2), 0, 0.01, 0);
    }

    /** The second, aura pass of the Echo is being drawn. */
    private static boolean aura;
    private static final ResourceLocation SWIRL = new ResourceLocation("textures/entity/creeper/creeper_armor.png");

    @Override
    public Color getRenderColor(UnderworldKnightEntity e, float partial, int light) {
        float al = alpha(e, partial);
        HelvarStage.Acting act = acting(e);
        SceneCtx c = ClientScenes.ctx();
        boolean spirit = act != null && c != null ? act.spirit(c, c.time(partial)) : echo(e);
        if (aura) return Color.ofRGBA(0.18F, 0.5F, 0.95F, 0.32F);
        // the Echo in Summoner Scrolls' summon skin: its own colours, a little see-through
        if (spirit && HelvarModel.echoSkin(e)) return Color.ofRGBA(1F, 1F, 1F, Math.min(0.9F, al * 1.4F));
        if (spirit) return Color.ofRGBA(0.8F, 0.93F, 1F, Math.min(0.85F, al * 1.4F));   // his soul: his own bones under his helmet, see-through, lit blue
        return al >= 1 ? Color.WHITE : Color.ofRGBA(1F, 1F, 1F, al);
    }

    @Nullable
    @Override
    public RenderType getRenderType(UnderworldKnightEntity e, ResourceLocation texture, @Nullable MultiBufferSource buffers, float partial) {
        if (aura) {
            float t = (e.tickCount + partial) * 0.008F;
            return RenderType.energySwirl(SWIRL, t % 1F, (t * 0.7F) % 1F);
        }
        if (alpha(e, Minecraft.getInstance().getFrameTime()) < 1) return RenderType.entityTranslucent(texture);
        return super.getRenderType(e, texture, buffers, partial);
    }
}
