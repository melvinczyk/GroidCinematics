package com.groid.cinematics.dragon;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

/**
 * The game's hit parts moved onto the bbv body (drawn at half bbv's size), placed and sized from where the standing model is really drawn
 * (the {@code dragonboxes} autoshot logs it: the head 8.8 ahead of its middle and 1.6 up, the folded wings' joints 4 to 5 a side and 8
 * up). The body and neck reach down to the ground (its legs and chest), so a player on foot can hit it. Both sides, after the dragon's own
 * aiStep.
 */
public final class DragonParts {
    /** Per part, in the game's order (head, neck, body, tail ×3, wing ×2): forward, right, and the bottom of its box (blocks up). */
    private static final float[][] AT = {
            {8.6F, 0, 0.4F},
            {5.0F, 0, 0.6F},
            {0, 0, 0},
            {-3.8F, 0, 0.8F},
            {-6.3F, 0, 0.5F},
            {-8.8F, 0, 0.3F},
            {0.2F, 4.2F, 4.6F},
            {0.2F, -4.2F, 4.6F}};

    private DragonParts() {}

    public static void fit(EnderDragon d) {
        EnderDragonPart[] parts = d.getSubEntities();
        float y = d.getYRot() * Mth.DEG_TO_RAD;
        double fx = Mth.sin(y), fz = -Mth.cos(y), rx = -fz, rz = fx;
        for (int i = 0; i < parts.length && i < AT.length; i++) {
            float[] a = AT[i];
            parts[i].setPos(d.getX() + fx * a[0] + rx * a[1], d.getY() + a[2], d.getZ() + fz * a[0] + rz * a[1]);
        }
    }

    /**
     * The part's box, known by its game size (the part asks in its own constructor, before its parent and name are set): head 1x1, neck
     * 3x3, body 5x3, tail 2x2, wing 4x2.
     */
    public static EntityDimensions size(EnderDragonPart p, EntityDimensions base) {
        if (base.width == 1) return EntityDimensions.scalable(2.8F, 2.8F);
        if (base.width == 3) return EntityDimensions.scalable(2.8F, 4.0F);
        if (base.width == 5) return EntityDimensions.scalable(5.0F, 5.4F);
        if (base.width == 4) return EntityDimensions.scalable(4.0F, 3.4F);
        return EntityDimensions.scalable(2.2F, 3.0F);
    }
}
