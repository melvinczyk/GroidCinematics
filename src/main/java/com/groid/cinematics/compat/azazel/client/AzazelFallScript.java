package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.groid.cinematics.compat.azazel.AzazelBeats;
import com.groid.cinematics.cinema.client.CineCamera;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.azazel.client.AzazelStage.*;

/**
 * <b>The Mind Broken</b>, as {@link AzazelBeats.Fall} lays it out: his death. The mod's own ending (gold, the barrel, his removal) runs
 * once this is done.
 * <p>
 * His wings fail one pair at a time and he sinks, the bare face inside the wheel still talking. Why he did it: he saw the power the Grown
 * hold at the root of the world and only tend (the roots light up under the floor), so he took it, the sun and the moon and the blood of
 * the Titans, and pressed it into stone (the gems: Apotheosis's elements, the Titans' own); and every blade you break gives that power
 * back to him as dust (gear cracking into its rarity materials). Then his mind breaks, and everything it knew pours into you: the
 * rarities past Ancient (Apotheotic Additions' Artifact, Heirloom, Esoteric) and the gems he kept back. And he laughs (the owner,
 * 2026-10-18): you have no idea what you have unleashed. The new power will not stay in your hands; the beasts of the world will grow on
 * it; his mind is in yours, and every beast you slew is a memory in it to be fought again; and the Mythic ones felt his mind die and are
 * awake (their eyes opening in the black). What is left of him, an ember, sinks through the floor towards the body that sleeps in the
 * Overworld: it will come for what you took.
 */
public final class AzazelFallScript implements CineScript {
    private static final AzazelBeats.Fall B = new AzazelBeats.Fall();
    private static final float SCALE = 1.1F;
    private static final AzazelTalk.Line[] LINES = {
            AzazelTalk.voiced("no", B.no, 24, B.root - 4),
            AzazelTalk.voiced("root", B.root, 10, B.root2 - 2),
            AzazelTalk.voiced("root2", B.root2, 14, B.tend - 2),
            AzazelTalk.voiced("tend", B.tend, 24, B.took - 4),
            AzazelTalk.voiced("took", B.took, 8, B.took2 - 2),
            AzazelTalk.voiced("took2", B.took2, 24, B.dust - 4),
            AzazelTalk.voiced("dust", B.dust, 30, B.shatter - 2),
            // cut off as his mind breaks
            AzazelTalk.voiced("mine", B.shatter + 4, 10, B.absorb),
            AzazelTalk.voiced("unleash", B.unleash, 20, B.ladder + 10),
            AzazelTalk.voiced("u_tiers", B.tiers, 20, B.gems + 10),
            AzazelTalk.voiced("u_gems", B.ugems, 20, B.mem + 10),
            AzazelTalk.voiced("u_mem", B.mem + 16, 20, B.myth - 2),
            AzazelTalk.voiced("u_myth", B.myth, 30, B.ember - 4),
            AzazelTalk.voiced("keep", B.whisper, 30, B.title - 4)};
    private static final AzazelDescentScript.Act[] ACTS = {
            new AzazelDescentScript.Act(0, "break", 0), new AzazelDescentScript.Act(122, "hang", 16)};

    private double floorY;
    private boolean ready;
    @Nullable private AzazelEntity actor;

    private void setup(SceneCtx c) {
        if (ready) return;
        ready = true;
        floorY = floorY(c);
        Ghost.forget();
        // as the fight left him: no mask, the face inside the wheel
        actor = AzazelStage.actor(2);
    }

    /** Where he is: sinking from where he was struck to just over the floor. */
    private Vec3 base(SceneCtx c, double T) {
        double from = c.anchor.y, to = Math.min(from, floorY + 0.8);
        double y = Mth.lerp(smooth(prog(T, 20, 140)), from, to) + 0.12 * Math.sin(T * 0.06);
        return new Vec3(c.anchor.x, y, c.anchor.z);
    }

    private Vec3 face(SceneCtx c, double T) {
        return AzazelStage.face(base(c, T), SCALE);
    }

