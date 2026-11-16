/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderTarget
 *  com.mojang.blaze3d.platform.GlStateManager
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.PostChain
 *  net.minecraft.client.renderer.PostPass
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.groid.cinematics.added.lab.api.client.shader;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public class DirectPostShaderRenderer {
    private PostChain postChain;
    private RenderTarget tempTarget;
    private final ResourceLocation postShaderLocation;
    private int lastWidth = -1;
    private int lastHeight = -1;

    public DirectPostShaderRenderer(ResourceLocation postShaderLocation) {
        this.postShaderLocation = postShaderLocation;
    }

    public void initialize(ResourceManager resourceManager) throws IOException {
        if (this.postChain != null) {
            this.postChain.close();
        }
        if (this.tempTarget != null) {
            this.tempTarget.destroyBuffers();
        }
        Minecraft mc = Minecraft.getInstance();
        this.postChain = new PostChain(mc.getTextureManager(), resourceManager, mc.getMainRenderTarget(), this.postShaderLocation);
        this.lastWidth = mc.getWindow().getWidth();
        this.lastHeight = mc.getWindow().getHeight();
        this.postChain.resize(this.lastWidth, this.lastHeight);
        this.tempTarget = new RenderTarget(true){};
        this.tempTarget.createBuffers(this.lastWidth, this.lastHeight, Minecraft.ON_OSX);
    }

    public void renderToScreen() {
        if (this.postChain == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (this.lastWidth != mc.getWindow().getWidth() || this.lastHeight != mc.getWindow().getHeight()) {
            this.resize(mc.getWindow().getWidth(), mc.getWindow().getHeight());
        }
        RenderTarget mainTarget = mc.getMainRenderTarget();
        mainTarget.bindRead();
        this.tempTarget.bindWrite(false);
        GlStateManager._glBlitFrameBuffer((int)0, (int)0, (int)mainTarget.width, (int)mainTarget.height, (int)0, (int)0, (int)this.tempTarget.width, (int)this.tempTarget.height, (int)256, (int)9728);
        mainTarget.bindWrite(false);
        this.postChain.process(mc.getFrameTime());
        mainTarget.unbindWrite();
        mc.getMainRenderTarget().bindWrite(true);
    }

    private void resize(int width, int height) {
        if (this.postChain != null) {
            this.postChain.resize(width, height);
        }
        if (this.tempTarget != null) {
            this.tempTarget.resize(width, height, Minecraft.ON_OSX);
        }
        this.lastWidth = width;
        this.lastHeight = height;
    }

    public void setUniform(String name, float value) {
        if (this.postChain == null) {
            return;
        }
        for (PostPass pass : com.groid.cinematics.added.lab.iron.PostChainAccess.passes(this.postChain)) {
            if (pass.getEffect().getUniform(name) == null) continue;
            pass.getEffect().safeGetUniform(name).set(value);
        }
    }

    public void setUniform(String name, float value1, float value2) {
        if (this.postChain == null) {
            return;
        }
        for (PostPass pass : com.groid.cinematics.added.lab.iron.PostChainAccess.passes(this.postChain)) {
            if (pass.getEffect().getUniform(name) == null) continue;
            pass.getEffect().safeGetUniform(name).set(value1, value2);
        }
    }

    public void close() {
        if (this.postChain != null) {
            this.postChain.close();
            this.postChain = null;
        }
        if (this.tempTarget != null) {
            this.tempTarget.destroyBuffers();
            this.tempTarget = null;
        }
    }
}

