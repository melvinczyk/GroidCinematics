package com.groid.cinematics.added.soulslike.nightlord.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.groid.cinematics.added.soulslike.nightlord.attack.AttackEffects;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class DarkMoonGreatswordItem
extends SwordItem {
    private static final int LANES = 5;
    private static final double REACH = 40.0;
    private static final String CHARGES_USED_TAG = "DarkMoonCharges";
    private static final int BETWEEN_CHARGES_TICKS = 10;
    private static final float ATTACK_SPEED = -2.8f;
    private static final String[] LORE = new String[]{"The country lay in ruin. The man who once was knight had challenged the hero, but he too was no match.", "He fell, just another body in a great pile. But eventually he awoke, crawling out from underneath the others.", "Though he had failed to protect anything or anyone, he yet lived. And so he cursed the world.", "It was the dead of night, and from the sky poured down a great rain."};

    public DarkMoonGreatswordItem() {
        super((Tier)Tiers.NETHERITE, 4, -2.8f, new Item.Properties().fireResistant().rarity(Rarity.EPIC));
    }

    public int getMaxDamage(ItemStack stack) {
        return (Integer)NightLordConfig.SWORD_DURABILITY.get();
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getAttributeModifiers(slot, stack);
        }
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", (Double)NightLordConfig.SWORD_DAMAGE.get() - 1.0, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", (double)-2.8f, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown((Item)this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            int element = 1 + player.getRandom().nextInt(4);
            AttackEffects.spawnElementWavesFromPlayer(player, element, 5, 40.0, (Double)NightLordConfig.SWORD_WAVE_DAMAGE.get());
            DarkMoonGreatswordItem.playCue(serverLevel, player, "slb.lothran.player_light_wave2");
            int used = stack.getOrCreateTag().getInt(CHARGES_USED_TAG) + 1;
            if (used >= (Integer)NightLordConfig.SWORD_CHARGES.get()) {
                stack.getOrCreateTag().putInt(CHARGES_USED_TAG, 0);
                player.getCooldowns().addCooldown((Item)this, (Integer)NightLordConfig.SWORD_COOLDOWN_SECONDS.get() * 20);
            } else {
                stack.getOrCreateTag().putInt(CHARGES_USED_TAG, used);
                player.getCooldowns().addCooldown((Item)this, 10);
            }
        }
        player.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(stack, (boolean)level.isClientSide());
    }

    private static void playCue(ServerLevel level, Player player, String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : LORE) {
            lines.add((Component)Component.literal((String)line).withStyle(ChatFormatting.WHITE));
        }
        lines.add((Component)Component.empty());
        lines.add((Component)Component.translatable((String)"item.groidcinematics.dark_moon_greatsword.ability").withStyle(ChatFormatting.AQUA));
        int charges = (Integer)NightLordConfig.SWORD_CHARGES.get();
        int left = charges - stack.getOrCreateTag().getInt(CHARGES_USED_TAG);
        lines.add((Component)Component.translatable((String)"item.groidcinematics.dark_moon_greatsword.charges", (Object[])new Object[]{left, charges, NightLordConfig.SWORD_COOLDOWN_SECONDS.get()}).withStyle(ChatFormatting.DARK_AQUA));
    }
}

