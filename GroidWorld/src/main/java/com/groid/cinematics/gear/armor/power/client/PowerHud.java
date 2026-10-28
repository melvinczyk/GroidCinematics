package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.armor.power.SoulLedger;
import com.groid.cine.client.ClientScenes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/**
 * The power keys' two slots, right of the hotbar, while a set with powers is worn: each move's mark, its key, and its cooldown
 * draining away; the Harbinger's fuel beside them, and the souls in Helvar's ledger.
 */
public final class PowerHud {
    /**
     * Each set's moves, marked with the look of the move in the boss mod's own art: "gui:name" is a picture of ours (textures/gui/power, taken from the
     * mod the set is from), anything else an item id; "a|b" the first item the game has. Vanilla items are the last fallback.
     */
    private static final Map<String, String[]> MARKS = Map.ofEntries(
            Map.entry("harbinger", new String[] {"cataclysm:wither_assualt_shoulder_weapon|cataclysm:the_annihilator|minecraft:firework_rocket", "cataclysm:laser_gatling|cataclysm:the_incinerator|minecraft:end_rod", "cataclysm:witherite_ingot|minecraft:netherite_ingot"}),
            Map.entry("roaring", new String[] {"gui:void_slash", "gui:roaring", "gui:knife_dance", "roaring:roaring_blade_tool|minecraft:netherite_sword"}),
            Map.entry("kaizo", new String[] {"gui:crystal_barrage", "gui:prism_rain", "gui:knife_dance", "gui:rapid_cut"}),
            Map.entry("paladin", new String[] {"legendary_monsters:soul_great_sword|minecraft:soul_lantern", "legendary_monsters:eye_of_soul|minecraft:shield", "legendary_monsters:buckler_of_annihilation|minecraft:soul_torch", "minecraft:trident"}),
            Map.entry("helvar", new String[] {"block_factorys_bosses:knight_sword|minecraft:soul_campfire", "block_factorys_bosses:skull|minecraft:sculk_catalyst", "minecraft:soul_lantern", "minecraft:soul_soil"}),
            Map.entry("ouros", new String[] {"dungeonnowloading:eye_of_the_storm|dungeonnowloading:skull_of_chaos|minecraft:ender_eye", "dungeonnowloading:chaotic_hexahedron|dungeonnowloading:spawner_fragment|minecraft:redstone"}),
            Map.entry("boros", new String[] {"dungeonnowloading:fairkeeper_serpent_caller|minecraft:fire_charge", "dungeonnowloading:vertex_bow|minecraft:spectral_arrow"}),
            Map.entry("nameless", new String[] {"eeeabsmobs:guardian_axe|minecraft:iron_axe", "eeeabsmobs:guardian_core|minecraft:lightning_rod", "minecraft:piston", "minecraft:cracked_stone_bricks"}),
            Map.entry("realm", new String[] {"eeeabsmobs:buster_gauntlet|minecraft:piston", "eeeabsmobs:skyfall_hammer|minecraft:anvil", "eeeabsmobs:guardian_cube|minecraft:copper_block", "minecraft:iron_block"}),
            Map.entry("lux", new String[] {"alexscaves:radiant_essence|minecraft:blaze_powder", "alexscaves:tectonic_shard|minecraft:magma_block", "alexscaves:extinction_spear|minecraft:fire_charge", "alexscaves:fissile_core|minecraft:magma_cream"}),
            Map.entry("sandworm", new String[] {"block_factorys_bosses:sandworm_gauntlet|minecraft:spider_eye", "minecraft:sand", "minecraft:bone"}),
            Map.entry("dragon", new String[] {"minecraft:blaze_powder", "minecraft:fire_charge", "block_factorys_bosses:dragon_bone|minecraft:bone", "minecraft:magma_block"}),
            Map.entry("twisted", new String[] {"minecraft:echo_shard", "ydtwo:twisted_shrieker|minecraft:sculk_shrieker", "ydtwo:soul_vomit|minecraft:soul_lantern", "minecraft:sculk_catalyst"}),
            Map.entry("tremor", new String[] {"alexscaves:heavy_bone|minecraft:bone", "alexscaves:raygun|alexscaves:uranium|minecraft:end_rod", "alexscaves:tremorzilla_egg|minecraft:turtle_egg", "minecraft:bone_block"}),
            Map.entry("enforcer", new String[] {"minecraft:wither_skeleton_skull", "minecraft:blaze_powder", "minecraft:magma_cream", "minecraft:blaze_rod"}),
            Map.entry("paimon", new String[] {"minecraft:netherite_sword", "minecraft:redstone", "minecraft:nether_star", "minecraft:trident"}),
            Map.entry("paimon_gem", new String[] {"apotheosis:gem_dust|minecraft:amethyst_shard", "minecraft:amethyst_cluster", "minecraft:firework_star", "apotheosis:gem_dust|minecraft:glowstone_dust"}));
    private static final Map<String, ItemStack> ICONS = new java.util.HashMap<>();
    /** A slot's size and the step from one slot to the next. */
    public static final int SIZE = 26, STEP = SIZE + 4;
    private static final long[] READY = new long[Powers.SLOTS];
    private static final int[] TOTAL = {1, 1, 1, 1};

