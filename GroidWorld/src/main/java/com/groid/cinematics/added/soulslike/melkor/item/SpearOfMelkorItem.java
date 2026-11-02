package com.groid.cinematics.added.soulslike.melkor.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttackEffects;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SpearOfMelkorItem
extends SwordItem {
    private static final float ATTACK_SPEED = -2.8f;
    private static final int WAVE_COOLDOWN_TICKS = 60;
    private static final String CHARGES_TAG = "SpearWaveCharges";
    private static final double PILLAR_SEARCH = 30.0;
    private static final String[] LORE = new String[]{"Melkor was cursed with the ability to open temporary cracks into another dimension, a realm of endless flame and grotesque inhabitants.", "", "During an accident, his mother was drawn through one such portal and vanished.", "", "Knowing that time passes there at a much slower pace, Melkor never ceased his search, believing her still alive somewhere beyond."};

    public SpearOfMelkorItem() {
        super((Tier)Tiers.NETHERITE, 4, -2.8f, new Item.Properties().fireResistant());
    }

    public int getMaxDamage(ItemStack stack) {
        return (Integer)MelkorConfig.SPEAR_DURABILITY.get();
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) {
            return super.getAttributeModifiers(slot, stack);
        }
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", (Double)MelkorConfig.SPEAR_DAMAGE.get() - 1.0, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", (double)-2.8f, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (player.getCooldowns().isOnCooldown((Item)this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!this.castFirePillar(level, player)) {
                return InteractionResultHolder.pass(stack);
            }
            player.getCooldowns().addCooldown((Item)this, (Integer)MelkorConfig.SPEAR_PILLAR_COOLDOWN.get() * 20);
        } else {
            MelkorAttackEffects.spawnPlayerFireWave(level, player, 3.0);
            int used = stack.getOrCreateTag().getInt(CHARGES_TAG) + 1;
            if (used >= (Integer)MelkorConfig.SPEAR_WAVE_CHARGES.get()) {
                stack.getOrCreateTag().putInt(CHARGES_TAG, 0);
                player.getCooldowns().addCooldown((Item)this, (Integer)MelkorConfig.SPEAR_WAVE_COOLDOWN.get() * 20);
            } else {
                stack.getOrCreateTag().putInt(CHARGES_TAG, used);
                player.getCooldowns().addCooldown((Item)this, 60);
            }
        }
        player.swing(hand, true);
        stack.hurtAndBreak(1, (LivingEntity)player, p -> p.broadcastBreakEvent(hand));
        return InteractionResultHolder.consume(stack);
    }

    private boolean castFirePillar(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 dir = player.getLookAngle();
        for (double step = 1.0; step <= 30.0; step += 1.0) {
            Vec3 at = eye.add(dir.scale(step));
            AABB box = new AABB(at, at).inflate(5.0);
            List found = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && !(e instanceof Player));
            if (found.isEmpty()) continue;
            LivingEntity victim = (LivingEntity)found.get(0);
            MelkorAttackEffects.spawnPlayerFirePillar(level, player, victim.position());
            return true;
        }
        return false;
    }

    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : LORE) {
            lines.add((Component)Component.literal((String)line).withStyle(ChatFormatting.GRAY));
        }
        lines.add((Component)Component.empty());
        lines.add((Component)Component.literal((String)"Right-Click in Offhand: Unleash Flame Wave").withStyle(ChatFormatting.GOLD));
        lines.add((Component)Component.literal((String)"Sneak + Right-Click: Face mob to summon Fire Pillar").withStyle(ChatFormatting.GOLD));
    }
}

