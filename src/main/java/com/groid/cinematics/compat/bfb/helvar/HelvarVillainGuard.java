package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.fml.common.Mod;

/** The Villain stands alone in the dark: nothing spawns round him while it plays, and what is already near is cleared. */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class HelvarVillainGuard {
    /** How far from the stage nothing may spawn or stand (blocks). */
    private static final double RADIUS = 96;

    private HelvarVillainGuard() {}

    private static boolean near(net.minecraft.world.level.LevelAccessor level, double x, double y, double z) {
        for (ActiveScene s : SceneManager.active()) {
            if ((s.key.equals(HelvarBeats.VILLAIN) || s.key.equals(HelvarBeats.WATCHER) || s.key.equals(HelvarBeats.PALADIN)) && !s.stopped && s.level == level && s.anchor.distanceToSqr(x, y, z) < RADIUS * RADIUS) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
        if (near(event.getLevel(), event.getX(), event.getY(), event.getZ())) event.setResult(Event.Result.DENY);
    }

    /** Anything that still gets in (spawners, structures, reinforcements) is turned away. */
    @SubscribeEvent
    public static void onFinalize(MobSpawnEvent.FinalizeSpawn event) {
        if (near(event.getLevel(), event.getX(), event.getY(), event.getZ()) && !event.getEntity().getPersistentData().getBoolean(HelvarVillain.TAG)) event.setSpawnCancelled(true);
    }

    /** Called each tick of the scene: hostile mobs already round the stage are removed. */
    static void clear(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, Entity keep) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(RADIUS))) {
            if (m == keep || m.getPersistentData().getBoolean(HelvarVillain.TAG) || m.hasCustomName() || m.isPersistenceRequired()) continue;
            if (m.getType().getCategory() == MobCategory.MONSTER || m.getType().getCategory() == MobCategory.AMBIENT) m.discard();
        }
    }
}
