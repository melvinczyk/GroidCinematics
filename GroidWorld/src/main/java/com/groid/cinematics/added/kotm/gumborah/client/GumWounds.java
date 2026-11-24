package com.groid.cinematics.added.kotm.gumborah.client;

import com.groid.cinematics.added.beast.Hunt;
import com.groid.cinematics.added.beast.MultipartWounds;
import com.groid.cinematics.added.kotm.gumborah.BakedModel;
import com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * GROID (client): the wound skin for King Gumborah (the Hunt's wounds, docs/beasts/HUNT.md 1.5). Its model is its own baked one, not GeckoLib, so this
 * does what {@link com.groid.cinematics.added.beast.BoxWounds} does for the Kraken by hand: a wound texture for each hurt or broken box over the
 * texture rectangles of the quads of that box's bones, drawn over the model in the same pose.
 */
final class GumWounds {
    private GumWounds() {}

    /** Call inside the model's pose (already scaled), after the model is drawn. */
    static void draw(KingGumborahEntity e, BakedModel model, Matrix4f[] mats, PoseStack pose, MultiBufferSource buffers, int light) {
        Hunt.State s = Hunt.peek(e);
        MultipartWounds w = e.groid$wounds();
        if (s == null || w == null || s.parts.length != w.size()) return;
        boolean any = false;
        for (byte b : s.parts) any |= b > 0;
        if (!any) return;
        Matrix4f pm = pose.last().pose();
        Matrix3f nm = pose.last().normal();
        Vector3f[] v = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
        for (int t = 0; t < model.textures.length; t++) {
            final int tex = t;
            ResourceLocation wound = com.groid.cinematics.added.beast.HuntWounds.makeFor(ModelDraw.texture(model.textures[t]), s.parts, 0x7A1414,
                    (i, tw, th) -> rects(model, w, i, tex, tw, th));
            if (wound == null) continue;
            VertexConsumer vc = null;
            for (int i = 0; i < w.size(); i++) {
                if (s.parts[i] <= 0) continue;
                for (String bn : w.bones(i)) {
                    int bi = model.bone(bn);
                    if (bi < 0) continue;
                    BakedModel.Bone b = model.bones[bi];
                    for (int q = 0; q < b.quadTex.length; q++) {
                        if (b.quadTex[q] != tex) continue;
                        if (vc == null) vc = buffers.getBuffer(RenderType.entityTranslucent(wound));
                        float[] d = b.quadData;
                        int o = q * 20;
                        for (int k = 0; k < 4; k++) mats[bi].transformPosition(d[o + 5 * k], d[o + 5 * k + 1], d[o + 5 * k + 2], v[k]);
                        Vector3f n = v[3].sub(v[0], new Vector3f()).cross(v[1].sub(v[0], new Vector3f()));
                        if (n.lengthSquared() > 1.0E-12F) n.normalize();
                        for (int k = 0; k < 4; k++) {
                            vc.vertex(pm, v[k].x, v[k].y, v[k].z).color(1F, 1F, 1F, 1F).uv(d[o + 5 * k + 3], d[o + 5 * k + 4]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                                    .normal(nm, n.x, n.y, n.z);
                            vc.endVertex();
                        }
                    }
                }
            }
        }
    }

    /** The texture rectangles (pixels) of every quad of box {@code i} that uses texture {@code tex}. */
    private static List<int[]> rects(BakedModel model, MultipartWounds w, int i, int tex, int tw, int th) {
        List<int[]> out = new ArrayList<>();
        for (String bn : w.bones(i)) {
            int bi = model.bone(bn);
            if (bi < 0) continue;
            BakedModel.Bone b = model.bones[bi];
            for (int q = 0; q < b.quadTex.length; q++) {
                if (b.quadTex[q] != tex) continue;
                float u0 = 1, v0 = 1, u1 = 0, v1 = 0;
                for (int k = 0; k < 4; k++) {
                    float u = b.quadData[q * 20 + 5 * k + 3], vv = b.quadData[q * 20 + 5 * k + 4];
                    u0 = Math.min(u0, u);
                    u1 = Math.max(u1, u);
                    v0 = Math.min(v0, vv);
                    v1 = Math.max(v1, vv);
                }
                int x0 = Math.round(u0 * tw), y0 = Math.round(v0 * th), x1 = Math.round(u1 * tw), y1 = Math.round(v1 * th);
                if (x1 - x0 >= 2 && y1 - y0 >= 2) out.add(new int[] {x0, y0, x1, y1});
            }
        }
        return out;
    }
}
