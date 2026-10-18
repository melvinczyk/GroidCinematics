package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations2;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.legendary.paladin.client.PaladinFx.*;

/**
 * The Cursed Oath (see {@link PaladinBeats.Wake}). Now: a wreck of a knight slumped on his knees over his sword, eons under the curse,
 * who barely lifts his head to speak. Then, in gold: the kingdom's army in its ranks, its warden walking the line; the horn and the
 * cold, Helvar walking in out of the dark; the souls torn out of the knights one by one, the bodies standing again charred and marching
 * to make his wall; Orion carving into them and leaping at Helvar, slowed; the seal that flings him back to his knees, and Helvar
 * marching away with the army he stole. Now again: the curse reads its lines over him, the man begs, and the curse hauls the body up
 * like a puppet, head hanging, until it snaps the head up and the title stands. Short form ({@link PaladinBeats.WakeShort}): he joins
 * the world awake, hunched, and the title stands.
 */
public final class PaladinWakeScript implements CineScript, PaladinStage.Acting {
    static final Component CURSE = Component.translatable("cine.groidcinematics.paladin.curse");
    static final Component ORION = Component.translatable("cine.groidcinematics.paladin.name");
    static final int ORION_COLOR = 0xE8C86A, CURSE_COLOR = 0x6FB7E0;
    private static final int K = PaladinBeats.Wake.KNIGHTS, STEP = PaladinBeats.Wake.THEFT_STEP, HOST = PaladinBeats.Wake.HOST;
    /** The order Helvar takes them in: the front rank from its middle out, then the next, then the last. */
    private static final int[] ORDER = {1, 2, 0, 3, 5, 6, 4, 7};
    /** The knights of his wall Orion cuts down in the fight, and when. */
    private static final int[] STRUCK = {1, 2, 5};
    private static final int[] STRUCK_AT = {30, 64, 104};

    private final boolean full;
    private final PaladinBeats.Wake b = new PaladinBeats.Wake();
    private final PaladinBeats.WakeShort s = new PaladinBeats.WakeShort();
    private Vec3 at;

    public PaladinWakeScript(boolean full) {
        this.full = full;
    }

