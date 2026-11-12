package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Call From The Depth effects the bosses' hits give, as {@code groidcinematics:cf_<original id>}. */
public final class CfMobEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> ALIENTATION = REGISTRY.register("cf_alientation", AlientationMobEffect::new);
    public static final RegistryObject<MobEffect> VENOM = REGISTRY.register("cf_venom", VenomMobEffect::new);
    public static final RegistryObject<MobEffect> DESPAIR = REGISTRY.register("cf_despair", DespairMobEffect::new);
    public static final RegistryObject<MobEffect> ABYSS = REGISTRY.register("cf_abyss", AbyssMobEffect::new);

    private CfMobEffects() {}
}
