package com.groid.cinematics.compat.cataclysm.monstrosity.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.NewNetherite_Monstrosity.Netherite_Monstrosity_Entity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.cataclysm.monstrosity.MonstrosityBeats;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Charter: the Netherite Monstrosity, the Builders' Ward of the Nether, dormant over Ignis's seal, waking because
 * something has come for the King. See {@link MonstrosityBeats.Charter}. Nothing is said. The Builders' script is drawn in
 * the enchanting-table alphabet (the closest the game has to a language nobody reads); the overwrite is Helvar's pale blue.
 */
public final class MonstrosityCharterScript implements CineScript {
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FIRE = GroidCinematics.id("textures/fx/fire_column.png");
    private static final Style GLYPHS = Style.EMPTY.withFont(new ResourceLocation("minecraft", "alt"));
    private static final int AMBER = 0xE8A848, BLUE = 0x9FD8FF;
    private static final Component HELVAR = Component.translatable("cine.groidcinematics.helvar.name");
    private static final int HELVAR_COLOR = 0x7FE8FF;
    /** The rune circle's radius, and how many glyphs stand round it. */
    private static final double RING = 7.5;
    private static final int RUNES = 16;

    private final MonstrosityBeats.Charter b = new MonstrosityBeats.Charter();
    private Vec3 base = Vec3.ZERO;
    private double height = 5.75;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 head = Vec3.ZERO;

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof Netherite_Monstrosity_Entity e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
        // the dark recess under its roof (its parts' own positions are not reliable on the client)
        head = base.add(0, height * 0.5, 0).add(front.scale(1.6));
    }

    /** Where the charter hangs in the air: before it, over the rune circle. */
    private Vec3 charter() {
        return base.add(front.scale(6.5)).add(0, 4.2, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        Vec3 text = charter();
        if (t < b.crane) {
            // from the dark, low and far: the floor, the ring, the shape behind
            double k = ramp(t, 0, b.crane);
            Vec3 eye = base.add(front.scale(15 - 2 * k)).add(side.scale(6 - 2 * k)).add(0, 0.5 + 0.4 * k, 0);
            return new Shot(eye, base.add(0, 2.2 + 0.8 * k, 0), 62, t <= 0);
        }
        if (t < b.script) {
            // round it and up: the whole hunched mass, its weight
            double k = ramp(t, b.crane, b.script);
            double ang = Math.toRadians(80 - 80 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            Vec3 eye = base.add(dir.scale(13.5 - 2.5 * k)).add(0, 1.0 + 3.8 * k, 0);
            return new Shot(eye, base.add(0, 2.6 + 0.6 * k, 0).add(front.scale(1.5 * k)), 56 - 8 * (float) k, t == b.crane);
        }
        if (t < b.tug) {
            // before it, the charter in the air and the machine behind: a slow push in
            double k = ramp(t, b.script, b.tug);
            Vec3 eye = base.add(front.scale(17 - 3 * k)).add(side.scale(2.5 * (1 - k))).add(0, 3.0 + 0.3 * k, 0);
            return new Shot(eye, text.add(0, -0.4, 0).add(front.scale(-2.2)), 46 - 6 * (float) k, t == b.script);
        }
        if (t < b.rewrite) {
            // the King strains: low among the fire, shaking, tipping over
            double k = ramp(t, b.tug, b.rewrite);
            RandomSource n = RandomSource.create(t * 31L);
            double sh = 0.05 + 0.16 * k;
            Vec3 eye = base.add(front.scale(9.5 - 2.5 * k)).add(side.scale(-3 + 4 * k)).add(0, 0.7 + 0.5 * k, 0)
                    .add((n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh);
            return new Shot(eye, base.add(0, 3.2, 0).add(front.scale(1.5)), 58 - 14 * (float) k, (float) (Math.sin(t * 0.9) * 2.5 * k + 5 * (1 - k)), t == b.tug);
        }
        if (t < b.rewrite + 16) {
            // crash in on the words as they are overwritten
            double k = ramp(t, b.rewrite, b.rewrite + 16);
            Vec3 eye = text.add(front.scale(9 - 5 * k)).add(0, -0.3, 0);
            return new Shot(eye, text, 38 - 12 * (float) k, t == b.rewrite);
        }
        if (t < b.sense) {
            // straight down on the circle as it turns blue
            double k = ramp(t, b.rewrite + 16, b.sense);
            Vec3 eye = base.add(side.scale(2.5)).add(0, 22 - 4 * k, 0);
            return new Shot(eye, base.add(front.scale(1.0)), 62, (float) (k * 25), t == b.rewrite + 16, true);
        }
        if (t < b.release) {
            // the eye, pale blue, and closer
            double k = ramp(t, b.sense, b.release);
            Vec3 eye = head.add(front.scale(14 - 4 * k)).add(side.scale(3.5 - 2.0 * k)).add(0, -0.6 + 0.6 * k, 0);
            return new Shot(eye, head.add(0, 0.4, 0), 42 - 8 * (float) k, t == b.sense);
        }
        // low and wide as it rises, then drawn back with the title
        double k = ramp(t, b.release, b.title + 30);
        double whip = ramp(t, b.release, b.release + 20);
        Vec3 eye = head.add(front.scale(12.5)).add(side.scale(1.6)).add(0, -1.5, 0).lerp(
                base.add(front.scale(11 + 6 * k)).add(side.scale(-3.5 + 2.5 * k)).add(0, 0.9 + 2.2 * k, 0), whip);
        double roarShake = 0.25 * (1 - ramp(t, b.release, b.release + 44));
        RandomSource rs = RandomSource.create(t * 17L);
        eye = eye.add((rs.nextFloat() - 0.5) * roarShake, (rs.nextFloat() - 0.5) * roarShake, (rs.nextFloat() - 0.5) * roarShake);
        return new Shot(eye, base.add(0, height * (0.5 + 0.2 * whip), 0).lerp(base.add(0, height * (0.6 + 0.1 * k), 0), whip), 38 + 26 * (float) whip, t == b.release);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (c.subject() instanceof Netherite_Monstrosity_Entity e && !e.isRemoved() && t < b.release) {
            // client side of the hold: its waking animation restarted every tick (its first frame, still)
            e.awakeAnimationState.start(e.tickCount);
        }
        if (t == 0) CineFx.fade(0F, 0.7F);

        // ---- under the floor: Ignis's pulse, the chains, the stone
        if (t < b.sense && t % 22 == 6) {
            float m = 0.6F + 0.5F * ramp(t, 0, b.sense);
            CineSound.flat("minecraft:entity.warden.heartbeat", m, 0.45F);
            CineFx.shake(base, 40, 0.03F + 0.05F * ramp(t, 0, b.sense), 6);
        }
        if (t >= b.circle && t < b.sense && t % 9 == 0 && rnd.nextFloat() < 0.8F) {
            Vec3 p = base.add((rnd.nextFloat() - 0.5) * 8, 0.5 + rnd.nextFloat() * 3, (rnd.nextFloat() - 0.5) * 8);
            CineSound.at(rnd.nextBoolean() ? "minecraft:block.chain.place" : "minecraft:block.chain.hit", p, 2.5F, 0.4F + rnd.nextFloat() * 0.3F);
        }
        if (t >= 50 && t < b.sense && t % 34 == 0) CineSound.at("minecraft:block.piston.extend", base.add(0, 2, 0), 3F, 0.4F);
        if (t >= 30 && t < b.sense && t % 40 == 14) {
            CineSound.at("minecraft:block.deepslate.break", base.add(0, 1, 0), 3F, 0.5F);
            for (int i = 0; i < 6; i++) {
                Ember.drift(base.add((rnd.nextFloat() - 0.5) * 6, height * (0.5 + rnd.nextFloat() * 0.5), (rnd.nextFloat() - 0.5) * 6), new Vec3(0, -0.05, 0),
                        "minecraft:generic_" + rnd.nextInt(8), 40, 0.35F, 0x5A5450, 0.7F);
            }
        }
        if (t < b.release) {
            // dust sifting off a thing that has stood still for ten thousand years; heat from below
            for (int i = 0; i < 2; i++) {
                Vec3 p = base.add((rnd.nextFloat() - 0.5) * 8, rnd.nextFloat() * height, (rnd.nextFloat() - 0.5) * 8);
                Ember.drift(p, new Vec3(0, -0.01 - rnd.nextFloat() * 0.02, 0), "minecraft:generic_" + rnd.nextInt(8), 50 + rnd.nextInt(30), 0.25F, 0x6A6460, 0.5F);
            }
            if (t >= b.circle && t % 2 == 0) {
                Vec3 p = base.add((rnd.nextFloat() - 0.5) * 12, 0.1, (rnd.nextFloat() - 0.5) * 12);
                Ember.drift(p, new Vec3(0, 0.03 + rnd.nextFloat() * 0.04, 0), "minecraft:flame", 40 + rnd.nextInt(30), 0.14F, 0xFFFFFF, 0.8F);
            }
        }

        // ---- the circle draws itself
        if (t == b.circle) CineSound.flat("minecraft:block.beacon.ambient", 0.9F, 0.5F);
        if (t >= b.circle && t < b.circle + 50 && t % 3 == 0) {
            int n = (t - b.circle) / 3;
            double a = Math.PI * 2 * n / RUNES;
            CineSound.at("minecraft:block.enchantment_table.use", base.add(Math.cos(a) * RING, 0.2, Math.sin(a) * RING), 2F, 0.5F + n * 0.03F);
        }

        // ---- the charter
        if (t == b.script) {
            CineSound.at("minecraft:block.beacon.activate", charter(), 4F, 0.5F);
            CineSound.at("minecraft:block.anvil.land", charter(), 3F, 0.35F);
            CineFx.shake(base, 40, 0.1F, 10);
        }
        if (t > b.script && t < b.tug && t % 5 == 0) CineSound.at("minecraft:block.enchantment_table.use", charter(), 2F, 0.6F + rnd.nextFloat() * 0.5F);

        // ---- the King strains: fire through the cracks, the words tremble
        if (t == b.tug) {
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.9F, 0.35F);
            CineSound.at("minecraft:entity.ravager.roar", base, 4F, 0.4F);
        }
        if (t >= b.tug && t < b.rewrite) {
            if (t % 6 == 0) {
                CineFx.shake(base, 50, 0.18F, 8);
                CineSound.at("minecraft:block.chain.break", base.add((rnd.nextFloat() - 0.5) * 8, 1, (rnd.nextFloat() - 0.5) * 8), 3F, 0.5F);
            }
            if (t % 4 == 0) CineSound.at("minecraft:block.fire.ambient", base, 4F, 0.5F);
            for (int i = 0; i < 4; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 2 + rnd.nextDouble() * (RING - 1);
                Ember.drift(base.add(Math.cos(a) * r, 0.1, Math.sin(a) * r), new Vec3(0, 0.12 + rnd.nextFloat() * 0.1, 0),
                        "minecraft:flame", 30, 0.3F, 0xFFFFFF, 0.9F);
            }
        }

        // ---- Helvar's hand: the overwrite, and the fire put out
        if (t == b.rewrite) {
            CineSound.at("minecraft:block.anvil.destroy", charter(), 4F, 0.4F);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 1F, 0.6F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.9F, 0.5F);
            CineSound.at("minecraft:entity.generic.extinguish_fire", base, 4F, 0.5F);
            CineFx.flash(BLUE, 0.3F, 0.06F);
            CineFx.shake(base, 50, 0.35F, 14);
            for (int i = 0; i < 70; i++) {
                double a = rnd.nextDouble() * Math.PI * 2;
                Ember.drift(base.add(Math.cos(a) * 1.5, 0.3, Math.sin(a) * 1.5), new Vec3(Math.cos(a) * 0.25, 0.04 + rnd.nextFloat() * 0.06, Math.sin(a) * 0.25),
                        "minecraft:big_smoke_" + rnd.nextInt(12), 50, 0.7F, 0x30343C, 0.7F);
            }
        }
        if (t > b.rewrite && t < b.rewrite + 24 && t % 3 == 0) CineSound.at("minecraft:block.candle.extinguish", charter(), 2F, 1.2F + rnd.nextFloat() * 0.5F);

        // ---- it senses: the eye
        if (t == b.sense) {
            CineSound.flat("minecraft:entity.warden.sonic_charge", 1F, 0.5F);
            CineSound.at("minecraft:block.respawn_anchor.set_spawn", head, 4F, 0.5F);
        }
        if (t > b.sense && t < b.release) {
            if (t % 7 == 0) CineSound.at("minecraft:entity.iron_golem.repair", head, 3F, 0.4F + rnd.nextFloat() * 0.3F);
            if (t % 5 == 0) {
                CineSound.at("minecraft:block.beacon.power_select", head, 2F, 0.5F + 0.5F * ramp(t, b.sense, b.release));
                CineFx.shake(base, 40, 0.08F + 0.2F * ramp(t, b.sense, b.release), 6);
            }
            // steam venting off its shoulders
            Ember.drift(base.add((rnd.nextFloat() - 0.5) * 5, height * 0.7, (rnd.nextFloat() - 0.5) * 5), new Vec3(0, 0.08, 0),
                    "minecraft:big_smoke_" + rnd.nextInt(12), 40, 0.8F, 0x808890, 0.6F);
        }

        // ---- Helvar's order, from nowhere: the circle and the eye answer his voice
        if (t == b.voice) {
            CineSound.line(MonstrosityBeats.BANK, MonstrosityBeats.ORDER, head, HELVAR, HELVAR_COLOR);
            CineFx.flash(BLUE, 0.1F, 0.1F);
        }
        if (t > b.voice && t < b.release && VoiceBank.level(MonstrosityBeats.BANK, MonstrosityBeats.ORDER, t - b.voice) > 0.55F && t % 4 == 0) {
            CineFx.shake(base, 40, 0.15F, 4);
        }

        // ---- it wakes, and roars
        if (t == b.release + 3) {
            // its head thrown back: the roar, from the chest outward
            CineFx.shake(base, 70, 1.0F, 46);
            CineFx.blur(5F);
            CineFx.flash(0xFFE0B0, 0.35F, 0.06F);
            CineSound.flat("minecraft:entity.ravager.roar", 1F, 0.3F);
            CineSound.flat("minecraft:entity.warden.roar", 1F, 0.45F);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.8F, 0.35F);
            for (int i = 0; i < 70; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, up = (rnd.nextDouble() - 0.2) * 0.4;
                Ember.drift(head.add(front.scale(1.2)), front.scale(0.4 + rnd.nextDouble() * 0.5).add(side.scale((rnd.nextDouble() - 0.5) * 0.5)).add(0, up, 0),
                        rnd.nextBoolean() ? "minecraft:flame" : "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.6F, rnd.nextBoolean() ? 0xFFFFFF : 0x808080, 0.8F);
            }
        }
        if (t > b.release + 3 && t < b.release + 28 && t % 3 == 0) CineFx.blur(3F * (1F - (t - b.release - 3) / 25F));
        if (t == b.release) {
            CineFx.shake(base, 60, 0.7F, 40);
            CineFx.flash(BLUE, 0.45F, 0.05F);
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.5F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.5F, 0.4F);
            for (int i = 0; i < 90; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 3 + rnd.nextDouble() * 3;
                Ember.drift(base.add(Math.cos(a) * r, 0.2, Math.sin(a) * r), new Vec3(Math.cos(a) * 0.2, 0.08 + rnd.nextFloat() * 0.12, Math.sin(a) * 0.2),
                        rnd.nextBoolean() ? "minecraft:flame" : "minecraft:generic_" + rnd.nextInt(8), 50, 0.4F, rnd.nextBoolean() ? 0xFFFFFF : 0x5A5450, 0.9F);
            }
        }
        if (t == b.release + 14) CineSound.at("minecraft:block.anvil.land", base, 5F, 0.3F);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.monstrosity.charter"),
                    Component.translatable("cine.groidcinematics.monstrosity.charter.sub"), 0xF2D9A0, 0x9FD8FF, 18, 60, 30, 3.8F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
            CineSound.flat("minecraft:ui.toast.challenge_complete", 0.4F, 0.6F);
        }
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        if (time < b.circle) return;
        circle(pose, buffers, cam, time);
        if (time >= b.tug - 4 && time < b.rewrite + 10) fireJets(pose, buffers, cam, time);
        if (time >= b.rewrite && time < b.rewrite + 40) shockwave(pose, buffers, cam, base.add(0, 0.12, 0), time - b.rewrite, 0.6F, 0.85F, 1F, 0.7F);
        for (int w = 0; w < 3; w++) {
            float k = time - (b.release + 3 + w * 7);
            if (k >= 0 && k < 40) shockwave(pose, buffers, cam, base.add(0, 0.12, 0), k, 1F, 0.8F, 0.5F, 1.2F);
        }
        if (time >= b.script - 6 && time < b.release + 24) charterText(pose, buffers, cam, time);
        if (time >= b.sense - 6) eye(pose, buffers, cam, time);
        if (time >= b.sense) lightPillars(pose, buffers, cam, time);
        energy(pose, buffers, cam, time);
        if (time >= b.tug - 2 && time < b.rewrite + 6) cracks(pose, buffers, cam, time);
        if (time >= b.sense + 4 && time < b.release + 10) lightning(pose, buffers, cam, time);
    }

    /** The Builders' circle on the floor: rings drawing themselves round, runes lighting in turn; spun up at the sense. */
    private void circle(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float draw = ramp(time, b.circle, b.circle + 56);
        float fade = 1F - ramp(time, b.release + 10, b.release + 50);
        if (fade <= 0.01F) return;
        boolean blue = time >= b.rewrite;
        float spin = time < b.sense ? 0F : (time - b.sense) * 0.012F * (1F + 3F * ramp(time, b.sense, b.release));
        float flick = 0.8F + 0.2F * Mth.sin(time * 0.35F);
        int[] rgb = blue ? new int[]{0x9F, 0xD8, 0xFF} : new int[]{0xE8, 0xA8, 0x48};
        int core = Draw.argb(0.85F * fade * flick, rgb[0] / 255F, rgb[1] / 255F, rgb[2] / 255F);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 96;
        Vec3 ctr = base.add(0, 0.06, 0);
        for (double rad : new double[]{RING, RING - 1.1, 2.6}) {
            float dir = rad < 3 ? -1 : 1;
            for (int i = 0; i < seg; i++) {
                if ((double) i / seg > draw) break;
                double a0 = Math.PI * 2 * i / seg + spin * dir, a1 = Math.PI * 2 * (i + 1) / seg + spin * dir;
                Draw.strip(g, pose, cam, ctr.add(Math.cos(a0) * rad, 0, Math.sin(a0) * rad), ctr.add(Math.cos(a1) * rad, 0, Math.sin(a1) * rad),
                        rad == RING ? 0.14 : 0.07, core, core);
            }
        }
        // spokes between the rings
        for (int i = 0; i < RUNES; i++) {
            if ((double) i / RUNES > draw) break;
            double a = Math.PI * 2 * (i + 0.5) / RUNES + spin;
            Draw.strip(g, pose, cam, ctr.add(Math.cos(a) * (RING - 1.1), 0, Math.sin(a) * (RING - 1.1)), ctr.add(Math.cos(a) * RING, 0, Math.sin(a) * RING), 0.06, core, core);
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the runes: a glyph each, lying flat on the floor between the rings
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < (RUNES); i++) {
            float on = ramp(time, b.circle + i * 3F, b.circle + i * 3F + 14);
            if (on <= 0.02F) continue;
            double a = Math.PI * 2 * i / RUNES + spin;
            Vec3 p = ctr.add(Math.cos(a) * (RING - 0.55), 0.01, Math.sin(a) * (RING - 0.55));
            MutableComponent glyph = Component.literal(String.valueOf((char) ('a' + (i * 7 + 3) % 26))).withStyle(GLYPHS);
            pose.pushPose();
            pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            pose.mulPose(Axis.YP.rotationDegrees((float) (-Math.toDegrees(a) - 90)));
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            pose.scale(0.09F, -0.09F, 0.09F);
            pose.translate(-font.width(glyph) / 2F, -4F, 0);
            int al = Mth.clamp((int) (255 * on * fade * flick), 4, 255);
            font.drawInBatch(glyph, 0, 0, (al << 24) | rgb[0] << 16 | rgb[1] << 8 | rgb[2], false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            buffers.endBatch();
            pose.popPose();
        }
    }

    /** Ignis under the floor: fire up through cracks round the circle, higher and wilder until Helvar's hand puts it out. */
    private void fireJets(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float up = ramp(time, b.tug - 4, b.tug + 14) * (1F - ramp(time, b.rewrite - 2, b.rewrite + 8));
        if (up <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        RandomSource r = RandomSource.create(77);
        for (int i = 0; i < 11; i++) {
            double a = Math.PI * 2 * i / 11 + r.nextDouble() * 0.4;
            double rad = 2.8 + r.nextDouble() * (RING - 3.4);
            double h = (2.5 + r.nextDouble() * 3) * up * (0.75 + 0.25 * Mth.sin(time * 0.5F + i * 2));
            Vec3 p = base.add(Math.cos(a) * rad, 0, Math.sin(a) * rad);
            int bot = Draw.argb(0.9F * up, 1F, 0.75F, 0.35F), top = Draw.argb(0F, 1F, 0.3F, 0.05F);
            Draw.tube(vc, pose, cam, p, h, 0.55, 0.25, 6, bot, top, 1.5F, 1F, -time * 0.06F, 0.4);
        }
        buffers.endBatch(CineRenderTypes.additive(FIRE));
    }

    /** A wave across the floor (the overwrite's, the roar's): {@code k} ticks old, in colour r g b, {@code speed} blocks a tick. */
    private void shockwave(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float k, float cr, float cg, float cb, float speed) {
        float r = 1 + k * speed;
        float a = 1F - k / 40F;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(g, pose, cam, at, r, r + 1.4 + k * 0.05, 64, Draw.argb(0.0F, cr, cg, cb), Draw.argb(0.55F * a, cr, cg, cb));
        Draw.ring(g, pose, cam, at, r + 1.4 + k * 0.05, r + 1.6 + k * 0.05, 64, Draw.argb(0.55F * a, cr, cg, cb), Draw.argb(0F, cr, cg, cb));
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The charter in the air: Builder script resolving letter by letter into HOLD THE GATE, then overwritten, HOLD THE KING. */
    private void charterText(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float alpha = ramp(time, b.script - 6, b.script + 16) * (1F - ramp(time, b.release - 6, b.release + 22));
        if (alpha <= 0.01F) return;
        Vec3 at = charter();
        boolean blue = time >= b.rewrite;
        int col = blue ? BLUE : AMBER;
        float fr = ((col >> 16) & 255) / 255F, fg = ((col >> 8) & 255) / 255F, fb = (col & 255) / 255F;
        // the backing glow, pulsing with the King's heartbeat
        float pulse = 0.65F + 0.35F * Mth.sin(time * 0.285F) * (time < b.rewrite ? 1F : 0.4F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(vc, pose, cam, at, 5F, 0F, Draw.argb(0.4F * alpha * pulse, fr, fg, fb));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        // it trembles while he strains, and breaks into the overwrite
        float shake = time >= b.tug && time < b.rewrite ? 0.05F + 0.1F * ramp(time, b.tug, b.rewrite) : time >= b.rewrite && time < b.rewrite + 8 ? 0.16F : 0F;
        RandomSource r = RandomSource.create((long) (time * 2));
        Vec3 jit = side.scale((r.nextFloat() - 0.5) * shake).add(0, (r.nextFloat() - 0.5) * shake, 0);
        String last = blue ? "KING" : "GATE";
        float lastTime = blue ? time - b.rewrite : time - b.script - 12;
        drawLine(pose, buffers, cam, at.add(0, 0.65, 0).add(jit), "HOLD THE", time - b.script, col, alpha);
        drawLine(pose, buffers, cam, at.add(0, -0.55, 0).add(jit), last, lastTime, col, alpha);
    }

    /**
     * One line of the charter, centred on {@code at}, facing the scene's front. Each letter is first a glyph of the alt
     * alphabet, then settles into its letter, one every three ticks from {@code age} 0.
     */
    private void drawLine(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, String text, float age, int rgb, float alpha) {
        if (age < 0) return;
        Font font = Minecraft.getInstance().font;
        float s = 0.13F;
        int resolved = (int) (age / 3F);
        MutableComponent line = Component.empty();
        long seed = (long) (age / 2);
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == ' ') line.append(" ");
            else if (i < resolved) line.append(Component.literal(String.valueOf(ch)));
            else line.append(Component.literal(String.valueOf((char) ('a' + Math.floorMod(seed * 31 + i * 7, 26)))).withStyle(GLYPHS));
        }
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(-yawOf()));
        pose.scale(s, -s, s);
        pose.translate(-font.width(line) / 2F, -4F, 0);
        int a = Mth.clamp((int) (255 * alpha), 4, 255);
        font.drawInBatch(line, 0, 0, (a << 24) | rgb, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        buffers.endBatch();
        pose.popPose();
    }

    private float yawOf() {
        return (float) (Mth.atan2(-front.x, front.z) * Mth.RAD_TO_DEG);
    }

    /** The eye in its recess: pale blue, the colour of the candles that hold the King. */
    private void eye(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, b.sense, b.sense + 24) * (1F - ramp(time, b.release + 40, b.release + 80) * 0.6F);
        if (k <= 0.01F) return;
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.9F) + 0.5F * VoiceBank.level(MonstrosityBeats.BANK, MonstrosityBeats.ORDER, time - b.voice);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FLARE));
        Draw.billboard(vc, pose, cam, head, 1.1F * k * flick, time * 0.01F, Draw.argb(0.85F * k, 0.7F, 0.9F, 1F));
        Draw.billboard(vc, pose, cam, head, 2.4F * k, -time * 0.008F, Draw.argb(0.3F * k, 0.5F, 0.75F, 1F));
        buffers.endBatch(CineRenderTypes.additive(FLARE));
        VertexConsumer gl = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(gl, pose, cam, head, 5F * k, 0F, Draw.argb(0.22F * k, 0.4F, 0.65F, 1F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    /** Pale columns of light rising from the circle's eight points as it spins up. */
    private void lightPillars(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, b.sense, b.sense + 30) * (1F - ramp(time, b.release + 8, b.release + 40));
        if (k <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        float spin = (time - b.sense) * 0.02F;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8 + spin;
            Vec3 p = base.add(Math.cos(a) * (RING - 0.5), 0, Math.sin(a) * (RING - 0.5));
            Draw.tube(vc, pose, cam, p, 9 * k, 0.28, 0.1, 6, Draw.argb(0.4F * k, 0.6F, 0.85F, 1F), Draw.argb(0F, 0.6F, 0.85F, 1F), 1.5F, 1F, -time * 0.05F, 0);
        }
        buffers.endBatch(CineRenderTypes.additive(FIRE));
    }

    /** Beams of the circle's light running in to the machine, pulses riding them; amber, then Helvar's blue. */
    private void energy(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, b.circle + 30, b.circle + 60) * (1F - ramp(time, b.release, b.release + 14));
        if (k <= 0.01F) return;
        boolean blue = time >= b.rewrite;
        float r = blue ? 0.6F : 1F, g = blue ? 0.85F : 0.7F, bl = blue ? 1F : 0.3F;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        float spin = time < b.sense ? 0F : (time - b.sense) * 0.012F * (1F + 3F * ramp(time, b.sense, b.release));
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8 + spin;
            Vec3 from = base.add(Math.cos(a) * (RING - 1.1), 0.15, Math.sin(a) * (RING - 1.1));
            Vec3 to = base.add(Math.cos(a) * 1.8, height * 0.55, Math.sin(a) * 1.8);
            int dim = Draw.argb(0.12F * k, r, g, bl);
            Draw.strip(vc, pose, cam, from, to, 0.05, dim, dim);
            // three pulses riding in; faster as it nears waking
            float speed = 0.02F + 0.04F * ramp(time, b.sense, b.release);
            for (int p = 0; p < 3; p++) {
                float u = (time * speed + i * 0.13F + p / 3F) % 1F;
                Vec3 c0 = from.lerp(to, u), c1 = from.lerp(to, Math.min(1F, u + 0.07F));
                int hot = Draw.argb(0.9F * k * (1F - u * 0.4F), r, g, bl);
                Draw.strip(vc, pose, cam, c0, c1, 0.14, hot, hot);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Ignis's weight in the floor: jagged cracks of fire running out from under the machine while he strains. */
    private void cracks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float grow = ramp(time, b.tug - 2, b.tug + 16);
        float fade = 1F - ramp(time, b.rewrite - 4, b.rewrite + 6);
        if (grow <= 0.01F || fade <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(5150);
        float flick = 0.7F + 0.3F * Mth.sin(time * 0.8F);
        for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * i / 9 + r.nextDouble() * 0.5;
            Vec3 p = base.add(Math.cos(a) * 2.2, 0.1, Math.sin(a) * 2.2);
            int steps = 9;
            for (int s = 0; s < steps; s++) {
                if ((float) s / steps > grow) break;
                a += (r.nextDouble() - 0.5) * 0.7;
                Vec3 n = p.add(Math.cos(a) * 0.8, 0, Math.sin(a) * 0.8);
                int hot = Draw.argb(0.95F * fade * flick, 1F, 0.55F, 0.12F);
                Draw.strip(vc, pose, cam, p, n, 0.11 * (1.0 - s * 0.07), hot, hot);
                p = n;
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The spun-up circle throwing arcs at the machine: jagged and brief. */
    private void lightning(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        long seed = (long) (time / 2);
        RandomSource r = RandomSource.create(seed * 977 + 13);
        int bolts = 2 + (int) (3 * ramp(time, b.sense, b.release));
        for (int n = 0; n < bolts; n++) {
            double a = r.nextDouble() * Math.PI * 2;
            Vec3 from = base.add(Math.cos(a) * (RING - 0.5), 8 * r.nextFloat(), Math.sin(a) * (RING - 0.5));
            Vec3 to = base.add((r.nextFloat() - 0.5) * 3, height * (0.4 + 0.5 * r.nextFloat()), (r.nextFloat() - 0.5) * 3).add(front.scale(1.2));
            Vec3 p = from;
            int segs = 7;
            for (int s = 1; s <= segs; s++) {
                Vec3 q = from.lerp(to, (double) s / segs);
                if (s < segs) q = q.add((r.nextFloat() - 0.5) * 1.4, (r.nextFloat() - 0.5) * 1.4, (r.nextFloat() - 0.5) * 1.4);
                int core = Draw.argb(0.95F, 0.85F, 0.95F, 1F);
                Draw.strip(vc, pose, cam, p, q, 0.09, core, core);
                int halo = Draw.argb(0.25F, 0.5F, 0.75F, 1F);
                Draw.strip(vc, pose, cam, p, q, 0.3, halo, halo);
                p = q;
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 40) * (1F - ramp(time, b.release, b.title)) * 0.5F;
        return new Fog(k, 40, 0.06F, 0.05F, 0.06F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
