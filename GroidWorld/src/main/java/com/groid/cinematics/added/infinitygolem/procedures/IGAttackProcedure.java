package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;

/**
 * GROID: the decompiler could not structure this MCreator procedure (jumps), so it is written out by hand from the same logic: the Golem's slam, a wind-up, a
 * heavy forward blow that hurts and throws everything in front of it, then a ring of twelve shockwaves.
 */
public class IGAttackProcedure {
    private static double kbResist(Entity e) {
        return e instanceof LivingEntity le && le.getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? le.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0;
    }

    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionProgress, double actionTicks) {
        if (entity == null) {
            return;
        }
        if (actionTicks == 4.0 && actionProgress == 0.0) {
            entity.getPersistentData().putDouble("actionProgress", 1.0);
            IGSplashProcedure.sound(world, x, y, z, "block.iron_door.close", 1.0f, 0.5f);
        } else if (actionTicks == 14.0 && actionProgress == 1.0) {
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            IGSplashProcedure.sound(world, x, y, z, "entity.warden.angry", 1.0f, 2.0f);
            IGSplashProcedure.sound(world, x, y, z, "item.armor.equip_iron", 1.0f, 0.5f);
        } else if (actionTicks == 21.0 && actionProgress == 2.0) {
            entity.getPersistentData().putDouble("actionProgress", 3.0);
            double xVector = CalculateFlatViewVectorXProcedure.execute(entity.getYRot());
            double zVector = CalculateFlatViewVectorZProcedure.execute(entity.getYRot());
            double damage = (entity instanceof LivingEntity le && le.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? le.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0) * 2.0;
            double knockback = entity instanceof LivingEntity le2 && le2.getAttributes().hasAttribute(Attributes.ATTACK_KNOCKBACK) ? le2.getAttribute(Attributes.ATTACK_KNOCKBACK).getValue() : 0.0;
            IGSplashProcedure.sound(world, x, y, z, "entity.warden.emerge", 2.0f, 2.0f);
            for (Entity hit : world.getEntities(entity, new AABB(x + (double) entity.getBbWidth() * (1.333 * xVector + 0.5), y, z + (double) entity.getBbWidth() * (1.333 * zVector + 0.5),
                    x + (double) entity.getBbWidth() * (1.333 * xVector - 0.5), y + (double) entity.getBbHeight(), z + (double) entity.getBbWidth() * (1.333 * zVector - 0.5)))) {
                if (!(hit instanceof LivingEntity) || hit == entity) continue;
                hit.hurt(new DamageSource((Holder) world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float) damage);
                double resist = kbResist(hit);
                hit.push(xVector * knockback * Math.max(0.0, 0.5 - resist), knockback * Math.min(-0.3, -1.0 + resist), zVector * knockback * Math.max(0.0, 0.5 - resist));
            }
            damage *= 0.3;
            for (double ring = 0.0; ring < 12.0; ring += 1.0) {
                if (!(world instanceof ServerLevel serverLevel)) continue;
                Entity wave = InfinitygolemModEntities.SHOCKWAVE.get().create(serverLevel, null, null, BlockPos.containing((double) (x + (double) entity.getBbWidth() * 1.333 * xVector), (double) (y + 2.0),
                        (double) (z + (double) entity.getBbWidth() * 1.333 * zVector)), MobSpawnType.MOB_SUMMONED, false, false);
                if (wave == null) continue;
                wave.setYRot(world.getRandom().nextFloat() * 360.0f);
                wave.setYRot((float) (ring * 30.0));
                wave.setXRot(0.0f);
                wave.setYBodyRot(wave.getYRot());
                wave.setYHeadRot(wave.getYRot());
                wave.yRotO = wave.getYRot();
                wave.xRotO = wave.getXRot();
                if (wave instanceof LivingEntity living) {
                    living.yBodyRotO = living.getYRot();
                    living.yHeadRotO = living.getYRot();
                }
                wave.getPersistentData().putDouble("maxLifetime", 10.0);
                wave.getPersistentData().putDouble("attackDamage", damage);
                wave.getPersistentData().putString("owneruuid", entity.getStringUUID());
                IGTeams.copyTeam(entity, wave);
                serverLevel.addFreshEntity(wave);
            }
        } else if (actionTicks == 53.0 && actionProgress == 3.0) {
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity le && le.getAttributes().hasAttribute((Attribute) InfinitygolemModAttributes.ACTION_STATE.get())) {
                le.getAttribute((Attribute) InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }
}
