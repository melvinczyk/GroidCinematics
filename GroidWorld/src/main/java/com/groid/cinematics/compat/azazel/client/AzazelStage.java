package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.BelieverEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cine.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Chariot's scenes share: the set's floor and frame, easing, the actor and how it is drawn, the congregation, and Azazel's
 * condensed power as the pack shows it (Apotheosis's, Apotheotic Additions' and Fallen Gems' own icons, tools/gen_azazel_assets.py).
 */
public final class AzazelStage {
    /** The world's elements, condensed: Apotheosis's own gems, as the player first finds them. */
    static final String[] ELEMENT_GEMS = {"solar", "lunar", "inferno", "lightning", "forest", "earth", "endersurge", "splendor", "warlord", "samurai",
            "royalty", "guardian", "tyrannical", "queen", "mageslayer", "slipstream", "blood_lord", "brawlers", "combatant", "breach", "ballast"};
    /** The great beings, condensed: Apotheotic Additions' gems cut from them (the Titans among them). */
    static final String[] TITAN_GEMS = {"remnant", "leviathan", "ignis", "maledictus", "monstrosity", "ender_dragon", "wither", "warden", "harbringer",
            "frostmaw", "lich", "hydra", "naga", "snow_queen", "cornelia", "sunbird", "ur_ghast", "wroughtnaut", "slider"};
    /** What his mind kept back and the player now knows: Fallen Gems' boss gems and its own. */
    static final String[] DEEP_GEMS = {"blood_tyrant", "fallen_warrior", "guardian_of_hell", "howling_storm", "infernal_overlord", "ruler_of_abyss",
            "void_guardian", "withered_sentinel", "hallowed_relic", "hemophage_core", "paradox", "ragnarok", "void_hunter"};

    /** A rarity: its material's icon, its name (lang key) and its colour as the mods colour it (-1: Ancient's rainbow). */
    record Tier(String material, String key, int color) {}

    /** Apotheosis's ladder, common to Ancient (Ancient as Apotheotic Additions re-textures it). */
    static final Tier[] TIERS = {
            new Tier("common_material", "common", 0x808080), new Tier("uncommon_material", "uncommon", 0x33FF33),
            new Tier("rare_material", "rare", 0x5555FF), new Tier("epic_material", "epic", 0xBB00BB),
            new Tier("mythic_material", "mythic", 0xED7014), new Tier("ancient_material", "ancient", -1)};
    /** The three past Ancient (Apotheotic Additions' Artifact, Heirloom and Esoteric, its own colours). */
    static final Tier[] BEYOND = {
            new Tier("artifact_material", "artifact", 0xEC996B), new Tier("heirloom_material", "heirloom", 0xBD2323),
            new Tier("esoteric_material", "esoteric", 0x8A3FD6)};

    static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    static final int GOLD = 0xF2C25A, HONEY = 0xE89A2E, PALE = 0xFFF1CF, CRIMSON = 0xB0182A, ASH = 0x2A1E1E, SOUL = 0x6FCBFF, BLOOD = 0x7A0A14;
    static final String K = "cine.groidcinematics.azazel.";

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

    /** Where the watching player stands (their feet), or a stand-in on the aisle in front of him. */
    static Vec3 you(SceneCtx c) {
        var p = Minecraft.getInstance().player;
        if (p != null && p.position().distanceTo(c.anchor) < 40) return p.position();
        return P(c, 11, 0, 0);
    }

    static int rainbow(float t, float a) {
        float h = t - (float) Math.floor(t);
        int rgb = Mth.hsvToRgb(h, 0.55F, 1F);
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | rgb;
    }

    static int rgba(int rgb, float a) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** A gem or material as it is, its own icon, camera-facing, {@code size} blocks across ({@code alpha} fades it). */
    static void gem(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, String name, Vec3 p, float size, float spin, float alpha) {
        if (alpha < 0.02F) return;
        Draw.billboard(buffers.getBuffer(CineRenderTypes.plain(tex(name))), ps, cam, p, size / 2F, spin, rgba(0xFFFFFF, alpha));
    }

    // ------------------------------------------------------------------ the actor

    /** A client-only Chariot to film (made once a scene), lit gold and awake. */
    @Nullable
    public static AzazelEntity actor(int phase) {
        Entity e = Ghost.actor("netherman:azazel", "azazel_cine");
        if (!(e instanceof AzazelEntity a) || com.groid.cinematics.compat.azazel.MirrorChariot.isMirror(a)) return null;
        a.getEntityData().set(AzazelEntity.IS_AGGRO, true);
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, 0);
        a.getEntityData().set(AzazelEntity.PHASE_STATE, phase);
        return a;
    }

    /** Draws the actor at {@code pos} turned to {@code yaw}, {@code scale} times his size, performing {@code frame}. */
    public static void drawActor(@Nullable AzazelEntity e, Vec3 pos, float yaw, float scale, AzazelAnims.Frame frame, PoseStack ps,
                          MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        drawActor(e, pos, yaw, scale, frame, ps, buffers, cam, partial, LightTexture.FULL_BRIGHT);
    }

    /** As above, lit {@code light} (packed) instead of full bright (his glowing parts glow whatever it is). */
    public static void drawActor(@Nullable AzazelEntity e, Vec3 pos, float yaw, float scale, AzazelAnims.Frame frame, PoseStack ps,
                          MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, int light) {
        if (e == null) return;
        e.setPos(pos.x, pos.y, pos.z);
        e.xo = e.xOld = pos.x;
        e.yo = e.yOld = pos.y;
        e.zo = e.zOld = pos.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.yBodyRot = e.yBodyRotO = yaw;
        e.yHeadRot = e.yHeadRotO = yaw;
        buffers.endBatch();
        ps.pushPose();
        ps.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
        ps.scale(scale, scale, scale);
        AzazelCineModel.actor = e;
        AzazelCineModel.frame = frame;
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, yaw, partial, ps, buffers, light);
        } catch (Throwable ex) {
            GroidCinematics.LOG.error("[cine] azazel actor failed to draw", ex);
        } finally {
            AzazelCineModel.actor = null;
            AzazelCineModel.frame = null;
        }
        ps.popPose();
        buffers.endBatch();
    }

    /** The mask's centre for an actor standing at {@code pos} (the rig's body is 47 px up). */
    public static Vec3 face(Vec3 pos, float scale) {
        return pos.add(0, 2.94 * scale, 0);
    }

    // ------------------------------------------------------------------ the congregation

    /** Believers in rows down the aisle, facing him: standing until he tells them to kneel, then down in the mod's own prayer. */
    static final class Congregation {
        final List<Entity> people = new ArrayList<>();
        final List<Vec3> at = new ArrayList<>();
        float yaw;

        Congregation(SceneCtx c, double floorY, int rows) {
            yaw = c.yaw + 180F;
            for (int row = 0; row < rows; row++) {
                for (int side = -1; side <= 1; side += 2) {
                    Entity e = Ghost.actor("netherman:believer", "az_bel_" + row + "_" + side);
                    if (e == null) return;
                    if (e instanceof BelieverEntity b) b.getEntityData().set(BelieverEntity.IS_PRAYING, false);
                    e.tickCount = 40 + row * 7 + side;
                    Vec3 p = P(c, 4.5 + row * 2.2, side * (2.6 + 0.3 * (row % 2)), 0);
                    people.add(e);
                    at.add(new Vec3(p.x, floorY, p.z));
                }
            }
        }

        /** Down they go, row by row from the front, as he commands it. */
        void kneel(int since) {
            for (int i = 0; i < people.size(); i++) {
                if (since == (i / 2) * 3 + (i % 2) && people.get(i) instanceof BelieverEntity b) b.getEntityData().set(BelieverEntity.IS_PRAYING, true);
            }
        }

        void tick() {
            for (Entity e : people) e.tickCount++;
        }

        void draw(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float alpha) {
            if (alpha <= 0.02F) return;
            var mc = Minecraft.getInstance();
            if (mc.level == null) return;
            for (int i = 0; i < people.size(); i++) {
                Entity e = people.get(i);
                Vec3 p = at.get(i);
                e.setPos(p.x, p.y, p.z);
                e.xo = e.xOld = p.x;
                e.yo = e.yOld = p.y;
                e.zo = e.zOld = p.z;
                e.setYRot(yaw);
                e.yRotO = yaw;
                if (e instanceof net.minecraft.world.entity.LivingEntity l) {
                    l.yBodyRot = l.yBodyRotO = yaw;
                    l.yHeadRot = l.yHeadRotO = yaw;
                }
                int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(p.x, p.y + 0.5, p.z));
                ps.pushPose();
                ps.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
                try {
                    mc.getEntityRenderDispatcher().getRenderer(e).render(e, yaw, partial, ps, buffers, light);
                } catch (Throwable ex) {
                    GroidCinematics.LOG.error("[cine] believer failed to draw", ex);
                    people.clear();
                    ps.popPose();
                    return;
                }
                ps.popPose();
            }
            buffers.endBatch();
        }
    }
}
