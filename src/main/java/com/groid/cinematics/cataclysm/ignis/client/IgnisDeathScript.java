package com.groid.cinematics.cataclysm.ignis.client;

import com.groid.cinematics.cataclysm.CataFx;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.scene.VoiceBank;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.ramp;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.rot;

/**
 * The Extinguished Fire: his death. His collapse is his own (IGNIS_DEATH), held at its end while ours plays; Cataclysm's
 * own removal comes {@code FADE} ticks after {@code release}.
 * <pre>
 *  0       a slow arc round him as he falls; the world blurred at its edges
 *  50      collapsed: his flames gutter, smoke off his armour, the armour cooling grey
 *  quiet   his visor: "The fire... at last... grows quiet."   his eyes failing
 *  thanks  closer: "Thank you."   his eyes go out; a breath of smoke from the visor
 *  title   craned up and away over the dark arena: THE EXTINGUISHED FIRE
 *  release his ashes blown away as he goes
 * </pre>
 */
public final class IgnisDeathScript implements CineScript, IgnisStage.Acting {
    private final IgnisBeats.Death b = new IgnisBeats.Death();
    private final int gone = b.release + IgnisBeats.Death.FADE;
    /** Where he lay (he is removed before the scene ends). */
    @Nullable private Vec3 lay;
    @Nullable private Vec3 layHead;
    private Vec3 layFront = new Vec3(0, 0, 1);

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e != null && !e.isRemoved()) {
            lay = e.position();
            layHead = IgnisStage.headOr(e);
            layFront = IgnisFx.facing(e, c);
        }
        if (lay == null) return null;
        Vec3 f = layFront, side = new Vec3(-f.z, 0, f.x);
        Vec3 heart = e != null && !e.isRemoved() ? IgnisStage.heartOr(e) : lay.add(0, 1.5, 0);
        Vec3 head = layHead != null ? layHead : lay.add(0, 2, 0);
        if (t < 50) {
            double k = IgnisFx.smooth(t / 50.0);
            Vec3 d = f.yRot((float) Math.toRadians(25 + 55 * k));
            return new Shot(lay.add(d.scale(9 - 2 * k)).add(0, 2.6 - 0.8 * k, 0), heart, 56, t <= 0);
        }
        if (t < b.quiet) return new Shot(lay.add(side.scale(7.5)).add(f.scale(3)).add(0, 0.8, 0), heart, 58, t == 50);
        if (t < b.thanks) {
            double k = (t - b.quiet) / (double) (b.thanks - b.quiet);
            return new Shot(head.add(f.scale(9.0 - 1.5 * k)).add(side.scale(1.6)).add(0, 0.8, 0), head, 36, t == b.quiet);
        }
        if (t < b.title) return new Shot(head.add(f.scale(7.2)).add(side.scale(-0.8)).add(0, 0.6, 0), head, 32, t == b.thanks);
        // craned up and away over the dark arena
        double k = IgnisFx.smooth((t - b.title) / (double) (b.end - b.title));
        return new Shot(lay.add(f.scale(6 + 12 * k)).add(side.scale(2 * k)).add(0, 3 + 15 * k, 0), lay.add(0, 1, 0), 60, t == b.title).asFree();
    }

    @Override
    public void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time) {
        // his head sinks on his last words
        rot(m, "head", ramp(time, b.quiet, b.thanks + 30), 18, 0, 0);
        rot(m, "upperbody", ramp(time, b.quiet, b.thanks), 8, 0, 0);
    }

    @Override
    public IgnisStage.Look look(SceneCtx c, Ignis_Entity e, float time) {
        // his fire gutters: dimming with a stutter, then out
        float out = ramp(time, 40, b.title);
        float stutter = (float) (Math.sin(time * 2.3) * Math.sin(time * 0.9 + 1)) * 0.15F * (1 - out);
        float dim = 1F - 0.62F * out + stutter;
        float eyes = (0.55F - 0.35F * ramp(time, b.quiet, b.thanks)) * (1F - ramp(time, b.thanks + 8, b.thanks + 20));
        // on his last kindness, for a moment, his eyes burn gold
        float warm = VoiceBank.level(IgnisBeats.BANK, "death_thanks", time - b.thanks);
        eyes += 0.7F * warm;
        eyes += 0.3F * VoiceBank.level(IgnisBeats.BANK, "death_quiet", time - b.quiet) * (1F - out * 0.5F);
        eyes *= 0.85F + 0.15F * Mth.sin(time * 1.7F);
        return new IgnisStage.Look(0, dim, out, Math.max(0, eyes), warm > 0.05F ? 0xFFD27A : 0xFF8A3A, 0, 0, 0);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        RandomSource rnd = c.random(t);
        if (e != null && !e.isRemoved() && t < b.release && e.getAnimation() == Ignis_Entity.IGNIS_DEATH) e.setAnimationTick(b.animTick(t));
        if (t < 40) CineFx.blur(3F * (1F - t / 40F));
        CineFx.vignette(t < b.title ? 0.5F : 0.3F);
        Vec3 heart = e != null && !e.isRemoved() ? IgnisStage.heartOr(e) : lay == null ? c.anchor : lay.add(0, 1.5, 0);
        Vec3 head = layHead != null ? layHead : heart;
        if (t == 0) {
            CineFx.flash(0xFFE0C0, 0.4F, 0.04F);
            CataFx.flat("minecraft:entity.wither.death", 0.35F, 0.6F);
        }
        if (t > 40 && t < b.release) {
            // smoke and the last embers off him
            if (t % 2 == 0) {
                Ember.drift(heart.add((rnd.nextFloat() - 0.5) * 2.5, (rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 2.5), new Vec3(0, 0.04, 0),
                        "minecraft:big_smoke_" + rnd.nextInt(12), 60, 1.0F, 0x2A2626, 0.55F);
            }
            if (t % 4 == 0 && t < b.title) {
                Ember.drift(heart.add((rnd.nextFloat() - 0.5) * 2, rnd.nextFloat(), (rnd.nextFloat() - 0.5) * 2), new Vec3(0, 0.05 + rnd.nextFloat() * 0.04, 0),
                        "minecraft:flame", 30, 0.2F, 0xFFFFFF, 0.9F);
            }
            if ((t - 40) % 30 == 0 && t < b.title) CataFx.at("minecraft:block.fire.extinguish", heart, 1.2F, 0.5F + rnd.nextFloat() * 0.3F);
        }
        if (t == 0) {
            CineFx.shake(heart, 50, 1.2F, 30);
            CataFx.at("cataclysm:ignis_death", heart, 3, 0.9F);
        }
        // his kingdom leaving him: embers rising off him into the dark, a few at first, then a stream, as he names what he lost
        if (t >= b.quiet - 10 && t < b.thanks + 10) {
            int n = t % 2 == 0 ? 1 + (int) (2 * ramp(t, b.quiet, b.thanks)) : 0;
            for (int i = 0; i < n; i++) {
                Ember.drift(heart.add((rnd.nextFloat() - 0.5) * 2.4, (rnd.nextFloat() - 0.5) * 1.6, (rnd.nextFloat() - 0.5) * 2.4), new Vec3((rnd.nextFloat() - 0.5) * 0.02, 0.07 + rnd.nextFloat() * 0.06, (rnd.nextFloat() - 0.5) * 0.02),
                        "minecraft:flame", 70 + rnd.nextInt(40), 0.05F + rnd.nextFloat() * 0.05F, 0xFFFFFF, 0.9F);
            }
        }
        if (t == b.thanks + 12) {
            // a last warmth: one soft gold ring from him, and the bell
            CataFx.ring(head, 0, 0, 6F, 40, 0xFFD27A, 0.8F, true, 1);
            CataFx.flat("minecraft:block.bell.resonate", 0.5F, 0.9F);
        }
        if (t == b.quiet) CineSound.line(IgnisBeats.BANK, "death_quiet", head, IgnisIntroScript.NAME, 0xD8A070);
        if (t == b.thanks) CineSound.line(IgnisBeats.BANK, "death_thanks", head, IgnisIntroScript.NAME, 0xD8A070);
        if (t == b.thanks + 16) {
            CataFx.at("minecraft:block.candle.extinguish", head, 2, 0.6F);
            for (int i = 0; i < 6; i++) {
                Ember.drift(head, new Vec3((rnd.nextFloat() - 0.5) * 0.05, 0.06, (rnd.nextFloat() - 0.5) * 0.05), "minecraft:big_smoke_" + rnd.nextInt(12), 40, 0.6F, 0x606060, 0.6F);
            }
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.ignis.death"),
                    Component.translatable("cine.groidcinematics.ignis.death.sub"), 0xFFE7A8, 0xC88A3A, 18, 60, 30, 3.8F));
            CataFx.flat("minecraft:block.bell.resonate", 0.7F, 0.6F);
            CataFx.flat("minecraft:ui.toast.challenge_complete", 0.5F, 0.7F);
        }
        if (t == gone - 4 && lay != null) {
            // blown away: his ashes off on the wind
            CataFx.at("minecraft:entity.generic.extinguish_fire", lay.add(0, 1.5, 0), 3, 0.5F);
            Vec3 wind = layFront.yRot(1.2F).scale(0.25);
            for (int i = 0; i < 160; i++) {
                Vec3 p = lay.add((rnd.nextFloat() - 0.5) * 3, rnd.nextFloat() * 4, (rnd.nextFloat() - 0.5) * 3);
                Ember.drift(p, wind.add((rnd.nextFloat() - 0.5) * 0.1, 0.03 + rnd.nextFloat() * 0.08, (rnd.nextFloat() - 0.5) * 0.1),
                        rnd.nextFloat() < 0.7F ? "minecraft:generic_" + rnd.nextInt(8) : "minecraft:big_smoke_" + rnd.nextInt(12), 60 + rnd.nextInt(40),
                        rnd.nextFloat() < 0.7F ? 0.15F : 0.9F, 0x8A8480, 0.9F);
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 30, 90) * (1F - ramp(time, b.release, b.end)) * 0.65F;
        return new Fog(k, 30, 0.10F, 0.10F, 0.12F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
