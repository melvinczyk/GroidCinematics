package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.hadean.HadeanBeats;
import com.groid.cinematics.cinema.perform.Track;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

import static com.groid.cinematics.compat.hadean.client.HadeanFx.BLUE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.EMBER;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.RED;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.PALE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.ramp;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.smooth;

/**
 * The Gate Holds (see {@link HadeanBeats.Death}): a blow takes his legs and the clerk's blue chains come back for him, the last of the
 * clerk's hold; he goes down on his knees as he was found, and the chains fall away. His legion, the souls the altar gave him, step out of
 * him and stand round him, red, and are let go upward. He tells his king the gate held; the King's fire takes him from the inside, the mod's
 * own light does the rest, and one ember lifts out of where he knelt.
 */
public final class HadeanDeathScript implements CineScript, HadeanStage.Acting {
    private final HadeanBeats.Death b = new HadeanBeats.Death();
    /** The spawn clip's seconds: the stance, sinking through the rise backwards to the kneel. */
    private final Track clip = Track.of().key(0, 18).key(14, 17.6F).key(40, 16F).key(70, 14.6F).key(100, 14F).build();
    private static final String[] LEGION = {"hadean_breathe:flamed_husk", "hadean_breathe:flame_guardian", "hadean_breathe:hadean_smasher", "hadean_breathe:armored_beast",
            "hadean_breathe:hadean_blaster", "hadean_breathe:flamed_husk", "hadean_breathe:flame_guardian", "hadean_breathe:hadean_smasher"};
    private static final int CHAINS = 4;
    private Vec3 lay;

    private void track(SceneCtx c) {
        Entity e = c.subject();
        lay = e != null && !e.isRemoved() ? e.position() : lay != null ? lay : c.anchor;
    }

    private Vec3 at(SceneCtx c, double f, double r, double u) {
        return lay.add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    private Vec3 head(SceneCtx c, float time) {
        return at(c, 0.22 + 0.1 * ramp(time, 6, 70), 0, Mth.lerp(ramp(time, 6, 100), 1.78F, 0.9F));
    }

    private Vec3 chest(SceneCtx c, float time) {
        return at(c, 0.1, 0, Mth.lerp(ramp(time, 6, 100), 1.3F, 0.55F));
    }

    private Vec3 wrist(SceneCtx c, int i) {
        double side = (i % 2 == 0) ? -1 : 1;
        return i < 2 ? at(c, 0.5, side * 0.5, 0.2) : at(c, -0.05, side * 0.42, 0.7);
    }

    private Vec3 staple(SceneCtx c, int i) {
        double side = (i % 2 == 0) ? -1 : 1;
        return i < 2 ? at(c, 1.1, side * 1.9, 0.04) : at(c, -1.9, side * 1.7, 0.04);
    }

    private Vec3 emberAt(SceneCtx c, float time) {
        float tau = Math.max(0, time - b.blast);
        return at(c, 0, 0, 0.6 + 0.02 * tau + 0.0011 * tau * tau).add(0.35 * Mth.sin(tau * 0.05F), 0, 0.3 * Mth.cos(tau * 0.04F));
    }

    private Shot s(Vec3 eye, Vec3 look, float fov, boolean cut) {
        return new Shot(eye, look, fov, 0, cut).asFree();
    }

    // ------------------------------------------------------------------ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        float time = c.time(Minecraft.getInstance().getFrameTime());
        Vec3 hd = head(c, time);
        if (t < b.weight) {
            float k = smooth(t / (double) b.weight);
            return s(at(c, 5.4 - 1.4 * k, -1.4 + 0.5 * k, 0.6), at(c, 0, 0, Mth.lerp(k, 1.3F, 0.9F)), 54 - 8 * k, t == 0);
        }
        if (t < b.souls) {
            float k = (t - b.weight) / (float) (b.souls - b.weight);
            return s(at(c, 2.0 - 0.3 * k, 0.55 - 0.3 * k, 0.6 + 0.2 * k), hd, 32 - 5 * k, t == b.weight);
        }
        if (t < b.gate) {
            // the legion: from above, circling, as they step out of him and are let go
            float k = smooth((t - b.souls) / (double) (b.gate - b.souls));
            double ang = Math.toRadians(-30 + 80 * k);
            return s(lay.add(c.front.yRot((float) -ang).scale(7.2 - 1.2 * k)).add(0, 3.6 + 2.2 * k, 0), at(c, 0, 0, 1.0 + 2.2 * k), 58, t == b.souls);
        }
        if (t < b.fire) {
            // "Tell my king... the gate held.": close, his eyes
            float k = (t - b.gate) / (float) (b.fire - b.gate);
            return s(at(c, 1.4 - 0.25 * k, 0.12, 0.95), hd.add(0, 0.02, 0), 25 - 3 * k, t == b.gate);
        }
        if (t < b.blast) {
            // the fire in him: three-quarters, low, pushing in, the light climbing
            float k = (t - b.fire) / (float) (b.blast - b.fire);
            double ang = Math.toRadians(-48 + 70 * smooth(k));
            return s(lay.add(c.front.yRot((float) -ang).scale(3.6 - 1.2 * k)).add(0, 0.85, 0), at(c, 0, 0, 0.85), 44 - 8 * k, t == b.fire);
        }
        if (t < b.ember) {
            // where he knelt: the altar remade, the chest set down, one ember lifting
            float k = (t - b.blast) / (float) (b.ember - b.blast);
            return s(at(c, 5.6, -1.8 + 0.6 * k, 0.9), at(c, 0, 0, 0.8 + 0.9 * k), 50, t == b.blast);
        }
        if (t < b.title) {
            // the camera climbs with the ember into the dark of the Nether's roof
            Vec3 e = emberAt(c, time);
            float k = smooth((t - b.ember) / (double) (b.title - b.ember));
            return s(at(c, 4.5 + 3 * k, 1.5 - 1.5 * k, 1.2 + 0.9 * e.y - lay.y), e, 52 - 10 * k, t == b.ember);
        }
        float k = smooth((t - b.title) / (double) (b.end - b.title));
        Vec3 e = emberAt(c, time);
        return s(at(c, 7.5, 1.0, 9 + 6 * k), e.add(0, -2, 0), 58, t == b.title);
    }

