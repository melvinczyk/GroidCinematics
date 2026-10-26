package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.client.model.entity.ModelRealmWarden;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Realm Warden's body coming apart: its own model, posed as it was the instant it blew, drawn piece by piece (head, booster,
 * axe, pauldrons, arms, forearms, gloves, waist, torso, hips, thighs, shins, feet), each piece thrown from its core, tumbling, landing
 * and skidding on the floor. Each piece keeps its red glow a while, then goes dark; the head's last.
 */
final class RealmWreck {
    private static final ResourceLocation RED_GLOW = new ResourceLocation("groidcinematics", "textures/entity/realm/realm_warden_glow_red.png");
    private static final String[] PIECES = {"head", "mainBooster", "axe_back", "leftPauldron", "leftArm", "leftArmUnder", "leftGlove", "rightPauldron",
            "rightArm", "rightArmUnder", "rightGlove", "waist", "hydraumatic", "upper", "lower", "leftLeg", "leftLegUnder", "leftFoot", "rightLeg",
            "rightLegUnder", "rightFoot"};
    private static final int STEPS = 220;
    private static final float SCALE = 1.16F;

    private record Piece(String name, ModelPart part, List<ModelPart> chain, List<ModelPart> hide, Vec3 pivot, Vec3[] path, Quaternionf[] turn, float dark) {}

    private final ModelRealmWarden model;
    private final ResourceLocation texture;
    private final Map<ModelPart, PartPose> poses = new IdentityHashMap<>();
    private final Map<ModelPart, Boolean> shown = new IdentityHashMap<>();
    private final List<Piece> pieces = new ArrayList<>();
    private final Vec3 origin;
    private final float yaw;

