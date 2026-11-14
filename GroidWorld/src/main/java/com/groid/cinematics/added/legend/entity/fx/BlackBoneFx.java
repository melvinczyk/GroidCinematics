package com.groid.cinematics.added.legend.entity.fx;

import com.groid.cinematics.added.legend.particle.NaeusFxOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BlackBoneFx {
   public static final int LAVA = 4;
   public static final int EMBER = 5;
   public static final int ASH = 6;
   public static final int BEDROCK = 7;
   private static final double RANGE = 96.0D;
   private final DisplayFx fx;
   private final RandomSource random;
   private final int owner;

   public BlackBoneFx(DisplayFx fx, RandomSource random, int owner) {
      this.fx = fx;
      this.random = random;
      this.owner = owner;
   }

   public DisplayFx raw() {
      return this.fx;
   }

   private void send(Vec3 at, NaeusFxOptions.Kind kind, int ramp, float a, float b, float c, float d, float e, float f, float g, float h) {
      NaeusFxOptions options = new NaeusFxOptions(kind, ramp, this.owner, a, b, c, d, e, f, g, h);
      ServerLevel level = this.fx.level();

      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(at) < 9216.0D) {
            level.sendParticles(player, options, true, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   public void cancel(Vec3 at) {
      this.send(at, NaeusFxOptions.Kind.CANCEL, 0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void slashArc(Vec3 center, float yawDeg, float rollDeg, float radius, float fromDeg, float toDeg, int sweep, int life, float width) {
      this.send(center, NaeusFxOptions.Kind.ARC, 4, yawDeg, rollDeg, radius, fromDeg, toDeg, (float)sweep, (float)life, width);
   }

   public void ring(Vec3 ground, float from, float to, int ticks, int ramp, float thickness) {
      this.send(ground, NaeusFxOptions.Kind.RING, ramp, from, to, (float)ticks, 0.0F, thickness, 0.0F, 0.0F, 0.0F);
   }

   public void mark(Vec3 ground, float radius, int life, int ramp) {
      this.send(ground, NaeusFxOptions.Kind.RING, ramp, radius * 0.2F, radius, 6.0F, (float)Math.max(1, life - 12), 0.12F, 0.0F, 0.0F, 0.0F);
   }

   public void cracks(Vec3 ground, int count, double minLength, double maxLength, int life) {
      this.send(ground, NaeusFxOptions.Kind.CRACKS, 4, (float)count, (float)minLength, (float)maxLength, (float)life, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void fissure(Vec3 ground, Vec3 dir, float length, int delay, int grow, int life) {
      Vec3 d = dir.normalize();
      this.send(ground, NaeusFxOptions.Kind.FISSURE, 4, (float)d.x, (float)d.z, length, (float)delay, (float)grow, (float)life, 0.0F, 0.0F);
   }

   public void sparks(Vec3 at, int count, double spread, int life) {
      this.send(at, NaeusFxOptions.Kind.SPARKS, 4, (float)count, (float)spread, (float)life, 0.3F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void chips(Vec3 at, int count, double spread, int life) {
      this.send(at, NaeusFxOptions.Kind.SPARKS, 7, (float)count, (float)spread, (float)life, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void lavaColumn(Vec3 ground, float height, float width, int life) {
      this.send(ground, NaeusFxOptions.Kind.COLUMN, 4, height, width, (float)life, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void debris(Vec3 from, Vec3 velocity, BlockState state, float scale, int life) {
      Vector3f size = new Vector3f(scale, scale, scale);
      float spinX = (this.random.nextFloat() - 0.5F) * 0.5F;
      float spinY = (this.random.nextFloat() - 0.5F) * 0.5F;
      DisplayFx.Handle handle = this.fx.block(state, from, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), size)).life(life + 1);
      int steps = 4;

      for(int i = 1; i <= steps; ++i) {
         int t = life * i / steps;
         Vector3f at = new Vector3f((float)velocity.x * (float)t, (float)velocity.y * (float)t - 0.03F * (float)t * (float)t, (float)velocity.z * (float)t);
         handle.key(t - life / steps + 1, DisplayFx.Pose.box(at, (new Quaternionf()).rotateX(spinX * (float)t).rotateY(spinY * (float)t), size), life / steps);
      }

   }

   public DisplayFx.Handle boulder(Vec3 anchor, float scale, int life) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 6.28F).rotateX(0.4F);
      return this.fx.block(Blocks.BEDROCK.defaultBlockState(), anchor, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(scale, scale, scale))).life(life);
   }
}
