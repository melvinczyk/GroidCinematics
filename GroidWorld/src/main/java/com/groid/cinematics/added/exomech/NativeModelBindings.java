/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechMotionRules;
import com.groid.cinematics.added.exomech.NativeGeometry;
import com.groid.cinematics.added.exomech.NativeRig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class NativeModelBindings {
    private static final Map<String, Data> DATA = new HashMap<String, Data>();
    private static final Map<MechEntity, Frame> FRAMES = Collections.synchronizedMap(new WeakHashMap());

    private static synchronized Data data(String name) {
        return DATA.computeIfAbsent(name, Data::new);
    }

    public static void invalidate(MechEntity e) {
        FRAMES.remove(e);
    }

    private static Matrix4f[] pose(MechEntity e, Data d, String name, float tick) {
        Frame cached = FRAMES.get(e);
        if (cached != null && cached.name.equals(name) && cached.tick == tick) {
            return cached.pose;
        }
        Matrix4f[] pose = d.rig.pose(NativeRig.playback(e, tick), e, tick);
        FRAMES.put(e, new Frame(name, tick, pose));
        return pose;
    }

    public static void validate() {
        for (String name : List.of("ares", "ares_katana", "artemis", "apollo", "thanatos")) {
            Data d = NativeModelBindings.data(name);
            if (d.bounds.isEmpty()) {
                throw new IllegalStateException("\u7a7a\u53d7\u51fb\u8303\u56f4\uff1a" + name);
            }
            if (name.startsWith("ares")) {
                for (Vector3f vector3f : d.muzzles) {
                    if (vector3f != null && vector3f.isFinite()) continue;
                    throw new IllegalStateException("\u65e0\u6548\u53d1\u5c04\u6302\u70b9\uff1a" + name);
                }
            }
            if (name.equals("artemis") || name.equals("apollo")) {
                for (float f : d.twinZ) {
                    if (!(f <= 0.0f) && Float.isFinite(f)) continue;
                    throw new IllegalStateException("\u65e0\u6548\u773c\u90e8\u6302\u70b9\uff1a" + name);
                }
            }
            if (!name.equals("thanatos")) continue;
            for (AABB aABB : d.segments) {
                if (aABB != null && !(aABB.getSize() <= 0.0)) continue;
                throw new IllegalStateException("\u65e0\u6548\u9f99\u8eab\u8fb9\u754c");
            }
        }
    }

    public static double twinMuzzleZ(MechEntity e) {
        return -NativeModelBindings.data((String)(e.variant() == 1 ? "artemis" : "apollo")).twinZ[e.secondForm() ? 1 : 0];
    }

    public static Vec3 headMuzzle(int variant, boolean second) {
        return variant == 2 ? NativeModelBindings.data((String)"thanatos").dragonMuzzle : NativeModelBindings.data((String)(variant == 1 ? "artemis" : "apollo")).twinMuzzle[second ? 1 : 0];
    }

    public static Vec3 headMuzzle(MechEntity e) {
        return NativeModelBindings.headMuzzle(e.variant(), e.secondForm());
    }

    public static Vec3 aimOrigin(MechEntity e, int arm, float tick) {
        Data d = NativeModelBindings.data("ares");
        int bone = d.muzzleBone[arm];
        Matrix4f[] pose = d.rig.pose(null, e, tick, false);
        Vector3f p = pose[bone].transformPosition(new Vector3f((Vector3fc)d.rig.bones.get((int)bone).origin));
        NativeRig.placement(0).transformPosition(p);
        return new Vec3((double)p.x, (double)p.y, (double)p.z);
    }

    public static Vec3 muzzle(MechEntity e, int arm, float tick) {
        String name = NativeRig.playback(e, tick) == null ? "ares" : "ares_katana";
        Data d = NativeModelBindings.data(name);
        Vector3f v = new Vector3f((Vector3fc)d.muzzles[arm]);
        NativeModelBindings.pose(e, d, name, tick)[d.muzzleBone[arm]].transformPosition(v);
        NativeRig.placement(0).transformPosition(v);
        return new Vec3((double)v.x, (double)v.y, (double)v.z);
    }

    public static Vec3 muzzleDirection(MechEntity e, int arm, float tick) {
        Data d = NativeModelBindings.data("ares");
        Vector3f v = NativeModelBindings.pose(e, d, "ares", tick)[d.muzzleBone[arm]].transformDirection(new Vector3f(0.0f, 0.0f, 1.0f));
        NativeRig.placement(0).transformDirection(v).normalize();
        return new Vec3((double)v.x, (double)v.y, (double)v.z);
    }

    public static AABB bounds(MechEntity e, int part) {
        float bank;
        float yaw;
        int variant = e.variant();
        float tick = Math.max(0, e.attackTick());
        String name = variant == 0 ? (NativeRig.playback(e, tick) == null ? "ares" : "ares_katana") : (variant == 2 ? "thanatos" : (variant == 1 ? "artemis" : "apollo"));
        Data d = NativeModelBindings.data(name);
        Vec3 base = variant == 2 && part >= 0 ? e.part(part).position() : e.position();
        float f = yaw = variant == 2 && part >= 0 ? e.part(part).getYRot() : e.getYRot();
        float pitch = variant == 0 ? 0.0f : (variant == 2 && part >= 0 ? e.part(part).getXRot() : e.bodyPitch(1.0f));
        float f2 = bank = variant == 0 ? 0.0f : e.bank(1.0f);
        if (variant == 2 && part >= 0) {
            float previous = part == 0 ? e.getYRot() : e.part(part - 1).getYRot();
            bank = (float)MechMotionRules.clamp(-MechMotionRules.wrap(previous - yaw) * 2.0f, -16.0, 16.0);
        }
        float intro = (float)MechMotionRules.clamp((double)e.introTicks() / (e.phase() == 1 ? 70.0 : 60.0), 0.0, 1.0);
        Matrix4f world = new Matrix4f().translate(0.0f, intro * intro * 7.0f, 0.0f).rotateY((float)Math.toRadians(180.0f - yaw)).scale(e.modelScale());
        if (e.cyclone()) {
            world = new Matrix4f().scale(e.modelScale()).mul((Matrix4fc)e.cycloneMatrix(tick));
        }
        if (variant != 0) {
            float pivot = e.isTwin() ? 1.375f : 0.875f;
            world.translate(0.0f, pivot, 0.0f).rotateZ((float)Math.toRadians(bank)).rotateX((float)Math.toRadians(pitch)).translate(0.0f, -pivot, 0.0f);
        }
        if (variant == 2) {
            return NativeModelBindings.transform(d.segments[part + 1], world).move(base);
        }
        world.mul((Matrix4fc)NativeRig.placement(variant));
        Matrix4f[] pose = NativeModelBindings.pose(e, d, name, tick);
        AABB result = null;
        for (Bound b : d.bounds) {
            if (variant == 0) {
                int requested;
                int arm = name.equals("ares_katana") ? (b.arm == 2 ? 0 : (b.arm == 1 ? 1 : b.arm)) : b.arm;
                int n = requested = name.equals("ares_katana") && part >= 0 ? part % 2 : part;
                if (part < 0 ? arm >= 0 : arm != requested) continue;
            }
            String n = d.rig.bones.get((int)b.bone).name;
            if (e.isTwin() && ((n.startsWith("02 ") || n.startsWith("03 ")) && e.secondForm() || n.startsWith("06 ") && !e.secondForm() || n.startsWith("07 "))) continue;
            AABB box = NativeModelBindings.transform(b.box, new Matrix4f((Matrix4fc)world).mul((Matrix4fc)pose[b.bone]));
            result = result == null ? box : result.minmax(box);
        }
        return result == null ? new AABB(base, base).inflate(0.1) : result.move(base);
    }

    static AABB transform(AABB box, Matrix4f matrix) {
        Vector3f c = matrix.transformPosition(new Vector3f((float)box.getCenter().x, (float)box.getCenter().y, (float)box.getCenter().z));
        float x = (float)box.getXsize() * 0.5f;
        float y = (float)box.getYsize() * 0.5f;
        float z = (float)box.getZsize() * 0.5f;
        double hx = Math.abs(matrix.m00()) * x + Math.abs(matrix.m10()) * y + Math.abs(matrix.m20()) * z;
        double hy = Math.abs(matrix.m01()) * x + Math.abs(matrix.m11()) * y + Math.abs(matrix.m21()) * z;
        double hz = Math.abs(matrix.m02()) * x + Math.abs(matrix.m12()) * y + Math.abs(matrix.m22()) * z;
        return new AABB((double)c.x - hx, (double)c.y - hy, (double)c.z - hz, (double)c.x + hx, (double)c.y + hy, (double)c.z + hz);
    }

    private NativeModelBindings() {
    }

    private static final class Data {
        final NativeRig rig;
        final List<Bound> bounds = new ArrayList<Bound>();
        final int[] muzzleBone = new int[4];
        final Vector3f[] muzzles = new Vector3f[4];
        final AABB[] segments = new AABB[102];
        final float[] twinZ = new float[2];
        Vec3 dragonMuzzle;
        final Vec3[] twinMuzzle = new Vec3[2];

        /*
         * WARNING - void declaration
         */
        Data(String name) {
            NativeGeometry geometry = new NativeGeometry(NativeRig.read(name));
            this.rig = geometry.rig;
            HashMap<Integer, AABB> boxes = new HashMap<Integer, AABB>();
            for (NativeGeometry.Face face : geometry.faces) {
                for (Vector3f p : face.points()) {
                    AABB point = new AABB((double)p.x, (double)p.y, (double)p.z, (double)p.x, (double)p.y, (double)p.z);
                    boxes.merge(face.bone(), (AABB)point, AABB::minmax);
                }
            }
            for (Map.Entry entry : boxes.entrySet()) {
                int bone = (Integer)entry.getKey();
                int arm = -1;
                int b = bone;
                while (b >= 0) {
                    int a = NativeRig.armIndex(this.rig.bones.get((int)b).name);
                    if (a >= 0) {
                        arm = a;
                    }
                    b = this.rig.bones.get((int)b).parent;
                }
                this.bounds.add(new Bound(bone, arm, (AABB)entry.getValue()));
            }
            if (name.equals("thanatos")) {
                for (int i = 0; i < 102; ++i) {
                    int n = geometry.findSegment(i);
                    this.segments[i] = NativeModelBindings.transform((AABB)boxes.get(n), geometry.dragonPlacement(n));
                }
                AABB core = null;
                int n = geometry.findSegment(0);
                Matrix4f placement = geometry.dragonPlacement(n);
                for (NativeGeometry.Face face : geometry.faces) {
                    if (face.bone() != n || !face.element().equals("\u7cbe\u4fee_\u4e3b\u8679\u5f69\u6676\u6838_cut_crystal")) continue;
                    for (Vector3f raw : face.points()) {
                        Vector3f p = placement.transformPosition(new Vector3f((Vector3fc)raw));
                        AABB point = new AABB((double)p.x, (double)p.y, (double)p.z, (double)p.x, (double)p.y, (double)p.z);
                        core = core == null ? point : core.minmax(point);
                    }
                }
                if (core == null) {
                    throw new IllegalStateException("\u7f3a\u5c11\u9f99\u9996\u4e3b\u6676\u6838\u53d1\u5c04\u9762");
                }
                this.dragonMuzzle = new Vec3(core.getCenter().x, core.getCenter().y, core.minZ - 0.06);
            }
            if (name.equals("artemis") || name.equals("apollo")) {
                int var5_12 = 0;
                String[] stringArray;
                if (name.equals("artemis")) {
                    String[] stringArray2 = new String[2];
                    stringArray2[0] = "\u5185\u51f9\u51f8\u9762\u6697\u73bb\u7483\u77b3\u5b54";
                    stringArray = stringArray2;
                    stringArray2[1] = "Artemis\u4e8c\u9636\u6bb5\u8f74\u5411\u6fc0\u5149\u67aa\u82af";
                } else {
                    String[] stringArray3 = new String[2];
                    stringArray3[0] = "\u77b3\u5b54\u6697\u84dd\u51f8\u955c\u7247";
                    stringArray = stringArray3;
                    stringArray3[1] = "\u4e8c\u671f\u4e2d\u592e\u7b49\u79bb\u5b50\u5c04\u6d41\u7ba1";
                }
                String[] emitters = stringArray;
                boolean bl = false;
                while (var5_12 < 2) {
                    AABB emitter = null;
                    Matrix4f placement = NativeRig.placement(name.equals("artemis") ? 1 : 3);
                    for (NativeGeometry.Face face : geometry.faces) {
                        if (!face.element().equals(emitters[var5_12])) continue;
                        for (Vector3f raw : face.points()) {
                            this.twinZ[var5_12] = Math.max(this.twinZ[var5_12], raw.z * 0.041666668f);
                            Vector3f p = placement.transformPosition(new Vector3f((Vector3fc)raw));
                            AABB point = new AABB((double)p.x, (double)p.y, (double)p.z, (double)p.x, (double)p.y, (double)p.z);
                            emitter = emitter == null ? point : emitter.minmax(point);
                        }
                    }
                    if (emitter == null) {
                        throw new IllegalStateException("\u7f3a\u5c11\u53cc\u5b50\u53d1\u5c04\u9762\uff1a" + emitters[var5_12]);
                    }
                    this.twinMuzzle[var5_12] = new Vec3(emitter.getCenter().x, emitter.getCenter().y, emitter.minZ - 0.025);
                    ++var5_12;
                }
            }
            if (name.startsWith("ares")) {
                int var5_14 = 0;
                String[] stringArray;
                if (name.equals("ares")) {
                    String[] stringArray4 = new String[4];
                    stringArray4[0] = "weapon_laser";
                    stringArray4[1] = "weapon_plasma";
                    stringArray4[2] = "weapon_tesla";
                    stringArray = stringArray4;
                    stringArray4[3] = "weapon_gauss";
                } else {
                    String[] stringArray5 = new String[4];
                    stringArray5[0] = "KATANA_L_EMITTER";
                    stringArray5[1] = "KATANA_R_EMITTER";
                    stringArray5[2] = "KATANA_L_EMITTER";
                    stringArray = stringArray5;
                    stringArray5[3] = "KATANA_R_EMITTER";
                }
                String[] names = stringArray;
                boolean bl = false;
                while (var5_14 < 4) {
                    String target = names[var5_14];
                    int bone = -1;
                    for (int b = 0; b < this.rig.bones.size(); ++b) {
                        if (!this.rig.bones.get((int)b).name.equals(target)) continue;
                        bone = b;
                        break;
                    }
                    if (bone < 0) {
                        throw new IllegalStateException("\u7f3a\u5c11\u53d1\u5c04\u6302\u70b9\uff1a" + target);
                    }
                    this.muzzleBone[var5_14] = bone;
                    AABB box = null;
                    for (Bound bound : this.bounds) {
                        int b = bound.bone;
                        while (b >= 0 && b != bone) {
                            b = this.rig.bones.get((int)b).parent;
                        }
                        if (b != bone) continue;
                        box = box == null ? bound.box : box.minmax(bound.box);
                    }
                    if (box == null) {
                        throw new IllegalStateException("\u7a7a\u53d1\u5c04\u6302\u70b9\uff1a" + target);
                    }
                    double max = box.maxZ;
                    Vector3f sum = new Vector3f();
                    int count = 0;
                    for (NativeGeometry.Face face : geometry.faces) {
                        int b = face.bone();
                        while (b >= 0 && b != bone) {
                            b = this.rig.bones.get((int)b).parent;
                        }
                        if (b != bone) continue;
                        for (Vector3f p : face.points()) {
                            if (!((double)p.z >= max - 1.5)) continue;
                            sum.add((Vector3fc)p);
                            ++count;
                        }
                    }
                    this.muzzles[var5_14] = count == 0 ? new Vector3f((float)box.getCenter().x, (float)box.getCenter().y, (float)box.maxZ) : sum.div((float)count);
                    ++var5_14;
                }
            }
        }
    }

    private record Frame(String name, float tick, Matrix4f[] pose) {
    }

    private record Bound(int bone, int arm, AABB box) {
    }
}

