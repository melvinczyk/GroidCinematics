/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterShadersEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.client.NativeModelRenderer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class StormShaders {
    static ShaderInstance clouds;
    static ShaderInstance nativeModel;
    static ShaderInstance skyLightning;

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        NativeModelRenderer.reload();
        event.registerShader(new ShaderInstance(event.getResourceProvider(), GeneratedMod.id("native_model"), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), shader -> {
            nativeModel = shader;
            NativeModelRenderer.preload();
        });
        event.registerShader(new ShaderInstance(event.getResourceProvider(), GeneratedMod.id("storm_clouds"), DefaultVertexFormat.POSITION_COLOR), shader -> {
            clouds = shader;
        });
        event.registerShader(new ShaderInstance(event.getResourceProvider(), GeneratedMod.id("sky_lightning"), DefaultVertexFormat.POSITION_COLOR), shader -> {
            skyLightning = shader;
        });
    }

    private StormShaders() {
    }
}

