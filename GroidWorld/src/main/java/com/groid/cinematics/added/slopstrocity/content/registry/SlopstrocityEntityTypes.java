package com.groid.cinematics.added.slopstrocity.content.registry;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.entity.misc.SlopstrocityGoop;
import com.groid.cinematics.added.slopstrocity.content.entity.projectile.SlopstrocitySpit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Forge's DeferredRegister in Groid World's namespace. The 1.21 builder's {@code eyeHeight(4.36f)} is {@code Slopstrocity#getStandingEyeHeight}. */
public class SlopstrocityEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SlopstrocityMod.MOD_ID);
    public static final RegistryObject<EntityType<Slopstrocity>> SLOPSTROCITY = ENTITY_TYPES.register("slopstrocity", () -> EntityType.Builder.<Slopstrocity>of(Slopstrocity::new, MobCategory.MONSTER)
            .clientTrackingRange(10).sized(6.7f, 6.7f).build(SlopstrocityMod.prefix("slopstrocity").toString()));
    public static final RegistryObject<EntityType<SlopstrocitySpit>> SLOPSTROCITY_SPIT = ENTITY_TYPES.register("slopstrocity_spit", () -> EntityType.Builder.<SlopstrocitySpit>of(SlopstrocitySpit::new, MobCategory.MISC)
            .clientTrackingRange(10).updateInterval(10).sized(1.0f, 1.75f).build(SlopstrocityMod.prefix("slopstrocity_spit").toString()));
    public static final RegistryObject<EntityType<SlopstrocityGoop>> SLOPSTROCITY_GOOP = ENTITY_TYPES.register("slopstrocity_goop", () -> EntityType.Builder.<SlopstrocityGoop>of(SlopstrocityGoop::new, MobCategory.MISC)
            .clientTrackingRange(10).updateInterval(20).sized(4.75f, 0.01f).build(SlopstrocityMod.prefix("slopstrocity_goop").toString()));
}
