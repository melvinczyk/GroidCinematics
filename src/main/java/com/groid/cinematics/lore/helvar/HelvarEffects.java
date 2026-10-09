package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** An effect with no effect: the way the client learns a mob carries Helvar's banner (effects are synced to every client). */
public final class HelvarEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GroidCinematics.MOD_ID);
    public static final RegistryObject<MobEffect> BANNER = EFFECTS.register("helvar_banner", () -> new MobEffect(MobEffectCategory.NEUTRAL, 0x1A2238) {});

    private HelvarEffects() {}
}
