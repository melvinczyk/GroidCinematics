/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.ProjectileUtil
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.entity;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class LightningSpearEntity
extends Entity {
    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(LightningSpearEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Vector3f> DIR = SynchedEntityData.defineId(LightningSpearEntity.class, (EntityDataSerializer)EntityDataSerializers.VECTOR3);
    public static final byte HOVER = 0;
    public static final byte PRIME = 1;
    public static final byte FLY = 2;
    public static final int PRIME_TICKS = 9;
    public static final double RADIUS = 2.8;
    private static final double SPEED = 1.7;
    private LivingEntity owner;
    private LivingEntity target;
    private Vec3 spot;
    private Vec3 offset = Vec3.ZERO;
    private int age;
    private int launchAt = 40;
    private int flown;
    private Vec3 dir = new Vec3(0.0, 0.0, 1.0);
    private Vec3 vel = Vec3.ZERO;
    public int stateSince;
    public Vec3 cDir = new Vec3(0.0, 0.0, 1.0);
    public Vec3 cDirO = new Vec3(0.0, 0.0, 1.0);

    public LightningSpearEntity(EntityType<? extends LightningSpearEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setup(SkarrnEntity owner, LivingEntity target, Vec3 offset, int launchAt) {
        this.owner = owner;
        this.target = target;
        this.offset = offset;
        this.launchAt = launchAt;
        this.aimDir(target.position().subtract(this.position()));
    }

    public void setup(LivingEntity owner, Vec3 spot, Vec3 offset, int launchAt) {
        this.owner = owner;
        this.spot = spot;
        this.offset = offset;
        this.launchAt = launchAt;
        this.aimDir(spot.subtract(this.position()));
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        b.define(STATE, (byte)0);
        b.define(DIR, new Vector3f(0.0f, 0.0f, 1.0f));
    }

    public byte state() {
        return (Byte)this.entityData.get(STATE);
    }

    public Vec3 dir() {
        Vector3f v = (Vector3f)this.entityData.get(DIR);
        return new Vec3((double)v.x, (double)v.y, (double)v.z);
    }

    private void aimDir(Vec3 d) {
        if (d.lengthSqr() < 1.0E-6) {
            return;
        }
        this.dir = d.normalize();
        this.entityData.set(DIR, new Vector3f((float)this.dir.x, (float)this.dir.y, (float)this.dir.z));
    }

    private void setState(byte s) {
        this.entityData.set(STATE, s);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) {
            this.stateSince = this.tickCount;
        }
    }

    private Vec3 aimPoint(double ticks) {
        if (this.spot != null) {
            return this.spot;
        }
        Vec3 v = this.target.getDeltaMovement();
        return this.target.position().add(0.0, (double)this.target.getBbHeight() * 0.45, 0.0).add(v.x * ticks * 0.7, 0.0, v.z * ticks * 0.7);
    }

    public void tick() {
        EntityHitResult eh;
        super.tick();
        if (this.level().isClientSide) {
            this.cDirO = this.cDir;
            Vec3 want = this.dir();
            this.cDir = this.state() == 2 ? want : this.cDir.add(want.subtract(this.cDir).scale(0.35)).normalize();
            return;
        }
        ServerLevel sl = (ServerLevel)this.level();
        if (this.owner == null || !this.owner.isAlive() || this.owner.isRemoved()) {
            this.fizzle(sl);
            return;
        }
        ++this.age;
        byte st = this.state();
        if (st != 2) {
            if (!(this.spot != null || this.target != null && this.target.isAlive())) {
                this.fizzle(sl);
                return;
            }
            Vec3 place = this.owner.position().add(this.offset);
            if (st == 1) {
                place = place.subtract(this.dir.scale(0.5 * Math.min(1.0, (double)(this.age - this.launchAt + 9) / 4.0)));
            }
            this.setPos(this.position().add(place.subtract(this.position()).scale(this.age < 12 ? 0.18 : 0.3)));
            double eta = this.position().distanceTo(this.spot != null ? this.spot : this.target.position()) / 1.7;
            Vec3 want = this.aimPoint(eta).subtract(this.position()).normalize();
            this.aimDir(this.dir.add(want.subtract(this.dir).scale(st == 1 ? 0.25 : 0.4)));
            if (this.age == this.launchAt - 9) {
                this.setState((byte)1);
                sl.playSound(null, this.getX(), this.getY(), this.getZ(), SkarrnSounds.ZAP.get(), SoundSource.HOSTILE, 1.6f, 1.3f);
            }
            if (this.age >= this.launchAt) {
                this.aimDir(this.aimPoint(eta).subtract(this.position()));
                this.vel = this.dir.scale(1.7);
                this.setState((byte)2);
                sl.playSound(null, this.getX(), this.getY(), this.getZ(), SkarrnSounds.SPEAR_LAUNCH.get(), SoundSource.HOSTILE, 2.2f, 0.9f + 0.2f * this.random.nextFloat());
            }
            return;
        }
        Vec3 from = this.position();
        Vec3 to = from.add(this.vel);
        BlockHitResult bh = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
        if (bh.getType() != HitResult.Type.MISS) {
            to = bh.getLocation();
        }
        if ((eh = ProjectileUtil.getEntityHitResult((Level)this.level(), (Entity)this, (Vec3)from, (Vec3)to, (AABB)this.getBoundingBox().expandTowards(this.vel).inflate(1.0), e -> e != this.owner && e instanceof LivingEntity && e.isAlive() && !e.isSpectator())) != null) {
            this.burst(sl, eh.getLocation());
        } else if (bh.getType() != HitResult.Type.MISS) {
            this.burst(sl, bh.getLocation().subtract(this.dir.scale(0.3)));
        } else {
            this.setPos(to);
            if (++this.flown > 50) {
                this.burst(sl, to);
            }
        }
    }

    private void burst(ServerLevel sl, Vec3 at) {
        Vec3 from = at.subtract(this.dir.scale(3.0));
        SkarrnFx.burst(sl, at, 2.8f, this.random);
        Vec3 ground = SkarrnFx.surfaceBelow(sl, at);
        if (at.y - ground.y < 2.2399999999999998) {
            SkarrnFx.impact(sl, ground, 1.6800001f, this.random);
        }
        sl.playSound(null, at.x, at.y, at.z, SkarrnSounds.SPEAR_BURST.get(), SoundSource.HOSTILE, 2.6f, 0.9f + 0.2f * this.random.nextFloat());
        AABB box = new AABB(at, at).inflate(3.8);
        for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.owner && e.isAlive())) {
            double dz;
            double dy;
            AABB b = e2.getBoundingBox();
            double dx = Math.max(Math.max(b.minX - at.x, 0.0), at.x - b.maxX);
            double d = Math.sqrt(dx * dx + (dy = Math.max(Math.max(b.minY - at.y, 0.0), at.y - b.maxY)) * dy + (dz = Math.max(Math.max(b.minZ - at.z, 0.0), at.z - b.maxZ)) * dz);
            if (d > 2.8) continue;
            Vec3 push = e2.position().add(0.0, (double)e2.getBbHeight() * 0.5, 0.0).subtract(at);
            push = push.lengthSqr() < 1.0E-4 ? Vec3.ZERO : push.normalize().scale(0.6);
            float dmg = (float)(8.0 * (1.0 - 0.4 * d / 2.8));
            Hits.applyFresh(e2, Hits.lightning((Entity)this.owner, from), dmg, push, 0.3, false);
        }
        this.discard();
    }

    private void fizzle(ServerLevel sl) {
        SkarrnFx.flash(sl, this.position(), 0.8f, this.random);
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SkarrnSounds.SPARK.get(), SoundSource.HOSTILE, 1.2f, 1.0f);
        this.discard();
    }

    public boolean hurt(DamageSource source, float amount) {
        if (this.isRemoved() || this.level().isClientSide) {
            return !this.isRemoved();
        }
        if (this.owner != null && source.getEntity() == this.owner) {
            return false;
        }
        ServerLevel sl = (ServerLevel)this.level();
        SkarrnFx.flash(sl, this.position(), 1.2f, this.random);
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SkarrnSounds.ZAP.get(), SoundSource.HOSTILE, 1.6f, 1.5f);
        sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.2f, 1.4f);
        this.discard();
        return true;
    }

    public boolean isPickable() {
        return this.state() != 2;
    }

    public boolean isAttackable() {
        return true;
    }

    public boolean shouldBeSaved() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 16384.0;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}

