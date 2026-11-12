package com.groid.cinematics.added.antarchy;

import com.groid.cinematics.added.antarchy.effect.AntarchyEffects;
import com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity;
import com.groid.cinematics.added.antarchy.entity.HerculesBeetleEntity;
import com.groid.cinematics.added.antarchy.entity.ManticoreEntity;
import com.groid.cinematics.added.antarchy.entity.MantisEntity;
import com.groid.cinematics.added.antarchy.entity.MissileSquidEntity;
import com.groid.cinematics.added.antarchy.entity.OctopusBombEntity;
import com.groid.cinematics.added.antarchy.entity.ScorpionEntity;
import com.groid.cinematics.added.antarchy.entity.SpitBugEntity;
import com.groid.cinematics.added.antarchy.entity.SpitBugProjectileEntity;
import com.groid.cinematics.added.antarchy.entity.SpringbugEntity;
import com.groid.cinematics.added.antarchy.entity.basilisk.BasiliskEntity;
import com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity;
import com.groid.cinematics.added.antarchy.entity.kraken.TentacleEntity;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareBiteEntity;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmarePortalEntity;
import com.groid.cinematics.added.antarchy.entity.portal.DimensionalTearEntity;
import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import com.groid.cinematics.added.antarchy.entity.royal.QueenEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBlackHoleEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBoltEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalElementalProjectileEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalIceSpikeEntity;
import com.groid.cinematics.added.antarchy.entity.stratoshark.StratosharkEntity;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationFieldEntity;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the original's AntarchyObjects (its registry of everything), cut to the twelve Beast picks and what they spawn, as {@code groidcinematics:antarchy_<id>}.
 * Sizes and tracking as the original registered them (AntarchyForgeEntities). The particles they name are vanilla stand-ins (the originals' are not ported).
 */
public final class AntarchyObjects {
    static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    public static final RegistryObject<EntityType<MantisEntity>> MANTIS = mob("mantis", MantisEntity::new, MobCategory.MONSTER, 3.125F, 2.5F, 8, false);
    public static final RegistryObject<EntityType<SpringbugEntity>> SPRINGBUG = mob("springbug", SpringbugEntity::new, MobCategory.MONSTER, 3.0F, 6.0F, 8, false);
    public static final RegistryObject<EntityType<SpitBugEntity>> SPIT_BUG = mob("spit_bug", SpitBugEntity::new, MobCategory.MONSTER, 2.5F, 3.0F, 10, false);
    public static final RegistryObject<EntityType<SpitBugProjectileEntity>> SPIT_BUG_PROJECTILE = misc("spit_bug_projectile", SpitBugProjectileEntity::new, 0.5F, 0.5F, 8, 1, false);
    public static final RegistryObject<EntityType<StratosharkEntity>> STRATOSHARK = mob("stratoshark", StratosharkEntity::new, MobCategory.MONSTER, 2.4F, 0.9F, 10, false);
    public static final RegistryObject<EntityType<KrakenEntity>> KRAKEN = mob("kraken", KrakenEntity::new, MobCategory.MONSTER, 11.4F, 39.0F, 12, false);
    public static final RegistryObject<EntityType<MissileSquidEntity>> MISSILE_SQUID = mob("missile_squid", MissileSquidEntity::new, MobCategory.MONSTER, 1.62F, 3.18F, 10, false);
    public static final RegistryObject<EntityType<OctopusBombEntity>> OCTOPUS_BOMB = mob("octopus_bomb", OctopusBombEntity::new, MobCategory.WATER_CREATURE, 2.4F, 2.9F, 10, false);
    public static final RegistryObject<EntityType<TentacleEntity>> TENTACLE = mob("tentacle", TentacleEntity::new, MobCategory.MISC, 1.2F, 4.5F, 10, false);
    public static final RegistryObject<EntityType<NightmareEntity>> NIGHTMARE = mob("nightmare", NightmareEntity::new, MobCategory.MONSTER, 3.2F, 3.8F, 12, false);
    public static final RegistryObject<EntityType<NightmarePortalEntity>> NIGHTMARE_PORTAL = misc("nightmare_portal", NightmarePortalEntity::new, 2.5F, 3.0F, 10, 1, false);
    public static final RegistryObject<EntityType<DimensionalTearEntity>> DIMENSIONAL_TEAR = misc("dimensional_tear", DimensionalTearEntity::new, 2.8F, 3.2F, 12, 1, false);
    public static final RegistryObject<EntityType<NightmareBiteEntity>> NIGHTMARE_BITE = misc("nightmare_bite", NightmareBiteEntity::new, 2.5F, 2.0F, 10, 1, false);
    public static final RegistryObject<EntityType<RoyalBlackHoleEntity>> ROYAL_BLACK_HOLE = misc("royal_black_hole", RoyalBlackHoleEntity::new, 1.0F, 1.0F, 16, 2, true);
    public static final RegistryObject<EntityType<ScorpionEntity>> SCORPION = mob("scorpion", ScorpionEntity::new, MobCategory.MONSTER, 1.5F, 1.0F, 8, true);
    public static final RegistryObject<EntityType<BasiliskEntity>> BASILISK = mob("basilisk", BasiliskEntity::new, MobCategory.MONSTER, 3.0F, 3.5F, 14, false);
    public static final RegistryObject<EntityType<EmperorScorpionEntity>> EMPEROR_SCORPION = mob("emperor_scorpion", EmperorScorpionEntity::new, MobCategory.MONSTER, 6.0F, 3.0F, 12, true);
    public static final RegistryObject<EntityType<ManticoreEntity>> MANTICORE = mob("manticore", ManticoreEntity::new, MobCategory.MONSTER, 1.95F, 2.75F, 10, true);
    public static final RegistryObject<EntityType<HerculesBeetleEntity>> HERCULES_BEETLE = mob("hercules_beetle", HerculesBeetleEntity::new, MobCategory.MONSTER, 3.0F, 4.0F, 12, false);
    public static final RegistryObject<EntityType<KingEntity>> KING = royal("king", KingEntity::new);
    public static final RegistryObject<EntityType<QueenEntity>> QUEEN = royal("queen", QueenEntity::new);
    public static final RegistryObject<EntityType<RoyalBoltEntity>> ROYAL_BOLT = misc("royal_bolt", RoyalBoltEntity::new, 0.4F, 0.4F, 8, 1, true);
    public static final RegistryObject<EntityType<RoyalElementalProjectileEntity>> ROYAL_ELEMENTAL_PROJECTILE = misc("royal_elemental_projectile", RoyalElementalProjectileEntity::new, 1.0F, 1.0F, 16, 1, true);
    public static final RegistryObject<EntityType<RoyalIceSpikeEntity>> ROYAL_ICE_SPIKE = misc("royal_ice_spike", RoyalIceSpikeEntity::new, 2.0F, 4.0F, 16, 1, true);
    /** GROID: ours, the stand-in for Anthology's time-dilation field (a slowing dome; lib/time). */
    public static final RegistryObject<EntityType<TimeDilationFieldEntity>> TIME_FIELD = misc("time_field", TimeDilationFieldEntity::new, 0.5F, 0.5F, 16, 5, true);

    /** GROID: ours, a modelled piece of a boss's brain move (brain/AntPropEntity, docs/ANTARCHY_BEASTS.md). */
    public static final RegistryObject<EntityType<com.groid.cinematics.added.antarchy.brain.AntPropEntity>> PROP = misc("prop", com.groid.cinematics.added.antarchy.brain.AntPropEntity::new, 0.5F, 0.5F, 16, 1, true);

    // effects (ours: effect/AntarchyEffects)
    public static final Supplier<MobEffect> DREAD = AntarchyEffects.DREAD;
    public static final Supplier<MobEffect> PARALYZED_EFFECT = AntarchyEffects.PARALYZED;
    public static final Supplier<MobEffect> ROYAL_VITALITY_PENALTY_EFFECT = AntarchyEffects.ROYAL_VITALITY_PENALTY;
    public static final Supplier<MobEffect> GOOPED = AntarchyEffects.GOOPED;
    /** GROID: the original flipped the victim's gravity (Anthology); no gravity system here, so a slow fall after the tear. */
    public static final Supplier<MobEffect> INVERTED_EFFECT = () -> net.minecraft.world.effect.MobEffects.SLOW_FALLING;

    // particles: vanilla stand-ins
    public static final Supplier<SimpleParticleType> NIGHTMARE_FIRE_FLAME = () -> ParticleTypes.SOUL_FIRE_FLAME;
    public static final Supplier<SimpleParticleType> LUCID_BOLT_IMPACT_SMALL = () -> ParticleTypes.ELECTRIC_SPARK;
    public static final Supplier<SimpleParticleType> LUCID_BOLT_IMPACT_LARGE = () -> ParticleTypes.FLASH;

    private AntarchyObjects() {}

    private static <T extends Entity> RegistryObject<EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, int range, boolean fireImmune) {
        return REGISTRY.register("antarchy_" + id, () -> {
            EntityType.Builder<T> b = EntityType.Builder.of(f, c).sized(w, h).clientTrackingRange(range);
            if (fireImmune) b.fireImmune();
            return b.build("antarchy_" + id);
        });
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> misc(String id, EntityType.EntityFactory<T> f, float w, float h, int range, int interval, boolean fireImmune) {
        return REGISTRY.register("antarchy_" + id, () -> {
            EntityType.Builder<T> b = EntityType.Builder.of(f, MobCategory.MISC).sized(w, h).clientTrackingRange(range).updateInterval(interval);
            if (fireImmune) b.fireImmune();
            return b.build("antarchy_" + id);
        });
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> royal(String id, EntityType.EntityFactory<T> f) {
        return REGISTRY.register("antarchy_" + id, () -> EntityType.Builder.of(f, MobCategory.MONSTER).sized(28.0F, 15.0F).clientTrackingRange(16).updateInterval(3).fireImmune().build("antarchy_" + id));
    }

    static void attributes(EntityAttributeCreationEvent e) {
        e.put(STRATOSHARK.get(), StratosharkEntity.createAttributes().build());
        e.put(KRAKEN.get(), KrakenEntity.createAttributes().build());
        e.put(MISSILE_SQUID.get(), MissileSquidEntity.createAttributes().build());
        e.put(OCTOPUS_BOMB.get(), OctopusBombEntity.createAttributes().build());
        e.put(TENTACLE.get(), TentacleEntity.createAttributes().build());
        e.put(NIGHTMARE.get(), NightmareEntity.createAttributes().build());
        e.put(SPRINGBUG.get(), SpringbugEntity.createAttributes().build());
        e.put(SPIT_BUG.get(), SpitBugEntity.createAttributes().build());
        e.put(MANTIS.get(), MantisEntity.createAttributes().build());
        e.put(SCORPION.get(), ScorpionEntity.createAttributes().build());
        e.put(BASILISK.get(), BasiliskEntity.createAttributes().build());
        e.put(EMPEROR_SCORPION.get(), EmperorScorpionEntity.createAttributes().build());
        e.put(MANTICORE.get(), ManticoreEntity.createAttributes().build());
        e.put(HERCULES_BEETLE.get(), HerculesBeetleEntity.createAttributes().build());
        e.put(KING.get(), KingEntity.createAttributes().build());
        e.put(QUEEN.get(), QueenEntity.createAttributes().build());
    }
}
