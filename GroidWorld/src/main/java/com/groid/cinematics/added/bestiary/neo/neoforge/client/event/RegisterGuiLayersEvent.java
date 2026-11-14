/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.client.event.RegisterGuiOverlaysEvent
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.client.event;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import com.groid.cinematics.added.bestiary.v21.DeltaTracker;
import com.groid.cinematics.added.bestiary.v21.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;

public class RegisterGuiLayersEvent
extends Event {
    private final RegisterGuiOverlaysEvent forge;

    public RegisterGuiLayersEvent(RegisterGuiOverlaysEvent forge) {
        this.forge = forge;
    }

    public void registerBelow(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        this.forge.registerBelow(other, id.getPath(), (gui, g, partial, w, h) -> layer.render(g, DeltaTracker.of(partial)));
    }

    public void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        this.forge.registerAbove(other, id.getPath(), (gui, g, partial, w, h) -> layer.render(g, DeltaTracker.of(partial)));
    }

    public void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
        this.forge.registerAboveAll(id.getPath(), (gui, g, partial, w, h) -> layer.render(g, DeltaTracker.of(partial)));
    }
}

