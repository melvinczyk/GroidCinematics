package com.groid.cinematics.added.bestiary;

import com.groid.cinematics.added.bestiary.entity.LightningSpearEntity;
import com.groid.cinematics.added.bestiary.entity.SkarrnCorpseEntity;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** GROID: by hand, Skarrn's types from Vaskar's Bestiary's mod class (tools/port_bestiary.py): groidcinematics:bs_skarrn and what it throws and leaves. No items. */
public final class SkarrnMod {
    public static final String MODID = "bestiary";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "bestiary");
    public static final DeferredHolder<EntityType<?>, EntityType<SkarrnEntity>> SKARRN = ENTITIES.register("skarrn", () -> EntityType.Builder.of(SkarrnEntity::new, MobCategory.MONSTER).sized(2.2f, 3.3f).clientTrackingRange(10).fireImmune().build("bs_skarrn"));
    public static final DeferredHolder<EntityType<?>, EntityType<LightningSpearEntity>> LIGHTNING_SPEAR = ENTITIES.register("lightning_spear", () -> EntityType.Builder.of(LightningSpearEntity::new, MobCategory.MISC).sized(0.7f, 0.7f).clientTrackingRange(8).updateInterval(1).fireImmune().build("bs_lightning_spear"));
    public static final DeferredHolder<EntityType<?>, EntityType<SkarrnCorpseEntity>> SKARRN_CORPSE = ENTITIES.register("skarrn_corpse", () -> EntityType.Builder.of(SkarrnCorpseEntity::new, MobCategory.MISC).sized(2.6f, 1.5f).clientTrackingRange(10).fireImmune().build("bs_skarrn_corpse"));

    private SkarrnMod() {}
}
