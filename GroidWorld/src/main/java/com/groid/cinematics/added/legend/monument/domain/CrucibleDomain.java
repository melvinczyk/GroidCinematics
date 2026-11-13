package com.groid.cinematics.added.legend.monument.domain;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.event.Scorch;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import com.groid.cinematics.added.legend.LbBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CrucibleDomain extends Domain {
   private static final int LAVA_SCORCH = 60;
   public static final Block VENT_STONE = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
   public static final Block VENT_TOP = Blocks.MAGMA_BLOCK;
   private static final double VENT_RADIUS = 12.0D;
   private static final int VENTS = 4;
   private static final int SURGE_INTERVAL = 120;
   private static final double SURGE_SPEED = 1.25D;
   private static final double SURGE_LENGTH = 26.0D;
   private static final int SURGE_LAVA_TICKS = 70;
   private static final float SURGE_DAMAGE = 7.0F;
   private static final double DRINK_RANGE = 6.0D;
   private static final float DRINK_SHARE = 0.004F;
   private final List<CrucibleDomain.Vent> vents = new ArrayList();
   private final List<CrucibleDomain.Surge> surges = new ArrayList();
   private final Map<BlockPos, CrucibleDomain.Lava> lava = new HashMap();
   private int surgeCooldown = 100;
   private int next;
   private int age;

   public CrucibleDomain(MonumentTrial trial) {
      super(trial);
   }

   protected void layout(List<Domain.Change> changes) {
      for(BlockPos pos : this.ring(0.0D, 20.5D)) {
         double r = MonumentLayout.horizontalDistance(this.center, Vec3.atCenterOf(pos));
         double angle = Math.toDegrees(Math.atan2((double)(pos.getZ() - this.center.getZ()), (double)(pos.getX() - this.center.getX())));
         long h = (long)pos.getX() * 3129871L ^ (long)pos.getZ() * 116129781L;
         h = h * h * 42317861L + h * 11L;
         int noise = (int)(h >> 16 & 15L);
         double wander = Mth.wrapDegrees(angle * 6.0D + r * 22.0D);
         BlockState state;
         if (Math.abs(wander) < 12.0D && r > 3.0D && noise < 12) {
            state = Blocks.MAGMA_BLOCK.defaultBlockState();
         } else if (noise < 6) {
            state = Blocks.BLACKSTONE.defaultBlockState();
         } else if (noise < 11) {
            state = Blocks.SMOOTH_BASALT.defaultBlockState();
         } else {
            state = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
         }

         changes.add(new Domain.Change(pos, state));
      }

   }

   protected ParticleOptions waveParticle() {
      return ParticleTypes.FLAME;
   }

   protected void rise(LegendBoss boss) {
      for(int i = 0; i < 4; ++i) {
         BlockPos floor = this.floorAt((double)i * 360.0D / 4.0D + 45.0D, 12.0D);
         CrucibleDomain.Vent vent = new CrucibleDomain.Vent(floor.above());
         this.weakPoint(vent.stone, VENT_STONE.defaultBlockState());
         this.weakPoint(vent.top(), VENT_TOP.defaultBlockState());
         this.vents.add(vent);
         this.level.sendParticles(ParticleTypes.LAVA, (double)vent.top().getX() + 0.5D, (double)vent.top().getY() + 1.0D, (double)vent.top().getZ() + 0.5D, 12, 0.3D, 0.2D, 0.3D, 0.0D);
      }

      this.level.playSound((Player)null, this.center, SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 3.0F, 0.5F);
   }

   public void tick(LegendBoss boss, List<ServerPlayer> fighters) {
      ++this.age;
      this.tickLava();
      this.tickSurges(boss, fighters);
      List<CrucibleDomain.Vent> standing = new ArrayList();

      for(CrucibleDomain.Vent vent : this.vents) {
         if (vent.standing) {
            if (this.level.getBlockState(vent.stone).is(VENT_STONE) && this.level.getBlockState(vent.top()).is(VENT_TOP)) {
               standing.add(vent);
               if (this.age % 8 == 0) {
                  this.level.sendParticles(ParticleTypes.LAVA, (double)vent.top().getX() + 0.5D, (double)vent.top().getY() + 1.0D, (double)vent.top().getZ() + 0.5D, 1, 0.1D, 0.1D, 0.1D, 0.0D);
                  this.level.sendParticles(ParticleTypes.LARGE_SMOKE, (double)vent.top().getX() + 0.5D, (double)vent.top().getY() + 1.0D, (double)vent.top().getZ() + 0.5D, 1, 0.1D, 0.1D, 0.1D, 0.02D);
               }
            } else {
               this.smash(vent);
            }
         }
      }

      if (!standing.isEmpty()) {
         if (!fighters.isEmpty() && --this.surgeCooldown <= 0) {
            this.surgeCooldown = 120;
            CrucibleDomain.Vent vent = (CrucibleDomain.Vent)standing.get(this.next++ % standing.size());
            Vec3 from = Vec3.atBottomCenterOf(vent.stone);
            ServerPlayer aim = (ServerPlayer)fighters.stream().min(Comparator.comparingDouble((p) -> p.position().distanceToSqr(from))).orElse(null);
            if (aim != null) {
               Vec3 d = new Vec3(aim.getX() - from.x, 0.0D, aim.getZ() - from.z);
               if (d.lengthSqr() > 1.0E-4D) {
                  this.surges.add(new CrucibleDomain.Surge(from, d.normalize()));
                  this.level.playSound((Player)null, vent.stone, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.6F);
                  this.level.sendParticles(ParticleTypes.LAVA, from.x, from.y + 2.0D, from.z, 10, 0.3D, 0.3D, 0.3D, 0.0D);
               }
            }
         }

         if (this.age % 20 == 0) {
            for(CrucibleDomain.Vent vent : standing) {
               Vec3 top = Vec3.atCenterOf(vent.top());
               if (boss.position().distanceToSqr(top) <= 36.0D) {
                  boss.heal(boss.getMaxHealth() * 0.004F);
                  this.line(ParticleTypes.FLAME, top, boss.position().add(0.0D, 1.2D, 0.0D), 0.6D);
                  break;
               }
            }
         }

      }
   }

   private void tickSurges(LegendBoss boss, List<ServerPlayer> fighters) {
      Iterator<CrucibleDomain.Surge> iterator = this.surges.iterator();

      while(iterator.hasNext()) {
         CrucibleDomain.Surge surge = (CrucibleDomain.Surge)iterator.next();
         ++surge.run;
         Vec3 p = surge.from.add(surge.dir.scale(surge.run));
         if (!(surge.run > 26.0D) && !(MonumentLayout.horizontalDistance(this.center, p) > 20.0D)) {
            BlockPos floor = BlockPos.containing(p.x, (double)this.center.getY(), p.z);
            this.melt(floor);
            this.melt(floor.relative(Math.abs(surge.dir.z) > 0.5D ? Direction.EAST : Direction.SOUTH));
            this.level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.3D, p.z, 2, 0.3D, 0.1D, 0.3D, 0.0D);
            this.level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.3D, p.z, 4, 0.3D, 0.3D, 0.3D, 0.01D);

            for(ServerPlayer player : fighters) {
               if (player.position().distanceToSqr(p) < 2.6D && surge.hit.add(player)) {
                  this.hit(player, boss, 7.0F);
                  Scorch.add(player, 60);
               }
            }
         } else {
            iterator.remove();
         }
      }

   }

   private void melt(BlockPos pos) {
      if (!this.level.getBlockState(pos).isAir()) {
         CrucibleDomain.Lava old = (CrucibleDomain.Lava)this.lava.get(pos);
         BlockState under = old != null ? old.under() : this.level.getBlockState(pos);
         if (this.fixed(pos, ((Block)LbBlocks.MOLTEN_FLOOR.get()).defaultBlockState(), true)) {
            this.lava.put(pos.immutable(), new CrucibleDomain.Lava(under, this.age + 70));
         }

      }
   }

   private void tickLava() {
      Iterator<Map.Entry<BlockPos, CrucibleDomain.Lava>> iterator = this.lava.entrySet().iterator();

      while(iterator.hasNext()) {
         Map.Entry<BlockPos, CrucibleDomain.Lava> e = (Map.Entry)iterator.next();
         if (this.age >= ((CrucibleDomain.Lava)e.getValue()).until()) {
            this.fixed((BlockPos)e.getKey(), ((CrucibleDomain.Lava)e.getValue()).under(), true);
            iterator.remove();
         }
      }

   }

   private void smash(CrucibleDomain.Vent vent) {
      vent.standing = false;
      this.restore(List.of(vent.top(), vent.stone));
      Vec3 at = Vec3.atCenterOf(vent.stone);
      this.level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.5D, at.z, 16, 0.3D, 0.4D, 0.3D, 0.0D);
      this.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 10, 0.3D, 0.3D, 0.3D, 0.03D);
      this.level.playSound((Player)null, vent.stone, SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.5F, 0.6F);
      long left = this.vents.stream().filter((v) -> v.standing).count();
      if (left > 0L) {
         this.tell("blackbone.vent", ChatFormatting.GOLD, new Object[]{left});
      } else {
         this.tell("blackbone.broken", ChatFormatting.GOLD, new Object[0]);
      }

   }

   private static record Lava(BlockState under, int until) {
   }

   private static final class Surge {
      final Vec3 from;
      final Vec3 dir;
      final Set<ServerPlayer> hit = new HashSet();
      double run;

      Surge(Vec3 from, Vec3 dir) {
         this.from = from;
         this.dir = dir;
      }
   }

   private static final class Vent {
      final BlockPos stone;
      boolean standing = true;

      Vent(BlockPos stone) {
         this.stone = stone;
      }

      BlockPos top() {
         return this.stone.above();
      }
   }
}
