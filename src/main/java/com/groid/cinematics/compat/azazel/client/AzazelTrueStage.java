package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelHumanEntity;
import com.benji.netherman.entity.BelieverEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * What the True Azazel's scenes share: him as an actor (a client-only copy of his entity, posed by {@link AzazelTrueModel}), the ring of
 * believers kneeling round him, a column of light, the title card. He is twelve blocks tall: a body the mod gives a seat on a throne, and
 * his mask sits at eleven blocks when he stands.
 */
final class AzazelTrueStage {
    /** The height of the mask's centre when he stands, and just forward of the body. */
    static final double MASK_Y = 11.1, MASK_FWD = 1.1;
    static final String T = "cine.groidcinematics.azazel.true_";

    private AzazelTrueStage() {}

    /** A client-only True Azazel to film ({@code low}: the mod's low-health model, the mask gone). */
    @Nullable
    static AzazelHumanEntity actor(boolean low) {
        Entity e = Ghost.actor("netherman:azazel_human", "azazel_true_cine");
        if (!(e instanceof AzazelHumanEntity a)) return null;
        a.getEntityData().set(AzazelHumanEntity.BOSS_STATE, 5);
        a.getEntityData().set(AzazelHumanEntity.IS_PHASE_2, low);
        return a;
    }

    /** Draws the actor at {@code pos} turned to {@code yaw}, performing {@code frame}. */
    static void draw(@Nullable AzazelHumanEntity e, Vec3 pos, float yaw, AzazelAnims.Frame frame, PoseStack ps, MultiBufferSource.BufferSource buffers,
                     Vec3 cam, float partial) {
        if (e == null) return;
        e.setPos(pos.x, pos.y, pos.z);
        e.xo = e.xOld = pos.x;
        e.yo = e.yOld = pos.y;
        e.zo = e.zOld = pos.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.yBodyRot = e.yBodyRotO = yaw;
        e.yHeadRot = e.yHeadRotO = yaw;
        buffers.endBatch();
        ps.pushPose();
        ps.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
        AzazelTrueModel.actor = e;
        AzazelTrueModel.frame = frame;
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, yaw, partial, ps, buffers, LightTexture.FULL_BRIGHT);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] true azazel actor failed to draw", ex);
        } finally {
            AzazelTrueModel.actor = null;
            AzazelTrueModel.frame = null;
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** The mask's centre for him at {@code pos} facing {@code front}; {@code seated}: sitting (the head hung lower, forward). */
    static Vec3 face(Vec3 pos, Vec3 front, boolean seated) {
        return pos.add(front.scale(seated ? MASK_FWD + 1.4 : MASK_FWD)).add(0, seated ? MASK_Y - 1.7 : MASK_Y, 0);
    }

    /** The believers, kneeling in a ring round him facing him: they scrape at the floor when told ({@code fall}: down, all at once). */
    static final class Circle {
        final List<Entity> people = new ArrayList<>();
        final List<Vec3> at = new ArrayList<>();
        final List<Float> yaw = new ArrayList<>();

        Circle(Vec3 centre, double floorY, int count, double radius) {
            for (int i = 0; i < count; i++) {
                Entity e = Ghost.actor("netherman:believer", "az_true_bel_" + i);
                if (e == null) return;
                if (e instanceof BelieverEntity b) b.getEntityData().set(BelieverEntity.IS_PRAYING, true);
                e.tickCount = 30 + i * 11;
                double a = Math.PI * 2 * i / count + 0.2 * Math.sin(i * 1.7);
                double r = radius * (0.92 + 0.14 * ((i * 7) % 5) / 4.0);
                people.add(e);
                double x = centre.x + Math.cos(a) * r, z = centre.z + Math.sin(a) * r;
                at.add(new Vec3(x, groundUnder(x, z, floorY), z));
                // facing the middle
                yaw.add((float) (Mth.atan2(centre.z - (centre.z + Math.sin(a) * r), centre.x - (centre.x + Math.cos(a) * r)) * Mth.RAD_TO_DEG) - 90F);
            }
        }

        void tick() {
            for (Entity e : people) e.tickCount++;
        }

        /** The floor under {@code x, z}: the first solid block below {@code from} (his throne stands higher than the room), or {@code from}. */
        private static double groundUnder(double x, double z, double from) {
            var level = Minecraft.getInstance().level;
            if (level == null) return from;
            for (int dy = 3; dy > -34; dy--) {
                BlockPos p = BlockPos.containing(x, from + dy - 1, z);
                if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) return p.getY() + 1.0;
            }
            return from;
        }

        /** {@code alpha}: not drawn when it is near zero; {@code fall}: how far each has gone over, 0..1. */
        void draw(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float alpha, float fall) {
            if (alpha <= 0.02F) return;
            var mc = Minecraft.getInstance();
            if (mc.level == null) return;
            for (int i = 0; i < people.size(); i++) {
                Entity e = people.get(i);
                Vec3 p = at.get(i);
                float y = yaw.get(i);
                e.setPos(p.x, p.y, p.z);
                e.xo = e.xOld = p.x;
                e.yo = e.yOld = p.y;
                e.zo = e.zOld = p.z;
                e.setYRot(y);
                e.yRotO = y;
                if (e instanceof net.minecraft.world.entity.LivingEntity l) {
                    l.yBodyRot = l.yBodyRotO = y;
                    l.yHeadRot = l.yHeadRotO = y;
                }
                int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(p.x, p.y + 0.5, p.z));
                ps.pushPose();
                ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
                if (fall > 0) {
                    // over on their faces, about their feet, towards him
                    double ry = Math.toRadians(y);
                    ps.mulPose(new org.joml.Quaternionf().fromAxisAngleDeg((float) -Math.cos(ry), 0F, (float) -Math.sin(ry), 84F * Math.min(1F, fall)));
                }
                try {
                    mc.getEntityRenderDispatcher().getRenderer(e).render(e, y, partial, ps, buffers, light);
                } catch (Throwable ex) {
                    GroidCinematics.LOG.error("[cine] believer failed to draw", ex);
                    people.clear();
                    ps.popPose();
                    return;
                }
                ps.popPose();
            }
            buffers.endBatch();
        }
    }

    /** A column of light standing on {@code base}, {@code height} tall, {@code r} wide at its foot (gold; {@code a}: its strength). */
    static void column(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, double height, double r, float a, float scroll, int rgb) {
        if (a < 0.02F) return;
        var rt = CineRenderTypes.additive(GLOW);
        VertexConsumer v = buffers.getBuffer(rt);
        int bottom = rgba(rgb, a), top = rgba(rgb, a * 0.2F);
        Draw.tube(v, ps, cam, base, height, r, r * 0.7, 16, bottom, top, 2F, 1F, scroll, 0.0);
        Draw.tube(v, ps, cam, base, height, r * 0.45, r * 0.3, 12, rgba(0xFFFFFF, a), top, 1F, 1F, scroll, 0.0);
        buffers.endBatch(rt);
    }

    /** The line starting at scene tick {@code t}, subtitled in the letterbox under his name (whichever way the speech box is drawn). */
    static void subtitle(AzazelTalk.Line[] lines, int t) {
        for (AzazelTalk.Line l : lines) {
            if (l.from() != t) continue;
            int ticks = com.groid.cinematics.cinema.scene.VoiceBank.ticks(com.groid.cinematics.compat.azazel.AzazelBeats.BANK, l.voice(), 60);
            CineHud.say(Component.translatable(K + "title"), GOLD, Component.translatable(l.key()), ticks + 14);
        }
    }

    /** The title card: AZAZEL, and what is under it. */
    static void title(String sub, int rgb) {
        CineHud.title(new CineHud.Title(Component.translatable(K + "title"), Component.translatable(T + sub), rgb, CRIMSON, 14, 52, 20));
    }
}
