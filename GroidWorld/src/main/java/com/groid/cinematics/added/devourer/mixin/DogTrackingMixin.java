package com.groid.cinematics.added.devourer.mixin;

import com.groid.cinematics.added.devourer.DevourerBoot;
import com.groid.cinematics.added.devourer.entity.DogEntityTracking;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

/**
 * GROID: his ChunkMapTrackedEntityMixin. A player sees the worm (head, segments, lasers, fireballs, the ritual) out to its full tracking range, not cut at the
 * server's view distance: the body is hundreds of blocks long. {@code m_140497_} is updatePlayer and {@code f_140472_} the tracked entity in the game's own names.
 * The entity is read by reflection, not a @Shadow: the field is package-private, and Mixin refuses an alias onto a non-private field (0.159.0-0.159.1's crash).
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class DogTrackingMixin {
    private static Field groid$entity;

    @Redirect(method = {"m_140497_", "updatePlayer"}, at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"), remap = false, require = 1)
    private int groid$trackBeyondViewDistance(int range, int viewDistance) {
        if (DevourerBoot.active && DogEntityTracking.ignoresViewDistance(groid$entity())) return range;
        return Math.min(range, viewDistance);
    }

    private Entity groid$entity() {
        try {
            if (groid$entity == null) groid$entity = ObfuscationReflectionHelper.findField(((Object) this).getClass(), "f_140472_");
            return (Entity) groid$entity.get(this);
        } catch (Throwable e) {
            return null;
        }
    }
}
