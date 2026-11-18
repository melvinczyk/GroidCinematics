package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.SpecialMobData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class PassiveRangedAttackGoal<T extends Mob & ISpecialMob<? super T> & RangedAttackMob> extends Goal {
   private final T mob;
   private final float recoilPower;
   private int attackTime;

   public PassiveRangedAttackGoal(T entity) {
      this(entity, 0.0F);
   }

   public PassiveRangedAttackGoal(T entity, float recoil) {
      this.mob = entity;
      this.recoilPower = recoil;
   }

   public boolean canUse() {
      return this.mob.getTarget() != null && this.mob.getSpecialData().getRangedAttackMaxRange() > 0.0F;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         SpecialMobData<?> data = this.mob.getSpecialData();
         double distSqr = target.distanceToSqr(this.mob);
         if (distSqr <= (double)(data.getRangedAttackMaxRange() * data.getRangedAttackMaxRange()) && this.mob.hasLineOfSight(target)) {
            ++this.attackTime;
            if (this.attackTime >= data.getRangedAttackCooldown()) {
               this.attackTime = Mth.floor((float)(data.getRangedAttackCooldown() - data.getRangedAttackMaxCooldown()) * Mth.sqrt((float)distSqr) / data.getRangedAttackMaxRange());
               this.mob.performRangedAttack(target, 1.0F);
               if (this.recoilPower != 0.0F) {
                  MobHelper.knockback(this.mob, this.recoilPower, 0.0F, target.getX() - this.mob.getX(), target.getZ() - this.mob.getZ(), 0.2D);
               }
            }
         } else if (this.attackTime < 0) {
            ++this.attackTime;
         } else if (this.attackTime > 0) {
            --this.attackTime;
         }

      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
