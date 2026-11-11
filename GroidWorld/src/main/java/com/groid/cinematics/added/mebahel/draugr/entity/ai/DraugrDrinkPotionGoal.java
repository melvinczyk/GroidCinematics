package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.api.util.MovementUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class DraugrDrinkPotionGoal extends Goal {
   private final DraugrEntity mob;
   private final MovementUtil movementUtil;
   private static final int STRAFE_DISTANCE = 2;
   private static final int DRINK_DURATION_TICKS = 60;
   private int drinkTicks = 0;

   public DraugrDrinkPotionGoal(DraugrEntity mob) {
      this.mob = mob;
      this.movementUtil = new MovementUtil(this.mob, 3.0D);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   private void log(String msg) {
      System.out.println("[DRAUGR_POTION] " + msg);
   }

   public boolean canUse() {
      if (this.mob.isInSpawnIntro()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            if (!this.mob.hasPotion()) {
               return false;
            } else if (this.mob.isBlocking()) {
               return false;
            } else if (!this.mob.isUsingPotion() && this.mob.getHealTicks() <= 0) {
               int type = this.mob.getPotionType();
               float hpRatio = this.mob.getHealth() / this.mob.getMaxHealth();
               if (type == 5) {
                  if (hpRatio < 0.65F) {
                     this.log("HP<65%, USING INVIS potion, type=" + type);
                     return true;
                  } else {
                     return false;
                  }
               } else {
                  boolean isBuffPotion = type == 2 || type == 3 || type == 4;
                  if (isBuffPotion && target instanceof Player) {
                     this.log("AUTO-START potion buff vs player, type=" + type);
                     return true;
                  } else {
                     return this.mob.wantsToDrinkPotion();
                  }
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.isInSpawnIntro()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive()) {
            return this.drinkTicks > 0 && this.mob.isUsingPotion();
         } else {
            return false;
         }
      }
   }

   public void start() {
      if (!this.mob.isInSpawnIntro()) {
         this.mob.getNavigation().stop();
         this.mob.getMoveControl().strafe(0.0F, 0.0F);
         this.mob.setUsingPotion(true);
         this.mob.clearPotionUseRequest();
         this.drinkTicks = 60;
         this.mob.setHealTicks(60);
         ((AttributeInstance)Objects.requireNonNull(this.mob.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
         this.mob.setAttackName("drink_potion");
         this.mob.triggerAnim("attacking", this.mob.getAttackName());
         this.log("POTION START type=" + this.mob.getPotionType());
      }
   }

   public void stop() {
      this.mob.setHasPotion(false);
      this.mob.setUsingPotion(false);
      this.mob.setHealTicks(0);
      this.drinkTicks = 0;
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().strafe(0.0F, 0.0F);
      Vec3 vel = this.mob.getDeltaMovement();
      this.mob.setDeltaMovement(vel.x * 0.2D, vel.y, vel.z * 0.2D);
      this.log("POTION END");
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null && target.isAlive()) {
         --this.drinkTicks;
         int healTicks = this.mob.getHealTicks();
         if (healTicks > 0) {
            this.mob.setHealTicks(healTicks - 1);
         }

         if (this.drinkTicks <= 0) {
            this.mob.getNavigation().stop();
            this.mob.getMoveControl().strafe(0.0F, 0.0F);
            Vec3 vel = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(vel.x * 0.2D, vel.y, vel.z * 0.2D);
         } else {
            int t = this.mob.getHealTicks();
            if (t != 45 && t != 40 && t != 35 && t != 30 && t != 25 && t != 20) {
               if (t == 15) {
                  this.applyPotionEffect();
               }
            } else {
               this.mob.playSound(SoundEvents.GENERIC_DRINK, 1.0F, 0.9F + this.mob.getRandom().nextFloat() * 0.2F);
            }

            this.movementUtil.maintainRangedPosition(target);
         }
      } else {
         this.drinkTicks = 0;
         this.mob.setHealTicks(0);
      }
   }

   private void applyPotionEffect() {
      int type = this.mob.getPotionType();
      System.out.println("[DRAUGR_POTION_EFFECT] type=" + type);
      switch (type) {
         case 1:
            System.out.println("[DRAUGR_POTION_EFFECT] HEAL");
            this.mob.heal(30.0F);
            break;
         case 2:
            System.out.println("[DRAUGR_POTION_EFFECT] STRENGTH");
            this.mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 0));
            break;
         case 3:
            System.out.println("[DRAUGR_POTION_EFFECT] FIRE_RES");
            this.mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0));
            break;
         case 4:
            System.out.println("[DRAUGR_POTION_EFFECT] SPEED");
            this.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 0));
            break;
         case 5:
            System.out.println("[DRAUGR_POTION_EFFECT] INVIS");
            this.mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2400, 0));
            break;
         default:
            System.out.println("[DRAUGR_POTION_EFFECT] NONE");
      }

   }
}
