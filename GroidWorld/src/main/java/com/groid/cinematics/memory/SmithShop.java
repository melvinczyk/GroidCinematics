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

    public record Offer(ItemStack item, int price) {}

    private record Open(int id, List<Offer> offers) {}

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

    /** The shop on {@code p}'s screen (again after a buy, with the new balance). */
    public static void open(ServerPlayer p) {
        List<Offer> offers = offers(p);
        int id = ID_BASE + (++ids & 0xFFFFFF);
        OPEN.put(p.getUUID(), new Open(id, offers));
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (Offer o : offers) {
            ItemStack s = o.item();
            int color = s.getRarity().color.getColor() == null ? 0xE0E0E0 : s.getRarity().color.getColor();
            String name = (s.getCount() > 1 ? s.getCount() + " " : "") + s.getHoverName().getString();
            cards.add(new CineNetwork.PickCard("shop", s, name, color, o.price(), "", "", List.of(), ""));
        }
        CineNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenPick(id, "The Smith", Ashes.balance(p.server, p.getUUID()), 0, 0, cards));
    }

    /** The player's answer from the screen: a ware's index buys it; -1 closes. */
    public static void choose(ServerPlayer p, int id, int index) {
        Open o = OPEN.get(p.getUUID());
        if (o == null || o.id() != id) return;
        if (index < 0 || index >= o.offers().size()) {
            OPEN.remove(p.getUUID());
            return;
        }
        buy(p, o.offers().get(index));
        open(p);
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
