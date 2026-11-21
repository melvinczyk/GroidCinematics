package com.groid.cinematics.added.dodo.entity.InternalAnimationMonster;

import com.groid.cinematics.added.dodo.entity.etc.Animation_Monsters;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

public class Internal_Animation_Monster extends Animation_Monsters implements Enemy {
   public static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(Internal_Animation_Monster.class, EntityDataSerializers.INT);
   public int attackTicks;
   public int attackCooldown;

   public Internal_Animation_Monster(EntityType entity, Level world) {
      super(entity, world);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ATTACK_STATE, 0);
   }

   public int getAttackState() {
      return this.entityData.get(ATTACK_STATE);
   }

   public void setAttackState(int input) {
      this.attackTicks = 0;
      this.entityData.set(ATTACK_STATE, input);
      this.level().broadcastEntityEvent(this, (byte)(-input));
   }

   public void handleEntityEvent(byte id) {
      if (id <= 0) {
         this.attackTicks = 0;
      } else {
         super.handleEntityEvent(id);
      }

   }

   public void tick() {
      super.tick();
      if (this.getAttackState() > 0) {
         ++this.attackTicks;
      }

   }

   protected void tickDeath() {
      this.onDeathUpdate(this.deathtimer());
   }

   public int deathtimer() {
      return 20;
   }

   public void push(Entity entityIn) {
      if (!this.isSleeping() && !this.isPassengerOfSameVehicle(entityIn) && !entityIn.noPhysics && !this.noPhysics) {
         double d0 = entityIn.getX() - this.getX();
         double d1 = entityIn.getZ() - this.getZ();
         double d2 = Mth.absMax(d0, d1);
         if (d2 >= (double)0.01F) {
            d2 = (double)Mth.sqrt((float)d2);
            d0 /= d2;
            d1 /= d2;
            double d3 = 1.0D / d2;
            if (d3 > 1.0D) {
               d3 = 1.0D;
            }

            d0 *= d3;
            d1 *= d3;
            d0 *= (double)0.05F;
            d1 *= (double)0.05F;
            if (!this.isVehicle() && this.canBePushedByEntity(entityIn)) {
               this.push(-d0, 0.0D, -d1);
            }

            if (!entityIn.isVehicle()) {
               entityIn.push(d0, 0.0D, d1);
            }
         }
      }

   }
}
