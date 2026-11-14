package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.event.CreationBlocks;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class Domain {
   protected static final int LIFETIME = 36000;
   private static final int WAVE_TICKS = 50;
   protected final MonumentTrial trial;
   protected final ServerLevel level;
   protected final BlockPos center;
   protected final RandomSource random;
   private final List<Domain.Change> wave = new ArrayList();
   private int waveDone;

   protected Domain(MonumentTrial trial) {
      double var2;   // GROID: the decompiler left out its declaration
      double var1;   // GROID: the decompiler left out its declaration
      this.trial = trial;
      this.level = trial.level();
      this.center = trial.center();
      this.random = this.level.random;
   }

   protected abstract void layout(List<Domain.Change> var1);

   protected abstract void rise(LegendBoss var1);

   public abstract void tick(LegendBoss var1, List<ServerPlayer> var2);

   public void onBossHurt(LegendBoss boss, float amount) {
   }

   public void end() {
      CreationBlocks.restoreAll(this.level, this.trial.id());
      CreationBlocks.restoreAll(this.level, this.trial.looseId());
   }

   public void beginWave() {
      this.wave.clear();
      this.layout(this.wave);
      Vec3 middle = Vec3.atCenterOf(this.center);
      this.wave.sort(Comparator.comparingDouble((c) -> c.pos().distToCenterSqr(middle)));
      this.waveDone = 0;
   }

   public void tickWave(int t) {
      for(int upTo = Math.min(this.wave.size(), (int)Math.ceil((double)this.wave.size() * Math.min(1.0D, (double)(t + 1) / 50.0D))); this.waveDone < upTo; ++this.waveDone) {
         Domain.Change change = (Domain.Change)this.wave.get(this.waveDone);
         CreationBlocks.place(this.level, change.pos(), change.state(), 36000, this.trial.id(), true, true);
         if (this.waveDone % 7 == 0) {
            this.waveParticle(change.pos());
         }
      }

   }

   public static int waveTicks() {
      return 50;
   }

   public void finishWave(LegendBoss boss) {
      this.tickWave(50);
      this.rise(boss);
   }

   protected abstract ParticleOptions waveParticle();

   private void waveParticle(BlockPos pos) {
      this.level.sendParticles(this.waveParticle(), (double)pos.getX() + 0.5D, (double)pos.getY() + 1.1D, (double)pos.getZ() + 0.5D, 2, 0.3D, 0.1D, 0.3D, 0.01D);
   }

   protected boolean fixed(BlockPos pos, BlockState state, boolean replaceSolid) {
      return CreationBlocks.place(this.level, pos, state, 36000, this.trial.id(), replaceSolid, true);
   }

   protected boolean weakPoint(BlockPos pos, BlockState state) {
      return CreationBlocks.place(this.level, pos, state, 36000, this.trial.looseId(), false, true);
   }

   protected boolean loose(BlockPos pos, BlockState state, int ticks) {
      return CreationBlocks.place(this.level, pos, state, ticks, this.trial.looseId(), false, false);
   }

   protected void restore(List<BlockPos> positions) {
      CreationBlocks.restore(this.level, positions);
   }

   protected BlockPos floorAt(double angle, double radius) {
      return MonumentLayout.ringFloor(this.center, angle, radius);
   }

   protected List<BlockPos> ring(double min, double max) {
      return MonumentLayout.floorRing(this.center, min, max);
   }

   protected void hit(ServerPlayer player, LegendBoss boss, float amount) {
      player.hurt(boss.damageSources().mobAttack(boss), amount * boss.getDamageScale());
   }

   protected void tell(String key, ChatFormatting color, Object... args) {
      this.trial.broadcast(Component.translatable("message.legendarybosses.monument." + key, args).withStyle(new ChatFormatting[]{color, ChatFormatting.ITALIC}));
   }

   protected void line(ParticleOptions particle, Vec3 from, Vec3 to, double step) {
      Vec3 d = to.subtract(from);
      double length = d.length();
      if (!(length < 0.001D)) {
         Vec3 dir = d.scale(1.0D / length);

         for(double s = 0.0D; s <= length; s += step) {
            Vec3 p = from.add(dir.scale(s));
            this.level.sendParticles(particle, p.x, p.y, p.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
         }

      }
   }

   protected static record Change(BlockPos pos, BlockState state) {
   }
}
