package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Ember and Icicle entity types we port (the original's EmberAndIcicleModEntities, cut to the Ice Sentinel, the Fire Gargoyle and what they cast), as {@code groidcinematics:ei_<original id>}. */
public final class EiEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<MagmaGargoyleBallEntity>> MAGMA_GARGOYLE_BALL = register("magma_gargoyle_ball", Builder.<MagmaGargoyleBallEntity>of(MagmaGargoyleBallEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(MagmaGargoyleBallEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<FireGargoyleEntity>> FIRE_GARGOYLE = register("fire_gargoyle", Builder.<FireGargoyleEntity>of(FireGargoyleEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(FireGargoyleEntity::new).fireImmune().sized(1.8F, 3.0F));
    public static final RegistryObject<EntityType<AFGmeteorEntity>> AF_GMETEOR = register("af_gmeteor", Builder.<AFGmeteorEntity>of(AFGmeteorEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(AFGmeteorEntity::new).fireImmune().sized(1.6F, 1.8F));
    public static final RegistryObject<EntityType<FGAMagmaBeamEntity>> FGA_MAGMA_BEAM = register("fga_magma_beam", Builder.<FGAMagmaBeamEntity>of(FGAMagmaBeamEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(FGAMagmaBeamEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<FireTornadoFGAEntity>> FIRE_TORNADO_FGA = register("fire_tornado_fga", Builder.<FireTornadoFGAEntity>of(FireTornadoFGAEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(FireTornadoFGAEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<IceSentinelEntity>> ICE_SENTINEL = register("ice_sentinel", Builder.<IceSentinelEntity>of(IceSentinelEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(IceSentinelEntity::new).sized(3.0F, 6.0F));
    public static final RegistryObject<EntityType<ISSpikeBombProjectileEntity>> IS_SPIKE_BOMB_PROJECTILE = register("is_spike_bomb_projectile", Builder.<ISSpikeBombProjectileEntity>of(ISSpikeBombProjectileEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ISSpikeBombProjectileEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ISMissileProjectileEntity>> IS_MISSILE_PROJECTILE = register("is_missile_projectile", Builder.<ISMissileProjectileEntity>of(ISMissileProjectileEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ISMissileProjectileEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ISIceBeamATKEntity>> IS_ICE_BEAM_ATK = register("is_ice_beam_atk", Builder.<ISIceBeamATKEntity>of(ISIceBeamATKEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ISIceBeamATKEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ISIceSpikeEntity>> IS_ICE_SPIKE = register("is_ice_spike", Builder.<ISIceSpikeEntity>of(ISIceSpikeEntity::new, MobCategory.MISC).setCustomClientFactory(ISIceSpikeEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<AncientFlameCircleEntity>> ANCIENT_FLAME_CIRCLE = register("ancient_flame_circle", Builder.<AncientFlameCircleEntity>of(AncientFlameCircleEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(AncientFlameCircleEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ISHighspikeatkEntity>> IS_HIGHSPIKEATK = register("is_highspikeatk", Builder.<ISHighspikeatkEntity>of(ISHighspikeatkEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ISHighspikeatkEntity::new).fireImmune().sized(0.6F, 1.8F));

    private EiEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, Builder<T> b) {
        return REGISTRY.register("ei_" + id, () -> b.build("ei_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(MAGMA_GARGOYLE_BALL.get(), MagmaGargoyleBallEntity.createAttributes().build());
        e.put(FIRE_GARGOYLE.get(), FireGargoyleEntity.createAttributes().build());
        e.put(AF_GMETEOR.get(), AFGmeteorEntity.createAttributes().build());
        e.put(FGA_MAGMA_BEAM.get(), FGAMagmaBeamEntity.createAttributes().build());
        e.put(FIRE_TORNADO_FGA.get(), FireTornadoFGAEntity.createAttributes().build());
        e.put(ICE_SENTINEL.get(), IceSentinelEntity.createAttributes().build());
        e.put(IS_SPIKE_BOMB_PROJECTILE.get(), ISSpikeBombProjectileEntity.createAttributes().build());
        e.put(IS_MISSILE_PROJECTILE.get(), ISMissileProjectileEntity.createAttributes().build());
        e.put(IS_ICE_BEAM_ATK.get(), ISIceBeamATKEntity.createAttributes().build());
        e.put(ANCIENT_FLAME_CIRCLE.get(), AncientFlameCircleEntity.createAttributes().build());
        e.put(IS_HIGHSPIKEATK.get(), ISHighspikeatkEntity.createAttributes().build());
    }
}
