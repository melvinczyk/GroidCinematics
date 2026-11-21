package com.groid.cinematics.compat.vzling.wraith.init;

import com.groid.cinematics.compat.vzling.wraith.effect.BrokenBoneEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: their ModEffect cut to Broken Bone, which his mace inflicts. */
public final class ModEffect {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> BROKEN_BONE = MOB_EFFECTS.register("broken_bone", BrokenBoneEffect::new);

    private ModEffect() {}
}
