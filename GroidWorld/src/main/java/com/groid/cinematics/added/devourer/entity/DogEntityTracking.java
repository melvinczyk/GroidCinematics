package com.groid.cinematics.added.devourer.entity;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogFireballEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import net.minecraft.world.entity.Entity;

public final class DogEntityTracking {
    private DogEntityTracking() {
    }

    public static boolean ignoresViewDistance(Entity entity) {
        boolean ours = entity instanceof DevourerHeadEntity || entity instanceof DevourerSegmentEntity || entity instanceof DogLaserVolleyEntity || entity instanceof DogFireballEntity || entity instanceof CosmicWormRitualEntity;
        return ours && (Boolean)DogConfig.COMMON.extendBossTrackingRange.get() != false;
    }
}

