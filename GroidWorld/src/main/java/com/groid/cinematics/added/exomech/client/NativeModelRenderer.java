/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexBuffer
 *  com.mojang.blaze3d.vertex.VertexBuffer$Usage
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.ShaderInstance
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.lwjgl.opengl.GL11
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.NativeGeometry;
import com.groid.cinematics.added.exomech.NativeMeshData;
import com.groid.cinematics.added.exomech.NativeRig;
import com.groid.cinematics.added.exomech.client.ShaderPackCompat;
import com.groid.cinematics.added.exomech.client.StormShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.opengl.GL11;

public final class NativeModelRenderer {
    private static final Map<String, Model> CACHE = new HashMap<String, Model>();
    private static int drawDepth;
    private static int savedTexture;
    private static boolean savedCull;
    private static boolean savedBlend;
    private static boolean savedDepth;
    private static boolean savedWrite;
    private static boolean compatible;
    private static ShaderInstance savedShader;

    public static Scope begin() {
        if (drawDepth++ == 0) {
            boolean bl = compatible = ShaderPackCompat.active() || StormShaders.nativeModel == null;
            if (compatible) {
                return new Scope();
            }
            savedShader = RenderSystem.getShader();
            savedTexture = RenderSystem.getShaderTexture((int)0);
            savedCull = GL11.glIsEnabled((int)2884);
            savedBlend = GL11.glIsEnabled((int)3042);
            savedDepth = GL11.glIsEnabled((int)2929);
            savedWrite = GL11.glGetBoolean((int)2930);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask((boolean)true);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        }
        return new Scope();
    }

    public static void preload() {
        for (String name : List.of("ares", "ares_katana", "artemis", "apollo", "thanatos")) {
            NativeModelRenderer.model(name);
        }
    }

    public static void reload() {
        for (Model model : CACHE.values()) {
            model.close();
        }
        CACHE.clear();
    }

    private static Model model(String name) {
        return CACHE.computeIfAbsent(name, Model::new);
    }

    public static void draw(int variant, int segment, MechEntity entity, float tick, float partial, PoseStack pose, MultiBufferSource source, int light) {
        ShaderInstance shader = StormShaders.nativeModel;
        NativeRig.Playback playback = NativeRig.playback(entity, tick);
        String name = variant == 0 ? (playback == null ? "ares" : "ares_katana") : (variant == 2 ? "thanatos" : (variant == 1 ? "artemis" : "apollo"));
        Model model = NativeModelRenderer.model(name);
        Matrix4f[] bones = variant == 2 ? null : model.rig.pose(playback, entity, tick);
        Matrix4f base = new Matrix4f((Matrix4fc)pose.last().pose());
        if (variant != 2) {
            base.mul((Matrix4fc)NativeRig.placement(variant));
        }
        float flash = entity == null ? 0.0f : Math.max(0.0f, (float)entity.hitFlash() / 7.0f);
        try (Scope scope = NativeModelRenderer.begin();){
            if (!compatible) {
                shader.safeGetUniform("PackedLight").set((float)(light & 0xFFFF) / 256.0f, (float)(light >>> 16 & 0xFFFF) / 256.0f);
                shader.safeGetUniform("HitFlash").set(flash);
            }
            int bound = -1;
            List<Batch> visibleBatches = variant == 2 ? (segment >= 0 && segment < model.segmentBatches.size() ? model.segmentBatches.get(segment) : List.of()) : model.batches;
            for (Batch batch : visibleBatches) {
                NativeRig.Bone bone = model.rig.bones.get(batch.bone);
                if (variant == 2) {
                    if (model.segment[batch.bone] != segment) {
                        continue;
                    }
                } else if (variant == 1 || variant == 3) {
                    float form;
                    String n = bone.name;
                    float f = form = entity == null ? 0.0f : entity.formProgress(partial);
                    if (n.startsWith("02 ") || n.startsWith("03 ") ? form >= 0.5f : (n.startsWith("06 ") ? form < 0.5f : (n.startsWith("07 ") ? entity == null || entity.mode() == 0 : !bone.visible))) {
                        continue;
                    }
                } else if (!bone.visible) continue;
                if (!compatible && bound != batch.texture) {
                    RenderSystem.setShaderTexture((int)0, (ResourceLocation)model.textures[batch.texture]);
                    bound = batch.texture;
                }
                Matrix4f matrix = new Matrix4f((Matrix4fc)base);
                if (variant == 2 && batch.vent && entity != null) {
                    matrix.translate(0.0f, 0.18f * entity.ventProgress(segment - 1, partial), 0.0f);
                }
                matrix.mul((Matrix4fc)(variant == 2 ? model.dragon[batch.bone] : bones[batch.bone]));
                if (Math.abs(matrix.determinant()) < 1.0E-12f) continue;
                boolean emissive = model.textures[batch.texture].getPath().contains("infernum_energy");
                Matrix3f normal = new Matrix3f((Matrix4fc)matrix).invert().transpose();
                if (compatible) {
                    VertexConsumer out = source.getBuffer(model.renderTypes[batch.texture]);
                    NativeModelRenderer.submit(batch.quads, matrix, normal, out, emissive ? 0xF000F0 : light, OverlayTexture.pack((float)Math.min(1.0f, flash * 0.6f), (boolean)false));
                    continue;
                }
                shader.safeGetUniform("NormalMatrix").set(normal);
                shader.safeGetUniform("Emissive").set(emissive ? 1.0f : 0.0f);
                batch.buffer.bind();
                batch.buffer.drawWithShader(matrix, RenderSystem.getProjectionMatrix(), shader);
            }
        }
    }

