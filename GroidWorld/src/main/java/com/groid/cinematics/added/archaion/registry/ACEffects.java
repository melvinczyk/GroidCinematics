package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.effect.ArmorBreakEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ACEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECT = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
    public static final RegistryObject<MobEffect> ARMOR_BREAK = MOB_EFFECT.register("armor_break", () -> new ArmorBreakEffect(MobEffectCategory.HARMFUL, 0x4A4A4A));
}
