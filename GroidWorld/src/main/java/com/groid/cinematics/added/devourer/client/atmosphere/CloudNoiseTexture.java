package com.groid.cinematics.added.devourer.client.atmosphere;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class CloudNoiseTexture {
    private static final int SIZE = 256;
    private static final int BASE_LATTICE = 4;
    private static final int OCTAVES = 4;
    private static final float MASK_EDGE0 = 0.42f;
    private static final float MASK_EDGE1 = 0.72f;
    private static ResourceLocation location = null;

    private CloudNoiseTexture() {
    }

    public static ResourceLocation get() {
        if (location == null) {
            NativeImage image = new NativeImage(NativeImage.Format.RGBA, 256, 256, false);
            CloudNoiseTexture.bake(image);
            DynamicTexture texture = new DynamicTexture(image);
            location = new ResourceLocation("groidcinematics", "dynamic/cloud_noise");
            Minecraft.getInstance().getTextureManager().register(location, (AbstractTexture)texture);
            RenderSystem.bindTexture((int)texture.getId());
            GlStateManager._texParameter((int)3553, (int)10242, (int)10497);
            GlStateManager._texParameter((int)3553, (int)10243, (int)10497);
        }
        return location;
    }

    private static void bake(NativeImage image) {
        RandomSource random = RandomSource.create((long)202431750L);
        float[][][] lattice = new float[4][][];
        for (int octave = 0; octave < 4; ++octave) {
            int cells = 4 << octave;
            lattice[octave] = new float[cells][cells];
            for (int x = 0; x < cells; ++x) {
                for (int y = 0; y < cells; ++y) {
                    lattice[octave][x][y] = random.nextFloat();
                }
            }
        }
        for (int px = 0; px < 256; ++px) {
            for (int py = 0; py < 256; ++py) {
                float noise = 0.0f;
                float amplitude = 1.0f;
                float total = 0.0f;
                for (int octave = 0; octave < 4; ++octave) {
                    int cells = 4 << octave;
                    noise += amplitude * CloudNoiseTexture.sample(lattice[octave], cells, (float)(px * cells) / 256.0f, (float)(py * cells) / 256.0f);
                    total += amplitude;
                    amplitude *= 0.55f;
                }
                float mask = Mth.clamp((float)(((noise /= total) - 0.42f) / 0.30000004f), (float)0.0f, (float)1.0f);
                mask = mask * mask * (3.0f - 2.0f * mask);
                int a = (int)(mask * 255.0f);
                int luminance = (int)((0.35f + 0.65f * noise) * 255.0f);
                image.setPixelRGBA(px, py, a << 24 | luminance << 16 | luminance << 8 | luminance);
            }
        }
    }

    private static float sample(float[][] grid, int cells, float x, float y) {
        int x0 = (int)x % cells;
        int y0 = (int)y % cells;
        int x1 = (x0 + 1) % cells;
        int y1 = (y0 + 1) % cells;
        float fx = x - (float)((int)x);
        float fy = y - (float)((int)y);
        fx = fx * fx * (3.0f - 2.0f * fx);
        fy = fy * fy * (3.0f - 2.0f * fy);
        float top = Mth.lerp((float)fx, (float)grid[x0][y0], (float)grid[x1][y0]);
        float bottom = Mth.lerp((float)fx, (float)grid[x0][y1], (float)grid[x1][y1]);
        return Mth.lerp((float)fy, (float)top, (float)bottom);
    }
}

