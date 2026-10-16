package com.groid.cinematics.compat.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Ignis on our stage: the scene's acting applied to his model ({@link Acting}, implemented by each Ignis script), how he
 * looks this frame ({@link Look}: white-hot, his fire dimmed, his eyes, the spark at his heart), and where his parts are in
 * the world this frame (caught as he is drawn, for the effects and the camera: {@link #eyes}, {@link #swordTip}...).
 */
public final class IgnisStage {
    /** A script's say over Ignis's body: pose the model (added onto his own animation) and say how he looks. */
    public interface Acting {
        void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time);

        Look look(SceneCtx c, Ignis_Entity e, float time);
    }

    /**
     * @param whiteHot  0..1 the armour glowing white
     * @param dim       0..1 his whole body's brightness (1 as he is)
     * @param cool      0..1 drained towards cold grey (his fire out)
     * @param eyes      0..1 the flare in his visor
     * @param eyeColor  the flare's colour
     * @param heart     0..1 the spark at his chest
     * @param heartColor its colour
     * @param shield    0..1 the shield glowing through its cracks
     */
    public record Look(float whiteHot, float dim, float cool, float eyes, int eyeColor, float heart, int heartColor, float shield) {
        public static final Look PLAIN = new Look(0, 1, 0, 0, 0xFFB040, 0, 0xFFB040, 0);
    }

    // where his parts were when he was last drawn (world space), and when
    @Nullable public static Vec3 eyeL, eyeR, head, swordTip, swordHilt, shieldMid, heartPos;
    public static long caughtAt = -1;
    /** The inverse of the camera's view rotation this frame (caught before the entities are drawn). */
    static final Matrix4f VIEW_INV = new Matrix4f();
    static Vec3 camPos = Vec3.ZERO;

    private IgnisStage() {}

    @Nullable
    static Acting acting(Ignis_Entity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a)) return null;
        return c.subject() == e ? a : null;
    }

    public static boolean filmed(Ignis_Entity e) {
        return acting(e) != null;
    }

    static float time() {
        SceneCtx c = ClientScenes.ctx();
        return c == null ? 0 : c.time(Minecraft.getInstance().getFrameTime());
    }

    /** From the model's setupAnim: the scene's pose on top of his own, and his tint. */
    static void pose(IgnisPoseModel m, Ignis_Entity e) {
        Acting a = acting(e);
        if (a == null) return;
        SceneCtx c = ClientScenes.ctx();
        float time = time();
        a.act(c, e, m, time);
        Look l = a.look(c, e, time);
        float d = l.dim();
        // cooling: the warm channels drain first, leaving a cold blue-grey
        float cool = l.cool();
        m.tint(d * (1 - 0.55F * cool), d * (1 - 0.45F * cool), d * (1 - 0.25F * cool));
    }

    static Look look(Ignis_Entity e) {
        Acting a = acting(e);
        return a == null ? Look.PLAIN : a.look(ClientScenes.ctx(), e, time());
    }

    // ------------------------------------------------------------------ posing helpers (degrees, model pixels)

    /** Adds a rotation (degrees) to a bone, weighted. */
    public static void rot(IgnisPoseModel m, String bone, float w, float x, float y, float z) {
        AdvancedModelBox b = m.bone(bone);
        if (b == null || w == 0) return;
        b.rotateAngleX += w * x * Mth.DEG_TO_RAD;
        b.rotateAngleY += w * y * Mth.DEG_TO_RAD;
        b.rotateAngleZ += w * z * Mth.DEG_TO_RAD;
    }

    /** Moves a bone (model pixels), weighted. */
    public static void move(IgnisPoseModel m, String bone, float w, float x, float y, float z) {
        AdvancedModelBox b = m.bone(bone);
        if (b == null || w == 0) return;
        b.rotationPointX += w * x;
        b.rotationPointY += w * y;
        b.rotationPointZ += w * z;
    }

    /** 0 before {@code a}, 1 after {@code b}, smooth between. */
    public static float ramp(float t, float a, float b) {
        float k = Mth.clamp((t - a) / (b - a), 0, 1);
        return k * k * (3 - 2 * k);
    }

    // ------------------------------------------------------------------ where his parts are

    /** Before the entities are drawn: the camera's view rotation, to turn what the layer sees back into world space. */
    public static void beginFrame(Matrix4f view, Vec3 cam) {
        VIEW_INV.set(view).invert();
        camPos = cam;
    }

    /** From the layer: the pose stack is at his model's origin; his bones as posed this frame. */
    static void capture(PoseStack ps, IgnisPoseModel m) {
        ps.pushPose();
        apply(ps, m, "root", "upperbody");
        heartPos = at(ps, 0, -7.5F, -10F);
        ps.pushPose();
        apply(ps, m, "head");
        head = at(ps, 0, -4F, 0);
        eyeL = at(ps, 2F, -4.2F, -4.7F);
        eyeR = at(ps, -2F, -4.2F, -4.7F);
        ps.popPose();
        ps.pushPose();
        apply(ps, m, "right_arm_joint", "right_arm", "right_hand", "right_fist", "sword");
        swordHilt = at(ps, 0, 0, 0);
        swordTip = at(ps, 0, 0, -58F);
        ps.popPose();
        ps.pushPose();
        apply(ps, m, "left_arm_joint", "left_arm", "left_hand", "left_big_guantlet", "shield_root", "shield");
        shieldMid = at(ps, 2F, 0, -3F);
        ps.popPose();
        ps.popPose();
        var level = Minecraft.getInstance().level;
        caughtAt = level == null ? -1 : level.getGameTime();
    }

    private static void apply(PoseStack ps, IgnisPoseModel m, String... chain) {
        for (String b : chain) {
            AdvancedModelBox box = m.bone(b);
            if (box != null) box.translateAndRotate(ps);
        }
    }

    private static Vec3 at(PoseStack ps, float x, float y, float z) {
        Vector4f v = new Vector4f(x / 16F, y / 16F, z / 16F, 1).mul(ps.last().pose());
        v.mul(VIEW_INV);
        return camPos.add(v.x(), v.y(), v.z());
    }

    /** Where his parts are, or a guess off his body when he has not been drawn lately. */
    public static Vec3 headOr(Ignis_Entity e) {
        return fresh() && head != null ? head : e.position().add(0, e.getBbHeight() * 0.85, 0);
    }

    public static Vec3 heartOr(Ignis_Entity e) {
        return fresh() && heartPos != null ? heartPos : e.position().add(0, e.getBbHeight() * 0.6, 0);
    }

    public static Vec3 tipOr(Ignis_Entity e) {
        return fresh() && swordTip != null ? swordTip : e.position().add(0, e.getBbHeight() * 0.5, 0);
    }

    public static Vec3 shieldOr(Ignis_Entity e) {
        return fresh() && shieldMid != null ? shieldMid : e.position().add(0, e.getBbHeight() * 0.5, 0);
    }

    static boolean fresh() {
        var level = Minecraft.getInstance().level;
        return level != null && caughtAt >= level.getGameTime() - 2;
    }
}
