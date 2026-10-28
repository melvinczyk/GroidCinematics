package com.groid.cinematics.solo.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.UUID;

/**
 * A player's top kills, over their name tag in gold: the bosses they hold the fastest solo of (bosses nobody soloed never count), sent by
 * {@code solo/SoloBoard}. Drawn as the game draws the name itself (seen through walls unless they sneak), a line higher.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TopKillsTag {
    private static Map<UUID, Integer> counts = Map.of();

    private TopKillsTag() {}

    public static void set(Map<UUID, Integer> c) {
        counts = Map.copyOf(c);
    }

    public static int count(UUID id) {
        return counts.getOrDefault(id, 0);
    }

    @SubscribeEvent
    public static void nameTag(RenderNameTagEvent e) {
        if (!(e.getEntity() instanceof Player pl) || e.getResult() == Event.Result.DENY) return;
        int n = count(pl.getUUID());
        if (n <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        // as LivingEntityRenderer.shouldShowName: never your own, nor the invisible, nor with names hidden (F1)
        if (mc.player == null || pl == mc.getCameraEntity() || pl.isInvisibleTo(mc.player) || !Minecraft.renderNames()) return;
        double d = mc.getEntityRenderDispatcher().distanceToSqr(pl);
        if (d > 4096) return;
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        // over the name; PlayerRenderer lifts the name a line itself when a below-name score is shown
        float lift = d < 100 && pl.getScoreboard().getDisplayObjective(2) != null ? 9.0F * 1.15F * 0.025F : 0;
        pose.translate(0, pl.getNameTagOffsetY() + lift, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(-0.025F, -0.025F, 0.025F);
        Matrix4f m = pose.last().pose();
        Font font = mc.font;
        Component text = Component.literal("★ " + n + (n == 1 ? " Top Kill" : " Top Kills")).withStyle(ChatFormatting.GOLD);
        float x = -font.width(text) / 2f, y = -10;
        int bg = (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
        boolean open = !pl.isDiscrete();
        font.drawInBatch(text, x, y, 0x20FFFFFF, false, m, e.getMultiBufferSource(), open ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, bg,
                e.getPackedLight());
        if (open) font.drawInBatch(text, x, y, -1, false, m, e.getMultiBufferSource(), Font.DisplayMode.NORMAL, 0, e.getPackedLight());
        pose.popPose();
    }
}
