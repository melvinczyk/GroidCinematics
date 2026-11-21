package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.GemCopy;
import com.groid.cinematics.helvar.client.SoulCloneRenderer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws {@link GemCopy}: the player's own body and skin laid on gem dust's colours, the way Paimon's second shape is made from his texture
 * ({@code tools/gen_paimon_assets.py gem}): each pixel's lightness kept and put on the dust's ramp (indigo, periwinkle, blush), shifted a
 * little per 8-pixel facet, and the pixels brighter than their neighbours turned to the dust's pale pink sparkle, which alone glows. Made
 * once per skin, here, from the skin as the game has it loaded. Over it a faint periwinkle shell, and their armour and what they hold.
 * <p>It moves as a player's body does: its swings are Better Combat's animations and its weapon's hold pose ({@link CloneAnim}), its arms
 * raise a shield, draw a bow or charge a crossbow while it uses one.
 */
public class GemCopyRenderer extends HumanoidMobRenderer<GemCopy, PlayerModel<GemCopy>> {
    private record Gem(ResourceLocation body, ResourceLocation glow) {}

    /** Apotheosis's gem_dust.png: deep indigo in the shade, periwinkle, then blush pink in the light (as {@code gen_paimon_assets.GEM}). */
    private static final int[][] RAMP = {{18, 16, 90}, {27, 25, 120}, {36, 41, 163}, {88, 86, 175}, {137, 130, 194}, {186, 162, 193}, {212, 166, 164}, {231, 198, 197},
            {255, 228, 236}};
    private static final Map<ResourceLocation, Gem> MADE = new HashMap<>();
    private static final Map<ResourceLocation, Integer> TRIED = new HashMap<>();
    private static int made;

    private final PlayerModel<GemCopy> wide, slim;
    /** This frame's swing or hold pose ({@link CloneAnim}), or null. */
    private Object frame;

