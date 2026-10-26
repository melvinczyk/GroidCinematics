package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.gear.armor.power.SoulLedger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The pages of a {@link SoulLedger}: every soul written in, by name and tally, in the book's own ink; the newest on the last page. */
public class LedgerScreen extends Screen {
    private static final int PER_PAGE = 11, INK = 0xFF2A1F3A, FADED = 0xFF6B5B78;
    private final List<String[]> lines = new ArrayList<>();
    private final int total;
    private int page;

    private LedgerScreen(ItemStack stack) {
        super(Component.translatable("screen.groidcinematics.ledger"));
        for (Map.Entry<String, Integer> e : SoulLedger.entries(stack).entrySet()) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(e.getKey()));
            String name = type == null ? e.getKey() : type.getDescription().getString();
            lines.add(new String[] {name, "×" + e.getValue()});
        }
        total = SoulLedger.total(stack);
        page = Math.max(0, pages() - 1);
    }

    public static void open(ItemStack stack) {
        Minecraft.getInstance().setScreen(new LedgerScreen(stack));
    }

    private int pages() {
        return Math.max(1, (lines.size() + PER_PAGE - 1) / PER_PAGE);
    }

    @Override
    protected void init() {
        int x = (width - 192) / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> page = Math.max(0, page - 1)).bounds(x + 40, 162, 20, 14).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> page = Math.min(pages() - 1, page + 1)).bounds(x + 132, 162, 20, 14).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        int x = (width - 192) / 2, y = 2;
        g.blit(BookViewScreen.BOOK_LOCATION, x, y, 0, 0, 192, 192);
        Component title = Component.translatable("screen.groidcinematics.ledger.title", minecraft.player == null ? "" : minecraft.player.getName().getString());
        g.drawString(font, title, x + 96 - font.width(title) / 2, y + 16, INK, false);
        String count = Component.translatable("screen.groidcinematics.ledger.count", total, SoulLedger.CAP).getString();
        g.drawString(font, count, x + 96 - font.width(count) / 2, y + 28, FADED, false);
        if (lines.isEmpty()) {
            Component none = Component.translatable("screen.groidcinematics.ledger.empty");
            g.drawWordWrap(font, none, x + 36, y + 50, 116, FADED);
        }
        for (int i = 0; i < PER_PAGE; i++) {
            int at = page * PER_PAGE + i;
            if (at >= lines.size()) break;
            String[] l = lines.get(at);
            String name = font.plainSubstrByWidth(l[0], 92);
            int ly = y + 44 + i * 10;
            g.drawString(font, name, x + 36, ly, INK, false);
            g.drawString(font, l[1], x + 154 - font.width(l[1]), ly, INK, false);
        }
        String pg = (page + 1) + " / " + pages();
        g.drawString(font, pg, x + 96 - font.width(pg) / 2, y + 163, FADED, false);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
