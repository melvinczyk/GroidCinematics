package com.groid.cinematics.added.mebahel.dwarven.entity;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerCenturionEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderGuardianEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.SteamProjectileEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

/** GROID: the Dwarven Automatons' entity types, as groidcinematics:mb_&lt;original id&gt;. Built when the entity-type registry fires (MebahelBoot), not at class load. */
public class ModEntities {
   public static EntityType<DwarvenArrowEntity> DWARVEN_ARROW;
   public static EntityType<DwemerSphereEntity> DWARVEN_SPHERE;
   public static EntityType<DwemerCenturionEntity> DWARVEN_CENTURION;
   public static EntityType<DwemerSpiderGuardianEntity> DWARVEN_SPIDER_GUARDIAN;
   public static EntityType<DwemerSpiderEntity> DWARVEN_SPIDER;
   public static EntityType<SteamProjectileEntity> STEAM_PROJECTILE;

   public static void register(MebahelBoot.Reg<EntityType<?>> r) {
      DWARVEN_ARROW = r.add("dwarven_arrow", EntityType.Builder.<DwarvenArrowEntity>of(DwarvenArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("mb_dwarven_arrow"));
      DWARVEN_SPHERE = r.add("dwarven_sphere", EntityType.Builder.of(DwemerSphereEntity::new, MobCategory.MONSTER).sized(0.75F, 1.99F).build("mb_dwarven_sphere"));
      DWARVEN_CENTURION = r.add("dwarven_centurion", EntityType.Builder.of(DwemerCenturionEntity::new, MobCategory.MONSTER).sized(1.75F, 3.99F).build("mb_dwarven_centurion"));
      DWARVEN_SPIDER_GUARDIAN = r.add("dwarven_spider_guardian", EntityType.Builder.of(DwemerSpiderGuardianEntity::new, MobCategory.MONSTER).sized(0.99F, 1.25F).build("mb_dwarven_spider_guardian"));
      DWARVEN_SPIDER = r.add("dwarven_spider", EntityType.Builder.of(DwemerSpiderEntity::new, MobCategory.MONSTER).sized(0.8F, 1.0F).build("mb_dwarven_spider"));
      STEAM_PROJECTILE = r.add("steam_projectile", EntityType.Builder.<SteamProjectileEntity>of(SteamProjectileEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build("mb_steam_projectile"));
   }

   public static void attributes(EntityAttributeCreationEvent e) {
      e.put(DWARVEN_SPHERE, DwemerSphereEntity.setAttributes().build());
      e.put(DWARVEN_CENTURION, DwemerCenturionEntity.setAttributes().build());
      e.put(DWARVEN_SPIDER, DwemerSpiderEntity.setAttributes().build());
      e.put(DWARVEN_SPIDER_GUARDIAN, DwemerSpiderGuardianEntity.setAttributes().build());
   }
}
