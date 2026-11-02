package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.network.ragdoll.RagdollImpulsePayload;
import com.groid.cinematics.added.asterion.physics.ChainGrip;
import com.groid.cinematics.added.asterion.physics.ModelCollider;
import com.groid.cinematics.added.asterion.physics.SegmentedChain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import com.groid.cinematics.added.asterion.AsterionConfig;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.game.WeaponScars;
import com.groid.cinematics.added.asterion.network.DazePayload;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollServerNetworking;
import com.groid.cinematics.added.asterion.physics.SwordAttackMotion;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class MinotaurAxeEntity
extends Entity {
    public static final double GRIP_Y = 2.8125;
    private static final double MODEL_MIN_Y = -6.0 * Math.sqrt(2.0);
    public static final double CENTER_Y = (99.0 + MODEL_MIN_Y) / 32.0;
    private static final double SWORD_MIN_Y = -13.0 - 6.0 * Math.sqrt(2.0);
    public static final double SWORD_CENTER_Y = (78.0 + SWORD_MIN_Y) / 32.0 + 0.375;
    private static final EntityDataAccessor<Boolean> SWORD = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Quaternionf> ROTATION = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> THROWER = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final Vec3[] WORLD_AXES = new Vec3[]{new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 1.0, 0.0), new Vec3(0.0, 0.0, 1.0)};
    private final Quaternionf rotation = new Quaternionf();
    private final Quaternionf previousRotation = new Quaternionf();
    private final Quaternionf colliderRotation = new Quaternionf();
    private Vec3 colliderPosition;
    private boolean colliderSword;
    private float colliderScale;
    private List<ModelCollider.Box> localColliders;
    private List<ModelCollider.Box> worldColliders;
    private AABB localColliderBounds;
    private AABB worldColliderBounds;
    private Vec3 spin = Vec3.ZERO;
    private int quietTicks;
    private int impactCooldown;
    private boolean sleeping;
    private boolean harmless;
    private boolean freeFlight;
    private boolean embedded;
    private static final EntityDataAccessor<Integer> IMPALED = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private int impaleTicks;
    private Vec3 embeddedSupport = Vec3.ZERO;
    private Vec3 sweepTarget;
    private Quaternionf sweepRotation;
    private final ArrayDeque<Vec3[]> trail = new ArrayDeque();
    private static final EntityDataAccessor<Integer> CHAIN_SIDE = SynchedEntityData.defineId(MinotaurAxeEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private UUID ownerUUID;
    private boolean returning;
    private int returnTicks;
    private SegmentedChain chain;
    private final Set<UUID> hitPlayers = new HashSet<UUID>();

    private void releaseImpale() {
        this.entityData.set(IMPALED, -1);
        this.impaleTicks = 0;
    }

    public Vec3[][] trailPoints(float partial) {
        ArrayList<Vec3[]> result = new ArrayList<Vec3[]>(this.trail);
        if (!result.isEmpty()) {
            Vec3[] latest = result.get(result.size() - 1);
            Vec3[] previous = result.size() > 1 ? result.get(result.size() - 2) : latest;
            result.set(result.size() - 1, new Vec3[]{previous[0].lerp(latest[0], (double)partial), previous[1].lerp(latest[1], (double)partial)});
        }
        return (Vec3[][])result.toArray(x$0 -> new Vec3[x$0][]);
    }

    private void tickWeaponEffects() {
        Vec3 tip;
        Vec3 root;
        Vec3[] axes = this.axes();
        double speed = this.position().distanceTo(new Vec3(this.xo, this.yo, this.zo));
        if (speed < 0.025 || this.tickCount < 2) {
            this.trail.clear();
            return;
        }
        if (this.isSword()) {
            root = this.position().add(axes[1].scale((1.5625 - this.modelCenterY()) * (double)this.modelScale()));
            tip = this.position().add(axes[1].scale((5.25 - this.modelCenterY()) * (double)this.modelScale()));
        } else {
            Vec3 head = this.position().add(axes[1].scale((5.0 - this.modelCenterY()) * (double)this.modelScale()));
            root = head.add(axes[0].scale(-1.6 * (double)this.modelScale()));
            tip = head.add(axes[0].scale(1.6 * (double)this.modelScale()));
        }
        if (!this.trail.isEmpty() && this.trail.getLast()[1].distanceToSqr(tip) > 144.0) {
            this.trail.clear();
        }
        this.trail.addLast(new Vec3[]{root, tip});
        while (this.trail.size() > 9) {
            this.trail.removeFirst();
        }
        if (speed > 0.15 && this.tickCount % 2 == 0) {
            this.level().addParticle((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 0.0, 0.015, 0.0);
            this.level().addParticle((ParticleOptions)(this.isSword() ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.CRIT), root.x, root.y, root.z, 0.0, 0.01, 0.0);
        }
    }

    public int chainSide() {
        return (Integer)this.entityData.get(CHAIN_SIDE);
    }

    public void tether(MinotaurEntity owner, int side, boolean sword) {
        this.setThrower(owner);
        this.ownerUUID = owner.getUUID();
        this.entityData.set(CHAIN_SIDE, (sword ? side : 0));
        this.entityData.set(SWORD, sword);
        if (!sword) {
            this.ownerUUID = null;
            this.returning = false;
        }
    }

    public void recall() {
        if (!this.isSword() || this.chainSide() == 0) {
            return;
        }
        if (!this.returning) {
            this.returnTicks = 0;
        }
        this.returning = true;
        this.sleeping = false;
        this.embedded = false;
        this.sweepTarget = null;
        this.sweepRotation = null;
    }

    public void sweepToward(Vec3 target) {
        if (!this.isSword() || this.chainSide() == 0 || this.returning) {
            return;
        }
        this.sweepTarget = target;
        this.sleeping = false;
        this.embedded = false;
        this.harmless = false;
    }

    public void sweepToward(Vec3 target, Quaternionf orientation) {
        this.sweepToward(target);
        this.sweepRotation = orientation;
    }

    public boolean embedded() {
        return this.embedded;
    }

    public Vec3 chainAnchor() {
        Entity owner = this.level().getEntity(this.throwerId());
        if (!(owner instanceof MinotaurEntity)) {
            return this.position();
        }
        MinotaurEntity boss = (MinotaurEntity)owner;
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)boss.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        return boss.position().add(right.scale((double)boss.getBbWidth() * 0.65 * (double)this.chainSide())).add(forward.scale(0.7)).add(0.0, (double)boss.getBbHeight() * 0.72, 0.0);
    }

    public Vec3[] chainPoints(float partial) {
        return this.chain == null ? null : this.chain.rendered(partial);
    }

    public boolean climbableNear(Vec3 body) {
        return this.chainSide() != 0 && this.chain != null && this.chain.near(body, 0.75);
    }

    public Vec3 chainGripPoint(Vec3 body) {
        return this.chainSide() != 0 && this.chain != null ? this.chain.closestPoint(body) : null;
    }

    public boolean isPickable() {
        return this.chainSide() != 0;
    }

    public InteractionResult interactAt(Player player, Vec3 hit, InteractionHand hand) {
        return ChainGrip.grab(player, this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private void tickChain() {
        if (this.chainSide() == 0 || !(this.level().getEntity(this.throwerId()) instanceof MinotaurEntity)) {
            return;
        }
        Vec3 start = this.chainAnchor();
        Vector3f pommel = this.rotation.transform(new Vector3f(0.0f, (float)(-this.half().y * 0.9), 0.0f));
        Vec3 end = this.position().add((double)pommel.x, (double)pommel.y, (double)pommel.z);
        double length = Math.max(start.distanceTo(end) + 0.6, 2.0);
        if (this.chain == null) {
            this.chain = new SegmentedChain(start, end, 64, length);
        }
        this.chain.payout(length);
        this.chain.step(start, end, true, (from, to) -> {
            BlockPos fromBlock = BlockPos.containing((Position)from);
            if (fromBlock.equals((Object)BlockPos.containing((Position)to)) && this.level().getBlockState(fromBlock).isAir()) {
                return to;
            }
            BlockHitResult hit = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation().add(Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal()).scale(0.025));
        }, this.level().getEntitiesOfClass(Player.class, new AABB(start, end).inflate(1.0), p -> !p.isSpectator() && !ChainGrip.holds(p, this)).stream().map(p -> p.position().add(0.0, 0.9, 0.0)).toList());
    }

    public MinotaurAxeEntity(EntityType<? extends MinotaurAxeEntity> type, Level level) {
        super(type, level);
    }

    protected void defineSynchedData() {
        SynchedEntityData data = this.entityData;
        data.define(ROTATION, new Quaternionf());
        data.define(SCALE, Float.valueOf(0.47f * AsterionConfig.INSTANCE.minotaurScale));
        data.define(THROWER, -1);
        data.define(SWORD, false);
        data.define(CHAIN_SIDE, 0);
        data.define(IMPALED, -1);
    }

    public float modelScale() {
        return ((Float)this.entityData.get(SCALE)).floatValue();
    }

    public boolean isSword() {
        return (Boolean)this.entityData.get(SWORD);
    }

    public double modelCenterY() {
        return this.isSword() ? SWORD_CENTER_Y : CENTER_Y;
    }

    public void disarm() {
        this.harmless = true;
    }

    public void drop(Vec3 origin, Vec3 velocity, float yaw, boolean sword, int side) {
        this.entityData.set(SWORD, sword);
        this.launch(origin, velocity, yaw);
        this.harmless = true;
        this.rotation.rotateZ((float)Math.toRadians(sword ? (double)(side * 18) : 45.0));
        if (!sword) {
            this.rotation.rotateY(1.5707964f);
        }
        this.previousRotation.set((Quaternionfc)this.rotation);
        this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
        this.spin = new Vec3(0.06 * (double)side, 0.025, 0.09 * (double)side);
        this.setPos(origin);
    }

    public Quaternionf renderRotation(float partial) {
        return new Quaternionf((Quaternionfc)this.previousRotation).slerp((Quaternionfc)this.rotation, partial);
    }

    public boolean sleeping() {
        return this.sleeping;
    }

    public int throwerId() {
        return (Integer)this.entityData.get(THROWER);
    }

    public void setThrower(MinotaurEntity boss) {
        this.entityData.set(THROWER, boss.getId());
    }

    public boolean hurt(DamageSource source, float damage) {
        return false;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    public void launch(Vec3 origin, Vec3 velocity, float yaw) {
        this.releaseImpale();
        this.freeFlight = true;
        this.embedded = false;
        this.sweepTarget = null;
        this.sweepRotation = null;
        this.setPos(origin);
        this.hitPlayers.clear();
        this.setDeltaMovement(velocity);
        this.rotation.rotationY((float)Math.toRadians(-yaw));
        this.previousRotation.set((Quaternionfc)this.rotation);
        Vector3f axis = this.rotation.transform(new Vector3f(0.0f, 0.0f, 0.56f));
        this.spin = new Vec3((double)axis.x, 0.025, (double)axis.z);
        this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
        this.sleeping = false;
    }

    public void launchAimed(Vec3 origin, Vec3 target, float yaw, double flightTicks) {
        double drag = -Math.log(0.996);
        double travel = (1.0 - Math.exp(-drag * flightTicks)) / drag;
        Vec3 velocity = target.subtract(origin).add(0.0, 0.075 * (flightTicks - travel) / drag, 0.0).scale(1.0 / travel);
        this.launch(origin, velocity, yaw);
        Vec3 direction = target.subtract(origin);
        if (this.isSword()) {
            this.rotation.set((Quaternionfc)SwordAttackMotion.flightRotation(velocity));
            this.previousRotation.set((Quaternionfc)this.rotation);
            this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
            this.spin = Vec3.ZERO;
            return;
        }
        this.rotation.rotationY((float)(Math.atan2(direction.x, direction.z) - 1.5707963267948966));
        this.previousRotation.set((Quaternionfc)this.rotation);
        this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
        double spinTravel = (1.0 - Math.pow(0.994, flightTicks)) / -Math.log(0.994);
        int turns = Math.max(0, (int)Math.round((0.56 * spinTravel - Math.PI) / (Math.PI * 2)));
        float angularSpeed = (float)((Math.PI + (double)turns * Math.PI * 2.0) / spinTravel);
        Vector3f axis = this.rotation.transform(new Vector3f(0.0f, 0.0f, angularSpeed));
        this.spin = new Vec3((double)axis.x, 0.0, (double)axis.z);
    }

    public void tick() {
        Entity target;
        ServerLevel server;
        Level level;
        super.tick();
        this.previousRotation.set((Quaternionfc)this.rotation);
        if (this.level().isClientSide()) {
            this.rotation.set((Quaternionfc)this.entityData.get(ROTATION));
            this.tickChain();
            this.tickWeaponEffects();
            return;
        }
        if ((Integer)this.entityData.get(IMPALED) >= 0 && (level = this.level()) instanceof ServerLevel) {
            MinotaurEntity boss;
            ServerPlayer victim;
            server = (ServerLevel)level;
            target = server.getEntity(((Integer)this.entityData.get(IMPALED)).intValue());
            Entity owner = server.getEntity(this.throwerId());
            if (!(target instanceof ServerPlayer) || !(victim = (ServerPlayer)target).isAlive() || victim.isSpectator() || victim.isCreative() || !(owner instanceof MinotaurEntity) || (boss = (MinotaurEntity)owner).isDefeatedBoss() || ++this.impaleTicks > 100) {
                this.releaseImpale();
            } else {
                Vec3 torso = victim.position().add(0.0, (double)victim.getBbHeight() * 0.55, 0.0);
                if (this.returning) {
                    Vec3 toward = this.chainAnchor().subtract(torso);
                    if (toward.lengthSqr() < 16.0) {
                        this.releaseImpale();
                    } else {
                        Vec3 pull = toward.normalize().scale(Math.min(0.85, toward.length() * 0.09));
                        victim.setDeltaMovement(victim.getDeltaMovement().lerp(pull, 0.35));
                        victim.hurtMarked = true;
                        victim.resetFallDistance();
                        RagdollServerNetworking.suppressThrowFallDamage(victim, 40);
                    }
                }
                if ((Integer)this.entityData.get(IMPALED) >= 0) {
                    this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
                    this.setPos(torso);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.spin = Vec3.ZERO;
                    this.tickChain();
                    return;
                }
            }
        }
        if (this.ownerUUID != null && this.level() instanceof ServerLevel) {
            MinotaurEntity boss;
            server = (ServerLevel)this.level();
            Entity owner = server.getEntity(this.ownerUUID);
            if (owner instanceof MinotaurEntity && !(boss = (MinotaurEntity)owner).isDefeatedBoss()) {
                Vec3 offset;
                if (this.throwerId() != boss.getId()) {
                    this.setThrower(boss);
                }
                if ((offset = this.chainAnchor().subtract(this.position())).lengthSqr() > 1024.0 || this.tickCount > 240) {
                    this.recall();
                }
                if (this.returning) {
                    this.harmless = true;
                    this.sleeping = false;
                    if (offset.lengthSqr() < 1.2 || ++this.returnTicks > 160) {
                        boss.catchChainedWeapon(this);
                        this.discard();
                        return;
                    }
                    Vec3 desired = offset.normalize().scale(Math.min(2.5, offset.length() * 0.4));
                    this.setDeltaMovement(this.getDeltaMovement().lerp(desired, 0.48).add(0.0, 0.075, 0.0));
                    this.spin = this.spin.scale(0.8);
                    if (offset.lengthSqr() < 36.0) {
                        this.rotation.slerp((Quaternionfc)new Quaternionf().rotationY(-boss.yBodyRot * (float)Math.PI / 180.0f), 0.16f).normalize();
                    }
                } else if (this.sweepTarget != null) {
                    Vec3 toward = this.sweepTarget.subtract(this.position());
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(toward.scale(0.18)).add(0.0, 0.075, 0.0));
                    this.spin = Vec3.ZERO;
                    if (this.sweepRotation != null) {
                        this.rotation.slerp((Quaternionfc)this.sweepRotation, 0.25f).normalize();
                    }
                } else if (offset.lengthSqr() > 784.0) {
                    Vec3 inward = offset.normalize();
                    Vec3 velocity = this.getDeltaMovement();
                    this.setDeltaMovement(velocity.add(inward.scale(Math.max(0.0, -velocity.dot(inward)) + 0.12)));
                }
            } else if (owner != null || this.tickCount >= 100) {
                this.ownerUUID = null;
                this.entityData.set(CHAIN_SIDE, 0);
                this.harmless = true;
            }
        }
        if (this.impactCooldown > 0) {
            --this.impactCooldown;
        }
        if (this.embedded) {
            if (this.level().getBlockState(BlockPos.containing((Position)this.embeddedSupport)).getCollisionShape((BlockGetter)this.level(), BlockPos.containing((Position)this.embeddedSupport)).isEmpty()) {
                this.embedded = false;
                this.sleeping = false;
            } else {
                this.setDeltaMovement(Vec3.ZERO);
                this.spin = Vec3.ZERO;
                this.tickChain();
                return;
            }
        }
        if (this.sleeping && this.getDeltaMovement().lengthSqr() < 1.0E-8 && this.contact(this.position().add(0.0, -0.04, 0.0)) != null) {
            this.tickChain();
            return;
        }
        this.sleeping = false;
        Vec3 velocity = this.getDeltaMovement();
        if (this.isSword() && this.freeFlight && this.sweepTarget == null && !this.returning && velocity.lengthSqr() > 0.01) {
            this.rotation.slerp((Quaternionfc)SwordAttackMotion.flightRotation(velocity), 0.28f).normalize();
        }
        if (velocity.lengthSqr() > 9.0) {
            velocity = velocity.normalize().scale(3.0);
        }
        if (this.spin.lengthSqr() > 1.0) {
            this.spin = this.spin.normalize();
        }
        int steps = Math.max(4, Math.min(24, (int)Math.ceil((velocity.length() + this.spin.length() * this.half().length()) / 0.12)));
        double dt = 1.0 / (double)steps;
        double strongest = 0.0;
        boolean supported = false;
        Vec3 center = this.position();
        ServerLevel server2 = (ServerLevel)this.level();
        List victims = !this.harmless && velocity.lengthSqr() > 0.1 ? server2.getEntitiesOfClass(ServerPlayer.class, this.bounds(center).inflate(velocity.length() + this.half().length()), p -> p.isAlive() && !p.isCreative() && !p.isSpectator()) : List.of();
        block0: for (int step = 0; step < steps; ++step) {
            Contact contact;
            velocity = velocity.add(0.0, -0.075 * dt, 0.0).scale(Math.pow(0.996, dt));
            this.spin = this.spin.scale(Math.pow(0.994, dt));
            center = center.add(velocity.scale(dt));
            this.rotation.premul((Quaternionfc)new Quaternionf().rotationXYZ((float)(this.spin.x * dt), (float)(this.spin.y * dt), (float)(this.spin.z * dt))).normalize();
            this.hitPlayers(server2, victims, center, velocity);
            if ((Integer)this.entityData.get(IMPALED) >= 0) {
                velocity = Vec3.ZERO;
                this.spin = Vec3.ZERO;
                break;
            }
            for (int iteration = 0; iteration < 6 && (contact = this.contact(center)) != null; ++iteration) {
                this.freeFlight = false;
                Vec3 normal = contact.normal;
                center = center.add(normal.scale(contact.depth + 6.0E-4));
                Vec3 lever = contact.point.subtract(center);
                double speed = velocity.add(this.spin.cross(lever)).dot(normal);
                if (!this.isSword() && contact.blade && !this.returning && (speed < -0.22 || this.quietTicks > 4) && this.axes()[1].dot(normal) < -0.3) {
                    center = center.subtract(normal.scale(MathCompat.clamp(-speed * 0.12, 0.12, 0.32)));
                    this.embeddedSupport = contact.point.subtract(normal.scale(0.08));
                    if (normal.y > 0.7 && server2.getFluidState(BlockPos.containing((Position)this.embeddedSupport)).isEmpty()) {
                        Vec3 cut = new Vec3(velocity.x, 0.0, velocity.z);
                        if (cut.lengthSqr() < 0.001) {
                            cut = new Vec3(this.axes()[0].x, 0.0, this.axes()[0].z);
                        }
                        cut = cut.normalize().scale(0.8);
                        WeaponScars.line(server2, contact.point.subtract(cut), contact.point.add(cut));
                    }
                    this.embedded = true;
                    this.sleeping = true;
                    velocity = Vec3.ZERO;
                    this.spin = Vec3.ZERO;
                    strongest = Math.max(strongest, -speed);
                    break block0;
                }
                supported |= normal.y > 0.55;
                strongest = Math.max(strongest, -speed);
                if (speed >= 0.0) continue;
                double impulse = -(1.0 + (speed < -0.2 ? 0.14 : 0.0)) * speed / this.effectiveMass(lever, normal);
                Vec3 force = normal.scale(impulse);
                velocity = velocity.add(force);
                this.spin = this.spin.add(this.inverseInertia(lever.cross(force)));
                Vec3 contactVelocity = velocity.add(this.spin.cross(lever));
                Vec3 tangent = contactVelocity.subtract(normal.scale(contactVelocity.dot(normal)));
                double sliding = tangent.length();
                if (!(sliding > 1.0E-6)) continue;
                tangent = tangent.scale(1.0 / sliding);
                Vec3 friction = tangent.scale(-Math.min(0.62 * impulse, sliding / this.effectiveMass(lever, tangent)));
                velocity = velocity.add(friction);
                this.spin = this.spin.add(this.inverseInertia(lever.cross(friction)));
            }
        }
        if (supported) {
            this.spin = this.spin.scale(0.92);
            if (!this.isSword() && !this.embedded && velocity.lengthSqr() < 0.05) {
                Vec3 bladeAxis = this.axes()[1];
                this.spin = this.spin.add(bladeAxis.cross(new Vec3(0.0, -1.0, 0.0)).scale(0.035));
                if (bladeAxis.y > 0.98) {
                    this.spin = this.spin.add(this.axes()[2].scale(0.025));
                }
            }
        }
        boolean slow = velocity.horizontalDistanceSqr() < 0.0025 && Math.abs(velocity.y) < 0.09 && this.spin.lengthSqr() < 0.004;
        int n = this.quietTicks = slow && (supported || this.contact(center.add(0.0, -0.04, 0.0)) != null) ? this.quietTicks + 1 : 0;
        if (this.quietTicks > 12 && (this.isSword() || this.embedded)) {
            this.sleeping = true;
            velocity = Vec3.ZERO;
            this.spin = Vec3.ZERO;
        }
        this.setPos(center);
        this.setDeltaMovement(velocity);
        this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
        this.tickChain();
        if (strongest > 0.3 && this.impactCooldown == 0) {
            this.impactCooldown = 8;
            server2.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2f, 0.65f);
            server2.sendParticles((ParticleOptions)ParticleTypes.POOF, this.getX(), this.getY() - this.bounds(center).getYsize() * 0.4, this.getZ(), 10, 0.4, 0.12, 0.4, 0.025);
        }
    }

    private void hitPlayers(ServerLevel server, List<ServerPlayer> victims, Vec3 center, Vec3 velocity) {
        if (velocity.lengthSqr() < 0.1) {
            return;
        }
        List<ModelCollider.Box> cubes = this.modelBoxes(center);
        for (ServerPlayer victim : victims) {
            MinotaurEntity boss;
            boolean canImpale;
            DamageSource damageSource;
            Vec3 closest;
            if (this.hitPlayers.contains(victim.getUUID())) continue;
            boolean edge = false;
            boolean touched = false;
            for (ModelCollider.Box cube : cubes) {
                if (ModelCollider.contact(cube, victim.getBoundingBox()) == null) continue;
                touched = true;
                edge |= cube.blade();
            }
            if (!touched || server.clip(new ClipContext(center, closest = victim.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this)).getType() != HitResult.Type.MISS) continue;
            Entity owner = server.getEntity(this.throwerId());
            if (owner instanceof LivingEntity) {
                LivingEntity living = (LivingEntity)owner;
                damageSource = this.damageSources().mobProjectile((Entity)this, living);
            } else {
                damageSource = this.damageSources().generic();
            }
            DamageSource damage = damageSource;
            Vec3 torsoDelta = closest.subtract(center);
            Vec3 bladeAxis = this.axes()[1];
            boolean central = edge && torsoDelta.subtract(bladeAxis.scale(torsoDelta.dot(bladeAxis))).lengthSqr() < 0.09;
            boolean bl = canImpale = this.isSword() && central && !this.returning && this.sweepTarget == null && owner instanceof MinotaurEntity && (boss = (MinotaurEntity)owner).behaviorPhase() == MinotaurEntity.BehaviorPhase.BOSS;
            if (!victim.hurt(damage, canImpale ? 12.0f : (edge ? 20.0f : 10.0f))) continue;
            this.hitPlayers.add(victim.getUUID());
            if (canImpale && victim.isAlive()) {
                this.entityData.set(IMPALED, victim.getId());
                this.impaleTicks = 0;
                this.spin = Vec3.ZERO;
                this.harmless = true;
            }
            Vec3 impulse = velocity.normalize().scale(canImpale ? 0.45 : (edge ? 2.8 : 1.35)).add(0.0, edge ? 0.72 : 0.42, 0.0);
            victim.setDeltaMovement(impulse);
            victim.hurtMarked = true;
            victim.resetFallDistance();
            if (!canImpale) {
                RagdollServerNetworking.markRagdolled(victim, 86);
            }
            RagdollServerNetworking.suppressThrowFallDamage(victim, 100);
            if (!canImpale && ServerPlayNetworking.canSend(victim, RagdollImpulsePayload.TYPE)) {
                ServerPlayNetworking.send(victim, new RagdollImpulsePayload(owner == null ? center : owner.position(), impulse, edge ? 1.75f : 1.35f));
            }
            if (ServerPlayNetworking.canSend(victim, DazePayload.TYPE)) {
                ServerPlayNetworking.send(victim, new DazePayload(edge ? 82 : 68, edge ? 5 : 4));
            }
            server.playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.4f, 0.7f);
            server.sendParticles((ParticleOptions)ParticleTypes.CRIT, closest.x, closest.y, closest.z, 12, 0.3, 0.4, 0.3, 0.08);
        }
    }

    private Vec3 half() {
        return (this.isSword() ? new Vec3(0.15625, (78.0 - SWORD_MIN_Y) / 32.0, 0.8875) : new Vec3(2.0, (99.0 - MODEL_MIN_Y) / 32.0, 0.171875)).scale((double)this.modelScale());
    }

    private Vec3[] axes() {
        Vec3[] result = new Vec3[3];
        for (int i = 0; i < 3; ++i) {
            Vec3 v = WORLD_AXES[i];
            Vector3f axis = this.rotation.transform(new Vector3f((float)v.x, (float)v.y, (float)v.z));
            result[i] = new Vec3((double)axis.x, (double)axis.y, (double)axis.z);
        }
        return result;
    }

    private AABB bounds(Vec3 center) {
        this.modelBoxes(center);
        return this.worldColliderBounds;
    }

    private List<ModelCollider.Box> modelBoxes(Vec3 center) {
        boolean changed;
        boolean bl = changed = this.localColliders == null || this.colliderSword != this.isSword() || this.colliderScale != this.modelScale() || !this.colliderRotation.equals(this.rotation);
        if (changed) {
            this.localColliders = ModelCollider.load(this.isSword() ? "sword" : "axe").world(Vec3.ZERO, this.rotation, this.modelScale(), new Vec3(0.0, this.modelCenterY() - (this.isSword() ? 0.375 : 0.0), 0.0), this.isSword() ? 0.0 : -1.5707963267948966);
            this.localColliderBounds = ModelCollider.bounds(this.localColliders);
            this.colliderRotation.set((Quaternionfc)this.rotation);
            this.colliderSword = this.isSword();
            this.colliderScale = this.modelScale();
        }
        if (!changed && center.equals(this.colliderPosition)) {
            return this.worldColliders;
        }
        this.worldColliders = new ArrayList<ModelCollider.Box>(this.localColliders.size());
        for (ModelCollider.Box box : this.localColliders) {
            this.worldColliders.add(new ModelCollider.Box(box.center().add(center), box.half(), box.axes(), box.blade()));
        }
        this.colliderPosition = center;
        this.worldColliderBounds = this.localColliderBounds.move(center);
        return this.worldColliders;
    }

    protected AABB makeBoundingBox() {
        return this.rotation == null ? super.makeBoundingBox() : this.bounds(this.position());
    }

    private Contact contact(Vec3 center) {
        Contact deepest = null;
        List<ModelCollider.Box> cubes = this.modelBoxes(center);
        for (VoxelShape shape : this.level().getBlockCollisions((Entity)this, this.worldColliderBounds.deflate(3.5E-4))) {
            for (AABB box : shape.toAabbs()) {
                for (ModelCollider.Box cube : cubes) {
                    ModelCollider.Contact hit = ModelCollider.contact(cube, box);
                    if (hit == null || deepest != null && !(hit.depth() > deepest.depth)) continue;
                    deepest = new Contact(hit.normal(), hit.depth(), hit.point(), hit.blade());
                }
            }
        }
        return deepest;
    }

    private Vec3 inverseInertia(Vec3 torque) {
        Vector3f local = new Quaternionf((Quaternionfc)this.rotation).conjugate().transform(new Vector3f((float)torque.x, (float)torque.y, (float)torque.z));
        Vec3 h = this.half();
        local.set((float)((double)(3.0f * local.x) / (h.y * h.y + h.z * h.z)), (float)((double)(3.0f * local.y) / (h.x * h.x + h.z * h.z)), (float)((double)(3.0f * local.z) / (h.x * h.x + h.y * h.y)));
        this.rotation.transform(local);
        return new Vec3((double)local.x, (double)local.y, (double)local.z);
    }

    private double effectiveMass(Vec3 lever, Vec3 normal) {
        return 1.0 + normal.dot(this.inverseInertia(lever.cross(normal)).cross(lever));
    }

    public void addAdditionalSaveData(CompoundTag out) {
        out.putFloat("qx", this.rotation.x);
        out.putFloat("qy", this.rotation.y);
        out.putFloat("qz", this.rotation.z);
        out.putFloat("qw", this.rotation.w);
        out.putDouble("spin_x", this.spin.x);
        out.putDouble("spin_y", this.spin.y);
        out.putDouble("spin_z", this.spin.z);
        out.putFloat("axe_scale", this.modelScale());
        out.putBoolean("sleeping", this.sleeping);
        out.putBoolean("sword", this.isSword());
        out.putBoolean("harmless", this.harmless);
        out.putBoolean("embedded", this.embedded);
        out.putBoolean("free_flight", this.freeFlight);
        out.putDouble("embed_x", this.embeddedSupport.x);
        out.putDouble("embed_y", this.embeddedSupport.y);
        out.putDouble("embed_z", this.embeddedSupport.z);
        if (this.ownerUUID != null) {
            out.putString("chain_owner", this.ownerUUID.toString());
        }
        out.putInt("chain_side", this.chainSide());
        out.putBoolean("returning", this.returning);
        out.putInt("return_ticks", this.returnTicks);
    }

    public void readAdditionalSaveData(CompoundTag in) {
        this.entityData.set(SWORD, NbtCompat.getBoolean(in, "sword", false));
        this.harmless = NbtCompat.getBoolean(in, "harmless", false);
        try {
            this.ownerUUID = UUID.fromString(NbtCompat.getString(in, "chain_owner", ""));
        }
        catch (IllegalArgumentException ignored) {
            this.ownerUUID = null;
        }
        if (!this.isSword()) {
            this.ownerUUID = null;
        }
        this.entityData.set(CHAIN_SIDE, (this.ownerUUID == null ? 0 : NbtCompat.getInt(in, "chain_side", 0)));
        this.returning = this.isSword() && NbtCompat.getBoolean(in, "returning", false);
        this.embedded = NbtCompat.getBoolean(in, "embedded", false);
        this.freeFlight = NbtCompat.getBoolean(in, "free_flight", false);
        this.embeddedSupport = new Vec3(NbtCompat.getDouble(in, "embed_x", 0.0), NbtCompat.getDouble(in, "embed_y", 0.0), NbtCompat.getDouble(in, "embed_z", 0.0));
        this.returnTicks = MathCompat.clamp((long)NbtCompat.getInt(in, "return_ticks", 0), 0, 160);
        this.rotation.set(NbtCompat.getFloat(in, "qx", 0.0f), NbtCompat.getFloat(in, "qy", 0.0f), NbtCompat.getFloat(in, "qz", 0.0f), NbtCompat.getFloat(in, "qw", 1.0f));
        if (!this.rotation.isFinite() || (double)this.rotation.lengthSquared() < 0.001) {
            this.rotation.identity();
        } else {
            this.rotation.normalize();
        }
        this.previousRotation.set((Quaternionfc)this.rotation);
        this.spin = new Vec3(NbtCompat.getDouble(in, "spin_x", 0.0), NbtCompat.getDouble(in, "spin_y", 0.0), NbtCompat.getDouble(in, "spin_z", 0.0));
        if (!Double.isFinite(this.spin.lengthSqr())) {
            this.spin = Vec3.ZERO;
        }
        this.entityData.set(SCALE, Float.valueOf(MathCompat.clamp(NbtCompat.getFloat(in, "axe_scale", 0.94f), 0.3525f, 1.88f)));
        this.entityData.set(ROTATION, new Quaternionf((Quaternionfc)this.rotation));
        this.sleeping = NbtCompat.getBoolean(in, "sleeping", false);
    }

    private record Contact(Vec3 normal, double depth, Vec3 point, boolean blade) {
    }
}

