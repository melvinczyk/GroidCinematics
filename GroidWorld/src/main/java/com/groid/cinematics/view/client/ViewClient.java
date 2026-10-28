package com.groid.cinematics.view.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Battle view on the client: the server has put the camera on the viewed player; here the viewer picks the angle (V: point of view, behind, in
 * front, as F5 does) and sees what the viewed player sees: their HUD ({@link ViewOverlay}), their arms and held items in the point of view
 * ({@link ViewHands}), and the effects that change sight (blindness and darkness on the viewed entity, where the game's fog looks; night vision,
 * nausea and darkness on the viewer, where its lightmap and screen warp look; each taken off again when the view ends). The spectator's own controls
 * that would pull the camera away (sneak, the hotbar keys' spectator menu, the scroll wheel) are held while viewing.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ViewClient {
    private static final CameraType[] ANGLES = {CameraType.FIRST_PERSON, CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT};
    private static final String[] NAMES = {"Point of view", "Behind", "In front"};
    /** Sight effects the game reads off the camera entity (fog) and off the local player (lightmap, nausea's warp). */
    private static final Set<MobEffect> ON_VIEWED = Set.of(MobEffects.BLINDNESS, MobEffects.DARKNESS);
    private static final Set<MobEffect> ON_VIEWER = Set.of(MobEffects.NIGHT_VISION, MobEffects.CONFUSION, MobEffects.DARKNESS);

    public static final KeyMapping ANGLE = new KeyMapping("key.groidcinematics.view_angle", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.groidcinematics");

    private static boolean active;
    private static int target = -1;
    private static String name = "";
    private static CameraType saved;
    private static CineNetwork.ViewHud data;
    /** The sight effects put on the viewed entity and on the viewer, to take off again. */
    private static final Set<MobEffect> putOnViewed = new HashSet<>(), putOnViewer = new HashSet<>();
    private static LivingEntity mirroredOn;

    private ViewClient() {}

    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Keys {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent e) {
            e.register(ANGLE);
        }
    }

    public static boolean active() {
        return active;
    }

    /** The latest HUD data from the server, or null before the first. */
    static CineNetwork.ViewHud data() {
        return data;
    }

    /** The viewed entity on this client, or null (not viewing, or not loaded here yet). */
    public static LivingEntity viewed() {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.level == null) return null;
        Entity e = mc.level.getEntity(target);
        if (e instanceof LivingEntity le && e != mc.player) return le;
        return mc.getCameraEntity() instanceof LivingEntity le && le != mc.player ? le : null;
    }

    /** Whether the viewed one's arms are drawn in place of the viewer's ({@code view/mixin/ViewHandsMixin}). */
    public static boolean drawsHands() {
        return active && !com.groid.cine.client.ClientScenes.running() && Minecraft.getInstance().options.getCameraType().isFirstPerson() && viewed() != null;
    }

    public static void state(boolean on, int entity, String who) {
        Minecraft mc = Minecraft.getInstance();
        if (on && !active) {
            saved = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
        if (!on && active && saved != null) mc.options.setCameraType(saved);
        if (!on || entity != target) {
            unmirror();
            data = null;
        }
        active = on;
        target = entity;
        name = who;
        ViewOverlay.reset();
        ViewHands.reset(viewed());
    }

    public static void hud(CineNetwork.ViewHud d) {
        if (!active) return;
        data = d;
        mirror();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            active = false;
            data = null;
            putOnViewed.clear();
            putOnViewer.clear();
            mirroredOn = null;
            return;
        }
        if (!active) return;
        if (e.phase == TickEvent.Phase.START) {
            // before the game reads its keys: a spectator's sneak lets go of the camera and its hotbar keys open the spectator menu
            mc.options.keyShift.setDown(false);
            for (KeyMapping k : mc.options.keyHotbarSlots) while (k.consumeClick()) ;
            return;
        }
        while (ANGLE.consumeClick()) nextAngle();
        LivingEntity t = viewed();
        if (t == null || data == null) return;
        if (t != mirroredOn) mirror();
        ItemStack held = data.hotbar().size() == 9 ? data.hotbar().get(Math.min(8, Math.max(0, data.selected()))) : t.getMainHandItem();
        ViewOverlay.tick(held);
        ViewHands.tick(t, data.selected(), data.attack());
    }

    /** The viewed one's body in the point of view, drawn by Player Animator during a swing: its held items only ({@link ViewAnims}). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void preRender(RenderLivingEvent.Pre<?, ?> e) {
        if (active) ViewAnims.pre(e);
    }

    @SubscribeEvent(receiveCanceled = true)
    public static void postRender(RenderLivingEvent.Post<?, ?> e) {
        ViewAnims.post();
    }

    /** The scroll wheel is the spectator's flying speed and menu: held while viewing. */
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent e) {
        if (active && Minecraft.getInstance().screen == null) e.setCanceled(true);
    }

    public static int effectCount() {
        return data == null ? 0 : data.effects().size();
    }

    /** The next angle: point of view, behind, in front (from wherever F5 left it). */
    public static void nextAngle() {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(ANGLES[(angle() + 1) % ANGLES.length]);
    }

    private static int angle() {
        CameraType c = Minecraft.getInstance().options.getCameraType();
        for (int i = 0; i < ANGLES.length; i++) if (ANGLES[i] == c) return i;
        return 0;
    }

    /** Puts the viewed one's sight effects where the game looks for them, and takes off those that have ended. */
    private static void mirror() {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity t = viewed();
        if (t != mirroredOn) unmirror();
        if (t == null || data == null || mc.player == null) return;
        mirroredOn = t;
        sync(t, ON_VIEWED, putOnViewed, data.effects());
        sync(mc.player, ON_VIEWER, putOnViewer, data.effects());
    }

    private static void sync(LivingEntity on, Set<MobEffect> kinds, Set<MobEffect> put, List<MobEffectInstance> effects) {
        var map = on.getActiveEffectsMap();
        for (MobEffect kind : kinds) {
            MobEffectInstance want = null;
            for (MobEffectInstance m : effects) if (m.getEffect() == kind) want = m;
            if (want != null) {
                // put once and left to run (a fresh copy every update would restart darkness's fade in); a real effect of its own is never touched
                if (!map.containsKey(kind)) {
                    map.put(kind, new MobEffectInstance(want));
                    put.add(kind);
                }
            } else if (put.remove(kind)) map.remove(kind);
        }
    }

    private static void unmirror() {
        Minecraft mc = Minecraft.getInstance();
        if (mirroredOn != null) for (MobEffect k : putOnViewed) mirroredOn.getActiveEffectsMap().remove(k);
        if (mc.player != null) for (MobEffect k : putOnViewer) mc.player.getActiveEffectsMap().remove(k);
        putOnViewed.clear();
        putOnViewer.clear();
        mirroredOn = null;
    }

    /** Who is being watched and how to get out, in the corner clear of the boss bars, effects and chat. */
    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.options.hideGui || com.groid.cine.client.ClientScenes.running()) return;
        GuiGraphics g = e.getGuiGraphics();
        g.drawString(mc.font, "Viewing " + name, 4, 4, 0xFFFFFF);
        g.drawString(mc.font, NAMES[angle()] + "  [" + ANGLE.getTranslatedKeyMessage().getString() + "] angle, /view stop", 4, 14, 0xAAAAAA);
    }
}