    private static void submit(float[] data, Matrix4f matrix, Matrix3f normal, VertexConsumer out, int light, int overlay) {
        Vector3f n = new Vector3f();
        Vector3f p = new Vector3f();
        for (int quad = 0; quad < data.length; quad += 32) {
            normal.transform(n.set(data[quad + 5], data[quad + 6], data[quad + 7])).normalize();
            for (int v = 0; v < 4; ++v) {
                int i = quad + v * 8;
                matrix.transformPosition(p.set(data[i], data[i + 1], data[i + 2]));
                out.vertex((double)p.x, (double)p.y, (double)p.z).color(255, 255, 255, 255).uv(data[i + 3], data[i + 4]).overlayCoords(overlay).uv2(light).normal(n.x, n.y, n.z).endVertex();
            }
        }
    }

    private NativeModelRenderer() {
    }

    public static final class Scope
    implements AutoCloseable {
        private Scope() {
        }

        @Override
        public void close() {
            if (--drawDepth != 0 || compatible) {
                return;
            }
            RenderSystem.setShader(() -> savedShader);
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture((int)0, (int)savedTexture);
            RenderSystem.depthMask((boolean)savedWrite);
            if (savedCull) {
                RenderSystem.enableCull();
            } else {
                RenderSystem.disableCull();
            }
            if (savedBlend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
            if (savedDepth) {
                RenderSystem.enableDepthTest();
            } else {
                RenderSystem.disableDepthTest();
            }
        }
    }

    private static final class Model
    implements AutoCloseable {
        final NativeRig rig;
        final List<Batch> batches = new ArrayList<Batch>();
        final ResourceLocation[] textures;
        final RenderType[] renderTypes;
        final Matrix4f[] dragon;
        final int[] segment;
        final List<List<Batch>> segmentBatches = new ArrayList<List<Batch>>();

        Model(String name) {
            NativeGeometry geometry = new NativeGeometry(NativeRig.read(name));
            this.rig = geometry.rig;
            this.textures = (ResourceLocation[])geometry.textures.stream().map(t -> GeneratedMod.id("textures/native/" + t.name())).toArray(ResourceLocation[]::new);
            this.renderTypes = (RenderType[])Arrays.stream(this.textures).map(RenderType::entityCutoutNoCull).toArray(RenderType[]::new);
            boolean worm = name.equals("thanatos");
            this.dragon = worm ? new Matrix4f[this.rig.bones.size()] : null;
            this.segment = new int[this.rig.bones.size()];
            Arrays.fill(this.segment, -1);
            if (worm) {
                int i = 0;
                while (i <= 101) {
                    int b = geometry.findSegment(i);
                    this.dragon[b] = geometry.dragonPlacement(b);
                    this.segment[b] = i++;
                    this.segmentBatches.add(new ArrayList());
                }
            }
            LinkedHashMap<BatchKey, List> grouped = new LinkedHashMap<BatchKey, List>();
            for (NativeGeometry.Face face : geometry.faces) {
                boolean vent = worm && (face.element().startsWith("\u83f1\u5f62\u80cc\u7532") || face.element().equals("\u83f1\u5f62\u4e2d\u592e\u810a") || face.element().startsWith("\u5706\u5f62\u80cc\u7532") || face.element().startsWith("\u5706\u5f62\u95e9"));
                BatchKey key = new BatchKey(face.bone(), face.texture(), vent);
                grouped.computeIfAbsent(key, k -> new ArrayList()).add(face);
            }
            try {
                for (Map.Entry entry : grouped.entrySet()) {
                    int bone = ((BatchKey)entry.getKey()).bone;
                    int texture = ((BatchKey)entry.getKey()).texture;
                    float[] quads = NativeMeshData.optimize((List)entry.getValue()).quads();
                    BufferBuilder builder = new BufferBuilder(65536);
                    builder.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
                    for (NativeGeometry.Face face : (List<NativeGeometry.Face>)entry.getValue()) {
                        Vector3f[] p = face.points();
                        Vector3f normal = new Vector3f((Vector3fc)p[1]).sub((Vector3fc)p[0]).cross((Vector3fc)new Vector3f((Vector3fc)p[2]).sub((Vector3fc)p[0]));
                        if (normal.lengthSquared() < 1.0E-16f) {
                            normal.set(0.0f, 1.0f, 0.0f);
                        } else {
                            normal.normalize();
                        }
                        for (int i = 1; i < p.length - 1; ++i) {
                            for (int j : new int[]{0, i, i + 1}) {
                                Vector3f v = p[j];
                                builder.vertex((double)v.x, (double)v.y, (double)v.z).uv(face.uv()[j][0], face.uv()[j][1]).color(255, 255, 255, 255).normal(normal.x, normal.y, normal.z).endVertex();
                            }
                        }
                    }
                    VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    Batch batch = new Batch(bone, texture, ((BatchKey)entry.getKey()).vent, buffer, quads);
                    this.batches.add(batch);
                    if (worm && this.segment[bone] >= 0) {
                        this.segmentBatches.get(this.segment[bone]).add(batch);
                    }
                    buffer.bind();
                    buffer.upload(builder.end());
                    VertexBuffer.unbind();
                }
            }
            catch (RuntimeException ex) {
                this.close();
                throw ex;
            }
        }

        @Override
        public void close() {
            for (Batch batch : this.batches) {
                batch.buffer.close();
            }
            this.batches.clear();
            this.segmentBatches.clear();
        }
    }

    private record Batch(int bone, int texture, boolean vent, VertexBuffer buffer, float[] quads) {
    }

    private record BatchKey(int bone, int texture, boolean vent) {
    }
}

