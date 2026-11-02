package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.lib.LivingEntitySquashAccessor;
import com.groid.cinematics.compat.vzling.wraith.init.ModEffect;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import com.groid.cinematics.compat.vzling.wraith.init.ModSoundEvent;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

public class JumpSmashSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 8;
    private Vec3 startPos;
    private Vec3 targetPos;
    private static final double JUMP_HEIGHT = 4.5D;

    public JumpSmashSkill() {
        super(8, 75, 24.0F, 80);
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.JUMP_SMASH;
    }

    public void tick(AncientWraithEntity entity) {
    }

    public void effect(AncientWraithEntity entity) {
        entity.getNavigation().stop();
        LivingEntity target = entity.getTarget();
        if (target != null) {
            if (entity.getSkillTick() == 0 && !entity.getMainHandItem().isEmpty()) {
                if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get())) {
                    SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.0F, "slash_start", "slash_end");
                } else if (entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get())) {
                    SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.5F, "slash_start", "slash_end");
                }
            }

            if (entity.getSkillTick() == 25) {
                this.startPos = entity.position();
                if (target != null && target.isAlive()) {
                    this.targetPos = target.position();
                } else {
                    this.targetPos = this.startPos;
                }

                entity.playSound((SoundEvent)ModSoundEvent.SHOOT.get(), 2.0F, 0.6F);
                EntityUtil.spawnTiltingBlocks(entity.level(), entity.blockPosition().below(), 1, 25.0F, 30);
                if (entity.level() instanceof ServerLevel level) {
                    level.sendParticles(new HorizontalRippleParticleOptions(4.0F, 10), entity.getX(), entity.getY() + 0.5D, entity.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }

            if (entity.getSkillTick() >= 25 && entity.getSkillTick() <= 40) {
                int t = entity.getSkillTick() - 25;
                double progress = (double)t / 15.0D;
                Vec3 horizontalPos = this.startPos.add(this.targetPos.subtract(this.startPos).scale(progress));
                double verticalOffset = 18.0D * progress * (1.0D - progress);
                Vec3 desiredVelocity = horizontalPos.subtract(entity.position()).add(0.0D, verticalOffset, 0.0D).scale(1.5D);
                entity.setDeltaMovement(desiredVelocity);
            }

            if (entity.level() instanceof ServerLevel serverLevel) {
                if (entity.getSkillTick() >= 25 && entity.getSkillTick() <= 40 && entity.getSkillTick() % 2 == 0) {
                    serverLevel.getChunkSource().broadcastAndSend(entity, new ClientboundTeleportEntityPacket(entity));
                }
            }

            if (entity.getSkillTick() == 40) {
                entity.setDeltaMovement(Vec3.ZERO);
            }

            if (entity.getSkillTick() == 47) {
                entity.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.2F);
            }

            if (entity.getSkillTick() == 50) {
                entity.playSound(SoundEvents.TOTEM_USE, 3.0F, 0.8F);
                BlockPos blockPosition = BlockPos.containing(VecUtil.offsetForward(entity.position().add(0.0D, -1.0D, 0.0D), 0.0F, entity.yBodyRot, 5.0D));
                Vec3 position = VecUtil.offsetForward(entity.position().add(0.0D, 0.25D, 0.0D), 0.0F, entity.yBodyRot, 4.0D);
                EntityUtil.spawnFallingBlocks(entity.level(), entity, blockPosition, 3, 0.5D, 1.0F);
                if (entity.level() instanceof ServerLevel slevel) {
                    slevel.sendParticles(new HorizontalRippleParticleOptions(8.0F, 10), position.x(), position.y(), position.z(), 0, 0.0D, 0.0D, 0.0D, 0.0D);

                    for(int i = 0; i < 40; ++i) {
                        double angle = entity.getRandom().nextDouble() * Math.PI * 2.0D;
                        slevel.sendParticles(ParticleTypes.SOUL, position.x(), position.y() + 0.5D, position.z(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                    }
                }

                CameraUtil.sendCameraShakePacket(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 24.0D, 2.7F, 20);
                Iterator var19 = entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get()) ? 4.0D : 3.15D), EntitySelector.NO_CREATIVE_OR_SPECTATOR).iterator();

                while(true) {
                    LivingEntity rangeTarget;
                    while(true) {
                        if (!var19.hasNext()) {
                            return;
                        }

                        rangeTarget = (LivingEntity)var19.next();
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

                    if (!shieldBroke && EntityUtil.doForceHurtTarget(entity, rangeTarget, false, 2.6F, 0.0F)) {
                        EntityUtil.forceAddEffect(rangeTarget, new MobEffectInstance((MobEffect)VLMobEffect.VERTIGO.get(), 20, 0, false, false));
                        if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get()) && entity.getRandom().nextFloat() < 0.3F) {
                            rangeTarget.addEffect(new MobEffectInstance((MobEffect)ModEffect.BROKEN_BONE.get(), 200, 0, false, true));
                        }

                        if (AnkaMobsConfig.SQUASH_EFFECT.get()) {
                            LivingEntitySquashAccessor.of(rangeTarget).setSquashTicks(AnkaMobsConfig.SQUASH_DURATION.get());
                        }

                        ItemStack helmet = rangeTarget.getItemBySlot(EquipmentSlot.HEAD);
                        if (!helmet.isEmpty() && helmet.isDamageableItem()) {
                            ItemStack helmetCopy = helmet.copy();
                            helmet.hurtAndBreak(helmet.getMaxDamage() / 5, rangeTarget, (e) -> e.broadcastBreakEvent(EquipmentSlot.HEAD));
                            rangeTarget.level().playSound((Player)null, rangeTarget.getX(), rangeTarget.getY(), rangeTarget.getZ(), SoundEvents.ITEM_BREAK, rangeTarget.getSoundSource(), 1.0F, 1.0F);
                            if (rangeTarget.level() instanceof ServerLevel serverLevel) {

                                for(int i = 0; i < 15; ++i) {
                                    serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, helmetCopy), rangeTarget.getX(), rangeTarget.getEyeY(), rangeTarget.getZ(), 1, (entity.getRandom().nextDouble() - 0.5D) * 0.5D, entity.getRandom().nextDouble() * 0.5D, (entity.getRandom().nextDouble() - 0.5D) * 0.5D, 0.1D);
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}
