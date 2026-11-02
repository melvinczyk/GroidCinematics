package com.groid.cinematics.added.devourer.entity.segment;

import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class DevourerTailEntity
extends DevourerSegmentEntity {
    public DevourerTailEntity(EntityType<? extends DevourerTailEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getGeoModelResource() {
        return new ResourceLocation("groidcinematics", "geo/devourer/devourer_tail.geo.json");
    }

    @Override
    public ResourceLocation getGeoTextureResource() {
        return new ResourceLocation("groidcinematics", "textures/devourer/entity/devourer_of_gods.png");
    }
}

