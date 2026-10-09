package com.groid.cinematics.cataclysm.ignis.client;

import com.groid.cinematics.cataclysm.CataFx;
import com.github.L_Ender.cataclysm.blockentities.AltarOfFire_Block_Entity;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.cataclysm.ignis.IgnisDirector;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.move;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.ramp;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.rot;

/**
 * The Rekindling: Burning Ashes on the Altar of Fire, ten thousand years after the Burning Quarrel. Ignis, the king of the
 * Nether, comes home to find his jailer dead and his throne held by the one who killed him. Every effect is Cataclysm's own
 * (its Flame Strikes, Flame Jets, rings, roars and after-images: {@link com.groid.cinematics.cataclysm.CataFx}) or the game's particles; nothing is drawn
 * by hand but the pillar at the ignition and the shockwave on the floor.
 * <pre>
 *  offer   low by the altar, pushing in: the ashes flare
 *  dark    a crane up over the arena as every fire in it gutters out; only Helvar's blue candles burn
 *  ashes   over your shoulder, in the dark: "Who stirs the ashes... of a king?"
 *  helvar  low among the candles as they go out one by one: "The traitor's candles are cold. Helvar is dead... and it was
 *          you who killed him." (the camera turns to you)
 *  veins   fire races in down the four roads, jet after jet: "Ten thousand years, I waited in the dark..."
 *  vortex  the arena winds in on the altar: rings of fire closing, the sigil burning into the floor
 *  ignite  a white flash, the pillar of fire to the sky
 *  forged  inside the pillar: Ignis, slumped, white-hot, cooling
 *  eyes    his visor, close: his eyes light
 *  rise    he straightens and lifts his sword to the sky
 *  king    "I am Ignis! King of the Nether!": a roar through the arena, a ring of fire strikes
 *  domain  pulled right back: pillars of fire stand up round the whole horizon: "Every ember. Every ash..."
 *  reclaim low and close, the halo of fire behind his head, ghosts of him wheeling: "...take back my crown."
 *  you     over your shoulder, the sword levelled; a sigil burns under your feet: "You stand between a king and his throne."
 *  point   low, looking up at him: "Draw your blade, challenger! Let the Nether witness my return!"
 *  burn    "Kneel... or burn!" and the shield slammed into the floor, the shockwave across the arena
 *  title   IGNIS, The Undying Flame; his theme
 * </pre>
 */
