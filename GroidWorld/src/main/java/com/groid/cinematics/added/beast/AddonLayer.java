package com.groid.cinematics.added.beast;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * GROID (client): a worn beast part (BeastAddon) drawn on the player over their own armor, in the beast's skin, at rest (PartRenderer.draw):
 * a head on the helmet like a trophy hood; on the chestplate an arm over the player's arm, a hide over the back, wings at the shoulders, a tail
 * off the lower back; a leg's thigh over the player's thigh (leggings) and its shin and foot over the player's shin (boots) (docs/proposals/ENDGAME_REWARDS.md section 13). Hidden with the player (invisible).
 */
public final class AddonLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public AddonLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins())
            { LivingEntityRenderer r = e.getSkin(skin); if (r != null) r.addLayer(new AddonLayer(r)); }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float limb, float limbAmt, float partial, float age, float yaw, float pitch) {
        if (p.isInvisible()) return;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = p.getItemBySlot(slot);
            if (!st.hasTag() || !st.getTag().contains("beast_addon")) continue;
            CompoundTag t = st.getTag().getCompound("beast_addon");
            String bones = t.getString("bones"), part = t.getString("part");
            if (bones.isEmpty()) continue;
            String[] list = bones.split(",");
            if (slot == EquipmentSlot.LEGS) bones = list[0];                                                       // the thigh over the player's thigh
            else if (slot == EquipmentSlot.FEET && list.length > 1) bones = String.join(",", java.util.Arrays.copyOfRange(list, 1, list.length));   // shin and foot
            Hunt.Kind kind = Hunt.kind(part);
            int side = Hunt.side(part) == 0 ? -1 : Hunt.side(part);
            ResourceLocation beast = new ResourceLocation(t.getString("beast"));
            draw(slot, kind, side, false, beast, bones, pose, buffers, light);
            boolean pair = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET || (slot == EquipmentSlot.CHEST && (kind == Hunt.Kind.LEG_FORE || kind == Hunt.Kind.WING));
            if (pair) draw(slot, kind, -side, true, beast, bones, pose, buffers, light);   // limbs and wings come in pairs: the other side is the mirror
        }
    }

    /** Model space: y down, +z the player's back, limbs hang from their pivot. The beast models are y up, so each part is turned over first. */
    private void draw(EquipmentSlot slot, Hunt.Kind kind, int side, boolean mirror, ResourceLocation beast, String bones, PoseStack pose, MultiBufferSource buffers, int light) {
        PlayerModel<AbstractClientPlayer> m = this.getParentModel();
        boolean left = side < 0;
        pose.pushPose();
        float size, yaw = 0;
        switch (slot) {
            case HEAD -> { m.head.translateAndRotate(pose); pose.translate(0, -0.5, 0.02); size = 0.72F; yaw = 180; }
            case LEGS -> { (left ? m.leftLeg : m.rightLeg).translateAndRotate(pose); pose.translate(0, 0.22, 0); size = 0.5F; }
            case FEET -> { (left ? m.leftLeg : m.rightLeg).translateAndRotate(pose); pose.translate(0, 0.56, -0.02); size = 0.5F; }
            default -> {
                switch (kind) {
                    case LEG_FORE -> { (left ? m.leftArm : m.rightArm).translateAndRotate(pose); pose.translate(left ? 0.06 : -0.06, 0.26, 0); size = 0.62F; }
                    case WING -> { m.body.translateAndRotate(pose); pose.translate(left ? 0.25 : -0.25, 0.15, 0.25); size = 0.8F; }
                    case TAIL -> { m.body.translateAndRotate(pose); pose.translate(0, 0.85, 0.35); size = 0.8F; }
                    default -> { m.body.translateAndRotate(pose); pose.translate(0, 0.2, 0.2); size = 0.72F; }   // the hide over the back
                }
            }
        }
        if (mirror) pose.scale(-1, 1, 1);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        if (yaw != 0) pose.mulPose(Axis.YP.rotationDegrees(yaw));
        PartRenderer.draw(beast, bones, pose, buffers, light, OverlayTexture.NO_OVERLAY, size, true);
        pose.popPose();
    }
}
