package com.groid.cinematics.added.mebahel.draugr.entity.projectile;

import java.util.ArrayList;
import com.groid.cinematics.added.mebahel.draugr.damage_type.DraugrDamageTypes;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.particle.ModParticles;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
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

public class FrostbiteProjectileEntity extends ThrowableItemProjectile implements GeoEntity {
   float damage;
   private int ticksExisted = 0;
   private Vec3 previousPosition;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

   public FrostbiteProjectileEntity(Level world, LivingEntity owner, float damage) {
      super(ModEntities.FROSTBITE_PROJECTILE, owner, world);
      this.damage = damage;
   }

   public FrostbiteProjectileEntity(Level world, float damage) {
      super(ModEntities.FROSTBITE_PROJECTILE, world);
      this.damage = damage;
   }

   public FrostbiteProjectileEntity(EntityType<? extends FrostbiteProjectileEntity> entityType, Level world) {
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
      return Items.SNOWBALL;
   }

   protected void onHitEntity(EntityHitResult entityHitResult) {
      Entity effectList = entityHitResult.getEntity();
      if (effectList instanceof LivingEntity target) {
         super.onHitEntity(entityHitResult);
         target.hurt(DraugrDamageTypes.draugrFrost(this.level(), this, this.getOwner()), this.damage);
         if (!target.isBlocking()) {
            ArrayList<MobEffectInstance> effectList = new ArrayList();
            effectList.add(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, false, false));
            target.setTicksFrozen(200);

            for(MobEffectInstance statusEffect : effectList) {
               target.addEffect(new MobEffectInstance(statusEffect.getEffect(), statusEffect.getDuration(), statusEffect.getAmplifier(), statusEffect.isAmbient(), statusEffect.isVisible()), this.getEffectSource());
            }
         }

         this.discard();
      } else {
         effectList = entityHitResult.getEntity();
         if (effectList instanceof ItemFrame itemFrame) {
            itemFrame.spawnAtLocation(itemFrame.getItem().getItem());
            itemFrame.spawnAtLocation((new ItemStack(Items.ITEM_FRAME)).getItem());
            itemFrame.kill();
            this.discard();
         }
      }

   }

   private void generateParticles(Vec3 currentPosition) {
      if (this.level().isClientSide()) {
         ParticleOptions particleEffect = ModParticles.SNOWFLAKE_PARTICLE;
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

      if (this.level().isClientSide()) {
         if (this.previousPosition == null) {
            this.previousPosition = this.position().subtract(this.getDeltaMovement());
         }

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

   private void freezeWater(Level world, BlockPos pos) {
      world.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
      world.playSound((Player)null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.5F, 1.0F);
      this.discard();
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      BlockState blockState = this.level().getBlockState(blockHitResult.getBlockPos());
      blockState.onProjectileHit(this.level(), blockState, blockHitResult, this);
      this.discard();
   }
}
