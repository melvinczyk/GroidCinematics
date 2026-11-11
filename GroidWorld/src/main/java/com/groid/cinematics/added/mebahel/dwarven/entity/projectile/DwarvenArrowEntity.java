package com.groid.cinematics.added.mebahel.dwarven.entity.projectile;

import com.groid.cinematics.added.mebahel.dwarven.config.WeaponConfig;
import com.groid.cinematics.added.mebahel.dwarven.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class DwarvenArrowEntity extends Arrow implements GeoEntity {
   private double bonusDamage;
   private boolean ebonyDamageApplied;
   private final AnimatableInstanceCache factory;

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   private PlayState predicate(AnimationState animationState) {
      animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
      return PlayState.CONTINUE;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
   }

   public DwarvenArrowEntity(EntityType<? extends DwarvenArrowEntity> type, Level world) {
      super(type, world);
      this.bonusDamage = WeaponConfig.DWARVEN_ARROW.bonusDamage;
      this.ebonyDamageApplied = false;
      this.factory = new SingletonAnimatableInstanceCache(this);
   }

   public DwarvenArrowEntity(EntityType<? extends DwarvenArrowEntity> type, Level world, LivingEntity owner) {
      super(type, world);
      this.bonusDamage = WeaponConfig.DWARVEN_ARROW.bonusDamage;
      this.ebonyDamageApplied = false;
      this.factory = new SingletonAnimatableInstanceCache(this);
      this.setPos(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
      this.setOwner(owner);
      if (owner instanceof Player) {
         this.pickup = Pickup.ALLOWED;
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.ebonyDamageApplied) {
         this.setBaseDamage(this.getBaseDamage() + this.bonusDamage);
         this.ebonyDamageApplied = true;
      }

   }

   public void setBonusDamage(double bonusDamage) {
      this.bonusDamage = bonusDamage;
   }

   protected ItemStack getPickupItem() {
      return new ItemStack(ModItems.DWARVEN_ARROW);
   }
}
