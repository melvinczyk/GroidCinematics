// Ported from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.compat;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

public final class AzazelCompat {
   private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.72F, 0.035F, 0.025F), 0.8F);
   private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.55F, 0.12F), 0.72F);
   private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.55F, 0.16F, 0.92F), 0.62F);

   private AzazelCompat() {
   }

   public static SoundEvent sound(String path, SoundEvent fallback) {
      SoundEvent value = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("netherman", path));
      return value == null ? fallback : value;
   }

   public static void play(ServerLevel level, Vec3 pos, String name, SoundEvent fallback, float volume, float pitch) {
      level.playSound((Player)null, pos.x, pos.y, pos.z, sound(name, fallback), SoundSource.HOSTILE, volume, pitch);
   }

   public static void ember(ServerLevel level, Vec3 at, int count) {
      level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, count, 0.18D, 0.16D, 0.18D, 0.015D);
      level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, Math.max(1, count / 2), 0.16D, 0.22D, 0.16D, 0.012D);
      level.sendParticles(RED, at.x, at.y, at.z, Math.max(1, count / 2), 0.25D, 0.18D, 0.25D, 0.0D);
      level.sendParticles(ParticleTypes.CRIMSON_SPORE, at.x, at.y, at.z, 1, 0.2D, 0.2D, 0.2D, 0.01D);
   }

   public static void impact(ServerLevel level, Vec3 at, boolean heavy) {
      ember(level, at.add(0.0D, 0.3D, 0.0D), heavy ? 16 : 6);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.4D, at.z, heavy ? 7 : 3, 0.45D, 0.35D, 0.45D, 0.035D);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), at.x, at.y + 0.1D, at.z, heavy ? 12 : 5, 0.6D, 0.12D, 0.6D, 0.1D);
      if (heavy) {
         level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5D, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   public static void teleport(ServerLevel level, Vec3 at, boolean arrival) {
      level.sendParticles(arrival ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.PORTAL, at.x, at.y + 1.2D, at.z, arrival ? 28 : 18, 0.45D, 1.0D, 0.45D, 0.18D);
      level.sendParticles(RED, at.x, at.y + 1.1D, at.z, 12, 0.5D, 1.0D, 0.5D, 0.02D);
      level.sendParticles(GOLD, at.x, at.y + 1.35D, at.z, 6, 0.38D, 0.8D, 0.38D, 0.01D);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.9D, at.z, arrival ? 5 : 8, 0.35D, 0.7D, 0.35D, 0.03D);
   }

   public static void wings(ServerLevel level, Vec3 at, int count) {
      level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, count, 0.62D, 0.28D, 0.62D, 0.035D);
      level.sendParticles(ParticleTypes.ASH, at.x, at.y, at.z, Math.max(1, count / 2), 0.72D, 0.42D, 0.72D, 0.025D);
      if (count > 4) {
         level.sendParticles(GOLD, at.x, at.y, at.z, Math.max(1, count / 3), 0.5D, 0.35D, 0.5D, 0.01D);
      }

   }

   public static void converge(ServerLevel level, Vec3 core, int sceneTick) {
      double progress = Math.max(0.0D, Math.min(1.0D, (double)(sceneTick - 14) / 58.0D));

      for(int i = 0; i < 5; ++i) {
         double angle = (double)sceneTick * 0.19D + (double)i * Math.PI * 2.0D / 5.0D;
         double radius = 0.6D + (1.0D - progress) * (7.5D + (double)i * 0.35D);
         Vec3 at = core.add(Math.cos(angle) * radius, (double)(i % 3 - 1) * 0.65D + progress * 1.2D, Math.sin(angle) * radius);
         level.sendParticles(i % 2 == 0 ? GOLD : RED, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.01D);
         if (i == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 2, 0.05D, 0.05D, 0.05D, 0.08D);
         }
      }

      level.sendParticles(ParticleTypes.LARGE_SMOKE, core.x, core.y - 0.8D, core.z, 2, 0.28D, 0.15D, 0.28D, 0.045D);
      if (sceneTick > 48) {
         level.sendParticles(ParticleTypes.END_ROD, core.x, core.y, core.z, 1, 0.12D, 0.32D, 0.12D, 0.015D);
      }

   }

   public static void arena(ServerLevel level, Vec3 center, double radius, int stage, RandomSource random) {
      double angle = random.nextDouble() * Math.PI * 2.0D;
      double rad = radius * (0.82D + random.nextDouble() * 0.18D);
      Vec3 edge = center.add(Math.cos(angle) * rad, 0.3D + random.nextDouble() * 4.5D, Math.sin(angle) * rad);
      level.sendParticles(stage >= 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, edge.x, edge.y, edge.z, 1, 0.08D, 0.22D, 0.08D, 0.01D);
      level.sendParticles(stage >= 3 && random.nextBoolean() ? VIOLET : RED, edge.x, edge.y, edge.z, 1, 0.12D, 0.3D, 0.12D, 0.005D);
      if (stage >= 4 && random.nextInt(3) == 0) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, edge.x, edge.y, edge.z, 1, 0.08D, 0.12D, 0.08D, 0.02D);
      }

      if (stage >= 5 && random.nextInt(3) == 0) {
         level.sendParticles(ParticleTypes.END_ROD, edge.x, edge.y, edge.z, 1, 0.06D, 0.16D, 0.06D, 0.01D);
      }

   }

   public static void boundary(ServerLevel level, Vec3 at, boolean phaseTwo) {
      level.sendParticles(phaseTwo ? VIOLET : RED, at.x, at.y, at.z, 9, 0.28D, 0.52D, 0.28D, 0.02D);
      level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 5, 0.2D, 0.42D, 0.2D, 0.035D);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 3, 0.18D, 0.3D, 0.18D, 0.02D);
   }
}
