package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Unnamed Monster entity types we port (the original's UnnamedMonsterModEntities, cut to the Beast picks, their two variants and what their AI spawns), as {@code groidcinematics:um_<original id>}. */
public final class UmEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<AnjanathEntity>> ANJANATH = register("anjanath", EntityType.Builder.<AnjanathEntity>of(AnjanathEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(AnjanathEntity::new).fireImmune().sized(3.3F, 7.0F));
    public static final RegistryObject<EntityType<BarrothEntity>> BARROTH = register("barroth", EntityType.Builder.<BarrothEntity>of(BarrothEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BarrothEntity::new).sized(3.3F, 5.1F));
    public static final RegistryObject<EntityType<JadeBarrothEntity>> JADE_BARROTH = register("jade_barroth", EntityType.Builder.<JadeBarrothEntity>of(JadeBarrothEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(JadeBarrothEntity::new).sized(3.3F, 5.1F));
    public static final RegistryObject<EntityType<GreatGirrosEntity>> GREAT_GIRROS = register("great_girros", EntityType.Builder.<GreatGirrosEntity>of(GreatGirrosEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(GreatGirrosEntity::new).sized(2.8F, 3.9F));
    public static final RegistryObject<EntityType<GirrosEntity>> GIRROS = register("girros", EntityType.Builder.<GirrosEntity>of(GirrosEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(GirrosEntity::new).sized(1.6F, 2.1F));
    public static final RegistryObject<EntityType<GreatJagrasEntity>> GREAT_JAGRAS = register("great_jagras", EntityType.Builder.<GreatJagrasEntity>of(GreatJagrasEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(GreatJagrasEntity::new).sized(3.3F, 4.0F));
    public static final RegistryObject<EntityType<JyuratodusEntity>> JYURATODUS = register("jyuratodus", EntityType.Builder.<JyuratodusEntity>of(JyuratodusEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(JyuratodusEntity::new).sized(3.5F, 5.2F));
    public static final RegistryObject<EntityType<RathalosEntity>> RATHALOS = register("rathalos", EntityType.Builder.<RathalosEntity>of(RathalosEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(RathalosEntity::new).fireImmune().sized(4.0F, 4.9F));
    public static final RegistryObject<EntityType<ZinogreEntity>> ZINOGRE = register("zinogre", EntityType.Builder.<ZinogreEntity>of(ZinogreEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ZinogreEntity::new).sized(3.7F, 4.4F));
    public static final RegistryObject<EntityType<StygianZinogreEntity>> STYGIAN_ZINOGRE = register("stygian_zinogre", EntityType.Builder.<StygianZinogreEntity>of(StygianZinogreEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(StygianZinogreEntity::new).sized(3.7F, 4.4F));
    public static final RegistryObject<EntityType<GreatGirrosSpitEntity>> GREAT_GIRROS_SPIT = register("great_girros_spit", EntityType.Builder.<GreatGirrosSpitEntity>of(GreatGirrosSpitEntity::new, MobCategory.MISC).setCustomClientFactory(GreatGirrosSpitEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.8F, 0.8F));
    public static final RegistryObject<EntityType<JadeBarrothSnowballEntity>> JADE_BARROTH_SNOWBALL = register("jade_barroth_snowball", EntityType.Builder.<JadeBarrothSnowballEntity>of(JadeBarrothSnowballEntity::new, MobCategory.MISC).setCustomClientFactory(JadeBarrothSnowballEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.6F, 0.6F));

    private UmEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, EntityType.Builder<T> b) {
        return REGISTRY.register("um_" + id, () -> b.build("um_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(ANJANATH.get(), AnjanathEntity.createAttributes().build());
        e.put(BARROTH.get(), BarrothEntity.createAttributes().build());
        e.put(JADE_BARROTH.get(), JadeBarrothEntity.createAttributes().build());
        e.put(GREAT_GIRROS.get(), GreatGirrosEntity.createAttributes().build());
        e.put(GIRROS.get(), GirrosEntity.createAttributes().build());
        e.put(GREAT_JAGRAS.get(), GreatJagrasEntity.createAttributes().build());
        e.put(JYURATODUS.get(), JyuratodusEntity.createAttributes().build());
        e.put(RATHALOS.get(), RathalosEntity.createAttributes().build());
        e.put(ZINOGRE.get(), ZinogreEntity.createAttributes().build());
        e.put(STYGIAN_ZINOGRE.get(), StygianZinogreEntity.createAttributes().build());
    }
}
