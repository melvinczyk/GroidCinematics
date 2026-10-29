package com.groid.cinematics.core.caps.mixin;

import com.groid.cinematics.core.caps.DamageCapMath;
import com.groid.cinematics.core.caps.DamageCaps;
import com.groid.cinematics.boss.BossFights;
import com.groid.cinematics.boss.BossRoster;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Every loss of a living thing's health ends in setHealth: for the capped bosses, the new value is raised so the drop fits the caps; then a
 * tracked boss's fight counts what it really lost ({@code boss.BossFights}).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityCapMixin {
    @Unique private DamageCapMath.Window groid$window;

    /** {@code m_21153_} is setHealth in the game's own names; {@code setHealth} in the dev client's. */
    @ModifyVariable(method = {"m_21153_", "setHealth"}, at = @At("HEAD"), argsOnly = true, remap = false, require = 1)
    private float groid$capTheDrop(float asked) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) return asked;
        float to = asked;
        if (DamageCaps.isCapped(self.getType()) && !DamageCaps.scripted()) {
            if (groid$window == null) groid$window = new DamageCapMath.Window();
            to = DamageCaps.limit(self, asked, groid$window);
        }
        if (BossRoster.tracked(self.getType())) BossFights.health(self, to);
        return to;
    }
}
