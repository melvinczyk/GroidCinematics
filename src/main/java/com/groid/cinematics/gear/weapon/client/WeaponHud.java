package com.groid.cinematics.gear.weapon.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.groid.cinematics.gear.armor.power.client.PowerHud;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import java.util.HashMap;
import java.util.Map;

/**
 * A boss weapon's two moves, left of the hotbar while it is in the main hand, in the armor powers' own slots ({@link PowerHud#slot}): each move's
 * mark, how it is done (right-click, sneak + right-click), and its cooldown draining away; for a weapon with forms, the form it is in.
 */
public final class WeaponHud {
    private static final Map<String, String[]> MARKS = new HashMap<>();
    private static final Map<String, long[]> READY = new HashMap<>();
    private static final Map<String, int[]> TOTAL = new HashMap<>();

    private WeaponHud() {}

    /** The marks of the moves of one form of a weapon ({@code key} "id#form"), as the armor's are: "gui:name" a picture of ours, else item ids, "a|b" the first the game has. */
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
        int n = Math.min(Weapons.MOVES, marks.length);
        int x = w / 2 - 91 - 8 - n * PowerHud.STEP + 4, y = h - PowerHud.SIZE - 2;
        if (!mc.player.getOffhandItem().isEmpty() && mc.options.mainHand().get() == net.minecraft.world.entity.HumanoidArm.RIGHT) x -= 29;
        long now = mc.level.getGameTime();
        long[] ready = READY.getOrDefault(key, new long[Weapons.MOVES]);
        int[] total = TOTAL.getOrDefault(key, new int[] {1, 1});
        // the second form (the souls, the omen) is outlined in its own light
        int edge = Weapons.form(stack) == 1 ? 0xFF4FD8F0 : 0xFFC8C8DA;
        String use = mc.options.keyUse.getTranslatedKeyMessage().getString();
        use = use.equals("Right Button") ? "RMB" : use.startsWith("Button ") ? "M" + use.substring(7) : use.length() > 3 ? use.substring(0, 3) : use;
        String[] how = {use, "⇧" + use};
        for (int s = 0; s < n; s++)
            PowerHud.slot(g, mc, marks[s], x + s * PowerHud.STEP, y, ready[s], total[s], now, partial, how[s], s == 1 ? 0xFFE0B850 : edge);
    }
}
