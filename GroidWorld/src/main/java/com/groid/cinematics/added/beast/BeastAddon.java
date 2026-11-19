package com.groid.cinematics.added.beast;

import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * GROID: a beast part as an armor addon (docs/proposals/ENDGAME_REWARDS.md section 11). At an anvil, armor on the left and a {@code beast_part} on the right
 * gives that piece one addon (tag {@code beast_addon}); the piece keeps all its own stats. The part's kind picks the piece and the stat, the beast's class
 * the size: head: helmet, crit chance; body: chestplate, max health; legs and arms: leggings, movement speed; tail and wing: boots, dodge chance.
 * One addon a piece. The modifier is added by event (not written into the stack's own attribute list, which would drop the armor's base stats).
 */
public final class BeastAddon {
    private BeastAddon() {}

    private static final String TAG = "beast_addon";

    private static EquipmentSlot slot(Hunt.Kind k) {
        return switch (k) {
            case HEAD -> EquipmentSlot.HEAD;
            case BODY -> EquipmentSlot.CHEST;
            case LEG_FORE, LEG_HIND -> EquipmentSlot.LEGS;
            case WING, TAIL -> EquipmentSlot.FEET;
        };
    }

    /** class: 0 lesser, 1 beast, 2 calamity. */
    private static int tier(String cls) {
        return cls.equals("calamity") ? 2 : cls.equals("lesser") ? 0 : 1;
    }

    private static Attribute attr(EquipmentSlot s) {
        return switch (s) {
            case HEAD -> ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib", "crit_chance"));
            case CHEST -> Attributes.MAX_HEALTH;
            case LEGS -> Attributes.MOVEMENT_SPEED;
            default -> ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib", "dodge_chance"));
        };
    }

    private static final double[] CRIT = {0.03, 0.05, 0.10}, HEALTH = {2, 4, 10}, SPEED = {0.02, 0.04, 0.08}, DODGE = {0.03, 0.05, 0.10};

    private static double value(EquipmentSlot s, int t) {
        return switch (s) {
            case HEAD -> CRIT[t];
            case CHEST -> HEALTH[t];
            case LEGS -> SPEED[t];
            default -> DODGE[t];
        };
    }

    @SubscribeEvent
    public static void anvil(AnvilUpdateEvent e) {
        ItemStack armor = e.getLeft(), part = e.getRight();
        if (part.getItem() != BeastLoot.PART.get() || !(armor.getItem() instanceof ArmorItem a) || !part.hasTag() || !part.getTag().contains("part")) return;
        if (armor.hasTag() && armor.getTag().contains(TAG)) return;
        EquipmentSlot s = slot(Hunt.kind(part.getTag().getString("part")));
        if (a.getEquipmentSlot() != s) return;
        ItemStack out = armor.copy();
        CompoundTag t = new CompoundTag();
        t.putString("beast", part.getTag().getString("beast"));
        t.putString("part", part.getTag().getString("part"));
        t.putInt("tier", tier(part.getTag().getString("class")));
        out.getOrCreateTag().put(TAG, t);
        e.setOutput(out);
        e.setMaterialCost(1);
        e.setCost(3);
    }

    @SubscribeEvent
    public static void modifiers(ItemAttributeModifierEvent e) {
        ItemStack st = e.getItemStack();
        if (!st.hasTag() || !st.getTag().contains(TAG) || e.getSlotType() != slotOf(st)) return;
        Attribute at = attr(e.getSlotType());
        if (at == null) return;
        int t = st.getTag().getCompound(TAG).getInt("tier");
        boolean mult = e.getSlotType() == EquipmentSlot.LEGS;
        e.addModifier(at, new AttributeModifier(UUID.nameUUIDFromBytes(("groid_beast_addon_" + e.getSlotType()).getBytes()), "Beast addon",
                value(e.getSlotType(), t), mult ? AttributeModifier.Operation.MULTIPLY_BASE : AttributeModifier.Operation.ADDITION));
    }

    private static EquipmentSlot slotOf(ItemStack st) {
        return st.getItem() instanceof ArmorItem a ? a.getEquipmentSlot() : null;
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        ItemStack st = e.getItemStack();
        if (!st.hasTag() || !st.getTag().contains(TAG)) return;
        CompoundTag t = st.getTag().getCompound(TAG);
        EquipmentSlot s = slotOf(st);
        if (s == null) return;
        int tr = t.getInt("tier");
        double v = value(s, tr);
        Component stat = switch (s) {
            case HEAD -> Component.translatable("beast_addon.crit", Math.round(v * 100));
            case CHEST -> Component.translatable("beast_addon.health", Math.round(v));
            case LEGS -> Component.translatable("beast_addon.speed", Math.round(v * 100));
            default -> Component.translatable("beast_addon.dodge", Math.round(v * 100));
        };
        ItemStack p = new ItemStack(BeastLoot.PART.get());
        p.getOrCreateTag().putString("beast", t.getString("beast"));
        p.getOrCreateTag().putString("part", t.getString("part"));
        e.getToolTip().add(Component.translatable("beast_addon.line", BeastLoot.PartItem.name(p)).withStyle(ChatFormatting.GOLD));
        e.getToolTip().add(Component.literal(" ").append(stat).withStyle(ChatFormatting.BLUE));
    }
}
