package com.groid.cinematics.added.devourer.registry;

import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.entity.DraconicSoulFragmentEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogFireballEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import com.groid.cinematics.added.devourer.entity.segment.DevourerTailEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<DevourerHeadEntity>> HEAD = ENTITY_TYPES.register("devourer_head", () -> EntityType.Builder.of(DevourerHeadEntity::new, (MobCategory)MobCategory.MONSTER).sized(5.5f, 5.5f).fireImmune().clientTrackingRange(30).updateInterval(1).build("devourer_head"));
    public static final RegistryObject<EntityType<DevourerSegmentEntity>> SEGMENT = ENTITY_TYPES.register("devourer_segment", () -> EntityType.Builder.of(DevourerSegmentEntity::new, (MobCategory)MobCategory.MISC).sized(4.5f, 4.5f).fireImmune().noSave().clientTrackingRange(30).updateInterval(1).build("devourer_segment"));
    public static final RegistryObject<EntityType<DevourerTailEntity>> TAIL = ENTITY_TYPES.register("devourer_tail", () -> EntityType.Builder.of(DevourerTailEntity::new, (MobCategory)MobCategory.MISC).sized(4.5f, 4.5f).fireImmune().noSave().clientTrackingRange(30).updateInterval(1).build("devourer_tail"));
    public static final RegistryObject<EntityType<DogLaserVolleyEntity>> VOLLEY = ENTITY_TYPES.register("devourer_laser_volley", () -> EntityType.Builder.of(DogLaserVolleyEntity::new, (MobCategory)MobCategory.MISC).sized(0.5f, 0.5f).noSave().fireImmune().clientTrackingRange(10).updateInterval(1).build("laser_volley"));
    public static final RegistryObject<EntityType<DogFireballEntity>> FIREBALL = ENTITY_TYPES.register("devourer_fireball", () -> EntityType.Builder.of(DogFireballEntity::new, (MobCategory)MobCategory.MISC).sized(4.8f, 4.8f).noSave().fireImmune().clientTrackingRange(8).updateInterval(2).build("fireball"));
    public static final RegistryObject<EntityType<CosmicWormRitualEntity>> RITUAL = ENTITY_TYPES.register("cosmic_worm_ritual", () -> EntityType.Builder.of(CosmicWormRitualEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 0.6f).noSave().fireImmune().clientTrackingRange(30).updateInterval(1).build("cosmic_worm_ritual"));
    public static final RegistryObject<EntityType<DraconicSoulFragmentEntity>> SOUL_FRAGMENT = ENTITY_TYPES.register("draconic_soul_fragment", () -> EntityType.Builder.of(DraconicSoulFragmentEntity::new, (MobCategory)MobCategory.MISC).sized(0.5f, 0.5f).fireImmune().clientTrackingRange(16).updateInterval(3).build("draconic_soul_fragment"));

    public static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType)HEAD.get(), DevourerHeadEntity.createAttributes().build());
        event.put((EntityType)SEGMENT.get(), DevourerSegmentEntity.createAttributes().build());
        event.put((EntityType)TAIL.get(), DevourerSegmentEntity.createAttributes().build());
    }
}

