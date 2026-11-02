package com.groid.cinematics.added.devourer.mixin;

import com.groid.cinematics.added.devourer.DevourerBoot;
import com.groid.cinematics.added.devourer.entity.DogEntityTracking;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * GROID: his ChunkMapTrackedEntityMixin. A player sees the worm (head, segments, lasers, fireballs, the ritual) out to its full tracking range, not cut at the
 * server's view distance: the body is hundreds of blocks long. {@code m_140497_} is updatePlayer and {@code f_140472_} the tracked entity in the game's own names.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class DogTrackingMixin {
    @Shadow(aliases = "f_140472_", remap = false) @Final private Entity entity;

    @Redirect(method = {"m_140497_", "updatePlayer"}, at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"), remap = false, require = 1)
    private int groid$trackBeyondViewDistance(int range, int viewDistance) {
        if (DevourerBoot.active && DogEntityTracking.ignoresViewDistance(this.entity)) return range;
        return Math.min(range, viewDistance);
    }
}
