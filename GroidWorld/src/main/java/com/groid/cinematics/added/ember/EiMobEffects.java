package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.potion.BlizzardBlindnessPotionEffectMobEffect;
import com.groid.cinematics.added.ember.potion.CryoEffectMobEffect;
import com.groid.cinematics.added.ember.potion.EternalFlameMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Ember and Icicle effects the two bosses give (Cryo from the Ice Sentinel, Eternal Flame from the Fire Gargoyle), as {@code groidcinematics:ei_<original id>}. */
public final class EiMobEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> ETERNAL_FLAME = REGISTRY.register("ei_eternal_flame", EternalFlameMobEffect::new);
    public static final RegistryObject<MobEffect> CRYO_EFFECT = REGISTRY.register("ei_cryo_effect", CryoEffectMobEffect::new);
    public static final RegistryObject<MobEffect> BLIZZARD_BLINDNESS_POTION_EFFECT = REGISTRY.register("ei_blizzard_blindness_potion_effect", BlizzardBlindnessPotionEffectMobEffect::new);

    private EiMobEffects() {}
}
