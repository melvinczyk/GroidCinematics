package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class StormShrineDomain extends Domain {
   private static final double PILLAR_RADIUS = 13.0D;
   private static final int[] PILLAR_ANGLES = new int[]{45, 135, 225, 315};
   private static final Direction[] SIDES = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
   private static final int STRIKE_WARNING = 30;
   private static final double STRIKE_RADIUS = 2.2D;
   private static final float STRIKE_DAMAGE = 7.0F;
   private final List<StormShrineDomain.Pillar> pillars = new ArrayList();
   private final List<StormShrineDomain.Strike> strikes = new ArrayList();
   private int strikeCooldown = 100;
   private int blinkCooldown = 200;
   private int age;

   public StormShrineDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(18.0D, 19.5D)) {
         changes.add(new Domain.Change(pos, Blocks.NETHERRACK.defaultBlockState()));
      }

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            changes.add(new Domain.Change(this.center.offset(dx, 0, dz), dx == 0 && dz == 0 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState()));
         }
      }

   }

   protected ParticleOptions waveParticle() {
      return ParticleTypes.FLAME;
   }

   protected void rise(LegendBoss boss) {
      this.level.setWeatherParameters(0, 36000, true, true);
      this.fixed(this.center.above(), Blocks.FIRE.defaultBlockState(), false);

      for(int angle : PILLAR_ANGLES) {
         BlockPos floor = this.floorAt((double)angle, 13.0D);
         StormShrineDomain.Pillar pillar = new StormShrineDomain.Pillar(floor.above(2));
         this.fixed(floor.above(1), Blocks.GOLD_BLOCK.defaultBlockState(), false);
         this.fixed(pillar.core, Blocks.NETHERRACK.defaultBlockState(), false);
         this.fixed(pillar.core.above(), Blocks.FIRE.defaultBlockState(), false);

         for(Direction side : SIDES) {
            BlockPos torch = pillar.core.relative(side);
            if (this.weakPoint(torch, (BlockState)Blocks.REDSTONE_WALL_TORCH.defaultBlockState().setValue(RedstoneWallTorchBlock.FACING, side))) {
               pillar.torches.add(torch);
            }
         }

         this.pillars.add(pillar);
         LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level);
         if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(pillar.core.above()));
            bolt.setVisualOnly(true);
            this.level.addFreshEntity(bolt);
         }
      }

   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      ++this.age;
      int standing = 0;

      for(StormShrineDomain.Pillar pillar : this.pillars) {
         if (pillar.standing) {
            pillar.torches.removeIf((torch) -> !this.level.getBlockState(torch).is(Blocks.REDSTONE_WALL_TORCH));
            if (pillar.torches.isEmpty()) {
               this.topple(pillar);
            } else {
               ++standing;
               if (this.age % 10 == 0) {
                  this.line(ParticleTypes.SMALL_FLAME, Vec3.atCenterOf(pillar.core.above()), boss.position().add(0.0D, 1.0D, 0.0D), 0.8D);
               }
            }
         }
      }

      if (standing != 0) {
         if (this.age % 20 == 0) {
            boss.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false));
         }

         if (!fighters.isEmpty() && --this.strikeCooldown <= 0) {
            this.strikeCooldown = 150 - standing * 15;
            ServerPlayer target = (ServerPlayer)fighters.get(this.random.nextInt(fighters.size()));
            this.strikes.add(new StormShrineDomain.Strike(target.position()));
            this.level.playSound((Player)null, target.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.0F, 0.5F);
         }

         Iterator<StormShrineDomain.Strike> iterator = this.strikes.iterator();

         while(iterator.hasNext()) {
            StormShrineDomain.Strike strike = (StormShrineDomain.Strike)iterator.next();
            if (--strike.ticks > 0) {
               if (strike.ticks % 2 == 0) {
                  double r = 2.2D * (0.4D + 0.6D * (double)strike.ticks / 30.0D);

                  for(int i = 0; i < 12; ++i) {
                     double a = (double)i * Math.PI / 6.0D + (double)strike.ticks * 0.2D;
                     this.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, strike.at.x + Math.cos(a) * r, strike.at.y + 0.1D, strike.at.z + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  }
               }
            } else {
               iterator.remove();
               LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(this.level);
               if (bolt != null) {
                  bolt.moveTo(strike.at);
                  bolt.setVisualOnly(true);
                  this.level.addFreshEntity(bolt);
               }

               for(ServerPlayer player : fighters) {
                  if (player.position().distanceToSqr(strike.at) <= 8.84D && Math.abs(player.getY() - strike.at.y) < 3.0D) {
                     this.hit(player, boss, 7.0F);
                     player.setSecondsOnFire(3);
                  }
               }
            }
         }

         if (--this.blinkCooldown <= 0 && !boss.isMidMove() && boss.getTarget() != null) {
            this.blinkCooldown = 260 + this.random.nextInt(80);
            List<StormShrineDomain.Pillar> lit = this.pillars.stream().filter((p) -> p.standing).toList();
            StormShrineDomain.Pillar pillar = (StormShrineDomain.Pillar)lit.get(this.random.nextInt(lit.size()));
            Vec3 from = boss.position();
            Vec3 to = Vec3.atBottomCenterOf(pillar.core.above());
            this.level.sendParticles(ParticleTypes.LARGE_SMOKE, from.x, from.y + 1.0D, from.z, 30, 0.3D, 0.8D, 0.3D, 0.03D);
            boss.teleportTo(to.x, to.y, to.z);
            boss.getNavigation().stop();
            boss.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, true, false));
            this.level.sendParticles(ParticleTypes.FLAME, to.x, to.y + 1.0D, to.z, 40, 0.3D, 0.8D, 0.3D, 0.05D);
            this.level.playSound((Player)null, pillar.core, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.5F, 0.5F);
            this.level.playSound((Player)null, pillar.core, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F);
         }

      }
   }

   private void topple(StormShrineDomain.Pillar pillar) {
      pillar.standing = false;
      this.restore(pillar.blocks());
      Vec3 at = Vec3.atCenterOf(pillar.core);
      this.level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 3, 0.5D, 0.8D, 0.5D, 0.0D);
      this.level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 12, 0.4D, 0.4D, 0.4D, 0.0D);
      this.level.playSound((Player)null, pillar.core, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
      long left = this.pillars.stream().filter((p) -> p.standing).count();
      if (left > 0L) {
         this.tell("herobrine.pillar", ChatFormatting.GOLD, new Object[]{left});
      } else {
         this.strikes.clear();
         this.tell("herobrine.broken", ChatFormatting.GOLD, new Object[0]);
      }

   }

   public void end() {
      super.end();
      this.level.setWeatherParameters(6000, 0, false, false);
   }

   private static final class Pillar {
      final BlockPos core;
      final List<BlockPos> torches = new ArrayList();
      boolean standing = true;

      Pillar(BlockPos core) {
         this.core = core;
      }

      List<BlockPos> blocks() {
         List<BlockPos> all = new ArrayList();
         all.add(this.core.above());
         all.addAll(this.torches);
         all.add(this.core);
         all.add(this.core.below());
         return all;
      }
   }

   private static final class Strike {
      final Vec3 at;
      int ticks = 30;

      Strike(Vec3 at) {
         this.at = at;
      }
   }
}
