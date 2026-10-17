package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Paimon's four scenes (docs/PAIMON.md), the server half; the client half is {@code client/PaimonScripts}. His own voice (Morgott's, cloned: tools/gen_voice.py)
 * and a title card; the beats come from {@link PaimonBeats}.
 * <ul>
 * <li><b>The Summon</b> ({@link #SUMMON}): someone has called the Teacher with his own rite. His hand answers instead: ash gathers where the Chariot would have come,
 *     and Paimon rises out of it and says what he is.</li>
 * <li><b>The Door</b> ({@link #DOOR}): the same, before the Mansion's doors, where he is already standing.</li>
 * <li><b>Ash</b> ({@link #ASH}): the True Paimon's final fall; the doors behind him open.</li>
 * <li><b>Rebirth</b> ({@link #REBIRTH}): an altar's pillar opens and an Echo rises: a spirit, lent from the Mansion, not him.</li>
 * </ul>
 */
public final class PaimonScenes {
    public static final String SUMMON = "paimon_summon", DOOR = "paimon_door", ASH = "paimon_ash", REBIRTH = "paimon_rebirth";

    private PaimonScenes() {}

    public static int length(String key) {
        return switch (key) {
            case SUMMON -> PaimonBeats.summonLength();
            case DOOR -> PaimonBeats.doorLength();
            case REBIRTH -> PaimonBeats.rebirthLength();
            default -> PaimonBeats.ashLength();
        };
    }

    /** The scene's front: from where he stands toward the nearest player (the shots are laid out toward whoever came). */
    private static float yawToward(ServerLevel level, Vec3 at, float fallback) {
        Player p = level.getNearestPlayer(at.x, at.y, at.z, 64, false);
        if (p == null) return fallback;
        Vec3 d = p.position().subtract(at);
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    /** Holds him unseen and still until {@code riseAt}, then lets him rise (his clip) and holds him still till the end; ash and light are drawn where he stands. */
    private static void hold(ServerLevel level, PaimonEntity p, String key, int riseAt, int taleAt) {
        int length = length(key);
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = length + 2;
        p.heldAt = at;
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.setYBodyRot(yaw);
        p.setInvisible(riseAt > 0);
        ActiveScene s = SceneManager.start(level, key, at, yaw, length, (scene, t) -> {
            if (!p.isAlive()) {
                scene.stop();
                return;
            }
            if (t < riseAt && t % 24 == 0) {                                  // ash gathers: a ring closing on the ground, a thread of light going up
                HandCast.sendNear(level, HandCast.SIGIL, at.add(0, 0.05, 0), at, 7.5 - 4.5 * t / (double) Math.max(1, riseAt), 36);
                if (t % 48 == 0) HandCast.sendNear(level, HandCast.PILLAR, at, at, 0.7 + 1.6 * t / (double) Math.max(1, riseAt), 60);
            }
            if (t == riseAt) {
                p.setInvisible(false);
                p.animate(4);                                                  // his rise
                HandCast.sendNear(level, HandCast.IMPACT, at, at, 7, 40);
                HandCast.sendNear(level, HandCast.PILLAR, at, at, 3.2, 70);
                HandCast.sendNear(level, HandCast.SUN, at.add(0, 7.5, 0), at, 2.2, 90);
            }
            if (t == taleAt - 24) p.animate(26);                              // the awakening, before he speaks
        }, () -> {
            p.held = 0;
            p.setInvisible(false);
        });
        s.setSubject(p);
    }

    /** Someone called the Teacher: his hand answers instead. */
    public static void summon(ServerLevel level, PaimonEntity p) {
        hold(level, p, SUMMON, PaimonBeats.summonRise(), PaimonBeats.summonTale());
    }

    public static void door(ServerLevel level, PaimonEntity p) {
        hold(level, p, DOOR, PaimonBeats.DOOR_RISE, PaimonBeats.DOOR_TALE);
    }

    public static void rebirth(ServerLevel level, PaimonEntity p) {
        hold(level, p, REBIRTH, PaimonBeats.REBIRTH_RISE, PaimonBeats.REBIRTH_ECHO);
    }

    /** His final fall, where he fell (he is gone before it ends). */
    public static void ash(ServerLevel level, PaimonEntity p) {
        Vec3 at = p.position();
        ActiveScene s = SceneManager.start(level, ASH, at, yawToward(level, at, p.getYRot()), PaimonBeats.ashLength(), null, null);
        s.setSubject(p);
    }
}
