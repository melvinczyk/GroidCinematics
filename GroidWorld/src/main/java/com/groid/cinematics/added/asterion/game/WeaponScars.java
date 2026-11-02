package com.groid.cinematics.added.asterion.game;

import com.groid.cinematics.added.asterion.network.BossTelegraphPayload;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class WeaponScars {
    private static int serial = -1;

    private WeaponScars() {
    }

    public static void line(ServerLevel level, Vec3 a, Vec3 b) {
        Vec3 delta = b.subtract(a).multiply(1.0, 0.0, 1.0);
        double length = delta.length();
        if (length < 0.05 || length > 16.0) {
            return;
        }
        BossTelegraphPayload payload = new BossTelegraphPayload(a, delta.normalize(), (float)length, 600, 7, serial--, 0.0f, 0.065f, 0.0f);
        for (ServerPlayer player : level.players()) {
            if (!(player.position().distanceToSqr(a) < 9216.0) || !ServerPlayNetworking.canSend(player, BossTelegraphPayload.TYPE)) continue;
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void arc(ServerLevel level, Vec3 origin, float yaw, double radius) {
        double aim = Math.toRadians(yaw + 90.0f);
        Vec3 previous = origin.add(Math.cos(aim - 0.7853981633974483) * radius, 0.0, Math.sin(aim - 0.7853981633974483) * radius);
        for (int i = 1; i <= 8; ++i) {
            double angle = aim - 0.7853981633974483 + 1.5707963267948966 * (double)i / 8.0;
            Vec3 next = origin.add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
            WeaponScars.line(level, previous, next);
            previous = next;
        }
    }

    public static void wallSlash(ServerLevel level, Entity attacker, float yaw, float tilt) {
        Vec3 forward;
        Vec3 origin = attacker.position().add(0.0, (double)attacker.getBbHeight() * 0.5, 0.0);
        BlockHitResult hit = level.clip(new ClipContext(origin, origin.add((forward = Vec3.directionFromRotation((float)0.0f, (float)yaw)).scale(7.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection().getAxis().isVertical() || !level.getFluidState(hit.getBlockPos()).isEmpty()) {
            return;
        }
        Vec3 normal = Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal());
        Vec3 center = hit.getLocation().add(normal.scale(0.012));
        BossTelegraphPayload payload = new BossTelegraphPayload(center, normal, 3.5f, 600, 8, serial--, tilt, 0.06f, 0.0f);
        for (ServerPlayer player : level.players()) {
            if (!(player.position().distanceToSqr(center) < 9216.0) || !ServerPlayNetworking.canSend(player, BossTelegraphPayload.TYPE)) continue;
            ServerPlayNetworking.send(player, payload);
        }
    }
}

