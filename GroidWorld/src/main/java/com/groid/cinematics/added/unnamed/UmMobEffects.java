package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Unnamed Monster effects the monsters' hits give (the original's UnnamedMonsterModMobEffects, cut down), as {@code groidcinematics:um_<original id>}. */
public final class UmMobEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> PARALYSIS = REGISTRY.register("um_paralysis", ParalysisMobEffect::new);
    public static final RegistryObject<MobEffect> MUDDY = REGISTRY.register("um_muddy", MuddyMobEffect::new);
    public static final RegistryObject<MobEffect> WATERBLIGHT = REGISTRY.register("um_waterblight", WaterblightMobEffect::new);
    public static final RegistryObject<MobEffect> FIREBLIGHT = REGISTRY.register("um_fireblight", FireblightMobEffect::new);
    public static final RegistryObject<MobEffect> THUNDERBLIGHT = REGISTRY.register("um_thunderblight", ThunderblightMobEffect::new);
    public static final RegistryObject<MobEffect> SNOWMAN = REGISTRY.register("um_snowman", SnowmanMobEffect::new);
    public static final RegistryObject<MobEffect> ICEBLIGHT = REGISTRY.register("um_iceblight", IceblightMobEffect::new);
    public static final RegistryObject<MobEffect> DRAGONBLIGHT = REGISTRY.register("um_dragonblight", DragonblightMobEffect::new);
    public static final RegistryObject<MobEffect> TEMPER_STATE = REGISTRY.register("um_temper_state", TemperStateMobEffect::new);

    private UmMobEffects() {}
}
