/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.DeepMother;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DeepArm
extends Entity {
    public static final int UP = 20;
    public static final int REAR = 46;
    public static final int SLAM = 54;
    public static final int DOWN = 62;
    public static final int LIFE = 76;
    private static final int SEA = 4896968;
    private static final int BLOW = 16738864;
    private static final EntityDataAccessor<Integer> BACK = SynchedEntityData.defineId(DeepArm.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private int owner = -1;
    private int phase = 1;
    private int hits;

    public DeepArm(EntityType<? extends DeepArm> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static DeepArm rise(ServerLevel level, DeepMother mother, Vec3 at, int phase) {
        DeepArm a = (DeepArm)Beasts.DEEP_ARM.get().create((Level)level);
        if (a == null) {
            return null;
        }
        a.owner = mother.getId();
        a.phase = phase;
        a.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity((Entity)a);
        Area.circle(at, 2.4f).show(level, 20, 4896968);
        BeastFx.burst(level, BeastFx.SPRAY, 0xE6F6FF, 0.8f, at.add(0.0, 0.2, 0.0), 14, 1.4, 0.03, 0.12);
        return a;
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        b.define(BACK, -1);
    }

    public int back() {
        return (Integer)this.entityData.get(BACK);
    }

    public float age(float pt) {
        return (float)this.tickCount + pt;
    }

    public void tick() {
        int b;
        DeepMother mother;
        super.tick();
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        int t = this.tickCount;
        Entity m = level2.getEntity(this.owner);
        if (!(this.owner < 0 || m instanceof DeepMother && (mother = (DeepMother)m).isAlive() || this.back() >= 0)) {
            this.entityData.set(BACK, t);
        }
        if ((b = this.back()) >= 0) {
            if (t == b + 1) {
                BeastFx.burst(level2, BeastFx.SPRAY, 12115184, 1.2f, this.position().add(0.0, 0.3, 0.0), 30, 1.0, 0.12, 0.3);
            }
            if (t > b + 14) {
                this.discard();
            }
            return;
        }
        if (t < 20) {
            BeastFx.burst(level2, BeastFx.SPRAY, 0xE6F6FF, 0.7f, this.position().add(0.0, 0.1, 0.0), 3, 1.6, 0.02, 0.08 + (double)t * 0.006);
            if (t % 6 == 0) {
                level2.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY() - 0.5, this.getZ(), 12, 1.2, 0.3, 1.2, 0.1);
            }
        } else if (t == 20) {
            this.playSound(BeastSounds.DEEP_ARM.get(), 4.0f, 0.9f + this.random.nextFloat() * 0.2f);
            BeastFx.burst(level2, BeastFx.SPRAY, 12115184, 1.6f, this.position().add(0.0, 0.5, 0.0), 70, 1.2, 0.18, 0.9);
            BeastFx.ring(level2, 0xE6F6FF, this.position(), 3.0, 24);
            for (LivingEntity e : this.victims(level2, new AABB(this.position(), this.position().add(0.0, 8.0, 0.0)).inflate(2.4, 1.0, 2.4))) {
                if (!(e.distanceToSqr(this.getX(), e.getY(), this.getZ()) < 5.76)) continue;
                e.hurt(this.src(), (float)(5 + this.phase));
                e.setDeltaMovement(e.getDeltaMovement().x, 1.0, e.getDeltaMovement().z);
                e.hurtMarked = true;
            }
        } else if (t < 54) {
            Player p = level2.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 14.0, q -> !((Player)q).isCreative() && !q.isSpectator());
            if (p != null && t < 46) {
                float want = (float)(Math.atan2(p.getZ() - this.getZ(), p.getX() - this.getX()) * 57.29577951308232) - 90.0f;
                this.setYRot(this.getYRot() + Mth.clamp((float)Mth.wrapDegrees((float)(want - this.getYRot())), (float)-9.0f, (float)9.0f));
            }
            if (t == 46) {
                Area.line(this.position(), this.getYRot(), 8.0f, 2.6f).show(level2, 8, 16738864);
            }
            if (t % 3 == 0) {
                BeastFx.burst(level2, BeastFx.SPRAY, 0xE6F6FF, 0.6f, this.position().add(0.0, 0.2, 0.0), 2, 0.6, 0.02, 0.05);
            }
        } else if (t == 54) {
            Area line = Area.line(this.position(), this.getYRot(), 8.0f, 2.6f);
            Vec3 f = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            for (LivingEntity e : this.victims(level2, new AABB(this.position(), this.position()).inflate(9.0, 3.0, 9.0))) {
                if (!line.contains((Entity)e)) continue;
                e.hurt(this.src(), (float)(6 + this.phase));
                e.push(f.x * 0.9, 0.35, f.z * 0.9);
                e.hurtMarked = true;
            }
            for (int k = 2; k <= 8; k += 2) {
                BeastFx.burst(level2, BeastFx.SPRAY, 12115184, 1.3f, this.position().add(f.scale((double)k)).add(0.0, 0.3, 0.0), 14, 0.8, 0.12, 0.45);
            }
            this.playSound(BeastSounds.DEEP_SLAM.get(), 4.0f, 1.3f);
            Area.shake(level2, this.position(), 0.4f, 12.0f, 8);
        } else if (t >= 76) {
            this.discard();
        }
    }

    private List<LivingEntity> victims(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> {
            Player p;
            return !(e instanceof DeepMother) && e.isAlive() && (!(e instanceof Player) || !(p = (Player)e).isCreative() && !p.isSpectator());
        });
    }

    @Nullable
    private DeepMother mother() {
        DeepMother m;
        Entity entity = this.level().getEntity(this.owner);
        return entity instanceof DeepMother ? (m = (DeepMother)entity) : null;
    }

    private DamageSource src() {
        DeepMother m = this.mother();
        return m != null ? this.damageSources().mobAttack((LivingEntity)m) : this.damageSources().generic();
    }

    public boolean up() {
        return this.tickCount >= 20 && this.tickCount < 62 && this.back() < 0;
    }

    public boolean isPickable() {
        return this.up();
    }

    public boolean hurt(DamageSource src, float amount) {
        if (this.isInvulnerableTo(src) || !this.up()) {
            return false;
        }
        if (this.level().isClientSide) {
            return true;
        }
        DeepMother m = this.mother();
        if (m != null) {
            m.struckArm(src, amount);
        }
        this.playSound(BeastSounds.DEEP_INK.get(), 2.0f, 1.5f);
        if (++this.hits >= 3) {
            this.entityData.set(BACK, this.tickCount);
        }
        return true;
    }

    public boolean shouldBeSaved() {
        return false;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}

