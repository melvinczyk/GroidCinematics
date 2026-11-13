package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.entity.boss.NaeusEntity;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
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
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;

public class GraveyardDomain extends Domain {
   private static final double GRAVE_RADIUS = 12.0D;
   private static final int GRAVES = 6;
   private static final int RAISE_INTERVAL = 110;
   private static final double DRINK_RANGE = 6.0D;
   private static final float DRINK_SHARE = 0.004F;
   private final List<GraveyardDomain.Grave> graves = new ArrayList();
   private int raiseCooldown = 140;
   private int next;
   private int age;

   public GraveyardDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(3.5D, 20.5D)) {
         double r = MonumentLayout.horizontalDistance(this.center, Vec3.atCenterOf(pos));
         long h = (long)pos.getX() * 3129871L ^ (long)pos.getZ() * 116129781L;
         h = h * h * 42317861L + h * 11L;
         if (r >= 17.0D && r < 18.0D || (h >> 16 & 15L) < 4L) {
            changes.add(new Domain.Change(pos, Blocks.SOUL_SOIL.defaultBlockState()));
         }
      }

      for(BlockPos pos : this.ring(0.0D, 2.5D)) {
         changes.add(new Domain.Change(pos, Blocks.SOUL_SOIL.defaultBlockState()));
      }

   }

   protected ParticleOptions waveParticle() {
      return ParticleTypes.SOUL;
   }

   protected void rise(LegendBoss boss) {
      for(int i = 0; i < 6; ++i) {
         BlockPos floor = this.floorAt((double)i * 360.0D / 6.0D + 30.0D, 12.0D);
         GraveyardDomain.Grave grave = new GraveyardDomain.Grave(floor.above());
         float face = MonumentLayout.yawToward(this.center, Vec3.atCenterOf(grave.skull()));
         this.weakPoint(grave.stone, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState());
         this.weakPoint(grave.skull(), (BlockState)Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, RotationSegment.convertToSegment(face)));
         this.graves.add(grave);
         this.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, (double)grave.stone.getX() + 0.5D, (double)grave.stone.getY() + 0.2D, (double)grave.stone.getZ() + 0.5D, 12, 0.3D, 0.1D, 0.3D, 0.03D);
      }

      this.level.playSound((Player)null, this.center, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 3.0F, 0.5F);
   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      ++this.age;
      List<GraveyardDomain.Grave> standing = new ArrayList();

      for(GraveyardDomain.Grave grave : this.graves) {
         if (grave.standing) {
            if (this.level.getBlockState(grave.stone).is(Blocks.MOSSY_STONE_BRICK_WALL) && this.level.getBlockState(grave.skull()).is(Blocks.SKELETON_SKULL)) {
               standing.add(grave);
               if (this.age % 15 == 0) {
                  this.level.sendParticles(ParticleTypes.SOUL, (double)grave.skull().getX() + 0.5D, (double)grave.skull().getY() + 0.6D, (double)grave.skull().getZ() + 0.5D, 1, 0.15D, 0.1D, 0.15D, 0.01D);
               }
            } else {
               this.smash(grave);
            }
         }
      }

      if (!standing.isEmpty()) {
         if (!fighters.isEmpty() && --this.raiseCooldown <= 0 && boss instanceof NaeusEntity) {
            NaeusEntity naeus = (NaeusEntity)boss;
            this.raiseCooldown = 110;
            GraveyardDomain.Grave grave = (GraveyardDomain.Grave)standing.get(this.next++ % standing.size());
            Vec3 at = Vec3.atBottomCenterOf(grave.stone).add(Vec3.atCenterOf(this.center).subtract(Vec3.atCenterOf(grave.stone)).normalize().scale(1.5D));
            if (naeus.raiseFromGrave(this.level, at)) {
               this.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.2D, at.z, 10, 0.3D, 0.1D, 0.3D, 0.03D);
            }
         }

         if (this.age % 20 == 0) {
            for(GraveyardDomain.Grave grave : standing) {
               Vec3 skull = Vec3.atCenterOf(grave.skull());
               if (boss.position().distanceToSqr(skull) <= 36.0D) {
                  boss.heal(boss.getMaxHealth() * 0.004F);
                  this.line(ParticleTypes.SOUL, skull, boss.position().add(0.0D, 1.2D, 0.0D), 0.6D);
                  break;
               }
            }
         }

      }
   }

   private void smash(GraveyardDomain.Grave grave) {
      grave.standing = false;
      this.restore(List.of(grave.skull(), grave.stone));
      Vec3 at = Vec3.atCenterOf(grave.stone);
      this.level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5D, at.z, 16, 0.3D, 0.4D, 0.3D, 0.05D);
      this.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 10, 0.3D, 0.3D, 0.3D, 0.03D);
      this.level.playSound((Player)null, grave.stone, SoundEvents.SKELETON_DEATH, SoundSource.HOSTILE, 1.5F, 0.5F);
      long left = this.graves.stream().filter((g) -> g.standing).count();
      if (left > 0L) {
         this.tell("naeus.grave", ChatFormatting.DARK_PURPLE, new Object[]{left});
      } else {
         this.tell("naeus.broken", ChatFormatting.DARK_PURPLE, new Object[0]);
      }

   }

   private static final class Grave {
      final BlockPos stone;
      boolean standing = true;

      Grave(BlockPos stone) {
         this.stone = stone;
      }

      BlockPos skull() {
         return this.stone.above();
      }
   }
}
