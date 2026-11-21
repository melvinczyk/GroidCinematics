package com.groid.cinematics.added.beast;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID (client only): a ported beast's trunk is solid to the local player. Its box is narrower than its body and vanilla's push out of a box is a nudge a
 * walking player beats, so a player could walk in under Anjanath and stand there hitting its legs. Inside the trunk's footprint ({@link BeastBody#outOf})
 * and below its belly, the player is pushed out the nearer side, harder the deeper in, and walking in is cancelled: its legs are hit from beside it.
 * Client side because a player's movement is its client's (a server push rubber-bands).
 */
public final class BeastSolidClient {
    private BeastSolidClient() {}

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!e.level().isClientSide() || !e.isAlive() || BeastBody.of(e) == null) return;
        LocalPlayer pl = Minecraft.getInstance().player;
        if (pl == null || pl.level() != e.level() || pl.isSpectator() || pl.getAbilities().flying || pl.isPassenger()) return;
        if (pl.getY() > e.getY() + e.getBbHeight() * 0.75 || pl.getY() + pl.getBbHeight() < e.getY() - 0.5) return;   // on its back, or below it
        if (pl.distanceToSqr(e) > 40 * 40) return;
        double[] out = BeastBody.outOf(e, pl);
        if (out != null && out[2] > 0) push(pl, out[0], out[1], Math.min(0.45, 0.12 + out[2] * 0.12));
        // GROID 0.199: and every hit zone (head, neck, legs, tail: BeastParts, posed from the clip it plays) is solid: a lowered head or a swung tail
        // shoves the player out of it, a player cannot stand inside its head
        BeastParts bp = BeastParts.get(e);
        if (bp == null) return;
        net.minecraft.world.phys.AABB me = pl.getBoundingBox();
        for (var part : bp.parts()) {
            net.minecraft.world.phys.AABB box = part.getBoundingBox();
            if (!box.intersects(me)) continue;
            Vec3 c = box.getCenter();
            double dx = pl.getX() - c.x, dz = pl.getZ() - c.z, d = Math.sqrt(dx * dx + dz * dz);
            if (d < 1.0E-3) {   // dead centre: out the way the beast faces
                Vec3 f = BeastBody.forward(e);
                dx = f.x;
                dz = f.z;
                d = 1;
            }
            double depth = (box.getXsize() + box.getZsize()) / 4.0 + pl.getBbWidth() / 2.0 - d;
            push(pl, dx / d, dz / d, Math.min(0.5, 0.15 + Math.max(0, depth) * 0.15));
        }
    }

    /** Sets the player's speed out along (x, z) to at least {@code want} (walking in is cancelled). */
    private static void push(LocalPlayer pl, double x, double z, double want) {
        Vec3 v = pl.getDeltaMovement();
        double vin = v.x * x + v.z * z;   // its own speed out (negative: walking in)
        if (vin < want) pl.setDeltaMovement(v.x + x * (want - vin), v.y, v.z + z * (want - vin));
    }
}
