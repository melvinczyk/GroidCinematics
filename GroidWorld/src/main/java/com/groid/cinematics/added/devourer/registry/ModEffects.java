package com.groid.cinematics.added.devourer.registry;

import com.groid.cinematics.added.devourer.effect.CosmicFlameEffect;
import com.groid.cinematics.added.devourer.effect.DevouredVitalityEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, (String)"groidcinematics");
    public static final RegistryObject<MobEffect> COSMIC_FLAME = EFFECTS.register("cosmic_flame", CosmicFlameEffect::new);
    public static final RegistryObject<MobEffect> DEVOURED_VITALITY = EFFECTS.register("devoured_vitality", DevouredVitalityEffect::new);

    private ModEffects() {
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }
}

