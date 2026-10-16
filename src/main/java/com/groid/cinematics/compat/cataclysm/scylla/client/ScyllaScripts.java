package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.groid.cinematics.compat.cataclysm.scylla.ScyllaBeats;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Registers Scylla's scene scripts, and holds what they share. */
public final class ScyllaScripts {
    private ScyllaScripts() {}

    public static void register() {
        ClientScenes.register(ScyllaBeats.WAKE, ScyllaWakeScript::new);
        ClientScenes.register(ScyllaBeats.TIDE, () -> new ScyllaPhaseScript(false));
        ClientScenes.register(ScyllaBeats.DEEP, () -> new ScyllaPhaseScript(true));
        ClientScenes.register(ScyllaBeats.DEATH, ScyllaDeathScript::new);
        ClientScenes.register(ScyllaBeats.LAB, ScyllaLabScript::new);
    }

    /** What every Scylla scene tracks and does the same way. */
    abstract static class Base implements CineScript {
        static final Component NAME = Component.translatable("cine.groidcinematics.scylla.name");
        /** Sea-glass: her subtitles, her titles. */
        static final int COLOR = 0x9FE0EA, PEARL = 0xF4EFE6, ABYSS = 0x2A1E5A, STORM = 0xA8E8FF;

        Vec3 base = Vec3.ZERO;
        double height = 4.5;
        Vec3 front = new Vec3(0, 0, 1);
        @Nullable Scylla_Entity boss;

        static float ramp(float t, float a, float z) {
            float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
            return k * k * (3 - 2 * k);
        }

        static double smooth(double k) {
            k = Mth.clamp(k, 0, 1);
            return k * k * (3 - 2 * k);
        }

        /** Works out where she stands (she is removed before some scenes end: the last place is kept). */
        void track(SceneCtx c) {
            front = c.front;
            if (base == Vec3.ZERO) base = c.anchor;
            boss = c.subject() instanceof Scylla_Entity e && !e.isRemoved() ? e : null;
            if (boss != null) {
                base = boss.position();
                height = Math.max(3, boss.getBbHeight());
            }
        }

        Vec3 chest() {
            return base.add(0, height * 0.6, 0);
        }

        Vec3 head() {
            return base.add(0, height * 0.85, 0);
        }

        /** Her own animation for {@code state}, started again every tick: held at its first frame while the scene plays. */
        void hold(int state) {
            if (boss == null || boss.getAttackState() != state) return;
            AnimationState s = switch (state) {
                case ScyllaBeats.SPAWN -> boss.SpawnAnimationState;
                case ScyllaBeats.ENCHANT_1 -> boss.Enchant1AnimationState;
                case ScyllaBeats.ENCHANT_2 -> boss.Enchant2AnimationState;
                default -> null;
            };
            if (s != null) s.start(boss.tickCount);
        }

        /**
         * The camera on an orbit round her: {@code keys} rows are {tick, angle (degrees from her front, towards you), radius, height
         * (above her chest), look height (above her chest), fov}, eased from row to row.
         */
        Shot orbit(int t, double[][] keys, boolean cut) {
            double[] p = keys[0];
            for (int i = 0; i + 1 < keys.length; i++) {
                if (t >= keys[i][0] && t < keys[i + 1][0]) {
                    double k = smooth((t - keys[i][0]) / (keys[i + 1][0] - keys[i][0]));
                    p = new double[keys[i].length];
                    for (int j = 0; j < p.length; j++) p[j] = Mth.lerp(k, keys[i][j], keys[i + 1][j]);
                    break;
                }
                if (t >= keys[i + 1][0]) p = keys[i + 1];
            }
            Vec3 c = chest();
            Vec3 eye = c.add(front.yRot((float) Math.toRadians(p[1])).scale(p[2])).add(0, p[3], 0);
            return new Shot(eye, c.add(0, p[4], 0), (float) p[5], 0, cut).asFree();
        }

        static boolean me(SceneCtx c) {
            return Minecraft.getInstance().level != null;
        }

        /** Rain over her arena, {@code n} drops a tick. */
        void weather(SceneCtx c, int n, boolean fog, net.minecraft.util.RandomSource rnd) {
            ScyllaFx.rain(base, 26, 12, n, rnd);
            if (fog && rnd.nextInt(3) == 0) {
                double a = rnd.nextDouble() * Math.PI * 2, d = 6 + rnd.nextDouble() * 22;
                ScyllaFx.fog(base.add(Math.cos(a) * d, 0.6, Math.sin(a) * d), 4 + rnd.nextFloat() * 4);
            }
        }

        @Override
        public void end(SceneCtx c) {
            com.groid.cinematics.cinema.client.CineFx.vignette(0);
        }
    }
}
