/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleEngine
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.IceColossus;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.Blend;
import com.groid.cinematics.added.bestiary.beasts.client.Chunks;
import com.groid.cinematics.added.bestiary.beasts.client.Fall;
import com.groid.cinematics.added.bestiary.beasts.client.Keyframes;
import com.groid.cinematics.added.bestiary.beasts.client.WoundMarks;
import com.groid.cinematics.added.bestiary.beasts.client.Wounds;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.lang.invoke.StringConcatFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IceColossusRenderer
extends MobRenderer<IceColossus, BeastModel<IceColossus>> {
    private static final String NAME = "ice_colossus";
    private static final int TAIL = 5;
    private static final int CRYS = 6;
    private static final String[] LEGS = new String[]{"legHL", "legFL", "legHR", "legFR"};
    private static final float[] PHASE = new float[]{0.0f, 0.25f, 0.5f, 0.75f};
    private static final Map<Integer, float[]> REACH = new HashMap<Integer, float[]>();
    private long fxTick = -1L;
    private final List<double[]> motes = new ArrayList<double[]>();
    private long growTick = -1L;
    private final float[] grown = new float[6];
    private static float W = 1.0f;
    static final Keyframes STOMP_L = IceColossusRenderer.stomp("legFL");
    static final Keyframes STOMP_R = IceColossusRenderer.stomp("legFR");
    static final Keyframes SWEEP = Keyframes.clip().key(0.0f, new Object[0]).key(15.0f, "body", 0, -24, 0, "tail*", 0, -55, 0, "neck", 0, 22, 0, "head", 0, 18, 0, "legFR0", -12, 0, 0).key(20.0f, "body", 0, -28, 0, "tail*", 0, -66, 0, "neck", 0, 26, 0, "head", 0, 20, 0, "legFR0", -14, 0, 0).strike(22.0f, "body", 0, 30, 0, "tail*", 0, 125, 0, "club", 0, 30, 0, "neck", 0, -22, 0, "head", 0, -14, 0, "legFL0", -10, 0, 0).key(30.0f, "body", 0, 34, 0, "tail*", 0, 135, 0, "club", 0, 34, 0, "neck", 0, -24, 0, "head", 0, -16, 0).settle(46.0f, new Object[0]);
    static final Keyframes BREATH = Keyframes.clip().key(0.0f, new Object[0]).key(20.0f, "neck", -26, 0, 0, "head", -22, 0, 0, "jaw", 8, 0, 0, "body", -7, 0, 0, "@body", 0, -2, 2).key(26.0f, "neck", -30, 0, 0, "head", -25, 0, 0, "jaw", 10, 0, 0, "body", -8, 0, 0, "@body", 0, -2, 2).strike(28.0f, "neck", 2, 0, 0, "head", -6, 0, 0, "jaw", 46, 0, 0, "body", 1, 0, 0).key(104.0f, "neck", 2, 0, 0, "head", -6, 0, 0, "jaw", 46, 0, 0, "body", 1, 0, 0).settle(120.0f, new Object[0]);
    static final Keyframes REAR = Keyframes.clip().key(0.0f, new Object[0]).key(22.0f, "body", -36, 0, 0, "@body", 0, -3, 0, "legHL0", 36, 0, 0, "legHR0", 36, 0, 0, "legFL0", -46, 0, 0, "legFR0", -46, 0, 0, "legFL1", 64, 0, 0, "legFR1", 64, 0, 0, "neck", -12, 0, 0, "head", -18, 0, 0, "jaw", 40, 0, 0, "tail*", 20, 0, 0).key(28.0f, "body", -40, 0, 0, "@body", 0, -4, 0, "legHL0", 40, 0, 0, "legHR0", 40, 0, 0, "legFL0", -50, 0, 0, "legFR0", -50, 0, 0, "legFL1", 70, 0, 0, "legFR1", 70, 0, 0, "neck", -14, 0, 0, "head", -20, 0, 0, "jaw", 44, 0, 0, "tail*", 22, 0, 0).strike(30.0f, "body", 7, 0, 0, "@body", 0, 3, 0, "legHL0", -7, 0, 0, "legHR0", -7, 0, 0, "legFL0", 10, 0, 0, "legFR0", 10, 0, 0, "neck", 22, 0, 0, "head", 14, 0, 0, "jaw", 16, 0, 0).key(44.0f, "body", 6, 0, 0, "@body", 0, 3, 0, "legHL0", -6, 0, 0, "legHR0", -6, 0, 0, "legFL0", 9, 0, 0, "legFR0", 9, 0, 0, "neck", 20, 0, 0, "head", 12, 0, 0).settle(72.0f, new Object[0]);
    static final Keyframes VOLLEY = Keyframes.clip().key(0.0f, new Object[0]).key(15.0f, "body", 7, 0, 0, "@body", 0, 3, 0, "neck", 18, 0, 0, "head", 10, 0, 0, "legFL0", -8, 0, 0, "legFR0", -8, 0, 0, "tail*", -10, 0, 0).key(20.0f, "body", 8, 0, 0, "@body", 0, 4, 0, "neck", 20, 0, 0, "head", 12, 0, 0, "legFL0", -9, 0, 0, "legFR0", -9, 0, 0, "tail*", -12, 0, 0).strike(22.0f, "body", -13, 0, 0, "@body", 0, -3, 0, "neck", -22, 0, 0, "head", -16, 0, 0, "jaw", 36, 0, 0, "tail*", 14, 0, 0).key(32.0f, "body", -11, 0, 0, "@body", 0, -2, 0, "neck", -20, 0, 0, "head", -14, 0, 0, "jaw", 30, 0, 0, "tail*", 12, 0, 0).settle(66.0f, new Object[0]);
    static final Keyframes CHARGE = Keyframes.clip().key(0.0f, new Object[0]).key(5.0f, "legFL0", -38, 0, 0, "legFL1", 46, 0, 0, "neck", 14, 0, 0, "head", 12, 0, 0).strike(9.0f, "legFL0", 18, 0, 0, "legFL1", 0, 0, 0, "neck", 18, 0, 0, "head", 14, 0, 0).key(15.0f, "legFL0", -38, 0, 0, "legFL1", 46, 0, 0, "neck", 20, 0, 0, "head", 16, 0, 0).strike(19.0f, "legFL0", 18, 0, 0, "legFL1", 0, 0, 0, "neck", 22, 0, 0, "head", 18, 0, 0).key(30.0f, "body", 6, 0, 0, "@body", 0, 2, 0, "neck", 30, 0, 0, "head", 22, 0, 0, "tail*", -8, 0, 0).key(86.0f, "body", 6, 0, 0, "@body", 0, 2, 0, "neck", 30, 0, 0, "head", 22, 0, 0, "tail*", -8, 0, 0);
    static final Keyframes ROAR = Keyframes.clip().key(0.0f, new Object[0]).key(12.0f, "neck", -30, 0, 0, "head", -34, 0, 0, "jaw", 56, 0, 0, "body", -12, 0, 0, "@body", 0, -2, 0, "legFL0", -6, 0, 0, "legFR0", -6, 0, 0).key(36.0f, "neck", -32, 0, 0, "head", -36, 0, 0, "jaw", 58, 0, 0, "body", -13, 0, 0, "@body", 0, -2, 0, "legFL0", -7, 0, 0, "legFR0", -7, 0, 0).settle(50.0f, new Object[0]);
    static final Keyframes AVALANCHE = Keyframes.clip().key(0.0f, new Object[0]).key(26.0f, "body", -30, 0, 0, "@body", 0, -3, 0, "legHL0", 30, 0, 0, "legHR0", 30, 0, 0, "legFL0", -40, 0, 0, "legFR0", -40, 0, 0, "legFL1", 55, 0, 0, "legFR1", 55, 0, 0, "neck", -30, 0, 0, "head", -40, 0, 0, "jaw", 58, 0, 0).key(34.0f, "body", -33, 0, 0, "@body", 0, -3, 0, "legHL0", 33, 0, 0, "legHR0", 33, 0, 0, "legFL0", -44, 0, 0, "legFR0", -44, 0, 0, "legFL1", 60, 0, 0, "legFR1", 60, 0, 0, "neck", -32, 0, 0, "head", -42, 0, 0, "jaw", 60, 0, 0).strike(38.0f, "body", 6, 0, 0, "@body", 0, 3, 0, "legHL0", -6, 0, 0, "legHR0", -6, 0, 0, "neck", 10, 0, 0, "head", 6, 0, 0, "jaw", 20, 0, 0).settle(70.0f, new Object[0]);
    static final Keyframes CLUB = Keyframes.clip().key(0.0f, new Object[0]).key(18.0f, "body", 12, 0, 0, "@body", 0, 2, 0, "neck", 20, 0, 0, "head", 14, 0, 0, "legHL0", -10, 0, 0, "legHR0", -10, 0, 0, "tail0", -34, 0, 0, "tail1", -26, 0, 0, "tail2", -18, 0, 0, "tail3", -10, 0, 0, "tail4", 6, 0, 0, "club", 12, 0, 0).key(26.0f, "body", 14, 0, 0, "@body", 0, 2, 0, "neck", 22, 0, 0, "head", 16, 0, 0, "legHL0", -12, 0, 0, "legHR0", -12, 0, 0, "tail0", -40, 0, 0, "tail1", -32, 0, 0, "tail2", -22, 0, 0, "tail3", -12, 0, 0, "tail4", 8, 0, 0, "club", 16, 0, 0).strike(32.0f, "body", 2, 0, 0, "neck", 4, 0, 0, "head", 2, 0, 0, "tail0", 14, 0, 0, "tail1", 14, 0, 0, "tail2", 12, 0, 0, "tail3", 10, 0, 0, "tail4", 10, 0, 0, "club", -8, 0, 0).key(40.0f, "body", 2, 0, 0, "tail0", 12, 0, 0, "tail1", 12, 0, 0, "tail2", 10, 0, 0, "tail3", 8, 0, 0, "tail4", 8, 0, 0).settle(58.0f, new Object[0]);
    static final Keyframes GLAZE = Keyframes.clip().key(0.0f, new Object[0]).key(18.0f, "body", -22, 0, 0, "@body", 0, -2, 0, "legHL0", 22, 0, 0, "legHR0", 22, 0, 0, "legFL0", -36, 0, 0, "legFR0", -36, 0, 0, "legFL1", 50, 0, 0, "legFR1", 50, 0, 0, "neck", -24, 0, 0, "head", -20, 0, 0, "jaw", 30, 0, 0, "tail*", 10, 0, 0).key(22.0f, "body", -25, 0, 0, "@body", 0, -2, 0, "legHL0", 25, 0, 0, "legHR0", 25, 0, 0, "legFL0", -40, 0, 0, "legFR0", -40, 0, 0, "legFL1", 54, 0, 0, "legFR1", 54, 0, 0, "neck", -26, 0, 0, "head", -22, 0, 0, "jaw", 34, 0, 0, "tail*", 12, 0, 0).strike(26.0f, "body", 6, 0, 0, "@body", 0, 3, 0, "legHL0", -6, 0, 0, "legHR0", -6, 0, 0, "legFL0", 8, 0, 0, "legFR0", 8, 0, 0, "neck", 16, 0, 0, "head", 10, 0, 0, "jaw", 12, 0, 0).key(38.0f, "body", 5, 0, 0, "@body", 0, 2, 0, "neck", 14, 0, 0, "head", 8, 0, 0).settle(52.0f, new Object[0]);
    private static final int[] BREAK = new int[]{5, 0, 3, 1};
    private static final float[] AT = new float[]{0.8f, 0.6f, 0.4f, 0.2f};
    private static final Map<Integer, float[]> SPRING = new HashMap<Integer, float[]>();
    private static final Map<Integer, float[]> MOODS = new HashMap<Integer, float[]>();
    private static final ResourceLocation WARD = new ResourceLocation("bestiary", "textures/entity/beast/ward_skin.png");
    private static final ResourceLocation CRACKS = new ResourceLocation("bestiary", "textures/entity/beast/ice_colossus_cracks.png");

    public IceColossusRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel<IceColossus>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, IceColossusRenderer::pose), 3.6f);
        ((BeastModel)this.model).follow = 0.55f;
        ((BeastModel)this.model).lag("neck", 0.4f, 0.0f).lag("head", 0.3f, 0.0f).lag("jaw", 0.6f, 0.0f).lag("tail", 0.4f, 0.05f).lag("club", 0.18f, 0.0f).lag("crys", 0.5f, 0.0f);
        this.addLayer(new Wounds(this, NAME));
        this.addLayer(new WoundMarks(this, NAME));
        if (BeastModel.glows(NAME)) {
            this.addLayer(new Glow((RenderLayerParent<IceColossus, BeastModel<IceColossus>>)this));
        }
        this.addLayer(new Shell((RenderLayerParent<IceColossus, BeastModel<IceColossus>>)this));
        ((BeastModel<IceColossus>)this.model).settle = IceColossusRenderer::plant;
    }

    static void plant(BeastModel<?> m, IceColossus e, float age, float pt) {
        float[] r;
        if (!m.has("body") || e.deathTime > 0 || e.asleep()) {
            return;
        }
        if (!(e.hunting() || e.state() != 0 || e.mood() != 1 && e.mood() != 2)) {
            return;
        }
        if (!e.hunting() && e.state() == 0 && e.walkAnimation.speed() < 0.05f && (r = MOODS.get(e.getId())) != null && (int)r[1] == 1 && age - r[2] < 40.0f) {
            return;
        }
        float lowest = -1.0E9f;
        for (String leg : new String[]{"legHL1", "legHR1"}) {
            List<ModelPart> chain = m.chain(leg);
            if (chain.isEmpty()) {
                return;
            }
            float rest = 0.0f;
            for (ModelPart p : chain) {
                rest += p.getInitialPose().y;
            }
            lowest = Math.max(lowest, m.modelPoint(chain, 0.0f, 24.0f - rest, 0.0f).y());
        }
        float gap = Mth.clamp((float)(24.0f - lowest), (float)-10.0f, (float)10.0f);
        if (Math.abs(gap) > 0.05f) {
            m.bone((String)"body").y += gap;
        }
        IceColossusRenderer.reach(m, e, pt);
    }

    private static void reach(BeastModel<?> m, IceColossus e, float pt) {
        float[] r = REACH.computeIfAbsent(e.getId(), k -> new float[6]);
        if (REACH.size() > 64) {
            REACH.keySet().removeIf(id -> e.level().getEntity(id.intValue()) == null);
        }
        float[] want = new float[4];
        if (e.onGround() && e.isAlive()) {
            int i;
            Vec3 pos = e.getPosition(pt);
            float yaw = Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot);
            float perBlock = 16.0f;
            float[] gapBlocks = new float[4];
            float min = Float.MAX_VALUE;
            for (i = 0; i < 4; ++i) {
                List<ModelPart> chain = m.chain(LEGS[i] + "1");
                if (chain.isEmpty()) {
                    return;
                }
                float rest = 0.0f;
                for (ModelPart p : chain) {
                    rest += p.getInitialPose().y;
                }
                Vec3 foot = BeastModel.toWorld(m.modelPoint(chain, 0.0f, 24.0f - rest, 0.0f), pos, yaw);
                Vec3 lower = BeastModel.toWorld(m.modelPoint(chain, 0.0f, 40.0f - rest, 0.0f), pos, yaw);
                if (foot.y - lower.y > 0.001) {
                    perBlock = (float)(16.0 / (foot.y - lower.y));
                }
                gapBlocks[i] = (float)Mth.clamp((double)(pos.y - IceColossusRenderer.ground(e.level(), foot.x, foot.z, pos.y)), (double)-1.0, (double)1.5);
                min = Math.min(min, gapBlocks[i]);
            }
            min = Math.max(0.0f, min);
            for (i = 0; i < 4; ++i) {
                want[i] = Mth.clamp((float)(gapBlocks[i] - min), (float)-0.6f, (float)1.2f) * perBlock;
            }
            m.bone((String)"body").y += min * perBlock;
        }
        float front = 0.0f;
        float hind = 0.0f;
        float left = 0.0f;
        float right = 0.0f;
        for (int i = 0; i < 4; ++i) {
            boolean l;
            boolean f = LEGS[i].charAt(3) == 'F';
            boolean bl = l = LEGS[i].charAt(4) == 'L';
            if (f) {
                front += want[i] / 2.0f;
            } else {
                hind += want[i] / 2.0f;
            }
            if (l) {
                left += want[i] / 2.0f;
                continue;
            }
            right += want[i] / 2.0f;
        }
        float pitchWant = (float)Math.asin(Mth.clamp((float)((front - hind) / 59.0f), (float)-0.3f, (float)0.3f));
        float rollWant = (float)Math.asin(Mth.clamp((float)((left - right) / 40.0f), (float)-0.2f, (float)0.2f));
        r[4] = r[4] + (pitchWant - r[4]) * 0.15f;
        r[5] = r[5] + (rollWant - r[5]) * 0.15f;
        if ((double)Math.abs(r[4]) > 0.001 || (double)Math.abs(r[5]) > 0.001) {
            m.bone((String)"body").xRot += r[4];
            m.bone((String)"body").zRot += r[5];
        }
        for (int i = 0; i < 4; ++i) {
            boolean f = LEGS[i].charAt(3) == 'F';
            boolean l = LEGS[i].charAt(4) == 'L';
            float tilt = (f ? 66.0f : 7.2f) * Mth.sin((float)r[4]) + (float)(l ? 1 : -1) * (f ? 22.4f : 18.2f) * Mth.sin((float)r[5]);
            int n = i;
            r[n] = r[n] + (want[i] - tilt - r[i]) * 0.15f;
            if (!(Math.abs(r[i]) > 0.05f) || !m.has(LEGS[i] + "0")) continue;
            m.bone(("" + ((String)IceColossusRenderer.LEGS[i]) + "0")).y += r[i];
        }
    }

    private static double ground(Level level, double x, double z, double y) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int by = Mth.floor((double)(y + 1.0)); by >= Mth.floor((double)(y - 2.5)); --by) {
            double top;
            p.set(Mth.floor((double)x), by, Mth.floor((double)z));
            VoxelShape shape = level.getBlockState((BlockPos)p).getCollisionShape((BlockGetter)level, (BlockPos)p);
            if (shape.isEmpty() || !((top = (double)by + shape.max(Direction.Axis.Y)) <= y + 1.0)) continue;
            return top;
        }
        return y - 2.5;
    }

    private void breathFx(IceColossus e, float pt) {
        boolean idle;
        if (!e.isAlive() || e.level().getGameTime() == this.fxTick || !((BeastModel)this.model).has("jaw")) {
            return;
        }
        boolean bl = idle = e.state() != 4;
        if (idle && (e.asleep() || e.tickCount % 45 != 0)) {
            return;
        }
        this.fxTick = e.level().getGameTime();
        float t = e.time(pt);
        List<ModelPart> chain = ((BeastModel)this.model).chain("jaw");
        List<ModelPart> head = ((BeastModel)this.model).chain("head");
        float yaw = Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot);
        Vec3 pos = e.getPosition(pt);
        Vec3 maw = BeastModel.toWorld(((BeastModel)this.model).modelPoint(head, 0.0f, 14.4f, -26.5f), pos, yaw).add(BeastModel.toWorld(((BeastModel)this.model).modelPoint(chain, 0.0f, 6.6f, -27.0f), pos, yaw)).scale(0.5);
        Vec3 back = BeastModel.toWorld(((BeastModel)this.model).modelPoint(head, 0.0f, 14.8f, -14.0f), pos, yaw).add(BeastModel.toWorld(((BeastModel)this.model).modelPoint(chain, 0.0f, 6.2f, -14.0f), pos, yaw)).scale(0.5);
        Vec3 dir = maw.subtract(back).normalize();
        Level lvl = e.level();
        RandomSource rnd = e.getRandom();
        if (idle) {
            for (int k = 0; k < 4; ++k) {
                lvl.addParticle((ParticleOptions)BeastFx.SMOKE.get().of(0xEEF6FF, 0.6f), maw.x, maw.y, maw.z, dir.x * 0.06 + (rnd.nextDouble() - 0.5) * 0.02, -0.01, dir.z * 0.06 + (rnd.nextDouble() - 0.5) * 0.02);
            }
            return;
        }
        if (t < 28.0f) {
            float k = t / 28.0f;
            for (int i = 0; i < 4; ++i) {
                double a = rnd.nextDouble() * Math.PI * 2.0;
                double r = 2.5 + rnd.nextDouble() * 3.5;
                double h = (rnd.nextDouble() - 0.35) * 3.0;
                this.motes.add(new double[]{Math.cos(a) * r, h, Math.sin(a) * r, 0.0, 9 + rnd.nextInt(6)});
            }
            ParticleEngine engine = Minecraft.getInstance().particleEngine;
            this.motes.removeIf(o -> {
                o[3] = o[3] + 1.0;
                double f = 1.0 - Math.pow(o[3] / o[4], 1.6);
                if (f <= 0.04) {
                    return true;
                }
                Particle pt2 = engine.createParticle((ParticleOptions)BeastFx.FROST.get().of(14218495, 0.7f + 0.5f * (float)f), maw.x + o[0] * f, maw.y + o[1] * f, maw.z + o[2] * f, 0.0, 0.0, 0.0);
                if (pt2 != null) {
                    pt2.setLifetime(2);
                }
                return false;
            });
            for (int i = 0; i < 2; ++i) {
                lvl.addParticle((ParticleOptions)BeastFx.SPARK.get().of(0xBFF0FF, 0.6f + 1.4f * k), maw.x + rnd.nextGaussian() * 0.15, maw.y + rnd.nextGaussian() * 0.15, maw.z + rnd.nextGaussian() * 0.15, 0.0, 0.0, 0.0);
            }
        } else if (t < 104.0f) {
            this.motes.clear();
            Chunks.breathe((ClientLevel)lvl, maw, new Vec3(dir.x, 0.0, dir.z).normalize().add(0.0, 0.14, 0.0).normalize(), 3, 1.45f);
        }
    }

    private void regrowFx(IceColossus e, float pt) {
        if (!e.isAlive() || e.level().getGameTime() == this.growTick || !((BeastModel)this.model).has("crys0")) {
            return;
        }
        this.growTick = e.level().getGameTime();
        float since = e.sinceThrown(pt);
        if (since > 250.0f) {
            Arrays.fill(this.grown, 1.0f);
            return;
        }
        float yaw = Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot);
        Vec3 pos = e.getPosition(pt);
        RandomSource rnd = e.getRandom();
        for (int k = 0; k < 6; ++k) {
            List<ModelPart> c;
            float g;
            float f = g = since < 24.0f ? 0.0f : IceColossusRenderer.ease((since - 24.0f - (float)(k * 12)) / 144.0f);
            if (IceColossusRenderer.broken((LivingEntity)e, k)) {
                g = Math.min(g, 0.12f);
            }
            if ((c = ((BeastModel)this.model).chain("crys" + k)).isEmpty()) continue;
            Vec3 at = BeastModel.toWorld(((BeastModel)this.model).modelPoint(c, 0.0f, -6.0f * g, 0.0f), pos, yaw);
            if (g > 0.02f && g < 0.98f && rnd.nextInt(3) == 0) {
                e.level().addParticle((ParticleOptions)BeastFx.SPARK.get().of(0xCFF6FF, 0.5f + g), at.x + rnd.nextGaussian() * 0.3, at.y + rnd.nextDouble() * 0.4, at.z + rnd.nextGaussian() * 0.3, 0.0, 0.03, 0.0);
            }
            if (this.grown[k] < 0.98f && g >= 0.98f) {
                for (int i = 0; i < 10; ++i) {
                    e.level().addParticle((ParticleOptions)BeastFx.SHARD.get().of(15137791, 0.8f), at.x, at.y + 0.6, at.z, rnd.nextGaussian() * 0.12, 0.12 + rnd.nextDouble() * 0.1, rnd.nextGaussian() * 0.12);
                }
                e.level().playLocalSound(at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2.5f, 0.6f + (float)k * 0.08f, false);
            }
            this.grown[k] = g;
        }
    }

    public ResourceLocation getTextureLocation(IceColossus e) {
        return BeastModel.texture(NAME, BeastModel.stage((LivingEntity)e));
    }

    public void render(IceColossus e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((BeastModel)this.model).partialTick = pt;
        super.render(e, yaw, pt, pose, buf, light);
        this.breathFx(e, pt);
        this.regrowFx(e, pt);
    }

    protected float getFlipDegrees(IceColossus e) {
        return 0.0f;
    }

    private static float ease(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private static void rot(BeastModel<?> m, String b, float x, float y, float z) {
        ModelPart p = m.bone(b);
        if (p == null) {
            return;
        }
        p.xRot += x * W;
        p.yRot += y * W;
        p.zRot += z * W;
    }

    private static void move(BeastModel<?> m, String b, float x, float y, float z) {
        ModelPart p = m.bone(b);
        if (p == null) {
            return;
        }
        p.x += x * W;
        p.y += y * W;
        p.z += z * W;
    }

    static void lying(BeastModel<?> m, float w) {
        IceColossusRenderer.move(m, "body", 0.0f, 24.0f * w, 0.0f);
        for (String side : new String[]{"L", "R"}) {
            IceColossusRenderer.rot(m, "legF" + side + "0", -1.25f * w, 0.0f, (side.equals("L") ? -0.25f : 0.25f) * w);
            IceColossusRenderer.rot(m, "legF" + side + "1", 1.9f * w, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "legH" + side + "0", -1.1f * w, 0.0f, (side.equals("L") ? -0.3f : 0.3f) * w);
            IceColossusRenderer.rot(m, "legH" + side + "1", 1.7f * w, 0.0f, 0.0f);
        }
        IceColossusRenderer.rot(m, "neck", 0.35f * w, 0.15f * w, 0.0f);
        IceColossusRenderer.rot(m, "head", 0.15f * w, 0.1f * w, 0.0f);
        for (int k = 0; k < 5; ++k) {
            IceColossusRenderer.rot(m, "tail" + k, 0.04f * w, 0.22f * w, 0.0f);
        }
    }

    static void dead(BeastModel<?> m) {
        if (!m.has("body")) {
            return;
        }
        IceColossusRenderer.lying(m, 1.0f);
        IceColossusRenderer.rot(m, "body", 0.0f, 0.0f, 0.32f);
        IceColossusRenderer.rot(m, "neck", 0.2f, 0.0f, 0.2f);
        IceColossusRenderer.rot(m, "jaw", 0.45f, 0.0f, 0.0f);
    }

    private static Keyframes stomp(String leg) {
        String up = leg + "0";
        String low = leg + "1";
        float lean = leg.endsWith("L") ? -1.0f : 1.0f;
        return Keyframes.clip().key(0.0f, new Object[0]).key(13.0f, up, -72, 0, Float.valueOf(-8.0f * lean), low, 74, 0, 0, "body", -9, 0, Float.valueOf(6.0f * lean), "@body", 0, -3, 0, "neck", -12, 0, 0, "head", -10, 0, 0).key(18.0f, up, -78, 0, Float.valueOf(-9.0f * lean), low, 80, 0, 0, "body", -11, 0, Float.valueOf(7.0f * lean), "@body", 0, -4, 0, "neck", -15, 0, 0, "head", -12, 0, 0).strike(20.0f, up, 8, 0, 0, low, 0, 0, 0, "body", 7, 0, Float.valueOf(-2.0f * lean), "@body", 0, 3, 0, "neck", 18, 0, 0, "head", 14, 0, 0, "jaw", 22, 0, 0).key(27.0f, up, 6, 0, 0, low, 0, 0, 0, "body", 6, 0, Float.valueOf(-2.0f * lean), "@body", 0, 3, 0, "neck", 16, 0, 0, "head", 12, 0, 0, "jaw", 18, 0, 0).settle(42.0f, new Object[0]);
    }

    static boolean broken(LivingEntity e, int crystal) {
        float f = e.getHealth() / e.getMaxHealth();
        for (int i = 0; i < BREAK.length; ++i) {
            if (BREAK[i] != crystal) continue;
            return f < AT[i];
        }
        return false;
    }

    private static float stride(float p) {
        return (p -= (float)Mth.floor((float)p)) < 0.68f ? -1.0f + 2.0f * p / 0.68f : 1.0f - 2.0f * IceColossusRenderer.ease((p - 0.68f) / 0.32f);
    }

    private static float lift(float p) {
        return (p -= (float)Mth.floor((float)p)) < 0.68f ? 0.0f : Mth.sin((float)((p - 0.68f) / 0.32f * (float)Math.PI));
    }

    private static void gait(BeastModel<?> m, float p, float a, float swing, float bend) {
        for (int i = 0; i < 4; ++i) {
            float q = p + PHASE[i];
            float s = IceColossusRenderer.stride(q) * a;
            float l = IceColossusRenderer.lift(q) * a;
            boolean front = LEGS[i].charAt(3) == 'F';
            float frac = q - (float)Mth.floor((float)q);
            float load = frac < 0.68f ? Mth.sin((float)(frac / 0.68f * (float)Math.PI)) * a : 0.0f;
            IceColossusRenderer.rot(m, LEGS[i] + "0", (front ? 0.78f : 1.08f) * swing * s - (front ? 0.24f : 0.14f) * l, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, LEGS[i] + "1", (front ? 1.05f : 0.65f) * bend * l + (front ? 0.12f : 0.05f) * load, 0.0f, 0.0f);
        }
        float c = p * ((float)Math.PI * 2);
        IceColossusRenderer.move(m, "body", 0.0f, a * 1.4f * (0.5f + 0.5f * Mth.cos((float)(c * 2.0f))), 0.0f);
        IceColossusRenderer.rot(m, "body", 0.02f * a * Mth.sin((float)(c * 2.0f + 0.6f)), 0.03f * a * Mth.sin((float)c), 0.045f * a * Mth.sin((float)c));
        IceColossusRenderer.rot(m, "neck", 0.09f * a - 0.035f * a * Mth.cos((float)(c * 2.0f + 0.9f)), -0.05f * a * Mth.sin((float)(c - 0.6f)), 0.0f);
        IceColossusRenderer.rot(m, "head", -0.04f * a * Mth.cos((float)(c * 2.0f + 1.3f)), 0.0f, -0.02f * a * Mth.sin((float)c));
        for (int k = 0; k < 5; ++k) {
            IceColossusRenderer.rot(m, "tail" + k, -0.02f * a + 0.012f * a * Mth.cos((float)(c * 2.0f - (float)k * 0.5f)), (0.04f + 0.012f * (float)k) * a * Mth.sin((float)(c - 1.1f - (float)k * 0.45f)), 0.0f);
        }
    }

    static void pose(BeastModel<?> m, IceColossus e, float age, float pt) {
        float calm;
        float dazed;
        if (!m.has("body")) {
            return;
        }
        float t = e.time(pt);
        int st = e.state();
        float br = Mth.sin((float)(age * 0.06f));
        IceColossusRenderer.move(m, "body", 0.0f, br * 0.5f, 0.0f);
        m.bone((String)"body").xScale = m.bone((String)"body").zScale = 1.0f + 0.01f * br;
        IceColossusRenderer.rot(m, "head", 0.03f * Mth.sin((float)(age * 0.011f)), 0.16f * Mth.sin((float)(age * 0.013f)), 0.03f * Mth.sin((float)(age * 0.009f)));
        IceColossusRenderer.rot(m, "jaw", 0.03f + 0.03f * br, 0.0f, 0.0f);
        for (int k = 0; k < 5; ++k) {
            IceColossusRenderer.rot(m, "tail" + k, 0.0f, 0.03f * Mth.sin((float)(age * 0.035f - (float)k * 0.45f)), 0.0f);
        }
        float look = Mth.clamp((float)Mth.wrapDegrees((float)(Mth.rotLerp((float)pt, (float)e.yHeadRotO, (float)e.yHeadRot) - Mth.rotLerp((float)pt, (float)e.yBodyRotO, (float)e.yBodyRot))), (float)-40.0f, (float)40.0f) * ((float)Math.PI / 180);
        IceColossusRenderer.rot(m, "neck", 0.0f, look * 0.4f, 0.0f);
        IceColossusRenderer.rot(m, "head", 0.0f, look * 0.6f, 0.0f);
        float since = e.sinceThrown(pt);
        for (int k = 0; k < 6; ++k) {
            float grow;
            ModelPart c = m.bone("crys" + k);
            if (c == null) continue;
            float f = grow = since < 24.0f ? 0.0f : IceColossusRenderer.ease((since - 24.0f - (float)(k * 12)) / 144.0f);
            if (IceColossusRenderer.broken((LivingEntity)e, k)) {
                grow = Math.min(grow, 0.12f);
            }
            c.visible = grow > 0.02f;
            c.yScale = c.zScale = 0.05f + 0.95f * grow;
            c.xScale = c.zScale;
            if (st != 6 || !(t < 22.0f)) continue;
            IceColossusRenderer.rot(m, "crys" + k, 0.06f * Mth.sin((float)(age * 2.3f + (float)k * 1.7f)), 0.0f, 0.06f * Mth.cos((float)(age * 2.1f + (float)k)));
        }
        if (e.deathTime > 0) {
            float d = (float)e.deathTime + pt;
            float up = IceColossusRenderer.ease(d / 12.0f) * (1.0f - IceColossusRenderer.ease((d - 16.0f) / 10.0f));
            IceColossusRenderer.rot(m, "body", -0.32f * up, 0.0f, 0.0f);
            IceColossusRenderer.move(m, "body", 0.0f, -3.0f * up, 0.0f);
            IceColossusRenderer.rot(m, "neck", -0.5f * up, 0.1f * Mth.sin((float)(d * 1.3f)) * up, 0.0f);
            IceColossusRenderer.rot(m, "head", -0.45f * up, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "jaw", 0.95f * up, 0.0f, 0.0f);
            float reel = IceColossusRenderer.ease((d - 14.0f) / 6.0f) * (1.0f - IceColossusRenderer.ease((d - 30.0f) / 6.0f));
            IceColossusRenderer.rot(m, "body", 0.0f, 0.0f, 0.09f * Mth.sin((float)((d - 14.0f) * 0.45f)) * reel);
            IceColossusRenderer.rot(m, "legFL0", -0.35f * Mth.sin((float)(Mth.clamp((float)((d - 16.0f) / 8.0f), (float)0.0f, (float)1.0f) * (float)Math.PI)) * reel, 0.0f, 0.0f);
            float buckle = Fall.topple(d, 24.0f, 9.0f) * (1.0f - IceColossusRenderer.ease((d - 34.0f) / 6.0f));
            for (String side : new String[]{"L", "R"}) {
                IceColossusRenderer.rot(m, "legF" + side + "0", -1.0f * buckle, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legF" + side + "1", 1.6f * buckle, 0.0f, 0.0f);
            }
            IceColossusRenderer.rot(m, "body", 0.22f * buckle, 0.0f, 0.0f);
            IceColossusRenderer.move(m, "body", 0.0f, 2.5f * Fall.shudder(d, 33.0f), 0.0f);
            float fall = Fall.topple(d, 31.0f, 13.0f);
            IceColossusRenderer.lying(m, fall);
            IceColossusRenderer.rot(m, "body", 0.0f, 0.0f, 0.32f * Fall.topple(d, 35.0f, 11.0f));
            IceColossusRenderer.move(m, "body", 0.0f, 1.8f * Fall.shudder(d, 46.0f), 0.0f);
            float neck = Fall.slump(d, 40.0f, 12.0f);
            IceColossusRenderer.rot(m, "neck", 0.2f * neck + 0.12f * Fall.shudder(d, 52.0f), 0.0f, 0.2f * Fall.slump(d, 42.0f, 12.0f));
            IceColossusRenderer.rot(m, "head", 0.1f * Fall.shudder(d, 53.0f), 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "jaw", 0.45f * fall, 0.0f, 0.0f);
            for (int k = 0; k < 5; ++k) {
                IceColossusRenderer.rot(m, "tail" + k, 0.08f * Fall.shudder(d, 47.0f + (float)k * 1.2f), 0.05f * Fall.shudder(d, 49 + k), 0.0f);
            }
            return;
        }
        if (e.asleep()) {
            IceColossusRenderer.lying(m, 1.0f);
            IceColossusRenderer.rot(m, "body", 0.0f, 0.0f, 0.0f);
            IceColossusRenderer.move(m, "body", 0.0f, 0.6f * Mth.sin((float)(age * 0.04f)), 0.0f);
            return;
        }
        float walk = e.walkAnimation.position(pt);
        float speed = Math.min(1.0f, e.walkAnimation.speed(pt) * 1.6f);
        float run = Blend.of((Entity)e, 0, st == 7 && t >= 30.0f, 0.3f);
        if (run > 0.0f) {
            W = run;
            IceColossusRenderer.gait(m, age * 0.09f, 1.0f, 0.55f, 1.2f);
        }
        if (run < 1.0f && speed > 0.02f) {
            W = 1.0f - run;
            IceColossusRenderer.gait(m, walk * 0.075f, speed, 0.34f, 1.0f);
        }
        W = 1.0f;
        float turn = Mth.clamp((float)Mth.wrapDegrees((float)(e.getYRot() - e.yRotO)), (float)-12.0f, (float)12.0f);
        IceColossusRenderer.rot(m, "neck", 0.0f, turn * 0.006f, 0.0f);
        for (int k = 0; k < 5; ++k) {
            IceColossusRenderer.rot(m, "tail" + k, 0.0f, -turn * 0.01f, 0.0f);
        }
        if (e.hurtTime > 0) {
            float h = (float)e.hurtTime / 10.0f;
            IceColossusRenderer.rot(m, "body", -0.05f * h, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "neck", -0.08f * h, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "jaw", 0.3f * h, 0.0f, 0.0f);
        }
        if ((dazed = Blend.of((Entity)e, 1, e.dazed(), 0.5f)) > 0.0f) {
            W = dazed;
            IceColossusRenderer.rot(m, "neck", 0.35f, 0.25f * Mth.sin((float)(age * 0.12f)), 0.0f);
            IceColossusRenderer.rot(m, "head", 0.2f, 0.0f, 0.15f * Mth.sin((float)(age * 0.15f)));
            IceColossusRenderer.move(m, "body", 0.0f, 4.0f, 0.0f);
            IceColossusRenderer.rot(m, "jaw", 0.2f, 0.0f, 0.0f);
            W = 1.0f;
        }
        if ((calm = Blend.of((Entity)e, 2, !e.hunting() && st == 0 && speed < 0.05f, 0.5f)) > 0.0f) {
            W = calm;
            IceColossusRenderer.idle(m, e, e.mood(), age);
            W = 1.0f;
        }
        switch (st) {
            case 1: {
                float up = IceColossusRenderer.ease((t - 4.0f) / 26.0f);
                IceColossusRenderer.lying(m, 1.0f - up);
                if (t > 30.0f && t < 46.0f) {
                    float s = Mth.sin((float)((t - 30.0f) * 1.3f)) * (1.0f - (t - 30.0f) / 16.0f);
                    IceColossusRenderer.rot(m, "body", 0.0f, 0.0f, 0.12f * s);
                    IceColossusRenderer.rot(m, "neck", 0.0f, 0.3f * s, 0.0f);
                }
                if (!(t >= 44.0f)) break;
                ROAR.apply(m, t - 44.0f, 1.0f);
                break;
            }
            case 2: {
                (e.foot() > 0 ? STOMP_L : STOMP_R).apply(m, t, 1.0f);
                break;
            }
            case 3: {
                SWEEP.apply(m, t, 1.0f);
                break;
            }
            case 4: {
                BREATH.apply(m, t, 1.0f);
                if (t >= 28.0f && t < 104.0f) {
                    float sw = 0.45f * Mth.sin((float)((t - 28.0f) * 0.09f));
                    IceColossusRenderer.rot(m, "neck", 0.0f, sw * 0.55f, 0.0f);
                    IceColossusRenderer.rot(m, "head", 0.0f, sw * 0.45f, 0.0f);
                    IceColossusRenderer.rot(m, "body", 0.0f, sw * 0.12f, 0.0f);
                }
                if (!(t < 28.0f)) break;
                m.bone((String)"body").xScale = m.bone((String)"body").zScale = 1.0f + 0.05f * IceColossusRenderer.ease(t / 28.0f);
                break;
            }
            case 5: {
                REAR.apply(m, t, 1.0f);
                break;
            }
            case 6: {
                VOLLEY.apply(m, t, 1.0f);
                break;
            }
            case 7: {
                CHARGE.apply(m, t, 1.0f);
                break;
            }
            case 8: {
                ROAR.apply(m, t, 1.0f);
                if (!(t > 12.0f) || !(t < 36.0f)) break;
                IceColossusRenderer.rot(m, "head", 0.0f, 0.08f * Mth.sin((float)(t * 1.1f)), 0.05f * Mth.sin((float)(t * 0.9f)));
                break;
            }
            case 9: {
                AVALANCHE.apply(m, t, 1.0f);
                break;
            }
            case 10: {
                STOMP_L.apply(m, t - 4.0f, 1.0f);
                break;
            }
            case 11: {
                CLUB.apply(m, t, 1.0f);
                break;
            }
            case 12: {
                GLAZE.apply(m, t, 1.0f);
                break;
            }
        }
        IceColossusRenderer.follow(m, e, age, t, st);
    }

    private static float jolt(int st) {
        return switch (st) {
            case 2 -> 1.0f;
            case 5 -> 1.7f;
            case 11 -> 1.3f;
            case 3 -> 0.7f;
            case 10 -> 0.9f;
            case 12 -> 0.8f;
            case 9 -> 1.1f;
            default -> 0.0f;
        };
    }

    private static int landsAt(int st) {
        return switch (st) {
            case 2 -> 20;
            case 5 -> 30;
            case 11 -> 32;
            case 3 -> 22;
            case 10 -> 24;
            case 12 -> 26;
            case 9 -> 40;
            default -> -1;
        };
    }

    private static void follow(BeastModel<?> m, IceColossus e, float age, float t, int st) {
        float[] s = SPRING.computeIfAbsent(e.getId(), k -> new float[]{age, t, st, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f});
        float dt = Mth.clamp((float)(age - s[0]), (float)0.0f, (float)3.0f);
        int hit = IceColossusRenderer.landsAt(st);
        if ((int)s[2] == st && hit >= 0 && s[1] < (float)hit && t >= (float)hit) {
            float j = IceColossusRenderer.jolt(st);
            s[8] = s[8] + 0.9f * j;
            s[4] = s[4] + 0.09f * j;
        }
        float turn = Mth.clamp((float)Mth.wrapDegrees((float)(e.getYRot() - e.yRotO)), (float)-12.0f, (float)12.0f);
        for (float left = dt; left > 0.0f; left -= 1.0f) {
            float h = Math.min(1.0f, left);
            s[4] = s[4] + (-0.07f * s[3] - 0.16f * s[4]) * h;
            s[3] = s[3] + s[4] * h;
            s[6] = s[6] + (-0.07f * (s[5] + turn * 0.02f) - 0.16f * s[6]) * h;
            s[5] = s[5] + s[6] * h;
            s[8] = s[8] + (-0.35f * s[7] - 0.32f * s[8]) * h;
            s[7] = s[7] + s[8] * h;
        }
        s[0] = age;
        s[1] = t;
        s[2] = st;
        float j = s[7];
        if (Math.abs(j) > 0.001f) {
            IceColossusRenderer.move(m, "body", 0.0f, 2.5f * j, 0.0f);
            IceColossusRenderer.rot(m, "body", 0.02f * j, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "neck", 0.09f * j, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "head", -0.05f * j, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "jaw", 0.08f * Math.abs(j), 0.0f, 0.0f);
            for (int k2 = 0; k2 < 6; ++k2) {
                IceColossusRenderer.rot(m, "crys" + k2, 0.06f * j * (float)(k2 % 2 == 0 ? 1 : -1), 0.0f, 0.09f * j * (float)(k2 % 3 - 1));
            }
        }
        float prop = st == 5 ? (t < 22.0f ? IceColossusRenderer.ease(t / 22.0f) : (t < 30.0f ? 1.0f : 1.0f - IceColossusRenderer.ease((t - 30.0f) / 4.0f))) : 0.0f;
        for (int k3 = 0; k3 < 5; ++k3) {
            IceColossusRenderer.rot(m, "tail" + k3, s[3] * (0.16f + 0.1f * (float)k3) + 0.13f * prop, s[5] * (0.3f + 0.2f * (float)k3), 0.0f);
        }
    }

    static void idle(BeastModel<?> m, IceColossus e, int mood, float age) {
        float sit;
        float back;
        float front;
        float[] r = MOODS.computeIfAbsent(e.getId(), k -> new float[]{mood, mood, -999.0f});
        if (r[0] != (float)mood) {
            r[1] = r[0];
            r[0] = mood;
            r[2] = age;
        }
        if (MOODS.size() > 64) {
            MOODS.keySet().removeIf(id -> id.intValue() != e.getId());
        }
        float s = age - r[2];
        int was = (int)r[1];
        if (mood == 1) {
            front = IceColossusRenderer.ease(s / 14.0f);
            back = was == 2 ? 1.0f : IceColossusRenderer.ease((s - 12.0f) / 16.0f);
            sit = was == 2 ? 1.0f - IceColossusRenderer.ease(s / 12.0f) : 0.0f;
        } else if (was == 1 && s < 40.0f) {
            back = 1.0f - IceColossusRenderer.ease(s / 14.0f);
            front = 1.0f - IceColossusRenderer.ease((s - 10.0f) / 16.0f);
            sit = 0.0f;
            float heave = Mth.sin((float)(Mth.clamp((float)((s - 8.0f) / 16.0f), (float)0.0f, (float)1.0f) * (float)Math.PI));
            IceColossusRenderer.rot(m, "neck", -0.35f * heave, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "head", -0.2f * heave, 0.0f, 0.0f);
        } else {
            back = 0.0f;
            front = 0.0f;
            sit = mood == 2 ? IceColossusRenderer.ease(s / 18.0f) : was == 2 ? 1.0f - IceColossusRenderer.ease(s / 16.0f) : 0.0f;
        }
        if (front > 0.0f || back > 0.0f) {
            IceColossusRenderer.move(m, "body", 0.0f, 12.0f * (front + back), 0.0f);
            IceColossusRenderer.rot(m, "body", 0.28f * (front - back), 0.0f, 0.0f);
            for (String side : new String[]{"L", "R"}) {
                IceColossusRenderer.rot(m, "legF" + side + "0", -1.25f * front, 0.0f, (side.equals("L") ? -0.25f : 0.25f) * front);
                IceColossusRenderer.rot(m, "legF" + side + "1", 1.9f * front, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legH" + side + "0", -1.1f * back, 0.0f, (side.equals("L") ? -0.3f : 0.3f) * back);
                IceColossusRenderer.rot(m, "legH" + side + "1", 1.7f * back, 0.0f, 0.0f);
            }
            float w = Math.min(front, back);
            IceColossusRenderer.rot(m, "neck", 0.35f * w, 0.15f * w, 0.0f);
            IceColossusRenderer.rot(m, "head", 0.15f * w, 0.1f * w, 0.0f);
            for (int k2 = 0; k2 < 5; ++k2) {
                IceColossusRenderer.rot(m, "tail" + k2, 0.04f * w, 0.22f * w, 0.0f);
            }
            if (mood == 1 && s > 28.0f) {
                IceColossusRenderer.move(m, "body", 0.0f, 0.5f * Mth.sin((float)(age * 0.05f)), 0.0f);
            }
        }
        if (sit > 0.0f) {
            IceColossusRenderer.move(m, "body", 0.0f, 9.0f * sit, 0.0f);
            IceColossusRenderer.rot(m, "body", -0.24f * sit, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "legHL0", -0.55f * sit, 0.0f, 0.12f * sit);
            IceColossusRenderer.rot(m, "legHR0", -0.55f * sit, 0.0f, -0.12f * sit);
            IceColossusRenderer.rot(m, "legHL1", 1.0f * sit, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "legHR1", 1.0f * sit, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "legFL0", 0.24f * sit, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "legFR0", 0.24f * sit, 0.0f, 0.0f);
            IceColossusRenderer.rot(m, "head", 0.1f * sit, 0.45f * Mth.sin((float)(age * 0.016f)) * sit, 0.0f);
        }
        switch (mood) {
            case 3: {
                float c = age % 240.0f / 240.0f;
                float k3 = c < 0.5f ? Mth.sin((float)(c / 0.5f * (float)Math.PI)) : 0.0f;
                IceColossusRenderer.rot(m, "body", 0.16f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legFL0", -0.5f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legFR0", -0.5f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legFL1", -0.2f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "legFR1", -0.2f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "neck", -0.2f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "head", -0.35f * k3, 0.0f, 0.0f);
                IceColossusRenderer.rot(m, "jaw", 0.75f * k3, 0.0f, 0.0f);
                break;
            }
        }
    }

    static float glow(IceColossus e, float pt) {
        if (e.deathTime > 0) {
            return Math.max(0.05f, 0.6f * (1.0f - ((float)e.deathTime + pt) / 60.0f));
        }
        if (e.asleep()) {
            return 0.3f + 0.08f * Mth.sin((float)(((float)e.tickCount + pt) * 0.04f));
        }
        float t = e.time(pt);
        float g = 0.6f + 0.1f * Mth.sin((float)(((float)e.tickCount + pt) * 0.08f));
        switch (e.state()) {
            case 4: {
                g = t < 28.0f ? 0.6f + 0.4f * IceColossusRenderer.ease(t / 28.0f) : (t < 104.0f ? 1.0f : 0.7f);
                break;
            }
            case 6: {
                g = t < 22.0f ? 0.6f + 0.4f * IceColossusRenderer.ease(t / 22.0f) * (0.85f + 0.15f * Mth.sin((float)(t * 2.0f))) : 0.65f;
                break;
            }
            case 8: 
            case 9: {
                g = 0.9f;
                break;
            }
        }
        if (e.phase() >= 3) {
            g = Math.max(g, 0.8f + 0.2f * Mth.sin((float)(((float)e.tickCount + pt) * 0.3f)));
        }
        if (e.dazed()) {
            g *= 0.5f + 0.3f * Mth.sin((float)(((float)e.tickCount + pt) * 0.6f));
        }
        return Mth.clamp((float)g, (float)0.0f, (float)1.0f);
    }

    private static final class Glow
    extends RenderLayer<IceColossus, BeastModel<IceColossus>> {
        Glow(RenderLayerParent<IceColossus, BeastModel<IceColossus>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, IceColossus e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) {
                return;
            }
            int g = (int)(255.0f * IceColossusRenderer.glow(e, pt));
            int colour = 0xFF000000 | g << 16 | g << 8 | g;
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture(IceColossusRenderer.NAME, BeastModel.stage((LivingEntity)e)))), 0xF00000, OverlayTexture.NO_OVERLAY, colour);
            if (e.phase() >= 3 && e.deathTime == 0) {
                int c = (int)(255.0f * (0.55f + 0.45f * Mth.sin((float)(((float)e.tickCount + pt) * 0.3f))));
                Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.eyes((ResourceLocation)CRACKS)), 0xF00000, OverlayTexture.NO_OVERLAY, 0xFF000000 | c << 16 | c << 8 | c);
            }
        }
    }

    private static final class Shell
    extends RenderLayer<IceColossus, BeastModel<IceColossus>> {
        Shell(RenderLayerParent<IceColossus, BeastModel<IceColossus>> parent) {
            super(parent);
        }

        public void render(PoseStack pose, MultiBufferSource buf, int light, IceColossus e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible() || !e.warded() || e.deathTime > 0) {
                return;
            }
            float since = e.sinceWardHit(pt);
            float flash = since < 0.0f || since > 14.0f ? 0.0f : 1.0f - since / 14.0f;
            float a = Mth.clamp((float)(0.75f + 0.2f * Mth.sin((float)(age * 0.09f)) + 0.4f * flash), (float)0.0f, (float)1.0f);
            int r = (int)(255.0f * (0.7f + 0.3f * flash));
            int g = (int)(255.0f * (0.9f + 0.1f * flash));
            pose.pushPose();
            float grow = 1.02f + 0.035f * flash * flash;
            pose.scale(grow, grow, grow);
            Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.entityTranslucentEmissive((ResourceLocation)WARD)), 0xF000F0, OverlayTexture.NO_OVERLAY, (int)(255.0f * a) << 24 | r << 16 | g << 8 | 0xFF);
            pose.popPose();
        }
    }
}

