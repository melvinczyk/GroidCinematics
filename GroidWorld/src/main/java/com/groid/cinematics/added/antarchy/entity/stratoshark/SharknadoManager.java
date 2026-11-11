package com.groid.cinematics.added.antarchy.entity.stratoshark;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class SharknadoManager {
   public static final double[] TIER_RADII = new double[]{2.5D, 5.0D, 8.0D};
   public static final double[] TIER_HEIGHT_OFFSETS = new double[]{8.0D, 5.0D, 1.5D};
   public static final int[] TIER_MAX_SLOTS = new int[]{2, 4, 6};
   public static final double[] TIER_ROTATION_SPEEDS = new double[]{0.06D, 0.045D, 0.03D};
   private static final int MIN_SHARKS_TO_FORM = 3;
   private static final double FORM_SEARCH_RADIUS = 20.0D;
   private static final double FORM_SEARCH_RADIUS_SQR = 400.0D;
   private static final int MIN_SHARKS_TO_PERSIST = 2;
   private static final int ATTACK_COOLDOWN_MIN = 80;
   private static final int ATTACK_COOLDOWN_MAX = 160;
   private static final float VOLLEY_CHANCE = 0.15F;
   private static final double DRIFT_SPEED = 0.06D;
   private static final double MAX_DRIFT_DIST = 10.0D;
   private static final WeakHashMap<ServerLevel, SharknadoManager> INSTANCES = new WeakHashMap();
   private final Map<UUID, SharknadoManager.SharknadoEntry> tornadoes = new HashMap();
   private final Map<UUID, UUID> sharkToTornado = new HashMap();
   private long lastCleanupGameTime = Long.MIN_VALUE;

   private SharknadoManager() {
   }

   public static SharknadoManager get(ServerLevel level) {
      return (SharknadoManager)INSTANCES.computeIfAbsent(level, (l) -> new SharknadoManager());
   }

   public boolean tryFormOrJoin(StratosharkEntity shark, ServerLevel level) {
      if (this.tryJoinExisting(shark)) {
         return true;
      } else {
         List<StratosharkEntity> soloNearby = this.getSoloSharksNear(shark, level);
         if (soloNearby.size() + 1 < 3) {
            return false;
         } else {
            UUID myUuid = shark.getUUID();

            for(StratosharkEntity other : soloNearby) {
               if (other.getUUID().compareTo(myUuid) < 0) {
                  return false;
               }
            }

            List<StratosharkEntity> all = new ArrayList();
            all.add(shark);
            all.addAll(soloNearby);
            this.formTornado(all, level);
            return true;
         }
      }
   }

   private void formTornado(List<StratosharkEntity> sharks, ServerLevel level) {
      UUID id = UUID.randomUUID();
      SharknadoManager.SharknadoEntry entry = new SharknadoManager.SharknadoEntry(id);
      int idx = 0;

      label22:
      for(int tier = 2; tier >= 0; --tier) {
         for(int slot = 0; slot < TIER_MAX_SLOTS[tier]; ++slot) {
            if (idx >= sharks.size()) {
               break label22;
            }

            StratosharkEntity s = (StratosharkEntity)sharks.get(idx++);
            entry.add(s, tier, slot);
            this.sharkToTornado.put(s.getUUID(), id);
            s.onJoinSharknado(id, tier, slot);
         }
      }

      entry.updateCentroid();
      entry.initializeFormation(level);
      entry.state = SharknadoManager.TornadoState.ACTIVE;
      entry.attackCooldown = 80 + level.getRandom().nextInt(80);
      this.tornadoes.put(id, entry);
   }

   private boolean tryJoinExisting(StratosharkEntity shark) {
      UUID bestId = null;
      double bestDistSqr = 400.0D;

      for(Map.Entry<UUID, SharknadoManager.SharknadoEntry> e : this.tornadoes.entrySet()) {
         SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)e.getValue();
         if (entry.state != SharknadoManager.TornadoState.DISPERSING && entry.hasOpenSlot()) {
            Vec3 c = entry.centroid;
            if (c != null) {
               double dx = shark.getX() - c.x;
               double dz = shark.getZ() - c.z;
               double dSqr = dx * dx + dz * dz;
               if (dSqr < bestDistSqr) {
                  bestDistSqr = dSqr;
                  bestId = (UUID)e.getKey();
               }
            }
         }
      }

      if (bestId == null) {
         return false;
      } else {
         SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.get(bestId);
         int[] openSlot = entry.getNextOpenSlot();
         if (openSlot == null) {
            return false;
         } else {
            entry.add(shark, openSlot[0], openSlot[1]);
            this.sharkToTornado.put(shark.getUUID(), bestId);
            shark.onJoinSharknado(bestId, openSlot[0], openSlot[1]);
            entry.updateCentroid();
            entry.syncOrbitCenter();
            return true;
         }
      }
   }

   public void tickSharknado(UUID sharknadoId, ServerLevel level) {
      SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.get(sharknadoId);
      if (entry != null) {
         long now = level.getGameTime();
         if (entry.lastTickedGameTime != now) {
            entry.lastTickedGameTime = now;
            this.cleanup(level);
            entry.updateCentroid();
            if (entry.centroid != null) {
               entry.updateOrbitCenter();
               entry.advanceRotation();
               tickFunnel(entry, level);
               Player nearestPlayer = level.getNearestPlayer(entry.getOrbitCenter().x, entry.getOrbitCenter().y, entry.getOrbitCenter().z, 48.0D, false);
               entry.driftOffset = entry.driftOffset.scale(0.92D);
               if (nearestPlayer != null) {
                  Vec3 toPlayer = nearestPlayer.position().subtract(entry.getOrbitCenter());
                  double len = toPlayer.length();
                  if (len > 0.001D) {
                     entry.driftOffset = entry.driftOffset.add(toPlayer.scale(0.06D / len));
                     double driftLen = entry.driftOffset.length();
                     if (driftLen > 10.0D) {
                        entry.driftOffset = entry.driftOffset.scale(10.0D / driftLen);
                     }
                  }
               }

               if (entry.getAliveCount() < 2) {
                  this.disperseTornado(sharknadoId);
               } else if (entry.state == SharknadoManager.TornadoState.ACTIVE) {
                  if (--entry.attackCooldown <= 0) {
                     this.triggerAttack(entry, level);
                     entry.attackCooldown = 80 + level.getRandom().nextInt(80);
                  }

               }
            }
         }
      }
   }

   /**
    * GROID: the sharknado's body (docs/ANTARCHY_OVERHAUL.md, the Stratoshark): a funnel model stands on the ground under the orbit and follows it;
    * whatever stands in its foot (three blocks) is lifted and turned, a little hurt each second.
    */
   private static void tickFunnel(SharknadoManager.SharknadoEntry entry, ServerLevel level) {
      Vec3 c = entry.getOrbitCenter();
      if (c == null) return;
      int groundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(c.x), (int)Math.floor(c.z));
      Vec3 foot = new Vec3(c.x, Math.min(c.y, groundY), c.z);
      if (entry.funnel == null || entry.funnel.isRemoved()) {
         entry.funnel = com.groid.cinematics.added.antarchy.fx.AntarchyProp.spawn(level, "stratoshark_funnel", foot, 0.0F, 0.0F, 1.6F, 100000, null).play("~whirl").seeThrough().fade(20);
      }
      entry.funnel.setPos(foot.x, foot.y, foot.z);
      entry.funnel.life(entry.funnel.tickCount + 40);
      for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(foot, foot).inflate(3.0D, 0.0D, 3.0D).expandTowards(0.0D, 6.0D, 0.0D), e -> !(e instanceof StratosharkEntity) && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
         Vec3 d = v.position().subtract(foot).multiply(1.0D, 0.0D, 1.0D);
         Vec3 swirl = d.lengthSqr() > 1.0E-4D ? new Vec3(-d.z, 0.0D, d.x).normalize().scale(0.18D).subtract(d.normalize().scale(0.05D)) : Vec3.ZERO;
         v.setDeltaMovement(v.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D).add(swirl.x, v.getDeltaMovement().y < 0.4D ? 0.14D : 0.0D, swirl.z));
         v.hurtMarked = true;
         v.fallDistance = 0.0F;
         if (level.getGameTime() % 20L == 0L) v.hurt(level.damageSources().generic(), 1.5F);
      }
   }

   private void triggerAttack(SharknadoManager.SharknadoEntry entry, ServerLevel level) {
      Vec3 orbitCenter = entry.getOrbitCenter();
      if (orbitCenter != null) {
         Player target = level.getNearestPlayer(orbitCenter.x, orbitCenter.y, orbitCenter.z, 48.0D, false);
         if (target != null) {
            boolean volley = level.getRandom().nextFloat() < 0.15F;
            if (volley) {
               int launched = 0;

               for(SharknadoManager.SharkSlot s : entry.slots) {
                  if (s.tier == 2 && s.shark.isAlive() && s.shark.isOrbiting()) {
                     s.shark.launchFromSharknado(target);
                     ++launched;
                     if (launched >= 2) {
                        break;
                     }
                  }
               }
            } else {
               SharknadoManager.SharkSlot best = null;
               double bestDist = Double.MAX_VALUE;

               for(SharknadoManager.SharkSlot s : entry.slots) {
                  if (s.tier == 2 && s.shark.isAlive() && s.shark.isOrbiting()) {
                     double d = s.shark.distanceToSqr(target);
                     if (d < bestDist) {
                        bestDist = d;
                        best = s;
                     }
                  }
               }

               if (best == null) {
                  for(SharknadoManager.SharkSlot s : entry.slots) {
                     if (s.shark.isAlive() && s.shark.isOrbiting()) {
                        double d = s.shark.distanceToSqr(target);
                        if (d < bestDist) {
                           bestDist = d;
                           best = s;
                        }
                     }
                  }
               }

               if (best != null) {
                  best.shark.launchFromSharknado(target);
               }
            }

         }
      }
   }

   public void disperseTornado(UUID sharknadoId) {
      SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.remove(sharknadoId);
      if (entry != null) {
         entry.state = SharknadoManager.TornadoState.DISPERSING;
         if (entry.funnel != null && !entry.funnel.isRemoved()) entry.funnel.life(entry.funnel.tickCount + 20);

         for(SharknadoManager.SharkSlot s : entry.slots) {
            this.sharkToTornado.remove(s.shark.getUUID());
            if (s.shark.isAlive()) {
               s.shark.onLeaveSharknado();
            }
         }

      }
   }

   public void unregisterShark(StratosharkEntity shark) {
      UUID tornadoId = (UUID)this.sharkToTornado.remove(shark.getUUID());
      if (tornadoId != null) {
         SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.get(tornadoId);
         if (entry != null) {
            entry.removeShark(shark);
            if (entry.getAliveCount() < 2) {
               this.disperseTornado(tornadoId);
            }

         }
      }
   }

   public void cleanup(ServerLevel level) {
      long now = level.getGameTime();
      if (this.lastCleanupGameTime != now && now % 200L == 0L) {
         this.lastCleanupGameTime = now;
         Iterator<Map.Entry<UUID, SharknadoManager.SharknadoEntry>> iter = this.tornadoes.entrySet().iterator();

         while(iter.hasNext()) {
            Map.Entry<UUID, SharknadoManager.SharknadoEntry> e = (Map.Entry)iter.next();
            SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)e.getValue();
            Iterator<SharknadoManager.SharkSlot> slotIter = entry.slots.iterator();

            while(slotIter.hasNext()) {
               SharknadoManager.SharkSlot s = (SharknadoManager.SharkSlot)slotIter.next();
               if (!s.shark.isAlive()) {
                  this.sharkToTornado.remove(s.shark.getUUID());
                  slotIter.remove();
               }
            }

            if (entry.getAliveCount() < 2) {
               for(SharknadoManager.SharkSlot s : entry.slots) {
                  this.sharkToTornado.remove(s.shark.getUUID());
                  if (s.shark.isAlive()) {
                     s.shark.onLeaveSharknado();
                  }
               }

               iter.remove();
            }
         }

      }
   }

   public @Nullable Vec3 getOrbitTarget(UUID sharknadoId, int tier, int slot) {
      SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.get(sharknadoId);
      if (entry != null && entry.getOrbitCenter() != null) {
         Vec3 center = entry.getOrbitCenter().add(entry.driftOffset);
         double baseAngle = (Math.PI * 2D) * (double)slot / (double)TIER_MAX_SLOTS[tier];
         double currentAngle = baseAngle + entry.rotationPhases[tier];
         double x = center.x + Math.cos(currentAngle) * TIER_RADII[tier];
         double z = center.z + Math.sin(currentAngle) * TIER_RADII[tier];
         double y = center.y + TIER_HEIGHT_OFFSETS[tier];
         return new Vec3(x, y, z);
      } else {
         return null;
      }
   }

   public @Nullable Vec3 getCentroid(UUID sharknadoId) {
      SharknadoManager.SharknadoEntry entry = (SharknadoManager.SharknadoEntry)this.tornadoes.get(sharknadoId);
      return entry == null ? null : entry.getOrbitCenter();
   }

   public boolean isInSharknado(UUID sharkUuid) {
      return this.sharkToTornado.containsKey(sharkUuid);
   }

   private List<StratosharkEntity> getSoloSharksNear(StratosharkEntity seeker, ServerLevel level) {
      List<StratosharkEntity> result = new ArrayList();

      for(StratosharkEntity other : level.getEntitiesOfClass(StratosharkEntity.class, seeker.getBoundingBox().inflate(20.0D))) {
         if (other != seeker && !this.sharkToTornado.containsKey(other.getUUID())) {
            double dx = other.getX() - seeker.getX();
            double dz = other.getZ() - seeker.getZ();
            if (dx * dx + dz * dz <= 400.0D) {
               result.add(other);
            }
         }
      }

      return result;
   }

   private static final class SharkSlot {
      final StratosharkEntity shark;
      final int tier;
      final int slot;

      SharkSlot(StratosharkEntity shark, int tier, int slot) {
         this.shark = shark;
         this.tier = tier;
         this.slot = slot;
      }
   }

   private static final class SharknadoEntry {
      final UUID id;
      final List<SharknadoManager.SharkSlot> slots = new ArrayList();
      @Nullable Vec3 centroid;
      @Nullable Vec3 orbitCenter;
      Vec3 driftOffset = Vec3.ZERO;
      final double[] rotationPhases = new double[SharknadoManager.TIER_ROTATION_SPEEDS.length];
      SharknadoManager.TornadoState state = SharknadoManager.TornadoState.FORMING;
      int attackCooldown;
      long lastTickedGameTime = -1L;
      @Nullable com.groid.cinematics.added.antarchy.fx.AntarchyProp funnel;     // GROID: the funnel (stratoshark_funnel)

      SharknadoEntry(UUID id) {
         this.id = id;
      }

      void add(StratosharkEntity shark, int tier, int slot) {
         this.slots.add(new SharknadoManager.SharkSlot(shark, tier, slot));
      }

      void removeShark(StratosharkEntity shark) {
         this.slots.removeIf((s) -> s.shark == shark);
      }

      void updateCentroid() {
         double x = 0.0D;
         double y = 0.0D;
         double z = 0.0D;
         int count = 0;

         for(SharknadoManager.SharkSlot s : this.slots) {
            if (s.shark.isAlive()) {
               x += s.shark.getX();
               y += s.shark.getY();
               z += s.shark.getZ();
               ++count;
            }
         }

         this.centroid = count > 0 ? new Vec3(x / (double)count, y / (double)count, z / (double)count) : null;
      }

      void initializeFormation(ServerLevel level) {
         this.syncOrbitCenter();

         for(int tier = 0; tier < this.rotationPhases.length; ++tier) {
            this.rotationPhases[tier] = level.getRandom().nextDouble() * (Math.PI * 2D);
         }

      }

      void syncOrbitCenter() {
         this.orbitCenter = this.centroid;
      }

      void updateOrbitCenter() {
         if (this.centroid == null) {
            this.orbitCenter = null;
         } else if (this.orbitCenter == null) {
            this.orbitCenter = this.centroid;
         } else {
            this.orbitCenter = this.orbitCenter.lerp(this.centroid, 0.2D);
         }
      }

      void advanceRotation() {
         for(int tier = 0; tier < this.rotationPhases.length; ++tier) {
            this.rotationPhases[tier] += SharknadoManager.TIER_ROTATION_SPEEDS[tier];
         }

      }

      @Nullable Vec3 getOrbitCenter() {
         return this.orbitCenter != null ? this.orbitCenter : this.centroid;
      }

      int getAliveCount() {
         int c = 0;

         for(SharknadoManager.SharkSlot s : this.slots) {
            if (s.shark.isAlive()) {
               ++c;
            }
         }

         return c;
      }

      boolean hasOpenSlot() {
         for(int tier = 2; tier >= 0; --tier) {
            int used = 0;

            for(SharknadoManager.SharkSlot s : this.slots) {
               if (s.tier == tier) {
                  ++used;
               }
            }

            if (used < SharknadoManager.TIER_MAX_SLOTS[tier]) {
               return true;
            }
         }

         return false;
      }

      @Nullable int[] getNextOpenSlot() {
         for(int tier = 2; tier >= 0; --tier) {
            Set<Integer> usedSlots = new HashSet();

            for(SharknadoManager.SharkSlot s : this.slots) {
               if (s.tier == tier) {
                  usedSlots.add(s.slot);
               }
            }

            for(int slot = 0; slot < SharknadoManager.TIER_MAX_SLOTS[tier]; ++slot) {
               if (!usedSlots.contains(slot)) {
                  return new int[]{tier, slot};
               }
            }
         }

         return null;
      }
   }

   public static enum TornadoState {
      FORMING,
      ACTIVE,
      DISPERSING;
   }
}
