package com.groid.cinematics.added.devourer.item;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.event.DogSummonGuard;
import com.groid.cinematics.added.devourer.network.SyncedCommonConfig;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class DevourerSummonItem
extends Item {
    public DevourerSummonItem(Item.Properties properties) {
        super(properties);
    }

    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.tooltip1").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
        tooltip.add((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.tooltip2").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
        tooltip.add((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.lure").withStyle(new ChatFormatting[]{ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC}));
        if (SyncedCommonConfig.getBoolean(DogConfig.COMMON.consumeSummonItem)) {
            tooltip.add((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.consumed").withStyle(ChatFormatting.DARK_GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        boolean requireSky;
        ItemStack stack = player.getItemInHand(hand);
        List allowed = (List)DogConfig.COMMON.summonableDimensions.get();
        if (!allowed.isEmpty() && !allowed.contains(level.dimension().location().toString())) {
            if (level.isClientSide) {
                player.displayClientMessage((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.wrong_dimension"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        DimensionType type = level.dimensionType();
        boolean skyless = !type.hasSkyLight() || type.hasCeiling();
        boolean bl = requireSky = (Boolean)DogConfig.COMMON.requireOpenSky.get() != false && !skyless;
        if (requireSky && !level.canSeeSky(player.blockPosition().above())) {
            if (level.isClientSide) {
                player.displayClientMessage((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.no_sky"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (DogSummonGuard.summonInProgress((Level)serverLevel)) {
                player.displayClientMessage((Component)Component.translatable((String)"item.groidcinematics.cosmic_worm.already_summoned"), true);
                return InteractionResultHolder.fail(stack);
            }
            CosmicWormRitualEntity ritual = (CosmicWormRitualEntity)((EntityType)ModEntities.RITUAL.get()).create((Level)serverLevel);
            if (ritual == null) {
                return InteractionResultHolder.fail(stack);
            }
            ritual.setSummoner(player.position());
            serverLevel.addFreshEntity((Entity)ritual);
            level.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0f, 0.5f);
            if (!player.getAbilities().instabuild && ((Boolean)DogConfig.COMMON.consumeSummonItem.get()).booleanValue()) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, (boolean)level.isClientSide);
    }
}

