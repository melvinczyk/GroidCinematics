package com.groid.cinematics.added.dodo.entity.effect;

import com.groid.cinematics.added.dodo.init.ModEntities;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityWitherBreath extends Entity {
   private final LivingEntity owner;
   private int lifeTicks = 60;
   private static final float SPEED = 0.1F;
   private static final float RADIUS = 1.5F;

   public EntityWitherBreath(EntityType<?> type, Level level) {
      super(type, level);
      this.owner = null;
   }

   public EntityWitherBreath(Level level, LivingEntity owner) {
      super((EntityType)ModEntities.WITHERBREATH.get(), level);
      this.owner = owner;
      this.setPos(owner.getX(), owner.getEyeY() - 0.2D, owner.getZ());
      Vec3 look = owner.getLookAngle().normalize().scale((double)0.1F);
      this.setDeltaMovement(look);
   }

   public EntityWitherBreath(Level level, LivingEntity owner, Vec3 startPos, Vec3 velocity) {
      super((EntityType)ModEntities.WITHERBREATH.get(), level);
      this.owner = owner;
      this.setPos(startPos.x, startPos.y, startPos.z);
      this.setDeltaMovement(velocity);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
         this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), -0.1D, 0.0D, 0.0D);
         this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0.1D, 0.0D, 0.0D);
      } else {
         Vec3 motion = this.getDeltaMovement();
         Vec3 gravity = new Vec3(0.0D, -0.002D, 0.0D);
         this.setDeltaMovement(motion.add(gravity));
         this.setPos(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
         BlockPos blockPos = this.blockPosition();
         BlockState blockState = this.level().getBlockState(blockPos);
         if (!blockState.isAir() && !blockState.getCollisionShape(this.level(), blockPos).isEmpty()) {
            Block block = blockState.getBlock();
            Set<Block> destructibleBlocks = Set.of(Blocks.DRIPSTONE_BLOCK, Blocks.STONE, Blocks.COBBLESTONE, Blocks.COBBLED_DEEPSLATE, Blocks.MOSSY_COBBLESTONE, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.ACACIA_PLANKS, Blocks.BAMBOO_PLANKS, Blocks.CHERRY_PLANKS, Blocks.BIRCH_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.JUNGLE_PLANKS, Blocks.MANGROVE_PLANKS, Blocks.OAK_LOG, Blocks.OAK_FENCE, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.OAK_WOOD, Blocks.SPRUCE_LOG, Blocks.SPRUCE_FENCE, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_WOOD, Blocks.ACACIA_LOG, Blocks.ACACIA_FENCE, Blocks.ACACIA_STAIRS, Blocks.ACACIA_SLAB, Blocks.ACACIA_WOOD, Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_FENCE, Blocks.BAMBOO_STAIRS, Blocks.BAMBOO_SLAB, Blocks.CHERRY_LOG, Blocks.CHERRY_FENCE, Blocks.CHERRY_STAIRS, Blocks.CHERRY_SLAB, Blocks.CHERRY_WOOD, Blocks.BIRCH_LOG, Blocks.BIRCH_FENCE, Blocks.BIRCH_STAIRS, Blocks.BIRCH_SLAB, Blocks.BIRCH_WOOD, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_FENCE, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_WOOD, Blocks.JUNGLE_LOG, Blocks.JUNGLE_FENCE, Blocks.JUNGLE_STAIRS, Blocks.JUNGLE_SLAB, Blocks.JUNGLE_WOOD, Blocks.MANGROVE_LOG, Blocks.MANGROVE_FENCE, Blocks.MANGROVE_STAIRS, Blocks.MANGROVE_SLAB, Blocks.MANGROVE_WOOD, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_ACACIA_LOG, Blocks.STRIPPED_CHERRY_LOG, Blocks.STRIPPED_BIRCH_LOG, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.STRIPPED_JUNGLE_LOG, Blocks.STRIPPED_MANGROVE_LOG, Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.BAMBOO, Blocks.CHERRY_LEAVES, Blocks.BIRCH_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.MANGROVE_LEAVES, Blocks.GRASS, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.GLASS_PANE, Blocks.PINK_STAINED_GLASS, Blocks.PINK_WOOL, Blocks.PINK_STAINED_GLASS_PANE, Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.LIGHT_BLUE_WOOL, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, Blocks.LIME_STAINED_GLASS, Blocks.LIME_WOOL, Blocks.LIME_STAINED_GLASS_PANE, Blocks.WHITE_STAINED_GLASS, Blocks.WHITE_WOOL, Blocks.WHITE_STAINED_GLASS_PANE, Blocks.BLACK_STAINED_GLASS, Blocks.BLACK_WOOL, Blocks.BLACK_STAINED_GLASS_PANE, Blocks.BLUE_STAINED_GLASS, Blocks.BLUE_WOOL, Blocks.BLUE_STAINED_GLASS_PANE, Blocks.GRAY_STAINED_GLASS, Blocks.GRAY_WOOL, Blocks.GRAY_STAINED_GLASS_PANE, Blocks.GREEN_STAINED_GLASS, Blocks.GREEN_WOOL, Blocks.GREEN_STAINED_GLASS_PANE, Blocks.RED_STAINED_GLASS, Blocks.RED_WOOL, Blocks.RED_STAINED_GLASS_PANE, Blocks.ORANGE_STAINED_GLASS, Blocks.ORANGE_WOOL, Blocks.ORANGE_STAINED_GLASS_PANE, Blocks.LIGHT_GRAY_STAINED_GLASS, Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, Blocks.PURPLE_STAINED_GLASS, Blocks.PURPLE_WOOL, Blocks.PURPLE_STAINED_GLASS_PANE, Blocks.MAGENTA_STAINED_GLASS, Blocks.MAGENTA_WOOL, Blocks.MAGENTA_STAINED_GLASS_PANE, Blocks.CYAN_STAINED_GLASS, Blocks.CYAN_WOOL, Blocks.CYAN_STAINED_GLASS_PANE, Blocks.YELLOW_STAINED_GLASS, Blocks.YELLOW_WOOL, Blocks.YELLOW_STAINED_GLASS_PANE, Blocks.BROWN_STAINED_GLASS, Blocks.BROWN_WOOL, Blocks.BROWN_STAINED_GLASS_PANE);
            if (destructibleBlocks.contains(block)) {
               this.level().destroyBlock(blockPos, false);
               SoundType soundType = blockState.getSoundType();
               this.level().playSound((Player)null, blockPos, soundType.getBreakSound(), SoundSource.BLOCKS, 0.5F, 1.0F);
            }

            this.discard();
         } else {
            AABB area = this.getBoundingBox().inflate(1.5D);
            List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, area, (e) -> e != this.owner);
            DamageSource magicSource = this.level().damageSources().indirectMagic(this, this.owner);

            for(LivingEntity entity : entities) {
               if (entity instanceof Player) {
                  Player player = (Player)entity;
                  if (player.isBlocking()) {
                     ItemStack shield = player.getUseItem();
                     if (shield.is(Items.SHIELD)) {
                        shield.hurtAndBreak(2, player, (p) -> p.broadcastBreakEvent(InteractionHand.OFF_HAND));
                     }

                     this.level().playSound((Player)null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.3F, 1.0F);
                     this.discard();
                     return;
                  }
               }

               if (!entity.isInvulnerableTo(magicSource)) {
                  entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 1));
                  entity.hurt(magicSource, 5.0F);
               }
            }

            --this.lifeTicks;
            if (this.lifeTicks <= 0) {
               this.discard();
            }

         }
      }
   }

   protected void defineSynchedData() {
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
