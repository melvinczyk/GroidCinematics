package com.groid.cinematics.added.antarchy.entity.royal.attack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.util.RandomSource;

public final class RoyalAttackScheduler {
   private final Map<String, Integer> cooldowns = new HashMap();
   private final Map<RoyalAttackLane, RoyalAttackScheduler.RunningAction> active = new EnumMap(RoyalAttackLane.class);
   private final Deque<String> recent = new ArrayDeque();
   private final Map<RoyalAttackLane, Integer> locks = new EnumMap(RoyalAttackLane.class);   // GROID: a broken head's lane stays shut

   public void tick() {
      this.locks.replaceAll((lane, left) -> Math.max(0, left - 1));
      this.locks.values().removeIf(left -> left <= 0);
      this.cooldowns.replaceAll((key, value) -> Math.max(0, value - 1));
      Iterator<Map.Entry<RoyalAttackLane, RoyalAttackScheduler.RunningAction>> iterator = this.active.entrySet().iterator();

      while(iterator.hasNext()) {
         RoyalAttackScheduler.RunningAction running = (RoyalAttackScheduler.RunningAction)((Map.Entry)iterator.next()).getValue();
         ++running.elapsedTicks;
         int activeStart = running.windupTicks;
         int activeEnd = activeStart + running.activeTicks;
         if (running.elapsedTicks < activeStart) {
            running.action.onWindup(running.elapsedTicks, activeStart - running.elapsedTicks);
         }

         if (running.elapsedTicks >= activeStart && running.elapsedTicks < activeEnd) {
            running.action.onActive(running.elapsedTicks - activeStart);
         }

         if (running.elapsedTicks >= running.totalTicks()) {
            iterator.remove();
            running.action.onComplete();
         }
      }

   }

   public boolean ready(String id, RoyalAttackLane lane) {
      return this.cooldowns.getOrDefault(id, 0) <= 0 && !this.active.containsKey(lane) && !this.locks.containsKey(lane);
   }

   public boolean laneBusy(RoyalAttackLane lane) {
      return this.active.containsKey(lane);
   }

   public boolean start(String id, RoyalAttackLane lane, int cooldownTicks, int activeTicks) {
      return this.start(id, lane, cooldownTicks, 0, activeTicks, 0, new RoyalAttackScheduler.Action() {
      });
   }

   public boolean start(String id, RoyalAttackLane lane, int cooldownTicks, int windupTicks, int activeTicks, int recoveryTicks, RoyalAttackScheduler.Action action) {
      if (!this.ready(id, lane)) {
         return false;
      } else {
         this.cooldowns.put(id, Math.max(1, cooldownTicks));
         this.active.put(lane, new RoyalAttackScheduler.RunningAction(action, windupTicks, activeTicks, recoveryTicks));
         action.onStart();
         this.recent.remove(id);
         this.recent.addFirst(id);

         while(this.recent.size() > 8) {
            this.recent.removeLast();
         }

         return true;
      }
   }

   public int repetitionPenalty(String id) {
      int penalty = 0;

      for(String previous : this.recent) {
         if (previous.equals(id)) {
            penalty += 3;
         }
      }

      return penalty;
   }

   public String chooseWeighted(String[] ids, ToIntFunction<String> weightFunction, RandomSource random) {
      int total = 0;
      int[] weights = new int[ids.length];

      for(int i = 0; i < ids.length; ++i) {
         int baseWeight = weightFunction.applyAsInt(ids[i]);
         weights[i] = baseWeight > 0 ? Math.max(1, baseWeight - this.repetitionPenalty(ids[i])) : 0;
         total += weights[i];
      }

      if (total <= 0) {
         return null;
      } else {
         int roll = random.nextInt(total);

         for(int i = 0; i < ids.length; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               return ids[i];
            }
         }

         return null;
      }
   }

   public int cooldown(String id) {
      return this.cooldowns.getOrDefault(id, 0);
   }

   public void resetCooldown(String id) {
      this.cooldowns.remove(id);
   }

   /** Shuts a lane for {@code ticks}: nothing new starts on it (a running action is not stopped, see {@link #cancel}). */
   public void lock(RoyalAttackLane lane, int ticks) {
      this.locks.merge(lane, ticks, Math::max);
   }

   public void cancel(RoyalAttackLane lane) {
      this.active.remove(lane);
   }

   public interface Action {
      default void onStart() {
      }

      default void onWindup(int elapsedTicks, int remainingTicks) {
      }

      default void onActive(int elapsedTicks) {
      }

      default void onComplete() {
      }
   }

   private static final class RunningAction {
      private final RoyalAttackScheduler.Action action;
      private final int windupTicks;
      private final int activeTicks;
      private final int recoveryTicks;
      private int elapsedTicks;

      private RunningAction(RoyalAttackScheduler.Action action, int windupTicks, int activeTicks, int recoveryTicks) {
         this.action = action;
         this.windupTicks = Math.max(0, windupTicks);
         this.activeTicks = Math.max(1, activeTicks);
         this.recoveryTicks = Math.max(0, recoveryTicks);
      }

      private int totalTicks() {
         return this.windupTicks + this.activeTicks + this.recoveryTicks;
      }
   }
}
