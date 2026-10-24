package com.groid.cinematics.cinema.fx;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * A held pose for a humanoid {@link Actor} (a player, a skeleton): angles in degrees for its head, body, arms and legs, laid over whatever its
 * own animation did by {@link #w} (1: wholly this pose). Set around an actor's draw ({@link #set} / {@link #clear}); the model applies it at the
 * end of its own setup (HumanoidModel mixin), so the armour, the sleeves and anything else that copies the body follow it.
 */
public final class ActorPose {
    public final float[] head = new float[3], body = new float[3], rightArm = new float[3], leftArm = new float[3], rightLeg = new float[3], leftLeg = new float[3];
    /** How much of the body this pose takes over, 0..1. */
    public float w = 1;

    @Nullable private static Entity who;
    @Nullable private static ActorPose current;

    public static ActorPose of() {
        return new ActorPose();
    }

    public ActorPose head(float x, float y, float z) {
        return put(head, x, y, z);
    }

    public ActorPose body(float x, float y, float z) {
        return put(body, x, y, z);
    }

    public ActorPose rightArm(float x, float y, float z) {
        return put(rightArm, x, y, z);
    }

    public ActorPose leftArm(float x, float y, float z) {
        return put(leftArm, x, y, z);
    }

    public ActorPose rightLeg(float x, float y, float z) {
        return put(rightLeg, x, y, z);
    }

    public ActorPose leftLeg(float x, float y, float z) {
        return put(leftLeg, x, y, z);
    }

    public ActorPose weight(float w) {
        this.w = w;
        return this;
    }

    private ActorPose put(float[] a, float x, float y, float z) {
        a[0] = x;
        a[1] = y;
        a[2] = z;
        return this;
    }

    /** {@code a} at 0, {@code b} at 1. */
    public static ActorPose lerp(ActorPose a, ActorPose b, float k) {
        ActorPose o = new ActorPose();
        float[][] x = {a.head, a.body, a.rightArm, a.leftArm, a.rightLeg, a.leftLeg}, y = {b.head, b.body, b.rightArm, b.leftArm, b.rightLeg, b.leftLeg},
                z = {o.head, o.body, o.rightArm, o.leftArm, o.rightLeg, o.leftLeg};
        for (int i = 0; i < 6; i++) for (int j = 0; j < 3; j++) z[i][j] = Mth.lerp(k, x[i][j], y[i][j]);
        o.w = Mth.lerp(k, a.w, b.w);
        return o;
    }

    /** The next draw of {@code e} takes this pose. */
    public static void set(Entity e, ActorPose p) {
        who = e;
        current = p;
    }

    public static void clear() {
        who = null;
        current = null;
    }

    /** From the model's setup (its own animation done): the held pose, if this body has one. */
    public static void apply(HumanoidModel<?> m, Entity e) {
        ActorPose p = current;
        if (p == null || e != who || p.w <= 0) return;
        part(m.head, p.head, p.w);
        part(m.hat, p.head, p.w);
        part(m.body, p.body, p.w);
        part(m.rightArm, p.rightArm, p.w);
        part(m.leftArm, p.leftArm, p.w);
        part(m.rightLeg, p.rightLeg, p.w);
        part(m.leftLeg, p.leftLeg, p.w);
    }

    private static void part(ModelPart part, float[] deg, float w) {
        part.xRot = Mth.lerp(w, part.xRot, deg[0] * Mth.DEG_TO_RAD);
        part.yRot = Mth.lerp(w, part.yRot, deg[1] * Mth.DEG_TO_RAD);
        part.zRot = Mth.lerp(w, part.zRot, deg[2] * Mth.DEG_TO_RAD);
    }
}
