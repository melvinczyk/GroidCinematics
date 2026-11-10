package com.groid.cinematics.added.antarchy.glimmerecho;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * GROID: the original's Glimmer Echoes are rarer glowing variants summoned at Antarchy's glimmer sites with a sigil: not ported, so nothing is ever one and the
 * glimmer effects are no-ops. What the summons share with them stays: a summon whose owner is gone fades ({@link #tickOwnedSummon}), {@link #hasPlayerWithin}.
 */
public final class GlimmerEchoes {
   public static final String SAVE_KEY = "GlimmerEcho";
   private static final ParticleOptions AMBIENT = new DustParticleOptions(new Vector3f(0.62F, 0.88F, 1.0F), 1.0F);

   private GlimmerEchoes() {
   }

   public static boolean isGlimmerEcho(@Nullable Entity entity) {
      return false;
   }

   public static ParticleOptions particle(@Nullable Entity source, ParticleOptions normal) {
      return normal;
   }

   public static ParticleOptions dust() {
      return AMBIENT;
   }

   public static void markSummon(Entity owner, Entity summon) {
   }

   public static boolean tickOwnedSummon(LivingEntity summon, @Nullable UUID owner) {
      if (owner != null && summon.tickCount % 20 == 0) {
         Level level = summon.level();
         if (level instanceof ServerLevel serverLevel) {
            Entity ownerEntity = serverLevel.getEntity(owner);
            if (ownerEntity != null && ownerEntity.isAlive()) {
               return false;
            }
            fadeQuietly(summon);
            return true;
         }
      }
      return false;
   }

   public static float ownerDamageMultiplier(Entity summon, @Nullable UUID owner) {
      return 1.0F;
   }

   public static float damageMultiplier(@Nullable Entity owner) {
      return 1.0F;
   }

   public static void tickAmbient(LivingEntity entity, int interval, int count) {
   }

   public static void burst(ServerLevel level, Vec3 center, double radius, int count) {
      level.sendParticles(AMBIENT, center.x, center.y, center.z, count, radius * 0.5D, radius * 0.5D, radius * 0.5D, 0.02D);
   }

   public static void ring(ServerLevel level, Vec3 center, double radius, int points) {
   }

   public static void column(ServerLevel level, Vec3 base, double height, int count) {
   }

   public static boolean hasPlayerWithin(LivingEntity entity, double range) {
      double rangeSqr = range * range;
      for (Player player : entity.level().players()) {
         if (!player.isSpectator() && player.isAlive() && player.distanceToSqr(entity) <= rangeSqr) {
            return true;
         }
      }
      return false;
   }

   public static void shareSigilBossKill(LivingEntity boss, DamageSource source) {
   }

   public static void fadeAway(LivingEntity entity) {
      fadeQuietly(entity);
   }

   public static void fadeQuietly(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel serverLevel) {
         burst(serverLevel, entity.position().add(0.0D, entity.getBbHeight() * 0.5D, 0.0D), entity.getBbWidth() * 0.6D, 12);
      }
      entity.discard();
   }
}
