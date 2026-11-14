/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package com.groid.cinematics.added.bestiary.v21;

import com.groid.cinematics.added.bestiary.v21.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public final class LayeredDraw {
    private LayeredDraw() {
    }

    @FunctionalInterface
    public static interface Layer {
        public void render(GuiGraphics var1, DeltaTracker var2);
    }
}

