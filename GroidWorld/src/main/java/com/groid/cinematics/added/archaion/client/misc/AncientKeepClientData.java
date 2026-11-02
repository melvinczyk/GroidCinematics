package com.groid.cinematics.added.archaion.client.misc;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AncientKeepClientData {
    @Nullable
    public static AABB ANCIENT_KEEP_BOX;
    private static float ANCIENT_KEEP_FOG_MIX;
    private static final float ANCIENT_KEEP_FOG_RAMP = 0.05f;

    private static void spawnAmbientParticles(Level level, AABB box, Vec3 playerPos, RandomSource random) {
        for (int i = 0; i < 12; ++i) {
            Vec3 pos = AncientKeepClientData.randomPointNearPlayer(playerPos, box, random);
            level.addParticle((ParticleOptions)ParticleTypes.SCULK_SOUL, pos.x, pos.y, pos.z, 0.0, 0.2 + (double)random.nextFloat() * 0.3, 0.0);
        }
    }

    private static Vec3 randomPointNearPlayer(Vec3 playerPos, AABB box, RandomSource random) {
        double radius = 32.0;
        double x = playerPos.x + (random.nextDouble() * 2.0 - 1.0) * radius;
        double y = playerPos.y + (random.nextDouble() * 2.0 - 1.0) * radius;
        double z = playerPos.z + (random.nextDouble() * 2.0 - 1.0) * radius;
        return new Vec3(x, y, z);
    }

    public static void tick(Player player) {
        boolean inside;
        boolean bl = inside = ANCIENT_KEEP_BOX != null && ANCIENT_KEEP_BOX.contains(player.position());
        if (inside && ANCIENT_KEEP_FOG_MIX < 1.0f) {
            ANCIENT_KEEP_FOG_MIX = Math.min(1.0f, ANCIENT_KEEP_FOG_MIX + 0.05f);
        } else if (!inside && ANCIENT_KEEP_FOG_MIX > 0.0f) {
            ANCIENT_KEEP_FOG_MIX = Math.max(0.0f, ANCIENT_KEEP_FOG_MIX - 0.05f);
        }
        if (inside) {
            AncientKeepClientData.spawnAmbientParticles(player.level(), ANCIENT_KEEP_BOX, player.position(), player.getRandom());
        }
    }

    public static float keepFogFactor() {
        return (float)Mth.smoothstep((double)ANCIENT_KEEP_FOG_MIX);
    }

    static {
        ANCIENT_KEEP_FOG_MIX = 0.0f;
    }
}

