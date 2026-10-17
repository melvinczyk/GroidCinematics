package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Paimon's three scenes (docs/PAIMON.md), the server half; the client half is {@code client/Paimon*Script}. No words: his name and the door's state are all
 * that is written, on title cards.
 * <ul>
 * <li><b>The Door</b> ({@link #DOOR}): the True Paimon rises out of ash before the Mansion's doors, held still until it ends.</li>
 * <li><b>Ash</b> ({@link #ASH}): the True Paimon's final fall; the doors behind him open.</li>
 * <li><b>Rebirth</b> ({@link #REBIRTH}): a full-strength altar's pillar opens and an Echo of him rises, held still until it ends.</li>
 * </ul>
 */
public final class PaimonScenes {
    public static final String DOOR = "paimon_door", ASH = "paimon_ash", REBIRTH = "paimon_rebirth";
    public static final int DOOR_LENGTH = 170, ASH_LENGTH = 150, REBIRTH_LENGTH = 130;

    private PaimonScenes() {}

    /** The scene's front: from where he stands toward the nearest player (the shots are laid out toward whoever came). */
    private static float yawToward(ServerLevel level, Vec3 at, float fallback) {
        Player p = level.getNearestPlayer(at.x, at.y, at.z, 64, false);
        if (p == null) return fallback;
        Vec3 d = p.position().subtract(at);
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    private static void hold(ServerLevel level, PaimonEntity p, String key, int length) {
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = length + 2;
        p.heldAt = at;
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.setYBodyRot(yaw);
        p.animate(4);                                                    // his rise
        ActiveScene s = SceneManager.start(level, key, at, yaw, length, (scene, t) -> {
            if (!p.isAlive()) scene.stop();
            else if (t == length - 30) p.animate(26);                    // the awakening, as it ends
        }, () -> p.held = 0);
        s.setSubject(p);
    }

    public static void door(ServerLevel level, PaimonEntity p) {
        hold(level, p, DOOR, DOOR_LENGTH);
    }

    public static void rebirth(ServerLevel level, PaimonEntity p) {
        hold(level, p, REBIRTH, REBIRTH_LENGTH);
    }

    /** His final fall, where he fell (he is gone before it ends). */
    public static void ash(ServerLevel level, PaimonEntity p) {
        Vec3 at = p.position();
        ActiveScene s = SceneManager.start(level, ASH, at, yawToward(level, at, p.getYRot()), ASH_LENGTH, null, null);
        s.setSubject(p);
    }
}
