/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.HologramEntity;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class HologramSelection {
    public static final double REACH = 6.0;

    public static HologramEntity target(Player player) {
        if (!player.isAlive() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(6.0));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)player));
        double nearest = block.getType() == HitResult.Type.MISS ? 36.0 : eye.distanceToSqr(block.getLocation());
        HologramEntity result = null;
        for (HologramEntity e : player.level().getEntitiesOfClass(HologramEntity.class, new AABB(eye, end).inflate(1.0), h -> h.isPickable() && !h.isRemoved())) {
            double distance;
            Optional hit = e.getBoundingBox().inflate((double)e.getPickRadius()).clip(eye, end);
            if (hit.isEmpty() || !((distance = eye.distanceToSqr((Vec3)hit.get())) < nearest)) continue;
            nearest = distance;
            result = e;
        }
        return result;
    }

    private HologramSelection() {
    }
}

