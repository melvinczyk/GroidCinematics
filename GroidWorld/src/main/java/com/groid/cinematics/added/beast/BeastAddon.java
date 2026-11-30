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
 * the size. Where it fits: {@link #fits}; the stat follows the piece: helmet crit chance, chestplate max health, leggings movement speed, boots dodge chance.
 * One addon a piece; a new part replaces the old. The modifier is added by event (not written into the stack's own attribute list, which would drop the armor's base stats).
 */
public final class BeastAddon {
    private BeastAddon() {}

    private static final String TAG = "beast_addon";

    /** Where a part may be worn (owner 2026-11-29): a head on the helmet; arms, the body, wings and tails on the chestplate; legs on the leggings or the boots. */
    static boolean fits(Hunt.Kind k, EquipmentSlot s) {
        return switch (k) {
            case HEAD -> s == EquipmentSlot.HEAD;
            case LEG_FORE, BODY, WING, TAIL -> s == EquipmentSlot.CHEST;
            case LEG_HIND -> s == EquipmentSlot.LEGS || s == EquipmentSlot.FEET;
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

    /** Extra armor points per worn part, by class (lesser, beast; calamity parts are not worn). */
    private static final double[] ARMOR_PTS = {1, 2, 0};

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
        // a piece already wearing a part takes the new one in its place (owner 2026-11-29): the old part is lost
        if (!fits(Hunt.kind(part.getTag().getString("part")), a.getEquipmentSlot())) return;
        // calamities have their own armor sets (owner 2026-11-29): their parts are not worn
        if (part.getTag().getString("class").equals("calamity")) return;
        ItemStack out = armor.copy();
        CompoundTag t = new CompoundTag();
        t.putString("beast", part.getTag().getString("beast"));
        t.putString("part", part.getTag().getString("part"));
        t.putInt("tier", tier(part.getTag().getString("class")));
        t.putString("class", part.getTag().getString("class"));
        t.putString("bones", part.getTag().getString("bones"));   // drawn on the worn piece (AddonLayer)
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
        // extra armor on top of the slot stat (owner 2026-11-29, in place of the 4-piece signature moves)
        if (ARMOR_PTS[Math.min(2, t)] > 0) e.addModifier(Attributes.ARMOR, new AttributeModifier(UUID.nameUUIDFromBytes(("groid_beast_armor_" + e.getSlotType()).getBytes()),
                "Beast addon armor", ARMOR_PTS[Math.min(2, t)], AttributeModifier.Operation.ADDITION));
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
        if (ARMOR_PTS[Math.min(2, tr)] > 0)
            e.getToolTip().add(Component.literal(" ").append(Component.translatable("beast_addon.armor", Math.round(ARMOR_PTS[Math.min(2, tr)]))).withStyle(ChatFormatting.BLUE));
        e.getToolTip().add(Component.literal(" ").append(Component.translatable("beast_addon.edge", Math.round(EDGE[Math.min(2, Math.max(0, tr))] * 100))).withStyle(ChatFormatting.DARK_RED));
        e.getToolTip().add(Component.literal(" ").append(Component.translatable("beast_addon.set")).withStyle(ChatFormatting.DARK_GRAY));
    }

    // ------------------------------------------------------------------------------------------------------------ Hunter's edge (section 13)

    /** Hunter's edge per worn part of a beast (more damage to it, less from it, its parts break faster), by class: lesser, beast, calamity. */
    private static final double[] EDGE = {0.04, 0.06, 0.10};

    /** The edge a player has against this mob: the sum over the pieces wearing its parts, half again with two or more (the 2-piece), at most 0.6. */
    static double edge(net.minecraft.world.entity.player.Player p, net.minecraft.world.entity.Entity mob) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null) return 0;
        String want = id.toString();
        double sum = 0;
        int n = 0;
        for (EquipmentSlot s : ARMOR) {
            ItemStack st = p.getItemBySlot(s);
            if (!st.hasTag() || !st.getTag().contains(TAG)) continue;
            CompoundTag t = st.getTag().getCompound(TAG);
            if (!t.getString("beast").equals(want)) continue;
            sum += EDGE[Math.min(2, Math.max(0, t.getInt("tier")))];
            n++;
        }
        return Math.min(0.6, n >= 2 ? sum * 1.5 : sum);
    }

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** How much faster a blow by {@code by} fills this beast's part break meter. */
    static float breakMult(net.minecraft.world.entity.Entity by, net.minecraft.world.entity.Entity mob) {
        return by instanceof net.minecraft.world.entity.player.Player p ? (float) (1 + edge(p, mob)) : 1F;
    }

    @SubscribeEvent
    public static void hunterEdge(net.minecraftforge.event.entity.living.LivingHurtEvent e) {
        var by = e.getSource().getEntity();
        if (by instanceof net.minecraft.world.entity.player.Player p && !(e.getEntity() instanceof net.minecraft.world.entity.player.Player)) {
            double d = edge(p, e.getEntity());
            if (d > 0) e.setAmount((float) (e.getAmount() * (1 + d)));
        } else if (e.getEntity() instanceof net.minecraft.world.entity.player.Player p && by != null) {
            double d = edge(p, by);
            if (d > 0) e.setAmount((float) (e.getAmount() * (1 - d)));
        }
    }

    /** The 2-piece: with two or more parts of one beast worn, each of those pieces' slot stats counts half again (a transient modifier, kept in step each second). */
    @SubscribeEvent
    public static void setTick(net.minecraftforge.event.TickEvent.PlayerTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || e.player.level().isClientSide() || e.player.tickCount % 20 != 0) return;
        java.util.Map<String, Integer> count = new java.util.HashMap<>();
        for (EquipmentSlot s : ARMOR) {
            ItemStack st = e.player.getItemBySlot(s);
            if (st.hasTag() && st.getTag().contains(TAG)) count.merge(st.getTag().getCompound(TAG).getString("beast"), 1, Integer::sum);
        }
        for (EquipmentSlot s : ARMOR) {
            Attribute at = attr(s);
            if (at == null) continue;
            var inst = e.player.getAttribute(at);
            if (inst == null) continue;
            UUID u = UUID.nameUUIDFromBytes(("groid_beast_set_" + s).getBytes());
            inst.removeModifier(u);
            ItemStack st = e.player.getItemBySlot(s);
            if (!st.hasTag() || !st.getTag().contains(TAG) || slotOf(st) != s) continue;
            CompoundTag t = st.getTag().getCompound(TAG);
            if (count.getOrDefault(t.getString("beast"), 0) < 2) continue;
            inst.addTransientModifier(new AttributeModifier(u, "Beast set", value(s, t.getInt("tier")) * 0.5,
                    s == EquipmentSlot.LEGS ? AttributeModifier.Operation.MULTIPLY_BASE : AttributeModifier.Operation.ADDITION));
        }
    }
}
