package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * The Possessed Paladin's effects, drawn by hand in three lights: his own (the gold and verdigris of the Collapsed Kingdom, the crypt
 * soul-lamps that burn over his sleep), the clerk's (the ink-black stroke and cold blue of Helvar's ledger, the seal that stamps a name
 * and takes it), and the soul's (the pale gold of a man freed of his armour at last). Client side only.
 */
final class PaladinFx {
    /** The Collapsed Kingdom's gold. */
    static final int GOLD = 0xC9A227;
    /** Its verdigris: old bronze, the kingdom's green. */
    static final int VERDIGRIS = 0x4E9E8F;
    /** Helvar's blue: the clerk's light, cold and even. */
    static final int HELVAR = 0x6FB7E0;
    /** The deep of it: the ledger's page at night. */
    static final int DEEP = 0x1B3A5C;
    /** A soul let go: pale gold-white. */
    static final int SOUL = 0xFFF3C4;
    /** The charred: the ember the stolen knights burn with in Helvar's legion. */
    static final int EMBER = 0xFF6A2A;
    /** The memory's warm grade: an old gold, like light through dust. */
    static final int MEMORY = 0xE8C57A;
    /** The ink the ledger writes with: near-black with a blue edge. */
    static final int INK = 0x0B0E14;
    static final int WHITE = 0xFFFFFFFF;

    private PaladinFx() {}

    /** His line, at {@code p} (the subtitle bar and the voice bank together: never called from the scripts' CineSound directly). */
    static void line(String line, Vec3 p, Component who, int color) {
        CineSound.line(com.groid.cinematics.compat.legendary.paladin.PaladinBeats.BANK, line, p, who, color);
    }

    /** Helvar's own line (his bank), heard in the memory. */
    static void helvarLine(String line, Vec3 p, int color) {
        CineSound.line(com.groid.cinematics.compat.legendary.paladin.PaladinBeats.HELVAR_BANK, line, p,
                Component.translatable("cine.groidcinematics.paladin.helvar"), color);
    }

    /** One of the mod's own combat sounds, in the world at {@code p}. */
    static void at(String id, Vec3 p, float volume, float pitch) {
        CineSound.at(id, p, volume, pitch);
    }

    /** One of the mod's own combat sounds, flat over the scene (no position). */
    static void flat(String id, float volume, float pitch) {
        CineSound.flat(id, volume, pitch);
    }

    /** 0 before {@code a}, 1 from {@code b}, a smooth step between. */
    static float ramp(float t, float a, float b) {
        return b <= a ? (t >= b ? 1F : 0F) : Mth.clamp((t - a) / (b - a), 0F, 1F);
    }

    static float smooth(double k) {
        float f = Mth.clamp((float) k, 0F, 1F);
        return f * f * (3F - 2F * f);
    }

