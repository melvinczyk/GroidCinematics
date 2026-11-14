/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.groid.cinematics.added.bestiary.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.client.rig.AnimSet;
import com.groid.cinematics.added.bestiary.client.rig.RigDef;
import com.groid.cinematics.added.bestiary.client.rig.SkarrnAssets;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class SkarrnModel
extends EntityModel<SkarrnEntity> {
    private ModelPart[] antlerRoots = new ModelPart[0];
    private ModelPart[] nonAntler = new ModelPart[0];
    private boolean[] rootIsLeft = new boolean[0];
    private Pass pass = Pass.BODY;
    private int builtGeneration = -1;
    private ModelPart root;
    private ModelPart[] allParts = new ModelPart[0];
    private AnimSet anim;
    private ModelPart[] driven = new ModelPart[0];
    private ModelPart[][] tipChains = new ModelPart[0][];
    private Vector3f[] tipLocal = new Vector3f[0];
    private boolean[] tipLeft = new boolean[0];
    private ModelPart[][] rootChildren = new ModelPart[0][];
    private ModelPart[][] stumpChains = new ModelPart[0][];
    private Vector3f[] stumpLocal = new Vector3f[0];
    private boolean[] stumpLeft = new boolean[0];
    private int broken;
    private double[] out = new double[0];
    private final Map<String, ModelPart[]> chains = new HashMap<String, ModelPart[]>();

    private void ensureBuilt() {
        int gen = SkarrnAssets.generation();
        if (gen == this.builtGeneration) {
            return;
        }
        this.builtGeneration = gen;
        RigDef rig = SkarrnAssets.rig();
        if (rig == null) {
            this.root = null;
            return;
        }
        RigDef.Baked baked = rig.bake();
        this.root = baked.root();
        this.allParts = (ModelPart[])this.root.getAllParts().toArray(ModelPart[]::new);
        ArrayList<ModelPart> roots = new ArrayList<ModelPart>();
        ArrayList<Boolean> left = new ArrayList<Boolean>();
        ArrayList<ModelPart> others = new ArrayList<ModelPart>(List.of(this.allParts));
        for (Map.Entry<String, ModelPart> e : baked.parts().entrySet()) {
            if (!e.getKey().startsWith("antler_")) continue;
            e.getValue().getAllParts().forEach(others::remove);
            String parent = rig.parentOf(e.getKey());
            if (parent != null && parent.startsWith("antler_")) continue;
            roots.add(e.getValue());
            left.add(e.getKey().startsWith("antler_l_"));
        }
        this.antlerRoots = (ModelPart[])roots.toArray(ModelPart[]::new);
        this.rootIsLeft = new boolean[left.size()];
        for (int i = 0; i < this.rootIsLeft.length; ++i) {
            this.rootIsLeft[i] = (Boolean)left.get(i);
        }
        this.nonAntler = (ModelPart[])others.toArray(ModelPart[]::new);
        this.buildTips(rig, baked);
        this.chains.clear();
        for (Map.Entry<String, ModelPart> e : baked.parts().entrySet()) {
            ArrayList<ModelPart> c = new ArrayList<ModelPart>();
            String b = e.getKey();
            while (b != null) {
                c.add(0, baked.parts().get(b));
                b = rig.parentOf(b);
            }
            this.chains.put(e.getKey(), (ModelPart[])c.toArray(ModelPart[]::new));
        }
        this.applyPass();
        this.anim = SkarrnAssets.anim();
        if (this.anim != null) {
            this.driven = new ModelPart[this.anim.boneNames.size()];
            for (int i = 0; i < this.driven.length; ++i) {
                this.driven[i] = baked.parts().get(this.anim.boneNames.get(i));
            }
            this.out = new double[this.driven.length * 6];
        } else {
            this.driven = new ModelPart[0];
        }
    }

    public void setupAnim(SkarrnEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.ensureBuilt();
        if (this.root == null) {
            return;
        }
        for (ModelPart p : this.allParts) {
            p.resetPose();
        }
        if (this.anim == null) {
            return;
        }
        float partial = ageInTicks - (float)entity.tickCount;
        double[] env = this.anim.newEnv();
        env[0] = (double)ageInTicks / 20.0;
        env[1] = Mth.lerp((double)partial, (double)entity.gaitDistO, (double)entity.gaitDist);
        env[2] = Mth.lerp((float)partial, (float)entity.gaitSpeedO, (float)entity.gaitSpeed);
        env[3] = -netHeadYaw;
        env[4] = headPitch;
        env[5] = Mth.lerp((float)partial, (float)entity.trotAmtO, (float)entity.trotAmt);
        env[6] = Mth.lerp((float)partial, (float)entity.gallopAmtO, (float)entity.gallopAmt);
        env[7] = Mth.lerp((float)partial, (float)entity.turnRateO, (float)entity.turnRate);
        env[8] = Mth.lerp((double)partial, (double)entity.turnDistO, (double)entity.turnDist);
        SkarrnModel.clipInputs(entity, partial, env);
        this.apply(env);
        this.standOnGround(entity, partial);
    }

    private void standOnGround(SkarrnEntity e, float partial) {
        float[] o = new float[4];
        float avg = 0.0f;
        for (int i = 0; i < 4; ++i) {
            o[i] = Mth.lerp((float)partial, (float)e.legYO[i], (float)e.legY[i]);
            avg += o[i] * 0.25f;
        }
        float front = (o[0] + o[1]) * 0.5f;
        float hind = (o[2] + o[3]) * 0.5f;
        double span = 2.18;
        double slope = Mth.clamp((double)((double)(front - hind) / span), (double)-0.26, (double)0.26);
        float drop = Mth.clamp((float)avg, (float)-0.45f, (float)0.35f);
        ModelPart body = this.part("body");
        if (body != null) {
            body.xRot += (float)(-Math.atan(slope)) * 0.7f;
            body.y -= drop * 16.0f;
        }
        for (int i = 0; i < 4; ++i) {
            ModelPart leg = this.part(i < 2 ? (i == 0 ? "front_upper_l" : "front_upper_r") : (i == 2 ? "hind_thigh_l" : "hind_thigh_r"));
            if (leg == null) continue;
            double along = i < 2 ? 0.81 : -1.37;
            float rest = (float)((double)o[i] - ((double)drop + slope * 0.7 * along));
            if (o[i] <= -1.35f) {
                rest = 0.12f;
            }
            if ((rest = Mth.clamp((float)rest, (float)-1.25f, (float)0.45f)) > 0.0f) {
                float sign;
                ModelPart lower = this.part(i < 2 ? (i == 0 ? "front_lower_l" : "front_lower_r") : (i == 2 ? "hind_shank_l" : "hind_shank_r"));
                float len = (i < 2 ? 39.0f : 37.0f) / 16.0f;
                float a = (float)Math.acos(Mth.clamp((float)(1.0f - rest / len), (float)0.5f, (float)1.0f));
                float f = sign = i < 2 ? -1.0f : 1.0f;
                if (lower != null) {
                    leg.xRot += sign * a;
                    lower.xRot -= sign * 2.0f * a;
                    ModelPart foot = this.part(i < 2 ? (i == 0 ? "front_hoof_l" : "front_hoof_r") : (i == 2 ? "hind_cannon_l" : "hind_cannon_r"));
                    if (foot == null) continue;
                    foot.xRot += sign * a;
                    continue;
                }
                leg.y -= rest * 16.0f;
                continue;
            }
            leg.y -= rest * 16.0f;
        }
    }

    private ModelPart part(String name) {
        if (this.anim == null) {
            return null;
        }
        int i = this.anim.boneNames.indexOf(name);
        return i < 0 || i >= this.driven.length ? null : this.driven[i];
    }

    public void poseCorpse() {
        this.ensureBuilt();
        if (this.root == null) {
            return;
        }
        for (ModelPart p : this.allParts) {
            p.resetPose();
        }
        if (this.anim == null) {
            return;
        }
        double[] env = this.anim.newEnv();
        SkarrnAction d = SkarrnAction.DEATH;
        SkarrnModel.setClip(env, d, (float)d.ticks / 20.0f, d.ticks, 0, 0, 1.0f);
        this.apply(env);
    }

    private void apply(double[] env) {
        this.anim.evaluate(env, this.out);
        for (int i = 0; i < this.driven.length; ++i) {
            ModelPart p = this.driven[i];
            if (p == null) continue;
            int b = i * 6;
            float[] r = RigDef.toModelRot(this.out[b], this.out[b + 1], this.out[b + 2]);
            p.xRot += r[0];
            p.yRot += r[1];
            p.zRot += r[2];
            p.x += (float)this.out[b + 3];
            p.y -= (float)this.out[b + 4];
            p.z -= (float)this.out[b + 5];
        }
    }

    private static void clipInputs(SkarrnEntity e, float partial, double[] env) {
        SkarrnAction cur = e.action();
        float since = ((float)(e.level().getGameTime() - e.switchTime) + partial) / 20.0f;
        boolean chained = cur.resting() && e.prevAction.resting();
        float fade = chained ? 0.1f : 0.35f;
        float w = e.switchTime == Long.MIN_VALUE ? 1.0f : Mth.clamp((float)(since / fade), (float)0.0f, (float)1.0f);
        w = w * w * (3.0f - 2.0f * w);
        if (cur != SkarrnAction.NONE) {
            SkarrnModel.setClip(env, cur, e.clipTime(e.actionStart(), partial), e.actionLen(), e.actionSeed(), e.actionParam(), w);
        }
        if (e.prevAction != SkarrnAction.NONE && e.prevAction != cur && w < 1.0f) {
            SkarrnModel.setClip(env, e.prevAction, e.clipTime(e.prevStart, partial), e.prevLen, e.prevSeed, e.prevParam, 1.0f - w);
        }
    }

    private static void setClip(double[] env, SkarrnAction a, float t, int lenTicks, int seed, int param, float w) {
        int o = a.ordinal();
        env[AnimSet.clipSlot((int)o, (int)0)] = t;
        env[AnimSet.clipSlot((int)o, (int)1)] = (double)lenTicks / 20.0;
        env[AnimSet.clipSlot((int)o, (int)2)] = w;
        env[AnimSet.clipSlot((int)o, (int)3)] = (double)(seed >>> 8) / 1.6777216E7;
        env[AnimSet.clipSlot((int)o, (int)4)] = param;
    }

    /*
     * WARNING - void declaration
     */
    private void buildTips(RigDef rig, RigDef.Baked baked) {
        int var11_16 = 0;
        this.broken = 0;
        HashSet<String> parents = new HashSet<String>();
        for (RigDef.Bone b : rig.bones) {
            if (b.parent() == null) continue;
            parents.add(b.parent());
        }
        ArrayList<ModelPart[]> chains = new ArrayList<ModelPart[]>();
        ArrayList<Vector3f> locals = new ArrayList<Vector3f>();
        ArrayList<Boolean> lefts = new ArrayList<Boolean>();
        ArrayList<ModelPart[]> kids = new ArrayList<ModelPart[]>();
        ArrayList<ModelPart[]> stumps = new ArrayList<ModelPart[]>();
        ArrayList<Vector3f> stumpTops = new ArrayList<Vector3f>();
        for (RigDef.Bone bone : rig.bones) {
            String par = bone.parent();
            if (!bone.name().startsWith("antler_") || par == null || par.startsWith("antler_")) continue;
            ArrayList<ModelPart> k = new ArrayList<ModelPart>();
            for (RigDef.Bone c : rig.bones) {
                if (!bone.name().equals(c.parent())) continue;
                k.add(baked.parts().get(c.name()));
            }
            kids.add((ModelPart[])k.toArray(ModelPart[]::new));
            ArrayList<ModelPart> chain = new ArrayList<ModelPart>();
            String n = bone.name();
            while (n != null) {
                chain.add(0, baked.parts().get(n));
                n = rig.parentOf(n);
            }
            chain.add(0, baked.root());
            stumps.add((ModelPart[])chain.toArray(ModelPart[]::new));
            stumpTops.add(SkarrnModel.top(bone));
        }
        this.stumpLeft = new boolean[kids.size()];
        int si = 0;
        for (RigDef.Bone b : rig.bones) {
            String par = b.parent();
            if (!b.name().startsWith("antler_") || par == null || par.startsWith("antler_")) continue;
            this.stumpLeft[si++] = b.name().startsWith("antler_l_");
        }
        this.rootChildren = (ModelPart[][])kids.toArray(x$0 -> new ModelPart[x$0][]);
        this.stumpChains = (ModelPart[][])stumps.toArray(x$0 -> new ModelPart[x$0][]);
        this.stumpLocal = (Vector3f[])stumpTops.toArray(Vector3f[]::new);
        for (RigDef.Bone b : rig.bones) {
            if (!b.name().startsWith("antler_") || parents.contains(b.name()) || b.cubes().isEmpty()) continue;
            ArrayList<ModelPart> chain = new ArrayList<ModelPart>();
            String n = b.name();
            while (n != null) {
                chain.add(0, baked.parts().get(n));
                n = rig.parentOf(n);
            }
            chain.add(0, baked.root());
            chains.add((ModelPart[])chain.toArray(ModelPart[]::new));
            locals.add(SkarrnModel.top(b));
            lefts.add(b.name().startsWith("antler_l_"));
        }
        this.tipChains = (ModelPart[][])chains.toArray(x$0 -> new ModelPart[x$0][]);
        this.tipLocal = (Vector3f[])locals.toArray(Vector3f[]::new);
        this.tipLeft = new boolean[lefts.size()];
        boolean bl = false;
        while (var11_16 < this.tipLeft.length) {
            this.tipLeft[var11_16] = (Boolean)lefts.get((int)var11_16);
            ++var11_16;
        }
    }

    private static Vector3f top(RigDef.Bone b) {
        RigDef.Cube c = b.cubes().get(0);
        float[] p = b.pivot();
        return new Vector3f(c.from()[0] - p[0] + (float)c.size()[0] / 2.0f, -(c.from()[1] + (float)c.size()[1] - p[1]), -(c.from()[2] - p[2]) - (float)c.size()[2] / 2.0f).div(16.0f);
    }

    public void setBroken(int mask) {
        if (mask == this.broken) {
            return;
        }
        this.broken = mask;
        for (int i = 0; i < this.rootChildren.length; ++i) {
            boolean gone = (mask & (this.stumpLeft[i] ? 1 : 2)) != 0;
            for (ModelPart k : this.rootChildren[i]) {
                k.visible = !gone;
            }
        }
    }

    private boolean tipBroken(int i) {
        return (this.broken & (this.tipLeft[i] ? 1 : 2)) != 0;
    }

    public Vec3[] antlerTips(PoseStack pose, Vec3 cam) {
        ArrayList<Vec3> out = new ArrayList<Vec3>();
        for (int i = 0; i < this.tipChains.length; ++i) {
            if (this.tipBroken(i)) continue;
            out.add(SkarrnModel.point(pose, cam, this.tipChains[i], this.tipLocal[i]));
        }
        return (Vec3[])out.toArray(Vec3[]::new);
    }

    public Vec3[] antlerStumps(PoseStack pose, Vec3 cam) {
        ArrayList<Vec3> out = new ArrayList<Vec3>();
        for (int i = 0; i < this.stumpChains.length; ++i) {
            if ((this.broken & (this.stumpLeft[i] ? 1 : 2)) == 0) continue;
            out.add(SkarrnModel.point(pose, cam, this.stumpChains[i], this.stumpLocal[i]));
        }
        return (Vec3[])out.toArray(Vec3[]::new);
    }

    public void bindParts(PoseStack pose, Vec3 cam, SkarrnEntity e) {
        for (PartEntity<?> pe : e.getParts()) {
            if (!(pe instanceof BeastPart)) continue;
            BeastPart p = (BeastPart)pe;
            if (p.bone == null || !this.chains.containsKey(p.bone)) continue;
            p.centre(SkarrnModel.point(pose, cam, this.chains.get(p.bone), new Vector3f(p.bx / 16.0f, p.by / 16.0f, p.bz / 16.0f)));
        }
    }

    private static Vec3 point(PoseStack pose, Vec3 cam, ModelPart[] chain, Vector3f local) {
        Vector3f v = new Vector3f();
        pose.pushPose();
        for (ModelPart part : chain) {
            part.translateAndRotate(pose);
        }
        pose.last().pose().transformPosition((Vector3fc)local, v);
        pose.popPose();
        return cam.add((double)v.x, (double)v.y, (double)v.z);
    }

    public void setPass(Pass p) {
        if (p == this.pass) {
            return;
        }
        this.pass = p;
        this.applyPass();
    }

    private void applyPass() {
        for (int i = 0; i < this.antlerRoots.length; ++i) {
            ModelPart modelPart = this.antlerRoots[i];
            modelPart.visible = switch (this.pass) {
                case BODY -> false;
                case LEFT_ANTLER -> this.rootIsLeft[i];
                case RIGHT_ANTLER -> {
                    if (!this.rootIsLeft[i]) {
                        yield true;
                    }
                    yield false;
                }
                default -> true;
            };
        }
        boolean antlerOnly = this.pass == Pass.ANTLERS || this.pass == Pass.LEFT_ANTLER || this.pass == Pass.RIGHT_ANTLER;
        for (ModelPart o : this.nonAntler) {
            o.skipDraw = antlerOnly;
        }
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r_, float g_, float b_, float a_) {
        int color = Draw.argb(r_, g_, b_, a_);
        if (this.root != null) {
            Draw.part(this.root, poseStack, buffer, packedLight, packedOverlay, color);
        }
    }

    public static enum Pass {
        BODY,
        ANTLERS,
        LEFT_ANTLER,
        RIGHT_ANTLER,
        ALL;

    }
}

