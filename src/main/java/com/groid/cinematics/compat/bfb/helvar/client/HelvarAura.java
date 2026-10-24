package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

/**
 * Helvar's presence in the fight itself, not only in his scenes: his visor burns (a flare that throbs), soul-fire leaks
 * off his shoulders and blade, and once he has risen (his second life) a crown of soul-fire stands over his helm and the
 * floor under him smokes. Drawn for every Helvar near the camera (after particles), wisps spawned on the client tick.
 */
public final class HelvarAura {
    private static final RandomSource RND = RandomSource.create();

    private HelvarAura() {}

    public static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        // the opening hides the world's Helvar and stages its own: none of his fight's aura on the hidden one
        var sc = com.groid.cinematics.cinema.client.ClientScenes.ctx();
        if (sc != null && sc.key.startsWith(com.groid.cinematics.compat.bfb.helvar.HelvarOpening.KEY)) return;
        float time = mc.level.getGameTime() + partial;
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof UnderworldKnightEntity h) || h.isRemoved() || h.distanceToSqr(cam) > 96 * 96) continue;
            if (!(mc.getEntityRenderDispatcher().getRenderer(h) instanceof HelvarRenderer)) continue;
            boolean risen = h.isTransformed();
            if (HelvarRenderer.echo(h)) {
                // the Echo: a column of souls going up off him, and a cold light on the floor
                for (int i = 0; i < 2; i++) {
                    Vec3 p = h.position().add((RND.nextFloat() - 0.5) * 1.6, RND.nextFloat() * 2.6, (RND.nextFloat() - 0.5) * 1.6);
                    if (RND.nextInt(3) == 0) mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL, p.x, p.y, p.z, 0, 0.04, 0);
                }
                float pulse = 0.7F + 0.3F * Mth.sin(time * 0.12F);
                HelvarFx.light(pose, buffers, cam, h.position().add(0, 1.3, 0), 6.5F * pulse, HelvarFx.argbA(0x6FE0FF, 0.16F), HelvarFx.GLOW, 0);
                // the souls he keeps, turning slowly round him, and his seal faint under his feet
                Vec3 ch = HelvarStage.chest(h);
                com.groid.cinematics.helvar.client.HelvarFxDraw.orbitFaces(buffers, pose, cam, ch, 2.4, time, 7, 0.3, 0.04, 0.55F, h.getId());
                com.groid.cinematics.helvar.client.HelvarFxDraw.orbitFaces(buffers, pose, cam, ch.add(0, 1.4, 0), 1.7, time, 5, -0.6, -0.06, 0.45F, h.getId() + 3);
                com.groid.cinematics.helvar.client.HelvarFxDraw.seal(buffers, pose, cam, h.position().add(0, 0.05, 0), 3.0, time * 0.008, 0x4FB4FF, 0.35F * pulse);
            }
            float throb = 0.75F + 0.25F * Mth.sin(time * 0.21F + h.getId()) * Mth.sin(time * 0.13F);
            Vec3 eyes = HelvarStage.eyes(h);
            HelvarFx.light(pose, buffers, cam, eyes, (risen ? 1.25F : 0.85F) * throb, HelvarFx.argbA(0x7FF0FF, 0.55F * throb), HelvarFx.FLARE, time * 0.01F);
            HelvarFx.light(pose, buffers, cam, eyes, 2.6F, HelvarFx.argbA(0x1E8CFF, 0.16F * throb), HelvarFx.GLOW, 0);
            if (risen) {
                Vec3 head = HelvarStage.head(h).add(0, 0.9, 0);
                for (int i = 0; i < 7; i++) {
                    double a = time * 0.02 + i * Math.PI * 2 / 7;
                    Vec3 p = head.add(Math.cos(a) * 0.75, 0.25 + 0.2 * Mth.sin(time * 0.3F + i), Math.sin(a) * 0.75);
                    HelvarFx.light(pose, buffers, cam, p, 0.42F + 0.12F * Mth.sin(time * 0.5F + i * 2), HelvarFx.argbA(0x52E4FF, 0.7F), HelvarFx.GLOW, 0);
                }
                Vec3 feet = h.position().add(0, 0.2, 0);
                HelvarFx.light(pose, buffers, cam, feet, 4.5F, HelvarFx.argbA(0x1060FF, 0.12F * throb), HelvarFx.GLOW, 0);
            }
        }
        buffers.endBatch();
    }

    public static void tick() {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || mc.player == null) return;
        var sc = com.groid.cinematics.cinema.client.ClientScenes.ctx();
        if (sc != null && sc.key.startsWith(com.groid.cinematics.compat.bfb.helvar.HelvarOpening.KEY)) return;
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof UnderworldKnightEntity h) || h.isRemoved() || h.distanceToSqr(mc.player) > 64 * 64) continue;
            if (h.getBossPhase() == -1) continue;
            boolean risen = h.isTransformed();
            int n = risen ? 3 : 1;
            for (int i = 0; i < n; i++) {
                if (RND.nextFloat() > (risen ? 0.9F : 0.5F)) continue;
                Vec3 p = HelvarStage.chest(h).add((RND.nextFloat() - 0.5) * 2.4, RND.nextFloat() * 1.6, (RND.nextFloat() - 0.5) * 2.4);
                Ember.drift(p, new Vec3(0, 0.03 + RND.nextFloat() * 0.03, 0), "minecraft:soul_fire_flame", 26, 0.16F, 0xFFFFFF, 0.8F);
            }
            if (RND.nextFloat() < (risen ? 0.6F : 0.25F)) {
                Vec3 a = HelvarStage.hilt(h), b = HelvarStage.tip(h);
                Ember.drift(a.lerp(b, RND.nextFloat()), new Vec3(0, 0.02, 0), "minecraft:soul_fire_flame", 16, 0.12F, 0xFFFFFF, 0.9F);
            }
            if (risen && RND.nextFloat() < 0.4F) {
                double ang = RND.nextDouble() * Math.PI * 2, r = 1 + RND.nextDouble() * 2.5;
                Ember.drift(h.position().add(Math.cos(ang) * r, 0.1, Math.sin(ang) * r), new Vec3(0, 0.012, 0),
                        "minecraft:big_smoke_" + RND.nextInt(12), 50, 0.7F, 0x203848, 0.45F);
            }
        }
    }
}
