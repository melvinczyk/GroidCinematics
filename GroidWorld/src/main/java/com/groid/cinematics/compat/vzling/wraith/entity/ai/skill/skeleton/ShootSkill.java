package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.skeleton;

import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;

public class ShootSkill extends BaseSkill<SoulSkeletonEntity> {
    public static final int ID = 1;
    private static final float ARROW_INACCURACY = 8.0F;

    public ShootSkill() {
        super(1, 40, 9.0F, 0);
    }

    public VzlingAnimation getAnimation(SoulSkeletonEntity entity) {
        return entity.SHOOT;
    }

    public void tick(SoulSkeletonEntity entity) {
    }

    public void effect(SoulSkeletonEntity entity) {
        LivingEntity target = entity.getTarget();
        entity.getNavigation().stop();
        if (target != null) {
            if (entity.getSkillTick() == 0) {
                entity.startUsingItem(ProjectileUtil.getWeaponHoldingHand(entity, (item) -> item instanceof BowItem));
            }

            if (entity.getSkillTick() >= 10 && entity.getSkillTick() <= 20) {
                entity.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }

            if (entity.getSkillTick() == 20) {
                ItemStack bow = entity.getItemInHand(ProjectileUtil.getWeaponHoldingHand(entity, (item) -> item instanceof BowItem));
                ItemStack arrowStack = entity.getProjectile(bow);
                if (arrowStack.isEmpty()) {
                    arrowStack = new ItemStack(Items.ARROW);
                }

                int pullTime = entity.getTicksUsingItem();
                float power = BowItem.getPowerForTime(pullTime);
                AbstractArrow arrow = ProjectileUtil.getMobArrow(entity, arrowStack, power);
                double d0 = target.getX() - entity.getX();
                double d1 = target.getY() + (double)target.getEyeHeight() * 0.5D - (entity.getY() + (double)entity.getEyeHeight());
                double d2 = target.getZ() - entity.getZ();
                arrow.setPos(entity.getX(), entity.getY() + (double)entity.getEyeHeight(), entity.getZ());
                arrow.shoot(d0, d1, d2, 1.6F, (float)(14 - entity.level().getDifficulty().getId() * 4) + 8.0F);
                entity.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (entity.getRandom().nextFloat() * 0.4F + 0.8F));
                entity.level().addFreshEntity(arrow);
                entity.stopUsingItem();
            }
        }

    }
}
