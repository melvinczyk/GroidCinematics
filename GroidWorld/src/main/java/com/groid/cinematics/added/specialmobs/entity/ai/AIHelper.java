package com.groid.cinematics.added.specialmobs.entity.ai;

import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.lib.Access;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialHurtByTargetGoal;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public final class AIHelper {
   public static void insertGoal(GoalSelector ai, int priority, Goal goal) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getPriority() >= priority) {
            Access.setPriority(task, task.getPriority() + 1);   // GROID: priority is final (an access transformer opened it)
         }
      }

      ai.addGoal(priority, goal);
   }

   public static void insertGoalReverse(GoalSelector ai, int priority, Goal goal) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getPriority() <= priority) {
            Access.setPriority(task, task.getPriority() - 1);
         }
      }

      ai.addGoal(priority, goal);
   }

   public static void removeGoals(GoalSelector ai, int priority) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getPriority() == priority) {
            ai.removeGoal(task.getGoal());
         }
      }

   }

   public static void removeGoals(GoalSelector ai, Class<? extends Goal> goalType) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getGoal().getClass().equals(goalType)) {
            ai.removeGoal(task.getGoal());
         }
      }

   }

   @Nullable
   public static Goal getGoal(GoalSelector ai, int priority) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getPriority() == priority) {
            return task.getGoal();
         }
      }

      SpecialMobs.LOG.warn("Attempted to get '{}'-priority goal, but none exists!", priority);
      return null;
   }

   @Nullable
   public static Goal getGoal(GoalSelector ai, Class<? extends Goal> goalType) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(ai.getAvailableGoals())) {
         if (task.getGoal().getClass().equals(goalType)) {
            return task.getGoal();
         }
      }

      SpecialMobs.LOG.warn("Attempted to get '{}' goal, but none exists!", goalType.getSimpleName());
      return null;
   }

   public static void replaceWaterAvoidingRandomWalking(PathfinderMob entity, double speedModifier) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(entity.goalSelector.getAvailableGoals())) {
         if (task.getGoal() instanceof WaterAvoidingRandomStrollGoal) {
            int priority = task.getPriority();
            entity.goalSelector.removeGoal(task.getGoal());
            entity.goalSelector.addGoal(priority, new RandomStrollGoal(entity, speedModifier));
            return;
         }
      }

      SpecialMobs.LOG.warn("Attempted to replace random walking goal for {}, but none exists!", entity.getClass().getSimpleName());
   }

   public static void replaceHurtByTarget(PathfinderMob entity, SpecialHurtByTargetGoal replacement) {
      for(WrappedGoal task : new ArrayList<WrappedGoal>(entity.targetSelector.getAvailableGoals())) {
         if (task.getGoal() instanceof HurtByTargetGoal) {
            int priority = task.getPriority();
            entity.targetSelector.removeGoal(task.getGoal());
            entity.targetSelector.addGoal(priority, replacement);
            return;
         }
      }

      SpecialMobs.LOG.warn("Attempted to replace hurt by target goal for {}, but none exists!", entity.getClass().getSimpleName());
   }
}
