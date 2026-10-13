package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.animations.PPAnims;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * The Cursed Oath (see {@link PaladinBeats.Wake}): the player comes on him asleep in the crypt of the Collapsed Kingdom, a knight of
 * his still kneeling at his post beside him. The crypt's soul-lamps go out one by one — a stroke of black ink in the air over each —
 * and the curse reads its entries over the sleeping man (the mod's own lines, verbatim): one was slain, a soul trapped. The ledger's
 * seal stamps itself on his breastplate. The man inside pushes one plea out against it and rises; the curse floods the crypt blue,
 * muzzles him, and the title stands over him. Short form ({@link PaladinBeats.WakeShort}): he joins the world awake, turns, and the
 * title stands.
 */
public final class PaladinWakeScript implements CineScript, PaladinStage.Acting {
    static final Component CURSE = Component.translatable("cine.groidcinematics.paladin.curse");
    static final Component NARR = Component.translatable("cine.groidcinematics.paladin.narr");
    static final Component ORION = Component.translatable("cine.groidcinematics.paladin.name");

    private final boolean full;
    private final PaladinBeats.Wake b = new PaladinBeats.Wake();
    private final PaladinBeats.WakeShort s = new PaladinBeats.WakeShort();
    private Vec3 at;
    private float yaw;

    public PaladinWakeScript(boolean full) {
        this.full = full;
    }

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

    /** Where a crypt lamp stands ({@code i} 0..3): on its pillar, round the sleeper. */
    private Vec3 lamp(SceneCtx c, int i) {
        return switch (i) {
            case 0 -> c.at(-3.4, -3.2, 0);
            case 1 -> c.at(-3.6, 3.4, 0);
            case 2 -> c.at(3.8, -3.6, 0);
            default -> c.at(3.6, 3.9, 0);
        };
    }

    /** How much of lamp {@code i} is left burning at {@code time} (1 lit, 0 dead). */
    private float lampLit(int i, float time) {
        if (!full) return 1F;
        int dies = switch (i) {
            case 0 -> b.slain - 10;
            case 1 -> b.soul - 10;
            case 2 -> b.seal - 8;
            default -> b.shadow;
        };
        int span = i == 3 ? 18 : 30;
        return 1F - ramp(time, dies, dies + span);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        if (!full) {
            if (t < s.turn) return new Shot(c.at(7.2, 2.2, 1.6), at.add(0, 1.8, 0), 52, 0, t <= 0).asFree();
            if (t < s.title) {
                float k = smooth((t - s.turn) / (double) (s.title - s.turn));
                return new Shot(c.at(7.2 - 1.6 * k, 2.2 - 1.0 * k, 1.6 + 0.2 * k), at.add(0, 1.9, 0), (float) Mth.lerp(k, 52, 46), 0, false).asFree();
            }
            float k = smooth((t - s.title) / (double) (s.end - s.title));
            return new Shot(c.at(5.6 + 1.2 * k, 1.2, 1.8), at.add(0, 1.9, 0), 46, 0, false).asFree();
        }
        Vec3 head = at.add(0, 1.95, 0);
        Vec3 chest = at.add(0, 1.35, 0);
        if (t < b.slain) {
            // wide and low over the sleeper: the lamps behind him, the knight at his post
            double k = t / (double) Math.max(1, b.slain);
            return new Shot(c.at(13 - 4 * k, 3.4 - 1.2 * k, 2.6 - 0.8 * k), at.add(0, 1.1, 0), 54, (float) (-3 + 3 * k), t <= 0).asFree();
        }
        if (t < b.seal) {
            // in from his right: the curse reading over him
            float k = smooth((t - b.slain) / (double) Math.max(1, b.seal - b.slain));
            return new Shot(c.at(8.0 - 2.2 * k, -3.2 + 1.0 * k, 2.4), at.add(0, 1.2, 0).lerp(chest, 0.3F * k), (float) Mth.lerp(k, 50, 44), 0, false).asFree();
        }
        if (t < b.plea) {
            // close on the visor, the seal burning on the breastplate below it
            float k = smooth((t - b.seal) / (double) Math.max(1, b.plea - b.seal));
            return new Shot(c.at(4.6 - 1.0 * k, -1.6 + 0.6 * k, 2.6), head.lerp(chest, 0.45F), (float) Mth.lerp(k, 42, 36), 0, false).asFree();
        }
        if (t < b.rise) {
            // pull out and round him: the man pushing the words out
            float k = smooth((t - b.plea) / (double) Math.max(1, b.rise - b.plea));
            return new Shot(c.at(5.0 + 3.0 * k, 1.8 + 1.6 * k, 2.4), head.lerp(chest, 0.3F), (float) Mth.lerp(k, 40, 50), 0, false).asFree();
        }
        if (t < b.shadow) {
            // low and wide: he rises into the frame
            float k = smooth((t - b.rise) / (double) Math.max(1, b.shadow - b.rise));
            return new Shot(c.at(10.0 - 1.0 * k, -3.6 + 1.2 * k, 1.2 + 0.8 * k), at.add(0, 1.7 + 0.4 * k, 0), (float) Mth.lerp(k, 56, 50), (float) (4 * (1 - k)), false).asFree();
        }
        if (t < b.title) {
            // the curse floods the crypt: push on him standing, drowned in it
            float k = smooth((t - b.shadow) / (double) Math.max(1, b.title - b.shadow));
            return new Shot(c.at(8.0 - 2.2 * k, 1.8 - 0.8 * k, 1.6), at.add(0, 2.2, 0), (float) Mth.lerp(k, 52, 42), 0, false).asFree();
        }
        float k = smooth((t - b.title) / (double) Math.max(1, b.end - b.title));
        double a = Math.toRadians(-70 + 160 * k);
        return new Shot(at.add(Math.cos(a) * (6.2 + 1.5 * k), 1.0 + 1.0 * k, Math.sin(a) * (6.2 + 1.5 * k)), at.add(0, 2.2, 0), 46, (float) (3 * (1 - k)), false).asFree();
    }

    @Override
    public void act(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        if (!full) {
            if (time >= s.turn) m.clip(PPAnims.Awake, (time - s.turn) / 20F, 1F);
            return;
        }
        if (time < b.rise) {
            // asleep: the mod's own sleep clip, the weight of it, the breath under it
            m.clip(PPAnims.sleep, Mth.clamp(time / 20F, 0F, 5.9F), 1F);
            m.breathe((time % 140F) / 140F);
            if (time >= b.plea) {
                // the man stirring under the curse: the head lifting a little, the hand tightening on the sword
                float w = ramp(time, b.plea, b.plea + 26) * 0.5F;
                m.rot("head", -12F * w, -6F * w, 0);
                m.rot("lowerarm", -16F * w, 0, 0);
            }
            return;
        }
        if (time < b.rise + 154) {
            // he rises: the mod's own awakening
            m.clip(PPAnims.Awake, (time - b.rise) / 20F, 1F);
            return;
        }
        // standing: the curse's hold on him (the strain, easing at the title)
        float strain = 0.55F * (1F - ramp(time, b.title - 10, b.title + 30));
        m.strain(strain);
        m.wings(0.2F + 0.2F * ramp(time, b.rise + 100, b.title));
        m.rot("head", -4F, 0, 0);
    }

    @Override
    public int light(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, float time) {
        float lit = 0;
        for (int i = 0; i < 4; i++) lit += lampLit(i, time);
        lit /= 4F;
        if (!full) return 14;
        // the lamps gone: the cold of the clerk's light left on him
        float cold = ramp(time, b.shadow, b.shadow + 30);
        return Mth.clamp((int) (15 * lit - 2F * cold), 9, 15);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        ambient(at, rnd, t >= b.shadow && full ? HELVAR : GOLD);
        if (full) {
            if (t == 40) CineHud.say(NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story1"), 90);
            if (t == 136) CineHud.say(NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story2"), 50);
            if (t == b.seal + 14) CineHud.say(NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story3"), 66);
            if (t == b.seal + 84) CineHud.say(NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story4"), 60);
            if (t == b.rise + 70) CineHud.say(NARR, 0xB8A878, Component.translatable("cine.groidcinematics.paladin.story5"), 80);
        }
        Vec3 eye = at.add(0, 1.55, 0);
        if (full) {
            // the sleeper's heart under the silence, then the armour waking
            if (t < b.rise && t % 34 == 12) at("minecraft:entity.warden.heartbeat", at, 0.7F, 0.55F + 0.25F * t / b.rise);
            if (t >= b.rise && t < b.rise + 150 && (t - b.rise) % 16 == 4) at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.6F + rnd.nextFloat() * 0.3F);
            if (t == b.seal) at("minecraft:block.respawn_anchor.charge", eye, 0.9F, 0.7F);
            if (t == b.plea) flat("minecraft:entity.wither.ambient", 0.4F, 0.5F);
            if (t == b.rise) {
                flat("minecraft:entity.lightning_bolt.thunder", 0.55F, 0.55F);
                flat("minecraft:block.beacon.power_select", 0.8F, 0.6F);
            }
            if (t == b.rise + 100) at("minecraft:item.trident.return", at, 0.8F, 0.5F);
            if (t == b.shadow) {
                flat("minecraft:entity.wither.spawn", 0.4F, 1.3F);
                flat("minecraft:entity.ender_dragon.growl", 0.55F, 0.45F);
            }
            if (t == b.title) flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.5F);
            if (t == b.release - 4) {
                flat(SWING, 1.0F, 0.6F);
                CineFx.flash(0xFFFFFF, 0.25F, 0.12F);
                CineFx.shake(at, 20, 0.8F, 8);
            }
        }
        if (full && t >= b.rise - 10 && t < b.shadow) {
            // his soul gathering into the armour as he rises
            for (int i = 0; i < 2; i++) {
                Vec3 from = at.add((rnd.nextDouble() - 0.5) * 7, 0.2 + rnd.nextDouble() * 3, (rnd.nextDouble() - 0.5) * 7);
                soulEmbers(from, eye, rnd, GOLD, 0.8F);
            }
        }
        if (full && (t == b.slain - 6 || t == b.soul - 6 || t == b.seal - 4)) {
            CineFx.shake(at, 18, 0.35F, 8);
            CineFx.flash(0x1B3A5C, 0.10F, 0.08F);
        }
        if (!full) {
            if (t == 0) CineFx.fade(1F, 0.06F);
            if (t == 14) {
                CineFx.fade(0F, 0.06F);
                flat(ATTACK, 0.5F, 0.9F);
            }
            if (t == s.title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                        Component.translatable("cine.groidcinematics.paladin.epithet"), 0xF2D98C, 0x4E9E8F, 14, 46, 22, 3.6F));
                flat("minecraft:block.bell.resonate", 0.45F, 0.7F);
            }
            return;
        }
        if (t == 0) {
            CineFx.fade(1F, 0.045F);
            CineFx.vignette(0.55F);
        }
        if (t == 8) CineFx.fade(0F, 0.045F);
        if (t == 20) flat("minecraft:ambient.cave.value", 0.7F, 0.8F);
        // the lamps going, one by one, and the curse reading over each
        if (t == b.slain - 6) {
            line("c_slain", at, CURSE, 0x6FB7E0);
            flat(SWING, 0.6F, 0.55F);
            at("minecraft:block.fire.extinguish", lamp(c, 0), 0.9F, 0.6F);
        }
        if (t == b.soul - 6) {
            line("c_soul", at, CURSE, 0x6FB7E0);
            at("minecraft:block.fire.extinguish", lamp(c, 1), 0.9F, 0.55F);
            at("minecraft:block.beacon.deactivate", at, 0.35F, 0.5F);
        }
        if (t == b.seal - 4) at("minecraft:block.fire.extinguish", lamp(c, 2), 0.9F, 0.65F);
        if (t == b.seal) {
            // the seal stamps itself on him
            at("minecraft:block.anvil.land", eye, 0.55F, 1.5F);
            CineFx.shake(at, 26, 0.45F, 9);
            flat(ATTACK2, 0.45F, 1.2F);
        }
        if (t == b.plea) {
            line("o_plea", at, ORION, 0xE8C86A);
            at("minecraft:block.enchantmentTable.enchant", eye, 0.5F, 1.5F);
            // the seal flaring back at him
            CineFx.flash(0x6FB7E0, 0.10F, 0.08F);
        }
        if (t == b.rise) {
            flat(ATTACK3, 0.8F, 0.65F);
            CineFx.shake(at, 60, 0.9F, 15);
            CineFx.flash(0xF2D98C, 0.22F, 0.06F);
            for (int i = 0; i < 14; i++) dust(at, rnd);
        }
        if (t == b.shadow) {
            line("c_shadow", at, CURSE, 0x6FB7E0);
            flat(ATTACK, 1.0F, 0.45F);
            CineFx.shake(at, 70, 1.0F, 18);
            at("minecraft:block.fire.extinguish", lamp(c, 3), 1.2F, 0.5F);
            CineFx.flash(0x1B3A5C, 0.16F, 0.05F);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                    Component.translatable("cine.groidcinematics.paladin.epithet"), 0xF2D98C, 0x4E9E8F, 16, 60, 30, 4.2F));
            flat("minecraft:block.bell.resonate", 0.6F, 0.55F);
        }
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        if (full) {
            // the curse's ground opening under him, and the great pulses: the rise (gold) and the shadow (blue)
            floorSeal(ps, buffers, cam, at, time, smooth(ramp(time, b.seal, b.seal + 60)) * (1F - 0.6F * ramp(time, b.title, b.title + 50)),
                    1F + 0.8F * ramp(time, b.shadow, b.shadow + 10), HELVAR);
            shockwave(ps, buffers, cam, at, time, b.rise, 40, 13, GOLD);
            shockwave(ps, buffers, cam, at, time, b.shadow, 50, 18, HELVAR);
            shockwave(ps, buffers, cam, at, time, b.shadow + 14, 50, 22, DEEP);
            pillar(ps, buffers, cam, at, 14F, 1.1, smooth(ramp(time, b.rise, b.rise + 24)), 1F - ramp(time, b.rise + 30, b.rise + 80), GOLD);
        }
        // the crypt's lamps: burning, guttering, and their strokes of ink going out
        for (int i = 0; i < 4; i++) {
            Vec3 base = lamp(c, i);
            float lit = lampLit(i, time);
            float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F) * Mth.sin(time * 0.37F + i);
            PaladinFx.lamp(ps, buffers, cam, base, lit, flick, 0.34F);
            // the pillar under it
            com.groid.cinematics.client.fx.Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, base, 0.42, 0.14, 0.12, 8,
                    col(0x2A2F38, 0.55F), col(0x14171D, 0.5F), 1, 1, 0, 0);
            if (!full) continue;
            int dies = switch (i) {
                case 0 -> b.slain - 10;
                case 1 -> b.soul - 10;
                case 2 -> b.seal - 8;
                default -> b.shadow - 4;
            };
            if (time >= dies - 4 && time <= dies + 34) {
                float head = ramp(time, dies - 2, dies + 16);
                stroke(ps, buffers, cam, base.add(0, 1.1, 0), at.add(0, 1.5 + 0.3 * i * 0.1, 0), 0.09F, head,
                        0.8F * (1F - ramp(time, dies + 16, dies + 34)));
            }
        }
        // the ledger's seal, burning on his breastplate and turning
        if (full && time >= b.seal && time < b.shadow + 70) {
            float open = smooth(ramp(time, b.seal, b.seal + 46));
            float burn = 1F + 0.7F * (ramp(time, b.plea, b.plea + 12) * (1F - ramp(time, b.plea + 12, b.plea + 34)));
            burn *= 1F - 0.8F * ramp(time, b.title - 20, b.title + 20);
            sigil(ps, buffers, cam, at.add(0, 1.5, 0), 1.05, time * 1.7F, open, burn);
            sigil(ps, buffers, cam, at.add(0, 1.62, 0), 0.55, -time * 2.6F, open, burn * 0.8F);
        }
        // the cold flood of the curse: a wash of blue over the floor, from him out
        if (full && time >= b.shadow && time < b.title + 40) {
            float k = ramp(time, b.shadow, b.shadow + 40);
            com.groid.cinematics.client.fx.Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, at.add(0, 0.05, 0),
                    0.3, 14 * k, 48, col(HELVAR, 0.10F * k * (1F - ramp(time, b.title, b.title + 40))), col(DEEP, 0.06F));
        }
        hall(ps, buffers, cam, at, time, full ? 1F - 0.5F * ramp(time, b.shadow, b.shadow + 40) : 1F, time >= b.shadow && full ? HELVAR : VERDIGRIS);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        if (!full) return null;
        float time = c.time(partial);
        float k = 0.18F + 0.82F * ramp(time, b.shadow - 20, b.shadow + 40);
        float far = Mth.lerp(k, 34, 15);
        return PaladinFx.fog(k, far);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
