package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.compat.bfb.helvar.client.HelvarAnims;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarStage;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Helvar in the Paladin's memory: Block Factory's Underworld Knight, posed through our Helvar model's echo hook in his own clips (his
 * walk, his idle, the cine gestures). Only ever called with Block Factory's Bosses loaded ({@link PaladinActors#helvar} checks), so this
 * class — the one that names the Helvar classes — never loads without it.
 */
final class PaladinHelvar {
    private PaladinHelvar() {}

    /** What he is doing in the memory. */
    static final int WALK = 0, STAND = 1, HARVEST = 2, SEAL = 3;

    static boolean draw(Vec3 p, float face, float alpha, int act, float sec, float gesture, PoseStack ps,
                        MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Entity h = Ghost.actor(PaladinActors.HELVAR_BODY, "paladin_helvar");
        if (h == null) return false;
        HelvarAnims.Frame f = switch (act) {
            case WALK -> HelvarAnims.Frame.of("animation.walk", sec % Math.max(0.1F, HelvarAnims.length("animation.walk")));
            case STAND -> HelvarAnims.Frame.of("animation.idle1", sec % Math.max(0.1F, HelvarAnims.length("animation.idle1")));
            case HARVEST -> HelvarAnims.Frame.of("animation.idle1", sec % Math.max(0.1F, HelvarAnims.length("animation.idle1"))).add("g_harvest", 0, gesture);
            default -> HelvarAnims.Frame.of("animation.idle1", sec % Math.max(0.1F, HelvarAnims.length("animation.idle1"))).add("g_toward", 0, gesture);
        };
        HelvarStage.echo(h, f);
        java.util.function.Consumer<Entity> turn = e -> {
            if (e instanceof LivingEntity l) l.yBodyRot = face;
        };
        Ghost.draw(h, p, face, 1F, PaladinFx.col(0xDCE6F0, Math.min(1F, 1.3F * alpha)), ps, buffers, cam, partial, turn, false, false, 0F, true);
        Ghost.draw(h, p, face, 1.02F, PaladinFx.col(PaladinFx.HELVAR, 0.10F * alpha), ps, buffers, cam, partial, turn, false, true, 0F, false);
        HelvarStage.endEcho();
        return true;
    }
}
