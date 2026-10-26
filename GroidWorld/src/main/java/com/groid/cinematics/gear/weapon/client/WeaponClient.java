package com.groid.cinematics.gear.weapon.client;

import com.groid.cinematics.gear.weapon.WeaponArt;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

/** The boss weapons on the client: their models in a player's hands, the HUD, and what their tooltips say they do. */
public final class WeaponClient {
    private WeaponClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(WeaponHud::register);
        modBus.addListener(WeaponModels::registerAdditional);
        modBus.addListener(WeaponModels::bake);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(WeaponModels::hookRenderers));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, WeaponClient::tooltip);
    }

    /**
     * The weapon's moves, for its form ({@code weapon.groidcinematics.<item>.<form>.<move>}), in place of the lines where the mod said
     * what its right-click did (which is ours now).
     */
    private static void tooltip(ItemTooltipEvent e) {
        ItemStack stack = e.getItemStack();
        WeaponArt art = Weapons.art(stack);
        if (art == null) return;
        List<Component> tip = e.getToolTip();
        String id = Weapons.id(stack).getPath();
        String desc = stack.getDescriptionId();
        tip.removeIf(c -> c.getContents() instanceof TranslatableContents t && t.getKey().startsWith(desc + ".desc")
                || c.getString().contains("Right-click") || c.getString().contains("Right-Click") || c.getString().contains("Full bar"));
        String p = "weapon.groidcinematics." + id;
        int form = Weapons.form(stack);
        int at = Math.min(tip.size(), 1);
        List<Component> ours = new java.util.ArrayList<>();
        ours.add(Component.translatable("weapon.groidcinematics.header").withStyle(ChatFormatting.GOLD));
        if (art.forms() > 1) ours.add(Component.translatable(p + ".form." + form).withStyle(form == 1 ? ChatFormatting.AQUA : ChatFormatting.WHITE));
        Component use = Component.keybind("key.use");
        ours.add(Component.translatable("weapon.groidcinematics.line", use, Component.translatable(p + "." + form + ".0")).withStyle(ChatFormatting.GRAY));
        ours.add(Component.translatable("weapon.groidcinematics.line", Component.translatable("weapon.groidcinematics.sneak", use),
                Component.translatable(p + "." + form + ".1")).withStyle(ChatFormatting.GRAY));
        if (net.minecraft.locale.Language.getInstance().has(p + "." + form + ".passive"))
            ours.add(Component.translatable(p + "." + form + ".passive").withStyle(ChatFormatting.DARK_AQUA));
        if (art.forms() > 1)
            ours.add(Component.translatable("weapon.groidcinematics.line", Component.keybind("key.swapOffhand"), Component.translatable(p + ".switch")).withStyle(ChatFormatting.GRAY));
        tip.addAll(at, ours);
    }
}
