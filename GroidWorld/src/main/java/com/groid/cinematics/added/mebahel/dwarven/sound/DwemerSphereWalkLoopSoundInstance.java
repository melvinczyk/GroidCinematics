package com.groid.cinematics.added.mebahel.dwarven.sound;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

@OnlyIn(Dist.CLIENT)
public class DwemerSphereWalkLoopSoundInstance extends AbstractTickableSoundInstance {
   private final DwemerSphereEntity entity;

   public DwemerSphereWalkLoopSoundInstance(DwemerSphereEntity entity, SoundEvent sound) {
      super(sound, SoundSource.HOSTILE, entity.getRandom());
      this.entity = entity;
      this.looping = true;
      this.delay = 0;
      this.volume = 0.14F;
      this.pitch = 1.0F;
      this.x = (double)((float)entity.getX());
      this.y = (double)((float)entity.getY());
      this.z = (double)((float)entity.getZ());
   }

   public void tick() {
      if (!this.entity.isRemoved() && this.entity.isAlive()) {
         this.x = (double)((float)this.entity.getX());
         this.y = (double)((float)this.entity.getY());
         this.z = (double)((float)this.entity.getZ());
         if (isMovingHorizontally(this.entity) && !this.entity.isTransforming()) {
            double speed = this.entity.getDeltaMovement().horizontalDistance();
            this.volume = (float)Math.min(0.22D, 0.1D + speed * 0.9D);
            this.pitch = (float)Math.min(1.15D, 0.95D + speed * 0.6D);
         } else {
            this.stop();
         }
      } else {
         this.stop();
      }
   }

   /** GROID: Fabric exposed the sound's setDone as stop(); in Forge stop() is final, so the handler calls this. */
   public void halt() {
      this.stop();
   }

   private static boolean isMovingHorizontally(DwemerSphereEntity e) {
      Vec3 v = e.getDeltaMovement();
      return v.x * v.x + v.z * v.z > 4.0E-4D;
   }
}
