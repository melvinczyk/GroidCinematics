package com.groid.cinematics.added.archaion.registry;

import com.groid.cinematics.added.archaion.entities.Brave;
import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
import com.groid.cinematics.added.archaion.entities.Grimoray;
import com.groid.cinematics.added.archaion.entities.Haunter;
import com.groid.cinematics.added.archaion.entities.LODFallingBlock;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.Slated;
import com.groid.cinematics.added.archaion.entities.Wight;
import com.groid.cinematics.added.archaion.entities.projectile.EchoStarProjectile;
import com.groid.cinematics.added.archaion.entities.projectile.GrimoraySpellProjectile;
import com.groid.cinematics.added.archaion.entities.projectile.LODInterceptBlast;
import com.groid.cinematics.added.archaion.entities.projectile.LODSlamEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public class ACEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPE = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
    public static final RegistryObject<EntityType<LastOfDeepslate>> LAST_OF_DEEPSLATE = ENTITY_TYPE.register("last_of_deepslate", () -> EntityType.Builder.of(LastOfDeepslate::new, (MobCategory)MobCategory.MONSTER).sized(6.0f, 6.5f).build("last_of_deepslate"));
    public static final RegistryObject<EntityType<Brave>> BRAVE = ENTITY_TYPE.register("brave", () -> EntityType.Builder.of(Brave::new, (MobCategory)MobCategory.MONSTER).sized(1.0f, 1.77f).clientTrackingRange(10).build("brave"));
    public static final RegistryObject<EntityType<Slated>> SLATED = ENTITY_TYPE.register("slated", () -> EntityType.Builder.of(Slated::new, (MobCategory)MobCategory.MONSTER).sized(0.6f, 1.95f).clientTrackingRange(8).build("slated"));
    public static final RegistryObject<EntityType<Wight>> WIGHT = ENTITY_TYPE.register("wight", () -> EntityType.Builder.of(Wight::new, (MobCategory)MobCategory.MONSTER).sized(0.6f, 1.99f).clientTrackingRange(8).build("wight"));
    public static final RegistryObject<EntityType<Grimoray>> GRIMORAY = ENTITY_TYPE.register("grimoray", () -> EntityType.Builder.of(Grimoray::new, (MobCategory)MobCategory.MONSTER).sized(0.9f, 1.0f).clientTrackingRange(8).build("grimoray"));
    public static final RegistryObject<EntityType<DeepslateSentinel>> DEEPSLATE_SENTINEL = ENTITY_TYPE.register("deepslate_sentinel", () -> EntityType.Builder.of(DeepslateSentinel::new, (MobCategory)MobCategory.MONSTER).sized(2.75f, 2.6f).clientTrackingRange(10).build("deepslate_sentinel"));
    public static final RegistryObject<EntityType<GrimoraySpellProjectile>> GRIMORAY_SPELL = ENTITY_TYPE.register("grimoray_spell", () -> EntityType.Builder.<GrimoraySpellProjectile>of(GrimoraySpellProjectile::new, (MobCategory)MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).noSave().noSummon().build("grimoray_spell"));
    public static final RegistryObject<EntityType<EchoStarProjectile>> ECHO_STAR = ENTITY_TYPE.register("echo_star", () -> EntityType.Builder.<EchoStarProjectile>of(EchoStarProjectile::new, (MobCategory)MobCategory.MISC).sized(1.5f, 1.5f).noSave().build("echo_star"));
    public static final RegistryObject<EntityType<LODInterceptBlast>> LOD_INTERCEPT_BLAST = ENTITY_TYPE.register("lod_intercept_blast", () -> EntityType.Builder.of(LODInterceptBlast::new, (MobCategory)MobCategory.MISC).sized(0.1f, 0.1f).noSave().noSummon().build("lod_intercept_blast"));
    public static final RegistryObject<EntityType<LODSlamEffect>> LOD_SLAM = ENTITY_TYPE.register("lod_slam", () -> EntityType.Builder.of(LODSlamEffect::new, (MobCategory)MobCategory.MISC).sized(0.1f, 0.1f).noSave().noSummon().build("lod_slam"));
    public static final RegistryObject<EntityType<LODFallingBlock>> LOD_FALLING_BLOCK = ENTITY_TYPE.register("lod_falling_block", () -> EntityType.Builder.of(LODFallingBlock::new, (MobCategory)MobCategory.MISC).sized(0.98f, 0.98f).clientTrackingRange(8).noSave().noSummon().build("lod_falling_block"));
    public static final RegistryObject<EntityType<Haunter>> HAUNTER = ENTITY_TYPE.register("haunter", () -> EntityType.Builder.of(Haunter::new, (MobCategory)MobCategory.MONSTER).sized(0.8f, 2.6f).clientTrackingRange(8).build("haunter"));
}

