package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cine.client.SceneCtx;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;

/**
 * Where Helvar's parts are in the world (his bones' tracked matrices, as last drawn), for aiming the camera and placing
 * effects; and what a Helvar scene script does to him ({@link Acting}).
 */
public final class HelvarStage {
    private HelvarStage() {}

    /** A Helvar scene's hold on his body. */
    public interface Acting {
        /** His body this frame (null: his own animation alone). */
        @Nullable
        HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time);

        /** How solid he is, 0..1 (his death: he comes apart). */
        default float alpha(SceneCtx c, float time) {
            return 1;
        }

        /** How far into the floor he has sunk, blocks. */
        default float sink(SceneCtx c, float time) {
            return 0;
        }

        /** Drawn as a spirit, blue (the Echo). */
        default boolean spirit(SceneCtx c, float time) {
            return false;
        }

        /** Drawn as the summoned Echo (Summoner Scrolls' echo of him, spirits round him): the moment he stands again in the Echo's rise. */
        default boolean summoned(SceneCtx c, float time) {
            return false;
        }

        /** Soul-light over him, 0..1 (his armour lit from inside). */
        default float glow(SceneCtx c, float time) {
            return 0;
        }
    }

    /** Drawn in his soul form right now: a scene of his says so (the Echo's rise and his end), whatever his team. */
    static boolean soulForm(UnderworldKnightEntity e) {
        SceneCtx c = com.groid.cine.client.ClientScenes.ctx();
        if (c == null || c.subject() != e || !(com.groid.cine.client.ClientScenes.script() instanceof Acting a)) return false;
        return a.spirit(c, c.time(net.minecraft.client.Minecraft.getInstance().getFrameTime()));
    }

    /** Drawn as the summoned Echo right now, in a scene of his (the Echo's rise, from the burst on). */
    static boolean summonedForm(UnderworldKnightEntity e) {
        SceneCtx c = com.groid.cine.client.ClientScenes.ctx();
        if (c == null || c.subject() != e || !(com.groid.cine.client.ClientScenes.script() instanceof Acting a)) return false;
        return a.summoned(c, c.time(net.minecraft.client.Minecraft.getInstance().getFrameTime()));
    }

    /** A client-only copy of him being drawn right now (another boss's memory of him): the body it is posed in. Set around the draw call. */
    @Nullable private static net.minecraft.world.entity.Entity echoActor;
    @Nullable private static HelvarAnims.Frame echoFrame;

    public static void echo(net.minecraft.world.entity.Entity actor, HelvarAnims.Frame frame) {
        echoActor = actor;
        echoFrame = frame;
    }

    public static void endEcho() {
        echoActor = null;
        echoFrame = null;
    }

    @Nullable
    static HelvarAnims.Frame echoFrame(net.minecraft.world.entity.Entity e) {
        return echoActor == e ? echoFrame : null;
    }

    @Nullable
    private static Vec3 bone(UnderworldKnightEntity e, String name) {
        if (!(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof HelvarRenderer r)) return null;
        var b = r.getGeoModel().getBone(name);
        if (b.isEmpty() || !b.get().isTrackingMatrices()) return null;
        GeoBone g = b.get();
        var p = g.getWorldPosition();
        if (p.x == 0 && p.y == 0 && p.z == 0) return null;
        return new Vec3(p.x, p.y, p.z);
    }

    /** His visor (the eyes), or a guess from his height. */
    public static Vec3 eyes(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "eyes");
        return p != null ? p : e.position().add(0, 6.2, 0);
    }

    public static Vec3 head(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "head");
        return p != null ? p.add(0, 0.6, 0) : e.position().add(0, 5.8, 0);
    }

    public static Vec3 chest(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "chest");
        return p != null ? p : e.position().add(0, 4.2, 0);
    }

    public static Vec3 hips(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "hips");
        return p != null ? p : e.position().add(0, 3.2, 0);
    }

    public static Vec3 rightHand(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "right_hand");
        return p != null ? p : e.position().add(0, 3.4, 0);
    }

    public static Vec3 leftHand(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "left_hand");
        return p != null ? p : e.position().add(0, 3.4, 0);
    }

    /** Any tracked bone, or null before he has been drawn. */
    @Nullable
    public static Vec3 at(UnderworldKnightEntity e, String name) {
        return bone(e, name);
    }

    /**
     * Block Factory's own cinematic camera, where its animation has put it ("camera" bone): its place, and where it looks
     * (its yaw and pitch as Block Factory reads them: the bone's rotation plus his body's yaw).
     */
    @Nullable
    public static Vec3[] bfbCamera(UnderworldKnightEntity e) {
        if (!(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof HelvarRenderer r)) return null;
        var b = r.getGeoModel().getBone("camera");
        if (b.isEmpty() || !b.get().isTrackingMatrices()) return null;
        GeoBone g = b.get();
        var p = g.getWorldPosition();
        if (p.x == 0 && p.y == 0 && p.z == 0) return null;
        var rot = g.getRotationVector().mul(-180.0 / Math.PI);
        float yaw = (float) rot.y + e.getYRot();
        float pitch = (float) rot.x;
        Vec3 eye = new Vec3(p.x, p.y, p.z);
        return new Vec3[]{eye, eye.add(Vec3.directionFromRotation(pitch, yaw).scale(8))};
    }

    /** The blade: from its hilt out to its tip. */
    public static Vec3 hilt(UnderworldKnightEntity e) {
        Vec3 p = bone(e, "sword6");
        return p != null ? p : rightHand(e);
    }

    public static Vec3 tip(UnderworldKnightEntity e) {
        Vec3 a = bone(e, "sword"), b = bone(e, "sword6");
        if (a == null || b == null || a.distanceToSqr(b) < 1e-4) return rightHand(e).add(0, -3, 0);
        return b.add(b.subtract(a).normalize().scale(3.6));
    }
}
