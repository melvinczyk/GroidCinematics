package com.groid.cinematics.azazel.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** What the Chariot's scenes share: the set's floor and frame, easing, and Azazel's gems (Apotheosis's and Fallen Gems' own icons). */
final class AzazelStage {
    /** Apotheosis's gems, then Fallen Gems' boss gems and its own: Azazel's condensed power, as the player knows it. */
    static final String[] GEMS = {"warlord", "samurai", "royalty", "solar", "lunar", "inferno", "lightning", "forest", "earth", "endersurge", "guardian",
            "splendor", "tyrannical", "queen", "mageslayer", "slipstream", "blood_lord", "brawlers", "combatant", "breach",
            "blood_tyrant", "fallen_warrior", "guardian_of_hell", "howling_storm", "infernal_overlord", "ruler_of_abyss", "void_guardian", "withered_sentinel",
            "hallowed_relic", "hemophage_core", "paradox", "ragnarok", "void_hunter"};
    /** The rarity ladder as Apotheosis colours it: common, uncommon, rare, epic, mythic (ancient is every colour, Fabled the Fallen Gems' own). */
    static final int[] RARITY = {0x808080, 0x33FF33, 0x5555FF, 0xBB00BB, 0xED7014};
    static final String[] MATERIALS = {"common_material", "uncommon_material", "rare_material", "epic_material", "mythic_material"};
    static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    static final int GOLD = 0xF2C25A, HONEY = 0xE89A2E, PALE = 0xFFF1CF, CRIMSON = 0xB0182A, ASH = 0x2A1E1E;

    private AzazelStage() {}

    static ResourceLocation tex(String name) {
        return GroidCinematics.id("textures/fx/azazel/" + name + ".png");
    }

    static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    static double prog(double t, double a, double z) {
        return Mth.clamp((t - a) / (z - a), 0, 1);
    }

    static double outCubic(double k) {
        k = Mth.clamp(k, 0, 1);
        return 1 - Math.pow(1 - k, 3);
    }

    static double inCubic(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * k;
    }

    /** {@code anchor + front*f + right*r + up*u}. */
    static Vec3 P(SceneCtx c, double f, double r, double u) {
        return c.anchor.add(c.front.scale(f)).add(c.right.scale(r)).add(0, u, 0);
    }

    /** A point at {@code rad} from the anchor, {@code deg} round from the front (0 in front, 90 to the right), {@code h} up. */
    static Vec3 polar(SceneCtx c, double rad, double deg, double h) {
        double a = Math.toRadians(deg);
        return P(c, Math.cos(a) * rad, Math.sin(a) * rad, h);
    }

    /** The floor under the anchor (the anchor is the Chariot's feet, which the mod puts on the rite's block level). */
    static double floorY(SceneCtx c) {
        var level = Minecraft.getInstance().level;
        if (level == null) return c.anchor.y;
        for (int i = 0; i < 6; i++) {
            BlockPos p = BlockPos.containing(c.anchor.x, c.anchor.y - i - 0.01, c.anchor.z);
            if (!level.getBlockState(p).isAir()) return p.getY() + 1.0;
        }
        return c.anchor.y;
    }

    /** A stable gem picture for the same {@code i} everywhere. */
    static String gem(int i) {
        return GEMS[Math.floorMod(i * 7 + 3, GEMS.length)];
    }

    static int rainbow(float t, float a) {
        float h = t - (float) Math.floor(t);
        int rgb = Mth.hsvToRgb(h, 0.55F, 1F);
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | rgb;
    }

    static int rgba(int rgb, float a) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** A gem icon as light at {@code p}, camera-facing, {@code size} blocks across. */
    static void gem(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, String name, Vec3 p, float size, float spin, int argb) {
        if (((argb >>> 24) & 255) < 3) return;
        Draw.billboard(buffers.getBuffer(CineRenderTypes.additive(tex(name))), ps, cam, p, size / 2F, spin, argb);
    }
}
