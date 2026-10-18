package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Paimon's three scenes (docs/PAIMON.md), the server half; the client half is {@code client/PaimonScripts}. Voiced ({@link PaimonBeats}: the timings come
 * from his recorded lines).
 * <ul>
 * <li><b>The Summoning</b> ({@link #DOOR}): the rite (or the Mansion's door) is answered by the True Paimon: the room goes dark, ash gathers into him in the
 *     air, he throws himself open and speaks, held aloft until it ends and then set down.</li>
 * <li><b>Ash</b> ({@link #ASH}): the True Paimon's final fall, played over his own death (his body is kept until it ends, {@code PaimonEntity.groidAsh}); it
 *     runs into the Chariot's Descent ({@link PaimonGate#ashed}).</li>
 * <li><b>Rebirth</b> ({@link #REBIRTH}): a full-strength altar's pillar opens and an Echo of him rises, held still until it ends.</li>
 * </ul>
 */
public final class PaimonScenes {
    public static final String DOOR = "paimon_door", ASH = "paimon_ash", REBIRTH = "paimon_rebirth";

    public static int doorLength() { return new PaimonBeats.Door().end; }
    public static int ashLength() { return new PaimonBeats.Ash().end; }
    public static int rebirthLength() { return new PaimonBeats.Rebirth().end; }

    private PaimonScenes() {}

    /** The scene's front: from where he stands toward the nearest player (the shots are laid out toward whoever came). */
    private static float yawToward(ServerLevel level, Vec3 at, float fallback) {
        Player p = level.getNearestPlayer(at.x, at.y, at.z, 64, false);
        if (p == null) return fallback;
        Vec3 d = p.position().subtract(at);
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    /** How high he hangs through the Summoning. */
    public static final double ALOFT = 3.2;

    private static void hold(ServerLevel level, PaimonEntity p, String key, int length, int wake) {
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = length + 2;
        p.heldAt = at;
        face(p, yaw);
        p.animate(4);                                                    // his rise
        ActiveScene s = SceneManager.start(level, key, at, yaw, length, (scene, t) -> {
            if (!p.isAlive()) scene.stop();
            else if (t == wake) p.animate(26);                           // the awakening, on his last word
        }, () -> p.held = 0);
        s.setSubject(p);
    }

    private static void face(PaimonEntity p, float yaw) {
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.setYBodyRot(yaw);
    }

    /** The Summoning: unseen until the ash closes on him, then curled in the air, the bloom, the hover; his roar; set down to fight. */
    public static void door(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Door b = new PaimonBeats.Door();
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = b.end + 2;
        p.heldAt = at.add(0, ALOFT, 0);                                  // unseen until the ash closes on him (the client draws him, PaimonLook)
        face(p, yaw);
        ActiveScene s = SceneManager.start(level, DOOR, at, yaw, b.end, (scene, t) -> {
            if (!p.isAlive()) {
                scene.stop();
                return;
            }
            face(p, yaw);
            if (t == b.curl) p.animate(PaimonEntity.ANIM_ASH_FORM);     // curled while the ash closes on him; the bloom 3.45 s in
            if (t == b.hover) p.animate(PaimonEntity.ANIM_HOVER);
            if (t == b.roar) p.animate(26);                              // the awakening, on his last word
            if (t >= b.land) {                                           // set down before the fight
                float k = Math.min(1F, (t - b.land) / (float) (b.end - 6 - b.land));
                p.heldAt = at.add(0, ALOFT * (1 - k * k), 0);
            }
            p.fallDistance = 0;
        }, () -> {
            p.held = 0;
            p.fallDistance = 0;
        });
        s.setSubject(p);
    }

    public static void rebirth(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Rebirth b = new PaimonBeats.Rebirth();
        hold(level, p, REBIRTH, b.end, b.shadow);
    }

    /** His final fall, where he fell (he is gone before it ends): reeling, down, then come apart into ash (the client draws it). */
    public static void ash(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Ash b = new PaimonBeats.Ash();
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        face(p, yaw);
        p.animate(7);                                                    // struck through: he reels
        ActiveScene s = SceneManager.start(level, ASH, at, yaw, b.end, (scene, t) -> {
            face(p, yaw);
            if (t == b.fall) p.animate(3);                               // down
            if (t == b.gone) p.setInvisible(true);
        }, null);
        s.setSubject(p);
    }
}
