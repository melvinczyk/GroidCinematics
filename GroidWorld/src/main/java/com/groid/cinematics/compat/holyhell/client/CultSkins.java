package com.groid.cinematics.compat.holyhell.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * HolyHell's textures in the cult's colours, made at run time from the textures HolyHell itself loads (so none of its art is copied into this mod). Two looks:
 * <ul>
 * <li>{@link Look#GILT}: HolyHell's gold kept and a touch richer, its ivory warmed toward gold, its shadows and darkest folds crimson, its own reds deepened.</li>
 * <li>{@link Look#CRIMSON} (the Seraph): the body crimson, darkest in its shadows; the gold of its wings and eye kept.</li>
 * </ul>
 * Built once per texture and look; if HolyHell's texture cannot be read the original is drawn.
 */
public final class CultSkins {
    public enum Look { GILT, CRIMSON }

    private static final Map<String, ResourceLocation> MADE = new HashMap<>();

    private CultSkins() {}

    public static ResourceLocation get(ResourceLocation src, Look look) {
        String key = src + "#" + look;
        ResourceLocation made = MADE.get(key);
        if (made != null) return made;
        ResourceLocation out = src;
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(src)) {
            NativeImage img = NativeImage.read(in);
            for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) img.setPixelRGBA(x, y, recolour(img.getPixelRGBA(x, y), look));
            out = GroidCinematics.id("cult_skin/" + src.getPath().replace('/', '_').replace(".png", "") + "_" + look.name().toLowerCase());
            Minecraft.getInstance().getTextureManager().register(out, new DynamicTexture(img));
        } catch (Exception e) {
            GroidCinematics.LOG.warn("[cult] could not recolour {}: {}", src, e.toString());
        }
        MADE.put(key, out);
        return out;
    }

    private static final float[] GOLD = {236, 184, 64}, CRIM = {150, 18, 26}, DEEP = {92, 10, 16};
    private static final float[][] CRIMSON_RAMP = {{22, 4, 8}, {70, 8, 14}, {128, 16, 24}, {186, 34, 36}};

    /** One pixel (NativeImage's ABGR) in the cult's colours. */
    static int recolour(int abgr, Look look) {
        int a = abgr >>> 24 & 255;
        if (a == 0) return abgr;
        float r = abgr & 255, g = abgr >> 8 & 255, b = abgr >> 16 & 255;
        float[] hsv = hsv(r / 255F, g / 255F, b / 255F);
        float h = hsv[0], s = hsv[1], v = hsv[2];
        float[] c = {r, g, b};
        boolean gold = h > 0.06F && h < 0.2F && s >= 0.3F, red = (h < 0.05F || h > 0.9F) && s >= 0.3F;
        if (look == Look.CRIMSON && !gold) {
            c = ramp(CRIMSON_RAMP, red ? v * 0.85F : v * 0.95F);
        } else if (s < 0.3F) {                                                      // ivory, white, stone: warmed to gold, shadows to crimson
            c = mix(c, new float[]{GOLD[0] * v, GOLD[1] * v, GOLD[2] * v}, 0.35F);
            if (v < 0.62F) c = mix(c, CRIM, 0.55F * (0.62F - v) / 0.62F + 0.25F);
        } else if (gold) {                                                          // gold: a touch richer, its darkest folds crimson
            c = rgb(h, Math.min(1F, s * 1.12F), v);
            if (v < 0.5F) c = mix(c, DEEP, 0.6F);
        } else if (red) c = mix(c, CRIM, 0.3F);                                     // its own reds deepened
        return a << 24 | clamp(c[2]) << 16 | clamp(c[1]) << 8 | clamp(c[0]);
    }

    private static int clamp(float x) {
        return Math.max(0, Math.min(255, Math.round(x)));
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static float[] ramp(float[][] r, float v) {
        float x = Math.max(0, Math.min(1, v)) * (r.length - 1);
        int i = Math.min((int) x, r.length - 2);
        return mix(r[i], r[i + 1], x - i);
    }

    private static float[] hsv(float r, float g, float b) {
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min, h;
        if (d == 0) h = 0;
        else if (max == r) h = ((g - b) / d % 6 + 6) % 6 / 6F;
        else if (max == g) h = ((b - r) / d + 2) / 6F;
        else h = ((r - g) / d + 4) / 6F;
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }

    private static float[] rgb(float h, float s, float v) {
        int c = java.awt.Color.HSBtoRGB(h, s, v);
        return new float[]{c >> 16 & 255, c >> 8 & 255, c & 255};
    }
}
