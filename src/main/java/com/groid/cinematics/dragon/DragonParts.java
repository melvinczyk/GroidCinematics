package com.groid.cinematics.dragon;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

/**
 * The game's hit parts moved onto the bbv body, which is far bigger than the game's dragon (its head some 16 blocks ahead of its middle,
 * its body 8 blocks up on its legs, its wings 25 blocks a side), and made bigger to match. Both sides, after the dragon's own aiStep.
 */
public final class DragonParts {
    /** Per part, in the game's order (head, neck, body, tail ×3, wing ×2): forward, right, up (blocks), and the size scale. */
    private static final float[][] AT = {
            {16.5F, 0, 8.5F, 3.2F},
            {9.5F, 0, 8.5F, 1.8F},
            {0, 0, 7.0F, 1.4F},
            {-7.5F, 0, 7.0F, 1.6F},
            {-12.5F, 0, 6.5F, 1.4F},
            {-17.5F, 0, 6.0F, 1.2F},
            {1, 10, 9.0F, 2.2F},
            {1, -10, 9.0F, 2.2F}};

    private DragonParts() {}

    public static void fit(EnderDragon d) {
        EnderDragonPart[] parts = d.getSubEntities();
        float y = d.getYRot() * Mth.DEG_TO_RAD;
        double fx = Mth.sin(y), fz = -Mth.cos(y), rx = -fz, rz = fx;
        for (int i = 0; i < parts.length && i < AT.length; i++) {
            float[] a = AT[i];
            parts[i].setPos(d.getX() + fx * a[0] + rx * a[1], d.getY() + a[2] - parts[i].getBbHeight() / 2, d.getZ() + fz * a[0] + rz * a[1]);
        }
    }

    public static EntityDimensions size(EnderDragonPart p, EntityDimensions base) {
        // called from the part's constructor too, before its parent and name are set: then known by its game size alone
        if (p.parentMob == null || p.name == null) return base.scale(bySize(base));
        int i = java.util.Arrays.asList(p.parentMob.getSubEntities()).indexOf(p);
        float s = i >= 0 && i < AT.length ? AT[i][3] : partScale(p.name);
        return base.scale(s);
    }

    /** The game's parts: head 1x1, neck 3x3, body 5x3, tail 2x2, wing 4x2. */
    private static float bySize(EntityDimensions d) {
        if (d.width == 1) return AT[0][3];
        if (d.width == 3) return AT[1][3];
        if (d.width == 5) return AT[2][3];
        if (d.width == 4) return AT[6][3];
        return AT[4][3];
    }

    /** While the dragon builds its parts the array is not filled yet: by name. */
    private static float partScale(String name) {
        return switch (name) {
            case "head" -> AT[0][3];
            case "neck" -> AT[1][3];
            case "body" -> AT[2][3];
            case "wing" -> AT[6][3];
            default -> AT[4][3];
        };
    }
}
