/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.groid.cinematics.added.bestiary.client.rig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RigDef {
    public final int texW;
    public final int texH;
    public final List<Bone> bones;

    public String parentOf(String bone) {
        for (Bone b : this.bones) {
            if (!b.name.equals(bone)) continue;
            return b.parent;
        }
        return null;
    }

    private RigDef(int texW, int texH, List<Bone> bones) {
        this.texW = texW;
        this.texH = texH;
        this.bones = bones;
    }

    public static RigDef parse(JsonObject json) {
        JsonArray tex = json.getAsJsonArray("texture");
        ArrayList<Bone> bones = new ArrayList<Bone>();
        for (JsonElement el : json.getAsJsonArray("bones")) {
            JsonObject b = el.getAsJsonObject();
            ArrayList<Cube> cubes = new ArrayList<Cube>();
            for (JsonElement ce : b.getAsJsonArray("cubes")) {
                JsonObject c = ce.getAsJsonObject();
                cubes.add(new Cube(RigDef.floats(c.getAsJsonArray("from")), RigDef.ints(c.getAsJsonArray("size")), RigDef.ints(c.getAsJsonArray("uv")), c.has("inflate") ? c.get("inflate").getAsFloat() : 0.0f, c.has("mirror") && c.get("mirror").getAsBoolean()));
            }
            String parent = b.has("parent") && !b.get("parent").isJsonNull() ? b.get("parent").getAsString() : null;
            bones.add(new Bone(b.get("name").getAsString(), parent, RigDef.floats(b.getAsJsonArray("pivot")), b.has("rot") ? RigDef.floats(b.getAsJsonArray("rot")) : new float[3], cubes));
        }
        return new RigDef(tex.get(0).getAsInt(), tex.get(1).getAsInt(), bones);
    }

    public Baked bake() {
        MeshDefinition mesh = new MeshDefinition();
        HashMap<String, PartDefinition> defs = new HashMap<String, PartDefinition>();
        HashMap<String, float[]> pivots = new HashMap<String, float[]>();
        for (Bone b : this.bones) {
            PartDefinition parentDef;
            float[] fArray;
            float[] p = b.pivot;
            if (b.parent == null) {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.0f;
                fArray2[1] = 24.0f;
                fArray = fArray2;
                fArray2[2] = 0.0f;
            } else {
                fArray = (float[])pivots.get(b.parent);
            }
            float[] q = fArray;
            PartDefinition partDefinition = parentDef = b.parent == null ? mesh.getRoot() : (PartDefinition)defs.get(b.parent);
            if (parentDef == null) {
                throw new IllegalStateException("bone " + b.name + " before its parent " + b.parent);
            }
            CubeListBuilder cubes = CubeListBuilder.create();
            for (Cube c : b.cubes) {
                int w = c.size[0];
                int h = c.size[1];
                int d = c.size[2];
                cubes.texOffs(c.uv[0], c.uv[1]).mirror(c.mirror).addBox(c.from[0] - p[0], -(c.from[1] + (float)h - p[1]), -(c.from[2] + (float)d - p[2]), (float)w, (float)h, (float)d, new CubeDeformation(c.inflate));
            }
            float ox = b.parent == null ? p[0] : p[0] - q[0];
            float oy = b.parent == null ? 24.0f - p[1] : -(p[1] - q[1]);
            float oz = -(p[2] - q[2]);
            float[] r = RigDef.toModelRot(b.rot[0], b.rot[1], b.rot[2]);
            defs.put(b.name, parentDef.addOrReplaceChild(b.name, cubes, PartPose.offsetAndRotation((float)ox, (float)oy, (float)oz, (float)r[0], (float)r[1], (float)r[2])));
            pivots.put(b.name, p);
        }
        ModelPart root = LayerDefinition.create((MeshDefinition)mesh, (int)this.texW, (int)this.texH).bakeRoot();
        HashMap<String, ModelPart> parts = new HashMap<String, ModelPart>();
        for (Bone b : this.bones) {
            ModelPart parent = b.parent == null ? root : (ModelPart)parts.get(b.parent);
            parts.put(b.name, parent.getChild(b.name));
        }
        return new Baked(root, parts);
    }

    public static float[] toModelRot(double x, double y, double z) {
        return new float[]{(float)Math.toRadians(x), (float)(-Math.toRadians(y)), (float)(-Math.toRadians(z))};
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; ++i) {
            f[i] = a.get(i).getAsFloat();
        }
        return f;
    }

    private static int[] ints(JsonArray a) {
        int[] f = new int[a.size()];
        for (int i = 0; i < f.length; ++i) {
            f[i] = a.get(i).getAsInt();
        }
        return f;
    }

    public record Bone(String name, String parent, float[] pivot, float[] rot, List<Cube> cubes) {
    }

    public record Cube(float[] from, int[] size, int[] uv, float inflate, boolean mirror) {
    }

    public record Baked(ModelPart root, Map<String, ModelPart> parts) {
    }
}

