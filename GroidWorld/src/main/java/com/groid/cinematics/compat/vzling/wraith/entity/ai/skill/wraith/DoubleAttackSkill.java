package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.init.ModEffect;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import java.util.Iterator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;
import vzling.lib.particle.VerticalRippleParticleOptions;
import vzling.lib.util.CameraUtil;
import vzling.lib.util.EntityUtil;
import vzling.lib.util.VecUtil;

public class DoubleAttackSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 1;

    public DoubleAttackSkill() {
        super(1, 70, 4.0F, 80);
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.DOUBLE_ATTACK;
    }

    public void tick(AncientWraithEntity entity) {
        LivingEntity target = entity.getTarget();
        Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 0.25D, 0.0D), 0.0F, entity.yBodyRot, 1.0D);
        if (target != null && entity.getSkillTick() == 25) {
            target.invulnerableTime = 0;
            CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 12.0D, 2.2F, 10);
            if (EntityUtil.doForceHurtTarget(entity, target, false, 1.1F, 0.0F)) {
                entity.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.8F);
                if (target.level() instanceof ServerLevel slevel) {
                    Vec3 direction = Vec3.directionFromRotation(-entity.getXRot(), entity.yHeadRot).scale(0.25D);
                    slevel.sendParticles(new VerticalRippleParticleOptions(0.0F, -entity.yBodyRot, 0.0F, 2.5F, 10), position.x(), position.y() + 1.0D, position.z(), 0, direction.x(), direction.y(), direction.z(), 1.0D);
                }

                EntityUtil.knockback(target, 0.75D, entity.getX() - target.getX(), entity.getZ() - target.getZ());
                if (entity.level() instanceof ServerLevel slevel) {

                    for(int i = 0; i < 20; ++i) {
                        double angle = entity.getRandom().nextDouble() * Math.PI * 2.0D;
                        slevel.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 0.5D, target.getZ(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                    }
                }
            }
        }

    }

    public void effect(AncientWraithEntity entity) {
        LivingEntity target = entity.getTarget();
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 35 && !entity.getMainHandItem().isEmpty()) {
            if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration() - 35, 1.0F, "slash_start", "slash_end");
            } else if (entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration() - 35, 1.5F, "slash_start", "slash_end");
            }
        }

        if (entity.getSkillTick() == 22 || entity.getSkillTick() == 47) {
            if (target != null && (double)entity.distanceTo(target) > 2.0D) {
                Vec3 direction = target.position().subtract(entity.position()).normalize().scale(0.75D);
                entity.setDeltaMovement(direction.x(), 0.0D, direction.z());
            }

            entity.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.2F);
            CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 12.0D, 1.2F, 5);
        }

        if (entity.getSkillTick() == 50) {
            Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 0.25D, 0.0D), 0.0F, entity.yBodyRot, 3.0D);
            Iterator var4 = entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get()) ? 4.0D : 3.5D), EntitySelector.NO_CREATIVE_OR_SPECTATOR).iterator();

            while(true) {
                LivingEntity rangeTarget;
                while(true) {
                    if (!var4.hasNext()) {
                        return;
                    }

                    rangeTarget = (LivingEntity)var4.next();
                    if (rangeTarget != entity && !entity.isAlliedTo(rangeTarget)) {
                        if (!(rangeTarget instanceof SoulSkeletonEntity)) {
                            break;
                        }

                        SoulSkeletonEntity soulSkeleton = (SoulSkeletonEntity)rangeTarget;
                        if (soulSkeleton.getOwner() == null || !soulSkeleton.getOwner().getUUID().equals(entity.getUUID())) {
                            break;
                        }
                    }
                }

                if (EntityUtil.doForceHurtTarget(entity, rangeTarget, false, 1.2F, 0.0F)) {
                    if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get()) && entity.getRandom().nextFloat() < 0.3F) {
                        rangeTarget.addEffect(new MobEffectInstance((MobEffect)ModEffect.BROKEN_BONE.get(), 200, 0, false, true));
                    }

                    EntityUtil.knockback(target, 2.0D, entity.getX() - target.getX(), entity.getZ() - target.getZ());
                    entity.playSound(SoundEvents.ANVIL_PLACE, 2.0F, 0.5F);
                    if (entity.level() instanceof ServerLevel slevel) {

                        for(int i = 0; i < 20; ++i) {
                            double angle = entity.getRandom().nextDouble() * Math.PI * 2.0D;
                            slevel.sendParticles(ParticleTypes.SOUL, rangeTarget.getX(), rangeTarget.getY() + 0.5D, rangeTarget.getZ(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                        }
                    }
                }
            }
        }
    }
}
