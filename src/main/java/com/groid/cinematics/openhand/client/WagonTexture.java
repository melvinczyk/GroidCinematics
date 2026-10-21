package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.awt.Color;
import java.io.InputStream;

/**
 * The cult's colours on Trotting Wagons' Royal Wagon, made in memory from the mod's own texture when first drawn (nothing of its art is stored here): wood becomes
 * blackened stone-wood with crimson through its lighter grain, iron bands and fittings become gold. If the texture cannot be read the wagon is drawn as it is.
 */
public final class WagonTexture {
    private static final ResourceLocation SOURCE = new ResourceLocation("trotting_wagons", "textures/entity/royal_wagon/black.png"), MADE = GroidCinematics.id("dynamic/caravan_wagon");
    private static boolean tried;
    /** The cult's own colours, as 16-step ramps from dark to light (ABGR), read from its textures: blackstone, crimson honey, Azazel's and the Gilded Golem's gold. Null if it is not installed. */
    private static int[] dark, red, gold;

    private WagonTexture() {}

    public static ResourceLocation get() {
        if (!tried) {
            tried = true;
            dark = ramp(0, "block/blackstone_column.png", "block/blackstone_axon.png");
            red = ramp(1, "block/crimson_honey_block_side.png");
            gold = ramp(2, "entity/azazel_gold.png", "entity/gilded_golem.png");
            try (InputStream in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(SOURCE).open(); NativeImage img = NativeImage.read(in)) {
                for (int x = 0; x < img.getWidth(); x++)
                    for (int y = 0; y < img.getHeight(); y++) img.setPixelRGBA(x, y, recolor(img.getPixelRGBA(x, y)));
                NativeImage copy = new NativeImage(img.getWidth(), img.getHeight(), false);
                copy.copyFrom(img);
                Minecraft.getInstance().getTextureManager().register(MADE, new DynamicTexture(copy));
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[cine] the wagon's texture could not be made: {}", e.toString());
                return SOURCE;
            }
        }
        return Minecraft.getInstance().getTextureManager().getTexture(MADE, null) != null ? MADE : SOURCE;
    }

    /** A ramp of 16 averaged steps through the lightness-ordered pixels of the cult's textures (the extremes left out); {@code kind} picks which pixels count. */
    private static int[] ramp(int kind, String... paths) {
        java.util.List<int[]> px = new java.util.ArrayList<>();
        for (String p : paths) {
            try (InputStream in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(new ResourceLocation("netherman", "textures/" + p)).open(); NativeImage img = NativeImage.read(in)) {
                for (int x = 0; x < img.getWidth(); x++)
                    for (int y = 0; y < img.getHeight(); y++) {
                        int c = img.getPixelRGBA(x, y), r = c & 255, g = (c >> 8) & 255, b = (c >> 16) & 255;
                        if ((c >>> 24) < 200) continue;
                        if (kind == 1 && !(r > g * 1.6F)) continue;
                        if (kind == 2 && !(r > 120 && r > b * 1.6F)) continue;
                        px.add(new int[]{r, g, b});
                    }
            } catch (Exception e) {
                return null;
            }
        }
        if (px.size() < 32) return null;
        px.sort(java.util.Comparator.comparingInt(c -> c[0] * 30 + c[1] * 59 + c[2] * 11));
        int n = px.size(), lo = (int) (n * 0.03), hi = (int) (n * 0.92);
        float step = (hi - lo) / 16F;
        int[] out = new int[16];
        for (int i = 0; i < 16; i++) {
            int a = lo + (int) (i * step), z = Math.max(a + 1, lo + (int) ((i + 1) * step)), r = 0, g = 0, b = 0;
            for (int k = a; k < z; k++) {
                r += px.get(k)[0];
                g += px.get(k)[1];
                b += px.get(k)[2];
            }
            out[i] = (r / (z - a)) | ((g / (z - a)) << 8) | ((b / (z - a)) << 16);
        }
        return out;
    }

    private static int step(int[] ramp, float t) {
        return ramp[Mth.clamp((int) (t * 15.99F), 0, 15)];
    }

    private static int lerp(int a, int b, float t) {
        return (int) (a + (b - a) * t);
    }

    private static int rgb(float[] a, float[] b, float t) {
        return lerp((int) a[0], (int) b[0], t) | (lerp((int) a[1], (int) b[1], t) << 8) | (lerp((int) a[2], (int) b[2], t) << 16);
    }

    /** ABGR in, ABGR out (NativeImage's order). */
    static int recolor(int abgr) {
        int a = abgr >>> 24;
        if (a == 0) return abgr;
        int r = abgr & 255, g = (abgr >> 8) & 255, b = (abgr >> 16) & 255;
        float[] hsv = Color.RGBtoHSB(r, g, b, null);
        float s = hsv[1], v = hsv[2];
        int out;
        if (s > 0.22F && v > 0.12F) {
            float t = Mth.clamp((v - 0.15F) / 0.7F, 0, 1);
            if (dark != null && red != null) out = t < 0.62F ? step(dark, t / 0.62F) : step(red, (t - 0.62F) / 0.38F);
            else out = t < 0.5F ? rgb(new float[]{16, 13, 20}, new float[]{74, 64, 80}, t / 0.5F) : rgb(new float[]{92, 22, 30}, new float[]{168, 40, 46}, (t - 0.5F) / 0.5F);
        } else if (v > 0.30F) {
            float t = Math.min(1F, (v - 0.30F) / 0.6F);
            out = gold != null ? step(gold, 0.4F + 0.6F * t) : rgb(new float[]{110, 80, 28}, new float[]{240, 196, 92}, t);
        } else {
            out = (int) (r * 0.8F) | ((int) (g * 0.75F) << 8) | ((int) (b * 0.85F) << 16);
        }
        return (a << 24) | out;
    }
}
