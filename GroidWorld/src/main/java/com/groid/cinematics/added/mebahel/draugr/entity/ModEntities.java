package com.groid.cinematics.added.mebahel.draugr.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.BlockScanEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrArcherEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrScourgeEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrWightEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.SkeletonWarriorHeadEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.EbonyArrowEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FireboltEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostSpikeEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostbiteProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModEntities {
   public static final EntityType<EbonyArrowEntity> EBONY_ARROW = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "ebony_arrow"), FabricEntityTypeBuilder.create(MobCategory.MISC, EbonyArrowEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(4).trackedUpdateRate(20).build());
   public static final EntityType<InfernalDraugrEntity> INFERNAL_DRAUGR = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "infernal_draugr"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, InfernalDraugrEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<FlameAtronachEntity> FLAME_ATRONACH = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "flame_atronach"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, FlameAtronachEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.99F)).build());
   public static final EntityType<BlockScanEntity> BLOCK_SCAN_ENTITY = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "block_scan_entity"), FabricEntityTypeBuilder.create(MobCategory.MISC, BlockScanEntity::new).dimensions(EntityDimensions.fixed(0.75F, 1.0F)).build());
   public static final EntityType<DraugrOverlordEntity> DRAUGR_OVERLORD = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_overlord"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DraugrOverlordEntity::new).dimensions(EntityDimensions.fixed(0.8F, 2.99F)).build());
   public static final EntityType<SkeletonWarriorHeadEntity> SKELETON_WARRIOR_HEAD = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "skeleton_warrior_head"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, SkeletonWarriorHeadEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).build());
   public static final EntityType<SkeletonWarriorEntity> SKELETON_WARRIOR = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "skeleton_warrior"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, SkeletonWarriorEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<DraugrScourgeEntity> DRAUGR_SCOURGE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_scourge"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DraugrScourgeEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<DraugrWightEntity> DRAUGR_WIGHT = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_wight"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DraugrWightEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<DraugrArcherEntity> DRAUGR_ARCHER = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr_archer"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DraugrArcherEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<DraugrEntity> DRAUGR = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "draugr"), FabricEntityTypeBuilder.create(MobCategory.MONSTER, DraugrEntity::new).dimensions(EntityDimensions.fixed(0.65F, 1.99F)).build());
   public static final EntityType<FrostSpikeEntity> FROST_SPIKE_PROJECTILE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "frost_spike_projectile"), FabricEntityTypeBuilder.create(MobCategory.MISC, FrostSpikeEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).build());
   public static final EntityType<FireboltEntity> FIREBOLT_PROJECTILE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "firebolt_projectile"), FabricEntityTypeBuilder.create(MobCategory.MISC, FireboltEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).build());
   public static final EntityType<FrostbiteProjectileEntity> FROSTBITE_PROJECTILE = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "frostbite_projectile"), FabricEntityTypeBuilder.create(MobCategory.MISC, FrostbiteProjectileEntity::new).dimensions(EntityDimensions.fixed(1.25F, 0.75F)).build());
}
