package com.groid.cinematics.added.kotm.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a ball of power thrown by a beast: it flies (falling if {@link #gravity} is set, turning after the target if {@link #homing} is), and goes off
 * as a {@link KotmBlastEntity} where it strikes something or the ground, with a {@link KotmWaveEntity} if it was big. Drawn as a turning sphere of the
 * palette's pulse in a glow, with a tail.
 * Synced: A = size (radius, blocks).
 */
public class KotmOrbEntity extends KotmFxEntity {
    private static final net.minecraft.network.syncher.EntityDataAccessor<net.minecraft.world.level.block.state.BlockState> BLOCK =
            net.minecraft.network.syncher.SynchedEntityData.defineId(KotmOrbEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BLOCK_STATE);
    /** A pool left where it goes off (gum, honey, sculk, lava), or -1. */
    public int zone = -1;
    private float damage, blastRadius;
    public double gravity;
    public double homing;
    public boolean nuke;

    public KotmOrbEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BLOCK, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    /** Drawn as this block, tumbling, {@code size} wide: a boulder torn from the ground. */
    public KotmOrbEntity boulder(net.minecraft.world.level.block.state.BlockState s) {
        entityData.set(BLOCK, s);
        return this;
    }

    public net.minecraft.world.level.block.state.BlockState block() {
        return entityData.get(BLOCK);
    }

    /** Leaves a pool of this kind where it goes off (KotmZoneEntity kinds). */
    public KotmOrbEntity pool(int kind) {
        this.zone = kind;
        return this;
    }

    void set(float size, float damage, float blastRadius) {
        entityData.set(A, size);
        this.damage = damage;
        this.blastRadius = blastRadius;
    }

    public float size() {
        return a();
    }

    public KotmOrbEntity falling(double g) {
        this.gravity = g;
        return this;
    }

    public KotmOrbEntity homing(double h) {
        this.homing = h;
        return this;
    }

    public KotmOrbEntity nuke() {
        this.nuke = true;
        return this;
    }

    @Override
    public void tick() {
        Vec3 v = getDeltaMovement();
        if (!level().isClientSide) {
            LivingEntity t = owner instanceof Mob m ? m.getTarget() : null;
            if (homing > 0 && t != null && t.isAlive()) {
                Vec3 want = t.getBoundingBox().getCenter().subtract(position()).normalize().scale(v.length());
                v = v.add(want.subtract(v).scale(homing));
            }
            v = v.add(0, -gravity, 0);
            setDeltaMovement(v);
            Vec3 from = position(), to = from.add(v);
            HitResult h = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (h.getType() == HitResult.Type.BLOCK) {
                setPos(h.getLocation());
                burst();
                return;
            }
            double r = size() + 0.3;
            for (Entity e : level().getEntities(this, new AABB(from, to).inflate(r), e -> e instanceof LivingEntity l && KotmFx.foe(owner).test(l))) {
                setPos(e.position().add(0, e.getBbHeight() * 0.5, 0));
                burst();
                return;
            }
        }
        setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        super.tick();
        if (!level().isClientSide && tickCount >= life() - 1) burst();
    }

    private void burst() {
        if (isRemoved() || owner == null) {
            discard();
            return;
        }
        KotmFx.blast(owner, position(), blastRadius, damage, nuke, palette());
        if (zone >= 0) KotmFx.zone(owner, position(), Math.max(2.5, blastRadius * 0.9), 120, zone, damage * 0.08F, palette());
        if (!block().isAir()) for (int i = 0; i < 8; i++)
            KotmFx.debris((net.minecraft.server.level.ServerLevel) level(), position().add(0, 0.5, 0), block(), new Vec3(random.nextGaussian() * 0.3, 0.4 + random.nextDouble() * 0.5, random.nextGaussian() * 0.3));
        if (blastRadius >= 4) KotmFx.wave(owner, position(), blastRadius * 2.2, 0.9, 1.8, damage * 0.35F, palette());
        discard();
    }

    @Override
    protected void serverTick() {
        if (tickCount % 6 == 0) ((ServerLevel) level()).playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.4F);
    }
}
