package com.groid.cinematics.added.asterion.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.UUID;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.effect.GreekFireBurn;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class MinotaurSmokeClouds {
    private final ArrayList<Cloud> clouds = new ArrayList();

    MinotaurSmokeClouds() {
    }

    void clear() {
        this.clouds.clear();
    }

    void emit(MinotaurEntity owner, Vec3 mouth, Vec3 forward) {
        if (this.clouds.size() >= 32) {
            return;
        }
        RandomSource random = owner.getRandom();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 drift = forward.scale(0.24 + random.nextDouble() * 0.18).add(right.scale((random.nextDouble() - 0.5) * 0.3)).add(0.0, 0.025, 0.0);
        this.clouds.add(new Cloud(mouth, drift, 100 + random.nextInt(61)));
    }

    void tick(ServerLevel level, MinotaurEntity owner) {
        if (!owner.greekFirePowered()) {
            this.clear();
            return;
        }
        HashSet<UUID> damaged = new HashSet<UUID>();
        Iterator<Cloud> iterator = this.clouds.iterator();
        while (iterator.hasNext()) {
            Cloud cloud = iterator.next();
            if (++cloud.age >= cloud.igniteAt + 80) {
                iterator.remove();
                continue;
            }
            if (cloud.age < cloud.igniteAt) {
                Vec3 next = cloud.position.add(cloud.velocity);
                BlockHitResult hit = level.clip(new ClipContext(cloud.position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)owner));
                Vec3 vec3 = cloud.position = hit.getType() == HitResult.Type.MISS ? next : hit.getLocation().add(Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal()).scale(0.08));
                Vec3 vec32 = hit.getType() == HitResult.Type.MISS ? cloud.velocity.multiply(0.982, 1.0, 0.982).add(0.0, -0.003, 0.0) : (cloud.velocity = hit.getDirection().getStepY() > 0 ? Vec3.ZERO : new Vec3(0.0, -0.06, 0.0));
                if ((cloud.age & 3) != 0) continue;
                level.sendParticles((ParticleOptions)Asterion.MINOTAUR_BELCH_SMOKE, cloud.position.x, cloud.position.y, cloud.position.z, 3, 1.1, 0.55, 1.1, 0.008);
                continue;
            }
            if (cloud.age == cloud.igniteAt) {
                level.playSound(null, cloud.position.x, cloud.position.y, cloud.position.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.55f, 0.7f);
            }
            if ((cloud.age & 3) == 0) {
                level.sendParticles((ParticleOptions)Asterion.MINOTAUR_BELCH_FIRE, cloud.position.x, cloud.position.y + 1.0, cloud.position.z, 4, 0.9, 0.55, 0.9, 0.015);
                level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE_SOOT, cloud.position.x, cloud.position.y + 0.4, cloud.position.z, 1, 0.65, 0.2, 0.65, 0.01);
            }
            if (level.getGameTime() % 10L != 0L) continue;
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(cloud.position, cloud.position).inflate(1.6, 1.2, 1.6))) {
                BlockHitResult sight;
                if (!player.isAlive() || player.isCreative() || player.isSpectator() || damaged.contains(player.getUUID()) || (sight = level.clip(new ClipContext(cloud.position, player.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)owner))).getType() != HitResult.Type.MISS) continue;
                damaged.add(player.getUUID());
                player.hurt(level.damageSources().inFire(), 4.0f);
                GreekFireBurn.ignite((LivingEntity)player, 2.0f);
            }
        }
    }

    private static final class Cloud {
        Vec3 position;
        Vec3 velocity;
        final int igniteAt;
        int age;

        Cloud(Vec3 position, Vec3 velocity, int igniteAt) {
            this.position = position;
            this.velocity = velocity;
            this.igniteAt = igniteAt;
        }
    }
}

