package com.groid.cinematics.core.config.client;

import com.groid.cinematics.core.config.ConfigSync;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;

import java.util.List;

/** The client end of {@code /groid config}: what the server sends goes to the settings screen. */
public final class ConfigClient {
    private ConfigClient() {}

    public static void data(List<ConfigSync.Entry> entries, boolean canEdit) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ConfigScreen open) open.update(entries, canEdit);
        else mc.setScreen(new ConfigScreen(entries, canEdit));
    }

    public static void result(CineNetwork.ConfigResult r) {
        if (Minecraft.getInstance().screen instanceof ConfigScreen open) open.result(r);
    }
}
