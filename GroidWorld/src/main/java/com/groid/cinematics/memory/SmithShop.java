package com.groid.cinematics.memory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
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

    /** Socket work: a piece the player carries, the socket on it ({@code socket}) and the tier it stands at ({@code from}); the next tier is the offer. */
    public record Sock(ItemStack item, int slot, int socket, int from) {}

    /**
     * A ware ({@code sock} null) or one socket raised a tier ({@code sock}); {@code locked} while too few bosses are beaten (a socket) or the boss is not yet beaten
     * Ascended (a ware). {@code group} is the shelf a ware stands on: "Forge", "Trophies", or the boss whose ware it is.
     */
    public record Offer(ItemStack item, int price, Sock sock, boolean locked, String group) {
        Offer(ItemStack item, int price, String group) {
            this(item, price, null, false, group);
        }
    }

    /** A boss's ware in shop.json {@code boss_wares}: the item, and whether it waits for an Ascended win. */
    private record BossWare(ResourceLocation item, int count, boolean ascended) {}

    private static final Map<ResourceLocation, List<BossWare>> BOSS_WARES = new HashMap<>();
    /** Ashes for a boss's ware by its orb (artifact, heirloom, esoteric): {plain, Ascended}; shop.json {@code boss_ware_prices}. */
    private static final Map<String, int[]> BOSS_PRICE = new HashMap<>(Map.of("artifact", new int[]{150, 300}, "heirloom", new int[]{300, 600}, "esoteric", new int[]{600, 1200}));

    /** The tabs of the screen: 0 the wares, 1 the sockets. */
    private record Open(int id, int tab, List<Offer> offers) {}

    /** Socket tiers are Apotheosis rarity ordinals: Common 0 .. Mythic 4, Ancient 5 (the Fallen fork's {@code affix_data.tiered_socket_tiers}; -1 is an untiered socket). */
    public static final String TIERS = "tiered_socket_tiers";
    public static final String[] TIER = {"Common", "Uncommon", "Rare", "Epic", "Mythic", "Ancient"};
    /** Ashes to raise a socket to tier i (1..5; shop.json {@code socket_prices}), and the bosses to beat before any socket may pass Common ({@code socket_unlock}). */
    public static int[] SOCKET_PRICE = {0, 60, 120, 240, 480, 900};
    public static int SOCKET_UNLOCK = 0;

    /**
     * The highest tier a socket may be raised to, by the piece's Apotheosis rarity ({@code affix_data.rarity}, matched on its path): Artifact up to Rare, Heirloom up to
     * Mythic, Esoteric (and Fabled, above it) up to Ancient; -1 for anything below Artifact, whose sockets the smith does not work.
     */
    public static int cap(ItemStack s) {
        CompoundTag d = s.getTagElement("affix_data");
        String r = d == null ? "" : d.getString("rarity");
        return switch (r.substring(r.indexOf(':') + 1)) {
            case "artifact" -> 2;
            case "heirloom" -> 4;
            case "esoteric", "fabled" -> 5;
            default -> -1;
        };
    }

    private static final Map<UUID, Open> OPEN = new HashMap<>();
    private static int ids;
    private static List<Offer> fixed;

    private static List<Offer> fixed() {
        if (fixed != null) return fixed;
        fixed = new ArrayList<>();
        try (var in = SmithShop.class.getResourceAsStream("/data/groidcinematics/memory/shop.json")) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            if (o.has("socket_unlock")) SOCKET_UNLOCK = o.get("socket_unlock").getAsInt();
            if (o.has("socket_prices")) {
                var pr = o.getAsJsonArray("socket_prices");
                for (int i = 0; i < pr.size() && i + 1 < SOCKET_PRICE.length; i++) SOCKET_PRICE[i + 1] = pr.get(i).getAsInt();
            }
            for (JsonElement e : o.getAsJsonArray("offers")) {
                JsonObject j = e.getAsJsonObject();
                ResourceLocation id = new ResourceLocation(j.get("item").getAsString());
                if (!ForgeRegistries.ITEMS.containsKey(id)) continue;
                fixed.add(new Offer(new ItemStack(ForgeRegistries.ITEMS.getValue(id), j.has("count") ? j.get("count").getAsInt() : 1), j.get("price").getAsInt(), "Forge"));
            }
            if (o.has("boss_ware_prices"))
                for (var e : o.getAsJsonObject("boss_ware_prices").entrySet()) {
                    var a = e.getValue().getAsJsonArray();
                    BOSS_PRICE.put(e.getKey(), new int[]{a.get(0).getAsInt(), a.get(1).getAsInt()});
                }
            if (o.has("boss_wares"))
                for (var e : o.getAsJsonObject("boss_wares").entrySet()) {
                    List<BossWare> l = new ArrayList<>();
                    for (JsonElement w : e.getValue().getAsJsonArray()) {
                        JsonObject j = w.getAsJsonObject();
                        ResourceLocation id = new ResourceLocation(j.get("item").getAsString());
                        if (ForgeRegistries.ITEMS.containsKey(id))                              // a ware of a mod not installed is left out
                            l.add(new BossWare(id, j.has("count") ? j.get("count").getAsInt() : 1, j.has("ascended") && j.get("ascended").getAsBoolean()));
                    }
                    BOSS_WARES.put(new ResourceLocation(e.getKey()), l);
                }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[smith] cannot read shop.json", ex);
        }
        return fixed;
    }

    /**
     * What {@code p} may buy now, shelf by shelf: the fixed stock ("Forge"), then for each Hall boss beaten (as the souls of a beaten lord buy his arms) its own shelf:
     * its wares from shop.json {@code boss_wares} (the Ascended ones shown locked until it is beaten Ascended), its trophy, and the gilded trophy once beaten Ascended.
     */
    static List<Offer> offers(ServerPlayer p) {
        List<Offer> out = new ArrayList<>(fixed());
        for (Hall.Shrine s : Hall.shrines()) {
            if (s.boss() == null || Hall.Records.of(p.server, p.getUUID(), s.boss()).wins == 0) continue;
            boolean asc = Hall.Records.of(p.server, p.getUUID(), Hall.ascended(s.boss())).wins > 0;
            int[] price = BOSS_PRICE.getOrDefault(s.orb().name().toLowerCase(java.util.Locale.ROOT), new int[]{150, 300});
            for (BossWare w : BOSS_WARES.getOrDefault(s.boss(), List.of()))
                out.add(new Offer(new ItemStack(ForgeRegistries.ITEMS.getValue(w.item()), w.count()), w.ascended() ? price[1] : price[0], null, w.ascended() && !asc, s.name()));
            var row = com.groid.cinematics.trophy.Trophies.of(s.boss());
            ItemStack head = row == null ? ItemStack.EMPTY : row.stack(null);
            if (head.isEmpty()) continue;
            out.add(new Offer(head, TROPHY_PRICE, s.name()));
            if (asc) {
                ItemStack gilded = head.copy();
                ListTag ench = new ListTag();
                ench.add(new CompoundTag());
                gilded.getOrCreateTag().put("Enchantments", ench);
                out.add(new Offer(gilded, GILDED_PRICE, s.name()));
            }
        }
        return out.size() > 200 ? out.subList(0, 200) : out;
    }

    /** Bosses of the Hall this player has beaten, and how many there are. */
    static int[] beaten(ServerPlayer p) {
        int won = 0, all = 0;
        for (Hall.Shrine s : Hall.shrines()) {
            if (s.boss() == null) continue;
            all++;
            if (Hall.Records.of(p.server, p.getUUID(), s.boss()).wins > 0) won++;
        }
        return new int[]{won, all};
    }

    /** The tiers of {@code s}'s sockets ({@code affix_data.tiered_socket_tiers}); empty when it has none. */
    static int[] tiers(ItemStack s) {
        CompoundTag d = s.getTagElement("affix_data");
        return d != null && d.contains(TIERS) ? d.getIntArray(TIERS) : new int[0];
    }

    /** Every tiered socket on the Artifact-or-better pieces the player carries (up to 30; armour and hands first, then the pack), one offer each. */
    static List<Offer> sockets(ServerPlayer p, boolean locked) {
        var inv = p.getInventory();
        List<Offer> out = new ArrayList<>();
        int[] order = new int[41];
        for (int i = 0; i < 5; i++) order[i] = 36 + i;
        for (int i = 0; i < 36; i++) order[5 + i] = i;
        for (int slot : order) {
            ItemStack s = inv.getItem(slot);
            if (s.isEmpty()) continue;
            int[] t = tiers(s);
            int cap = cap(s);
            if (cap < 0) continue;                                                                // below Artifact: no socket of it may be raised
            for (int k = 0; k < t.length && out.size() < 30; k++)
                if (t[k] >= 0)
                    out.add(new Offer(s.copy(), t[k] < cap ? SOCKET_PRICE[t[k] + 1] : 0, new Sock(s.copy(), slot, k, t[k]), locked, ""));
        }
        return out;
    }

    public static void open(ServerPlayer p) {
        open(p, 1);                                                                              // the smith's trade is sockets: he opens on them
    }

    /** The shop on {@code p}'s screen (again after a buy, with the new balance), on {@code tab}: 0 the wares, 1 the sockets. */
    public static void open(ServerPlayer p, int tab) {
        open(p, tab, -1);
    }

    /** As above; {@code pick} is the inventory slot of the piece the sockets tab starts on (the held one when -1, else the first). */
    public static void open(ServerPlayer p, int tab, int pick) {
        fixed();                                                                                 // the numbers of shop.json are read on first use
        int[] b = beaten(p);
        boolean locked = b[0] < SOCKET_UNLOCK;
        List<Offer> offers = tab == 1 ? sockets(p, locked) : offers(p);
        int id = ID_BASE + (++ids & 0xFFFFFF);
        OPEN.put(p.getUUID(), new Open(id, tab, offers));
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        int lastSlot = -1, sel = 0;
        if (pick < 0) pick = p.getInventory().selected;
        for (int n = 0; n < offers.size(); n++) {
            Offer o = offers.get(n);
            ItemStack s = o.item();
            if (o.sock() != null) {                                                               // a piece with sockets is one card: its sockets ride in the tags as "offer;tier;gem;price;gem name;all prices;highest tier;socket index"
                if (o.sock().slot() != lastSlot) {
                    lastSlot = o.sock().slot();
                    if (lastSlot == pick) sel = cards.size();
                    int color = s.getRarity().color.getColor() == null ? 0xE0E0E0 : s.getRarity().color.getColor();
                    cards.add(new CineNetwork.PickCard("forge", s, s.getHoverName().getString(), color, 0, "", "", new ArrayList<>(), o.locked() ? b[0] + "/" + SOCKET_UNLOCK : ""));
                }
                var gems = s.getTagElement("affix_data") == null ? new ListTag() : s.getTagElement("affix_data").getList("gems", 10);
                boolean filled = o.sock().socket() < gems.size() && gems.getCompound(o.sock().socket()).contains("id");
                String gem = filled ? ItemStack.of(gems.getCompound(o.sock().socket())).getHoverName().getString().replace(';', ' ') : "";
                cards.get(cards.size() - 1).tags().add(n + ";" + o.sock().from() + ";" + (filled ? 1 : 0) + ";" + o.price() + ";" + gem + ";" + prices() + ";" + cap(s) + ";" + o.sock().socket());
            } else if (o.sock() == null) {
                int color = s.getRarity().color.getColor() == null ? 0xE0E0E0 : s.getRarity().color.getColor();
                String name = (s.getCount() > 1 ? s.getCount() + " " : "") + s.getHoverName().getString();
                cards.add(new CineNetwork.PickCard("shop", s, name, color, o.price(), o.group(), o.locked() ? "Ascended" : "", List.of(), ""));
            }
        }
        if (cards.isEmpty())                                                                      // an empty tab still draws: one tile that cannot be bought
            cards.add(new CineNetwork.PickCard("shop", new ItemStack(net.minecraft.world.item.Items.BARRIER), (tab == 1 ? "No Artifact gear with sockets" : "Nothing here"), 0x8A8A8A, Integer.MAX_VALUE, "", "", List.of(), "-"));
        CineNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenPick(id, "The Smith", Ashes.balance(p.server, p.getUUID()), sel, tab, cards));
    }

    /** The Ashes to raise a socket to each tier, Uncommon to Ancient: "60,120,240,480,900" (the screen's tier ladder). */
    static String prices() {
        StringBuilder b = new StringBuilder();
        for (int i = 1; i < SOCKET_PRICE.length; i++) b.append(i > 1 ? "," : "").append(SOCKET_PRICE[i]);
        return b.toString();
    }

    /** Dev: answers the screen the player has open, as a click would. */
    public static void devPick(ServerPlayer p, int index) {
        Open o = OPEN.get(p.getUUID());
        if (o != null) choose(p, o.id(), index);
    }

    /** The player's answer from the screen: a tile's index buys it or raises its socket; -100 and -101 are the tabs; -1 closes; {@code -1000 - i} raises every socket of offer i's piece. */
    public static void choose(ServerPlayer p, int id, int index) {
        Open o = OPEN.get(p.getUUID());
        if (o == null || o.id() != id) return;
        if (index <= -1000) {
            int i = -1000 - index;
            if (i < o.offers().size() && o.offers().get(i).sock() != null) {
                raiseAll(p, o.offers().get(i));
                open(p, 1, o.offers().get(i).sock().slot());
            } else open(p, o.tab());
            return;
        }
        if (index <= -100) {
            open(p, Math.max(0, Math.min(1, -100 - index)));
            return;
        }
        if (index < 0) {
            OPEN.remove(p.getUUID());
            return;
        }
        if (index < o.offers().size()) {
            Offer f = o.offers().get(index);
            if (f.sock() != null) raise(p, f);
            else if (f.locked()) p.displayClientMessage(Component.literal("Beat it Ascended first").withStyle(ChatFormatting.RED), true);
            else buy(p, f);
            open(p, o.tab(), f.sock() != null ? f.sock().slot() : -1);
            return;
        }
        open(p, o.tab());
    }

    /** One socket up a tier. The piece must still lie where it was offered and the socket stand at the tier shown; the bosses must be beaten. */
    static void raise(ServerPlayer p, Offer o) {
        Sock k = o.sock();
        ItemStack s = p.getInventory().getItem(k.slot());
        int[] t = tiers(s);
        if (!ItemStack.matches(s, k.item()) || k.socket() >= t.length || t[k.socket()] != k.from() || k.from() < 0 || k.from() >= cap(s)) return;   // gone, changed, or at its rarity's highest tier
        if (beaten(p)[0] < SOCKET_UNLOCK) {
            p.displayClientMessage(Component.literal("Locked").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!Ashes.spend(p.server, p.getUUID(), o.price())) {
            p.displayClientMessage(Component.literal("Not enough Ashes").withStyle(ChatFormatting.RED), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8f, 1f);
            return;
        }
        t[k.socket()]++;
        s.getOrCreateTagElement("affix_data").putIntArray(TIERS, t);
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_WORK_ARMORER, SoundSource.NEUTRAL, 1f, 1f);
    }

    /** Ashes to lift every socket of {@code s} below its rarity's cap one tier; 0 when none can rise. */
    public static int raiseAllPrice(ItemStack s) {
        int cap = cap(s), sum = 0;
        for (int t : tiers(s)) if (t >= 0 && t < cap) sum += SOCKET_PRICE[t + 1];
        return sum;
    }

    /** Every socket of the piece one tier up at once, for the sum of their prices; all or nothing. */
    static void raiseAll(ServerPlayer p, Offer o) {
        Sock k = o.sock();
        ItemStack s = p.getInventory().getItem(k.slot());
        if (!ItemStack.matches(s, k.item())) return;
        int[] t = tiers(s);
        int cap = cap(s), price = raiseAllPrice(s);
        if (price <= 0) return;
        if (beaten(p)[0] < SOCKET_UNLOCK) {
            p.displayClientMessage(Component.literal("Locked").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!Ashes.spend(p.server, p.getUUID(), price)) {
            p.displayClientMessage(Component.literal("Not enough Ashes").withStyle(ChatFormatting.RED), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8f, 1f);
            return;
        }
        for (int i = 0; i < t.length; i++) if (t[i] >= 0 && t[i] < cap) t[i]++;
        s.getOrCreateTagElement("affix_data").putIntArray(TIERS, t);
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_WORK_ARMORER, SoundSource.NEUTRAL, 1f, 1f);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, .6f, 1.2f);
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
