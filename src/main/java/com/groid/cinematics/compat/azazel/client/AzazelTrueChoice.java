package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.client.gui.AzazelHumanCutsceneScreen;
import com.benji.netherman.entity.AzazelHumanEntity;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The True Azazel's offer, answered on our screen instead of the mod's: once the Sleeper Wakes has been watched, the mod's own screen for
 * his offer (its state 3) is replaced by this one. The answer goes to the server ({@link CineNetwork.Choose}), which plays The Bow or
 * The Refusal and then runs the mod's own answer. A screen the mod opens for him at any other time is left as it is.
 */
public final class AzazelTrueChoice {
    private static int offered = -1;
    /** The mod's own screen for him is kept shut until this game time (his states are held by a scene, and its screen would sit open over it). */
    private static long shutUntil;

    private AzazelTrueChoice() {}

    /** The Sleeper Wakes is over on this client: his offer is next. */
    static void offerFor(@Nullable Entity boss) {
        offered = boss == null ? -1 : boss.getId();
    }

    /** The mod's screen for him is not wanted for the next {@code ticks} (a scene of ours is holding him, or has just let him go). */
    static void shut(int ticks) {
        var level = Minecraft.getInstance().level;
        if (level != null) shutUntil = Math.max(shutUntil, level.getGameTime() + ticks);
    }

    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof AzazelHumanCutsceneScreen)) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (offered >= 0 && level.getEntity(offered) instanceof AzazelHumanEntity a && a.isAlive() && a.getEntityData().get(AzazelHumanEntity.BOSS_STATE) == 3) {
            event.setNewScreen(new Offer(a));
        } else if (level.getGameTime() < shutUntil || com.groid.cinematics.cinema.client.ClientScenes.running()) {
            event.setCanceled(true);
        }
    }

    /** Dev: answers the offer as a click would. */
    public static void answer(int action) {
        if (offered >= 0) CineNetwork.CHANNEL.sendToServer(new CineNetwork.Choose(offered, action));
        offered = -1;
        shut(80);
        Minecraft.getInstance().setScreen(null);
    }

    private static final class Offer extends Screen {
        private final AzazelHumanEntity boss;

        Offer(AzazelHumanEntity boss) {
            super(Component.translatable(AzazelTrueStage.T + "offer"));
            this.boss = boss;
        }

        @Override
        protected void init() {
            int cx = width / 2, y = height / 2 + 30;
            addRenderableWidget(Button.builder(Component.translatable(AzazelTrueStage.T + "bow"), b -> answer(0)).bounds(cx - 160, y, 150, 24).build());
            addRenderableWidget(Button.builder(Component.translatable(AzazelTrueStage.T + "refuse"), b -> answer(1)).bounds(cx + 10, y, 150, 24).build());
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void tick() {
            super.tick();
            if (!boss.isAlive() || boss.getEntityData().get(AzazelHumanEntity.BOSS_STATE) != 3) {
                offered = -1;
                onClose();
            }
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float partial) {
            g.fillGradient(0, 0, width, height, 0xB0000000, 0xE0200608);
            g.drawCenteredString(font, Component.translatable(AzazelTrueStage.T + "offer"), width / 2, height / 2 - 34, 0xF2C25A);
            g.drawCenteredString(font, Component.translatable(AzazelTrueStage.T + "offer_sub"), width / 2, height / 2 - 14, 0xB0A090);
            super.render(g, mx, my, partial);
        }
    }
}
