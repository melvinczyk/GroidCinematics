package com.groid.cinematics.memory.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import static com.groid.cinematics.board.client.ForgeFx.*;

/** What the delve's screens share: item icons at any size, a panel, big titles, rarity colours. Icons come by id from data, a rune standing in when a mod is not installed. */
final class DelveUi {
    static final int GOOD = 0x8FE08F, BAD = 0xE06F5F, POINTS = 0xB560FF, BLUE = 0x7FD0E8, GOLD = 0xFFD24A, RED = 0xFF8A6A;

    private DelveUi() {}

    /** The item {@code id} as a stack; the blank rune when it is not installed. */
    static ItemStack icon(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id == null ? "" : id);
        if (r == null || !ForgeRegistries.ITEMS.containsKey(r)) r = new ResourceLocation("groidcinematics", "rune_blank");
        return new ItemStack(ForgeRegistries.ITEMS.getValue(r));
    }

    /**
     * An icon named in data: a bare name is one of the delve's own textures (textures/gui/delve/, the Hungry packs), always there; {@code mod:item} is an item.
     */
    static void draw(GuiGraphics g, String id, float x, float y, float size) {
        if (id == null || id.isEmpty()) return;
        if (id.indexOf(':') >= 0) {
            item(g, icon(id), x, y, size);
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16f, size / 16f, 1);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(new ResourceLocation("groidcinematics", "textures/gui/delve/" + id + ".png"), 0, 0, 0, 0, 16, 16, 16, 16);
        g.pose().popPose();
    }

    /** A stack sent as its saved tag ({@code ItemStack.save}), empty if it will not read. */
    static ItemStack parse(String snbt) {
        try {
            return ItemStack.of(TagParser.parseTag(snbt));
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    /** {@code s} drawn {@code size} pixels square. */
    static void item(GuiGraphics g, ItemStack s, float x, float y, float size) {
        if (s.isEmpty()) return;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16f, size / 16f, 1);
        g.renderItem(s, 0, 0);
        g.pose().popPose();
    }

    /** The screen behind a panel, and the panel in its own colour. */
    static void panel(GuiGraphics g, int screenW, int screenH, float x, float y, float w, float h, int edge) {
        g.fill(0, 0, screenW, screenH, 0xA0080503);
        fill(g, x, y, x + w, y + h, SOOT, .97f);
        frame(g, x, y, w, h, 1, edge, 1);
    }

    /** A centred title at twice the size. */
    static void bigTitle(GuiGraphics g, String s, float cx, float y, int rgb) {
        g.pose().pushPose();
        g.pose().translate(cx - font().width(s), y, 0);
        g.pose().scale(2, 2, 1);
        text(g, s, 0, 0, rgb, 1);
        g.pose().popPose();
    }

    /** {@code icon n} right-aligned at {@code right}. */
    static void amount(GuiGraphics g, ItemStack icon, String n, float right, float y, int rgb) {
        textR(g, n, right, y, rgb, 1);
        item(g, icon, right - font().width(n) - 12, y - 1, 10);
    }

    static int rarity(String r) {
        return switch (r) {
            case "rare" -> 0x55FFFF;
            case "epic" -> 0xFF55FF;
            case "legendary" -> 0xFFAA00;
            default -> 0xE0E0E0;
        };
    }
}