    public GemCopyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Body(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        wide = model;
        slim = new Body(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
        addLayer(new Shine(this));
    }

    @Override
    public void render(GemCopy c, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        model = SoulCloneRenderer.skin(c).slim() ? slim : wide;
        model.setAllVisible(true);
        HumanoidModel.ArmPose main = armPose(c, InteractionHand.MAIN_HAND), off = armPose(c, InteractionHand.OFF_HAND);
        boolean right = c.getMainArm() == HumanoidArm.RIGHT;
        model.rightArmPose = right ? main : off;
        model.leftArmPose = right ? off : main;
        frame = CloneAnim.frame(c, partial);
        ((Body) model).frame = frame;
        try {
            super.render(c, yaw, partial, ps, buffers, light);
        } finally {
            frame = null;
            ((Body) model).frame = null;
        }
    }

    /** Its whole body turned as its swing turns it (a spin, a lunge). */
    @Override
    protected void setupRotations(GemCopy c, PoseStack ps, float age, float bodyYaw, float partial) {
        super.setupRotations(c, ps, age, bodyYaw, partial);
        CloneAnim.body(frame, ps);
    }

    /** What its arm holding {@code hand} does, as a player's: a shield raised, a bow drawn, a crossbow charging or loaded, else held. */
    private static HumanoidModel.ArmPose armPose(GemCopy c, InteractionHand hand) {
        ItemStack s = c.getItemInHand(hand);
        if (s.isEmpty()) return HumanoidModel.ArmPose.EMPTY;
        if (c.isUsingItem() && c.getUsedItemHand() == hand && c.getUseItemRemainingTicks() > 0) {
            switch (s.getUseAnimation()) {
                case BLOCK -> {
                    return HumanoidModel.ArmPose.BLOCK;
                }
                case BOW -> {
                    return HumanoidModel.ArmPose.BOW_AND_ARROW;
                }
                case SPEAR -> {
                    return HumanoidModel.ArmPose.THROW_SPEAR;
                }
                case CROSSBOW -> {
                    return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }
                default -> {
                }
            }
        }
        if (s.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(s)) return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        return HumanoidModel.ArmPose.ITEM;
    }

    /** The player model, with this frame's swing or pose laid over what {@code setupAnim} made (armour and held items follow it). */
    private static final class Body extends PlayerModel<GemCopy> {
        Object frame;

        Body(net.minecraft.client.model.geom.ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setupAnim(GemCopy c, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
            // what an earlier frame's animation moved is put back first (vanilla does not reset every offset)
            head.resetPose();
            body.resetPose();
            rightArm.resetPose();
            leftArm.resetPose();
            rightLeg.resetPose();
            leftLeg.resetPose();
            super.setupAnim(c, limbSwing, limbSwingAmount, age, headYaw, headPitch);
            CloneAnim.parts(frame, this);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GemCopy c) {
        Gem g = gem(SoulCloneRenderer.skin(c).tex());
        return g == null ? SoulCloneRenderer.skin(c).tex() : g.body();
    }

    /** The gem dust version of {@code skin}, or null while the skin is not loaded yet (tried again a second later). */
    private static Gem gem(ResourceLocation skin) {
        Gem g = MADE.get(skin);
        if (g != null) return g;
        int frame = (int) (System.currentTimeMillis() / 1000);
        Integer last = TRIED.get(skin);
        if (last != null && last == frame) return null;
        TRIED.put(skin, frame);
        try {
            g = make(skin);
        } catch (Throwable e) {
            GroidCinematics.LOG.warn("[azazel] gem copy skin from {} could not be made: {}", skin, e.toString());
            g = null;
        }
        if (g != null) MADE.put(skin, g);
        return g;
    }

    private static Gem make(ResourceLocation skin) {
        var mc = Minecraft.getInstance();
        var tex = mc.getTextureManager().getTexture(skin);
        GlStateManager._bindTexture(tex.getId());
        int w = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH), h = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (w <= 0 || h <= 0) return null;
        try (NativeImage src = new NativeImage(w, h, false)) {
            src.downloadTexture(0, false);
            float[][] lum = new float[h][w];
            java.util.List<Float> body = new java.util.ArrayList<>();
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int p = src.getPixelRGBA(x, y);
                    if (alpha(p) < 10) {
                        lum[y][x] = -1;
                        continue;
                    }
                    lum[y][x] = (0.3F * (p & 0xFF) + 0.59F * ((p >> 8) & 0xFF) + 0.11F * ((p >> 16) & 0xFF)) / 255F;
                    body.add(lum[y][x]);
                }
            if (body.size() < 64) return null;                          // not downloaded yet
            java.util.Collections.sort(body);
            float lo = body.get(body.size() / 20), hi = body.get(body.size() * 19 / 20);
            NativeImage out = new NativeImage(w, h, true), glow = new NativeImage(w, h, true);
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    float L = lum[y][x];
                    if (L < 0) continue;
                    int a = alpha(src.getPixelRGBA(x, y));
                    float S = (float) Math.pow(Math.max(0F, Math.min(1F, (L - lo) / Math.max(1e-3F, hi - lo))), 0.8);
                    float near = 0;
                    int n = 0;
                    for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                        int xx = x + d[0], yy = y + d[1];
                        if (xx < 0 || yy < 0 || xx >= w || yy >= h || lum[yy][xx] < 0) continue;
                        near += lum[yy][xx];
                        n++;
                    }
                    boolean edge = n > 0 && L - near / n > 0.06F;
                    float facet = (float) Math.sin((x / 8) * 1.7 + (y / 8) * 0.9) * 0.07F;
                    if (edge || S > 0.92F) {                            // a sparkle: the dust's light end
                        int c = ramp(0.86F + 0.14F * L);
                        out.setPixelRGBA(x, y, abgr(a, c));
                        glow.setPixelRGBA(x, y, abgr(255, c));
                    } else out.setPixelRGBA(x, y, abgr(a, ramp(0.08F + 0.8F * S + facet)));
                }
            int id = made++;
            ResourceLocation b = GroidCinematics.id("gem_copy/body_" + id), g = GroidCinematics.id("gem_copy/glow_" + id);
            mc.getTextureManager().register(b, new DynamicTexture(out));
            mc.getTextureManager().register(g, new DynamicTexture(glow));
            return new Gem(b, g);
        }
    }

    /** The dust's colour at lightness {@code k} (0 shade .. 1 light), as 0xRRGGBB. */
    private static int ramp(float k) {
        k = Math.max(0F, Math.min(1F, k)) * (RAMP.length - 1);
        int i = Math.min(RAMP.length - 2, (int) k);
        float f = k - i;
        int r = Math.round(RAMP[i][0] + (RAMP[i + 1][0] - RAMP[i][0]) * f), g = Math.round(RAMP[i][1] + (RAMP[i + 1][1] - RAMP[i][1]) * f),
                b = Math.round(RAMP[i][2] + (RAMP[i + 1][2] - RAMP[i][2]) * f);
        return r << 16 | g << 8 | b;
    }

    private static int abgr(int a, int rgb) {
        return a << 24 | (rgb & 0xFF) << 16 | (rgb & 0xFF00) | (rgb >> 16) & 0xFF;            // NativeImage is ABGR
    }

    private static int alpha(int abgr) {
        return (abgr >>> 24) & 0xFF;
    }

    /** The sparkle, lit; and a faint periwinkle shell over the whole of it, slowly pulsing. */
    private static final class Shine extends RenderLayer<GemCopy, PlayerModel<GemCopy>> {
        Shine(RenderLayerParent<GemCopy, PlayerModel<GemCopy>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, GemCopy c, float limbSwing, float limbSwingAmount, float partial, float age,
                           float headYaw, float headPitch) {
            if (c.isInvisible()) return;
            Gem g = gem(SoulCloneRenderer.skin(c).tex());
            if (g == null) return;
            float pulse = 0.75F + 0.25F * (float) Math.sin(age * 0.15F);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(g.glow())), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1F);
            float shell = 0.18F + 0.06F * (float) Math.sin(age * 0.1F);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(g.body())), 0xF000F0, OverlayTexture.NO_OVERLAY, 0.54F * shell, 0.51F * shell, 0.76F * shell, 1F);
        }
    }
}
