/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WoundLog {
    public static final int MAX = 48;

    private WoundLog() {
    }

    public static void record(LivingEntity e, EntityDataAccessor<CompoundTag> key, DamageSource src, float amount) {
        if (amount < 1.0f) {
            return;
        }
        Vec3 at = WoundLog.where(e, src);
        CompoundTag t = ((CompoundTag)e.getEntityData().get(key)).copy();
        ListTag l = t.getList("w", 10);
        CompoundTag w = new CompoundTag();
        w.putFloat("x", (float)at.x);
        w.putFloat("y", (float)at.y);
        w.putFloat("z", (float)at.z);
        w.putFloat("yaw", e.yBodyRot);
        w.putFloat("s", Math.min(3.0f, Math.max(1.0f, amount / 5.0f)));
        w.putInt("seed", e.getRandom().nextInt());
        l.add(w);
        while (l.size() > 48) {
            l.remove(0);
        }
        t.put("w", (Tag)l);
        t.putInt("n", t.getInt("n") + 1);
        e.getEntityData().set(key, t);
    }

    static Vec3 where(LivingEntity e, DamageSource src) {
        Vec3 to;
        Vec3 from;
        AABB box = e.getBoundingBox();
        Entity d = src.getDirectEntity();
        if (d instanceof Projectile) {
            from = d.position().subtract(d.getDeltaMovement().scale(2.0));
            to = d.position().add(d.getDeltaMovement().scale(2.0));
        } else if (src.getEntity() != null) {
            from = src.getEntity().getEyePosition();
            to = new Vec3(box.getCenter().x, Math.max(box.minY + 0.3, Math.min(box.maxY - 0.3, from.y)), box.getCenter().z);
        } else {
            return new Vec3((e.getRandom().nextDouble() - 0.5) * box.getXsize(), e.getRandom().nextDouble() * box.getYsize(), (e.getRandom().nextDouble() - 0.5) * box.getZsize());
        }
        Vec3 hit = box.clip(from, to).orElseGet(() -> new Vec3(Math.max(box.minX, Math.min(box.maxX, from.x)), Math.max(box.minY, Math.min(box.maxY, from.y)), Math.max(box.minZ, Math.min(box.maxZ, from.z))));
        return hit.subtract(e.position());
    }

    public static void bleed(ServerLevel level, LivingEntity e, CompoundTag t, ParticleOptions drop) {
        WoundLog.bleed(level, e, t, drop, 6);
    }

    public static void bleed(ServerLevel level, LivingEntity e, CompoundTag t, ParticleOptions drop, int every) {
        ListTag l = t.getList("w", 10);
        if (l.isEmpty() || e.tickCount % every != 0) {
            return;
        }
        CompoundTag w = l.getCompound(e.getRandom().nextInt(l.size()));
        Vec3 p = e.position().add(new Vec3((double)w.getFloat("x"), (double)w.getFloat("y"), (double)w.getFloat("z")).yRot((float)Math.toRadians(-(e.yBodyRot - w.getFloat("yaw")))));
        level.sendParticles(drop, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
    }
}

