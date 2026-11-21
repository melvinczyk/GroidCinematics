/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.bestiary.beasts.Telegraph;
import com.groid.cinematics.added.bestiary.beasts.client.Shake;
import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class Telegraphs {
    private static final int CIRCLE = 0;
    private static final int RING = 1;
    private static final int LINE = 2;
    private static final int CONE = 3;
    private static final int MAX_CELLS = 3000;
    private static final List<Active> ACTIVE = new ArrayList<Active>();
    private static final Map<Active, double[]> ORIGINS = new IdentityHashMap<Active, double[]>();

    private Telegraphs() {
    }

    public static void add(Telegraph t) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (t.shape() == -2) {
            Shake.add(t.x(), t.y(), t.z(), t.a(), t.b(), t.ticks());
            return;
        }
        if (t.shape() < 0) {
            ACTIVE.removeIf(a -> {
                boolean gone;
                boolean bl = gone = (a.cx - t.x()) * (a.cx - t.x()) + (a.cz - t.z()) * (a.cz - t.z()) <= (double)(t.a() * t.a());
                if (gone) {
                    ORIGINS.remove(a);
                }
                return gone;
            });
            return;
        }
        float reach = switch (t.shape()) {
            case 1 -> t.b();
            case 2 -> t.a();
            default -> t.a();
        };
        double yaw = Math.toRadians(t.yaw());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        float CELL = reach <= 6.0f ? 0.25f : 0.5f;
        int span = (int)Math.ceil((reach + 1.0f) / CELL);
        float[] out = new float[Math.min(3000, (2 * span + 1) * (2 * span + 1)) * 5];
        int n = 0;
        for (int i = -span; i <= span && n < 3000; ++i) {
            for (int j = -span; j <= span && n < 3000; ++j) {
                double dx = ((double)i + 0.5) * (double)CELL;
                double dz = ((double)j + 0.5) * (double)CELL;
                float along = Telegraphs.along(t, dx, dz, fx, fz);
                if (along < 0.0f) continue;
                boolean rim = Telegraphs.along(t, dx + (double)CELL, dz, fx, fz) < 0.0f || Telegraphs.along(t, dx - (double)CELL, dz, fx, fz) < 0.0f || Telegraphs.along(t, dx, dz + (double)CELL, fx, fz) < 0.0f || Telegraphs.along(t, dx, dz - (double)CELL, fx, fz) < 0.0f;
                double x = t.x() + dx;
                double z = t.z() + dz;
                float h = Telegraphs.ground(level, x, t.y(), z);
                if (Float.isNaN(h)) continue;
                int k = n * 5;
                out[k] = (float)dx;
                out[k + 1] = (float)dz;
                out[k + 2] = h;
                out[k + 3] = along;
                out[k + 4] = rim ? 1.0f : 0.0f;
                ++n;
            }
        }
        if (n == 0) {
            return;
        }
        float[] cells = new float[n * 5];
        System.arraycopy(out, 0, cells, 0, n * 5);
        for (int k = 0; k < n; ++k) {
            int n2 = k * 5;
            cells[n2] = cells[n2] + (float)(t.x() - Math.floor(t.x()));
            int n3 = k * 5 + 1;
            cells[n3] = cells[n3] + (float)(t.z() - Math.floor(t.z()));
        }
        Active a2 = new Active(level.getGameTime(), Math.max(1, t.ticks()), t.colour(), cells, n, CELL, t.x(), t.z());
        ORIGINS.put(a2, new double[]{Math.floor(t.x()), Math.floor(t.z())});
        ACTIVE.add(a2);
    }

    private static float along(Telegraph t, double dx, double dz, double fx, double fz) {
        switch (t.shape()) {
            case 0: {
                double d = Math.sqrt(dx * dx + dz * dz);
                return d <= (double)t.a() ? (float)(d / (double)t.a()) : -1.0f;
            }
            case 1: {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d < (double)t.a() || d > (double)t.b()) {
                    return -1.0f;
                }
                return (float)((d - (double)t.a()) / Math.max(0.01, (double)(t.b() - t.a())));
            }
            case 2: {
                double f = dx * fx + dz * fz;
                double s = Math.abs(dx * fz - dz * fx);
                if (f < 0.0 || f > (double)t.a() || s > (double)(t.b() / 2.0f)) {
                    return -1.0f;
                }
                return (float)(f / (double)t.a());
            }
            case 3: {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > (double)t.a() || d < 0.3) {
                    return -1.0f;
                }
                double cos = (dx * fx + dz * fz) / d;
                return cos >= Math.cos(t.b()) ? (float)(d / (double)t.a()) : -1.0f;
            }
        }
        return -1.0f;
    }

    private static float ground(ClientLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int bx = Mth.floor((double)x);
        int bz = Mth.floor((double)z);
        double lx = x - (double)bx;
        double lz = z - (double)bz;
        for (int yy = Mth.floor((double)y) + 2; yy >= Mth.floor((double)y) - 5; --yy) {
            p.set(bx, yy, bz);
            BlockState s = level.getBlockState((BlockPos)p);
            VoxelShape shape = s.getCollisionShape((BlockGetter)level, (BlockPos)p);
            if (shape.isEmpty()) continue;
            double top = -1.0;
            for (AABB box : shape.toAabbs()) {
                if (!(lx >= box.minX) || !(lx <= box.maxX) || !(lz >= box.minZ) || !(lz <= box.maxZ)) continue;
                top = Math.max(top, box.maxY);
            }
            if (top < 0.0) continue;
            return (float)((double)yy + top + 0.03);
        }
        return Float.NaN;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            ACTIVE.clear();
            ORIGINS.clear();
            return;
        }
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = (float)level.getGameTime() + partial;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack pose = new PoseStack();
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        Iterator<Active> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Active a = it.next();
            float half = a.cell / 2.0f;
            float p = (float)((now - (double)a.start) / (double)a.ticks);
            if (p > 1.25f) {
                ORIGINS.remove(a);
                it.remove();
                continue;
            }
            double[] o = ORIGINS.get(a);
            float ox = (float)(o[0] - cam.x);
            float oz = (float)(o[1] - cam.z);
            float oy = (float)(-cam.y);
            float fade = p > 1.0f ? 1.0f - (p - 1.0f) / 0.25f : Math.min(1.0f, p * 6.0f);
            float flash = p > 1.0f ? 1.0f : 0.0f;
            float[] c = a.cells;
            for (int k = 0; k < a.n; ++k) {
                boolean rim;
                int i = k * 5;
                boolean filled = c[i + 3] <= p;
                boolean bl = rim = c[i + 4] > 0.0f;
                float alpha = (rim ? 0.8f : (filled ? 0.42f : 0.13f)) * fade;
                if (!rim && filled && p - c[i + 3] < 0.08f) {
                    alpha = Math.min(1.0f, alpha + 0.25f * fade);
                }
                float r = Mth.lerp((float)flash, (float)a.r, (float)1.0f);
                float g = Mth.lerp((float)flash, (float)a.g, (float)1.0f);
                float b = Mth.lerp((float)flash, (float)a.b, (float)1.0f);
                float x = ox + c[i];
                float z = oz + c[i + 1];
                float y = oy + c[i + 2];
                Vtx.of(vc).addVertex(m, x - half, y, z - half).setColor(r, g, b, alpha).end();
                Vtx.of(vc).addVertex(m, x - half, y, z + half).setColor(r, g, b, alpha).end();
                Vtx.of(vc).addVertex(m, x + half, y, z + half).setColor(r, g, b, alpha).end();
                Vtx.of(vc).addVertex(m, x + half, y, z - half).setColor(r, g, b, alpha).end();
            }
        }
        buf.endBatch(RenderType.debugQuads());
    }

    private static final class Active {
        final long start;
        final int ticks;
        final float r;
        final float g;
        final float b;
        final float[] cells;
        final int n;
        final float cell;
        final double cx;
        final double cz;

        Active(long start, int ticks, int colour, float[] cells, int n, float cell, double cx, double cz) {
            this.cell = cell;
            this.cx = cx;
            this.cz = cz;
            this.start = start;
            this.ticks = ticks;
            this.r = (float)(colour >> 16 & 0xFF) / 255.0f;
            this.g = (float)(colour >> 8 & 0xFF) / 255.0f;
            this.b = (float)(colour & 0xFF) / 255.0f;
            this.cells = cells;
            this.n = n;
        }
    }
}

