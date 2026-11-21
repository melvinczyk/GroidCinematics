package com.groid.cinematics.view.client;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix4f;

/**
 * The viewed player's arms and held items in the point of view, drawn where the game draws the viewer's own ({@code GameRenderer.renderItemInHand},
 * through {@code view/mixin/ViewHandsMixin}). The game's hand renderer only knows the local player (its swing, its item use, its equip animation all
 * read {@code minecraft.player}), so its first-person transforms are copied here and fed from the viewed entity: the swing and item use come with the
 * entity, the selected slot and attack charge from {@link ViewClient}'s HUD data. Their fire is drawn over the view too.
 */
public final class ViewHands {
    private static ItemStack mainItem = ItemStack.EMPTY, offItem = ItemStack.EMPTY;
    private static float mainHeight, oMainHeight, offHeight, oOffHeight;
    private static float xBob, xBobO, yBob, yBobO;

    private ViewHands() {}

    /** Per client tick while viewing: the equip animation (as {@code ItemInHandRenderer.tick}) and the hand sway (as {@code LocalPlayer.aiStep}). */
    static void tick(LivingEntity t, int selected, float attack) {
        oMainHeight = mainHeight;
        oOffHeight = offHeight;
        xBobO = xBob;
        yBobO = yBob;
        xBob += (t.getXRot() - xBob) * 0.5F;
        yBob += (t.getYRot() - yBob) * 0.5F;
        ItemStack main = t.getMainHandItem(), off = t.getOffhandItem();
        if (ItemStack.matches(mainItem, main)) mainItem = main;
        if (ItemStack.matches(offItem, off)) offItem = off;
        boolean requipM = ForgeHooksClient.shouldCauseReequipAnimation(mainItem, main, selected);
        boolean requipO = ForgeHooksClient.shouldCauseReequipAnimation(offItem, off, -1);
        if (!requipM && mainItem != main) mainItem = main;
        if (!requipO && offItem != off) offItem = off;
        mainHeight += Mth.clamp((!requipM ? attack * attack * attack : 0.0F) - mainHeight, -0.4F, 0.4F);
        offHeight += Mth.clamp((!requipO ? 1 : 0) - offHeight, -0.4F, 0.4F);
        if (mainHeight < 0.1F) mainItem = main;
        if (offHeight < 0.1F) offItem = off;
        // a Better Combat swing in the point of view is their whole body, drawn by Player Animator: turned to where they look (as the camera is), or
        // the body's lag behind the head (up to 75 degrees on another client) swings the arms off to one side and the offhand across the view
        if (ViewAnims.drawsBody(t) && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            t.yBodyRotO = t.yRotO;
            t.yBodyRot = t.getYRot();
        }
    }

    /** A new view: the hands rise from below and the sway starts where the viewed one looks. */
    static void reset(LivingEntity t) {
        mainItem = ItemStack.EMPTY;
        offItem = ItemStack.EMPTY;
        mainHeight = oMainHeight = offHeight = oOffHeight = 0;
        xBob = xBobO = t == null ? 0 : t.getXRot();
        yBob = yBobO = t == null ? 0 : t.getYRot();
    }

    /** Whether Player Animator draws {@code t}'s animated body in the point of view now (a Better Combat swing), in place of these hands. */
    public static boolean animatorDraws(LivingEntity t) {
        return ViewAnims.drawsBody(t);
    }

