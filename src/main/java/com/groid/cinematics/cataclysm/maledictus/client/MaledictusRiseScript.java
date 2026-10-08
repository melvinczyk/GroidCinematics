package com.groid.cinematics.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.cataclysm.CataFx;
import com.groid.cinematics.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.cataclysm.maledictus.client.MaledictusStage.rot;

/**
 * The Rising: a Cursed Tombstone lit in the snow. Cataclysm's own spectral flame and Phantom Halberds, the game's snow and
 * ice, and runes (Elder Futhark, in the world's own font): his real name, scratched out, and the one name he kept.
 * <pre>
 *  0       low at the stone, pushing in: snow on the wind, spectral flame stirring, a heartbeat. "So many winters... so cold."
 *  scratch the stone's frost-fire at its height, the heartbeat quickest
 *  helvar  "Helvar!": the ice bursts, halberds stab down round the stone, the sky flashes; the camera swings low and wide
 *  emerge  he rises out of the stone. One long orbit round him from here: "You are not him." / "...you killed him." /
 *          "...a debt of blood." (close, low) / "Show me the hand..." / "Come!" (wide, the halberds standing round him)
 *  title   MALEDICTUS, The Frozen Oath
 * </pre>
 */
public final class MaledictusRiseScript implements CineScript, MaledictusStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.maledictus.name");
    static final int COLOR = 0x9FD8FF;
    private static final net.minecraft.resources.ResourceLocation GLOW = com.groid.cinematics.GroidCinematics.id("textures/fx/glow.png");

    private final MaledictusBeats.Rise b;
    private final boolean full;

    public MaledictusRiseScript(boolean full) {
        this.full = full;
        this.b = new MaledictusBeats.Rise(full);
    }

    @Nullable
    private static Maledictus_Entity mal(SceneCtx c) {
        return c.subject() instanceof Maledictus_Entity m ? m : null;
    }

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor, f = c.front;
        if (full && t < b.helvar) {
            // low at the stone, pushing in, a slow arc
            double s = smooth(t / (double) b.helvar);
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(-22 + 30 * s)).scale(Mth.lerp(s, 10.5, 5.6))).add(0, Mth.lerp(s, 1.0, 1.9), 0);
            return new Shot(eye, a.add(0, 1.4 + 0.9 * smooth((t - b.scratch + 20) / 40.0), 0), (float) Mth.lerp(s, 56, 48), 0, t <= 0).asFree();
        }
        // one long orbit round the stone and him, from the roar to the title
        Maledictus_Entity m = mal(c);
        double bh = m != null ? m.getBbHeight() : 3.0;
        double u = smooth((t - b.helvar) / (double) (b.come - b.helvar));
        double ang = Math.toRadians(Mth.lerp(u, 28, -28));
        double punch = Math.max(0, 1 - (t - b.helvar) / 26.0);
        double r = (11 - 3.5 * smooth((t - b.notyou) / (double) (b.debt - b.notyou)) + 4.5 * smooth((t - b.rise) / (double) (b.come - b.rise))) * (1 - 0.3 * punch);
        if (t > b.title) r -= 3 * smooth((t - b.title) / (double) (b.end - b.title));
        double h = 0.7 + 1.6 * smooth((t - b.helvar) / 40.0) - 0.7 * smooth((t - b.rise) / (double) (b.come - b.rise));
        Vec3 eye = a.add(f.yRot((float) ang).scale(r)).add(0, h, 0);
        Vec3 at = m != null ? m.position() : a;
        Vec3 look = at.add(0, bh * (0.6 + 0.2 * smooth((t - b.dead) / (double) (b.debt - b.dead))), 0);
        float fov = (float) (70 - 22 * smooth((t - b.notyou) / (double) (b.debt - b.notyou)) + 10 * smooth((t - b.rise) / (double) (b.come - b.rise)) + 24 * punch);
        // a tilt as the call to battle comes, settling by the title
        float roll = (float) (5 * smooth((t - b.come + 6) / 26.0) * (1 - smooth((t - b.title) / 60.0)) * Math.sin((t - b.come) * 0.05 + 0.6));
        return new Shot(eye, look, fov, roll, t == b.helvar).asFree();
    }

    // ------------------------------------------------------------------ his body

    /**
     * His performance, posed on top of his idle (never his combat animations): he rises bowed and slumped, the head lifting
     * slowly; shakes his head at "not him"; the right hand comes up as he smells the death on yours; his fists clench and his
     * shoulders heave on the debt; the halberd is levelled at you at the challenge, and raised overhead on the call to battle.
     */
    @Override
    public void act(SceneCtx c, Maledictus_Entity e, MaledictusPoseModel m, float time) {
        // bowed and slumped as he rises, straightening through "You are not him"
        float bowed = (1F - ramp(time, b.emerge + 30, b.notyou + 30));
        rot(m, "body", bowed, 28, 0, 0);
        rot(m, "head", bowed, 40, 0, 0);
        rot(m, "right_arm", bowed, 14, 0, 6);
        rot(m, "left_arm", bowed, 14, 0, -6);
        // the head turning from side to side: not him
        float shake = ramp(time, b.notyou, b.notyou + 6) * (1F - ramp(time, b.notyou + 30, b.dead));
        rot(m, "head", shake, 0, 22 * Mth.sin((time - b.notyou) * 0.32F), 0);
        // the hand comes up: "I smell his death on your hands"
        float smell = ramp(time, b.dead, b.dead + 20) * (1F - ramp(time, b.debt - 6, b.debt + 10));
        rot(m, "right_arm", smell, -42, 0, -8);
        rot(m, "right_front_arm", smell, -60, 0, 0);
        rot(m, "head", smell, 10, 0, 0);
        // the debt: both fists clenched against the chest, the shoulders heaving, the head low
        float fists = ramp(time, b.debt, b.debt + 20) * (1F - ramp(time, b.rise - 10, b.rise + 6));
        float heave = Mth.sin(time * 0.45F) * 3F * fists;
        rot(m, "left_arm", fists, -38, 0, 10);
        rot(m, "left_front_arm", fists, -62, 0, 0);
        rot(m, "right_arm", fists, -38, 0, -10);
        rot(m, "right_front_arm", fists, -62, 0, 0);
        rot(m, "body", fists, 10 + heave, 0, 0);
        rot(m, "head", fists, 14, 0, 0);
        // the challenge: the halberd levelled at you
        float level = ramp(time, b.rise - 6, b.rise + 14) * (1F - ramp(time, b.come - 8, b.come + 6));
        rot(m, "right_arm", level, -92, 0, 4);
        rot(m, "right_front_arm", level, -6, 0, 0);
        rot(m, "left_arm", level, -15, 0, 14);
        rot(m, "body", level, 8, 0, 0);
        rot(m, "head", level, -4, 0, 0);
        // the roar of the name: thrown wide, head back, chest arched, the wings flared
        float roar = ramp(time, b.helvar, b.helvar + 8) * (1F - ramp(time, b.helvar + 34, b.helvar + 64));
        rot(m, "left_arm", roar, -28, 0, -58);
        rot(m, "right_arm", roar, -28, 0, 58);
        rot(m, "left_front_arm", roar, -20, 0, 0);
        rot(m, "right_front_arm", roar, -20, 0, 0);
        rot(m, "body", roar, -22, 0, 0);
        rot(m, "head", roar, -34, 0, 0);
        rot(m, "left_wing", roar, 0, 30, 14);
        rot(m, "right_wing", roar, 0, -30, -14);
        rot(m, "left_wing2", roar, 0, 24, 10);
        rot(m, "right_wing2", roar, 0, -24, -10);
        // the call to battle: the halberd raised overhead, the chest out, the head back
        float call = ramp(time, b.come - 8, b.come + 12);
        rot(m, "right_arm", call, -158, 0, 8);
        rot(m, "left_arm", call, -40, 0, -24);
        rot(m, "body", call, -14, 0, 0);
        rot(m, "head", call, -22, 0, 0);
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        Maledictus_Entity m = mal(c);
        double bh = m != null ? m.getBbHeight() : 3.0;
        Vec3 chest = a.add(0, bh * 0.6, 0), head = a.add(0, bh * 0.9, 0);
        CineFx.vignette(t < b.title ? 0.5F : 0.2F);

        // snow on the wind, the whole way through (thinner once he is up)
        int flakes = t < b.helvar ? 7 : 4;
        for (int i = 0; i < flakes; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 16;
            Vec3 p = a.add(Math.cos(ang) * r, 0.5 + rnd.nextDouble() * 9, Math.sin(ang) * r);
            CataFx.particle(ParticleTypes.SNOWFLAKE, p, new Vec3(0.12 + rnd.nextDouble() * 0.1, -0.05 - rnd.nextDouble() * 0.05, 0.03));
        }
        if (t % 44 == 0) CataFx.flat("minecraft:item.elytra.flying", 0.9F, 0.5F);

        if (full && t < b.helvar) {
            if (t == 0) {
                CineFx.shake(a, 40, 0.15F, 30);
                CataFx.at("minecraft:block.glass.break", a.add(0, 1, 0), 3, 0.4F);
                CataFx.flat("minecraft:block.beacon.ambient", 0.9F, 0.5F);
            }
            // a heartbeat in the frost, quickening
            int beat = Math.max(16, 30 - (int) (14 * t / (float) b.helvar));
            if (t >= 10 && t % beat == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.3F, 0.55F);
            // the spectral flame stirring in the stone, thicker as it comes
            int n = 1 + (int) (4 * t / (float) b.helvar);
            for (int i = 0; i < n; i++) {
                CataFx.phantomFlame(a.add((rnd.nextDouble() - 0.5) * 1.4, 0.4 + rnd.nextDouble() * 1.4, (rnd.nextDouble() - 0.5) * 1.4),
                        new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.04 + rnd.nextDouble() * 0.05, (rnd.nextDouble() - 0.5) * 0.02));
            }
            if (t % 5 == 0) CataFx.particle(ParticleTypes.END_ROD, a.add((rnd.nextDouble() - 0.5) * 2.5, 0.3 + rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * 2.5), new Vec3(0, 0.01, 0));
            if (t == b.cold) com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_cold", a.add(0, 2, 0), NAME, COLOR);
            // the scratching: stone on stone
            if (t >= b.scratch + 22 && t < b.scratch + 22 + 28 && t % 5 == 0) {
                CataFx.at("minecraft:item.axe.scrape", a.add(0, 2.4, 0), 3, 0.5F + rnd.nextFloat() * 0.2F);
                CataFx.shards(Blocks.PACKED_ICE.defaultBlockState(), a.add((rnd.nextDouble() - 0.5) * 1.6, 2.6 + rnd.nextDouble() * 0.5, 0), 4, 0.12, rnd);
            }
            if (t == b.scratch + 74) CataFx.flat("minecraft:block.beacon.power_select", 0.9F, 0.4F);
        }

        if (t == b.helvar) {
            com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_helvar", a.add(0, 2, 0), NAME, COLOR);
            CineFx.flash(0xDCEFFF, 0.8F, 0.07F);
            CineFx.shake(a, 70, 1.1F, 26);
            CataFx.flat("minecraft:entity.generic.explode", 1.0F, 0.55F);
            CataFx.flat("minecraft:block.glass.break", 1.6F, 0.5F);
            CataFx.flat("minecraft:entity.lightning_bolt.thunder", 0.9F, 0.7F);
            CataFx.shards(Blocks.BLUE_ICE.defaultBlockState(), a.add(0, 1, 0), 140, 0.9, rnd);
            CataFx.shards(Blocks.PACKED_ICE.defaultBlockState(), a.add(0, 1.5, 0), 80, 0.6, rnd);
            for (int i = 0; i < 60; i++) {
                Vec3 v = new Vec3(rnd.nextGaussian(), rnd.nextDouble() * 0.7, rnd.nextGaussian()).normalize().scale(0.3 + rnd.nextDouble() * 0.7);
                CataFx.particle(ParticleTypes.SNOWFLAKE, a.add(0, 1.2, 0), v);
                CataFx.phantomFlame(a.add(0, 1.2, 0), v.scale(0.5));
            }
            CataFx.lightning(a.add(0, 0, 0), 50, 7F);
            rain(a, 70, rnd);
            for (int i = 0; i < 4; i++) Ember.spiral(a.add(Math.cos(i * 1.57) * 3, 0.2, Math.sin(i * 1.57) * 3), a.add(0, 3, 0), 2.5, 5, "minecraft:soul_" + rnd.nextInt(8), 50, 0.3F, 0xBFE6FF, 0.9F);
            // spectral halberds stab down round the stone
            for (int i = 0; i < 8; i++) {
                double ang = Math.PI * 2 * i / 8 + 0.2, r = 5.5 + 1.5 * (i % 2);
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 3, i, 240);
            }
        }
        if (t >= b.helvar && t < b.helvar + 24 && t % 4 == 0) {
            CataFx.at("minecraft:entity.player.attack.crit", a.add(Math.cos(t) * 6, 1, Math.sin(t) * 6), 3, 0.4F);
        }
        // his spirit about him as he stands: ghosts of him left in the air, frost smoking off his shoulders
        if (m != null && t >= b.emerge) {
            if (t % 12 == 0 && t < b.title + 40) CataFx.afterImage(m, 0x78C8FF, 24);
            if (t % 2 == 0) {
                CataFx.phantomFlame(chest.add((rnd.nextDouble() - 0.5) * 2.2, (rnd.nextDouble() - 0.4) * 2, (rnd.nextDouble() - 0.5) * 2.2), new Vec3(0, 0.03 + rnd.nextDouble() * 0.03, 0));
            }
            if (t % 3 == 0) CataFx.particle(ParticleTypes.WHITE_ASH, chest.add((rnd.nextDouble() - 0.5) * 2, rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * 2), new Vec3(0.04, 0.02, 0));
        }
        if (t == b.emerge) {
            CataFx.flat("cataclysm:maledictus_battle_cry", 0.9F, 0.8F);
            CineFx.shake(a, 60, 0.6F, 20);
        }
        if (t == b.notyou) com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_notyou", head, NAME, COLOR);
        if (t == b.dead) com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_dead", head, NAME, COLOR);
        if (t == b.debt) {
            com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_debt", head, NAME, COLOR);
            CataFx.flat("minecraft:block.chain.break", 0.8F, 0.5F);
        }
        if (t == b.rise) com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_rise", head, NAME, COLOR);
        if (t > b.dead && t < b.come && t % 30 == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.6F);
        if (t == b.land) {
            rain(a, 50, rnd);
            // he lands: the ground takes it
            CineFx.shake(a, 70, 1.0F, 20);
            CataFx.flat("minecraft:entity.generic.explode", 0.8F, 0.6F);
            CataFx.at("cataclysm:maledictus_leap", a, 4, 0.8F);
            CataFx.shards(Blocks.SNOW_BLOCK.defaultBlockState(), a.add(0, 0.2, 0), 120, 0.7, rnd);
            for (int i = 0; i < 50; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                CataFx.particle(ParticleTypes.SNOWFLAKE, a.add(0, 0.3, 0), new Vec3(Math.cos(ang), 0.1 + rnd.nextDouble() * 0.2, Math.sin(ang)).scale(0.2 + rnd.nextDouble() * 0.5));
            }
        }
        if (t == b.rise + 20) {
            // the halberds the dead have set round the field: spectral spears, standing
            for (int i = 0; i < 8; i++) {
                double ang = Math.PI * 2 * (i + 0.5) / 8, r = 9.5;
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 4, i, 400);
            }
        }
        if (t == b.come) {
            CataFx.lightning(a, 70, 9F);
            rain(a, 90, rnd);
            com.groid.cinematics.client.CineSound.line(MaledictusBeats.BANK, "mal_come", head, NAME, COLOR);
            CineFx.flash(0xDCEFFF, 0.3F, 0.1F);
            CineFx.shake(a, 70, 0.7F, 22);
            CataFx.flat("cataclysm:maledictus_short_roar", 1.0F, 0.7F);
            CataFx.shards(Blocks.BLUE_ICE.defaultBlockState(), a.add(0, 0.5, 0), 70, 0.7, rnd);
            for (int i = 0; i < 10; i++) {
                double ang = Math.PI * 2 * i / 10, r = 6 + 4 * (i % 2);
                CataFx.halberd(floor(a, ang, r), (float) Math.toDegrees(ang) + 90F, i % 4, i, 400);
            }
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.maledictus.title"),
                    Component.translatable("cine.groidcinematics.maledictus.epithet"), 0xE6F6FF, 0x4AA8FF, 14, 58, 24, 3.4F));
            CataFx.flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
            CataFx.flat("minecraft:entity.wither.spawn", 0.45F, 0.7F);
        }
    }

    /** The prison shaking: stone and ice falling from its roof. */
    private static void rain(Vec3 a, int n, RandomSource rnd) {
        var stone = Blocks.STONE_BRICKS.defaultBlockState();
        var ice = Blocks.PACKED_ICE.defaultBlockState();
        for (int i = 0; i < n; i++) {
            Vec3 p = a.add((rnd.nextDouble() - 0.5) * 14, 6 + rnd.nextDouble() * 4, (rnd.nextDouble() - 0.5) * 14);
            CataFx.shardsAt(i % 3 == 0 ? ice : stone, p, new Vec3((rnd.nextDouble() - 0.5) * 0.05, -0.05 - rnd.nextDouble() * 0.1, (rnd.nextDouble() - 0.5) * 0.05));
        }
    }

    private static Vec3 floor(Vec3 a, double ang, double r) {
        Vec3 p = a.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
        double y = com.groid.cinematics.cataclysm.ignis.client.IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, a.y);
        return new Vec3(p.x, Double.isNaN(y) ? a.y : y, p.z);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        // a cold light about the stone, and about him, so the scene reads in any dark
        Maledictus_Entity m = mal(c);
        VertexConsumer gl = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        float pulse = 0.8F + 0.2F * Mth.sin(time * 0.3F);
        if (full && time < b.helvar + 30) {
            Draw.billboard(gl, pose, cam, c.anchor.add(0, 1.4, 0), 6F, 0F, Draw.argb(0.3F * pulse * ramp(time, 0, 20) * (1F - ramp(time, b.helvar + 6, b.helvar + 30)), 0.35F, 0.65F, 1F));
        }
        if (m != null && time >= b.emerge) {
            Draw.billboard(gl, pose, cam, c.anchor.add(0, m.getBbHeight() * 0.7, 0), 8F, 0F, Draw.argb(0.16F * pulse * (1F - ramp(time, b.end - 30, b.end)), 0.4F, 0.7F, 1F));
        }
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        warband(c, pose, buffers, cam, partial, time);
    }

    /** The dead of the frost: spectral strays standing in ranks either side of the aisle, rising out of the floor as he speaks of the debt. */
    private void warband(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float k = ramp(time, b.dead + 20, b.debt + 20) * (1F - ramp(time, b.end - 40, b.end));
        if (k <= 0.01F) return;
        var actor = com.groid.cinematics.client.fx.Ghost.actor("minecraft:stray", "maledictus_dead");
        if (actor == null) return;
        Vec3 a = c.anchor;
        float bob = 0.8F + 0.2F * Mth.sin(time * 0.15F);
        int n = 0;
        for (int row = 0; row < 4; row++) {
            for (int side = -1; side <= 1; side += 2) {
                double d = 6 + row * 3.4, w = side * (6.4 + (row % 2) * 1.8);
                Vec3 p = a.add(c.front.scale(d)).add(c.right.scale(w));
                double rise = (1 - k) * -2.4;
                float yaw = (float) (Math.toDegrees(Math.atan2(-(a.x - p.x), a.z - p.z)));
                com.groid.cinematics.client.fx.Ghost.draw(actor, new Vec3(p.x, p.y + rise, p.z), yaw, 1.15F, com.groid.cinematics.client.fx.Draw.argb(0.16F * k * bob, 0.45F, 0.75F, 1F),
                        pose, buffers, cam, partial, null);
                n++;
            }
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 30) * (1F - 0.3F * ramp(time, b.notyou, b.title)) * (1F - ramp(time, b.title + 40, b.end));
        return new Fog(k * 0.9F, 30, 0.42F, 0.52F, 0.64F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
