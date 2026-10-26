package com.groid.cinematics.dragon.mixin;

import com.groid.cinematics.dragon.DragonParts;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After the dragon's own tick (which places its hit parts for the game's dragon): onto the bbv body. {@code m_8107_} is aiStep in the game's build. */
@Mixin(EnderDragon.class)
public abstract class EnderDragonPartsMixin {
    @Inject(method = {"m_8107_", "aiStep"}, at = @At("TAIL"), remap = false, require = 1)
    private void groid$fitParts(CallbackInfo ci) {
        DragonParts.fit((EnderDragon) (Object) this);
    }
}
