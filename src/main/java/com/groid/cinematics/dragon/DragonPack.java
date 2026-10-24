package com.groid.cinematics.dragon;

import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.effect.Void_Vortex_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Void_Rune_Entity;
import com.groid.cinematics.CineConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

/**
 * The pack's own effects for the dragon's attacks, in place of ones of ours: Cataclysm's Void Rune (the Ender Guardian's ground
 * spike, with its model, rising sound and blow) and Void Vortex, and its screen shake. Each does nothing when Cataclysm is not there.
 */
final class DragonPack {
    private DragonPack() {}

    static boolean cataclysm() {
        return ModList.get().isLoaded("cataclysm");
    }

    /** A void rune at {@code at}: it rises after {@code delay} ticks and strikes what stands on it. */
    static void rune(DragonBrain b, Vec3 at, int delay, float damage) {
        if (!cataclysm()) return;
        Void_Rune_Entity r = new Void_Rune_Entity(b.level, at.x, at.y, at.z, b.level.random.nextFloat() * Mth.TWO_PI, delay, (float) (damage * CineConfig.DRAGON_DAMAGE.get()), b.dragon);
        b.level.addFreshEntity(r);
    }

    /** A void vortex at {@code at} for {@code ticks}: it drags in whoever is near it. */
    static void vortex(DragonBrain b, Vec3 at, int ticks) {
        if (!cataclysm()) return;
        b.level.addFreshEntity(new Void_Vortex_Entity(b.level, at.x, at.y, at.z, 0F, b.dragon, ticks));
    }

    static void shake(DragonBrain b, Vec3 at, float radius, float magnitude, int ticks) {
        if (!cataclysm()) return;
        ScreenShake_Entity.ScreenShake(b.level, at, radius, magnitude, ticks, 20);
    }
}
