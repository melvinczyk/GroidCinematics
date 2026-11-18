package com.groid.cinematics.memory.delve.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.memory.delve.VariantTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * The parts a variant adds to a Java-model host (the Prowler's drums, the Executioner's canisters): the host's renderer draws only its own
 * model, so each added cube (tools/variant_addons.py: assets/groidcinematics/delve_addons/&lt;id&gt;.json) is drawn here in its host bone's
 * frame, walked down the host model's live (animated) part chain, on the variant's full texture (and its glow mask, lit).
 */
public class VariantAddonLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private record Part(String[] chain, ModelPart part) {}

    private final String id;
    private final java.util.function.Supplier<ModelPart> root;
    private final ResourceLocation tex, glowTex;
    private List<Part> parts;
    private boolean glow;

    public VariantAddonLayer(RenderLayerParent<T, M> parent, String id, java.util.function.Supplier<ModelPart> root) {
        super(parent);
        this.root = root;
        this.id = id;
        this.tex = VariantTypes.skin(id + "_parts");
        this.glowTex = VariantTypes.skin(id + "_parts_glow");
    }

    private void load() {
        parts = new ArrayList<>();
        ResourceLocation at = new ResourceLocation("groidcinematics", "delve_addons/" + id + ".json");
        try (var r = new InputStreamReader(Minecraft.getInstance().getResourceManager().open(at))) {
            JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
            JsonArray t = o.getAsJsonArray("texture");
            glow = o.get("glow").getAsBoolean();
            for (JsonElement e : o.getAsJsonArray("cubes")) {
                JsonObject c = e.getAsJsonObject();
                float[] b = floats(c.getAsJsonArray("box"));
                float[] uv = floats(c.getAsJsonArray("uv"));
                float[] pv = c.has("pivot") ? floats(c.getAsJsonArray("pivot")) : new float[3];
                float[] rot = c.has("rot") ? floats(c.getAsJsonArray("rot")) : new float[3];
                MeshDefinition mesh = new MeshDefinition();
                mesh.getRoot().addOrReplaceChild("c", CubeListBuilder.create().texOffs((int) uv[0], (int) uv[1]).mirror(c.get("mirror").getAsBoolean())
                                .addBox(b[0] - pv[0], b[1] - pv[1], b[2] - pv[2], b[3], b[4], b[5], new CubeDeformation(c.get("inflate").getAsFloat())),
                        PartPose.offsetAndRotation(pv[0], pv[1], pv[2], (float) Math.toRadians(rot[0]), (float) Math.toRadians(rot[1]), (float) Math.toRadians(rot[2])));
                JsonArray ch = c.getAsJsonArray("chain");
                String[] chain = new String[ch.size()];
                for (int i = 0; i < chain.length; i++) chain[i] = ch.get(i).getAsString();
                parts.add(new Part(chain, LayerDefinition.create(mesh, t.get(0).getAsInt(), t.get(1).getAsInt()).bakeRoot()));
            }
        } catch (Exception ex) {
            com.mojang.logging.LogUtils.getLogger().warn("[delve] variant parts {}: {}", id, ex.toString());
        }
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }

    /** The host bone's frame: its model root, then each bone of the chain (the root bone may be the model's root itself). */
    private boolean toBone(PoseStack ps, String[] chain) {
        ModelPart p = root.get();
        p.translateAndRotate(ps);
        int i = p.hasChild(chain[0]) ? 0 : 1;
        for (; i < chain.length; i++) {
            if (!p.hasChild(chain[i])) return false;
            p = p.getChild(chain[i]);
            if (!p.visible) return false;
            p.translateAndRotate(ps);
        }
        return true;
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, T mob, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
        if (mob.isInvisible()) return;
        if (parts == null) load();
        int overlay = LivingEntityRenderer.getOverlayCoords(mob, 0);
        for (Part p : parts) {
            ps.pushPose();
            if (toBone(ps, p.chain)) {
                p.part.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(tex)), light, overlay);
                if (glow) p.part.render(ps, buf.getBuffer(RenderType.eyes(glowTex)), 0xF000F0, overlay);
            }
            ps.popPose();
        }
    }
}
