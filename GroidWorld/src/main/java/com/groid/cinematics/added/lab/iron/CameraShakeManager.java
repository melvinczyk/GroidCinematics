package com.groid.cinematics.added.lab.iron;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;

/** GROID: Iron's camera shake through Travel Optics' own screen-shake entity. */
public final class CameraShakeManager {
    private CameraShakeManager() {}

    public static void addCameraShake(CameraShakeData d) {
        if (d.level.isClientSide) return;
        TOScreenShakeEntity.createScreenShake(d.level, d.origin, d.radius, 0.12f, d.duration, 5, 10, false);
    }
}
