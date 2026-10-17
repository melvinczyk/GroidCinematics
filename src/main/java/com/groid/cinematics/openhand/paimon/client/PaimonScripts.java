package com.groid.cinematics.openhand.paimon.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.openhand.paimon.PaimonBeats;
import com.groid.cinematics.openhand.paimon.PaimonScenes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Paimon's four scenes, the client half ({@link PaimonScenes}): his voice, light, the dark closing in, his own clips (the server plays his rise and his awakening),
 * and a title card in his grey. Shots are laid out from the scene's front (toward whoever came); the lines fall where {@link PaimonBeats} puts them.
 */
public final class PaimonScripts {
    private static final int RED = 0xFF4A3A, DEEP = 0x5A0008, GOLD = 0xFFC860, GREY = 0x8A8A8A, ASH = 0x2A2A2E;

    private PaimonScripts() {}

    public static void register() {
        ClientScenes.register(PaimonScenes.SUMMON, Summon::new);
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
        CineHud.title(new CineHud.Title(Component.translatable(key), Component.translatable(key + ".sub"), c1, c2, 20, 80, 30, 4.6F));
    }

    private static Component name(boolean echo) {
        return Component.translatable(echo ? "entity.groidcinematics.paimon" : "entity.groidcinematics.paimon.true");
    }

    /** Says each of {@code lines} on its tick. */
    private static void speak(SceneCtx c, int t, int from, String[] lines, boolean echo) {
        for (int i = 0; i < lines.length; i++)
            if (t == PaimonBeats.start(from, lines, i)) CineSound.line(PaimonBeats.BANK, lines[i], c.anchor, name(echo), echo ? 0x9A9AA6 : GREY, 2);
    }

    /** The beat of {@code lines} that {@code t} is in (0 before the first). */
    private static int beat(int t, int from, String[] lines) {
        int b = 0;
        for (int i = 0; i < lines.length; i++) if (t >= PaimonBeats.start(from, lines, i)) b = i;
        return b;
    }

    /** One framing of him: {from} then {to} as the beat runs: camera (front, right, up), the point looked at (up), the lens. */
    private record Frame(double f0, double r0, double u0, double f1, double r1, double u1, double look0, double look1, float fov) {}

    /** What he says in the tale, and how it is filmed: his face; the ash of the heap behind him; the hand; the door he keeps; his face again, closer. */
    private static final Frame[] TALE = {
            new Frame(7.5, -2.2, 3.6, 5.4, -1.2, 4.3, 4.9, 5.0, 46),
            new Frame(15, 7.5, 1.0, 12, 5.5, 1.6, 3.4, 3.8, 62),
            new Frame(5.5, 2.6, 2.2, 4.2, 1.4, 2.6, 3.3, 3.0, 50),
            new Frame(10.5, -6.5, 0.6, 9.0, -4.5, 0.9, 4.0, 4.4, 58),
            new Frame(5.8, 0.3, 4.2, 3.9, 0.0, 4.7, 5.0, 5.0, 42)};

    private static Shot taleShot(SceneCtx c, int t, int from) {
        int b = beat(t, from, PaimonBeats.TALE);
        int a = PaimonBeats.start(from, PaimonBeats.TALE, b), z = b + 1 < PaimonBeats.TALE.length ? PaimonBeats.start(from, PaimonBeats.TALE, b + 1) : PaimonBeats.end(from, PaimonBeats.TALE) + 40;
        float k = ramp(t, a, z);
        Frame f = TALE[b];
        return new Shot(at(c, Mth.lerp(k, f.f0, f.f1), Mth.lerp(k, f.r0, f.r1), Mth.lerp(k, f.u0, f.u1)), at(c, 0, 0, Mth.lerp(k, f.look0, f.look1)), f.fov, t == a);
    }

    /** After his last word: the camera draws back and up, and the whole of him stands in the dark. */
    private static Shot pullback(SceneCtx c, int t, int from, int to) {
        float k = ramp(t, from, to);
        return new Shot(at(c, Mth.lerp(k, 8.5, 17), Mth.lerp(k, 1, 5), Mth.lerp(k, 3.4, 8.5)), at(c, 0, 0, Mth.lerp(k, 4.6, 3.4)), Mth.lerp(k, 56, 66), t == from);
    }

