package com.groid.cinematics.cinema.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Spectres: any entity's model drawn as light (additive, one colour, no texture), from a client-only copy of it that never
 * joins the world. The visions in a scene: a king who is not there, a warden in another hall, the dead standing in rows.
 * Where a model overlaps itself it adds up brighter, which reads as a body of soul-fire.
 */
public final class Ghost {
    private static final Map<String, Entity> ACTORS = new HashMap<>();

    private Ghost() {}

    /** A client-only actor of this type (made once, reused), or null without the mod that adds it. */
    @Nullable
    public static Entity actor(String type, String key) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        Entity e = ACTORS.get(key);
        if (e != null && e.level() == level) return e;
        EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(type));
        if (t == null || !ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(type))) return null;
        try {
            e = t.create(level);
        } catch (Throwable ex) {
            e = null;
        }
        if (e != null) ACTORS.put(key, e);
        return e;
    }

    public static void forget() {
        ACTORS.clear();
    }

    /**
     * Draws {@code e} at {@code at} turned to {@code yaw}, {@code scale} times its size, all in {@code argb} (alpha is the
     * strength of the light). {@code setup} poses it first (its animation clock, its limbs).
     */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, int argb, PoseStack pose, MultiBufferSource.BufferSource buffers,
                            Vec3 cam, float partial, @Nullable Consumer<Entity> setup) {
        draw(e, at, yaw, scale, argb, pose, buffers, cam, partial, setup, false);
    }

    /** As above; {@code through}: drawn over everything, walls included (a vision seen through the stone). */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, int argb, PoseStack pose, MultiBufferSource.BufferSource buffers,
                            Vec3 cam, float partial, @Nullable Consumer<Entity> setup, boolean through) {
        draw(e, at, yaw, scale, argb, pose, buffers, cam, partial, setup, through, false);
    }

    /** As above; {@code shade}: each face lit by its direction (a sun from above and one side), so a body reads as a solid and not a pile of flat planes. */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, int argb, PoseStack pose, MultiBufferSource.BufferSource buffers,
                            Vec3 cam, float partial, @Nullable Consumer<Entity> setup, boolean through, boolean shade) {
        draw(e, at, yaw, scale, argb, pose, buffers, cam, partial, setup, through, shade, 0F);
    }

    /** As above; {@code tilt}: degrees it is pitched over about its feet, across the way it faces (positive falls backwards): a body thrown, a body falling. */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, int argb, PoseStack pose, MultiBufferSource.BufferSource buffers,
                            Vec3 cam, float partial, @Nullable Consumer<Entity> setup, boolean through, boolean shade, float tilt) {
        draw(e, at, yaw, scale, argb, pose, buffers, cam, partial, setup, through, shade, tilt, false);
    }

    /**
     * As above; {@code textured}: its own skin and layers, drawn translucent and tinted by {@code argb} and lit full-bright (a body that is there and
     * not there: armour, sword and face readable, where the additive silhouette saturates to a blob).
     */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, int argb, PoseStack pose, MultiBufferSource.BufferSource buffers,
                            Vec3 cam, float partial, @Nullable Consumer<Entity> setup, boolean through, boolean shade, float tilt, boolean textured) {
        if (((argb >>> 24) & 255) < 3) return;
        e.setPos(at.x, at.y, at.z);
        e.xo = at.x;
        e.yo = at.y;
        e.zo = at.z;
        e.xOld = at.x;
        e.yOld = at.y;
        e.zOld = at.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        if (e instanceof LivingEntity l) {
            l.yBodyRot = yaw;
            l.yBodyRotO = yaw;
            l.yHeadRot = yaw;
            l.yHeadRotO = yaw;
        }
        if (setup != null) setup.accept(e);
        VertexConsumer glow = textured ? null : buffers.getBuffer(through ? CineRenderTypes.glowThrough() : CineRenderTypes.glow());
        MultiBufferSource light = textured ? type -> new Retint(buffers.getBuffer(translucent(type)), argb) : type -> new Tinted(glow, argb, shade);
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        if (tilt != 0F) {
            double ry = Math.toRadians(yaw);
            pose.mulPose(new org.joml.Quaternionf().fromAxisAngleDeg((float) Math.cos(ry), 0F, (float) Math.sin(ry), tilt));
        }
        pose.scale(scale, scale, scale);
        try {
            var r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
            r.render(e, yaw, partial, pose, light, 0xF000F0);
        } catch (Throwable ignored) {
            // a renderer that cannot draw a body outside the world: no vision
        }
        pose.popPose();
    }

    private static final java.util.regex.Pattern TEXTURE = java.util.regex.Pattern.compile("Optional\\[([^\\]\\s]+:[^\\]\\s]+)\\]");

    /** The translucent twin of an entity render type (its texture read off the type's own description), or the type itself if it has none. */
    private static RenderType translucent(RenderType type) {
        var m = TEXTURE.matcher(type.toString());
        return m.find() ? RenderType.entityTranslucent(new ResourceLocation(m.group(1))) : type;
    }

    /** A vertex consumer that multiplies every colour sent through it by a tint (and its alpha), and nothing else. */
    private static final class Retint implements VertexConsumer {
        private final VertexConsumer out;
        private final int r, g, b, a;

        Retint(VertexConsumer out, int argb) {
            this.out = out;
            this.a = (argb >>> 24) & 255;
            this.r = (argb >> 16) & 255;
            this.g = (argb >> 8) & 255;
            this.b = argb & 255;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            out.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            out.color(red * r / 255, green * g / 255, blue * b / 255, alpha * a / 255);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            out.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            out.overlayCoords(0, 10);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            out.uv2(0xF0, 0xF0);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            out.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            out.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {}

        @Override
        public void unsetDefaultColor() {}
    }

    /** Draws only positions, in one colour, into an additive quad buffer (everything else a model sends is dropped). */
    private static final class Tinted implements VertexConsumer {
        private final VertexConsumer out;
        private final int r, g, b, a;

        private final boolean shade;
        private double px, py, pz;

        Tinted(VertexConsumer out, int argb, boolean shade) {
            this.shade = shade;
            this.out = out;
            this.a = (argb >>> 24) & 255;
            this.r = (argb >> 16) & 255;
            this.g = (argb >> 8) & 255;
            this.b = argb & 255;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            if (shade) {
                px = x;
                py = y;
                pz = z;
                return this;
            }
            out.vertex(x, y, z).color(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            if (shade) {
                // lit from above and the side: dark on the far faces, bright on the near, so the body has form
                float k = 0.28F + 0.9F * Math.max(0F, (x * 0.35F + y * 0.85F + z * 0.4F));
                float k2 = k + 0.25F * Math.max(0F, -y);
                out.vertex(px, py, pz).color(Math.min(255, (int) (r * k2)), Math.min(255, (int) (g * k2)), Math.min(255, (int) (b * k2)), a);
            }
            return this;
        }

        @Override
        public void endVertex() {
            out.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {}

        @Override
        public void unsetDefaultColor() {}
    }

    /** Rotation helper for a prop laid in a scene's frame (yaw from the scene's front). */
    public static void face(PoseStack pose, float yaw) {
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
    }

}
