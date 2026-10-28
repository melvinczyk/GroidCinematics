package com.groid.cinematics.view.client;

import com.google.common.collect.Ordering;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The viewed player's own HUD in place of the viewer's: each vanilla HUD piece the viewer would see (as a spectator: the spectator hotbar and
 * nothing else) is swapped, in its own slot of the overlay order, for the same piece drawn from the viewed player: hotbar and offhand, attack charge,
 * crosshair, hearts (poisoned, withered, frozen, absorption, hardcore, regeneration's wave, the flash when hit), armor, food (with hunger's green and
 * the shake when saturation is gone), air, mount health, experience, the held item's name, effect icons, and the pumpkin, powder snow and spyglass
 * overlays. The game's own code reads the local player for most of these, so it is copied here (from {@code Gui} and {@code ForgeGui}); the survival
 * pieces show only when the viewed one can be hurt, as the game does. Chat, boss bars, titles, the tab list and the debug screen stay the viewer's; the
 * rest of the viewer's own HUD (a minimap, other mods' panels, the scoreboard) is hidden while viewing.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ViewOverlay {
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation PUMPKIN = new ResourceLocation("textures/misc/pumpkinblur.png");
    private static final ResourceLocation SNOW = new ResourceLocation("textures/misc/powder_snow_outline.png");

    private static final Map<ResourceLocation, Piece> PIECES = Map.ofEntries(
            Map.entry(VanillaGuiOverlay.SPYGLASS.id(), ViewOverlay::spyglass),
            Map.entry(VanillaGuiOverlay.HELMET.id(), ViewOverlay::helmet),
            Map.entry(VanillaGuiOverlay.FROSTBITE.id(), ViewOverlay::frostbite),
            Map.entry(VanillaGuiOverlay.HOTBAR.id(), ViewOverlay::hotbar),
            Map.entry(VanillaGuiOverlay.CROSSHAIR.id(), ViewOverlay::crosshair),
            Map.entry(VanillaGuiOverlay.PLAYER_HEALTH.id(), ViewOverlay::health),
            Map.entry(VanillaGuiOverlay.ARMOR_LEVEL.id(), ViewOverlay::armor),
            Map.entry(VanillaGuiOverlay.FOOD_LEVEL.id(), ViewOverlay::food),
            Map.entry(VanillaGuiOverlay.AIR_LEVEL.id(), ViewOverlay::air),
            Map.entry(VanillaGuiOverlay.MOUNT_HEALTH.id(), ViewOverlay::mount),
            Map.entry(VanillaGuiOverlay.JUMP_BAR.id(), (g, gui, t, d, w, h, pt) -> {}),
            Map.entry(VanillaGuiOverlay.EXPERIENCE_BAR.id(), ViewOverlay::experience),
            Map.entry(VanillaGuiOverlay.ITEM_NAME.id(), ViewOverlay::itemName),
            Map.entry(VanillaGuiOverlay.POTION_ICONS.id(), ViewOverlay::effects));

    /** The full-screen pieces, drawn with the HUD hidden (F1) too. */
    /** What stays of the viewer's own HUD while viewing: chat, boss bars (the fight's, as the viewed one sees them), titles, subtitles, the tab list, the debug screen. */
    private static final java.util.Set<ResourceLocation> KEEP = java.util.Set.of(VanillaGuiOverlay.CHAT_PANEL.id(), VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id(), VanillaGuiOverlay.TITLE_TEXT.id(),
            VanillaGuiOverlay.SUBTITLES.id(), VanillaGuiOverlay.PLAYER_LIST.id(), VanillaGuiOverlay.DEBUG_TEXT.id(), VanillaGuiOverlay.FPS_GRAPH.id());
    private static final java.util.Set<ResourceLocation> SCREEN = java.util.Set.of(VanillaGuiOverlay.SPYGLASS.id(), VanillaGuiOverlay.HELMET.id(),
            VanillaGuiOverlay.FROSTBITE.id());

    @FunctionalInterface
    private interface Piece {
        void draw(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial);
    }

    private static final RandomSource RANDOM = RandomSource.create();
    private static int ticks;
    private static int lastHealth, displayHealth;
    private static long lastHealthTime, healthBlinkTime;
    private static int highlightTimer;
    private static ItemStack lastHighlight = ItemStack.EMPTY;
    private static float scopeScale = 0.5F;

    private ViewOverlay() {}

    /** Per client tick while viewing (as {@code Gui.tick}): the clock the hearts blink by, and the held item's name fading. */
    static void tick(ItemStack held) {
        ticks++;
        if (held.isEmpty()) highlightTimer = 0;
        else if (!lastHighlight.isEmpty() && held.getItem() == lastHighlight.getItem() && held.getHoverName().equals(lastHighlight.getHoverName())) {
            if (highlightTimer > 0) highlightTimer--;
        } else highlightTimer = (int) (40.0D * Minecraft.getInstance().options.notificationDisplayTime().get());
        lastHighlight = held;
    }

    static void reset() {
        lastHealth = displayHealth = 0;
        lastHealthTime = healthBlinkTime = 0;
        highlightTimer = 0;
        lastHighlight = ItemStack.EMPTY;
        scopeScale = 0.5F;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void overlay(RenderGuiOverlayEvent.Pre e) {
        // a cutscene the viewed one watches is the viewer's too: its own screen, not their HUD
        if (!ViewClient.active() || com.groid.cine.client.ClientScenes.running()) return;
        Piece piece = PIECES.get(e.getOverlay().id());
        if (piece == null) {
            // the viewer's own HUD (a minimap, other mods' panels, their own vignette) is not theirs to see now
            if (!KEEP.contains(e.getOverlay().id())) e.setCanceled(true);
            return;
        }
        e.setCanceled(true);
        Minecraft mc = Minecraft.getInstance();
        LivingEntity t = ViewClient.viewed();
        CineNetwork.ViewHud d = ViewClient.data();
        if (t == null || d == null || !(mc.gui instanceof ForgeGui gui)) return;
        boolean hud = !mc.options.hideGui;
        if (!hud && !SCREEN.contains(e.getOverlay().id())) return;
        gui.setupOverlayRenderState(true, false);
        piece.draw(e.getGuiGraphics(), gui, t, d, e.getWindow().getGuiScaledWidth(), e.getWindow().getGuiScaledHeight(), e.getPartialTick());
    }

    /** Survival, adventure, or a mob: the hearts, armor, food and air show. */
    private static boolean hurtable(CineNetwork.ViewHud d) {
        return d.mode() == 0 || d.mode() == 2 || d.mode() < 0;
    }

    private static boolean has(CineNetwork.ViewHud d, MobEffect effect) {
        for (MobEffectInstance m : d.effects()) if (m.getEffect() == effect) return true;
        return false;
    }

    private static boolean firstPerson() {
        return Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    // ---- the full-screen overlays

    private static void spyglass(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (firstPerson() && t instanceof Player p && p.isScoping()) {
            scopeScale = Mth.lerp(0.5F * Minecraft.getInstance().getDeltaFrameTime(), scopeScale, 1.125F);
            gui.renderSpyglassOverlay(g, scopeScale);
        } else scopeScale = 0.5F;
    }

    private static void helmet(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        ItemStack head = t.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        if (firstPerson() && head.is(Blocks.CARVED_PUMPKIN.asItem())) texture(g, PUMPKIN, 1.0F, w, h);
    }

    private static void frostbite(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (t.getTicksFrozen() > 0) texture(g, SNOW, t.getPercentFrozen(), w, h);
    }

    private static void texture(GuiGraphics g, ResourceLocation tex, float alpha, int w, int h) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        g.setColor(1.0F, 1.0F, 1.0F, alpha);
        g.blit(tex, 0, 0, -90, 0.0F, 0.0F, w, h, w, h);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    // ---- the hotbar and crosshair

    private static void hotbar(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (d.hotbar().size() < 9) return;
        int sel = Mth.clamp(d.selected(), 0, 8), c = w / 2;
        ItemStack off = d.offhand();
        HumanoidArm offSide = t.getMainArm().getOpposite();
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, -90.0F);
        g.blit(WIDGETS, c - 91, h - 22, 0, 0, 182, 22);
        g.blit(WIDGETS, c - 91 - 1 + sel * 20, h - 22 - 1, 0, 22, 24, 22);
        if (!off.isEmpty()) {
            if (offSide == HumanoidArm.LEFT) g.blit(WIDGETS, c - 91 - 29, h - 23, 24, 22, 29, 24);
            else g.blit(WIDGETS, c + 91, h - 23, 53, 22, 29, 24);
        }
        g.pose().popPose();
        int seed = 1;
        for (int i = 0; i < 9; i++) slot(g, mc, t, d.hotbar().get(i), c - 90 + i * 20 + 2, h - 19, seed++);
        if (!off.isEmpty()) slot(g, mc, t, off, offSide == HumanoidArm.LEFT ? c - 91 - 26 : c + 91 + 10, h - 19, seed);
        RenderSystem.enableBlend();
        if (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR && d.attack() < 1.0F) {
            int x = offSide == HumanoidArm.LEFT ? c + 91 + 6 : c - 91 - 22, y = h - 20, l = (int) (d.attack() * 19.0F);
            g.blit(ICONS, x, y, 0, 94, 18, 18);
            g.blit(ICONS, x, y + 18 - l, 18, 112 - l, 18, l);
        }
        RenderSystem.disableBlend();
    }

    private static void slot(GuiGraphics g, Minecraft mc, LivingEntity t, ItemStack s, int x, int y, int seed) {
        if (s.isEmpty()) return;
        g.renderItem(t, s, x, y, seed);
        g.renderItemDecorations(mc.font, s, x, y);
    }

    private static void crosshair(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!firstPerson()) return;
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, -90.0F);
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        g.blit(ICONS, (w - 15) / 2, (h - 15) / 2, 0, 0, 15, 15);
        if (mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
            float f = d.attack();
            boolean ready = f >= 1.0F && t instanceof Player p && mc.crosshairPickEntity instanceof LivingEntity aim && aim.isAlive() && aim != t
                    && p.getCurrentItemAttackStrengthDelay() > 5.0F;
            int y = h / 2 - 7 + 16, x = w / 2 - 8;
            if (ready) g.blit(ICONS, x, y, 68, 94, 16, 16);
            else if (f < 1.0F) {
                g.blit(ICONS, x, y, 36, 94, 16, 4);
                g.blit(ICONS, x, y, 52, 94, (int) (f * 17.0F), 4);
            }
        }
        RenderSystem.defaultBlendFunc();
        g.pose().popPose();
    }

    // ---- the survival bars (ForgeGui's layout: leftHeight and rightHeight climb as each row is drawn)

    private static void health(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (!hurtable(d)) return;
        RenderSystem.enableBlend();
        int health = Mth.ceil(t.getHealth());
        boolean hit = t.hurtTime > 0 || t.invulnerableTime > 0;
        boolean highlight = healthBlinkTime > ticks && (healthBlinkTime - ticks) / 3L % 2L == 1L;
        if (health < lastHealth && hit) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = ticks + 20;
        } else if (health > lastHealth && hit) {
            lastHealthTime = Util.getMillis();
            healthBlinkTime = ticks + 10;
        }
        if (Util.getMillis() - lastHealthTime > 1000L) {
            displayHealth = health;
            lastHealthTime = Util.getMillis();
        }
        lastHealth = health;
        int healthLast = displayHealth;
        float max = Math.max((float) t.getAttributeValue(Attributes.MAX_HEALTH), Math.max(healthLast, health));
        int absorb = Mth.ceil(Math.max(t.getAbsorptionAmount(), d.absorption()));
        int rows = Mth.ceil((max + absorb) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (rows - 2), 3);
        RANDOM.setSeed(ticks * 312871L);
        int left = w / 2 - 91, top = h - gui.leftHeight;
        gui.leftHeight += rows * rowHeight;
        if (rowHeight != 10) gui.leftHeight += 10 - rowHeight;
        int regen = has(d, MobEffects.REGENERATION) ? ticks % Mth.ceil(max + 5.0F) : -1;
        hearts(g, t, d, left, top, rowHeight, regen, max, health, healthLast, absorb, highlight);
        RenderSystem.disableBlend();
    }

    /** {@code Gui.renderHearts}, with {@code Gui.HeartType} as plain texture offsets. */
    private static void hearts(GuiGraphics g, LivingEntity t, CineNetwork.ViewHud d, int x, int y, int rowHeight, int regen, float max, int health,
                               int healthLast, int absorb, boolean highlight) {
        // NORMAL 2, POISONED 4, WITHERED 6, ABSORBING 8, FROZEN 9 (frozen and absorbing never blink)
        int type = has(d, MobEffects.POISON) ? 4 : has(d, MobEffects.WITHER) ? 6 : t.isFullyFrozen() ? 9 : 2;
        boolean typeBlinks = type != 9;
        int v = 9 * (t.level().getLevelData().isHardcore() ? 5 : 0);
        int hearts = Mth.ceil(max / 2.0D), absorbHearts = Mth.ceil(absorb / 2.0D), full = hearts * 2;
        for (int i = hearts + absorbHearts - 1; i >= 0; --i) {
            int hx = x + i % 10 * 8;
            int hy = y - i / 10 * rowHeight;
            if (health + absorb <= 4) hy += RANDOM.nextInt(2);
            if (i < hearts && i == regen) hy -= 2;
            g.blit(ICONS, hx, hy, 16 + (highlight ? 1 : 0) * 9, v, 9, 9);
            int j = i * 2;
            if (i >= hearts && j - full < absorb) {
                int abType = type == 6 ? 6 : 8;
                g.blit(ICONS, hx, hy, heartU(abType, j - full + 1 == absorb, false, abType != 8), v, 9, 9);
            }
            if (highlight && j < healthLast) g.blit(ICONS, hx, hy, heartU(type, j + 1 == healthLast, true, typeBlinks), v, 9, 9);
            if (j < health) g.blit(ICONS, hx, hy, heartU(type, j + 1 == health, false, typeBlinks), v, 9, 9);
        }
    }

    private static int heartU(int index, boolean half, boolean blinking, boolean canBlink) {
        return 16 + (index * 2 + (half ? 1 : 0) + (canBlink && blinking ? 2 : 0)) * 9;
    }

    private static void armor(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (!hurtable(d)) return;
        RenderSystem.enableBlend();
        int left = w / 2 - 91, top = h - gui.leftHeight, level = d.armor();
        for (int i = 1; level > 0 && i < 20; i += 2) {
            g.blit(ICONS, left, top, i < level ? 34 : i == level ? 25 : 16, 9, 9, 9);
            left += 8;
        }
        gui.leftHeight += 10;
        RenderSystem.disableBlend();
    }

    private static void food(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        Entity vehicle = t.getVehicle();
        if (!hurtable(d) || d.food() < 0 || (vehicle != null && vehicle.showVehicleHealth())) return;
        RenderSystem.enableBlend();
        int left = w / 2 + 91, top = h - gui.rightHeight;
        gui.rightHeight += 10;
        int level = d.food();
        boolean hunger = has(d, MobEffects.HUNGER);
        int icon = hunger ? 52 : 16, background = hunger ? 13 : 0;
        for (int i = 0; i < 10; i++) {
            int idx = i * 2 + 1, x = left - i * 8 - 9, y = top;
            if (d.saturation() <= 0.0F && ticks % (level * 3 + 1) == 0) y = top + (RANDOM.nextInt(3) - 1);
            g.blit(ICONS, x, y, 16 + background * 9, 27, 9, 9);
            if (idx < level) g.blit(ICONS, x, y, icon + 36, 27, 9, 9);
            else if (idx == level) g.blit(ICONS, x, y, icon + 45, 27, 9, 9);
        }
        RenderSystem.disableBlend();
    }

    private static void air(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (!hurtable(d)) return;
        RenderSystem.enableBlend();
        int left = w / 2 + 91, top = h - gui.rightHeight, air = t.getAirSupply(), max = t.getMaxAirSupply();
        if (t.isEyeInFluid(FluidTags.WATER) || air < max) {
            int full = Mth.ceil((air - 2) * 10.0D / max);
            int partialBubble = Mth.ceil(air * 10.0D / max) - full;
            for (int i = 0; i < full + partialBubble; i++) g.blit(ICONS, left - i * 8 - 9, top, i < full ? 16 : 25, 18, 9, 9);
            gui.rightHeight += 10;
        }
        RenderSystem.disableBlend();
    }

    private static void mount(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (!hurtable(d) || !(t.getVehicle() instanceof LivingEntity mount) || !mount.showVehicleHealth()) return;
        RenderSystem.enableBlend();
        int right = w / 2 + 91, health = (int) Math.ceil(mount.getHealth());
        int hearts = Math.min(30, (int) (mount.getMaxHealth() + 0.5F) / 2);
        for (int heart = 0; hearts > 0; heart += 20) {
            int top = h - gui.rightHeight, row = Math.min(hearts, 10);
            hearts -= row;
            for (int i = 0; i < row; i++) {
                int x = right - i * 8 - 9;
                g.blit(ICONS, x, top, 52, 9, 9, 9);
                if (i * 2 + 1 + heart < health) g.blit(ICONS, x, top, 88, 9, 9, 9);
                else if (i * 2 + 1 + heart == health) g.blit(ICONS, x, top, 97, 9, 9, 9);
            }
            gui.rightHeight += 10;
        }
        RenderSystem.disableBlend();
    }

    private static void experience(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (d.mode() != 0 && d.mode() != 2) return;
        Minecraft mc = Minecraft.getInstance();
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        int x = w / 2 - 91, y = h - 29, fill = (int) (d.xpProgress() * 183.0F);
        g.blit(ICONS, x, y, 0, 64, 182, 5);
        if (fill > 0) g.blit(ICONS, x, y, 0, 69, fill, 5);
        if (d.xpLevel() > 0) {
            String s = "" + d.xpLevel();
            int sx = (w - mc.font.width(s)) / 2, sy = h - 35;
            g.drawString(mc.font, s, sx + 1, sy, 0, false);
            g.drawString(mc.font, s, sx - 1, sy, 0, false);
            g.drawString(mc.font, s, sx, sy + 1, 0, false);
            g.drawString(mc.font, s, sx, sy - 1, 0, false);
            g.drawString(mc.font, s, sx, sy, 8453920, false);
        }
        RenderSystem.enableBlend();
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void itemName(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (highlightTimer <= 0 || lastHighlight.isEmpty()) return;
        MutableComponent name = Component.empty().append(lastHighlight.getHoverName()).withStyle(lastHighlight.getRarity().getStyleModifier());
        if (lastHighlight.hasCustomHoverName()) name.withStyle(ChatFormatting.ITALIC);
        Component tip = lastHighlight.getHighlightTip(name);
        int tw = mc.font.width(tip), x = (w - tw) / 2, y = h - Math.max(Math.max(gui.leftHeight, gui.rightHeight), 59);
        if (!hurtable(d)) y += 14;
        int a = Math.min(255, (int) (highlightTimer * 256.0F / 10.0F));
        if (a <= 0) return;
        g.fill(x - 2, y - 2, x + tw + 2, y + 9 + 2, mc.options.getBackgroundColor(0));
        g.drawString(mc.font, tip, x, y, 0xFFFFFF + (a << 24));
    }

    /** {@code Gui.renderEffects} over the viewed one's effects: helpful ones on the top row, harmful below, blinking in their last ten seconds. */
    private static void effects(GuiGraphics g, ForgeGui gui, LivingEntity t, CineNetwork.ViewHud d, int w, int h, float partial) {
        if (d.effects().isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        RenderSystem.enableBlend();
        int good = 0, bad = 0;
        List<Runnable> icons = new ArrayList<>();
        for (MobEffectInstance m : Ordering.natural().reverse().sortedCopy(d.effects())) {
            IClientMobEffectExtensions r = IClientMobEffectExtensions.of(m);
            if (!r.isVisibleInGui(m) || !m.showIcon()) continue;
            int x = w, y = 1;
            if (m.getEffect().isBeneficial()) x -= 25 * ++good;
            else {
                x -= 25 * ++bad;
                y += 26;
            }
            float alpha = 1.0F;
            if (m.isAmbient()) g.blit(AbstractContainerScreen.INVENTORY_LOCATION, x, y, 165, 166, 24, 24);
            else {
                g.blit(AbstractContainerScreen.INVENTORY_LOCATION, x, y, 141, 166, 24, 24);
                if (m.endsWithin(200)) {
                    int k = m.getDuration(), l = 10 - k / 20;
                    alpha = Mth.clamp(k / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F) + Mth.cos(k * Mth.PI / 5.0F) * Mth.clamp(l / 10.0F * 0.25F, 0.0F, 0.25F);
                }
            }
            if (!r.renderGuiIcon(m, gui, g, x, y, 0.0F, alpha)) {
                TextureAtlasSprite sprite = mc.getMobEffectTextures().get(m.getEffect());
                float a = alpha;
                int ix = x, iy = y;
                icons.add(() -> {
                    g.setColor(1.0F, 1.0F, 1.0F, a);
                    g.blit(ix + 3, iy + 3, 0, 18, 18, sprite);
                    g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                });
            }
        }
        icons.forEach(Runnable::run);
    }
}