    private AzazelAnims.Frame frame(float T) {
        AzazelAnims.Frame f = AzazelDescentScript.perform(ACTS, T);
        // the wheel spins up as he draws the world's power through it, and cracks to a stop when his mind does
        float draw = (float) (smooth(prog(T, B.took, B.took + 40)) * (1 - smooth(prog(T, B.dust + 60, B.shatter))));
        f.turn("ring", 0, 0, draw * (T - B.took) * 9F);
        // talking from the face in the wheel: the body shudders with the words
        float talk = AzazelTalk.mouth(LINES, T);
        f.shift("main", 0, 0.6F * talk, 0);
        if (T >= B.shatter && T < B.absorb + 20) f.turn("main", 4 * Mth.sin(T * 2.1F), 0, 3 * Mth.sin(T * 1.7F));
        return f;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        setup(c);
        int t = c.t() + 1;
        double T = t;
        Vec3 face = face(c, T);
        double up = face.y - c.anchor.y;
        if (t < 64) {
            // struck: wide, a little low, his wings failing
            double k = smooth(prog(T, 0, 64));
            return new Shot(polar(c, 14 - 1.5 * k, 16 - 8 * k, 1.2 + 0.3 * k), face.add(0, 0.3, 0), 68 - 4 * (float) k, (float) (2 - 2 * k), t == 0);
        }
        if (t < B.no) {
            // the side: the last pair goes, he sinks
            double k = smooth(prog(T, 64, B.no));
            return new Shot(polar(c, 10.5, -28 + 6 * k, 1.0 + 0.5 * k), face, 60 - 6 * (float) k, (float) (-1.5 * k), t == 64);
        }
        if (t < B.root) {
            // in on the face in the wheel
            double k = smooth(prog(T, B.no, B.root));
            return new Shot(P(c, 11.5 - 1.5 * k, 0.2, up - 0.4), face, 42 - 6 * (float) k, 0, t == B.no);
        }
        if (t < B.tend) {
            // high over him, looking down: the roots of the world under the floor, the two serpents coiling through them
            double k = smooth(prog(T, B.root, B.tend));
            return new Shot(polar(c, 7 + 2 * k, 10 + 24 * k, 11 + 2 * k), P(c, -1.5, 0, -3), 74 - 4 * (float) k, (float) (2 * Math.sin(k * 2)), t == B.root).asFree();
        }
        if (t < B.took) {
            // flat along the floor, the light of the roots coming up through it, him small and broken above it
            double k = smooth(prog(T, B.tend, B.took));
            return new Shot(polar(c, 12 - 1.5 * k, -24 + 10 * k, 0.35), face.add(0, -1.2, 0), 70 - 6 * (float) k, (float) (-1.5 * k), t == B.tend);
        }
        if (t < B.dust) {
            // round him as the power comes up out of the roots and sets into stone
            double k = smooth(prog(T, B.took, B.dust));
            return new Shot(polar(c, 10.5 - 1 * k, -18 + 36 * k, 1.4 + 1.6 * k), face.add(0, 0.9, 0), 68 - 4 * (float) k, (float) (-1.5 + 3 * k), t == B.took);
        }
        if (t < B.shatter) {
            // low in front, the broken gear between you and him
            double k = smooth(prog(T, B.dust, B.shatter));
            return new Shot(P(c, 8.6 - 1.2 * k, -0.6, 1.0 + 0.3 * k), face.add(0, -1.0, 0), 62 - 6 * (float) k, 0, t == B.dust);
        }
        if (t < B.unleash) {
            // yours: everything he knew coming at you
            double k = smooth(prog(T, B.shatter, B.absorb));
            Vec3 eye = you(c).add(0, 1.62, 0);
            return new Shot(eye.add(c.front.scale(-1.2 * k)), face, 66 - 10 * (float) k, (float) (Math.sin(T * 0.9) * 1.6 * prog(T, B.absorb - 10, B.unleash)), t == B.shatter);
        }
        if (t < B.ladder) {
            // the broken face in the wheel, empty now, laughing at you: slowly in on it
            double k = smooth(prog(T, B.unleash, B.ladder));
            return new Shot(P(c, 7.5 - 2.5 * k, -0.8 + 0.6 * k, up - 0.6 + 0.3 * k), face, 44 - 10 * (float) k, (float) (-2 * k), t == B.unleash);
        }
        if (t < B.ember) {
            // black: held somewhere unseen while the frame shows what is now yours
            return new Shot(new Vec3(face.x + 0.3, face.y - 60, face.z + 0.3), new Vec3(face.x, face.y - 90, face.z), 70, 0, t == B.ladder).asFree();
        }
        if (t < B.title) {
            // the hall again: what is left of him; an ember leaves him and sinks into the floor, the camera following it down
            double k = smooth(prog(T, B.ember, B.title));
            Vec3 ember = ember(c, T);
            return new Shot(polar(c, 8.5 - 1.5 * k, 28, 4.5 + 2.5 * k), ember.lerp(face, 0.35 * (1 - k)), 60 - 6 * (float) k, (float) (1.5 * k), t == B.ember).asFree();
        }
        double k = smooth(prog(T, B.title, B.release));
        return new Shot(P(c, 13.5 + 1.5 * k, 0.5, 1.1 + 0.4 * k), P(c, 0, 0, 3.2 + 0.3 * k), 66, (float) (-1 + 2 * k), t == B.title);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        setup(c);
        RandomSource rnd = c.random(t);
        double T = t;
        Vec3 face = face(c, T);
        Vec3 floor = new Vec3(c.anchor.x, floorY, c.anchor.z);
        if (actor != null) actor.tickCount++;
        AzazelTalk.cues(c, LINES, t);
        if (t == 0) {
            CineFx.fade(0F, 0.06F);
            CineFx.tint(CRIMSON, 0.16F);
            CineFx.vignette(0.7F);
            CineFx.flash(PALE, 0.5F, 0.06F);
            CineSound.at("netherman:azazel_damage1", face, 4F, 0.6F);
            CineSound.at("netherman:shock", floor, 3F, 0.6F);
            CineFx.shake(face, 40, 0.35F, 24);
        }
        // each pair of wings gives out
        for (int at : new int[]{32, 52, 72}) {
            if (t == at) {
                CineSound.at("netherman:wing" + (1 + rnd.nextInt(3)), face, 3F, 0.45F);
                CineSound.at("netherman:statue_hurt" + (1 + rnd.nextInt(3)), face, 2.5F, 0.5F);
                CineFx.shake(face, 30, 0.12F, 8);
            }
        }
        if (t == 140) CineSound.at("netherman:stomp", floor, 3F, 0.45F);
        if (t == B.no - 8) CineSound.at("netherman:breath_azazel", face, 3F, 0.4F);
        // ---- the root of the world
        if (t == B.root + 10) {
            CineSound.at("minecraft:block.beacon.activate", floor, 3F, 0.5F);
            CineSound.at("netherman:church_ambient", floor, 2F, 0.45F);
            CineFx.tint(0x2E5A2A, 0.14F);
        }
        // ---- he took it: stone by stone
        for (int i = 0; i < TAKEN.length; i++) {
            if (t == takenAt(i)) {
                CineSound.at("minecraft:block.amethyst_block.resonate", face, 2.5F, 0.6F + 0.06F * i);
                CineSound.at("netherman:prison" + (1 + i % 4), face, 1.5F, 0.9F);
            }
            if (t >= takenAt(i) - 18 && t < takenAt(i) && t % 2 == 0) {
                Vec3 at = takenPos(c, i, T);
                Ember.converge(at.add((rnd.nextDouble() - 0.5) * 4, -2 - rnd.nextDouble() * 4, (rnd.nextDouble() - 0.5) * 4), at, "minecraft:glitter_4", 16, 0.1F, i < 2 ? PALE : GOLD, 0.9F);
            }
        }
        if (t == B.took) {
            CineSound.at("netherman:spinning_wheel", face, 3F, 0.5F);
            CineFx.tint(HONEY, 0.12F);
        }
        // ---- every blade you break
        for (int i = 0; i < GEAR.length; i++) {
            if (t == breakAt(i)) {
                CineSound.at("minecraft:entity.item.break", gearPos(c, i, T), 2.5F, 0.7F + 0.05F * i);
                CineSound.at("minecraft:block.anvil.land", gearPos(c, i, T), 0.8F, 0.6F);
                for (int p = 0; p < 18; p++) {
                    Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.2, rnd.nextDouble() * 0.15, (rnd.nextDouble() - 0.5) * 0.2);
                    Ember.drift(gearPos(c, i, T), v, "minecraft:glitter_4", 20 + rnd.nextInt(14), 0.08F, PALE, 0.9F);
                }
            }
        }
        // ---- his mind breaks
        if (t == B.shatter + 14) {
            CineSound.at("minecraft:block.glass.break", face, 4F, 0.4F);
            CineSound.at("netherman:azazel_damage2", face, 4F, 0.5F);
            CineFx.flash(PALE, 0.5F, 0.05F);
            CineFx.shake(face, 40, 0.5F, 50);
        }
        if (t == B.absorb - 6) {
            CineSound.flat("netherman:riftsound", 1.4F, 0.6F);
            CineSound.flat("netherman:whisper", 1.4F, 0.5F);
            CineSound.flat("minecraft:block.beacon.power_select", 1.4F, 0.5F);
        }
        if (t >= B.absorb - 6 && t < B.ladder && t % 4 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.8F, 0.6F + 0.02F * (t - B.absorb));
        if (t == B.unleash - 4) CineSound.at("netherman:breath_azazel", face, 2.5F, 0.4F);
        if (t == B.unleash + AzazelBeats.len("unleash") + 2) CineSound.at("netherman:laugh", face, 3F, 0.4F);
        if (t == B.ladder - 24) CineFx.flash(PALE, 1F, 0.015F);
        // the beasts of the world, their eyes in the black; then they go pale (memories); then the Mythic ones wake
        for (int i = 0; i < BEASTS; i++) if (t == beastAt(i)) CineSound.flat("minecraft:entity.warden.heartbeat", 0.25F, 0.6F + 0.03F * i);
        if (t == B.mem + 30) CineSound.flat("minecraft:block.respawn_anchor.charge", 0.9F, 0.5F);
        if (t == B.mem + 40) CineSound.flat("minecraft:block.beacon.power_select", 0.9F, 0.5F);
        for (int i = 0; i < MYTHIC.length; i++) {
            if (t == mythAt(i)) {
                CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.45F + 0.03F * i);
                CineSound.flat(i % 2 == 0 ? "minecraft:entity.elder_guardian.curse" : "minecraft:entity.ender_dragon.growl", 0.35F, 0.5F + 0.04F * i);
            }
        }
        if (t == B.myth + 4) CineSound.flat("minecraft:ambient.basalt_deltas.mood", 1F, 0.5F);
        // ---- what is now yours, standing up out of the black
        for (int i = 0; i < TIERS.length; i++) if (t == tierAt(i)) CineSound.flat("minecraft:block.note_block.chime", 0.8F, 0.6F + 0.1F * i);
        if (t == B.beyond) {
            CineSound.flat("minecraft:block.end_portal.spawn", 0.6F, 0.8F);
            CineSound.flat("netherman:giant_bell", 1F, 0.5F);
        }
        for (int i = 0; i < BEYOND.length; i++) {
            if (t == beyondAt(i)) {
                CineSound.flat("minecraft:block.beacon.activate", 1F, 0.8F + 0.2F * i);
                CineSound.flat("minecraft:block.amethyst_block.resonate", 1F, 0.5F + 0.15F * i);
            }
        }
        if (t == B.gems) CineSound.flat("minecraft:block.amethyst_cluster.break", 1F, 0.6F);
        if (t > B.gems && t < B.mem - 10 && t % 6 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.4F, 0.8F + 0.03F * ((t - B.gems) / 6));
        // ---- the ember
        if (t == B.ember) {
            CineFx.tint(BLOOD, 0.14F);
            CineSound.at("netherman:breath_azazel", face, 2F, 0.35F);
        }
        if (t == B.ember + 24) CineSound.at("minecraft:block.fire.extinguish", face, 2F, 0.5F);
        if (t > B.ember + 20 && t < B.title && t % 3 == 0) {
            Ember.drift(ember(c, T), new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.02, (rnd.nextDouble() - 0.5) * 0.02), "minecraft:flame", 14, 0.08F, CRIMSON, 0.9F);
        }
        if (t == B.whisper + 50) CineSound.at("netherman:riftsound", floor, 2F, 0.35F);
        if (t == B.title) {
            CineHud.title(new CineHud.Title(Component.translatable(K + "death"), Component.translatable(K + "death.sub"), GOLD, CRIMSON, 16, 48, 18));
            CineSound.at("netherman:giant_bell", floor, 3F, 0.4F);
        }
        moreSound(c, t, rnd, floor, face);
        if (t == B.release - 12) CineFx.tint(0, 0F);
    }

    /** The bed under his death: the drone, the roots and the serpents, the stone being made, the mind breaking. */
    private void moreSound(SceneCtx c, int t, RandomSource rnd, Vec3 floor, Vec3 face) {
        if (t % 90 == 0 && t < B.ladder - 20) CineSound.at("minecraft:ambient.basalt_deltas.mood", floor, 2.5F, 0.45F);
        if (t == 4) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1F, 0.5F);
        if (t == 20) CineSound.at("minecraft:entity.ender_dragon.growl", face, 3F, 0.45F);
        if (t >= 30 && t < 90 && t % 20 == 0) CineSound.at("minecraft:entity.ender_dragon.flap", face, 2F, 0.4F);
        if (t >= B.no && t < B.root && (t - B.no) % 26 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.5F);
        // the Grown: roots creaking under the floor, the serpents moving
        if (t == B.root + 4) CineSound.flat("minecraft:block.roots.break", 1F, 0.5F);
        if (t == B.root + 30) CineSound.flat("minecraft:block.beacon.ambient", 1.2F, 0.6F);
        if (t >= B.root + 34 && t < B.took && (t - B.root) % 30 == 4) CineSound.flat("minecraft:entity.ender_dragon.flap", 0.5F, 0.4F);
        if (t >= B.root + 40 && t < B.took && (t - B.root) % 46 == 0) CineSound.flat("minecraft:block.big_dripleaf.tilt_down", 0.8F, 0.5F);
        if (t == B.tend) CineSound.flat("minecraft:block.amethyst_block.resonate", 1F, 0.45F);
        // he took it
        if (t == B.took + 2) CineSound.flat("minecraft:block.respawn_anchor.charge", 1F, 0.5F);
        if (t >= B.took && t < B.dust && (t - B.took) % 18 == 0) CineSound.at("minecraft:block.beacon.ambient", face, 2F, 0.8F);
        // the dust
        if (t == B.dust) CineSound.flat("minecraft:block.grindstone.use", 1F, 0.5F);
        if (t == B.dust + 70) CineSound.flat("minecraft:block.smithing_table.use", 1F, 0.5F);
        // the mind breaks
        if (t == B.shatter) CineSound.at("minecraft:entity.ender_dragon.growl", face, 3F, 0.6F);
        if (t == B.shatter + 14) CineSound.flat("minecraft:entity.warden.sonic_boom", 1F, 0.6F);
        if (t == B.absorb) CineSound.flat("minecraft:entity.player.levelup", 1F, 0.5F);
        if (t == B.absorb + 6) CineSound.flat("minecraft:block.end_portal.spawn", 0.6F, 0.6F);
        // the ember, and the body far below
        if (t == B.ember + 40) CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.45F);
        if (t == B.ember + 70) CineSound.flat("minecraft:entity.warden.heartbeat", 1F, 0.45F);
        if (t == B.whisper + 60) CineSound.flat("minecraft:entity.warden.dig", 1F, 0.5F);
        if (t == B.title + 2) CineSound.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.45F);
    }

    // ------------------------------------------------------------------ what he took, and what you break

    /** The world's power he pressed into stone, in the order he names it: the sun, the moon, the Titans. */
    private static final String[] TAKEN = {"solar", "lunar", "inferno", "lightning", "forest", "earth", "tyrannical", "warlord"};

    private static int takenAt(int i) {
        int len = com.groid.cinematics.compat.azazel.AzazelBeats.len("took2");
        return i < 2 ? B.took2 + 4 + i * (int) (len * 0.16F) : B.took2 + (int) (len * 0.4F) + (i - 2) * 6;
    }

    private Vec3 takenPos(SceneCtx c, int i, double T) {
        Vec3 face = face(c, T);
        double a = Math.toRadians(-120 + 240.0 * i / (TAKEN.length - 1)) + T * 0.004;
        return face.add(c.right.scale(Math.sin(a) * 4.4)).add(c.front.scale(Math.cos(a) * 2.0)).add(0, 1.6 + 1.1 * Math.cos(a * 2), 0);
    }

    /** Gear that breaks down into what it was made from. */
    private static final ItemStack[] GEAR = {new ItemStack(Items.NETHERITE_SWORD), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.BOW),
            new ItemStack(Items.TRIDENT), new ItemStack(Items.NETHERITE_AXE), new ItemStack(Items.DIAMOND_HELMET)};

    private static int breakAt(int i) {
        return B.dust + 22 + i * 9;
    }

    private Vec3 gearPos(SceneCtx c, int i, double T) {
        double a = -1 + 2.0 * i / (GEAR.length - 1);
        return P(c, 4.4 + 0.6 * Math.abs(a), a * 2.6, 0).add(0, floorY - c.anchor.y + 1.5 + 0.25 * Math.sin(T * 0.07 + i), 0);
    }

    /** The ember that leaves him and sinks down through the floor, towards his body. */
    private Vec3 ember(SceneCtx c, double T) {
        Vec3 face = face(c, T);
        double k = smooth(prog(T, B.ember + 24, B.title - 10));
        return face.add(c.front.scale(0.5)).add(0, -(face.y - floorY + 3) * k, 0);
    }

    private static int tierAt(int i) {
        return B.ladder + 16 + i * 16;
    }

    private static int beyondAt(int i) {
        return B.beyond + 24 + i * 34;
    }

    // ------------------------------------------------------------------ world effects

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        setup(c);
        float T = c.time(partial);
        if (T >= B.ladder && T < B.ember) return;
        if (T < B.release) drawActor(actor, base(c, T), c.yaw, SCALE, frame(T), ps, buffers, cam, partial);
        drawGlow(c, ps, buffers, cam, T);
        drawRoots(c, ps, buffers, cam, T);
        drawSerpents(c, ps, buffers, cam, T);
        drawTaken(c, ps, buffers, cam, T);
        drawGear(c, ps, buffers, cam, T, partial);
        drawPour(c, ps, buffers, cam, T);
        drawEmber(c, ps, buffers, cam, T);
    }

    /** The face in the wheel, a red light that swells with the words; white through the cracks as the mind breaks. */
    private void drawGlow(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        Vec3 face = face(c, T);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float talk = AzazelTalk.mouth(LINES, T);
        float alive = Math.max(1F - (float) smooth(prog(T, B.absorb, B.absorb + 30)), 0.6F * (float) (smooth(prog(T, B.unleash - 10, B.unleash + 6)) * (1 - smooth(prog(T, B.ladder - 12, B.ladder)))));
        Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.3)), 1.6F + 1.4F * talk, 0F, Draw.argb((0.25F + 0.45F * talk) * alive, 1F, 0.15F, 0.12F));
        float crack = (float) (smooth(prog(T, B.shatter + 10, B.absorb)) * (1 - smooth(prog(T, B.absorb + 10, B.absorb + 40))));
        if (crack > 0) {
            Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.5)), 3F + 9F * crack, T * 0.02F, Draw.argb(0.7F * crack, 1F, 0.96F, 0.85F));
            Draw.billboard(gv, ps, cam, face.add(c.front.scale(0.5)), 14F * crack, -T * 0.01F, Draw.argb(0.3F * crack, 1F, 0.8F, 0.5F));
        }
        buffers.endBatch(gt);
    }

    /** The root of the world: veins of green and gold light branching out under the floor (drawn through it), and pulsing. */
    private void drawRoots(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float a = (float) (smooth(prog(T, B.root + 6, B.root + 50)) * (1 - smooth(prog(T, B.dust - 20, B.dust + 30))));
        if (a <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
        RandomSource r = c.random(4242);
        Vec3 centre = new Vec3(c.anchor.x, floorY - 9, c.anchor.z);
        for (int b = 0; b < 9; b++) {
            double ang = b * 0.698 + r.nextDouble() * 0.4;
            Vec3 prev = centre.add(0, -6, 0);
            int segs = 12;
            for (int s = 1; s <= segs; s++) {
                double k = (double) s / segs;
                double rad = 2 + 22 * k;
                double wob = Math.sin(k * 7 + b) * 1.6;
                Vec3 p = centre.add(Math.cos(ang + wob * 0.05) * rad + wob * Math.sin(ang), -6 + 9 * Math.sqrt(k) + Math.sin(k * 5 + b) * 0.8, Math.sin(ang + wob * 0.05) * rad - wob * Math.cos(ang));
                float pulse = 0.55F + 0.45F * Mth.sin(T * 0.12F - (float) k * 6 + b);
                float grow = (float) prog(T, B.root + 6 + k * 40, B.root + 16 + k * 40);
                if (grow <= 0) break;
                // draining to gold, towards him, once he starts taking
                float take = (float) prog(T, B.took, B.took + 40);
                float gr = Mth.lerp(take, 0.45F, 1F), gg = Mth.lerp(take, 0.95F, 0.78F), gb = Mth.lerp(take, 0.35F, 0.3F);
                int core = Draw.argb(0.95F * a * pulse * grow, gr, gg, gb), edge = Draw.argb(0.15F * a * grow, gr, gg, gb);
                Draw.strip(g, ps, cam, prev, p, 1.1 * (1.3 - k), core, edge);
                prev = p;
            }
        }
        // the streams he draws up out of them, into the wheel
        float take = (float) (smooth(prog(T, B.took, B.took + 30)) * (1 - smooth(prog(T, B.dust - 10, B.dust + 30))));
        if (take > 0) {
            Vec3 face = face(c, T);
            for (int s = 0; s < 7; s++) {
                double ang = s * 0.9 + T * 0.01;
                Vec3 from = centre.add(Math.cos(ang) * 9, 1, Math.sin(ang) * 9);
                Vec3 prev = from;
                for (int i = 1; i <= 10; i++) {
                    double k = i / 10.0;
                    Vec3 p = from.lerp(face, k).add(Math.cos(ang + k * 4) * (1 - k) * 2, 0, Math.sin(ang + k * 4) * (1 - k) * 2);
                    float flick = 0.6F + 0.4F * Mth.sin(T * 0.4F - i + s);
                    Draw.strip(g, ps, cam, prev, p, 0.18, Draw.argb(0.6F * take * flick, 1F, 0.85F, 0.45F), Draw.argb(0F, 1F, 0.7F, 0.3F));
                    prev = p;
                }
            }
        }
    }

    /**
     * The Grown's twin serpent gods, Day and Night: two long bodies of light, gold and deep blue, coiling round each other through the
     * roots under the floor (seen through it), as he names them.
     */
    private void drawSerpents(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        float a = (float) (smooth(prog(T, B.root + 30, B.root + 70)) * (1 - smooth(prog(T, B.took - 10, B.took + 30))));
        if (a <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
        Vec3 centre = new Vec3(c.anchor.x, floorY - 5, c.anchor.z);
        for (int sn = 0; sn < 2; sn++) {
            boolean day = sn == 0;
            Vec3 prev = null;
            int segs = 46;
            for (int i = 0; i <= segs; i++) {
                double u = (double) i / segs;
                // a slow circle round the hall under the floor, the two bodies twisting round the same path, half a turn apart
                double along = T * 0.012 + u * Math.PI * 1.7 + sn * Math.PI;
                double rad = 9 + 2.5 * Math.sin(u * 5 + T * 0.02);
                double twist = T * 0.08 + u * 14 + sn * Math.PI;
                Vec3 p = centre.add(Math.cos(along) * rad + Math.cos(twist) * 1.1, Math.sin(twist) * 1.1 + Math.sin(u * 3 + sn) * 1.5, Math.sin(along) * rad + Math.sin(twist) * 1.1);
                if (prev != null) {
                    // thick at the head, thin to the tail
                    double w = 0.15 + 0.75 * (1 - u);
                    float pulse = 0.7F + 0.3F * Mth.sin(T * 0.2F - (float) u * 9);
                    int core = day ? Draw.argb(0.9F * a * pulse, 1F, 0.82F, 0.3F) : Draw.argb(0.9F * a * pulse, 0.3F, 0.4F, 1F);
                    int edge = day ? Draw.argb(0.1F * a, 1F, 0.6F, 0.2F) : Draw.argb(0.1F * a, 0.2F, 0.2F, 0.8F);
                    Draw.strip(g, ps, cam, prev, p, w, core, edge);
                }
                prev = p;
            }
        }
    }

    /** The sun, the moon and the world's elements, each set into stone as he names it, hanging round him. */
    private void drawTaken(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.took || T > B.shatter + 40) return;
        Vec3 face = face(c, T);
        float suck = (float) smooth(prog(T, B.shatter + 10, B.absorb));
        for (int i = 0; i < TAKEN.length; i++) {
            float in = (float) smooth(prog(T, takenAt(i), takenAt(i) + 8));
            if (in <= 0) continue;
            float out = 1F - (float) smooth(prog(T, B.dust + 30, B.dust + 60)) * 0.6F;
            Vec3 p = takenPos(c, i, T).lerp(you(c).add(0, 1.6, 0), suck);
            float pop = 1F + 0.6F * (1F - (float) prog(T, takenAt(i), takenAt(i) + 10));
            gem(ps, buffers, cam, TAKEN[i], p, 1.3F * pop, (float) Math.sin(T * 0.03 + i) * 0.2F, in * out);
        }
    }

    /** Gear hanging before him, cracking one piece after another into its materials, which rise into the wheel as dust. */
    private void drawGear(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T, float partial) {
        if (T < B.dust - 10 || T > B.shatter + 20) return;
        var mc = Minecraft.getInstance();
        Vec3 face = face(c, T);
        for (int i = 0; i < GEAR.length; i++) {
            float in = (float) smooth(prog(T, B.dust - 10 + i * 3, B.dust + 6 + i * 3));
            Vec3 at = gearPos(c, i, T);
            if (T < breakAt(i)) {
                if (in <= 0) continue;
                // the item itself, turning slowly, shaking just before it goes
                float shake = (float) prog(T, breakAt(i) - 10, breakAt(i)) * 0.06F;
                ps.pushPose();
                ps.translate(at.x - cam.x + Mth.sin(T * 3.1F + i) * shake, at.y - cam.y, at.z - cam.z);
                ps.mulPose(Axis.YP.rotationDegrees(T * 2F + i * 60));
                ps.scale(1.1F * in, 1.1F * in, 1.1F * in);
                mc.getItemRenderer().renderStatic(GEAR[i], ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ps, buffers, mc.level, i);
                ps.popPose();
                buffers.endBatch();
                continue;
            }
            // broken: its materials rising to him, a different rarity from each piece (the last two the deepest)
            for (int m = 0; m < 4; m++) {
                Tier tier = TIERS[Math.min(TIERS.length - 1, i + (m == 3 ? 1 : 0))];
                float k = (float) prog(T, breakAt(i) + m * 3, breakAt(i) + m * 3 + 46);
                if (k <= 0 || k >= 1) continue;
                double e = smooth(k);
                Vec3 p = at.lerp(face, e).add(Math.sin(m * 1.7 + i) * 0.8 * (1 - e), Math.sin(Math.PI * e) * 1.2, Math.cos(m * 1.3 + i) * 0.8 * (1 - e));
                float fade = (float) (smooth(prog(T, breakAt(i) + m * 3, breakAt(i) + m * 3 + 6)) * (1 - prog(T, breakAt(i) + m * 3 + 36, breakAt(i) + m * 3 + 46)));
                gem(ps, buffers, cam, tier.material(), p, 0.8F, (float) (T * 0.06 + m), fade);
            }
        }
    }

    /** His mind breaking: everything it held, as light and gems, streaming out of the wheel into you. */
    private void drawPour(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.shatter + 20 || T >= B.unleash + 10) return;
        Vec3 face = face(c, T);
        Vec3 eye = you(c).add(0, 1.62, 0);
        float a = (float) smooth(prog(T, B.shatter + 20, B.absorb));
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        for (int s = 0; s < 16; s++) {
            RandomSource r = c.random(700 + s);
            Vec3 off = new Vec3(r.nextDouble() - 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.5).scale(2.4);
            double head = prog(T, B.shatter + 20 + s * 2, B.absorb + 10 + s * 2);
            if (head <= 0) continue;
            Vec3 from = face.add(off.scale(0.3)), to = from.lerp(eye.add(off.scale(0.6)), head);
            Draw.strip(g, ps, cam, from, to, 0.14 + 0.1 * r.nextDouble(), Draw.argb(0.55F * a, 1F, 0.92F, 0.7F), Draw.argb(0F, 1F, 0.8F, 0.4F));
        }
        for (int i = 0; i < 40; i++) {
            float start = B.absorb - 20 + i * 1.3F;
            float k = (float) prog(T, start, start + 22);
            if (k <= 0 || k >= 1) continue;
            RandomSource r = c.random(800 + i);
            Vec3 off = new Vec3(r.nextDouble() - 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.5).scale(3);
            Vec3 p = face.add(off.scale(0.4)).lerp(eye.add(off.scale(0.2)), inCubic(k));
            String name = i % 3 == 2 ? BEYOND[i % BEYOND.length].material() : ELEMENT_GEMS[(i * 5) % ELEMENT_GEMS.length];
            gem(ps, buffers, cam, name, p, 0.8F, (float) (T * 0.1 + i), 1F);
        }
    }

    /** What is left of him: an ember of red light, leaving the wheel and sinking through the floor (seen through it). */
    private void drawEmber(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float T) {
        if (T < B.ember + 10 || T > B.title + 30) return;
        float a = (float) (smooth(prog(T, B.ember + 10, B.ember + 24)) * (1 - smooth(prog(T, B.title, B.title + 30))));
        Vec3 p = ember(c, T);
        var gt = CineRenderTypes.additive(GLOW);
        VertexConsumer gv = buffers.getBuffer(gt);
        float pulse = 0.75F + 0.25F * Mth.sin(T * 0.25F);
        Draw.billboard(gv, ps, cam, p, 0.5F, 0F, Draw.argb(0.95F * a, 1F, 0.35F, 0.25F));
        Draw.billboard(gv, ps, cam, p, 1.6F * pulse, 0F, Draw.argb(0.45F * a, 1F, 0.12F, 0.1F));
        buffers.endBatch(gt);
        if (p.y < floorY) {
            VertexConsumer g = buffers.getBuffer(CineRenderTypes.glowThrough());
            Draw.billboard(g, ps, cam, p, 0.45F, 0F, Draw.argb(0.8F * a, 1F, 0.25F, 0.2F));
            Draw.ring(g, ps, cam, new Vec3(p.x, floorY + 0.03, p.z), 0.2, 0.9 * pulse, 32, Draw.argb(0.3F * a, 1F, 0.2F, 0.15F), Draw.argb(0F, 1F, 0.2F, 0.1F));
        }
    }

    // ------------------------------------------------------------------ the frame

    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float T = c.time(partial);
        int bar = Math.round(h * 0.11F * CineCamera.bars(partial));
        float black = (float) (smooth(prog(T, B.ladder - 8, B.ladder + 4)) * (1 - smooth(prog(T, B.ember - 14, B.ember + 6))));
        if (black > 0.01F) g.fill(0, 0, w, h, ((int) (black * 255) << 24));
        if (T >= B.ladder && T < B.ember) {
            drawLadder(g, w, h, T, black);
            drawNewGems(g, w, h, T, black);
            drawEyes(g, w, h, T);
        }
    }

    private static void icon(GuiGraphics g, String name, int x, int y, int size, float a) {
        if (a <= 0.01F) return;
        RenderSystem.enableBlend();
        g.setColor(1F, 1F, 1F, Mth.clamp(a, 0, 1));
        g.blit(tex(name), x, y, 0, 0, size, size, size, size);
        g.setColor(1F, 1F, 1F, 1F);
    }

    private static void centred(GuiGraphics g, Font font, String s, int cx, int y, float scale, int argb) {
        if (((argb >>> 24) & 255) < 6) return;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx, y, 0);
        pose.scale(scale, scale, 1);
        g.drawString(font, s, -font.width(s) / 2, 0, argb, false);
        pose.popPose();
    }

    /** The rarities, Common to Ancient, then the three past it, larger, each in its colour. */
    private void drawLadder(GuiGraphics g, int w, int h, float T, float black) {
        float out = 1F - (float) smooth(prog(T, B.gems - 10, B.gems + 10));
        if (out <= 0.01F) return;
        Font font = Minecraft.getInstance().font;
        float s = Math.max(1F, Math.min(2.2F, w / 640F));
        float head = (float) smooth(prog(T, B.ladder + 2, B.ladder + 14)) * out;
        centred(g, font, Component.translatable(K + "known").getString(), w / 2, (int) (h * 0.16F), 1.6F * s, rgba(PALE, head));
        // the six the world already knew, in a row; they sink and dim when the new ones come
        float sink = (float) smooth(prog(T, B.beyond, B.beyond + 20));
        int size = (int) (40 * s);
        int gap = (int) (size * 1.9F);
        int y0 = (int) (h * (0.34F - 0.08F * sink));
        for (int i = 0; i < TIERS.length; i++) {
            float a = (float) smooth(prog(T, tierAt(i), tierAt(i) + 8)) * out * (1F - 0.45F * sink);
            int x = w / 2 + (int) ((i - (TIERS.length - 1) / 2F) * gap);
            float rise = (1F - (float) smooth(prog(T, tierAt(i), tierAt(i) + 10))) * 8 * s;
            icon(g, TIERS[i].material(), x - size / 2, (int) (y0 + rise), size, a);
            int col = TIERS[i].color() < 0 ? rainbow(T * 0.01F + i * 0.1F, a) : rgba(TIERS[i].color(), a);
            centred(g, font, Component.translatable(K + "tier." + TIERS[i].key()).getString(), x, y0 + size + (int) (4 * s), s, col);
        }
        // past Ancient
        float beyond = (float) smooth(prog(T, B.beyond + 4, B.beyond + 16)) * out;
        centred(g, font, Component.translatable(K + "beyond").getString(), w / 2, (int) (h * 0.43F), 1.3F * s, rgba(GOLD, beyond));
        int big = (int) (60 * s);
        int bgap = (int) (big * 2.6F);
        int y1 = (int) (h * 0.5F);           // clear of the subtitles below
        for (int i = 0; i < BEYOND.length; i++) {
            float a = (float) smooth(prog(T, beyondAt(i), beyondAt(i) + 10)) * out;
            if (a <= 0.01F) continue;
            int x = w / 2 + (int) ((i - 1) * bgap);
            int col = BEYOND[i].color();
            // a burst of its colour behind it as it comes
            float burst = 1F - (float) prog(T, beyondAt(i), beyondAt(i) + 20);
            int r = (int) (big * (0.7F + 0.6F * burst));
            g.fill(x - r, y1 + big / 2 - 1, x + r, y1 + big / 2 + 1, rgba(col, 0.6F * a * burst));
            g.fill(x - 1, y1 + big / 2 - r, x + 1, y1 + big / 2 + r, rgba(col, 0.6F * a * burst));
            float bob = Mth.sin(T * 0.08F + i) * 2 * s;
            icon(g, BEYOND[i].material(), x - big / 2, (int) (y1 + bob), big, a);
            centred(g, font, Component.translatable(K + "tier." + BEYOND[i].key()).getString(), x, y1 + big + (int) (6 * s), 1.4F * s, rgba(col, a));
            centred(g, font, Component.translatable(K + "mat." + BEYOND[i].key()).getString(), x, y1 + big + (int) (20 * s), 0.9F * s, rgba(0xBFB3A0, a));
        }
    }

    /** The gems he kept back, turning in a ring, and what has changed. */
    private void drawNewGems(GuiGraphics g, int w, int h, float T, float black) {
        float a = (float) (smooth(prog(T, B.gems, B.gems + 16)) * (1 - smooth(prog(T, B.mem - 16, B.mem))));
        if (a <= 0.01F) return;
        Font font = Minecraft.getInstance().font;
        float s = Math.max(1F, Math.min(2.2F, w / 640F));
        centred(g, font, Component.translatable(K + "gems").getString(), w / 2, (int) (h * 0.16F), 1.3F * s, rgba(PALE, a));
        int n = DEEP_GEMS.length + TITAN_GEMS.length;
        int size = (int) (32 * s);
        float rx = w * 0.3F, ry = h * 0.22F;
        int cx = w / 2, cy = (int) (h * 0.5F);
        for (int i = 0; i < n; i++) {
            String name = i % 2 == 0 ? DEEP_GEMS[(i / 2) % DEEP_GEMS.length] : TITAN_GEMS[(i / 2) % TITAN_GEMS.length];
            float in = (float) smooth(prog(T, B.gems + i * 3F, B.gems + i * 3F + 14));
            double ang = Math.PI * 2 * i / n + T * 0.004;
            float depth = (float) (0.65 + 0.35 * Math.sin(ang));
            int sz = (int) (size * (0.7F + 0.5F * depth));
            int x = (int) (cx + Math.cos(ang) * rx * in), y = (int) (cy + Math.sin(ang) * ry * in);
            icon(g, name, x - sz / 2, y - sz / 2, sz, a * in * depth);
        }
        float lines = (float) smooth(prog(T, B.gems + 60, B.gems + 76)) * a;
        centred(g, font, Component.translatable(K + "gained.1").getString(), cx, cy - (int) (6 * s), s, rgba(GOLD, lines));
        centred(g, font, Component.translatable(K + "gained.2").getString(), cx, cy + (int) (8 * s), s, rgba(0xD8CCB4, lines));
    }

    private static final int BEASTS = 26;

    private static int beastAt(int i) {
        return B.ugems + 40 + i * 4;
    }

    /** The Mythic ones (the lore bible, 8.1), each its eyes' colour, waking one after another. */
    private static final int[] MYTHIC = {0x3FE0C8, 0xE8C060, 0x6FB8FF, 0xC070FF, 0xFFF0C0, 0xFF7A20, 0xFF3030, 0xD01848, 0xA8E8FF, 0xFFA030, 0x9A50FF};

    private static int mythAt(int i) {
        return B.myth + 8 + i * 9;
    }

    /** An eye, open {@code open} (0..1): an almond of its colour about a dark slit, a dim glow round it. */
    private static void eye(GuiGraphics g, int cx, int cy, int hw, int hh, float open, int rgb, float a) {
        if (open <= 0.01F || a <= 0.01F) return;
        int h = Math.max(1, (int) (hh * open));
        for (int dy = -h * 2; dy <= h * 2; dy++) {                     // the glow, twice as tall
            float q = dy / (float) (h * 2);
            int half = (int) (hw * 1.5F * (1 - q * q));
            g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, rgba(rgb, 0.12F * a));
        }
        for (int dy = -h; dy <= h; dy++) {
            float q = dy / (float) h;
            int half = (int) (hw * (1 - q * q));
            g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, rgba(rgb, a * (0.75F + 0.25F * (1 - Math.abs(q)))));
        }
        int slit = Math.max(1, hw / 8);
        g.fill(cx - slit, cy - h, cx + slit, cy + h + 1, rgba(0x050003, a));
    }

    /** "The beasts of your world": small red eyes opening across the black; they go pale (memories), and give way to the Mythic ones, huge. */
    private void drawEyes(GuiGraphics g, int w, int h, float T) {
        if (T < B.ugems + 36) return;
        float s = Math.max(1F, Math.min(2.2F, w / 640F));
        float leave = 1F - (float) smooth(prog(T, B.ember - 24, B.ember - 6));
        float gemsOut = (float) smooth(prog(T, B.mem - 16, B.mem));
        float pale = (float) smooth(prog(T, B.mem + 30, B.mem + 70));
        float small = (1F - (float) smooth(prog(T, B.myth - 10, B.myth + 20)) * 0.75F) * leave;
        RandomSource r = RandomSource.create(4711);
        for (int i = 0; i < BEASTS; i++) {
            int x = (int) (w * (0.06F + 0.88F * r.nextFloat())), y = (int) (h * (0.18F + 0.64F * r.nextFloat()));
            float open = (float) smooth(prog(T, beastAt(i), beastAt(i) + 6));
            float blink = (Mth.sin(T * 0.07F + i * 2.3F) > 0.97F) ? 0.15F : 1F;
            // over the gem ring they are dim; they come up when it goes
            float a = open * small * (0.35F + 0.65F * gemsOut);
            int col = pale > 0 ? lerpRgb(0xD02020, 0xBFE6FF, pale) : 0xD02020;
            int hw = (int) ((5 + r.nextInt(5)) * s), hh = (int) (hw * 0.4F), gap = (int) (hw * 2.6F);
            eye(g, x - gap / 2, y, hw, hh, open * blink, col, a);
            eye(g, x + gap / 2, y, hw, hh, open * blink, col, a);
        }
        for (int i = 0; i < MYTHIC.length; i++) {
            float open = (float) smooth(prog(T, mythAt(i), mythAt(i) + 12));
            if (open <= 0) continue;
            double ang = Math.PI * 2 * i / MYTHIC.length - Math.PI / 2;
            int x = (int) (w / 2F + Math.cos(ang) * w * 0.34F), y = (int) (h / 2F + Math.sin(ang) * h * 0.3F);
            int hw = (int) (20 * s), hh = (int) (8 * s), gap = (int) (hw * 2.7F);
            float breathe = 0.85F + 0.15F * Mth.sin(T * 0.1F + i);
            eye(g, x - gap / 2, y, hw, hh, open, MYTHIC[i], open * leave * breathe);
            eye(g, x + gap / 2, y, hw, hh, open, MYTHIC[i], open * leave * breathe);
        }
    }

    private static int lerpRgb(int a, int b, float k) {
        int r = (int) Mth.lerp(k, (a >> 16) & 255, (b >> 16) & 255), gg = (int) Mth.lerp(k, (a >> 8) & 255, (b >> 8) & 255), bb = (int) Mth.lerp(k, a & 255, b & 255);
        return (r << 16) | (gg << 8) | bb;
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float T = c.time(partial);
        float k = (float) (smooth(prog(T, B.ember, B.ember + 20)) * 0.4);
        return k <= 0.01F ? null : new Fog(k, 40, 0.04F, 0.01F, 0.01F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.tint(0, 0F);
        CineFx.vignette(0F);
    }
}
