package com.groid.cinematics.added.soulslike.nightlord.entity;

import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.effect.EffectEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<NightLordEntity>> NIGHT_LORD = ENTITY_TYPES.register("nightlord", () -> EntityType.Builder.of(NightLordEntity::new, (MobCategory)MobCategory.MONSTER).sized(1.2f, 6.4f).fireImmune().setUpdateInterval(1).setTrackingRange(10).build("nightlord"));
    public static final RegistryObject<EntityType<EffectEntity>> VISUAL_EFFECT = ENTITY_TYPES.register("nightlord_effect", () -> EntityType.Builder.of(EffectEntity::new, (MobCategory)MobCategory.MISC).sized(0.5f, 0.5f).noSummon().fireImmune().setTrackingRange(8).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false).build("nightlord_effect"));
}

