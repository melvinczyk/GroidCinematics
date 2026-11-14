/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.ParticleStatus
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.CombatRuntimeRules;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

final class RenderBudget {
    private static long sampled = -100L;
    private static int adaptive = 2;
    private static int healthy;
    private static ClientLevel lastLevel;

    RenderBudget() {
    }

    static int begin(Entity entity) {
        int quality;
        Minecraft mc = Minecraft.getInstance();
        long tick = entity.level().getGameTime();
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            sampled = tick;
            adaptive = 2;
            healthy = 0;
        }
        if (tick - sampled >= 40L) {
            sampled = tick;
            int fps = mc.getFps();
            if (fps > 0 && fps < 35) {
                adaptive = 0;
                healthy = 0;
            } else if (fps > 0 && fps < 50) {
                adaptive = Math.min(adaptive, 1);
                healthy = 0;
            } else if (fps >= 58 && ++healthy >= 5) {
                adaptive = Math.min(2, adaptive + 1);
                healthy = 0;
            }
        }
        int user = CombatRuntimeRules.particleDetail(((ParticleStatus)mc.options.particles().get()).getId());
        int distance = CombatRuntimeRules.detail(entity.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()));
        PrismaticFx.detail = quality = Math.min(user, Math.min(adaptive, distance));
        return quality;
    }
}

