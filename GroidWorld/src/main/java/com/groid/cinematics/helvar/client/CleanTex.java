package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Other mods' sprites made fit to be drawn large and added: many of Block Factory's keep colour (and a trace of alpha) in the pixels round
 * the art, which a big additive quad shows as a pale rectangle. Each is read from the pack at every resource reload, every pixel under
 * {@link #CUT} alpha made clear black, and registered as a texture of ours ({@code groidcinematics:clean/<ns>/<path>}); nothing of theirs
 * is shipped. {@link #of} names the clean copy; ask for it before the first reload is over (a class's static fields).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CleanTex {
    private static final int CUT = 24;
    private static final Map<ResourceLocation, ResourceLocation> CLEAN = new LinkedHashMap<>();

    private CleanTex() {}

    public static synchronized ResourceLocation of(ResourceLocation src) {
        return CLEAN.computeIfAbsent(src, s -> GroidCinematics.id("clean/" + s.getNamespace() + "/" + s.getPath()));
    }

    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) rm -> {
            HelvarFxDraw.touch();                      // its sprites name their clean copies as it loads
            int made = 0;
            Map<ResourceLocation, ResourceLocation> all;
            synchronized (CleanTex.class) {
                all = new LinkedHashMap<>(CLEAN);
            }
            for (var en : all.entrySet()) {
                var res = rm.getResource(en.getKey());
                if (res.isEmpty()) continue;
                try (InputStream in = res.get().open()) {
                    NativeImage img = NativeImage.read(in);
                    for (int y = 0; y < img.getHeight(); y++)
                        for (int x = 0; x < img.getWidth(); x++) {
                            int c = img.getPixelRGBA(x, y);
                            if ((c >>> 24) < CUT) img.setPixelRGBA(x, y, 0);
                        }
                    Minecraft.getInstance().getTextureManager().register(en.getValue(), new DynamicTexture(img));
                    made++;
                } catch (Exception ex) {
                    GroidCinematics.LOG.warn("[helvar] clean texture {}: {}", en.getKey(), ex.toString());
                }
            }
            GroidCinematics.LOG.info("[helvar] {} sprites cleaned", made);
        });
    }
}
