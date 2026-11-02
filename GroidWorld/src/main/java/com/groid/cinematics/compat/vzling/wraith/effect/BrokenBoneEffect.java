package com.groid.cinematics.compat.vzling.wraith.effect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BrokenBoneEffect extends MobEffect {
    private static final int DAMAGE_INTERVAL = 20;
    private static final float DAMAGE_PER_LEVEL = 0.5F;
    private static final double MOVEMENT_THRESHOLD = 1.0E-6D;
    private static final String LAST_X = "AnkaBrokenBoneX";
    private static final String LAST_Y = "AnkaBrokenBoneY";
    private static final String LAST_Z = "AnkaBrokenBoneZ";

    public BrokenBoneEffect() {
        super(MobEffectCategory.HARMFUL, 10920837);
    }

    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide) {
            if (hasMoved(entity)) {
                entity.hurt(entity.damageSources().magic(), 0.5F * (float)(amplifier + 1));
            }

        }
    }

    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    private static boolean hasMoved(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (!data.contains("AnkaBrokenBoneX")) {
            remember(data, x, y, z);
            return false;
        } else {
            double dx = x - data.getDouble("AnkaBrokenBoneX");
            double dy = y - data.getDouble("AnkaBrokenBoneY");
            double dz = z - data.getDouble("AnkaBrokenBoneZ");
            remember(data, x, y, z);
            return dx * dx + dy * dy + dz * dz > 1.0E-6D;
        }
    }

    private static void remember(CompoundTag data, double x, double y, double z) {
        data.putDouble("AnkaBrokenBoneX", x);
        data.putDouble("AnkaBrokenBoneY", y);
        data.putDouble("AnkaBrokenBoneZ", z);
    }
}
