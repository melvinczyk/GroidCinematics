package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelHumanEntity;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * The shape the True Azazel's short scenes share (the refusal, the bow, the two phases, the death): him on his feet at the anchor, acted by
 * a schedule of clips, the believers kneeling round him, the voiced lines in their box, and a glow behind the mask that swells as he speaks.
 * A scene supplies its camera ({@link #shot}), its cues ({@link #cues}) and anything it draws of its own ({@link #extras}).
 */
abstract class AzazelTrueBase implements CineScript {
    final AzazelTalk.Line[] lines;
    final AzazelDescentScript.Act[] acts;
    final int release;
    double floorY;
    boolean ready;
    @Nullable AzazelHumanEntity actor;
    @Nullable AzazelTrueStage.Circle flock;

    AzazelTrueBase(AzazelTalk.Line[] lines, AzazelDescentScript.Act[] acts, int release) {
        this.lines = lines;
        this.acts = acts;
        this.release = release;
    }

    /** Whether the actor wears the low-health model (the mask gone) at scene time {@code T}. */
    boolean low(float T) {
        return false;
    }

    /** Whether the believers are kneeling round him. */
    boolean congregation() {
        return true;
    }

    void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        actor = AzazelTrueStage.actor(low(0));
        if (congregation()) flock = new AzazelTrueStage.Circle(c.anchor, floorY, 12, 17);
    }

    Vec3 base(SceneCtx c) {
        return new Vec3(c.anchor.x, floorY, c.anchor.z);
    }

    Vec3 face(SceneCtx c, double T) {
        return AzazelTrueStage.face(base(c), c.front, false);
    }

    AzazelAnims.Frame frame(float T) {
        return AzazelDescentScript.perform(acts, T);
    }

    /** Anything this scene draws of its own, in world space (the actor and the believers are already drawn). */
    void extras(SceneCtx c, float T, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {}

    /** Cues for scene tick {@code t}. */
    abstract void cues(SceneCtx c, int t, RandomSource rnd);

    /** How much the believers have gone over (0 kneeling .. 1 down). */
    float fall(float T) {
        return 0F;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        if (actor != null) actor.tickCount++;
        if (flock != null) flock.tick();
        if (actor != null) actor.getEntityData().set(AzazelHumanEntity.IS_PHASE_2, low(t));
        AzazelTalk.cues(c, lines, t);
        AzazelTrueStage.subtitle(lines, t);
        cues(c, t, c.random(t));
        if (t == release - 10) {
            CineFx.vignette(0F);
            CineFx.tint(0, 0F);
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        if (flock != null) flock.draw(ps, buffers, cam, partial, 1F, fall(T));
        if (T < release && actor != null) {
            actor.getEntityData().set(AzazelHumanEntity.IS_PHASE_2, low(T));
            AzazelTrueStage.draw(actor, base(c), c.yaw, frame(T), ps, buffers, cam, partial);
        }
        Vec3 face = face(c, T);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.85F + 0.15F * Mth.sin(T * 0.3F);
        float talk = AzazelTalk.mouth(lines, T);
        Draw.billboard(gv, ps, cam, face.subtract(c.front.scale(0.7)), 4.5F + 4F * talk, T * 0.003F, Draw.argb((0.12F + 0.3F * talk) * pulse, 1F, 0.62F, 0.25F));
        buffers.endBatch(gt);
        extras(c, T, ps, buffers, cam, partial);
    }

    /** The maze's dark: close and crimson-black, lifting a little through the scene (the world's own sky is not what is wanted here). */
    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        float k = (float) (smooth(prog(T, 0, 16)) * (1 - smooth(prog(T, release - 8, release + 8)))) * 0.9F;
        return new Fog(k, 52, 0.05F, 0.009F, 0.012F);
    }

    @Override
    public void end(SceneCtx c) {
        AzazelTrueChoice.shut(400);
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
        CineFx.fade(0F, 1F);
    }

    /** A ring of light going out along the floor from {@code centre}, {@code k} 0..1 of its way, out to {@code reach} blocks. */
    static void shockRing(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 centre, double k, double reach, int rgb) {
        if (k <= 0 || k >= 1) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double r = 1.5 + reach * outCubic(k);
        int core = Draw.argb(0.7F * (float) (1 - k), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F), edge = Draw.argb(0F, 1F, 0.6F, 0.2F);
        Vec3 ctr = new Vec3(centre.x, centre.y + 0.06, centre.z);
        Draw.ring(g, ps, cam, ctr, r - 1.8, r, 120, edge, core);
        Draw.ring(g, ps, cam, ctr, r, r + 0.3, 120, core, edge);
    }

    /** {@code up} blocks above the floor under the anchor, at {@code f} in front of it and {@code r} to its right. */
    static Vec3 at(SceneCtx c, double floorY, double f, double r, double up) {
        return new Vec3(c.anchor.x + c.front.x * f + c.right.x * r, floorY + up, c.anchor.z + c.front.z * f + c.right.z * r);
    }
}
