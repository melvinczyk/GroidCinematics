package com.groid.cinematics.added.mebahel.draugr.entity;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.BlockScanEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.*;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.EbonyArrowEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FireboltEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostSpikeEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostbiteProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

/** GROID: the Draugr Invasion's entity types, as groidcinematics:mb_&lt;original id&gt;. Built when the entity-type registry fires (MebahelBoot). */
public class ModEntities {
   public static EntityType<EbonyArrowEntity> EBONY_ARROW;
   public static EntityType<InfernalDraugrEntity> INFERNAL_DRAUGR;
   public static EntityType<FlameAtronachEntity> FLAME_ATRONACH;
   public static EntityType<BlockScanEntity> BLOCK_SCAN_ENTITY;
   public static EntityType<DraugrOverlordEntity> DRAUGR_OVERLORD;
   public static EntityType<SkeletonWarriorHeadEntity> SKELETON_WARRIOR_HEAD;
   public static EntityType<SkeletonWarriorEntity> SKELETON_WARRIOR;
   public static EntityType<DraugrScourgeEntity> DRAUGR_SCOURGE;
   public static EntityType<DraugrWightEntity> DRAUGR_WIGHT;
   public static EntityType<DraugrArcherEntity> DRAUGR_ARCHER;
   public static EntityType<DraugrEntity> DRAUGR;
   public static EntityType<FrostSpikeEntity> FROST_SPIKE_PROJECTILE;
   public static EntityType<FireboltEntity> FIREBOLT_PROJECTILE;
   public static EntityType<FrostbiteProjectileEntity> FROSTBITE_PROJECTILE;

   private static <T extends net.minecraft.world.entity.Entity> EntityType<T> mob(MebahelBoot.Reg<EntityType<?>> r, String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h) {
      return r.add(id, EntityType.Builder.of(f, c).sized(w, h).build("mb_" + id));
   }

   public static void register(MebahelBoot.Reg<EntityType<?>> r) {
      EBONY_ARROW = r.add("ebony_arrow", EntityType.Builder.<EbonyArrowEntity>of(EbonyArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("mb_ebony_arrow"));
      INFERNAL_DRAUGR = mob(r, "infernal_draugr", InfernalDraugrEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      FLAME_ATRONACH = mob(r, "flame_atronach", FlameAtronachEntity::new, MobCategory.MONSTER, 0.8F, 1.99F);
      BLOCK_SCAN_ENTITY = mob(r, "block_scan_entity", BlockScanEntity::new, MobCategory.MISC, 0.75F, 1.0F);
      DRAUGR_OVERLORD = mob(r, "draugr_overlord", DraugrOverlordEntity::new, MobCategory.MONSTER, 0.8F, 2.99F);
      SKELETON_WARRIOR_HEAD = mob(r, "skeleton_warrior_head", SkeletonWarriorHeadEntity::new, MobCategory.MONSTER, 0.5F, 0.5F);
      SKELETON_WARRIOR = mob(r, "skeleton_warrior", SkeletonWarriorEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      DRAUGR_SCOURGE = mob(r, "draugr_scourge", DraugrScourgeEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      DRAUGR_WIGHT = mob(r, "draugr_wight", DraugrWightEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      DRAUGR_ARCHER = mob(r, "draugr_archer", DraugrArcherEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      DRAUGR = mob(r, "draugr", DraugrEntity::new, MobCategory.MONSTER, 0.65F, 1.99F);
      FROST_SPIKE_PROJECTILE = mob(r, "frost_spike_projectile", FrostSpikeEntity::new, MobCategory.MISC, 0.5F, 0.5F);
      FIREBOLT_PROJECTILE = mob(r, "firebolt_projectile", FireboltEntity::new, MobCategory.MISC, 0.5F, 0.5F);
      FROSTBITE_PROJECTILE = mob(r, "frostbite_projectile", FrostbiteProjectileEntity::new, MobCategory.MISC, 1.25F, 0.75F);
   }

   public static void attributes(EntityAttributeCreationEvent e) {
      e.put(DRAUGR_OVERLORD, DraugrOverlordEntity.setAttributes().build());
      e.put(SKELETON_WARRIOR_HEAD, SkeletonWarriorHeadEntity.setAttributes().build());
      e.put(SKELETON_WARRIOR, SkeletonWarriorEntity.setAttributes().build());
      e.put(DRAUGR_SCOURGE, DraugrScourgeEntity.setAttributes().build());
      e.put(DRAUGR_WIGHT, DraugrWightEntity.setAttributes().build());
      e.put(DRAUGR_ARCHER, DraugrArcherEntity.setAttributes().build());
      e.put(DRAUGR, DraugrEntity.setAttributes().build());
      e.put(INFERNAL_DRAUGR, InfernalDraugrEntity.setAttributes().build());
      e.put(FLAME_ATRONACH, FlameAtronachEntity.setAttributes().build());
   }
}
