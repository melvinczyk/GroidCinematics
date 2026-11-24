package com.groid.cinematics.memory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.delve.GearPool;
import com.groid.cinematics.memory.delve.PickCards;
import com.groid.cinematics.memory.delve.RunLoot;
import com.groid.cinematics.memory.delve.Smith;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Memory Hall's smith (docs/proposals/MEMORY_SMITH.md): a villager at the forge alcove who sells for {@link Ashes}, on the Delve's own pick screen
 * (look {@code shop}: a grid of wares, each with its price in Ashes; the screen stays up after a buy). Stock is {@code data/groidcinematics/memory/shop.json}
 * (socket items, rung materials, sigils; an item not installed is left out) plus the trophy of every Hall boss the player has beaten, plain and gilded.
 */
public final class SmithShop {
    public static final String TAG = "groid_memory_smith";
    /** Pick ids at or above this are the smith's, not a delve's ({@link CineNetwork.PickChoice}). */
    public static final int ID_BASE = 1 << 24;
    public static int TROPHY_PRICE = 60, GILDED_PRICE = 150;
    /** Where the smith stands from the Flame (x, y, z) and the way he faces: the middle of the room at the end of the hallway south of the hall (hall 64, 10, 117; its floor is x 60-68, z 111-123), an anvil two blocks before him, facing back up it. */
    public static int[] OFFSET = {0, 1, 46};
    public static float FACING = 180;

    private SmithShop() {}

    /** A ware ({@code BUY}), or work on a piece the player carries: {@code RAISE} a rarity or {@code REFORGE} at the ceiling ({@code item} is the piece, {@code slot} where it lies). */
    public enum Kind { BUY, RAISE, REFORGE }

    public record Offer(ItemStack item, int price, Kind kind, int slot) {
        Offer(ItemStack item, int price) {
            this(item, price, Kind.BUY, -1);
        }
    }

    /** The tabs of the screen: 0 the wares, 1 the forge. */
    private record Open(int id, int tab, List<Offer> offers) {}

    private static final Map<UUID, Open> OPEN = new HashMap<>();
    private static int ids;
    private static List<Offer> fixed;

    private static List<Offer> fixed() {
        if (fixed != null) return fixed;
        fixed = new ArrayList<>();
        try (var in = SmithShop.class.getResourceAsStream("/data/groidcinematics/memory/shop.json")) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (JsonElement e : o.getAsJsonArray("offers")) {
                JsonObject j = e.getAsJsonObject();
                ResourceLocation id = new ResourceLocation(j.get("item").getAsString());
                if (!ForgeRegistries.ITEMS.containsKey(id)) continue;
                fixed.add(new Offer(new ItemStack(ForgeRegistries.ITEMS.getValue(id), j.has("count") ? j.get("count").getAsInt() : 1), j.get("price").getAsInt()));
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[smith] cannot read shop.json", ex);
        }
        return fixed;
    }

    /** What {@code p} may buy now: the fixed stock, then a trophy for each Hall boss beaten (gilded once beaten Ascended). */
    static List<Offer> offers(ServerPlayer p) {
        List<Offer> out = new ArrayList<>(fixed());
        for (Hall.Shrine s : Hall.shrines()) {
            if (s.boss() == null || Hall.Records.of(p.server, p.getUUID(), s.boss()).wins == 0) continue;
            var row = com.groid.cinematics.trophy.Trophies.of(s.boss());
            if (row == null) continue;
            ItemStack head = row.stack(null);
            if (head.isEmpty()) continue;
            out.add(new Offer(head, TROPHY_PRICE));
            if (Hall.Records.of(p.server, p.getUUID(), Hall.ascended(s.boss())).wins > 0) {
                ItemStack gilded = head.copy();
                ListTag ench = new ListTag();
                ench.add(new CompoundTag());
                gilded.getOrCreateTag().put("Enchantments", ench);
                out.add(new Offer(gilded, GILDED_PRICE));
            }
        }
        return out.size() > 40 ? out.subList(0, 40) : out;
    }

