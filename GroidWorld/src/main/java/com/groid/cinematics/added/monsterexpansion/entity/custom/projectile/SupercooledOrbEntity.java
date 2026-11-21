package com.groid.cinematics.added.monsterexpansion.entity.custom.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LargeMonsterPartEntity;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SupercooledOrbEntity extends ThrowableProjectile {
   private boolean isExploding = false;
   private int explosionTick = 0;
   private Vec3 impactLocation;
   private static final int NUM_RINGS = 10;
   private static final int SPIKES_PER_RING = 8;
   private static final double INITIAL_RADIUS = 2.5D;
   private static final double RADIUS_STEP = 5.0D;
   private static final int TICKS_BETWEEN_RINGS = 3;
   private static final int FREEZE_RADIUS = 8;
   public final AnimationState spinAnimation = new AnimationState();

   public SupercooledOrbEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public SupercooledOrbEntity(Level pLevel, LivingEntity pShooter) {
      super((EntityType)ModEntities.SUPERCOOLED_ORB.get(), pShooter, pLevel);
      this.setNoGravity(true);
   }

   protected void defineSynchedData() {
   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      this.spinAnimation.start(this.tickCount);
   }

   public void tick() {
      if (this.isExploding) {
         ++this.explosionTick;
         if (this.explosionTick % 3 == 0) {
            int ringIndex = this.explosionTick / 3;
            if (ringIndex <= 10) {
               this.spawnSpikeRing(ringIndex);
               this.spawnShardParticles(ringIndex);
               this.spawnSmallImpactParticles();
            } else {
               this.discard();
            }
         }

      } else {
         super.tick();
         if (this.level().isClientSide && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
         }

         if (!this.level().isClientSide && this.tickCount > 500) {
            this.discard();
         }

      }
   }

   protected void onHit(HitResult pResult) {
      if (!this.level().isClientSide && !this.isExploding) {
         this.isExploding = true;
         this.impactLocation = pResult.getLocation();
         this.setDeltaMovement(Vec3.ZERO);
         this.spawnImpactParticles();
         this.freezeGround();
         ModNetwork.sendToClientsTracking(new ScreenShakePacket(240, 5.0F), this);
         this.level().broadcastEntityEvent(this, (byte)3);
         Entity ownerEntity = this.getOwner();
         if (ownerEntity instanceof AbstractLargeMonster) {
            AbstractLargeMonster<?, ?> largeMonster = (AbstractLargeMonster)ownerEntity;
            AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(5.0F).knockback(AbstractLargeMonster.KnockbackType.NONE, 1.0D).addEffect(new MobEffectInstance((MobEffect)ModEffects.FROSTVEIN.get(), 400, 0, false, false, true), 1.0F).withElement(DamageTypes.ElementType.ICE).ignoreShield().build();
            largeMonster.dealDamageInOrientedBox(this.position(), Vec3.ZERO, 50.0D, 50.0D, 50.0D, attackDefinition);
         }
      }

   }

   private void spawnImpactParticles() {
      if (this.impactLocation != null) {
         int particleCount = 100;

         for(int j = 0; j < particleCount; ++j) {
            double randomAngle = this.random.nextDouble() * 3.141592653589793D * 2.0D;
            Vec3 direction = new Vec3(Math.cos(randomAngle), 0.0D, Math.sin(randomAngle));
            double speed = 5.0D + this.random.nextDouble() * 1.5D;
            Vec3 velocity = direction.scale(speed).add(0.0D, 0.2D, 0.0D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.CORE_MIST.get(), 1.0F, 1.0F, 1.0F, 0.5F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this);
         }

      }
   }

   private void spawnSmallImpactParticles() {
      if (this.impactLocation != null) {
         int particleCount = 5;

         for(int j = 0; j < particleCount; ++j) {
            double randomAngle = this.random.nextDouble() * 3.141592653589793D * 2.0D;
            Vec3 direction = new Vec3(Math.cos(randomAngle), 0.0D, Math.sin(randomAngle));
            double speed = 2.5D + this.random.nextDouble() * 1.5D;
            Vec3 velocity = direction.scale(speed).add(0.0D, 0.2D, 0.0D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.CORE_MIST.get(), 1.0F, 1.0F, 1.0F, 0.3F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this);
         }

      }
   }

   private void spawnShardParticles(int ringIndex) {
      if (this.impactLocation != null) {
         int particleCount = 30 + ringIndex * 15;

         for(int j = 0; j < particleCount; ++j) {
            double randomAngle = this.random.nextDouble() * 3.141592653589793D * 2.0D;
            Vec3 direction = new Vec3(Math.cos(randomAngle), 0.0D, Math.sin(randomAngle));
            double upSpeed = 0.1D + this.random.nextDouble() * 0.5D;
            double speed = 1.3D + this.random.nextDouble() * 0.8D;
            Vec3 velocity = direction.scale(speed).add(0.0D, upSpeed, 0.0D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, -1);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, this.impactLocation, velocity, true), this);
         }

      }
   }

   private void spawnSpikeRing(int ringIndex) {
      if (!this.level().isClientSide && this.impactLocation != null) {
         LivingEntity owner = (LivingEntity)this.getOwner();
         double currentRadius = 2.5D + (double)ringIndex * 5.0D;
         int spikesInThisRing = 8 + ringIndex * 6;
         double angleOffset = ringIndex % 2 == 0 ? 0.0D : 3.141592653589793D / (double)spikesInThisRing;

         for(int i = 0; i < spikesInThisRing; ++i) {
            double angle = 6.283185307179586D / (double)spikesInThisRing * (double)i + angleOffset;
            double xOffset = Math.cos(angle) * currentRadius;
            double zOffset = Math.sin(angle) * currentRadius;
            Vec3 spawnPos = new Vec3(this.impactLocation.x() + xOffset, this.impactLocation.y(), this.impactLocation.z() + zOffset);
            float yaw = (float)(Mth.atan2(xOffset, zOffset) * 57.29577951308232D);
            IceSpikeMarkerEntity marker = new IceSpikeMarkerEntity(this.level(), spawnPos, yaw, owner);
            this.level().addFreshEntity(marker);
         }

      }
   }

   public void handleEntityEvent(byte pId) {
      if (pId == 3) {
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_EXPLOSION.get(), this.getSoundSource(), 10.0F, 1.0F, false);
         this.level().addParticle(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
      }

   }

   public boolean canCollideWith(Entity pEntity) {
      if (this.isExploding) {
         return false;
      } else if (pEntity == this.getOwner()) {
         return false;
      } else {
         if (pEntity instanceof LargeMonsterPartEntity) {
            LargeMonsterPartEntity<?> part = (LargeMonsterPartEntity)pEntity;
            if (part.parent == this.getOwner()) {
               return false;
            }
         }

         return super.canCollideWith(pEntity);
      }
   }

   private void freezeGround() {
      if (this.impactLocation != null && !this.level().isClientSide()) {
         BlockPos centerPos = BlockPos.containing(this.impactLocation);
         Level world = this.level();

         for(int x = -8; x <= 8; ++x) {
            for(int z = -8; z <= 8; ++z) {
               if (x * x + z * z <= 64) {
                  for(int yOffset = -1; yOffset <= 0; ++yOffset) {
                     BlockPos currentPos = centerPos.offset(x, yOffset, z);
                     BlockState currentState = world.getBlockState(currentPos);
                     if (!currentState.is(Blocks.ICE) && !currentState.is(Blocks.PACKED_ICE) && !currentState.is(Blocks.FROSTED_ICE) && !(currentState.getDestroySpeed(world, currentPos) < 0.0F)) {
                        if (currentState.getFluidState().is(FluidTags.WATER) && currentState.getFluidState().isSource()) {
                           world.setBlockAndUpdate(currentPos, Blocks.FROSTED_ICE.defaultBlockState());
                        } else if (!currentState.isAir() && currentState.isSolidRender(world, currentPos) && currentState.getFluidState().isEmpty()) {
                           world.setBlockAndUpdate(currentPos, Blocks.PACKED_ICE.defaultBlockState());
                        }
                     }
                  }
               }
            }
         }

      }
   }
}
