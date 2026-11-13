package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class CreationDomain extends Domain {
   private static final double CORE_RADIUS = 11.0D;
   private static final int[] CORE_ANGLES = new int[]{10, 130, 250};
   private static final float MEND_SHARE = 0.002F;
   private static final int CAGE_TICKS = 90;
   private final List<BlockPos> cores = new ArrayList();
   private final List<Boolean> standing = new ArrayList();
   private int cageCooldown = 160;
   private int age;

   public CreationDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(16.5D, 20.5D)) {
         changes.add(new Domain.Change(pos, Blocks.GRASS_BLOCK.defaultBlockState()));
      }

      for(BlockPos pos : this.ring(9.0D, 10.0D)) {
         changes.add(new Domain.Change(pos, Blocks.GOLD_BLOCK.defaultBlockState()));
      }

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            changes.add(new Domain.Change(this.center.offset(dx, 0, dz), dx == 0 && dz == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState()));
         }
      }

   }

   protected ParticleOptions waveParticle() {
      return ParticleTypes.HAPPY_VILLAGER;
   }

   protected void rise(LegendBoss boss) {
      for(int angle : CORE_ANGLES) {
         BlockPos floor = this.floorAt((double)angle, 11.0D);
         this.fixed(floor.above(), Blocks.GOLD_BLOCK.defaultBlockState(), false);
         this.weakPoint(floor.above(2), Blocks.GLOWSTONE.defaultBlockState());
         this.cores.add(floor.above(2));
         this.standing.add(true);
         this.level.sendParticles(ParticleTypes.END_ROD, (double)floor.getX() + 0.5D, (double)floor.getY() + 2.5D, (double)floor.getZ() + 0.5D, 20, 0.3D, 0.6D, 0.3D, 0.05D);
      }

      this.level.playSound((Player)null, this.center, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 1.2F);
   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      ++this.age;
      int up = 0;

      for(int i = 0; i < this.cores.size(); ++i) {
         if (this.standing.get(i)) {
            BlockPos core = (BlockPos)this.cores.get(i);
            if (!this.level.getBlockState(core).is(Blocks.GLOWSTONE)) {
               this.shatter(i);
            } else {
               ++up;
               if (this.age % 20 == 0) {
                  this.line(ParticleTypes.END_ROD, Vec3.atCenterOf(core), boss.position().add(0.0D, 1.0D, 0.0D), 1.0D);
               }
            }
         }
      }

      if (up != 0) {
         if (this.age % 20 == 0) {
            boss.heal(boss.getMaxHealth() * 0.002F * (float)up);
         }

         if (!fighters.isEmpty() && --this.cageCooldown <= 0) {
            this.cageCooldown = 260 - up * 30;
            this.cage((ServerPlayer)fighters.get(this.random.nextInt(fighters.size())));
         }

      }
   }

   private void cage(ServerPlayer player) {
      BlockPos feet = player.blockPosition();
      int placed = 0;

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            if (dx != 0 || dz != 0) {
               for(int dy = 0; dy < 2; ++dy) {
                  if (this.loose(feet.offset(dx, dy, dz), Blocks.GLASS.defaultBlockState(), 90)) {
                     ++placed;
                  }
               }
            }
         }
      }

      if (placed > 0) {
         this.level.sendParticles(ParticleTypes.END_ROD, (double)feet.getX() + 0.5D, (double)feet.getY() + 1.0D, (double)feet.getZ() + 0.5D, 16, 0.8D, 0.6D, 0.8D, 0.02D);
         this.level.playSound((Player)null, feet, SoundEvents.GLASS_PLACE, SoundSource.HOSTILE, 1.5F, 0.8F);
      }

   }

   private void shatter(int i) {
      this.standing.set(i, false);
      BlockPos core = (BlockPos)this.cores.get(i);
      this.restore(List.of(core, core.below()));
      this.level.sendParticles(ParticleTypes.END_ROD, (double)core.getX() + 0.5D, (double)core.getY() + 0.5D, (double)core.getZ() + 0.5D, 30, 0.4D, 0.4D, 0.4D, 0.1D);
      this.level.playSound((Player)null, core, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 1.2F);
      long left = this.standing.stream().filter((b) -> b).count();
      if (left > 0L) {
         this.tell("notch.core", ChatFormatting.GOLD, new Object[]{left});
      } else {
         this.tell("notch.broken", ChatFormatting.GOLD, new Object[0]);
      }

   }
}
