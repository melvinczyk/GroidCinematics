package com.groid.cinematics.memory.delve.kin;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The Delve's third wave of set mobs (docs/delve/KIN.md): five per dungeon on pack mobs' own models. Art: assets/groidcinematics/{geo,animations,
 * textures/entity}/delve/&lt;id&gt; (tools/kin_models.py, tools/kin_anims.py, tools/bb_variants.py). Each is drawn by
 * {@link com.groid.cinematics.memory.delve.kin.client.KinRenderer} at its render scale; its hitbox is the model's at that scale.
 */
public final class KinFoes {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    private static final List<Runnable> ATTRS = new ArrayList<>();
    private static EntityAttributeCreationEvent event;

    private static <T extends Mob> RegistryObject<EntityType<T>> add(String id, EntityType.EntityFactory<T> make, float w, float h, Supplier<AttributeSupplier.Builder> attrs) {
        RegistryObject<EntityType<T>> r = TYPES.register(id, () -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(w, h).clientTrackingRange(10).build(id));
        ATTRS.add(() -> event.put(r.get(), attrs.get().build()));
        return r;
    }

    // ---- the Ancient Keep ----
    public static final RegistryObject<EntityType<Shriekwing>> SHRIEKWING = add("shriekwing", Shriekwing::new, 1.2f, 0.9f, Shriekwing::attributes);
    public static final RegistryObject<EntityType<ResonantCustodian>> RESONANT_CUSTODIAN = add("resonant_custodian", ResonantCustodian::new, 1.3f, 2.0f, ResonantCustodian::attributes);
    public static final RegistryObject<EntityType<EchoReliquary>> ECHO_RELIQUARY = add("echo_reliquary", EchoReliquary::new, 1.5f, 1.4f, EchoReliquary::attributes);
    public static final RegistryObject<EntityType<Hollowmaw>> HOLLOWMAW = add("hollowmaw", Hollowmaw::new, 2.4f, 3.0f, Hollowmaw::attributes);

    // ---- the Labyrinth of Asterion ----
    public static final RegistryObject<EntityType<AspisTwinShield>> ASPIS_TWIN_SHIELD = add("aspis_twin_shield", AspisTwinShield::new, 0.9f, 2.1f, AspisTwinShield::attributes);
    public static final RegistryObject<EntityType<StymphalianHarpy>> STYMPHALIAN_HARPY = add("stymphalian_harpy", StymphalianHarpy::new, 0.8f, 1.6f, StymphalianHarpy::attributes);
    public static final RegistryObject<EntityType<BronzeCicada>> BRONZE_CICADA = add("bronze_cicada", BronzeCicada::new, 0.9f, 1.0f, BronzeCicada::attributes);
    public static final RegistryObject<EntityType<MazeScorpion>> MAZE_SCORPION = add("maze_scorpion", MazeScorpion::new, 1.6f, 1.2f, MazeScorpion::attributes);
    public static final RegistryObject<EntityType<Arachne>> ARACHNE = add("arachne", Arachne::new, 3.0f, 2.4f, Arachne::attributes);

    // ---- the Dwemer Ruin ----
    public static final RegistryObject<EntityType<ArcSpider>> ARC_SPIDER = add("arc_spider", ArcSpider::new, 1.3f, 0.9f, ArcSpider::attributes);
    public static final RegistryObject<EntityType<CofferMimic>> COFFER_MIMIC = add("coffer_mimic", CofferMimic::new, 1.0f, 1.6f, CofferMimic::attributes);
    public static final RegistryObject<EntityType<DwarvenBellows>> DWARVEN_BELLOWS = add("dwarven_bellows", DwarvenBellows::new, 0.8f, 2.3f, DwarvenBellows::attributes);
    public static final RegistryObject<EntityType<CrucibleGuardian>> CRUCIBLE_GUARDIAN = add("crucible_guardian", CrucibleGuardian::new, 1.6f, 1.9f, CrucibleGuardian::attributes);
    public static final RegistryObject<EntityType<PressureJunction>> PRESSURE_JUNCTION = add("pressure_junction", PressureJunction::new, 1.4f, 1.6f, PressureJunction::attributes);

    // ---- the Toxic Caves ----
    public static final RegistryObject<EntityType<SludgeSlime>> SLUDGE_SLIME = add("sludge_slime", SludgeSlime::new, 1.4f, 1.4f, SludgeSlime::attributes);
    public static final RegistryObject<EntityType<HazmatTrooper>> HAZMAT_TROOPER = add("hazmat_trooper", HazmatTrooper::new, 0.6f, 2.0f, HazmatTrooper::attributes);
    public static final RegistryObject<EntityType<BlisteredBrute>> BLISTERED_BRUTE = add("blistered_brute", BlisteredBrute::new, 1.6f, 1.7f, BlisteredBrute::attributes);
    public static final RegistryObject<EntityType<FalloutFly>> FALLOUT_FLY = add("fallout_fly", FalloutFly::new, 0.8f, 0.7f, FalloutFly::attributes);
    public static final RegistryObject<EntityType<SulfurShellback>> SULFUR_SHELLBACK = add("sulfur_shellback", SulfurShellback::new, 1.2f, 1.6f, SulfurShellback::attributes);
    public static final RegistryObject<EntityType<FalloutIncarnation>> FALLOUT_INCARNATION = add("fallout_incarnation", FalloutIncarnation::new, 1.6f, 4.0f, FalloutIncarnation::attributes);

    // ---- the Cursed Tomb ----
    public static final RegistryObject<EntityType<CanopicPriest>> CANOPIC_PRIEST = add("canopic_priest", CanopicPriest::new, 0.7f, 1.9f, CanopicPriest::attributes);
    public static final RegistryObject<EntityType<SarcophagusBearer>> SARCOPHAGUS_BEARER = add("sarcophagus_bearer", SarcophagusBearer::new, 0.9f, 2.1f, SarcophagusBearer::attributes);
    public static final RegistryObject<EntityType<MummyRevenant>> MUMMY_REVENANT = add("mummy_revenant", MummyRevenant::new, 0.9f, 3.0f, MummyRevenant::attributes);
    public static final RegistryObject<EntityType<SarcophagusCrab>> SARCOPHAGUS_CRAB = add("sarcophagus_crab", SarcophagusCrab::new, 3.0f, 2.2f, SarcophagusCrab::attributes);

    private KinFoes() {}

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            event = e;
            ATTRS.forEach(Runnable::run);
            event = null;
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.<net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers>addListener(
                com.groid.cinematics.memory.delve.kin.client.KinRenderer::register));
    }
}