    // ------------------------------------------------------------------ body

    @Override
    public void act(SceneCtx c, HadeanEnforcerEntity e, HadeanPoseModel m, float time) {
        m.clip(HadeanEnforcerEntityAnimation.SPAWN, clip.at(time), 1F - ramp(time, 30, 96));
        m.kneel(ramp(time, 20, 100));
        // the blow: the body rocked back, the head thrown up, then the long fall forward
        float hit = Math.max(0F, 1F - Math.abs(time - 4F) / 6F);
        m.rot("body", -14F * hit, 0, 0);
        m.rot("head", -12F * hit, 0, 0);
        float sag = ramp(time, 10, 100);
        m.rot("body", 8F * sag * (1F - ramp(time, b.weight + 30, b.weight + 70)), 0, 0);
        m.rot("head", 16F * sag * (1F - ramp(time, b.weight + 20, b.weight + 60)), 0, 0);
        // "Hope... reborn in fire": the head lifted, the hands opened
        float open = ramp(time, b.gate + 10, b.gate + 40) * (1F - ramp(time, b.blast - 4, b.blast));
        m.rot("head", -24F * open, 0, 0);
        m.rot("right_arm", 0, 0, 30F * open);
        m.rot("left_arm", 0, 0, -30F * open);
        float breath = Mth.sin(time * 0.09F) * (1F - 0.6F * ramp(time, b.gate, b.fire));
        m.rot("body", 1.2F * breath, 0, 0);
        // the last tremble
        float fade = ramp(time, b.fire, b.blast);
        m.rot("body", 1.5F * fade * Mth.sin(time * 2.1F), 0, 1F * fade * Mth.sin(time * 1.7F));
    }

    @Override
    public int light(SceneCtx c, HadeanEnforcerEntity e, float time) {
        return (int) Math.min(15, 11 + 4 * ramp(time, b.fire, b.blast));
    }

