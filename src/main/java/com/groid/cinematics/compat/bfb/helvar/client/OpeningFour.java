package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.ActorSwing;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.PlayerActor;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpening;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.Move;
import com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.Plan;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.ramp;
import static com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.smooth;

/**
 * One player's five seconds of the verse, on open dry ground (zero and blind in the Nether, mex and melvin in the Overworld), in the manner of
 * an anime's cast introductions:
 * <pre>
 *   0  their gear on a flat field of their colour: the camera climbs them from their boots to their helm as they turn
 *  18  their weapon, held in its own pose (Better Combat's), the camera on the weapon's side      27  the face
 *  36  the fight against six of his host (real, HelvarOpeningStage, charging and swinging): their weapon's own attacks, one after another,
 *      each felling its own foes as it lands (HelvarOpeningMoves: the Tempest thrown and spun, the Lichblade's combo, the Shadowsting's blinks);
 *      a cut on every attack, framed on them
 *  84  the hero shot: low and in front, the last of the dead going down behind them; the frame washes their colour and holds for the cut
 * </pre>
 */
final class OpeningFour extends OpeningReel {
    private static final float CARD = 18, BLADE = 27, FACE = HelvarOpening.INTRO_FIGHT, HERO = HelvarOpening.INTRO_HERO;
    /** The Tempest's flight back to the hand after its last foe. */
    private static final float RETURN = 6;
    private final HelvarOpening.Part part;
    private final int who;
    private final Plan plan;
    /** Toward the foes (away from the operator), and across. */
    private final Vec3 fwd, sd;

    OpeningFour(SceneCtx c, HelvarOpening.Part part) {
        super(c);
        this.part = part;
        this.who = Math.max(0, part.player());
        this.plan = HelvarOpeningMoves.plan(who);
        this.fwd = front.scale(-1);
        this.sd = right;
    }

    @Override
    float from() {
        return part.from;
    }

    @Override
    float to() {
        return part.to;
    }

    private float local(float s) {
        return s - part.from;
    }

    private Vec3 spot() {
        return OpeningKit.onGround(a);
    }

    /** Where they stand at slot tick {@code u}. */
    private Vec3 player(float u) {
        double[] p = HelvarOpeningMoves.place(plan, Math.max(FACE, u));
        return OpeningKit.onGround(HelvarOpeningMoves.at(a, front, p[0], p[1]));
    }

    /** A foe's body now (the real one), or where it was put if it is gone. */
    private Vec3 foe(int i) {
        Entity e = OpeningKit.cast("foe" + i);
        if (e != null) return e.getPosition(Minecraft.getInstance().getFrameTime());
        var f = plan.foes()[i];
        return OpeningKit.onGround(HelvarOpeningMoves.at(a, front, f.ahead(), f.side()));
    }

    /** The attack they are on or about to make at {@code u} (the next one between attacks). */
    private Move aimed(float u) {
        Move best = null;
        for (Move m : plan.moves()) {
            best = m;
            if (u < m.hit()) break;
        }
        return best;
    }

