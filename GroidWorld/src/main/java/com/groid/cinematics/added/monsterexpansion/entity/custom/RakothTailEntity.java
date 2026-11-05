package com.groid.cinematics.added.monsterexpansion.entity.custom;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;

public class RakothTailEntity extends AbstractTailEntity {
   public AnimationState flingAnimation = new AnimationState();
   public AnimationState fallAnimation = new AnimationState();

   public RakothTailEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public RakothTailEntity(Level pLevel, double x, double y, double z, float yRot) {
      super((EntityType)ModEntities.RAKOTH_TAIL.get(), pLevel, x, y, z, yRot);
   }

   public void tick() {
      super.tick();
      if (this.onGround()) {
         this.flingAnimation.stop();
         if (!this.fallAnimation.isStarted()) {
            this.fallAnimation.start(this.tickCount);
         }
      }

   }

   protected void dropLoot() {
   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (!this.onGround() && !this.flingAnimation.isStarted() && !this.fallAnimation.isStarted()) {
         this.flingAnimation.start(this.tickCount);
      }

   }
}
