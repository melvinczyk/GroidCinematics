package com.groid.cinematics.gear.weapon.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/**
 * A boss weapon's two moves, left of the hotbar while it is in the main hand: each move's mark, how it is done (right-click, sneak +
 * right-click), and its cooldown draining away; for a weapon with forms, the form it is in.
 */
public final class WeaponHud {
    private static final Map<String, String[]> MARKS = new HashMap<>();
    private static final Map<String, long[]> READY = new HashMap<>();
    private static final Map<String, int[]> TOTAL = new HashMap<>();

    private WeaponHud() {}

    /** The marks (items that look the part) of the moves of one form of a weapon ({@code key} "id#form"). */
    public static void marks(String key, String... items) {
        MARKS.put(key, items);
    }

    public static void cooldown(String key, int move, int ticks) {
        if (move < 0 || move >= Weapons.MOVES || Minecraft.getInstance().level == null) return;
        READY.computeIfAbsent(key, k -> new long[Weapons.MOVES])[move] = Minecraft.getInstance().level.getGameTime() + ticks;
        TOTAL.computeIfAbsent(key, k -> new int[] {1, 1})[move] = Math.max(1, ticks);
    }

    /** No point asking the server while the move is still cooling. */
    public static boolean ready(String key, int move) {
        var level = Minecraft.getInstance().level;
        long[] r = READY.get(key);
        return level == null || r == null || level.getGameTime() >= r[move];
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "boss_weapon", (gui, g, partial, w, h) -> draw(g, partial, w, h));
    }

    private static void draw(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || mc.player.isSpectator() || ClientScenes.running()) return;
        ItemStack stack = mc.player.getMainHandItem();
        if (Weapons.art(stack) == null) return;
        String key = Weapons.key(stack);
        String[] marks = MARKS.get(key);
        if (marks == null) return;
        int x = w / 2 - 91 - 8 - Weapons.MOVES * 24, y = h - 22;
        if (!mc.player.getOffhandItem().isEmpty() && mc.options.mainHand().get() == net.minecraft.world.entity.HumanoidArm.RIGHT) x -= 29;
        long now = mc.level.getGameTime();
        long[] ready = READY.getOrDefault(key, new long[Weapons.MOVES]);
        int[] total = TOTAL.getOrDefault(key, new int[] {1, 1});
        int form = Weapons.form(stack);
        int edge = form == 1 ? 0xFF4FD8F0 : 0xFF8A8A9A;
        String[] how = {mc.options.keyUse.getTranslatedKeyMessage().getString(), "⇧" + mc.options.keyUse.getTranslatedKeyMessage().getString()};
        for (int s = 0; s < Weapons.MOVES && s < marks.length; s++) {
            int bx = x + s * 24;
            g.fill(bx, y, bx + 22, y + 22, 0xB0101014);
            g.renderOutline(bx, y, 22, 22, s == 1 ? 0xFFC9A44A : edge);
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(marks[s]));
            if (item != null) g.renderItem(new ItemStack(item), bx + 3, y + 3);
            float left = (ready[s] - now - partial) / total[s];
            if (left > 0) {
                int fill = Mth.ceil(20 * Math.min(1, left));
                g.fill(bx + 1, y + 1 + (20 - fill), bx + 21, y + 21, 0xA0000000);
                String secs = String.valueOf((int) Math.ceil((ready[s] - now) / 20.0));
                g.drawString(mc.font, secs, bx + 11 - mc.font.width(secs) / 2, y + 7, 0xFFFFFFFF, true);
            }
            String k = how[s];
            if (k.length() > 4) k = k.substring(0, 4);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.drawString(mc.font, k, bx + 2, y - 9, 0xFFD8D8D8, true);
            g.pose().popPose();
        }
    }
}
