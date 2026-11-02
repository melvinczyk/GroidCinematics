package com.groid.cinematics.added.devourer.client.atmosphere;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SoftGlowTexture {
    private static final int SIZE = 64;
    private static ResourceLocation location = null;

    private SoftGlowTexture() {
    }

    public static ResourceLocation get() {
        if (location == null) {
            NativeImage image = new NativeImage(NativeImage.Format.RGBA, 64, 64, false);
            SoftGlowTexture.bake(image);
            DynamicTexture texture = new DynamicTexture(image);
            texture.setFilter(true, false);
            location = new ResourceLocation("groidcinematics", "dynamic/soft_glow");
            Minecraft.getInstance().getTextureManager().register(location, (AbstractTexture)texture);
        }
        return location;
    }

    private static void bake(NativeImage image) {
        float center = 31.5f;
        for (int px = 0; px < 64; ++px) {
            for (int py = 0; py < 64; ++py) {
                float dx = ((float)px - center) / center;
                float dy = ((float)py - center) / center;
                float distance = (float)Math.sqrt(dx * dx + dy * dy);
                float t = Mth.clamp((float)(1.0f - distance), (float)0.0f, (float)1.0f);
                float falloff = t * t * (3.0f - 2.0f * t);
                int a = (int)(falloff * falloff * 255.0f);
                image.setPixelRGBA(px, py, a << 24 | 0xFFFFFF);
            }
        }
    }
}

