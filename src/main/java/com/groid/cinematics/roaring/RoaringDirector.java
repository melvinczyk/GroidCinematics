package com.groid.cinematics.roaring;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.scene.ActiveScene;
import com.groid.cinematics.scene.SceneManager;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The Roaring Knight's scene, on the server. Every Knight that joins the world fresh plays <b>Aura</b>: the spawn egg, the hand-off
 * from the mod's own intro, a command, and the Entity Respawner re-forming it as a bare entity (it is a new entity each time, so the
 * scene plays every time). The Knight is held (no AI, unhurt) in the mod's {@code aura_farm} animation until the scene lets it go.
 */
public final class RoaringDirector {
    private static final String HELD = "GroidCineHeld";

    private RoaringDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof RoaringKnightEntity k) || !(event.getLevel() instanceof ServerLevel)) return;
        if (event.loadedFromDisk()) {
            // a scene that never ended (server stopped, chunk unloaded): let it go
            if (k.getPersistentData().contains(HELD)) release(k);
            return;
        }
        if (!CineConfig.on(CineConfig.ROARING) || !k.isAlive()) return;
        // the world is not ready for scenes during the join itself
        k.getServer().execute(() -> aura(k, null));
    }

    private static boolean inScene(RoaringKnightEntity k) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == k.getId() && s.level == k.level()) return true;
        return false;
    }

    /** Play Aura on this Knight. False when it could not start. */
    public static boolean aura(RoaringKnightEntity k, @Nullable Player near) {
        if (!(k.level() instanceof ServerLevel level) || !k.isAlive() || k.getPersistentData().contains(HELD) || inScene(k)) return false;
        if (near == null) near = level.getNearestPlayer(k, 64);
        if (near == null) return false;
        RoaringBeats.Aura b = new RoaringBeats.Aura();
        Vec3 d = near.position().subtract(k.position());
        float yaw = d.horizontalDistanceSqr() > 1e-4 ? (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F : k.getYRot();
        hold(k);
        // it stands the way it will fight: facing whoever came
        k.setYRot(yaw + 180F);
        k.yBodyRot = k.getYRot();
        k.yHeadRot = k.getYRot();
        ActiveScene scene = SceneManager.start(level, RoaringBeats.AURA, k.position(), yaw, b.end, (s, t) -> {
            if (!k.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                k.setDeltaMovement(Vec3.ZERO);
                k.setTarget(null);
                if (!RoaringBeats.ANIM.equals(k.getSyncedAnimation())) k.setAnimation(RoaringBeats.ANIM);
            } else if (k.getPersistentData().contains(HELD)) {
                release(k);
            }
        }, () -> release(k));
        scene.setSubject(k);
        GroidCinematics.LOG.info("[cine] roaring aura at {}", k.blockPosition());
        return true;
    }

    private static void hold(RoaringKnightEntity k) {
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", k.isNoAi());
        was.putBoolean("Invulnerable", k.isInvulnerable());
        k.getPersistentData().put(HELD, was);
        k.setNoAi(true);
        k.setInvulnerable(true);
        k.setTarget(null);
    }

    private static void release(RoaringKnightEntity k) {
        CompoundTag tag = k.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        k.setNoAi(was.getBoolean("NoAI"));
        k.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        k.setAnimation("empty");
        if (k.getTarget() == null && k.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(k, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) k.setTarget(p);
        }
    }
}
