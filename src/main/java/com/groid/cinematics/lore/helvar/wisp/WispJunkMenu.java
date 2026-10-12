package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/**
 * The junk menu: a chest-shaped screen (nothing to install on the player's side) listing items to declare junk by clicking, and to take off the list by clicking again. Four tabs:
 * what they carry, the usual suspects, what is on the list now, and every item in the game (paged, a mod at a time). Junk is shown with a glint and says so. Nothing can be taken
 * out of it, and declaring junk here never throws anything out of their inventory.
 */
final class WispJunkMenu extends ChestMenu {
    private static final int INV = 0, COMMON = 1, LISTED = 2, ALL = 3, PER = 45;
    private static final String[] COMMON_IDS = {"rotten_flesh", "bone", "spider_eye", "string", "gunpowder", "feather", "leather", "cobblestone", "cobbled_deepslate", "dirt", "gravel", "sand", "andesite", "diorite", "granite",
            "tuff", "netherrack", "wheat_seeds", "beetroot_seeds", "melon_seeds", "pumpkin_seeds", "poisonous_potato", "dried_kelp", "kelp", "flint", "clay_ball", "ink_sac", "glow_ink_sac", "rabbit_hide", "cod",
            "salmon", "tropical_fish", "pufferfish", "stick", "snowball", "egg", "cactus", "vine", "lily_pad", "dead_bush", "fern", "grass", "seagrass", "sugar_cane", "bamboo", "sweet_berries", "glow_berries",
            "oak_sapling", "spruce_sapling", "birch_sapling", "jungle_sapling", "acacia_sapling", "dark_oak_sapling", "apple", "poppy", "dandelion", "red_mushroom", "brown_mushroom", "cobweb", "bone_meal",
            "spore_blossom", "moss_block", "dripstone_block", "pointed_dripstone", "calcite", "basalt", "blackstone", "magma_block", "soul_sand", "soul_soil", "nether_wart", "crimson_fungus", "warped_fungus",
            "arrow", "wooden_sword", "wooden_pickaxe", "wooden_axe", "wooden_shovel", "wooden_hoe", "leather_helmet", "leather_chestplate", "leather_leggings", "leather_boots", "stone_sword", "stone_pickaxe",
            "stone_axe", "stone_shovel", "stone_hoe", "golden_sword", "golden_pickaxe", "golden_axe", "golden_shovel", "golden_hoe", "chainmail_helmet", "chainmail_chestplate", "chainmail_leggings", "chainmail_boots"};

    private final ServerPlayer player;
    private final SimpleContainer shelf;
    private int tab = INV, page;
    private String mod = "minecraft";
    private List<Item> shown = new ArrayList<>();

    private WispJunkMenu(int id, Inventory inv, SimpleContainer shelf, ServerPlayer player) {
        super(MenuType.GENERIC_9x6, id, inv, shelf, 6);
        this.shelf = shelf;
        this.player = player;
        render();
    }

