package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the M3H effects the monsters use (the original's MhheavenandhellModMobEffects, cut down), as {@code groidcinematics:m3h_<original id>}. */
public final class M3hMobEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> TERRIFIED = REGISTRY.register("m3h_terrified", TerrifiedMobEffect::new);
    public static final RegistryObject<MobEffect> BLEEDING = REGISTRY.register("m3h_bleeding", BleedingMobEffect::new);
    public static final RegistryObject<MobEffect> GUARD_CRUSH = REGISTRY.register("m3h_guard_crush", GuardCrushMobEffect::new);
    public static final RegistryObject<MobEffect> STUN = REGISTRY.register("m3h_stun", StunMobEffect::new);
    public static final RegistryObject<MobEffect> INFURIATED = REGISTRY.register("m3h_infuriated", InfuriatedMobEffect::new);
    public static final RegistryObject<MobEffect> THEMELESS = REGISTRY.register("m3h_themeless", ThemelessMobEffect::new);
    public static final RegistryObject<MobEffect> PARALYZED = REGISTRY.register("m3h_paralyzed", ParalyzedMobEffect::new);

    private M3hMobEffects() {}
}
