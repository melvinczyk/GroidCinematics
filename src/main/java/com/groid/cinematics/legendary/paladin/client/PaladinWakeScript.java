package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * The Cursed Oath (see {@link PaladinBeats.Wake}): the player finds him kneeling asleep on his sword in the crypt. Orion speaks from
 * inside the armour, and the gate shows what it kept — a memory in gold: the knights of the kingdom in their ranks round their warden;
 * Helvar walking in out of the dark, the light going cold; the knights' souls torn out of them one by one, each body standing again
 * charred, his; Orion's charge, and Helvar's seal that throws him to his knees — the kneel the player found him in. Back in the crypt
 * the curse reads its lines over him (the mod's own), Orion begs to be freed before it wields him, and he rises in the mod's own
 * awakening as the curse takes the body. Short form ({@link PaladinBeats.WakeShort}): he joins the world awake, comes on guard, and
 * the title stands.
 */
public final class PaladinWakeScript implements CineScript, PaladinStage.Acting {
    static final Component CURSE = Component.translatable("cine.groidcinematics.paladin.curse");
    static final Component ORION = Component.translatable("cine.groidcinematics.paladin.name");
    static final int ORION_COLOR = 0xE8C86A, CURSE_COLOR = 0x6FB7E0;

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

    // ---- the memory's stage ----

    /** How much of the memory is up (0 the crypt now, 1 the kingdom as it was). */
    private float memory(float time) {
        return ramp(time, b.memory - 4, b.memory + 16) * (1F - ramp(time, b.back - 6, b.back + 24));
    }

    /** How cold the memory has gone (Helvar in it). */
    private float cold(float time) {
        return ramp(time, b.helvar - 30, b.helvar + 30);
    }

    /** When knight {@code i}'s soul is torn out. */
    private int taken(int i) {
        // the order he takes them in: out from the middle of the front row, then the back
        int[] order = {1, 2, 0, 3, 5, 6, 4, 7};
        int n = 0;
        for (int k = 0; k < order.length; k++) if (order[k] == i) n = k;
        return b.theft + n * PaladinBeats.Wake.THEFT_STEP;
    }

    /** Where Helvar stands in the memory: walking in from the dark ahead of the warden. */
    private Vec3 helvarAt(SceneCtx c, float time) {
        float k = smooth(ramp(time, b.helvar - 24, b.helvar + 70));
        return c.at(10.5 - 5.5 * k, 0, 0);
    }

    /** Where Orion stands in the memory: at his post, then the charge, then thrown back to his knees. */
    private Vec3 orionAt(SceneCtx c, float time) {
        float run = smooth(ramp(time, b.charge + 6, b.charge + 30));
        float thrown = ramp(time, b.sealed, b.sealed + 8);
        return c.at(2.6 * run * (1F - thrown), 0, 0);
    }

    /** Helvar's raised hand (where the souls go). */
    private Vec3 hand(SceneCtx c, float time) {
        return helvarAt(c, time).add(c.right.scale(-0.7)).add(c.front.scale(-0.5)).add(0, 2.3, 0);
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

    /** When lamp {@code i} goes out in the crypt now. */
    private int lampDies(int i) {
        return switch (i) {
            case 0 -> b.slain - 8;
            case 1 -> b.soul - 8;
            case 2 -> b.seal - 6;
            default -> b.shadow;
        };
    }

    /** How much of lamp {@code i} is burning at {@code time} (1 lit, 0 dead): blazing in the kingdom's memory, then dying one by one. */
    private float lampLit(int i, float time) {
        if (!full) return 1F;
        int span = i == 3 ? 18 : 30;
        return 1F - ramp(time, lampDies(i), lampDies(i) + span);
    }

    // ---- camera ----

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        if (!full) {
            if (t < s.turn) return new Shot(c.at(7.2, 2.2, 1.6), at.add(0, 1.8, 0), 52, 0, t <= 0).asFree();
            if (t < s.title) {
                float k = smooth((t - s.turn) / (double) (s.title - s.turn));
                return new Shot(c.at(7.2 - 1.8 * k, 2.2 - 1.2 * k, 1.6 - 0.4 * k), at.add(0, 1.9, 0), (float) Mth.lerp(k, 52, 44), 0, false).asFree();
            }
            float k = smooth((t - s.title) / (double) (s.end - s.title));
            return new Shot(c.at(5.4 + 1.2 * k, 1.0, 1.2), at.add(0, 2.0, 0), 44, 0, false).asFree();
        }
        if (t < b.gate) {
            // wide and low over the sleeper, drifting in: the lamps round him, the dark beyond
            double k = t / (double) b.gate;
            return new Shot(c.at(11 - 3.2 * k, 3.2 - 1.4 * k, 2.6 - 0.7 * k), at.add(0, 1.1, 0), 54, (float) (-3 + 3 * k), t <= 0).asFree();
        }
        if (t < b.memory) {
            // close on the visor: the voice comes from inside the armour
            float k = smooth((t - b.gate) / (double) (b.memory - b.gate));
            return new Shot(c.at(4.4 - 1.2 * k, -1.5 + 0.5 * k, 1.9 - 0.2 * k), at.add(0, 1.45, 0), (float) Mth.lerp(k, 44, 36), 0, false).asFree();
        }
        if (t < b.warden) {
            // the memory opens: high and wide from ahead of him, the ranks standing up behind their warden, settling down to them
            float k = smooth((t - b.memory) / (double) (b.warden - b.memory));
            return new Shot(c.at(9.0 - 2.0 * k, 2.6 - 1.2 * k, 4.6 - 2.4 * k), c.at(-2.2 + 1.0 * k, 0, 1.6), (float) Mth.lerp(k, 60, 50), 0, t == b.memory).asFree();
        }
        if (t < b.helvar - 10) {
            // the hero: low on the warden, sword up, his knights behind
            float k = smooth((t - b.warden) / (double) (b.helvar - 10 - b.warden));
            return new Shot(c.at(3.6 - 0.4 * k, -1.9 - 0.8 * k, 0.5 + 0.1 * k), at.add(0, 2.1, 0), (float) Mth.lerp(k, 52, 46), 2F * (1 - k), false).asFree();
        }
        if (t < b.theft) {
            // over the warden's shoulder: Helvar walking in out of the dark
            float k = smooth((t - b.helvar + 10) / (double) (b.theft - b.helvar + 10));
            Vec3 h = helvarAt(c, t).add(0, 2.0, 0);
            return new Shot(c.at(-2.4 + 0.6 * k, 1.4 + 0.2 * k, 2.6 - 0.2 * k), h, (float) Mth.lerp(k, 48, 40), 0, t == b.helvar - 10).asFree();
        }
        if (t < b.charge) {
            // along the ranks as he takes them: a slow track across the knights, Helvar's hand in the frame
            float k = smooth((t - b.theft) / (double) (b.charge - b.theft));
            Vec3 look = c.at(-2.4, -2.6 + 5.2 * k, 1.5).lerp(hand(c, t), 0.25);
            return new Shot(c.at(3.4, -6.0 + 2.0 * k, 2.4), look, 54, 0, t == b.theft).asFree();
        }
        if (t < b.verdict) {
            // side on, wide: the charge, and the throw
            float k = smooth((t - b.charge) / (double) (b.verdict - b.charge));
            return new Shot(c.at(2.4 + 0.3 * k, -7.6 + 0.6 * k, 1.6), c.at(2.4, 0, 1.5), 50, 0, t == b.charge).asFree();
        }
        if (t < b.curse) {
            // up at Helvar from the warden's knees
            float k = smooth((t - b.verdict) / (double) (b.curse - b.verdict));
            return new Shot(c.at(1.1, -1.2 + 0.2 * k, 0.9), helvarAt(c, t).add(0, 2.4, 0), (float) Mth.lerp(k, 44, 38), -2F, t == b.verdict).asFree();
        }
        if (t < b.back) {
            // close on the kneeling warden, the seal burning on him, pushing in
            float k = smooth((t - b.curse) / (double) (b.back - b.curse));
            return new Shot(c.at(3.4 - 0.9 * k, 1.4 - 0.3 * k, 1.5), at.add(0, 1.35, 0), (float) Mth.lerp(k, 44, 36), 0, t == b.curse).asFree();
        }
        Vec3 head = at.add(0, 1.6, 0);
        Vec3 chest = at.add(0, 1.3, 0);
        if (t < b.seal) {
            // the crypt again, the same kneel: in from his right as the curse reads over him
            float k = smooth((t - b.back) / (double) (b.seal - b.back));
            return new Shot(c.at(6.8 - 1.8 * k, -3.0 + 1.0 * k, 2.2), at.add(0, 1.1, 0).lerp(chest, 0.4F * k), (float) Mth.lerp(k, 50, 44), 0, false).asFree();
        }
        if (t < b.rise) {
            // close on the visor, the seal on the breastplate below it: the plea
            float k = smooth((t - b.seal) / (double) (b.rise - b.seal));
            return new Shot(c.at(3.8 - 0.9 * k, -1.3 + 0.5 * k, 1.8), head.lerp(chest, 0.45F), (float) Mth.lerp(k, 40, 34), 0, false).asFree();
        }
        if (t < b.shadow) {
            // low and wide: he rises into the frame
            float k = smooth((t - b.rise) / (double) (b.shadow - b.rise));
            return new Shot(c.at(8.6 - 1.0 * k, -3.4 + 1.2 * k, 0.9 + 0.6 * k), at.add(0, 1.6 + 0.6 * k, 0), (float) Mth.lerp(k, 56, 50), (float) (4 * (1 - k)), false).asFree();
        }
        if (t < b.title) {
            // the curse floods the crypt: push on him standing, drowned in it
            float k = smooth((t - b.shadow) / (double) (b.title - b.shadow));
            return new Shot(c.at(7.2 - 2.0 * k, 1.6 - 0.6 * k, 1.5), at.add(0, 2.2, 0), (float) Mth.lerp(k, 50, 42), 0, false).asFree();
        }
        float k = smooth((t - b.title) / (double) (b.end - b.title));
        double a = Math.toRadians(c.yaw - 50 + 100 * k);
        return new Shot(at.add(-Math.sin(a) * (6.2 + 1.2 * k), 1.0 + 0.8 * k, Math.cos(a) * (6.2 + 1.2 * k)), at.add(0, 2.2, 0), 46, (float) (3 * (1 - k)), false).asFree();
    }

    // ---- the boss ----

    @Override
    public boolean hidden(SceneCtx c, PossessedPaladinEntity e, float time) {
        // his memory-self stands in his place while the gate remembers
        return full && time >= b.memory && time < b.back + 4;
    }

    @Override
    public void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        if (!full) {
            // the last of his awakening, then on guard
            float k = (time - s.turn) / 20F;
            if (time >= s.turn) {
                float idle = ramp(time, s.turn + 60, s.turn + 80);
                m.clip(PossessedPaladinAnimations4.awaken3, 7.4F + Math.min(k, 2.8F), 1F - idle);
                if (idle > 0) m.clip(NewPosessedPaladinAnimations.idle, (time % 80F) / 20F, idle);
            } else {
                m.clip(PossessedPaladinAnimations4.awaken3, 7.4F, 1F);
            }
            return;
        }
        if (time < b.rise) {
            // asleep on his knees: the mod's own sleep, the breath under it, the man stirring at the voice
            m.clip(PossessedPaladinAnimations4.sleep, (time % 120F) / 20F, 1F);
            m.breathe((time % 140F) / 140F);
            float stir = ramp(time, b.gate, b.gate + 20) * (1F - ramp(time, b.gate + 60, b.gate + 100)) * 0.4F
                    + ramp(time, b.plea, b.plea + 26) * 0.6F;
            m.rot("head", -12F * stir, -6F * stir, 0);
            m.rot("lowerarm", -16F * stir, 0, 0);
            return;
        }
        float k = (time - b.rise) / 20F;
        // he rises: the mod's own awakening, then the curse's guard (crossfaded, so there is no snap)
        float idle = ramp(time, b.rise + 196, b.rise + 216);
        m.clip(PossessedPaladinAnimations4.awaken3, Math.min(k, 10.2F), 1F - idle);
        if (idle > 0) m.clip(NewPosessedPaladinAnimations.idle, ((time - b.rise) % 80F) / 20F, idle);
        // the curse taking him: a shudder through the body as it closes its hand on him
        float take = ramp(time, b.shadow - 6, b.shadow + 4) * (1F - ramp(time, b.shadow + 20, b.shadow + 50));
        m.rot("body", 6F * take * Mth.sin(time * 1.9F), 0, 3F * take * Mth.sin(time * 2.7F));
        m.rot("head", 10F * take, 8F * take * Mth.sin(time * 1.3F), 0);
    }

    @Override
    public int light(SceneCtx c, PossessedPaladinEntity e, float time) {
        if (!full) return 14;
        float lit = 0;
        for (int i = 0; i < 4; i++) lit += lampLit(i, time);
        lit /= 4F;
        // the lamps gone: the cold of the curse left on him
        float cold = ramp(time, b.shadow, b.shadow + 30);
        return Mth.clamp((int) (15 * lit - 2F * cold), 9, 15);
    }

    /** Orion in the memory, posed by the scene's clock. */
    private void poseMemory(PaladinPoseModel m, float time) {
        if (time < b.charge) {
            m.clip(NewPosessedPaladinAnimations.idle, ((time - b.memory) % 80F) / 20F, 1F);
            // the salute: the blade raised to his knights, held, and lowered as the cold comes
            float salute = smooth(ramp(time, b.warden, b.warden + 18)) * (1F - smooth(ramp(time, b.helvar - 20, b.helvar + 6)));
            m.rot("rightArm", -150F * salute, 0, -10F * salute);
            m.rot("head", -10F * salute, 0, 0);
            // each knight taken: he flinches as if it were his own
            if (time >= b.theft) {
                float since = (time - b.theft) % PaladinBeats.Wake.THEFT_STEP;
                float f = (time < b.theft + PaladinBeats.Wake.THEFT_STEP * PaladinBeats.Wake.KNIGHTS) ? Math.max(0F, 1F - since / 8F) : 0F;
                m.rot("body", 8F * f, 0, 0);
                m.rot("head", 14F * f, 0, 0);
            }
            return;
        }
        if (time < b.sealed) {
            // the charge: the mod's own jump slash
            m.clip(NewPosessedPaladinAnimations.jumpSlash, (time - b.charge) / 20F, 1F);
            return;
        }
        // thrown to his knees: the kneel he sleeps in to this day, bowed under the seal
        float kneel = smooth(ramp(time, b.sealed, b.sealed + 10));
        m.clip(NewPosessedPaladinAnimations.jumpSlash, 2.08F, 1F - kneel);
        m.clip(PossessedPaladinAnimations4.sleep, ((time - b.sealed) % 120F) / 20F, kneel);
        float lift = smooth(ramp(time, b.verdict, b.verdict + 14)) * (1F - smooth(ramp(time, b.curse, b.curse + 30)));
        m.rot("head", -24F * lift, 0, 0);
        m.strain(0.35F * kneel * (1F - lift));
    }

    // ---- sound, words, light ----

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
                flat(ATTACK, 0.5F, 0.9F);
            }
            if (t == 50) at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.6F);
            if (t == s.title) {
                CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                        Component.translatable("cine.groidcinematics.paladin.epithet"), 0xF2D98C, 0x4E9E8F, 14, 46, 22, 3.6F));
                flat("minecraft:block.bell.resonate", 0.45F, 0.7F);
            }
            return;
        }
        float mem = memory(t);
        ambient(at, rnd, mem > 0.5F ? (cold(t) > 0.5F ? HELVAR : MEMORY) : t >= b.shadow ? HELVAR : GOLD);
        Vec3 eye = at.add(0, 1.5, 0);
        if (t == 0) {
            CineFx.fade(1F, 0.045F);
            CineFx.vignette(0.55F);
        }
        if (t == 8) CineFx.fade(0F, 0.04F);
        if (t == 20) flat("minecraft:ambient.cave", 0.6F, 0.8F);
        // the sleeper's heart under the silence
        if ((t < b.memory || (t >= b.back && t < b.rise)) && t % 34 == 12) at("minecraft:entity.warden.heartbeat", at, 0.6F, 0.6F);
        if (t == b.gate) line("o_gate", at, ORION, ORION_COLOR);

        // the memory: the kingdom as it was
        if (t == b.memory) {
            CineFx.flash(0xFFF3C4, 0.55F, 0.05F);
            CineFx.tint(MEMORY, 0.16F);
            flat("minecraft:block.beacon.activate", 0.7F, 0.7F);
            flat("minecraft:block.bell.resonate", 0.5F, 0.8F);
        }
        if (t == b.kingdom) line("o_kingdom", at, ORION, ORION_COLOR);
        if (t > b.memory && t < b.helvar - 20 && t % 40 == 0) at("minecraft:item.armor.equip_iron", c.at(-3, (rnd.nextDouble() - 0.5) * 6, 0), 0.5F, 0.7F + rnd.nextFloat() * 0.2F);
        if (t == b.warden) {
            line("o_warden", at, ORION, ORION_COLOR);
            at(SWING, at, 0.7F, 1.1F);
        }
        if (t == b.warden + 16) {
            // the ranks answer the salute: one clash of steel
            flat("minecraft:item.armor.equip_netherite", 0.9F, 0.8F);
            flat("minecraft:block.anvil.place", 0.25F, 1.6F);
        }
        if (t == b.helvar - 30) {
            CineFx.tint(HELVAR, 0.18F);
            flat("minecraft:ambient.soul_sand_valley.mood", 0.9F, 0.6F);
            flat("minecraft:block.beacon.deactivate", 0.7F, 0.5F);
        }
        if (t >= b.helvar - 24 && t < b.helvar + 70 && (t - b.helvar + 24) % 20 == 0)
            at("minecraft:block.netherite_block.step", helvarAt(c, t), 1.0F, 0.6F);
        if (t == b.helvar) line("o_helvar", at, ORION, ORION_COLOR);
        if (t == b.souls) line("o_souls", at, ORION, ORION_COLOR);
        // the theft, knight by knight
        for (int i = 0; i < PaladinBeats.Wake.KNIGHTS; i++) {
            int when = taken(i);
            Vec3 k = PaladinActors.rank(c, i).add(0, 1.5, 0);
            if (t == when) {
                at("minecraft:entity.wither.shoot", k, 0.5F, 0.6F + 0.05F * i);
                at("minecraft:particle.soul_escape", k, 1.0F, 0.8F);
                CineFx.shake(at, 14, 0.25F, 5);
            }
            if (t == when + 10) at("minecraft:entity.blaze.shoot", k, 0.5F, 0.5F);
            if (t >= when && t < when + 14) for (int j = 0; j < 3; j++) soulEmbers(k, hand(c, t), rnd, SOUL, 0.9F);
            if (t >= when + 8 && t < when + 30 && t % 3 == 0) com.groid.cinematics.client.fx.Ember.drift(k.add((rnd.nextDouble() - 0.5) * 0.8, -0.6 + rnd.nextDouble(), (rnd.nextDouble() - 0.5) * 0.8),
                    new Vec3(0, 0.05, 0), "minecraft:flame", 20, 0.2F, EMBER, 0.8F);
        }
        if (t == b.burn) line("o_burn", at, ORION, ORION_COLOR);
        // the charge, and Helvar's hand
        if (t == b.charge) {
            flat(ATTACK2, 0.9F, 0.9F);
            at(ROLL, at, 0.8F, 1.0F);
        }
        if (t == b.charge + 26) flat(SWING, 1.0F, 0.8F);
        if (t == b.sealed) {
            Vec3 chest = orionAt(c, t).add(0, 1.5, 0);
            at("minecraft:block.anvil.land", chest, 0.7F, 0.9F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.7F);
            flat("minecraft:block.respawn_anchor.set_spawn", 0.8F, 0.6F);
            CineFx.flash(0x6FB7E0, 0.35F, 0.06F);
            CineFx.shake(at, 30, 0.9F, 14);
            for (int i = 0; i < 12; i++) dust(at, rnd);
        }
        if (t == b.sealed + 8) at("minecraft:entity.iron_golem.damage", at, 0.8F, 0.5F);
        if (t == b.verdict) helvarLine("p_gate", helvarAt(c, t), 0x6FB7E0);
        if (t == b.curse) {
            line("o_curse", at, ORION, ORION_COLOR);
            at("minecraft:block.chain.place", at, 0.8F, 0.5F);
        }
        if (t == b.curse + 40 || t == b.curse + 70) at("minecraft:block.chain.place", at, 0.6F, 0.45F);
        // back to the crypt: the same kneel, the dark of now
        if (t == b.back) {
            CineFx.flash(0xFFF3C4, 0.3F, 0.04F);
            CineFx.tint(0, 0F);
            flat("minecraft:block.beacon.deactivate", 0.6F, 0.6F);
        }
        // the lamps going, and the curse reading over each (the mod's own lines)
        if (t == b.slain - 6) {
            line("c_slain", at, CURSE, CURSE_COLOR);
            at("minecraft:block.fire.extinguish", lamp(c, 0), 0.9F, 0.6F);
        }
        if (t == b.soul - 6) {
            line("c_soul", at, CURSE, CURSE_COLOR);
            at("minecraft:block.fire.extinguish", lamp(c, 1), 0.9F, 0.55F);
        }
        if (t == b.seal - 4) at("minecraft:block.fire.extinguish", lamp(c, 2), 0.9F, 0.65F);
        if (t == b.slain - 6 || t == b.soul - 6 || t == b.seal - 4) {
            CineFx.shake(at, 18, 0.35F, 8);
            CineFx.flash(0x1B3A5C, 0.10F, 0.08F);
        }
        if (t == b.seal) {
            // the seal stamps itself on him, here and now
            at("minecraft:block.anvil.land", eye, 0.55F, 1.5F);
            at("minecraft:block.respawn_anchor.charge", eye, 0.9F, 0.7F);
            CineFx.shake(at, 26, 0.45F, 9);
        }
        if (t == b.plea) {
            line("o_plea", at, ORION, ORION_COLOR);
            CineFx.flash(0x6FB7E0, 0.08F, 0.08F);
        }
        if (t == b.rise) {
            flat(ATTACK3, 0.8F, 0.65F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.55F);
            CineFx.shake(at, 50, 0.8F, 14);
            CineFx.flash(0xF2D98C, 0.2F, 0.06F);
            for (int i = 0; i < 14; i++) dust(at, rnd);
        }
        if (t >= b.rise && t < b.rise + 200 && (t - b.rise) % 18 == 4) at("minecraft:item.armor.equip_netherite", at, 0.8F, 0.55F + rnd.nextFloat() * 0.3F);
        if (t >= b.rise - 10 && t < b.shadow) {
            // what is left of his soul gathering into the armour as he rises
            for (int i = 0; i < 2; i++) soulEmbers(at.add((rnd.nextDouble() - 0.5) * 7, 0.2 + rnd.nextDouble() * 3, (rnd.nextDouble() - 0.5) * 7), eye, rnd, GOLD, 0.8F);
        }
        if (t == b.shadow) {
            line("c_shadow", at, CURSE, CURSE_COLOR);
            flat(ATTACK, 1.0F, 0.45F);
            flat("minecraft:entity.wither.spawn", 0.35F, 1.3F);
            CineFx.shake(at, 70, 1.0F, 18);
            at("minecraft:block.fire.extinguish", lamp(c, 3), 1.2F, 0.5F);
            CineFx.flash(0x1B3A5C, 0.16F, 0.05F);
        }
        if (t >= b.shadow && t < b.title && t % 4 == 0) for (int i = 0; i < 2; i++) soulEmbers(at.add(0, 1.5, 0), at.add((rnd.nextDouble() - 0.5) * 9, 3, (rnd.nextDouble() - 0.5) * 9), rnd, HELVAR, 0.7F);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.title"),
                    Component.translatable("cine.groidcinematics.paladin.epithet"), 0xF2D98C, 0x4E9E8F, 16, 60, 30, 4.2F));
            flat("minecraft:block.bell.resonate", 0.6F, 0.55F);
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
            for (int i = 0; i < 4; i++) {
                Vec3 base = lamp(c, i);
                PaladinFx.lamp(ps, buffers, cam, base, 1F, 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F), 0.34F);
                Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, base, 0.42, 0.14, 0.12, 8, col(0x2A2F38, 0.55F), col(0x14171D, 0.5F), 1, 1, 0, 0);
            }
            hall(ps, buffers, cam, at, time, 1F, VERDIGRIS);
            return;
        }
        float mem = memory(time);
        float cold = cold(time);
        if (mem > 0.01F) renderMemory(c, ps, buffers, cam, partial, time, mem, cold);
        // the crypt's lamps: blazing in the memory, guttering out one by one after it, an ink stroke drawn over each as it dies
        for (int i = 0; i < 4; i++) {
            Vec3 base = lamp(c, i);
            float lit = Math.max(lampLit(i, time), mem);
            float flick = 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F) * Mth.sin(time * 0.37F + i);
            PaladinFx.lamp(ps, buffers, cam, base, lit, flick, 0.34F + 0.12F * mem * (1F - cold));
            Draw.tube(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, base, 0.42, 0.14, 0.12, 8, col(0x2A2F38, 0.55F), col(0x14171D, 0.5F), 1, 1, 0, 0);
            int dies = lampDies(i);
            if (time >= dies - 4 && time <= dies + 34) {
                float head = ramp(time, dies - 2, dies + 16);
                stroke(ps, buffers, cam, base.add(0, 1.1, 0), at.add(0, 1.5, 0), 0.09F, head, 0.8F * (1F - ramp(time, dies + 16, dies + 34)));
            }
        }
        // now: the seal on his breastplate, the curse's ground under him, the rise and the shadow
        floorSeal(ps, buffers, cam, at, time, smooth(ramp(time, b.seal, b.seal + 60)) * (1F - 0.6F * ramp(time, b.title, b.title + 50)),
                1F + 0.8F * ramp(time, b.shadow, b.shadow + 10), HELVAR);
        shockwave(ps, buffers, cam, at, time, b.rise, 40, 13, GOLD);
        shockwave(ps, buffers, cam, at, time, b.shadow, 50, 18, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.shadow + 14, 50, 22, DEEP);
        pillar(ps, buffers, cam, at, 14F, 1.1, smooth(ramp(time, b.rise, b.rise + 24)), 1F - ramp(time, b.rise + 30, b.rise + 80), GOLD);
        if (time >= b.seal && time < b.shadow + 70) {
            float open = smooth(ramp(time, b.seal, b.seal + 40));
            float burn = 1F + 0.7F * (ramp(time, b.plea, b.plea + 12) * (1F - ramp(time, b.plea + 12, b.plea + 34)));
            burn *= 1F - 0.8F * ramp(time, b.title - 20, b.title + 20);
            sigil(ps, buffers, cam, at.add(0, 1.35, 0).add(c.front.scale(0.45)), 0.75, time * 1.7F, open, burn);
        }
        if (time >= b.shadow && time < b.title + 40) {
            float k = ramp(time, b.shadow, b.shadow + 40);
            Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, at.add(0, 0.05, 0), 0.3, 14 * k, 48,
                    col(HELVAR, 0.10F * k * (1F - ramp(time, b.title, b.title + 40))), col(DEEP, 0.06F));
        }
        hall(ps, buffers, cam, at, time, (1F - 0.5F * ramp(time, b.shadow, b.shadow + 40)) * (1F - mem),
                time >= b.shadow ? HELVAR : VERDIGRIS);
    }

    /** The kingdom as it was: its knights, their warden, Helvar, the theft, the charge, the seal. */
    private void renderMemory(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam,
                              float partial, float time, float mem, float cold) {
        var glow = buffers.getBuffer(CineRenderTypes.glow());
        // the kingdom's hall: a ring of tall gold light where its pillars stood, going cold when he comes
        int hallRgb = cold > 0.5F ? HELVAR : MEMORY;
        hall(ps, buffers, cam, at, time, mem * (1.2F - 0.5F * cold), hallRgb);
        Draw.ring(glow, ps, cam, at.add(0, 0.05, 0), 0.4, 9 * mem, 48, col(MEMORY, 0.09F * mem * (1F - cold)), col(DEEP, 0.04F * mem));
        // the knights
        for (int i = 0; i < PaladinBeats.Wake.KNIGHTS; i++) {
            int when = taken(i);
            float up = smooth(ramp(time, b.memory + i * 4, b.memory + 24 + i * 4));
            float gold = 1F - ramp(time, when + 4, when + 14);
            float charred = ramp(time, when + 6, when + 18);
            // the jolt as it is torn out: thrown forward, then standing again
            float jolt = ramp(time, when, when + 4) * (1F - ramp(time, when + 6, when + 20));
            Vec3 p = PaladinActors.rank(c, i);
            // the burned ones turn on their warden
            float turn = smooth(ramp(time, when + 14, when + 30));
            float faceOrion = (float) Math.toDegrees(Math.atan2(-(at.x - p.x), at.z - p.z));
            float face = Mth.rotLerp(turn, c.yaw, faceOrion);
            PaladinActors.knight("pk" + i, p.add(0, -1.4 * (1 - up), 0), face, gold, charred, mem * up, -22F * jolt, ps, buffers, cam, partial);
            // the soul torn out, a ribbon of light from the chest to Helvar's hand
            if (time >= when && time < when + 16) {
                float k = ramp(time, when, when + 10);
                float a = 1F - ramp(time, when + 8, when + 16);
                Vec3 from = p.add(0, 1.5, 0);
                Draw.strip(glow, ps, cam, from, from.lerp(hand(c, time), k), 0.12F, col(SOUL, 0.7F * a * mem), col(HELVAR, 0.5F * a * mem));
                Draw.billboard(glow, ps, cam, from.lerp(hand(c, time), k), 0.5F, i, col(SOUL, 0.8F * a * mem));
            }
        }
        // their warden: his own body in his true skin
        float orionAlpha = mem * smooth(ramp(time, b.memory, b.memory + 20)) * (1F - ramp(time, b.back - 4, b.back + 14));
        int tint = col(lerpCol(0xFFF3D8, 0xD8E8F4, cold), 0.95F * orionAlpha);
        PaladinActors.orion("paladin_memory", orionAt(c, time), c.yaw, tint, m -> poseMemory(m, c.time(partial)), ps, buffers, cam, partial);
        // Helvar
        float hAlpha = smooth(ramp(time, b.helvar - 24, b.helvar + 10)) * mem;
        Vec3 h = helvarAt(c, time);
        boolean drawn = PaladinActors.helvar(h, c.yaw + 180F, hAlpha, ps, buffers, cam, partial);
        if (!drawn && hAlpha > 0.01F) {
            // no Block Factory body to wear: a column of his cold light where he stands
            pillar(ps, buffers, cam, h, 3.2F, 0.5, 1F, 0.8F * hAlpha, HELVAR);
        }
        // his hand, a cold star while he takes them
        float handK = ramp(time, b.theft - 10, b.theft) * (1F - ramp(time, b.charge - 10, b.charge + 10));
        if (handK > 0.01F) {
            flame(ps, buffers, cam, hand(c, time), 0.45F + 0.1F * Mth.sin(time * 0.8F), HELVAR, 0.8F * handK * mem, 11);
        }
        // the seal Helvar stamps on him: thrown from the hand into the warden's chest, and burning there
        if (time >= b.sealed - 6 && time < b.back + 10) {
            float fly = ramp(time, b.sealed - 6, b.sealed);
            Vec3 chest = orionAt(c, time).add(0, 1.4, 0).add(c.front.scale(0.45));
            Vec3 pos = hand(c, time).lerp(chest, fly);
            float open = smooth(ramp(time, b.sealed, b.sealed + 16));
            float burn = (1F - ramp(time, b.back - 10, b.back + 10)) * (1.3F - 0.3F * ramp(time, b.sealed, b.sealed + 30));
            sigil(ps, buffers, cam, pos, 0.4 + 0.45 * open, time * 2.4F, Math.max(fly, open), burn * mem);
            shockwave(ps, buffers, cam, orionAt(c, time), time, b.sealed, 40, 12, HELVAR);
            // the chains of it: ink strokes drawn round him from the floor
            if (time < b.curse + 60) for (int i = 0; i < 5; i++) {
                double a = Math.toRadians(i * 72 + time * 0.6);
                Vec3 rim = orionAt(c, time).add(Math.cos(a) * 2.6, 0.1, Math.sin(a) * 2.6);
                stroke(ps, buffers, cam, rim, chest, 0.07F, ramp(time, b.sealed + i * 3, b.sealed + 14 + i * 3), 0.7F * mem);
            }
        }
    }

    private static int lerpCol(int a, int b, float k) {
        return com.groid.cinematics.client.CineHud.lerpColor(a, b, Mth.clamp(k, 0F, 1F));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        if (!full) return null;
        float time = c.time(partial);
        float mem = memory(time);
        if (mem > 0.01F) {
            // the memory: a close warm dark, the stone of now gone out of it; cold when he comes
            float cold = cold(time);
            float far = Mth.lerp(mem, 30, 15);
            return new Fog(mem, far, Mth.lerp(cold, 0.07F, 0.02F), Mth.lerp(cold, 0.05F, 0.04F), Mth.lerp(cold, 0.025F, 0.08F));
        }
        float k = 0.18F + 0.82F * ramp(time, b.shadow - 20, b.shadow + 40);
        return PaladinFx.fog(k, Mth.lerp(k, 34, 15));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.tint(0, 0F);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
