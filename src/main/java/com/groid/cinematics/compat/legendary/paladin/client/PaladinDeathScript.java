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
import com.groid.cinematics.compat.legendary.host.CharredCine;
import com.groid.cinematics.compat.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.legendary.paladin.client.PaladinFx.*;

/**
 * Released (see {@link PaladinBeats.Death}): he dies and the mod's own death animation is held while ours plays. The curse goes with
 * the body: the seal on his breastplate cracks and burns out, the strings of ink tear out of him into the dark, and only Orion speaks,
 * free (the mod's own "I.. / ..Am Free..", verbatim). His soul rises out of the wreck in his own true skin (the mod's
 * paladin_of_justice) and thanks the warrior. His knights stand up out of the floor round him, still charred, still Helvar's, and turn
 * and march away into the dark; he calls after them, and asks the warrior to give them the same rest. They stop and turn back, and for
 * a breath they are gold again and kneel to their warden; the kingdom's gold comes up round them, the braziers of its hall, and the
 * man remembers its name. The crypt's lamps come back to life, gold, and the title stands.
 */
public final class PaladinDeathScript implements CineScript, PaladinStage.Acting {
    private static final int FREE_COLOR = 0xFFF3C4, KNIGHTS = 6;
    private final PaladinBeats.Death b = new PaladinBeats.Death();
    private Vec3 at;
    private float yaw;

