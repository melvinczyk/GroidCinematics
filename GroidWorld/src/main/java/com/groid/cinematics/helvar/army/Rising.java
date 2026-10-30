package com.groid.cinematics.helvar.army;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * His dead climb out of the floor rather than appear on it: what is raised starts sunk below where it will stand and is lifted up through
 * the floor over a moment (eased out: fast out of the ground, settling at the top), with no AI and no gravity while it rises, and the
 * floor bursting round it ({@link SoulFx#RISE} at its feet, spawned here, lasts as long as the climb). Then it is let go where it stands.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class Rising {
    /** How long a climb takes, and how far below the floor it starts (in its own heights). */
    public static final int TICKS = 18;
    private static final double DEPTH = 1.05;

    /** A body that climbs out by itself (its own rise animation, a Kept's): only the floor bursts round it, for as long as it climbs. */
    public interface Climber {
        /** Ticks of its own climb still to come (0: it is not climbing). */
        int riseTicks();
    }

    private record Climb(Vec3 to, double depth, int ticks, boolean ai, boolean gravity, boolean physics) {}

    private static final Map<Entity, Climb> CLIMBING = new WeakHashMap<>();
    private static final Map<Entity, Integer> AGE = new WeakHashMap<>();

    private Rising() {}

    /** {@code e} (already added to the world, standing where it will stand) climbs up out of the floor from below. */
    public static void up(ServerLevel level, Entity e) {
        up(level, e, TICKS);
    }

    public static void up(ServerLevel level, Entity e, int ticks) {
        Vec3 to = e.position();
        if (e instanceof Climber c && c.riseTicks() > 0) {
            // its own animation brings it up out of the floor (the Kept claw out over most of it): the floor only bursts
            SoulFx.spawn(level, SoulFx.RISE, to, c.riseTicks() + 12, Math.max(0.8F, e.getBbWidth()), c.riseTicks() * 0.6F, 0);
            return;
        }
        double depth = Math.max(1.0, e.getBbHeight() * DEPTH);
        boolean ai = e instanceof Mob m && !m.isNoAi();
        if (e instanceof Mob m) m.setNoAi(true);
        boolean gravity = !e.isNoGravity();
        e.setNoGravity(true);
        boolean physics = !e.noPhysics;
        e.noPhysics = true;
        e.setPos(to.x, to.y - depth, to.z);
        e.setDeltaMovement(Vec3.ZERO);
        CLIMBING.put(e, new Climb(to, depth, ticks, ai, gravity, physics));
        AGE.put(e, 0);
        SoulFx.spawn(level, SoulFx.RISE, to, ticks + 16, Math.max(0.8F, e.getBbWidth()), ticks, 0);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END || CLIMBING.isEmpty()) return;
        for (Iterator<Map.Entry<Entity, Climb>> it = CLIMBING.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            Entity e = en.getKey();
            Climb c = en.getValue();
            if (e.isRemoved()) {
                it.remove();
                continue;
            }
            int age = AGE.merge(e, 1, Integer::sum);
            float k = Math.min(1F, age / (float) c.ticks);
            float up = 1 - (1 - k) * (1 - k) * (1 - k);
            e.setPos(c.to.x, c.to.y - c.depth * (1 - up), c.to.z);
            e.setDeltaMovement(Vec3.ZERO);
            if (k >= 1) {
                e.noPhysics = !c.physics;
                e.setNoGravity(!c.gravity);
                if (e instanceof Mob m && c.ai) m.setNoAi(false);
                it.remove();
                AGE.remove(e);
            }
        }
    }
}