    /** The way they face in the fight: at the foes of the attack they are on. */
    private float yaw(float u, Vec3 p) {
        Move m = aimed(u);
        Vec3 sum = Vec3.ZERO;
        for (int i : m.foes()) sum = sum.add(foe(i));
        Vec3 d = sum.scale(1.0 / m.foes().length).subtract(p);
        if (d.horizontalDistanceSqr() < 0.25 || u >= HERO) d = fwd;
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    private int moveIndex(float u) {
        int i = -1;
        for (Move m : plan.moves()) if (u >= m.at()) i++;
        return i;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    Shot shot(float s) {
        float u = local(s);
        Vec3 p = spot();
        Vec3 head = p.add(0, 1.62, 0);
        if (u < CARD) {
            float k = smooth(u / CARD);
            Vec3 eye = p.add(front.scale(2.4 - 0.2 * k)).add(right.scale(0.55 - 0.9 * k)).add(0, Mth.lerp(k, 0.25, 1.75), 0);
            return shot(eye, p.add(0, Mth.lerp(k, 0.35, 1.6), 0), 46, Mth.lerp(k, 6, -3));
        }
        if (u < BLADE) {
            // their weapon in its pose, from its own side (their right), creeping in
            float k = smooth((u - CARD) / (BLADE - CARD));
            Vec3 eye = p.add(front.scale(2.6 - 0.5 * k)).add(right.scale(1.3)).add(0, 1.45, 0);
            return shot(eye, p.add(right.scale(0.35)).add(0, 1.25, 0), 44, -6);
        }
        if (u < FACE) {
            float k = smooth((u - BLADE) / (FACE - BLADE));
            return shot(head.add(front.scale(2.1 - 0.4 * k)).add(right.scale(0.3)).add(0, 0.05, 0), head.add(0, -0.05, 0), 40, 2);
        }
        Vec3 q = player(u);
        Vec3 chest = q.add(0, 1.1, 0);
        if (u >= HERO) {
            float k = smooth((u - HERO) / (part.to - part.from - HERO));
            return inside(q.add(fwd.scale(4.4 - 1.6 * k)).add(sd.scale(-1.0 + 0.3 * k)).add(0, 0.35 + 0.2 * k, 0), q.add(0, 1.6, 0), 56 - 9 * k, 3);
        }
        int i = moveIndex(u);
        if (i < 0) {
            // the charge: low over their shoulder, the foes coming on beyond them
            return inside(q.subtract(fwd.scale(3.4)).add(sd.scale(1.3)).add(0, 1.0, 0), q.add(fwd.scale(4)).add(0, 1.2, 0), 64, -3);
        }
        Move m = plan.moves()[i];
        float end = i + 1 < plan.moves().length ? plan.moves()[i + 1].at() : HERO;
        float k = smooth(Mth.clamp((u - m.at()) / Math.max(1, end - m.at()), 0, 1));
        if (m.thrown()) {
            // wide and to the side: the blade's whole flight in the frame
            return inside(q.add(sd.scale(6.2 - k)).subtract(fwd.scale(1.5)).add(0, 2.2, 0), q.add(fwd.scale(4)).add(0, 1.2, 0), 68, 0);
        }
        return switch ((i + who) % 5) {
            case 0 -> inside(q.add(sd.scale(4.6 - 0.8 * k)).add(fwd.scale(0.6)).add(0, 1.4, 0), chest.add(fwd.scale(1.2)), 56, 0);
            case 1 -> inside(q.add(sd.scale(-3.6)).add(fwd.scale(2.2 + 0.4 * k)).add(0, 0.5, 0), q.add(0, 1.3, 0), 62, -5);
            case 2 -> inside(q.subtract(fwd.scale(2.5)).add(sd.scale(-2.5)).add(0, 5.0 - 1.2 * k, 0), q.add(fwd.scale(1.5)).add(0, 0.5, 0), 60, 4);
            case 3 -> inside(q.subtract(fwd.scale(3.2 - 0.6 * k)).add(sd.scale(1.2)).add(0, 0.9, 0), q.add(fwd.scale(3)).add(0, 1.0, 0), 62, -3);
            default -> inside(round(q, Mth.lerp(k, 60, -40), 4.2, 1.5), chest, 58, 0);
        };
    }

    /** On their card nothing of the world; in the fight, a foe that would stand between the camera and them. */
    @Override
    boolean hides(float s, Entity e) {
        if (!OpeningKit.onStage(e)) return true;
        float u = local(s);
        if (u < FACE) return true;
        Vec3 eye = shot(s).eye(), q = player(u).add(0, 1.0, 0), at = e.position().add(0, e.getBbHeight() * 0.5, 0);
        Vec3 d = q.subtract(eye);
        double len = d.length();
        if (len < 0.01) return false;
        // right against the lens: a wall of a body filling the frame
        if (at.distanceTo(eye) < 2.2) return true;
        double along = at.subtract(eye).dot(d) / len;
        if (along < 0.3 || along > len - 1.0) return false;
        double off = at.subtract(eye.add(d.scale(along / len))).length();
        return off < 0.6 + e.getBbWidth() * 0.5;
    }

    // ------------------------------------------------------------------ the bodies

    @Override
    void render(float s, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        float u = local(s);
        String name = OpeningKit.CAST[who];
        int col = OpeningKit.COLOR[who];
        Vec3 p = spot();
        PlayerActor actor = PlayerActor.get(name);
        if (u < FACE) {
            // the card: a field of their colour, them lit full and turning, their weapon in its own pose from the blade's cut
            // close round them, inside the nearest ground and the foes waiting beyond
            OpeningKit.backdrop(p, 3.4, OpeningKit.shade(col, 0.62F), OpeningKit.shade(col, 0.16F), ps, buffers, cam);
            float yaw = c.yaw + (u < CARD ? Mth.lerp(smooth(u / CARD), -38, 12) : u < BLADE ? 12 : 0);
            boolean held = u >= CARD && u < BLADE;
            ActorPose pose = held && plan.pose() == null ? OpeningKit.BLADE_UP : null;
            if (actor != null) ActorSwing.set(actor, held ? plan.pose() : null, u);
            OpeningKit.player(name, p, yaw, s, 0, 0, -1, pose, u >= BLADE ? 0 : -8, u >= BLADE ? -2 : 4, 0, 0xF000F0, ps, buffers, cam);
            if (actor != null) ActorSwing.set(actor, null, 0);
            HelvarFx.light(ps, buffers, cam, p.add(front.scale(-1.2)).add(0, 1.3, 0), 4.5F, HelvarFx.argbA(OpeningKit.shade(col, 1.4F), 0.45F), HelvarFx.GLOW, 0);
            buffers.endBatch();
            return;
        }
        Vec3 q = player(u);
        float yaw = yaw(u, q);
        Move m = HelvarOpeningMoves.moveAt(plan, u);
        if (actor != null) {
            if (m != null) ActorSwing.set(actor, m.anim(), (u - m.at()) * m.rate());
            else ActorSwing.set(actor, plan.pose(), u);
            actor.block(u >= plan.blockFrom() && u < plan.blockTo());
        }
        // the Tempest in flight: out of their hand till it is back
        Move flying = flying(u);
        ItemStack held = actor != null ? actor.getMainHandItem() : ItemStack.EMPTY;
        if (actor != null && flying != null) actor.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        double moved = q.distanceTo(player(u - 1));
        boolean running = moved > 0.08 && !HelvarOpeningMoves.blinking(plan, u);
        try {
            OpeningKit.player(name, q, yaw, s, s * 0.7F, running ? 1.4F : 0, -1, null, 0, 4, 0, OpeningKit.light(q, 9), ps, buffers, cam);
        } finally {
            if (actor != null) {
                if (flying != null) actor.setItemSlot(EquipmentSlot.MAINHAND, held);
                ActorSwing.set(actor, null, 0);
                actor.block(false);
            }
        }
        if (flying != null) chakram(u, flying, q, yaw, held, ps, buffers, cam, col);
        if (HelvarOpeningMoves.blinking(plan, u)) shadow(u, ps, buffers, cam, col);
        // a blow taken on the shield: sparks off it
        if (plan.blockTo() > plan.blockFrom()) {
            float bang = u - (plan.blockFrom() + 5);
            if (bang >= 0 && bang < 5) {
                Vec3 face = q.add(Vec3.directionFromRotation(0, yaw).scale(0.7)).add(0, 1.2, 0);
                HelvarFx.light(ps, buffers, cam, face, 1.2F * (1 - bang / 5F), HelvarFx.argbA(0xFFF1C0, 0.9F * (1 - bang / 5F)), HelvarFx.FLARE, bang);
                buffers.endBatch();
            }
        }
        for (Move mv : plan.moves()) {
            float age = u - mv.hit();
            if (age < -1 || age > 8) continue;
            // where it lands: on its foes
            Vec3 at = Vec3.ZERO;
            for (int i : mv.foes()) at = at.add(foe(i));
            at = at.scale(1.0 / mv.foes().length).add(0, 1.2, 0);
            float k = 1 - Mth.clamp(age / 6F, 0, 1);
            HelvarFx.light(ps, buffers, cam, at, 1.8F * k, HelvarFx.argbA(OpeningKit.shade(col, 1.6F), 0.85F * k), HelvarFx.FLARE, age * 0.3F);
            buffers.endBatch();
            // a spin's ring along the ground
            if (mv.anim().contains("spin") && age >= 0 && age < 12) {
                var g = buffers.getBuffer(CineRenderTypes.glow());
                double rad = 0.8 + age * 0.55;
                Draw.ring(g, ps, cam, q.add(0, 0.08, 0), rad, rad + 0.7, 48, Draw.argb(0.6F * (1 - age / 12F), ((col >> 16) & 255) / 255F, ((col >> 8) & 255) / 255F, (col & 255) / 255F), 0);
                buffers.endBatch(CineRenderTypes.glow());
            }
        }
    }

    /** The thrown attack whose blade is out of the hand at {@code u}, or null. */
    private Move flying(float u) {
        for (Move m : plan.moves()) if (m.thrown() && u >= release(m) && u < m.hit() + RETURN) return m;
        return null;
    }

    /** When a throw lets go: two thirds of the way from the attack's start to its first foe. */
    private static float release(Move m) {
        return m.at() + (m.hit() - m.at()) * 0.6F;
    }

    /** The Tempest spinning flat through its foes, one after another, and back to the hand, a trail of their colour behind it. */
    private void chakram(float u, Move m, Vec3 q, float yaw, ItemStack stack, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, int col) {
        Vec3 dir = Vec3.directionFromRotation(0, yaw), side = new Vec3(-dir.z, 0, dir.x);
        Vec3 hand = q.add(dir.scale(0.4)).add(side.scale(0.4)).add(0, 1.3, 0);
        List<Vec3> way = new ArrayList<>();
        way.add(hand);
        for (int i : m.foes()) way.add(foe(i).add(0, 1.1, 0));
        float r0 = release(m);
        // out along its foes until it lands on the last, then home
        java.util.function.Function<Float, Vec3> at = t -> {
            if (t >= m.hit()) return way.get(way.size() - 1).lerp(hand, smooth((t - m.hit()) / RETURN));
            float k = Mth.clamp((t - r0) / (m.hit() - r0), 0, 1) * (way.size() - 1);
            int seg = Math.min(way.size() - 2, (int) k);
            return way.get(seg).lerp(way.get(seg + 1), k - seg);
        };
        Vec3 now = at.apply(u);
        var g = buffers.getBuffer(CineRenderTypes.glow());
        int core = Draw.argb(0.8F, ((col >> 16) & 255) / 255F, ((col >> 8) & 255) / 255F, (col & 255) / 255F);
        for (int j = 0; j < 6; j++) {
            Vec3 a0 = at.apply(Math.max(r0, u - j * 0.6F)), a1 = at.apply(Math.max(r0, u - (j + 1) * 0.6F));
            if (a0.distanceToSqr(a1) > 1e-4) Draw.strip(g, ps, cam, a0, a1, 0.22 * (1 - j / 6.0), core, 0);
        }
        buffers.endBatch(CineRenderTypes.glow());
        if (stack.isEmpty()) return;
        ps.pushPose();
        ps.translate(now.x - cam.x, now.y - cam.y, now.z - cam.z);
        ps.mulPose(Axis.YP.rotationDegrees(-yaw));
        ps.mulPose(Axis.XP.rotationDegrees(90));
        ps.mulPose(Axis.ZP.rotationDegrees(u * 70F));
        ps.scale(1.3F, 1.3F, 1.3F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, 0xF000F0, OverlayTexture.NO_OVERLAY, ps, buffers,
                Minecraft.getInstance().level, 0);
        ps.popPose();
        buffers.endBatch();
    }

    /** A blink: a streak of shadow from where they were to where they land, and a puff at each end. */
    private void shadow(float u, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, int col) {
        Vec3 from = player(u - 2).add(0, 1.0, 0), to = player(u + 2).add(0, 1.0, 0);
        var g = buffers.getBuffer(CineRenderTypes.glow());
        Draw.strip(g, ps, cam, from, to, 0.9, Draw.argb(0.55F, 0.35F, 0.12F, 0.6F), 0);
        Draw.strip(g, ps, cam, from, to, 0.25, Draw.argb(0.8F, ((col >> 16) & 255) / 255F, ((col >> 8) & 255) / 255F, (col & 255) / 255F), 0);
        buffers.endBatch(CineRenderTypes.glow());
        HelvarFx.light(ps, buffers, cam, from, 1.4F, HelvarFx.argbA(0x3A1050, 0.6F), HelvarFx.GLOW, 0);
        HelvarFx.light(ps, buffers, cam, to, 1.4F, HelvarFx.argbA(0x6A30C0, 0.6F), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    @Override
    void tick(int s) {
        float u = local(s);
        Vec3 q = player(u);
        for (Move m : plan.moves()) {
            // the weapon's own swing sound as it comes round, and the blow as it lands
            if (Math.round(m.at() + 2) == Math.round(u)) CineSound.at(m.sound(), q.add(0, 1, 0), 1.0F, m.pitch());
            if (Math.round(m.hit()) == Math.round(u)) CineSound.at("minecraft:entity.player.attack.strong", q.add(0, 1, 0), 1.0F, 0.8F);
        }
        if (plan.blockTo() > plan.blockFrom() && Math.round(plan.blockFrom() + 5) == Math.round(u))
            CineSound.at("minecraft:item.shield.block", q.add(0, 1, 0), 1.0F, 0.9F);
    }

    @Override
    void hud(float s, GuiGraphics g, int w, int h) {
        float u = local(s);
        int col = OpeningKit.COLOR[who];
        for (float e : new float[]{0, CARD, BLADE, FACE}) {
            float d = u - e;
            if (d >= 0 && d < 3) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.45F * (1 - d / 3F));
        }
        // each blow: an impact frame and speed lines in their colour
        for (Move m : plan.moves()) {
            float d = u - m.hit();
            if (d >= 0 && d < 1.5F) OpeningKit.wash(g, w, h, 0xFFFFFF, 0.4F);
            if (d >= -2 && d < 7) OpeningKit.speedLines(g, w, h, 0.5F * (1 - Math.max(0, d) / 7F), OpeningKit.shade(col, 1.3F), (long) s);
        }
        if (HelvarOpeningMoves.blinking(plan, u)) OpeningKit.speedLines(g, w, h, 0.7F, 0x6A30C0, (long) s);
        OpeningKit.wash(g, w, h, col, 0.35F * ramp(u, part.to - part.from - 7, part.to - part.from - 2));
    }

    @Override
    CineScript.Fog fog(float s) {
        return null;
    }
}
