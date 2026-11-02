package com.groid.cinematics.added.asterion.port.compat;

import net.minecraft.client.Minecraft;

public final class ClientTime {
    public static float partialTick() {
        return Minecraft.getInstance().getFrameTime();
    }
}

