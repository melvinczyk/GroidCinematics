package com.groid.cinematics.added.legend.entity.fx;

import com.groid.cinematics.added.legend.particle.HerobrineFxOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public final class HerobrineFx {
   public static final int WHITE = 3;
   private static final double RANGE = 96.0D;

   public static void slash(ServerLevel level, Vec3 center, Vec3 forward, int phase, float rollDeg, float radius, float width, float fromDeg, float toDeg) {
      Vec3 flat = (new Vec3(forward.x, 0.0D, forward.z)).normalize();
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.SLASH, phase, -1, (float)flat.x, (float)flat.z, rollDeg, radius, width, fromDeg, toDeg));
   }

   public static void shock(ServerLevel level, Vec3 center, int phase, float speed, float maxRadius) {
      shock(level, center, phase, speed, maxRadius, 1.05F);
   }

   public static void shock(ServerLevel level, Vec3 center, int phase, float speed, float maxRadius, float wall) {
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.SHOCK, phase, -1, speed, maxRadius, wall, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void sweep(ServerLevel level, Vec3 center, int phase, float speed, float maxRadius) {
      shock(level, center, phase, speed, maxRadius, 0.0F);
   }

   public static void crescent(ServerLevel level, Vec3 pos, Vec3 dir, int phase, float speed, float halfWidth, float rollDeg, int life) {
      send(level, pos, new HerobrineFxOptions(HerobrineFxOptions.Kind.CRESCENT, phase, -1, (float)dir.x, (float)dir.z, speed, halfWidth, rollDeg, (float)life, 0.0F));
   }

   public static void blink(ServerLevel level, Entity boss, Vec3 from, Vec3 to, int phase) {
      Vec3 delta = to.subtract(from);
      send(level, from, new HerobrineFxOptions(HerobrineFxOptions.Kind.BLINK, phase, boss.getId(), (float)delta.x, (float)delta.y, (float)delta.z, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void burst(ServerLevel level, Vec3 at, int phase, float radius) {
      burst(level, at, phase, radius, 11);
   }

   public static void burst(ServerLevel level, Vec3 at, int phase, float radius, int rays) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.BURST, phase, -1, radius, (float)rays, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void eyeFlare(ServerLevel level, Entity follow, int phase, float scale, int life) {
      send(level, follow.getEyePosition(), new HerobrineFxOptions(HerobrineFxOptions.Kind.FLARE, phase, follow.getId(), scale, (float)life, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void flare(ServerLevel level, Vec3 at, int phase, float scale, int life) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.FLARE, phase, -1, scale, (float)life, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void sparks(ServerLevel level, Vec3 at, int phase, int count, float spread, float speed) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.SPARKS, phase, -1, (float)count, spread, speed, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void dust(ServerLevel level, Vec3 at, int count, float spread, float size) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.DUST, 0, -1, (float)count, spread, size, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void embers(ServerLevel level, Vec3 at, int phase, int count, float spread, float speed) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.EMBERS, phase, -1, (float)count, spread, speed, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void zone(ServerLevel level, Entity owner, Vec3 center, int phase, float radius, int life, float wall) {
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.ZONE, phase, owner.getId(), radius, (float)life, wall, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void trackedZone(ServerLevel level, Entity owner, Vec3 center, int phase, float radius, int life, float wall) {
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.ZONE, phase, owner.getId(), radius, (float)life, wall, 1.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void rect(ServerLevel level, Entity owner, Vec3 center, int phase, float halfX, float halfZ, int life) {
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.RECT, phase, owner.getId(), halfX, halfZ, (float)life, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void vortex(ServerLevel level, Entity owner, Vec3 center, int phase, float radius, float height, int life) {
      send(level, center, new HerobrineFxOptions(HerobrineFxOptions.Kind.VORTEX, phase, owner.getId(), radius, height, (float)life, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void pillar(ServerLevel level, Vec3 at, int phase, float width, float height, int life) {
      send(level, at, new HerobrineFxOptions(HerobrineFxOptions.Kind.PILLAR, phase, -1, width, height, (float)life, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void streak(ServerLevel level, Vec3 from, Vec3 to, int phase, float width, int life) {
      Vec3 delta = to.subtract(from);
      send(level, from, new HerobrineFxOptions(HerobrineFxOptions.Kind.STREAK, phase, -1, (float)delta.x, (float)delta.y, (float)delta.z, width, (float)life, 0.0F, 0.0F));
   }

   public static void crack(ServerLevel level, Vec3 from, Vec3 to, int phase, float width, int life) {
      Vec3 delta = to.subtract(from);
      send(level, from, new HerobrineFxOptions(HerobrineFxOptions.Kind.CRACK, phase, -1, (float)delta.x, (float)delta.y, (float)delta.z, width, (float)life, 0.0F, 0.0F));
   }

   public static void comet(ServerLevel level, Entity owner, Vec3 start, Vec3 velocity, int phase, float size, int life) {
      send(level, start, new HerobrineFxOptions(HerobrineFxOptions.Kind.COMET, phase, owner.getId(), (float)velocity.x, (float)velocity.y, (float)velocity.z, size, (float)life, 0.0F, 0.0F));
   }

   public static void rays(ServerLevel level, Entity follow, int phase, int life) {
      send(level, follow.position(), new HerobrineFxOptions(HerobrineFxOptions.Kind.RAYS, phase, follow.getId(), (float)life, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void cancel(ServerLevel level, Entity owner) {
      send(level, owner.position(), new HerobrineFxOptions(HerobrineFxOptions.Kind.CANCEL, 0, owner.getId(), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
   }

   public static void quietExplosion(ServerLevel level, Entity source, Vec3 at, float radius, Explosion.BlockInteraction blocks) {
      Explosion explosion = new Explosion(level, source, at.x, at.y, at.z, radius, false, blocks);
      if (!ForgeEventFactory.onExplosionStart(level, explosion)) {
         explosion.explode();
         explosion.finalizeExplosion(false);
         explosion.getHitPlayers().keySet().forEach((player) -> player.hurtMarked = true);
         level.playSound((Player)null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4.0F, (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F);
      }
   }

   public static Explosion.BlockInteraction mobExplosionBlocks(ServerLevel level, Entity source) {
      if (!ForgeEventFactory.getMobGriefingEvent(level, source)) {
         return BlockInteraction.KEEP;
      } else {
         return level.getGameRules().getBoolean(GameRules.RULE_MOB_EXPLOSION_DROP_DECAY) ? BlockInteraction.DESTROY_WITH_DECAY : BlockInteraction.DESTROY;
      }
   }

   private static void send(ServerLevel level, Vec3 at, HerobrineFxOptions options) {
      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(at) < 9216.0D) {
            level.sendParticles(player, options, true, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private HerobrineFx() {
   }
}
