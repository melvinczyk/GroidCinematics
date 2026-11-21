package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * The power keys, all rebindable under Controls (X: the set's first move, Y: its second, mouse side button: its third; every letter is
 * taken in the pack, and X and Y only share with other armors' ability keys, which cannot be worn at once), and the Harbinger's thrusters: jump held in the air flies, for as long as the fuel
 * lasts. The flight is the client's own movement (as all player movement is); the server is told the thrusters are lit, for their fire,
 * their sound, and so it does not think a flying player a cheat.
 */
public final class PowerKeys {
    public static final KeyMapping PRIMARY = new KeyMapping("key.groidcinematics.power_primary", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.groidcinematics");
    public static final KeyMapping ULTIMATE = new KeyMapping("key.groidcinematics.power_ultimate", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.groidcinematics");
    /** The third move, on the sets that have one: the mouse's side button (the one input the pack leaves free). */
    public static final KeyMapping THIRD = new KeyMapping("key.groidcinematics.power_third", KeyConflictContext.IN_GAME,
            InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_4, "key.categories.groidcinematics");
    /** The fourth move, on the few sets that have one: the mouse's other side button. */
    public static final KeyMapping FOURTH = new KeyMapping("key.groidcinematics.power_fourth", KeyConflictContext.IN_GAME,
            InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_5, "key.categories.groidcinematics");
    public static final KeyMapping[] KEYS = {PRIMARY, ULTIMATE, THIRD, FOURTH};

    /** Ticks of thrust a full tank holds, and how long the thrusters have been off the ground (a jump must leave it first). */
    public static final int FUEL = 120;
    private static float fuel = FUEL;
    private static int airborne, groundTicks;
    private static boolean jetting;
    private static net.minecraft.client.multiplayer.ClientLevel level;
    private static final boolean[] held = new boolean[KEYS.length];

    private PowerKeys() {}

    public static void register(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : KEYS) e.register(k);
    }

    public static float fuel() {
        return fuel / FUEL;
    }

    public static boolean jetting() {
        return jetting;
    }

    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        boolean scene = ClientScenes.running();
        if (mc.level != level) {
            level = mc.level;
            PowerHud.reset();
        }
        for (int slot = 0; slot < KEYS.length; slot++) {
            // the click count is shared with every other mod's binding on the same key; the raw key state is not, so either one fires the move (once a tick)
            boolean pressed = false;
            while (KEYS[slot].consumeClick()) pressed = true;
            boolean down = mc.screen == null && raw(mc, KEYS[slot]);
            if (down && !held[slot]) pressed = true;
            held[slot] = down;
            // the server keeps the cooldowns: a stale client clock must never swallow a press
            if (pressed && !scene) CineNetwork.CHANNEL.sendToServer(new CineNetwork.PowerKey(slot));
        }
        thrusters(mc, p, scene);
    }

    private static boolean raw(Minecraft mc, KeyMapping k) {
        if (k.isUnbound()) return false;
        long window = mc.getWindow().getWindow();
        InputConstants.Key key = k.getKey();
        return key.getType() == InputConstants.Type.MOUSE ? GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS
                : key.getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(window, key.getValue());
    }

    private static void thrusters(Minecraft mc, LocalPlayer p, boolean scene) {
        String set = Powers.worn(p);
        boolean has = set.equals("harbinger") || set.equals("dragon");  // the Harbinger's thrusters; the Infernal Dragon's wings
        if (p.onGround() || p.isInWater() || p.getAbilities().flying || p.isPassenger()) {
            airborne = 0;
            if (++groundTicks > 10) fuel = Math.min(FUEL, fuel + 2F);
        } else {
            airborne++;
            groundTicks = 0;
        }
        boolean want = has && !scene && airborne > 5 && mc.options.keyJump.isDown() && !p.isFallFlying() && fuel > 0;
        if (want) {
            fuel--;
            Vec3 v = p.getDeltaMovement();
            // lift against the fall (gravity takes 0.08 a tick): a hard push up, easing as it rises; forward, the thrust leans with the look
            double up = v.y < 0 ? Math.min(0.2, v.y * 0.4 + 0.15) : Math.min(0.26, v.y + 0.1);
            Vec3 look = p.getLookAngle().multiply(1, 0, 1);
            double fwd = p.zza > 0 ? 0.045 : 0;
            Vec3 h = new Vec3(v.x, 0, v.z).add(look.normalize().scale(fwd));
            if (h.length() > 0.9) h = h.normalize().scale(0.9);
            p.setDeltaMovement(h.x, up, h.z);
            p.fallDistance = 0;
        }
        if (want != jetting) {
            jetting = want;
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PowerJet(want));
        }
    }
}
