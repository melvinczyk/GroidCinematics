package com.groid.cinematics.added.beast;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID (server): a ported beast's hit zones strike what they swing through. While the beast is mid-move (a kit move or one of the originals', which
 * hold it with slowness 10), any zone moving faster than {@link #FAST} blocks a tick (a lunging head, a raked claw, a whipped tail, a slamming body)
 * that passes through a player hits them ({@link BeastDamage.Move#COMBO} share) and throws them along its swing: a player could stand inside a moving
 * head and take nothing. Each player once per {@link #EVERY} ticks per beast, so a blow is one hit. Walking is not a blow (the client keeps the zones
 * solid: {@link BeastSolidClient}).
 */
public final class BeastContact {
    private BeastContact() {}

    static final double FAST = 0.4;
    static final int EVERY = 12;

    private static final Map<BeastPart, Vec3> LAST = new WeakHashMap<>();
    private static final Map<LivingEntity, Map<UUID, Integer>> STRUCK = new WeakHashMap<>();

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level) || !(e instanceof Mob mob) || !e.isAlive()) return;
        BeastParts bp = BeastParts.get(e);
        if (bp == null) return;
        boolean attacking = BeastKit.active(e) || BeastEngageGoal.busy(e);
        for (var p : bp.parts()) {
            BeastPart part = (BeastPart) p;
            Vec3 now = part.getBoundingBox().getCenter(), was = LAST.put(part, now);
            if (!attacking || was == null) continue;
            Vec3 vel = now.subtract(was);
            if (vel.length() < FAST || vel.length() > 2.5) continue;   // (faster is a pose snapping to a new clip, or a teleport: not a swing)
            AABB box = part.getBoundingBox().inflate(0.35).expandTowards(vel.scale(-1));   // the path it swept this tick
            for (LivingEntity v : BeastKit.victims(level, mob, box)) {
                Map<UUID, Integer> m = STRUCK.computeIfAbsent(e, k -> new HashMap<>());
                Integer at = m.get(v.getUUID());
                if (at != null && e.tickCount - at < EVERY) continue;
                m.put(v.getUUID(), e.tickCount);
                BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.COMBO);
                Vec3 out = new Vec3(vel.x, 0, vel.z).lengthSqr() > 1.0E-4 ? new Vec3(vel.x, 0, vel.z).normalize()
                        : new Vec3(v.getX() - e.getX(), 0, v.getZ() - e.getZ()).normalize();
                v.setDeltaMovement(out.x * 1.3, 0.45, out.z * 1.3);   // motion, not knockback(): full knockback resistance does not stop it
                v.hurtMarked = true;
                if (BeastKit.LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   contact {} by {} ({} b/t)", v.getName().getString(), part.partName(), String.format("%.2f", vel.length()));
            }
        }
    }
}
