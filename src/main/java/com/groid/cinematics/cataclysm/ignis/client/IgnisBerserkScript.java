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
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.ramp;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.rot;

/**
 * No Quarter, at a third of his health (his PHASE_3 held at its tick 20 until {@code release}).
 * <pre>
 *  0       snapped in close on his visor: "Enough!"
 *  cast    "Shield, and honour. I cast them aside!"   the shield held up before him, glowing red through its cracks
 *          as the camera works round it; metal straining
 *  release his own move runs on; the shield bursts at his tick 58: a white-red flash, the arena shaken; NO QUARTER
 *  burn    "Now... burn!" over his turn
 * </pre>
 */
public final class IgnisBerserkScript implements CineScript, IgnisStage.Acting {
    private final IgnisBeats.Berserk b = new IgnisBeats.Berserk();
    private final int shatter = b.release + (58 - IgnisBeats.Berserk.HOLD);

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return null;
        Vec3 f = IgnisFx.facing(e, c);
        Vec3 side = new Vec3(-f.z, 0, f.x);
        Vec3 base = e.position();
        Vec3 head = IgnisStage.headOr(e), shield = IgnisStage.shieldOr(e), heart = IgnisStage.heartOr(e);
        if (t < b.cast) {
            // snapped in on his visor; a jolt on "Enough!"
            double k = (t - b.enough) / 12.0;
            float roll = t >= b.enough && t < b.enough + 10 ? (float) (Math.sin(t * 2.1) * 3 * (1 - k)) : 0;
            return new Shot(head.add(f.scale(3.2)).add(side.scale(0.5)).add(0, -0.2, 0), head, 36, roll, t <= 0);
        }
        if (t < b.release) {
            // working round the shield as it glows
            double k = (t - b.cast) / (double) (b.release - b.cast);
            Vec3 d = f.yRot((float) Math.toRadians(-70 + 50 * k));
            return new Shot(shield.add(d.scale(4.2 - 0.8 * k)).add(0, 0.4 - 0.6 * k, 0), shield, 44, t == b.cast);
        }
        if (t < shatter + 12) {
            // pulled back for the burst
            double k = IgnisFx.smooth((t - b.release) / (double) (shatter - b.release));
            return new Shot(base.add(f.scale(7 + 3 * k)).add(side.scale(-3.5)).add(0, 2.2, 0), heart, 60, t == b.release);
        }
        if (t < b.burn) return new Shot(base.add(f.scale(12)).add(side.scale(2)).add(0, 1.0, 0), heart, 64, t == shatter + 12);
        // "Now... burn!": in on his face
        double k = (t - b.burn) / (double) Math.max(1, b.end - b.burn);
        return new Shot(head.add(f.scale(3.4 - 0.6 * k)).add(side.scale(-0.5)).add(0, -0.25, 0), head, 40, t == b.burn);
    }

    @Override
    public void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time) {
        // the shield brought up before him, its face to us
        float show = ramp(time, b.cast - 6, b.cast + 14) * (1F - ramp(time, b.release - 6, b.release + 4));
        rot(m, "left_arm_joint", show, -70, 0, -10);
        rot(m, "left_hand", show, -20, 0, 0);
        rot(m, "upperbody", show, 0, 18, 0);
        rot(m, "head", show, 10, -15, 0);
        // trembling as it strains
        float strain = ramp(time, b.cast + 20, b.release) * (1F - ramp(time, b.release, b.release + 4));
        rot(m, "left_arm_joint", strain, (float) Math.sin(time * 3.1) * 2.5F, 0, (float) Math.cos(time * 2.7) * 2F);
    }

    @Override
    public IgnisStage.Look look(SceneCtx c, Ignis_Entity e, float time) {
        float glow = ramp(time, b.enough + 10, shatter) * (1F - ramp(time, shatter - 1, shatter + 1));
        float pulse = 0.75F + 0.25F * (float) Math.sin(time * (0.6 + glow * 1.4));
        float eyes = 0.35F + 0.4F * ramp(time, 0, b.cast) + 0.5F * speaking(time);
        return new IgnisStage.Look(0, 1, 0, eyes, 0xFF3A10, 0, 0, glow * pulse);
    }

    private float speaking(float time) {
        return Math.max(Math.max(VoiceBank.level(IgnisBeats.BANK, "berserk_enough", time - b.enough), VoiceBank.level(IgnisBeats.BANK, "berserk_cast", time - b.cast)),
                VoiceBank.level(IgnisBeats.BANK, "berserk_burn", time - b.burn));
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return;
        if (t < b.release && e.getAnimation() == Ignis_Entity.PHASE_3) e.setAnimationTick(b.animTick(t));
        RandomSource rnd = c.random(t);
        Vec3 head = IgnisStage.headOr(e), shield = IgnisStage.shieldOr(e);
        CineFx.vignette(t < shatter ? 0.45F : 0.2F);
        CineFx.tint(0x600000, t >= b.cast && t < shatter ? 0.12F : t >= shatter && t < shatter + 30 ? 0.18F : 0);
        if (t == b.enough) {
            CineSound.line(IgnisBeats.BANK, "berserk_enough", head, IgnisIntroScript.NAME, 0xFF5A2A);
            CineFx.shake(head, 20, 0.5F, 12);
            CineFx.flash(0xFF3010, 0.18F, 0.05F);
        }
        if (t == b.cast) CineSound.line(IgnisBeats.BANK, "berserk_cast", head, IgnisIntroScript.NAME, 0xFF5A2A);
        if (t > b.cast && t < shatter && (t - b.cast) % 14 == 0) {
            // the shield straining: metal groaning, sparks off its cracks
            CataFx.at(rnd.nextBoolean() ? "minecraft:block.anvil.use" : "minecraft:block.chain.break", shield, 2, 0.4F + rnd.nextFloat() * 0.3F);
        }
        if (t > b.cast + 10 && t < shatter && t % 2 == 0) {
            Ember.drift(shield.add((rnd.nextFloat() - 0.5) * 1.6, (rnd.nextFloat() - 0.5) * 2.2, (rnd.nextFloat() - 0.5) * 1.6),
                    new Vec3((rnd.nextFloat() - 0.5) * 0.2, 0.1 + rnd.nextFloat() * 0.1, (rnd.nextFloat() - 0.5) * 0.2), "minecraft:lava", 18, 0.12F, 0xFFFFFF, 1);
        }
        if (t == shatter) {
            CineFx.flash(0xFFD0B0, 1.0F, 0.06F);
            CineFx.shake(shield, 45, 1.5F, 34);
            CataFx.flat("cataclysm:ignis_shield_break", 1.8F, 0.8F);
            CataFx.flat("minecraft:entity.generic.explode", 1.4F, 0.55F);
            CataFx.flat("minecraft:block.anvil.destroy", 1.2F, 0.6F);
            for (int i = 0; i < 70; i++) {
                Vec3 v = new Vec3(rnd.nextFloat() - 0.5, rnd.nextFloat() * 0.6, rnd.nextFloat() - 0.5).normalize().scale(0.4 + rnd.nextFloat() * 0.6);
                Ember.drift(shield, v, i % 3 == 0 ? "minecraft:lava" : "minecraft:flame", 20 + rnd.nextInt(15), 0.2F, 0xFFFFFF, 1);
            }
            // wrath: pillars of fire all round him
            for (int i = 0; i < 14; i++) {
                double ang = Math.PI * 2 * i / 14 + rnd.nextDouble() * 0.3, r = 6 + rnd.nextDouble() * 11;
                CataFx.strike(e.position().add(Math.cos(ang) * r, 0, Math.sin(ang) * r), 3.4F, 60, 6, i % 4, false);
            }
        }
        if (t == shatter + 8) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.ignis.berserk"),
                    Component.translatable("cine.groidcinematics.ignis.berserk.sub"), 0xFFB090, 0xC01008, 10, 40, 18, 3.4F));
            CataFx.flat("minecraft:entity.ravager.roar", 0.9F, 0.5F);
        }
        if (t == b.burn) CineSound.line(IgnisBeats.BANK, "berserk_burn", head, IgnisIntroScript.NAME, 0xFF5A2A);
    }

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return;
        IgnisFx.drawShockwave(e.position(), c.time(partial) - shatter, 30, 28, 0, ps, buffers, cam);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float red = ramp(time, b.cast, shatter) * 0.5F + 0.3F * ramp(time, shatter, shatter + 4);
        red *= 1F - ramp(time, b.burn, b.end);
        return red <= 0 ? null : new Fog(red, 36, 0.32F, 0.03F, 0.02F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