    private void track(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) at = e.position();
        else if (at == null) at = c.anchor;
    }

    // ================================================================ the memory's stage

    /** How much of the memory is up (0 the crypt now, 1 the kingdom as it was). */
    private float memory(float time) {
        return ramp(time, b.memory - 4, b.memory + 14) * (1F - ramp(time, b.back - 10, b.back + 20));
    }

    /** How cold the memory has gone (Helvar in it). */
    private float cold(float time) {
        return ramp(time, b.cold, b.cold + 24);
    }

    private int taken(int i) {
        for (int k = 0; k < ORDER.length; k++) if (ORDER[k] == i) return b.theft + k * STEP;
        return b.theft;
    }

    private int struck(int i) {
        for (int k = 0; k < STRUCK.length; k++) if (STRUCK[k] == i) return b.fight + STRUCK_AT[k];
        return -1;
    }

    /** Helvar: walking in out of the fog, standing, then marching away with his legion. */
    private Vec3 helvarAt(SceneCtx c, float time) {
        float in = smooth(ramp(time, b.cold + 10, b.arrive));
        float out = ramp(time, b.curse + 14, b.curse + 170);
        return c.at(21.0 - 8.0 * in + 10.0 * out, 0, 0);
    }

    private float helvarFace(SceneCtx c, float time) {
        return Mth.rotLerp(smooth(ramp(time, b.curse, b.curse + 14)), c.yaw + 180F, c.yaw);
    }

    /** Helvar's raised hand (where the souls go): he is seven blocks tall. */
    private Vec3 hand(SceneCtx c, float time) {
        return helvarAt(c, time).add(c.right.scale(1.3)).add(c.front.scale(-1.2)).add(0, 4.4, 0);
    }

    /** Orion in the memory: walking the line, standing before his army, the charge into the wall, the leap, flung back to his knees. */
    private Vec3 orionAt(SceneCtx c, float time) {
        float walk = smooth(ramp(time, b.memory + 10, b.warden));
        double r = Mth.lerp(walk, -3.6, 0.4) * (1F - ramp(time, b.fight, b.fight + 40));
        double f = 1.6 + 4.0 * smooth(ramp(time, b.fight, b.leap - 10));
        double u = 0;
        float leap = ramp(time, b.leap, b.sealed);
        if (time >= b.leap) {
            f = Mth.lerp(smooth(leap), 5.6, 10.6);
            u = Math.sin(leap * Math.PI * 0.9) * 2.6;
        }
        if (time >= b.sealed) {
            float fly = ramp(time, b.sealed, b.sealed + 16);
            f = Mth.lerp(fly, 10.6, 0.0);
            u = Mth.lerp(fly, 2.3, 0.0) + Math.sin(fly * Math.PI) * 1.2;
        }
        return c.at(f, r, u);
    }

    private float orionFace(SceneCtx c, float time) {
        // he turns to his army for the salute, then back to face what is coming
        float toThem = smooth(ramp(time, b.warden, b.warden + 12)) * (1F - smooth(ramp(time, b.cold, b.cold + 14)));
        return Mth.rotLerp(toThem, c.yaw, c.yaw + 180F);
    }

    /** Knight {@code i}: in his rank, torn and charred, marching to the wall, struck down, marching away. */
    private Vec3 knightAt(SceneCtx c, int i, float time) {
        int when = taken(i);
        float march = smooth(ramp(time, when + 18, when + 66));
        Vec3 p = PaladinActors.rank(c, i).lerp(PaladinActors.wall(c, i), march);
        if (march > 0 && march < 1) p = p.add(0, Math.abs(Mth.sin((time - when) * 0.42F)) * 0.08, 0);
        // the wall closing on him in the battle: round him in an arc on Helvar's side, never between him and the cameras behind him
        float press = smooth(ramp(time, b.fight - 10 + (i % 4) * 3, b.fight + 30)) * (1F - smooth(ramp(time, b.leap, b.leap + 30)));
        if (press > 0) {
            Vec3 o = orionAt(c, Math.min(time, b.leap - 1));
            double ang = Math.toRadians(-80 + 160.0 * slot(i) / (K - 1));
            Vec3 out = c.front.scale(Math.cos(ang)).add(c.right.scale(Math.sin(ang)));
            // a wide ring: the one he is cutting steps in to him, the rest hold off at their spears' length
            int hit = struck(i);
            double r = 5.2 + (i % 2) * 1.2 - (hit > 0 ? 2.6 * ramp(time, hit - 24, hit - 8) : 0);
            Vec3 arc = new Vec3(o.x, p.y, o.z).add(out.scale(r));
            p = p.lerp(arc, press);
            if (hit > 0 && time >= hit) p = p.add(out.scale(2.6 * ramp(time, hit, hit + 8)));
        }
        float away = ramp(time, b.curse + 30 + (i % 4) * 6, b.curse + 170);
        return p.add(c.front.scale(11 * away));
    }

    /** Where knight {@code i} stands in the arc round the warden, left to right (the wall's order, so none crosses another). */
    private static int slot(int i) {
        int row = i / 4, col = i % 4;
        return col * 2 + row;
    }

    /** What knight {@code i}'s charred body is doing: marching, standing, or at the warden with his blade. */
    private net.minecraft.client.animation.AnimationDefinition knightClip(int i, float time) {
        int when = taken(i);
        boolean marching = (time > when + 18 && time < when + 66) || (time > b.curse + 30 + (i % 4) * 6 && time < b.curse + 170)
                || (time > b.fight - 10 && time < b.fight + 30);
        if (marching) return com.groid.cinematics.compat.legendary.host.CharredCine.WALK;
        if (time >= b.fight + 30 && time < b.leap + 10 && struck(i) < 0) {
            return switch (i % 3) {
                case 0 -> com.groid.cinematics.compat.legendary.host.CharredCine.UPPERCUT;
                case 1 -> com.groid.cinematics.compat.legendary.host.CharredCine.STAB;
                default -> com.groid.cinematics.compat.legendary.host.CharredCine.COMBO;
            };
        }
        return com.groid.cinematics.compat.legendary.host.CharredCine.IDLE;
    }

    private float knightSec(int i, float time, net.minecraft.client.animation.AnimationDefinition clip) {
        float len = Math.max(0.2F, clip.lengthInSeconds());
        if (clip == com.groid.cinematics.compat.legendary.host.CharredCine.WALK || clip == com.groid.cinematics.compat.legendary.host.CharredCine.IDLE)
            return ((time + i * 7) / 20F) % len;
        // attacks: each knight on his own beat, a breath between strikes
        float cyc = len + 0.6F;
        return Math.min(len, (((time - b.fight - 30 - i * 9) / 20F) % cyc + cyc) % cyc);
    }

    /** Helvar's own host, already charred, marching at his back: where soldier {@code i} stands. */
    private Vec3 hostAt(SceneCtx c, int i, float time) {
        int row = i / 4, col = i % 4;
        Vec3 h = helvarAt(c, time);
        Vec3 p = h.add(c.front.scale(2.6 + row * 2.0)).add(c.right.scale((col - 1.5) * 2.6 + (row == 1 ? 1.3 : 0)));
        boolean walking = (time > b.cold + 10 && time < b.arrive) || (time > b.curse + 14 && time < b.curse + 170);
        return walking ? p.add(0, Math.abs(Mth.sin((time + i * 5) * 0.42F)) * 0.08, 0) : p;
    }

    private float knightFace(SceneCtx c, int i, float time) {
        int when = taken(i);
        float turn = smooth(ramp(time, when + 60, when + 76)) * (1F - smooth(ramp(time, b.curse + 20, b.curse + 34)));
        return Mth.rotLerp(turn, c.yaw, c.yaw + 180F);
    }

    /** Where a crypt lamp stands ({@code i} 0..3): on its pillar, round the sleeper. */
    private Vec3 lamp(SceneCtx c, int i) {
        return switch (i) {
            case 0 -> c.at(-3.4, -3.2, 0);
            case 1 -> c.at(-3.6, 3.4, 0);
            case 2 -> c.at(3.8, -3.6, 0);
            default -> c.at(3.6, 3.9, 0);
        };
    }

    private int lampDies(int i) {
        return switch (i) {
            case 0 -> b.slain - 8;
            case 1 -> b.soul - 8;
            case 2 -> b.seal - 6;
            default -> b.shadow;
        };
    }

    private float lampLit(int i, float time) {
        if (!full) return 1F;
        return 1F - ramp(time, lampDies(i), lampDies(i) + (i == 3 ? 18 : 30));
    }

    /** The kingdom's braziers down both sides of the hall in the memory. */
    private Vec3 brazier(SceneCtx c, int i) {
        return c.at(-6.0 + (i / 2) * 4.5, (i % 2 == 0 ? -1 : 1) * 6.8, 0);
    }

    // ================================================================ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        if (!full) {
            if (t < s.turn) return new Shot(c.at(6.2, 2.0, 1.0), at.add(0, 1.5, 0), 52, 0, t <= 0).asFree();
            float k = smooth((t - s.turn) / (double) (s.end - s.turn));
            return new Shot(handheld(c.at(6.2 - 1.8 * k, 2.0 - 1.0 * k, 1.0 - 0.3 * k), t, 0.05F), at.add(0, 1.7, 0), (float) Mth.lerp(k, 52, 42), 0, false).asFree();
        }
        // ---- now: the wreck
        if (t < 80) {
            double k = smooth(t / 80.0);
            return new Shot(c.at(3.6 + 1.0 * k, 2.2, 10.0 - 6.4 * k), at.add(0, 0.9, 0), 62 - 8 * (float) k, 0, t <= 0).asFree();
        }
        if (t < b.gate - 10) {
            // the floor: the hand on the hilt, the blade sunk in the stone, the fingers twitching
            float k = smooth((t - 80) / (double) (b.gate - 90));
            return new Shot(handheld(c.at(5.0 - 0.8 * k, -3.4 + 0.6 * k, 0.6), t, 0.03F), at.add(0, 0.7, 0), 40, -3F, t == 80).asFree();
        }
        if (t < b.memory) {
            // close in profile on the bowed helm: the voice from inside it
            float k = smooth((t - b.gate + 10) / (double) (b.memory - b.gate + 10));
            return new Shot(handheld(c.at(3.6 - 0.4 * k, -3.6 + 0.4 * k, 1.7), t, 0.04F), at.add(0, 1.0, 0), (float) Mth.lerp(k, 38, 32), 0, t == b.gate - 10).asFree();
        }
        // ---- the memory
        Vec3 o = orionAt(c, t);
        Vec3 h = helvarAt(c, t);
        if (t < b.kingdom + 50) {
            // a great crane over the army in its ranks
            float k = smooth((t - b.memory) / 80.0);
            double a = Math.toRadians(c.yaw + 200 - 70 * k);
            Vec3 mid = c.at(-3.5, 0, 0);
            return new Shot(mid.add(-Math.sin(a) * (12 - 2 * k), 8.0 - 3.5 * k, Math.cos(a) * (12 - 2 * k)), mid.add(0, 1.2, 0), 62, 0, t == b.memory).asFree();
        }
        if (t < b.warden) {
            // tracking beside the warden as he walks his line, low
            Vec3 eye = o.add(c.front.scale(4.6)).add(c.right.scale(1.8)).add(0, 0.8, 0);
            return new Shot(handheld(eye, t, 0.05F), o.add(c.right.scale(-1.0)).add(0, 1.9, 0), 52, 0, t == b.kingdom + 50).asFree();
        }
        if (t < b.cold) {
            // the salute: low under him and his army
            float k = smooth((t - b.warden) / (double) (b.cold - b.warden));
            return new Shot(o.add(c.front.scale(4.4)).add(c.right.scale(-2.2 + 0.8 * k)).add(0, 0.4, 0), o.add(c.front.scale(-2.0)).add(0, 2.4, 0), 58, 3F - 3F * k, t == b.warden).asFree();
        }
        if (t < b.helvar + 40) {
            // from high behind the army: the gust, and the giant and his host marching out of the fog
            float k = smooth((t - b.cold) / (double) (b.helvar + 40 - b.cold));
            return new Shot(c.at(-11.0 + 2.0 * k, 3.5, 7.0 - 1.5 * k), c.at(14, 0, 3.0), 52, 0, t == b.cold).asFree();
        }
        if (t < b.arrive) {
            // side on and far: the two of them in one frame, the giant coming on
            float k = smooth((t - b.helvar - 40) / (double) (b.arrive - b.helvar - 40));
            return new Shot(c.at(5.0 + 2.0 * k, -17.0, 3.2), c.at(7.0 + 2.0 * k, 0, 3.0), 58, 0, t == b.helvar + 40).asFree();
        }
        if (t < b.souls) {
            // up at him, the whole height of him, from a respectful distance
            Vec3 eye = h.add(c.front.scale(-9.5)).add(c.right.scale(-5.0)).add(0, 0.8, 0);
            return new Shot(handheld(eye, t, 0.03F), h.add(0, 4.0, 0), 56, -2F, t == b.arrive).asFree();
        }
        if (t < b.theft) {
            // his hand rising over the army: over his shoulder, down on them
            float k = smooth((t - b.souls) / (double) (b.theft - b.souls));
            Vec3 eye = h.add(c.front.scale(3.0)).add(c.right.scale(4.0)).add(0, 8.5 - 1.0 * k, 0);
            return new Shot(eye, c.at(-2.0, 0, 1.0), 56, 0, t == b.souls).asFree();
        }
        int all = b.theft + K * STEP + 8;
        if (t < all) {
            float seg = (t - b.theft) / (float) (all - b.theft);
            if (seg < 0.38F) {
                // the front rank, from ahead and wide: the souls torn out of them to his hand
                return new Shot(handheld(c.at(5.5, -6.0, 3.0), t, 0.06F), c.at(0.0, 0, 2.0), 58, -2F, t == b.theft).asFree();
            }
            if (seg < 0.72F) {
                // high over the whole army being drained
                float k = smooth((seg - 0.38F) / 0.34F);
                return new Shot(c.at(1.0 + 1.0 * k, 9.0, 8.5), c.at(-3.6, 0, 0.5), 60, 0, false).asFree().withCut(Math.abs(seg - 0.38F) < 0.01F);
            }
            // their warden as they go
            Vec3 eye = o.add(c.front.scale(5.0)).add(c.right.scale(1.0)).add(0, 2.4, 0);
            return new Shot(handheld(eye, t, 0.05F), o.add(0, 2.3, 0), 44, 0, false).asFree();
        }
        if (t < b.fight) {
            // wide and low: the charred marching past their warden to make Helvar's wall
            float k = smooth((t - all) / (double) Math.max(1, b.fight - all));
            return new Shot(c.at(4.0 + 1.0 * k, -14.0, 1.6), c.at(6.0, 0, 2.2), 60, 0, t == all).asFree();
        }
        if (t < b.leap) {
            // the battle, cut four ways
            int ft = (int) (t - b.fight);
            if (ft < 35) // wide, three-quarters from behind him: the warden in the arc of them, the giant beyond
                return new Shot(c.at(-2.5, -10.0, 3.8), c.at(7.0, 0, 2.0), 60, 0, ft == 0).asFree();
            if (ft < 70) { // behind him, high, handheld: into them
                Vec3 eye = o.add(c.front.scale(-6.5)).add(c.right.scale(2.4)).add(0, 4.2, 0);
                return new Shot(handheld(eye, t, 0.12F), o.add(c.front.scale(4.0)).add(0, 1.4, 0), 60, 0, ft == 35).asFree();
            }
            if (ft < 105) { // high over him: the warden alone in the ring of them, the giant waiting beyond
                Vec3 eye = o.add(c.front.scale(-3.0)).add(c.right.scale(1.5)).add(0, 9.0, 0);
                return new Shot(handheld(eye, t, 0.04F), o.add(c.front.scale(1.5)), 58, 0, ft == 70).asFree();
            }
            // low and close in the clash, over his shoulder from behind, handheld
            Vec3 eye = o.add(c.front.scale(-6.5)).add(c.right.scale(-2.6)).add(0, 2.2, 0);
            return new Shot(handheld(eye, t, 0.12F), o.add(c.front.scale(1.5)).add(0, 1.6, 0), 56, 0, ft == 105).asFree();
        }
        if (t < b.sealed) {
            // the leap: wide round him in the air, the giant waiting
            float k = smooth((t - b.leap) / (double) (b.sealed - b.leap));
            double a = Math.toRadians(c.yaw + 100 - 60 * k);
            Vec3 mid = o.lerp(h.add(0, 4, 0), 0.4);
            return new Shot(mid.add(-Math.sin(a) * 11, 1.0, Math.cos(a) * 11), mid, 60, 0, t == b.leap).asFree();
        }
        if (t < b.verdict) {
            // far, side on: the seal, and flung back the length of the hall to his knees
            return new Shot(c.at(6.0, -17.5, 3.0), c.at(6.0, 0, 2.4), 64, 0, t == b.sealed).asFree();
        }
        if (t < b.curse) {
            // behind the kneeling warden: the giant over him, the legion behind the giant
            float k = smooth((t - b.verdict) / (double) (b.curse - b.verdict));
            return new Shot(handheld(c.at(-4.5 + 0.8 * k, 2.4, 2.2), t, 0.03F), c.at(12, 0, 4.0), (float) Mth.lerp(k, 54, 46), 0, t == b.verdict).asFree();
        }
        if (t < b.back) {
            // still: his master marching away with his army into the dark, the warden left at his gate
            float k = smooth((t - b.curse) / (double) (b.back - b.curse));
            return new Shot(c.at(-6.0 - 1.0 * k, 1.8, 3.6 + 0.3 * k), c.at(13, 0, 2.8), 56, 0, t == b.curse).asFree();
        }
        // ---- now again
        if (t < b.slain + 30) {
            float k = smooth((t - b.back) / (double) (b.slain + 30 - b.back));
            return new Shot(c.at(5.2 - 0.8 * k, 1.4, 1.6), at.add(0, 1.0, 0), (float) Mth.lerp(k, 46, 40), 0, false).asFree();
        }
        if (t < b.seal) {
            // past a lamp as it dies, him beyond it
            Vec3 lp = lamp(c, t < b.soul ? 0 : 1);
            Vec3 eye = lp.add(lp.subtract(at).normalize().scale(1.6)).add(0, 1.0, 0);
            return new Shot(handheld(eye, t, 0.04F), at.add(0, 1.0, 0), 42, 0, t == b.slain + 30 || t == b.soul).asFree();
        }
        if (t < b.rise) {
            // the seal on his breast, the bowed helm above it, trembling
            float k = smooth((t - b.seal) / (double) (b.rise - b.seal));
            return new Shot(handheld(c.at(4.6 - 0.6 * k, -1.4, 1.5), t, 0.05F), at.add(0, 1.1, 0), (float) Mth.lerp(k, 34, 28), 0, t == b.seal).asFree();
        }
        if (t < b.shadow) {
            // low and wide: the body hauled up on the curse's strings
            float k = smooth((t - b.rise) / (double) (b.shadow - b.rise));
            return new Shot(handheld(c.at(7.4 - 1.2 * k, -3.2 + 1.0 * k, 0.5), t, 0.05F), at.add(0, 1.0 + 0.8 * k, 0), (float) Mth.lerp(k, 58, 50), 3F * (1 - k), false).asFree();
        }
        if (t < b.title) {
            // close and low: the head snaps up
            float k = smooth((t - b.shadow) / (double) (b.title - b.shadow));
            return new Shot(handheld(c.at(5.4 - 0.8 * k, 1.6, 0.9), t, 0.04F), at.add(0, 2.0, 0), (float) Mth.lerp(k, 46, 40), 0, t == b.shadow).asFree();
        }
        float k = smooth((t - b.title) / (double) (b.end - b.title));
        double a = Math.toRadians(c.yaw - 50 + 100 * k);
        return new Shot(at.add(-Math.sin(a) * (6.0 + 1.2 * k), 0.8 + 0.6 * k, Math.cos(a) * (6.0 + 1.2 * k)), at.add(0, 1.9, 0), 46, (float) (3 * (1 - k)), false).asFree();
    }

    // ================================================================ the boss, now

    @Override
    public boolean hidden(SceneCtx c, PossessedPaladinEntity e, float time) {
        return full && time >= b.memory && time < b.back + 4;
    }

    /** Eons of the curse in him: bowed, the head hanging, the sword arm heavy. {@code w} of it. */
    private static void broken(PaladinPoseModel m, float w) {
        m.strain(0.85F * w);
        m.rot("head", 22F * w, 0, 8F * w);
        m.rot("rightArm", 12F * w, 0, 0);
    }

    @Override
    public void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        if (!full) {
            float idle = ramp(time, s.turn + 30, s.turn + 50);
            m.clip(PossessedPaladinAnimations4.awaken3, 8.6F + Math.min(Math.max(0F, time - s.turn) / 20F, 1.6F), 1F - idle);
            if (idle > 0) m.clip(NewPosessedPaladinAnimations.idle, (time % 80F) / 20F, idle);
            broken(m, 0.8F);
            return;
        }
        if (time < b.rise) {
            // slumped on his knees over the sword
            m.clip(PossessedPaladinAnimations4.sleep, (time % 120F) / 20F, 1F);
            m.ground(1F);
            m.breathe((time % 160F) / 160F);
            m.rot("head", 8F, 0, 4F);
            // the fingers on the hilt twitching
            float tw = Math.max(0F, Mth.sin(time * 0.9F)) * ramp(time, 90, 100) * (1F - ramp(time, 130, 140));
            m.rot("lowerarm", -10F * tw, 0, 0);
            m.rot("lowerarm2", -8F * tw, 0, 0);
            // the head lifting a little at the voice, never far
            float lift = ramp(time, b.gate, b.gate + 30) * (1F - ramp(time, b.gate + 70, b.gate + 110)) * 0.6F
                    + ramp(time, b.plea, b.plea + 30) * 0.8F;
            m.rot("head", -14F * lift, -5F * lift, 0);
            // the seal biting: a tremor through him
            float shiver = ramp(time, b.seal, b.seal + 6) * (1F - ramp(time, b.plea + 60, b.rise));
            m.rot("body", 1.6F * shiver * Mth.sin(time * 3.1F), 0, 1.2F * shiver * Mth.sin(time * 2.3F));
            return;
        }
        // hauled up: the awakening under the curse's strings, the body never his own
        float k = (time - b.rise) / 20F;
        float idle = ramp(time, b.rise + 196, b.rise + 216);
        m.clip(PossessedPaladinAnimations4.awaken3, Math.min(k * 0.9F, 10.2F), 1F - idle);
        if (idle > 0) m.clip(NewPosessedPaladinAnimations.idle, ((time - b.rise) % 80F) / 20F, idle);
        m.ground(1F - smooth(ramp(time, b.rise + 30, b.rise + 90)));
        float jerk = 0;
        for (int j : new int[]{18, 46, 84, 118}) jerk += ramp(time, b.rise + j, b.rise + j + 2) * (1F - ramp(time, b.rise + j + 2, b.rise + j + 12));
        m.rot("body", -10F * jerk, 0, 6F * jerk);
        m.rot("rightArm", -20F * jerk, 0, 0);
        // head hanging until the curse snaps it up; bowed always
        float snap = smooth(ramp(time, b.shadow, b.shadow + 4));
        m.rot("head", 34F * (1F - snap), 0, 8F * (1F - snap));
        broken(m, 1F - 0.35F * snap);
    }

    @Override
    public int light(SceneCtx c, PossessedPaladinEntity e, float time) {
        if (!full) return 13;
        float lit = 0;
        for (int i = 0; i < 4; i++) lit += lampLit(i, time);
        lit /= 4F;
        float cold = ramp(time, b.shadow, b.shadow + 30);
        return Mth.clamp((int) (14 * lit - 2F * cold), 8, 15);
    }

    /** Orion in the memory, posed by the scene's clock. */
    private void poseMemory(PaladinPoseModel m, float time) {
        if (time < b.warden) {
            m.clip(PossessedPaladinAnimations2.walkToTheRight, ((time - b.memory) % 30F) / 20F, 1F);
            return;
        }
        if (time < b.fight) {
            m.clip(NewPosessedPaladinAnimations.idle, ((time - b.memory) % 80F) / 20F, 1F);
            float salute = smooth(ramp(time, b.warden + 6, b.warden + 18)) * (1F - smooth(ramp(time, b.cold - 10, b.cold + 6)));
            if (salute > 0) m.clip(NewPosessedPaladinAnimations.parryNoHitUpper, 0.75F, salute);
            m.rot("head", -10F * salute, 0, 0);
            if (time >= b.theft && time < b.theft + K * STEP + 10) {
                float f = Math.max(0F, 1F - ((time - b.theft) % STEP) / 6F);
                m.rot("body", 9F * f, 0, 0);
                m.rot("head", 14F * f, 0, 0);
            }
            return;
        }
        if (time < b.leap) {
            // into the wall: the mod's own triple combo, the sweep, the double combo
            float ft = (time - b.fight) / 20F;
            if (ft < 3.83F) m.clip(NewPosessedPaladinAnimations.TripleCombo, ft, 1F);
            else if (ft < 6.08F) m.clip(NewPosessedPaladinAnimations.betterFastSweep, ft - 3.83F, 1F);
            else m.clip(NewPosessedPaladinAnimations.DoubleCombo, Math.min(ft - 6.08F, 2.66F), 1F);
            return;
        }
        if (time < b.sealed) {
            m.clip(NewPosessedPaladinAnimations.jumpSlash, Math.min((time - b.leap) / 20F * 0.62F, 2.08F), 1F);
            return;
        }
        float fly = ramp(time, b.sealed, b.sealed + 14);
        float land = smooth(ramp(time, b.sealed + 12, b.sealed + 22));
        m.rot("body", -38F * (1F - land) * Math.min(1F, fly * 4F), 0, 0);
        m.rot("rightArm", -60F * (1F - land), 0, -40F * (1F - land));
        m.rot("leftArm", -60F * (1F - land), 0, 40F * (1F - land));
        m.clip(PossessedPaladinAnimations4.sleep, ((time - b.sealed) % 120F) / 20F, land);
        m.ground(land);
        float lift = smooth(ramp(time, b.verdict, b.verdict + 14)) * (1F - smooth(ramp(time, b.curse, b.curse + 30)));
        m.rot("head", -26F * lift + 14F * land * (1F - lift), 0, 0);
        m.strain(0.4F * land * (1F - lift));
    }

    // ================================================================ sound, words, light

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        if (!full) {
            ambient(at, rnd, GOLD);
            if (t == 0) CineFx.fade(1F, 0.06F);
            if (t == 14) {
                CineFx.fade(0F, 0.06F);
                flat(ATTACK, 0.5F, 0.8F);
                flat("minecraft:entity.elder_guardian.curse", 0.3F, 0.6F);
            }
            if (t == 30 || t == 52) at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.55F);
            if (t == s.title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                        Component.translatable("cine.groidcinematics.paladin.epithet"), 0xB4BEC8, 0x4B8FD6, 14, 46, 22, 3.6F));
                com.groid.cinematics.cinema.client.CineSound.sting();
            }
            return;
        }
        float mem = memory(t);
        boolean now = mem < 0.5F;
        ambient(at, rnd, !now ? (cold(t) > 0.5F ? HELVAR : MEMORY) : t >= b.shadow ? HELVAR : GOLD);
        Vec3 eye = at.add(0, 1.4, 0);
        if (t == 0) {
            CineFx.fade(1F, 0.045F);
            CineFx.vignette(0.6F);
        }
        if (t == 6) CineFx.fade(0F, 0.03F);

        // ---- the crypt's own noise, under everything that is now
        if (now && t < b.title) {
            if (t % 60 == 5) flat("minecraft:block.beacon.ambient", 0.35F, 0.5F);
            if (rnd.nextInt(22) == 0) at("minecraft:block.pointed_dripstone.drip_water", at.add((rnd.nextDouble() - 0.5) * 16, 4, (rnd.nextDouble() - 0.5) * 16), 0.6F, 0.7F + rnd.nextFloat() * 0.3F);
            if (rnd.nextInt(90) == 0) flat("minecraft:ambient.cave", 0.45F, 0.6F + rnd.nextFloat() * 0.3F);
            if (rnd.nextInt(70) == 0) at("minecraft:block.chain.step", at.add((rnd.nextDouble() - 0.5) * 12, 3, (rnd.nextDouble() - 0.5) * 12), 0.5F, 0.5F);
            if (t < b.rise && t % 160 == 40) at("minecraft:item.armor.equip_chain", at, 0.5F, 0.45F);
            if (t < b.rise && t % 44 == 12) at("minecraft:entity.warden.heartbeat", at, 0.55F, 0.55F);
            if (rnd.nextInt(80) == 0) at("minecraft:entity.vex.ambient", at.add(0, 1.6, 0), 0.25F, 0.45F);
        }
        if (t == 2) {
            flat("minecraft:ambient.basalt_deltas.mood", 0.8F, 0.5F);
            flat("minecraft:block.respawn_anchor.ambient", 0.5F, 0.5F);
        }
        if (t == 96 || t == 112) at("minecraft:block.chain.place", at, 0.6F, 0.6F);
        if (t == b.gate) {
            line("o_gate", at, ORION, ORION_COLOR);
            at("minecraft:item.armor.equip_netherite", at, 0.6F, 0.5F);
        }

        // ---- the memory
        if (t == b.memory) {
            CineFx.flash(0xFFF3C4, 0.6F, 0.05F);
            CineFx.tint(MEMORY, 0.15F);
            flat("minecraft:item.goat_horn.sound.0", 0.7F, 0.8F);
            flat("minecraft:block.beacon.activate", 0.6F, 0.7F);
            flat("minecraft:block.bell.resonate", 0.5F, 0.8F);
        }
        if (t > b.memory && t < b.cold && t % 50 == 7) flat("minecraft:block.bell.resonate", 0.2F, 0.6F);
        if (t > b.memory && t < b.cold && rnd.nextInt(6) == 0)
            at("minecraft:item.armor.equip_iron", PaladinActors.rank(c, rnd.nextInt(K)), 0.45F, 0.7F + rnd.nextFloat() * 0.3F);
        if (t > b.memory + 10 && t < b.warden && (t - b.memory) % 15 == 0) at("minecraft:block.netherite_block.step", orionAt(c, t), 0.9F, 0.7F);
        if (t > b.memory && t < b.cold && t % 3 == 0) for (int i = 0; i < 6; i++)
            Ember.drift(brazier(c, i).add(0, 1.6, 0), new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.08, (rnd.nextDouble() - 0.5) * 0.02), "minecraft:flame", 20, 0.25F, GOLD, 0.9F);
        if (t == b.kingdom) line("o_kingdom", at, ORION, ORION_COLOR);
        if (t == b.warden) line("o_warden", at, ORION, ORION_COLOR);
        if (t == b.warden + 16) at(SWING, orionAt(c, t), 0.8F, 1.1F);
        if (t == b.warden + 22) {
            flat("minecraft:item.armor.equip_netherite", 1.0F, 0.75F);
            flat("minecraft:item.shield.block", 0.8F, 0.6F);
            flat("minecraft:entity.iron_golem.attack", 0.5F, 0.6F);
        }
        if (t == b.cold) {
            CineFx.tint(HELVAR, 0.18F);
            flat("minecraft:entity.ender_dragon.flap", 0.9F, 0.5F);
            flat("minecraft:block.fire.extinguish", 1.0F, 0.6F);
            flat("minecraft:block.beacon.deactivate", 0.7F, 0.5F);
            CineFx.shake(at, 20, 0.3F, 10);
        }
        if (t == b.cold + 14) flat("minecraft:event.raid.horn", 0.8F, 0.5F);
        if (t == b.cold + 40) flat("minecraft:ambient.soul_sand_valley.mood", 1.0F, 0.6F);
        boolean walking = (t > b.cold + 10 && t < b.arrive) || (t > b.curse + 14 && t < b.curse + 170);
        if (walking && (t % 18) == 0) {
            at("block_factorys_bosses:entity.knight.footstep", helvarAt(c, t), 1.2F, 0.8F);
            at("minecraft:entity.iron_golem.step", helvarAt(c, t), 1.0F, 0.5F);
            CineFx.shake(at, 30, 0.18F, 6);
        }
        if (t == b.helvar) line("o_helvar", at, ORION, ORION_COLOR);
        if (t == b.souls) {
            line("o_souls", at, ORION, ORION_COLOR);
            at("minecraft:block.respawn_anchor.charge", hand(c, t), 1.0F, 0.6F);
            at("minecraft:entity.elder_guardian.curse", hand(c, t), 0.5F, 0.5F);
        }
        for (int i = 0; i < K; i++) {
            int when = taken(i);
            Vec3 k = PaladinActors.rank(c, i).add(0, 1.5, 0);
            if (t == when) {
                at("minecraft:particle.soul_escape", k, 1.0F, 0.7F);
                at("minecraft:entity.wither.shoot", k, 0.45F, 0.55F + 0.03F * i);
                at("minecraft:entity.vex.hurt", k, 0.4F, 0.5F);
                CineFx.shake(at, 14, 0.22F, 5);
            }
            if (t == when + 8) {
                at("minecraft:entity.blaze.shoot", k, 0.5F, 0.5F);
                at("minecraft:item.firecharge.use", k, 0.4F, 0.6F);
            }
            if (t >= when && t < when + 12) for (int j = 0; j < 3; j++) soulEmbers(k, hand(c, t), rnd, SOUL, 0.9F);
            if (t >= when + 8 && t < b.curse + 60 && rnd.nextInt(4) == 0)
                Ember.drift(knightAt(c, i, t).add((rnd.nextDouble() - 0.5) * 0.8, 0.5 + rnd.nextDouble() * 1.8, (rnd.nextDouble() - 0.5) * 0.8),
                        new Vec3(0, 0.05, 0), "minecraft:flame", 20, 0.2F, EMBER, 0.8F);
            if (t > when + 18 && t < when + 66 && (t - when) % 9 == 0) at("minecraft:block.netherite_block.step", knightAt(c, i, t), 0.5F, 0.6F);
        }
        if (t == b.burn) line("o_burn", at, ORION, ORION_COLOR);
        if (t == b.fight) {
            flat(ATTACK2, 1.0F, 0.9F);
            flat("minecraft:item.goat_horn.sound.2", 0.5F, 0.7F);
        }
        for (int k = 0; k < STRUCK.length; k++) {
            int hit = b.fight + STRUCK_AT[k];
            if (t == hit - 6) at(SWING, orionAt(c, t), 1.0F, 0.9F + 0.1F * k);
            if (t == hit) {
                Vec3 kp = knightAt(c, STRUCK[k], t).add(0, 1.5, 0);
                at("minecraft:entity.zombie.attack_iron_door", kp, 0.9F, 0.7F);
                at("minecraft:item.shield.break", kp, 0.7F, 0.6F);
                CineFx.shake(at, 18, 0.5F, 6);
                CineFx.flash(0xFFE0A0, 0.12F, 0.12F);
                for (int j = 0; j < 14; j++) Ember.drift(kp, new Vec3((rnd.nextDouble() - 0.5) * 0.4, rnd.nextDouble() * 0.3, (rnd.nextDouble() - 0.5) * 0.4), "minecraft:flame", 18, 0.25F, EMBER, 0.9F);
            }
        }
        if (t == b.fight + 78 || t == b.fight + 124) at(SPIN, orionAt(c, t), 1.0F, 1.0F);
        // the battle's din: steel on steel all down the wall, fire, the charred knights' strikes
        if (t >= b.fight + 20 && t < b.leap) {
            if (t % 7 == 0) {
                int i = rnd.nextInt(K);
                Vec3 kp = knightAt(c, i, t).add(0, 1.6, 0);
                Vec3 spark = kp.lerp(orionAt(c, t).add(0, 1.6, 0), 0.5 + rnd.nextDouble() * 0.3);
                at(rnd.nextBoolean() ? "minecraft:entity.zombie.attack_iron_door" : "minecraft:block.anvil.place", spark, 0.7F, 0.8F + rnd.nextFloat() * 0.6F);
                for (int j = 0; j < 8; j++) Ember.drift(spark, new Vec3((rnd.nextDouble() - 0.5) * 0.5, rnd.nextDouble() * 0.35, (rnd.nextDouble() - 0.5) * 0.5),
                        "minecraft:end_rod", 10, 0.12F, 0xFFE0A0, 1F);
            }
            if (t % 11 == 3) at("block_factorys_bosses:entity.knight.combo" + (1 + rnd.nextInt(2)), knightAt(c, rnd.nextInt(K), t), 0.6F, 0.8F);
            if (t % 9 == 5) at(rnd.nextBoolean() ? SWING : ATTACK, orionAt(c, t), 0.8F, 0.9F + rnd.nextFloat() * 0.2F);
            if (t % 15 == 0) flat("minecraft:block.fire.ambient", 1.0F, 0.7F);
            if (t % 23 == 0) at("minecraft:entity.ravager.roar", knightAt(c, rnd.nextInt(K), t), 0.35F, 0.6F);
            if (rnd.nextInt(3) == 0) for (int j = 0; j < 2; j++)
                Ember.drift(c.at(10 + rnd.nextDouble() * 5, (rnd.nextDouble() - 0.5) * 14, 0.2), new Vec3(0, 0.06 + rnd.nextDouble() * 0.06, 0), "minecraft:flame", 30, 0.2F, EMBER, 0.7F);
            if (rnd.nextInt(5) == 0) Ember.drift(c.at(10 + rnd.nextDouble() * 5, (rnd.nextDouble() - 0.5) * 14, 0.4), new Vec3(0, 0.04, 0), "minecraft:large_smoke", 40, 0.4F, 0x333333, 0.5F);
        }
        // Helvar's host: their tread with his
        boolean hostWalk = (t > b.cold + 10 && t < b.arrive) || (t > b.curse + 14 && t < b.curse + 170);
        if (hostWalk && t % 9 == 4) at("minecraft:block.netherite_block.step", hostAt(c, rnd.nextInt(HOST), t), 0.6F, 0.6F);
        if (hostWalk && t % 13 == 0) at("minecraft:item.armor.equip_chain", hostAt(c, rnd.nextInt(HOST), t), 0.6F, 0.6F);
        if (t == b.leap) {
            flat(ATTACK3, 1.0F, 0.6F);
            flat("minecraft:item.trident.riptide_3", 0.8F, 0.5F);
        }
        if (t >= b.leap && t < b.sealed) CineFx.blur(0.12F);
        if (t == b.leap + 24) flat(SWING, 1.0F, 0.5F);
        if (t == b.sealed - 8) at("minecraft:entity.evoker.cast_spell", hand(c, t), 1.0F, 0.5F);
        if (t == b.sealed) {
            Vec3 chest = orionAt(c, t).add(0, 1.5, 0);
            at("minecraft:block.anvil.land", chest, 1.0F, 0.7F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.6F);
            flat("minecraft:block.end_portal.spawn", 0.5F, 0.7F);
            flat("minecraft:entity.elder_guardian.curse", 0.6F, 0.6F);
            CineFx.flash(0x6FB7E0, 0.5F, 0.05F);
            CineFx.shake(at, 40, 1.1F, 18);
        }
        if (t == b.sealed + 16) {
            at("minecraft:entity.iron_golem.damage", at, 1.0F, 0.45F);
            at("minecraft:block.netherite_block.break", at, 0.9F, 0.5F);
            CineFx.shake(at, 30, 0.8F, 10);
            for (int i = 0; i < 16; i++) dust(at, rnd);
        }
        if (t >= b.sealed + 18 && t < b.curse + 80 && t % 16 == 0) at("minecraft:block.chain.place", at, 0.7F, 0.45F + rnd.nextFloat() * 0.1F);
        if (t == b.verdict) helvarLine("p_gate", helvarAt(c, t), 0x6FB7E0);
        if (t == b.curse) line("o_curse", at, ORION, ORION_COLOR);
        if (t == b.curse + 60) flat("minecraft:event.raid.horn", 0.5F, 0.45F);
        if (t == b.back - 10) {
            CineFx.flash(0xFFF3C4, 0.35F, 0.04F);
            CineFx.tint(0, 0F);
            flat("minecraft:block.beacon.deactivate", 0.6F, 0.6F);
        }
        // ---- now again: the lamps going, the curse reading over each (the mod's own lines)
        if (t == b.slain - 6) {
            line("c_slain", at, CURSE, CURSE_COLOR);
            at("minecraft:block.fire.extinguish", lamp(c, 0), 1.0F, 0.6F);
            at("minecraft:entity.vex.ambient", eye, 0.4F, 0.4F);
        }
        if (t == b.soul - 6) {
            line("c_soul", at, CURSE, CURSE_COLOR);
            at("minecraft:block.fire.extinguish", lamp(c, 1), 1.0F, 0.55F);
            at("minecraft:entity.vex.ambient", eye, 0.4F, 0.35F);
        }
        if (t == b.seal - 4) at("minecraft:block.fire.extinguish", lamp(c, 2), 1.0F, 0.65F);
        if (t == b.slain - 6 || t == b.soul - 6 || t == b.seal - 4) {
            CineFx.shake(at, 18, 0.35F, 8);
            CineFx.flash(0x1B3A5C, 0.10F, 0.08F);
        }
        if (t == b.seal) {
            at("minecraft:block.anvil.land", eye, 0.55F, 1.5F);
            at("minecraft:entity.elder_guardian.curse", eye, 0.6F, 0.6F);
            at("minecraft:block.respawn_anchor.charge", eye, 0.9F, 0.7F);
            CineFx.shake(at, 26, 0.45F, 9);
        }
        if (t >= b.seal && t < b.rise && t % 30 == 0) at("minecraft:block.sculk_sensor.clicking", eye, 0.5F, 0.5F);
        if (t == b.plea) {
            line("o_plea", at, ORION, ORION_COLOR);
            CineFx.flash(0x6FB7E0, 0.08F, 0.08F);
        }
        if (t == b.rise) {
            flat("minecraft:entity.warden.emerge", 0.6F, 0.8F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.4F, 0.5F);
            CineFx.shake(at, 50, 0.7F, 14);
            for (int i = 0; i < 14; i++) dust(at, rnd);
        }
        for (int j : new int[]{18, 46, 84, 118}) {
            if (t == b.rise + j) {
                at("minecraft:block.chain.break", eye, 0.9F, 0.5F);
                at("minecraft:item.armor.equip_netherite", at, 1.0F, 0.5F);
                CineFx.shake(at, 20, 0.35F, 5);
            }
        }
        if (t >= b.rise && t < b.rise + 200 && (t - b.rise) % 22 == 8) at("minecraft:block.stone.break", at, 0.4F, 0.5F);
        if (t >= b.rise - 10 && t < b.shadow) for (int i = 0; i < 2; i++)
            soulEmbers(at.add((rnd.nextDouble() - 0.5) * 7, 0.2 + rnd.nextDouble() * 3, (rnd.nextDouble() - 0.5) * 7), eye, rnd, HELVAR, 0.7F);
        if (t == b.shadow) {
            line("c_shadow", at, CURSE, CURSE_COLOR);
            flat(ATTACK, 1.0F, 0.45F);
            flat("minecraft:entity.wither.spawn", 0.35F, 1.2F);
            flat("minecraft:entity.elder_guardian.curse", 0.7F, 0.5F);
            CineFx.shake(at, 70, 1.0F, 18);
            at("minecraft:block.fire.extinguish", lamp(c, 3), 1.2F, 0.5F);
            CineFx.flash(0x1B3A5C, 0.18F, 0.05F);
        }
        if (t >= b.shadow && t < b.title && t % 4 == 0)
            for (int i = 0; i < 2; i++) soulEmbers(eye, at.add((rnd.nextDouble() - 0.5) * 9, 3, (rnd.nextDouble() - 0.5) * 9), rnd, HELVAR, 0.7F);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                    Component.translatable("cine.groidcinematics.paladin.epithet"), 0xB4BEC8, 0x4B8FD6, 16, 60, 30, 4.2F));
            com.groid.cinematics.cinema.client.CineSound.sting();
            flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.5F);
        }
        if (t == b.release - 4) {
            flat(SWING, 1.0F, 0.6F);
            CineFx.flash(0xFFFFFF, 0.2F, 0.12F);
            CineFx.shake(at, 20, 0.7F, 8);
        }
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        if (!full) {
            for (int i = 0; i < 4; i++) drawLamp(c, ps, buffers, cam, i, 1F, time, 0);
            hall(ps, buffers, cam, at, time, 1F, VERDIGRIS);
            return;
        }
        float mem = memory(time);
        float cold = cold(time);
        if (mem > 0.01F) renderMemory(c, ps, buffers, cam, partial, time, mem, cold);
        for (int i = 0; i < 4; i++) {
            float lit = lampLit(i, time) * (1F - mem);
            drawLamp(c, ps, buffers, cam, i, lit, time, 0);
            int dies = lampDies(i);
            if (time >= dies - 4 && time <= dies + 34) {
                float head = ramp(time, dies - 2, dies + 16);
                stroke(ps, buffers, cam, lamp(c, i).add(0, 1.1, 0), at.add(0, 1.3, 0), 0.09F, head, 0.8F * (1F - ramp(time, dies + 16, dies + 34)));
            }
        }
        floorSeal(ps, buffers, cam, at, time, smooth(ramp(time, b.seal, b.seal + 60)) * (1F - 0.6F * ramp(time, b.title, b.title + 50)),
                1F + 0.8F * ramp(time, b.shadow, b.shadow + 10), HELVAR);
        shockwave(ps, buffers, cam, at, time, b.rise, 40, 13, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.shadow, 50, 18, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.shadow + 14, 50, 22, DEEP);
        if (time >= b.seal && time < b.shadow + 70) {
            float open = smooth(ramp(time, b.seal, b.seal + 40));
            float burn = 1F + 0.7F * (ramp(time, b.plea, b.plea + 12) * (1F - ramp(time, b.plea + 12, b.plea + 34)));
            burn *= 1F - 0.8F * ramp(time, b.title - 20, b.title + 20);
            sigil(ps, buffers, cam, at.add(0, 1.2, 0).add(c.front.scale(0.5)), 0.65, time * 1.7F, open, burn);
        }
        // the curse's strings: ink drawn from the dark of the vault into him as it hauls him up
        if (time >= b.rise - 10 && time < b.title + 20) {
            float a = ramp(time, b.rise - 10, b.rise + 10) * (1F - ramp(time, b.title - 10, b.title + 20));
            Vec3 chest = at.add(0, 1.6, 0);
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(i * 60 + 15);
                Vec3 top = at.add(Math.cos(ang) * 3.5, 9, Math.sin(ang) * 3.5);
                stroke(ps, buffers, cam, top, chest.add(Math.cos(ang) * 0.4, 0.2 * (i % 3), Math.sin(ang) * 0.4), 0.05F,
                        ramp(time, b.rise - 10 + i * 3, b.rise + 14 + i * 3), 0.7F * a);
            }
        }
        if (time >= b.shadow && time < b.title + 40) {
            float k = ramp(time, b.shadow, b.shadow + 40);
            Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, at.add(0, 0.05, 0), 0.3, 14 * k, 48,
                    col(HELVAR, 0.10F * k * (1F - ramp(time, b.title, b.title + 40))), col(DEEP, 0.06F));
        }
        hall(ps, buffers, cam, at, time, (1F - 0.5F * ramp(time, b.shadow, b.shadow + 40)) * (1F - mem), time >= b.shadow ? HELVAR : VERDIGRIS);
    }

    private void drawLamp(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam,
                          int i, float lit, float time, float grow) {
        Vec3 base = lamp(c, i);
        float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F) * Mth.sin(time * 0.37F + i);
        PaladinFx.lamp(ps, buffers, cam, base, lit, flick, 0.34F + grow);
        Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, base, 0.42, 0.14, 0.12, 8, col(0x2A2F38, 0.55F), col(0x14171D, 0.5F), 1, 1, 0, 0);
    }

    /** The kingdom as it was. */
    private void renderMemory(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam,
                              float partial, float time, float mem, float cold) {
        vision(ps, buffers, cam, at, mem, lerpRgb(0x2E2314, 0x0E1626, cold), lerpRgb(0x120D09, 0x060A12, cold), lerpRgb(0x40301E, 0x1A2434, cold));
        hall(ps, buffers, cam, c.at(2, 0, 0), time, mem * (1.3F - 0.5F * cold), cold > 0.5F ? HELVAR : MEMORY);
        Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, c.at(-3, 0, 0.05), 0.4, 10 * mem, 48, col(MEMORY, 0.08F * mem * (1F - cold)), col(DEEP, 0.04F * mem));
        for (int i = 0; i < 6; i++) {
            Vec3 bz = brazier(c, i);
            Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, bz, 1.4, 0.22, 0.16, 8, col(0x6A5530, 0.5F * mem), col(0x2A2010, 0.4F * mem), 1, 1, 0, 0);
            float lit = mem * (1F - cold);
            flame(ps, buffers, cam, bz.add(0, 1.75, 0), 0.7F + 0.1F * Mth.sin(time * 0.7F + i), GOLD, 0.8F * lit, 30 + i);
            flame(ps, buffers, cam, bz.add(0, 1.7, 0), 0.25F, HELVAR, 0.5F * mem * cold, 40 + i);
        }
        for (int i = 0; i < K; i++) {
            int when = taken(i);
            float up = smooth(ramp(time, b.memory + i * 2, b.memory + 18 + i * 2));
            float gold = 1F - ramp(time, when + 3, when + 12);
            float charred = ramp(time, when + 5, when + 16);
            float jolt = ramp(time, when, when + 3) * (1F - ramp(time, when + 5, when + 18));
            int hit = struck(i);
            float down = hit > 0 ? smooth(ramp(time, hit, hit + 10)) : 0F;
            float away = 1F - ramp(time, b.curse + 90, b.curse + 170);
            var clip = knightClip(i, time);
            PaladinActors.knight("pk" + i, knightAt(c, i, time).add(0, -1.4 * (1 - up), 0), knightFace(c, i, time), gold, charred, mem * up * away,
                    -22F * jolt + 75F * down, clip, knightSec(i, time, clip), ps, buffers, cam, partial);
            if (time >= when && time < when + 14) {
                Vec3 from = PaladinActors.rank(c, i).add(0, 1.5, 0);
                float k = ramp(time, when, when + 8);
                float a = 1F - ramp(time, when + 6, when + 14);
                Draw.strip(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, from, from.lerp(hand(c, time), k), 0.14F, col(SOUL, 0.75F * a * mem), col(HELVAR, 0.5F * a * mem));
                Draw.billboard(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, from.lerp(hand(c, time), k), 0.55F, i, col(SOUL, 0.8F * a * mem));
            }
        }
        float oa = mem * smooth(ramp(time, b.memory, b.memory + 16)) * (1F - ramp(time, b.back - 12, b.back + 8));
        int tint = col(CineHud.lerpColor(0xFFF3D8, 0xD8E8F4, cold), Math.min(1F, 1.2F * oa));
        PaladinActors.orion("paladin_memory", orionAt(c, time), orionFace(c, time), tint, m -> poseMemory(m, c.time(partial)), ps, buffers, cam, partial);
        if (time >= b.fight && time < b.sealed) {
            Vec3 o = orionAt(c, time).add(c.front.scale(1.2)).add(0, 1.6, 0);
            flame(ps, buffers, cam, o, 0.5F, GOLD, 0.35F * mem, 50);
        }
        float ha = smooth(ramp(time, b.cold + 6, b.cold + 40)) * mem * (1F - ramp(time, b.curse + 110, b.curse + 170));
        Vec3 h = helvarAt(c, time);
        boolean walking = (time > b.cold + 10 && time < b.arrive) || (time > b.curse + 14 && time < b.curse + 170);
        int act = walking ? PaladinHelvar.WALK : time >= b.leap && time < b.curse ? PaladinHelvar.SEAL : time >= b.souls - 10 && time < b.fight ? PaladinHelvar.HARVEST : PaladinHelvar.STAND;
        float gesture = act == PaladinHelvar.SEAL ? smooth(ramp(time, b.leap + 20, b.sealed - 6)) * (1F - smooth(ramp(time, b.verdict + 20, b.curse)))
                : act == PaladinHelvar.HARVEST ? smooth(ramp(time, b.souls - 10, b.souls + 20)) * (1F - smooth(ramp(time, b.fight - 20, b.fight))) : 0F;
        boolean drawn = PaladinActors.helvar(h, helvarFace(c, time), ha, act, time / 20F, gesture, ps, buffers, cam, partial);
        if (!drawn && ha > 0.01F) pillar(ps, buffers, cam, h, 7F, 0.9, 1F, 0.8F * ha, HELVAR);
        // his host, charred long ago, marching at his back
        float hostA = smooth(ramp(time, b.cold + 10, b.cold + 50)) * mem * (1F - ramp(time, b.curse + 100, b.curse + 170));
        boolean hostWalk = (time > b.cold + 10 && time < b.arrive) || (time > b.curse + 14 && time < b.curse + 170);
        for (int i = 0; i < HOST; i++) {
            var clip = hostWalk ? com.groid.cinematics.compat.legendary.host.CharredCine.WALK : com.groid.cinematics.compat.legendary.host.CharredCine.IDLE;
            PaladinActors.knight("ph" + i, hostAt(c, i, time), helvarFace(c, time), 0F, 1F, hostA, 0F, clip,
                    ((time + i * 11) / 20F) % Math.max(0.2F, clip.lengthInSeconds()), ps, buffers, cam, partial);
        }
        // the battlefield burning: fires where the wall meets him
        float war = ramp(time, b.fight, b.fight + 20) * (1F - ramp(time, b.curse + 40, b.back)) * mem;
        if (war > 0.01F) {
            for (int i = 0; i < 9; i++) {
                // behind the ring of them, never on the warden
                double fr = 11.0 + (i * 1.7) % 4.0, rr = ((i * 5) % 9 - 4) * 1.8;
                Vec3 fp = c.at(fr, rr, 0.05);
                float born = b.fight + i * 11;
                float k = ramp(time, born, born + 10);
                float flick = 0.75F + 0.25F * Mth.sin(time * 0.9F + i * 1.7F);
                flame(ps, buffers, cam, fp.add(0, 0.5, 0), (0.55F + 0.2F * (i % 3)) * flick, EMBER, 0.45F * k * war, 60 + i);
                flame(ps, buffers, cam, fp.add(0, 0.9, 0), 0.35F * flick, GOLD, 0.3F * k * war, 70 + i);
                Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, fp, 0.1, 1.6 * k, 20, col(EMBER, 0.18F * k * war), 0);
            }
        }
        float handK = Math.max(ramp(time, b.souls, b.souls + 20) * (1F - ramp(time, b.fight - 10, b.fight + 10)),
                ramp(time, b.leap + 20, b.sealed - 6) * (1F - ramp(time, b.sealed, b.sealed + 20)));
        if (handK > 0.01F) flame(ps, buffers, cam, hand(c, time), 0.7F + 0.12F * Mth.sin(time * 0.8F), HELVAR, 0.85F * handK * mem, 11);
        if (time >= b.sealed - 6 && time < b.back + 10) {
            float fly = ramp(time, b.sealed - 6, b.sealed);
            Vec3 chest = orionAt(c, time).add(0, 1.3, 0).add(c.front.scale(0.5));
            Vec3 pos = hand(c, time).lerp(chest, fly);
            float open = smooth(ramp(time, b.sealed, b.sealed + 16));
            float burn = (1F - ramp(time, b.back - 14, b.back + 6)) * (1.3F - 0.3F * ramp(time, b.sealed, b.sealed + 30));
            sigil(ps, buffers, cam, pos, 0.4 + 0.4 * open, time * 2.4F, Math.max(fly, open), burn * mem);
            shockwave(ps, buffers, cam, orionAt(c, time), time, b.sealed + 16, 40, 12, HELVAR);
            if (time < b.curse + 80) for (int i = 0; i < 6; i++) {
                double a = Math.toRadians(i * 60 + time * 0.6);
                Vec3 rim = c.at(0, 0, 0).add(Math.cos(a) * 2.8, 0.1, Math.sin(a) * 2.8);
                stroke(ps, buffers, cam, rim, c.at(0, 0, 1.3), 0.07F, ramp(time, b.sealed + 16 + i * 3, b.sealed + 30 + i * 3), 0.7F * mem);
            }
        }
    }

    private static int lerpRgb(int a, int b, float k) {
        return CineHud.lerpColor(a, b, Mth.clamp(k, 0F, 1F));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        if (!full) return PaladinFx.fog(0.3F, 26);
        float time = c.time(partial);
        float mem = memory(time);
        if (mem > 0.01F) {
            float cold = cold(time);
            return new Fog(mem, Mth.lerp(mem, 30, 44), Mth.lerp(cold, 0.08F, 0.02F), Mth.lerp(cold, 0.055F, 0.04F), Mth.lerp(cold, 0.025F, 0.09F));
        }
        float k = 0.3F + 0.7F * ramp(time, b.shadow - 20, b.shadow + 40);
        return PaladinFx.fog(k, Mth.lerp(k, 26, 14));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.tint(0, 0F);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