    private void track(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) {
            at = e.position();
            yaw = e.getYRot();
        } else if (at == null) {
            at = c.anchor;
            yaw = c.yaw;
        }
    }

    // ================================================================ the stage

    /** Where his soul stands when it has risen out of him. */
    private Vec3 soulAt(float time) {
        float k = smooth(ramp(time, b.thanks, b.thanks + 90));
        return at.add(0, 0.2 + 1.3 * k + 0.08 * Mth.sin(time * 0.07F) * k, 0);
    }

    /** Where knight {@code i} stands up round him, on a ring, the warrior's side left open. */
    private Vec3 ringAt(SceneCtx c, int i) {
        double ang = Math.toRadians(c.yaw + 30 + i * 60);
        return at.add(-Math.sin(ang) * 5.0, 0, Math.cos(ang) * 5.0);
    }

    /** How far knight {@code i} has marched away from him: out into the dark, stopped at his call, and back to kneel. */
    private float away(int i, float time) {
        float out = smooth(ramp(time, b.march + 10 + i * 4, b.rest + 10));
        float back = smooth(ramp(time, b.rest + 30, b.kneel - 4));
        return 4.0F * out * (1F - back);
    }

    private Vec3 knightAt(SceneCtx c, int i, float time) {
        Vec3 p = ringAt(c, i);
        Vec3 out = p.subtract(at).normalize();
        p = p.add(out.scale(away(i, time)));
        if (marching(i, time)) p = p.add(0, Math.abs(Mth.sin((time + i * 5) * 0.42F)) * 0.08, 0);
        return p;
    }

    private boolean marching(int i, float time) {
        return (time > b.march + 10 + i * 4 && time < b.rest + 10) || (time > b.rest + 30 && time < b.kneel - 4);
    }

    /** Knight {@code i}'s face: to their warden, turned away to march for Helvar, turned back at his call. */
    private float knightFace(SceneCtx c, int i, float time) {
        Vec3 p = ringAt(c, i);
        float in = (float) Math.toDegrees(Math.atan2(-(at.x - p.x), at.z - p.z));
        float turn = smooth(ramp(time, b.march + i * 4, b.march + 12 + i * 4)) * (1F - smooth(ramp(time, b.rest + 14 + i * 2, b.rest + 30 + i * 2)));
        return Mth.rotLerp(turn, in, in + 180F);
    }

    private AnimationDefinition knightClip(int i, float time) {
        return marching(i, time) ? CharredCine.WALK : CharredCine.IDLE;
    }

    /** The kingdom's gold round them while he remembers its name. */
    private float kingdom(float time) {
        return smooth(ramp(time, b.name - 10, b.name + 30)) * (1F - smooth(ramp(time, b.rise + 20, b.title)));
    }

    // ================================================================ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        Vec3 body = at.add(0, 0.9, 0);
        Vec3 soul = soulAt(t).add(0, 1.8, 0);
        if (t < 34) {
            // low and wide: the knight going down
            float k = smooth(t / 34.0);
            return new Shot(c.at(8.0 - 1.0 * k, -2.8, 1.2), at.add(0, 1.6 - 0.4 * k, 0), 54, 0, t <= 0).asFree();
        }
        if (t < 66) {
            // the floor: the sword out of his hand, the stone under it
            float k = smooth((t - 34) / 32.0);
            return new Shot(handheld(c.at(3.6 - 0.4 * k, 2.6, 0.35), t, 0.02F), at.add(c.front.scale(1.2)).add(0, 0.3, 0), 40, -3F, t == 34).asFree();
        }
        if (t < b.free) {
            // close on the helm as it settles
            float k = smooth((t - 66) / (double) (b.free - 66));
            return new Shot(handheld(c.at(3.2 - 0.6 * k, -1.4, 1.0), t, 0.03F), body, (float) Mth.lerp(k, 40, 34), 0, t == 66).asFree();
        }
        if (t < b.thanks) {
            // high over the wreck: the strings of ink torn out of him into the dark
            float k = smooth((t - b.free) / (double) (b.thanks - b.free));
            return new Shot(c.at(3.4 + 0.8 * k, 2.4, 6.5 + 1.0 * k), body, 52, 0, t == b.free).asFree();
        }
        if (t < b.knights) {
            // low with the soul: the wreck below it, the man standing up out of it
            float k = smooth((t - b.thanks) / (double) (b.knights - b.thanks));
            return new Shot(handheld(c.at(4.4 + 1.6 * k, -1.0 - 0.6 * k, 0.6 + 1.2 * k), t, 0.03F), body.lerp(soul, 0.3F + 0.7F * k), (float) Mth.lerp(k, 40, 46), 0, t == b.thanks).asFree();
        }
        if (t < b.march) {
            // wide round the charred knights standing up out of the floor, the man in the middle of them
            float k = smooth((t - b.knights) / (double) (b.march - b.knights));
            double a = Math.toRadians(c.yaw + 30 - 40 * k);
            return new Shot(at.add(-Math.sin(a) * 9.0, 2.6 - 0.8 * k, Math.cos(a) * 9.0), soul.add(0, -0.6, 0), 58, 0, t == b.knights).asFree();
        }
        if (t < b.rest) {
            // from behind him, high: his knights marching away from their warden into the dark
            float k = smooth((t - b.march) / (double) (b.rest - b.march));
            return new Shot(handheld(c.at(-4.5 - 1.0 * k, 1.2, 4.2 + 0.6 * k), t, 0.03F), c.at(5.0, 0, 0.8), 60, 0, t == b.march).asFree();
        }
        if (t < b.kneel) {
            // close on him: the request, to the warrior
            float k = smooth((t - b.rest) / (double) (b.kneel - b.rest));
            return new Shot(handheld(c.at(3.6 - 0.6 * k, 0.9, 2.2), t, 0.03F), soul, (float) Mth.lerp(k, 42, 38), 0, t == b.rest).asFree();
        }
        if (t < b.name) {
            // low behind a kneeling knight: their warden over them
            Vec3 k0 = ringAt(c, 0);
            Vec3 from = k0.add(k0.subtract(at).normalize().scale(2.2)).add(c.right.scale(0.8)).add(0, 1.2, 0);
            return new Shot(from, soul.add(0, 0.2, 0), 48, 0, t == b.kneel).asFree();
        }
        if (t < b.rise) {
            // the crane up over all of them, the kingdom's gold round them
            float k = smooth((t - b.name) / (double) (b.rise - b.name));
            double a = Math.toRadians(c.yaw + 200 - 60 * k);
            return new Shot(at.add(-Math.sin(a) * (9.5 - 1.5 * k), 6.5 - 2.5 * k, Math.cos(a) * (9.5 - 1.5 * k)), soul.add(0, -0.8, 0), 60, 0, t == b.name).asFree();
        }
        // the soul column: rise with it, and wide on the title
        float k = smooth((t - b.rise) / (double) (b.end - b.rise));
        return new Shot(c.at(7.6 + 4.0 * k, 0.8, 1.8 + 2.4 * k), soul.add(0, 1.2 * k, 0), (float) Mth.lerp(k, 50, 58), 0, t == b.rise).asFree();
    }

    // ================================================================ the boss

    @Override
    public void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        // his own death, run a little faster than the mod's clock and stopped at its end
        m.clip(PossessedPaladinAnimations4.death2, Mth.clamp(time * 1.25F / 20F, 0F, 14.04F), 1F);
        // the last of the curse leaving him: a shudder through the wreck as the strings tear out
        float shud = ramp(time, b.free, b.free + 4) * (1F - ramp(time, b.free + 20, b.thanks));
        m.rot("body", 2.2F * shud * Mth.sin(time * 2.9F), 0, 1.6F * shud * Mth.sin(time * 2.1F));
    }

    @Override
    public int light(SceneCtx c, PossessedPaladinEntity e, float time) {
        // dim crypt, dimmer as he goes: his own soul's light and the lamps alive again at the end
        float dip = 1F - 0.35F * ramp(time, b.free, b.thanks);
        float rise = 1F + 0.6F * ramp(time, b.rise, b.rise + 40) + 0.2F * kingdom(time);
        return Mth.clamp((int) (11 * dip * rise), 9, 15);
    }

    // ================================================================ sound, words, light

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        Vec3 chest = at.add(0, 0.8, 0);
        ambient(at, rnd, t >= b.rise || kingdom(t) > 0.5F ? GOLD : t < b.free ? HELVAR : SOUL);
        if (t == 0) {
            CineFx.fade(1F, 0.05F);
            CineFx.vignette(0.55F);
            flat(ATTACK, 0.6F, 0.5F);
        }
        if (t == 6) CineFx.fade(0F, 0.045F);
        // ---- the fall
        if (t == 30 || t == 62) at("minecraft:item.armor.equip_netherite", at, 0.8F, 0.5F);
        if (t == 44) {
            // the sword on the stone
            at("minecraft:block.anvil.land", at.add(c.front.scale(1.2)), 0.35F, 0.7F);
            at("minecraft:block.chain.fall", at.add(c.front.scale(1.2)), 0.6F, 0.6F);
        }
        if (t == 92) {
            at("minecraft:entity.iron_golem.damage", at, 0.6F, 0.45F);
            CineFx.shake(at, 14, 0.4F, 8);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t < b.free && t % 44 == 10) at("minecraft:entity.warden.heartbeat", at, 0.6F, 0.5F - 0.2F * t / b.free);
        if (t < b.free && rnd.nextInt(80) == 0) at("minecraft:entity.vex.ambient", chest, 0.2F, 0.4F);
        if (t == b.iAm) line("f_i", at, PaladinWakeScript.ORION, FREE_COLOR);
        // ---- the curse torn out of him
        if (t == b.free) {
            line("f_free", at, PaladinWakeScript.ORION, FREE_COLOR);
            at("minecraft:block.glass.break", chest, 0.5F, 0.5F);
            at("minecraft:entity.elder_guardian.death", chest, 0.3F, 0.7F);
            flat("minecraft:block.beacon.deactivate", 0.6F, 0.6F);
            flat("minecraft:block.bell.resonate", 0.3F, 0.9F);
            CineFx.flash(HELVAR, 0.12F, 0.06F);
        }
        for (int i = 0; i < 6; i++) if (t == b.free + 6 + i * 5) {
            at("minecraft:block.chain.break", chest, 0.55F, 0.5F + 0.05F * i);
            CineFx.shake(at, 10, 0.2F, 4);
        }
        if (t >= b.free && t < b.free + 40 && t % 2 == 0)
            soulEmbers(chest, chest.add((rnd.nextDouble() - 0.5) * 8, 8, (rnd.nextDouble() - 0.5) * 8), rnd, HELVAR, 0.6F);
        if (t == b.free + 40) flat("minecraft:ambient.soul_sand_valley.additions", 0.5F, 0.7F);
        // ---- the soul
        if (t == b.thanks) {
            line("f_thanks", at, PaladinWakeScript.ORION, FREE_COLOR);
            flat("minecraft:block.beacon.activate", 0.6F, 0.9F);
            CineFx.flash(FREE_COLOR, 0.07F, 0.12F);
        }
        if (t >= b.thanks && t < b.thanks + 90) for (int i = 0; i < 2; i++) soulEmbers(at.add(0, 0.6, 0), soulAt(t).add(0, 1.4, 0), rnd, SOUL, 0.75F);
        // ---- his knights, still Helvar's
        if (t == b.knights) {
            flat("minecraft:block.respawn_anchor.deplete", 0.5F, 0.6F);
            flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.6F);
        }
        for (int i = 0; i < KNIGHTS; i++) {
            Vec3 kp = knightAt(c, i, t);
            if (t == b.knights + i * 7) {
                at("minecraft:block.netherite_block.step", kp, 0.8F, 0.5F);
                at("minecraft:item.firecharge.use", kp, 0.3F, 0.6F);
                for (int j = 0; j < 8; j++) dust(kp, rnd);
            }
            if (t >= b.knights && t < b.kneel && rnd.nextInt(5) == 0)
                Ember.drift(kp.add((rnd.nextDouble() - 0.5) * 0.8, 0.4 + rnd.nextDouble() * 1.8, (rnd.nextDouble() - 0.5) * 0.8),
                        new Vec3(0, 0.04, 0), "minecraft:flame", 22, 0.2F, EMBER, 0.8F);
            if (marching(i, t) && (t + i * 3) % 9 == 0) at("minecraft:block.netherite_block.step", kp, 0.4F, 0.6F);
        }
        if (t == b.march) line("f_knights", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.march + 20) flat("minecraft:event.raid.horn", 0.3F, 0.45F);
        if (t == b.rest) line("f_rest", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.rest + 16) {
            // they stop at his call
            flat("minecraft:item.armor.equip_chain", 0.6F, 0.6F);
            flat("minecraft:block.bell.resonate", 0.25F, 0.7F);
        }
        // ---- gold again, and on one knee to their warden
        if (t == b.kneel) {
            CineFx.flash(0xFFF3C4, 0.2F, 0.05F);
            CineFx.tint(MEMORY, 0.08F);
            flat("minecraft:block.bell.resonate", 0.45F, 0.8F);
            flat("minecraft:block.fire.extinguish", 0.5F, 0.8F);
        }
        if (t == b.kneel + 14) {
            flat("minecraft:item.armor.equip_netherite", 0.9F, 0.75F);
            flat("minecraft:item.shield.block", 0.35F, 0.6F);
        }
        // ---- the name
        if (t == b.name - 10) {
            flat("minecraft:item.goat_horn.sound.0", 0.35F, 0.8F);
            flat("minecraft:block.beacon.activate", 0.4F, 0.7F);
        }
        if (t == b.name) line("f_name", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t > b.name - 10 && t < b.rise + 20 && t % 3 == 0) for (int i = 0; i < 4; i++)
            Ember.drift(brazier(c, i).add(0, 1.6, 0), new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.08, (rnd.nextDouble() - 0.5) * 0.02), "minecraft:flame", 20, 0.25F, GOLD, 0.8F * kingdom(t));
        if (t == b.rise) {
            CineFx.tint(0, 0F);
            flat("minecraft:block.beacon.power_select", 0.7F, 1.1F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.3F, 0.8F);
            CineFx.shake(at, 60, 0.45F, 12);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t == b.rise + 30 || t == b.rise + 55) CineFx.flash(0xFFF3C4, 0.2F, 0.06F);
        if (t >= b.rise && t < b.title + 80) {
            // the souls of the kingdom's dark let go round the column
            for (int i = 0; i < 5; i++) {
                double a = (t * 0.2 + i * 1.26);
                double rr = 1.5 + rnd.nextDouble() * 7;
                Ember.drift(at.add(Math.cos(a) * rr, 0.1, Math.sin(a) * rr), new Vec3(-Math.sin(a) * 0.03, 0.12 + rnd.nextDouble() * 0.1, Math.cos(a) * 0.03),
                        "minecraft:end_rod", 60, 0.3F, GOLD, 0.9F);
            }
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.death"), Component.empty(),
                    0xFFF3C4, 0xC9A227, 16, 64, 30, 4.2F));
            com.groid.cinematics.cinema.client.CineSound.sting();
        }
        if (t == b.release - 34) CineFx.fade(1F, 0.035F);
    }

    /** The kingdom's braziers, as in the memory of the Cursed Oath. */
    private static Vec3 brazier(SceneCtx c, int i) {
        return c.at(-6.0 + (i / 2) * 4.5 + 4.5, (i % 2 == 0 ? -1 : 1) * 6.8, 0);
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        float kg = kingdom(time);
        Vec3 chest = at.add(0, 0.8, 0);
        hall(ps, buffers, cam, at, time, 1F, time >= b.rise || kg > 0.5F ? GOLD : time < b.free ? HELVAR : VERDIGRIS);
        if (time >= b.rise) pillar(ps, buffers, cam, at, 22F, 1.8, smooth(ramp(time, b.rise, b.rise + 40)), 1F - ramp(time, b.title + 60, b.title + 130), SOUL);
        // the curse's seal on him, cracked and burning out; then his own gold on the floor
        floorSeal(ps, buffers, cam, at, time, 0.7F * (1F - smooth(ramp(time, b.free, b.free + 40))), 1.0F, HELVAR);
        floorSeal(ps, buffers, cam, at, -time, smooth(ramp(time, b.thanks, b.thanks + 70)) * (1F - ramp(time, b.title + 20, b.title + 60)), 1.2F, GOLD);
        if (time < b.free + 50) {
            float burn = 1F - ramp(time, b.free, b.free + 46);
            float flare = 1F + 1.2F * ramp(time, b.free - 4, b.free) * (1F - ramp(time, b.free, b.free + 10));
            sigil(ps, buffers, cam, chest.add(0, 0.4, 0), 0.55 + 0.25 * ramp(time, b.free, b.free + 30), time * 0.6F, 1F, burn * flare);
        }
        shockwave(ps, buffers, cam, at, time, b.free, 44, 10, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.thanks, 60, 14, SOUL);
        shockwave(ps, buffers, cam, at, time, b.kneel, 50, 10, GOLD);
        shockwave(ps, buffers, cam, at, time, b.rise, 60, 24, GOLD);
        shockwave(ps, buffers, cam, at, time, b.rise + 16, 60, 30, SOUL);
        // the curse's strings torn out of him: pulled up into the dark of the vault and snapped one by one
        if (time < b.free + 40) {
            float a = 1F - ramp(time, b.free + 20, b.free + 40);
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(i * 60 + 15);
                Vec3 top = at.add(Math.cos(ang) * 3.5, 9, Math.sin(ang) * 3.5);
                Vec3 end = chest.add(Math.cos(ang) * 0.4, 0.2 * (i % 3), Math.sin(ang) * 0.4);
                float snap = ramp(time, b.free + 6 + i * 5, b.free + 12 + i * 5);
                // whole until it snaps, then the loose end drawn up into the dark
                stroke(ps, buffers, cam, top, end.lerp(top, snap), 0.05F, 1F, 0.6F * a * (1F - snap * 0.6F));
            }
        }
        // his soul, risen out of him in his own true skin, standing over the wreck
        if (time >= b.thanks && time < b.title + 30) {
            float riseK = smooth(ramp(time, b.thanks, b.thanks + 60));
            float out = 1F - ramp(time, b.title - 10, b.title + 30);
            float open = smooth(ramp(time, b.rise, b.rise + 40));
            PaladinActors.orion("paladin_soul", soulAt(time), yaw, col(0xFFF7E4, 0.9F * riseK * out), m -> {
                float gt = c.time(partial);
                m.clip(NewPosessedPaladinAnimations.idle, (gt % 80F) / 20F, 1F - open);
                // the hand out after his knights as they go, the sword let down while he asks, the head bowed to them, then the arms open
                float reach = smooth(ramp(gt, b.march + 20, b.march + 40)) * (1F - smooth(ramp(gt, b.rest + 30, b.rest + 50)));
                m.rot("leftArm", -60F * reach * (1F - open), 0, -10F * reach * (1F - open));
                m.rot("rightArm", 20F * ramp(gt, b.rest, b.rest + 20) * (1F - open), 0, 0);
                m.rot("head", 10F * ramp(gt, b.kneel, b.kneel + 20) * (1F - open), 0, 0);
                m.armsOpen(open);
                m.wings(0.5F * open);
            }, ps, buffers, cam, partial);
        }
        // his knights: up out of the floor, charred and Helvar's; marching away; called back; gold again and kneeling to him; then gone
        if (time >= b.knights && time < b.title + 30) {
            for (int i = 0; i < KNIGHTS; i++) {
                float up = smooth(ramp(time, b.knights + i * 7, b.knights + 40 + i * 7));
                float gold = ramp(time, b.kneel, b.kneel + 16);
                float kneel = smooth(ramp(time, b.kneel + 6, b.kneel + 24));
                float gone = 1F - ramp(time, b.rise + 10 + i * 6, b.rise + 50 + i * 6);
                Vec3 p = knightAt(c, i, time);
                AnimationDefinition clip = knightClip(i, time);
                float sec = ((time + i * 7) / 20F) % Math.max(0.2F, clip.lengthInSeconds());
                PaladinActors.knight("dk" + i, p.add(0, -1.6 * (1 - up) - 0.5 * kneel, 0), knightFace(c, i, time), gold, 1F - gold, 0.9F * up * gone, -18F * kneel,
                        clip, sec, ps, buffers, cam, partial);
                if (gold > 0.01F && time < b.rise + 60) flame(ps, buffers, cam, p.add(0, 1.4, 0), 0.6F, GOLD, 0.25F * gold * gone, 20 + i);
                if (time < b.knights + 30 + i * 7)
                    Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, ringAt(c, i).add(0, 0.05, 0), 0.1, 1.2 * up, 16, col(EMBER, 0.2F * (1F - up)), 0);
            }
        }
        // the kingdom's gold round them while he remembers its name: the braziers of its hall lit again
        if (kg > 0.01F) {
            for (int i = 0; i < 4; i++) {
                Vec3 bz = brazier(c, i);
                Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, bz, 1.4, 0.22, 0.16, 8, col(0x6A5530, 0.5F * kg), col(0x2A2010, 0.4F * kg), 1, 1, 0, 0);
                flame(ps, buffers, cam, bz.add(0, 1.75, 0), 0.7F + 0.1F * Mth.sin(time * 0.7F + i), GOLD, 0.8F * kg, 30 + i);
            }
            Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, at.add(0, 0.05, 0), 0.4, 10 * kg, 48, col(MEMORY, 0.08F * kg), col(DEEP, 0.04F * kg));
        }
        // the crypt's lamps, coming back to life gold at the rise
        if (time >= b.rise - 20) {
            float lit = ramp(time, b.rise, b.rise + 46);
            for (int i = 0; i < 4; i++) {
                Vec3 base = switch (i) {
                    case 0 -> c.at(-3.4, -3.2, 0);
                    case 1 -> c.at(-3.6, 3.4, 0);
                    case 2 -> c.at(3.8, -3.6, 0);
                    default -> c.at(3.6, 3.9, 0);
                };
                lamp(ps, buffers, cam, base, lit, 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F), 0.34F);
            }
            soulColumn(ps, buffers, cam, at, 5.5F, smooth(ramp(time, b.rise, b.rise + 70)), 1F);
            if (time < b.title + 20) for (int i = 0; i < 3; i++) soulEmbers(at.add(0, 0.4, 0), soulAt(time).add(0, 2.4, 0), c.random((long) time + i), SOUL, 0.8F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.55F - 0.4F * ramp(time, b.rise, b.title);
        return PaladinFx.fog(k, Mth.lerp(ramp(time, b.free, b.thanks), 26, 20));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.tint(0, 0F);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
