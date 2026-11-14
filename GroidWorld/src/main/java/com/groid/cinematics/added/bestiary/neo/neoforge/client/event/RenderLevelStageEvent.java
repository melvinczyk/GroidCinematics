/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Camera
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import com.groid.cinematics.added.bestiary.v21.DeltaTracker;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4f;

public class RenderLevelStageEvent
extends Event {
    private final Stage stage;
    private final net.minecraftforge.client.event.RenderLevelStageEvent forge;

    public RenderLevelStageEvent(Stage stage, net.minecraftforge.client.event.RenderLevelStageEvent forge) {
        this.stage = stage;
        this.forge = forge;
    }

    public Stage getStage() {
        return this.stage;
    }

    public LevelRenderer getLevelRenderer() {
        return this.forge.getLevelRenderer();
    }

    public PoseStack getPoseStack() {
        return this.forge.getPoseStack();
    }

    public Matrix4f getModelViewMatrix() {
        return this.forge.getPoseStack().last().pose();
    }

    public Matrix4f getProjectionMatrix() {
        return this.forge.getProjectionMatrix();
    }

    public int getRenderTick() {
        return this.forge.getRenderTick();
    }

    public DeltaTracker getPartialTick() {
        return DeltaTracker.of(this.forge.getPartialTick());
    }

    public Camera getCamera() {
        return this.forge.getCamera();
    }

    public Frustum getFrustum() {
        return this.forge.getFrustum();
    }

    public static enum Stage {
        AFTER_SKY,
        AFTER_SOLID_BLOCKS,
        AFTER_ENTITIES,
        AFTER_BLOCK_ENTITIES,
        AFTER_TRANSLUCENT_BLOCKS,
        AFTER_PARTICLES,
        AFTER_WEATHER,
        AFTER_LEVEL;

    }
}