    static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new WispJunkMenu(id, inv, new SimpleContainer(54), p), Component.literal("Junk: click to declare, click again to keep")));
    }

    private static String name(Item it) {
        return new ItemStack(it).getHoverName().getString();
    }

    private static List<Item> sorted(java.util.Collection<Item> items) {
        List<Item> l = new ArrayList<>(items);
        l.sort(Comparator.comparing(WispJunkMenu::name, String.CASE_INSENSITIVE_ORDER));
        return l;
    }

    private List<Item> source() {
        switch (tab) {
            case INV -> {
                java.util.LinkedHashSet<Item> s = new java.util.LinkedHashSet<>();
                for (ItemStack st : player.getInventory().items) if (!st.isEmpty()) s.add(st.getItem());
                for (ItemStack st : player.getInventory().armor) if (!st.isEmpty()) s.add(st.getItem());
                for (ItemStack st : player.getInventory().offhand) if (!st.isEmpty()) s.add(st.getItem());
                return sorted(s);
            }
            case COMMON -> {
                List<Item> l = new ArrayList<>();
                for (String id : COMMON_IDS) {
                    Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft", id));
                    if (it != null && it != Items.AIR && !l.contains(it)) l.add(it);
                }
                return l;
            }
            case LISTED -> {
                return sorted(WispJunk.items(player));
            }
            default -> {
                List<Item> l = new ArrayList<>();
                for (Item it : ForgeRegistries.ITEMS) {
                    var key = ForgeRegistries.ITEMS.getKey(it);
                    if (it != Items.AIR && key != null && key.getNamespace().equals(mod)) l.add(it);
                }
                return sorted(l);
            }
        }
    }

    private static ItemStack button(Item icon, String label, ChatFormatting colour, String... lore) {
        ItemStack s = new ItemStack(icon);
        s.setHoverName(Component.literal(label).withStyle(colour).withStyle(st -> st.withItalic(false)));
        lore(s, lore);
        return s;
    }

    private static void lore(ItemStack s, String... lines) {
        ListTag l = new ListTag();
        for (String line : lines) l.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(line).withStyle(st -> st.withItalic(false).withColor(ChatFormatting.GRAY)))));
        s.getOrCreateTagElement("display").put("Lore", l);
    }

    private void render() {
        shown = source();
        int pages = Math.max(1, (shown.size() + PER - 1) / PER);
        page = Math.max(0, Math.min(page, pages - 1));
        for (int i = 0; i < PER; i++) {
            int at = page * PER + i;
            if (at >= shown.size()) { shelf.setItem(i, ItemStack.EMPTY); continue; }
            Item it = shown.get(at);
            ItemStack s = new ItemStack(it);
            boolean junk = WispJunk.listed(player, it);
            if (junk) {
                s.enchant(Enchantments.UNBREAKING, 1);
                s.getOrCreateTag().putInt("HideFlags", 127);
            } else s.getOrCreateTag().putInt("HideFlags", 127);
            ListTag l = new ListTag();
            l.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(junk ? "JUNK: click to keep picking it up" : "Click to declare it junk").withStyle(st -> st.withItalic(false).withColor(junk ? ChatFormatting.RED : ChatFormatting.GREEN)))));
            var key = ForgeRegistries.ITEMS.getKey(it);
            if (key != null) l.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(key.toString()).withStyle(st -> st.withItalic(false).withColor(ChatFormatting.DARK_GRAY)))));
            s.getOrCreateTagElement("display").put("Lore", l);
            shelf.setItem(i, s);
        }
        String[] names = {"What you carry", "Usual junk", "Your junk list", "Every item"};
        Item[] icons = {Items.CHEST, Items.ROTTEN_FLESH, Items.BARRIER, Items.COMPASS};
        for (int t = 0; t < 4; t++) {
            ItemStack b = button(icons[t], names[t], t == tab ? ChatFormatting.GOLD : ChatFormatting.WHITE, t == tab ? "Showing" : "Click to show");
            if (t == tab) b.enchant(Enchantments.UNBREAKING, 1);
            b.getOrCreateTag().putInt("HideFlags", 127);
            shelf.setItem(45 + t, b);
        }
        shelf.setItem(49, tab == ALL ? button(Items.BOOKSHELF, "Mod: " + mod, ChatFormatting.AQUA, "Click: next mod", "Right click: previous mod") : ItemStack.EMPTY);
        shelf.setItem(50, page > 0 ? button(Items.ARROW, "Previous page", ChatFormatting.YELLOW) : ItemStack.EMPTY);
        shelf.setItem(51, button(Items.PAPER, "Page " + (page + 1) + " of " + pages, ChatFormatting.WHITE, shown.size() + " item" + (shown.size() == 1 ? "" : "s")));
        shelf.setItem(52, page < pages - 1 ? button(Items.ARROW, "Next page", ChatFormatting.YELLOW) : ItemStack.EMPTY);
        shelf.setItem(53, button(Items.OAK_DOOR, "Close", ChatFormatting.RED));
        if (shown.isEmpty()) shelf.setItem(22, button(Items.GRAY_STAINED_GLASS_PANE, tab == LISTED ? "Nothing is junk yet" : "Nothing to show", ChatFormatting.GRAY,
                tab == LISTED ? "Pick items in the other tabs." : tab == INV ? "Your inventory is empty." : ""));
    }

    private void nextMod(int by) {
        TreeSet<String> mods = new TreeSet<>();
        for (Item it : ForgeRegistries.ITEMS) {
            var key = ForgeRegistries.ITEMS.getKey(it);
            if (key != null && it != Items.AIR) mods.add(key.getNamespace());
        }
        List<String> l = new ArrayList<>(mods);
        int i = Math.max(0, l.indexOf(mod));
        mod = l.get(Math.floorMod(i + by, l.size()));
        page = 0;
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player pl) {
        if (slot >= 0 && slot < 54 && type != ClickType.QUICK_CRAFT) {
            if (slot < PER) {
                int at = page * PER + slot;
                if (at < shown.size()) {
                    Item it = shown.get(at);
                    boolean now = WispJunk.toggle(player, it, player.serverLevel().getGameTime());
                    player.playNotifySound(now ? net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.get() : net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.get(), net.minecraft.sounds.SoundSource.MASTER, 0.5F, now ? 0.8F : 1.2F);
                }
            } else if (slot < 49 && slot - 45 < 4) {
                tab = slot - 45;
                page = 0;
            } else if (slot == 49 && tab == ALL) nextMod(button == 1 ? -1 : 1);
            else if (slot == 50) page--;
            else if (slot == 52) page++;
            else if (slot == 53) {
                player.closeContainer();
                return;
            }
            render();
        }
        setCarried(ItemStack.EMPTY);
        sendAllDataToRemote();                                                          // the client's guess at the click is thrown away: nothing here can be taken
    }

    @Override
    public ItemStack quickMoveStack(Player pl, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player pl) {
        return true;
    }
}
