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
 * Paimon's three scenes, the client half ({@link PaimonScenes}), voiced ({@link PaimonBeats}): his lines, sound, ash and light, his own clips (the server plays
 * his rise and his awakening), and a title card at the end. Shots are laid out from the scene's front (toward whoever came).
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

    private static final Component NAME = Component.translatable("entity.groidcinematics.paimon.true");
    private static final Component ECHO = Component.translatable("entity.groidcinematics.paimon");

    static void line(String line, Component who) {
        CineSound.line(PaimonBeats.BANK, line, Vec3.ZERO, who, RED, 2);
    }

    /** Ash coming down and drawn in to him: a slow fall of grey and ember motes, pulled toward the anchor while {@code pull} is on. */
    static void ashFall(SceneCtx c, int t, float rate, boolean pull) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return;
        var r = level.random;
        for (int i = 0; i < rate; i++) {
            double x = (r.nextDouble() - 0.5) * 18, z = (r.nextDouble() - 0.5) * 18, y = 4 + r.nextDouble() * 6;
            Vec3 p = c.anchor.add(x, y, z);
            Vec3 v = pull ? c.anchor.add(0, 1.6, 0).subtract(p).scale(0.035) : new Vec3(0, -0.04, 0);
            level.addParticle(r.nextInt(5) == 0 ? net.minecraft.core.particles.ParticleTypes.SMALL_FLAME : net.minecraft.core.particles.ParticleTypes.WHITE_ASH,
                    p.x, p.y, p.z, v.x, v.y, v.z);
            if (pull && r.nextInt(3) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.ASH, p.x, p.y, p.z, v.x, v.y, v.z);
        }
    }

    /** The Door: ash falls, he rises out of it before the Mansion's doors, and speaks. */
    static final class Door implements CineScript {
        final PaimonBeats.Door b = new PaimonBeats.Door();

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.dust) {                                              // the doors and the ash: wide, a slow push, then down to him as he rises
                float k = ramp(t, 0, b.dust);
                return new Shot(at(c, Mth.lerp(k, 20, 12), 6, Mth.lerp(k, 8, 3.5)), at(c, 0, 0, Mth.lerp(k, 3.5, 2.4)), 64, t == 0);
            }
            if (t < b.ash) {                                               // low, a slow push: the ash still drawing in to him
                float k = ramp(t, b.dust, b.ash);
                return new Shot(at(c, Mth.lerp(k, 9, 7), 3.5, 1.0), at(c, 0, 0, 2.8), 56, t == b.dust);
            }
            if (t < b.name) {                                              // up at him from his feet
                float k = ramp(t, b.ash, b.name);
                return new Shot(at(c, Mth.lerp(k, 4.5, 4.0), -1.6, 0.3), at(c, 0, 0, Mth.lerp(k, 3.0, 4.2)), 50, t == b.ash);
            }
            if (t < b.echo) {                                              // his face
                float k = ramp(t, b.name, b.echo);
                return new Shot(at(c, Mth.lerp(k, 4.6, 3.8), 0.4, 3.7), at(c, 0, 0, 3.9), 40, t == b.name);
            }
            if (t < b.apex) {                                              // side on, the halo
                float k = ramp(t, b.echo, b.apex);
                return new Shot(at(c, Mth.lerp(k, 1.5, 0.5), Mth.lerp(k, 6.5, 6.0), 3.6), at(c, 0, 0, 3.8), 46, t == b.echo);
            }
            if (t < b.take) {                                              // over his shoulder, at whoever came
                float k = ramp(t, b.apex, b.take);
                return new Shot(at(c, -2.2, 1.6, Mth.lerp(k, 4.6, 4.4)), at(c, 10, 0, 1.6), 52, t == b.apex);
            }
            if (t < b.none) {                                              // pushed in on his eyes
                float k = ramp(t, b.take, b.none);
                return new Shot(at(c, Mth.lerp(k, 6.5, 5.2), 0, 4.0), at(c, 0, 0, 3.95), Mth.lerp(k, 36, 26), t == b.take);
            }
            float k = ramp(t, b.none, b.end);                              // wide: the doors behind him
            return new Shot(at(c, Mth.lerp(k, 11, 13), 1.2, Mth.lerp(k, 2.4, 3.2)), at(c, 0, 0, 3.0), 60, t == b.none);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.5F);
            if (t < b.ash) ashFall(c, t, t < b.rise ? 4 : 6, t >= b.rise - 20);
            else if (t < b.none) ashFall(c, t, 1, false);
            if (t == 0) CineSound.at("groidcinematics:paimon.summon", a, 3F, 0.6F);
            if (t == 20) CineFx.shake(a, 40, 0.5F, 30);
            if (t == b.rise) {
                CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.7F);
                CineFx.flash(DEEP, 0.4F, 0.03F);
            }
            if (t == b.dust) line("d_dust", NAME);
            if (t == b.ash) line("d_ash", NAME);
            if (t == b.name) {
                line("d_name", NAME);
                CineFx.flash(RED, 0.3F, 0.04F);
                CineSound.at("groidcinematics:paimon.halo", a, 2F, 0.6F);
            }
            if (t == b.echo) line("d_echo", NAME);
            if (t == b.apex) line("d_apex", NAME);
            if (t == b.take) {
                line("d_take", NAME);
                CineSound.at("groidcinematics:paimon.soul", a, 1.5F, 0.5F);
            }
            if (t == b.none) {
                line("d_none", NAME);
                CineFx.shake(a, 40, 0.7F, 20);
            }
            if (t == b.title) {
                CineSound.at("groidcinematics:paimon.verdict", a, 2.5F, 0.8F);
                CineFx.shake(a, 40, 0.9F, 18);
                CineFx.flash(RED, 0.35F, 0.04F);
                title("cine.groidcinematics.paimon.door", RED, DEEP);
            }
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float tt = c.time(partial);
            return new Fog(ramp(tt, 0, 30), Mth.lerp(ramp(tt, b.none, b.title), 34, 50), 0.16F, 0.03F, 0.035F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }

    /** His last fall: close as he goes down, a slow orbit out as he speaks, then the doors behind him are heard to open. */
    static final class Ash implements CineScript {
        final PaimonBeats.Ash b = new PaimonBeats.Ash();

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            Vec3 mid = c.anchor.add(0, 1.6, 0);
            if (t < b.made) {
                float k = ramp(t, 0, b.made);
                return new Shot(at(c, Mth.lerp(k, 7.5, 8.5), 1.6, Mth.lerp(k, 3.0, 2.2)), mid.add(0, Mth.lerp(k, 1.4, 0.2), 0), 46, t == 0);
            }
            float k = (t - b.made) / (float) (b.end - b.made);
            double ang = Math.toRadians(Mth.lerp(k, -30, 80));
            double r = Mth.lerp(ramp(t, b.made, b.end), 6, 16), h = Mth.lerp(ramp(t, b.made, b.end), 1.6, 9);
            return new Shot(mid.add(c.front.yRot((float) ang).scale(r)).add(0, h, 0), mid, 60, t == b.made);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.45F);
            if (t < b.open) ashFall(c, t, 3, false);
            if (t == 0) {
                CineSound.at("groidcinematics:paimon.soul", a, 3F, 0.55F);
                CineFx.shake(a, 40, 0.8F, 30);
            }
            if (t == b.fall) line("a_fall", NAME);
            if (t == b.made) line("a_made", NAME);
            if (t == b.sing) line("a_sing", NAME);
            if (t == b.go) line("a_go", NAME);
            if (t == b.open) {
                CineSound.at("minecraft:block.iron_door.open", a, 2F, 0.45F);
                CineSound.at("minecraft:block.beacon.deactivate", a, 1.5F, 0.5F);
            }
            if (t == b.title) title("cine.groidcinematics.paimon.ash", GOLD, DEEP);
        }

        @Override
        public @Nullable Fog fog(SceneCtx c, float partial) {
            float clear = ramp(c.time(partial), b.go, b.end);
            return new Fog(1F, Mth.lerp(clear, 30, 90), 0.16F, 0.05F, 0.05F);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }

    /** An altar answers: the pillar opens and a spirit lent from the Mansion rises on the dais, and says it is not him. */
    static final class Rebirth implements CineScript {
        final PaimonBeats.Rebirth b = new PaimonBeats.Rebirth();

        @Override
        public @Nullable Shot shot(SceneCtx c) {
            int t = c.t();
            if (t < b.call) {
                float k = ramp(t, 0, b.call);
                return new Shot(at(c, Mth.lerp(k, 20, 15), 8, Mth.lerp(k, 10, 6)), at(c, 0, 0, 2), 60, t == 0);
            }
            if (t < b.shadow) {
                float k = ramp(t, b.call, b.shadow);
                return new Shot(at(c, Mth.lerp(k, 10, 8.5), -2.5, 1.6), at(c, 0, 0, 2.8), 56, t == b.call);
            }
            float k = ramp(t, b.shadow, b.end);
            return new Shot(at(c, Mth.lerp(k, 4.6, 3.6), 0.6, 3.2), at(c, 0, 0, 3.3), 42, t == b.shadow);
        }

        @Override
        public void tick(SceneCtx c, int t) {
            Vec3 a = c.anchor;
            CineFx.vignette(0.35F);
            if (t == 0) CineSound.at("minecraft:block.bell.use", a, 3F, 0.45F);
            if (t == 30) CineSound.at("groidcinematics:paimon.rebirth", a, 3F, 0.85F);
            if (t == b.call) {
                CineFx.flash(GOLD, 0.3F, 0.05F);
                line("r_call", ECHO);
            }
            if (t == b.shadow) line("r_shadow", ECHO);
            if (t == b.title) title("cine.groidcinematics.paimon.rebirth", GOLD, DEEP);
        }

        @Override
        public void end(SceneCtx c) {
            CineFx.vignette(0);
        }
    }
}
