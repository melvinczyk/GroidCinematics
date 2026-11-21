package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Shockwave extends FxEntity {
   private float radius = 8.0F;
   private int growTicks = 16;
   private float damage;
   private final Set<Integer> hit = new HashSet();

   public Shockwave(EntityType<? extends Shockwave> type, Level level) {
      super(type, level, "crack");
   }

   public Shockwave(Level level, AbyssalWarden owner, Vec3 pos, float radius, int growTicks, float damage) {
      this((EntityType)WREntities.SHOCKWAVE.get(), level);
      this.radius = radius;
      this.growTicks = growTicks;
      this.damage = damage;
      this.setLifetime(growTicks + 6);
      this.setPos(pos.x, pos.y, pos.z);
      this.setScale(0.2F, 1.0F);
   }

   protected void serverTick() {
      float r = this.radius * Math.min(1.0F, (float)this.age / (float)this.growTicks);
      float sink = this.age > this.growTicks ? 1.0F - (float)(this.age - this.growTicks) / 6.0F : 1.0F;
      this.setScale(Math.max(0.2F, r), Math.max(0.05F, sink));
      if (this.age <= this.growTicks) {
         double reach = (double)r + 1.5D;

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(this.position(), this.position())).inflate(reach, 2.0D, reach), FxEntity::hittable)) {
            if (!this.hit.contains(e.getId()) && e.onGround()) {
               double d = Math.sqrt(Math.pow(e.getX() - this.getX(), 2.0D) + Math.pow(e.getZ() - this.getZ(), 2.0D));
               if (d >= (double)r - 1.1D && d <= (double)r + 1.1D) {
                  this.hit.add(e.getId());
                  if (e.hurt(this.damageSources().magic(), this.damage)) {
                     e.push(0.0D, 0.7D, 0.0D);
                     e.hurtMarked = true;
                  }
               }
            }
         }

      }
   }
}
