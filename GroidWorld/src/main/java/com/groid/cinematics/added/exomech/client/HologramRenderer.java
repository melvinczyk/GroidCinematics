/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.HologramEntity;
import com.groid.cinematics.added.exomech.HologramSelection;
import com.groid.cinematics.added.exomech.client.MetalMesh;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class HologramRenderer
extends EntityRenderer<HologramEntity> {
    private final List<Bone> bones = new ArrayList<Bone>();
    private static final String[][] ICONS = new String[][]{{"      ##      ", "   #  ##  #   ", "  ## #### ##  ", " ### #### ### ", " ##   ##   ## ", " ##  ####  ## ", "  ## #### ##  ", "   ## ## ##   ", "    ######    ", "     ####     ", "      ##      "}, {"   ########   ", "  ##########  ", " ##  ####  ## ", " ##  ####  ## ", "  ##########  ", "   ###  ###   ", "   ########   ", "   ## ## ##   ", "    # ## #    ", "      ##      ", "      ##      "}, {"      ##      ", "    ######    ", "  ##########  ", " #### ## #### ", "### # ## # ###", "##  # ## #  ##", "#   #####    #", "    ## ##     ", "   ##   ##    ", "  ##     ##   ", "   #     #    "}};

    public HologramRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
        try (BufferedReader reader = context.getResourceManager().openAsReader(GeneratedMod.id("models/entity/draedon_projection.json"));){
            JsonObject json = JsonParser.parseReader((Reader)reader).getAsJsonObject();
            for (Map.Entry origin : json.getAsJsonObject("origins").entrySet()) {
                TreeMap<Integer, List<Cube>> materials = new TreeMap<Integer, List<Cube>>();
                for (JsonElement item : json.getAsJsonArray("cubes")) {
                    JsonObject cube = item.getAsJsonObject();
                    if (!cube.get("bone").getAsString().equals(origin.getKey())) continue;
                    materials.computeIfAbsent(cube.get("material").getAsInt(), k -> new ArrayList()).add(new Cube(HologramRenderer.vec(cube.getAsJsonArray("from")), HologramRenderer.vec(cube.getAsJsonArray("size"))));
                }
                this.bones.add(new Bone((String)origin.getKey(), HologramRenderer.vec(((JsonElement)origin.getValue()).getAsJsonArray()), materials));
            }
        }
        catch (Exception ex) {
            throw new IllegalStateException("\u65e0\u6cd5\u52a0\u8f7d\u5609\u767b\u6295\u5f71\u6a21\u578b", ex);
        }
    }

    private static float[] vec(JsonArray a) {
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    public ResourceLocation getTextureLocation(HologramEntity e) {
        return MetalMesh.TEXTURES[8];
    }

    public void render(HologramEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        int previous = PrismaticFx.detail;
        PrismaticFx.detail = e.distanceToSqr(this.entityRenderDispatcher.camera.getPosition()) > 1024.0 ? 0 : 1;
        float age = (float)e.age() + partial;
        float time = (float)(e.level().getGameTime() % 24000L) + partial;
        if (e.kind() == 0) {
            this.column(pose, buffers, age, time);
            if (age >= 20.0f) {
                pose.pushPose();
                pose.translate(0.0, 0.06 * (double)Mth.sin((float)(time * 0.045f)), 0.0);
                pose.mulPose(Axis.YP.rotationDegrees(180.0f - Mth.rotLerp((float)partial, (float)e.yRotO, (float)e.getYRot())));
                this.npc(pose, buffers, time, Mth.clamp((float)((age - 20.0f) / 20.0f), (float)0.0f, (float)1.0f) * 0.78f);
                pose.popPose();
                pose.pushPose();
                pose.translate(0.0, 3.05, 0.0);
                this.label(pose, buffers, (Component)Component.translatable((String)"entity.exo_mech.hologram"), -5769985, 0.022f);
                pose.popPose();
            }
        } else if (age >= 35.0f) {
            boolean focused = Minecraft.getInstance().player != null && HologramSelection.target((Player)Minecraft.getInstance().player) == e;
            float enter = Mth.clamp((float)((age - 35.0f) / 12.0f), (float)0.0f, (float)1.0f);
            float size = enter * (focused ? 1.1f : 1.0f);
            pose.pushPose();
            pose.translate(0.0, 0.55 + 0.035 * (double)Mth.sin((float)(time * 0.07f + (float)e.kind())), 0.0);
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.scale(size, size, size);
            this.icon(pose, buffers, e.kind(), time, focused);
            if (focused) {
                pose.pushPose();
                pose.translate(0.0, -0.72, 0.0);
                this.text(pose, buffers, (Component)Component.translatable((String)"hud.starmech.hologram_select", (Object[])new Object[]{Component.translatable((String)("mech.starmech.short" + e.first()))}), -2556673, 0.018f);
                pose.popPose();
            }
            pose.popPose();
        }
        PrismaticFx.detail = previous;
    }

    private void column(PoseStack p, MultiBufferSource b, float age, float time) {
        int i;
        float pulse = 1.0f - Mth.clamp((float)((age - 16.0f) / 32.0f), (float)0.0f, (float)1.0f);
        float height = 3.1f + pulse * 5.8f;
        p.pushPose();
        p.translate(0.0, -0.08, 0.0);
        p.mulPose(Axis.XP.rotationDegrees(90.0f));
        PrismaticFx.ring(p, b, 0.68f, 0.035f, 4, 0.65f, 0.0f);
        PrismaticFx.square(p, b, 0.5f, 0.025f, 4, 0.45f);
        p.popPose();
        PrismaticFx.line(p, b, new Vec3(0.0, 0.0, 0.0), new Vec3(0.0, (double)height, 0.0), 0.025f + pulse * 0.035f, 4, 0.45f + pulse * 0.5f);
        p.pushPose();
        p.translate(0.0, 0.03, 0.0);
        p.mulPose(this.entityRenderDispatcher.cameraOrientation());
        PrismaticFx.flare(p, b, 0.2f + pulse * 0.18f, 4, 0.9f, time);
        p.popPose();
        int count = PrismaticFx.detail == 0 ? 8 : 16;
        for (i = 0; i < count; ++i) {
            float y = ((float)i * 0.52f + time * 0.055f) % height;
            p.pushPose();
            p.translate(Math.sin((double)i * 2.7 + (double)time * 0.025) * (0.25 + (double)pulse * 0.35), (double)y, Math.cos((double)i * 2.7 + (double)time * 0.025) * 0.3);
            p.mulPose(this.entityRenderDispatcher.cameraOrientation());
            p.mulPose(Axis.ZP.rotationDegrees(time * 0.6f + (float)(i * 27)));
            PrismaticFx.square(p, b, 0.07f + (float)(i % 3) * 0.028f, 0.015f, 4, (0.3f + pulse * 0.4f) * (1.0f - y / height));
            p.popPose();
        }
        if (pulse > 0.05f) {
            for (i = 0; i < 10; ++i) {
                p.pushPose();
                p.translate(0.08, ((double)i * 0.65 + (double)time * 0.07) % (double)height, 0.0);
                p.mulPose(this.entityRenderDispatcher.cameraOrientation());
                this.text(p, b, (Component)Component.literal((String)((i + (int)(time / 6.0f) & 1) == 0 ? "0" : "1")), -1722031137, 0.014f);
                p.popPose();
            }
        }
    }

    private void npc(PoseStack p, MultiBufferSource b, float time, float alpha) {
        for (Bone bone : this.bones) {
            p.pushPose();
            float[] origin = bone.origin;
            p.translate(origin[0], origin[1], origin[2]);
            if (bone.name.equals("head")) {
                p.mulPose(Axis.YP.rotationDegrees(Mth.sin((float)(time * 0.04f)) * 5.0f));
            }
            if (bone.name.equals("right_arm")) {
                p.mulPose(Axis.XP.rotationDegrees(Mth.sin((float)(time * 0.04f)) * 2.0f));
            }
            p.translate(-origin[0], -origin[1], -origin[2]);
            for (Map.Entry<Integer, List<Cube>> batch : bone.materials.entrySet()) {
                int material = batch.getKey();
                float[] tint = MetalMesh.tint(material);
                VertexConsumer out = b.getBuffer(RenderType.entityTranslucentEmissive((ResourceLocation)MetalMesh.TEXTURES[material]));
                for (Cube cube : batch.getValue()) {
                    float[] f = cube.from;
                    float[] s = cube.size;
                    MetalMesh.box(p.last().pose(), p.last().normal(), out, 0xF000F0, f[0], f[1], f[2], s[0], s[1], s[2], tint[0] * 0.6f, tint[1] * 0.92f, tint[2], alpha);
                }
            }
            p.popPose();
        }
        float y = time * 0.027f % 2.75f;
        PrismaticFx.line(p, b, new Vec3(-0.72, (double)y, -0.36), new Vec3(0.72, (double)y, -0.36), 0.008f, 4, 0.5f * alpha);
    }

    private void icon(PoseStack p, MultiBufferSource b, int kind, float time, boolean focused) {
        int tint = kind == 1 ? 4 : (kind == 2 ? 0 : 1);
        float[] c = PrismaticFx.color(tint);
        PrismaticFx.square(p, b, 0.57f, 0.012f, tint, focused ? 0.65f : 0.18f);
        VertexConsumer out = b.getBuffer(RenderType.entityTranslucentEmissive((ResourceLocation)MetalMesh.TEXTURES[12]));
        String[] glyph = ICONS[kind - 1];
        for (int row = 0; row < glyph.length; ++row) {
            for (int col = 0; col < glyph[row].length(); ++col) {
                if (glyph[row].charAt(col) != '#') continue;
                float brightness = 0.8f + 0.2f * Mth.sin((float)(time * 0.12f + (float)row * 0.5f));
                MetalMesh.box(p.last().pose(), p.last().normal(), out, 0xF000F0, (float)(col - 7) * 0.065f, (float)(5 - row) * 0.065f, -0.03f, 0.065f, 0.065f, 0.06f, c[0] * brightness, c[1] * brightness, c[2] * brightness, focused ? 1.0f : 0.9f);
            }
        }
        for (int i = 0; i < 3; ++i) {
            float x = (float)(i - 1) * 0.22f;
            float y = -0.47f - (time * 0.008f + (float)i * 0.11f) % 0.2f;
            PrismaticFx.line(p, b, new Vec3((double)x, (double)y, 0.0), new Vec3((double)x, (double)y - 0.035, 0.0), 0.012f, tint, 0.45f);
        }
    }

    private void label(PoseStack p, MultiBufferSource b, Component text, int color, float scale) {
        p.mulPose(this.entityRenderDispatcher.cameraOrientation());
        this.text(p, b, text, color, scale);
    }

    private void text(PoseStack p, MultiBufferSource b, Component text, int color, float scale) {
        p.pushPose();
        p.scale(-scale, -scale, scale);
        this.getFont().drawInBatch(text, (float)(-this.getFont().width((FormattedText)text)) / 2.0f, 0.0f, color, false, p.last().pose(), b, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        p.popPose();
    }

    public boolean shouldRender(HologramEntity e, Frustum frustum, double x, double y, double z) {
        return e.shouldRenderAtSqrDistance(e.distanceToSqr(x, y, z)) && frustum.isVisible(e.getBoundingBox().inflate(0.4, e.kind() == 0 ? 8.0 : 1.0, 0.4));
    }

    private record Cube(float[] from, float[] size) {
    }

    private record Bone(String name, float[] origin, Map<Integer, List<Cube>> materials) {
    }
}

