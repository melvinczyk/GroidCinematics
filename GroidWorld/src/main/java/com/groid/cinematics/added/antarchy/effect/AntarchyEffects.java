package com.groid.cinematics.added.antarchy.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the four Antarchy effects the ported mobs inflict, as {@code groidcinematics:antarchy_<id>} (the original's AntarchyForgeMisc, cut down). */
public final class AntarchyEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");

    public static final RegistryObject<MobEffect> DREAD = REGISTRY.register("antarchy_dread", DreadMobEffect::new);
    public static final RegistryObject<MobEffect> PARALYZED = REGISTRY.register("antarchy_paralyzed", ParalyzedMobEffect::new);
    public static final RegistryObject<MobEffect> ROYAL_VITALITY_PENALTY = REGISTRY.register("antarchy_royal_vitality_penalty", RoyalVitalityPenaltyEffect::new);
    public static final RegistryObject<MobEffect> GOOPED = REGISTRY.register("antarchy_gooped", GoopedMobEffect::new);

    private AntarchyEffects() {}
}
