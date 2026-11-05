package com.groid.cinematics.added.monsterexpansion.entity.custom.projectile;

import java.util.List;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class IceSpikeMarkerEntity extends Entity {
   private int lifeTicks = 0;
   private LivingEntity owner;
   public AnimationState spawnAnimation = new AnimationState();

   public IceSpikeMarkerEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.noPhysics = true;
   }

   protected void defineSynchedData() {
   }

   public IceSpikeMarkerEntity(Level level, Vec3 position, float yaw, LivingEntity owner) {
      this((EntityType)ModEntities.ICE_SPIKE_MARKER.get(), level);
      this.setPos(position);
      this.setYRot(yaw);
      this.owner = owner;
      this.yRotO = yaw;
   }

   public void tick() {
      super.tick();
      ++this.lifeTicks;
      if (this.lifeTicks == 6) {
         this.level().broadcastEntityEvent(this, (byte)2);
      }

      if (!this.level().isClientSide && this.lifeTicks == 5) {
         this.dealDamage();
      }

      if (!this.level().isClientSide && this.lifeTicks > 40 + this.random.nextInt(10)) {
         this.level().broadcastEntityEvent(this, (byte)3);
         this.discard();
      }

   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (!this.spawnAnimation.isStarted()) {
         this.spawnAnimation.start(this.tickCount);
      }

   }

   public void dealDamage() {
      if (!this.level().isClientSide) {
         Vec3 center = this.position();
         AABB damageArea = new AABB(center.subtract(2.0D, 0.0D, 2.0D), center.add(2.0D, 2.5D, 2.0D));
         List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, damageArea);
         DamageSource damageSource = this.owner != null ? this.damageSources().mobAttack(this.owner) : this.damageSources().magic();

         for(LivingEntity target : targets) {
            if (target != this.owner) {
               LivingEntity ownerEntity = this.owner;
               if (ownerEntity instanceof AbstractLargeMonster) {
                  AbstractLargeMonster<?, ?> largeMonster = (AbstractLargeMonster)ownerEntity;
                  AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(1.5F).indirect().knockback(AbstractLargeMonster.KnockbackType.UPWARD, 0.5D).addEffect(new MobEffectInstance((MobEffect)ModEffects.FROSTVEIN.get(), 400, 0, false, false, true), 0.5F).withElement(DamageTypes.ElementType.ICE).build();
                  largeMonster.applyDamageToTarget(target, attackDefinition);
               } else {
                  ownerEntity = this.owner;
                  if (ownerEntity instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)ownerEntity;
                     target.hurt(damageSource, 30.0F);
                  }
               }
            }
         }

      }
   }

   public void handleEntityEvent(byte pId) {
      if (pId == 3) {
         int particleCount = 30;

         for(int i = 0; i < 30; ++i) {
            double motionX = (this.random.nextDouble() - 0.5D) * 0.3D;
            double motionY = this.random.nextDouble() * 0.5D;
            double motionZ = (this.random.nextDouble() - 0.5D) * 0.3D;
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, -1);
            this.level().addParticle(options, this.getX(), this.getY() + 0.5D, this.getZ(), motionX, motionY, motionZ);
         }

         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, this.getSoundSource(), 1.0F, 1.0F, false);
      } else if (pId == 2) {
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, this.getSoundSource(), 1.0F, 1.0F, false);
      } else {
         super.handleEntityEvent(pId);
      }

   }

   protected void readAdditionalSaveData(CompoundTag pCompound) {
   }

   protected void addAdditionalSaveData(CompoundTag pCompound) {
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
}
