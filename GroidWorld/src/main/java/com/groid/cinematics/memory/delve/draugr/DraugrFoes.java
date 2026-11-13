package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Draugr Barrow's mobs of ours (docs/proposals/DUNGEON_ROSTER_EXPANSION.md, the Draugr wave): four minibosses on Mebahel's Draugr models
 * (Jarl, Wraith Lord, Frost Völva, Skull Herald and its flying head) and the Cairnbearer with its chest. Models, textures and animations:
 * assets/groidcinematics/{geo,animations,textures/entity}/delve/&lt;id&gt; (tools/variant_models.py, tools/draugr_anims.py, tools/bb_variants.py);
 * effects: vfx/delve/draugr (tools/gen_draugr_vfx.py). Hitboxes are the Draugr's at each one's render scale.
 */
public final class DraugrFoes {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);

    public static final RegistryObject<EntityType<DraugrJarl>> DRAUGR_JARL = TYPES.register("draugr_jarl",
            () -> EntityType.Builder.of(DraugrJarl::new, MobCategory.MONSTER).sized(0.85f, 2.6f).clientTrackingRange(10).build("draugr_jarl"));
    public static final RegistryObject<EntityType<WraithLord>> WRAITH_LORD = TYPES.register("wraith_lord",
            () -> EntityType.Builder.of(WraithLord::new, MobCategory.MONSTER).sized(0.8f, 2.5f).clientTrackingRange(10).build("wraith_lord"));
    public static final RegistryObject<EntityType<FrostVolva>> FROST_VOLVA = TYPES.register("frost_volva",
            () -> EntityType.Builder.of(FrostVolva::new, MobCategory.MONSTER).sized(0.75f, 2.3f).clientTrackingRange(10).build("frost_volva"));
    public static final RegistryObject<EntityType<SkullHerald>> SKULL_HERALD = TYPES.register("skull_herald",
            () -> EntityType.Builder.of(SkullHerald::new, MobCategory.MONSTER).sized(0.85f, 2.6f).clientTrackingRange(10).build("skull_herald"));
    public static final RegistryObject<EntityType<HeraldHead>> HERALD_HEAD = TYPES.register("herald_head",
            () -> EntityType.Builder.of(HeraldHead::new, MobCategory.MONSTER).sized(0.6f, 0.6f).clientTrackingRange(10).build("herald_head"));
    public static final RegistryObject<EntityType<Cairnbearer>> CAIRNBEARER = TYPES.register("cairnbearer",
            () -> EntityType.Builder.of(Cairnbearer::new, MobCategory.MONSTER).sized(1.2f, 2.8f).clientTrackingRange(10).build("cairnbearer"));
    public static final RegistryObject<EntityType<CairnChest>> CAIRN_CHEST = TYPES.register("cairn_chest",
            () -> EntityType.Builder.of(CairnChest::new, MobCategory.MONSTER).sized(1.0f, 0.8f).clientTrackingRange(8).build("cairn_chest"));

    private DraugrFoes() {}

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(DraugrFoes::attributes);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.<net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers>addListener(com.groid.cinematics.memory.delve.draugr.client.BarrowRenderer::register));
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(DRAUGR_JARL.get(), DraugrJarl.attributes().build());
        e.put(WRAITH_LORD.get(), WraithLord.attributes().build());
        e.put(FROST_VOLVA.get(), FrostVolva.attributes().build());
        e.put(SKULL_HERALD.get(), SkullHerald.attributes().build());
        e.put(HERALD_HEAD.get(), HeraldHead.attributes().build());
        e.put(CAIRNBEARER.get(), Cairnbearer.attributes().build());
        e.put(CAIRN_CHEST.get(), CairnChest.attributes().build());
    }
}
