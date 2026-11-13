package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class CorruptedServerDomain extends Domain {
   private static final double NODE_RADIUS = 16.0D;
   private static final int[] NODE_ANGLES = new int[]{18, 162, 234, 306};
   private static final int GLITCH_WARNING = 24;
   private static final int GLITCH_OPEN = 80;
   private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 1.2F);
   private final List<CorruptedServerDomain.Node> nodes = new ArrayList();
   private final List<CorruptedServerDomain.Glitch> glitches = new ArrayList();
   private int glitchCooldown = 120;

   public CorruptedServerDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(3.5D, 20.5D)) {
         int dx = pos.getX() - this.center.getX();
         int dz = pos.getZ() - this.center.getZ();
         boolean lineX = Math.floorMod(dx, 6) == 0;
         boolean lineZ = Math.floorMod(dz, 6) == 0;
         if (lineX && lineZ) {
            changes.add(new Domain.Change(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState()));
         } else if (lineX || lineZ) {
            changes.add(new Domain.Change(pos, Blocks.OBSIDIAN.defaultBlockState()));
         }
      }

      for(BlockPos pos : this.ring(0.0D, 3.5D)) {
         changes.add(new Domain.Change(pos, Blocks.OBSIDIAN.defaultBlockState()));
      }

      changes.add(new Domain.Change(this.center, Blocks.REDSTONE_BLOCK.defaultBlockState()));
   }

   protected ParticleOptions waveParticle() {
      return RED;
   }

   protected void rise(LegendBoss boss) {
      for(int i = 0; i < NODE_ANGLES.length; ++i) {
         BlockPos floor = this.floorAt((double)NODE_ANGLES[i], 16.0D);
         CorruptedServerDomain.Node node = new CorruptedServerDomain.Node(floor.above(2), 60 + i * 25);
         this.fixed(floor.above(), Blocks.OBSIDIAN.defaultBlockState(), false);
         this.weakPoint(node.core, Blocks.REDSTONE_BLOCK.defaultBlockState());
         this.fixed(node.core.above(), Blocks.SOUL_TORCH.defaultBlockState(), false);
         this.nodes.add(node);
         this.level.sendParticles(ParticleTypes.FLAME, (double)node.core.getX() + 0.5D, (double)node.core.getY() + 0.5D, (double)node.core.getZ() + 0.5D, 20, 0.3D, 0.6D, 0.3D, 0.05D);
      }

      this.level.playSound((Player)null, this.center, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.6F);
   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      int online = 0;

      for(CorruptedServerDomain.Node node : this.nodes) {
         if (node.online) {
            if (!this.level.getBlockState(node.core).is(Blocks.REDSTONE_BLOCK)) {
               this.takeOffline(node);
            } else {
               ++online;
               if (!fighters.isEmpty() && --node.cooldown <= 0) {
                  node.cooldown = 90 + this.random.nextInt(40);
                  this.fire(node, boss, (ServerPlayer)fighters.get(this.random.nextInt(fighters.size())));
               }
            }
         }
      }

      this.tickGlitches();
      if (online != 0 && !fighters.isEmpty()) {
         if (--this.glitchCooldown <= 0) {
            this.glitchCooldown = 140 - online * 15;
            this.glitchUnder((ServerPlayer)fighters.get(this.random.nextInt(fighters.size())));
         }

      }
   }

   private void fire(CorruptedServerDomain.Node node, LegendBoss boss, ServerPlayer target) {
      Vec3 from = Vec3.atCenterOf(node.core).add(0.0D, 1.2D, 0.0D);
      Vec3 to = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
      Vec3 d = to.subtract(from);
      SmallFireball shot = new SmallFireball(this.level, from.x, from.y, from.z, d.x, d.y, d.z);
      shot.setOwner(boss);
      this.level.addFreshEntity(shot);
      this.level.sendParticles(RED, from.x, from.y, from.z, 8, 0.2D, 0.2D, 0.2D, 0.0D);
      this.level.playSound((Player)null, node.core, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 0.7F);
   }

   private void glitchUnder(ServerPlayer player) {
      BlockPos feet = BlockPos.containing(player.getX(), (double)this.center.getY(), player.getZ());
      List<BlockPos> tiles = new ArrayList();

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            BlockPos tile = feet.offset(dx, 0, dz);
            if (MonumentLayout.horizontalDistance(this.center, Vec3.atCenterOf(tile)) < 19.5D) {
               tiles.add(tile);
            }
         }
      }

      if (!tiles.isEmpty()) {
         this.glitches.add(new CorruptedServerDomain.Glitch(tiles));
         this.level.playSound((Player)null, feet.above(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 1.8F);
      }

   }

   private void tickGlitches() {
      Iterator<CorruptedServerDomain.Glitch> iterator = this.glitches.iterator();

      while(iterator.hasNext()) {
         CorruptedServerDomain.Glitch glitch = (CorruptedServerDomain.Glitch)iterator.next();
         int k = glitch.age++;
         if (k < 24) {
            if (k % 6 == 0) {
               BlockState flicker = k / 6 % 2 == 0 ? Blocks.MAGENTA_STAINED_GLASS.defaultBlockState() : Blocks.CRYING_OBSIDIAN.defaultBlockState();

               for(BlockPos tile : glitch.tiles) {
                  this.fixed(tile, flicker, true);
               }
            }
         } else if (k == 24) {
            for(BlockPos tile : glitch.tiles) {
               this.fixed(tile.below(), Blocks.AIR.defaultBlockState(), true);
               this.fixed(tile, Blocks.AIR.defaultBlockState(), true);
               this.level.sendParticles(RED, (double)tile.getX() + 0.5D, (double)tile.getY() + 0.9D, (double)tile.getZ() + 0.5D, 4, 0.3D, 0.1D, 0.3D, 0.0D);
            }

            this.level.playSound((Player)null, (BlockPos)glitch.tiles.get(0), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
         } else if (k >= 104) {
            List<BlockPos> order = new ArrayList();

            for(BlockPos tile : glitch.tiles) {
               order.add(tile.below());
            }

            order.addAll(glitch.tiles);
            this.restore(order);
            iterator.remove();
         }
      }

   }

   private void takeOffline(CorruptedServerDomain.Node node) {
      node.online = false;
      this.restore(List.of(node.core.above(), node.core, node.core.below()));
      Vec3 at = Vec3.atCenterOf(node.core);
      this.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 20, 0.3D, 0.5D, 0.3D, 0.02D);
      this.level.sendParticles(RED, at.x, at.y, at.z, 30, 0.5D, 0.5D, 0.5D, 0.0D);
      this.level.playSound((Player)null, node.core, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0F, 0.6F);
      long left = this.nodes.stream().filter((n) -> n.online).count();
      if (left > 0L) {
         this.tell("entity_303.node", ChatFormatting.RED, new Object[]{left});
      } else {
         this.tell("entity_303.broken", ChatFormatting.RED, new Object[0]);
      }

   }

   public void end() {
      for(CorruptedServerDomain.Glitch glitch : this.glitches) {
         List<BlockPos> order = new ArrayList();

         for(BlockPos tile : glitch.tiles) {
            order.add(tile.below());
         }

         order.addAll(glitch.tiles);
         this.restore(order);
      }

      this.glitches.clear();
      super.end();
   }

   private static final class Glitch {
      final List<BlockPos> tiles;
      int age;

      Glitch(List<BlockPos> tiles) {
         this.tiles = tiles;
      }
   }

   private static final class Node {
      final BlockPos core;
      boolean online = true;
      int cooldown;

      Node(BlockPos core, int cooldown) {
         this.core = core;
         this.cooldown = cooldown;
      }
   }
}
