package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.lib.LivingEntitySquashAccessor;
import com.groid.cinematics.compat.vzling.wraith.init.ModEffect;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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

public class SmashSkill extends BaseSkill<AncientWraithEntity> {
    public static final int ID = 0;

    public SmashSkill() {
        super(0, 50, 4.5F, 80);
    }

    public VzlingAnimation getAnimation(AncientWraithEntity entity) {
        return entity.SMASH;
    }

    public void tick(AncientWraithEntity entity) {
    }

    public void effect(AncientWraithEntity entity) {
        entity.getNavigation().stop();
        if (entity.getSkillTick() == 0 && !entity.getMainHandItem().isEmpty()) {
            if (entity.getMainHandItem().is((Item)ModItem.WRAITH_MACE.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.0F, "slash_start", "slash_end");
            } else if (entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get())) {
                SlashTrailParticleOptions.spawn(entity, 6, 232, 248, this.getDuration(), 1.5F, "slash_start", "slash_end");
            }
        }

        if (entity.getSkillTick() == 32) {
            entity.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.2F);
        }

        if (entity.getSkillTick() == 35) {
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
            Iterator var12 = entity.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(entity.getMainHandItem().is((Item)ModItem.WRAITH_GREATSWORD.get()) ? 4.0D : 3.15D), EntitySelector.NO_CREATIVE_OR_SPECTATOR).iterator();

            while(true) {
                LivingEntity rangeTarget;
                while(true) {
                    if (!var12.hasNext()) {
                        return;
                    }

                    rangeTarget = (LivingEntity)var12.next();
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
