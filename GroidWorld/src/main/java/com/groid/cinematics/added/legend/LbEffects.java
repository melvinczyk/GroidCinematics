package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.effect.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the legends' effects (the original's ModEffects), as {@code groidcinematics:lb_<original id>}. */
public final class LbEffects {
    static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> GROUNDED = REGISTRY.register("lb_grounded", GroundedMobEffect::new);
    public static final RegistryObject<MobEffect> BOUND = REGISTRY.register("lb_bound", BoundMobEffect::new);
    public static final RegistryObject<MobEffect> ERASED = REGISTRY.register("lb_erased", ErasedMobEffect::new);
    public static final RegistryObject<MobEffect> SOUL_BURN = REGISTRY.register("lb_soul_burn", SoulBurnMobEffect::new);
    public static final RegistryObject<MobEffect> SCORCH = REGISTRY.register("lb_scorch", ScorchMobEffect::new);
    public static final RegistryObject<MobEffect> DEEP_WOUND = REGISTRY.register("lb_deep_wound", DeepWoundMobEffect::new);

    private LbEffects() {}
}
