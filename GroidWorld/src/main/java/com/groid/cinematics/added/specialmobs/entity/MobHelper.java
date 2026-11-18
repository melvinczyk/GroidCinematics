package com.groid.cinematics.added.specialmobs.entity;

import com.groid.cinematics.added.specialmobs.core.register.SMTags;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.entity.creeper._SpecialCreeperEntity;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.FrostWalkerEnchantment;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fluids.FluidType;

public final class MobHelper {
   private static final MobEffectInstance[] PLAGUE_EFFECTS = new MobEffectInstance[]{new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2, 0), new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2, 1), new MobEffectInstance(MobEffects.BLINDNESS, 1, 0), new MobEffectInstance(MobEffects.HUNGER, 2, 0), new MobEffectInstance(MobEffects.WEAKNESS, 1, 0), new MobEffectInstance(MobEffects.POISON, 1, 0), new MobEffectInstance(MobEffects.CONFUSION, 2, 0)};
   private static final MobEffectInstance[] WITCH_EFFECTS = new MobEffectInstance[]{new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 1), new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2, 1), new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1, -3), new MobEffectInstance(MobEffects.BLINDNESS, 1, 0), new MobEffectInstance(MobEffects.HUNGER, 2, 0), new MobEffectInstance(MobEffects.WEAKNESS, 1, 0), new MobEffectInstance(MobEffects.WITHER, 1, 0), new MobEffectInstance(MobEffects.LEVITATION, 1, 1), new MobEffectInstance(MobEffects.POISON, 1, 0)};

   @Nullable
   public static SpawnGroupData finalizeSpawn(LivingEntity entity, ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      ItemStack[] startingEquipment = captureEquipment(entity);
      ((ISpecialMob)entity).finalizeSpecialSpawn(levelAccessor, difficulty, spawnType, groupData);
      processSpawnEquipmentChanges(entity, startingEquipment, difficulty);
      return groupData;
   }

   public static ItemStack[] captureEquipment(LivingEntity entity) {
      EquipmentSlot[] slots = EquipmentSlot.values();
      ItemStack[] equipment = new ItemStack[slots.length];

      for(int i = 0; i < slots.length; ++i) {
         equipment[i] = entity.getItemBySlot(slots[i]);
      }

      return equipment;
   }

   public static void processSpawnEquipmentChanges(LivingEntity entity, ItemStack[] oldEquipment, DifficultyInstance difficulty) {
      float diffMulti = difficulty.getSpecialMultiplier();
      EquipmentSlot[] slots = EquipmentSlot.values();

      for(int i = 0; i < slots.length; ++i) {
         ItemStack newItem = entity.getItemBySlot(slots[i]);
         if (!newItem.isEmpty() && !ItemStack.matches(newItem, oldEquipment[i]) && entity.getRandom().nextFloat() < (slots[i].getType() == Type.HAND ? 0.25F : 0.5F) * diffMulti) {
            entity.setItemSlot(slots[i], EnchantmentHelper.enchantItem(entity.getRandom(), newItem, (int)(5.0F + diffMulti * (float)entity.getRandom().nextInt(18)), false));
         }
      }

   }

   public static void charge(Creeper creeper) {
      if (creeper instanceof _SpecialCreeperEntity specialCreeper) {
         specialCreeper.charge();
      } else {
         creeper.getEntityData().set(com.groid.cinematics.added.specialmobs.lib.Access.creeperPowered(), true);   // GROID: a private accessor (reflection)
      }

   }

   public static boolean isDamageSourceIneffectiveAgainstVampires(DamageSource source) {
      if (!source.is(DamageTypeTags.BYPASSES_ARMOR) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         Entity attacker = source.getEntity();
         if (!(attacker instanceof LivingEntity)) {
            return true;
         } else {
            ItemStack weapon = ((LivingEntity)attacker).getMainHandItem();
            return !isWoodenTool(weapon) && !hasSmite(weapon);
         }
      } else {
         return false;
      }
   }

   public static float getVampireDamageBonus(DamageSource source) {
      Entity attacker = source.getEntity();
      if (attacker instanceof LivingEntity) {
         ItemStack weapon = ((LivingEntity)attacker).getMainHandItem();
         return weapon.is(SMTags.Items.GARLIC) ? 4.0F : 0.0F;
      } else {
         return 0.0F;
      }
   }

   private static boolean isWoodenTool(ItemStack item) {
      if (item.isEmpty()) {
         return false;
      } else {
         return item.getItem() instanceof TieredItem && ((TieredItem)item.getItem()).getTier() == Tiers.WOOD || item.getItem() instanceof BowItem || item.getItem() instanceof CrossbowItem;
      }
   }

   private static boolean hasSmite(ItemStack item) {
      return EnchantmentHelper.getDamageBonus(item, MobType.UNDEAD) > 0.0F;
   }

   public static void pull(@Nullable Entity angler, @Nullable Entity fish, double power) {
      if (angler instanceof LivingEntity && fish instanceof LivingEntity) {
         fish.setDeltaMovement(fish.getDeltaMovement().scale(0.2D).add((angler.getX() - fish.getX()) * power, Math.min((angler.getY() - fish.getY()) * power + Math.sqrt((double)fish.distanceTo(angler)) * 0.1D, 2.0D), (angler.getZ() - fish.getZ()) * power));
         fish.hurtMarked = true;
         ((LivingEntity)angler).swing(InteractionHand.MAIN_HAND);
      }

   }

   public static void knockback(Entity source, LivingEntity target, float power, float upwardMulti) {
      knockback(source, 0.6D, target, power, upwardMulti, 0.5D);
   }

   public static void knockback(Entity source, double sourceMomentum, LivingEntity target, float power, float upwardMulti, double momentum) {
      float angle = source.getYRot() * (float)Math.PI / 180.0F;
      knockback(target, power, upwardMulti, (double)Mth.sin(angle), (double)(-Mth.cos(angle)), momentum);
      source.setDeltaMovement(source.getDeltaMovement().multiply(sourceMomentum, 1.0D, sourceMomentum));
   }

   public static void knockback(LivingEntity target, float power, float upwardMulti) {
      knockback(target, power, upwardMulti, 0.5D);
   }

   public static void knockback(LivingEntity target, float power, float upwardMulti, double momentum) {
      float angle = target.getYRot() * (float)Math.PI / 180.0F;
      knockback(target, power, upwardMulti, (double)(-Mth.sin(angle)), (double)Mth.cos(angle), momentum);
   }

   public static void knockback(LivingEntity target, float power, float upwardMulti, double forwardX, double forwardZ) {
      knockback(target, power, upwardMulti, forwardX, forwardZ, 0.5D);
   }

   public static void knockback(LivingEntity target, float power, float upwardMulti, double forwardX, double forwardZ, double momentum) {
      LivingKnockBackEvent event = power < 0.0F ? ForgeHooks.onLivingKnockBack(target, -power * 0.5F, -forwardX, -forwardZ) : ForgeHooks.onLivingKnockBack(target, power * 0.5F, forwardX, forwardZ);
      if (!event.isCanceled()) {
         power = (float)((double)event.getStrength() * (1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
         if (power > 0.0F) {
            target.hasImpulse = true;
            Vec3 v = target.getDeltaMovement().scale(momentum);
            Vec3 vKB = (new Vec3(-event.getRatioX(), 0.0D, -event.getRatioZ())).normalize().scale((double)power);
            double vY = v.y + (double)(power * upwardMulti);
            target.setDeltaMovement(v.x + vKB.x, target.onGround() ? Math.max(0.2D, vY) : vY, v.z + vKB.z);
            target.hurtMarked = true;
         }

      }
   }

   public static void causeLifeLoss(LivingEntity target, float amount) {
      float currentHealth = target.getHealth();
      if (currentHealth > 1.0F) {
         target.setHealth(Math.max(1.0F, currentHealth - amount));
      }

   }

   public static void stealLife(LivingEntity attacker, LivingEntity target, float amount) {
      float currentHealth = target.getHealth();
      if (currentHealth > 1.0F) {
         float newHealth = Math.max(1.0F, currentHealth - amount);
         target.setHealth(newHealth);
         attacker.heal(currentHealth - newHealth);
      }

   }

   public static ItemStack stealRandomFood(Player player) {
      ArrayList<Integer> foodSlots = new ArrayList();

      for(int slot = 0; slot < player.getInventory().getContainerSize(); ++slot) {
         ItemStack item = player.getInventory().getItem(slot);
         if (!item.isEmpty() && item.getItem().getFoodProperties(item, (LivingEntity)null) != null) {
            foodSlots.add(slot);
         }
      }

      return !foodSlots.isEmpty() ? player.getInventory().removeItem(foodSlots.get(player.getRandom().nextInt(foodSlots.size())), 1) : ItemStack.EMPTY;
   }

   public static void stealBuffEffect(LivingEntity attacker, LivingEntity target) {
      if (!attacker.level().isClientSide()) {
         for(MobEffectInstance potion : target.getActiveEffects()) {
            if (potion != null && potion.getEffect().getCategory() != MobEffectCategory.HARMFUL && potion.getAmplifier() >= 0) {
               target.removeEffect(potion.getEffect());
               attacker.addEffect(new MobEffectInstance(potion.getEffect(), Math.max(potion.getDuration(), 200), potion.getAmplifier()));
               return;
            }
         }
      }

   }

   public static void removeNightVision(LivingEntity target) {
      target.removeEffect(MobEffects.NIGHT_VISION);
   }

   public static void applyPlagueEffect(LivingEntity target, RandomSource random) {
      applyEffectFromTemplate(target, PLAGUE_EFFECTS[random.nextInt(PLAGUE_EFFECTS.length - (Config.MAIN.GENERAL.enableNausea.get() ? 0 : 1))]);
   }

   public static void applyWitchSpiderEffect(LivingEntity target, RandomSource random, boolean includePoison) {
      applyEffectFromTemplate(target, WITCH_EFFECTS[random.nextInt(WITCH_EFFECTS.length - (includePoison ? 0 : 1))]);
   }

   public static void applyEffect(LivingEntity target, MobEffect effect) {
      applyEffect(target, effect, 1, 1.0F);
   }

   public static void applyEffect(LivingEntity target, MobEffect effect, int level) {
      applyEffect(target, effect, level, 1.0F);
   }

   public static void applyEffect(LivingEntity target, MobEffect effect, float durationMulti) {
      applyEffect(target, effect, 1, durationMulti);
   }

   public static void applyEffect(LivingEntity target, MobEffect effect, int level, float durationMulti) {
      applyEffect(target, effect, level, effect.isInstantenous() ? 1 : (int)((float)defaultEffectDuration(target.level().getDifficulty()) * durationMulti));
   }

   public static void applyDurationEffect(LivingEntity target, MobEffect effect, int duration) {
      applyEffect(target, effect, 1, duration);
   }

   public static void applyEffect(LivingEntity target, MobEffect effect, int level, int duration) {
      target.addEffect(new MobEffectInstance(effect, duration, level - 1));
   }

   public static void applyEffectFromTemplate(LivingEntity target, MobEffectInstance template) {
      applyEffectFromTemplate(target, template, defaultEffectDuration(target.level().getDifficulty()));
   }

   public static void applyEffectFromTemplate(LivingEntity target, MobEffectInstance template, int baseDuration) {
      target.addEffect(new MobEffectInstance(template.getEffect(), template.getEffect().isInstantenous() ? 1 : baseDuration * template.getDuration(), template.getAmplifier()));
   }

   public static AbstractArrow tipPlagueArrow(AbstractArrow arrow, RandomSource random) {
      return tipArrowFromTemplate(arrow, PLAGUE_EFFECTS[random.nextInt(PLAGUE_EFFECTS.length - (Config.MAIN.GENERAL.enableNausea.get() ? 0 : 1))]);
   }

   public static AbstractArrow tipArrow(AbstractArrow arrow, MobEffect effect) {
      return tipArrow(arrow, effect, 1, 1.0F);
   }

   public static AbstractArrow tipArrow(AbstractArrow arrow, MobEffect effect, int level) {
      return tipArrow(arrow, effect, level, 1.0F);
   }

   public static AbstractArrow tipArrow(AbstractArrow arrow, MobEffect effect, float durationMulti) {
      return tipArrow(arrow, effect, 1, durationMulti);
   }

   public static AbstractArrow tipArrow(AbstractArrow arrow, MobEffect effect, int level, float durationMulti) {
      return tipArrow(arrow, effect, level, effect.isInstantenous() ? 1 : (int)((float)defaultEffectDuration(arrow.level().getDifficulty()) * durationMulti));
   }

   public static AbstractArrow tipArrow(AbstractArrow arrow, MobEffect effect, int level, int duration) {
      if (arrow instanceof Arrow arrow1) {
         arrow1.addEffect(new MobEffectInstance(effect, duration, level - 1));
      }

      return arrow;
   }

   public static AbstractArrow tipArrowFromTemplate(AbstractArrow arrow, MobEffectInstance template) {
      return tipArrowFromTemplate(arrow, template, defaultEffectDuration(arrow.level().getDifficulty()));
   }

   public static AbstractArrow tipArrowFromTemplate(AbstractArrow arrow, MobEffectInstance template, int baseDuration) {
      if (arrow instanceof Arrow arrow1) {
         arrow1.addEffect(new MobEffectInstance(template.getEffect(), template.getEffect().isInstantenous() ? 1 : baseDuration * template.getDuration(), template.getAmplifier()));
      }

      return arrow;
   }

   public static ItemStack tridentWithEffect(MobEffect effect, int level, int duration) {
      ItemStack trident = new ItemStack(Items.TRIDENT);
      CompoundTag stackTag = trident.getOrCreateTag();
      CompoundTag modTag = new CompoundTag();
      CompoundTag effectTag = new CompoundTag();
      MobEffectInstance instance = new MobEffectInstance(effect, duration, level - 1);
      instance.save(effectTag);
      modTag.put("TridentEffect", effectTag);
      stackTag.put("SpecialMobsData", modTag);
      return trident;
   }

   @Nullable
   public static MobEffectInstance getTridentEffect(ItemStack tridentStack) {
      if (tridentStack.getItem() != Items.TRIDENT) {
         return null;
      } else {
         if (tridentStack.hasTag() && NBTHelper.containsCompound(tridentStack.getOrCreateTag(), "SpecialMobsData")) {
            CompoundTag modTag = tridentStack.getTag().getCompound("SpecialMobsData");
            if (NBTHelper.containsCompound(modTag, "TridentEffect")) {
               return MobEffectInstance.load(modTag.getCompound("TridentEffect"));
            }
         }

         return null;
      }
   }

   public static int defaultEffectDuration(Difficulty difficulty) {
      short var10000;
      switch (difficulty) {
         case PEACEFUL:
         case EASY:
            var10000 = 60;
            break;
         case NORMAL:
            var10000 = 140;
            break;
         default:
            var10000 = 300;
      }

      return var10000;
   }

   public static boolean tryBlockAttack(LivingEntity blocker, DamageSource source, boolean needsShield) {
      if (!blocker.level().isClientSide() && !blocker.isInvulnerableTo(source) && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
         if (blocker.getRandom().nextFloat() >= 0.33F) {
            Entity attacker = source.getEntity();
            if (attacker == null || blocker.distanceToSqr(attacker) < 36.0D) {
               return false;
            }
         }

         Entity entity = source.getDirectEntity();
         if (entity instanceof AbstractArrow) {
            AbstractArrow arrow = (AbstractArrow)entity;
            if (arrow.getPierceLevel() > 0) {
               return false;
            }
         }

         InteractionHand shieldHand = InteractionHand.OFF_HAND;
         ItemStack shield = blocker.getItemInHand(shieldHand);
         if (needsShield && (shield.isEmpty() || !shield.canPerformAction(ToolActions.SHIELD_BLOCK))) {
            shieldHand = InteractionHand.MAIN_HAND;
            shield = blocker.getItemInHand(shieldHand);
            if (shield.isEmpty() || !shield.canPerformAction(ToolActions.SHIELD_BLOCK)) {
               return false;
            }
         }

         Vec3 sourcePos = source.getSourcePosition();
         if (sourcePos != null) {
            Vec3 lookVec = blocker.getViewVector(1.0F);
            Vec3 targetVec = sourcePos.vectorTo(blocker.position()).normalize();
            targetVec = new Vec3(targetVec.x, 0.0D, targetVec.z);
            if (targetVec.dot(lookVec) < 0.0D) {
               blocker.level().playSound((Player)null, blocker.getX() + 0.5D, blocker.getY(), blocker.getZ() + 0.5D, SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.9F, 1.0F);
               if (needsShield && entity instanceof Player) {
                  Player player = (Player)entity;
                  maybeDestroyShield(blocker, shield, shieldHand, player.getMainHandItem());
               }

               if (!source.is(DamageTypeTags.IS_PROJECTILE) && entity instanceof LivingEntity) {
                  ((LivingEntity)entity).knockback(0.5D, blocker.getX() - entity.getX(), blocker.getZ() - entity.getZ());
                  entity.hurtMarked = true;
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void maybeDestroyShield(LivingEntity blocker, ItemStack shield, InteractionHand shieldHand, ItemStack weapon) {
      if (!weapon.isEmpty() && !shield.isEmpty() && weapon.getItem() instanceof AxeItem && shield.getItem() == Items.SHIELD && blocker.getRandom().nextFloat() < 0.25F - (float)EnchantmentHelper.getBlockEfficiency(blocker) * 0.05F) {
         blocker.level().playSound((Player)null, blocker.getX() + 0.5D, blocker.getY(), blocker.getZ() + 0.5D, SoundEvents.SHIELD_BREAK, SoundSource.NEUTRAL, 0.9F, 1.0F);
         blocker.broadcastBreakEvent(shieldHand);
         blocker.setItemInHand(shieldHand, ItemStack.EMPTY);
      }

   }

   public static void floatInFluid(Entity entity, double acceleration, FluidType fluidType) {
      if (entity.tickCount > 1 && entity.getFluidTypeHeight(fluidType) > 0.0D) {
         if (CollisionContext.of(entity).isAbove(LiquidBlock.STABLE_SHAPE, entity.blockPosition(), true) && entity.level().getFluidState(entity.blockPosition().above()).getFluidType() != fluidType) {
            entity.setOnGround(true);
         } else {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5D).add(0.0D, acceleration, 0.0D));
         }
      }

   }

   public static void updateFrostWalker(LivingEntity entity, BlockPos pos) {
      updateFrostWalker(entity, pos, 1);
   }

   public static void updateFrostWalker(LivingEntity entity, BlockPos pos, int level) {
      boolean actualOnGround = entity.onGround();
      entity.setOnGround(true);
      FrostWalkerEnchantment.onEntityMoved(entity, entity.level(), pos, level);
      entity.setOnGround(actualOnGround);
   }

   public static void hopOnFluid(Entity entity) {
      if (entity.tickCount > 1 && entity.level().random.nextInt(10) == 0 && CollisionContext.of(entity).isAbove(LiquidBlock.STABLE_SHAPE, entity.blockPosition(), true) && entity.level().getFluidState(entity.blockPosition()).is(FluidTags.WATER) && !entity.level().getFluidState(entity.blockPosition().above()).is(FluidTags.WATER)) {
         BlockState block = entity.level().getBlockState(entity.blockPosition());
         if (!block.isAir() && !block.isSolid() && !block.getFluidState().isEmpty()) {
            BlockEntity blockEntity = block.hasBlockEntity() ? entity.level().getExistingBlockEntity(entity.blockPosition()) : null;
            Block.dropResources(block, entity.level(), entity.blockPosition(), blockEntity);
            entity.level().setBlock(entity.blockPosition(), Blocks.WATER.defaultBlockState(), 3);
         }

         entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5D).add(0.0D, 0.4D, 0.0D));
      }

   }

   public static void hopOntoShore(Entity entity, TagKey<Fluid> fluidTag) {
      if (entity.tickCount > 1 && entity.level().random.nextInt(10) == 0 && CollisionContext.of(entity).isAbove(LiquidBlock.STABLE_SHAPE, entity.blockPosition(), true) && !entity.level().getFluidState(entity.blockPosition().above()).is(fluidTag)) {
         for(Direction dir : Plane.HORIZONTAL) {
            BlockState neighborState = entity.level().getBlockState(entity.blockPosition().relative(dir));
            if (neighborState.isSolid() && entity.getDirection() == dir) {
               entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5D).add(0.0D, 0.4D, 0.0D));
            }
         }
      }

   }

   public static boolean placeBlock(Entity entity, BlockPos pos, BlockState block) {
      return placeBlock(entity, pos, block, 3);
   }

   public static boolean placeBlock(Entity entity, BlockPos pos, Direction direction, BlockState block) {
      return placeBlock(entity, pos, direction, block, 3);
   }

   public static boolean placeBlock(Entity entity, BlockPos pos, BlockState block, int updateFlags) {
      return placeBlock(entity, pos, Direction.UP, block, updateFlags);
   }

   public static boolean placeBlock(Entity entity, BlockPos pos, Direction direction, BlockState block, int updateFlags) {
      if (canPlaceBlock(entity, pos, direction)) {
         entity.level().setBlock(pos, block, updateFlags);
         return true;
      } else {
         return false;
      }
   }

   public static boolean canPlaceBlock(Entity entity, BlockPos pos) {
      return canPlaceBlock(entity, pos, Direction.UP);
   }

   public static boolean canPlaceBlock(Entity entity, BlockPos pos, Direction direction) {
      return !ForgeEventFactory.onBlockPlace(entity, BlockSnapshot.create(entity.level().dimension(), entity.level(), pos), direction);
   }
}