    /** The forge: each piece {@code p} carries that the smith can work (up to 12; armour first, then the hands, then the pack), with its price in Ashes. A piece under the ceiling is raised a rarity, one at it reforged. */
    static List<Offer> forge(ServerPlayer p) {
        int cap = Ashes.ceiling(Ashes.best(p.server, p.getUUID()));
        var inv = p.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int i = 36; i < 41; i++) if (Smith.workable(inv.getItem(i))) slots.add(i);
        for (int i = 0; i < 36 && slots.size() < 12; i++) if (Smith.workable(inv.getItem(i))) slots.add(i);
        List<Offer> out = new ArrayList<>();
        for (int i : slots) {
            ItemStack s = inv.getItem(i);
            int r = Smith.rarity(s);
            boolean up = r < cap;
            out.add(new Offer(s.copy(), up ? Smith.upPrice(s, r + 1) : Smith.rerollPrice(s), up ? Kind.RAISE : Kind.REFORGE, i));
        }
        return out;
    }

    public static void open(ServerPlayer p) {
        open(p, 0);
    }

    /** The shop on {@code p}'s screen (again after a buy, with the new balance), on {@code tab}: 0 the wares, 1 the forge. */
    public static void open(ServerPlayer p, int tab) {
        List<Offer> offers = tab == 1 ? forge(p) : offers(p);
        int cap = Ashes.ceiling(Ashes.best(p.server, p.getUUID()));
        int id = ID_BASE + (++ids & 0xFFFFFF);
        OPEN.put(p.getUUID(), new Open(id, tab, offers));
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (Offer o : offers) {
            ItemStack s = o.item();
            if (o.kind() == Kind.BUY) {
                int color = s.getRarity().color.getColor() == null ? 0xE0E0E0 : s.getRarity().color.getColor();
                String name = (s.getCount() > 1 ? s.getCount() + " " : "") + s.getHoverName().getString();
                cards.add(new CineNetwork.PickCard("shop", s, name, color, o.price(), "", "", List.of(), ""));
            } else {                                                                              // work: the verb in the colour of the rarity it ends at; the piece is the icon and its tooltip
                int to = o.kind() == Kind.RAISE ? Smith.rarity(s) + 1 : Math.max(0, Smith.rarity(s));
                String name = (o.kind() == Kind.RAISE ? "Raise to " : "Reforge ") + RunLoot.RARITY[to];
                cards.add(new CineNetwork.PickCard("shop", s, name, PickCards.COLOR[to], o.price(), "", "", List.of(), ""));
            }
        }
        if (cards.isEmpty())                                                                      // an empty tab still draws: one tile that cannot be bought
            cards.add(new CineNetwork.PickCard("shop", new ItemStack(net.minecraft.world.item.Items.BARRIER), tab == 1 ? "Nothing to work" : "Nothing to sell", 0x8A8A8A, Integer.MAX_VALUE, "", "", List.of(), tab == 1 ? "Carry gear here" : "Beat a boss"));
        CineNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenPick(id, tab == 1 ? "The Smith: up to " + RunLoot.RARITY[cap] : "The Smith", Ashes.balance(p.server, p.getUUID()), 0, tab, cards));
    }

    /** The player's answer from the screen: a tile's index buys or works it; -100 and -101 are the tabs; -1 closes. */
    public static void choose(ServerPlayer p, int id, int index) {
        Open o = OPEN.get(p.getUUID());
        if (o == null || o.id() != id) return;
        if (index <= -100) {
            open(p, Math.max(0, Math.min(1, -100 - index)));
            return;
        }
        if (index < 0) {
            OPEN.remove(p.getUUID());
            return;
        }
        if (index < o.offers().size()) {
            if (o.tab() == 1) work(p, o.offers().get(index));
            else buy(p, o.offers().get(index));
        }
        open(p, o.tab());
    }

    /** The forge: the piece must still lie where it did; it comes back as Apotheosis loot of the new rarity (affixes drawn anew), as the Delve's smith does. Plain gear (no Apotheosis) is left as it is and costs nothing. */
    static void work(ServerPlayer p, Offer o) {
        var inv = p.getInventory();
        ItemStack s = o.slot() < 0 ? ItemStack.EMPTY : inv.getItem(o.slot());
        if (!ItemStack.matches(s, o.item()) || !Smith.workable(s)) {
            p.displayClientMessage(Component.literal("That is not where it was").withStyle(ChatFormatting.RED), true);
            return;
        }
        int r = Smith.rarity(s), to = o.kind() == Kind.RAISE ? r + 1 : Math.max(0, r);
        ItemStack out = GearPool.affix(new ItemStack(s.getItem()), RunLoot.RARITY[to], p.getRandom());
        if (Smith.rarity(out) < 0) {
            p.displayClientMessage(Component.literal("He cannot work that").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!Ashes.spend(p.server, p.getUUID(), o.price())) {
            p.displayClientMessage(Component.literal("Not enough Ashes").withStyle(ChatFormatting.RED), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8f, 1f);
            return;
        }
        inv.setItem(o.slot(), out);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8f, 1f);
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_WORK_ARMORER, SoundSource.NEUTRAL, 1f, 1f);
    }

    static void buy(ServerPlayer p, Offer o) {
        if (!Ashes.spend(p.server, p.getUUID(), o.price())) {
            p.displayClientMessage(Component.literal("Not enough Ashes").withStyle(ChatFormatting.RED), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8f, 1f);
            return;
        }
        ItemStack s = o.item().copy();
        if (!p.getInventory().add(s)) p.drop(s, false);
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.8f, 1f);
    }

    /** The smith stands at the forge: placed if missing (the hall rebuilt, a new world). Called now and then while anyone is in the hall. */
    static void keep(ServerLevel mem) {
        BlockPos at = Hall.flame().offset(OFFSET[0], OFFSET[1], OFFSET[2]);
        boolean placed = false;
        for (Entity v : mem.getEntities((Entity) null, new AABB(Hall.flame()).inflate(96), v -> v.getTags().contains(TAG)))
            if (placed || !v.blockPosition().equals(at)) v.discard();                     // an old one where he used to stand, or a second
            else placed = true;
        net.minecraft.core.Direction ahead = net.minecraft.core.Direction.fromYRot(FACING);
        BlockPos anvil = at.relative(ahead, 2);                                            // the anvil two blocks before him
        if (mem.getBlockState(at.relative(ahead)).is(net.minecraft.world.level.block.Blocks.ANVIL)) mem.removeBlock(at.relative(ahead), false);   // where it stood before
        if (mem.getBlockState(anvil).isAir())
            mem.setBlock(anvil, net.minecraft.world.level.block.Blocks.ANVIL.defaultBlockState().setValue(net.minecraft.world.level.block.AnvilBlock.FACING, net.minecraft.core.Direction.fromYRot(FACING).getClockWise()), 3);
        if (placed) return;
        SmithNpc v = MemoryEntities.SMITH.get().create(mem);
        if (v == null) return;
        v.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, FACING, 0);
        v.setYHeadRot(FACING);
        v.setYBodyRot(FACING);
        v.addTag(TAG);
        mem.addFreshEntity(v);
    }

    /** A right-click on the smith: the shop instead of the villager's trades. */
    public static boolean interact(Player player, Entity target) {
        if (!target.getTags().contains(TAG)) return false;
        if (player instanceof ServerPlayer p) {
            if (target instanceof SmithNpc n) n.greet();
            open(p);
        }
        return true;
    }
}
