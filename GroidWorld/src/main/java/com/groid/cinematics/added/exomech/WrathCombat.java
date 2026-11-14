/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.AresLaserRules;
import com.groid.cinematics.added.exomech.ExoProjectileEntity;
import com.groid.cinematics.added.exomech.FlurryPressureRules;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.MechConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.StormNetwork;
import com.groid.cinematics.added.exomech.ThanatosBeamRules;
import com.groid.cinematics.added.exomech.ThanatosMotionRules;
import com.groid.cinematics.added.exomech.WrathArmRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathGeometry;
import com.groid.cinematics.added.exomech.WrathRules;
import com.groid.cinematics.added.exomech.WrathSweep;
import com.groid.cinematics.added.exomech.WrathTactics;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class WrathCombat {
    private final MechEntity leader;
    private List<MechEntity> members = List.of();
    private LivingEntity target;
    private WrathAttack attack = WrathAttack.NONE;
    private WrathAttack previous = WrathAttack.NONE;
    private final Deque<WrathAttack> bag = new ArrayDeque<WrathAttack>();
    private final Motion[] motion = new Motion[]{new Motion(), new Motion(), new Motion(), new Motion()};
    private int[] flurryEmitters = new int[0];
    private int mask;
    private int clock;
    private int spawned;
    private int projectiles;
    private int sequence;
    private int bagMask;
    private boolean firstCombo = true;
    private boolean bagAdvanced;
    private Vec3 origin = Vec3.ZERO;
    private Vec3 axis = new Vec3(0.0, 0.0, 1.0);
    private Vec3 side = new Vec3(1.0, 0.0, 0.0);
    private Vec3 lastTarget = Vec3.ZERO;
    private Vec3 targetVelocity = Vec3.ZERO;
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    private final Map<Integer, Vec3> segmentLocks = new HashMap<Integer, Vec3>();

    WrathCombat(MechEntity leader) {
        this.leader = leader;
    }

    boolean running() {
        return this.attack != WrathAttack.NONE;
    }

    LivingEntity target() {
        return this.target;
    }

    int sequence() {
        return this.sequence;
    }

    void sequence(int value) {
        this.sequence = Math.max(0, value);
    }

    void reset(List<MechEntity> group) {
        this.attack = WrathAttack.NONE;
        this.previous = WrathAttack.NONE;
        this.clock = 0;
        this.mask = 0;
        this.firstCombo = true;
        this.bag.clear();
        this.bagMask = 0;
        for (Motion state : this.motion) {
            state.clear();
        }
        this.segmentLocks.clear();
        this.flurryEmitters = new int[0];
        this.targetVelocity = Vec3.ZERO;
        for (MechEntity m : group) {
            m.wrathClear();
            m.wrathTransform(0, false);
        }
        this.leader.wrathClearProjectiles();
    }

    void prepare(List<MechEntity> group, List<LivingEntity> candidates, boolean paused) {
        boolean transform;
        this.members = group;
        this.spawned = 0;
        if (paused) {
            if (this.running()) {
                this.reset(group);
            }
            this.target = this.select(candidates);
            this.lastTarget = this.target == null ? Vec3.ZERO : this.target.position();
            this.targetVelocity = Vec3.ZERO;
            return;
        }
        LivingEntity chosen = this.target != null && this.target.isAlive() && !this.target.isRemoved() && candidates.contains(this.target) ? this.target : this.select(candidates);
        int nextMask = 0;
        for (MechEntity m : group) {
            if (!m.active()) continue;
            nextMask |= 1 << m.groupIndex();
        }
        if (chosen != this.target || nextMask != this.mask) {
            this.reset(group);
            this.target = chosen;
            this.mask = nextMask;
            Vec3 vec3 = this.lastTarget = chosen == null ? Vec3.ZERO : chosen.position();
        }
        if (this.target == null) {
            if (this.running()) {
                this.reset(group);
            }
            return;
        }
        if (this.running() && WrathGeometry.targetJump(this.target.position().distanceToSqr(this.lastTarget))) {
            this.reset(group);
            this.mask = nextMask;
        }
        this.targetVelocity = WrathTactics.observedVelocity(this.targetVelocity, this.target.position().subtract(this.lastTarget));
        this.lastTarget = this.target.position();
        if (this.attack == WrathAttack.PULSE_CANNON_CAGE && this.target.distanceToSqr(this.origin) > Math.pow(Math.max(24.0, this.radius()) + 4.0, 2.0)) {
            this.origin = this.target.getEyePosition();
        }
        this.projectiles = 0;
        Level level = this.leader.level();
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            for (Entity e : server.getAllEntities()) {
                ExoProjectileEntity p;
                if (!(e instanceof ExoProjectileEntity) || (p = (ExoProjectileEntity)e).isRemoved() || !this.leader.getUUID().equals(p.encounter()) || p.beamEffect()) continue;
                ++this.projectiles;
            }
        }
        MechEntity apollo = this.member(3);
        MechEntity artemis = this.member(1);
        transform = (this.mask & 2) != 0 && apollo != null && artemis != null && WrathRules.needsTransformation(Math.min(apollo.ratio(), artemis.ratio()), this.leader.phase(), apollo.wrathTransformed() && artemis.wrathTransformed()) ? true : false;
        if (transform && this.attack != WrathAttack.ENTER_SECOND_PHASE) {
            this.begin(WrathAttack.ENTER_SECOND_PHASE);
            return;
        }
        if (this.attack == WrathAttack.NONE) {
            this.begin(this.next());
        } else if (this.attack != WrathAttack.EXO_FLURRY && this.clock >= 0 + this.attack.ticks) {
            LivingEntity alternative;
            this.previous = this.attack;
            if (this.attack == WrathAttack.ENTER_SECOND_PHASE) {
                if (apollo != null) {
                    apollo.wrathTransform(0, true);
                }
                if (artemis != null) {
                    artemis.wrathTransform(0, true);
                }
            }
            if ((alternative = this.select(candidates)) != null && alternative != this.target && this.targetScore(alternative) < this.targetScore(this.target) * 0.55) {
                this.target = alternative;
                this.lastTarget = this.target.position();
                this.targetVelocity = Vec3.ZERO;
            }
            this.begin(this.previous == WrathAttack.ENTER_SECOND_PHASE && this.mask == 2 ? WrathAttack.DASHES_AND_LASERS : this.next());
        }
    }

    private double targetScore(LivingEntity candidate) {
        return this.members.stream().filter(MechEntity::active).mapToDouble(m -> {
            Vec3 from = m.wrathMuzzle();
            boolean blocked = m.level().clip(new ClipContext(from, candidate.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m)).getType() != HitResult.Type.MISS;
            return m.distanceToSqr((Entity)candidate) + (double)(blocked ? 900 : 0);
        }).min().orElse(this.leader.distanceToSqr((Entity)candidate));
    }

    private LivingEntity select(List<LivingEntity> candidates) {
        return candidates.stream().filter(e -> e.isAlive() && !e.isRemoved() && !e.isSpectator()).min(Comparator.comparingDouble(this::targetScore)).orElse(null);
    }

    private WrathAttack next() {
        WrathAttack chosen;
        boolean advanced = this.members.stream().filter(MechEntity::active).anyMatch(m -> WrathRules.advanced(m.ratio(), this.leader.phase()));
        if (this.mask != this.bagMask || advanced != this.bagAdvanced) {
            this.bag.clear();
            this.bagMask = this.mask;
            this.bagAdvanced = advanced;
        }
        if (this.bag.isEmpty()) {
            this.bag.addAll(WrathRules.shuffledPool(this.mask, advanced, this.firstCombo, this.previous, this.leader.getUUID().getLeastSignificantBits() + (long)this.sequence * 7919L));
        }
        if (!(Integer.bitCount(this.mask) != 1 && this.firstCombo || this.bag.size() <= 1 || this.target == null)) {
            double distance = this.members.stream().filter(MechEntity::active).mapToDouble(m -> m.distanceTo((Entity)this.target)).min().orElse(30.0);
            double speed = this.targetVelocity.horizontalDistance();
            boolean blocked = this.members.stream().filter(MechEntity::active).noneMatch(m -> this.clearPath((MechEntity)(m), m.wrathMuzzle(), this.target.getEyePosition()));
            double height = this.members.stream().filter(MechEntity::active).mapToDouble(m -> Math.abs(m.getY() - this.target.getY())).min().orElse(0.0);
            WrathAttack best = null;
            double score = -1.7976931348623157E308;
            for (WrathAttack candidate : this.bag) {
                double value;
                if (!WrathRules.allowedAfter(this.previous, candidate) || !((value = WrathTactics.score(candidate, distance, speed, blocked, height)) > score)) continue;
                score = value;
                best = candidate;
            }
            if (best != null) {
                this.bag.remove(best);
                this.bag.addFirst(best);
            }
        }
        WrathAttack wrathAttack = chosen = this.bag.isEmpty() ? WrathAttack.NONE : this.bag.removeFirst();
        if (this.previous == WrathAttack.MISSILE_LUNGES && chosen == WrathAttack.CONTINUOUS_LASER_BARRAGE) {
            this.bag.addLast(chosen);
            chosen = WrathAttack.PERPENDICULAR_BODY_LASERS;
        }
        if (chosen.combo()) {
            this.firstCombo = false;
        }
        return chosen;
    }

    private void begin(WrathAttack next) {
        this.leader.wrathClearProjectiles();
        for (MechEntity m2 : this.members) {
            m2.wrathClear();
        }
        for (Motion state : this.motion) {
            state.clear();
        }
        this.segmentLocks.clear();
        this.flurryEmitters = new int[0];
        this.projectiles = 0;
        this.attack = next;
        this.clock = 0;
        ++this.sequence;
        this.origin = this.target.getEyePosition();
        MechEntity front = this.members.stream().filter(MechEntity::active).min(Comparator.comparingDouble(m -> m.distanceToSqr((Entity)this.target))).orElse(this.leader);
        Vec3 heading = this.target.position().subtract(front.position());
        this.axis = WrathCombat.unit(new Vec3(heading.x, 0.0, heading.z), new Vec3(0.0, 0.0, 1.0));
        this.side = this.axis.cross(UP).normalize();
        for (MechEntity m3 : this.members) {
            if (!m3.active()) continue;
            m3.wrathSync(next, 0, 0);
        }
    }

    void finishTick() {
        if (this.target != null && this.running()) {
            ++this.clock;
        }
    }

    private int tick() {
        return this.clock - 0;
    }

    private MechEntity member(int variant) {
        return this.members.stream().filter(m -> m.variant() == variant).findFirst().orElse(null);
    }

    private static Vec3 unit(Vec3 v, Vec3 fallback) {
        return v.lengthSqr() < 1.0E-6 ? fallback : v.normalize();
    }

    private Vec3 lead(LivingEntity p, int ticks) {
        Vec3 v;
        Vec3 vec3 = v = p == this.target ? this.targetVelocity : p.getDeltaMovement();
        if (v.lengthSqr() > 1.0) {
            v = v.normalize();
        }
        return p.getEyePosition().add(v.scale((double)Math.min(10, ticks)));
    }

    private Vec3 offset(Vec3 center, double along, double across, double y) {
        return center.add(this.axis.scale(along)).add(this.side.scale(across)).add(0.0, y, 0.0);
    }

    private double radius() {
        return WrathGeometry.engagementRadius(MechConfig.PRESSURE.minimum(), MechConfig.PRESSURE.maximum());
    }

    private Vec3 safe(Vec3 point) {
        BlockPos pos = BlockPos.containing((Position)point);
        double y = point.y;
        if (this.leader.level().isLoaded(pos)) {
            y = Math.max(y, (double)(this.leader.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) + 3));
        }
        return new Vec3(point.x, Math.max((double)(this.leader.level().getMinBuildHeight() + 4), Math.min((double)(this.leader.level().getMaxBuildHeight() - 12), y)), point.z);
    }

    private boolean clearPath(MechEntity m, Vec3 from, Vec3 to) {
        return m.level().isLoaded(BlockPos.containing((Position)to)) && m.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m)).getType() == HitResult.Type.MISS;
    }

    private void move(MechEntity m, Vec3 point, double speed) {
        Vec3 desired = this.safe(point);
        Vec3 delta = desired.subtract(m.position());
        Vec3 from = m.position().add(0.0, 2.0, 0.0);
        Vec3 step = WrathCombat.unit(delta, this.axis).scale(Math.min(7.0, delta.length()));
        Motion state = this.motion[m.variant()];
        if (state.detourTicks > 0) {
            --state.detourTicks;
            if (m.position().distanceToSqr(state.detour) < 4.0) {
                state.detourTicks = 0;
            } else if (state.detourTicks > 0 && this.clearPath(m, from, state.detour.add(0.0, 2.0, 0.0))) {
                desired = state.detour;
            } else {
                state.detourTicks = 0;
            }
        }
        if (state.detourTicks == 0 && !this.clearPath(m, from, from.add(step))) {
            Vec3 lateral = WrathCombat.unit(new Vec3(-step.z, 0.0, step.x), this.side);
            Vec3 best = null;
            double score = Double.MAX_VALUE;
            for (Vec3 offset : new Vec3[]{lateral.scale(7.0).add(0.0, 3.0, 0.0), lateral.scale(-7.0).add(0.0, 3.0, 0.0), new Vec3(0.0, 8.0, 0.0)}) {
                double value;
                Vec3 candidate = this.safe(m.position().add(offset));
                if (!this.clearPath(m, from, candidate.add(0.0, 2.0, 0.0)) || !((value = candidate.distanceToSqr(desired)) < score)) continue;
                score = value;
                best = candidate;
            }
            if (best != null) {
                state.detour = best;
                state.detourTicks = 12;
                desired = best;
            } else {
                desired = m.position();
            }
        }
        m.wrathMove(desired, speed);
    }

    private void hover(MechEntity m, int t, double angleOffset, double height) {
        double angle = m.variant() == 2 ? ThanatosMotionRules.orbitAngle(m.level().getGameTime()) : (double)t * (this.sequence % 2 == 0 ? 0.029 : -0.029) + angleOffset + (double)this.sequence * 0.61;
        Vec3 center = this.lead(this.target, 7).add(0.0, -1.6, 0.0);
        double engage = WrathTactics.orbitRadius(this.radius(), this.targetVelocity.horizontalDistance());
        Vec3 p = center.add(Math.cos(angle) * engage, height + Math.sin(angle * 0.8) * 2.0, Math.sin(angle) * engage);
        for (MechEntity other : this.members) {
            double separation;
            if (other == m || !other.active() || !((separation = p.distanceTo(other.position())) < 12.0)) continue;
            p = p.add(WrathCombat.unit(p.subtract(other.position()), this.side).scale(ThanatosMotionRules.separationPush(separation)));
        }
        this.move(m, p, (Double)MechConfig.boss((int)m.variant()).flightSpeed.get() * 1.5);
        if (m.variant() != 2) {
            m.wrathFace(this.target.getEyePosition());
        }
    }

    private void effect(MechEntity m, Vec3 at, int kind, int life, float size, int tint) {
        GeometryEffectEntity.spawn(m.level(), at, kind, life, 0.0f, size, tint);
    }

    boolean reserveProjectile() {
        if (this.spawned >= 24 || this.projectiles >= 180) {
            return false;
        }
        ++this.spawned;
        ++this.projectiles;
        return true;
    }

    private void beam(MechEntity m, int channel, Vec3 start, Vec3 direction, int tint, MechConfig.Skill skill, boolean warning, float width) {
        int arm;
        if (!skill.on()) {
            return;
        }
        int n = arm = m.variant() == 0 ? WrathArmRules.cannon(channel) : -1;
        if (arm >= 0) {
            m.wrathAimArm(arm, WrathCombat.unit(direction, this.axis));
            start = m.cannonPosition(arm);
            if (AresLaserRules.attached(this.attack, channel, tint)) {
                direction = m.cannonDirection(arm, 1.0f);
            }
        }
        ExoProjectileEntity.beam(m, channel, start, start.add(WrathCombat.unit(direction, this.axis).scale((double)Math.max(48.0f, skill.range()))), tint, warning ? 0.0f : skill.damage(), width, warning);
    }

    private void warn(MechEntity m, int channel, Vec3 start, Vec3 end, int tint) {
        int arm;
        int n = arm = m.variant() == 0 ? WrathArmRules.cannon(channel) : -1;
        if (arm >= 0) {
            Vec3 direction = WrathCombat.unit(end.subtract(m.cannonAimOrigin(arm)), this.axis);
            double length = start.distanceTo(end);
            m.wrathAimArm(arm, direction);
            start = m.cannonPosition(arm);
            end = start.add(direction.scale(length));
        }
        ExoProjectileEntity.beam(m, channel, start, end, tint, 0.0f, 0.05f, true);
    }

    private Vec3 armAim(MechEntity m, int arm, Vec3 point) {
        m.wrathAimArm(arm, WrathCombat.unit(point.subtract(m.cannonAimOrigin(arm)), this.axis));
        return m.cannonPosition(arm);
    }

    private void chargeLink(MechEntity m, int index, Vec3 end) {
        ExoProjectileEntity.beam(m, 80 + index, this.armAim(m, index, end), end, 2, 0.0f, 0.12f, false);
    }

    private void portal(MechEntity m, Vec3 at, int life, float size, int tint) {
        Vec3 toward = this.target.getEyePosition().subtract(at);
        float yaw = (float)Math.toDegrees(Math.atan2(-toward.x, toward.z));
        GeometryEffectEntity.spawn(m.level(), at, 8, life, yaw, size, tint);
    }

    private void shot(MechEntity m, Vec3 start, Vec3 toward, int kind, MechConfig.Skill skill, double speed) {
        if (skill.on()) {
            ExoProjectileEntity.barrageShot(m, start, WrathCombat.unit(toward.subtract(start), this.axis).scale(speed), kind, skill);
        }
    }

    private void fan(MechEntity m, Vec3 start, Vec3 toward, int count, double spread, int tint, MechConfig.Skill skill) {
        if (!skill.on()) {
            return;
        }
        Vec3 aim = WrathCombat.unit(toward.subtract(start), this.axis);
        Vec3 right = WrathCombat.unit(aim.cross(UP), this.side);
        Vec3 up = right.cross(aim).normalize();
        for (int i = 0; i < count; ++i) {
            double u = count == 1 ? 0.0 : ((double)i - (double)(count - 1) * 0.5) / ((double)(count - 1) * 0.5);
            Vec3 direction = aim.add(right.scale(u * spread)).add(up.scale((double)(i % 2 == 0 ? 1 : -1) * spread * 0.18));
            ExoProjectileEntity.barrageShot(m, start, direction.normalize().scale(Math.max(0.9, Math.min(1.9, skill.speed()))), tint, skill);
        }
    }

    private void rocket(MechEntity m, Vec3 start) {
        if (MechConfig.APOLLO_ROCKET.on()) {
            ExoProjectileEntity.aimed(m, start, this.target, 7, MechConfig.APOLLO_ROCKET.damage(), 0.7);
        }
    }

    private void mine(MechEntity m, Vec3 at, int delay) {
        if (MechConfig.DRAGON_WAVE.on()) {
            ExoProjectileEntity.hazard(m, at, 8, delay, 8, 2.4f, MechConfig.DRAGON_WAVE.damage());
        }
    }

    private void plasma(MechEntity m, Vec3 at, int delay) {
        MechConfig.Skill skill;
        MechConfig.Skill skill2 = skill = m.variant() == 0 ? MechConfig.ARES_PLASMA : MechConfig.APOLLO_PLASMA;
        if (skill.on()) {
            ExoProjectileEntity.hazard(m, at, 9, delay, 40, 1.2f, skill.damage());
        }
    }

    private void steer(Motion state, Vec3 desired, double radians) {
        double[] d = StormCombatRules.steer(state.direction.x, state.direction.y, state.direction.z, desired.x, desired.y, desired.z, radians);
        state.direction = new Vec3(d[0], d[1], d[2]);
    }

    private void dashIgnition(MechEntity m, Vec3 start, int tint) {
        this.effect(m, start, 4, 14, m.variant() == 2 ? 3.0f : 2.0f, tint);
        m.level().playSound(null, start.x, start.y, start.z, (SoundEvent)GeneratedMod.IMPACT.get(), SoundSource.HOSTILE, 3.0f, 0.72f);
    }

    private boolean dash(MechEntity m, int local, int warning, int duration, double speed, boolean harmful, int tint) {
        if (local < 0) {
            return false;
        }
        Motion s = this.motion[m.variant()];
        warning = WrathGeometry.dashWarning(warning);
        if (local == 0) {
            s.lock = this.lead(this.target, 6);
            s.direction = WrathCombat.unit(s.lock.subtract(m.wrathMuzzle()), this.axis);
            s.start = m.position();
            s.dashSpeed = m.wrathSpeed(speed);
            s.end = m.wrathMuzzle().add(s.direction.scale(s.dashSpeed * (double)duration));
            BlockHitResult wall = m.level().clip(new ClipContext(m.wrathMuzzle(), s.end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m));
            if (wall.getType() != HitResult.Type.MISS) {
                s.end = wall.getLocation();
            }
        }
        if (local < warning) {
            Vec3 retreat = s.direction.scale(-0.22);
            Vec3 from = m.wrathMuzzle();
            if (m.level().clip(new ClipContext(from, from.add(retreat), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m)).getType() == HitResult.Type.MISS) {
                m.wrathDash(retreat);
            }
            m.wrathWarningAim(s.direction);
            s.end = m.wrathMuzzle().add(s.direction.scale(s.dashSpeed * (double)duration));
            ExoProjectileEntity.dashPath(m, 60 + m.variant(), m.wrathMuzzle(), s.end, tint, (float)WrathGeometry.contactRadius(m.variant()), true);
        }
        if (WrathGeometry.firing(local, warning, duration)) {
            if (s.dashSpeed <= 0.0) {
                return false;
            }
            double velocity = s.dashSpeed * WrathTactics.dashFactor(local - warning, duration);
            m.wrathBeamAim(s.direction);
            Vec3 start = m.wrathMuzzle();
            Vec3 end = start.add(s.direction.scale(velocity));
            BlockHitResult wall = m.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m));
            if (wall.getType() != HitResult.Type.MISS) {
                s.dashSpeed = 0.0;
                this.effect(m, wall.getLocation(), 6, 10, 2.0f, tint);
                return false;
            }
            if (local == warning) {
                this.dashIgnition(m, start, tint);
            }
            s.start = start;
            m.wrathDash(s.direction.scale(velocity));
            s.contact = harmful && s.dashSpeed > 0.0;
            m.wrathSync(this.attack, Math.max(0, WrathGeometry.localTime(this.clock, this.attack)), 1);
            ExoProjectileEntity.dashPath(m, 60 + m.variant(), start, m.wrathMuzzle(), tint, (float)WrathGeometry.contactRadius(m.variant()), false);
            return true;
        }
        return false;
    }

    void tickMember(MechEntity m) {
        if (m.variant() == 0) {
            m.wrathAimArmsBegin();
        }
        try {
            this.tickMemberAttack(m);
        }
        finally {
            if (m.variant() == 0) {
                m.wrathAimArmsEnd();
            }
        }
    }

    private void tickMemberAttack(MechEntity m) {
        Motion s = this.motion[m.variant()];
        s.contact = false;
        s.bodyContact = false;
        if (!this.running() || this.target == null || !this.target.isAlive()) {
            return;
        }
        int t = WrathGeometry.localTime(this.clock, this.attack);
        m.wrathSync(this.attack, Math.max(0, t), 0);
        if (t >= 0 && this.attack == WrathAttack.ENTER_SECOND_PHASE) {
            this.transform(m, t);
            return;
        }
        if (WrathGeometry.recovering(t, this.attack)) {
            this.hover(m, Math.max(0, t), (double)m.variant() * Math.PI / 2.0, 8.0);
            return;
        }
        switch (this.attack) {
            case AIMED_LASER_BURSTS: {
                this.aimedLasers(m, t);
                break;
            }
            case LARGE_TESLA_ORB_BLAST: {
                this.tesla(m, t);
                break;
            }
            case NUKE_AND_PLASMA: {
                this.nuke(m, t);
                break;
            }
            case KATANA_CYCLONE_DASHES: {
                this.katana(m, t);
                break;
            }
            case BACKGROUND_CORE_LASERS: {
                this.coreLaser(m, t);
                break;
            }
            case PERPENDICULAR_BODY_LASERS: 
            case CONTINUOUS_LASER_BARRAGE: 
            case MINE_BARRAGES: {
                this.hover(m, t, 1.0, 6.0);
                break;
            }
            case MISSILE_LUNGES: {
                this.missileLunges(m, t);
                break;
            }
            case MISSILE_TAIL_SNAPS: {
                this.tailSnaps(m, t);
                break;
            }
            case EXO_ENERGY_BLAST: {
                this.energy(m, t);
                break;
            }
            case FOCUSED_LASER_BURSTS: 
            case LOOP_DASH_BOMBARDMENT: 
            case DASHES_AND_LASERS: 
            case CLOSE_SHOTS: 
            case MACHINE_GUN_LASERS: 
            case EXOTHERMAL_OVERLOAD: {
                this.twins(m, t);
                break;
            }
            case PULSE_CANNON_CAGE: {
                this.cage(m, t);
                break;
            }
            case SUPERCHARGED_TURBODASHES: {
                this.turbo(m, t);
                break;
            }
            case ELECTRIC_SUPERCHARGE: {
                this.supercharge(m, t);
                break;
            }
            case PLASMA_CHASE_SEQUENCE: {
                this.chase(m, t);
                break;
            }
            case HOLOGRAPHIC_RUSH: {
                this.holographic(m, t);
                break;
            }
            case EXOELECTRIC_PORTAL_DASHES: {
                this.portals(m, t);
                break;
            }
            case EXO_FLURRY: {
                this.flurry(m, t);
                break;
            }
        }
    }

    private void aimedLasers(MechEntity m, int t) {
        this.hover(m, t, 0.3, 6.0);
        Motion s = this.motion[0];
        for (int i = 0; i < 4; ++i) {
            int k = t - i * 18;
            if (!AresLaserRules.orangeActive(k)) continue;
            Vec3 start = m.cannonAimOrigin(i);
            s.laserLocks[i] = AresLaserRules.orangeLock(s.laserLocks[i], start, this.lead(this.target, 3), k);
            this.beam(m, 10 + i, start, AresLaserRules.direction(start, s.laserLocks[i]), 0, MechConfig.ARES_LASER, k < 32, MechConfig.ARES_LASER.width());
        }
    }

    private void tesla(MechEntity m, int t) {
        this.move(m, this.offset(this.origin, -this.radius(), 0.0, 9.0), 0.8);
        m.wrathFace(this.origin);
        Vec3 sphere = this.offset(this.origin, -this.radius() * 0.45, 0.0, 5.0);
        if (t == 0 && MechConfig.ARES_TESLA.on()) {
            ExoProjectileEntity.hazard(m, sphere, 32, 48, 154, 2.5f, 0.0f);
        }
        if (t < 48 || t >= 194 && t < 203) {
            for (int i = 0; i < 4; ++i) {
                this.chargeLink(m, i, sphere);
            }
        }
        if (t >= 48 && t < 192 && t % 8 == 0) {
            this.fan(m, sphere, this.lead(this.target, 5).add(this.side.scale(Math.sin((double)t * 0.13) * 4.0)), 5, 0.32, 2, MechConfig.ARES_TESLA);
        }
        if (t == 202) {
            this.fan(m, sphere, this.target.getEyePosition(), 7, 0.6, 2, MechConfig.ARES_TESLA);
            this.ring(m, sphere, 14, 2, 0.65, MechConfig.ARES_TESLA);
            this.effect(m, sphere, 1, 20, 2.0f, 2);
        }
    }

    private void ring(MechEntity m, Vec3 center, int count, int tint, double speed, MechConfig.Skill skill) {
        if (!skill.on()) {
            return;
        }
        for (int i = 2; i < count; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)count;
            Vec3 d = this.axis.scale(Math.cos(a)).add(this.side.scale(Math.sin(a))).add(0.0, Math.sin(a) * 0.22, 0.0).normalize();
            ExoProjectileEntity.barrageShot(m, center, d.scale(speed), tint, skill);
        }
    }

    private void nuke(MechEntity m, int t) {
        this.hover(m, t, 0.3, 7.0);
        if (t < 60 && t % 12 == 0) {
            for (int i = 0; i < 3; ++i) {
                double angle = (double)t * 0.11 + (double)i * 2.094;
                this.plasma(m, this.target.position().add(Math.cos(angle) * 9.0, 1.0, Math.sin(angle) * 9.0), 40);
            }
        }
        if (t <= 56 && MechConfig.ARES_NUKE.on()) {
            this.armAim(m, 3, this.lead(this.target, 6));
        }
        if (t == 48 && MechConfig.ARES_NUKE.on()) {
            ExoProjectileEntity.aimed(m, m.cannonPosition(3), this.target, 3, MechConfig.ARES_NUKE.damage(), MechConfig.ARES_NUKE.speed());
        }
        if (MechConfig.ARES_PLASMA.on()) {
            Vec3 start = this.armAim(m, 1, this.lead(this.target, 5));
            int k = t % 28;
            if (k < 16) {
                this.warn(m, 11, start, this.lead(this.target, 5), 1);
            }
            if (k == 16) {
                this.fan(m, m.cannonPosition(1), this.lead(this.target, 5), 7, 0.48, 1, MechConfig.ARES_PLASMA);
            }
        }
    }

    private void katana(MechEntity m, int t) {
        Vec3 center;
        if (!MechConfig.ARES_SWEEP.on() || t >= 194) {
            this.hover(m, t, 0.0, 8.0);
            return;
        }
        Motion s = this.motion[0];
        int k = WrathRules.cycloneLocal(t);
        if (t == 0) {
            Vec3 point = this.safe(this.offset(this.target.position(), 0.0, this.radius(), 3.0));
            this.effect(m, point, 8, 32, 5.0f, 5);
            m.wrathTeleport(point);
        }
        if (t == 0) {
            s.lock = this.lead(this.target, 3).add(0.0, 6.0, 0.0);
        }
        if (t == 0 || k == 0) {
            center = m.position().add(0.0, 7.0, 0.0);
            s.direction = WrathCombat.unit(s.lock.subtract(center), this.axis);
            s.dashSpeed = m.wrathSpeed(3.75);
            s.start = center;
            s.end = center.add(s.direction.scale(s.dashSpeed * 10.0));
        }
        center = m.position().add(0.0, 7.0, 0.0);
        if (!WrathRules.cycloneDashing(t)) {
            ExoProjectileEntity.dashPath(m, 60, center, s.end, 5, 12.0f, true);
        } else {
            Vec3 next = center.add(s.direction.scale(s.dashSpeed));
            BlockHitResult wall = m.level().clip(new ClipContext(center, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m));
            if (wall.getType() != HitResult.Type.MISS) {
                s.dashSpeed = 0.0;
            }
            s.start = center;
            m.wrathDash(s.direction.scale(s.dashSpeed));
            boolean bl = s.contact = s.dashSpeed > 0.0;
            if (k == 8) {
                this.effect(m, center, 11, 12, 12.0f, 5);
                this.dashIgnition(m, center, 5);
            }
        }
        m.wrathSync(this.attack, t, WrathRules.cycloneDashing(t) ? 1 : 0);
    }

    private void coreLaser(MechEntity m, int t) {
        this.move(m, this.offset(this.origin, -Math.max(44.0, this.radius() + 14.0), 0.0, 12.0), 1.4);
        m.wrathFace(this.origin);
        Motion s = this.motion[0];
        Vec3 start = m.wrathMuzzle();
        if (t == 0) {
            s.direction = WrathCombat.unit(this.origin.subtract(start), this.axis);
        }
        if (t < 50) {
            this.steer(s, this.origin.subtract(start), 0.04);
        }
        if (t >= 80) {
            this.steer(s, this.target.getEyePosition().subtract(start), 0.006);
        }
        if (t >= 30 && t < 280) {
            this.beam(m, 71, start, s.direction, 4, MechConfig.ARES_SWEEP, t < 100, 0.65f);
        }
        if (t >= 120 && t < 280 && t % 28 == 0) {
            this.rocket(m, this.offset(this.target.position(), 0.0, (t / 28 % 2 == 0 ? 1 : -1) * 8, 20.0));
        }
    }

    private void missileLunges(MechEntity m, int t) {
        double sign;
        if (t >= 300) {
            this.hover(m, t, 1.0, 8.0);
            return;
        }
        int k = t % 100;
        double d = sign = t / 100 % 2 == 0 ? 1.0 : -1.0;
        if (k < 36) {
            this.move(m, this.offset(this.target.position(), -this.radius(), sign * this.radius() * 0.6, 5.0), 1.7);
            m.wrathFace(this.target.getEyePosition());
        } else {
            double u = (double)(k - 36) / 64.0;
            this.move(m, this.offset(this.target.position(), -this.radius() + 2.0 * this.radius() * u, sign * this.radius() * 0.6, 5.0 + Math.sin(u * Math.PI) * 16.0), 2.2);
        }
    }

    private void tailSnaps(MechEntity m, int t) {
        double angle = (double)t * 0.025 + (t % 100 > 45 ? Math.sin((double)(t % 100 - 45) * 0.09) * 0.7 : 0.0);
        this.move(m, this.target.position().add(Math.cos(angle) * this.radius(), 9.0, Math.sin(angle) * this.radius()), 2.0);
        m.wrathFace(this.target.getEyePosition());
    }

    private void energy(MechEntity m, int t) {
        Motion s = this.motion[2];
        MechConfig.Skill skill = MechConfig.DRAGON_DEATHRAY;
        if (!skill.on()) {
            this.hover(m, t, 1.0, 8.0);
            return;
        }
        if (t < 36) {
            this.move(m, this.offset(this.lead(this.target, 6), -this.radius() - 8.0, 0.0, 0.0), 1.8);
        } else {
            if (t == 36) {
                s.start = m.position();
            }
            Vec3 recoil = s.lock.scale((double)Math.max(0, t - 110) * 0.025);
            m.wrathMove(s.start.subtract(recoil), 0.035);
        }
        if (t == 0) {
            s.direction = m.wrathHeading();
        }
        Vec3 desired = m.wrathHeadAim(this.target.getEyePosition());
        s.direction = ThanatosBeamRules.track(s.direction, desired, t);
        if (t == 90) {
            s.lock = s.direction;
        }
        int sign = s.direction.cross((Vec3)desired).y >= 0.0 ? 1 : -1;
        m.wrathSync(this.attack, t, 3);
        m.wrathBeamAim(s.direction);
        Vec3 start = m.wrathMuzzle();
        if (ThanatosBeamRules.warning(t) || ThanatosBeamRules.firing(t)) {
            ExoProjectileEntity.energyBlast(m, start, s.direction, t, sign);
        }
        if (t == 110) {
            StormNetwork.attack((Entity)m, 4);
            this.effect(m, start, 7, 26, 8.0f, 5);
            m.level().playSound(null, start.x, start.y, start.z, (SoundEvent)GeneratedMod.IMPACT.get(), SoundSource.HOSTILE, 5.0f, 0.5f);
        }
    }

    private void transform(MechEntity m, int t) {
        if (!m.isTwin()) {
            this.hover(m, t, m.variant(), 12.0);
            return;
        }
        boolean apollo = m.variant() == 3;
        int half = 24;
        if (t == 0 || t == half) {
            this.effect(m, m.position(), 4, 20, 3.0f, apollo ? 1 : 0);
        }
        if (apollo) {
            m.wrathTransform(t < half ? half - t : 0, t >= half);
            MechEntity artemis = this.member(1);
            Vec3 point = artemis == null ? this.offset(this.target.position(), -this.radius(), 0.0, 5.0) : artemis.position().lerp(this.target.position(), 0.33).add(this.side.scale(Math.sin((double)t * 0.15) * 3.0));
            this.move(m, point, 1.7);
            if (t >= half && artemis != null) {
                this.warn(m, 75, m.wrathMuzzle(), artemis.wrathMuzzle(), 2);
                if (t % 12 == 0) {
                    this.effect(m, m.wrathMuzzle(), 3, 14, 3.0f, 2);
                }
                for (Projectile projectile : m.level().getEntitiesOfClass(Projectile.class, m.getBoundingBox().inflate(3.0))) {
                    LivingEntity owner;
                    Entity entity = projectile.getOwner();
                    if (!(entity instanceof LivingEntity) || !m.canDamageTarget(owner = (LivingEntity)entity)) continue;
                    projectile.discard();
                }
            }
        } else {
            m.wrathTransform(t >= half ? Math.max(0, half * 2 - t) : 0, t >= half * 2);
            this.hover(m, t, Math.PI, 6.0);
        }
        m.wrathFace(this.target.getEyePosition());
        m.wrathSync(this.attack, t, 3);
    }

    private void twins(MechEntity m, int t) {
        boolean apollo = m.variant() == 3;
        Motion s = this.motion[m.variant()];
        switch (this.attack) {
            case FOCUSED_LASER_BURSTS: {
                if (apollo) {
                    this.twinDash(m, t, false);
                    return;
                }
                this.move(m, this.offset(this.target.position(), -this.radius(), -10.0, 6.0), 1.1);
                m.wrathFace(this.target.getEyePosition());
                int k = t % 110;
                if (k == 0) {
                    s.lock = this.lead(this.target, 5);
                }
                if (k < 32) {
                    this.warn(m, 20, m.wrathMuzzle(), s.lock, 0);
                }
                if (k == 32) {
                    this.fan(m, m.wrathMuzzle(), s.lock, 4, 0.12, 0, MechConfig.ARTEMIS_LASER);
                    this.fan(m, m.wrathMuzzle(), s.lock, 7, 0.5, 0, MechConfig.ARTEMIS_LASER);
                }
                if (k < 50 || k >= 100 || k % 6 != 2) break;
                this.fan(m, m.wrathMuzzle(), this.lead(this.target, 6), 3, 0.2, 0, MechConfig.ARTEMIS_LASER);
                break;
            }
            case LOOP_DASH_BOMBARDMENT: {
                this.twinDash(m, t, true);
                break;
            }
            case DASHES_AND_LASERS: {
                if (apollo) {
                    this.twinDash(m, t, false);
                    break;
                }
                this.move(m, this.offset(this.lead(this.target, 4), -this.radius(), -8.0, 4.0), 1.8);
                m.wrathFace(this.target.getEyePosition());
                int k = WrathRules.twinLocal(this.attack, t, false);
                if (k == 0) {
                    s.lock = this.lead(this.target, 5);
                }
                if (k >= 0 && k < 12) {
                    this.warn(m, 20, m.wrathMuzzle(), s.lock, 0);
                }
                if (!WrathRules.twinCoverShot(t)) break;
                this.fan(m, m.wrathMuzzle(), this.lead(this.target, 5), 5, 0.27, 0, MechConfig.ARTEMIS_LASER);
                break;
            }
            case CLOSE_SHOTS: {
                this.twinDash(m, t, false);
                int k = WrathRules.twinLocal(this.attack, t, apollo);
                if (k != 60 && k != 70 && k != 80) break;
                this.fan(m, m.wrathMuzzle(), this.lead(this.target, 3), 3, 0.18, apollo ? 1 : 0, apollo ? MechConfig.APOLLO_PLASMA : MechConfig.ARTEMIS_LASER);
                break;
            }
            case MACHINE_GUN_LASERS: {
                if (!apollo) {
                    this.move(m, this.offset(this.lead(this.target, 4), -this.radius(), Math.sin((double)t * 0.04) * 7.0, 4.0), 1.65);
                    m.wrathFace(this.target.getEyePosition());
                    if (t == 0) {
                        s.direction = WrathCombat.unit(this.target.getEyePosition().subtract(m.wrathMuzzle()), this.axis);
                    }
                    this.steer(s, this.target.getEyePosition().subtract(m.wrathMuzzle()), t < 32 ? 0.04 : 0.012);
                    if (t < 32) {
                        this.warn(m, 20, m.wrathMuzzle(), m.wrathMuzzle().add(s.direction.scale(70.0)), 0);
                    }
                    if (t < 32 || t >= 288 || t % 3 != 0) break;
                    this.fan(m, m.wrathMuzzle(), m.wrathMuzzle().add(s.direction.scale(50.0)), 3, 0.13, 0, MechConfig.ARTEMIS_LASER);
                    break;
                }
                this.twinDash(m, t, false);
                if (!s.contact || t % 8 != 0) break;
                this.plasma(m, m.wrathMuzzle(), 40);
                break;
            }
            case EXOTHERMAL_OVERLOAD: {
                int k = t % 170;
                if (apollo) {
                    this.twinDash(m, t, false);
                    break;
                }
                if (k == 0) {
                    s.lock = this.target.getEyePosition();
                    s.start = this.safe(this.offset(s.lock, -this.radius(), -14.0, 4.0));
                    s.direction = WrathCombat.unit(s.lock.subtract(s.start.add(0.0, 3.0, 0.0)), this.axis);
                }
                if (k < 60) {
                    this.move(m, s.start, 1.6);
                } else if (k < 140) {
                    this.move(m, s.start.add(this.side.scale((double)(k - 60) * 0.48)), 0.65);
                } else {
                    this.hover(m, t, Math.PI, 5.0);
                }
                m.wrathBeamAim(s.direction);
                m.wrathSync(this.attack, t, 2);
                if (k >= 20 && k < 140) {
                    this.beam(m, 20, m.wrathMuzzle(), s.direction, 0, MechConfig.ARTEMIS_SWEEP, k < 60, 0.42f);
                }
                if (k != 60) break;
                StormNetwork.attack((Entity)m, 1);
                break;
            }
        }
    }

    private void twinDash(MechEntity m, int t, boolean missiles) {
        boolean active;
        boolean apollo = m.variant() == 3;
        int k = WrathRules.twinLocal(this.attack, t, apollo);
        if (k < 0) {
            this.hover(m, t, apollo ? 0.0 : Math.PI, 4.0);
            return;
        }
        double sign = (apollo ? 1 : -1) * (WrathRules.twinRound(this.attack, t, apollo) % 2 == 0 ? 1 : -1);
        int fire = 36;
        int end = fire + 20;
        if (k < 12 || k >= end) {
            this.move(m, this.offset(this.lead(this.target, 4), -6.0, sign * this.radius(), 3.0 + Math.sin((double)t * 0.06) * 1.5), 2.2);
            m.wrathFace(this.target.getEyePosition());
        }
        active = k >= 12 && k < end && this.dash(m, k - 12, 24, 20, 3.55, (apollo ? MechConfig.APOLLO_DASH : MechConfig.ARTEMIS_DASH).on(), apollo ? 1 : 0) ? true : false;
        if (active && missiles && apollo && k % 10 == 0) {
            this.rocket(m, m.wrathMuzzle());
        }
        m.wrathSync(this.attack, t, active ? 1 : 0);
    }

    private void cage(MechEntity m, int t) {
        double r = Math.max(24.0, this.radius());
        if (m.variant() == 2) {
            double a = (double)t * 0.085;
            Vec3 point = this.origin.add(Math.cos(a) * r, 2.0 + Math.sin(a * 2.0) * 2.0, Math.sin(a) * r);
            this.move(m, point, 3.1);
            m.wrathFace(point.add(-Math.sin(a) * r, 0.0, Math.cos(a) * r));
            this.motion[2].bodyContact = WrathRules.bodyContact(this.attack, t);
        } else {
            this.move(m, this.offset(this.origin, -r * 0.55, Math.sin((double)t * 0.055) * 5.0, 7.0), 1.55);
            m.wrathFace(this.target.getEyePosition());
            for (int i = 0; i < 4; ++i) {
                int k = WrathRules.cageCannonLocal(t, i);
                if (k < 0) continue;
                Vec3 start = m.cannonAimOrigin(i);
                Motion s = this.motion[0];
                if (k < 8) {
                    s.cannon[i] = WrathCombat.unit(this.lead(this.target, 7).subtract(start), this.axis);
                }
                if (s.cannon[i] == null || !MechConfig.ARES_TESLA.on()) continue;
                m.wrathAimArm(i, s.cannon[i]);
                start = m.cannonPosition(i);
                Vec3 end = start.add(s.cannon[i].scale(r * 3.0));
                if (k < 24) {
                    this.warn(m, 10 + i, start, end, 2);
                }
                if (k < 24 || k >= 30) continue;
                ExoProjectileEntity.pulseBeam(m, 10 + i, start, end, k == 24);
            }
        }
    }

    private void turbo(MechEntity m, int t) {
        boolean active;
        if (m.variant() == 0) {
            MechEntity dragon = this.member(2);
            if (t < 40 && dragon != null) {
                this.move(m, dragon.position().add(this.side.scale(-8.0)).add(0.0, 10.0, 0.0), 2.0);
                m.wrathFace(dragon.wrathMuzzle());
                for (int i = 0; i < 4; ++i) {
                    this.chargeLink(m, i, dragon.wrathMuzzle());
                }
            } else {
                this.hover(m, t, Math.PI, 12.0);
            }
            return;
        }
        int k = WrathRules.turboLocal(t);
        if (k < 0) {
            this.hover(m, t, 0.0, 5.0);
            return;
        }
        if (k == 0) {
            this.effect(m, m.wrathMuzzle(), 3, 24, 4.0f, 2);
        }
        this.motion[2].bodyContact = active = this.dash(m, k, 24, 26, 3.8, MechConfig.DRAGON_DASH.on(), 2);
        if (active && k % 14 == 0) {
            this.mine(m, m.position().add(this.side.scale(8.0)), 40);
            this.mine(m, m.position().subtract(this.side.scale(8.0)), 40);
        }
        if (k >= 50) {
            this.hover(m, t, 0.0, 5.0);
        }
    }

    private void supercharge(MechEntity m, int t) {
        if (m.variant() == 0) {
            this.hover(m, t, Math.PI, 12.0);
            if (t < 60) {
                for (int i = 0; i < 4; ++i) {
                    MechEntity twin = this.member(i % 2 == 0 ? 1 : 3);
                    if (twin == null) continue;
                    this.chargeLink(m, i, twin.wrathMuzzle());
                }
            } else {
                int arm = t / 18 % 4;
                Vec3 start = this.armAim(m, arm, this.lead(this.target, 6));
                if (t % 18 < 12) {
                    this.warn(m, 10 + arm, start, this.lead(this.target, 6), 2);
                }
                if (t % 18 == 12) {
                    this.fan(m, start, this.lead(this.target, 6), 5, 0.32, 2, MechConfig.ARES_TESLA);
                }
            }
        } else if (t < 60) {
            this.hover(m, t, m.variant(), 6.0);
        } else if (m.variant() == 1) {
            this.hover(m, t, 1.0, 7.0);
            if (t % 22 == 0) {
                this.fan(m, m.wrathMuzzle(), this.target.getEyePosition(), 3, 0.2, 2, MechConfig.ARTEMIS_LASER);
            }
        } else {
            this.twinDash(m, t - 60, false);
            if (WrathRules.twinLocal(this.attack, t - 60, true) == 36 && this.motion[3].contact) {
                this.ring(m, m.wrathMuzzle(), 19, 2, 0.6, MechConfig.APOLLO_RING);
            }
        }
    }

    private void chase(MechEntity m, int t) {
        if (m.variant() == 0) {
            this.move(m, this.offset(this.target.position(), -18.0, 0.0, 14.0), 0.9);
            m.wrathFace(this.target.getEyePosition());
            int k = t % 70;
            Motion s = this.motion[0];
            for (int i = 0; i < 4; ++i) {
                Vec3 start = m.cannonAimOrigin(i);
                Vec3 lane = AresLaserRules.greenPoint(this.lead(this.target, 3), this.side, i);
                s.laserLocks[i] = AresLaserRules.greenLock(s.laserLocks[i], start, lane, k);
                this.beam(m, 10 + i, start, AresLaserRules.direction(start, s.laserLocks[i]), 1, MechConfig.ARES_PLASMA, k < 38, 0.5f);
            }
        } else {
            this.twinDash(m, t, false);
        }
    }

    private void holographic(MechEntity m, int t) {
        if (m.variant() == 2) {
            this.hover(m, t, 1.0, 7.0);
            return;
        }
        if (t >= 300) {
            this.hover(m, t, m.variant() == 3 ? 0.0 : Math.PI, 5.0);
            return;
        }
        int k = t % 100;
        if (k == 0) {
            Vec3 point = this.safe(this.offset(this.target.position(), 0.0, (double)(m.variant() == 3 ? 1 : -1) * this.radius(), 5.0));
            m.wrathTeleport(point);
            this.portal(m, m.wrathMuzzle(), 44, 4.0f, 2);
        }
        this.dash(m, k, 32, 24, 2.85, (m.variant() == 3 ? MechConfig.APOLLO_DASH : MechConfig.ARTEMIS_DASH).on(), 2);
        if (k >= 56) {
            this.hover(m, t, m.variant() == 3 ? 0.0 : Math.PI, 5.0);
        }
    }

    private void portals(MechEntity m, int t) {
        if (t >= 330) {
            this.hover(m, t, m.variant(), 8.0);
            return;
        }
        int k = t % 110;
        Motion s = this.motion[m.variant()];
        if (k == 0) {
            s.start = this.safe(this.offset(this.target.position(), -this.radius() - 12.0, 0.0, 5.0));
            if (m.variant() != 2) {
                s.start = s.start.add(this.side.scale(m.variant() == 1 ? -5.0 : 5.0));
            }
            if (m.variant() != 2) {
                this.portal(m, m.wrathMuzzle(), 24, 4.0f, 2);
                m.wrathTeleport(s.start);
                this.portal(m, m.wrathMuzzle(), 68, 4.0f, 2);
                Vec3 point = this.target.getEyePosition().add(this.side.scale(m.variant() == 1 ? -12.0 : 12.0));
                s.direction = WrathCombat.unit(point.subtract(m.wrathMuzzle()), this.axis);
                s.dashSpeed = m.wrathSpeed(3.2);
                s.end = m.wrathMuzzle().add(s.direction.scale(s.dashSpeed * 28.0));
            }
        }
        if (m.variant() == 2 && k < 16) {
            this.move(m, k < 6 ? s.start : m.position(), k < 6 ? 1.8 : 0.0);
            m.wrathFace(this.target.getEyePosition());
            return;
        }
        if (m.variant() == 2 && k == 16) {
            s.direction = WrathCombat.unit(this.lead(this.target, 4).subtract(m.wrathMuzzle()), this.axis);
            s.dashSpeed = m.wrathSpeed(3.2);
            this.portal(m, m.wrathMuzzle(), 40, 6.0f, 2);
        }
        if (k < 40) {
            m.wrathWarningAim(s.direction);
            s.end = m.wrathMuzzle().add(s.direction.scale(s.dashSpeed * 28.0));
            ExoProjectileEntity.dashPath(m, 60 + m.variant(), m.wrathMuzzle(), s.end, 2, (float)WrathGeometry.contactRadius(m.variant()), true);
        }
        if (k == 40 && m.variant() == 2) {
            this.fan(m, m.wrathMuzzle(), this.target.getEyePosition(), 8, 0.65, 1, MechConfig.APOLLO_PLASMA);
            this.rocket(m, m.wrathMuzzle().add(this.side.scale(6.0)));
            this.rocket(m, m.wrathMuzzle().subtract(this.side.scale(6.0)));
        }
        if (k >= 40 && k < 68) {
            double velocity = s.dashSpeed * WrathTactics.dashFactor(k - 40, 28);
            m.wrathBeamAim(s.direction);
            Vec3 from = m.wrathMuzzle();
            Vec3 to = from.add(s.direction.scale(velocity));
            BlockHitResult wall = m.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m));
            if (wall.getType() != HitResult.Type.MISS) {
                s.dashSpeed = 0.0;
                velocity = 0.0;
            }
            if (k == 40) {
                this.dashIgnition(m, from, 2);
            }
            s.start = from;
            m.wrathDash(s.direction.scale(velocity));
            m.wrathSync(this.attack, t, s.dashSpeed > 0.0 ? 1 : 0);
            ExoProjectileEntity.dashPath(m, 60 + m.variant(), from, m.wrathMuzzle(), 2, (float)WrathGeometry.contactRadius(m.variant()), false);
            boolean bl = s.dashSpeed > 0.0 && (m.variant() == 2 ? MechConfig.DRAGON_DASH : (m.variant() == 1 ? MechConfig.ARTEMIS_DASH : MechConfig.APOLLO_DASH)).on() ? true : (s.contact = false);
        }
        if (k >= 68) {
            this.hover(m, t, m.variant(), 8.0);
        }
    }

    private void flurry(MechEntity m, int t) {
        int k = t % 100;
        if (m.variant() == 0) {
            if (k < 26) {
                this.move(m, this.offset(this.target.position(), -15.0, 0.0, 16.0), 1.4);
            }
            if (k >= 26 && k < 62) {
                this.warn(m, 70, m.cannonPosition(0), m.cannonPosition(1), 4);
            }
            if (k >= 62 && k < 74 && MechConfig.ARES_SWEEP.on()) {
                this.move(m, this.offset(this.target.position(), -15.0, 0.0, 5.0), 1.5);
                ExoProjectileEntity.beam(m, 70, m.cannonPosition(0), m.cannonPosition(1), 4, MechConfig.ARES_SWEEP.damage(), 0.5f, false);
            }
            if (k >= 74) {
                this.move(m, this.offset(this.lead(this.target, 4), -15.0, Math.sin((double)t * 0.05) * 6.0, 12.0), 1.6);
            }
            m.wrathFace(this.target.getEyePosition());
        } else if (m.variant() == 2) {
            this.hover(m, t, 2.0, 8.0);
        } else {
            if (k == 0) {
                Vec3 point = this.safe(this.offset(this.target.position(), 0.0, (double)(m.variant() == 1 ? -1 : 1) * this.radius(), 5.0));
                m.wrathTeleport(point);
                this.effect(m, point, 3, 36, 3.0f, 2);
            }
            this.dash(m, k, 30, 22, 2.85, (m.variant() == 1 ? MechConfig.ARTEMIS_DASH : MechConfig.APOLLO_DASH).on(), m.variant() == 1 ? 0 : 1);
            if (k >= 52) {
                this.hover(m, t, m.variant() == 3 ? 0.0 : Math.PI, 5.0);
            }
            this.flurryTwinCover(m, t);
        }
    }

    private void flurryTwinCover(MechEntity m, int t) {
        MechConfig.Skill skill;
        int k = FlurryPressureRules.twinLocal(t, m.variant());
        MechConfig.Skill skill2 = skill = m.variant() == 1 ? MechConfig.ARTEMIS_LASER : MechConfig.APOLLO_PLASMA;
        if (k < 0 || !skill.on()) {
            return;
        }
        Motion state = this.motion[m.variant()];
        if (k == 0) {
            state.lock = this.lead(this.target, 5);
        }
        if (k < 12) {
            this.warn(m, 20, m.wrathMuzzle(), state.lock, m.variant() == 1 ? 0 : 1);
        }
        if (FlurryPressureRules.twinShot(t, m.variant())) {
            this.fan(m, m.wrathMuzzle(), state.lock, 7, 0.38, m.variant() == 1 ? 0 : 1, skill);
        }
    }

    private void flurrySegmentCover(MechEntity m, int t) {
        Vec3 start;
        int k = FlurryPressureRules.segmentLocal(t);
        MechConfig.Skill laser = MechConfig.DRAGON_SEGMENT;
        if (k < 0 || !laser.on()) {
            return;
        }
        if (k == 0) {
            this.segmentLocks.clear();
            double[] distances = new double[m.partCount()];
            boolean[] visible = new boolean[m.partCount()];
            Vec3 aim = this.lead(this.target, 5);
            for (int i = 0; i < m.partCount(); i += 4) {
                start = this.segment(m, i);
                distances[i] = start.distanceToSqr(this.target.getEyePosition());
                visible[i] = FlurryPressureRules.inRange(distances[i]) && this.clearPath(m, start, aim);
            }
            this.flurryEmitters = FlurryPressureRules.selectEmitters(distances, visible);
        }
        for (int i : this.flurryEmitters) {
            if (i < 0) continue;
            start = this.segment(m, i);
            if (!FlurryPressureRules.inRange(start.distanceToSqr(this.target.getEyePosition()))) {
                this.segmentLocks.remove(i);
                continue;
            }
            Vec3 lock = this.segmentLocks.get(i);
            if (k == 0 || lock != null && k < 16) {
                lock = this.lead(this.target, 5);
            }
            if (lock == null || !this.clearPath(m, start, lock)) {
                this.segmentLocks.remove(i);
                continue;
            }
            this.segmentLocks.put(i, lock);
            if (k < 24) {
                this.warn(m, 100 + i * 2, start, lock, 2);
            }
            if (!FlurryPressureRules.segmentShot(t)) continue;
            this.fan(m, start, lock, 5, 0.3, 2, laser);
        }
    }

    void tickSegments(MechEntity m) {
        int t = this.tick();
        if (t < 0 || this.target == null || !this.running()) {
            return;
        }
        if (this.attack == WrathAttack.EXO_FLURRY) {
            t %= this.attack.ticks;
        }
        if (t >= this.attack.ticks - 8) {
            return;
        }
        MechConfig.Skill laser = MechConfig.DRAGON_SEGMENT;
        if (this.attack == WrathAttack.EXO_FLURRY) {
            this.flurrySegmentCover(m, t);
        }
        if (this.attack == WrathAttack.PERPENDICULAR_BODY_LASERS && laser.on() && t < 200) {
            int k = t % 100;
            for (int i = 0; i < m.partCount(); i += 6) {
                Vec3 start = this.segment(m, i);
                if (start.distanceToSqr(this.target.getEyePosition()) > 6400.0) continue;
                Vec3 prior = i == 0 ? m.position() : m.part(i - 1).position();
                Vec3 tangent = WrathCombat.unit(prior.subtract(start), this.axis);
                Vec3 normal = WrathCombat.unit(tangent.cross(UP), this.side);
                if (k >= 20 && k < 60) {
                    this.warn(m, 100 + i * 2, start, start.add(normal.scale(40.0)), 2);
                    this.warn(m, 101 + i * 2, start, start.subtract(normal.scale(40.0)), 2);
                }
                if (k < 60 || k > 72 || k % 6 != 0 || i / 6 % 2 != k / 6 % 2) continue;
                this.shot(m, start, start.add(normal), 2, laser, 1.35);
                this.shot(m, start, start.subtract(normal), 2, laser, 1.35);
            }
        } else if (this.attack == WrathAttack.CONTINUOUS_LASER_BARRAGE && laser.on() && t < 240) {
            int k = t % 120;
            for (int i = 0; i < m.partCount(); i += 6) {
                int fire = 36 + i / 6 * 4;
                Vec3 start = this.segment(m, i);
                if (start.distanceToSqr(this.target.getEyePosition()) < 144.0 || start.distanceToSqr(this.target.getEyePosition()) > 6400.0) continue;
                if (k == fire - 28) {
                    this.motion[2].lock = this.target.getEyePosition();
                }
                Vec3 lock = this.segmentLocks.computeIfAbsent(i, key -> this.target.getEyePosition());
                if (k == fire - 28) {
                    lock = this.target.getEyePosition();
                    this.segmentLocks.put(i, lock);
                }
                if (k >= fire - 28 && k < fire) {
                    this.warn(m, 100 + i * 2, start, lock, 2);
                }
                if (k != fire && k != fire + 5 && k != fire + 10) continue;
                this.fan(m, start, lock, 3, 0.18, 2, laser);
            }
        } else if (this.attack == WrathAttack.MISSILE_LUNGES) {
            if (t % 100 >= 40 && t % 12 == 0) {
                int i = 6 + t / 12 * 8 % 80;
                this.rocket(m, this.segment(m, i).add(0.0, 3.0, 0.0));
            }
        } else if (this.attack == WrathAttack.MISSILE_TAIL_SNAPS) {
            Vec3 tail;
            if (t % 80 >= 40 && t % 80 < 64 && t % 8 == 0 && (tail = this.segment(m, 98)).distanceToSqr(this.target.getEyePosition()) > 144.0) {
                this.rocket(m, tail.add(this.side.scale(2.0)));
                this.rocket(m, tail.subtract(this.side.scale(2.0)));
            }
        } else if (this.attack == WrathAttack.MINE_BARRAGES || this.attack == WrathAttack.HOLOGRAPHIC_RUSH || this.attack == WrathAttack.EXO_FLURRY || this.attack == WrathAttack.EXO_ENERGY_BLAST) {
            int i;
            Vec3 start;
            int interval;
            int n = interval = this.attack == WrathAttack.EXO_FLURRY ? 40 : 24;
            if (t >= 36 && t % interval == 0 && (start = this.segment(m, i = 6 + t / interval * 8 % 84)).distanceToSqr(this.target.getEyePosition()) > 64.0 && start.distanceToSqr(this.target.getEyePosition()) < 4900.0) {
                this.mine(m, start, 60);
            }
        }
    }

    private void cycloneContact(MechEntity m, LivingEntity victim, Motion s, MechConfig.Skill skill) {
        Vec3 now = m.position().add(0.0, 7.0, 0.0);
        Vec3 old = s.start;
        if (WrathSweep.hits(victim.getBoundingBox(), old, now, this.tick(), (center, hit) -> m.level().clip(new ClipContext(center, hit, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)m)).getType() == HitResult.Type.MISS)) {
            victim.hurt(m.damageSources().mobAttack((LivingEntity)m), m.outgoingDamage(skill.damage()));
        }
    }

    private Vec3 segment(MechEntity m, int i) {
        return m.part(i).position().add(0.0, 0.875 * (double)m.modelScale() * (double)SiegeRules.tailScale(i), 0.0);
    }

    void contact(MechEntity m, LivingEntity victim) {
        MechConfig.Skill skill;
        if (!(this.running() && this.tick() >= 0 && m.active() && m.canDamageTarget(victim))) {
            return;
        }
        Motion s = this.motion[m.variant()];
        skill = m.variant() == 0 ? MechConfig.ARES_SWEEP : (m.variant() == 2 ? MechConfig.DRAGON_DASH : m.variant() == 1 ? MechConfig.ARTEMIS_DASH : MechConfig.APOLLO_DASH);
        if (s.contact && this.attack == WrathAttack.KATANA_CYCLONE_DASHES && skill.on()) {
            this.cycloneContact(m, victim, s, skill);
            return;
        }
        if (s.contact && skill.on()) {
            Vec3 now = m.wrathMuzzle();
            Vec3 old = s.start;
            double r = WrathGeometry.contactRadius(m.variant());
            if (victim.getBoundingBox().inflate(r).clip(old, now).isPresent() || victim.getBoundingBox().inflate(r).contains(now)) {
                victim.hurt(m.damageSources().mobAttack((LivingEntity)m), m.outgoingDamage(skill.damage()));
            }
        }
        if (s.bodyContact && m.variant() == 2 && MechConfig.DRAGON_BODY.on()) {
            for (int i = 0; i < m.partCount(); i += 3) {
                Vec3 now = this.segment(m, i);
                if (!m.wrathDangerousSegment(i)) continue;
                Vec3 old = now.add(m.part((int)i).xo - m.part(i).getX(), m.part((int)i).yo - m.part(i).getY(), m.part((int)i).zo - m.part(i).getZ());
                if (!victim.getBoundingBox().inflate(0.9).clip(old, now).isPresent() && !victim.getBoundingBox().inflate(0.9).contains(now)) continue;
                victim.hurt(m.damageSources().mobAttack((LivingEntity)m), m.outgoingDamage(MechConfig.DRAGON_BODY.damage()));
                break;
            }
        }
    }

    private static final class Motion {
        Vec3 lock = Vec3.ZERO;
        Vec3 direction = new Vec3(0.0, 0.0, 1.0);
        Vec3 start = Vec3.ZERO;
        Vec3 end = Vec3.ZERO;
        final Vec3[] cannon = new Vec3[4];
        final Vec3[] laserLocks = new Vec3[4];
        double dashSpeed;
        Vec3 detour = Vec3.ZERO;
        int detourTicks;
        boolean contact;
        boolean bodyContact;

        private Motion() {
        }

        void clear() {
            this.lock = Vec3.ZERO;
            Arrays.fill(this.cannon, null);
            Arrays.fill(this.laserLocks, null);
            this.bodyContact = false;
            this.contact = false;
            this.dashSpeed = 0.0;
            this.detour = Vec3.ZERO;
            this.detourTicks = 0;
        }
    }
}

