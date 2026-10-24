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
            case PLAYERS -> reels.add(new OpeningFour(c));
            case BOSSES -> reels.add(new OpeningTaken(c));
            case FULL -> {
                reels.add(new OpeningThrone(c));
                reels.add(new OpeningHost(c, OpeningHost.BOTH));
                reels.add(new OpeningFour(c));
                reels.add(new OpeningTaken(c));
            }
        }
        return reels;
    }

    /** Song time now (ticks). */
    private float song(SceneCtx c, float partial) {
        return part.from + c.time(partial);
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
        return r == null ? null : r.shot(s);
    }

    @Override
    public boolean hideMobs(SceneCtx c) {
        return true;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        int s = part.from + t;
        if (t == 0) {
            CineFx.vignette(0.35F);
            OpeningKit.forget();
        }
        OpeningReel r = reel(c, s);
        if (r != null) r.tick(s);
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
