/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.NativeRig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class NativeGeometry {
    public final NativeRig rig;
    public final List<Texture> textures = new ArrayList<Texture>();
    public final List<Face> faces = new ArrayList<Face>();

    public NativeGeometry(JsonObject json) {
        this.rig = new NativeRig(json);
        for (JsonElement e : json.getAsJsonArray("textures")) {
            JsonObject t = e.getAsJsonObject();
            this.textures.add(new Texture(t.get("name").getAsString().toLowerCase(Locale.ROOT), NativeGeometry.number(t, "uv_width", NativeGeometry.number(t, "width", 16.0f)), NativeGeometry.number(t, "uv_height", NativeGeometry.number(t, "height", 16.0f))));
        }
        for (JsonElement item : json.getAsJsonArray("elements")) {
            Vector3f[] p;
            JsonObject e = item.getAsJsonObject();
            if (e.has("export") && !e.get("export").getAsBoolean()) continue;
            int bone = this.rig.elementBones.getOrDefault(e.get("uuid").getAsString(), -1);
            if (bone < 0) {
                throw new IllegalArgumentException("\u672a\u7ed1\u5b9a\u7684\u539f\u751f\u5143\u7d20");
            }
            Vector3f origin = NativeRig.vec(e, "origin");
            Vector3f rotation = NativeRig.vec(e, "rotation");
            Matrix4f transform = NativeRig.rotate(new Matrix4f().translate((Vector3fc)origin), rotation);
            if (e.get("type").getAsString().equals("mesh")) {
                HashMap<String, Vector3f> vertices = new HashMap<String, Vector3f>();
                for (Map.Entry v : e.getAsJsonObject("vertices").entrySet()) {
                    JsonArray a = ((JsonElement)v.getValue()).getAsJsonArray();
                    vertices.put((String)v.getKey(), transform.transformPosition(new Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat())));
                }
                for (Map.Entry entry : e.getAsJsonObject("faces").entrySet()) {
                    JsonObject f = ((JsonElement)entry.getValue()).getAsJsonObject();
                    if (!f.has("texture") || f.get("texture").isJsonNull()) continue;
                    int tex = f.get("texture").getAsInt();
                    JsonArray ids = f.getAsJsonArray("vertices");
                    int count = ids.size();
                    if (count < 3) continue;
                    p = new Vector3f[count];
                    float[][] fArray = new float[count][2];
                    for (int i = 0; i < count; ++i) {
                        String id = ids.get(i).getAsString();
                        p[i] = (Vector3f)vertices.get(id);
                        JsonArray a = f.getAsJsonObject("uv").getAsJsonArray(id);
                        fArray[i][0] = a.get(0).getAsFloat() / this.textures.get((int)tex).width;
                        fArray[i][1] = a.get(1).getAsFloat() / this.textures.get((int)tex).height;
                    }
                    this.faces.add(new Face(bone, tex, p, fArray, e.get("name").getAsString()));
                }
                continue;
            }
            if (e.get("type").getAsString().equals("cube")) {
                transform.translate(-origin.x, -origin.y, -origin.z);
                Vector3f a = NativeRig.vec(e, "from");
                Vector3f b = NativeRig.vec(e, "to");
                float inflate = NativeGeometry.number(e, "inflate", 0.0f);
                a.sub(inflate, inflate, inflate);
                b.add(inflate, inflate, inflate);
                for (Map.Entry entry : e.getAsJsonObject("faces").entrySet()) {
                    JsonObject f = ((JsonElement)entry.getValue()).getAsJsonObject();
                    if (!f.has("texture") || f.get("texture").isJsonNull()) continue;
                    int tex = f.get("texture").getAsInt();
                    for (Vector3f v : p = NativeGeometry.cubeFace((String)entry.getKey(), a, b)) {
                        transform.transformPosition(v);
                    }
                    JsonArray jsonArray = f.getAsJsonArray("uv");
                    float u0 = jsonArray.get(0).getAsFloat() / this.textures.get((int)tex).width;
                    float v0 = jsonArray.get(1).getAsFloat() / this.textures.get((int)tex).height;
                    float u1 = jsonArray.get(2).getAsFloat() / this.textures.get((int)tex).width;
                    float v1 = jsonArray.get(3).getAsFloat() / this.textures.get((int)tex).height;
                    float[][] base = new float[][]{{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
                    float[][] uv = new float[4][2];
                    int turn = (int)NativeGeometry.number(f, "rotation", 0.0f) / 90;
                    for (int i = 0; i < 4; ++i) {
                        uv[i] = base[Math.floorMod(i - turn, 4)];
                    }
                    this.faces.add(new Face(bone, tex, p, uv, e.get("name").getAsString()));
                }
                continue;
            }
            throw new IllegalArgumentException("\u4e0d\u652f\u6301\u7684\u539f\u751f\u5143\u7d20\uff1a" + String.valueOf(e.get("type")));
        }
    }

    private static float number(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f[] cubeFace(String side, Vector3f a, Vector3f b) {
        Vector3f[] vector3fArray;
        switch (side) {
            case "north": {
                Vector3f[] vector3fArray2 = new Vector3f[4];
                vector3fArray2[0] = NativeGeometry.v(b.x, b.y, a.z);
                vector3fArray2[1] = NativeGeometry.v(b.x, a.y, a.z);
                vector3fArray2[2] = NativeGeometry.v(a.x, a.y, a.z);
                vector3fArray = vector3fArray2;
                vector3fArray2[3] = NativeGeometry.v(a.x, b.y, a.z);
                break;
            }
            case "south": {
                Vector3f[] vector3fArray3 = new Vector3f[4];
                vector3fArray3[0] = NativeGeometry.v(a.x, b.y, b.z);
                vector3fArray3[1] = NativeGeometry.v(a.x, a.y, b.z);
                vector3fArray3[2] = NativeGeometry.v(b.x, a.y, b.z);
                vector3fArray = vector3fArray3;
                vector3fArray3[3] = NativeGeometry.v(b.x, b.y, b.z);
                break;
            }
            case "east": {
                Vector3f[] vector3fArray4 = new Vector3f[4];
                vector3fArray4[0] = NativeGeometry.v(b.x, b.y, b.z);
                vector3fArray4[1] = NativeGeometry.v(b.x, a.y, b.z);
                vector3fArray4[2] = NativeGeometry.v(b.x, a.y, a.z);
                vector3fArray = vector3fArray4;
                vector3fArray4[3] = NativeGeometry.v(b.x, b.y, a.z);
                break;
            }
            case "west": {
                Vector3f[] vector3fArray5 = new Vector3f[4];
                vector3fArray5[0] = NativeGeometry.v(a.x, b.y, a.z);
                vector3fArray5[1] = NativeGeometry.v(a.x, a.y, a.z);
                vector3fArray5[2] = NativeGeometry.v(a.x, a.y, b.z);
                vector3fArray = vector3fArray5;
                vector3fArray5[3] = NativeGeometry.v(a.x, b.y, b.z);
                break;
            }
            case "up": {
                Vector3f[] vector3fArray6 = new Vector3f[4];
                vector3fArray6[0] = NativeGeometry.v(a.x, b.y, a.z);
                vector3fArray6[1] = NativeGeometry.v(a.x, b.y, b.z);
                vector3fArray6[2] = NativeGeometry.v(b.x, b.y, b.z);
                vector3fArray = vector3fArray6;
                vector3fArray6[3] = NativeGeometry.v(b.x, b.y, a.z);
                break;
            }
            case "down": {
                Vector3f[] vector3fArray7 = new Vector3f[4];
                vector3fArray7[0] = NativeGeometry.v(a.x, a.y, b.z);
                vector3fArray7[1] = NativeGeometry.v(a.x, a.y, a.z);
                vector3fArray7[2] = NativeGeometry.v(b.x, a.y, a.z);
                vector3fArray = vector3fArray7;
                vector3fArray7[3] = NativeGeometry.v(b.x, a.y, b.z);
                break;
            }
            default: {
                throw new IllegalArgumentException(side);
            }
        }
        return vector3fArray;
    }

    public Matrix4f dragonPlacement(int bone) {
        NativeRig.Bone b = this.rig.bones.get(bone);
        int index = Integer.parseInt(b.name.substring(0, 3));
        Vector3f center = b.origin;
        int next = this.findSegment(Math.min(101, index + 1));
        int prev = this.findSegment(Math.max(0, index - 1));
        Vector3f forward = index == 0 ? new Vector3f(-1.0f, 0.0f, 0.0f) : new Vector3f((Vector3fc)this.rig.bones.get((int)prev).origin).sub((Vector3fc)this.rig.bones.get((int)next).origin).normalize();
        Vector3f up = new Vector3f(0.0f, 0.0f, 1.0f);
        up.fma(-up.dot((Vector3fc)forward), (Vector3fc)forward).normalize();
        Vector3f right = new Vector3f((Vector3fc)forward).cross((Vector3fc)up).normalize();
        Matrix4f basis = new Matrix4f().setColumn(0, (Vector4fc)new Vector4f((Vector3fc)right, 0.0f)).setColumn(1, (Vector4fc)new Vector4f((Vector3fc)up, 0.0f)).setColumn(2, (Vector4fc)new Vector4f((Vector3fc)forward, 0.0f).negate());
        return new Matrix4f().translate(0.0f, 0.875f, 0.0f).scale(0.018571427f).mul((Matrix4fc)basis.transpose()).translate(-center.x, -center.y, -center.z);
    }

    public int findSegment(int index) {
        String prefix = String.format(Locale.ROOT, "%03d_", index);
        for (int i = 0; i < this.rig.bones.size(); ++i) {
            if (!this.rig.bones.get((int)i).name.startsWith(prefix)) continue;
            return i;
        }
        throw new IllegalArgumentException(prefix);
    }

    public record Texture(String name, float width, float height) {
    }

    public record Face(int bone, int texture, Vector3f[] points, float[][] uv, String element) {
    }
}

