package com.groid.cine.client;

import com.groid.cine.CinematicEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderBlockScreenEffectEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client game-bus wiring for scenes: the clock, the camera, the held player, the hidden HUD, fog, world effects, the overlay. */
@Mod.EventBusSubscriber(modid = CinematicEngine.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CineClientEvents {
    private CineClientEvents() {}

    /** "Scene debug" (unbound until a player binds it): overlay, director's view, off. */
    static final net.minecraft.client.KeyMapping DEBUG_KEY = new net.minecraft.client.KeyMapping("key.cinematicengine.debug",
            com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(), "key.categories.cinematicengine");

    @Mod.EventBusSubscriber(modid = CinematicEngine.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Keys {
        private Keys() {}

        @SubscribeEvent
        public static void onKeys(net.minecraftforge.client.event.RegisterKeyMappingsEvent e) {
            e.register(DEBUG_KEY);
        }
    }

    @SubscribeEvent
    public static void onKey(net.minecraftforge.client.event.InputEvent.Key e) {
        if (e.getAction() == 1) SceneSkip.poke();
        while (DEBUG_KEY.consumeClick()) CineDebug.cycle();
    }

    @SubscribeEvent
    public static void onMouse(net.minecraftforge.client.event.InputEvent.MouseButton.Post e) {
        if (e.getAction() == 1) SceneSkip.poke();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            GameClock.tick(System.nanoTime(), Minecraft.getInstance().isPaused());
            SceneSkip.tick();
            freeze();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        CullingCompat.tick();
        ClientScenes.tick();
        if (ClientScenes.running() && !ClientScenes.keepsMusic()) silenceMusic(mc);
        if (hushed()) hushWorld(mc);
        CineCamera.tick();
        CineFx.tick();
    }

    /** Held: no input and no momentum (a jump or sprint into a scene must not carry on through it). Falling is left alone. */
    private static void freeze() {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.isPaused() || !ClientScenes.running() || p.isPassenger() || CineDebug.director()) return;
        var v = p.getDeltaMovement();
        p.setDeltaMovement(0, p.getAbilities().flying ? 0 : Math.min(0, v.y), 0);
        p.setSprinting(false);
        if (p.isFallFlying()) p.stopFallFlying();
    }

    /** No music under a scene (the world's, a record, a boss mod's theme): the scene is scored by its own sounds. */
    private static void silenceMusic(Minecraft mc) {
        mc.getMusicManager().stopPlaying();
        mc.getSoundManager().stop(null, net.minecraft.sounds.SoundSource.MUSIC);
        mc.getSoundManager().stop(null, net.minecraft.sounds.SoundSource.RECORDS);
    }

    /** Scenes that stand alone in the dark: the world's own sounds (ambience, weather, mobs, footsteps) are gone, only the scene's play. */
    private static boolean hushed() {
        return ClientScenes.hushed();
    }

    private static void hushWorld(Minecraft mc) {
        for (var src : new net.minecraft.sounds.SoundSource[]{net.minecraft.sounds.SoundSource.AMBIENT, net.minecraft.sounds.SoundSource.WEATHER,
                net.minecraft.sounds.SoundSource.NEUTRAL, net.minecraft.sounds.SoundSource.BLOCKS, net.minecraft.sounds.SoundSource.PLAYERS,
                net.minecraft.sounds.SoundSource.HOSTILE}) {
            // the scene's own sounds are short and are let play out; anything else of these kinds is cut each tick
            if (src != net.minecraft.sounds.SoundSource.HOSTILE) mc.getSoundManager().stop(null, src);
        }
    }

    @SubscribeEvent
    public static void onPlaySound(net.minecraftforge.client.event.sound.PlaySoundEvent event) {
        var s = event.getSound();
        if (s == null || !ClientScenes.running()) return;
        if (hushed() && !CineSound.isOwn()) {
            event.setSound(null);
            return;
        }
        if (ClientScenes.keepsMusic()) return;
        if (s.getSource() == net.minecraft.sounds.SoundSource.MUSIC || s.getSource() == net.minecraft.sounds.SoundSource.RECORDS) event.setSound(null);
    }

    @SubscribeEvent
    public static void onSoundStarted(net.minecraftforge.client.event.sound.PlaySoundSourceEvent event) {
        CineSound.started(event.getSound(), event.getChannel());
    }

    @SubscribeEvent
    public static void onMovement(MovementInputUpdateEvent event) {
        // held through a scene, except in the director's view, where you walk the set while it plays
        if (!ClientScenes.running() || CineDebug.director()) return;
        var in = event.getInput();
        in.forwardImpulse = 0;
        in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = false;
        in.jumping = false;
        in.shiftKeyDown = false;
    }

    /**
     * No attacking, using or picking through a scene: the camera is not you then, so a click aimed from it can land on your own
     * body, and the server kicks anyone who attacks themselves (Papon's lesson).
     */
    @SubscribeEvent
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientScenes.running() || (mc.player != null && mc.getCameraEntity() != mc.player)) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    /** Before each frame: a per-frame camera path is placed for exactly this frame. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        GameClock.frame();
        SceneCtx c = ClientScenes.ctx();
        if (c != null) FrameTimes.frame(c);
        if (Minecraft.getInstance().isPaused()) return;
        FrameTimes.begin();
        CineCamera.frame(event.renderTickTime);
        FrameTimes.end();
    }

    /** A scene that keeps the stage to its own actors: the world's mobs and other players are not drawn (the actors are, see {@link com.groid.cine.fx.Actor}). */
    @SubscribeEvent
    public static void onRenderLiving(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (com.groid.cine.fx.Actor.drawing()) return;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        if (c == null || s == null || !s.hides(c, event.getEntity())) return;
        if (event.getEntity() == Minecraft.getInstance().player && s.showSelf(c)) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (CineCamera.isActive()) event.setRoll(event.getRoll() + CineCamera.roll((float) event.getPartialTick()));
        CineFx.applyShake(event);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (CineCamera.isActive()) event.setFOV(CineCamera.fov((float) event.getPartialTick()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        var fog = fog((float) event.getPartialTick());
        if (fog == null || fog.k() <= 0) return;
        float k = Mth.clamp(fog.k(), 0, 1);
        float e = k * k * (3 - 2 * k);
        float near = fog.near() >= 0 ? Math.min(fog.near(), fog.far() - 0.5F) : Math.min(event.getNearPlaneDistance(), fog.far() * 0.1F);
        event.setNearPlaneDistance(Mth.lerp(e, event.getNearPlaneDistance(), near));
        event.setFarPlaneDistance(Mth.lerp(e, event.getFarPlaneDistance(), fog.far()));
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        var fog = fog((float) event.getPartialTick());
        if (fog == null || fog.k() <= 0) return;
        float k = Mth.clamp(fog.k(), 0, 1);
        event.setRed(Mth.lerp(k, event.getRed(), fog.r()));
        event.setGreen(Mth.lerp(k, event.getGreen(), fog.g()));
        event.setBlue(Mth.lerp(k, event.getBlue(), fog.b()));
    }

    private static CineScript.Fog fog(float partial) {
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        return c == null || s == null ? null : s.fog(c, partial);
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        if (c == null || s == null) return;
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        CineFx.view(event.getFrustum());
        FrameTimes.begin();
        s.render(c, event.getPoseStack(), buffers, event.getCamera().getPosition(), event.getPartialTick());
        buffers.endBatch();
        FrameTimes.end();
        CineHud.renderCaptions(event.getPoseStack(), buffers, event.getCamera().getPosition(), event.getPartialTick());
        CineDebug.render(event.getPoseStack(), buffers, event.getCamera().getPosition(), event.getPartialTick());
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        if (CineCamera.isActive()) event.setCanceled(true);
    }

    /** Only titles and sound subtitles stay up (lines are subtitled in the letterbox). */
    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!CineCamera.isActive()) return;
        var id = event.getOverlay().id();
        if (id.equals(VanillaGuiOverlay.TITLE_TEXT.id()) || id.equals(VanillaGuiOverlay.SUBTITLES.id())) return;
        event.setCanceled(true);
    }

    /** The camera stands where it likes: the player's own body must not block it (unless the shot is over their shoulder). */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!CineCamera.isActive() || event.getEntity() != mc.player) return;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        if (c != null && s != null && s.showSelf(c)) return;
        event.setCanceled(true);
    }

    /** No name over anyone's head in a shot (your own floats in front of the camera when it stands behind you). */
    @SubscribeEvent
    public static void onNameTag(net.minecraftforge.client.event.RenderNameTagEvent event) {
        if (CineCamera.isActive()) event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    /** No on-fire or in-wall overlay over a shot: the camera is not in your eyes. */
    @SubscribeEvent
    public static void onScreenEffect(RenderBlockScreenEffectEvent event) {
        if (CineCamera.isActive()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onGui(RenderGuiEvent.Post event) {
        int w = event.getWindow().getGuiScaledWidth(), h = event.getWindow().getGuiScaledHeight();
        if (ClientScenes.running() || CineCamera.bars(event.getPartialTick()) > 0 || CineFx.fade(event.getPartialTick()) > 0
                || CineFx.flash(event.getPartialTick()) > 0 || CineFx.tint(event.getPartialTick()) > 0.004F || CineHud.hasTitle() || CineHud.hasBark()
                || CineHud.hasCard()) CineHud.render(event.getGuiGraphics(), w, h, event.getPartialTick());
        // over everything, the letterbox included
        if (CineDebug.on()) CineDebug.hud(event.getGuiGraphics(), w, h);
    }
}
