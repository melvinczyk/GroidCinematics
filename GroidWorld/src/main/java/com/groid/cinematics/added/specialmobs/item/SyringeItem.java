package com.groid.cinematics.added.specialmobs.item;

import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class SyringeItem extends Item {
   public SyringeItem() {
      super((new Item.Properties()).stacksTo(1).rarity(Rarity.UNCOMMON).defaultDurability(5).setNoRepair());
   }


   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack usedItem = player.getItemInHand(hand);
      if (!level.isClientSide) {
         if (player.getCooldowns().isOnCooldown(usedItem.getItem())) {
            return InteractionResultHolder.pass(usedItem);
         } else {
            MobHelper.applyEffect(player, MobEffects.MOVEMENT_SPEED, 3, 300);
            MobHelper.applyEffect(player, MobEffects.DOLPHINS_GRACE, 1, 300);
            if (Config.MAIN.GENERAL.enableNausea.get()) {
               MobHelper.applyEffect(player, MobEffects.CONFUSION, 1, 200);
            }

            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.9F, 1.0F);
            usedItem.hurtAndBreak(1, player, (entity) -> entity.broadcastBreakEvent(hand));
            if (!player.isCreative()) {
               player.getCooldowns().addCooldown(usedItem.getItem(), 600);
            }

            return InteractionResultHolder.success(usedItem);
         }
      } else {
         return InteractionResultHolder.fail(usedItem);
      }
   }

   public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand hand) {
      if (livingEntity instanceof Creeper creeper) {
         if (!creeper.isPowered()) {
            if (player.getCooldowns().isOnCooldown(itemStack.getItem())) {
               return InteractionResult.PASS;
            }

            MobHelper.charge(creeper);
            livingEntity.level().playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.9F, 1.0F);
            itemStack.hurtAndBreak(1, player, (entity) -> entity.broadcastBreakEvent(hand));
            if (!player.isCreative()) {
               player.getCooldowns().addCooldown(itemStack.getItem(), 600);
            }

            return InteractionResult.sidedSuccess(player.level().isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   public boolean isEnchantable(ItemStack itemStack) {
      return false;
   }

   public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
      return false;
   }

   public boolean isEvenALittleBitEnchantable(ItemStack stack, Supplier<Supplier<Object>> objectSupplierSupplier) {
      return false;
   }
}