    /** An argb colour at {@code alpha} strength. */
    static int col(int rgb, float alpha) {
        int a = Mth.clamp((int) (alpha * 255F), 0, 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    /**
     * A crypt soul-lamp burning at {@code base}: its glow on the floor, the shaft of it up the pillar, and its flame. {@code lit} how
     * much of it is left (1 burning, 0 dead), {@code flick} its own guttering.
     */
    static void lamp(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, float lit, float flick, float size) {
        if (lit <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        float a = lit * flick;
        Draw.ring(glow, ps, cam, base.add(0, 0.02, 0), 0.08, 1.9 * lit, 28, col(VERDIGRIS, 0.20F * a), 0);
        Draw.tube(glow, ps, cam, base.add(0, 0.28, 0), 1.5, 0.16 * lit, 0.05, 8, col(GOLD, 0.10F * a), col(VERDIGRIS, 0.16F * a), 1, 1, 0, 0);
        flame(ps, buffers, cam, base.add(0, 0.42, 0), size * lit * (0.85F + 0.15F * flick), GOLD, 0.75F * a, 0);
        flame(ps, buffers, cam, base.add(0, 0.40, 0), size * 0.55F * lit, SOUL, 0.8F * a, 3);
    }

    /** A soft flame: two additive billboards, the outer colour and the hot core. */
    static void flame(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float size, int rgb, float alpha, int salt) {
        if (alpha <= 0.01F || size <= 0.001F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.billboard(glow, ps, cam, at, size, salt, col(rgb, alpha));
        Draw.billboard(glow, ps, cam, at, size * 0.5F, salt + 1, col(WHITE, alpha * 0.55F));
    }

    /**
     * The clerk's ink, drawn in the air from {@code from} to {@code to} as a stroke of a pen: the black line grows, its nib a wet
     * head, a cold blue edge along it. {@code head} 0..1 how far along it is drawn.
     */
    static void stroke(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 from, Vec3 to, float width, float head, float alpha) {
        if (head <= 0.01F) return;
        Vec3 end = from.lerp(to, head);
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.strip(glow, ps, cam, from, end, width, col(INK, alpha), col(DEEP, alpha * 0.7F));
        Draw.billboard(glow, ps, cam, end, width * 1.7F, 7, col(INK, alpha * 0.9F));
        Draw.billboard(glow, ps, cam, end, width * 0.7F, 9, col(HELVAR, alpha * 0.5F));
    }

    /**
     * The ledger's seal stamped in the air (and on his breastplate): two rings turning against each other, eight spokes, three glyphs
     * burning in it. {@code open} how far it is written (0 none, 1 whole), {@code burn} how hard it burns (the curse's grip).
     */
    static void sigil(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, double r, float spin, float open, float burn) {
        if (open <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        double rr = r * open;
        Draw.ring(glow, ps, cam, at, rr * 0.92, rr, 48, col(HELVAR, 0.55F * burn), col(DEEP, 0.25F * burn));
        Draw.ring(glow, ps, cam, at, rr * 0.55, rr * 0.585, 40, col(HELVAR, 0.4F * burn), 0);
        Draw.ring(glow, ps, cam, at, rr * 0.16, rr * 0.20, 24, col(HELVAR, 0.5F * burn), 0);
        for (int i = 0; i < 8; i++) {
            float a = (float) Math.toRadians(spin + i * 45F);
            Vec3 p0 = at.add(Math.cos(a) * rr * 0.585, 0, Math.sin(a) * rr * 0.585);
            Vec3 p1 = at.add(Math.cos(a) * rr * 0.92, 0, Math.sin(a) * rr * 0.92);
            Draw.strip(glow, ps, cam, p0, p1, (float) (r * 0.045), col(HELVAR, 0.5F * burn), col(DEEP, 0.2F * burn));
        }
        for (int i = 0; i < 3; i++) {
            float a = (float) Math.toRadians(-spin * 0.7F + i * 120F);
            Vec3 g = at.add(Math.cos(a) * rr * 0.76, 0, Math.sin(a) * rr * 0.76);
            Draw.billboard(glow, ps, cam, g, (float) (r * 0.16), i * 2, col(HELVAR, 0.6F * burn));
        }
    }

    /** A line of the ledger written in the air, ready to be struck out: the page's own blue rule. */
    static void ledgerLine(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, double len, float alpha) {
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.strip(glow, ps, cam, at.add(-len / 2, 0, 0), at.add(len / 2, 0, 0), 0.03, col(HELVAR, 0.5F * alpha), col(DEEP, 0.25F * alpha));
    }

    /** The strike-out: a stroke of black ink drawn through a written line, left to right. */
    static void strikeOut(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, double len, float head, float alpha) {
        if (head <= 0.01F) return;
        stroke(ps, buffers, cam, at.add(-len / 2, 0, 0), at.add(len / 2, 0, 0), 0.055F, (float) head, alpha);
    }

    /** A soul's light going up from {@code base}: the shaft widening as it rises. */
    static void soulColumn(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, float height, float k, float alpha) {
        if (k <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        float h = height * k;
        Draw.tube(glow, ps, cam, base, h, 0.55 * k, 0.02, 14, col(SOUL, 0.10F * alpha), col(SOUL, 0.22F * alpha), 1, 1, 0, 0);
        Draw.ring(glow, ps, cam, base.add(0, 0.03, 0), 0.2, 2.4 * k, 36, col(GOLD, 0.22F * alpha), 0);
    }

    /** Soul-fire rising off {@code p} toward {@code to}, a few embers a tick (a converging drift: the soul being pulled up). */
    static void soulEmbers(Vec3 p, Vec3 to, RandomSource rnd, int rgb, float alpha) {
        Vec3 q = p.add((rnd.nextDouble() - 0.5) * 3.2, rnd.nextDouble() * 0.4, (rnd.nextDouble() - 0.5) * 3.2);
        com.groid.cinematics.cinema.fx.Ember.converge(q, to, "minecraft:soul_fire_flame", 34, 0.28F, rgb, alpha);
    }

    /** Soul-dust kicked up off the floor at {@code p}: a few embers thrown out and up (a blow landing, a body rising). */
    static void dust(Vec3 p, RandomSource rnd) {
        Vec3 v = new Vec3((rnd.nextDouble() - 0.5) * 0.34, 0.10 + rnd.nextDouble() * 0.24, (rnd.nextDouble() - 0.5) * 0.34);
        com.groid.cinematics.cinema.fx.Ember.drift(p.add((rnd.nextDouble() - 0.5) * 1.3, 0.12, (rnd.nextDouble() - 0.5) * 1.3), v,
                "minecraft:soul_fire_flame", 26, 0.3F, SOUL, 0.7F);
    }

    /** The fog of the crypt, blue-cold with the clerk in it, at {@code k} (0 the crypt's own, 1 the curse's). */
    static com.groid.cinematics.cinema.client.CineScript.Fog fog(float k, float far) {
        return new com.groid.cinematics.cinema.client.CineScript.Fog(1F, far, Mth.lerp(k, 0.02F, 0.03F), Mth.lerp(k, 0.03F, 0.06F), Mth.lerp(k, 0.035F, 0.11F));
    }


    /** An expanding shockwave ring on the floor: born at {@code start}, gone {@code dur} ticks later, {@code maxR} wide. */
    static void shockwave(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float time, float start, float dur, double maxR, int rgb) {
        float k = (time - start) / dur;
        if (k <= 0F || k >= 1F) return;
        float e = 1F - (1F - k) * (1F - k);
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        double r = maxR * e;
        Draw.ring(glow, ps, cam, at.add(0, 0.06, 0), r * 0.9, r, 56, col(rgb, 0.7F * (1F - k)), col(rgb, 0.1F * (1F - k)));
        Draw.ring(glow, ps, cam, at.add(0, 0.5 * (1F - k) + 0.06, 0), r * 0.55, r * 0.6, 40, col(WHITE, 0.4F * (1F - k)), 0);
    }

    /** A column of light from the floor: {@code k} 0..1 how grown, {@code alpha} its strength. */
    static void pillar(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, float height, double width, float k, float alpha, int rgb) {
        if (k <= 0.01F || alpha <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        Draw.tube(glow, ps, cam, base, height * k, width * k, width * 0.35 * k, 16, col(rgb, 0.16F * alpha), col(WHITE, 0.30F * alpha), 1, 1, 0, 0);
        Draw.ring(glow, ps, cam, base.add(0, 0.05, 0), width * 0.3, width * 2.4 * k, 40, col(rgb, 0.3F * alpha), 0);
    }

    /** The seal laid out on the floor under him, turning: the curse's ground, {@code open} 0..1, {@code burn} its heat. */
    static void floorSeal(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float time, float open, float burn, int rgb) {
        if (open <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        double r = 4.6 * open;
        Draw.ring(glow, ps, cam, at.add(0, 0.05, 0), r * 0.94, r, 64, col(rgb, 0.5F * burn), col(DEEP, 0.2F * burn));
        Draw.ring(glow, ps, cam, at.add(0, 0.05, 0), r * 0.62, r * 0.645, 48, col(rgb, 0.4F * burn), 0);
        for (int i = 0; i < 12; i++) {
            float a = (float) Math.toRadians(time * 0.9F + i * 30F);
            Vec3 p0 = at.add(Math.cos(a) * r * 0.645, 0.05, Math.sin(a) * r * 0.645);
            Vec3 p1 = at.add(Math.cos(a) * r * 0.94, 0.05, Math.sin(a) * r * 0.94);
            Draw.strip(glow, ps, cam, p0, p1, 0.07F, col(rgb, 0.45F * burn), col(DEEP, 0.2F * burn));
        }
    }

    /** The hall round the arena: a ring of cold light-shafts and a faint floor ring, so the crypt is never an empty box. */
    static void hall(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float time, float alpha, int rgb) {
        if (alpha <= 0.01F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(i * 36 + 8);
            double r = i % 2 == 0 ? 10.5 : 13.5;
            Vec3 b = at.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            float flick = 0.75F + 0.25F * Mth.sin(time * 0.11F + i * 1.7F);
            Draw.tube(glow, ps, cam, b, 11, 0.7, 0.25, 10, col(rgb, 0.07F * alpha * flick), col(rgb, 0.16F * alpha * flick), 1, 1, 0, 0);
            Draw.ring(glow, ps, cam, b.add(0, 0.04, 0), 0.2, 1.6, 24, col(rgb, 0.16F * alpha * flick), 0);
        }
        Draw.ring(glow, ps, cam, at.add(0, 0.04, 0), 8.8, 9.0, 64, col(rgb, 0.3F * alpha), 0);
    }

    /** Ash and soul-motes drifting through the crypt, a few a tick. */
    static void ambient(Vec3 at, RandomSource rnd, int rgb) {
        for (int i = 0; i < 2; i++) {
            Vec3 p = at.add((rnd.nextDouble() - 0.5) * 24, 0.2 + rnd.nextDouble() * 7, (rnd.nextDouble() - 0.5) * 24);
            com.groid.cinematics.cinema.fx.Ember.drift(p, new Vec3((rnd.nextDouble() - 0.5) * 0.02, 0.025 + rnd.nextDouble() * 0.03, (rnd.nextDouble() - 0.5) * 0.02),
                    "minecraft:soul_fire_flame", 60, 0.2F, rgb, 0.5F);
        }
    }

    /** A bolt of light struck from the vault to the floor at {@code to}. */
    static void bolt(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 to, float k, int rgb, long seed) {
        if (k <= 0F || k >= 1F) return;
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(seed);
        Vec3 prev = to.add(0, 14, 0);
        for (int i = 1; i <= 7; i++) {
            Vec3 p = to.add((r.nextDouble() - 0.5) * 1.6 * (7 - i) / 7.0, 14 - 2.0 * i, (r.nextDouble() - 0.5) * 1.6 * (7 - i) / 7.0);
            if (i == 7) p = to;
            Draw.strip(glow, ps, cam, prev, p, 0.22F * (1F - k), col(rgb, 0.8F * (1F - k)), col(WHITE, 0.9F * (1F - k)));
            prev = p;
        }
        Draw.ring(glow, ps, cam, to.add(0, 0.06, 0), 0.2, 2.2 * k + 0.4, 24, col(rgb, 0.6F * (1F - k)), 0);
    }

    /** Sound event ids of the mod's own (its combat sounds; never its music). */
    static final String SWING = "legendary_monsters:posessed_paladin_swing",
            ATTACK = "legendary_monsters:posessed_paladin_attack",
            ATTACK2 = "legendary_monsters:posessed_paladin_attack2",
            ATTACK3 = "legendary_monsters:posessed_paladin_attack3",
            ROLL = "legendary_monsters:possessed_paladin_roll",
            SPIN = "legendary_monsters:posessed_paladin_spin";

    /**
     * A memory's own space: the world veiled out of sight ({@code k} of the way), the depth cleared once it is mostly gone so what the
     * memory draws next is never hidden by the room it is played in, and a floor of the memory's own laid at {@code floor}'s height.
     * {@code top}/{@code bottom}: the void's colour above and below the horizon; {@code ground}: the floor's.
     */
    static void vision(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 floor, float k, int top, int bottom, int ground) {
        if (k <= 0.01F) return;
        buffers.endBatch();
        org.joml.Matrix4f m = ps.last().pose();
        VertexConsumer v = buffers.getBuffer(CineRenderTypes.veil());
        float r = 60F;
        int ct = col(top, k), cb = col(bottom, k);
        float[][] faces = {
                {-r, -r, -r, r, -r, -r, r, r, -r, -r, r, -r}, {-r, -r, r, -r, r, r, r, r, r, r, -r, r},
                {-r, -r, -r, -r, r, -r, -r, r, r, -r, -r, r}, {r, -r, -r, r, -r, r, r, r, r, r, r, -r},
                {-r, r, -r, r, r, -r, r, r, r, -r, r, r}, {-r, -r, -r, -r, -r, r, r, -r, r, r, -r, -r}};
        for (float[] f : faces) {
            for (int i = 0; i < 4; i++) {
                float y = f[i * 3 + 1];
                int cc = y > 0 ? ct : cb;
                v.vertex(m, f[i * 3], y, f[i * 3 + 2]).color((cc >> 16) & 255, (cc >> 8) & 255, cc & 255, (cc >>> 24) & 255).endVertex();
            }
        }
        buffers.endBatch(CineRenderTypes.veil());
        if (k < 0.5F) return;
        com.mojang.blaze3d.systems.RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.floor());
        float y = (float) (floor.y - cam.y) + 0.01F, x0 = (float) (floor.x - cam.x), z0 = (float) (floor.z - cam.z), s = 70F;
        int cg = col(ground, k);
        int gr = (cg >> 16) & 255, gg = (cg >> 8) & 255, gb = cg & 255, ga = (cg >>> 24) & 255;
        g.vertex(m, x0 - s, y, z0 - s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 - s, y, z0 + s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 + s, y, z0 + s).color(gr, gg, gb, ga).endVertex();
        g.vertex(m, x0 + s, y, z0 - s).color(gr, gg, gb, ga).endVertex();
        buffers.endBatch(CineRenderTypes.floor());
    }

    /** A handheld camera: {@code eye} drifting as a held camera does (slow sway and a little breath), {@code amp} blocks of it. */
    static Vec3 handheld(Vec3 eye, float time, float amp) {
        if (amp <= 0F) return eye;
        double x = Math.sin(time * 0.071) * 0.6 + Math.sin(time * 0.193 + 1.3) * 0.3 + Math.sin(time * 0.53 + 0.4) * 0.1;
        double y = Math.sin(time * 0.089 + 2.1) * 0.5 + Math.sin(time * 0.241 + 0.7) * 0.35 + Math.sin(time * 0.61) * 0.15;
        double z = Math.sin(time * 0.063 + 4.2) * 0.6 + Math.sin(time * 0.177 + 2.9) * 0.4;
        return eye.add(x * amp, y * amp, z * amp);
    }
}