    private RealmWreck(ModelRealmWarden model, ResourceLocation texture, Vec3 origin, float yaw) {
        this.model = model;
        this.texture = texture;
        this.origin = origin;
        this.yaw = yaw;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ModelPart> children(ModelPart p) {
        return ObfuscationReflectionHelper.getPrivateValue(ModelPart.class, p, "f_104213_");
    }

    /** It as it is this instant (the model is posed by its last render), thrown apart from {@code core} (the point it blew from). */
    static RealmWreck capture(EntityRealmWarden e, float partial, Vec3 core, float darkFrom, float darkTo, float headDark, long seed) {
        try {
            if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof LivingEntityRenderer<?, ?> r)
                    || !(r.getModel() instanceof ModelRealmWarden m)) return null;
            @SuppressWarnings("unchecked")
            ResourceLocation tex = ((LivingEntityRenderer<EntityRealmWarden, ?>) r).getTextureLocation(e);
            RealmWreck w = new RealmWreck(m, tex, e.getPosition(partial), Mth.lerp(partial, e.yBodyRotO, e.yBodyRot));
            w.build(core, darkFrom, darkTo, headDark, seed);
            return w;
        } catch (RuntimeException ex) {
            GroidCinematics.LOG.warn("[realm] could not take the Warden apart: {}", ex.toString());
            return null;
        }
    }

    private void build(Vec3 core, float darkFrom, float darkTo, float headDark, long seed) {
        ModelPart root = model.root();
        Map<String, ModelPart> byName = new HashMap<>();
        Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();
        List<ModelPart> stack = new ArrayList<>(List.of(root));
        while (!stack.isEmpty()) {
            ModelPart p = stack.remove(stack.size() - 1);
            poses.put(p, p.storePose());
            shown.put(p, p.visible);
            for (Map.Entry<String, ModelPart> c : children(p).entrySet()) {
                byName.putIfAbsent(c.getKey(), c.getValue());
                parent.put(c.getValue(), p);
                stack.add(c.getValue());
            }
        }
        List<ModelPart> chosen = new ArrayList<>();
        for (String n : PIECES) if (byName.containsKey(n)) chosen.add(byName.get(n));
        RandomSource rnd = RandomSource.create(seed);
        float floor = (float) origin.y;
        for (String n : PIECES) {
            ModelPart p = byName.get(n);
            if (p == null) continue;
            List<ModelPart> chain = new ArrayList<>();
            for (ModelPart a = parent.get(p); a != null; a = parent.get(a)) chain.add(0, a);
            List<ModelPart> hide = new ArrayList<>();
            for (ModelPart q : chosen) {
                if (q == p) continue;
                for (ModelPart a = parent.get(q); a != null; a = parent.get(a)) if (a == p) {
                    hide.add(q);
                    break;
                }
            }
            Vec3 pivot = pivot(chain, p);
            // thrown out from the core and up, tumbling; heavy pieces (the hips, the torso) less far
            boolean heavy = n.equals("upper") || n.equals("lower") || n.equals("waist");
            Vec3 out = pivot.subtract(core.subtract(origin)).multiply(1, 0, 1);
            out = out.lengthSqr() < 1e-4 ? new Vec3(rnd.nextFloat() - 0.5, 0, rnd.nextFloat() - 0.5) : out;
            out = out.normalize().yRot((rnd.nextFloat() - 0.5F) * 0.8F);
            double speed = (heavy ? 0.12 : 0.22) + rnd.nextFloat() * (heavy ? 0.1 : 0.25);
            Vec3 v = out.scale(speed).add(0, (heavy ? 0.12 : 0.22) + rnd.nextFloat() * 0.28, 0);
            Vector3f axis = new Vector3f(rnd.nextFloat() - 0.5F, rnd.nextFloat() - 0.5F, rnd.nextFloat() - 0.5F).normalize();
            float spin = (heavy ? 4F : 8F) + rnd.nextFloat() * 14F;
            float rest = heavy ? 0.9F : 0.35F + rnd.nextFloat() * 0.25F;
            Vec3[] path = new Vec3[STEPS];
            Quaternionf[] turn = new Quaternionf[STEPS];
            Vec3 pos = origin.add(pivot);
            Quaternionf q = new Quaternionf();
            for (int i = 0; i < STEPS; i++) {
                path[i] = pos.subtract(origin).subtract(pivot);
                turn[i] = new Quaternionf(q);
                pos = pos.add(v);
                v = v.add(0, -0.055, 0);
                if (pos.y < floor + rest) {
                    // down on the floor: a bounce, skidding, slowing; the tumble dies away
                    pos = new Vec3(pos.x, floor + rest, pos.z);
                    v = new Vec3(v.x * 0.55, Math.abs(v.y) > 0.12 ? -v.y * 0.3 : 0, v.z * 0.55);
                    spin *= 0.55F;
                }
                q.rotateAxis(spin * Mth.DEG_TO_RAD, axis.x, axis.y, axis.z);
            }
            float dark = n.equals("head") ? headDark : Mth.lerp(rnd.nextFloat(), darkFrom, darkTo);
            pieces.add(new Piece(n, p, chain, hide, pivot, path, turn, dark));
        }
    }

    /** The renderer's transform onto the model: its place, its facing, flipped, its size, down to its feet. */
    private void entityTransform(PoseStack ps, Vec3 cam) {
        ps.translate(origin.x - cam.x, origin.y - cam.y, origin.z - cam.z);
        ps.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        ps.scale(-1F, -1F, 1F);
        ps.scale(SCALE, SCALE, SCALE);
        ps.translate(0F, -1.501F, 0F);
    }

    /** Where a piece's pivot was when it blew, relative to its origin. */
    private Vec3 pivot(List<ModelPart> chain, ModelPart p) {
        PoseStack ps = new PoseStack();
        entityTransform(ps, origin);
        for (ModelPart a : chain) a.translateAndRotate(ps);
        Vector3f v = ps.last().pose().transformPosition(new Vector3f(p.x / 16F, p.y / 16F, p.z / 16F));
        return new Vec3(v.x, v.y, v.z);
    }

    /** Where a piece is at {@code time} ticks after it blew. */
    Vec3 where(int i, float time) {
        Piece pc = pieces.get(i);
        return origin.add(pc.pivot).add(lerp(pc.path, time));
    }

    int size() {
        return pieces.size();
    }

    float darkAt(int i) {
        return pieces.get(i).dark;
    }

    boolean isHead(int i) {
        return pieces.get(i).name.equals("head");
    }

    private static Vec3 lerp(Vec3[] path, float time) {
        int a = Mth.clamp((int) time, 0, path.length - 1), b = Math.min(path.length - 1, a + 1);
        return path[a].lerp(path[b], Mth.clamp(time - a, 0F, 1F));
    }

    private static Quaternionf slerp(Quaternionf[] turn, float time) {
        int a = Mth.clamp((int) time, 0, turn.length - 1), b = Math.min(turn.length - 1, a + 1);
        return new Quaternionf(turn[a]).slerp(turn[b], Mth.clamp(time - a, 0F, 1F));
    }

    /**
     * Every piece at {@code time} ticks after it blew, {@code glow} times its red glow (each piece's going dark at its own time on top).
     */
    void render(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, float glow) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (Map.Entry<ModelPart, PartPose> en : poses.entrySet()) en.getKey().loadPose(en.getValue());
        for (Piece pc : pieces) {
            Vec3 piv = pc.pivot;
            Vec3 off = lerp(pc.path, time);
            Vec3 at = origin.add(piv).add(off);
            for (ModelPart h : pc.hide) h.visible = false;
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            pose.mulPose(slerp(pc.turn, time));
            pose.translate(-(origin.x + piv.x - cam.x), -(origin.y + piv.y - cam.y), -(origin.z + piv.z - cam.z));
            entityTransform(pose, cam);
            for (ModelPart a : pc.chain) a.translateAndRotate(pose);
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            pc.part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
            float g = glow * (1F - RealmArt.ramp(time, pc.dark, pc.dark + 14));
            // it gutters as it goes: a stutter in the last of its light
            if (g > 0.01F && time > pc.dark - 10 && ((int) (time * 1.7F + pc.name.length()) % 3 == 0)) g *= 0.25F;
            if (g > 0.01F) pc.part.render(pose, buffers.getBuffer(RenderType.eyes(RED_GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, g, g, g, 1F);
            pose.popPose();
            for (ModelPart h : pc.hide) h.visible = shown.getOrDefault(h, true);
        }
        buffers.endBatch(RenderType.entityCutoutNoCull(texture));
        buffers.endBatch(RenderType.eyes(RED_GLOW));
    }
}
