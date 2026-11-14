/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Unstuck {
    private Vec3 last;
    private int still;

    Unstuck() {
    }

    boolean tick(ServerLevel l, Mob m, Entity target, boolean water) {
        return this.tick(l, m, target, water, false);
    }

    boolean tick(ServerLevel l, Mob m, Entity target, boolean water, boolean pressed) {
        if (target == null) {
            this.still = 0;
            this.last = null;
            return false;
        }
        if (m.tickCount % 20 != 0) {
            return false;
        }
        boolean stuck = this.last != null && this.last.distanceToSqr(m.position()) < 1.0 && (m.distanceToSqr(target) > 36.0 || pressed);
        this.still = stuck ? this.still + 20 : 0;
        this.last = m.position();
        if (this.still < (pressed ? 40 : 80)) {
            return false;
        }
        this.still = 0;
        if (!l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return false;
        }
        Vec3 dir = target.position().subtract(m.position()).normalize();
        AABB box = m.getBoundingBox().expandTowards(dir.multiply(3.0, 0.0, 3.0)).inflate(0.4, 0.0, 0.4);
        box = new AABB(box.minX, box.minY + 0.1, box.minZ, box.maxX, box.maxY, box.maxZ);
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)box.minX, (double)box.minY, (double)box.minZ), (BlockPos)BlockPos.containing((double)box.maxX, (double)box.maxY, (double)box.maxZ))) {
            float hard;
            BlockState s = l.getBlockState(p);
            if (s.getCollisionShape((BlockGetter)l, p).isEmpty() || s.hasBlockEntity() || (hard = s.getDestroySpeed((BlockGetter)l, p)) < 0.0f || hard >= 50.0f) continue;
            l.destroyBlock(p, false, (Entity)m);
            if (water) {
                l.setBlock(p, Blocks.WATER.defaultBlockState(), 3);
            }
            if (++n < 48) continue;
            break;
        }
        return n > 0;
    }
}