public final class IgnisIntroScript implements CineScript, IgnisStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.ignis.name");
    static final int NAME_COLOR = 0xFF9A3C;
    private static final double RING = 12.5;
    private static final int CANDLES = 12, HORIZON = 18;
    private static final int FIRE = 0xFF8A2A, GOLD = 0xFFC060, HOT = 0xFFE9B0;

    private final IgnisBeats.Intro b = new IgnisBeats.Intro();
    @Nullable private List<IgnisFx.Vein> veins;
    @Nullable private Vec3[] horizon, candles;

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        if (t < b.dark) {
            // the offering: low beside the altar, pushing in on the ashes
            double k = t / (double) b.dark;
            return new Shot(c.at(3.6 - 1.0 * k, 1.4, 0.6), a.add(0, 1.05, 0), 46 - 4 * (float) k, t <= 0);
        }
        if (t < b.ignite) {
            // one long move: craning up and away from the altar as the fires die, then circling it slowly, closing in and
            // rising as the arena winds in on it
            double u = (t - b.dark) / (double) (b.ignite - b.dark);
            double out = smooth((t - b.dark) / 80.0);
            double tight = smooth((t - b.vortex + 20) / (double) (b.ignite - b.vortex + 20));
            double r = Mth.lerp(out, 2.6, 15) * (1 - 0.5 * tight);
            double h = Mth.lerp(out, 1.4, 5.5) - 2.0 * tight + 3.5 * tight * tight;
            double ang = Math.toRadians(-30 + 200 * u);
            Vec3 eye = a.add(c.front.yRot((float) ang).scale(r)).add(0, h, 0);
            return new Shot(eye, a.add(0, 1.2 + 2.2 * tight, 0), (float) Mth.lerp(out, 46, 62) - 8 * (float) tight, 0, false).asFree();
        }
        if (t < b.forged) {
            // the pillar goes up: wide and low
            return new Shot(c.at(19, 3.5, 1.2), a.add(0, 9, 0), 76, near(t, b.ignite)).asFree();
        }
        Vec3 heart = ignis != null ? IgnisStage.heartOr(ignis) : a.add(0, 3.5, 0);
        Vec3 head = ignis != null ? IgnisStage.headOr(ignis) : a.add(0, 4.5, 0);
        Vec3 f = IgnisFx.facing(ignis, c);
        if (t < b.eyes) {
            // in the pillar: low, looking up at him, pushing in
            double k = smooth((t - b.forged) / (double) (b.eyes - b.forged));
            return new Shot(c.at(7.5 - 2.5 * k, 2.6 - 0.8 * k, 0.7), heart.add(0, 0.3, 0), 52 - 6 * (float) k, near(t, b.forged));
        }
        if (t < b.rise) {
            // his visor, close: his eyes light
            double k = (t - b.eyes) / (double) (b.rise - b.eyes);
            return new Shot(head.add(f.scale(3.0 - 0.6 * k)).add(0, -0.15, 0), head, 34 - 4 * (float) k, near(t, b.eyes));
        }
        if (t < b.king) {
            // he rises and lifts his sword: from low at his side, the camera tilting up after the blade
            double k = smooth((t - b.rise) / (double) (b.king - b.rise));
            Vec3 look = heart.lerp(ignis != null ? IgnisStage.tipOr(ignis) : head, 0.45 * ramp(t, b.rise + 20, b.raise));
            return new Shot(c.at(8.5 - 1.5 * k, -4.5, 0.9), look, 62, near(t, b.rise));
        }
        if (t < b.burn) {
            // one slow orbit round him, from his left to in front of him: "I am Ignis" low and close; pulled right back and
            // up as the horizon rises ("Every ember..."); pushed in through his halo to meet his eyes ("...my crown",
            // "...between a king and his throne"); and held low, looking up at the king, for his challenge
            // aimed at where he stands, not at his bones (which move with every pose and shake the camera)
            Vec3 base = ignis != null ? ignis.position() : a.add(0, 1, 0);
            double bh = ignis != null ? ignis.getBbHeight() : 5.5;
            Vec3 cHeart = base.add(0, bh * 0.6, 0), cHead = base.add(0, bh * 0.85, 0);
            double ang = Math.toRadians(-90 + 90 * smooth((t - b.king) / (double) (b.you - b.king)) + 14 * Math.max(0, (t - b.you) / (double) (b.burn - b.you)));
            double back = smooth((t - b.domain) / 40.0);
            double push = smooth((t - b.reclaim) / 56.0);
            double r = Mth.lerp(back, 13, 28) * (1 - push) + Mth.lerp(push, 28, 9) * push;
            if (t > b.you) r = Mth.lerp(smooth((t - b.you) / (double) (b.burn - b.you)), 9, 12.5);
            double h = Mth.lerp(back, 0.2, 13) * (1 - push) + Mth.lerp(push, 13, -3.6) * push;
            if (t > b.you) h = -3.6;
            Vec3 eye = cHeart.add(f.yRot((float) ang).scale(r)).add(0, h, 0);
            Vec3 look = cHead.add(0, 1.0, 0).lerp(a.add(0, 8, 0), back * (1 - push)).lerp(cHead.add(0, 0.6, 0), push);
            float fov = (float) (Mth.lerp(back, 58, 80) * (1 - push) + 48 * push);
            return new Shot(eye, look, fov, 0, near(t, b.king)).asFree();
        }
        if (t < b.slam - 3) {
            // "Kneel before your king... or burn.": close on his face, low, creeping in, his eyes burning down at you
            double k = (t - b.burn) / (double) Math.max(1, b.slam - 3 - b.burn);
            Vec3 sb = ignis != null ? ignis.position().add(0, ignis.getBbHeight() * 0.85, 0) : head;
            Vec3 eye = sb.add(f.yRot((float) Math.toRadians(8 - 14 * k)).scale(9.5 - 5.5 * k)).add(0, -2.4 + 1.2 * k, 0);
            return new Shot(eye, sb.add(0, 0.3, 0), 44 - 12 * (float) k, 0, near(t, b.burn)).asFree();
        }
        if (t < b.title) {
            // the shield comes down: wide, from the side, the whole ring of fire going up round him
            double k = (t - b.slam + 3) / (double) (b.title - b.slam + 3);
            return new Shot(c.at(6 - 1 * k, -13 + 1.5 * k, 2.4), a.add(0, 2.6, 0), 66, near(t, b.slam - 3)).asFree();
        }
        // his name: a slow push on him, a little below his eyes
        double k = smooth((t - b.title) / (double) (b.end - b.title));
        return new Shot(c.at(11 - 2.5 * k, 0.8, 1.8), head.add(0, -0.7, 0), 54 - 4 * (float) k, near(t, b.title));
    }

    /** Road i's direction (0 = towards the summoner, then round). */
    private Vec3 veinDir(SceneCtx c, int i) {
        if (veins == null) veins = IgnisFx.veins(c);
        return veins.get(i).dir();
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return (t >= b.dark && t < b.vortex) || (t >= b.domain && t < b.reclaim);
    }

    // ------------------------------------------------------------------ his body

    @Override
    public void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time) {
        // slumped in the pillar like an empty suit of armour, until his eyes light
        float dormant = 1F - ramp(time, b.eyes + 14, b.rise + 22);
        float lift = ramp(time, b.eyes + 6, b.eyes + 26) * dormant;
        move(m, "root", dormant, 0, 8, 0);
        rot(m, "root", dormant, 12, 0, 0);
        rot(m, "upperbody", dormant, 32, 0, 0);
        rot(m, "head", dormant, 38, 0, 6);
        rot(m, "head", lift, -22, 0, 0);
        rot(m, "right_arm_joint", dormant, -30, 0, 8);
        rot(m, "right_hand", dormant, 10, 0, 0);
        rot(m, "sword", dormant, 60, 0, 0);
        rot(m, "left_arm_joint", dormant, -30, 0, -8);
        rot(m, "left_hand", dormant, 10, 0, 0);
        // the sword to the sky, held there through the king's return
        float up = 1F - ramp(time, b.you - 6, b.you + 8);
        float raise = ramp(time, b.rise + 16, b.raise + 4) * up;
        rot(m, "right_arm_joint", raise, -165, 0, 10);
        rot(m, "right_hand", raise, -10, 0, 0);
        rot(m, "sword", raise, 75, 0, 0);
        rot(m, "upperbody", raise, -10, 0, 0);
        rot(m, "head", raise, -22, 0, 0);
        rot(m, "left_arm_joint", raise, -20, 0, -25);
        // the king: head back, chest out, the shield hand lifted to the sky
        float king = ramp(time, b.king + 6, b.king + 30) * up;
        float crown = ramp(time, b.reclaim - 6, b.reclaim + 14) * up;
        rot(m, "upperbody", king, -1, -8, 0);
        rot(m, "head", king, 6, 0, 0);
        rot(m, "left_arm_joint", king, -35, 0, -18);
        rot(m, "upperbody", crown, -10, 0, 0);
        rot(m, "head", crown, -12, 0, 0);
        rot(m, "left_arm_joint", crown, -80, 0, -30);
        rot(m, "right_arm_joint", crown, -8, 0, 0);
        move(m, "root", crown, 0, -4, 0);
        // levelled at you (and held there for his challenge)
        float point = ramp(time, b.you - 8, b.you + 8) * (1F - ramp(time, b.slam - 6, b.slam - 2));
        // his last words: a slow stoop towards you, eyes down, the shield rising
        float stoop = ramp(time, b.burn - 12, b.slam - 4) * (1F - ramp(time, b.slam - 4, b.slam));
        rot(m, "upperbody", stoop, 16, 0, 0);
        rot(m, "head", stoop, 22, 0, 0);
        rot(m, "root", stoop, 5, 0, 0);
        rot(m, "right_arm_joint", point, -80, 0, 5);
        rot(m, "sword", point, 80, 0, 0);
        rot(m, "upperbody", point, 5, -15, 0);
        rot(m, "head", point, 4, 0, 0);
        rot(m, "left_arm_joint", point, -10, 0, -15);
        // the shield up, then slammed into the floor
        float windup = ramp(time, b.burn - 4, b.slam - 3) * (1F - ramp(time, b.slam - 3, b.slam));
        rot(m, "left_arm_joint", windup, -110, 0, -10);
        rot(m, "upperbody", windup, -14, 10, 0);
        rot(m, "head", windup, -6, 0, 0);
        float impact = ramp(time, b.slam - 3, b.slam) * (1F - ramp(time, b.slam + 8, b.slam + 30));
        rot(m, "left_arm_joint", impact, -35, 0, 0);
        rot(m, "upperbody", impact, 30, 12, 0);
        move(m, "root", impact, 0, 5, 0);
        rot(m, "root", impact, 8, 0, 0);
        rot(m, "head", impact, 18, 0, 0);
    }

    @Override
    public IgnisStage.Look look(SceneCtx c, Ignis_Entity e, float time) {
        float white = 1F - ramp(time, b.forged + 12, b.eyes + 16);
        // his eyes light with a flare, settle, and burn brighter while he speaks
        float eyes = ramp(time, b.eyes + 8, b.eyes + 11) * (1.0F - 0.45F * ramp(time, b.eyes + 12, b.eyes + 30));
        eyes += 0.5F * speaking(time);
        float heart = (1F - ramp(time, b.eyes, b.rise + 10)) * (0.55F + 0.15F * Mth.sin(time * 0.7F)) * ramp(time, b.forged - 4, b.forged + 6);
        // his heart a furnace once the realm answers
        heart += (0.8F + 0.2F * Mth.sin(time * 0.9F)) * ramp(time, b.domain, b.reclaim) * (1F - ramp(time, b.you, b.you + 20));
        return new IgnisStage.Look(white, 1, 0, Math.min(1.2F, eyes), 0xFFC66A, heart, 0xFFD27A, 0);
    }

    private float speaking(float time) {
        float v = 0;
        for (Object[] l : new Object[][]{{"intro_king", b.king}, {"intro_domain", b.domain}, {"intro_reclaim", b.reclaim}, {"intro_you", b.you},
                {"intro_rise", b.point}, {"intro_burn", b.burn}}) {
            v = Math.max(v, VoiceBank.level(IgnisBeats.BANK, (String) l[0], time - (int) l[1]));
        }
        return v;
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        if (veins == null) veins = IgnisFx.veins(c);
        Vec3 head = ignis != null ? IgnisStage.headOr(ignis) : a.add(0, 4.5, 0);
        Vec3 heart = ignis != null ? IgnisStage.heartOr(ignis) : a.add(0, 3.5, 0);
        // the altar's own countdown, held to the same beat as on the server
        if (t <= b.ignite && mc.level.getBlockEntity(BlockPos.containing(a)) instanceof AltarOfFire_Block_Entity alt && alt.summoningthis) {
            alt.summoningticks = Math.min(alt.summoningticks, IgnisDirector.holdAltar(b, t));
        }
        offering(c, t, rnd);
        candles(c, t, rnd);
        roads(c, t, rnd);
        vortex(c, t, rnd);
        ignition(c, t, rnd, ignis, heart, head);
        returning(c, t, rnd, ignis, heart, head);
        lines(c, t, ignis, head);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.ignis.title"),
                    Component.translatable("cine.groidcinematics.ignis.epithet"), 0xFFE08A, 0xFF4A10, 14, 58, 24));
            CataFx.flat("minecraft:entity.wither.spawn", 0.55F, 0.75F);
            CataFx.flat("minecraft:block.bell.resonate", 0.8F, 0.5F);
        }
        CineFx.vignette(t >= b.dark && t < b.ignite ? 0.6F : t < b.dark ? 0.4F : t < b.title ? 0.3F : 0);
        // something coming: a low rumble under everything that swells towards the ignition, a wind in the ash, a far heartbeat
        if (t < b.ignite) {
            float swell = 0.5F + 0.5F * ramp(t, 0, b.ignite);
            if (t % 40 == 0) CataFx.flat("minecraft:entity.ender_dragon.growl", 0.35F * swell, 0.5F);
            if (t % 60 == 10) CataFx.flat("minecraft:ambient.basalt_deltas.loop", 0.6F * swell, 0.5F);
            if (t % 50 == 20) CataFx.flat("minecraft:ambient.soul_sand_valley.mood", 0.7F, 0.6F);
            if (t % 70 == 35) CataFx.flat("minecraft:entity.warden.heartbeat", 0.9F * swell, 0.6F);
            if (t % 100 == 55) CataFx.flat("minecraft:block.lava.ambient", 0.8F, 0.5F);
        }
        // the world ashen from the first tick: grey flakes sifting down over the arena until the pillar
        if (t < b.ignite) {
            for (int i = 0; i < 2; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 18;
                CataFx.particle(net.minecraft.core.particles.ParticleTypes.ASH, a.add(Math.cos(ang) * r, 1 + rnd.nextDouble() * 7, Math.sin(ang) * r),
                        new Vec3((rnd.nextDouble() - 0.5) * 0.02, -0.02, (rnd.nextDouble() - 0.5) * 0.02));
            }
        }
        // embers on the air from the moment the roads are lit
        if (t > b.veins && t % 3 == 0) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 3 + rnd.nextDouble() * 20;
            Ember.drift(a.add(Math.cos(ang) * r, 0.5 + rnd.nextDouble() * 3, Math.sin(ang) * r), new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0),
                    "minecraft:flame", 60, 0.07F, 0xFFFFFF, 0.8F);
        }
    }

    private void lines(SceneCtx c, int t, @Nullable Ignis_Entity ignis, Vec3 head) {
        Vec3 a = c.anchor;
        Vec3 voice = ignis != null ? head : a.add(0, 3, 0);
        if (t == b.ashes) CineSound.line(IgnisBeats.BANK, "intro_ashes", a.add(0, 3, 0), NAME, NAME_COLOR);
        if (t == b.helvar) CineSound.line(IgnisBeats.BANK, "intro_helvar", a.add(0, 3, 0), NAME, NAME_COLOR);
        if (t == b.veins + 6) CineSound.line(IgnisBeats.BANK, "intro_dark", a.add(0, 3, 0), NAME, NAME_COLOR);
        if (t == b.king) CineSound.line(IgnisBeats.BANK, "intro_king", voice, NAME, NAME_COLOR);
        if (t == b.domain) CineSound.line(IgnisBeats.BANK, "intro_domain", voice, NAME, NAME_COLOR);
        if (t == b.reclaim) CineSound.line(IgnisBeats.BANK, "intro_reclaim", voice, NAME, NAME_COLOR);
        if (t == b.you) CineSound.line(IgnisBeats.BANK, "intro_you", voice, NAME, NAME_COLOR);
        if (t == b.point) CineSound.line(IgnisBeats.BANK, "intro_rise", voice, NAME, NAME_COLOR);
        if (t == b.burn) CineSound.line(IgnisBeats.BANK, "intro_burn", voice, NAME, NAME_COLOR);
    }

    /** The ashes laid, the fires dying. */
    private void offering(SceneCtx c, int t, RandomSource rnd) {
        Vec3 a = c.anchor;
        if (t == 0) {
            CataFx.at("minecraft:item.firecharge.use", a, 2, 0.7F);
            CataFx.at("minecraft:block.respawn_anchor.charge", a, 2, 0.6F);
            IgnisFx.burst(a.add(0, 1.1, 0), 14, 0.12F, 0.12F, rnd, false);
        }
        if (t < b.dark && t % 3 == 0) {
            Ember.drift(a.add(rnd.nextFloat() - 0.5, 1.1, rnd.nextFloat() - 0.5), new Vec3(0, 0.04 + rnd.nextFloat() * 0.05, 0), "minecraft:flame", 30, 0.18F, 0xFFFFFF, 1);
        }
        if (t == b.dark) {
            CataFx.flat("minecraft:block.fire.extinguish", 1.6F, 0.55F);
            CataFx.flat("minecraft:block.beacon.deactivate", 1.4F, 0.5F);
        }
        if (t == b.dark + 6) CataFx.flat("minecraft:block.fire.extinguish", 1.2F, 0.75F);
        if (t >= b.dark + 12 && t < b.veins && (t - b.dark - 12) % 22 == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.3F, 0.75F);
    }

    /** Helvar's twelve blue candles: burning alone in the dark, put out one by one as the king learns his jailer is dead. */
    private void candles(SceneCtx c, int t, RandomSource rnd) {
        if (candles == null) {
            candles = new Vec3[CANDLES];
            for (int i = 0; i < CANDLES; i++) candles[i] = floorPoint(c, Math.PI * 2 * i / CANDLES, RING).add(0, 0.9, 0);
        }
        int span = Math.max(24, (b.veins - b.helvar) * 2 / 3);
        for (int i = 0; i < CANDLES; i++) {
            int out = b.helvar + 4 + i * span / CANDLES;
            if (t >= out + 30) continue;
            if (t < out) {
                if (t % 2 == 0) Ember.drift(candles[i], new Vec3(0, 0.02, 0), "minecraft:soul_fire_flame", 12, 0.28F, 0xFFFFFF, 0.9F);
            } else if (t == out) {
                CataFx.at("minecraft:block.candle.extinguish", candles[i], 4F, 0.7F);
                for (int k = 0; k < 4; k++) {
                    Ember.drift(candles[i], new Vec3((rnd.nextFloat() - 0.5) * 0.04, 0.06, (rnd.nextFloat() - 0.5) * 0.04), "minecraft:big_smoke_" + rnd.nextInt(12), 40, 0.5F, 0x303840, 0.6F);
                }
            }
        }
        if (t == b.helvar + 4 + span) CataFx.flat("minecraft:block.beacon.deactivate", 1.0F, 0.4F);
    }

    /** Fire down the four roads: a Flame Jet every other step of each, from its gate in to the altar. */
    private void roads(SceneCtx c, int t, RandomSource rnd) {
        if (t < b.veins || t > b.veins + 100) return;
        for (int i = 0; i < 4; i++) {
            List<Vec3> pts = veins.get(i).points();
            int j = (t - b.veins - i * 7) / 2;
            if ((t - b.veins - i * 7) % 2 != 0 || j < 0 || j >= pts.size()) continue;
            Vec3 p = pts.get(j);
            if (p == null) continue;
            if (j % 2 == 0) CataFx.strike(p, 2.0F, 36, 4, 0, false);
            if (j == 0) {
                IgnisFx.burst(p, 40, 0.35F, 0.35F, rnd, false);
                CataFx.at("minecraft:item.firecharge.use", p, 6, 0.6F);
            }
            if (j % 3 == 0) {
                CataFx.at("cataclysm:flame_burst", p, 4, 0.7F + rnd.nextFloat() * 0.3F);
                CineFx.shake(c.anchor, 40, 0.12F, 6);
            }
        }
        if (t == b.veins + 70) {
            CataFx.flat("cataclysm:ignis_earthquake", 1.0F, 0.8F);
            CineFx.shake(c.anchor, 30, 0.35F, 30);
        }
    }

    /** The arena winds in on the altar. */
    private void vortex(SceneCtx c, int t, RandomSource rnd) {
        Vec3 a = c.anchor;
        if (t < b.vortex || t >= b.ignite) return;
        float k = (t - b.vortex) / (float) (b.ignite - b.vortex);
        if (t == b.vortex) {
            CataFx.at("minecraft:block.portal.trigger", a.add(0, 2, 0), 3, 0.55F);
            CataFx.strike(a, 9F, b.ignite - b.vortex + 12, 30, 0, false);
        }
        if ((t - b.vortex) % 16 == 0) CataFx.at("minecraft:entity.blaze.ambient", a.add(0, 2, 0), 3, 0.5F + 0.3F * k);
        if ((t - b.vortex) % 12 == 0) {
            // rings of fire closing on the altar
            CataFx.ring(a.add(0, 0.2, 0), 0, 90, 26F, 34, FIRE, 0.95F, false, 2);
            CineFx.shake(a, 50, 0.1F + 0.25F * k, 8);
        }
        int n = 2 + (int) (k * 4);
        for (int i = 0; i < n; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 9 + rnd.nextDouble() * 9;
            Vec3 p = a.add(Math.cos(ang) * r, 0.3 + rnd.nextDouble() * 2.5, Math.sin(ang) * r);
            Ember.spiral(p, a.add(0, 0.6, 0), 1.2 + rnd.nextDouble(), 2 + rnd.nextDouble() * 5,
                    rnd.nextFloat() < 0.2F ? "minecraft:lava" : "minecraft:flame", 34 + rnd.nextInt(18), 0.1F + rnd.nextFloat() * 0.12F, 0xFFFFFF, 0.9F);
        }
    }

    /** The pillar, and Ignis in it: slumped, white-hot, his eyes lighting. */
    private void ignition(SceneCtx c, int t, RandomSource rnd, @Nullable Ignis_Entity ignis, Vec3 heart, Vec3 head) {
        Vec3 a = c.anchor;
        if (t == b.ignite) {
            CineFx.flash(0xFFE6B8, 1.0F, 0.055F);
            CineFx.shake(a, 45, 1.3F, 34);
            CataFx.flat("minecraft:entity.generic.explode", 1.6F, 0.6F);
            CataFx.flat("cataclysm:flame_burst", 1.6F, 0.8F);
            CataFx.flat("minecraft:entity.lightning_bolt.thunder", 1.0F, 0.6F);
            IgnisFx.burst(a.add(0, 1, 0), 90, 0.9F, 0.8F, rnd, false);
            for (int i = 0; i < 8; i++) CataFx.jet(a.add(Math.cos(i * Math.PI / 4) * 4.5, 0, Math.sin(i * Math.PI / 4) * 4.5), 0, i % 2);
        }
        if (t > b.ignite && t < b.eyes + 24 && (t - b.ignite) % 9 == 0) {
            CataFx.at("minecraft:block.fire.ambient", a.add(0, 3, 0), 4, 0.5F);
            CataFx.at("minecraft:entity.blaze.burn", a.add(0, 3, 0), 3, 0.5F);
        }
        if (t > b.ignite && t < b.eyes + 20) {
            // sparks shot up the pillar
            for (int i = 0; i < 3; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Ember.drift(a.add(Math.cos(ang) * 2.2, 0.5, Math.sin(ang) * 2.2), new Vec3(0, 0.6 + rnd.nextDouble() * 0.5, 0), "minecraft:flame", 40, 0.16F, 0xFFFFFF, 1);
            }
        }
        if (t > b.forged && t < b.rise + 30 && t % 7 == 0) CineFx.shake(a, 40, 0.1F + 0.2F * ramp(t, b.forged, b.eyes + 14), 6);
        if (t == b.eyes + 8) {
            CataFx.flat("minecraft:block.beacon.power_select", 1.2F, 0.7F);
            CataFx.flat("minecraft:entity.blaze.shoot", 1.2F, 0.5F);
            CineFx.flash(0xFFB050, 0.25F, 0.08F);
        }
        if (t == b.eyes + 22) {
            CataFx.at("minecraft:block.fire.extinguish", a.add(0, 3, 0), 3, 0.6F);
            for (int i = 0; i < 40; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 3;
                Ember.drift(a.add(Math.cos(ang) * r, 2 + rnd.nextDouble() * 10, Math.sin(ang) * r), new Vec3(0, -0.05, 0), "minecraft:flame", 30, 0.15F, 0xFFFFFF, 1);
            }
        }
        if (t == b.rise + 4 && ignis != null) {
            CataFx.at("cataclysm:ignis_ambient", head, 3, 0.8F);
            CataFx.at("minecraft:item.armor.equip_netherite", heart, 3, 0.5F);
        }
        if (t == b.raise && ignis != null) {
            CataFx.at("minecraft:item.firecharge.use", IgnisStage.tipOr(ignis), 3, 0.6F);
            CataFx.at("minecraft:entity.blaze.shoot", IgnisStage.tipOr(ignis), 3, 0.6F);
            CataFx.flat("cataclysm:flame_burst", 1.2F, 0.6F);
        }
        if (t >= b.raise - 6 && t < b.you + 4 && ignis != null && IgnisStage.swordHilt != null) {
            // fire running up the blade
            Vec3 hilt = IgnisStage.swordHilt, tip = IgnisStage.tipOr(ignis);
            float up = Math.min(1F, (t - b.raise + 6) / 10F);
            for (int i = 0; i < 4; i++) {
                Vec3 p = hilt.lerp(tip, rnd.nextFloat() * up);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.04, 0.05 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.04), "minecraft:flame", 14 + rnd.nextInt(10), 0.3F, 0xFFFFFF, 1);
            }
        }
    }

    /** The king's return: his name, the realm answering, his crown, the challenge, the shield. */
    private void returning(SceneCtx c, int t, RandomSource rnd, @Nullable Ignis_Entity ignis, Vec3 heart, Vec3 head) {
        Vec3 a = c.anchor;
        if (t == b.king) {
            CineFx.flash(0xFFE6B8, 0.35F, 0.1F);
            CineFx.shake(a, 90, 0.5F, 16);
            CataFx.flat("cataclysm:ignis_earthquake", 1.2F, 0.7F);
            CataFx.flat("minecraft:entity.generic.explode", 1.2F, 0.6F);
            for (int i = 0; i < 10; i++) {
                double ang = Math.PI * 2 * i / 10;
                CataFx.strike(floorPoint(c, ang, 19), 4F, 50, 8, i, false);
            }
        }
        if (t >= b.king && t < b.you && ignis != null && t % 14 == 0) CataFx.afterImage(ignis, FIRE, 26);
        // the realm answers: each pillar of the horizon stands up with a roar through the floor
        if (t >= b.domain && (t - b.domain) % 3 == 0 && (t - b.domain) / 3 < HORIZON) {
            Vec3 p = horizon(c, (t - b.domain) / 3);
            CataFx.strike(p, 4.5F, 140, 12, 0, false);
            CataFx.at("cataclysm:flame_burst", p, 6, 0.5F + rnd.nextFloat() * 0.2F);
            CataFx.at("minecraft:block.lava.extinguish", p, 5, 0.4F);
            CineFx.shake(a, 60, 0.15F, 6);
        }
        if (t == b.domain) {
            CataFx.flat("minecraft:entity.wither.ambient", 1.0F, 0.5F);
            CataFx.flat("cataclysm:ignis_earthquake", 1.0F, 0.6F);
        }
        if (t >= b.domain && t < b.point && t % 8 == 0) CineFx.shake(a, 60, 0.08F + 0.08F * ramp(t, b.domain, b.reclaim), 8);
        if (t >= b.domain && t < b.burn + 20 && t % 14 == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.5F);
        // his crown: a halo of rings behind his head, turned to the camera, one after another
        if (ignis != null && t >= b.reclaim - 10 && t < b.title + 30 && t % 5 == 0) {
            Vec3 behind = head.add(0, 0.5, 0).subtract(IgnisFx.facing(ignis, c).scale(1.4));
            CataFx.ring(behind, 0, 0, 7F, 26, FIRE, 0.9F, true, 0);
            if (t % 10 == 0) CataFx.ring(behind, 0, 0, 12F, 30, GOLD, 0.6F, true, 1);
        }
        // a sigil burning into the floor under you as he names you, erupting as he finishes
        if (t == b.you + 10) {
            var me = Minecraft.getInstance().player;
            if (me != null) CataFx.strike(me.position(), 3.2F, 60, 40, 0, false);
        }
        // his aura: flame wheeling off him in sheets
        if (ignis != null && t >= b.king && t < b.title + 40) {
            Vec3 hc = IgnisStage.heartOr(ignis);
            float k = ramp(t, b.king, b.reclaim);
            int n = 1 + (int) (3 * k);
            for (int i = 0; i < n; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 2.2 + rnd.nextDouble() * 2.2;
                Ember.drift(hc.add(Math.cos(ang) * r, (rnd.nextDouble() - 0.6) * 4, Math.sin(ang) * r), new Vec3(Math.cos(ang) * 0.12, 0.1 + rnd.nextDouble() * 0.15, Math.sin(ang) * 0.12),
                        rnd.nextFloat() < 0.2F ? "minecraft:lava" : "minecraft:flame", 24 + rnd.nextInt(16), 0.08F + rnd.nextFloat() * 0.08F, 0xFFFFFF, 0.8F);
            }
        }
        if (t >= b.domain && t < b.title + 30) {
            for (int i = 0; i < 3; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 4 + rnd.nextDouble() * 40;
                Ember.drift(a.add(Math.cos(ang) * r, 0.3, Math.sin(ang) * r), new Vec3(0, 0.25 + rnd.nextDouble() * 0.3, 0), "minecraft:flame", 50, 0.3F, 0xFFFFFF, 1);
            }
        }
        if (t == b.burn + 6 && ignis != null) {
            // sigils burning into the floor round him through his last words; they erupt on the shield's blow
            Vec3 base = new Vec3(IgnisStage.shieldOr(ignis).x, a.y, IgnisStage.shieldOr(ignis).z);
            for (int i = 0; i < 14; i++) {
                double ang = Math.PI * 2 * i / 14, r = 6 + 5 * (i % 3);
                CataFx.strike(floor(c, base, ang, r), 3.5F, b.slam - b.burn + 44, b.slam - b.burn - 6, 0, false);
            }
        }
        if (t > b.burn && t < b.slam) {
            // the arena draws in its breath: a trembling that builds, embers pulled in to him
            if (t % 4 == 0) CineFx.shake(a, 60, 0.15F + 0.5F * ramp(t, b.burn, b.slam), 6);
            if (ignis != null) {
                Vec3 hc = IgnisStage.heartOr(ignis);
                for (int i = 0; i < 3; i++) {
                    double ang = rnd.nextDouble() * Math.PI * 2, r = 8 + rnd.nextDouble() * 8;
                    Ember.converge(hc.add(Math.cos(ang) * r, -2 + rnd.nextDouble() * 5, Math.sin(ang) * r), hc, "minecraft:flame", 24, 0.12F, 0xFFFFFF, 0.9F);
                }
            }
        }
        if (t == b.slam) {
            Vec3 at = ignis != null ? IgnisStage.shieldOr(ignis) : a;
            Vec3 floor = new Vec3(at.x, a.y, at.z);
            CataFx.flat("cataclysm:sword_stomp", 1.6F, 0.8F);
            CataFx.flat("minecraft:entity.generic.explode", 1.2F, 0.75F);
            CataFx.at("minecraft:block.anvil.land", at, 3, 0.5F);
            CineFx.shake(a, 50, 1.6F, 34);
            CineFx.flash(0xFF9A40, 0.5F, 0.07F);
            for (int i = 0; i < 70; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Vec3 v = new Vec3(Math.cos(ang), 0, Math.sin(ang)).scale(0.5 + rnd.nextDouble() * 0.5).add(0, 0.05 + rnd.nextDouble() * 0.15, 0);
                Ember.drift(floor.add(0, 0.3, 0), v, rnd.nextFloat() < 0.3F ? "minecraft:lava" : "minecraft:flame", 22 + rnd.nextInt(12), 0.16F, 0xFFFFFF, 1);
            }
        }
    }

    /** The i-th pillar of the horizon, on the floor: a ring of varying radius round the arena. */
    private Vec3 horizon(SceneCtx c, int i) {
        if (horizon == null) {
            horizon = new Vec3[HORIZON];
            RandomSource r = RandomSource.create(77);
            for (int j = 0; j < HORIZON; j++) {
                double ang = Math.PI * 2 * (j * 7 % HORIZON) / HORIZON + r.nextDouble() * 0.2, rad = 15 + r.nextDouble() * 17;
                horizon[j] = floorPoint(c, ang, rad);
            }
        }
        return horizon[i];
    }

    private static Vec3 floor(SceneCtx c, Vec3 base, double ang, double r) {
        Vec3 p = base.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
        double y = IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, c.anchor.y);
        return new Vec3(p.x, Double.isNaN(y) ? c.anchor.y : y, p.z);
    }

    private static Vec3 floorPoint(SceneCtx c, double ang, double r) {
        Vec3 p = c.anchor.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
        double y = IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, c.anchor.y);
        return new Vec3(p.x, Double.isNaN(y) ? c.anchor.y : y, p.z);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        // the pillar at the ignition
        double h = 52 * ramp(time, b.ignite, b.ignite + 7);
        double r = 2.6 * (1 - 0.75 * ramp(time, b.eyes + 10, b.eyes + 30)) + 0.6 * (1 - ramp(time, b.ignite, b.ignite + 10));
        float pa = 1F - ramp(time, b.eyes + 12, b.eyes + 32);
        IgnisFx.drawPillar(a, h, r, pa, 0, time, ps, buffers, cam);
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        Vec3 at = ignis != null ? IgnisStage.shieldOr(ignis) : a;
        IgnisFx.drawShockwave(new Vec3(at.x, a.y, at.z), time - b.slam, 34, 34, 0, ps, buffers, cam);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = Math.max(0.55F * ramp(time, 0, 24), ramp(time, b.dark, b.dark + 26)) * (1F - 0.35F * ramp(time, b.veins, b.vortex)) * (1F - 0.75F * ramp(time, b.ignite, b.ignite + 24))
                * (1F - ramp(time, b.title, b.end));
        float warm = ramp(time, b.ignite - 2, b.ignite + 10);
        float far = Mth.lerp(ramp(time, 0, b.dark), 34F, 24F);
        return new Fog(k, far + 26 * warm, Mth.lerp(warm, 0.07F, 0.30F), Mth.lerp(warm, 0.065F, 0.09F), Mth.lerp(warm, 0.06F, 0.0F));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static boolean near(int t, int at) {
        return t == at;
    }

    private static double smooth(double k) {
        return IgnisFx.smooth(k);
    }
}
