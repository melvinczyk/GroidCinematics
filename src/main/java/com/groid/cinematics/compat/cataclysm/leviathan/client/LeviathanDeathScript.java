package com.groid.cinematics.compat.cataclysm.leviathan.client;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity;
import com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Its end (see {@link LeviathanBeats.Death}): the Titan sinks and its last pose is held while the Deep speaks over it; the
 * light of the seals (Helvar's blue, Scylla's gold) rises off it, the water clears, and the sea is quiet.
 */
public final class LeviathanDeathScript implements CineScript {
    private final LeviathanBeats.Death b = new LeviathanBeats.Death();
    /** Where it lay (it is removed before the scene ends). */
    @Nullable private Vec3 lay;
    private Vec3 layFront = new Vec3(0, 0, 1);

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        The_Leviathan_Entity e = c.subject() instanceof The_Leviathan_Entity l ? l : null;
        if (e != null && !e.isRemoved()) {
            lay = e.position();
            layFront = Vec3.directionFromRotation(0, e.getYRot());
        }
        if (lay == null) return null;
        Vec3 mid = lay.add(0, 1.5, 0), f = layFront;
        // one slow orbit, drawing back and rising as the sea clears
        double k = t / (double) b.end;
        double ang = Math.toRadians(Mth.lerp((float) k, 55, -30));
        double r = Mth.lerp(ramp(t, 0, b.end), 18, 34);
        double h = Mth.lerp(ramp(t, 0, b.end), 1, 12);
        return new Shot(mid.add(f.yRot((float) ang).scale(r)).add(0, h, 0), mid, 62 - 6 * (float) k, 0, t <= 0);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null || lay == null && c.subject() == null) return;
        RandomSource rnd = c.random(t);
        Vec3 at = lay != null ? lay : c.anchor, f = layFront;
        CineFx.vignette(t < b.clear ? 0.5F : 0.25F);
        if (t == 0) {
            LeviathanFx.flat("cataclysm:leviathan_defeat", 1.2F, 0.7F);
            CineFx.shake(at, 70, 1.0F, 40);
            LeviathanFx.burst(ParticleTypes.DRAGON_BREATH, at.add(0, 2, 0), 160, 1.0, rnd);
        }
        LeviathanFx.bubbles(at, 12, at.y - 4, 12, 2 + (t < b.line ? 4 : 0), rnd);
        if (t == b.line) CineSound.line(LeviathanBeats.BANK, "end_return", at.add(0, 3, 0), LeviathanWakeScript.NAME, LeviathanWakeScript.NAME_COLOR);
        // the seals' light rising off it: blue and gold, ever more
        if (t >= b.line && t < b.release) {
            int n = 1 + (int) (4 * ramp(t, b.line, b.clear));
            for (int i = 0; i < n; i++) {
                Vec3 p = at.add((rnd.nextDouble() - 0.5) * 14, (rnd.nextDouble() - 0.5) * 3, (rnd.nextDouble() - 0.5) * 14);
                LeviathanFx.particle(rnd.nextBoolean() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.WAX_ON, p, new Vec3(0, 0.06 + rnd.nextDouble() * 0.08, 0));
            }
            if (t % 3 == 0) LeviathanFx.particle(ParticleTypes.END_ROD, at.add((rnd.nextDouble() - 0.5) * 10, 0, (rnd.nextDouble() - 0.5) * 10), new Vec3(0, 0.1, 0));
        }
        if (t == b.clear) {
            LeviathanFx.flat("minecraft:block.beacon.deactivate", 1.0F, 0.6F);
            LeviathanFx.flat("minecraft:entity.player.levelup", 0.5F, 0.5F);
            for (int i = 0; i < 3; i++) LeviathanFx.particle(ParticleTypes.SONIC_BOOM, at.add(0, 1 + i * 3, 0), Vec3.ZERO);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.leviathan.death"), Component.empty(), 0xCFFFFF, 0x1488A0, 18, 60, 30, 3.8F));
            LeviathanFx.flat("minecraft:block.bell.resonate", 0.7F, 0.5F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // dark and heavy as it falls, clearing to a clean bright sea
        float clear = ramp(time, b.clear - 20, b.title + 40);
        return new Fog(1F, Mth.lerp(clear, 34, 120), Mth.lerp(clear, 0.01F, 0.08F), Mth.lerp(clear, 0.05F, 0.38F), Mth.lerp(clear, 0.1F, 0.5F));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
