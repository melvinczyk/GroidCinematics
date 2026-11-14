package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREffects;
import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRSounds;
import java.util.Iterator;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class SoulOrb extends FxEntity {
   private static final double SPEED = 0.7D;
   private AbyssalWarden owner;
   private int index;
   private int count = 1;
   private LivingEntity target;
   private int launchedAt = -1;
   private Vec3 velocity = Vec3.ZERO;
   private float damage;

   public SoulOrb(EntityType<? extends SoulOrb> type, Level level) {
      super(type, level, "flicker");
      this.setLifetime(200);
   }

   public SoulOrb(Level level, AbyssalWarden owner, int index, int count, float damage) {
      this((EntityType)WREntities.SOUL_ORB.get(), level);
      this.owner = owner;
      this.index = index;
      this.count = count;
      this.damage = damage;
      Vec3 c = owner.chestPos();
      this.setPos(c.x, c.y, c.z);
      this.setScale(2.2F, 2.2F);
   }

   public boolean isLaunched() {
      return this.launchedAt >= 0;
   }

   public void launch(LivingEntity target) {
      this.target = target;
      this.launchedAt = this.age;
      this.velocity = target.getEyePosition().subtract(this.position()).normalize().scale(0.7D);
      this.playSound((SoundEvent)WRSounds.BOSS_SONIC_CHARGE.get(), 1.0F, 1.8F);
   }

   protected void serverTick() {
      if (this.age % 2 == 0) {
         this.spawnGhost(new SoulOrb((EntityType)WREntities.SOUL_ORB.get(), this.level()), 7);
      }

      if (!this.isLaunched()) {
         if (this.owner != null && this.owner.isAlive()) {
            double r = Math.min(1.0D, (double)this.age / 12.0D) * 3.4D;
            double a = (double)this.age * 0.22D + (Math.PI * 2D) * (double)this.index / (double)this.count;
            Vec3 c = this.owner.chestPos();
            double tilt = Math.sin(a + (double)this.age * 0.05D) * 1.1D;
            this.setPos(c.x + Math.cos(a) * r, c.y + 0.4D + tilt + Math.sin((double)this.age * 0.3D + (double)this.index) * 0.25D, c.z + Math.sin(a) * r);
            this.setYRot((float)Math.toDegrees(a));
         } else {
            this.discard();
         }
      } else {
         int flown = this.age - this.launchedAt;
         if (flown < 15 && this.target != null && this.target.isAlive()) {
            Vec3 want = this.target.getEyePosition().subtract(this.position()).normalize().scale(0.7D);
            this.velocity = this.velocity.lerp(want, 0.12D).normalize().scale(0.7D);
         }

         Vec3 from = this.position();
         Vec3 to = from.add(this.velocity);
         this.setYRot((float)(Mth.atan2(this.velocity.z, this.velocity.x) * (double)(180F / (float)Math.PI)) - 90.0F);
         Iterator hits = this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(from, to)).inflate(0.6D), FxEntity::hittable).iterator();
         if (hits.hasNext()) {
            LivingEntity e = (LivingEntity)hits.next();
            this.burst(e);
         } else {
            HitResult block = this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this));
            if (block.getType() == Type.MISS && flown <= 60) {
               this.setPos(to.x, to.y, to.z);
            } else {
               this.burst((LivingEntity)null);
            }
         }
      }
   }

   private void burst(LivingEntity hit) {
      if (hit != null && hit.hurt(this.damageSources().indirectMagic(this, this.owner), this.damage)) {
         hit.addEffect(new MobEffectInstance((MobEffect)WREffects.SCULK_DAZE.get(), 50, 0));
      }

      this.level().addFreshEntity(new EchoPulse(this.level(), this.position().add(0.0D, -0.4D, 0.0D), 2.5F, 8));
      this.playSound((SoundEvent)WRSounds.BOSS_SONIC_BOOM.get(), 1.0F, 1.7F);
      this.discard();
   }
}
