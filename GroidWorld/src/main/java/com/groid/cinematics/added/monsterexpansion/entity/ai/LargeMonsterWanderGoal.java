package com.groid.cinematics.added.monsterexpansion.entity.ai;

import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;

public class LargeMonsterWanderGoal extends RandomStrollGoal {
   public static final float LONG_WANDER_PROBABILITY = 0.1F;
   private static final int SHORT_WANDER_HORIZONTAL_RADIUS = 15;
   private static final int SHORT_WANDER_VERTICAL_RADIUS = 10;
   private static final int LONG_WANDER_HORIZONTAL_RADIUS = 30;
   private static final int LONG_WANDER_VERTICAL_RADIUS = 15;
   private static final int IN_WATER_HORIZONTAL_RADIUS = 20;
   private static final int IN_WATER_VERTICAL_RADIUS = 10;
   protected final float wanderProbability;

   public LargeMonsterWanderGoal(PathfinderMob mob, double speedModifier) {
      this(mob, speedModifier, 0.1F);
   }

   public boolean canUse() {
      if (super.canUse() && this.mob.getTarget() == null) {
         PathfinderMob var2 = this.mob;
         if (var2 instanceof AbstractLargeMonster) {
            AbstractLargeMonster<?, ?> largeMonster = (AbstractLargeMonster)var2;
            if (!largeMonster.isAttacking() && !largeMonster.isInWater()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean canContinueToUse() {
      if (super.canContinueToUse() && this.mob.getTarget() == null) {
         PathfinderMob var2 = this.mob;
         if (var2 instanceof AbstractLargeMonster) {
            AbstractLargeMonster<?, ?> largeMonster = (AbstractLargeMonster)var2;
            if (!largeMonster.isAttacking()) {
               return true;
            }
         }
      }

      return false;
   }

   public LargeMonsterWanderGoal(PathfinderMob mob, double speedModifier, float longWanderProbability) {
      super(mob, speedModifier);
      this.wanderProbability = longWanderProbability;
   }

   @Nullable
   protected Vec3 getPosition() {
      if (this.mob.isInWaterOrBubble()) {
         Vec3 landPosition = LandRandomPos.getPos(this.mob, 20, 10);
         return landPosition != null ? landPosition : super.getPosition();
      } else {
         return this.mob.getRandom().nextFloat() < this.wanderProbability ? LandRandomPos.getPos(this.mob, 30, 15) : LandRandomPos.getPos(this.mob, 15, 10);
      }
   }
}
