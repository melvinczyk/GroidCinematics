package com.groid.cinematics.added.monsterexpansion.event;

import com.groid.cinematics.added.monsterexpansion.entity.client.*;
import com.groid.cinematics.added.monsterexpansion.entity.custom.*;
import com.groid.cinematics.added.monsterexpansion.entity.layers.MonsterModelLayers;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

/** GROID: the original's mod-bus events cut to the five mobs: model layers and attributes (registered by MonsterExpansionBoot; spawn placements, items and armour layers are not ported). */
public class ModEventBusEvents {
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MonsterModelLayers.SKRYTHE_LAYER, SkrytheModel::createBodyLayer);
        event.registerLayerDefinition(MonsterModelLayers.RHYZA_LAYER, RhyzaModel::createBodyLayer);
        event.registerLayerDefinition(MonsterModelLayers.LEIVEKILTH_LAYER, LeivekilthModel::createBodyLayer);
        event.registerLayerDefinition(MonsterModelLayers.RAKOTH_LAYER, RakothModel::createBodyLayer);
        event.registerLayerDefinition(SupercooledOrbModel.LAYER_LOCATION, SupercooledOrbModel::createBodyLayer);
        event.registerLayerDefinition(IceSpikeMarkerModel.LAYER_LOCATION, IceSpikeMarkerModel::createBodyLayer);
        event.registerLayerDefinition(TarSlugMarkerModel.LAYER_LOCATION, TarSlugMarkerModel::createBodyLayer);
        event.registerLayerDefinition(DistortionOrbModel.LAYER_LOCATION, DistortionOrbModel::createBodyLayer);
        event.registerLayerDefinition(SoundSphereModel.LAYER_LOCATION, SoundSphereModel::createBodyLayer);
        event.registerLayerDefinition(SkrytheTailModel.LAYER_LOCATION, SkrytheTailModel::createBodyLayer);
        event.registerLayerDefinition(RhyzaTailModel.LAYER_LOCATION, RhyzaTailModel::createBodyLayer);
        event.registerLayerDefinition(LeivekilthTailModel.LAYER_LOCATION, LeivekilthTailModel::createBodyLayer);
        event.registerLayerDefinition(RakothTailModel.LAYER_LOCATION, RakothTailModel::createBodyLayer);
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType) ModEntities.SKRYTHE.get(), SkrytheEntity.createAttributes().build());
        event.put((EntityType) ModEntities.SKRYTHE_PART.get(), SkrythePartEntity.createAttributes().build());
        event.put((EntityType) ModEntities.RHYZA.get(), RhyzaEntity.createAttributes().build());
        event.put((EntityType) ModEntities.RHYZA_PART.get(), RhyzaPartEntity.createAttributes().build());
        event.put((EntityType) ModEntities.LEIVEKILTH.get(), LeivekilthEntity.createAttributes().build());
        event.put((EntityType) ModEntities.LEIVEKILTH_PART.get(), LeivekilthPartEntity.createAttributes().build());
        event.put((EntityType) ModEntities.RAKOTH.get(), RakothEntity.createAttributes().build());
        event.put((EntityType) ModEntities.RAKOTH_PART.get(), RakothPartEntity.createAttributes().build());
    }
}
