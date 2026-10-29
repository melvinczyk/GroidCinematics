package com.groid.cinematics.dragon;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

/**
 * The game's hit parts moved onto the bbv body, which is far bigger than the game's dragon (its head some 16 blocks ahead of its middle,
 * its body 8 blocks up on its legs, its wings 25 blocks a side), and sized to match. The body and neck reach down to the ground (its legs
 * and chest), so a player on foot can hit it: the parts floated 5 blocks up before, out of every sword's reach. Both sides, after the
 * dragon's own aiStep.
 */
public final class DragonParts {
    /** Per part, in the game's order (head, neck, body, tail ×3, wing ×2): forward, right, and the bottom of its box (blocks up). */
    private static final float[][] AT = {
            {16.5F, 0, 6.8F},
            {9.5F, 0, 2.0F},
            {0, 0, 0},
            {-7.5F, 0, 1.5F},
            {-12.5F, 0, 1.0F},
            {-17.5F, 0, 0.5F},
            {1, 10, 6.5F},
            {1, -10, 6.5F}};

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
        if (base.width == 1) return EntityDimensions.scalable(3.6F, 3.6F);
        if (base.width == 3) return EntityDimensions.scalable(4.5F, 9.0F);
        if (base.width == 5) return EntityDimensions.scalable(9.0F, 10.0F);
        if (base.width == 4) return EntityDimensions.scalable(6.0F, 3.0F);
        return EntityDimensions.scalable(4.0F, 6.0F);
    }
}
