package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorXProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorZProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGAttackProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGBaseAttackProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGFireFallMegaProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGFireballAtProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGSplashProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.IGUpperAtProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class InfinityGolemActionProgressProcedure {
    public static String execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionState) {
        if (entity == null) {
            return "";
        }
        String currentAnimation = "";
        double tickCal = 0.0;
        double mul = 0.0;
        if (actionState == 0.0) {
            if (entity.getPersistentData().getBoolean("tryingToMove")) {
                tickCal = entity.tickCount % 40;
                if (tickCal == 0.0) {
                    LivingEntity _livingEntity2;
                    if (entity instanceof LivingEntity && (_livingEntity2 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity2.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(1.0);
                    }
                    currentAnimation = "walk1";
                } else if (tickCal == 19.0) {
                    LivingEntity _livingEntity3;
                    if (entity instanceof LivingEntity && (_livingEntity3 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity3.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(2.0);
                    }
                    currentAnimation = "walk2";
                }
            } else {
                currentAnimation = "Idl";
            }
        } else {
            entity.getPersistentData().putDouble("actionTicks", entity.getPersistentData().getDouble("actionTicks") + 1.0);
            if (actionState <= 2.0) {
                if (entity.getPersistentData().getDouble("actionTicks") > 4.0 && entity.getPersistentData().getDouble("actionProgress") == 0.0) {
                    entity.getPersistentData().putDouble("actionProgress", 1.0);
                    if (world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_trapdoor.close")), SoundSource.HOSTILE, 1.0f, 0.5f);
                        } else {
                            _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_trapdoor.close")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                        }
                    }
                } else if (entity.getPersistentData().getDouble("actionTicks") < 16.0 && entity.getPersistentData().getDouble("actionProgress") == 1.0) {
                    LivingEntity _livingEntity15;
                    mul = entity.onGround() || !world.getBlockState(BlockPos.containing((double)x, (double)(y - 0.2), (double)z)).getFluidState().isSource() ? 0.5 : 0.1;
                    mul = (entity instanceof LivingEntity && (_livingEntity15 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? _livingEntity15.getAttribute(Attributes.MOVEMENT_SPEED).getValue() : 0.0) * mul;
                    entity.push(CalculateFlatViewVectorXProcedure.execute(((LivingEntity)entity).yBodyRot) * mul, 0.0, CalculateFlatViewVectorZProcedure.execute(((LivingEntity)entity).yBodyRot) * mul);
                } else if (entity.getPersistentData().getDouble("actionTicks") > 16.0 && entity.getPersistentData().getDouble("actionProgress") == 1.0) {
                    entity.getPersistentData().putDouble("actionProgress", 2.0);
                    if ((entity.onGround() || !world.getBlockState(BlockPos.containing((double)x, (double)(y - 0.2), (double)z)).getFluidState().isSource()) && world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.step")), SoundSource.HOSTILE, 1.0f, 0.8f);
                        } else {
                            _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.step")), SoundSource.HOSTILE, 1.0f, 0.8f, false);
                        }
                    }
                } else if (entity.getPersistentData().getDouble("actionTicks") > 17.0 && entity.getPersistentData().getDouble("actionProgress") == 2.0) {
                    LivingEntity _livingEntity26;
                    if (entity instanceof LivingEntity && (_livingEntity26 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity26.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
                    }
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                }
            } else if (actionState == 3.0) {
                IGBaseAttackProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "Atbasic";
            } else if (actionState == 4.0) {
                IGUpperAtProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "UpperAt";
            } else if (actionState == 5.0) {
                IGFireballAtProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "FireFall2";
            } else if (actionState == 6.0) {
                IGFireFallMegaProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "FireFallMega2";
            } else if (actionState == 7.0) {
                IGAttackProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "At";
            } else {
                IGSplashProcedure.execute(world, x, y, z, entity, entity.getPersistentData().getDouble("actionProgress"), entity.getPersistentData().getDouble("actionTicks"));
                currentAnimation = "Splash";
            }
        }
        return currentAnimation;
    }
}

