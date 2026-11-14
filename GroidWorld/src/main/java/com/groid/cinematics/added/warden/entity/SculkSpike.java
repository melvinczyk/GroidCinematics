package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRSounds;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SculkSpike extends Entity {
   private int warmup;
   private boolean sentSpikeEvent;
   private int lifeTicks = 22;
   private LivingEntity owner;
   private float damage = 10.0F;
   private final Set<Integer> damaged = new HashSet();
   private boolean clientSideAttackStarted;
   private int clientAttackTicks;

   public SculkSpike(EntityType<? extends SculkSpike> type, Level level) {
      super(type, level);
   }

   public SculkSpike(Level level, double x, double y, double z, int warmup, LivingEntity owner, float damage) {
      this((EntityType)WREntities.SCULK_SPIKE.get(), level);
      this.warmup = warmup;
      this.owner = owner;
      this.damage = damage;
      this.setPos(x, y, z);
      this.setYRot(this.random.nextFloat() * 360.0F);
   }

   protected void defineSynchedData() {
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.clientSideAttackStarted) {
            ++this.clientAttackTicks;
         } else if (this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SCULK_CHARGE_POP, this.getX() + (this.random.nextDouble() - 0.5D) * 0.8D, this.getY() + 0.05D, this.getZ() + (this.random.nextDouble() - 0.5D) * 0.8D, 0.0D, 0.02D, 0.0D);
         }

      } else if (this.warmup > 0) {
         --this.warmup;
      } else {
         if (!this.sentSpikeEvent) {
            this.sentSpikeEvent = true;
            this.level().broadcastEntityEvent(this, (byte)4);
            this.playSound((SoundEvent)WRSounds.BOSS_SPIKES.get(), 1.2F, 1.2F + this.random.nextFloat() * 0.3F);
         }

         int emergeTick = 22 - this.lifeTicks;
         if (emergeTick <= 10) {
            for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.25D, 0.6D, 0.25D))) {
               this.dealDamageTo(e);
            }
         }

         --this.lifeTicks;
         if (this.lifeTicks <= 0) {
            this.discard();
         }

      }
   }

   private void dealDamageTo(LivingEntity target) {
      if (target != this.owner) {
         if (!(this.owner instanceof AbyssalWarden) || !(target instanceof AbyssalWarden) && !(target instanceof SculkSpawn)) {
            if (this.damaged.add(target.getId())) {
               if (target instanceof Player) {
                  Player p = (Player)target;
                  if (p.isSpectator() || p.isCreative()) {
                     return;
                  }
               }

               DamageSource source = this.owner != null ? this.damageSources().mobAttack(this.owner) : this.damageSources().generic();
               if (target.hurt(source, this.damage)) {
                  target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
               }

            }
         }
      }
   }

   public void handleEntityEvent(byte id) {
      super.handleEntityEvent(id);
      if (id == 4) {
         this.clientSideAttackStarted = true;
         this.playSound((SoundEvent)WRSounds.BOSS_SPIKES.get(), 1.0F, 1.3F);
      }

   }

   public float getAnimationProgress(float partialTicks) {
      if (!this.clientSideAttackStarted) {
         return 0.0F;
      } else {
         float t = (float)this.clientAttackTicks + partialTicks;
         if (t < 5.0F) {
            return Mth.clamp(t / 5.0F, 0.0F, 1.0F);
         } else {
            return t < 14.0F ? 1.0F : Mth.clamp(1.0F - (t - 14.0F) / 8.0F, 0.0F, 1.0F);
         }
      }
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.warmup = tag.getInt("Warmup");
      this.lifeTicks = tag.contains("LifeTicks") ? tag.getInt("LifeTicks") : 22;
      this.damage = tag.getFloat("SpikeDamage");
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("Warmup", this.warmup);
      tag.putInt("LifeTicks", this.lifeTicks);
      tag.putFloat("SpikeDamage", this.damage);
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }
}
