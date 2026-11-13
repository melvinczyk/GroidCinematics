package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class DeletionDomain extends Domain {
   private static final double BAND = 2.0D;
   private static final double MIN_RADIUS = 8.0D;
   private static final int ERASE_INTERVAL = 300;
   private static final float REWRITE_SHARE = 0.06F;
   private static final float VOID_DAMAGE = 2.0F;
   private final Deque<List<BlockPos>> deleted = new ArrayDeque();
   private double edge = 20.5D;
   private int eraseCooldown = 200;
   private float damageBank;
   private boolean told;
   private int age;

   public DeletionDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(19.5D, 20.5D)) {
         changes.add(new Domain.Change(pos, Blocks.BLACK_CONCRETE.defaultBlockState()));
      }

      for(BlockPos pos : this.ring(0.0D, 2.5D)) {
         changes.add(new Domain.Change(pos, Blocks.BLACK_CONCRETE.defaultBlockState()));
      }

      for(BlockPos pos : this.ring(2.5D, 3.5D)) {
         changes.add(new Domain.Change(pos, Blocks.WHITE_CONCRETE.defaultBlockState()));
      }

   }

   protected ParticleOptions waveParticle() {
      return ParticleTypes.SQUID_INK;
   }

   protected void rise(LegendBoss boss) {
      this.level.playSound((Player)null, this.center, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      ++this.age;
      if (!fighters.isEmpty() && --this.eraseCooldown <= 0) {
         this.eraseCooldown = 300;
         this.eraseBand();
      }

      if (this.age % 10 == 0 && !this.deleted.isEmpty()) {
         for(ServerPlayer player : fighters) {
            if (MonumentLayout.horizontalDistance(this.center, player.position()) >= this.edge && player.getY() < (double)this.center.getY() + 0.6D) {
               this.hit(player, boss, 2.0F);
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, true, false));
               this.level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 0.2D, player.getZ(), 4, 0.3D, 0.1D, 0.3D, 0.01D);
            }
         }
      }

   }

   private void eraseBand() {
      if (!(this.edge - 2.0D < 8.0D)) {
         List<BlockPos> band = this.ring(this.edge - 2.0D, this.edge);
         List<BlockPos> changed = new ArrayList();

         for(BlockPos pos : band) {
            BlockPos under = pos.below();
            if (this.fixed(under, Blocks.BLACK_CONCRETE.defaultBlockState(), true)) {
               changed.add(under);
            }

            if (this.fixed(pos, Blocks.AIR.defaultBlockState(), true)) {
               changed.add(pos);
            }

            if (this.random.nextInt(4) == 0) {
               this.level.sendParticles(ParticleTypes.SQUID_INK, (double)pos.getX() + 0.5D, (double)pos.getY() + 0.8D, (double)pos.getZ() + 0.5D, 2, 0.3D, 0.1D, 0.3D, 0.01D);
            }
         }

         this.deleted.push(changed);
         this.edge -= 2.0D;
         this.level.playSound((Player)null, this.center, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.4F);
         if (!this.told) {
            this.told = true;
            this.tell("null.erase", ChatFormatting.GRAY, new Object[0]);
         }

      }
   }

   public void onBossHurt(LegendBoss boss, float amount) {
      this.damageBank += amount;
      float share = boss.getMaxHealth() * 0.06F;

      while(this.damageBank >= share && !this.deleted.isEmpty()) {
         this.damageBank -= share;
         this.restore((List)this.deleted.pop());
         this.edge += 2.0D;
         Vec3 at = MonumentLayout.floorCenter(this.center);
         this.level.playSound((Player)null, BlockPos.containing(at), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 1.6F);
         this.tell("null.rewrite", ChatFormatting.WHITE, new Object[0]);
      }

      if (this.deleted.isEmpty()) {
         this.damageBank = Math.min(this.damageBank, share);
      }

   }
}
