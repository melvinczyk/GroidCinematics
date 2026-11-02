/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraftforge.event.entity.EntityAttributeCreationEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.groid.cinematics.added.mechmonstrosity.init;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA03Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosity02Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class MechmonstrosityModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<MechMonstrosityEntity>> MECH_MONSTROSITY = MechmonstrosityModEntities.register("mech_monstrosity", EntityType.Builder.<MechMonstrosityEntity>of(MechMonstrosityEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(100).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new MechMonstrosityEntity(spawnEntity, world)).fireImmune().sized(1.2f, 1.6f));
    public static final RegistryObject<EntityType<MBA03Entity>> MBA_03 = MechmonstrosityModEntities.register("mech_mba_03", EntityType.Builder.<MBA03Entity>of(MBA03Entity::new, (MobCategory)MobCategory.MISC).setCustomClientFactory((spawnEntity, world) -> new MBA03Entity(spawnEntity, world)).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));
    public static final RegistryObject<EntityType<RocketEntity>> ROCKET = MechmonstrosityModEntities.register("mech_rocket", EntityType.Builder.<RocketEntity>of(RocketEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new RocketEntity(spawnEntity, world)).fireImmune().sized(0.5f, 1.2f));
    public static final RegistryObject<EntityType<MBA05Entity>> MBA_05 = MechmonstrosityModEntities.register("mech_mba_05", EntityType.Builder.<MBA05Entity>of(MBA05Entity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new MBA05Entity(spawnEntity, world)).fireImmune().sized(0.5f, 0.5f));
    public static final RegistryObject<EntityType<MBA14Entity>> MBA_14 = MechmonstrosityModEntities.register("mech_mba_14", EntityType.Builder.<MBA14Entity>of(MBA14Entity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new MBA14Entity(spawnEntity, world)).fireImmune().sized(0.5f, 0.5f));
    public static final RegistryObject<EntityType<MechMonstrosity02Entity>> MECH_MONSTROSITY_02 = MechmonstrosityModEntities.register("mech_monstrosity_02", EntityType.Builder.<MechMonstrosity02Entity>of(MechMonstrosity02Entity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(100).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new MechMonstrosity02Entity(spawnEntity, world)).fireImmune().sized(1.2f, 1.6f));

    // GROID: the boss's new attacks are real entities (docs/THIRD_PARTY.md): the laser, the gatling round, the lightning arc and the EMP ring
    public static final RegistryObject<EntityType<com.groid.cinematics.added.mechmonstrosity.fx.MechBeamEntity>> MECH_BEAM = register("mech_beam", EntityType.Builder.<com.groid.cinematics.added.mechmonstrosity.fx.MechBeamEntity>of(com.groid.cinematics.added.mechmonstrosity.fx.MechBeamEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).fireImmune().clientTrackingRange(16).updateInterval(1));
    public static final RegistryObject<EntityType<com.groid.cinematics.added.mechmonstrosity.fx.MechBulletEntity>> MECH_BULLET = register("mech_bullet", EntityType.Builder.<com.groid.cinematics.added.mechmonstrosity.fx.MechBulletEntity>of(com.groid.cinematics.added.mechmonstrosity.fx.MechBulletEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(10).updateInterval(1).setShouldReceiveVelocityUpdates(true));
    public static final RegistryObject<EntityType<com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity>> MECH_ARC = register("mech_arc", EntityType.Builder.<com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity>of(com.groid.cinematics.added.mechmonstrosity.fx.MechArcEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(16).updateInterval(1));
    public static final RegistryObject<EntityType<com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity>> MECH_WAVE = register("mech_wave", EntityType.Builder.<com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity>of(com.groid.cinematics.added.mechmonstrosity.fx.MechWaveEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).fireImmune().clientTrackingRange(16).updateInterval(1));

    private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryname, () -> entityTypeBuilder.build("groidcinematics:" + registryname));
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            MechMonstrosityEntity.init();
            RocketEntity.init();
            MBA05Entity.init();
            MBA14Entity.init();
            MechMonstrosity02Entity.init();
        });
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType)MECH_MONSTROSITY.get(), MechMonstrosityEntity.createAttributes().build());
        event.put((EntityType)ROCKET.get(), RocketEntity.createAttributes().build());
        event.put((EntityType)MBA_05.get(), MBA05Entity.createAttributes().build());
        event.put((EntityType)MBA_14.get(), MBA14Entity.createAttributes().build());
        event.put((EntityType)MECH_MONSTROSITY_02.get(), MechMonstrosity02Entity.createAttributes().build());
    }
}

