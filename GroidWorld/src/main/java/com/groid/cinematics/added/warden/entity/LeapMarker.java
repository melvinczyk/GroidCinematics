package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LeapMarker extends FxEntity {
   private float radius = 4.0F;

   public LeapMarker(EntityType<? extends LeapMarker> type, Level level) {
      super(type, level, "spin");
   }

   public LeapMarker(Level level, Vec3 pos, float radius, int life) {
      this((EntityType)WREntities.LEAP_MARKER.get(), level);
      this.radius = radius;
      this.setLifetime(life);
      this.setPos(pos.x, pos.y + 0.02D, pos.z);
      this.setScale(radius, 1.0F);
   }

   protected void serverTick() {
      float k = (float)this.age / (float)this.getLifetime();
      this.setScale(this.radius * (1.15F - 0.15F * k), 1.0F);
   }

   protected float fadeStart() {
      return 0.85F;
   }
}
