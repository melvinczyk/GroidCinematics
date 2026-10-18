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
 * roars, the breath, the walk): its death (the blow, the roar at the sky, the knees going, the fall forwards flat on its belly, the
 * body lying still) and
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

    /** The filmed boss's jaw from its feet, as last drawn ({@link #mouth(TremorzillaEntity, net.minecraft.world.phys.Vec3)}). */
    private static int mouthOf = -1;
    private static net.minecraft.world.phys.Vec3 mouth;

    private TremorActing() {}

    static void mouth(TremorzillaEntity m, net.minecraft.world.phys.Vec3 offset) {
        mouthOf = m.getId();
        mouth = offset;
    }

    /** Its jaw from its feet as last drawn, or null if it has not been drawn. */
    @Nullable
    static net.minecraft.world.phys.Vec3 mouth(TremorzillaEntity m) {
        return mouthOf == m.getId() ? mouth : null;
    }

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

    /** The knees going: it sags, pitching forward, the right leg giving first. */
    private static Pose buckle() {
        return Pose.of().rot("torso", 14, 0, 4).pos("torso", 0, 3, 0).rot("rightLeg", -16, 0, 4).rot("leftLeg", -12, 0, -3).rot("tail1", -10, 0, 0)
                .rot("chest", 10, 0, 0).rot("neck", 10, 0, 0).rot("head", 16, 0, 0).rot("jaw", 14, 0, 0).rot("rightArm", 24, 0, 6).rot("leftArm", 24, 0, -6);
    }

    /** Going over forwards, halfway: the feet still planted, the tail lifting, the arms thrown out ahead to break the fall, the head up. */
    private static Pose topple() {
        return Pose.of().rot("torso", 48, 0, 3).rot("rightLeg", -48, 0, -6).rot("leftLeg", -46, 0, 8).rot("tail1", -38, 0, 0).rot("tail2", -6, 0, 0)
                .rot("chest", -6, 0, 0).rot("neck", -14, 0, 0).rot("head", -28, 0, 0).rot("jaw", 26, 0, 0).rot("rightArm", -70, 0, 30).rot("leftArm", -70, 0, -30);
    }

    /**
     * Down: flat on its belly, its whole length on the ground (designed in Blockbench, tools/bb_tremor.py: every part rests within a
     * block of the ground), the legs trailing, the tail laid out in a lazy curve, the arms flung out to the sides, the head on its cheek.
     */
    private static Pose down() {
        return Pose.of().rot("torso", 84, 0, 0).pos("torso", 0, 18, 0).rot("tail1", -102, 0, 0).rot("tail2", 16, -15, 0).rot("tail3", 0, 22, 0).rot("tail4", 0, 20, 0)
                .rot("chest", -12, 0, 0).rot("neck", 4, -15, 0).rot("head", -50, -20, 30).rot("jaw", 16, 0, 0)
                .rot("rightArm", -20, 0, 75).rot("leftArm", 10, 0, -65).rot("rightLeg", -2, 0, -20).rot("leftLeg", -2, 0, 24);
    }

    /** The rebound off the ground: the chest and head jolted up, the tail slapping. */
    private static Pose bounce() {
        return down().plus(Pose.of().pos("torso", 0, -3, 0).rot("torso", -5, 0, 0).rot("neck", -6, 0, 0).rot("head", -10, 0, 0).rot("tail1", 8, 0, 0).rot("tail2", -6, 0, 0));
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
                .at(D.knees + 14, Ease.IN, buckle())
                .hold(D.knees + 14, D.fall, Ease.INOUT, buckle())
                // over it goes: slow to start, then gravity
                .at(D.fall + 12, Ease.IN, topple())
                .at(D.ground, Ease.IN, down())
                .at(D.ground + 5, Ease.OUT, bounce())
                .at(D.ground + 12, Ease.IN, down())
                .hold(D.ground + 12, D.end + 400, Ease.SNAP, down());
        // shuddering as the core sputters, and the last breaths once it is down
        p.procedural((t, sink) -> {
            // its legs trembling under it before they go
            if (t > D.knees + 14 && t < D.fall) {
                float k = Mth.sin(t * 3.1F) * 1.6F;
                sink.rot("rightLeg", k, 0, 0);
                sink.rot("leftLeg", -k, 0, 0);
                sink.rot("torso", 0, 0, k * 0.5F);
            }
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
