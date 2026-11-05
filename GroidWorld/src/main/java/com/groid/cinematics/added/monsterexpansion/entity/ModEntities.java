package com.groid.cinematics.added.monsterexpansion.entity;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthPartEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthTailEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothPartEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothTailEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaPartEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaTailEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrythePartEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheTailEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SoundMineEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.effect.HeavingGroundEffectEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.effect.ShockwaveEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.effect.SmashedGroundEffectEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.effect.YellowLightningMarkerEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.DistortionOrbProjectile;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.IceSpikeMarkerEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.SoundSphereProjectile;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.SupercooledOrbEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.TarSlugMarkerEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.VolatileGlobEntity;

public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MonsterExpansion.NS);
   public static final RegistryObject<EntityType<SkrytheEntity>> SKRYTHE = ENTITIES.register("skrythe", () -> Builder.<SkrytheEntity>of(SkrytheEntity::new, MobCategory.CREATURE).sized(3.5F, 5.0F).fireImmune().build("groidcinematics:skrythe"));
   public static final RegistryObject<EntityType<SkrytheTailEntity>> SKRYTHE_TAIL = ENTITIES.register("skrythe_tail", () -> Builder.<SkrytheTailEntity>of(SkrytheTailEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build("groidcinematics:skrythe_tail"));
   public static final RegistryObject<EntityType<RhyzaEntity>> RHYZA = ENTITIES.register("rhyza", () -> Builder.<RhyzaEntity>of(RhyzaEntity::new, MobCategory.MONSTER).sized(2.0F, 3.0F).fireImmune().build("groidcinematics:rhyza"));
   public static final RegistryObject<EntityType<RhyzaTailEntity>> RHYZA_TAIL = ENTITIES.register("rhyza_tail", () -> Builder.<RhyzaTailEntity>of(RhyzaTailEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build("groidcinematics:rhyza_tail"));
   public static final RegistryObject<EntityType<LeivekilthEntity>> LEIVEKILTH = ENTITIES.register("leivekilth", () -> Builder.<LeivekilthEntity>of(LeivekilthEntity::new, MobCategory.CREATURE).sized(5.5F, 7.0F).fireImmune().build("groidcinematics:leivekilth"));
   public static final RegistryObject<EntityType<LeivekilthTailEntity>> LEIVEKILTH_TAIL = ENTITIES.register("leivekilth_tail", () -> Builder.<LeivekilthTailEntity>of(LeivekilthTailEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build("groidcinematics:leivekilth_tail"));
   public static final RegistryObject<EntityType<RakothEntity>> RAKOTH = ENTITIES.register("rakoth", () -> Builder.<RakothEntity>of(RakothEntity::new, MobCategory.CREATURE).sized(3.5F, 4.0F).fireImmune().build("groidcinematics:rakoth"));
   public static final RegistryObject<EntityType<RakothTailEntity>> RAKOTH_TAIL = ENTITIES.register("rakoth_tail", () -> Builder.<RakothTailEntity>of(RakothTailEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).build("groidcinematics:rakoth_tail"));
   public static final RegistryObject<EntityType<SoundMineEntity>> SOUND_MINE = ENTITIES.register("sound_mine", () -> Builder.<SoundMineEntity>of(SoundMineEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("groidcinematics:sound_mine"));
   public static final RegistryObject<EntityType<DistortionOrbProjectile>> DISTORTION_ORB = ENTITIES.register("distortion_orb", () -> Builder.<DistortionOrbProjectile>of(DistortionOrbProjectile::new, MobCategory.MISC).sized(2.0F, 2.0F).clientTrackingRange(4).updateInterval(10).build("groidcinematics:distortion_orb"));
   public static final RegistryObject<EntityType<SupercooledOrbEntity>> SUPERCOOLED_ORB = ENTITIES.register("supercooled_orb", () -> Builder.<SupercooledOrbEntity>of(SupercooledOrbEntity::new, MobCategory.MISC).sized(2.0F, 2.0F).clientTrackingRange(4).updateInterval(10).build("groidcinematics:supercooled_orb"));
   public static final RegistryObject<EntityType<ShockwaveEntity>> SHOCKWAVE = ENTITIES.register("shockwave", () -> Builder.<ShockwaveEntity>of(ShockwaveEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().noSave().build("groidcinematics:shockwave"));
   public static final RegistryObject<EntityType<SoundSphereProjectile>> SOUND_SPHERE = ENTITIES.register("sound_sphere", () -> Builder.<SoundSphereProjectile>of(SoundSphereProjectile::new, MobCategory.MISC).sized(1.0F, 1.0F).clientTrackingRange(4).updateInterval(10).build("groidcinematics:sound_shere"));
   public static final RegistryObject<EntityType<VolatileGlobEntity>> VOLATILE_GLOB = ENTITIES.register("volatile_glob", () -> Builder.<VolatileGlobEntity>of(VolatileGlobEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("groidcinematics:volatile_glob"));
   public static final RegistryObject<EntityType<IceSpikeMarkerEntity>> ICE_SPIKE_MARKER = ENTITIES.register("ice_spike_marker", () -> Builder.<IceSpikeMarkerEntity>of(IceSpikeMarkerEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).build("groidcinematics:ice_spike_marker"));
   public static final RegistryObject<EntityType<TarSlugMarkerEntity>> TAR_SLUG_MARKER = ENTITIES.register("tar_slug_marker", () -> Builder.<TarSlugMarkerEntity>of(TarSlugMarkerEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).build("groidcinematics:tar_slug_marker"));
   public static final RegistryObject<EntityType<HeavingGroundEffectEntity>> HEAVING_GROUND_EFFECT = ENTITIES.register("heaving_ground_effect", () -> Builder.<HeavingGroundEffectEntity>of(HeavingGroundEffectEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).fireImmune().noSave().clientTrackingRange(128).build("groidcinematics:heaving_ground_effect"));
   public static final RegistryObject<EntityType<SmashedGroundEffectEntity>> SMASHED_GROUND_EFFECT = ENTITIES.register("smashed_ground_effect", () -> Builder.<SmashedGroundEffectEntity>of(SmashedGroundEffectEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).fireImmune().noSave().setTrackingRange(128).updateInterval(1).clientTrackingRange(128).build("groidcinematics:smashed_ground_effect"));
   public static final RegistryObject<EntityType<SkrythePartEntity>> SKRYTHE_PART = ENTITIES.register("skrythe_part", () -> Builder.<SkrythePartEntity>of(SkrythePartEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).noSave().noSummon().fireImmune().build("groidcinematics:skrythe_part"));
   public static final RegistryObject<EntityType<RhyzaPartEntity>> RHYZA_PART = ENTITIES.register("rhyza_part", () -> Builder.<RhyzaPartEntity>of(RhyzaPartEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).noSave().noSummon().fireImmune().build("groidcinematics:rhyza_part"));
   public static final RegistryObject<EntityType<LeivekilthPartEntity>> LEIVEKILTH_PART = ENTITIES.register("leivekilth_part", () -> Builder.<LeivekilthPartEntity>of(LeivekilthPartEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).noSave().noSummon().fireImmune().build("groidcinematics:leivekilth_part"));
   public static final RegistryObject<EntityType<RakothPartEntity>> RAKOTH_PART = ENTITIES.register("rakoth_part", () -> Builder.<RakothPartEntity>of(RakothPartEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).noSave().noSummon().fireImmune().build("groidcinematics:rakoth_part"));
   public static final RegistryObject<EntityType<YellowLightningMarkerEntity>> YELLOW_LIGHTNING_MARKER = ENTITIES.register("yellow_lightning_marker", () -> Builder.<YellowLightningMarkerEntity>of(YellowLightningMarkerEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).clientTrackingRange(16).updateInterval(1).build("groidcinematics:yellow_lightning_marker"));

   public ModEntities() {
   }

   public static void register(IEventBus eventBus) {
      ENTITIES.register(eventBus);
   }
}
