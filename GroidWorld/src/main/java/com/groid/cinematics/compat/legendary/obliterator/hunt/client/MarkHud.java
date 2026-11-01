package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.board.client.ForgeFx;
import com.groid.cinematics.compat.legendary.obliterator.hunt.Mark;
import com.groid.cine.client.ClientScenes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

/** The Obliterator's Mark as green stars (0 to 7) above the hunger bar, lit one per Mark; they glow once the hound is sent. */
public final class MarkHud {
    private static final ResourceLocation LIT = tex("badge_star_mark"), OFF = tex("badge_star_mark_off");
    /** A star's size, and the step between stars: seven fit the hunger bar's width. */
    private static final int W = 11, H = 10, STEP = 11;
    private static int mark;

    private MarkHud() {}

    private static ResourceLocation tex(String n) {
        return new ResourceLocation(GroidCinematics.MOD_ID, "textures/gui/badges/" + n + ".png");
    }

    public static void set(int level) {
        mark = Math.max(0, Math.min(Mark.MAX, level));
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "obliterator_mark", MarkHud::draw);
    }

    private static void draw(ForgeGui gui, net.minecraft.client.gui.GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mark <= 0 || mc.player == null || mc.level == null || mc.options.hideGui || mc.player.isSpectator() || ClientScenes.running()) return;
        int x0 = w / 2 + 91 - (Mark.MAX - 1) * STEP - W, y = h - gui.rightHeight - 1;
        gui.rightHeight += H + 1;
        float pulse = mark >= Mark.HUNTED ? .8f + .2f * net.minecraft.util.Mth.sin(mc.level.getGameTime() / 6f) : 1f;
        for (int i = 0; i < Mark.MAX; i++) ForgeFx.sprite(g, i < mark ? LIT : OFF, x0 + i * STEP, y, W, H, i < mark ? pulse : 1f);
    }
}
