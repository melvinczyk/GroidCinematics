package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * The people of his story, drawn as client-only spectres ({@link Ghost}): the knights of the Collapsed Kingdom as they were (the mod's
 * Haunted Knight, in the memory's gold), the same knights as Helvar made them (our Charred Knight, in its own skin and ember), Helvar
 * himself (Block Factory's Underworld Knight, in his cold blue; absent without that mod) and Orion as he was (his own body in the
 * mod's paladin_of_justice skin, posed through our model like the boss). Client side only.
 */
final class PaladinActors {
    private PaladinActors() {}

    static final String KNIGHT = "legendary_monsters:haunted_knight";
    static final String CHARRED = "groidcinematics:charred_knight";
    static final String HELVAR_BODY = "block_factorys_bosses:underworld_knight";
    static final String PALADIN = "legendary_monsters:posessed_paladin";

    /**
     * Knight {@code i} at {@code p} facing {@code face}: {@code gold} how much of him is the kingdom's knight still (its skin in the
     * memory's light), {@code charred} how much is the burned thing Helvar stood up out of him, {@code alpha} how present he is at all;
     * {@code tilt} pitched over about the feet (a kneel), {@code sink} how far below the floor (rising out of the dark).
     */
    static void knight(String key, Vec3 p, float face, float gold, float charred, float alpha, float tilt, PoseStack ps,
                       MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (alpha <= 0.01F) return;
        Consumer<Entity> turn = e -> {
            if (e instanceof LivingEntity l) l.yBodyRot = face;
        };
        if (gold > 0.01F) {
            Entity k = Ghost.actor(KNIGHT, key + "_g");
            if (k != null) {
                Ghost.draw(k, p, face, 1F, col(0xFFE6B0, 0.85F * gold * alpha), ps, buffers, cam, partial, turn, false, false, tilt, true);
                Ghost.draw(k, p, face, 1.02F, col(GOLD, 0.22F * gold * alpha), ps, buffers, cam, partial, turn, false, true, tilt, false);
            }
        }
        if (charred > 0.01F) {
            Entity k = Ghost.actor(CHARRED, key + "_c");
            if (k == null) k = Ghost.actor("legendary_monsters:beheaded_knight", key + "_c");
            if (k != null) {
                Ghost.draw(k, p, face, 1F, col(0xFFD2B8, 0.9F * charred * alpha), ps, buffers, cam, partial, turn, false, false, tilt, true);
                Ghost.draw(k, p, face, 1.03F, col(EMBER, 0.20F * charred * alpha), ps, buffers, cam, partial, turn, false, true, tilt, false);
            }
        }
    }

    /** Helvar at {@code p} facing {@code face}, {@code alpha} present: a knight of cold light (nothing without Block Factory's Bosses). */
    static boolean helvar(Vec3 p, float face, float alpha, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (alpha <= 0.01F) return false;
        Entity h = Ghost.actor(HELVAR_BODY, "paladin_helvar");
        if (h == null) return false;
        Consumer<Entity> turn = e -> {
            if (e instanceof LivingEntity l) l.yBodyRot = face;
        };
        Ghost.draw(h, p, face, 1F, col(0xB8D8F0, 0.55F * alpha), ps, buffers, cam, partial, turn, false, false, 0F, true);
        Ghost.draw(h, p, face, 1.03F, col(HELVAR, 0.45F * alpha), ps, buffers, cam, partial, turn, false, true, 0F, false);
        return true;
    }

    /** Orion as he was: his own body in his true skin, posed by {@code pose} (through our model, as the boss is), tinted {@code argb}. */
    static void orion(String key, Vec3 p, float face, int argb, Consumer<PaladinPoseModel> pose, PoseStack ps,
                      MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (((argb >>> 24) & 255) < 3) return;
        Entity g = Ghost.actor(PALADIN, key);
        if (g == null) return;
        if (!"paladin_of_justice".equals(g.getName().getString())) g.setCustomName(Component.literal("paladin_of_justice"));
        PaladinStage.echo(g, pose);
        Ghost.draw(g, p, face, 1F, argb, ps, buffers, cam, partial, null, false, false, 0F, true);
        PaladinStage.endEcho();
    }

    /** Where knight {@code i} of {@code n} stands in the memory: two arcs behind and beside their warden, facing the way he faces. */
    static Vec3 rank(com.groid.cinematics.client.SceneCtx c, int i) {
        int row = i / 4, col = i % 4;
        double r = (col - 1.5) * 2.1 * (row == 0 ? 1.0 : 1.25);
        double f = row == 0 ? -1.9 - Math.abs(col - 1.5) * 0.5 : -4.0 - Math.abs(col - 1.5) * 0.6;
        return c.at(f, r, 0);
    }
}
