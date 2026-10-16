package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;

/** The Hadean Enforcer drawn for another mod's scene (Helvar's Watcher): his own skin, posed by us, translucent. Only loaded with Hadean Breathe. */
public final class HadeanVision {
    private HadeanVision() {}

    /**
     * Him at {@code at} facing {@code yaw}: {@code guard} how far he holds his sword's block (0..1), {@code kneel} how far down on his knee,
     * {@code tilt} degrees pitched over about his feet (positive backwards).
     */
    public static void draw(Vec3 at, float yaw, float scale, int argb, float guard, float kneel, float tilt, PoseStack ps,
                            MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Entity e = Ghost.actor("hadean_breathe:hadean_enforcer", "watcher_enforcer");
        if (e == null) return;
        HadeanStage.echo(e, m -> {
            m.kneel(kneel);
            if (guard > 0.01F) m.clip(HadeanEnforcerEntityAnimation.SWORD_BLOCK, 0.7F, guard);
        });
        try {
            Ghost.draw(e, at, yaw, scale, argb, ps, buffers, cam, partial, null, false, false, tilt, true);
        } finally {
            HadeanStage.endEcho();
        }
    }
}