    private PowerHud() {}

    public static void cooldown(int slot, int ticks) {
        if (slot < 0 || slot >= Powers.SLOTS || Minecraft.getInstance().level == null) return;
        READY[slot] = Minecraft.getInstance().level.getGameTime() + ticks;
        TOTAL[slot] = Math.max(1, ticks);
    }

    /** No point asking the server while the move is still cooling. */
    public static boolean ready(int slot) {
        var level = Minecraft.getInstance().level;
        return level == null || level.getGameTime() >= READY[slot];
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "armor_powers", (gui, g, partial, w, h) -> draw(g, partial, w, h));
    }

    private static void draw(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || mc.player.isSpectator() || ClientScenes.running()) return;
        String set = Powers.worn(mc.player);
        String[] marks = MARKS.getOrDefault(Powers.look(mc.player), MARKS.get(set));
        if (marks == null) return;
        int size = SIZE, step = STEP;
        int x = w / 2 + 91 + 8, y = h - size - 2;
        if (!mc.player.getOffhandItem().isEmpty() && mc.options.mainHand().get() == net.minecraft.world.entity.HumanoidArm.LEFT) x += 29;
        long now = mc.level.getGameTime();
        for (int s = 0; s < marks.length; s++) {
            String k = PowerKeys.KEYS[s].getTranslatedKeyMessage().getString();
            if (k.startsWith("Button ")) k = "M" + k.substring(7);
            if (k.length() > 3) k = k.substring(0, 3);
            slot(g, mc, marks[s], x + s * step, y, READY[s], TOTAL[s], now, partial, k, s == 1 ? 0xFFE0B850 : 0xFFC8C8DA);
        }
        int ex = x + marks.length * step + 2;
        if (set.equals("harbinger") || set.equals("dragon")) {
            float f = PowerKeys.fuel();
            g.fill(ex, y, ex + 4, y + size, 0xB0101014);
            int fill = Mth.ceil((size - 2) * f);
            g.fill(ex + 1, y + size - 1 - fill, ex + 3, y + size - 1, PowerKeys.jetting() ? 0xFFFFB347 : 0xFFE07B2C);
        } else if (set.equals("helvar")) {
            int souls = SoulLedger.total(mc.player);
            g.drawString(mc.font, "☠ " + souls, ex, y + size / 2 - 4, 0xFF7FE7FF, true);
        }
    }

    /** One move's slot ({@code bx}, {@code y} its corner): its mark, its cooldown draining from the top with the seconds left, and its key above it. The boss weapons' HUD draws the same. */
    public static void slot(GuiGraphics g, Minecraft mc, String mark, int bx, int y, long ready, int total, long now, float partial, String key, int accent) {
        int size = SIZE;
        float left = Math.min(1, (ready - now - partial) / total);
        boolean cooling = left > 0;
        g.fill(bx, y, bx + size, y + size, 0xC0101014);
        g.renderOutline(bx, y, size, size, cooling ? 0xFF55556A : accent);
        drawMark(g, mc, mark, bx + (size - 16) / 2, y + (size - 16) / 2);
        // everything over the icon sits above it (an item is drawn well in front of the plane)
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        if (cooling) {
            int fill = Mth.ceil((size - 2) * left);
            g.fill(bx + 1, y + 1, bx + size - 1, y + 1 + fill, 0xB4000000);
            double secs = Math.max(0, (ready - now - partial) / 20.0);
            String t = secs >= 1 ? String.valueOf((int) Math.ceil(secs)) : String.format(java.util.Locale.ROOT, "%.1f", secs);
            g.drawString(mc.font, t, bx + size / 2 - mc.font.width(t) / 2, y + size / 2 - 4, 0xFFFFFFFF, true);
        }
        int kw = mc.font.width(key);
        g.fill(bx, y - 10, bx + kw + 4, y - 1, 0xC0101014);
        g.drawString(mc.font, key, bx + 2, y - 9, cooling ? 0xFF9A9AAA : 0xFFFFFFFF, false);
        g.pose().popPose();
    }

    private static void drawMark(GuiGraphics g, Minecraft mc, String mark, int x, int y) {
        if (mark.startsWith("gui:")) {
            g.blit(new ResourceLocation("groidcinematics", "textures/gui/power/" + mark.substring(4) + ".png"), x, y, 0, 0, 16, 16, 16, 16);
            return;
        }
        ItemStack stack = ICONS.computeIfAbsent(mark, m -> {
            for (String id : m.split("\\|")) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
                if (item != null && item != net.minecraft.world.item.Items.AIR) return new ItemStack(item);
            }
            return ItemStack.EMPTY;
        });
        if (!stack.isEmpty()) g.renderItem(stack, x, y);
    }
}
