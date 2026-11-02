package com.groid.cinematics.added.infinitygolem.init;

import com.groid.cinematics.added.infinitygolem.entity.InfinityGolemEntity;
import com.groid.cinematics.added.infinitygolem.entity.MagmaBlastEntity;
import com.groid.cinematics.added.infinitygolem.entity.ShockwaveEntity;
import com.groid.cinematics.added.infinitygolem.entity.TestOneEntity;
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

public class InfinitygolemModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<InfinityGolemEntity>> INFINITY_GOLEM = InfinitygolemModEntities.register("infinity_golem", EntityType.Builder.<InfinityGolemEntity>of(InfinityGolemEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new InfinityGolemEntity(spawnEntity, world)).fireImmune().sized(3.0f, 5.0f));
    public static final RegistryObject<EntityType<TestOneEntity>> TEST_ONE = InfinitygolemModEntities.register("infinity_golem_test_one", EntityType.Builder.<TestOneEntity>of(TestOneEntity::new, (MobCategory)MobCategory.MISC).setCustomClientFactory((spawnEntity, world) -> new TestOneEntity(spawnEntity, world)).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));
    public static final RegistryObject<EntityType<ShockwaveEntity>> SHOCKWAVE = InfinitygolemModEntities.register("infinity_golem_shockwave", EntityType.Builder.<ShockwaveEntity>of(ShockwaveEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new ShockwaveEntity(spawnEntity, world)).sized(0.0f, 0.0f));
    public static final RegistryObject<EntityType<MagmaBlastEntity>> MAGMA_BLAST = InfinitygolemModEntities.register("infinity_golem_magma_blast", EntityType.Builder.<MagmaBlastEntity>of(MagmaBlastEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory((spawnEntity, world) -> new MagmaBlastEntity(spawnEntity, world)).sized(0.0f, 0.0f));

    private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryname, () -> entityTypeBuilder.build("groidcinematics:" + registryname));
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            InfinityGolemEntity.init();
            ShockwaveEntity.init();
            MagmaBlastEntity.init();
        });
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType)INFINITY_GOLEM.get(), InfinityGolemEntity.createAttributes().build());
        event.put((EntityType)SHOCKWAVE.get(), ShockwaveEntity.createAttributes().build());
        event.put((EntityType)MAGMA_BLAST.get(), MagmaBlastEntity.createAttributes().build());
    }
}

