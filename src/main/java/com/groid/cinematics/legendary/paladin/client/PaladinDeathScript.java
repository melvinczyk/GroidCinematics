package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.animations.PPAnims;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * Released (see {@link PaladinBeats.Death}): he dies and the mod's own death animation is held while ours plays. The curse is gone
 * with the body — only Orion speaks, and he is free (the mod's own "I.. / ..Am Free..", verbatim). His soul rises out of the wreck
 * in his own true skin (the mod's paladin_of_justice), thanks the warrior, and asks the one thing left: his knights are still in
 * Helvar's book, and the clerk is writing the living now, before he reaches your name. The ledger stands in the air and strikes
 * their entries out — under the player's name: NO ENTRY. The crypt's lamps come back to life, gold, and the title stands.
 */
public final class PaladinDeathScript implements CineScript, PaladinStage.Acting {
    private final PaladinBeats.Death b = new PaladinBeats.Death();
    private Vec3 at;
    private float yaw;
    private Entity ghost;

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

    /** Where his soul hangs when it has risen out of him. */
    private Vec3 soulAt(float time) {
        float k = smooth(ramp(time, b.thanks, b.thanks + 90));
        return at.add(0, 0.9 + 2.5 * k, 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        Vec3 head = at.add(0, 0.85, 0);
        Vec3 soul = soulAt(t);
        if (t < b.look) {
            // low and slow over the fallen knight, his wreck still warm
            double k = t / (double) Math.max(1, b.look);
            return new Shot(c.at(10.0 - 2.4 * k, -2.6 + 1.2 * k, 2.2 - 0.6 * k), at.add(0, 0.8, 0), 54, 0, t <= 0).asFree();
        }
        if (t < b.free) {
            // in on the head as he lifts it: the last of him looking at the one who killed him
            float k = smooth((t - b.look) / (double) Math.max(1, b.free - b.look));
            return new Shot(c.at(7.2 - 2.6 * k, -1.4 + 0.5 * k, 2.0 - 0.6 * k), head, (float) Mth.lerp(k, 50, 40), 0, false).asFree();
        }
        if (t < b.thanks) {
            float k = smooth((t - b.free) / (double) Math.max(1, b.thanks - b.free));
            return new Shot(c.at(3.6 + 1.2 * k, -0.6 - 0.8 * k, 1.0 + 0.6 * k), head.lerp(soul, 0.35F * k), (float) Mth.lerp(k, 40, 44), 0, false).asFree();
        }
        if (t < b.knights) {
            // pull wide and up with the soul: the wreck below it, the crypt opening round it
            float k = smooth((t - b.thanks) / (double) Math.max(1, b.knights - b.thanks));
            return new Shot(c.at(6.0 + 7.0 * k, -1.8 + 3.6 * k, 2.0 + 2.4 * k), soul, (float) Mth.lerp(k, 44, 52), 0, false).asFree();
        }
        if (t < b.name) {
            // wide round the kneeling knights and the man they died for
            float k = smooth((t - b.knights) / (double) Math.max(1, b.name - b.knights));
            double a = Math.toRadians(-30 + 60 * k);
            return new Shot(soul.add(Math.cos(a) * 10.5, 1.4, Math.sin(a) * 10.5), soul, 52, 0, false).asFree();
        }
        if (t < b.strike) {
            // over his soul's shoulder: the warning, to the player
            Vec3 front = c.front;
            return new Shot(soul.add(front.scale(-4.2)).add(c.right.scale(1.6)).add(0, 0.6, 0), soul.add(0, 0.2, 0), 42, 0, false).asFree();
        }
        if (t < b.rise) {
            // facing him and the ledger in the air
            float k = smooth((t - b.strike) / (double) Math.max(1, b.rise - b.strike));
            return new Shot(c.at(7.4 + 1.0 * k, 0.4, 2.0 + 0.6 * k), soul, (float) Mth.lerp(k, 46, 50), 0, false).asFree();
        }
        // the soul column: rise with it, and wide on the title
        float k = smooth((t - b.rise) / (double) Math.max(1, b.end - b.rise));
        return new Shot(c.at(8.4 + 4.0 * k, 0.8, 2.6 + 2.4 * k), soul.add(0, 1.5 * k, 0), (float) Mth.lerp(k, 50, 58), 0, false).asFree();
    }

    @Override
    public void act(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        // his own death animation, run faster than the mod's clock and stopped at its end: he falls as the scene starts
        float sec = Mth.clamp((40F + time * 1.5F) / 20F, 0F, 11.8F);
        m.clip(PPAnims.death, sec, 1F);
        if (time >= b.look) {
            // the head up, propped on one forearm: he looks at you
            float w = smooth(ramp(time, b.look, b.look + 18));
            // and the look gives out as the man goes
            w *= 1F - 0.35F * ramp(time, b.thanks, b.thanks + 80);
            m.lookUp(w);
        }
    }

    @Override
    public int light(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, float time) {
        // dim crypt, dimmer as he goes: his own soul's light and the lamps alive again at the end
        float dip = 1F - 0.35F * ramp(time, b.free, b.thanks);
        float rise = 1F + 0.6F * ramp(time, b.rise, b.rise + 40);
        return Mth.clamp((int) (11 * dip * rise), 9, 15);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        ambient(at, rnd, t >= b.rise ? GOLD : SOUL);
        if (t == 24) CineHud.say(PaladinWakeScript.NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story9"), 90);
        if (t == b.strike + 8) CineHud.say(PaladinWakeScript.NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story10"), 90);
        if (t >= b.rise && t < b.title + 80) {
            // a thousand souls let go of the kingdom's dark: spiralling up round the column
            for (int i = 0; i < 5; i++) {
                double a = (t * 0.2 + i * 1.26);
                double rr = 1.5 + rnd.nextDouble() * 7;
                com.groid.cinematics.client.fx.Ember.drift(at.add(Math.cos(a) * rr, 0.1, Math.sin(a) * rr), new Vec3(-Math.sin(a) * 0.03, 0.12 + rnd.nextDouble() * 0.1, Math.cos(a) * 0.03),
                        "minecraft:end_rod", 60, 0.3F, GOLD, 0.9F);
            }
        }
        if (t == b.rise + 30 || t == b.rise + 55) {
            CineFx.flash(0xFFF3C4, 0.25F, 0.06F);
            CineFx.shake(at, 20, 0.6F, 10);
        }
        if (t < b.free && t % 44 == 10) at("minecraft:entity.warden.heartbeat", at, 0.7F, 0.5F - 0.2F * t / b.free);
        if (t == b.free) flat("minecraft:block.beacon.deactivate", 0.8F, 0.6F);
        if (t == b.thanks) {
            flat("minecraft:block.beacon.activate", 0.8F, 0.9F);
            flat("minecraft:entity.player.levelup", 0.35F, 0.7F);
        }
        if (t == b.knights) flat("minecraft:block.respawn_anchor.deplete", 0.7F, 0.8F);
        if (t == b.strike) flat("minecraft:entity.evoker.cast_spell", 0.7F, 0.6F);
        if (t == b.rise) {
            flat("minecraft:block.beacon.power_select", 0.9F, 1.1F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.8F);
            flat("minecraft:ui.toast.challenge_complete", 0.5F, 0.8F);
        }
        Vec3 chest = at.add(0, 1.0, 0);
        if (t == 0) {
            CineFx.fade(1F, 0.05F);
            CineFx.vignette(0.55F);
            flat(ATTACK, 0.7F, 0.5F);
        }
        if (t == 6) CineFx.fade(0F, 0.045F);
        if (t == b.look) at("minecraft:block.stone.step", at, 0.9F, 0.55F);
        if (t == b.iAm) line("f_i", at, PaladinWakeScript.ORION, 0xFFF3C4);
        if (t == b.free) {
            line("f_free", at, PaladinWakeScript.ORION, 0xFFF3C4);
            flat("minecraft:block.bell.resonate", 0.35F, 0.9F);
        }
        if (t == b.thanks) {
            line("f_thanks", at, PaladinWakeScript.ORION, 0xFFF3C4);
            at("minecraft:block.beacon.power_select", chest, 0.5F, 1.3F);
            CineFx.flash(0xFFF3C4, 0.07F, 0.12F);
        }
        if (t == b.knights) {
            line("f_knights", at, PaladinWakeScript.ORION, 0xFFF3C4);
            flat("minecraft:block.bell.resonate", 0.5F, 0.45F);
        }
        if (t == b.name) {
            line("f_name", at, PaladinWakeScript.ORION, 0xFFF3C4);
            at("minecraft:item.book.pageTurn", soulAt(t), 0.9F, 0.9F);
        }
        if (t == b.strike) at("minecraft:item.book.pageTurn", soulAt(t), 0.8F, 1.1F);
        if (t == b.strike + 96) {
            // NO ENTRY: the clerk's own stamp answered
            at("minecraft:block.anvil.land", soulAt(t), 0.55F, 1.4F);
            CineFx.flash(0xF2D98C, 0.10F, 0.09F);
        }
        if (t == b.rise) {
            at("minecraft:block.beacon.power_select", at, 0.8F, 1.0F);
            CineFx.shake(at, 60, 0.5F, 12);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.death"), Component.empty(),
                    0xFFF3C4, 0xC9A227, 16, 64, 30, 4.2F));
            flat("minecraft:block.bell.resonate", 0.6F, 0.5F);
        }
        if (t == b.release - 34) CineFx.fade(1F, 0.035F);
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        // the freed soul's great pulses: gold floor-seal where the blue one was, shockwaves as he goes and as the lamps return
        hall(ps, buffers, cam, at, time, 1F, time >= b.rise ? GOLD : VERDIGRIS);
        if (time >= b.rise) pillar(ps, buffers, cam, at, 22F, 1.8, smooth(ramp(time, b.rise, b.rise + 40)), 1F - ramp(time, b.title + 60, b.title + 130), SOUL);
        floorSeal(ps, buffers, cam, at, -time, smooth(ramp(time, b.thanks, b.thanks + 70)) * (1F - ramp(time, b.title + 20, b.title + 60)), 1.2F, GOLD);
        shockwave(ps, buffers, cam, at, time, b.thanks, 60, 14, SOUL);
        shockwave(ps, buffers, cam, at, time, b.rise, 60, 24, GOLD);
        shockwave(ps, buffers, cam, at, time, b.rise + 16, 60, 30, SOUL);
        // his soul, risen out of him in his own true skin (the mod's paladin_of_justice), arms open, rising
        float riseK = smooth(ramp(time, b.thanks, b.thanks + 90));
        if (time >= b.thanks && time < b.title + 30) {
            Entity g = Ghost.actor("legendary_monsters:posessed_paladin", "paladin_ghost");
            if (g != null) {
                if (!"paladin_of_justice".equals(g.getName().getString())) g.setCustomName(Component.literal("paladin_of_justice"));
                ghost = g;
                Vec3 s = soulAt(time);
                int alpha = Mth.clamp((int) (0xE8 * riseK), 0, 0xE8);
                int tint = (alpha << 24) | 0xFFF7E4;
                float w = 0.3F + 0.7F * smooth(ramp(time, b.thanks + 30, b.thanks + 110));
                PaladinStage.echo(g, m -> {
                    float gt = c.time(partial);
                    if (gt >= b.thanks + 20) m.clip(PPAnims.Awake, (gt - b.thanks - 20) / 20F, 1F);
                    m.armsOpen(w);
                    m.rot("cape", 10F, 0, 0);
                });
                Ghost.draw(g, s, yaw, 1F, tint, ps, buffers, cam, partial, null, false, false, 0F, true);
                PaladinStage.endEcho();
                // the light of him rising off the wreck toward the soul
                if (time < b.rise) for (int i = 0; i < 2; i++) soulEmbers(at.add(0, 0.6, 0), s, c.random((long) time), SOUL, 0.75F);
            }
        }
        // the knights of the kingdom kneeling out of the dark round the wreck: the mod's own Haunted Knights, in soul-fire
        if (time >= b.knights && time < b.title + 30) {
            float k = smooth(ramp(time, b.knights, b.knights + 70));
            float a = 0.72F * k * (1F - 0.55F * ramp(time, b.rise, b.title + 30));
            for (int i = 0; i < 4; i++) {
                Entity n = Ghost.actor("legendary_monsters:haunted_knight", "paladin_knight" + i);
                if (n == null) continue;
                double ang = Math.toRadians(yaw + 45 + i * 90);
                Vec3 p = at.add(Math.cos(ang) * 4.4, -1.6 + 1.6 * k, Math.sin(ang) * 4.4);
                float face = (float) Math.toDegrees(Math.atan2(at.x - p.x, at.z - p.z)) + 180F;
                Ghost.draw(n, p, face, 1F, col(SOUL, a), ps, buffers, cam, partial, e -> {
                    if (e instanceof net.minecraft.world.entity.LivingEntity l) l.yBodyRot = face;
                }, true, true, 26F, false);
            }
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
                float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F);
                lamp(ps, buffers, cam, base, lit, flick, 0.34F);
            }
            soulColumn(ps, buffers, cam, at, 5.5F, smooth(ramp(time, b.rise, b.rise + 70)), 1F);
            if (time < b.title + 20) for (int i = 0; i < 3; i++) soulEmbers(at.add(0, 0.4, 0), soulAt(time).add(0, 1.2, 0), c.random((long) time + i), SOUL, 0.8F);
        }
    }

    /** The ledger in the air: the knights' entries struck out in ink, and under them, the player's name — NO ENTRY. */
    @Override
    public void hud(SceneCtx c, GuiGraphics g, int w, int h, float partial) {
        float time = c.time(partial);
        if (time < b.strike || time > b.title + 46) return;
        float in = smooth(ramp(time, b.strike, b.strike + 16));
        float out = 1F - ramp(time, b.title + 6, b.title + 46);
        int a = Mth.clamp((int) (255 * in * out), 0, 255);
        if (a < 2) return;
        var font = Minecraft.getInstance().font;
        int cw = 150, ch = 96;
        int x0 = w / 2 - cw, y0 = h / 2 - ch / 2 - 10, x1 = w / 2 + cw, y1 = y0 + ch;
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, (a / 3) << 24 | 0x6FB7E0);
        g.fill(x0, y0, x1, y1, a << 24 | 0x0B0E14);
        g.drawCenteredString(font, Component.translatable("cine.groidcinematics.paladin.ledger.title"), w / 2, y0 + 8, (a << 24 | 0x9FB8C8) & 0xFFFFFF | (a << 24));
        for (int i = 0; i < 4; i++) {
            int y = y0 + 26 + i * 14;
            int name = (a << 24) | 0xC8D8E4;
            g.drawString(font, Component.translatable("cine.groidcinematics.paladin.ledger.k" + i), w / 2 - cw + 14, y, name, false);
            // struck out in ink, one after another
            float head = ramp(time, b.strike + 10 + i * 22, b.strike + 22 + i * 22);
            if (head > 0) {
                int lw = font.width(Component.translatable("cine.groidcinematics.paladin.ledger.k" + i));
                int sx = w / 2 - cw + 13;
                g.fill(sx, y + 5, sx + (int) (lw * head), y + 7, (int) (0.9F * a) << 24 | 0x0B0E14);
            }
        }
        // and under them: nothing of yours
        float stamp = ramp(time, b.strike + 96, b.strike + 112);
        if (stamp > 0) {
            int y = y0 + 84;
            g.fill(w / 2 - cw + 13, y + 4, w / 2 + cw - 13, y + 5, (int) (0.4F * a * stamp) << 24 | 0x9FB8C8);
            int s = (int) (0.85F * a);
            g.drawString(font, Component.translatable("cine.groidcinematics.paladin.ledger.no"), w / 2 - 22, y - 6,
                    ((int) (s * stamp) << 24) | 0xF2D98C, false);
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
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
