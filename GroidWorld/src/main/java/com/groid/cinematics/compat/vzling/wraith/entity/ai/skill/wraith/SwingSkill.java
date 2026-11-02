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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;
import vzling.lib.particle.VerticalRippleParticleOptions;
import vzling.lib.util.CameraUtil;
import vzling.lib.util.EntityUtil;
import vzling.lib.util.VecUtil;

public class SwingSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 2;

    public SwingSkill() {
        super(2, 50, 4.0F, 80);
    }

    public void tick(AncientWraithEntity entity) {
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.SWING;
    }

    public void effect(AncientWraithEntity entity) {
        LivingEntity target = entity.getTarget();
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 0 && !entity.getMainHandItem().isEmpty()) {
            if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.0F, "slash_start", "slash_end");
            } else if (entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.5F, "slash_start", "slash_end");
            }
        }

        if (entity.getSkillTick() == 27) {
            if (target != null && (double)entity.distanceTo(target) > 2.0D) {
                Vec3 direction = target.position().subtract(entity.position()).normalize().scale(0.75D);
                entity.setDeltaMovement(direction.x(), 0.0D, direction.z());
            }

            entity.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.2F);
            CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 12.0D, 1.2F, 5);
        }

        if (entity.getSkillTick() == 30) {
            Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 0.25D, 0.0D), 0.0F, entity.yBodyRot, 2.25D);
            Iterator var4 = entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get()) ? 3.75D : 3.0D), EntitySelector.NO_CREATIVE_OR_SPECTATOR).iterator();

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

                boolean shieldBroke = false;
                if (rangeTarget instanceof Player) {
                    Player player = (Player)rangeTarget;
                    if (player.isBlocking()) {
                        ItemStack shield = player.getUseItem();
                        player.getCooldowns().addCooldown(shield.getItem(), 140);
                        player.stopUsingItem();
                        player.level().playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BREAK, player.getSoundSource(), 1.0F, 1.0F);
                        if (player.level() instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0D, player.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.5D);
                        }

                        shieldBroke = true;
                    }
                }

                if (!shieldBroke && EntityUtil.doForceHurtTarget(entity, rangeTarget, false, 1.4F, 0.0F)) {
                    if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get()) && entity.getRandom().nextFloat() < 0.3F) {
                        rangeTarget.addEffect(new MobEffectInstance((MobEffect)ModEffect.BROKEN_BONE.get(), 200, 0, false, true));
                    }

                    EntityUtil.knockback(target, 1.25D, entity.getX() - target.getX(), entity.getZ() - target.getZ());
                    entity.playSound(SoundEvents.ANVIL_PLACE, 2.0F, 0.5F);
                    if (target.level() instanceof ServerLevel slevel) {
                        Vec3 direction = Vec3.directionFromRotation(-entity.getXRot(), entity.yHeadRot).scale(0.25D);
                        slevel.sendParticles(new VerticalRippleParticleOptions(0.0F, -entity.yBodyRot, 0.0F, 2.5F, 10), position.x(), position.y() + 1.0D, position.z(), 0, direction.x(), direction.y(), direction.z(), 1.0D);
                    }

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
