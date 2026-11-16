/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry
 *  com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry
 *  com.groid.cinematics.added.lab.iron.EntityRegistry
 *  com.groid.cinematics.added.lab.iron.MobEffectRegistry
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.groid.cinematics.added.lab.iron.EntityRegistry;
import com.groid.cinematics.added.lab.iron.MobEffectRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ZaevorathAntiCheeseHandler {
    private static final int CHECK_INTERVAL_TICKS = 40;
    private static final Vec3 TAG_SCAN_RADIUS = new Vec3(15.0, 7.5, 7.5);
    private static final double BAD_EFFECTS_RADIUS = 32.0;
    private static final Map<EntityType<?>, Vec3> CHECK_ENTITIES = Map.of((EntityType)EntityRegistry.ROOT.get(), new Vec3(5.0, 2.5, 2.5), (EntityType)EntityRegistry.BLACK_HOLE.get(), new Vec3(25.0, 12.5, 12.5), (EntityType)LabEntities.SUPERMASSIVE_BLACK_HOLE.get(), new Vec3(25.0, 12.5, 12.5), (EntityType)LabEntities.AQUA_VORTEX_ENTITY.get(), new Vec3(20.0, 10.0, 10.0), (EntityType)ACEntityRegistry.RADGILL.get(), new Vec3(28.0, 28.0, 28.0));

    public static void tick(ZaevorathBossEntity boss) {
        if (boss.level().isClientSide || boss.tickCount % 40 != 0) {
            return;
        }
        ZaevorathAntiCheeseHandler.tickAntiCC(boss);
        ZaevorathAntiCheeseHandler.tickBadEffectsAura(boss);
        ZaevorathAntiCheeseHandler.tickResistanceCap(boss);
    }

    private static void tickAntiCC(ZaevorathBossEntity boss) {
        Level level = boss.level();
        BlockPos pos = boss.blockPosition();
        for (Map.Entry<EntityType<?>, Vec3> entry : CHECK_ENTITIES.entrySet()) {
            EntityType<?> type = entry.getKey();
            Vec3 radius = entry.getValue();
            AABB box = ZaevorathAntiCheeseHandler.createScanBox(pos, radius);
            var entities = level.getEntitiesOfClass(Entity.class, box, e -> e.getType() == type);
            for (Entity e2 : entities) {
                if (type == LabEntities.SUPERMASSIVE_BLACK_HOLE.get()) {
                    SupermassiveBlackHoleEntity bh;
                    if (!(e2 instanceof SupermassiveBlackHoleEntity) || (bh = (SupermassiveBlackHoleEntity)e2).getOwner() == boss) continue;
                    e2.discard();
                    continue;
                }
                e2.discard();
            }
        }
        AABB tagBox = ZaevorathAntiCheeseHandler.createScanBox(pos, TAG_SCAN_RADIUS);
        var taggedEntities = level.getEntitiesOfClass(Entity.class, tagBox, e -> ZaevorathAntiCheeseHandler.shouldDiscardTaggedEntity(e, boss));
        for (Entity e3 : taggedEntities) {
            e3.discard();
        }
    }

    private static void tickBadEffectsAura(ZaevorathBossEntity boss) {
        AABB box = boss.getBoundingBox().inflate(32.0);
        var nearbyEntities = boss.level().getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity entity : nearbyEntities) {
            Player player;
            if (entity instanceof Player && ((player = (Player)entity).isCreative() || player.isSpectator())) continue;
            ArrayList<MobEffect> toRemove = new ArrayList<MobEffect>();
            for (MobEffectInstance instance : entity.getActiveEffects()) {
                if (!ZaevorathAntiCheeseHandler.isBadEffect(instance.getEffect())) continue;
                toRemove.add(instance.getEffect());
            }
            for (MobEffect effect : toRemove) {
                entity.removeEffect(effect);
            }
        }
    }

    private static void tickResistanceCap(ZaevorathBossEntity boss) {
        AABB box = boss.getBoundingBox().inflate(32.0);
        var nearbyEntities = boss.level().getEntitiesOfClass(LivingEntity.class, box, e -> {
            Player player;
            return e.isAlive() && (!(e instanceof Player) || !(player = (Player)e).isCreative() && !player.isSpectator());
        });
        for (LivingEntity entity : nearbyEntities) {
            MobEffectInstance resistance = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
            if (resistance == null || resistance.getAmplifier() <= 1) continue;
            entity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, resistance.getDuration(), 1, resistance.isAmbient(), resistance.isVisible(), resistance.showIcon()));
        }
    }

    private static AABB createScanBox(BlockPos pos, Vec3 radius) {
        return new AABB((double)pos.getX() - radius.x, (double)pos.getY() - radius.z, (double)pos.getZ() - radius.x, (double)pos.getX() + radius.x, (double)pos.getY() + radius.y, (double)pos.getZ() + radius.x);
    }

    private static boolean isBadEffect(MobEffect effect) {
        if (effect == MobEffectRegistry.ABYSSAL_SHROUD.get() || effect == ACEffectRegistry.IRRADIATED.get()) {
            return true;
        }
        return TravelopticsTags.ZAEVORATH_BAD_EFFECTS_REMOVAL_LOOKUP.contains(effect);
    }

    private static boolean shouldDiscardTaggedEntity(Entity entity, ZaevorathBossEntity boss) {
        if (!entity.getType().is(TravelopticsTags.BOSS_GLOBAL_ANTI_CC)) {
            return false;
        }
        if (entity.getType() == LabEntities.SUPERMASSIVE_BLACK_HOLE.get()) {
            SupermassiveBlackHoleEntity bh;
            return entity instanceof SupermassiveBlackHoleEntity && (bh = (SupermassiveBlackHoleEntity)entity).getOwner() != boss;
        }
        return true;
    }
}

