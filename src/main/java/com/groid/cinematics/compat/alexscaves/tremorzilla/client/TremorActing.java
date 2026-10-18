package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.client.model.TremorzillaModel;
import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.perform.Ease;
import com.groid.cinematics.cinema.perform.Performance;
import com.groid.cinematics.cinema.perform.Pose;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * The motion of ours on Alex's Caves' Tremorzilla model, laid on top of its own animation (which keeps playing underneath: the
 * roars, the breath, the walk): its death (the blow, the roar at the sky, the knees going, the fall and the body lying still) and
 * the Ultra reel. A dead boss lies as it fell until the meltdown takes it. Bones are the model's own private fields, found once by
 * name; one that is missing is skipped.
 */
public final class TremorActing {
    private static final Map<String, AdvancedModelBox> BONES = new HashMap<>();
    private static final TremorBeats.Death D = new TremorBeats.Death();
    private static final TremorBeats.Ultra U = new TremorBeats.Ultra();
    private static final Performance DEATH = death(), ULTRA = ultra();
    /** The pose of the body as it lies (the end of the death). */
    private static final Performance LYING = lying();

    private TremorActing() {}

    static void bind(TremorzillaModel model) {
        if (!BONES.isEmpty()) return;
        for (Field f : TremorzillaModel.class.getDeclaredFields()) {
            if (!AdvancedModelBox.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                BONES.put(f.getName(), (AdvancedModelBox) f.get(model));
            } catch (Throwable e) {
                GroidCinematics.LOG.warn("[cine] Tremorzilla bone {} out of reach: {}", f.getName(), e.toString());
            }
        }
    }