    @Override
    public int deathTime(SceneCtx c, HadeanEnforcerEntity e, float time) {
        // the mod's dissolving light (its rays and the white of the body) only in the last breath; before that his own flame
        return (int) (HadeanBeats.Death.HOLD * ramp(time, b.fire + 40, b.blast - 2));
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        float time = t;
        Vec3 ch = chest(c, time);
        Vec3 hd = head(c, time);

        CineFx.vignette(0.5F + 0.2F * ramp(time, b.gate, b.fire) - 0.5F * ramp(time, b.title, b.end));
        if (t == 0) {
            CineFx.flash(0xFFC080, 0.4F, 0.08F);
            CineFx.shake(lay, 50, 0.6F, 24);
            HadeanFx.flat("minecraft:entity.generic.explode", 0.5F, 0.7F);
            HadeanFx.flat("minecraft:entity.iron_golem.damage", 0.6F, 0.45F);
            HadeanFx.sparks(ch, 60, 0.6, rnd, 0xFFB060);
        }
        // the clerk's chains come back for him and are let go
        if (t == 14) HadeanFx.at("minecraft:block.chain.place", ch, 0.8F, 0.55F);
        if (t >= 20 && t < b.weight + 40 && t % 18 == 0) HadeanFx.at("minecraft:block.chain.hit", ch, 0.5F, 0.5F + rnd.nextFloat() * 0.2F);
        if (t == 28) HadeanFx.at("minecraft:item.armor.equip_netherite", lay.add(0, 1, 0), 1.2F, 0.5F);
        if (t == 50) {
            HadeanFx.at("minecraft:block.anvil.land", lay, 0.6F, 0.4F);
            CineFx.shake(lay, 40, 0.3F, 12);
        }
        if (t == b.weight) HadeanFx.line("end_weight");
        if (t == b.weight + 40) {
            for (int i = 0; i < CHAINS; i++) {
                HadeanFx.at("minecraft:block.chain.break", wrist(c, i), 1.0F, 0.8F);
                HadeanFx.sparks(wrist(c, i), 30, 0.45, rnd, 0x9FE0FF);
                HadeanFx.burst(wrist(c, i), 10, 0.4F, 0.2F, rnd, true);
            }
            HadeanFx.flat("minecraft:block.beacon.deactivate", 0.5F, 0.35F);
            CineFx.flash(0x8FD8FF, 0.15F, 0.08F);
        }
        // the legion steps out of him
        if (t == b.souls) {
            HadeanFx.flat("minecraft:block.respawn_anchor.charge", 0.4F, 0.5F);
        }
        if (t >= b.souls && t < b.souls + 120 && (t - b.souls) % 24 == 0) HadeanFx.at("minecraft:particle.soul_escape", ch, 0.5F, 0.6F + 0.3F * rnd.nextFloat());
        if (t == b.gate) HadeanFx.line("end_gate");
        if (t == b.fire) {
            HadeanFx.line("end_fire");
            CineFx.shake(lay, 40, 0.15F, 40);
        }
        if (t > b.fire && t < b.blast + 8) {
            // the King's fire from the inside, out through every seam
            float k = ramp(time, b.fire, b.blast);
            for (int i = 0; i < 2 + (int) (6 * k); i++) {
                Vec3 p = ch.add((rnd.nextFloat() - 0.5) * 0.9, (rnd.nextFloat() - 0.3) * 1.0, (rnd.nextFloat() - 0.5) * 0.9);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.05, 0.05 + rnd.nextFloat() * 0.1, (rnd.nextFloat() - 0.5) * 0.05),
                        rnd.nextFloat() < 0.3F ? "minecraft:lava" : "minecraft:flame", 30, 0.05F + rnd.nextFloat() * 0.07F, 0xFFFFFF, 1F);
            }
            if ((t - b.fire) % 10 == 0) {
                HadeanFx.at("minecraft:block.fire.ambient", ch, 1.0F, 0.5F);
                CineFx.shake(lay, 40, 0.05F + 0.2F * k, 8);
            }
        }
        // the mod's blast (deathTime 120, eight ticks after we let it go): the altar remade, the chest set down
        if (t == b.blast + 8) {
            CineFx.flash(0xFFE8C8, 0.7F, 0.04F);
            CineFx.shake(lay, 60, 0.9F, 30);
            HadeanFx.burst(lay.add(0, 0.4, 0), 120, 1.2F, 0.9F, rnd, false);
            HadeanFx.flat("minecraft:entity.lightning_bolt.thunder", 0.35F, 0.55F);
        }
        if (t == b.blast + 24) {
            HadeanFx.flat("minecraft:block.beacon.power_select", 0.4F, 0.5F);
            HadeanFx.flat("minecraft:block.bell.resonate", 0.4F, 0.35F);
        }
        // the ember
        if (t >= b.blast + 8 && t < b.title + 40) {
            Vec3 e = emberAt(c, time);
            if (t % 2 == 0) Ember.drift(e, new Vec3(0, -0.004, 0), "minecraft:flame", 30, 0.06F, 0xFFFFFF, 0.9F);
            if (t % 5 == 0) Ember.drift(e, new Vec3((rnd.nextFloat() - 0.5) * 0.02, 0.01, (rnd.nextFloat() - 0.5) * 0.02), "minecraft:lava", 40, 0.04F, 0xFFFFFF, 0.9F);
            if ((t - b.ember) % 38 == 0) HadeanFx.flat("minecraft:block.fire.ambient", 0.3F, 0.5F);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.hadean.death"), Component.translatable("cine.groidcinematics.hadean.reborn"),
                    0xFFE0A0, 0xE8321A, 16, 60, 30));
            HadeanFx.flat("minecraft:block.bell.resonate", 0.35F, 0.3F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float far = Mth.lerp(ramp(time, 0, 30), 70F, 16F);
        far = Mth.lerp(ramp(time, b.fire, b.blast), far, 9F);
        far = Mth.lerp(ramp(time, b.blast + 8, b.ember), far, 40F);
        far = Mth.lerp(ramp(time, b.ember, b.title), far, 90F);
        float red = ramp(time, b.souls, b.fire);
        return new Fog(1F, far, Mth.lerp(red, 0.01F, 0.05F), 0.012F, Mth.lerp(red, 0.025F, 0.01F));
    }

    // ------------------------------------------------------------------ what burns

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        Vec3 ch = chest(c, time);
        Vec3 hd = head(c, time);

        // the clerk's last hold
        float hold = ramp(time, 14, 50) * (1F - ramp(time, b.weight + 40, b.weight + 42));
        for (int i = 0; i < CHAINS; i++) {
            HadeanFx.chain(ps, buffers, cam, staple(c, i), wrist(c, i), 0.5F + 0.4F * Mth.sin(time * 0.4F + i), hold, BLUE, time, i * 3);
        }
        // and wound round him: the torso, and a sling across the shoulders
        if (hold > 0.01F) {
            HadeanChains.draw(ps, buffers, cam, HadeanChains.wind(c, ch.add(0, -0.45, 0), 0.8, 0.0, 0.5, 0.66, 2.5, 0.4, 1F), 0.62F, hold, BLUE, time, -1F, ch);
            HadeanChains.draw(ps, buffers, cam, HadeanChains.wind(c, ch.add(0, -0.1, 0), 0.5, 0.0, 0.55, 0.72, 1.0, 2.6, 1F), 0.55F, hold, BLUE, time, -1F, ch);
        }
        HadeanFx.sigil(ps, buffers, cam, lay, 2.5, hold, 0.7F * hold, BLUE, time);

        // his eyes: lit while he speaks, going out
        float eyes = (0.8F - 0.7F * ramp(time, b.gate + 20, b.fire)) * (1F - ramp(time, 0, 6) * 0F) + 0.4F * ramp(time, b.fire, b.fire + 8) * (1F - ramp(time, b.blast - 10, b.blast));
        float speak = Math.max(com.groid.cinematics.cinema.scene.VoiceBank.level("hadean", "end_weight", time - b.weight), Math.max(
                com.groid.cinematics.cinema.scene.VoiceBank.level("hadean", "end_gate", time - b.gate), com.groid.cinematics.cinema.scene.VoiceBank.level("hadean", "end_fire", time - b.fire)));
        eyes = Math.max(0F, eyes + 0.3F * speak) * (1F - ramp(time, b.blast - 2, b.blast));
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eye = hd.add(c.front.scale(0.27)).add(c.right.scale(0.11 * side)).add(0, -0.03, 0);
            HadeanFx.flame(ps, buffers, cam, eye, 0.06F + 0.06F * eyes, HadeanFx.mix(0xFF4A12, HadeanFx.GOLD, 0.4F), Math.min(1F, eyes), time, 8 + side);
        }
        // the fire in him
        float inner = ramp(time, b.souls, b.fire) * (1F - ramp(time, b.blast + 6, b.blast + 10));
        float surge = ramp(time, b.fire, b.blast);
        HadeanFx.flame(ps, buffers, cam, ch.add(c.front.scale(0.2)), 0.3F + 0.5F * inner + 1.2F * surge, RED, Math.min(1F, 0.3F + 0.7F * inner), time, 5);
        HadeanFx.pillar(ps, buffers, cam, lay, 2 + 10 * surge, 0.9 + 0.5 * surge, 0.7F * surge * (1F - ramp(time, b.blast + 6, b.blast + 30)), RED, time);
        HadeanFx.shockwave(ps, buffers, cam, lay, time - (b.blast + 8), 30, 56, EMBER);
        HadeanFx.shockwave(ps, buffers, cam, lay, time - (b.blast + 14), 20, 44, RED);

        // the legion: red spectres of the bodies the altar gave back, standing round him, then let go upward
        if (time > b.souls + 40 && time < b.fire + 40) {
            float in = ramp(time, b.souls + 50, b.souls + 110);
            float lift = ramp(time, b.gate - 20, b.fire + 30);
            for (int i = 0; i < LEGION.length; i++) {
                Entity g = Ghost.actor(LEGION[i], "hd_legion_" + i);
                if (g == null) continue;
                double ang = Math.PI * 2 * i / LEGION.length + 0.3;
                double r = 4.0 + 0.7 * ((i * 7) % 3);
                float a = in * (1F - lift);
                if (a < 0.03F) continue;
                Vec3 p = lay.add(Math.cos(ang) * r, 8F * lift * lift + 0.2F * Mth.sin(time * 0.1F + i), Math.sin(ang) * r);
                float yaw = (float) (Mth.atan2(lay.z - p.z, lay.x - p.x) * Mth.RAD_TO_DEG) - 90F;
                int argb = ((int) (a * 190) << 24) | HadeanFx.mix(0xFF4A12, 0xFFB060, (i % 3) / 2F);
                Ghost.draw(g, p, yaw, 1.0F, argb, ps, buffers, cam, partial, null, false, true);
            }
        }
        // his legion leaves him: lights out of his chest, out to where they stood, and up
        for (int i = 0; i < 18; i++) {
            float t0 = b.souls + i * 5F;
            float u = (time - t0) / 70F;
            if (u <= 0) continue;
            double ang = Math.PI * 2 * i / 18 + 0.2;
            Vec3 ring = lay.add(Math.cos(ang) * (3.2 + 0.8 * (i % 3)), 1.0 + 0.5 * (i % 2), Math.sin(ang) * (3.2 + 0.8 * (i % 3)));
            float k = smooth(Math.min(1F, u));
            float k2 = smooth(Math.max(0F, Math.min(1F, u) - 0.05F));
            float rise = ramp(time, b.gate - 20 + i * 4, b.fire + 30);
            Vec3 p = ch.lerp(ring, k).add(0, 1.8 * Mth.sin(k * Mth.PI) + 11 * rise * rise, 0);
            Vec3 back = ch.lerp(ring, k2).add(0, 1.8 * Mth.sin(k2 * Mth.PI) + 11 * rise * rise * 0.9F, 0);
            float a0 = Math.min(1F, u * 3F) * (1F - rise);
            HadeanFx.orb(ps, buffers, cam, p, back, 0.2F, HadeanFx.mix(PALE, 0xFF7A2A, ramp(time, b.souls, b.souls + 120)), a0, time);
        }
        // the ember
        if (time >= b.blast + 8 && time < b.title + 60) {
            Vec3 e = emberAt(c, time);
            float a = ramp(time, b.blast + 8, b.blast + 22) * (1F - ramp(time, b.title + 30, b.title + 60));
            HadeanFx.flame(ps, buffers, cam, e, 0.22F, EMBER, a, time, 11);
            HadeanFx.flame(ps, buffers, cam, e, 0.1F, HadeanFx.HOT, a, time, 12);
        }
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
    }
}
