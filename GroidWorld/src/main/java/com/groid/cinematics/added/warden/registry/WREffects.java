package com.groid.cinematics.added.warden.registry;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WREffects {
   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "groidcinematics");
   public static final RegistryObject<MobEffect> SCULK_DAZE = EFFECTS.register("wr_sculk_daze", () -> new MobEffect(MobEffectCategory.HARMFUL, 940644) {
      });

   private WREffects() {
   }
}
