package com.groid.cine.client;

import com.groid.cine.CinematicEngine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Seeing what a scene is doing, to fix it. Three things, on with {@code /groid scene debug [overlay|director|off]} (or the unbound "Scene debug"
 * key, which cycles them):
 * <ul>
 * <li><b>The overlay</b>: the scene, its tick (and whether it is held), the shot playing ({@link CineScript#shotName}), the camera's place,
 * aim, lens and roll, whether the view is clear, how long its frames take, and the last cues it fired (sounds, lines, titles, flashes) with the tick of each.</li>
 * <li><b>The director's view</b>: the scene plays but the camera is not taken: you walk round the set while the scripted camera is drawn where
 * it stands (its frustum, its aim), with the trail it has made and, for a script that can say ({@link CineScript#preview}, every
 * {@link Storyboard}), the path it will take; the scene's anchor and axes are drawn too, for laying out {@link SceneCtx#at}.</li>
 * <li><b>The clip log</b>, always on: a camera inside a block, or a shot whose subject is hidden behind one, is logged
 * ({@code [cine] clip ...}) once per shot with the scene and tick, so a run of autoshots can be searched for every bad frame.</li>
 * </ul>
 */
public final class CineDebug {
    private record Note(int tick, String text) {}

    private static int mode;
    private static final Deque<Note> NOTES = new ArrayDeque<>();
    private static final Deque<Vec3> TRAIL = new ArrayDeque<>();
    @Nullable private static Shot shot;
    private static String view = "";
    /** The shot (by its cut) a clip was already reported for. */
    private static int reportedInside = -1, reportedHidden = -1, reportedBody = -1, cutCount;

    private CineDebug() {}

    /** 0 off, 1 the overlay, 2 the overlay and the director's view. */
    public static void set(int m) {
        mode = Mth.clamp(m, 0, 2);
        var p = Minecraft.getInstance().player;
        if (p != null) p.displayClientMessage(net.minecraft.network.chat.Component.literal("Scene debug: " + new String[]{"off", "overlay", "director's view"}[mode]), true);
    }

    static void cycle() {
        set((mode + 1) % 3);
    }

    public static boolean on() {
        return mode > 0;
    }

    /** The camera is drawn, not looked through. */
    public static boolean director() {
        return mode == 2 && ClientScenes.running();
    }

    static void started(SceneCtx c) {
        NOTES.clear();
        TRAIL.clear();
        shot = null;
        reportedInside = reportedHidden = reportedBody = -1;
        cutCount = 0;
    }

    /** A cue the scene fired (kept for the overlay). */
    public static void note(String text) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null) return;
        NOTES.addFirst(new Note(c.t(), text));
        while (NOTES.size() > 9) NOTES.removeLast();
    }

    /** The camera this tick, as placed (after it was kept off walls): checked for clipping, kept for the overlay and the trail. */
    static void camera(Minecraft mc, Shot s) {
        shot = s;
        if (s.cut()) cutCount++;
        TRAIL.addLast(s.eye());
        while (TRAIL.size() > 400) TRAIL.removeFirst();
        if (mc.level == null) return;
        SceneCtx c = ClientScenes.ctx();
        boolean inside = mc.level.getBlockCollisions(null, new AABB(s.eye(), s.eye()).inflate(0.05)).iterator().hasNext();
        Vec3 d = s.lookAt().subtract(s.eye());
        boolean hidden = false;
        if (d.length() > 1.0) {
            // the view is hidden if a block stands between the camera and its subject (allowing half a block at the subject's end)
            Vec3 to = s.eye().add(d.scale(1 - 0.5 / d.length()));
            hidden = mc.level.clip(new ClipContext(s.eye(), to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null)).getType() != HitResult.Type.MISS;
        }
        var subject = c == null ? null : c.subject();
        boolean inBody = subject != null && (subject.getBoundingBox().contains(s.eye()) || CineCamera.insideParts(subject, s.eye()));
        view = inside ? "INSIDE A BLOCK" : inBody ? "inside the subject" : hidden ? "subject hidden" : "clear";
        if (c == null) return;
        if (inBody && reportedBody != cutCount) {
            reportedBody = cutCount;
            CinematicEngine.LOG.info("[cine] clip: '{}' tick {}{}: camera inside the subject's body at {}", c.key, c.t(), shotLabel(c), fmt(s.eye()));
        }
        if (inside && reportedInside != cutCount) {
            reportedInside = cutCount;
            CinematicEngine.LOG.warn("[cine] clip: '{}' tick {}{}: camera inside a block at {}", c.key, c.t(), shotLabel(c), fmt(s.eye()));
        }
        if (hidden && !inside && reportedHidden != cutCount) {
            reportedHidden = cutCount;
            CinematicEngine.LOG.info("[cine] clip: '{}' tick {}{}: subject hidden from {} looking at {}", c.key, c.t(), shotLabel(c), fmt(s.eye()), fmt(s.lookAt()));
        }
    }

    static String shotName(SceneCtx c) { return shotLabel(c); }

    private static String shotLabel(SceneCtx c) {
        CineScript s = ClientScenes.script();
        String n = s == null ? null : s.shotName(c);
        return n == null ? "" : " (" + n + ")";
    }

    private static String fmt(Vec3 v) {
        return String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", v.x, v.y, v.z);
    }

    // ------------------------------------------------------------------ the overlay

    static void hud(GuiGraphics g, int w, int h) {
        if (mode == 0) return;
        Minecraft mc = Minecraft.getInstance();
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        List<String> rows = new ArrayList<>();
        if (c == null || s == null) {
            rows.add("no scene  (" + ClientScenes.keys().size() + " scripts registered)");
        } else {
            rows.add("'" + c.key + "' #" + c.id + "   t " + c.t() + " / " + c.duration + (c.paused() ? "   HELD" : c.slowed() ? "   slowed (server behind)" : "") + (director() ? "   director's view" : ""));
            String n = s.shotName(c);
            if (n != null) rows.add("shot " + n);
            if (shot != null) {
                rows.add("eye " + fmt(shot.eye()) + "   at " + fmt(shot.lookAt()));
                rows.add(String.format(java.util.Locale.ROOT, "fov %.0f  roll %.0f  %s%s%s  view: %s", shot.fov(), shot.roll(), shot.cut() ? "cut " : "",
                        shot.free() ? "free " : "", shot.exact() ? "exact" : "", view));
            } else rows.add("camera with the player");
            rows.add(FrameTimes.line());
            rows.add("anchor " + fmt(c.anchor) + "  yaw " + Math.round(c.yaw));
            for (Note note : NOTES) rows.add("  " + note.tick + "  " + note.text);
        }
        int y = 4, width = 0;
        for (String r : rows) width = Math.max(width, mc.font.width(r));
        g.fill(2, 2, 8 + width, 6 + rows.size() * 10, 0x90000000);
        for (String r : rows) {
            int col = r.contains("INSIDE") ? 0xFF6060 : r.contains("hidden") || r.contains("inside the") ? 0xFFC040 : 0xE8E4DC;
            g.drawString(mc.font, r, 5, y, col, false);
            y += 10;
        }
    }

    // ------------------------------------------------------------------ the director's view

    static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (!director()) return;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        if (c == null || s == null) return;
        VertexConsumer v = buffers.getBuffer(RenderType.lines());
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        var m = pose.last();
        // the scene's anchor and axes: front red, right green, up blue
        line(v, m, c.anchor, c.anchor.add(c.front.scale(3)), 0xFF4040);
        line(v, m, c.anchor, c.anchor.add(c.right.scale(3)), 0x40FF40);
        line(v, m, c.anchor, c.anchor.add(0, 3, 0), 0x4080FF);
        // where the camera has been
        Vec3 prev = null;
        for (Vec3 p : TRAIL) {
            if (prev != null && prev.distanceTo(p) < 4) line(v, m, prev, p, 0x808080);
            prev = p;
        }
        // where it will go
        prev = null;
        float now = c.time(partial);
        for (float t = now; t < Math.min(c.duration, now + 240); t += 2) {
            Shot f = s.preview(c, t);
            if (f == null) {
                prev = null;
                continue;
            }
            if (prev != null && prev.distanceTo(f.eye()) < 4) line(v, m, prev, f.eye(), 0x40E0FF);
            prev = f.eye();
        }
        // the camera itself: its aim and its frustum, two blocks deep
        Shot now0 = s.frameShot(c, partial);
        Shot sh = now0 != null ? now0 : shot;
        if (sh != null) {
            Vec3 eye = sh.eye(), f = sh.lookAt().subtract(eye).normalize();
            line(v, m, eye, sh.lookAt(), 0xFFE040);
            Vec3 right = f.cross(new Vec3(0, 1, 0));
            right = right.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : right.normalize();
            Vec3 up = right.cross(f).normalize();
            var win = Minecraft.getInstance().getWindow();
            double hh = 2 * Math.tan(Math.toRadians(sh.fov() / 2)), hw = hh * win.getWidth() / (double) Math.max(1, win.getHeight());
            Vec3 mid = eye.add(f.scale(2));
            Vec3[] k = {mid.add(right.scale(hw)).add(up.scale(hh)), mid.add(right.scale(-hw)).add(up.scale(hh)),
                    mid.add(right.scale(-hw)).add(up.scale(-hh)), mid.add(right.scale(hw)).add(up.scale(-hh))};
            for (int i = 0; i < 4; i++) {
                line(v, m, eye, k[i], 0xFFFFFF);
                line(v, m, k[i], k[(i + 1) % 4], 0xFFFFFF);
            }
        }
        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static void line(VertexConsumer v, PoseStack.Pose m, Vec3 a, Vec3 b, int rgb) {
        Vec3 n = b.subtract(a);
        if (n.lengthSqr() < 1e-9) return;
        n = n.normalize();
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, bl = rgb & 255;
        v.vertex(m.pose(), (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, 255).normal(m.normal(), (float) n.x, (float) n.y, (float) n.z).endVertex();
        v.vertex(m.pose(), (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, 255).normal(m.normal(), (float) n.x, (float) n.y, (float) n.z).endVertex();
    }
}
