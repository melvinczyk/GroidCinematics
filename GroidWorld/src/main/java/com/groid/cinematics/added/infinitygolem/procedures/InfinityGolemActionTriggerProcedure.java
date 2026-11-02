package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateDistanceFlatProcedure;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class InfinityGolemActionTriggerProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionState) {
        if (entity == null) {
            return;
        }
        LivingEntity target = null;
        double distFlat = 0.0;
        double yDiff = 0.0;
        double minDist = 0.0;
        double rand = 0.0;
        if (entity.tickCount % 5 == 0 && actionState <= 2.0) {
            if (entity instanceof Mob) {
                Mob _mobEnt = (Mob)entity;
                target = _mobEnt.getTarget();
            } else {
                target = null;
            }
            if (target != null) {
                distFlat = CalculateDistanceFlatProcedure.execute(x, target.getX(), z, target.getZ());
                yDiff = target.getY() - y;
                minDist = (double)(entity.getBbWidth() + target.getBbWidth()) * 0.5;
                rand = Math.random();
                if (rand < 0.05 && !world.isEmptyBlock(BlockPos.containing((double)x, (double)(y - 0.2), (double)z))) {
                    LivingEntity _livingEntity11;
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                    if (entity instanceof LivingEntity && (_livingEntity11 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity11.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(6.0);
                    }
                    if (entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().stop();
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                } else if (rand < 0.15 && yDiff > (double)(-2.0f * target.getBbHeight()) && yDiff < (double)(2.0f * entity.getBbHeight()) && distFlat < minDist + 15.0) {
                    LivingEntity _livingEntity21;
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                    if (entity instanceof LivingEntity && (_livingEntity21 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity21.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(5.0);
                    }
                    if (entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().stop();
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                } else if (rand < 0.3 && yDiff > (double)(-1.0f * target.getBbHeight()) && yDiff < (double)entity.getBbHeight() && distFlat < minDist + (double)entity.getBbWidth() * 1.5 && distFlat > (double)entity.getBbWidth() * 0.7 - minDist) {
                    LivingEntity _livingEntity33;
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                    if (entity instanceof LivingEntity && (_livingEntity33 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity33.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(7.0);
                    }
                    if (entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().stop();
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                } else if (rand < 0.5 && yDiff > (double)(-1.0f * target.getBbHeight()) && yDiff < (double)entity.getBbHeight() && distFlat < minDist + (double)entity.getBbWidth() * 0.5) {
                    LivingEntity _livingEntity44;
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                    if (entity instanceof LivingEntity && (_livingEntity44 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity44.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(4.0);
                    }
                    if (entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().stop();
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                } else if (yDiff > (double)(-1.0f * target.getBbHeight()) && yDiff < (double)entity.getBbWidth() && distFlat < minDist + (double)entity.getBbWidth() * 0.5) {
                    LivingEntity _livingEntity55;
                    entity.getPersistentData().putDouble("actionTicks", 0.0);
                    entity.getPersistentData().putDouble("actionProgress", 0.0);
                    if (entity instanceof LivingEntity && (_livingEntity55 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                        _livingEntity55.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue((double)(rand < 0.6 ? 8 : 3));
                    }
                    if (entity instanceof Mob) {
                        Mob _entity = (Mob)entity;
                        _entity.getNavigation().stop();
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                }
            }
        }
    }
}

