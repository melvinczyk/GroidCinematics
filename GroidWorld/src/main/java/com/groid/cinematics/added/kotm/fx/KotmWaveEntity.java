package com.groid.cinematics.added.kotm.fx;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a shockwave: a wall of light running out over the ground from where something came down, throwing up the ground's own blocks as it goes. It
 * hits each thing once, as its front passes, and only on the ground: a jump at the right moment clears it.
 * Synced: A = radius it runs out to, B = speed (blocks a tick), C = wall height.
 */
public class KotmWaveEntity extends KotmFxEntity {
    private float damage;
    private final Set<Integer> struck = new HashSet<>();

    public KotmWaveEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float maxRadius, float speed, float height, float damage) {
        entityData.set(A, maxRadius);
        entityData.set(B, speed);
        entityData.set(C, height);
        this.damage = damage;
    }

    public float maxRadius() {
        return a();
    }

    public float height() {
        return c();
    }

    public float radius(float pt) {
        return Math.min(maxRadius(), (tickCount + pt) * b());
    }

    /** 1 while it runs, fading over the last part of its run. */
    public float alpha(float pt) {
        float r = radius(pt) / Math.max(0.1F, maxRadius());
        return Mth.clamp((1F - r) * 3.5F, 0F, 1F) * Mth.clamp((tickCount + pt) / 2F, 0, 1);
    }

    @Override
    protected void serverTick() {
        float r = radius(0), front = b() + 1.2F;
        if (r >= maxRadius()) return;
        Vec3 c = position();
        if (damage <= 0) return;      // GROID 0.206: a shock shown with a blow (a stomp, a landing): the blow did the harm, the ring is only seen
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 2, height() + 1, r + 2), KotmFx.foe(owner))) {
            if (struck.contains(v.getId())) continue;
            double d = Math.sqrt(v.distanceToSqr(c.x, v.getY(), c.z));
            if (Math.abs(d - r) > front + v.getBbWidth() * 0.5) continue;
            if (v.getY() > c.y + height() || v.getY() < c.y - 2) continue;
            if (!v.onGround() && v.getY() > c.y + 0.75) continue;     // jumped it
            struck.add(v.getId());
            if (owner != null) KotmFx.hit(owner, v, damage, false);
            KotmFx.fling(v, c, 1.1, 0.75);
        }
        // the ground thrown up along the front
        if (tickCount % 2 == 0 && KotmFx.griefing(level())) {
            ServerLevel s = (ServerLevel) level();
            int n = Math.min(6, 1 + (int) (r / 3));
            for (int i = 0; i < n; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                Vec3 at = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                BlockState g = KotmFx.ground(level(), at);
                KotmFx.debris(s, at.add(0, 0.6, 0), g, new Vec3(Math.cos(a) * 0.15, 0.45 + random.nextDouble() * 0.45, Math.sin(a) * 0.15));
            }
        }
    }

    @Override
    protected void clientTick() {
        if (tickCount == 1) KotmFx.screen.shake(position(), maxRadius() + 8, 0.6F, 10);
    }
}
