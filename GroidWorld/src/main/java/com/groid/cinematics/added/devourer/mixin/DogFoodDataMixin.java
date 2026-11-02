package com.groid.cinematics.added.devourer.mixin;

import com.groid.cinematics.added.devourer.DevourerBoot;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * GROID: his FoodDataMixin. Devoured Vitality seals natural regeneration: a full stomach heals nothing while it lasts. {@code m_38710_} is FoodData.tick and
 * {@code m_5634_} Player.heal in the game's own names; one of the two redirects applies (the built jar, the dev client).
 */
@Mixin(FoodData.class)
public abstract class DogFoodDataMixin {
    @Redirect(method = "m_38710_", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_5634_(F)V"), remap = false, require = 0)
    private void groid$sealRegen(Player player, float amount) {
        groid$heal(player, amount);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V"), remap = false, require = 0)
    private void groid$sealRegenDev(Player player, float amount) {
        groid$heal(player, amount);
    }

    private static void groid$heal(Player player, float amount) {
        if (DevourerBoot.active && player.hasEffect(ModEffects.DEVOURED_VITALITY.get())) return;
        player.heal(amount);
    }
}
