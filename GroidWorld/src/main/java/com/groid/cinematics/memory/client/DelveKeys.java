package com.groid.cinematics.memory.client;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.client.ui.DelveHud;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * A delve's keys (docs/delve/OVERHAUL.md section 3), live only inside one and rebindable under Controls. Read from the raw key state as the armor powers' are, for every letter is taken in the
 * pack and a shared key must still fire. The server keeps every cooldown: the keys only ask.
 */
public final class DelveKeys {
    public static final KeyMapping DASH = key("delve_dash", GLFW.GLFW_KEY_LEFT_ALT), ART = key("delve_art", GLFW.GLFW_KEY_CAPS_LOCK), FLASK = key("delve_flask", GLFW.GLFW_KEY_GRAVE_ACCENT), BOOK = key("delve_build", GLFW.GLFW_KEY_RIGHT_BRACKET);
    private static final KeyMapping[] KEYS = {DASH, ART, FLASK, BOOK};
    private static final boolean[] held = new boolean[KEYS.length];

    private DelveKeys() {}

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.groidcinematics." + name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, "key.categories.groidcinematics");
    }

    public static void register(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : KEYS) e.register(k);
    }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;
        for (int i = 0; i < KEYS.length; i++) {
            boolean pressed = false;
            while (KEYS[i].consumeClick()) pressed = true;
            boolean down = mc.screen == null && raw(mc, KEYS[i]);
            if (down && !held[i]) pressed = true;
            held[i] = down;
            if (!pressed || !DelveHud.active() || mc.screen != null) continue;
            float dx = 0, dz = 0;
            if (i == 0) {                                                                          // the dash goes where you are moving
                float f = p.input.forwardImpulse, s = p.input.leftImpulse;
                double yaw = Math.toRadians(p.getYRot());
                dx = (float) (s * Math.cos(yaw) - f * Math.sin(yaw));
                dz = (float) (f * Math.cos(yaw) + s * Math.sin(yaw));
            }
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.DelveAct(i, dx, dz));
        }
    }

    private static boolean raw(Minecraft mc, KeyMapping k) {
        if (k.isUnbound()) return false;
        long window = mc.getWindow().getWindow();
        InputConstants.Key key = k.getKey();
        return key.getType() == InputConstants.Type.MOUSE ? GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS
                : key.getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(window, key.getValue());
    }
}
