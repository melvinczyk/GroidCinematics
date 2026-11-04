package com.groid.cinematics.memory.client;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.client.ui.DelveHud;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/** A delve's one key, the Build screen, live only inside one and rebindable under Controls. */
public final class DelveKeys {
    public static final KeyMapping BOOK = new KeyMapping("key.groidcinematics.delve_build", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "key.categories.groidcinematics");

    private DelveKeys() {}

    public static void register(RegisterKeyMappingsEvent e) {
        e.register(BOOK);
    }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (BOOK.consumeClick()) pressed = true;
        if (pressed && mc.player != null && mc.screen == null && DelveHud.active()) CineNetwork.CHANNEL.sendToServer(new CineNetwork.DelveBuildKey());
    }
}
