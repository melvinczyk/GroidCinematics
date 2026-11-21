package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class SonicWave extends FxEntity {
   private static final double SPEED = 1.1D;
   private AbyssalWarden owner;
   private Vec3 dir = new Vec3(0.0D, 0.0D, 1.0D);
   private float damage;
   private int insideBlock;
   private final Set<Integer> hit = new HashSet();

   public SonicWave(EntityType<? extends SonicWave> type, Level level) {
      super(type, level, "fly");
      this.setLifetime(24);
   }

   public SonicWave(Level level, AbyssalWarden owner, Vec3 pos, Vec3 dir, float damage) {
      this((EntityType)WREntities.SONIC_WAVE.get(), level);
      this.owner = owner;
      this.dir = dir.normalize();
      this.damage = damage;
      this.setPos(pos.x, pos.y, pos.z);
      double horiz = Math.sqrt(this.dir.x * this.dir.x + this.dir.z * this.dir.z);
      this.setYRot((float)(Mth.atan2(this.dir.z, this.dir.x) * (double)(180F / (float)Math.PI)) - 90.0F);
      this.setFxPitch((float)(-(Mth.atan2(this.dir.y, horiz) * (double)(180F / (float)Math.PI))));
      this.setScale(0.35F, 0.35F);
   }

   protected void serverTick() {
      Vec3 from = this.position();
      Vec3 to = from.add(this.dir.scale(1.1D));

      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().expandTowards(this.dir.scale(1.1D)).inflate(1.2D), FxEntity::hittable)) {
         if (!this.hit.contains(e.getId()) && AbyssalWarden.distanceToSegment(e.getBoundingBox().getCenter(), from, to) < 1.6D) {
            this.hit.add(e.getId());
            if (e.hurt(this.damageSources().sonicBoom((Entity)(this.owner != null ? this.owner : this)), this.damage)) {
               Vec3 kb = this.dir.scale(1.5D);
               e.push(kb.x, 0.45D, kb.z);
               e.hurtMarked = true;
            }
         }
      }

      HitResult block = this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this));
      if (block.getType() != Type.MISS && ++this.insideBlock > 3) {
         this.discard();
      } else {
         this.setPos(to.x, to.y, to.z);
         float grow = 0.4F + (float)this.age * 0.09F;
         this.setScale(grow, grow);
         if (this.age % 2 == 0) {
            this.spawnGhost(new SonicWave((EntityType)WREntities.SONIC_WAVE.get(), this.level()), 8);
         }

      }
   }
}
