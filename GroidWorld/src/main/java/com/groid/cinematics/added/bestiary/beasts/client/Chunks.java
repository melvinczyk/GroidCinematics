/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.Glow;
import com.groid.cinematics.added.bestiary.beasts.client.MeteorRenderer;
import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class Chunks {
    private static final String[] TEX = new String[]{"packed_ice", "snow", "blue_ice", "sand", "sandstone", "magma", "basalt_side", "red_sand", "dirt", "prismarine", "black_concrete", "obsidian", "ice", "gravel", "smooth_sandstone", "blackstone"};
    private static final ResourceLocation[] LOC = new ResourceLocation[TEX.length];
    public static final int ICE = 0;
    public static final int SNOW = 1;
    public static final int BLUE_ICE = 2;
    public static final int SAND = 3;
    public static final int SANDSTONE = 4;
    public static final int MAGMA = 5;
    public static final int BASALT = 6;
    public static final int RED_SAND = 7;
    public static final int DIRT = 8;
    public static final int PRISMARINE = 9;
    public static final int INK = 10;
    public static final int OBSIDIAN = 11;
    public static final int CLEAR_ICE = 12;
    public static final int GRAVEL = 13;
    public static final int SMOOTH_SANDSTONE = 14;
    public static final int BLACKSTONE = 15;
    private static final List<Lump> LUMPS;

    private Chunks() {
    }

    public static void add(double x, double y, double z, double vx, double vy, double vz, float size, int kind) {
        if (LUMPS.size() > 1500) {
            return;
        }
        RandomSource r = RandomSource.create();
        Lump l = new Lump();
        l.x = l.px = x;
        l.y = l.py = y;
        l.z = l.pz = z;
        l.vx = vx;
        l.vy = vy;
        l.vz = vz;
        l.size = size;
        l.kind = Math.floorMod(kind, TEX.length);
        l.spin = (r.nextFloat() - 0.5f) * 36.0f;
        l.rx = r.nextFloat() * 360.0f;
        l.ry = r.nextFloat() * 360.0f;
        l.life = 18 + r.nextInt(16);
        l.grow = l.kind == 1 ? 1.03f : 1.0f;
        l.glow = l.kind == 5;
        boolean bl = l.shard = (l.kind == 0 || l.kind == 2 || l.kind == 12) && r.nextInt(4) != 0;
        if (l.shard) {
            l.sx = 0.45f + r.nextFloat() * 0.3f;
            l.sy = 0.4f + r.nextFloat() * 0.3f;
            l.sz = 1.6f + r.nextFloat() * 1.4f;
        } else {
            l.sx = 0.7f + r.nextFloat() * 0.6f;
            l.sy = 0.6f + r.nextFloat() * 0.6f;
            l.sz = 0.7f + r.nextFloat() * 0.6f;
        }
        l.tint = 0.82f + r.nextFloat() * 0.18f;
        l.roll = r.nextFloat() * 360.0f;
        LUMPS.add(l);
    }

    public static void breathe(ClientLevel level, Vec3 maw, Vec3 dir, int n, float speed) {
        RandomSource r = level.getRandom();
        for (int i = 0; i < n; ++i) {
            Vec3 v = dir.add(r.nextGaussian() * 0.11, r.nextGaussian() * 0.07, r.nextGaussian() * 0.11).normalize().scale((0.75 + r.nextDouble() * 0.4) * (double)speed);
            int kind = r.nextInt(5) < 2 ? 1 : (r.nextInt(6) == 0 ? 2 : 0);
            Chunks.add(maw.x, maw.y, maw.z, v.x, v.y, v.z, 0.1f + r.nextFloat() * 0.12f, kind);
            if (r.nextInt(3) != 0) continue;
            level.addParticle((ParticleOptions)ParticleTypes.SNOWFLAKE, maw.x, maw.y, maw.z, v.x * 0.6, v.y * 0.6, v.z * 0.6);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            LUMPS.clear();
            return;
        }
        if (Minecraft.getInstance().isPaused() || LUMPS.isEmpty()) {
            return;
        }
        LUMPS.removeIf(l -> {
            l.px = l.x;
            l.py = l.y;
            l.pz = l.z;
            l.age += 1.0f;
            if (!l.down) {
                l.size *= l.grow;
            } else if (l.age > l.life - 8.0f) {
                l.size *= 0.86f;
            }
            l.vy -= 0.045;
            double nx = l.x + l.vx;
            double ny = l.y + l.vy;
            double nz = l.z + l.vz;
            BlockPos below = BlockPos.containing((double)nx, (double)(ny - (double)l.size), (double)nz);
            if (!level.getBlockState(below).getCollisionShape((BlockGetter)level, below).isEmpty() && l.vy < 0.0) {
                if (!l.down && level.getRandom().nextInt(3) == 0) {
                    level.addParticle((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(below)), nx, ny, nz, 0.0, 0.05, 0.0);
                }
                l.down = true;
                ny = (float)(below.getY() + 1) + l.size;
                l.vy = -l.vy * 0.25;
                if (Math.abs(l.vy) < 0.05) {
                    l.vy = 0.0;
                }
                l.vx *= 0.6;
                l.vz *= 0.6;
                l.spin *= 0.6f;
            } else {
                l.vx *= 0.97;
                l.vz *= 0.97;
            }
            l.x = nx;
            l.y = ny;
            l.z = nz;
            l.rx += l.spin;
            l.ry += l.spin * 0.6f;
            return l.age > l.life || l.size < 0.02f;
        });
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LUMPS.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = e.getCamera().getPosition();
        PoseStack pose = new PoseStack();
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        for (Lump l : LUMPS) {
            double z;
            double y;
            double x = Mth.lerp((double)pt, (double)l.px, (double)l.x);
            if ((x - cam.x) * (x - cam.x) + ((y = Mth.lerp((double)pt, (double)l.py, (double)l.y)) - cam.y) * (y - cam.y) + ((z = Mth.lerp((double)pt, (double)l.pz, (double)l.z)) - cam.z) * (z - cam.z) > 9216.0) continue;
            pose.pushPose();
            pose.translate(x - cam.x, y - cam.y, z - cam.z);
            if (l.shard && !l.down) {
                double vh = Math.sqrt(l.vx * l.vx + l.vz * l.vz);
                l.ry = (float)Math.toDegrees(Math.atan2(l.vx, l.vz));
                l.rx = (float)(-Math.toDegrees(Math.atan2(l.vy, vh)));
                pose.mulPose(Axis.YP.rotationDegrees(l.ry));
                pose.mulPose(Axis.XP.rotationDegrees(l.rx));
                pose.mulPose(Axis.ZP.rotationDegrees(l.roll + l.spin * (l.age + pt)));
            } else {
                pose.mulPose(Axis.YP.rotationDegrees(l.ry + (l.shard ? 0.0f : l.spin * pt * 0.6f)));
                pose.mulPose(Axis.XP.rotationDegrees(l.shard ? 0.0f : l.rx + l.spin * pt));
            }
            pose.scale(l.sx, l.sy, l.sz);
            float fade = Mth.clamp((float)((l.life - l.age) / 4.0f), (float)0.0f, (float)1.0f);
            int light = l.glow ? 0xF000F0 : LevelRenderer.getLightColor((BlockAndTintGetter)level, (BlockPos)BlockPos.containing((double)x, (double)y, (double)z));
            int c = (int)(255.0f * l.tint);
            int a = (int)(255.0f * fade * (l.kind == 12 ? 0.75f : 1.0f));
            MeteorRenderer.cube(buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)LOC[l.kind])), pose, l.size, 1.0f, light, a << 24 | c << 16 | c << 8 | Math.min(255, c + 20));
            pose.popPose();
        }
        buf.endBatch();
    }

    static {
        for (int i = 0; i < TEX.length; ++i) {
            Chunks.LOC[i] = new ResourceLocation("textures/block/" + TEX[i] + ".png");
        }
        LUMPS = new ArrayList<Lump>();
    }

    private static final class Lump {
        double x;
        double y;
        double z;
        double px;
        double py;
        double pz;
        double vx;
        double vy;
        double vz;
        float size;
        float spin;
        float rx;
        float ry;
        float age;
        float life;
        float grow;
        float sx;
        float sy;
        float sz;
        float tint;
        float roll;
        int kind;
        boolean down;
        boolean glow;
        boolean shard;

        private Lump() {
        }
    }

    public record Provider() implements ParticleProvider<Glow>
    {
        public Particle createParticle(Glow o, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            Chunks.add(x, y, z, vx, vy, vz, Math.max(0.04f, o.size() * 0.1f), o.colour());
            return null;
        }
    }
}

