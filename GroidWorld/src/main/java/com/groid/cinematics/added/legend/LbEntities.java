package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.entity.BedrockSkull;
import com.groid.cinematics.added.legend.entity.DreadSkeletonEntity;
import com.groid.cinematics.added.legend.entity.Entity303MinionEntity;
import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.groid.cinematics.added.legend.entity.NaeusGraspEntity;
import com.groid.cinematics.added.legend.entity.boss.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Legendary Bosses entity types (the original's ModEntityTypes), as {@code groidcinematics:lb_<original id>}. */
public final class LbEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<HerobrineEntity>> HEROBRINE = REGISTRY.register("lb_herobrine", () -> Builder.of(HerobrineEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_herobrine"));
    public static final RegistryObject<EntityType<Entity303Entity>> ENTITY_303 = REGISTRY.register("lb_entity_303", () -> Builder.of(Entity303Entity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_entity_303"));
    public static final RegistryObject<EntityType<Entity303MinionEntity>> ENTITY_303_CLONE = REGISTRY.register("lb_entity_303_clone", () -> Builder.of(Entity303MinionEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_entity_303_clone"));
    public static final RegistryObject<EntityType<Entity303MinionEntity>> ENTITY_303_MINI = REGISTRY.register("lb_entity_303_mini", () -> Builder.of(Entity303MinionEntity::new, MobCategory.MONSTER).sized(0.35F, 0.98F).fireImmune().clientTrackingRange(64).build("lb_entity_303_mini"));
    public static final RegistryObject<EntityType<NullEntity>> NULL = REGISTRY.register("lb_null", () -> Builder.of(NullEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_null"));
    public static final RegistryObject<EntityType<NotchEntity>> NOTCH = REGISTRY.register("lb_notch", () -> Builder.of(NotchEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_notch"));
    public static final RegistryObject<EntityType<NaeusEntity>> NAEUS = REGISTRY.register("lb_naeus", () -> Builder.of(NaeusEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).fireImmune().clientTrackingRange(64).build("lb_naeus"));
    public static final RegistryObject<EntityType<BlackBoneEntity>> BLACKBONE = REGISTRY.register("lb_blackbone", () -> Builder.of(BlackBoneEntity::new, MobCategory.MONSTER).sized(1.5F, 2.9F).fireImmune().clientTrackingRange(64).build("lb_blackbone"));
    public static final RegistryObject<EntityType<DreadSkeletonEntity>> DREAD_SKELETON = REGISTRY.register("lb_dread_skeleton", () -> Builder.of(DreadSkeletonEntity::new, MobCategory.MONSTER).sized(0.6F, 1.99F).clientTrackingRange(8).build("lb_dread_skeleton"));
    public static final RegistryObject<EntityType<NaeusGraspEntity>> NAEUS_GRASP = REGISTRY.register("lb_naeus_grasp", () -> Builder.<NaeusGraspEntity>of(NaeusGraspEntity::new, MobCategory.MISC).sized(0.7F, 0.7F).fireImmune().noSummon().clientTrackingRange(10).updateInterval(1).build("lb_naeus_grasp"));
    public static final RegistryObject<EntityType<BedrockSkull>> BEDROCK_SKULL = REGISTRY.register("lb_bedrock_skull", () -> Builder.<BedrockSkull>of(BedrockSkull::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10).build("lb_bedrock_skull"));
    public static final RegistryObject<EntityType<MonumentStatueEntity>> MONUMENT_STATUE = REGISTRY.register("lb_monument_statue", () -> Builder.<MonumentStatueEntity>of(MonumentStatueEntity::new, MobCategory.MISC).sized(0.9F, 2.9F).fireImmune().clientTrackingRange(10).updateInterval(20).build("lb_monument_statue"));

    private LbEntities() {}

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(HEROBRINE.get(), HerobrineEntity.createAttributes().build());
        e.put(ENTITY_303.get(), Entity303Entity.createAttributes().build());
        e.put(ENTITY_303_CLONE.get(), Entity303MinionEntity.createCloneAttributes().build());
        e.put(ENTITY_303_MINI.get(), Entity303MinionEntity.createMiniAttributes().build());
        e.put(NULL.get(), NullEntity.createAttributes().build());
        e.put(NOTCH.get(), NotchEntity.createAttributes().build());
        e.put(NAEUS.get(), NaeusEntity.createAttributes().build());
        e.put(NAEUS_GRASP.get(), NaeusGraspEntity.createAttributes().build());
        e.put(BLACKBONE.get(), BlackBoneEntity.createAttributes().build());
        e.put(DREAD_SKELETON.get(), DreadSkeletonEntity.createAttributes().build());
    }
}
