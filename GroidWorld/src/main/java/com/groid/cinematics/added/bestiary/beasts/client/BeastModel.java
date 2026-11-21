/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.vertex.PoseStack
 *  javax.annotation.Nullable
 *  net.minecraft.client.model.HierarchicalModel
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.minecraftforge.entity.PartEntity
 *  org.joml.Matrix3f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.entity.PartEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public class BeastModel<T extends Entity>
extends HierarchicalModel<T> {
    private static final Map<String, ModelLayerLocation> LAYERS = new HashMap<String, ModelLayerLocation>();
    private static final Map<String, Boolean> GLOWS = new HashMap<String, Boolean>();
    private static final Map<String, List<String>> BONES = new HashMap<String, List<String>>();
    private static final Map<String, List<Box>> BOXES = new HashMap<String, List<Box>>();
    private static final Map<String, int[]> SKIN = new HashMap<String, int[]>();
    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<String, ModelPart>();
    private final Animator<T> animator;
    public float partialTick;
    public float leanDeg;
    public float leanAt;
    @Nullable
    public Animator<T> settle;
    public float follow = 0.35f;
    private final Map<Integer, float[]> last = new HashMap<Integer, float[]>();
    private final Map<Integer, Float> lastAge = new HashMap<Integer, Float>();
    private List<ModelPart> order;
    private float[] rates;
    private final List<Object[]> rules = new ArrayList<Object[]>();
    private static final Map<String, ResourceLocation> STAGED = new HashMap<String, ResourceLocation>();
    private static final float NEAR = 0.05f;

    public static List<Box> boxes(String name) {
        return BOXES.getOrDefault(name, List.of());
    }

    public static int[] skin(String name) {
        return SKIN.getOrDefault(name, new int[]{64, 64});
    }

    public BeastModel(ModelPart root, String name, Animator<T> animator) {
        this.root = root;
        this.animator = animator;
        for (String b : BONES.getOrDefault(name, List.of())) {
            this.getAnyDescendantWithName(b).ifPresent(p -> this.bones.put(b, (ModelPart)p));
        }
    }

    public ModelPart bone(String name) {
        return this.bones.get(name);
    }

    public boolean has(String name) {
        return this.bones.containsKey(name);
    }

    public ModelPart root() {
        return this.root;
    }

    public void setupAnim(T e, float limbSwing, float limbAmount, float age, float yaw, float pitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.animator.pose(this, e, age, this.partialTick);
        this.smooth(e, age);
        if (this.settle != null) {
            this.settle.pose(this, e, age, this.partialTick);
        }
        this.bindParts(e);
    }

    private void bindParts(T e) {
        Mob b;
        if (!(e instanceof Mob) || !(b = (Mob)e).isMultipartEntity() || b.getParts() == null) {
            return;
        }
        Vec3 pos = e.getPosition(this.partialTick);
        float yaw = Mth.rotLerp((float)this.partialTick, (float)b.yBodyRotO, (float)b.yBodyRot);
        float sc = b.getScale();
        for (PartEntity pe : b.getParts()) {
            if (!(pe instanceof BeastPart)) continue;
            BeastPart p = (BeastPart)pe;
            if (p.bone == null || !this.has(p.bone)) continue;
            Vec3 w = this.leaned(BeastModel.toWorld(this.modelPoint(this.chain(p.bone), p.bx, p.by, p.bz), pos, yaw), pos, yaw);
            p.centre(sc == 1.0f ? w : pos.add(w.subtract(pos).scale((double)sc)));
        }
    }

    private Vec3 leaned(Vec3 p, Vec3 pos, float yaw) {
        if (this.leanDeg == 0.0f) {
            return p;
        }
        double r = Math.toRadians(yaw);
        double a = Math.toRadians(this.leanDeg);
        Vec3 fwd = new Vec3(-Math.sin(r), 0.0, Math.cos(r));
        Vec3 d = p.subtract(pos.add(0.0, (double)this.leanAt, 0.0));
        double along = d.dot(fwd);
        double up = d.y;
        Vec3 side = d.subtract(fwd.scale(along)).subtract(0.0, up, 0.0);
        double na = along * Math.cos(a) - up * Math.sin(a);
        double nu = along * Math.sin(a) + up * Math.cos(a);
        return pos.add(0.0, (double)this.leanAt, 0.0).add(fwd.scale(na)).add(side).add(0.0, nu, 0.0);
    }

    public List<ModelPart> chain(String name) {
        ModelPart p;
        LinkedList<ModelPart> out = new LinkedList<ModelPart>();
        String at = name;
        for (int guard = 0; at != null && guard < 32 && (p = this.bones.get(at)) != null; ++guard) {
            out.addFirst(p);
            String parent = null;
            for (Map.Entry<String, ModelPart> en : this.bones.entrySet()) {
                if (!en.getValue().hasChild(at)) continue;
                parent = en.getKey();
                break;
            }
            at = parent;
        }
        return out;
    }

    public Vector3f modelPoint(List<ModelPart> chain, float x, float y, float z) {
        PoseStack ps = new PoseStack();
        this.root.translateAndRotate(ps);
        for (ModelPart p : chain) {
            p.translateAndRotate(ps);
        }
        Vector4f v = new Vector4f(x / 16.0f, y / 16.0f, z / 16.0f, 1.0f);
        v.mul((Matrix4fc)ps.last().pose());
        return new Vector3f(v.x * 16.0f, v.y * 16.0f, v.z * 16.0f);
    }

    public static Vec3 toWorld(Vector3f m, Vec3 pos, float bodyYaw) {
        double x = (double)(-m.x) / 16.0;
        double y = (double)(-m.y) / 16.0 + 1.501;
        double z = (double)m.z / 16.0;
        double r = Math.toRadians(180.0f - bodyYaw);
        double c = Math.cos(r);
        double sn = Math.sin(r);
        return pos.add(x * c + z * sn, y, -x * sn + z * c);
    }

    public BeastModel<T> lag(String prefix, float base, float step) {
        this.rules.add(new Object[]{prefix, Float.valueOf(base), Float.valueOf(step)});
        this.rates = null;
        return this;
    }

    private void smooth(T e, float age) {
        int k;
        if (this.order == null) {
            this.order = new ArrayList<ModelPart>(this.bones.values());
        }
        if (this.rates == null) {
            this.rates = new float[this.order.size()];
            ArrayList<String> names = new ArrayList<String>(this.bones.keySet());
            for (int i = 0; i < this.rates.length; ++i) {
                this.rates[i] = this.follow;
                for (Object[] r : this.rules) {
                    String rest;
                    String pre = (String)r[0];
                    String name = (String)names.get(i);
                    if (!name.startsWith(pre) || (k = (rest = name.substring(pre.length())).chars().allMatch(Character::isDigit) && !rest.isEmpty() ? Integer.parseInt(rest) : (rest.isEmpty() ? 0 : -1)) < 0) continue;
                    this.rates[i] = Math.max(0.05f, ((Float)r[1]).floatValue() - ((Float)r[2]).floatValue() * (float)k);
                }
            }
        }
        int n = this.order.size();
        float[] prev = this.last.get(e.getId());
        Float before = this.lastAge.get(e.getId());
        this.lastAge.put(e.getId(), Float.valueOf(age));
        if (prev == null || prev.length != n * 6 || before == null || age - before.floatValue() > 20.0f || age < before.floatValue()) {
            prev = new float[n * 6];
            for (int i = 0; i < n; ++i) {
                BeastModel.put(prev, i, this.order.get(i));
            }
            this.last.put(e.getId(), prev);
            if (this.last.size() > 64) {
                this.last.keySet().removeIf(id -> id.intValue() != e.getId());
                this.lastAge.keySet().removeIf(id -> id.intValue() != e.getId());
            }
            return;
        }
        float dt = age - before.floatValue();
        if (dt <= 0.0f) {
            for (int i = 0; i < n; ++i) {
                BeastModel.get(prev, i, this.order.get(i));
            }
            return;
        }
        for (int i = 0; i < n; ++i) {
            float a = 1.0f - (float)Math.exp(-this.rates[i] * dt);
            ModelPart p = this.order.get(i);
            int n2 = k = i * 6;
            prev[n2] = prev[n2] + (p.x - prev[k]) * a;
            int n3 = k + 1;
            prev[n3] = prev[n3] + (p.y - prev[k + 1]) * a;
            int n4 = k + 2;
            prev[n4] = prev[n4] + (p.z - prev[k + 2]) * a;
            int n5 = k + 3;
            prev[n5] = prev[n5] + (p.xRot - prev[k + 3]) * a;
            int n6 = k + 4;
            prev[n6] = prev[n6] + (p.yRot - prev[k + 4]) * a;
            int n7 = k + 5;
            prev[n7] = prev[n7] + (p.zRot - prev[k + 5]) * a;
            BeastModel.get(prev, i, p);
        }
    }

    private static void put(float[] v, int i, ModelPart p) {
        int k = i * 6;
        v[k] = p.x;
        v[k + 1] = p.y;
        v[k + 2] = p.z;
        v[k + 3] = p.xRot;
        v[k + 4] = p.yRot;
        v[k + 5] = p.zRot;
    }

    private static void get(float[] v, int i, ModelPart p) {
        int k = i * 6;
        p.x = v[k];
        p.y = v[k + 1];
        p.z = v[k + 2];
        p.xRot = v[k + 3];
        p.yRot = v[k + 4];
        p.zRot = v[k + 5];
    }

    public static ModelLayerLocation layer(String name) {
        return LAYERS.get(name);
    }

    public static boolean glows(String name) {
        return GLOWS.getOrDefault(name, false);
    }

    public static int stage(LivingEntity e) {
        float f = e.getHealth() / e.getMaxHealth();
        return e.isDeadOrDying() || f < 0.33333334f ? 2 : (f < 0.6666667f ? 1 : 0);
    }

    public static ResourceLocation texture(String name, int stage) {
        return stage == 0 ? BeastModel.texture(name) : STAGED.computeIfAbsent(name + stage, k -> new ResourceLocation("bestiary", "textures/entity/beast/" + name + "_hurt" + stage + ".png"));
    }

    public static ResourceLocation glowTexture(String name, int stage) {
        return stage == 0 ? BeastModel.glowTexture(name) : STAGED.computeIfAbsent(name + stage + "g", k -> new ResourceLocation("bestiary", "textures/entity/beast/" + name + "_hurt" + stage + "_glow.png"));
    }

    public static ResourceLocation texture(String name) {
        return new ResourceLocation("bestiary", "textures/entity/beast/" + name + ".png");
    }

    public static ResourceLocation glowTexture(String name) {
        return new ResourceLocation("bestiary", "textures/entity/beast/" + name + "_glow.png");
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions e, String ... names) {
        for (String name : names) {
            String path = "/assets/bestiary/models/beast/" + name + ".json";
            try (InputStream in = BeastModel.class.getResourceAsStream(path);){
                if (in == null) {
                    Beasts.LOG.error("No model for the beast {}", name);
                    continue;
                }
                JsonObject j = JsonParser.parseReader((Reader)new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                ModelLayerLocation loc = new ModelLayerLocation(new ResourceLocation("bestiary", "beast/" + name), "main");
                LAYERS.put(name, loc);
                GLOWS.put(name, j.get("glow").getAsBoolean());
                ArrayList<String> names_ = new ArrayList<String>();
                for (JsonElement b : j.getAsJsonArray("bones")) {
                    names_.add(b.getAsJsonObject().get("name").getAsString());
                }
                BONES.put(name, names_);
                ArrayList<Box> boxes = new ArrayList<Box>();
                int k = 0;
                for (JsonElement el : j.getAsJsonArray("parts")) {
                    JsonObject p = el.getAsJsonObject();
                    float[] o = BeastModel.floats(p.getAsJsonArray("origin"));
                    JsonArray sz = p.getAsJsonArray("size");
                    JsonArray uv = p.getAsJsonArray("uv");
                    boxes.add(new Box(p.get("bone").getAsString(), "~" + k++, o[0], o[1], o[2], sz.get(0).getAsInt(), sz.get(1).getAsInt(), sz.get(2).getAsInt(), uv.get(0).getAsInt(), uv.get(1).getAsInt()));
                }
                BOXES.put(name, boxes);
                JsonArray tx = j.getAsJsonArray("tex");
                SKIN.put(name, new int[]{tx.get(0).getAsInt(), tx.get(1).getAsInt()});
                e.registerLayerDefinition(loc, () -> BeastModel.build(j));
            }
            catch (Exception ex) {
                Beasts.LOG.error("Could not read the model of the beast {}", name, ex);
            }
        }
    }

    private static LayerDefinition build(JsonObject j) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        HashMap<String, PartDefinition> defs = new HashMap<String, PartDefinition>();
        for (JsonElement el : j.getAsJsonArray("bones")) {
            JsonObject b = el.getAsJsonObject();
            String parent = b.get("parent").isJsonNull() ? null : b.get("parent").getAsString();
            float[] p = BeastModel.floats(b.getAsJsonArray("pivot"));
            PartDefinition up = parent == null ? top : (PartDefinition)defs.get(parent);
            defs.put(b.get("name").getAsString(), up.addOrReplaceChild(b.get("name").getAsString(), CubeListBuilder.create(), PartPose.offset((float)p[0], (float)p[1], (float)p[2])));
        }
        float[][] lift = BeastModel.apart(j);
        int i = 0;
        for (JsonElement el : j.getAsJsonArray("parts")) {
            JsonObject p = el.getAsJsonObject();
            float[] off = BeastModel.floats(p.getAsJsonArray("offset"));
            float[] rot = BeastModel.floats(p.getAsJsonArray("rot"));
            float[] o = BeastModel.floats(p.getAsJsonArray("origin"));
            float[] g = BeastModel.floats(p.getAsJsonArray("grow"));
            for (int a = 0; a < 3; ++a) {
                int n = a;
                g[n] = g[n] + lift[i][a];
            }
            JsonArray s = p.getAsJsonArray("size");
            JsonArray uv = p.getAsJsonArray("uv");
            ((PartDefinition)defs.get(p.get("bone").getAsString())).addOrReplaceChild("~" + i++, CubeListBuilder.create().texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).addBox(o[0], o[1], o[2], (float)s.get(0).getAsInt(), (float)s.get(1).getAsInt(), (float)s.get(2).getAsInt(), new CubeDeformation(g[0], g[1], g[2])), PartPose.offsetAndRotation((float)off[0], (float)off[1], (float)off[2], (float)rot[0], (float)rot[1], (float)rot[2]));
        }
        JsonArray t = j.getAsJsonArray("tex");
        return LayerDefinition.create((MeshDefinition)mesh, (int)t.get(0).getAsInt(), (int)t.get(1).getAsInt());
    }

    private static float[][] apart(JsonObject j) {
        HashMap<String, Vector3f> at = new HashMap<String, Vector3f>();
        for (JsonElement el : j.getAsJsonArray("bones")) {
            JsonObject b = el.getAsJsonObject();
            float[] p = BeastModel.floats(b.getAsJsonArray("pivot"));
            Vector3f v = new Vector3f(p[0], p[1], p[2]);
            if (!b.get("parent").isJsonNull()) {
                v.add((Vector3fc)at.get(b.get("parent").getAsString()));
            }
            at.put(b.get("name").getAsString(), v);
        }
        JsonArray parts = j.getAsJsonArray("parts");
        int n = parts.size();
        Matrix3f[] r = new Matrix3f[n];
        Vector3f[] t = new Vector3f[n];
        float[][] lo = new float[n][];
        float[][] hi = new float[n][];
        float[][] lift = new float[n][3];
        for (int i = 0; i < n; ++i) {
            JsonObject p = parts.get(i).getAsJsonObject();
            float[] off = BeastModel.floats(p.getAsJsonArray("offset"));
            float[] rot = BeastModel.floats(p.getAsJsonArray("rot"));
            float[] o = BeastModel.floats(p.getAsJsonArray("origin"));
            float[] g = BeastModel.floats(p.getAsJsonArray("grow"));
            float[] s = BeastModel.floats(p.getAsJsonArray("size"));
            r[i] = new Matrix3f().rotationZYX(rot[2], rot[1], rot[0]);
            t[i] = new Vector3f(off[0], off[1], off[2]).add((Vector3fc)at.get(p.get("bone").getAsString()));
            lo[i] = new float[]{o[0] - g[0], o[1] - g[1], o[2] - g[2]};
            hi[i] = new float[]{o[0] + s[0] + g[0], o[1] + s[1] + g[1], o[2] + s[2] + g[2]};
        }
        for (int round = 0; round < 24; ++round) {
            Vector3f[][] nrm = new Vector3f[n][6];
            Vector3f[][][] cor = new Vector3f[n][6][];
            for (int i = 0; i < n; ++i) {
                for (int f = 0; f < 6; ++f) {
                    nrm[i][f] = r[i].transform(BeastModel.axis(f));
                    cor[i][f] = BeastModel.corners(r[i], t[i], lo[i], hi[i], lift[i], f);
                }
            }
            boolean moved = false;
            for (int a = 0; a < n; ++a) {
                for (int b = a + 1; b < n; ++b) {
                    for (int fa = 0; fa < 6; ++fa) {
                        for (int fb = 0; fb < 6; ++fb) {
                            if (!(lift[b][fb / 2] < 0.12f) || !BeastModel.flush(nrm[a][fa], cor[a][fa], nrm[b][fb], cor[b][fb])) continue;
                            float[] fArray = lift[b];
                            int n2 = fb / 2;
                            fArray[n2] = fArray[n2] + 0.02f;
                            moved = true;
                        }
                    }
                }
            }
            if (!moved) break;
        }
        return lift;
    }

    private static boolean flush(Vector3f na, Vector3f[] ca, Vector3f nb, Vector3f[] cb) {
        if (na.dot((Vector3fc)nb) < 0.9999f || Math.abs(na.dot((Vector3fc)ca[0]) - nb.dot((Vector3fc)cb[0])) > 0.05f) {
            return false;
        }
        float ax = Math.abs(na.x);
        float ay = Math.abs(na.y);
        float az = Math.abs(na.z);
        int k = ax >= ay && ax >= az ? 0 : (ay >= az ? 1 : 2);
        float area = 1.0f;
        for (int c = 0; c < 3; ++c) {
            if (c == k) continue;
            float amin = Float.MAX_VALUE;
            float amax = -3.4028235E38f;
            float bmin = Float.MAX_VALUE;
            float bmax = -3.4028235E38f;
            for (int q = 0; q < 4; ++q) {
                amin = Math.min(amin, ca[q].get(c));
                amax = Math.max(amax, ca[q].get(c));
                bmin = Math.min(bmin, cb[q].get(c));
                bmax = Math.max(bmax, cb[q].get(c));
            }
            area *= Math.max(0.0f, Math.min(amax, bmax) - Math.max(amin, bmin));
        }
        return area > 0.01f;
    }

    private static Vector3f axis(int f) {
        Vector3f v = new Vector3f();
        v.setComponent(f / 2, f % 2 == 0 ? -1.0f : 1.0f);
        return v;
    }

    private static Vector3f[] corners(Matrix3f r, Vector3f t, float[] lo, float[] hi, float[] lift, int f) {
        int ax = f / 2;
        int o0 = (ax + 1) % 3;
        int o1 = (ax + 2) % 3;
        float[] l = new float[]{lo[0] - lift[0], lo[1] - lift[1], lo[2] - lift[2]};
        float[] h = new float[]{hi[0] + lift[0], hi[1] + lift[1], hi[2] + lift[2]};
        Vector3f[] out = new Vector3f[4];
        int q = 0;
        for (float a0 : new float[]{l[o0], h[o0]}) {
            for (float a1 : new float[]{l[o1], h[o1]}) {
                Vector3f v = new Vector3f();
                v.setComponent(ax, f % 2 == 0 ? l[ax] : h[ax]);
                v.setComponent(o0, a0);
                v.setComponent(o1, a1);
                out[q++] = r.transform(v).add((Vector3fc)t);
            }
        }
        return out;
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; ++i) {
            f[i] = a.get(i).getAsFloat();
        }
        return f;
    }

    public static interface Animator<T> {
        public void pose(BeastModel<?> var1, T var2, float var3, float var4);
    }

    public record Box(String bone, String child, float ox, float oy, float oz, int sx, int sy, int sz, int u, int v) {
    }
}

