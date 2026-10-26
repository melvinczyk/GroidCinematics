package com.groid.cinematics.compat.cataclysm.leviathan.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity;
import com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Half its health (see {@link LeviathanBeats.Phase}): the Titan's own meltdown animation, held at its start while the water goes
 * black from the edges and doors tear open all round it; it speaks; then the meltdown runs and it blazes abyssal violet.
 */
public final class LeviathanPhaseScript implements CineScript {
    private static final int ABYSS = 0x7A4CFF;
    private final LeviathanBeats.Phase b = new LeviathanBeats.Phase();

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static Vec3 facing(@Nullable The_Leviathan_Entity e, SceneCtx c) {
        return e == null ? c.front : Vec3.directionFromRotation(0, e.getYRot());
    }

    /** The camera's orbit runs from 35 to -40 degrees off its front ({@link #shot}): whether {@code dir} is within 25 degrees of that arc. */
    private static boolean onOrbit(Vec3 dir, Vec3 front) {
        for (int ang = -40; ang <= 35; ang += 5) {
            if (dir.dot(front.yRot((float) Math.toRadians(ang))) > Math.cos(Math.toRadians(25))) return true;
        }
        return false;
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        The_Leviathan_Entity e = c.subject() instanceof The_Leviathan_Entity l ? l : null;
        Vec3 base = e != null ? e.position() : c.anchor, f = facing(e, c);
        Vec3 mid = base.add(0, 2, 0);
        // one slow orbit in front of it, drawing in as it speaks and blazes
        double k = t / (double) b.end;
        double ang = Math.toRadians(Mth.lerp((float) k, 35, -40));
        double r = t < b.release ? Mth.lerp(ramp(t, 0, b.release), 26, 17) : Mth.lerp(ramp(t, b.release, b.release + 120), 17, 22);
        double h = Mth.lerp(ramp(t, 0, b.release), -1, 3);
        Vec3 eye = mid.add(f.yRot((float) ang).scale(r)).add(0, h, 0);
        return new Shot(eye, mid.add(f.scale(4)), 62 - 8 * ramp(t, b.dark, b.release), 0, t <= 0);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        The_Leviathan_Entity e = c.subject() instanceof The_Leviathan_Entity l ? l : null;
        Vec3 base = e != null ? e.position() : c.anchor, f = facing(e, c);
        RandomSource rnd = c.random(t);
        Vec3 head = base.add(f.scale(6)).add(0, 1, 0);
        CineFx.vignette(0.55F);
        LeviathanFx.bubbles(base, 14, base.y - 8, 16, 2, rnd);
        if (t == 0) {
            LeviathanFx.flat("cataclysm:leviathan_hurt", 1.0F, 0.5F);
            CineFx.shake(base, 60, 0.5F, 20);
        }
        if (t % 40 == 8) LeviathanFx.flat("minecraft:entity.warden.heartbeat", 1.1F, 0.45F);
        if (t == b.doors) {
            // doors tearing open all round it, one after another; none on the side the camera orbits through (one would fill the frame)
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6;
                Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
                if (onOrbit(dir, f)) continue;
                LeviathanFx.portal(base.add(dir.scale(24)).add(0, 3 + (i % 2) * 6, 0), (float) Math.toDegrees(a) + 90, 260);
            }
            LeviathanFx.flat("cataclysm:portal_abyss_blast", 1.4F, 0.5F);
            CineFx.shake(base, 80, 0.9F, 30);
        }
        if (t >= b.doors && t < b.release && t % 4 == 0) LeviathanFx.burst(ParticleTypes.REVERSE_PORTAL, base.add((rnd.nextDouble() - 0.5) * 40, (rnd.nextDouble() - 0.5) * 16 + 4, (rnd.nextDouble() - 0.5) * 40), 6, 0.3, rnd);
        if (t == b.line) CineSound.line(LeviathanBeats.BANK, "phase_take", head, LeviathanWakeScript.NAME, LeviathanWakeScript.NAME_COLOR);
        if (t == b.release) {
            // its meltdown: violet through the whole sea
            CineFx.flash(0xC8B0FF, 0.55F, 0.07F);
            CineFx.shake(base, 90, 1.3F, 50);
            LeviathanFx.flat("cataclysm:leviathan_roar", 1.6F, 0.55F);
            LeviathanFx.flat("minecraft:entity.generic.explode", 1.0F, 0.5F);
            LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, base.add(0, 1, 0), 200, 1.4, rnd);
            for (int i = 0; i < 5; i++) LeviathanFx.particle(ParticleTypes.SONIC_BOOM, head.add(f.scale(i * 2)), Vec3.ZERO);
        }
        if (t > b.release && t < b.release + 90) {
            if (t % 3 == 0) LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, base.add((rnd.nextDouble() - 0.5) * 12, (rnd.nextDouble() - 0.5) * 6, (rnd.nextDouble() - 0.5) * 12), 10, 0.3, rnd);
            if (t % 10 == 0) LeviathanFx.at("cataclysm:leviathan_idle", base, 8, 0.5F);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.leviathan.phase2"), Component.empty(), 0xE0D0FF, ABYSS, 12, 46, 20, 3.4F));
            CineSound.sting();
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // black from the edges as the doors open, violet-lit once the meltdown runs, clearing at the end
        float dark = ramp(time, b.dark, b.doors + 20) * (1F - ramp(time, b.release, b.release + 8));
        float blaze = ramp(time, b.release, b.release + 8) * (1F - ramp(time, b.release + 90, b.end));
        if (dark >= blaze) return new Fog(Math.max(0.2F, dark), Mth.lerp(dark, 52, 30), 0.0F, 0.015F, 0.05F);
        return new Fog(blaze, 56, 0.16F, 0.05F, 0.3F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
