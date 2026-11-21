package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith;

import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.lib.LivingEntitySquashAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ai.skill.BaseSkill;
import vzling.lib.init.VLMobEffect;
import vzling.lib.particle.HorizontalRippleParticleOptions;
import vzling.lib.util.CameraUtil;
import vzling.lib.util.EntityUtil;
import vzling.lib.util.VecUtil;

public class SummonSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 3;

    public SummonSkill() {
        super(3, 65, 4.5F, 440);
    }

    public void tick(AncientWraithEntity entity) {
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.SUMMON;
    }

    public void effect(AncientWraithEntity entity) {
        LivingEntity target = entity.getTarget();
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 22) {
            entity.level().playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 3.0F, 0.8F);
            BlockPos blockPosition = BlockPos.containing(VecUtil.offsetForward(entity.position().add(0.0D, -1.0D, 0.0D), 0.0F, entity.yBodyRot, 1.0D));
            Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 0.25D, 0.0D), 0.0F, entity.yBodyRot, 1.0D);
            EntityUtil.spawnFallingBlocks(entity.level(), entity, blockPosition, 2, 0.5D, 1.0F);
            CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 16.0D, 1.2F, 5);
            if (entity.level() instanceof ServerLevel slevel) {
                slevel.sendParticles(new HorizontalRippleParticleOptions(6.0F, 10), position.x(), position.y(), position.z(), 0, 0.0D, 0.0D, 0.0D, 0.0D);

                for(int i = 0; i < 40; ++i) {
                    double angle = entity.getRandom().nextDouble() * Math.PI * 2.0D;
                    slevel.sendParticles(ParticleTypes.SOUL, position.x(), position.y() + 0.5D, position.z(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                }
            }

            for(LivingEntity rangeTarget : entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(2.5D), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
                if (rangeTarget != entity && !entity.isAlliedTo(rangeTarget)) {
                    if (rangeTarget instanceof SoulSkeletonEntity) {
                        SoulSkeletonEntity soulSkeleton = (SoulSkeletonEntity)rangeTarget;
                        if (soulSkeleton.getOwner() != null && soulSkeleton.getOwner().getUUID().equals(entity.getUUID())) {
                            continue;
                        }
                    }

                    if (EntityUtil.doForceHurtTarget(entity, rangeTarget, false, 1.4F, 0.0F)) {
                        EntityUtil.forceAddEffect(rangeTarget, new MobEffectInstance((MobEffect)VLMobEffect.VERTIGO.get(), 20, 0, false, false));
                        if (AnkaMobsConfig.SQUASH_EFFECT.get()) {
                            LivingEntitySquashAccessor.of(rangeTarget).setSquashTicks(AnkaMobsConfig.SQUASH_DURATION.get());
                        }
                    }
                }
            }

            if (!entity.level().isClientSide) {
                int[][] offsets = new int[][]{{4, 4}, {-4, 4}, {-4, -4}, {4, -4}};

                for(int[] offset : offsets) {
                    BlockPos spawnPos = entity.findSpawnPosition(entity.getBlockX() + offset[0], entity.getBlockY(), entity.getBlockZ() + offset[1]);
                    SoulSkeletonEntity skeleton = new SoulSkeletonEntity(entity.level(), true);
                    if (skeleton != null) {
                        skeleton.setPos((double)spawnPos.getX() + 0.5D, (double)spawnPos.getY(), (double)spawnPos.getZ() + 0.5D);
                        skeleton.setOwner(entity);
                        if (entity.getTarget() != null) {
                            skeleton.setTarget(entity.getTarget());
                        }

                        skeleton.applyRandomEquipment();
                        skeleton.setPersistenceRequired();
                        entity.level().addFreshEntity(skeleton);
                        entity.level().playSound((Player)null, spawnPos, SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.0F, 1.0F);
                    }
                }
            }
        }

    }
}
