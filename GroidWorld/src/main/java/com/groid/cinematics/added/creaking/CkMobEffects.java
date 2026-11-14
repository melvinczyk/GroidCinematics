package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: The Creaking Forest's effects the fight gives, as {@code groidcinematics:ck_<original id>}. */
public final class CkMobEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> HALUCINATION = REGISTRY.register("ck_halucination", HalucinationMobEffect::new);
    public static final RegistryObject<MobEffect> CONTAMINATION = REGISTRY.register("ck_contamination", ContaminationMobEffect::new);

    private CkMobEffects() {}
}
