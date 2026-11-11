package com.groid.cinematics.added.mebahel.draugr.entity.projectile;

import java.util.Random;
import com.groid.cinematics.added.mebahel.draugr.damage_type.DraugrDamageTypes;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import com.groid.cinematics.added.mebahel.draugr.particle.ModParticles;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class FireboltEntity extends ThrowableItemProjectile implements GeoEntity {
   float damage;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

   public FireboltEntity(Level world, LivingEntity owner, float damage) {
      super(ModEntities.FIREBOLT_PROJECTILE, owner, world);
      this.damage = damage;
   }

   public FireboltEntity(EntityType<? extends FireboltEntity> entityType, Level world) {
      super(entityType, world);
   }

   public FireboltEntity(Level world, float damage) {
      super(ModEntities.FIREBOLT_PROJECTILE, world);
      this.damage = damage;
   }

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

   protected Item getDefaultItem() {
      return Items.FIRE_CHARGE;
   }

   protected void onHit(HitResult hitResult) {
      super.onHit(hitResult);
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
         this.discard();
      }

   }

   protected void onHitEntity(EntityHitResult entityHitResult) {
      Entity hit = entityHitResult.getEntity();
      Entity shooter = this.getOwner();
      if (!this.level().isClientSide && shooter instanceof FlameAtronachEntity fa) {
         if (fa.isSummoned()) {
            LivingEntity ownerPlayer = fa.getOwnerEntity();
            if (ownerPlayer != null && hit == ownerPlayer) {
               this.discard();
               return;
            }
         }
      }

      if (hit instanceof LivingEntity target) {
         target.hurt(DraugrDamageTypes.draugrFire(this.level(), this, shooter), this.damage);
         if (!target.isBlocking()) {
            target.setSecondsOnFire(3);
         }
      }

      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
      }

      this.discard();
   }

   public void handleEntityEvent(byte status) {
      super.handleEntityEvent(status);
      if (status == 3) {
         this.generateBreakParticles();
      }

   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      BlockState blockState = this.level().getBlockState(blockHitResult.getBlockPos());
      blockState.onProjectileHit(this.level(), blockState, blockHitResult, this);
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
      }

      this.playIceBreakSound();
      this.discard();
   }

   private void generateParticles() {
      ParticleOptions particleEffect = ModParticles.FLAME_ATRONACH_HAND_PARTICLE;

      for(int i = 0; i < 2; ++i) {
         double offsetX = this.random.nextGaussian() * 0.2D;
         double offsetY = this.random.nextGaussian() * 0.2D;
         double offsetZ = this.random.nextGaussian() * 0.2D;
         this.level().addParticle(particleEffect, this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ, 0.0D, 0.0D, 0.0D);
      }

   }

   private void generateBreakParticles() {
      if (this.level().isClientSide) {
         for(int i = 0; i < 15; ++i) {
            double offsetX = (this.random.nextDouble() - 0.5D) * 0.5D;
            double offsetY = (this.random.nextDouble() - 0.5D) * 0.5D;
            double offsetZ = (this.random.nextDouble() - 0.5D) * 0.5D;
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LAVA.defaultBlockState()), this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ, 0.0D, 0.1D, 0.0D);
         }
      }

   }

   public void tick() {
      super.tick();
      if (this.tickCount >= 60) {
         this.discard();
      }

      BlockPos pos = this.blockPosition();
      BlockState state = this.level().getBlockState(pos);
      if (state.is(Blocks.WATER)) {
         this.freezeWater(this.level(), pos);

         for(BlockPos adjacentPos : new BlockPos[]{pos.north(), pos.south(), pos.east(), pos.west(), pos.above(), pos.below()}) {
            if (this.level().getBlockState(adjacentPos).is(Blocks.WATER)) {
               this.freezeWater(this.level(), adjacentPos);
            }
         }
      }

      HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, (x$0) -> this.canHitEntity(x$0));
      boolean bl = false;
      if (hitResult.getType() == Type.BLOCK) {
         BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
         BlockState blockState = this.level().getBlockState(blockPos);
         if (blockState.is(Blocks.NETHER_PORTAL)) {
            this.handleInsidePortal(blockPos);
            bl = true;
         } else if (blockState.is(Blocks.END_GATEWAY)) {
            BlockEntity blockEntity = this.level().getBlockEntity(blockPos);
            if (blockEntity instanceof TheEndGatewayBlockEntity && TheEndGatewayBlockEntity.canEntityTeleport(this)) {
               TheEndGatewayBlockEntity.teleportEntity(this.level(), blockPos, blockState, this, (TheEndGatewayBlockEntity)blockEntity);
            }

            bl = true;
         }
      }

      if (this.level().isClientSide) {
         this.generateParticles();
      }

      if (hitResult.getType() != Type.MISS && !bl) {
         this.onHit(hitResult);
      }

      this.checkInsideBlocks();
      Vec3 vec3d = this.getDeltaMovement();
      double d = this.getX() + vec3d.x;
      double e = this.getY() + vec3d.y;
      double f = this.getZ() + vec3d.z;
      this.updateRotation();
      float h;
      if (this.isInWater()) {
         for(int i = 0; i < 4; ++i) {
            this.level().addParticle(ParticleTypes.BUBBLE, d - vec3d.x * 0.25D, e - vec3d.y * 0.25D, f - vec3d.z * 0.25D, vec3d.x, vec3d.y, vec3d.z);
         }

         h = 0.8F;
      } else {
         h = 0.99F;
      }

      this.setDeltaMovement(vec3d.scale((double)h));
      if (!this.isNoGravity()) {
         Vec3 vec3d2 = this.getDeltaMovement();
         this.setDeltaMovement(vec3d2.x, vec3d2.y, vec3d2.z);
      }

      this.setPos(d, e, f);
   }

   private void freezeWater(Level world, BlockPos pos) {
      world.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
      if (pos != null && !this.level().isClientSide) {
         this.level().setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 3);
         ServerLevel sw = (ServerLevel)this.level();
         sw.sendParticles(ParticleTypes.SMOKE, (double)pos.getX() + 0.5D, (double)pos.getY() + 1.02D, (double)pos.getZ() + 0.5D, 6, 0.15D, 0.05D, 0.15D, 0.0D);
         this.level().playSound((Player)null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2F, 1.2F);
      }

   }

   private void playIceBreakSound() {
      Random rand = new Random();
      this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), ModSounds.FIREBOLT_IMPACT, SoundSource.HOSTILE, 0.4F + rand.nextFloat() * 0.2F, 0.8F + rand.nextFloat() * 0.4F);
   }

   protected float getGravity() {
      return 0.005F;
   }
}
