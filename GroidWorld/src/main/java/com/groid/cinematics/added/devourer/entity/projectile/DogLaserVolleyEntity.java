package com.groid.cinematics.added.devourer.entity.projectile;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

public class DogLaserVolleyEntity
extends Entity
implements IEntityAdditionalSpawnData {
    public static final float BIG_BEAM_DAMAGE_MULT = 1.75f;
    public static final int FADE_TICKS = 8;
    public static final int DECEPTIVE_REFIRE_GAP = 4;
    public static final int TRIPLE_REFIRE_GAP = -6;
    public static final float DECEPTIVE_TELEGRAPH_VISIBLE = 0.55f;
    private List<Beam> beams = List.of();
    private int telegraphTicks = 30;
    private int fireTicks = 15;
    private int anchorEntityId = -1;
    private boolean deceptive = false;
    private List<Beam> secondBeams = List.of();
    private boolean triple = false;
    private List<Beam> thirdBeams = List.of();
    private List<Beam> allTelegraph = List.of();
    private static final EntityDataAccessor<Float> DATA_BIG_DIR_X = SynchedEntityData.defineId(DogLaserVolleyEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BIG_DIR_Y = SynchedEntityData.defineId(DogLaserVolleyEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BIG_DIR_Z = SynchedEntityData.defineId(DogLaserVolleyEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private Vec3 bigOrigin = Vec3.ZERO;
    private int bigLockTick = 0;
    private int bigTargetId = -1;

    public DogLaserVolleyEntity(EntityType<? extends DogLaserVolleyEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void init(List<Beam> beams, int telegraphTicks, int anchorEntityId, List<Beam> secondBeams) {
        this.beams = List.copyOf(beams);
        this.telegraphTicks = telegraphTicks;
        this.anchorEntityId = anchorEntityId;
        this.secondBeams = List.copyOf(secondBeams);
        this.deceptive = !secondBeams.isEmpty();
    }

    public void initTriple(List<Beam> a, List<Beam> b, List<Beam> c, int telegraphTicks) {
        this.beams = List.copyOf(a);
        this.secondBeams = List.copyOf(b);
        this.thirdBeams = List.copyOf(c);
        this.telegraphTicks = telegraphTicks;
        this.anchorEntityId = -1;
        this.deceptive = false;
        this.triple = true;
        this.rebuildTelegraphUnion();
    }

    private void rebuildTelegraphUnion() {
        ArrayList<Beam> union = new ArrayList<Beam>(this.beams.size() + this.secondBeams.size() + this.thirdBeams.size());
        union.addAll(this.beams);
        union.addAll(this.secondBeams);
        union.addAll(this.thirdBeams);
        this.allTelegraph = List.copyOf(union);
    }

    public List<Beam> getBeams() {
        return this.beams;
    }

    public List<Beam> getBeamsFor(float time) {
        if (this.triple) {
            if (time <= (float)this.telegraphTicks) {
                return this.allTelegraph;
            }
            int stride = this.tripleStride();
            List<Beam> patternA = this.beams;
            List<Beam> patternB = this.secondBeams;
            List<Beam> patternC = this.thirdBeams;
            List<Beam> active = null;
            for (int burst = 0; burst < 3; ++burst) {
                int start = this.telegraphTicks + burst * stride;
                if (!(time > (float)start) || !(time <= (float)(start + this.fireTicks))) continue;
                List<Beam> pattern = burst == 0 ? patternA : (burst == 1 ? patternB : patternC);
                if (active == null) {
                    active = new ArrayList<Beam>(pattern);
                    continue;
                }
                active.addAll(pattern);
            }
            return active != null ? active : this.thirdBeams;
        }
        if (!this.deceptive) {
            return this.beams;
        }
        if (time <= (float)this.telegraphTicks * 0.55f) {
            return this.beams;
        }
        if (time <= (float)this.telegraphTicks) {
            return this.secondBeams;
        }
        if (time <= (float)(this.telegraphTicks + this.fireTicks)) {
            return this.beams;
        }
        return this.secondBeams;
    }

    public int getTelegraphTicks() {
        return this.telegraphTicks;
    }

    public int getFireTicks() {
        return this.fireTicks;
    }

    public boolean isDeceptive() {
        return this.deceptive;
    }

    public boolean isTriple() {
        return this.triple;
    }

    private int refireGap() {
        return this.triple ? -6 : 4;
    }

    private int tripleStride() {
        return Math.max(0, this.fireTicks + this.refireGap());
    }

    public int firstPatternSize() {
        return this.beams.size();
    }

    public int secondPatternSize() {
        return this.secondBeams.size();
    }

    public int getFinalBurstStartTicks() {
        if (this.triple) {
            return this.telegraphTicks + 2 * this.tripleStride();
        }
        return this.deceptive ? this.telegraphTicks + this.fireTicks + 4 : this.telegraphTicks;
    }

    public int getFireEndTicks() {
        if (this.triple) {
            return this.telegraphTicks + 2 * this.tripleStride() + this.fireTicks;
        }
        return this.deceptive ? this.telegraphTicks + this.fireTicks * 2 + 4 : this.telegraphTicks + this.fireTicks;
    }

    public boolean isFiringAt(float time) {
        if (time <= (float)this.telegraphTicks) {
            return false;
        }
        if (this.triple) {
            int stride = this.tripleStride();
            for (int burst = 0; burst < 3; ++burst) {
                int start = this.telegraphTicks + burst * stride;
                if (!(time > (float)start) || !(time <= (float)(start + this.fireTicks))) continue;
                return true;
            }
            return false;
        }
        if (!this.deceptive) {
            return time <= (float)(this.telegraphTicks + this.fireTicks);
        }
        int secondBurst = this.telegraphTicks + this.fireTicks + 4;
        return time <= (float)(this.telegraphTicks + this.fireTicks) || time > (float)secondBurst && time <= (float)(secondBurst + this.fireTicks);
    }

    public int getBurstStart(float time) {
        if (this.triple) {
            int stride = this.tripleStride();
            int burst3 = this.telegraphTicks + 2 * stride;
            int burst2 = this.telegraphTicks + stride;
            return time > (float)burst3 ? burst3 : (time > (float)burst2 ? burst2 : this.telegraphTicks);
        }
        int secondBurst = this.telegraphTicks + this.fireTicks + 4;
        return this.deceptive && time > (float)secondBurst ? secondBurst : this.telegraphTicks;
    }

    public void tick() {
        Entity target;
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.anchorEntityId != -1) {
            Entity anchor = ((ServerLevel)this.level()).getEntity(this.anchorEntityId);
            if (anchor == null || !anchor.isAlive()) {
                this.discard();
                return;
            }
            this.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        }
        if (this.bigTargetId != -1 && this.tickCount < this.bigLockTick && (target = this.level().getEntity(this.bigTargetId)) != null) {
            Vec3 origin = this.position().add(this.bigOrigin);
            Vec3 dir = target.getEyePosition().subtract(origin);
            if (dir.lengthSqr() > 1.0E-6) {
                this.setBigDir(dir.normalize());
            }
        }
        if (this.triple) {
            for (int group = 0; group < 3; ++group) {
                if (this.tickCount != (int)((float)this.telegraphTicks * 0.22f * (float)group) + 1) continue;
                this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.LASER_READY.get(), SoundSource.HOSTILE, 8.0f, 1.0f + 0.15f * (float)group);
            }
        }
        if (!this.triple && this.tickCount == 1) {
            this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.LASER_READY.get(), SoundSource.HOSTILE, 8.0f, 1.0f);
        } else if (this.deceptive && this.tickCount == (int)((float)this.telegraphTicks * 0.55f) + 1) {
            this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.LASER_READY.get(), SoundSource.HOSTILE, 8.0f, 1.25f);
        }
        if (this.tickCount > this.getFireEndTicks() + 8) {
            this.discard();
        } else if (this.isFiringAt(this.tickCount)) {
            if (this.tickCount == this.getBurstStart(this.tickCount) + 1) {
                this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.LASER_HIT.get(), SoundSource.HOSTILE, 8.0f, 1.0f);
                if (this.getBeamsFor(this.tickCount).stream().anyMatch(Beam::big)) {
                    this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.BIG_LASER_HIT.get(), SoundSource.HOSTILE, 4.5f, 1.0f);
                }
            }
            this.doBeamDamage(this.getBeamsFor(this.tickCount));
        }
    }

    private void doBeamDamage(List<Beam> activeBeams) {
        Entity attacker = this.resolveAttacker();
        DamageSource source = ModDamageTypes.laser(this.level(), attacker);
        AABB union = null;
        float maxRadius = 0.0f;
        for (Beam beam : activeBeams) {
            Vec3 start = this.position().add(beam.origin());
            Vec3 end = start.add(this.beamDirection(beam).scale((double)beam.length()));
            AABB sweep = new AABB(start, end);
            union = union == null ? sweep : union.minmax(sweep);
            maxRadius = Math.max(maxRadius, beam.radius());
        }
        if (union == null) {
            return;
        }
        block1: for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, union.inflate(1.0 + (double)maxRadius), e -> !DevourerHeadEntity.isBossPart((Entity)e))) {
            for (Beam beam : activeBeams) {
                float f;
                Vec3 start = this.position().add(beam.origin());
                Vec3 end = start.add(this.beamDirection(beam).scale((double)beam.length()));
                AABB hitbox = victim.getBoundingBox().inflate(0.5 + (double)beam.radius());
                if (!hitbox.clip(start, end).isPresent()) continue;
                float damage = ((Double)DogConfig.COMMON.laserDamage.get()).floatValue();
                if (attacker instanceof DevourerHeadEntity) {
                    DevourerHeadEntity devourer = (DevourerHeadEntity)attacker;
                    f = devourer.damageMultiplier();
                } else {
                    f = DevourerHeadEntity.globalDamageMultiplier();
                }
                damage *= f;
                if (beam.big()) {
                    damage *= 1.75f;
                }
                if (!victim.hurt(source, damage) || !(victim instanceof Player) || !(attacker instanceof DevourerHeadEntity)) continue block1;
                DevourerHeadEntity taunter = (DevourerHeadEntity)attacker;
                taunter.onDealtPlayerDamage();
                continue block1;
            }
        }
    }

    @Nullable
    private Entity resolveAttacker() {
        Entity anchor;
        if (this.anchorEntityId != -1 && (anchor = ((ServerLevel)this.level()).getEntity(this.anchorEntityId)) != null && anchor.isAlive()) {
            return anchor;
        }
        DevourerHeadEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (DevourerHeadEntity head : this.level().getEntitiesOfClass(DevourerHeadEntity.class, this.getBoundingBox().inflate(192.0), Entity::isAlive)) {
            double d = head.distanceToSqr(this);
            if (!(d < best)) continue;
            best = d;
            nearest = head;
        }
        return nearest;
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public void writeSpawnData(FriendlyByteBuf buf) {
        buf.writeVarInt(this.telegraphTicks);
        buf.writeVarInt(this.fireTicks);
        buf.writeVarInt(this.anchorEntityId);
        buf.writeBoolean(this.deceptive);
        buf.writeBoolean(this.triple);
        DogLaserVolleyEntity.writeBeamList(buf, this.beams);
        DogLaserVolleyEntity.writeBeamList(buf, this.secondBeams);
        DogLaserVolleyEntity.writeBeamList(buf, this.thirdBeams);
    }

    public void readSpawnData(FriendlyByteBuf buf) {
        this.telegraphTicks = buf.readVarInt();
        this.fireTicks = buf.readVarInt();
        this.anchorEntityId = buf.readVarInt();
        this.deceptive = buf.readBoolean();
        this.triple = buf.readBoolean();
        this.beams = DogLaserVolleyEntity.readBeamList(buf);
        this.secondBeams = DogLaserVolleyEntity.readBeamList(buf);
        this.thirdBeams = DogLaserVolleyEntity.readBeamList(buf);
        if (this.triple) {
            this.rebuildTelegraphUnion();
        }
    }

    private static void writeBeamList(FriendlyByteBuf buf, List<Beam> list) {
        buf.writeVarInt(list.size());
        for (Beam beam : list) {
            buf.writeFloat((float)beam.origin().x);
            buf.writeFloat((float)beam.origin().y);
            buf.writeFloat((float)beam.origin().z);
            buf.writeFloat((float)beam.direction().x);
            buf.writeFloat((float)beam.direction().y);
            buf.writeFloat((float)beam.direction().z);
            buf.writeFloat(beam.length());
            buf.writeFloat(beam.radius());
        }
    }

    private static List<Beam> readBeamList(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        ArrayList<Beam> read = new ArrayList<Beam>(count);
        for (int i = 0; i < count; ++i) {
            Vec3 origin = new Vec3((double)buf.readFloat(), (double)buf.readFloat(), (double)buf.readFloat());
            Vec3 direction = new Vec3((double)buf.readFloat(), (double)buf.readFloat(), (double)buf.readFloat());
            read.add(new Beam(origin, direction, buf.readFloat(), buf.readFloat()));
        }
        return List.copyOf(read);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_BIG_DIR_X, Float.valueOf(0.0f));
        this.entityData.define(DATA_BIG_DIR_Y, Float.valueOf(0.0f));
        this.entityData.define(DATA_BIG_DIR_Z, Float.valueOf(0.0f));
    }

    public void setTrackingBigBeam(Vec3 origin, int lockTick, int targetId, Vec3 initialDir) {
        this.bigOrigin = origin;
        this.bigLockTick = lockTick;
        this.bigTargetId = targetId;
        this.setBigDir(initialDir);
    }

    public Vec3 getBigDir() {
        return new Vec3((double)((Float)this.entityData.get(DATA_BIG_DIR_X)).floatValue(), (double)((Float)this.entityData.get(DATA_BIG_DIR_Y)).floatValue(), (double)((Float)this.entityData.get(DATA_BIG_DIR_Z)).floatValue());
    }

    private void setBigDir(Vec3 dir) {
        this.entityData.set(DATA_BIG_DIR_X, Float.valueOf((float)dir.x));
        this.entityData.set(DATA_BIG_DIR_Y, Float.valueOf((float)dir.y));
        this.entityData.set(DATA_BIG_DIR_Z, Float.valueOf((float)dir.z));
    }

    public Vec3 beamDirection(Beam beam) {
        return beam.big() ? this.getBigDir() : beam.direction();
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    public boolean isPickable() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160000.0;
    }

    public record Beam(Vec3 origin, Vec3 direction, float length, float radius) {
        public Beam(Vec3 origin, Vec3 direction, float length) {
            this(origin, direction, length, 0.0f);
        }

        public boolean big() {
            return this.radius > 0.0f;
        }
    }
}

