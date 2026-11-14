/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LightningBolt
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@EventBusSubscriber(modid="bestiary")
public final class StormStrikes {
    static final int CLOUD_Y = 192;

    private StormStrikes() {
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        boolean near;
        ServerPlayer p;
        Player player = e.getEntity();
        if (!(player instanceof ServerPlayer) || (p = (ServerPlayer)player).isSpectator() || p.tickCount % 10 != 0) {
            return;
        }
        ServerLevel l = p.serverLevel();
        if (l.dimension() != Level.OVERWORLD || !l.isThundering() || !l.canSeeSky(p.blockPosition())) {
            return;
        }
        double y = p.getY();
        boolean inside = y > 186.0 && y < 206.0;
        boolean bl = near = !inside && y > 162.0 && y < 222.0;
        if (!inside && !near) {
            return;
        }
        RandomSource r = p.getRandom();
        l.sendParticles(p, (ParticleOptions)ParticleTypes.ELECTRIC_SPARK, true, p.getX(), p.getY() + 1.0, p.getZ(), inside ? 8 : 2, 0.6, 0.9, 0.6, 0.05);
        if (r.nextInt(inside ? 16 : 80) != 0) {
            return;
        }
        LightningBolt b = (LightningBolt)EntityType.LIGHTNING_BOLT.create((Level)l);
        if (b == null) {
            return;
        }
        b.moveTo(p.getX() + r.nextGaussian() * 0.5, p.getY(), p.getZ() + r.nextGaussian() * 0.5);
        l.addFreshEntity((Entity)b);
    }
}