    /** In place of {@code GameRenderer.renderItemInHand} while viewing in the point of view. */
    public static void renderInHand(PoseStack pose, float partial) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity t = ViewClient.viewed();
        if (t == null) return;
        GameRenderer gr = mc.gameRenderer;
        gr.resetProjectionMatrix(gr.getProjectionMatrix(70.0D));
        pose.setIdentity();
        pose.pushPose();
        bobHurt(pose, partial, t);
        if (mc.options.bobView().get() && t instanceof Player pl) bobView(pose, partial, pl);
        // a Better Combat swing: Player Animator draws the viewed one's animated body itself, as it does the viewer's own
        if (!mc.options.hideGui && !t.isSleeping() && !ViewAnims.drawsBody(t)) {
            gr.lightTexture().turnOnLightLayer();
            hands(pose, mc.renderBuffers().bufferSource(), mc.getEntityRenderDispatcher().getPackedLightCoords(t, partial), partial, t);
            gr.lightTexture().turnOffLightLayer();
        }
        pose.popPose();
        if (t.isOnFire() && !t.isSpectator()) fire(pose);
    }

    private static void hands(PoseStack pose, MultiBufferSource.BufferSource buffers, int light, float partial, LivingEntity t) {
        float swing = t.getAttackAnim(partial);
        InteractionHand swingHand = MoreObjects.firstNonNull(t.swingingArm, InteractionHand.MAIN_HAND);
        float pitch = Mth.lerp(partial, t.xRotO, t.getXRot());
        pose.mulPose(Axis.XP.rotationDegrees((t.getViewXRot(partial) - Mth.lerp(partial, xBobO, xBob)) * 0.1F));
        pose.mulPose(Axis.YP.rotationDegrees((t.getViewYRot(partial) - Mth.lerp(partial, yBobO, yBob)) * 0.1F));
        boolean[] which = whichHands(t);
        if (which[0]) arm(t, partial, pitch, InteractionHand.MAIN_HAND, swingHand == InteractionHand.MAIN_HAND ? swing : 0, mainItem,
                1 - Mth.lerp(partial, oMainHeight, mainHeight), pose, buffers, light);
        if (which[1]) arm(t, partial, pitch, InteractionHand.OFF_HAND, swingHand == InteractionHand.OFF_HAND ? swing : 0, offItem,
                1 - Mth.lerp(partial, oOffHeight, offHeight), pose, buffers, light);
        buffers.endBatch();
    }

    /** {main, off}: a drawn bow or crossbow takes the view to itself (as {@code ItemInHandRenderer.evaluateWhichHandsToRender}). */
    private static boolean[] whichHands(LivingEntity t) {
        ItemStack main = t.getMainHandItem(), off = t.getOffhandItem();
        boolean bow = main.is(Items.BOW) || off.is(Items.BOW), crossbow = main.is(Items.CROSSBOW) || off.is(Items.CROSSBOW);
        if (!bow && !crossbow) return new boolean[]{true, true};
        if (t.isUsingItem()) {
            ItemStack use = t.getUseItem();
            InteractionHand hand = t.getUsedItemHand();
            if (use.is(Items.BOW) || use.is(Items.CROSSBOW)) return new boolean[]{hand == InteractionHand.MAIN_HAND, hand == InteractionHand.OFF_HAND};
            return new boolean[]{true, !(hand == InteractionHand.MAIN_HAND && charged(off))};
        }
        return new boolean[]{true, !charged(main)};
    }

    private static boolean charged(ItemStack s) {
        return s.is(Items.CROSSBOW) && CrossbowItem.isCharged(s);
    }

    /** {@code ItemInHandRenderer.renderArmWithItem} for any living thing (maps are held as plain items). */
    private static void arm(LivingEntity t, float partial, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack pose,
                            MultiBufferSource buffers, int light) {
        if (t instanceof Player pl && pl.isScoping()) return;
        Minecraft mc = Minecraft.getInstance();
        boolean main = hand == InteractionHand.MAIN_HAND;
        HumanoidArm side = main ? t.getMainArm() : t.getMainArm().getOpposite();
        boolean right = side == HumanoidArm.RIGHT;
        int k = right ? 1 : -1;
        boolean using = t.isUsingItem() && t.getUseItemRemainingTicks() > 0 && t.getUsedItemHand() == hand;
        pose.pushPose();
        if (stack.isEmpty()) {
            if (main && !t.isInvisible() && t instanceof AbstractClientPlayer cp) playerArm(pose, buffers, light, equip, swing, side, cp);
            pose.popPose();
            return;
        }
        if (stack.getItem() instanceof CrossbowItem) {
            boolean charged = CrossbowItem.isCharged(stack);
            if (using) {
                armTransform(pose, side, equip);
                pose.translate(k * -0.4785682F, -0.094387F, 0.05731531F);
                pose.mulPose(Axis.XP.rotationDegrees(-11.935F));
                pose.mulPose(Axis.YP.rotationDegrees(k * 65.3F));
                pose.mulPose(Axis.ZP.rotationDegrees(k * -9.785F));
                float drawn = stack.getUseDuration() - (t.getUseItemRemainingTicks() - partial + 1.0F);
                float f = Math.min(1.0F, drawn / CrossbowItem.getChargeDuration(stack));
                if (f > 0.1F) pose.translate(0.0F, Mth.sin((drawn - 0.1F) * 1.3F) * (f - 0.1F) * 0.004F, 0.0F);
                pose.translate(0.0F, 0.0F, f * 0.04F);
                pose.scale(1.0F, 1.0F, 1.0F + f * 0.2F);
                pose.mulPose(Axis.YN.rotationDegrees(k * 45.0F));
            } else {
                pose.translate(k * -0.4F * Mth.sin(Mth.sqrt(swing) * Mth.PI), 0.2F * Mth.sin(Mth.sqrt(swing) * Mth.TWO_PI), -0.2F * Mth.sin(swing * Mth.PI));
                armTransform(pose, side, equip);
                attackTransform(pose, side, swing);
                if (charged && swing < 0.001F && main) {
                    pose.translate(k * -0.641864F, 0.0F, 0.0F);
                    pose.mulPose(Axis.YP.rotationDegrees(k * 10.0F));
                }
            }
        } else if (!IClientItemExtensions.of(stack).applyForgeHandTransform(pose, mc.player, side, stack, partial, equip, swing)) {
            if (using) {
                switch (stack.getUseAnimation()) {
                    case EAT, DRINK -> {
                        eatTransform(pose, partial, side, stack, t);
                        armTransform(pose, side, equip);
                    }
                    case BOW -> {
                        armTransform(pose, side, equip);
                        pose.translate(k * -0.2785682F, 0.18344387F, 0.15731531F);
                        pose.mulPose(Axis.XP.rotationDegrees(-13.935F));
                        pose.mulPose(Axis.YP.rotationDegrees(k * 35.3F));
                        pose.mulPose(Axis.ZP.rotationDegrees(k * -9.785F));
                        float drawn = stack.getUseDuration() - (t.getUseItemRemainingTicks() - partial + 1.0F);
                        float f = drawn / 20.0F;
                        f = Math.min(1.0F, (f * f + f * 2.0F) / 3.0F);
                        if (f > 0.1F) pose.translate(0.0F, Mth.sin((drawn - 0.1F) * 1.3F) * (f - 0.1F) * 0.004F, 0.0F);
                        pose.translate(0.0F, 0.0F, f * 0.04F);
                        pose.scale(1.0F, 1.0F, 1.0F + f * 0.2F);
                        pose.mulPose(Axis.YN.rotationDegrees(k * 45.0F));
                    }
                    case SPEAR -> {
                        armTransform(pose, side, equip);
                        pose.translate(k * -0.5F, 0.7F, 0.1F);
                        pose.mulPose(Axis.XP.rotationDegrees(-55.0F));
                        pose.mulPose(Axis.YP.rotationDegrees(k * 35.3F));
                        pose.mulPose(Axis.ZP.rotationDegrees(k * -9.785F));
                        float drawn = stack.getUseDuration() - (t.getUseItemRemainingTicks() - partial + 1.0F);
                        float f = Math.min(1.0F, drawn / 10.0F);
                        if (f > 0.1F) pose.translate(0.0F, Mth.sin((drawn - 0.1F) * 1.3F) * (f - 0.1F) * 0.004F, 0.0F);
                        pose.translate(0.0F, 0.0F, f * 0.2F);
                        pose.scale(1.0F, 1.0F, 1.0F + f * 0.2F);
                        pose.mulPose(Axis.YN.rotationDegrees(k * 45.0F));
                    }
                    default -> armTransform(pose, side, equip);
                }
            } else if (t.isAutoSpinAttack()) {
                armTransform(pose, side, equip);
                pose.translate(k * -0.4F, 0.8F, 0.3F);
                pose.mulPose(Axis.YP.rotationDegrees(k * 65.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(k * -85.0F));
            } else {
                pose.translate(k * -0.4F * Mth.sin(Mth.sqrt(swing) * Mth.PI), 0.2F * Mth.sin(Mth.sqrt(swing) * Mth.TWO_PI), -0.2F * Mth.sin(swing * Mth.PI));
                armTransform(pose, side, equip);
                attackTransform(pose, side, swing);
            }
        }
        mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(t, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                !right, pose, buffers, light);
        pose.popPose();
    }

    private static void armTransform(PoseStack pose, HumanoidArm side, float equip) {
        pose.translate((side == HumanoidArm.RIGHT ? 1 : -1) * 0.56F, -0.52F + equip * -0.6F, -0.72F);
    }

    private static void attackTransform(PoseStack pose, HumanoidArm side, float swing) {
        int i = side == HumanoidArm.RIGHT ? 1 : -1;
        pose.mulPose(Axis.YP.rotationDegrees(i * (45.0F + Mth.sin(swing * swing * Mth.PI) * -20.0F)));
        float f1 = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        pose.mulPose(Axis.ZP.rotationDegrees(i * f1 * -20.0F));
        pose.mulPose(Axis.XP.rotationDegrees(f1 * -80.0F));
        pose.mulPose(Axis.YP.rotationDegrees(i * -45.0F));
    }

    private static void eatTransform(PoseStack pose, float partial, HumanoidArm side, ItemStack stack, LivingEntity t) {
        float left = t.getUseItemRemainingTicks() - partial + 1.0F;
        float f1 = left / stack.getUseDuration();
        if (f1 < 0.8F) pose.translate(0.0F, Mth.abs(Mth.cos(left / 4.0F * Mth.PI) * 0.1F), 0.0F);
        float f3 = 1.0F - (float) Math.pow(f1, 27.0D);
        int i = side == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(f3 * 0.6F * i, f3 * -0.5F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(i * f3 * 90.0F));
        pose.mulPose(Axis.XP.rotationDegrees(f3 * 10.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(i * f3 * 30.0F));
    }

    /** The bare arm, in the viewed player's own skin. */
    private static void playerArm(PoseStack pose, MultiBufferSource buffers, int light, float equip, float swing, HumanoidArm side, AbstractClientPlayer p) {
        boolean right = side != HumanoidArm.LEFT;
        float f = right ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swing);
        pose.translate(f * (-0.3F * Mth.sin(f1 * Mth.PI) + 0.64000005F), 0.4F * Mth.sin(f1 * Mth.TWO_PI) + -0.6F + equip * -0.6F,
                -0.4F * Mth.sin(swing * Mth.PI) + -0.71999997F);
        pose.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        pose.mulPose(Axis.YP.rotationDegrees(f * Mth.sin(f1 * Mth.PI) * 70.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(f * Mth.sin(swing * swing * Mth.PI) * -20.0F));
        RenderSystem.setShaderTexture(0, p.getSkinTextureLocation());
        pose.translate(f * -1.0F, 3.6F, 3.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        pose.mulPose(Axis.XP.rotationDegrees(200.0F));
        pose.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        pose.translate(f * 5.6F, 0.0F, 0.0F);
        if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r) {
            if (right) r.renderRightHand(pose, buffers, light, p);
            else r.renderLeftHand(pose, buffers, light, p);
        }
    }

    /** {@code GameRenderer.bobHurt}: the tilt when the viewed one is hit, and their fall when they die. */
    private static void bobHurt(PoseStack pose, float partial, LivingEntity t) {
        float f = t.hurtTime - partial;
        if (t.isDeadOrDying()) pose.mulPose(Axis.ZP.rotationDegrees(40.0F - 8000.0F / (Math.min(t.deathTime + partial, 20.0F) + 200.0F)));
        if (f < 0.0F || t.hurtDuration <= 0) return;
        f /= t.hurtDuration;
        f = Mth.sin(f * f * f * f * Mth.PI);
        float dir = t.getHurtDir();
        pose.mulPose(Axis.YP.rotationDegrees(-dir));
        pose.mulPose(Axis.ZP.rotationDegrees((float) (-f * 14.0D * Minecraft.getInstance().options.damageTiltStrength().get())));
        pose.mulPose(Axis.YP.rotationDegrees(dir));
    }

    /** {@code GameRenderer.bobView}: the hands bob with the viewed one's steps. */
    private static void bobView(PoseStack pose, float partial, Player p) {
        float f = p.walkDist - p.walkDistO;
        float f1 = -(p.walkDist + f * partial);
        float f2 = Mth.lerp(partial, p.oBob, p.bob);
        pose.translate(Mth.sin(f1 * Mth.PI) * f2 * 0.5F, -Math.abs(Mth.cos(f1 * Mth.PI) * f2), 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(f1 * Mth.PI) * f2 * 3.0F));
        pose.mulPose(Axis.XP.rotationDegrees(Math.abs(Mth.cos(f1 * Mth.PI - 0.2F) * f2) * 5.0F));
    }

    /** {@code ScreenEffectRenderer.renderFire}: the viewed one burns. */
    private static void fire(PoseStack pose) {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
        RenderSystem.depthFunc(519);
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        TextureAtlasSprite s = ModelBakery.FIRE_1.sprite();
        RenderSystem.setShaderTexture(0, s.atlasLocation());
        float u0 = s.getU0(), u1 = s.getU1(), um = (u0 + u1) / 2.0F, v0 = s.getV0(), v1 = s.getV1(), vm = (v0 + v1) / 2.0F, shrink = s.uvShrinkRatio();
        float a = Mth.lerp(shrink, u0, um), c = Mth.lerp(shrink, u1, um), d = Mth.lerp(shrink, v0, vm), e = Mth.lerp(shrink, v1, vm);
        for (int i = 0; i < 2; i++) {
            pose.pushPose();
            pose.translate(-(i * 2 - 1) * 0.24F, -0.3F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees((i * 2 - 1) * 10.0F));
            Matrix4f m = pose.last().pose();
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
            b.vertex(m, -0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(c, e).endVertex();
            b.vertex(m, 0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a, e).endVertex();
            b.vertex(m, 0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a, d).endVertex();
            b.vertex(m, -0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(c, d).endVertex();
            BufferUploader.drawWithShader(b.end());
            pose.popPose();
        }
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(515);
    }
}
