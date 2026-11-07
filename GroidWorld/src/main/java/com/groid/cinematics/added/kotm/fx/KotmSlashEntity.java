package com.groid.cinematics.added.kotm.fx;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a crescent of force flung from a claw, blade or tail: a curved blade of light {@code span} wide, tilted {@code roll} degrees (0 flat, 90 on its
 * edge), flying straight along its yaw and cutting through soft blocks. It hits each thing once.
 * Synced: A = span, B = roll, C = speed.
 */
public class KotmSlashEntity extends KotmFxEntity {
    private float damage;
    private final Set<Integer> struck = new HashSet<>();

    public KotmSlashEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float span, float roll, float speed, float damage) {
        entityData.set(A, span);
        entityData.set(B, roll);
        entityData.set(C, speed);
        this.damage = damage;
    }

    public float span() {
        return a();
    }

    public float roll() {
        return b();
    }

    public Vec3 dir() {
        return Vec3.directionFromRotation(0, getYRot());
    }

    public float alpha(float pt) {
        float t = tickCount + pt;
        return Mth.clamp(t / 2F, 0, 1) * Mth.clamp((life() - t) / 4F, 0, 1);
    }

    @Override
    public void tick() {
        Vec3 v = dir().scale(c());
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        super.tick();
    }

    @Override
    protected void serverTick() {
        Vec3 c = position();
        double half = span() * 0.5;
        double tall = Math.max(1.5, Math.abs(Math.sin(Math.toRadians(roll()))) * half);
        double wide = Math.max(1.0, Math.abs(Math.cos(Math.toRadians(roll()))) * half);
        Vec3 side = new Vec3(-dir().z, 0, dir().x);
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(half + 1, tall + 1, half + 1), KotmFx.foe(owner))) {
            if (struck.contains(v.getId())) continue;
            Vec3 d = v.getBoundingBox().getCenter().subtract(c);
            if (Math.abs(d.dot(dir())) > c() + 1.2 + v.getBbWidth() * 0.5) continue;
            if (Math.abs(d.dot(side)) > wide + v.getBbWidth() * 0.5 || Math.abs(d.y) > tall + v.getBbHeight() * 0.5) continue;
            struck.add(v.getId());
            if (owner != null) KotmFx.hit(owner, v, damage, false);
            v.setDeltaMovement(dir().scale(1.1).add(0, 0.35, 0));
            v.hurtMarked = true;
        }
        if (tickCount % 2 == 0 && KotmFx.griefing(level())) {
            ServerLevel s = (ServerLevel) level();
            for (int i = -(int) wide; i <= (int) wide; i += 2) {
                BlockPos p = BlockPos.containing(c.add(side.scale(i)));
                BlockState b = s.getBlockState(p);
                if (KotmFx.breakable(s, p, b, 2.0F)) s.destroyBlock(p, false, owner);
            }
        }
    }
}
