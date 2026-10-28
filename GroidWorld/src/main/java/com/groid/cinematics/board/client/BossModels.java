package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.boss.BossRoster;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The bosses themselves, drawn into the projector's screen as the game draws a mob in the inventory: a client-only copy of each boss (never
 * added to the level, so it does nothing), scaled to fit its box by its hit box, turned to {@code yaw}. A boss nobody has killed is drawn as a
 * dark silhouette. A boss whose mod cannot make or draw it outside the world is remembered and skipped from then on ({@link #draw} returns false).
 */
public final class BossModels {
    private static final Map<String, LivingEntity> MADE = new HashMap<>();
    private static final Set<String> BROKEN = new HashSet<>();
    private static Level level;

    private BossModels() {}

    private static LivingEntity get(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            MADE.clear();
            level = mc.level;
        }
        if (BROKEN.contains(id) || level == null) return null;
        LivingEntity e = MADE.get(id);
        if (e != null) return e;
        try {
            EntityType<?> t = BossRoster.type(id);
            Entity made = t == null ? null : t.create(level);
            if (made instanceof LivingEntity l) e = l;
        } catch (RuntimeException ex) {
            GroidCinematics.LOG.warn("[projector] {} cannot be made outside the world: {}", id, ex.toString());
        }
        if (e == null) BROKEN.add(id);
        else MADE.put(id, e);
        return e;
    }

    /** {@code id} in the box (x, y, w, h), feet on its bottom, facing {@code yaw} degrees from the viewer; false when it cannot be drawn. */
    public static boolean draw(GuiGraphics g, String id, int x, int y, int w, int h, float yaw, boolean silhouette) {
        LivingEntity e = get(id);
        if (e == null) return false;
        return entity(g, e, x, y, w, h, yaw, 0, 0, silhouette, id);
    }

    /** Any living entity (a player's statue too) fitted to the box the same way, its head turned {@code headYaw} more; {@code key} names it in the log if it fails. */
    public static boolean entity(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, float yaw, float headYaw, float pitch, boolean silhouette, String key) {
        Minecraft mc = Minecraft.getInstance();
        float bh = Math.max(0.3f, e.getBbHeight()), bw = Math.max(0.3f, e.getBbWidth());
        int scale = Math.max(1, Math.round(Math.min(h * 0.86f / bh, w * 0.9f / bw)));
        e.yBodyRot = e.yBodyRotO = 180 + yaw;
        e.setYRot(180 + yaw);
        e.yRotO = e.getYRot();
        e.yHeadRot = e.yHeadRotO = 180 + yaw + headYaw;
        e.setXRot(pitch);
        e.xRotO = pitch;
        if (mc.player != null) e.tickCount = mc.player.tickCount;                                    // the model's idle motion
        PoseStack.Pose mark = g.pose().last();
        SpaceFx.clip(g, x, y, x + w, y + h);
        if (silhouette) RenderSystem.setShaderColor(0.05f, 0.04f, 0.11f, 1);
        boolean ok = true;
        try {
            InventoryScreen.renderEntityInInventory(g, x + w / 2, y + h - 2, scale, new Quaternionf().rotateZ((float) Math.PI),
                    new Quaternionf().rotateX(-0.12f), e);
        } catch (RuntimeException ex) {
            ok = false;
            BROKEN.add(key);
            GroidCinematics.LOG.warn("[projector] {} cannot be drawn in a screen: {}", key, ex.toString());
            while (g.pose().last() != mark) g.pose().popPose();
            mc.renderBuffers().bufferSource().endBatch();
            mc.getEntityRenderDispatcher().setRenderShadow(true);
            Lighting.setupFor3DItems();
        } finally {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            SpaceFx.unclip(g);
        }
        return ok;
    }
}
