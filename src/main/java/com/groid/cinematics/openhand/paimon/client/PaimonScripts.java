package com.groid.cinematics.openhand.paimon.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.openhand.paimon.PaimonScenes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Paimon's three scenes, the client half ({@link PaimonScenes}). Wordless: sound, light, his own clips (the server plays his rise and his awakening), and a title
 * card at the end. Shots are laid out from the scene's front (toward whoever came).
 */
public final class PaimonScripts {
    private static final int RED = 0xFF4A3A, DEEP = 0x5A0008, GOLD = 0xFFC860;

    private PaimonScripts() {}

    public static void register() {
        ClientScenes.register(PaimonScenes.DOOR, Door::new);
        ClientScenes.register(PaimonScenes.ASH, Ash::new);
        ClientScenes.register(PaimonScenes.REBIRTH, Rebirth::new);
    }

    static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    /** A point in the scene's frame: {@code f} toward the viewer, {@code r} to their right, {@code u} up, from the anchor. */
    static Vec3 at(SceneCtx c, double f, double r, double u) {
        return c.anchor.add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    private static void title(String key, int c1, int c2) {
        CineHud.title(new CineHud.Title(Component.translatable(key), Component.translatable(key + ".sub"), c1, c2, 16, 60, 26, 4.2F));
    }

    /** He rises out of ash before the Mansion's doors. */
    static final class Door implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < 55) {                                                  // the doors and the ash: wide, a slow push
                float k = ramp(t, 0, 55);
                return new Shot(at(c, Mth.lerp(k, 18, 14), 6, Mth.lerp(k, 7, 5)), at(c, 0, 0, 2.2), 64, t == 0);
            }
            if (t < 115) {                                                 // low, close, as he stands: looking up at him
                float k = ramp(t, 55, 115);
                return new Shot(at(c, Mth.lerp(k, 6.5, 5), -2.2, 0.7), at(c, 0, 0, Mth.lerp(k, 2.6, 3.6)), 52, t == 55);
            }
            float k = ramp(t, 115, PaimonScenes.DOOR_LENGTH);              // whole, the doors behind him
            return new Shot(at(c, Mth.lerp(k, 10, 8.5), 1.2, 2.4), at(c, 0, 0, 3.0), 58, t == 115);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.45F);
            if (t == 0) CineSound.at("groidcinematics:paimon.summon", a, 3F, 0.7F);
            if (t == 20) CineFx.shake(a, 40, 0.6F, 30);
            if (t == 48) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.75F);
            if (t == 55) CineFx.flash(RED, 0.35F, 0.04F);
            if (t == 140) {
                CineSound.at("groidcinematics:paimon.verdict", a, 2.5F, 0.8F);
                CineFx.shake(a, 40, 0.9F, 18);
                title("cine.groidcinematics.paimon.door", RED, DEEP);
            }
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            return new Fog(ramp(c.time(partial), 0, 30), 46, 0.18F, 0.03F, 0.04F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }

    /** His last fall: a slow orbit as he goes down, then the doors behind him are heard to open. */
    static final class Ash implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            float k = t / (float) PaimonScenes.ASH_LENGTH;
            double ang = Math.toRadians(Mth.lerp(k, -40, 70));
            double r = Mth.lerp(ramp(t, 0, PaimonScenes.ASH_LENGTH), 7, 15), h = Mth.lerp(ramp(t, 0, PaimonScenes.ASH_LENGTH), 1.6, 8);
            Vec3 mid = c.anchor.add(0, 1.6, 0);
            return new Shot(mid.add(c.front.yRot((float) ang).scale(r)).add(0, h, 0), mid, 60, t == 0);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.4F);
            if (t == 0) {
                CineSound.at("groidcinematics:paimon.soul", a, 3F, 0.55F);
                CineFx.shake(a, 40, 0.8F, 30);
            }
            if (t == 85) {
                CineSound.at("minecraft:block.iron_door.open", a, 2F, 0.45F);
                CineSound.at("minecraft:block.beacon.deactivate", a, 1.5F, 0.5F);
            }
            if (t == 95) title("cine.groidcinematics.paimon.ash", GOLD, DEEP);
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float clear = ramp(c.time(partial), 60, 140);
            return new Fog(1F, Mth.lerp(clear, 30, 90), 0.16F, 0.05F, 0.05F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }

    /** An altar answers: the pillar is open and an Echo of him rises on the dais. */
    static final class Rebirth implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < 60) {
                float k = ramp(t, 0, 60);
                return new Shot(at(c, Mth.lerp(k, 20, 15), 8, Mth.lerp(k, 10, 6)), at(c, 0, 0, 2), 60, t == 0);
            }
            float k = ramp(t, 60, PaimonScenes.REBIRTH_LENGTH);
            return new Shot(at(c, Mth.lerp(k, 10, 8.5), -2.5, 1.6), at(c, 0, 0, 2.8), 56, t == 60);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.35F);
            if (t == 0) CineSound.at("minecraft:block.bell.use", a, 3F, 0.45F);
            if (t == 30) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.85F);
            if (t == 60) CineFx.flash(GOLD, 0.3F, 0.05F);
            if (t == 95) title("cine.groidcinematics.paimon.rebirth", GOLD, DEEP);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }
}
