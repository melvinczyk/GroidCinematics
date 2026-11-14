/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.phys.AABB
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechHealthConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public final class ArenaService {
    private ArenaService() {
    }

    public static boolean begin(ServerLevel level, BlockPos center, ServerPlayer player, int first) {
        if (first < 0 || first > 2 || !player.isAlive() || player.isSpectator() || !level.getBlockState(center).is((Block)GeneratedMod.RELAY.get())) {
            return false;
        }
        if (!level.mayInteract((Player)player, center)) {
            return ArenaService.fail(player, "protected");
        }
        if (!level.getEntitiesOfClass(MechEntity.class, new AABB(center).inflate(75.0)).isEmpty()) {
            return ArenaService.fail(player, "busy");
        }
        for (Entity entity : level.getAllEntities()) {
            MechEntity mech;
            if (!(entity instanceof MechEntity) || !(mech = (MechEntity)entity).isLeader() || !mech.arena().equals(center) && !player.getUUID().equals(mech.owner())) continue;
            return ArenaService.fail(player, "busy");
        }
        if (center.getY() + 24 >= level.getMaxBuildHeight()) {
            return ArenaService.fail(player, "height");
        }
        for (int x = -32; x <= 32; x += 16) {
            for (int z = -32; z <= 32; z += 16) {
                BlockPos pos = center.offset(x, 5, z);
                if (level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)) continue;
                return ArenaService.fail(player, "unloaded");
            }
        }
        MechEntity a = (MechEntity)((EntityType)GeneratedMod.MECH.get()).create((Level)level);
        MechEntity b = (MechEntity)((EntityType)GeneratedMod.MECH.get()).create((Level)level);
        MechEntity c = (MechEntity)((EntityType)GeneratedMod.MECH.get()).create((Level)level);
        MechEntity d = (MechEntity)((EntityType)GeneratedMod.MECH.get()).create((Level)level);
        if (a == null || b == null || c == null || d == null) {
            return ArenaService.fail(player, "spawn_failed");
        }
        MechEntity[] all = new MechEntity[]{a, b, c, d};
        double[][] positions = new double[][]{{0.0, 32.0}, {-27.0, -14.0}, {24.0, -25.0}, {27.0, 14.0}};
        for (int i = 0; i < 4; ++i) {
            all[i].initialize(i, center, a.getUUID(), player.getUUID(), MechHealthConfig.maximum(i));
            all[i].moveTo((double)center.getX() + 0.5 + positions[i][0], center.getY() + 1, (double)center.getZ() + 0.5 + positions[i][1], 180.0f, 0.0f);
        }
        a.setPartners(b, c, d);
        for (MechEntity mech : all) {
            if (level.addFreshEntity((Entity)mech)) continue;
            for (MechEntity spawned : all) {
                spawned.discard();
            }
            return ArenaService.fail(player, "spawn_failed");
        }
        a.maintainBattleChunks();
        a.chooseFirst(first);
        return true;
    }

    public static void cancel(ServerLevel level, BlockPos center, ServerPlayer player) {
        for (Entity entity : level.getAllEntities()) {
            MechEntity mech;
            if (!(entity instanceof MechEntity) || !(mech = (MechEntity)entity).isLeader() || !mech.arena().equals(center)) continue;
            if (player.isCreative() || player.hasPermissions(2) || player.getUUID().equals(mech.owner())) {
                mech.abort();
            } else {
                ArenaService.fail(player, "owner");
            }
            return;
        }
        ArenaService.fail(player, "no_battle");
    }

    private static boolean fail(ServerPlayer p, String key) {
        return false;
    }
}

