package com.groid.cinematics.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Puts the running scene's pose (if it acts) on the Maledictus it is about. */
public final class MaledictusStage {
    /** A scene that poses him. */
    public interface Acting {
        void act(SceneCtx c, Maledictus_Entity e, MaledictusPoseModel m, float time);
    }

    private MaledictusStage() {}

    static void pose(MaledictusPoseModel m, Maledictus_Entity e) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof Acting a) || c.subject() != e) return;
        a.act(c, e, m, c.time(Minecraft.getInstance().getFrameTime()));
    }

    /** Adds {@code w} times (x, y, z) degrees to a part's rotation. Negative x raises an arm forward; positive x bows the head and body. */
    public static void rot(MaledictusPoseModel m, String part, float w, float x, float y, float z) {
        ModelPart p = m.part(part);
        if (p == null || w == 0) return;
        p.xRot += x * w * Mth.DEG_TO_RAD;
        p.yRot += y * w * Mth.DEG_TO_RAD;
        p.zRot += z * w * Mth.DEG_TO_RAD;
    }

    /** Adds {@code w} times (x, y, z) model units to a part's position. */
    public static void move(MaledictusPoseModel m, String part, float w, float x, float y, float z) {
        ModelPart p = m.part(part);
        if (p == null || w == 0) return;
        p.x += x * w;
        p.y += y * w;
        p.z += z * w;
    }

    public static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }
}
