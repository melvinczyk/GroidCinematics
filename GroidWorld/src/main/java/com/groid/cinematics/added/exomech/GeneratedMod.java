package com.groid.cinematics.added.exomech;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: by hand, in place of Exo Mech's mod class (tools/port_exo.py). Its registries under {@code groidcinematics:exo_<id>}; its resources keep the
 * {@code exo_mech} namespace ({@link #id}: the rigs, textures and sounds are read from assets/exo_mech/). No items (the relay's item, the music disc),
 * no creative tab, no battle music. Its three configs are registered from Groid World, under their own file names.
 */
public final class GeneratedMod {
    public static final String MOD_ID = "exo_mech";
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
    public static final RegistryObject<Block> RELAY = BLOCKS.register("exo_assembly_relay", AssemblyRelayBlock::new);
    public static final RegistryObject<EntityType<ExoProjectileEntity>> PROJECTILE = ENTITIES.register("exo_projectile", () -> EntityType.Builder.<ExoProjectileEntity>of(ExoProjectileEntity::new, MobCategory.MISC).sized(0.3F, 0.3F).noSave().noSummon().clientTrackingRange(128).updateInterval(1).build("groidcinematics:exo_projectile"));
    public static final RegistryObject<EntityType<MechEntity>> MECH = ENTITIES.register("exo_stellar_mech", () -> EntityType.Builder.<MechEntity>of(MechEntity::new, MobCategory.MISC).sized(4.4F, 4.5F).clientTrackingRange(128).updateInterval(1).build("groidcinematics:exo_stellar_mech"));
    public static final RegistryObject<EntityType<GeometryEffectEntity>> EFFECT = ENTITIES.register("exo_geometry_effect", () -> EntityType.Builder.<GeometryEffectEntity>of(GeometryEffectEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().clientTrackingRange(128).updateInterval(1).build("groidcinematics:exo_geometry_effect"));
    public static final RegistryObject<EntityType<HologramEntity>> HOLOGRAM = ENTITIES.register("exo_hologram", () -> EntityType.Builder.<HologramEntity>of(HologramEntity::new, MobCategory.MISC).sized(1.8F, 2.9F).noSave().noSummon().clientTrackingRange(5).updateInterval(10).build("groidcinematics:exo_hologram"));
    public static final RegistryObject<SoundEvent> PROJECTION_OPEN = sound("projection_open");
    public static final RegistryObject<SoundEvent> PROJECTION_CONFIRM = sound("projection_confirm");
    public static final RegistryObject<SoundEvent> TEXT_REVEAL = sound("text_reveal");
    public static final RegistryObject<SoundEvent> HIT_CONFIRM = sound("hit_confirm");
    public static final RegistryObject<SoundEvent> HYDRAULIC = sound("hydraulic");
    public static final RegistryObject<SoundEvent> GEARS = sound("gears");
    public static final RegistryObject<SoundEvent> IMPACT = sound("impact");
    public static final RegistryObject<SoundEvent> ASSEMBLY = sound("assembly");
    public static final RegistryObject<SoundEvent> ARMOR_HIT = sound("armor_hit");
    public static final RegistryObject<SoundEvent> ARMOR_RICOCHET = sound("armor_ricochet");
    /** Its battle theme: never played in a memory (EncounterPresentation's music is cut); kept registered so its code still links. */
    public static final RegistryObject<SoundEvent> BATTLE_MUSIC = sound("exo_battle");

    private GeneratedMod() {}

    /** Plays exo_mech:&lt;name&gt; (assets/exo_mech/sounds.json), registered as groidcinematics:exo_&lt;name&gt;. */
    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register("exo_" + name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(MECH.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 1800.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ATTACK_DAMAGE, 5.0D).build()));
        ModLoadingContext.get().registerConfig(Type.SERVER, MechConfig.SPEC, "starmech-server.toml");
        ModLoadingContext.get().registerConfig(Type.CLIENT, MechClientConfig.SPEC, "exo_mech-client.toml");
        ModLoadingContext.get().registerConfig(Type.COMMON, MechHealthConfig.SPEC, "exo_mech-health.toml");
        SelectionNetwork.register();
    }
}
