/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleType
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RegisterParticleProvidersEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.mechmonstrosity.init;

import com.groid.cinematics.added.mechmonstrosity.client.particle.A03fireParticle;
import com.groid.cinematics.added.mechmonstrosity.client.particle.A20Particle;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class MechmonstrosityModParticles {
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(MechmonstrosityModParticleTypes.A_20.get(), A20Particle::provider);
        event.registerSpriteSet(MechmonstrosityModParticleTypes.A_03FIRE.get(), A03fireParticle::provider);
    }
}

