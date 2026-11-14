/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.OwnableEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.AresLaserRules;
import com.groid.cinematics.added.exomech.FarViewRules;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.MechConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechPart;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.StormNetwork;
import com.groid.cinematics.added.exomech.ThanatosBeamRules;
import com.groid.cinematics.added.exomech.WrathArmRules;
import com.groid.cinematics.added.exomech.WrathTactics;
import java.util.Comparator;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class ExoProjectileEntity
extends Entity {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    public static final int PLASMA_ORB = 5;
    public static final int SPLIT_ORB = 6;
    public static final int HOMING_ROCKET = 7;
    public static final int MINE = 8;
    public static final int PLASMA_WAKE = 9;
    public static final int GROUND_STRIKE = 30;
    public static final int GROUND_WAVE = 31;
    public static final int TESLA_SPHERE = 32;
    public static final int PULSE = 33;
    private static final EntityDataAccessor<Integer> LINK = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> TARGET_BLOCK = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> TX = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TY = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TZ = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private UUID owner;
    private UUID encounter;
    private float damage;
    private int life = 110;
    private boolean friendly;
    private boolean anchored;
    private UUID targetId;
    private Vec3 blastTarget = Vec3.ZERO;
    private int burstCount = 8;
    private double burstSpeed = 0.7;
    private static final EntityDataAccessor<CompoundTag> SETTINGS = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<CompoundTag> BEAM_PATH = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> CHANNEL = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SOURCE_ID = SynchedEntityData.defineId(ExoProjectileEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private Vec3 pathStart = Vec3.ZERO;
    private Vec3 pathEnd = Vec3.ZERO;
    private Vec3 oldPathStart = Vec3.ZERO;
    private Vec3 oldPathEnd = Vec3.ZERO;
    private Vec3 targetPathStart = Vec3.ZERO;
    private Vec3 targetPathEnd = Vec3.ZERO;
    private boolean pathReady;
    private long beamUpdated = -1L;
    private int lerpSteps;
    private int extrapolated;
    private Vec3 lerpTarget = Vec3.ZERO;
    private float targetYaw;
    private float targetPitch;
    public final Vec3[] visualTrail = new Vec3[12];

    public boolean wrathHazard() {
        return this.kind() == 8 || this.kind() == 9 || this.kind() == 32;
    }

    public boolean pulse() {
        return this.kind() == 33;
    }

    public int warningTicks() {
        return ((CompoundTag)this.entityData.get(SETTINGS)).getInt("Warning");
    }

    public int durationTicks() {
        return Math.max(1, ((CompoundTag)this.entityData.get(SETTINGS)).getInt("Duration"));
    }

    public float effectRange() {
        return ((CompoundTag)this.entityData.get(SETTINGS)).getFloat("Range");
    }

    public float waveHalfWidth() {
        float value = ((CompoundTag)this.entityData.get(SETTINGS)).getFloat("Thickness");
        return this.groundEffect() ? value : SiegeRules.projectile(value);
    }

    public boolean deathray() {
        return this.beamChannel() == 36;
    }

    public boolean energyBlast() {
        return this.beamChannel() == 37;
    }

    public int sweepSign() {
        return ((CompoundTag)this.entityData.get(SETTINGS)).getInt("Sweep") < 0 ? -1 : 1;
    }

    public boolean dashPath() {
        return this.beamChannel() >= 60 && this.beamChannel() <= 63;
    }

    public float warningRadius() {
        return this.deathray() || this.energyBlast() || this.dashPath() ? ((CompoundTag)this.entityData.get(SETTINGS)).getFloat("Thickness") : SiegeRules.projectile(((CompoundTag)this.entityData.get(SETTINGS)).getFloat("Thickness"));
    }

    public float waveRadius() {
        return Math.min(2.0f, this.width()) + (this.width() - Math.min(2.0f, this.width())) * Mth.clamp((float)((float)(this.age() - this.warningTicks()) / (float)this.durationTicks()), (float)0.0f, (float)1.0f);
    }

    private void settings(int warning, int duration, float range, float thickness) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Warning", warning);
        tag.putInt("Duration", duration);
        tag.putFloat("Range", range);
        tag.putFloat("Thickness", thickness);
        this.entityData.set(SETTINGS, tag);
    }

    private static MechConfig.Skill skill(MechEntity mech, int kind) {
        return switch (kind) {
            case 5 -> MechConfig.ARES_PLASMA;
            case 6 -> MechConfig.APOLLO_PLASMA;
            case 7 -> MechConfig.APOLLO_ROCKET;
            case 2 -> MechConfig.ARES_TESLA;
            case 3 -> MechConfig.ARES_NUKE;
            case 30 -> MechConfig.ARES_STRIKE;
            case 31 -> MechConfig.DRAGON_WAVE;
            default -> mech.variant() == 1 ? MechConfig.ARTEMIS_LASER : (mech.variant() == 3 ? MechConfig.APOLLO_RING : MechConfig.ARES_LASER);
        };
    }

    public int beamChannel() {
        return (Integer)this.entityData.get(CHANNEL);
    }

    public boolean beamEffect() {
        return this.kind() >= 10 && this.kind() < 30;
    }

    public int sourceId() {
        return (Integer)this.entityData.get(SOURCE_ID);
    }

    public Vec3 beamStart(float partial) {
        if (!this.level().isClientSide) {
            CompoundTag path = (CompoundTag)this.entityData.get(BEAM_PATH);
            return path.contains("X") ? new Vec3(path.getDouble("X"), path.getDouble("Y"), path.getDouble("Z")) : this.position();
        }
        return this.oldPathStart.lerp(this.pathStart, (double)partial);
    }

    public Vec3 attachedBeamStart(MechEntity mech, float partial) {
        Vec3 original = this.beamStart(partial);
        if (mech == null || !mech.visibleMech()) {
            return original;
        }
        Vec3 muzzle = mech.visualBeamSource(this.beamChannel(), partial);
        return muzzle != null && muzzle.distanceToSqr(original) < 2304.0 ? muzzle : original;
    }

    public Vec3 attachedBeamEnd(MechEntity mech, Vec3 start, float partial) {
        Vec3 original = this.beamEnd(partial);
        if (mech == null || mech.variant() != 0 || !mech.visibleMech() || !mech.wrathEnabled() || !AresLaserRules.attached(mech.wrathAttack(), this.beamChannel(), this.tint()) || start.distanceToSqr(this.beamStart(partial)) >= 2304.0) {
            return original;
        }
        Vec3 direction = mech.cannonDirection(WrathArmRules.cannon(this.beamChannel()), partial);
        if (direction == null) {
            return original;
        }
        Vec3 end = AresLaserRules.beamEnd(start, direction, this.beamStart(partial).distanceTo(original));
        BlockHitResult hit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
    }

    public Vec3 beamEnd(float partial) {
        if (!this.level().isClientSide) {
            CompoundTag path = (CompoundTag)this.entityData.get(BEAM_PATH);
            return this.beamStart(partial).add((double)path.getFloat("DX"), (double)path.getFloat("DY"), (double)path.getFloat("DZ"));
        }
        return this.oldPathEnd.lerp(this.pathEnd, (double)partial);
    }

    public ExoProjectileEntity(EntityType<? extends ExoProjectileEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
        this.entityData.define(KIND, 0);
        this.entityData.define(LENGTH, Float.valueOf(1.0f));
        this.entityData.define(WIDTH, Float.valueOf(SiegeRules.projectile(0.18f)));
        this.entityData.define(AGE, 0);
        this.entityData.define(LINK, -1);
        this.entityData.define(TARGET_BLOCK, BlockPos.ZERO);
        this.entityData.define(TX, Float.valueOf(0.0f));
        this.entityData.define(TY, Float.valueOf(0.0f));
        this.entityData.define(TZ, Float.valueOf(0.0f));
        this.entityData.define(BEAM_PATH, new CompoundTag());
        this.entityData.define(CHANNEL, -1);
        this.entityData.define(SOURCE_ID, -1);
        this.entityData.define(SETTINGS, new CompoundTag());
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (BEAM_PATH.equals(key) && this.level().isClientSide) {
            CompoundTag tag = (CompoundTag)this.entityData.get(BEAM_PATH);
            if (!tag.contains("X")) {
                return;
            }
            Vec3 start = new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
            Vec3 end = start.add((double)tag.getFloat("DX"), (double)tag.getFloat("DY"), (double)tag.getFloat("DZ"));
            this.targetPathStart = start;
            this.targetPathEnd = end;
            if (!this.pathReady) {
                this.oldPathStart = this.pathStart = start;
                this.oldPathEnd = this.pathEnd = end;
                this.pathReady = true;
            }
        }
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        this.lerpTarget = new Vec3(x, y, z);
        this.targetYaw = yaw;
        this.targetPitch = pitch;
        this.extrapolated = 0;
        if (teleport || this.distanceToSqr(this.lerpTarget) > 64.0) {
            this.setPos(this.lerpTarget);
            this.setOldPosAndRot();
            this.lerpSteps = 0;
        } else {
            this.lerpSteps = Math.max(1, Math.min(2, steps));
        }
    }

    public UUID encounter() {
        return this.encounter;
    }

    public int kind() {
        return (Integer)this.entityData.get(KIND);
    }

    public float length() {
        return ((Float)this.entityData.get(LENGTH)).floatValue();
    }

    public float width() {
        return ((Float)this.entityData.get(WIDTH)).floatValue();
    }

    public Entity linked() {
        return this.level().getEntity(((Integer)this.entityData.get(LINK)).intValue());
    }

    public Vec3 blastTarget() {
        return Vec3.atLowerCornerOf((Vec3i)((Vec3i)this.entityData.get(TARGET_BLOCK))).add((double)((Float)this.entityData.get(TX)).floatValue(), (double)((Float)this.entityData.get(TY)).floatValue(), (double)((Float)this.entityData.get(TZ)).floatValue());
    }

    public int tint() {
        return this.kind() == 32 || this.kind() == 8 || this.pulse() ? 2 : (this.kind() == 9 || this.kind() == 5 || this.kind() == 6 || this.kind() == 7 ? 1 : this.kind() % 10);
    }

    private void setBlastTarget(Vec3 p) {
        this.blastTarget = p;
        BlockPos anchor = BlockPos.containing((Position)p);
        this.entityData.set(TARGET_BLOCK, anchor);
        this.entityData.set(TX, Float.valueOf((float)(p.x - (double)anchor.getX())));
        this.entityData.set(TY, Float.valueOf((float)(p.y - (double)anchor.getY())));
        this.entityData.set(TZ, Float.valueOf((float)(p.z - (double)anchor.getZ())));
    }

    private static ExoProjectileEntity create(Entity owner, Vec3 start, int kind, float damage) {
        MechEntity m;
        if (owner instanceof MechEntity && (m = (MechEntity)owner).wrathEnabled() && (kind < 10 || kind >= 30) && !m.wrathController().reserveProjectile()) {
            return null;
        }
        ExoProjectileEntity e = (ExoProjectileEntity)((EntityType)GeneratedMod.PROJECTILE.get()).create(owner.level());
        if (e == null) {
            return null;
        }
        e.owner = owner.getUUID();
        e.friendly = owner instanceof Player;
        e.damage = damage;
        e.entityData.set(SOURCE_ID, owner.getId());
        if (owner instanceof MechEntity) {
            MechEntity m2 = (MechEntity)owner;
            e.encounter = m2.encounterId();
            e.damage = m2.outgoingDamage(damage);
            MechConfig.Skill config = ExoProjectileEntity.skill(m2, kind);
            e.settings(config.warning(), config.duration(), config.range(), config.width());
            e.burstCount = MechConfig.PRESSURE.shots(config.count(), 32);
            e.burstSpeed = config.speed();
            e.life = kind == 0 && m2.variant() == 0 ? 110 : config.duration();
        } else {
            e.settings(72, 110, 4.0f, 0.45f);
        }
        e.entityData.set(KIND, kind);
        e.setPos(start);
        return e;
    }

    public static void shoot(Entity owner, Vec3 start, Vec3 velocity, int kind, float damage) {
        if (owner.level().isClientSide) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create(owner, start, kind, damage);
        if (e == null) {
            return;
        }
        e.setDeltaMovement(velocity);
        e.orient(velocity);
        e.entityData.set(WIDTH, Float.valueOf(SiegeRules.projectile(kind == 3 ? 0.38f : (kind == 2 ? 0.3f : 0.15f))));
        owner.level().addFreshEntity((Entity)e);
    }

    public static void barrageShot(MechEntity owner, Vec3 start, Vec3 velocity, int kind, MechConfig.Skill skill) {
        int duration;
        if (owner.level().isClientSide || !skill.on()) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create((Entity)owner, start, kind, skill.damage());
        if (e == null) {
            return;
        }
        e.life = duration = WrathTactics.projectileLife(velocity.length());
        e.settings(0, duration, Math.max(48.0f, skill.range()), skill.width());
        CompoundTag settings = ((CompoundTag)e.entityData.get(SETTINGS)).copy();
        settings.putBoolean("Barrage", true);
        e.entityData.set(SETTINGS, settings);
        e.setDeltaMovement(velocity);
        e.orient(velocity);
        e.entityData.set(WIDTH, Float.valueOf(SiegeRules.projectile(kind == 2 ? 0.24f : 0.15f)));
        owner.level().addFreshEntity((Entity)e);
    }

    @Deprecated
    public static void aimed(MechEntity owner, Vec3 start, Player target, int kind, float damage, double speed) {
        ExoProjectileEntity.aimed(owner, start, (LivingEntity)target, kind, damage, speed);
    }

    public static void aimed(MechEntity owner, Vec3 start, LivingEntity target, int kind, float damage, double speed) {
        if (owner.level().isClientSide) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create((Entity)owner, start, kind, damage);
        if (e == null) {
            return;
        }
        e.targetId = target.getUUID();
        e.setBlastTarget(target.position());
        Vec3 velocity = target.getEyePosition().subtract(start).normalize().scale(speed);
        e.setDeltaMovement(velocity);
        e.orient(velocity);
        e.entityData.set(WIDTH, Float.valueOf(SiegeRules.projectile(kind == 3 ? 0.38f : 0.29f)));
        if (kind == 5) {
            e.burstCount = Math.min(32, e.burstCount + (owner.berserk() ? 2 : 0));
        }
        if (kind == 5 || kind == 6) {
            e.life = e.durationTicks() + 2;
        }
        if (kind == 3) {
            e.life = e.warningTicks() + 2;
        }
        if (kind == 2) {
            e.life = Math.max(e.durationTicks(), e.warningTicks() + 1);
            ExoProjectileEntity previous = owner.level().getEntitiesOfClass(ExoProjectileEntity.class, new AABB(start, start).inflate((double)e.effectRange()), p -> p.kind() == 2 && owner.getUUID().equals(p.owner) && p.age() > 0 && p.life > 0).stream().min(Comparator.comparingInt(ExoProjectileEntity::age)).orElse(null);
            if (previous != null) {
                e.entityData.set(LINK, previous.getId());
            }
        }
        owner.level().addFreshEntity((Entity)e);
    }

    public static void radial(MechEntity owner, Vec3 center, int count, int kind, double speed, float damage) {
        Vec3 aim = owner.barrageTarget().subtract(center).normalize();
        Vec3 side = aim.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        if (side.lengthSqr() < 0.001) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 up = side.cross(aim).normalize();
        for (int i = 0; i < count; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)count;
            double spread = i % 2 == 0 ? 0.26 : 0.52;
            Vec3 direction = aim.add(side.scale(Math.cos(a) * spread)).add(up.scale(Math.sin(a) * spread)).normalize();
            ExoProjectileEntity.shoot((Entity)owner, center, direction.scale(speed), kind, damage);
        }
    }

    private void burst(Entity source) {
        Vec3 side;
        LivingEntity living;
        GeometryEffectEntity.spawn(this.level(), this.position(), 1, 18, 0.0f, 2.0f, 1);
        if (!(source instanceof MechEntity)) {
            return;
        }
        MechEntity m = (MechEntity)source;
        Entity target = this.targetId == null ? null : ((ServerLevel)this.level()).getEntity(this.targetId);
        Vec3 aim = (target instanceof LivingEntity && this.canHitTarget(source, living = (LivingEntity)target) ? living.getEyePosition() : this.blastTarget.add(0.0, 1.0, 0.0)).subtract(this.position()).normalize();
        if (aim.lengthSqr() < 0.001) {
            aim = new Vec3(0.0, -1.0, 0.0);
        }
        if ((side = aim.cross(new Vec3(0.0, 1.0, 0.0)).normalize()).lengthSqr() < 0.001) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 up = side.cross(aim).normalize();
        for (int i = 0; i < this.burstCount; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)this.burstCount;
            double spread = i == 0 ? 0.0 : (i % 2 == 0 ? 0.52 : 0.25);
            ExoProjectileEntity child = ExoProjectileEntity.create((Entity)m, this.position(), 1, 0.0f);
            if (child == null) continue;
            child.damage = this.damage;
            child.life = 90;
            Vec3 velocity = aim.add(side.scale(Math.cos(a) * spread)).add(up.scale(Math.sin(a) * spread)).normalize().scale(this.burstSpeed);
            child.setDeltaMovement(velocity);
            child.orient(velocity);
            this.level().addFreshEntity((Entity)child);
        }
    }

    public static void beam(MechEntity owner, int channel, Vec3 start, Vec3 end, int tint, float damage, float width, boolean warning) {
        MechConfig.Skill config;
        BlockHitResult hit;
        boolean fresh;
        if (owner.level().isClientSide) {
            return;
        }
        ExoProjectileEntity e = owner.beamChannel(channel);
        boolean bl = fresh = e == null || e.isRemoved();
        if (fresh) {
            e = ExoProjectileEntity.create((Entity)owner, start, (warning ? 20 : 10) + tint, damage);
            if (e == null) {
                return;
            }
            owner.beamChannel(channel, e);
        }
        if ((hit = owner.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)owner))).getType() != HitResult.Type.MISS) {
            end = hit.getLocation();
        }
        Vec3 delta = end.subtract(start);
        e.entityData.set(AGE, (!fresh && e.kind() == (warning ? 20 : 10) + tint ? e.age() + 1 : 0));
        e.damage = owner.outgoingDamage(damage);
        e.setPos(start);
        e.entityData.set(KIND, ((warning ? 20 : 10) + tint));
        e.entityData.set(CHANNEL, channel);
        config = channel == 36 || channel == 37 ? MechConfig.DRAGON_DEATHRAY : (channel >= 100 ? MechConfig.DRAGON_SEGMENT : (owner.variant() == 0 ? (channel == 0 ? MechConfig.ARES_LASER : MechConfig.ARES_SWEEP) : (owner.variant() == 1 ? (owner.mode() == 2 ? MechConfig.ARTEMIS_SWEEP : MechConfig.ARTEMIS_DASH) : (owner.variant() == 3 ? MechConfig.APOLLO_DASH : channel == 30 ? MechConfig.DRAGON_DASH : MechConfig.DRAGON_BEAM))));
        if (owner.variant() == 0 && owner.wrathEnabled() && AresLaserRules.attached(owner.wrathAttack(), channel, tint)) {
            boolean orange = tint == 0;
            e.settings(orange ? 32 : 38, orange ? 48 : 32, (float)start.distanceTo(end), width);
        } else if (fresh) {
            e.settings(config.warning(), config.duration(), config.range() * (channel == 36 ? 1.5f : 1.0f), config.width() * (channel == 36 ? 1.5f : 1.0f));
        }
        float hitRadius = channel == 36 || channel == 37 ? width : SiegeRules.projectile(width);
        e.entityData.set(LENGTH, Float.valueOf((float)delta.length()));
        e.entityData.set(WIDTH, Float.valueOf(warning ? 0.09f : hitRadius));
        CompoundTag path = new CompoundTag();
        path.putDouble("X", start.x);
        path.putDouble("Y", start.y);
        path.putDouble("Z", start.z);
        path.putFloat("DX", (float)delta.x);
        path.putFloat("DY", (float)delta.y);
        path.putFloat("DZ", (float)delta.z);
        e.entityData.set(BEAM_PATH, path);
        e.life = 4;
        e.beamUpdated = owner.level().getGameTime();
        if (fresh) {
            owner.level().addFreshEntity((Entity)e);
        }
        if (!warning && damage > 0.0f) {
            e.hit(start, end, hitRadius);
        }
    }

    public static void energyBlast(MechEntity owner, Vec3 start, Vec3 direction, int tick, int sign) {
        if (owner.level().isClientSide) {
            return;
        }
        MechConfig.Skill skill = MechConfig.DRAGON_DEATHRAY;
        if (!skill.on() || !ThanatosBeamRules.warning(tick) && !ThanatosBeamRules.firing(tick)) {
            return;
        }
        boolean warning = ThanatosBeamRules.warning(tick);
        float maximum = ThanatosBeamRules.maximumRadius(skill.width());
        float radius = ThanatosBeamRules.radius(maximum, Math.max(0, tick - 110));
        ExoProjectileEntity.beam(owner, 37, start, start.add(direction.scale((double)ThanatosBeamRules.range(skill.range()))), 5, warning ? 0.0f : skill.damage(), radius, warning);
        ExoProjectileEntity e = owner.beamChannel(37);
        if (e == null) {
            return;
        }
        e.settings(74, 190, e.length(), maximum);
        CompoundTag settings = ((CompoundTag)e.entityData.get(SETTINGS)).copy();
        settings.putInt("Sweep", sign);
        e.entityData.set(SETTINGS, settings);
        e.entityData.set(AGE, (tick - (warning ? 36 : 110)));
    }

    public static void dashPath(MechEntity owner, int channel, Vec3 start, Vec3 end, int tint, float radius, boolean warning) {
        ExoProjectileEntity.beam(owner, channel, start, end, tint, 0.0f, radius / 2.0f, warning);
        ExoProjectileEntity e = owner.beamChannel(channel);
        if (e != null) {
            e.settings(30, 1, (float)start.distanceTo(end), radius);
        }
    }

    public static void hazard(MechEntity owner, Vec3 at, int kind, int warning, int duration, float radius, float damage) {
        if (owner.level().isClientSide) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create((Entity)owner, at, kind, damage);
        if (e == null) {
            return;
        }
        e.settings(Math.max(20, warning), Math.max(1, duration), radius, 0.1f);
        e.entityData.set(WIDTH, Float.valueOf(radius));
        e.setDeltaMovement(Vec3.ZERO);
        e.life = e.warningTicks() + duration + 1;
        owner.level().addFreshEntity((Entity)e);
    }

    public static void pulse(MechEntity owner, Vec3 at, Vec3 velocity) {
        if (owner.level().isClientSide) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create((Entity)owner, at, 33, 0.0f);
        if (e == null) {
            return;
        }
        e.life = 70;
        e.entityData.set(WIDTH, Float.valueOf(0.8f));
        e.setDeltaMovement(velocity);
        e.orient(velocity);
        owner.level().addFreshEntity((Entity)e);
    }

    public static void pulseBeam(MechEntity owner, int channel, Vec3 start, Vec3 end, boolean pushNow) {
        ExoProjectileEntity.beam(owner, channel, start, end, 2, 0.0f, 0.4f, false);
        ExoProjectileEntity e = owner.beamChannel(channel);
        if (e == null || !pushNow) {
            return;
        }
        Vec3 clipped = e.beamEnd(0.0f);
        Vec3 direction = clipped.subtract(start).normalize();
        for (LivingEntity victim : owner.level().getEntitiesOfClass(LivingEntity.class, new AABB(start, clipped).inflate(2.0), owner::canDamageTarget)) {
            if (!e.intersects(victim.getBoundingBox(), start, clipped, e.width())) continue;
            Vec3 push = direction.scale(0.9).add(0.0, 0.1, 0.0);
            victim.push(push.x, push.y, push.z);
            victim.hurtMarked = true;
        }
    }

    private void hazardTick(Entity source) {
        this.entityData.set(AGE, (this.age() + 1));
        if (this.age() < this.warningTicks() || this.kind() == 32) {
            return;
        }
        if (this.kind() == 8 && this.age() == this.warningTicks()) {
            GeometryEffectEntity.spawn(this.level(), this.position(), 1, 10, 0.0f, this.width() * 0.6f, 2);
        }
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)(this.width() + 1.0f)), v -> this.canHitTarget(source, (LivingEntity)v))) {
            BlockHitResult cover;
            AABB box = victim.getBoundingBox();
            double x = Mth.clamp((double)this.getX(), (double)box.minX, (double)box.maxX);
            double y = Mth.clamp((double)this.getY(), (double)box.minY, (double)box.maxY);
            double z = Mth.clamp((double)this.getZ(), (double)box.minZ, (double)box.maxZ);
            if (this.position().distanceToSqr(new Vec3(x, y, z)) > (double)(this.width() * this.width()) || (cover = this.level().clip(new ClipContext(this.position(), victim.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this))).getType() != HitResult.Type.MISS) continue;
            victim.hurt(this.damageSources().thrown((Entity)this, source), this.damage);
        }
    }

    private void pulseTick(Entity source) {
        this.entityData.set(AGE, (this.age() + 1));
        Vec3 start = this.position();
        Vec3 end = start.add(this.getDeltaMovement());
        BlockHitResult wall = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
        if (wall.getType() != HitResult.Type.MISS) {
            end = wall.getLocation();
        }
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(2.0), v -> this.canHitTarget(source, (LivingEntity)v))) {
            if (!this.intersects(victim.getBoundingBox(), start, end, this.width())) continue;
            Vec3 push = this.getDeltaMovement().normalize().scale(0.55).add(0.0, 0.08, 0.0);
            victim.push(push.x, push.y, push.z);
            victim.hurtMarked = true;
            this.discard();
            break;
        }
        this.setPos(end);
        if (wall.getType() != HitResult.Type.MISS) {
            this.discard();
        }
    }

    public int age() {
        return (Integer)this.entityData.get(AGE);
    }

    public boolean groundEffect() {
        return this.kind() == 30 || this.kind() == 31;
    }

    public static void strike(MechEntity owner, Vec3 target) {
        ExoProjectileEntity.ground(owner, target, 30);
    }

    public static void wave(MechEntity owner, Vec3 target) {
        ExoProjectileEntity.ground(owner, target, 31);
    }

    private static void ground(MechEntity owner, Vec3 target, int kind) {
        if (owner.level().isClientSide) {
            return;
        }
        Vec3 top = new Vec3(Math.floor(target.x) + 0.5, target.y + 2.0, Math.floor(target.z) + 0.5);
        BlockHitResult hit = owner.level().clip(new ClipContext(top, top.add(0.0, -8.0, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)owner));
        if (hit.getType() == HitResult.Type.MISS) {
            return;
        }
        MechConfig.Skill config = ExoProjectileEntity.skill(owner, kind);
        if (!config.on()) {
            return;
        }
        ExoProjectileEntity e = ExoProjectileEntity.create((Entity)owner, hit.getLocation().add(0.0, 0.035, 0.0), kind, config.damage());
        if (e == null) {
            return;
        }
        e.entityData.set(WIDTH, Float.valueOf(config.range()));
        e.life = e.warningTicks() + e.durationTicks() + 1;
        Vec3 end = e.position().add(0.0, 18.0, 0.0);
        BlockHitResult ceiling = owner.level().clip(new ClipContext(e.position().add(0.0, 0.1, 0.0), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)owner));
        if (ceiling.getType() != HitResult.Type.MISS) {
            end = ceiling.getLocation();
        }
        e.entityData.set(LENGTH, Float.valueOf((float)Math.max(0.1, end.y - e.getY())));
        owner.level().addFreshEntity((Entity)e);
    }

    private void groundTick(Entity source) {
        int age = this.age() + 1;
        this.entityData.set(AGE, age);
        if (age < this.warningTicks()) {
            return;
        }
        if (age == this.warningTicks()) {
            GeometryEffectEntity.spawn(this.level(), this.position(), 1, 18, 0.0f, this.kind() == 30 ? 3.0f : 5.0f, 4);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)GeneratedMod.IMPACT.get(), SoundSource.HOSTILE, 2.0f, 0.65f);
        }
        float radius = this.kind() == 30 ? this.width() : this.waveRadius();
        double height = this.kind() == 30 ? (double)this.length() : 0.55;
        double margin = Math.max(0.5, (double)this.waveHalfWidth());
        AABB area = new AABB(this.getX() - (double)radius - margin, this.getY() - 0.1, this.getZ() - (double)radius - margin, this.getX() + (double)radius + margin, this.getY() + height, this.getZ() + (double)radius + margin);
        for (LivingEntity p : this.level().getEntitiesOfClass(LivingEntity.class, area, living -> this.canHitTarget(source, (LivingEntity)living))) {
            BlockHitResult floor;
            Vec3 endpoint;
            AABB b = p.getBoundingBox();
            boolean touches = this.kind() == 30 ? b.intersects(this.getX() - (double)radius, this.getY() - 0.1, this.getZ() - (double)radius, this.getX() + (double)radius, this.getY() + height, this.getZ() + (double)radius) : SiegeRules.waveIntersects(b.minX - this.getX(), b.minZ - this.getZ(), b.maxX - this.getX(), b.maxZ - this.getZ(), radius, this.waveHalfWidth());
            if (!touches) continue;
            Vec3 vec3 = endpoint = this.kind() == 30 ? new Vec3(p.getX(), this.getY() + 0.12, p.getZ()) : new Vec3(p.getX(), this.getY() + 0.25, p.getZ());
            BlockHitResult cover = this.level().clip(new ClipContext(this.position().add(0.0, 0.12, 0.0), endpoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            if (cover.getType() != HitResult.Type.MISS || this.kind() == 30 && (floor = this.level().clip(new ClipContext(endpoint, p.position().add(0.0, 0.15, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this))).getType() != HitResult.Type.MISS) continue;
            p.hurt(this.damageSources().thrown((Entity)this, source), this.damage);
        }
    }

    private void orient(Vec3 delta) {
        this.setYRot((float)(Math.atan2(-delta.x, delta.z) * 180.0 / Math.PI));
        this.setXRot((float)(-Math.atan2(delta.y, delta.horizontalDistance()) * 180.0 / Math.PI));
    }

    public void tick() {
        boolean blocked;
        Vec3 end;
        MechEntity m;
        Entity source;
        super.tick();
        if (this.level().isClientSide) {
            if (this.beamEffect()) {
                this.oldPathStart = this.pathStart;
                this.oldPathEnd = this.pathEnd;
                this.pathStart = this.targetPathStart;
                this.pathEnd = this.targetPathEnd;
            }
            if (this.kind() < 10 || this.pulse()) {
                System.arraycopy(this.visualTrail, 0, this.visualTrail, 1, this.visualTrail.length - 1);
                this.visualTrail[0] = this.position();
                if (this.lerpSteps > 0) {
                    this.setPos(this.position().lerp(this.lerpTarget, 1.0 / (double)this.lerpSteps));
                    this.setYRot(this.getYRot() + Mth.wrapDegrees((float)(this.targetYaw - this.getYRot())) / (float)this.lerpSteps);
                    this.setXRot(this.getXRot() + (this.targetPitch - this.getXRot()) / (float)this.lerpSteps);
                    --this.lerpSteps;
                } else if (this.extrapolated++ < 2) {
                    this.setPos(this.position().add(this.getDeltaMovement()));
                }
            }
            return;
        }
        if (this.beamEffect() && this.level().getGameTime() - this.beamUpdated > 3L) {
            this.discard();
            return;
        }
        if (--this.life <= 0) {
            if (this.kind() == 3) {
                this.explode();
            }
            this.discard();
            return;
        }
        Entity entity = source = this.owner == null ? null : ((ServerLevel)this.level()).getEntity(this.owner);
        if (source == null || source.isRemoved() || source instanceof MechEntity && !(m = (MechEntity)source).active()) {
            this.discard();
            return;
        }
        if (this.groundEffect()) {
            this.groundTick(source);
            return;
        }
        if (this.wrathHazard()) {
            this.hazardTick(source);
            return;
        }
        if (this.pulse()) {
            this.pulseTick(source);
            return;
        }
        if (this.kind() >= 10) {
            return;
        }
        this.entityData.set(AGE, (this.age() + 1));
        if ((this.kind() == 5 || this.kind() == 6) && this.age() >= this.durationTicks()) {
            this.burst(source);
            this.discard();
            return;
        }
        if (this.kind() == 2 && !this.friendly) {
            Entity link;
            if (!((CompoundTag)this.entityData.get(SETTINGS)).getBoolean("Barrage")) {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
            }
            if ((link = this.linked()) != null && !link.isRemoved() && this.distanceToSqr(link) < (double)(this.effectRange() * this.effectRange()) && this.age() >= this.warningTicks()) {
                end = link.position();
                BlockHitResult wall = this.level().clip(new ClipContext(this.position(), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
                if (wall.getType() != HitResult.Type.MISS) {
                    this.entityData.set(LINK, -1);
                } else {
                    this.hit(this.position(), end, this.waveHalfWidth());
                }
            }
        }
        if (!(this.kind() != 3 && this.kind() != 7 || this.friendly)) {
            LivingEntity living;
            int tracking;
            Entity target = this.targetId == null ? null : ((ServerLevel)this.level()).getEntity(this.targetId);
            int n = tracking = this.kind() == 3 ? Math.min(this.durationTicks(), Math.max(0, this.warningTicks() - 1)) : this.warningTicks();
            if (!this.anchored && this.age() < tracking && target instanceof LivingEntity && this.canHitTarget(source, living = (LivingEntity)target)) {
                Vec3 aim = living.getEyePosition().subtract(this.position()).normalize();
                this.setDeltaMovement(this.getDeltaMovement().scale(0.92).add(aim.scale(0.06)));
                if (this.kind() == 3) {
                    this.setBlastTarget(living.position());
                }
            } else if (this.kind() == 3) {
                Vec3 d = this.blastTarget.add(0.0, 0.2, 0.0).subtract(this.position());
                double speed = Math.max(0.8, d.length() / (double)Math.max(1, this.warningTicks() - this.age()));
                this.setDeltaMovement(this.anchored ? Vec3.ZERO : d.normalize().scale(Math.min(speed, d.length())));
                if (this.age() >= this.warningTicks()) {
                    this.explode();
                    this.discard();
                    return;
                }
            } else if (this.age() < 45) {
                this.setDeltaMovement(this.getDeltaMovement().scale(1.025));
            }
            this.orient(this.getDeltaMovement());
        }
        Vec3 start = this.position();
        end = start.add(this.getDeltaMovement());
        BlockHitResult block = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
        boolean bl = blocked = block.getType() != HitResult.Type.MISS;
        if (blocked) {
            end = block.getLocation();
        }
        if (this.kind() == 3 && !this.friendly) {
            if (blocked) {
                this.anchored = true;
                this.setBlastTarget(end);
                this.setDeltaMovement(Vec3.ZERO);
            }
            this.setPos(end);
            return;
        }
        if (this.kind() == 5 || this.kind() == 6) {
            if (blocked) {
                this.setPos(end.add(0.0, 0.1, 0.0));
                this.setDeltaMovement(Vec3.ZERO);
            } else {
                this.setPos(end);
            }
            return;
        }
        boolean hit = this.hit(start, end, this.width());
        this.setPos(end);
        if (hit || blocked) {
            if (this.kind() == 3) {
                this.explode();
            } else {
                GeometryEffectEntity.spawn(this.level(), end, 1, 8, this.getYRot(), 0.4f, this.tint());
            }
            this.discard();
        }
    }

    private boolean canHitTarget(Entity source, LivingEntity target) {
        Player player;
        if (source == null || source.isRemoved() || target == source || target.isRemoved() || !target.isAlive() || !target.isAttackable() || target.isSpectator()) {
            return false;
        }
        if (target instanceof Player && (player = (Player)target).isCreative()) {
            return false;
        }
        if (source instanceof MechEntity) {
            MechEntity mech = (MechEntity)source;
            return mech.active() && mech.canDamageTarget(target);
        }
        if (source.isAlliedTo((Entity)target) || target.isAlliedTo(source)) {
            return false;
        }
        if (target instanceof OwnableEntity) {
            OwnableEntity owned = (OwnableEntity)target;
            if (source.getUUID().equals(owned.getOwnerUUID())) {
                return false;
            }
        }
        return this.friendly ? !(target instanceof Player) : target instanceof Player;
    }

    private boolean hit(Vec3 start, Vec3 end, float radius) {
        MechEntity ownerMech;
        Entity source;
        Entity entity = source = this.owner == null ? null : ((ServerLevel)this.level()).getEntity(this.owner);
        if (source == null) {
            return false;
        }
        boolean hit = false;
        AABB area = new AABB(start, end).inflate((double)(radius + 1.0f));
        if (this.friendly || source instanceof MechEntity && (ownerMech = (MechEntity)source).hasCustomTargets()) {
            HashSet<UUID> struck = new HashSet<UUID>();
            for (Entity candidate : this.level().getEntities((Entity)this, area, e -> e instanceof MechPart || e instanceof MechEntity)) {
                MechEntity mech;
                MechEntity mechEntity;
                if (candidate instanceof MechPart) {
                    MechPart part = (MechPart)candidate;
                    mechEntity = (MechEntity)part.getParent();
                } else {
                    mechEntity = (MechEntity)candidate;
                }
                if (!(mech = mechEntity).active() || struck.contains(mech.getUUID()) || !this.canHitTarget(source, mech) || !this.intersects(candidate.getBoundingBox(), start, end, radius)) continue;
                struck.add(mech.getUUID());
                hit |= candidate.hurt(this.damageSources().thrown((Entity)this, source), this.damage);
            }
        }
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area, l -> !(l instanceof MechEntity) && this.canHitTarget(source, (LivingEntity)l))) {
            if (!this.intersects(living.getBoundingBox(), start, end, radius)) continue;
            hit |= living.hurt(this.damageSources().thrown((Entity)this, source), this.damage);
        }
        return hit;
    }

    private boolean intersects(AABB box, Vec3 start, Vec3 end, float radius) {
        if (this.energyBlast()) {
            if (!ThanatosBeamRules.intersects(box, start, end, radius)) {
                return false;
            }
            BlockHitResult cover = this.level().clip(new ClipContext(start, box.getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            return cover.getType() == HitResult.Type.MISS;
        }
        if (!this.deathray()) {
            AABB b = box.inflate((double)radius);
            return b.contains(start) || b.clip(start, end).isPresent();
        }
        Vec3 delta = end.subtract(start);
        float length = (float)delta.length();
        for (int i = 0; i < 32; ++i) {
            float from = (float)i / 32.0f;
            float to = (float)(i + 1) / 32.0f;
            float r = radius * StormCombatRules.annihilationEnvelope(length * (from + to) * 0.5f, radius);
            AABB b = box.inflate((double)r);
            Vec3 a = start.add(delta.scale((double)from));
            Vec3 z = start.add(delta.scale((double)to));
            if (!b.contains(a) && !b.clip(a, z).isPresent()) continue;
            return true;
        }
        return false;
    }

    private void explode() {
        MechEntity mech;
        MechEntity m;
        GeometryEffectEntity.spawn(this.level(), this.position(), 5, 44, 0.0f, this.effectRange(), 1);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)GeneratedMod.IMPACT.get(), SoundSource.HOSTILE, 2.5f, 0.55f);
        if (this.owner == null) {
            return;
        }
        Entity source = ((ServerLevel)this.level()).getEntity(this.owner);
        if (source == null || source.isRemoved() || source instanceof MechEntity && !(m = (MechEntity)source).active()) {
            return;
        }
        if (!this.friendly && source instanceof MechEntity && (mech = (MechEntity)source).active()) {
            StormNetwork.attack(this, 3);
        }
        float radius = this.effectRange();
        for (LivingEntity p : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)radius), living -> this.canHitTarget(source, (LivingEntity)living))) {
            BlockHitResult cover;
            if (this.friendly || p.distanceToSqr((Entity)this) > (double)(radius * radius) || (cover = this.level().clip(new ClipContext(this.position().add(0.0, 0.15, 0.0), p.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this))).getType() != HitResult.Type.MISS) continue;
            p.hurt(this.damageSources().thrown((Entity)this, source), this.damage);
        }
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return FarViewRules.inRange(d);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

