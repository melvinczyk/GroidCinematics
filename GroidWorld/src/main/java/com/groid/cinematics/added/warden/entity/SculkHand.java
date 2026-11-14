package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRSounds;
import java.util.Iterator;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;

public class SculkHand extends FxEntity {
   private static final RawAnimation RISE_HOLD = RawAnimation.begin().thenPlay("rise").thenLoop("hold");
   private LivingEntity grabbed;
   private float damage = 3.0F;

   public SculkHand(EntityType<? extends SculkHand> type, Level level) {
      super(type, level, "hold");
      this.setLifetime(18);
   }

   public SculkHand(Level level, Vec3 pos, float damage) {
      this((EntityType)WREntities.SCULK_HAND.get(), level);
      this.damage = damage;
      this.setPos(pos.x, pos.y, pos.z);
      this.setScale(1.3F, 1.3F);
   }

   protected void serverTick() {
      if (this.age == 1) {
         this.playSound((SoundEvent)WRSounds.BOSS_SPIKES.get(), 1.5F, 0.7F);
         Iterator var1 = this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(this.position(), this.position())).inflate(1.4D, 2.0D, 1.4D), FxEntity::hittable).iterator();
         if (var1.hasNext()) {
            LivingEntity e = (LivingEntity)var1.next();
            this.grabbed = e;
            this.setLifetime(52);
            e.hurt(this.damageSources().magic(), this.damage * 2.0F);
         }
      }

      if (this.grabbed != null) {
         if (!this.grabbed.isAlive() || this.age > 46) {
            this.grabbed = null;
            return;
         }

         this.grabbed.teleportTo(this.getX(), this.getY() + 0.6D, this.getZ());
         this.grabbed.setDeltaMovement(Vec3.ZERO);
         this.grabbed.hurtMarked = true;
         if (this.age % 10 == 0) {
            this.grabbed.hurt(this.damageSources().magic(), this.damage);
         }
      }

   }

   protected float fadeStart() {
      return 0.9F;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "loop", 0, (state) -> state.setAndContinue(RISE_HOLD))});
   }
}
