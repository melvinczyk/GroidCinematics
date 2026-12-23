package com.groid.cine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * A scene written as a list of beats instead of a class of {@code if (t < 40) ... else if}: shots laid end to end on the scene's clock, and
 * cues at ticks. It is a {@link CineScript}, so it registers like any other; a script class can also build one and hand its calls to it.
 * Every shot cuts in on its first tick unless {@link #blend} says to ease in; a {@link #path} is placed every frame. The overlay
 * ({@code /groid scene debug}) names the shot playing, and the director's view draws where the camera will go.
 *
 * <pre>
 * Storyboard.of()
 *     .shot(0, 40, "wide", (c, k, t) -> Cam.orbit(c.anchor, 22, 6, -30, 10, k, 60))
 *     .shot(40, 90, "push in", (c, k, t) -> Cam.dolly(c.at(14, 3, 2), c.at(6, 1, 2), c.anchor.add(0, 2, 0), Ease.INOUT.shape(k), 50))
 *     .path(90, 150, "whip", CamPath.of().key(0, a, look, 50).key(20, b, look, 40).key(60, c2, look, 30, 0, Ease.OUT))
 *     .line(45, "ignis", "intro_1", NAME, 0xFF6020)
 *     .at(90, (c, t) -> CineFx.flash(0xFFF2D0, 0.8F, 0.08F))
 *     .every(90, 150, 10, (c, t) -> CineSound.flat("minecraft:entity.warden.heartbeat", 1, 0.6F))
 *     .title(120, new CineHud.Title(...));
 * </pre>
 */
public class Storyboard implements CineScript {
    /** The camera through one shot: {@code k} 0..1 through it, {@code time} the scene's time (between ticks included). Use them, not the clock. */
    @FunctionalInterface
    public interface ShotFn {
        @Nullable
        Shot at(SceneCtx c, float k, float time);
    }

    /** Something that happens at a tick. */
    @FunctionalInterface
    public interface Cue {
        void run(SceneCtx c, int t);
    }

    private record Seg(int from, int to, String name, @Nullable ShotFn fn, @Nullable CamPath path, boolean blend) {}

    private record Span(int from, int to, int every, Cue cue) {}

    private final List<Seg> shots = new ArrayList<>();
    private final List<Span> cues = new ArrayList<>();
    @Nullable private BiFunction<SceneCtx, Float, Fog> fog;
    @Nullable private Predicate<SceneCtx> hideMobs;
    @Nullable private BiPredicate<SceneCtx, Entity> hides;
    @Nullable private Predicate<SceneCtx> showSelf;
    @Nullable private Hud hud;
    @Nullable private Render render;
    @Nullable private Cue end;
    private boolean hush;
    private final List<String[]> lines = new ArrayList<>();
    @Nullable private java.util.function.Consumer<CinePreload> preload;

    @FunctionalInterface
    public interface Hud {
        void draw(SceneCtx c, GuiGraphics g, int w, int h, float partial);
    }

    @FunctionalInterface
    public interface Render {
        void draw(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial);
    }

    protected Storyboard() {}

    public static Storyboard of() {
        return new Storyboard();
    }

    // ------------------------------------------------------------------ the camera

    /** A shot from tick {@code from} until {@code to}, worked out each tick and eased between ticks; it cuts in. */
    public Storyboard shot(int from, int to, String name, ShotFn fn) {
        shots.add(new Seg(from, to, name, fn, null, false));
        return this;
    }

    /** A keyframed move placed exactly every frame ({@link CamPath}; its key times count from {@code from}). */
    public Storyboard path(int from, int to, String name, CamPath path) {
        shots.add(new Seg(from, to, name, null, path, false));
        return this;
    }

    /** The shot added last eases in from the one before instead of cutting. */
    public Storyboard blend() {
        if (!shots.isEmpty()) {
            Seg s = shots.remove(shots.size() - 1);
            shots.add(new Seg(s.from, s.to, s.name, s.fn, s.path, true));
        }
        return this;
    }

    // ------------------------------------------------------------------ cues

    public Storyboard at(int t, Cue cue) {
        cues.add(new Span(t, t, 1, cue));
        return this;
    }

    /** Every tick from {@code from} until {@code to} (exclusive). */
    public Storyboard during(int from, int to, Cue cue) {
        cues.add(new Span(from, to - 1, 1, cue));
        return this;
    }

    /** Every {@code period} ticks from {@code from} until {@code to} (exclusive), the first at {@code from}. */
    public Storyboard every(int from, int to, int period, Cue cue) {
        cues.add(new Span(from, to - 1, Math.max(1, period), cue));
        return this;
    }

    /** A voiced, subtitled line ({@link CineSound#line}). */
    public Storyboard line(int t, String bank, String line, Component who, int color) {
        lines.add(new String[]{bank, line});
        return at(t, (c, u) -> CineSound.line(bank, line, c.anchor, who, color));
    }

    /** A voiced line whose subtitle is typed out as it is spoken. */
    public Storyboard lineTyped(int t, String bank, String line, Component who, int color) {
        lines.add(new String[]{bank, line});
        return at(t, (c, u) -> CineSound.lineTyped(bank, line, who, color));
    }

    /** A title card, with the sting under it. */
    public Storyboard title(int t, CineHud.Title title) {
        return at(t, (c, u) -> {
            CineHud.title(title);
            CineSound.sting();
        });
    }

    /** A place card in the corner ({@link CineHud#card}): where we are now. */
    public Storyboard card(int t, Component small, Component big, int ticks) {
        return at(t, (c, u) -> CineHud.card(small, big, ticks));
    }

    /** Words floating in the world at a point of the scene's own axes ({@link CineHud#caption}). */
    public Storyboard caption(int t, double front, double right, double up, Component text, int ticks) {
        return at(t, (c, u) -> CineHud.caption(text, c.at(front, right, up), ticks));
    }

    /** To black ({@code 1}) or back ({@code 0}), {@code speed} a tick. */
    public Storyboard fade(int t, float target, float speed) {
        return at(t, (c, u) -> CineFx.fade(target, speed));
    }

    // ------------------------------------------------------------------ the rest of a script

    public Storyboard fog(BiFunction<SceneCtx, Float, Fog> fog) {
        this.fog = fog;
        return this;
    }

    public Storyboard hideMobs(Predicate<SceneCtx> when) {
        this.hideMobs = when;
        return this;
    }

    public Storyboard hides(BiPredicate<SceneCtx, Entity> which) {
        this.hides = which;
        return this;
    }

    public Storyboard showSelf(Predicate<SceneCtx> when) {
        this.showSelf = when;
        return this;
    }

    public Storyboard hud(Hud hud) {
        this.hud = hud;
        return this;
    }

    public Storyboard render(Render render) {
        this.render = render;
        return this;
    }

    public Storyboard onEnd(Cue end) {
        this.end = end;
        return this;
    }

    /** The sounds and textures its cues use, made ready as it starts (its {@link #line lines} are already). */
    public Storyboard preload(java.util.function.Consumer<CinePreload> p) {
        this.preload = p;
        return this;
    }

    /** The world's own sounds are silenced through it (only the scene's are heard). */
    public Storyboard hush() {
        this.hush = true;
        return this;
    }

    // ------------------------------------------------------------------ as a CineScript

    @Nullable
    private Seg seg(float time) {
        Seg found = null;
        // the last one starting at or before the time wins, so a shot may be laid over another
        for (Seg s : shots) if (time >= s.from && time < s.to) found = s;
        return found;
    }

    @Nullable
    private Shot sample(SceneCtx c, Seg s, float time) {
        if (s.path != null) return s.path.at(time - s.from);
        float k = (time - s.from) / Math.max(1F, s.to - s.from);
        return s.fn == null ? null : s.fn.at(c, Math.min(1F, Math.max(0F, k)), time);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Seg s = seg(t);
        if (s == null) return null;
        Shot shot = sample(c, s, t);
        if (shot == null) return null;
        return t == s.from && !s.blend ? shot.withCut(true) : shot;
    }

    @Override
    public @Nullable Shot frameShot(SceneCtx c, float partial) {
        Seg s = seg(c.t());
        return s == null || s.path == null ? null : s.path.at(c.time(partial) - s.from);
    }

    @Override
    public @Nullable Shot preview(SceneCtx c, float time) {
        Seg s = seg(time);
        return s == null ? null : sample(c, s, time);
    }

    @Override
    public @Nullable String shotName(SceneCtx c) {
        Seg s = seg(c.t());
        if (s == null) return null;
        return (shots.indexOf(s) + 1) + "/" + shots.size() + " " + s.name + " [" + s.from + "-" + s.to + "]";
    }

    @Override
    public void preload(@Nullable SceneCtx c, CinePreload p) {
        for (String[] l : lines) p.voice(l[0], l[1]);
        if (preload != null) preload.accept(p);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        for (Span s : cues) {
            if (t >= s.from && t <= s.to && (t - s.from) % s.every == 0) s.cue.run(c, t);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        return fog == null ? null : fog.apply(c, partial);
    }

    @Override
    public boolean hideMobs(SceneCtx c) {
        return hideMobs != null && hideMobs.test(c);
    }

    @Override
    public boolean hides(SceneCtx c, Entity e) {
        return hides != null ? hides.test(c, e) : hideMobs(c);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return showSelf != null && showSelf.test(c);
    }

    @Override
    public boolean hushWorld(SceneCtx c) {
        return hush;
    }

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        if (hud != null) hud.draw(c, g, w, h, partial);
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (render != null) render.draw(c, pose, buffers, cam, partial);
    }

    @Override
    public void end(SceneCtx c) {
        if (end != null) end.run(c, c.t());
    }
}
