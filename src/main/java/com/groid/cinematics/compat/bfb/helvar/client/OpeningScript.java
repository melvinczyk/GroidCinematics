package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.PlayerActor;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Reign of Helvar's opening titles (docs/HELVAR_OPENING.md; the parts: {@link HelvarOpening}). The scene's clock is laid on the song (song
 * time = the part's start + the scene's tick), and each moment of the song belongs to one reel: the throne, the host, the four, the two he
 * took. The camera is placed every frame from the reel's own paths, the world's mobs are hidden (only the actors are on the stage), and no
 * text is drawn: clean plates for the edit. Only Helvar's three lines are heard; the song is laid on in the edit.
 */
public final class OpeningScript implements CineScript {
    private final HelvarOpening.Part part;
    @Nullable private List<OpeningReel> reels;

    public OpeningScript(HelvarOpening.Part part) {
        this.part = part;
    }

    private List<OpeningReel> reels(SceneCtx c) {
        if (reels != null) return reels;
        reels = new ArrayList<>();
        switch (part) {
            case THRONE -> reels.add(new OpeningThrone(c));
            case NETHER -> reels.add(new OpeningHost(c, OpeningHost.NETHER));
            case OVERWORLD -> reels.add(new OpeningHost(c, OpeningHost.OVERWORLD));
            case ZERO, MEX, BLIND, MELVIN -> reels.add(new OpeningFour(c, part));
            case PALADIN -> reels.add(new OpeningBoss(c, true));
            case ENFORCER -> reels.add(new OpeningBoss(c, false));
            case HALL -> reels.add(new OpeningHall(c));
            case AZAZEL -> reels.add(new OpeningAzazel(c));
        }
        return reels;
    }

    /** Song time now (ticks): the part's own stretch, after its pre-roll. */
    private float song(SceneCtx c, float partial) {
        return part.song(c.time(partial));
    }

    /** Still in the black pre-roll (the cast taking its places). */
    private boolean preroll(SceneCtx c, float partial) {
        return song(c, partial) < part.from;
    }

    @Nullable
    private OpeningReel reel(SceneCtx c, float s) {
        List<OpeningReel> rs = reels(c);
        for (OpeningReel r : rs) if (s < r.to()) return r;
        return rs.isEmpty() ? null : rs.get(rs.size() - 1);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        return frameShot(c, 0F);
    }

    @Override
    public @Nullable Shot frameShot(SceneCtx c, float partial) {
        float s = song(c, partial);
        OpeningReel r = reel(c, s);
        return r == null ? null : keepIn(r.shot(s));
    }

    /** How far the camera may stray from the operator's own body: past it the chunks are not loaded, or are beyond the render distance. */
    private static final double REACH = 40;

    /**
     * Every shot kept where the world is: within {@link #REACH} of the operator (who stands where the part was run, holding the chunks),
     * and in the Nether under its bedrock roof and over its floor (never out in the void above it). The look stays on its subject.
     */
    private static Shot keepIn(Shot sh) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return sh;
        Vec3 me = mc.player.position().add(0, 1.6, 0);
        Vec3 eye = sh.eye();
        Vec3 d = eye.subtract(me);
        if (d.length() > REACH) eye = me.add(d.normalize().scale(REACH));
        if (mc.level.dimensionType().hasCeiling()) eye = new Vec3(eye.x, net.minecraft.util.Mth.clamp(eye.y, mc.level.getMinBuildHeight() + 6, 118), eye.z);
        if (eye == sh.eye()) return sh;
        return new Shot(eye, sh.lookAt(), sh.fov(), sh.roll(), sh.cut(), sh.free(), sh.exact());
    }

    @Override
    public boolean hideMobs(SceneCtx c) {
        return true;
    }

    @Override
    public boolean hides(SceneCtx c, net.minecraft.world.entity.Entity e) {
        float s = song(c, net.minecraft.client.Minecraft.getInstance().getFrameTime());
        OpeningReel r = reel(c, s);
        return r == null || r.hides(s, e);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        int s = Math.round(part.song(t));
        if (t == 0) {
            CineFx.vignette(0.35F);
            OpeningKit.forget();
        }
        // no advancement or recipe toasts on film
        net.minecraft.client.Minecraft.getInstance().getToasts().clear();
        OpeningReel r = reel(c, s);
        if (r != null && s >= part.from) r.tick(s);
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float s = song(c, partial);
        OpeningReel r = reel(c, s);
        if (r != null) r.render(s, pose, buffers, cam);
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float s = song(c, partial);
        if (preroll(c, partial)) {
            OpeningKit.wash(g, w, h, 0x000000, 1);
            return;
        }
        OpeningReel r = reel(c, s);
        if (r != null) r.hud(s, g, w, h);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float s = song(c, partial);
        OpeningReel r = reel(c, s);
        return r == null ? null : r.fog(s);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0, 1);
        OpeningKit.forget();
        PlayerActor.forget();
    }
}
