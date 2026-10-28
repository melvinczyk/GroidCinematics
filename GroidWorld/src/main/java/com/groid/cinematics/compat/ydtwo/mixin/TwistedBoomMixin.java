package com.groid.cinematics.compat.ydtwo.mixin;

import com.groid.cinematics.compat.ydtwo.twisted.TwistedFx;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yd2.client.visual.TwistedWardenSonicBoomVisuals;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/**
 * Its own sonic boom, bigger: the mod draws the beam (windup, blast, rings) from its mouth, and here it is drawn again with the matrix
 * scaled about the mouth by {@link TwistedFx#BOOM_SCALE}. The method is the mod's own and runs unchanged, only under another matrix. (The
 * two flanking beams are {@code TwistedBoomFx}, a copy of its blast.)
 */
@Mixin(value = TwistedWardenSonicBoomVisuals.class, remap = false)
public abstract class TwistedBoomMixin {
    private static boolean groid$again;
    private static Method groid$draw;

    @Inject(method = "renderEffect", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void groid$bigger(ClientLevel level, TwistedWardenEntity e, Vec3 origin, double reach, @Coerce Object effect, float secs, float partial, Vec3 cam,
                                     VertexConsumer vc, Matrix4f pose, CallbackInfo ci) {
        if (groid$again) return;
        try {
            if (groid$draw == null) {
                for (Method m : TwistedWardenSonicBoomVisuals.class.getDeclaredMethods()) if (m.getName().equals("renderEffect")) groid$draw = m;
                groid$draw.setAccessible(true);
            }
        } catch (RuntimeException ex) {
            return;  // the mod changed under us: its own beam
        }
        groid$again = true;
        try {
            Vec3 o = origin.subtract(cam);
            Matrix4f m = new Matrix4f(pose).translate((float) o.x, (float) o.y, (float) o.z).scale(TwistedFx.BOOM_SCALE).translate((float) -o.x, (float) -o.y, (float) -o.z);
            groid$draw.invoke(null, level, e, origin, reach, effect, secs, partial, cam, vc, m);
            ci.cancel();
        } catch (ReflectiveOperationException ex) {
            // drawn plain by the mod itself
        } finally {
            groid$again = false;
        }
    }
}
