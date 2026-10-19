package com.groid.cinematics.core.titan;

import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

/** A titan's tail parts, placed by its own mod at its own size, moved out to the size it is drawn at. */
public final class TitanParts {
    private TitanParts() {}

    /**
     * The parts are a chain from {@code center} (each hung off the one before): every link is stretched {@code k} times, so the
     * chain bends as its mod bent it but reaches as far as the drawn tail. The parts' own sizes are scaled by the size event.
     */
    public static void rescale(Vec3 center, PartEntity<?>[] parts, float k) {
        if (k == 1F || parts == null) return;
        Vec3 was = center, now = center;
        for (PartEntity<?> p : parts) {
            double half = p.getBbHeight() * 0.5;
            Vec3 c = p.position().add(0, half, 0);
            Vec3 n = now.add(c.subtract(was).scale(k));
            was = c;
            now = n;
            p.setPos(n.x, n.y - half, n.z);
        }
    }
}
