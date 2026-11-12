package com.groid.cinematics.added.morebosses;

import com.groid.cinematics.added.morebosses.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Lu's More Bosses and Mobs entity types we port (the original's MorebossesModEntities, cut to the Copper Monstrosity and what it spawns), as {@code groidcinematics:mb_<original id>}. */
public final class MbEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<CopperMonstrosityEntity>> COPPER_MONSTROSITY = register("copper_monstrosity", EntityType.Builder.<CopperMonstrosityEntity>of(CopperMonstrosityEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(CopperMonstrosityEntity::new).sized(4.5F, 5.2F));
    public static final RegistryObject<EntityType<OilEngineerEntity>> OIL_ENGINEER = register("oil_engineer", EntityType.Builder.<OilEngineerEntity>of(OilEngineerEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(OilEngineerEntity::new).sized(0.3F, 0.3F));
    public static final RegistryObject<EntityType<WindBurstEntity>> WIND_BURST = register("wind_burst", EntityType.Builder.<WindBurstEntity>of(WindBurstEntity::new, MobCategory.MISC).setCustomClientFactory(WindBurstEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.6F, 0.6F));
    public static final RegistryObject<EntityType<OilDropEntity>> OIL_DROP = register("oil_drop", EntityType.Builder.<OilDropEntity>of(OilDropEntity::new, MobCategory.MISC).setCustomClientFactory(OilDropEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));

    private MbEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, EntityType.Builder<T> b) {
        return REGISTRY.register("mb_" + id, () -> b.build("mb_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(COPPER_MONSTROSITY.get(), CopperMonstrosityEntity.createAttributes().build());
        e.put(OIL_ENGINEER.get(), OilEngineerEntity.createAttributes().build());
    }
}
