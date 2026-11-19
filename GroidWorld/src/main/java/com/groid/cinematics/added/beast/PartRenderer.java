package com.groid.cinematics.added.beast;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GROID (client): a beast part's icon is the part itself: the beast's own model cut down to the part's bones (the tag {@code bones} the drop wrote),
 * centred and fitted to the slot, in the beast's own skin. Drawn by the beast's renderer from an entity made once per beast (never added to the
 * world); a beast whose renderer is not GeckoLib's shows a bone.
 */
public final class PartRenderer extends BlockEntityWithoutLevelRenderer {
    public PartRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private record Ref(Entity entity, GeoEntityRenderer<?> renderer) {}

    private static final Map<ResourceLocation, Ref> REFS = new HashMap<>();
    private static final Ref NONE = new Ref(null, null);

    private static Ref ref(ResourceLocation id) {
        Ref r = REFS.get(id);
        if (r != null) return r;
        r = NONE;
        try {
            EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(id);
            var level = Minecraft.getInstance().level;
            if (t != null && level != null) {
                Entity e = t.create(level);
                if (e != null && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof GeoEntityRenderer<?> g) r = new Ref(e, g);
            }
        } catch (Exception ex) {
            r = NONE;
        }
        if (Minecraft.getInstance().level != null) REFS.put(id, r);
        return r;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var tag = stack.getTag();
        Ref r = tag == null || !tag.contains("beast") || !tag.contains("bones") ? NONE : ref(new ResourceLocation(tag.getString("beast")));
        if (r.renderer() == null) {
            fallback(stack, ctx, pose, buffers, light, overlay);
            return;
        }
        GeoEntityRenderer g = r.renderer();
        BakedGeoModel model = g.getGeoModel().getBakedModel(g.getGeoModel().getModelResource((software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity()));
        List<GeoBone> bones = new ArrayList<>();
        for (String n : tag.getString("bones").split(",")) model.getBone(n).ifPresent(bones::add);
        if (bones.isEmpty()) {
            fallback(stack, ctx, pose, buffers, light, overlay);
            return;
        }
        float[] b = {1E9F, 1E9F, 1E9F, -1E9F, -1E9F, -1E9F};
        for (GeoBone bone : bones) bounds(bone, b);
        float ext = Math.max(b[3] - b[0], Math.max(b[4] - b[1], b[5] - b[2]));
        if (ext <= 0 || ext > 1E8F) {
            fallback(stack, ctx, pose, buffers, light, overlay);
            return;
        }
        RenderType rt = RenderType.entityCutoutNoCull(g.getTextureLocation((software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity()));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        float s = 0.95F / ext;
        pose.scale(s, s, s);
        pose.translate(-(b[0] + b[3]) / 2, -(b[1] + b[4]) / 2, -(b[2] + b[5]) / 2);
        var buf = buffers.getBuffer(rt);
        for (GeoBone bone : bones) g.renderRecursively(pose, (software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity(), bone, rt, buffers, buf, true, 0F, light, overlay, 1F, 1F, 1F, 1F);
        pose.popPose();
    }

    private static void bounds(GeoBone bone, float[] b) {
        for (GeoCube c : bone.getCubes())
            if (c.quads() != null)
                for (GeoQuad q : c.quads())
                    if (q != null)
                        for (GeoVertex v : q.vertices()) {
                            b[0] = Math.min(b[0], v.position().x());
                            b[1] = Math.min(b[1], v.position().y());
                            b[2] = Math.min(b[2], v.position().z());
                            b[3] = Math.max(b[3], v.position().x());
                            b[4] = Math.max(b[4], v.position().y());
                            b[5] = Math.max(b[5], v.position().z());
                        }
        for (GeoBone ch : bone.getChildBones()) bounds(ch, b);
    }

    private static void fallback(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(new ItemStack(Items.BONE), ctx, light, overlay, pose, buffers, mc.level, 0);
    }
}
