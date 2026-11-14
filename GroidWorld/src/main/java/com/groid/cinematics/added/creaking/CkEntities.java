package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: The Creaking Forest's entity types we port (the original's TheCreakingForestModEntities, cut to the Cruncher's fight and what it calls), as {@code groidcinematics:ck_<original id>}. */
public final class CkEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<CreakingEntity>> CREAKING = register("creaking", EntityType.Builder.<CreakingEntity>of(CreakingEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(90).setUpdateInterval(3).setCustomClientFactory(CreakingEntity::new).fireImmune().sized(0.5F, 2.0F));
    public static final RegistryObject<EntityType<LookEntityEntity>> LOOK_ENTITY = register("look_entity", EntityType.Builder.<LookEntityEntity>of(LookEntityEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(LookEntityEntity::new).fireImmune().sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<CreakingTallEntity>> CREAKING_TALL = register("creaking_tall", EntityType.Builder.<CreakingTallEntity>of(CreakingTallEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(90).setUpdateInterval(3).setCustomClientFactory(CreakingTallEntity::new).fireImmune().sized(0.5F, 2.4F));
    public static final RegistryObject<EntityType<CreakingHoldEntity>> CREAKING_HOLD = register("creaking_hold", EntityType.Builder.<CreakingHoldEntity>of(CreakingHoldEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(90).setUpdateInterval(3).setCustomClientFactory(CreakingHoldEntity::new).fireImmune().sized(0.5F, 1.1F));
    public static final RegistryObject<EntityType<CreakingbossEntity>> CREAKINGBOSS = register("creakingboss", EntityType.Builder.<CreakingbossEntity>of(CreakingbossEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CreakingbossEntity::new).fireImmune().sized(1.0F, 2.3F));
    public static final RegistryObject<EntityType<EmberFlyEntity>> AMBER_FLY = register("amber_fly", EntityType.Builder.<EmberFlyEntity>of(EmberFlyEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(EmberFlyEntity::new).sized(0.8F, 0.6F));
    public static final RegistryObject<EntityType<AmberentityEntity>> AMBERENTITY = register("amberentity", EntityType.Builder.<AmberentityEntity>of(AmberentityEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(AmberentityEntity::new).fireImmune().sized(0.1F, 0.1F));
    public static final RegistryObject<EntityType<LocatorentityEntity>> LOCATORENTITY = register("locatorentity", EntityType.Builder.<LocatorentityEntity>of(LocatorentityEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(LocatorentityEntity::new).fireImmune().sized(0.1F, 0.1F));
    public static final RegistryObject<EntityType<CreakingBossfightEntity>> CREAKING_BOSSFIGHT = register("creaking_bossfight", EntityType.Builder.<CreakingBossfightEntity>of(CreakingBossfightEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(CreakingBossfightEntity::new).fireImmune().sized(1.0F, 2.3F));
    public static final RegistryObject<EntityType<BossHitentityEntity>> BOSS_HITENTITY = register("boss_hitentity", EntityType.Builder.<BossHitentityEntity>of(BossHitentityEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BossHitentityEntity::new).fireImmune().sized(1.2F, 1.2F));
    public static final RegistryObject<EntityType<TheCruncherEntity>> THE_CRUNCHER = register("the_cruncher", EntityType.Builder.<TheCruncherEntity>of(TheCruncherEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(300).setUpdateInterval(3).setCustomClientFactory(TheCruncherEntity::new).fireImmune().sized(1.0F, 2.3F));

    private CkEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, EntityType.Builder<T> b) {
        return REGISTRY.register("ck_" + id, () -> b.build("ck_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(CREAKING.get(), CreakingEntity.createAttributes().build());
        e.put(LOOK_ENTITY.get(), LookEntityEntity.createAttributes().build());
        e.put(CREAKING_TALL.get(), CreakingTallEntity.createAttributes().build());
        e.put(CREAKING_HOLD.get(), CreakingHoldEntity.createAttributes().build());
        e.put(CREAKINGBOSS.get(), CreakingbossEntity.createAttributes().build());
        e.put(AMBER_FLY.get(), EmberFlyEntity.createAttributes().build());
        e.put(AMBERENTITY.get(), AmberentityEntity.createAttributes().build());
        e.put(LOCATORENTITY.get(), LocatorentityEntity.createAttributes().build());
        e.put(CREAKING_BOSSFIGHT.get(), CreakingBossfightEntity.createAttributes().build());
        e.put(BOSS_HITENTITY.get(), BossHitentityEntity.createAttributes().build());
        e.put(THE_CRUNCHER.get(), TheCruncherEntity.createAttributes().build());
    }
}
