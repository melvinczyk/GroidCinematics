package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.armor.power.SoulLedger;
import com.groid.cinematics.cinema.client.ClientScenes;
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
    /** Each set's two moves, marked with an item of the game's that looks the part. */
    private static final Map<String, String[]> MARKS = Map.of(
            "harbinger", new String[] {"minecraft:firework_rocket", "minecraft:end_rod"},
            "roaring", new String[] {"minecraft:netherite_sword", "minecraft:echo_shard", "minecraft:amethyst_shard"},
            "paladin", new String[] {"minecraft:soul_lantern", "minecraft:shield", "minecraft:soul_torch"},
            "helvar", new String[] {"minecraft:soul_campfire", "minecraft:sculk_catalyst"},
            "ouros", new String[] {"minecraft:ender_eye", "minecraft:redstone"},
            "boros", new String[] {"minecraft:fire_charge", "minecraft:spectral_arrow"},
            "nameless", new String[] {"minecraft:iron_axe", "minecraft:lightning_rod"},
            "realm", new String[] {"minecraft:piston", "minecraft:anvil", "minecraft:copper_block"},
            "lux", new String[] {"minecraft:blaze_powder", "minecraft:magma_block", "minecraft:fire_charge", "minecraft:magma_cream"},
            "enforcer", new String[] {"minecraft:wither_skeleton_skull", "minecraft:blaze_powder", "minecraft:magma_cream"});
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
        String[] marks = MARKS.get(set);
        if (marks == null) return;
        int x = w / 2 + 91 + 8, y = h - 22;
        if (!mc.player.getOffhandItem().isEmpty() && mc.options.mainHand().get() == net.minecraft.world.entity.HumanoidArm.LEFT) x += 29;
        long now = mc.level.getGameTime();
        for (int s = 0; s < marks.length; s++) {
            int bx = x + s * 24;
            g.fill(bx, y, bx + 22, y + 22, 0xB0101014);
            g.renderOutline(bx, y, 22, 22, s == 1 ? 0xFFC9A44A : 0xFF8A8A9A);
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(marks[s]));
            if (item != null) g.renderItem(new ItemStack(item), bx + 3, y + 3);
            float left = (READY[s] - now - partial) / TOTAL[s];
            if (left > 0) {
                int fill = Mth.ceil(20 * Math.min(1, left));
                g.fill(bx + 1, y + 1 + (20 - fill), bx + 21, y + 21, 0xA0000000);
                String secs = String.valueOf((int) Math.ceil((READY[s] - now) / 20.0));
                g.drawString(mc.font, secs, bx + 11 - mc.font.width(secs) / 2, y + 7, 0xFFFFFFFF, true);
            }
            Component key = PowerKeys.KEYS[s].getTranslatedKeyMessage();
            String k = key.getString();
            if (k.length() > 3) k = k.substring(0, 3);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.drawString(mc.font, k, bx + 2, y - 9, 0xFFD8D8D8, true);
            g.pose().popPose();
        }
        int ex = x + marks.length * 24 + 2;
        if (set.equals("harbinger")) {
            float f = PowerKeys.fuel();
            g.fill(ex, y, ex + 4, y + 22, 0xB0101014);
            int fill = Mth.ceil(20 * f);
            g.fill(ex + 1, y + 21 - fill, ex + 3, y + 21, PowerKeys.jetting() ? 0xFFFFB347 : 0xFFE07B2C);
        } else if (set.equals("helvar")) {
            int souls = SoulLedger.total(mc.player);
            g.drawString(mc.font, "☠ " + souls, ex, y + 7, 0xFF7FE7FF, true);
        }
    }
}
