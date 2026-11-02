package com.groid.cinematics.added.mechmonstrosity.fx;

import com.groid.cinematics.added.mechmonstrosity.combat.MechFx;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * GROID: the Mech Monstrosity's death laser. A real entity: it sits at the boss's eye, points where the attack aims it ({@link #aim}), is charged, fired and faded
 * ({@link #fire}, {@link #fade}), stops at the first solid block, and burns everything inside its radius. The client draws it (client/fx/MechBeamRenderer): a wide
 * scrolling blue beam with a white core, a flare at the cannon, an impact glow on the ground and crackling bolts round it.
 */
public class MechBeamEntity extends Entity {
    public static final int CHARGING = 0, FIRING = 1, FADING = 2;
    public static final double RADIUS = 2.1, RANGE = 72;
    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(MechBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH = SynchedEntityData.defineId(MechBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LEN = SynchedEntityData.defineId(MechBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MechBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(MechBeamEntity.class, EntityDataSerializers.INT);
    public float yawO, pitchO, lenO;
    private int phaseTick;
    public float damage = 7.0f;

    public MechBeamEntity(EntityType<? extends MechBeamEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public static MechBeamEntity spawn(ServerLevel level, MechMonstrosityEntity owner, float yaw, float pitch) {
        MechBeamEntity b = new MechBeamEntity(MechmonstrosityModEntities.MECH_BEAM.get(), level);
        b.entityData.set(OWNER, owner.getId());
        b.entityData.set(YAW, yaw);
        b.entityData.set(PITCH, pitch);
        b.yawO = yaw;
        b.pitchO = pitch;
        b.setPos(MechFx.eye(owner));
        level.addFreshEntity(b);
        return b;
    }

    protected void defineSynchedData() {
        this.entityData.define(YAW, 0.0f);
        this.entityData.define(PITCH, 0.0f);
        this.entityData.define(LEN, 0.0f);
        this.entityData.define(PHASE, CHARGING);
        this.entityData.define(OWNER, -1);
    }

    public float yaw() { return this.entityData.get(YAW); }
    public float pitch() { return this.entityData.get(PITCH); }
    public float length() { return this.entityData.get(LEN); }
    public int phase() { return this.entityData.get(PHASE); }
    public int phaseTicks() { return this.phaseTick; }

    public void aim(float yawDeg, float pitchDeg) {
        this.entityData.set(YAW, yawDeg);
        this.entityData.set(PITCH, pitchDeg);
    }

    public void fire() { setPhase(FIRING); }

    public void fade() { setPhase(FADING); }

    private void setPhase(int p) {
        this.entityData.set(PHASE, p);
        this.phaseTick = 0;
    }

    /** The unit vector the beam points along (yaw: Minecraft's, 0 = +z; pitch: positive looks down). */
    public static Vec3 direction(float yawDeg, float pitchDeg) {
        double y = Math.toRadians(yawDeg), p = Math.toRadians(pitchDeg);
        return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
    }

    public Vec3 direction() { return direction(yaw(), pitch()); }

    public Vec3 end(float len) { return position().add(direction().scale(len)); }

    public void tick() {
        this.yawO = yaw();
        this.pitchO = pitch();
        this.lenO = length();
        super.tick();
        this.phaseTick++;
        if (this.level().isClientSide) return;
        Entity own = this.level().getEntity(this.entityData.get(OWNER));
        if (!(own instanceof MechMonstrosityEntity boss) || !boss.isAlive() || phase() == FADING && phaseTick > 8 || tickCount > 400) {
            this.discard();
            return;
        }
        this.setPos(MechFx.eye(boss));
        ServerLevel level = (ServerLevel) this.level();
        Vec3 d = direction();
        Vec3 end = MechFx.rayEnd(level, this, position(), position().add(d.scale(RANGE)));
        this.entityData.set(LEN, (float) position().distanceTo(end));
        if (phase() != FIRING) return;
        if (tickCount % 2 == 0)
            for (LivingEntity v : MechFx.along(level, boss, position().add(d.scale(2)), end, RADIUS)) {
                MechFx.hurt(boss, v, damage);
                v.setSecondsOnFire(3);
                v.setDeltaMovement(v.getDeltaMovement().add(0, 0.12, 0));
                v.hurtMarked = true;
            }
        if (tickCount % 2 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y + 0.3, end.z, 8, 1.6, 0.4, 1.6, 0.35);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, end.x, end.y + 0.4, end.z, 2, 1.2, 0.3, 1.2, 0.03);
        }
    }

    public AABB getBoundingBoxForCulling() {
        return new AABB(position(), position().add(direction().scale(Math.max(length(), 4)))).inflate(6);
    }

    public boolean shouldRenderAtSqrDistance(double d) { return true; }

    public boolean isPickable() { return false; }

    protected void readAdditionalSaveData(CompoundTag tag) {}

    protected void addAdditionalSaveData(CompoundTag tag) {}

    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
