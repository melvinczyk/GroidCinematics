// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonBlockBreaking {
   public static final TagKey<Block> BREAKABLE = TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "paimon_breakable"));

   private PaimonBlockBreaking() {
   }

   @SubscribeEvent
   public static void touch(LivingEvent.LivingTickEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof PaimonEntity boss) {
         box(boss, boss.getBoundingBox().inflate(0.025D));
      }

   }

   public static void sweep(PaimonEntity boss, Vec3 movement) {
      if (active(boss)) {
         AABB body = boss.getBoundingBox().inflate(0.025D);
         if (movement.lengthSqr() > 4096.0D) {
            box(boss, body.move(movement));
         } else {
            Vec3 from = body.getCenter();
            Vec3 to = from.add(movement);
            double hx = body.getXsize() * 0.5D;
            double hy = body.getYsize() * 0.5D;
            double hz = body.getZsize() * 0.5D;
            scan(boss, body.minmax(body.move(movement)), (p) -> CombatMath.segmentBox(from.x, from.y, from.z, to.x, to.y, to.z, (double)p.getX() - hx, (double)p.getY() - hy, (double)p.getZ() - hz, (double)p.getX() + 1.0D + hx, (double)p.getY() + 1.0D + hy, (double)p.getZ() + 1.0D + hz, 0.0D));
         }
      }
   }

   public static void box(PaimonEntity boss, AABB bounds) {
      scan(boss, bounds, (p) -> true);
   }

   public static void capsule(PaimonEntity boss, Vec3 from, Vec3 to, double radius) {
      if (active(boss) && !(radius <= 0.0D)) {
         int sections = Math.max(1, (int)Math.ceil(from.distanceTo(to) / 4.0D));

         for(int i = 0; i < sections; ++i) {
            Vec3 a = from.lerp(to, (double)i / (double)sections);
            Vec3 b = from.lerp(to, ((double)i + 1.0D) / (double)sections);
            scan(boss, (new AABB(a, b)).inflate(radius), (p) -> CombatMath.segmentBox(a.x, a.y, a.z, b.x, b.y, b.z, (double)p.getX(), (double)p.getY(), (double)p.getZ(), (double)p.getX() + 1.0D, (double)p.getY() + 1.0D, (double)p.getZ() + 1.0D, radius));
         }

      }
   }

   public static void burst(PaimonEntity boss, Vec3 center, double radius) {
      burst(boss, center, radius, (new AABB(center, center)).inflate(radius));
   }

   public static void burst(PaimonEntity boss, Vec3 center, double radius, AABB bounds) {
      scan(boss, bounds, (p) -> {
         double x = Mth.clamp(center.x, (double)p.getX(), (double)p.getX() + 1.0D);
         double y = Mth.clamp(center.y, (double)p.getY(), (double)p.getY() + 1.0D);
         double z = Mth.clamp(center.z, (double)p.getZ(), (double)p.getZ() + 1.0D);
         return center.distanceToSqr(x, y, z) <= radius * radius;
      });
   }

   public static void arc(PaimonEntity boss, Vec3 center, Vec3 direction, double radius, double halfAngle) {
      Vec3 forward = PaimonHitboxes.flat(direction);
      AABB bounds = new AABB(center.x - radius, center.y + 0.35D, center.z - radius, center.x + radius, center.y + 2.4D, center.z + radius);
      scan(boss, bounds, (p) -> PaimonBreakGeometry.sectorBox(center.x, center.z, forward.x, forward.z, radius, halfAngle, (double)p.getX(), (double)p.getZ(), (double)p.getX() + 1.0D, (double)p.getZ() + 1.0D));
   }

   public static void ring(PaimonEntity boss, Vec3 center, double radius, double width) {
      ring(boss, center, radius, width, center.y - 1.0D, center.y + 2.5D);
   }

   public static void ring(PaimonEntity boss, Vec3 center, double radius, double width, double minY, double maxY) {
      double outer = radius + width;
      double inner = Math.max(0.0D, radius - width);
      AABB bounds = new AABB(center.x - outer, minY, center.z - outer, center.x + outer, maxY, center.z + outer);
      scan(boss, bounds, (p) -> PaimonBreakGeometry.ringBox(center.x, center.z, inner, outer, (double)p.getX(), (double)p.getZ(), (double)p.getX() + 1.0D, (double)p.getZ() + 1.0D));
   }

   public static void cylinder(PaimonEntity boss, Vec3 center, double radius, double minY, double maxY) {
      ring(boss, center, 0.0D, radius, minY, maxY);
   }

   public static void wall(PaimonEntity boss, Vec3 a, Vec3 b, double width, double minY, double maxY) {
      AABB bounds = new AABB(Math.min(a.x, b.x) - width, minY, Math.min(a.z, b.z) - width, Math.max(a.x, b.x) + width, maxY, Math.max(a.z, b.z) + width);
      scan(boss, bounds, (p) -> CombatMath.segmentBox(a.x, 0.0D, a.z, b.x, 0.0D, b.z, (double)p.getX(), 0.0D, (double)p.getZ(), (double)p.getX() + 1.0D, 0.0D, (double)p.getZ() + 1.0D, width));
   }

   public static void prison(PaimonEntity boss, Vec3 center, double radius, double base, double segment, int gap) {
      double outer = radius + 0.62D;
      scan(boss, new AABB(center.x - outer, center.y, center.z - outer, center.x + outer, center.y + 4.1D, center.z + outer), (p) -> {
         if (!PaimonBreakGeometry.ringBox(center.x, center.z, radius - 0.62D, outer, (double)p.getX(), (double)p.getZ(), (double)p.getX() + 1.0D, (double)p.getZ() + 1.0D)) {
            return false;
         } else {
            double angle = Math.atan2((double)p.getZ() + 0.5D - center.z, (double)p.getX() + 0.5D - center.x) - base;
            int index = Math.floorMod((int)Math.floor((angle + (Math.PI * 2D) + segment * 0.5D) / segment), 12);
            return index != gap && index != (gap + 6) % 12;
         }
      });
   }

   private static boolean active(PaimonEntity boss) {
      return !boss.level().isClientSide && boss.isAlive() && boss.state().fighting();
   }

   private static void scan(PaimonEntity boss, AABB bounds, Predicate<BlockPos> shape) {
      if (active(boss)) {
         Level lvl = boss.level();
         if (lvl instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)lvl;
            if (ForgeEventFactory.getMobGriefingEvent(level, boss)) {
               int minY = Math.max(level.getMinBuildHeight(), Mth.floor(bounds.minY));
               int maxY = Math.min(level.getMaxBuildHeight() - 1, Mth.ceil(bounds.maxY) - 1);
               BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

               for(int x = Mth.floor(bounds.minX); x < Mth.ceil(bounds.maxX); ++x) {
                  for(int z = Mth.floor(bounds.minZ); z < Mth.ceil(bounds.maxZ); ++z) {
                     pos.set(x, minY, z);
                     if (level.hasChunkAt(pos)) {
                        for(int y = minY; y <= maxY; ++y) {
                           pos.set(x, y, z);
                           BlockState state = level.getBlockState(pos);
                           if (state.is(BREAKABLE) && shape.test(pos) && state.canEntityDestroy(level, pos, boss) && ForgeEventFactory.onEntityDestroyBlock(boss, pos, state)) {
                              level.destroyBlock(pos.immutable(), false, boss);
                           }
                        }
                     }
                  }
               }

               return;
            }
         }
      }

   }
}
