package com.groid.cinematics.added.mebahel.draugr.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;

public class TickScheduler {
   private final List<TickScheduler.ScheduledTask> tasks = new ArrayList();
   private final List<TickScheduler.ScheduledTask> pendingTasks = new ArrayList();
   private boolean ticking = false;

   public void schedule(ServerLevel world, int delayTicks, Consumer<ServerLevel> action) {
      if (world != null && action != null) {
         long executeAtTick = (long)(world.getServer().getTickCount() + Math.max(0, delayTicks));
         TickScheduler.ScheduledTask task = new TickScheduler.ScheduledTask(world, executeAtTick, action);
         if (this.ticking) {
            this.pendingTasks.add(task);
         } else {
            this.tasks.add(task);
         }

      }
   }

   public void tick() {
      if (this.tasks.isEmpty()) {
         this.movePendingTasks();
      } else {
         this.ticking = true;

         try {
            List<TickScheduler.ScheduledTask> dueTasks = new ArrayList();

            for(TickScheduler.ScheduledTask task : this.tasks) {
               if (task.isDue()) {
                  dueTasks.add(task);
               }
            }

            this.tasks.removeAll(dueTasks);

            for(TickScheduler.ScheduledTask task : dueTasks) {
               task.run();
            }
         } finally {
            this.ticking = false;
            this.movePendingTasks();
         }

      }
   }

   private void movePendingTasks() {
      if (!this.pendingTasks.isEmpty()) {
         this.tasks.addAll(this.pendingTasks);
         this.pendingTasks.clear();
      }

   }

   private static record ScheduledTask(ServerLevel world, long executeAtTick, Consumer<ServerLevel> action) {
      private boolean isDue() {
         return (long)this.world.getServer().getTickCount() >= this.executeAtTick;
      }

      private void run() {
         this.action.accept(this.world);
      }
   }
}
