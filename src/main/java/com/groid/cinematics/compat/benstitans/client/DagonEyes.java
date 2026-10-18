package com.groid.cinematics.compat.benstitans.client;

import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.benstitans.DagonzillaEntity;
import net.mcreator.benstitans.DagonzillaModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dagonzilla's own head and eyes, for the Drowned Father's waking: Ben's Titans' model (its own blink moving the lids) drawn in the
 * dark, near black, and over it its own glow texture cut down to the eyes alone, so only the eyes light. Only loaded with Ben's Titans.
 */
public final class DagonEyes {
    private static final ResourceLocation SKIN = new ResourceLocation("benstitans", "textures/entities/dagonzilla.png");
    private static final ResourceLocation GLOW = new ResourceLocation("benstitans", "textures/entities/dagonzilla_glow.png");
    /**
     * The eyes in its glow texture: two marks across the top of the head's front face (box at 108,601, 28x16x23; the front face from
     * 131,624). Everything else that glows on the head (the nostrils on the snout's front, the roof of the mouth) is left out.
     */
    private static final int EYES_U0 = 131, EYES_V0 = 624, EYES_U1 = 159, EYES_V1 = 640;
    private static final ResourceLocation EYES_ONLY = GroidCinematics.id("dagon_eyes_only");
    private static boolean eyesMade;

    /** The middle between the eyes on the snout's front face, in the head's own model pixels. */
    private static final Vector3f EYES = new Vector3f(0F, -6F, -45F);

    private static DagonzillaModel model;
    private static AdvancedModelBox head, jaw;
    @Nullable private static DagonzillaEntity actor;
    private static boolean broken;

    private DagonEyes() {}

    private static boolean ready() {
        if (broken) return false;
        var level = Minecraft.getInstance().level;
        if (level == null) return false;
        try {
            if (model == null) {
                model = new DagonzillaModel();
                head = bone("head");
                jaw = bone("jaw");
            }
            if (actor == null || actor.level() != level) {
                var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("benstitans", "dagonzilla"));
                Entity e = type == null ? null : type.create(level);
                actor = e instanceof DagonzillaEntity d ? d : null;
            }
            return actor != null && head != null;
        } catch (Throwable e) {
            GroidCinematics.LOG.warn("[cine] Dagonzilla's eyes cannot be drawn: {}", e.toString());
            broken = true;
            return false;
        }
    }

    /** Its glow texture with only the eyes left in it, made once from Ben's Titans' own; its own glow if that cannot be done. */
    private static ResourceLocation eyesTexture() {
        if (eyesMade) return EYES_ONLY;
        eyesMade = true;
        var mc = Minecraft.getInstance();
        try (var in = mc.getResourceManager().open(GLOW)) {
            com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(in);
            for (int y = 0; y < img.getHeight(); y++)
                for (int x = 0; x < img.getWidth(); x++)
                    if (x < EYES_U0 || x >= EYES_U1 || y < EYES_V0 || y >= EYES_V1) img.setPixelRGBA(x, y, 0);
            mc.getTextureManager().register(EYES_ONLY, new net.minecraft.client.renderer.texture.DynamicTexture(img));
            return EYES_ONLY;
        } catch (Throwable e) {
            GroidCinematics.LOG.warn("[cine] Dagonzilla's eyes alone could not be cut from its glow: {}", e.toString());
            eyesMade = false;
            return GLOW;
        }
    }

    private static AdvancedModelBox bone(String name) throws ReflectiveOperationException {
        Field f = DagonzillaModel.class.getDeclaredField(name);
        f.setAccessible(true);
        return (AdvancedModelBox) f.get(model);
    }

    /**
     * Poses the model: its own blink run to {@code open} (0 the lids shut, 1 open), the head tilted by {@code lift} degrees. Its blink
     * runs on its age: shut 8 to 12 ticks into the cycle, open again by 20.
     */
    private static void pose(float open, float lift) {
        float age = 10F + 10F * Math.max(0F, Math.min(1F, open));
        actor.tickCount = 0;
        model.setupAnim(actor, 0F, 0F, age, 0F, 0F);
        head.rotateAngleX += lift * (float) Math.PI / 180F;
    }

    /** Applies the model's place in the world: its root at {@code at} (camera-relative), facing {@code yaw}, drawn {@code scale} times. */
    private static void place(PoseStack pose, Vec3 at, float yaw, float scale) {
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        pose.scale(scale, scale, scale);
        pose.scale(-1F, -1F, 1F);
        pose.translate(0F, -1.501F, 0F);
    }

    private static void toHead(PoseStack pose) {
        List<AdvancedModelBox> chain = new ArrayList<>();
        for (AdvancedModelBox b = head.getParent(); b != null; b = b.getParent()) chain.add(b);
        Collections.reverse(chain);
        for (AdvancedModelBox b : chain) b.translateAndRotate(pose);
    }

    /**
     * Where the eyes are, from the model's root, in blocks (posed as it will be drawn): so a scene can put the eyes where it wants them.
     * Null without Ben's Titans' model.
     */
    @Nullable
    public static Vec3 eyesFromRoot(float yaw, float scale, float open, float lift) {
        if (!ready()) return null;
        pose(open, lift);
        PoseStack p = new PoseStack();
        place(p, Vec3.ZERO, yaw, scale);
        toHead(p);
        head.translateAndRotate(p);
        Vector3f v = new Vector3f(EYES).div(16F);
        p.last().pose().transformPosition(v);
        return new Vec3(v.x, v.y, v.z);
    }

    /**
     * Draws it with the root at {@code at} (camera-relative): the body near black ({@code body} its brightness, 0..1), the eyes lit
     * {@code glow} (0..1). Returns false if it could not be drawn.
     */
    public static boolean draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 at, float yaw, float scale, float open, float lift, float body, float glow) {
        if (!ready()) return false;
        pose(open, lift);
        pose.pushPose();
        place(pose, at, yaw, scale);
        if (body > 0.003F) {
            RenderType skin = RenderType.entityCutoutNoCull(SKIN);
            model.renderToBuffer(pose, buffers.getBuffer(skin), LightTexture.pack(4, 0), OverlayTexture.NO_OVERLAY, body, body, body, 1F);
            buffers.endBatch(skin);
        }
        if (glow > 0.003F) {
            // the head alone, its jaw shut away, lit with its glow cut down to the eyes
            RenderType eyes = RenderType.eyes(eyesTexture());
            boolean jawShown = jaw == null || jaw.showModel;
            if (jaw != null) jaw.showModel = false;
            pose.pushPose();
            toHead(pose);
            head.render(pose, buffers.getBuffer(eyes), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glow, glow, glow, 1F);
            pose.popPose();
            if (jaw != null) jaw.showModel = jawShown;
            buffers.endBatch(eyes);
        }
        pose.popPose();
        return true;
    }
}
