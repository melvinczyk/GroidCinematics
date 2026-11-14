/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.ClickEvent
 *  net.minecraft.network.chat.ClickEvent$Action
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.ComponentContents
 *  net.minecraft.network.chat.contents.TranslatableContents
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingIn
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.CustomizeGuiOverlayEvent$BossEventProgress
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.client.event.InputEvent$InteractionKeyMappingTriggered
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.HologramEntity;
import com.groid.cinematics.added.exomech.HologramSelection;
import com.groid.cinematics.added.exomech.MechClientConfig;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import com.groid.cinematics.added.exomech.client.ExoProjectileRenderer;
import com.groid.cinematics.added.exomech.client.GeometryEffectRenderer;
import com.groid.cinematics.added.exomech.client.HologramRenderer;
import com.groid.cinematics.added.exomech.client.MechRenderer;
import com.groid.cinematics.added.exomech.client.WorldEntryNoticeState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class ClientEvents {
    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)GeneratedMod.MECH.get(), MechRenderer::new);
        event.registerEntityRenderer((EntityType)GeneratedMod.HOLOGRAM.get(), HologramRenderer::new);
        event.registerEntityRenderer((EntityType)GeneratedMod.EFFECT.get(), GeometryEffectRenderer::new);
        event.registerEntityRenderer((EntityType)GeneratedMod.PROJECTILE.get(), ExoProjectileRenderer::new);
    }

    @Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
    public static final class Hud {
        private static final WorldEntryNoticeState ENTRY_NOTICES = new WorldEntryNoticeState();

        @SubscribeEvent
        public static void modelCredits(ClientPlayerNetworkEvent.LoggingIn event) {
      if (true) return;   // GROID: no text on screen
            ENTRY_NOTICES.loggedIn();
        }

        @SubscribeEvent
        public static void clearEntryNotices(ClientPlayerNetworkEvent.LoggingOut event) {
            ENTRY_NOTICES.loggedOut();
        }

        @SubscribeEvent
        public static void showEntryNotices(TickEvent.ClientTickEvent event) {
      if (true) return;   // GROID: no text on screen
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (!ENTRY_NOTICES.consume(mc.player != null && mc.level != null && mc.screen == null, (Boolean)MechClientConfig.LOGIN_CREDITS_ENABLED.get())) {
                return;
            }
            Hud.displayCredits();
        }

        private static void displayCredits() {
            String creatorUrl = "https://space.bilibili.com/3546936195943180";
            Minecraft.getInstance().gui.getChat().addMessage((Component)Component.translatable((String)"message.starmech.model_credit").withStyle(ChatFormatting.YELLOW).append((Component)Component.translatable((String)"message.starmech.follow_creator").withStyle(style -> style.withColor(ChatFormatting.GOLD).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, creatorUrl)))));
            String authorUrl = "https://space.bilibili.com/1593122193";
            Minecraft.getInstance().gui.getChat().addMessage((Component)Component.translatable((String)"message.starmech.author_credit").withStyle(ChatFormatting.YELLOW).append((Component)Component.translatable((String)"message.starmech.follow_creator").withStyle(style -> style.withColor(ChatFormatting.GOLD).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, authorUrl)))));
        }

        @SubscribeEvent
        public static void select(InputEvent.InteractionKeyMappingTriggered event) {
            if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null || mc.screen != null) {
                return;
            }
            HologramEntity target = HologramSelection.target((Player)mc.player);
            if (target == null) {
                return;
            }
            SelectionNetwork.CHANNEL.sendToServer(new SelectionNetwork.Select(target.getId()));
            event.setCanceled(true);
            event.setSwingHand(true);
        }

        @SubscribeEvent
        public static void boss(CustomizeGuiOverlayEvent.BossEventProgress event) {
            TranslatableContents text;
            ComponentContents componentContents = event.getBossEvent().getName().getContents();
            if (componentContents instanceof TranslatableContents && (text = (TranslatableContents)componentContents).getKey().startsWith("boss.starmech.")) {
                event.setCanceled(true);
                event.setIncrement(0);
            }
        }
    }
}

