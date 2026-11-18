package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.IAmmoUser;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ChargeCreeperGoal<T extends Mob & IAmmoUser> extends Goal {
   private final BiPredicate<T, ? super Creeper> targetPredicate;
   private final T madman;
   private final double movementSpeed;
   private final double targetRange;
   private Creeper creeper;
   private int pathUpdateCooldown;
   private Vec3 pathTarget = Vec3.ZERO;
   private boolean canUseWhileMounted = false;

   public ChargeCreeperGoal(T madman, double movementSpeed, double targetRange, BiPredicate<T, ? super Creeper> targetPredicate) {
      this.madman = madman;
      this.movementSpeed = movementSpeed;
      this.targetRange = targetRange;
      this.targetPredicate = targetPredicate;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public ChargeCreeperGoal<T> canUseWhileMounted() {
      this.canUseWhileMounted = true;
      return this;
   }

   public boolean canUse() {
      if (this.madman.hasAmmo() && !this.madman.isPassenger() && (this.canUseWhileMounted || !this.madman.isVehicle())) {
         this.findCreeper();
         if (this.creeper == null) {
            return false;
         } else {
            this.madman.getNavigation().moveTo(this.creeper, this.movementSpeed);
            this.pathTarget = this.creeper.position();
            this.pathUpdateCooldown = 4 + this.madman.getRandom().nextInt(7);
            return this.madman.getNavigation().getPath() != null;
         }
      } else {
         return false;
      }
   }

   private void findCreeper() {
      Level level = this.madman.level();
      List<Creeper> nearbyCreepers = level.getEntitiesOfClass(Creeper.class, this.madman.getBoundingBox().inflate(this.targetRange));
      if (!nearbyCreepers.isEmpty()) {
         for(Creeper creeper : nearbyCreepers) {
            if (this.targetPredicate.test(this.madman, creeper)) {
               this.creeper = creeper;
               break;
            }
         }
      }

   }

   public boolean canContinueToUse() {
      return !this.madman.isPassenger() && (this.canUseWhileMounted || this.madman.isVehicle()) && this.creeper != null && this.targetPredicate.test(this.madman, this.creeper);
   }

   public void tick() {
      if (this.creeper != null) {
         double distanceSq = this.madman.distanceToSqr(this.creeper);
         --this.pathUpdateCooldown;
         if (this.pathUpdateCooldown <= 0 && (this.creeper.distanceToSqr(this.pathTarget) >= 1.0D || this.madman.getRandom().nextFloat() < 0.05F)) {
            this.pathUpdateCooldown = 4 + this.madman.getRandom().nextInt(7);
            if (distanceSq > 1024.0D) {
               this.pathUpdateCooldown += 10;
            } else if (distanceSq > 256.0D) {
               this.pathUpdateCooldown += 5;
            }

            if (!this.madman.getNavigation().moveTo(this.creeper, this.movementSpeed)) {
               this.pathUpdateCooldown += 15;
            }

            this.pathTarget = this.creeper.position();
         }

         this.madman.getLookControl().setLookAt(this.creeper, 30.0F, 30.0F);
         if (distanceSq < 2.5D) {
            if (this.madman.hasAmmo()) {
               this.madman.consumeAmmo();
               MobHelper.charge(this.creeper);
               this.madman.level().playSound((Player)null, this.creeper.getX(), this.creeper.getY(), this.creeper.getZ(), SoundEvents.BEE_STING, SoundSource.HOSTILE, 0.9F, 1.0F);
            }

            this.creeper = null;
         }

      }
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }
}
