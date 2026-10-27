package com.groid.cinematics.view.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Battle view on the client: the server has put the camera on the viewed player; here the viewer picks the angle (V: point of view, behind, in front)
 * and, in the point of view, sees the viewed player's hotbar, held item, health, food and effects (the server sends the hotbar, which other clients
 * never have; effects and the held item are on the entity). The viewer's own hand is not drawn.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ViewClient {
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final CameraType[] ANGLES = {CameraType.FIRST_PERSON, CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT};
    private static final String[] NAMES = {"Point of view", "Behind", "In front"};

    public static final KeyMapping ANGLE = new KeyMapping("key.groidcinematics.view_angle", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.groidcinematics");

    private static boolean active;
    private static int target = -1, angle;
    private static String name = "";
    private static CameraType saved;
    private static List<ItemStack> hotbar = List.of();
    private static ItemStack offhand = ItemStack.EMPTY;
    private static int selected, food, armor;
    private static List<MobEffectInstance> effects = List.of();
    private static float health, maxHealth;

    private ViewClient() {}

    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Keys {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent e) {
            e.register(ANGLE);
        }
    }

    public static void state(boolean on, int entity, String who) {
        Minecraft mc = Minecraft.getInstance();
        if (on && !active) {
            saved = mc.options.getCameraType();
            angle = 0;
        }
        if (!on && active && saved != null) mc.options.setCameraType(saved);
        if (on) mc.options.setCameraType(ANGLES[angle]);
        active = on;
        target = entity;
        name = who;
        if (!on) {
            hotbar = List.of();
            effects = List.of();
        }
    }

    public static void hud(List<ItemStack> items, ItemStack off, int sel, float hp, float max, int foodLevel, int armorValue, List<MobEffectInstance> fx) {
        effects = fx;
        hotbar = items;
        offhand = off;
        selected = sel;
        health = hp;
        maxHealth = max;
        food = foodLevel;
        armor = armorValue;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            active = false;
            return;
        }
        while (ANGLE.consumeClick()) nextAngle();
    }

    public static int effectCount() {
        return effects.size();
    }

    /** The next angle: point of view, behind, in front. */
    public static void nextAngle() {
        if (!active) return;
        angle = (angle + 1) % ANGLES.length;
        Minecraft.getInstance().options.setCameraType(ANGLES[angle]);
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent e) {
        if (active) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        g.drawCenteredString(mc.font, Component.literal("Viewing " + name + "  |  " + NAMES[angle] + "  |  [" + ANGLE.getTranslatedKeyMessage().getString()
                + "] angle, /view stop"), w / 2, 6, 0xFFFFFF);
        if (angle != 0 || hotbar.size() < 9) return;
        int x = w / 2 - 91, y = h - 22;
        g.blit(WIDGETS, x, y, 0, 0, 182, 22);
        g.blit(WIDGETS, x - 1 + selected * 20, y - 1, 0, 22, 24, 24);
        for (int i = 0; i < 9; i++) {
            g.renderItem(hotbar.get(i), x + 3 + i * 20, y + 3);
            g.renderItemDecorations(mc.font, hotbar.get(i), x + 3 + i * 20, y + 3);
        }
        if (!offhand.isEmpty()) {
            g.blit(WIDGETS, x - 29, y - 1, 24, 22, 29, 24);
            g.renderItem(offhand, x - 26, y + 3);
        }
        ItemStack held = hotbar.get(Math.min(8, Math.max(0, selected)));
        if (!held.isEmpty()) g.drawCenteredString(mc.font, held.getHoverName(), w / 2, y - 30, 0xFFFFFF);
        g.drawString(mc.font, String.format("Health %.0f/%.0f", health, maxHealth), x, y - 12, 0xFF5555);
        String stats = (food >= 0 ? "Food " + food + "  " : "") + "Armor " + armor;
        g.drawString(mc.font, stats, x + 182 - mc.font.width(stats), y - 12, 0xDDAA55);
        effects(mc, g, w);
    }

    private static void effects(Minecraft mc, GuiGraphics g, int w) {
        int y = 20;
        for (MobEffectInstance m : effects) {
            g.blit(w - 24, y, 0, 18, 18, mc.getMobEffectTextures().get(m.getEffect()));
            String t = (m.getAmplifier() > 0 ? "Lv" + (m.getAmplifier() + 1) + " " : "") + (m.isInfiniteDuration() ? "∞" : StringUtil.formatTickDuration(m.getDuration()));
            g.drawString(mc.font, t, w - 28 - mc.font.width(t), y + 5, 0xFFFFFF);
            y += 20;
        }
    }
}