    /** The scene filming this one, if it is the subject. */
    @Nullable
    static TremorScript filming(TremorzillaEntity m) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null || !(ClientScenes.script() instanceof TremorScript s) || c.subject() != m) return null;
        return s;
    }

    /** From the model's setupAnim, after its own animation: our pose on top. The bones are this model's (one model per renderer). */
    static void pose(TremorzillaModel model, TremorzillaEntity m, float partial) {
        if (!TremorBoss.isBoss(m)) return;
        bind(model);
        TremorScript s = filming(m);
        Performance p = null;
        float time = 0;
        if (s != null && (s.kind() == TremorBeats.Kind.DEATH || s.kind() == TremorBeats.Kind.ULTRA)) {
            p = s.kind() == TremorBeats.Kind.DEATH ? DEATH : ULTRA;
            time = ClientScenes.ctx().time(partial);
        } else if (m.isDeadOrDying()) {
            p = LYING;
        }
        if (p == null) return;
        p.apply(time, SINK);
    }

    /** How far it has gone over onto its side, 0 standing to 1 down (the renderer turns the whole body by it). */
    public static float fall(TremorzillaEntity m, float partial) {
        if (!TremorBoss.isBoss(m)) return 0F;
        TremorScript s = filming(m);
        if (s != null && s.kind() == TremorBeats.Kind.DEATH) return fallAt(ClientScenes.ctx().time(partial));
        return m.isDeadOrDying() ? 1F : 0F;
    }

    /** The fall: slow to start, then gravity, a small bounce where it lands. */
    public static float fallAt(float time) {
        if (time < D.fall) return 0F;
        if (time < D.ground) {
            float u = (time - D.fall) / (D.ground - D.fall);
            return u * u * u;
        }
        float b = time - D.ground;
        return 1F - 0.04F * Mth.sin(Math.min(b, 12F) / 12F * Mth.PI);
    }

    private static final Performance.Sink SINK = new Performance.Sink() {
        @Override
        public void rot(String bone, float x, float y, float z) {
            AdvancedModelBox b = BONES.get(bone);
            if (b == null) return;
            b.rotateAngleX += x * Mth.DEG_TO_RAD;
            b.rotateAngleY += y * Mth.DEG_TO_RAD;
            b.rotateAngleZ += z * Mth.DEG_TO_RAD;
        }

        @Override
        public void pos(String bone, float x, float y, float z) {
            AdvancedModelBox b = BONES.get(bone);
            if (b == null) return;
            b.rotationPointX += x;
            b.rotationPointY += y;
            b.rotationPointZ += z;
        }

        @Override
        public void clip(AnimationDefinition def, float seconds, float weight) {}
    };

    // ------------------------------------------------------------------ the poses (degrees, model pixels; +x pitches forward and down)

    private static Pose rest() {
        return Pose.of();
    }

    /** Knocked back by the blow: chest up, head thrown back, arms out. */
    private static Pose hit() {
        return Pose.of().rot("torso", -10, 0, 0).rot("chest", -12, 0, 0).rot("neck", -10, 0, 0).rot("head", -14, 0, 0)
                .rot("rightArm", -20, 0, 25).rot("leftArm", -20, 0, -25).rot("tail1", 8, 0, 0);
    }

    /** The roar at the sky: the neck and head lifted all the way, the chest open. */
    private static Pose sky() {
        return Pose.of().rot("torso", -6, 0, 0).rot("chest", -14, 0, 0).rot("neck", -22, 0, 0).rot("head", -26, 0, 0)
                .rot("rightArm", -10, 0, 18).rot("leftArm", -10, 0, -18);
    }

    /** Spent: bowed, the arms hanging, the head low. */
    private static Pose spent() {
        return Pose.of().rot("torso", 8, 0, 0).rot("chest", 12, 0, 0).rot("neck", 12, 0, 0).rot("head", 16, 0, 0).rot("jaw", 14, 0, 0)
                .rot("rightArm", 24, 0, 6).rot("leftArm", 24, 0, -6).rot("tail1", -4, 0, 0);
    }

    /** The knees going: the body sinks and pitches, one leg folding first. */
    private static Pose knees() {
        return spent().plus(Pose.of().pos("torso", 0, 14, 0).rot("rightLeg", -38, 0, 6).rot("leftLeg", -26, 0, -4)
                .rot("torso", 6, 0, 0).rot("tail1", -8, 0, 0));
    }

    /** Down: limp on its side, the neck and tail laid along the ground, the jaw slack. */
    private static Pose down() {
        return Pose.of().pos("torso", 0, 14, 0).rot("torso", 4, 0, 0).rot("chest", 6, 0, 0).rot("neck", 4, 0, 20).rot("head", 8, 0, 14)
                .rot("jaw", 24, 0, 0).rot("rightArm", 40, 0, 30).rot("leftArm", 10, 0, -40).rot("rightLeg", -30, 0, 10).rot("leftLeg", -50, 0, -10)
                .rot("tail1", -6, 0, -8).rot("tail2", 0, 0, -10).rot("tail3", 0, 0, -8);
    }

    private static Performance death() {
        Performance p = new Performance();
        p.layer()
                .at(D.blow, rest())
                .at(D.blow + 4, Ease.SNAP, hit())
                .at(D.roar, Ease.OUT, hit().scaled(0.6F))
                .at(D.roar + 14, Ease.INOUT, sky())
                .hold(D.roar + 14, D.sputter - 6, Ease.INOUT, sky())
                .at(D.sputter + 10, Ease.INOUT, spent().scaled(0.6F))
                .at(D.prepare, Ease.INOUT, rest())
                .hold(D.prepare, D.choke, Ease.INOUT, rest())
                .at(D.choke + 14, Ease.OUT, spent())
                .at(D.knees, Ease.INOUT, spent())
                .at(D.fall, Ease.IN, knees())
                .at(D.ground, Ease.IN, down())
                .hold(D.ground, D.end + 400, Ease.SNAP, down());
        // shuddering as the core sputters, and the last breaths once it is down
        p.procedural((t, sink) -> {
            if (t > D.sputter && t < D.prepare) {
                float k = Mth.sin(t * 2.3F) * 2.2F;
                sink.rot("torso", 0, 0, k);
                sink.rot("chest", k * 0.6F, 0, 0);
            }
            if (t > D.still && t < D.fade + 40) {
                float breath = Math.max(0, Mth.sin((t - D.still) * 0.12F)) * (1F - Mth.clamp((t - D.still) / 70F, 0F, 1F));
                sink.rot("chest", -breath * 4F, 0, 0);
                sink.rot("jaw", breath * 6F, 0, 0);
            }
        });
        return p;
    }

    private static Performance lying() {
        Performance p = new Performance();
        p.layer().at(0, down());
        return p;
    }

    /** Ultra: the reel from the blow, bowed while the core takes it, thrown upright by its own blast. */
    private static Performance ultra() {
        Performance p = new Performance();
        p.layer()
                .at(U.reel, rest())
                .at(U.reel + 4, Ease.SNAP, hit())
                .at(U.veins, Ease.OUT, spent().scaled(0.8F))
                .hold(U.veins, U.pulse - 4, Ease.INOUT, spent())
                .at(U.pulse + 2, Ease.SNAP, hit().scaled(1.2F))
                .at(U.roar, Ease.OUT, rest())
                .hold(U.roar, U.end, Ease.INOUT, rest());
        p.procedural((t, sink) -> {
            if (t > U.charge && t < U.pulse) {
                float k = (t - U.charge) / (U.pulse - U.charge);
                float s = Mth.sin(t * (1.5F + 3F * k)) * (0.8F + 2.4F * k);
                sink.rot("torso", 0, 0, s);
                sink.rot("chest", s * 0.5F, 0, 0);
            }
        });
        return p;
    }
}
