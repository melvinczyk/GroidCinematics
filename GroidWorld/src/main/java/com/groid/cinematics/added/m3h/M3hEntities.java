package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the M3H entity types we port (the original's MhheavenandhellModEntities, cut to the eleven Beast picks and what their AI spawns), as {@code groidcinematics:m3h_<original id>}. */
public final class M3hEntities {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<ArzurosEntity>> ARZUROS = register("arzuros", EntityType.Builder.<ArzurosEntity>of(ArzurosEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ArzurosEntity::new).fireImmune().sized(4.9F, 4.4F));
    public static final RegistryObject<EntityType<TetsucabraEntity>> TETSUCABRA = register("tetsucabra", EntityType.Builder.<TetsucabraEntity>of(TetsucabraEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(TetsucabraEntity::new).fireImmune().sized(9.5F, 5.2F));
    public static final RegistryObject<EntityType<NargacugaEntity>> NARGACUGA = register("nargacuga", EntityType.Builder.<NargacugaEntity>of(NargacugaEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(NargacugaEntity::new).fireImmune().sized(4.6F, 5.0F));   // GROID 0.255: its original size (BeastScale.of)
    public static final RegistryObject<EntityType<UragaanEntity>> URAGAAN = register("uragaan", EntityType.Builder.<UragaanEntity>of(UragaanEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(UragaanEntity::new).fireImmune().sized(10.5F, 10.5F));
    public static final RegistryObject<EntityType<RhenokaikaEntity>> RHENOKAIKA = register("rhenokaika", EntityType.Builder.<RhenokaikaEntity>of(RhenokaikaEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(RhenokaikaEntity::new).fireImmune().sized(8.8F, 7.9F));
    public static final RegistryObject<EntityType<PopoEntity>> POPO = register("popo", EntityType.Builder.<PopoEntity>of(PopoEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(PopoEntity::new).sized(5.2F, 5.2F));
    public static final RegistryObject<EntityType<NargacugaBulletEntity>> NARGACUGA_BULLET = register("nargacuga_bullet", EntityType.Builder.<NargacugaBulletEntity>of(NargacugaBulletEntity::new, MobCategory.MISC).setCustomClientFactory(NargacugaBulletEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<StrongFireballEntity>> STRONG_FIREBALL = register("strong_fireball", EntityType.Builder.<StrongFireballEntity>of(StrongFireballEntity::new, MobCategory.MISC).setCustomClientFactory(StrongFireballEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<ZamtriosEntity>> ZAMTRIOS = register("zamtrios", EntityType.Builder.<ZamtriosEntity>of(ZamtriosEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ZamtriosEntity::new).fireImmune().sized(8.8F, 8.8F));
    public static final RegistryObject<EntityType<PlesiothEntity>> PLESIOTH = register("plesioth", EntityType.Builder.<PlesiothEntity>of(PlesiothEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(PlesiothEntity::new).fireImmune().sized(13.3F, 10.5F));
    public static final RegistryObject<EntityType<ArzuWAHitboxEntity>> ARZU_WA_HITBOX = register("arzu_wa_hitbox", EntityType.Builder.<ArzuWAHitboxEntity>of(ArzuWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ArzuWAHitboxEntity::new).fireImmune().sized(10.5F, 5.2F));
    public static final RegistryObject<EntityType<TetsuWAHitboxEntity>> TETSU_WA_HITBOX = register("tetsu_wa_hitbox", EntityType.Builder.<TetsuWAHitboxEntity>of(TetsuWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(TetsuWAHitboxEntity::new).fireImmune().sized(11.4F, 5.2F));
    public static final RegistryObject<EntityType<NargaWAHitboxEntity>> NARGA_WA_HITBOX = register("narga_wa_hitbox", EntityType.Builder.<NargaWAHitboxEntity>of(NargaWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(NargaWAHitboxEntity::new).fireImmune().sized(10.5F, 7.0F));
    public static final RegistryObject<EntityType<UragWAHitboxEntity>> URAG_WA_HITBOX = register("urag_wa_hitbox", EntityType.Builder.<UragWAHitboxEntity>of(UragWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(UragWAHitboxEntity::new).fireImmune().sized(16.6F, 7.0F));
    public static final RegistryObject<EntityType<RhenoWAHitboxEntity>> RHENO_WA_HITBOX = register("rheno_wa_hitbox", EntityType.Builder.<RhenoWAHitboxEntity>of(RhenoWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(RhenoWAHitboxEntity::new).fireImmune().sized(10.5F, 5.2F));
    public static final RegistryObject<EntityType<ZamWAHitboxEntity>> ZAM_WA_HITBOX = register("zam_wa_hitbox", EntityType.Builder.<ZamWAHitboxEntity>of(ZamWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ZamWAHitboxEntity::new).fireImmune().sized(12.2F, 5.2F));
    public static final RegistryObject<EntityType<PlesWAHitboxEntity>> PLES_WA_HITBOX = register("ples_wa_hitbox", EntityType.Builder.<PlesWAHitboxEntity>of(PlesWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(PlesWAHitboxEntity::new).fireImmune().sized(17.5F, 5.2F));
    public static final RegistryObject<EntityType<BulldromeEntity>> BULLDROME = register("bulldrome", EntityType.Builder.<BulldromeEntity>of(BulldromeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BulldromeEntity::new).sized(3.5F, 3.5F));
    public static final RegistryObject<EntityType<BasariosEntity>> BASARIOS = register("basarios", EntityType.Builder.<BasariosEntity>of(BasariosEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BasariosEntity::new).fireImmune().sized(9.8F, 5.2F));
    public static final RegistryObject<EntityType<BasarWAHitboxEntity>> BASAR_WA_HITBOX = register("basar_wa_hitbox", EntityType.Builder.<BasarWAHitboxEntity>of(BasarWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BasarWAHitboxEntity::new).fireImmune().sized(13.1F, 7.0F));
    public static final RegistryObject<EntityType<BariothEntity>> BARIOTH = register("barioth", EntityType.Builder.<BariothEntity>of(BariothEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BariothEntity::new).fireImmune().sized(8.4F, 5.2F));
    public static final RegistryObject<EntityType<TornadoEntity>> TORNADO = register("tornado", EntityType.Builder.<TornadoEntity>of(TornadoEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(TornadoEntity::new).fireImmune().sized(3.0F, 6.0F));
    public static final RegistryObject<EntityType<WindBallEntity>> WIND_BALL = register("wind_ball", EntityType.Builder.<WindBallEntity>of(WindBallEntity::new, MobCategory.MISC).setCustomClientFactory(WindBallEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<BariWAHitboxEntity>> BARI_WA_HITBOX = register("bari_wa_hitbox", EntityType.Builder.<BariWAHitboxEntity>of(BariWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BariWAHitboxEntity::new).fireImmune().sized(12.2F, 7.0F));
    public static final RegistryObject<EntityType<BullfangoEntity>> BULLFANGO = register("bullfango", EntityType.Builder.<BullfangoEntity>of(BullfangoEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BullfangoEntity::new).sized(1.8F, 1.8F));
    public static final RegistryObject<EntityType<BlangongaEntity>> BLANGONGA = register("blangonga", EntityType.Builder.<BlangongaEntity>of(BlangongaEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BlangongaEntity::new).fireImmune().sized(5.0F, 2.5F));
    public static final RegistryObject<EntityType<KhezuEntity>> KHEZU = register("khezu", EntityType.Builder.<KhezuEntity>of(KhezuEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(KhezuEntity::new).fireImmune().sized(5.0F, 3.5F));
    public static final RegistryObject<EntityType<DeepSeaSomnacanthEntity>> DEEP_SEA_SOMNACANTH = register("deep_sea_somnacanth", EntityType.Builder.<DeepSeaSomnacanthEntity>of(DeepSeaSomnacanthEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(DeepSeaSomnacanthEntity::new).fireImmune().sized(6.0F, 4.5F));
    public static final RegistryObject<EntityType<BlangoWAHitboxEntity>> BLANGO_WA_HITBOX = register("blango_wa_hitbox", EntityType.Builder.<BlangoWAHitboxEntity>of(BlangoWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(BlangoWAHitboxEntity::new).fireImmune().sized(5.0F, 4.0F));
    public static final RegistryObject<EntityType<KhezuWAHitboxEntity>> KHEZU_WA_HITBOX = register("khezu_wa_hitbox", EntityType.Builder.<KhezuWAHitboxEntity>of(KhezuWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(KhezuWAHitboxEntity::new).fireImmune().sized(6.0F, 1.8F));
    public static final RegistryObject<EntityType<SomnaWAHitboxEntity>> SOMNA_WA_HITBOX = register("somna_wa_hitbox", EntityType.Builder.<SomnaWAHitboxEntity>of(SomnaWAHitboxEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(SomnaWAHitboxEntity::new).fireImmune().sized(6.0F, 3.0F));
    public static final RegistryObject<EntityType<ShockShieldEntity>> SHOCK_SHIELD = register("shock_shield", EntityType.Builder.<ShockShieldEntity>of(ShockShieldEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ShockShieldEntity::new).fireImmune().sized(6.0F, 5.0F));
    public static final RegistryObject<EntityType<WeakThunderboltEntity>> WEAK_THUNDERBOLT = register("weak_thunderbolt", EntityType.Builder.<WeakThunderboltEntity>of(WeakThunderboltEntity::new, MobCategory.MISC).setCustomClientFactory(WeakThunderboltEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));

    private M3hEntities() {}

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String id, EntityType.Builder<T> b) {
        return REGISTRY.register("m3h_" + id, () -> b.build("m3h_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(ARZUROS.get(), ArzurosEntity.createAttributes().build());
        e.put(TETSUCABRA.get(), TetsucabraEntity.createAttributes().build());
        e.put(NARGACUGA.get(), NargacugaEntity.createAttributes().build());
        e.put(URAGAAN.get(), UragaanEntity.createAttributes().build());
        e.put(RHENOKAIKA.get(), RhenokaikaEntity.createAttributes().build());
        e.put(POPO.get(), PopoEntity.createAttributes().build());
        e.put(ZAMTRIOS.get(), ZamtriosEntity.createAttributes().build());
        e.put(PLESIOTH.get(), PlesiothEntity.createAttributes().build());
        e.put(ARZU_WA_HITBOX.get(), ArzuWAHitboxEntity.createAttributes().build());
        e.put(TETSU_WA_HITBOX.get(), TetsuWAHitboxEntity.createAttributes().build());
        e.put(NARGA_WA_HITBOX.get(), NargaWAHitboxEntity.createAttributes().build());
        e.put(URAG_WA_HITBOX.get(), UragWAHitboxEntity.createAttributes().build());
        e.put(RHENO_WA_HITBOX.get(), RhenoWAHitboxEntity.createAttributes().build());
        e.put(ZAM_WA_HITBOX.get(), ZamWAHitboxEntity.createAttributes().build());
        e.put(PLES_WA_HITBOX.get(), PlesWAHitboxEntity.createAttributes().build());
        e.put(BULLDROME.get(), BulldromeEntity.createAttributes().build());
        e.put(BASARIOS.get(), BasariosEntity.createAttributes().build());
        e.put(BASAR_WA_HITBOX.get(), BasarWAHitboxEntity.createAttributes().build());
        e.put(BARIOTH.get(), BariothEntity.createAttributes().build());
        e.put(TORNADO.get(), TornadoEntity.createAttributes().build());
        e.put(BARI_WA_HITBOX.get(), BariWAHitboxEntity.createAttributes().build());
        e.put(BULLFANGO.get(), BullfangoEntity.createAttributes().build());
        e.put(SHOCK_SHIELD.get(), ShockShieldEntity.createAttributes().build());
        e.put(BLANGONGA.get(), BlangongaEntity.createAttributes().build());
        e.put(KHEZU.get(), KhezuEntity.createAttributes().build());
        e.put(DEEP_SEA_SOMNACANTH.get(), DeepSeaSomnacanthEntity.createAttributes().build());
        e.put(BLANGO_WA_HITBOX.get(), BlangoWAHitboxEntity.createAttributes().build());
        e.put(KHEZU_WA_HITBOX.get(), KhezuWAHitboxEntity.createAttributes().build());
        e.put(SOMNA_WA_HITBOX.get(), SomnaWAHitboxEntity.createAttributes().build());
    }
}
