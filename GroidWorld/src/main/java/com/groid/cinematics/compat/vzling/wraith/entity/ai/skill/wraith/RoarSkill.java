package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith;

import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;
import vzling.lib.init.VLMobEffect;
import vzling.lib.particle.VerticalRippleParticleOptions;
import vzling.lib.util.CameraUtil;
import vzling.lib.util.EntityUtil;
import vzling.lib.util.VecUtil;

public class RoarSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 5;

    public RoarSkill() {
        super(5, 70, 8.0F, 120);
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.ROAR;
    }

    public void tick(AncientWraithEntity entity) {
    }

    public void effect(AncientWraithEntity entity) {
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 1) {
            entity.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.0F, 1.0F);
        }

        if (entity.getSkillTick() == 18) {
            entity.playSound(SoundEvents.WARDEN_ROAR, 2.0F, 0.7F);
            CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 16.0D, 3.0F, 32);
        }

        if (entity.getSkillTick() >= 25 && entity.getSkillTick() < 55) {
            for(LivingEntity rangeTarget : entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(entity.getX(), entity.getY(), entity.getZ(), entity.getX(), entity.getY(), entity.getZ())).inflate(6.0D), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
                if (rangeTarget != entity && !entity.isAlliedTo(rangeTarget)) {
                    if (rangeTarget instanceof SoulSkeletonEntity) {
                        SoulSkeletonEntity soulSkeleton = (SoulSkeletonEntity)rangeTarget;
                        if (soulSkeleton.getOwner() != null && soulSkeleton.getOwner().getUUID().equals(entity.getUUID())) {
                            continue;
                        }
                    }

                    EntityUtil.forceAddEffect(rangeTarget, new MobEffectInstance((MobEffect)VLMobEffect.VERTIGO.get(), 40, 0, false, false));
                }
            }

            if (entity.tickCount % 5 == 0) {
                if (entity.level() instanceof ServerLevel level) {
                    Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 2.5D, 0.0D), 0.0F, entity.yBodyRot, 2.5D);
                    Vec3 direction = Vec3.directionFromRotation(0.0F, entity.yHeadRot).scale(0.25D);
                    level.sendParticles(new VerticalRippleParticleOptions(0.0F, -entity.yHeadRot, 0.0F, 2.0F, 10), position.x(), position.y(), position.z(), 0, direction.x(), direction.y(), direction.z(), 1.0D);
                }
            }
        }

    }
}
