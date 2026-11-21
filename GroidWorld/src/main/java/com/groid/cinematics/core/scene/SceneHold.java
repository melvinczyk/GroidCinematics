package com.groid.cinematics.core.scene;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** What every boss director does to its boss for a scene: hold it still and unhurt, give it back as it was, turn it to whoever is near. */
public final class SceneHold {
    private SceneHold() {}

    /** No AI, invulnerable, no target; what it was before is kept in its data under {@code key} for {@link #release}. */
    public static void hold(Mob m, String key) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(key, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    /** Its AI and vulnerability as they were before {@link #hold} (nothing, if it was not held). */
    public static void release(Mob m, String key) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(key)) return;
        CompoundTag was = tag.getCompound(key);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(key);
    }

    /** The yaw that faces the nearest player within 64 blocks (its own yaw if there is none). */
    public static float faceYaw(ServerLevel level, Entity m) {
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }
}
