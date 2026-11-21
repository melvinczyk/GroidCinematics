package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Call From The Depth entity types we port (the original's CallfromthedepthModEntities, cut to the Agony Soul, the Marble Guardian, the Deep Darkest Spawn and what they call), as {@code groidcinematics:cf_<original id>}. The Marble Guardian's original id is {@code injured_ancient_guard}. */
public final class CfEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<AgonysoulEntity>> AGONYSOUL = register("agonysoul", EntityType.Builder.<AgonysoulEntity>of(AgonysoulEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(AgonysoulEntity::new).fireImmune().sized(0.6F, 1.2F));
    public static final RegistryObject<EntityType<DeepdarkestspawnEntity>> DEEPDARKESTSPAWN = register("deepdarkestspawn", EntityType.Builder.<DeepdarkestspawnEntity>of(DeepdarkestspawnEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(DeepdarkestspawnEntity::new).fireImmune().sized(1.8F, 2.7F));
    public static final RegistryObject<EntityType<DeepdarkestspwansecondphaseEntity>> DEEPDARKESTSPWANSECONDPHASE = register("deepdarkestspwansecondphase", EntityType.Builder.<DeepdarkestspwansecondphaseEntity>of(DeepdarkestspwansecondphaseEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(DeepdarkestspwansecondphaseEntity::new).fireImmune().sized(1.8F, 2.7F));
    public static final RegistryObject<EntityType<InjuredmarbleguardEntity>> INJURED_ANCIENT_GUARD = register("injured_ancient_guard", EntityType.Builder.<InjuredmarbleguardEntity>of(InjuredmarbleguardEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(InjuredmarbleguardEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<MarbleguardshieldEntity>> MARBLEGUARDSHIELD = register("marbleguardshield", EntityType.Builder.<MarbleguardshieldEntity>of(MarbleguardshieldEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(MarbleguardshieldEntity::new).fireImmune().sized(2.3F, 2.3F));
    public static final RegistryObject<EntityType<MarbleguardshieldrepairEntity>> MARBLEGUARDSHIELDREPAIR = register("marbleguardshieldrepair", EntityType.Builder.<MarbleguardshieldrepairEntity>of(MarbleguardshieldrepairEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(MarbleguardshieldrepairEntity::new).fireImmune().sized(2.3F, 2.3F));
    public static final RegistryObject<EntityType<JawsEntity>> JAWS = register("jaws", EntityType.Builder.<JawsEntity>of(JawsEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(JawsEntity::new).fireImmune().sized(1.5F, 2.0F));
    public static final RegistryObject<EntityType<ShelterdespairEntity>> SHELTERDESPAIR = register("shelterdespair", EntityType.Builder.<ShelterdespairEntity>of(ShelterdespairEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ShelterdespairEntity::new).fireImmune().sized(0.1F, 0.1F));
    public static final RegistryObject<EntityType<SheltervenomEntity>> SHELTERVENOM = register("sheltervenom", EntityType.Builder.<SheltervenomEntity>of(SheltervenomEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(SheltervenomEntity::new).fireImmune().sized(0.1F, 0.1F));

    private CfEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, EntityType.Builder<T> b) {
        return REGISTRY.register("cf_" + id, () -> b.build("cf_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(AGONYSOUL.get(), AgonysoulEntity.createAttributes().build());
        e.put(DEEPDARKESTSPAWN.get(), DeepdarkestspawnEntity.createAttributes().build());
        e.put(DEEPDARKESTSPWANSECONDPHASE.get(), DeepdarkestspwansecondphaseEntity.createAttributes().build());
        e.put(INJURED_ANCIENT_GUARD.get(), InjuredmarbleguardEntity.createAttributes().build());
        e.put(MARBLEGUARDSHIELD.get(), MarbleguardshieldEntity.createAttributes().build());
        e.put(MARBLEGUARDSHIELDREPAIR.get(), MarbleguardshieldrepairEntity.createAttributes().build());
        e.put(JAWS.get(), JawsEntity.createAttributes().build());
        e.put(SHELTERDESPAIR.get(), ShelterdespairEntity.createAttributes().build());
        e.put(SHELTERVENOM.get(), SheltervenomEntity.createAttributes().build());
    }
}
