package com.groid.cinematics.view.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Battle view, for the one viewed: an Eye of Ender top centre with how many are watching them now (sent by {@code view/BattleView}). */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WatchedEye {
    private static final ItemStack EYE = new ItemStack(Items.ENDER_EYE);
    private static int count;

    private WatchedEye() {}

    public static void set(int c) {
        count = c;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (Minecraft.getInstance().level == null) count = 0;                                         // a new world, a new audience
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (count <= 0 || mc.options.hideGui || ClientScenes.running()) return;
        GuiGraphics g = e.getGuiGraphics();
        String n = String.valueOf(count);
        int w = e.getWindow().getGuiScaledWidth();
        int x = (w - 16 - 2 - mc.font.width(n)) / 2;
        g.renderItem(EYE, x, 4);
        g.drawString(mc.font, n, x + 18, 8, 0xFFFFFF, true);
    }
}
