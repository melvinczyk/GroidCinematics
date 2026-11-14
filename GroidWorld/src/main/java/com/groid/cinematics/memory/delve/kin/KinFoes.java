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
    public static final RegistryObject<EntityType<Gibbeted>> GIBBETED = add("gibbeted", Gibbeted::new, 0.7f, 2.0f, Gibbeted::attributes);
    public static final RegistryObject<EntityType<EchoReliquary>> ECHO_RELIQUARY = add("echo_reliquary", EchoReliquary::new, 1.5f, 1.4f, EchoReliquary::attributes);
    public static final RegistryObject<EntityType<Hollowmaw>> HOLLOWMAW = add("hollowmaw", Hollowmaw::new, 2.4f, 3.0f, Hollowmaw::attributes);

    // ---- the Labyrinth of Asterion ----
    public static final RegistryObject<EntityType<AspisTwinShield>> ASPIS_TWIN_SHIELD = add("aspis_twin_shield", AspisTwinShield::new, 0.9f, 2.1f, AspisTwinShield::attributes);
    public static final RegistryObject<EntityType<StymphalianHarpy>> STYMPHALIAN_HARPY = add("stymphalian_harpy", StymphalianHarpy::new, 0.8f, 1.6f, StymphalianHarpy::attributes);
    public static final RegistryObject<EntityType<BronzeCicada>> BRONZE_CICADA = add("bronze_cicada", BronzeCicada::new, 0.9f, 1.0f, BronzeCicada::attributes);
    public static final RegistryObject<EntityType<MazeScorpion>> MAZE_SCORPION = add("maze_scorpion", MazeScorpion::new, 1.6f, 1.2f, MazeScorpion::attributes);
    public static final RegistryObject<EntityType<Arachne>> ARACHNE = add("arachne", Arachne::new, 3.0f, 2.4f, Arachne::attributes);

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
