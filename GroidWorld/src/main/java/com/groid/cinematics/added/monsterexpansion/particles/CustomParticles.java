package com.groid.cinematics.added.monsterexpansion.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;

public class CustomParticles {
   public CustomParticles() {
   }

   public static void addParticle(Level level, ParticleOptions options, boolean force, double x, double y, double z, double xd, double yd, double zd) {
      Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, xd, yd, zd);
      if (particle instanceof IForcedParticle forcedParticle) {
         if (force) {
            forcedParticle.setForceRender(true);
         }
      }

   }
}
