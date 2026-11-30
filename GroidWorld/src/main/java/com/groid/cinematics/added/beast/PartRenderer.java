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

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var tag = stack.getTag();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        boolean drawn = tag != null && tag.contains("beast") && tag.contains("bones")
                && draw(new ResourceLocation(tag.getString("beast")), tag.getString("bones"), pose, buffers, light, overlay, 0.95F, true);
        pose.popPose();
        if (!drawn) fallback(stack, ctx, pose, buffers, light, overlay);
    }

    /**
     * Draws a beast's bones (comma list) at rest, in its skin, centred on the pose's origin and scaled so the longest side is {@code size}.
     * False when the beast is not a GeckoLib one or the bones are missing. Used by the icon and by the worn addon (AddonLayer).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean draw(ResourceLocation beast, String boneList, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float size) {
        return draw(beast, boneList, pose, buffers, light, overlay, size, false);
    }

    /** As above; {@code bloody} lays the beast's broken-part wound skin over it (HuntWounds), as the part looked when it came off. */
    public static boolean draw(ResourceLocation beast, String boneList, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float size, boolean bloody) {
        Ref r = ref(beast);
        if (r.renderer() == null) return false;
        GeoEntityRenderer g = r.renderer();
        BakedGeoModel model = g.getGeoModel().getBakedModel(g.getGeoModel().getModelResource((software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity()));
        List<GeoBone> bones = new ArrayList<>();
        java.util.Set<String> names = new java.util.HashSet<>(java.util.Arrays.asList(boneList.split(",")));
        for (String n : names) model.getBone(n).ifPresent(bn -> {
            if (bn.getParent() == null || !names.contains(bn.getParent().getName())) bones.add(bn);   // the part's top bones; the rest hang under them
        });
        if (bones.isEmpty()) return false;
        List<float[]> saved = new ArrayList<>();
        List<GeoBone> all = new ArrayList<>();
        for (GeoBone bone : bones) rest(bone, names, all, saved);   // only the part's own bones: a body bone would otherwise bring the whole beast   // the model is shared with every live beast of its kind: draw the part at rest, not mid-swing
        try {
            float[] b = {1E9F, 1E9F, 1E9F, -1E9F, -1E9F, -1E9F};
            for (GeoBone bone : bones) bounds(bone, names, b);
            float ext = Math.max(b[3] - b[0], Math.max(b[4] - b[1], b[5] - b[2]));
            if (ext <= 0 || ext > 1E8F) return false;
            RenderType rt = RenderType.entityCutoutNoCull(g.getTextureLocation((software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity()));
            pose.pushPose();
            float s = size / ext;
            pose.scale(s, s, s);
            pose.translate(-(b[0] + b[3]) / 2, -(b[1] + b[4]) / 2, -(b[2] + b[5]) / 2);
            var buf = buffers.getBuffer(rt);
            for (GeoBone bone : bones) g.renderRecursively(pose, (software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity(), bone, rt, buffers, buf, true, 0F, light, overlay, 1F, 1F, 1F, 1F);
            if (bloody) {
                Hunt.Profile pr = Hunt.profile(r.entity());
                List<String> own = new ArrayList<>(names);
                ResourceLocation wound = HuntWounds.make(g.getTextureLocation((software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity()), new byte[]{3},
                        pr == null ? 0x8A0F0F : pr.blood(), (i, tw, th) -> HuntWounds.rects(model, own, tw, th), boneList);
                if (wound != null) {
                    RenderType wt = RenderType.entityTranslucent(wound);
                    var wb = buffers.getBuffer(wt);
                    for (GeoBone bone : bones) g.renderRecursively(pose, (software.bernie.geckolib.core.animatable.GeoAnimatable) r.entity(), bone, wt, buffers, wb, true, 0F, light, overlay, 1F, 1F, 1F, 1F);
                }
            }
            pose.popPose();
            return true;
        } finally {
            for (int i = 0; i < all.size(); i++) restore(all.get(i), saved.get(i));
        }
    }

    /** Puts a bone and its children in their rest pose, shown, and saves what they were. */
    private static void rest(GeoBone bone, java.util.Set<String> names, List<GeoBone> all, List<float[]> saved) {
        all.add(bone);
        saved.add(new float[]{bone.getRotX(), bone.getRotY(), bone.getRotZ(), bone.getPosX(), bone.getPosY(), bone.getPosZ(),
                bone.getScaleX(), bone.getScaleY(), bone.getScaleZ(), bone.isHidden() ? 1 : 0, bone.isHidingChildren() ? 1 : 0});
        var r = bone.getInitialSnapshot();
        bone.setRotX(r.getRotX()); bone.setRotY(r.getRotY()); bone.setRotZ(r.getRotZ());
        bone.setPosX(r.getOffsetX()); bone.setPosY(r.getOffsetY()); bone.setPosZ(r.getOffsetZ());
        bone.setScaleX(r.getScaleX()); bone.setScaleY(r.getScaleY()); bone.setScaleZ(r.getScaleZ());
        boolean mine = names.contains(bone.getName());
        bone.setHidden(!mine);
        bone.setChildrenHidden(!mine);
        for (GeoBone ch : bone.getChildBones()) rest(ch, names, all, saved);
    }

    private static void restore(GeoBone bone, float[] v) {
        bone.setRotX(v[0]); bone.setRotY(v[1]); bone.setRotZ(v[2]);
        bone.setPosX(v[3]); bone.setPosY(v[4]); bone.setPosZ(v[5]);
        bone.setScaleX(v[6]); bone.setScaleY(v[7]); bone.setScaleZ(v[8]);
        bone.setHidden(v[9] != 0);
        bone.setChildrenHidden(v[10] != 0);
    }

    private static void bounds(GeoBone bone, java.util.Set<String> names, float[] b) {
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
        for (GeoBone ch : bone.getChildBones()) if (names.contains(ch.getName())) bounds(ch, names, b);
    }

    private static void fallback(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(new ItemStack(Items.BONE), ctx, light, overlay, pose, buffers, mc.level, 0);
    }
}
