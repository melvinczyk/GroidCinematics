package com.groid.cinematics.added.mebahel.dwarven.entity.projectile;

import java.util.ArrayList;
import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerEntity;
import com.groid.cinematics.added.mebahel.dwarven.particle.ModParticles;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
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

public class SteamProjectileEntity extends ThrowableItemProjectile implements GeoEntity {
   float damage;
   private int ticksExisted = 0;
   private Vec3 previousPosition;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

   public SteamProjectileEntity(Level world, LivingEntity owner, float damage) {
      super(ModEntities.STEAM_PROJECTILE, owner, world);
      this.damage = damage;
   }

   public SteamProjectileEntity(EntityType<? extends SteamProjectileEntity> entityType, Level world) {
      super(entityType, world);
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
      return null;
   }

   protected void onHitEntity(EntityHitResult entityHitResult) {
      if (!(entityHitResult.getEntity() instanceof DwemerEntity)) {
         Entity effectList = entityHitResult.getEntity();
         if (effectList instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)effectList;
            super.onHitEntity(entityHitResult);
            target.invulnerableTime = 0;
            target.hurtTime = 0;
            target.hurt(this.damageSources().thrown(this, this.getOwner()), this.damage);
            if (!target.isBlocking()) {
               ArrayList<MobEffectInstance> effectList = new ArrayList();
               effectList.add(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, false, false));

               for(MobEffectInstance statusEffect : effectList) {
                  target.addEffect(new MobEffectInstance(statusEffect.getEffect(), statusEffect.getDuration(), statusEffect.getAmplifier(), statusEffect.isAmbient(), statusEffect.isVisible()), this.getEffectSource());
               }
            }

            this.discard();
         } else {
            effectList = entityHitResult.getEntity();
            if (effectList instanceof ItemFrame) {
               ItemFrame itemFrame = (ItemFrame)effectList;
               itemFrame.spawnAtLocation(itemFrame.getItem().getItem());
               itemFrame.spawnAtLocation((new ItemStack(Items.ITEM_FRAME)).getItem());
               itemFrame.kill();
               this.discard();
            }
         }

      }
   }

   private void generateParticles(Vec3 currentPosition) {
      if (this.level().isClientSide()) {
         ParticleOptions particleEffect = ModParticles.STEAM_PARTICLE;
         if (this.previousPosition != null) {
            Vec3 deltaPosition = currentPosition.subtract(this.previousPosition);
            double distance = deltaPosition.length();
            if (distance < 0.05D) {
               return;
            }

            int steps = (int)(distance / 0.1D);

            for(int i = 0; i <= steps; ++i) {
               double t = (double)i / (double)steps;
               Vec3 interpolatedPosition = this.previousPosition.lerp(currentPosition, t);

               for(int j = 0; j < 3; ++j) {
                  double offsetX = (this.random.nextDouble() - 0.5D) * 0.3D;
                  double offsetY = (this.random.nextDouble() - 0.5D) * 0.3D;
                  double offsetZ = (this.random.nextDouble() - 0.5D) * 0.3D;
                  this.level().addParticle(particleEffect, interpolatedPosition.x + offsetX, interpolatedPosition.y + offsetY, interpolatedPosition.z + offsetZ, 0.0D, 0.0D, 0.0D);
               }
            }
         }

         this.previousPosition = currentPosition;
      }
   }

   public void tick() {
      super.tick();
      ++this.ticksExisted;
      if (this.ticksExisted >= 15) {
         this.discard();
      }

      if (this.level().isClientSide()) {
         this.generateParticles(this.position());
      }

      HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, (x$0) -> this.canHitEntity(x$0));
      if (hitResult.getType() != Type.MISS) {
         this.onHit(hitResult);
      }

      this.checkInsideBlocks();
      Vec3 velocity = this.getDeltaMovement();
      this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
      this.updateRotation();
      this.setDeltaMovement(velocity.scale(0.99D));
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      BlockState blockState = this.level().getBlockState(blockHitResult.getBlockPos());
      blockState.onProjectileHit(this.level(), blockState, blockHitResult, this);
      this.discard();
   }
}
