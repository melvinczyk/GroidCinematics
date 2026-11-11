package com.groid.cinematics.added.mebahel.dwarven.entity;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.SteamProjectileEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModEntities {
   public static final EntityType<DwarvenArrowEntity> DWARVEN_ARROW = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_arrow"), FabricEntityTypeBuilder.create(MobCategory.MISC, DwarvenArrowEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(4).trackedUpdateRate(20).build());
   public static final EntityType<DwemerSphereEntity> DWARVEN_SPHERE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_sphere"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DwemerSphereEntity::new).dimensions(EntityDimensions.fixed(0.75F, 1.99F)).build());
   public static final EntityType<DwemerCenturionEntity> DWARVEN_CENTURION = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_centurion"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DwemerCenturionEntity::new).dimensions(EntityDimensions.fixed(1.75F, 3.99F)).build());
   public static final EntityType<DwemerSpiderGuardianEntity> DWARVEN_SPIDER_GUARDIAN = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_spider_guardian"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DwemerSpiderGuardianEntity::new).dimensions(EntityDimensions.fixed(0.99F, 1.25F)).build());
   public static final EntityType<DwemerSpiderEntity> DWARVEN_SPIDER = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "dwarven_spider"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DwemerSpiderEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.0F)).build());
   public static final EntityType<SteamProjectileEntity> STEAM_PROJECTILE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "steam_projectile"), FabricEntityTypeBuilder.create(MobCategory.MISC, SteamProjectileEntity::new).dimensions(EntityDimensions.fixed(1.0F, 1.0F)).build());
}
