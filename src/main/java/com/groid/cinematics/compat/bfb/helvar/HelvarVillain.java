package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import net.unusual.block_factorys_bosses.init.BossesRiseEntities;

/**
 * The Villain (the pack's opening): {@code /groid boss helvar villain}. Nothing of the fight is involved: a Helvar is made on
 * open ground {@link #DIST} blocks ahead of whoever runs it, turned to face them, held as a prop (no AI, no bar, never
 * tracked by {@link HelvarDirector}), and removed when the scene ends. The camera is theirs and the scene is staged on him.
 */
public final class HelvarVillain {
    /** Marks the prop: {@link HelvarDirector} leaves it alone. */
    static final String TAG = "GroidCineVillain";
    /** How far off he stands at the start (blocks). */
    private static final double DIST = 44;

    private HelvarVillain() {}

    static int play(CommandSourceStack src) {
        return play(src, HelvarBeats.VILLAIN, new HelvarBeats.Villain().end, "villain");
    }

    /** The same stage for any of his stand-alone scenes: {@code key} is the scene, {@code end} its length (ticks). */
    static int play(CommandSourceStack src, String key, int end, String name) {
        ServerLevel level = src.getLevel();
        for (ActiveScene s : SceneManager.active()) {
            if (s.key.equals(key)) {
                src.sendFailure(Component.literal("That scene is already playing (/groid scene stop)."));
                return 0;
            }
        }
        Vec3 from = src.getPosition();
        float look = src.getRotation().y;
        Vec3 ahead = Vec3.directionFromRotation(0, look);
        double x = from.x + ahead.x * DIST, z = from.z + ahead.z * DIST;
        BlockPos col = BlockPos.containing(x, from.y, z);
        double y = level.hasChunkAt(col) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col.getX(), col.getZ()) : from.y;
        Vec3 at = new Vec3(x, y, z);
        float yaw = look + 180F;
        UnderworldKnightEntity h = BossesRiseEntities.UNDERWORLD_KNIGHT.get().create(level);
        if (h == null) {
            src.sendFailure(Component.literal("Helvar could not be made."));
            return 0;
        }
        h.getPersistentData().putBoolean(TAG, true);
        h.moveTo(at.x, at.y, at.z, yaw, 0);
        h.setNoAi(true);
        h.setInvulnerable(true);
        h.setSilent(true);
        h.setNoGravity(true);
        h.setPersistenceRequired();
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, true);
        h.setBossPhase(-1);
        HelvarDirector.park(h, "intro", -100000);
        HelvarDirector.face(h, yaw);
        level.addFreshEntity(h);

        ActiveScene scene = SceneManager.start(level, key, at, yaw, end, (s, t) -> {
            if (!h.isAlive() || h.isRemoved()) {
                s.stop();
                return;
            }
            if (t % 10 == 0) HelvarVillainGuard.clear(level, at, h);
            HelvarDirector.park(h, "intro", -100000);
            h.setDeltaMovement(Vec3.ZERO);
            h.setPos(at.x, at.y, at.z);
            HelvarDirector.face(h, yaw);
            ServerBossEvent bar = HelvarDirector.bossEvent(h);
            if (bar != null) bar.setVisible(false);
        }, () -> {
            if (!h.isRemoved()) h.discard();
        });
        scene.setSubject((Entity) h);
        GroidCinematics.LOG.info("[cine] Helvar {}: at {} facing {}", name, at, yaw);
        src.sendSuccess(() -> Component.literal("Helvar: " + name + " (" + (end / 20) + "s)"), true);
        return 1;
    }
}
