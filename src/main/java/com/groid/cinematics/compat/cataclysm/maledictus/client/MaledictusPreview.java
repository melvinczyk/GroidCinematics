package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.perform.Performance;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Dev: a performance filmed on its own, fast and from a fixed camera, to be judged as a contact sheet before it is cut into a
 * scene ({@code ./gradlew runClient -Pautoshot=maledictuspose|maledictusrise|maledictusdeath}, then
 * {@code python tools/sheet.py}). A scene {@code maledictus_pose} plays {@code perf} at {@code rate} times its own speed; the
 * camera cycles through {@code views} angles tick by tick so three consecutive shots show one pose from three sides.
 */
public final class MaledictusPreview {
    public static final String KEY = "maledictus_pose";
    @Nullable public static Performance perf;
    public static float rate = 1F;
    public static int views = 3;
    /** Where the camera looks (blocks above his feet), how far off, and its lens. */
    public static double lookY = 1.5, dist = 8, fov = 50;

    private MaledictusPreview() {}

    public static void register() {
        ClientScenes.register(KEY, PoseScript::new);
    }

    private static final class PoseScript implements CineScript, MaledictusStage.Acting {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            if (!(c.subject() instanceof Maledictus_Entity m)) return null;
            int v = Math.floorMod(c.t(), Math.max(1, views));
            // 3/4 from the front, from his left side, from behind
            double[] angle = views == 2 ? new double[]{40, -75} : new double[]{35, -90, 180};
            Vec3 f = Vec3.directionFromRotation(0, m.getYRot());
            Vec3 eye = m.position().add(f.yRot((float) Math.toRadians(angle[v % angle.length])).scale(dist)).add(0, lookY + 0.4, 0);
            return new Shot(eye, m.position().add(0, lookY, 0), (float) fov, 0, true).asFree();
        }

        @Override
        public void act(SceneCtx c, Maledictus_Entity e, MaledictusPoseModel m, float time) {
            if (perf != null) m.perform(perf, time * rate);
        }
    }
}
