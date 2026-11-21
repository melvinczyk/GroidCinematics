package com.groid.cinematics.gear.armor.power;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * <b>A ledger of one's own.</b> Helvar's armor drinks the souls of what dies near its wearer and writes each into this book, by name
 * and tally, the way his own ledger keeps the world's dead. Read it (sneak and use) to see the pages; use it to <i>raise the kept</i>:
 * souls spent stand up as soul-sand dead that fight for its keeper a while ({@link #RAISE}, set by the Helvar power). It holds
 * {@link #CAP} souls; the oldest are struck out to make room.
 */
public class SoulLedger extends Item {
    public static final String SOULS = "Souls", ORDER = "Order";
    public static final int CAP = 99;
    /** What using the ledger does (the Helvar power, registered with Block Factory's Bosses): the keeper, their hand. */
    public static BiConsumer<ServerPlayer, ItemStack> RAISE = (p, s) -> {};

    public SoulLedger(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (p.isShiftKeyDown()) {
            if (level.isClientSide) net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.groid.cinematics.gear.armor.power.client.LedgerScreen.open(stack));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide && p instanceof ServerPlayer sp) RAISE.accept(sp, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return total(stack) > 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.groidcinematics.helvar_ledger.souls", total(stack), CAP).withStyle(ChatFormatting.AQUA));
        tip.add(Component.translatable("item.groidcinematics.helvar_ledger.use").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.groidcinematics.helvar_ledger.read").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.groidcinematics.helvar_ledger.tooltip").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    // ------------------------------------------------------------------ the pages

    /** The entries, newest last: entity type id to tally. */
    public static Map<String, Integer> entries(ItemStack stack) {
        Map<String, Integer> out = new LinkedHashMap<>();
        CompoundTag t = stack.getTag();
        if (t == null) return out;
        CompoundTag souls = t.getCompound(SOULS);
        for (String k : order(t)) if (souls.getInt(k) > 0) out.put(k, souls.getInt(k));
        return out;
    }

    private static List<String> order(CompoundTag t) {
        List<String> o = new ArrayList<>();
        for (var e : t.getList(ORDER, net.minecraft.nbt.Tag.TAG_STRING)) o.add(e.getAsString());
        return o;
    }

    private static void save(ItemStack stack, Map<String, Integer> entries) {
        CompoundTag t = stack.getOrCreateTag();
        CompoundTag souls = new CompoundTag();
        net.minecraft.nbt.ListTag order = new net.minecraft.nbt.ListTag();
        for (var e : entries.entrySet()) {
            if (e.getValue() <= 0) continue;
            souls.putInt(e.getKey(), e.getValue());
            order.add(net.minecraft.nbt.StringTag.valueOf(e.getKey()));
        }
        t.put(SOULS, souls);
        t.put(ORDER, order);
    }

    public static int total(ItemStack stack) {
        int n = 0;
        for (int v : entries(stack).values()) n += v;
        return n;
    }

    /** One soul of {@code type} written in (the entry moves to the last page); the oldest struck out past {@link #CAP}. */
    public static void write(ItemStack stack, EntityType<?> type) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null) return;
        Map<String, Integer> e = entries(stack);
        int n = e.getOrDefault(id.toString(), 0) + 1;
        e.remove(id.toString());
        e.put(id.toString(), n);
        int total = 0;
        for (int v : e.values()) total += v;
        while (total > CAP && !e.isEmpty()) {
            String oldest = e.keySet().iterator().next();
            int left = e.get(oldest) - 1;
            if (left <= 0) e.remove(oldest);
            else e.put(oldest, left);
            total--;
        }
        save(stack, e);
    }

    /** Spends {@code n} souls, the oldest first; returns the types spent (one per soul), or an empty list if there are not enough. */
    public static List<String> spend(ItemStack stack, int n) {
        Map<String, Integer> e = entries(stack);
        int total = 0;
        for (int v : e.values()) total += v;
        List<String> spent = new ArrayList<>();
        if (total < n) return spent;
        while (spent.size() < n) {
            String oldest = e.keySet().iterator().next();
            spent.add(oldest);
            int left = e.get(oldest) - 1;
            if (left <= 0) e.remove(oldest);
            else e.put(oldest, left);
        }
        save(stack, e);
        return spent;
    }

    /** The ledger {@code p} carries (held first, then the inventory), or null. */
    @Nullable
    public static ItemStack find(Player p) {
        for (InteractionHand hand : InteractionHand.values())
            if (p.getItemInHand(hand).getItem() instanceof SoulLedger) return p.getItemInHand(hand);
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof SoulLedger) return s;
        return null;
    }

    public static int total(Player p) {
        ItemStack s = find(p);
        return s == null ? 0 : total(s);
    }
}
