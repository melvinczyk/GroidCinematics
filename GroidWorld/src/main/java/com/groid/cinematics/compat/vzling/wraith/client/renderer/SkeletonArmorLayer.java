package com.groid.cinematics.compat.vzling.wraith.client.renderer;

import com.groid.cinematics.compat.vzling.wraith.client.model.SoulSkeletonModel;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ForgeHooksClient;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class SkeletonArmorLayer<T extends SoulSkeletonEntity, M extends SoulSkeletonModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final Map<String, ResourceLocation> ARMOR_LOCATION_CACHE = Maps.newHashMap();
    private final A model;
    private final SkeletonArmorLayer.ArmorModelPart modelPart;
    private final EquipmentSlot slot;
    private final boolean innerModel;
    private final TextureAtlas armorTrimAtlas;

    public SkeletonArmorLayer(RenderLayerParent<T, M> renderer, A model, SkeletonArmorLayer.ArmorModelPart modelPart, boolean innerModel, EquipmentSlot slot, ModelManager manager) {
        super(renderer);
        this.model = model;
        this.modelPart = modelPart;
        this.innerModel = innerModel;
        this.slot = slot;
        this.armorTrimAtlas = manager.getAtlas(Sheets.ARMOR_TRIMS_SHEET);
    }

    public void render(PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, @NotNull T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        poseStack.pushPose();
        ((SoulSkeletonModel)this.getParentModel()).translateArmor(this.modelPart, poseStack, this.innerModel);
        this.renderArmorPiece(poseStack, bufferSource, entity, this.slot, packedLight, this.model);
        poseStack.popPose();
    }

    private void renderArmorPiece(PoseStack poseStack, MultiBufferSource bufferSource, T entity, EquipmentSlot slot, int light, A model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.getItem() instanceof ArmorItem armorItem) {
            if (armorItem.getEquipmentSlot() == slot) {
                ((SoulSkeletonModel)this.getParentModel()).copyPropertiesTo(model);
                this.setPartVisibility(model, this.modelPart);
                Model armorModel = this.getArmorModelHook(entity, stack, slot, model);
                if (armorItem instanceof DyeableLeatherItem) {
                    DyeableLeatherItem dyeable = (DyeableLeatherItem)armorItem;
                    int color = dyeable.getColor(stack);
                    float r = (float)(color >> 16 & 255) / 255.0F;
                    float g = (float)(color >> 8 & 255) / 255.0F;
                    float b = (float)(color & 255) / 255.0F;
                    this.renderModel(poseStack, bufferSource, light, armorModel, r, g, b, this.getArmorResource(entity, stack, slot, (String)null));
                    this.renderModel(poseStack, bufferSource, light, armorModel, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, stack, slot, "overlay"));
                } else {
                    this.renderModel(poseStack, bufferSource, light, armorModel, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, stack, slot, (String)null));
                }

                ArmorTrim.getTrim(entity.level().registryAccess(), stack).ifPresent((trim) -> this.renderTrim(armorItem.getMaterial(), poseStack, bufferSource, light, trim, armorModel, slot == EquipmentSlot.LEGS));
                if (stack.hasFoil()) {
                    this.renderGlint(poseStack, bufferSource, light, armorModel);
                }
            }
        }

    }

    protected void setPartVisibility(A model, SkeletonArmorLayer.ArmorModelPart part) {
        model.setAllVisible(false);
        switch (part) {
            case HEAD:
                model.head.visible = true;
                model.hat.visible = true;
                break;
            case BODY:
                model.body.visible = true;
                break;
            case RIGHT_ARM:
                model.rightArm.visible = true;
                break;
            case LEFT_ARM:
                model.leftArm.visible = true;
                break;
            case RIGHT_LEG:
                model.rightLeg.visible = true;
                break;
            case LEFT_LEG:
                model.leftLeg.visible = true;
        }

    }

    private void renderModel(PoseStack stack, MultiBufferSource bufferSource, int light, Model model, float red, float green, float blue, ResourceLocation texture) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.armorCutoutNoCull(texture));
        model.renderToBuffer(stack, consumer, light, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
    }

    private void renderTrim(ArmorMaterial material, PoseStack stack, MultiBufferSource bufferSource, int light, ArmorTrim trim, Model model, boolean innerModel) {
        TextureAtlasSprite sprite = this.armorTrimAtlas.getSprite(innerModel ? trim.innerTexture(material) : trim.outerTexture(material));
        VertexConsumer consumer = sprite.wrap(bufferSource.getBuffer(Sheets.armorTrimsSheet()));
        model.renderToBuffer(stack, consumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderGlint(PoseStack stack, MultiBufferSource bufferSource, int light, Model model) {
        model.renderToBuffer(stack, bufferSource.getBuffer(RenderType.armorEntityGlint()), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected Model getArmorModelHook(T entity, ItemStack stack, EquipmentSlot slot, A model) {
        return ForgeHooksClient.getArmorModel(entity, stack, slot, model);
    }

    public ResourceLocation getArmorResource(Entity entity, ItemStack stack, EquipmentSlot slot, @Nullable String type) {
        ArmorItem item = (ArmorItem)stack.getItem();
        String texture = item.getMaterial().getName();
        String domain = "minecraft";
        int idx = texture.indexOf(58);
        if (idx != -1) {
            domain = texture.substring(0, idx);
            texture = texture.substring(idx + 1);
        }

        String path = String.format(Locale.ROOT, "%s:textures/models/armor/%s_layer_%d%s.png", domain, texture, this.innerModel ? 2 : 1, type == null ? "" : String.format(Locale.ROOT, "_%s", type));
        path = ForgeHooksClient.getArmorTexture(entity, stack, path, slot, type);
        return (ResourceLocation)ARMOR_LOCATION_CACHE.computeIfAbsent(path, ResourceLocation::parse);
    }

    public static <T extends SoulSkeletonEntity, M extends SoulSkeletonModel<T>> void addCustomArmorLayers(LivingEntityRenderer<T, M> renderer, EntityRendererProvider.Context context, ModelLayerLocation innerLayer, ModelLayerLocation outerLayer) {
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(innerLayer))), SkeletonArmorLayer.ArmorModelPart.BODY, true, EquipmentSlot.LEGS, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(innerLayer))), SkeletonArmorLayer.ArmorModelPart.RIGHT_LEG, true, EquipmentSlot.LEGS, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(innerLayer))), SkeletonArmorLayer.ArmorModelPart.LEFT_LEG, true, EquipmentSlot.LEGS, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.HEAD, false, EquipmentSlot.HEAD, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.BODY, false, EquipmentSlot.CHEST, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.RIGHT_ARM, false, EquipmentSlot.CHEST, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.LEFT_ARM, false, EquipmentSlot.CHEST, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.RIGHT_LEG, false, EquipmentSlot.FEET, context.getModelManager()));
        renderer.addLayer(new SkeletonArmorLayer(renderer, (new HumanoidModel(context.bakeLayer(outerLayer))), SkeletonArmorLayer.ArmorModelPart.LEFT_LEG, false, EquipmentSlot.FEET, context.getModelManager()));
    }

    public static enum ArmorModelPart {
        HEAD,
        BODY,
        RIGHT_ARM,
        LEFT_ARM,
        RIGHT_LEG,
        LEFT_LEG;
    }
}