    /** The shared telling (his origin and his office): the tale's shots and lines, then the pull back, the toll, and the title card. */
    private static void taleTick(SceneCtx c, int t, int from) {
        Vec3 a = c.anchor;
        speak(c, t, from, PaimonBeats.TALE, false);
        int end = PaimonBeats.end(from, PaimonBeats.TALE);
        if (t == PaimonBeats.start(from, PaimonBeats.TALE, 2)) CineFx.shake(a, 40, 0.5F, 20);                     // "his closed hand"
        if (t == PaimonBeats.start(from, PaimonBeats.TALE, 4)) CineFx.flash(RED, 0.18F, 0.03F);
        if (t == end + 24) {
            CineSound.at("groidcinematics:paimon.verdict", a, 3F, 0.75F);
            CineFx.shake(a, 40, 1.0F, 22);
            CineFx.flash(RED, 0.4F, 0.04F);
            title("cine.groidcinematics.paimon.door", GREY, DEEP);
        }
    }

    private static Shot taleOrPull(SceneCtx c, int t, int from) {
        int end = PaimonBeats.end(from, PaimonBeats.TALE);
        return t < end + 10 ? taleShot(c, t, from) : pullback(c, t, end + 10, end + 110);
    }

    /** The Teacher's rite is answered, but not by him: ash gathers where the Chariot would have come, and his hand rises out of it. */
    static final class Summon implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t(), rise = PaimonBeats.summonRise(), tale = PaimonBeats.summonTale();
            if (t < rise - 20) {                                                       // wide and low: the sky, the gathering dark, a push toward the spot
                float k = ramp(t, 0, rise - 20);
                return new Shot(at(c, Mth.lerp(k, 24, 15), Mth.lerp(k, 9, 4), Mth.lerp(k, 3.2, 1.2)), at(c, 0, 0, Mth.lerp(k, 7.5, 3.5)), Mth.lerp(k, 70, 56), t == 0);
            }
            if (t < tale - 16) {                                                       // he rises: the ground, then up the length of him
                float k = ramp(t, rise - 20, tale - 16);
                return new Shot(at(c, Mth.lerp(k, 8.5, 6.5), Mth.lerp(k, -3.2, -1.4), Mth.lerp(k, 0.3, 2.4)), at(c, 0, 0, Mth.lerp(k, 0.8, 4.6)), Mth.lerp(k, 48, 54), t == rise - 20);
            }
            return taleOrPull(c, t, tale);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            int rise = PaimonBeats.summonRise(), tale = PaimonBeats.summonTale();
            CineFx.vignette(0.35F + 0.35F * ramp(t, 0, rise));
            if (t == 0) CineSound.at("minecraft:entity.wither.spawn", a, 2.5F, 0.4F);
            if (t < rise && t % 40 == 0) CineSound.at("minecraft:entity.warden.heartbeat", a, 3F, 0.6F + 0.5F * ramp(t, 0, rise));
            if (t == 12) CineFx.shake(a, 60, 0.35F, 60);
            speak(c, t, PaimonBeats.SUMMON_FROM, PaimonBeats.INTRO, false);
            if (t == PaimonBeats.start(PaimonBeats.SUMMON_FROM, PaimonBeats.INTRO, 1)) CineFx.flash(ASH, 0.45F, 0.02F);
            if (t == rise) {
                CineSound.at("groidcinematics:paimon.summon", a, 3.5F, 0.7F);
                CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.6F);
                CineFx.shake(a, 60, 1.2F, 32);
                CineFx.flash(RED, 0.5F, 0.04F);
            }
            if (t > rise && t < rise + 50 && t % 8 == 0) CineFx.shake(a, 40, 0.5F, 8);
            if (t >= tale) taleTick(c, t, tale);
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            int rise = PaimonBeats.summonRise();
            float t = c.time(partial);
            return new Fog(ramp(t, 0, 50), Mth.lerp(ramp(t, 0, rise), 60, 22), 0.07F, 0.03F, 0.035F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }

    /** He is already standing before the Mansion's doors, and rises out of the ash that guards them; then he says what he is. */
    static final class Door implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t(), tale = PaimonBeats.DOOR_TALE;
            if (t < tale - 12) {                                                       // the doors and the ash: wide, a slow push, then up him
                float k = ramp(t, 0, tale - 12);
                return new Shot(at(c, Mth.lerp(k, 18, 7), Mth.lerp(k, 6, -1.6), Mth.lerp(k, 7, 0.6)), at(c, 0, 0, Mth.lerp(k, 2.2, 4.4)), Mth.lerp(k, 64, 52), t == 0);
            }
            return taleOrPull(c, t, tale);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.45F);
            if (t == 0) CineSound.at("groidcinematics:paimon.summon", a, 3F, 0.7F);
            if (t == 20) CineFx.shake(a, 40, 0.6F, 30);
            if (t == 48) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.75F);
            if (t == PaimonBeats.DOOR_RISE) CineFx.flash(RED, 0.35F, 0.04F);
            if (t >= PaimonBeats.DOOR_TALE) taleTick(c, t, PaimonBeats.DOOR_TALE);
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

    /** His last fall: a slow orbit as he goes down, his three last lines, and the doors behind him are heard to open. */
    static final class Ash implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t(), len = PaimonBeats.ashLength();
            float k = t / (float) len;
            double ang = Math.toRadians(Mth.lerp(k, -40, 70));
            double r = Mth.lerp(ramp(t, 0, len), 6.5, 15), h = Mth.lerp(ramp(t, 0, len), 2.0, 8);
            Vec3 mid = c.anchor.add(0, Mth.lerp(ramp(t, 0, len * 0.6F), 3.6F, 1.4F), 0);
            return new Shot(mid.add(c.front.yRot((float) ang).scale(r)).add(0, h, 0), mid, Mth.lerp(k, 50, 60), t == 0);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.4F);
            if (t == 0) {
                CineSound.at("groidcinematics:paimon.soul", a, 3F, 0.55F);
                CineFx.shake(a, 40, 0.8F, 30);
            }
            speak(c, t, PaimonBeats.ASH_FROM, PaimonBeats.FALL, false);
            int doorAt = PaimonBeats.start(PaimonBeats.ASH_FROM, PaimonBeats.FALL, 1) + 30;
            if (t == doorAt) {
                CineSound.at("minecraft:block.iron_door.open", a, 2F, 0.45F);
                CineSound.at("minecraft:block.beacon.deactivate", a, 1.5F, 0.5F);
            }
            if (t == PaimonBeats.end(PaimonBeats.ASH_FROM, PaimonBeats.FALL) + 14) title("cine.groidcinematics.paimon.ash", GREY, DEEP);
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

    /** An altar answers: the pillar opens and a spirit lent from the Mansion rises on the dais, and says it is not him. */
    static final class Rebirth implements CineScript {
        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t(), len = PaimonBeats.rebirthLength(), echo = PaimonBeats.REBIRTH_ECHO;
            if (t < echo - 20) {
                float k = ramp(t, 0, echo - 20);
                return new Shot(at(c, Mth.lerp(k, 20, 12), Mth.lerp(k, 8, 3), Mth.lerp(k, 10, 3)), at(c, 0, 0, Mth.lerp(k, 2, 3.4)), 60, t == 0);
            }
            float k = ramp(t, echo - 20, len);
            return new Shot(at(c, Mth.lerp(k, 8.5, 6.5), Mth.lerp(k, -3, -1), Mth.lerp(k, 1.8, 3.4)), at(c, 0, 0, Mth.lerp(k, 3.2, 3.8)), Mth.lerp(k, 56, 46), t == echo - 20);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.35F);
            if (t == 0) CineSound.at("minecraft:block.bell.use", a, 3F, 0.45F);
            if (t == 30) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.85F);
            if (t == PaimonBeats.REBIRTH_RISE) CineFx.flash(GOLD, 0.3F, 0.05F);
            speak(c, t, PaimonBeats.REBIRTH_ECHO, PaimonBeats.ECHO, true);
            if (t == PaimonBeats.end(PaimonBeats.REBIRTH_ECHO, PaimonBeats.ECHO) + 10) title("cine.groidcinematics.paimon.rebirth", GREY, DEEP);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }
}
