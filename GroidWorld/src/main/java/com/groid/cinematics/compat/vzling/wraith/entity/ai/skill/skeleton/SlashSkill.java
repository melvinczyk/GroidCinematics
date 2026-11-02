package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.skeleton;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;
import vzling.lib.util.EntityUtil;

public class SlashSkill extends BaseSkill<SoulSkeletonEntity> {
    public static final int ID = 0;

    public SlashSkill() {
        super(0, 30, 2.5F, 0);
    }

    public VzlingAnimation getAnimation(SoulSkeletonEntity entity) {
        return entity.getRandom().nextBoolean() ? entity.SPIKE : entity.SLASH;
    }

    public void tick(SoulSkeletonEntity entity) {
        LivingEntity target = entity.getTarget();
        if (target != null && entity.getSkillTick() == 10) {
            EntityUtil.doForceHurtTarget(entity, target, false, 1.0F, 0.0F);
        }

    }

    public void effect(SoulSkeletonEntity entity) {
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 0 && !entity.getMainHandItem().isEmpty()) {
            if (entity.getMainHandItem().is(Items.DIAMOND_SWORD)) {
                SlashTrailParticleOptions.spawn(entity, 51, 235, 203, this.getDuration(), 1.2F, "right_item", "slash_end");
            } else {
                SlashTrailParticleOptions.spawn(entity, 216, 216, 216, this.getDuration(), 1.2F, "right_item", "slash_end");
            }
        }

        LivingEntity target = entity.getTarget();
        if (target != null) {
            if (entity.getSkillTick() == 8) {
                entity.playSound(SoundEvents.PLAYER_ATTACK_SWEEP);
            }

            if (entity.getSkillTick() == 10) {
                Vec3 direction = target.position().subtract(entity.position()).normalize().scale(0.25D);
                entity.setDeltaMovement(direction.x, 0.0D, direction.z);
            }
        }

    }
}
