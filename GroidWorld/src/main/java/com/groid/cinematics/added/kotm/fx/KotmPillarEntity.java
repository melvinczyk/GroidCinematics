package com.groid.cinematics.added.kotm.fx;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a spike of the ground thrust up (drawn as a jagged column of the ground's own block, KotmPillarRenderer): after {@code delay} ticks of the
 * ground cracking it shoots up in four ticks, hurling whoever stands on it into the air, stands a second and a half, then sinks back.
 * Synced: A = height, B = radius, C = delay, block = the block it is made of.
 */
public class KotmPillarEntity extends KotmFxEntity {
    private static final EntityDataAccessor<BlockState> BLOCK = SynchedEntityData.defineId(KotmPillarEntity.class, EntityDataSerializers.BLOCK_STATE);
    public static final int RISE = 4, HOLD = 30, SINK = 12;
    private float damage;

    public KotmPillarEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BLOCK, Blocks.STONE.defaultBlockState());
    }

    void set(float height, float radius, int delay, float damage, BlockState block) {
        entityData.set(A, height);
        entityData.set(B, radius);
        entityData.set(C, (float) delay);
        entityData.set(BLOCK, block);
        this.damage = damage;
    }

    public BlockState block() {
        return entityData.get(BLOCK);
    }

    public float height() {
        return a();
    }

    public float radius() {
        return b();
    }

    public int delay() {
        return (int) c();
    }

    /** How far up it stands, 0..1. */
    public float up(float pt) {
        float t = tickCount + pt - delay();
        if (t <= 0) return 0;
        if (t < RISE) return (float) Math.sin(t / RISE * Math.PI / 2) * 1.08F;
        if (t < RISE + 3) return 1.08F - 0.08F * (t - RISE) / 3F;
        if (t < RISE + HOLD) return 1;
        return Mth.clamp(1 - (t - RISE - HOLD) / SINK, 0, 1);
    }

    @Override
    protected void serverTick() {
        int t = tickCount - delay();
        // GROID 0.206: while it stands it is solid: whoever is in it is shoved out (a line of them is a wall to go round, not a picture)
        if (t > RISE && t < RISE + HOLD && t % 2 == 0) {
            Vec3 c = position();
            double r = radius() + 0.4;
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c.x - r - 1, c.y - 0.5, c.z - r - 1, c.x + r + 1, c.y + height(), c.z + r + 1),
                    e -> !KotmFx.spared(e))) {
                double dx = v.getX() - c.x, dz = v.getZ() - c.z, d = Math.sqrt(dx * dx + dz * dz), reach = r + v.getBbWidth() * 0.5;
                if (d >= reach) continue;
                if (d < 1e-3) { dx = 1; d = 1; }
                v.setDeltaMovement(dx / d * 0.35, Math.max(v.getDeltaMovement().y, 0), dz / d * 0.35);
                v.hurtMarked = true;
            }
        }
        if (t == 0) {
            ServerLevel s = (ServerLevel) level();
            Vec3 c = position();
            s.playSound(null, c.x, c.y, c.z, SoundEvents.DRIPSTONE_BLOCK_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
            s.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.7F);
            for (LivingEntity v : KotmFx.around(level(), owner, c.add(0, height() * 0.4, 0), Math.max(radius() + 0.6, height() * 0.4))) {
                if (Math.sqrt(v.distanceToSqr(c.x, v.getY(), c.z)) > radius() + 1.0 + v.getBbWidth() * 0.5) continue;
                if (owner != null) KotmFx.hit(owner, v, damage, false);
                KotmFx.fling(v, c, 0.35, 1.35);
            }
            for (int i = 0; i < 6; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                KotmFx.debris(s, c.add(Math.cos(a) * radius(), 0.5, Math.sin(a) * radius()), block(), new Vec3(Math.cos(a) * 0.25, 0.5 + random.nextDouble() * 0.4, Math.sin(a) * 0.25));
            }
        }
    }

    @Override
    protected void clientTick() {
        if (tickCount == delay()) KotmFx.screen.shake(position(), 18, 0.5F, 6);
    }
}
