package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The War Tableau's client half ({@code /groid boss helvar tableau}): his throne hall, in the dark. Helvar sits (his own seated
 * pose, head up, visor lit) on the throne the scene draws; cold light behind him, soul-light drifting over the field, a heavy fog the
 * colour of the dark. No camera: the player's own is kept, so a panorama (a cube of stills turned on the spot) can be taken from it.
 */
public final class HelvarTableauScript implements CineScript, HelvarStage.Acting {
    private static final float THRONE_SCALE = 1.6F;

    @Nullable
    private UnderworldKnightEntity him(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? h : null;
    }

    private Vec3 eyes(SceneCtx c) {
        UnderworldKnightEntity h = him(c);
        return h != null ? HelvarStage.eyes(h) : c.anchor.add(0, 6.2, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        return null;
    }

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        // seated on the throne, as his own animation has him; the head up, looking down his field
        HelvarAnims.Frame f = HelvarAnims.Frame.of("intro_animation", 0);
        f.breathe(time, 0.9F);
        return f;
    }

    @Override
    public float glow(SceneCtx c, float time) {
        return 0.5F;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        RandomSource rnd = c.random(t);
        UnderworldKnightEntity me = him(c);
        if (me != null) me.noCulling = true;          // his body is drawn well away from his feet: never culled by them
        // the air of the field: soul-light and ash drifting all round the viewer
        Vec3 cam = mc.player.position();
        for (int i = 0; i < 3; i++) {
            Vec3 p = cam.add((rnd.nextDouble() - 0.5) * 90, rnd.nextDouble() * 18 - 2, (rnd.nextDouble() - 0.5) * 90);
            Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.04, 0.02 + rnd.nextDouble() * 0.03, (rnd.nextDouble() - 0.5) * 0.04),
                    rnd.nextFloat() < 0.6F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11), 120, 0.14F + rnd.nextFloat() * 0.1F, 0xFFFFFF, 0.55F);
        }
        // and over the dais, thicker: what rises off him
        if (t % 2 == 0) {
            Vec3 p = c.at(rnd.nextDouble() * 6 - 1, (rnd.nextDouble() - 0.5) * 16, rnd.nextDouble() * 4);
            Ember.drift(p, new Vec3(0, 0.04 + rnd.nextDouble() * 0.04, 0), "minecraft:soul_fire_flame", 110, 0.2F, 0xFFFFFF, 0.6F);
        }
    }

    /** The night taken away: a black box round the whole field (no sky, no stars, no moon), as in the opening. The ground is left. */
    private static void blackout(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a) {
        var vc = buffers.getBuffer(net.minecraft.client.renderer.RenderType.debugQuads());
        int k = 0xFF000000;
        double r = 170, y0 = a.y - 70, y1 = a.y + 150;
        Vec3 f00 = new Vec3(a.x - r, y0, a.z - r), f10 = new Vec3(a.x + r, y0, a.z - r), f11 = new Vec3(a.x + r, y0, a.z + r), f01 = new Vec3(a.x - r, y0, a.z + r);
        Vec3 up = new Vec3(0, y1 - y0, 0);
        Vec3 c00 = f00.add(up), c10 = f10.add(up), c11 = f11.add(up), c01 = f01.add(up);
        Draw.quad(vc, pose, cam, c00, c10, c11, c01, k, k, k, k);
        Draw.quad(vc, pose, cam, f00, f10, c10, c00, k, k, k, k);
        Draw.quad(vc, pose, cam, f10, f11, c11, c10, k, k, k, k);
        Draw.quad(vc, pose, cam, f11, f01, c01, c11, k, k, k, k);
        Draw.quad(vc, pose, cam, f01, f00, c00, c01, k, k, k, k);
        buffers.endBatch(net.minecraft.client.renderer.RenderType.debugQuads());
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Vec3 a = c.anchor;
        Vec3 e = eyes(c);
        blackout(pose, buffers, cam, a);
        // his throne
        HelvarFx.throne(pose, buffers, cam, a.add(c.front.scale(1.5 * THRONE_SCALE)), c.front, THRONE_SCALE, 1, 9);
        // his visor: two cold points and the glow they make
        Vec3 side = c.right.scale(0.34);
        Vec3 front = c.front.scale(0.45);
        float flicker = 0.9F + 0.1F * Mth.sin(c.time(partial) * 0.31F) * Mth.sin(c.time(partial) * 0.11F);
        HelvarFx.light(pose, buffers, cam, e.add(front).add(side), 0.7F, HelvarFx.argbA(0x7FE8FF, 0.95F * flicker), HelvarFx.FLARE, 0);
        HelvarFx.light(pose, buffers, cam, e.add(front).subtract(side), 0.7F, HelvarFx.argbA(0x7FE8FF, 0.95F * flicker), HelvarFx.FLARE, 0);
        HelvarFx.light(pose, buffers, cam, e.add(front), 3.4F, HelvarFx.argbA(0x38B8FF, 0.26F * flicker), HelvarFx.GLOW, 0);
        // cold light behind the throne, so its height and his shape stand against the night
        Vec3 back = a.add(c.front.scale(-1.5)).add(0, 9, 0);
        HelvarFx.light(pose, buffers, cam, back, 26F, HelvarFx.argbA(0x1C6CB0, 0.14F), HelvarFx.GLOW, 0);
        HelvarFx.light(pose, buffers, cam, a.add(0, 3.5, 0), 12F, HelvarFx.argbA(0x38B8FF, 0.1F), HelvarFx.GLOW, 0);
        HelvarFx.light(pose, buffers, cam, a.add(c.front.scale(2)).add(0, 15, 0), 8F, HelvarFx.argbA(0x7FE8FF, 0.07F), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        // the dark closes in a long way off: the field is seen, the horizon is not
        return new Fog(1, 70, 0.003F, 0.007F, 0.009F);
    }
}
