package com.groid.cinematics.added.devourer.entity.boss.goals;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import com.groid.cinematics.added.devourer.entity.projectile.DogFireballEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import com.groid.cinematics.added.devourer.laser.LaserPatternLibrary;
import com.groid.cinematics.added.devourer.laser.LaserPatternSpec;
import com.groid.cinematics.added.devourer.network.ClientboundPhase2Packet;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class DevourerPhaseGoal
extends Goal {
    private static final int PASSIVE_DURATION_TICKS = 300;
    private static final int AGGRESSIVE_DURATION_TICKS = 300;
    private static final double FORCE_AGGRESSIVE_DISTANCE = 150.0;
    private static final double COMMIT_ENTER_RADII = 2.0;
    private static final double COMMIT_EXIT_RADII = 3.0;
    private static final double[] SPEED_THRESHOLDS = new double[]{0.92, 0.84, 0.76, 0.68};
    private static final double SPEED_STEP_MULTIPLIER = 0.15;
    private static final double ENRAGE_HEALTH_THRESHOLD = 0.3;
    private static final double COMMIT_SNAP_TURN_RATE_DEG = 45.0;
    private static final int CHARGE_LOCK_TICKS = 8;
    private static final double CHARGE_LOCK_SPEED_MULT = 0.5;
    private static final double MAX_LEAD_TICKS = 30.0;
    private static final double LASER_UNLOCK_HEALTH = 0.9;
    private static final int LASER_DURATION_CAP_TICKS = 500;
    private static final int LASER_EXIT_LINGER_TICKS = 25;
    private static final int LASER_APPROACH_TIMEOUT_TICKS = 60;
    private static final double LASER_ORBIT_RADIUS = 20.0;
    private static final double LASER_ORBIT_SPEED = 2.8;
    private static final double LASER_APPROACH_TURN_RATE_DEG = 25.0;
    private static final double LASER_CENTER_LERP = 0.05;
    private static final double LASER_PRECESSION_DEG_PER_TICK = 2.0;
    private static final double LASER_CONTAINMENT_START_FRACTION = 0.7;
    private static final double LASER_CONTAINMENT_PUSH = 0.8;
    private static final double LASER_CONTAINMENT_HARD_PULL = 0.5;
    private static final double ENRAGE_TEMPO = 0.75;
    private static final int LASER_FIRST_VOLLEY_TICK = 20;
    private static final float LASER_DECEPTIVE_TELEGRAPH_MULT = 1.5f;
    private static final int LASER_DECEPTIVE_RECOVERY_TICKS = 20;
    private static final float TRIPLE_TELEGRAPH_MULT = 1.9f;
    private static final double P2_TEMPO = 0.8;
    private static final float BIG_LASER_RADIUS = 4.0f;
    private static final double P2_PASSIVE_TURN_MULT = 1.6;
    private static final double P2_LUNGE_TRACK_DEG = 7.0;
    private static final int SURGE_MAX_TICKS = 32;
    private static final int WEAVE_TICKS = 18;
    private static final double WEAVE_OFFSET = 24.0;
    private static final double MAELSTROM_HEALTH = 0.25;
    private static final int MAELSTROM_LUNGES = 5;
    private static final double MAELSTROM_TUCK_SPEED = 13.0;
    private static final double MAELSTROM_TUCK_RADIUS = 5.0;
    private static final int MAELSTROM_TUCK_TIMEOUT = 55;
    private static final double MAELSTROM_DIVE_SPEED_MULT = 1.4;
    private static final double MAELSTROM_EXIT_DISTANCE = 30.0;
    private static final double MAELSTROM_EXIT_HEIGHT = 10.0;
    private static final double MAELSTROM_DIVE_DISTANCE = 55.0;
    private static final int MAELSTROM_DIVE_CAP_TICKS = 40;
    private static final int MAELSTROM_RING_OUTER = 18;
    private static final int MAELSTROM_RING_INNER = 12;
    private static final int MAELSTROM_AIMED_FAN = 7;
    private static final int DEATH_DURATION = 200;
    private static final int DEATH_DISINTEGRATE_TICKS = 168;
    private static final double DEATH_DISINTEGRATE_EASE = 2.2;
    private static final int DEATH_STILL_AT = 172;
    private static final int DEATH_FLASH_AT = 182;
    private static final int DEATH_FUNERAL_AT = 188;
    private static final double DEATH_SLOWDOWN = 0.95;
    private static final double MIN_DEATH_SPEED = 0.05;
    private static final int DEATH_MAX_BREAKS_PER_TICK = 5;
    private static final int INTRO_CIRCLE_TICKS = 110;
    private static final double INTRO_DESCENT_SPEED = 0.65;
    private static final double INTRO_TURN_RATE_DEG = 6.0;
    private static final double INTRO_ARRIVE_EPS = 1.0;
    private static final double INTRO_HOVER_ABOVE = 22.0;
    private static final double INTRO_CIRCLE_RADIUS = 26.0;
    private static final double INTRO_CIRCLE_HEIGHT = 16.0;
    private static final double INTRO_CIRCLE_SPEED = 2.6;
    private static final double PHASE2_HEALTH = 0.65;
    private static final double VORTEX_HEIGHT = 45.0;
    private static final int OPENING_TICKS = 30;
    private static final int OPENING_TIMEOUT_TICKS = 110;
    private static final double APPROACH_DEPTH = 30.0;
    private static final double APPROACH_ARRIVE_RADIUS = 7.0;
    private static final double DIVE_SPEED = 2.6;
    private static final double DIVE_TURN_RATE_DEG = 20.0;
    private static final double VORTEX_ARRIVE_RADIUS = 4.0;
    private static final double CONSUME_CIRCLE_RADIUS = 2.0;
    private static final double CONSUME_CIRCLE_SPEED = 3.5;
    private static final double VORTEX_CONSUME_RADIUS = 7.0;
    private static final int CONSUME_TIMEOUT_TICKS = 300;
    private static final double DEPART_SPEED_MULT = 0.8;
    private static final int MUSIC_AT = 1;
    private static final int CRACK1_AT = 110;
    private static final int CRACK2_AT = 130;
    private static final int CRACK3_AT = 170;
    private static final int UNLEASH_AT = 188;
    private static final double PHASE2_PACKET_RANGE = 256.0;
    private static final int FAN_COLS = 6;
    private static final int FAN_ROWS = 3;
    private static final double FAN_SPREAD_DEG = 70.0;
    private static final double FAN_SPREAD_V_DEG = 30.0;
    private static final double FAN_SPEED_MULT = 1.1;
    private final DevourerHeadEntity head;
    private int phaseTicks = 0;
    private ChargeState chargeState = ChargeState.STEER;
    @Nullable
    private LaserPatternSpec lastPattern;
    private int lockTicksLeft = 0;
    private int surgeTicks = 0;
    private int weaveTicks = 0;
    @Nullable
    private Vec3 weaveDir = null;
    private TransitionStage transitionStage = TransitionStage.OPENING;
    private int transitionTicks = 0;
    private double consumeAngle = 0.0;
    private int consumeTicks = 0;
    private boolean departureStarted = false;
    private boolean maelstromLast = false;
    private int maelstromLunge = 0;
    private boolean maelstromTucking = false;
    private boolean maelstromDiving = false;
    private int maelstromStageTicks = 0;
    @Nullable
    private Vec3 maelstromRift = null;
    private int introTicks = 0;
    private boolean introDescended = false;
    private int introCircleTicks = 0;
    private double introOrbitAngle = 0.0;
    private DevourStage devourStage = DevourStage.SWOOP;
    private int devourTicks = 0;
    private int devourReelTicks = 0;
    @Nullable
    private Vec3 devourRift = null;
    private int deathTicks = 0;
    private int deathInitialSegments = 0;
    private boolean eulogyStarted = false;
    private Vec3 commitDir = null;
    private boolean laserApproaching = false;
    private int laserApproachTicks = 0;
    private int laserOrbitTicks = 0;
    private double laserTheta = 0.0;
    private double laserPhi = 0.0;
    @Nullable
    private Vec3 laserCenter = null;
    private int laserVolleyIndex = 0;
    private int laserNextVolleyTick = 0;
    private static final double DEVOUR_DIVE_SPEED = 3.8;
    private static final double DEVOUR_RETREAT_SPEED = 1.6;
    private static final double DEVOUR_TURN_DEG = 14.0;
    private static final double DEVOUR_ARRIVE_RADIUS = 7.0;
    private static final int DEVOUR_REEL_TICKS = 60;
    private static final int DEVOUR_RIFT_REFRESH_TICKS = 45;
    private static final int DEVOUR_MAX_TICKS = 500;
    private static final double IDLE_SEEK_RANGE = 512.0;
    private static final double IDLE_SPEED_MULT = 0.7;

    private void setChargeState(ChargeState state) {
        this.setChargeState(state, true);
    }

    private void setChargeState(ChargeState state, boolean telegraph) {
        this.chargeState = state;
        this.head.setChargeTell(switch (state) {
            case STEER -> DevourerHeadEntity.ChargeTell.NONE;
            case LOCK -> {
                if (telegraph) {
                    yield DevourerHeadEntity.ChargeTell.LOCK;
                }
                yield DevourerHeadEntity.ChargeTell.NONE;
            }
            case SURGE -> telegraph ? DevourerHeadEntity.ChargeTell.SURGE : DevourerHeadEntity.ChargeTell.NONE;
        });
    }

    public DevourerPhaseGoal(DevourerHeadEntity head) {
        this.head = head;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        return true;
    }

    public boolean canContinueToUse() {
        return true;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        if (this.head.getPhase() == DevourerPhase.DEVOUR) {
            this.tickDevour();
            return;
        }
        this.checkEnrage();
        LivingEntity target = this.head.getTarget();
        DevourerPhase phase = this.head.getPhase();
        if (!this.eulogyStarted && this.head.isPhaseTwo() && phase != DevourerPhase.DYING && this.head.getHealth() <= this.head.getMaxHealth() * 0.05f) {
            this.eulogyStarted = true;
            this.broadcastPhase2((byte)14, this.head.position());
        }
        if (phase == DevourerPhase.DYING) {
            this.tickDying(target);
            return;
        }
        if (phase != DevourerPhase.TRANSITION && phase != DevourerPhase.IDLE && !this.head.isPhaseTwo() && (double)(this.head.getHealth() / this.head.getMaxHealth()) <= 0.65) {
            this.beginTransition(target);
            return;
        }
        switch (phase) {
            case IDLE: {
                this.tickIdle(target);
                break;
            }
            case PASSIVE: {
                this.tickPassive(target);
                break;
            }
            case AGGRESSIVE: {
                this.tickAggressive(target);
                break;
            }
            case LASER: {
                this.tickLaser(target);
                break;
            }
            case TRANSITION: {
                this.tickTransition(target);
                break;
            }
            case MAELSTROM: {
                this.tickMaelstrom(target);
                break;
            }
            case INTRO: {
                this.tickIntro(target);
                break;
            }
            case DYING: {
                this.tickDying(target);
                break;
            }
            case DEPARTING: {
                this.tickDeparting();
            }
        }
    }

    private void tickDeparting() {
        if (!this.departureStarted) {
            this.departureStarted = true;
            Vec3 opened = this.head.position().add(0.0, 45.0, 0.0);
            this.head.setVortexPos(opened);
            this.transitionStage = TransitionStage.OPENING;
            this.transitionTicks = 0;
            this.consumeTicks = 0;
            this.head.level().playSound(null, BlockPos.containing((Position)opened), (SoundEvent)ModSounds.RIFT_OPEN.get(), SoundSource.HOSTILE, 10.0f, 0.85f);
            this.broadcastPhase2((byte)0, opened, Double.MAX_VALUE);
            return;
        }
        Vec3 vortex = this.head.getVortexPos();
        switch (this.transitionStage) {
            case OPENING: {
                boolean inPosition;
                Vec3 staging = vortex.add(0.0, -30.0, 0.0);
                this.steer(staging, 2.08, 20.0);
                ++this.transitionTicks;
                boolean bl = inPosition = this.head.position().distanceToSqr(staging) < 49.0;
                if ((this.transitionTicks < 30 || !inPosition) && this.transitionTicks < 110) break;
                this.transitionTicks = 0;
                this.transitionStage = TransitionStage.DIVE;
                break;
            }
            case DIVE: {
                this.steer(vortex, 2.08, 20.0);
                if (!(this.head.position().distanceToSqr(vortex) < 16.0)) break;
                this.transitionStage = TransitionStage.CONSUME;
                Vec3 rel = this.head.position().subtract(vortex);
                this.consumeAngle = Math.atan2(rel.z, rel.x);
                this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.RIFT_TELEPORT.get(), SoundSource.HOSTILE, 10.0f, 0.9f);
                this.broadcastPhase2((byte)1, vortex, Double.MAX_VALUE);
                break;
            }
            default: {
                boolean tailIn;
                this.tickConsumeCircle(vortex);
                ++this.consumeTicks;
                Entity tail = this.head.getTailEntity();
                boolean bl = tailIn = tail == null || tail.position().distanceToSqr(vortex) < 49.0;
                if (!tailIn && this.consumeTicks < 300) break;
                this.broadcastPhase2((byte)2, vortex, Double.MAX_VALUE);
                this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 10.0f, 0.8f);
                this.broadcastPhase2((byte)19, vortex, Double.MAX_VALUE);
                this.head.finishDeparture();
            }
        }
    }

    private void tickIntro(@Nullable LivingEntity target) {
        Vec3 focusPos;
        ++this.introTicks;
        LivingEntity focus = target != null ? target : this.head.level().getNearestPlayer((Entity)this.head, 256.0);
        Vec3 vec3 = focusPos = focus != null ? focus.position() : new Vec3(this.head.getX(), this.head.getY() - 60.0, this.head.getZ());
        if (!this.introDescended) {
            double hoverY = focusPos.y + 22.0;
            if (this.head.getY() > hoverY + 1.0) {
                double entryAngle = Math.atan2(this.head.getZ() - focusPos.z, this.head.getX() - focusPos.x);
                Vec3 ringEntry = focusPos.add(Math.cos(entryAngle) * 26.0, 16.0, Math.sin(entryAngle) * 26.0);
                this.steer(ringEntry, 0.65, 6.0);
                return;
            }
            this.introDescended = true;
            this.introCircleTicks = 0;
            this.introOrbitAngle = Math.atan2(this.head.getZ() - focusPos.z, this.head.getX() - focusPos.x);
        }
        if (this.introCircleTicks < 110) {
            ++this.introCircleTicks;
            this.introOrbitAngle += 0.1;
            Vec3 ringPoint = focusPos.add(Math.cos(this.introOrbitAngle) * 26.0, 16.0, Math.sin(this.introOrbitAngle) * 26.0);
            Vec3 toPoint = ringPoint.subtract(this.head.position());
            double cap = 3.9000000000000004;
            Vec3 vel = toPoint.length() > cap ? toPoint.normalize().scale(cap) : toPoint;
            this.head.setDeltaMovement(vel);
            if (vel.lengthSqr() > 1.0E-6) {
                this.faceAlong(vel.normalize());
            }
            return;
        }
        this.head.broadcastIntro((byte)18, this.head.position());
        this.transitionTo(target != null ? DevourerPhase.PASSIVE : DevourerPhase.IDLE);
    }

    private void tickDevour() {
        ++this.devourTicks;
        if (this.devourTicks > 500) {
            this.endDevour();
            return;
        }
        if (this.devourRift == null) {
            this.devourRift = this.head.position();
            this.broadcastPhase2((byte)9, this.devourRift);
            this.head.level().playSound(null, BlockPos.containing((Position)this.devourRift), (SoundEvent)ModSounds.RIFT_TELEPORT.get(), SoundSource.HOSTILE, 10.0f, 0.85f);
        } else if (this.devourTicks % 45 == 0) {
            this.broadcastPhase2((byte)9, this.devourRift);
        }
        Entity prey = this.resolveDevourPrey();
        Vec3 eat = this.head.getDevourEatPos();
        switch (this.devourStage) {
            case SWOOP: {
                this.steer(eat, 3.8, 14.0);
                if (!(this.head.position().distanceToSqr(eat) <= 49.0)) break;
                this.fireDevourBeat(eat);
                this.hideDevouredDragon(prey);
                this.devourStage = DevourStage.CARRY;
                break;
            }
            case CARRY: {
                this.steer(this.devourRift, 1.6, 14.0);
                if (!(this.head.position().distanceToSqr(this.devourRift) <= 49.0)) break;
                this.devourStage = DevourStage.REEL;
                this.devourReelTicks = 0;
                break;
            }
            case REEL: {
                this.tickConsumeCircle(this.devourRift, 13.0, 5.0);
                if (++this.devourReelTicks < 60) break;
                this.endDevour();
            }
        }
    }

    @Nullable
    private Entity resolveDevourPrey() {
        Level level;
        UUID id = this.head.getDevourPreyId();
        if (id == null || !((level = this.head.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        return level2.getEntity(id);
    }

    private void hideDevouredDragon(@Nullable Entity prey) {
        Level level;
        if (prey == null || !((level = this.head.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        level2.getChunkSource().broadcastAndSend(prey, (Packet)new ClientboundRemoveEntitiesPacket(new int[]{prey.getId()}));
    }

    private void fireDevourBeat(Vec3 eat) {
        this.broadcastPhase2((byte)16, eat);
        this.head.level().playSound(null, BlockPos.containing((Position)eat), (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 12.0f, 0.75f);
        this.head.level().playSound(null, BlockPos.containing((Position)eat), (SoundEvent)ModSounds.SPAWN.get(), SoundSource.HOSTILE, 11.0f, 0.9f);
        this.head.level().broadcastEntityEvent((Entity)this.head, (byte)61);
        if (this.head.isDevourFirstKill()) {
            this.sendDevourNameFlash();
        }
    }

    private void endDevour() {
        if (this.devourRift != null) {
            this.broadcastPhase2((byte)15, this.devourRift);
        }
        this.head.discard();
    }

    private void sendDevourNameFlash() {
        MutableComponent title = Component.translatable((String)"dog.devour.flash.title").withStyle(new ChatFormatting[]{ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD});
        MutableComponent sub = Component.translatable((String)"dog.devour.flash.subtitle").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC});
        for (ServerPlayer player : ((ServerLevel)this.head.level()).players()) {
            if (!(player.distanceToSqr((Entity)this.head) <= 40000.0)) continue;
            player.connection.send((Packet)new ClientboundSetTitlesAnimationPacket(10, 70, 25));
            player.connection.send((Packet)new ClientboundSetTitleTextPacket((Component)title));
            player.connection.send((Packet)new ClientboundSetSubtitleTextPacket((Component)sub));
        }
    }

    private void checkEnrage() {
        if (!this.head.isEnraged() && (double)(this.head.getHealth() / this.head.getMaxHealth()) <= 0.3) {
            this.head.setEnraged(true);
        }
    }

    private double tempo() {
        double tempo;
        double d = tempo = this.head.isEnraged() ? 0.75 : 1.0;
        if (this.head.isPhaseTwo()) {
            tempo *= 0.8;
        }
        return tempo;
    }

    private void tickIdle(LivingEntity target) {
        if (target != null) {
            this.transitionTo(DevourerPhase.PASSIVE);
            return;
        }
        Player nearest = this.head.level().getNearestPlayer((Entity)this.head, 512.0);
        if (nearest != null) {
            this.steer(nearest.position(), (Double)DogConfig.COMMON.passiveSpeed.get() * 0.7, (Double)DogConfig.COMMON.passiveTurnRateDeg.get());
            return;
        }
        double floorY = this.preferredFloorY((Double)DogConfig.COMMON.groundClearance.get());
        if (this.head.getY() < floorY) {
            this.steer(new Vec3(this.head.getX(), floorY, this.head.getZ()), (Double)DogConfig.COMMON.passiveSpeed.get() * 0.7, (Double)DogConfig.COMMON.passiveTurnRateDeg.get());
        }
    }

    private void tickPassive(LivingEntity target) {
        boolean tooFar;
        if (target == null) {
            this.transitionTo(DevourerPhase.IDLE);
            return;
        }
        double turnRate = (Double)DogConfig.COMMON.passiveTurnRateDeg.get();
        if (this.head.isPhaseTwo()) {
            turnRate *= 1.6;
        }
        this.steerWithCommit(target, this.currentSpeed((Double)DogConfig.COMMON.passiveSpeed.get()), turnRate, false);
        ++this.phaseTicks;
        this.tickFireballs(target);
        boolean bl = tooFar = this.head.distanceToSqr((Entity)target) > 22500.0;
        if (tooFar || this.phaseTicks >= (int)(300.0 * this.tempo())) {
            this.transitionTo(DevourerPhase.AGGRESSIVE);
        }
    }

    private void tickFireballs(LivingEntity target) {
        DogConfig.Common config = DogConfig.COMMON;
        if ((double)this.head.getHealth() > (double)this.head.getMaxHealth() * (Double)config.fireballHealthThreshold.get()) {
            return;
        }
        int interval = (int)((double)((Integer)config.fireballIntervalTicks.get()).intValue() * this.tempo());
        if (this.phaseTicks % Math.max(1, interval) != 0) {
            return;
        }
        ServerLevel level = (ServerLevel)this.head.level();
        Vec3 heading = this.head.getDeltaMovement();
        if (heading.lengthSqr() < 1.0E-4) {
            heading = target.getEyePosition().subtract(this.head.position());
        }
        double speed = (Double)config.fireballSpeed.get();
        Vec3 mouth = this.head.position().add(heading.normalize().scale(4.0));
        Vec3 aim = this.predictAim(target, speed).subtract(mouth).normalize();
        int wings = this.head.isPhaseTwo() ? 1 : 0;
        Vec3 side = aim.cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 1.0E-6) {
            side = aim.cross(new Vec3(1.0, 0.0, 0.0));
        }
        side = side.normalize();
        for (int i = -wings; i <= wings; ++i) {
            double angle = Math.toRadians((double)i * 10.0);
            Vec3 shot = aim.scale(Math.cos(angle)).add(side.scale(Math.sin(angle))).normalize();
            DogFireballEntity fireball = (DogFireballEntity)((EntityType)ModEntities.FIREBALL.get()).create((Level)level);
            if (fireball == null) continue;
            fireball.setOwner((Entity)this.head);
            fireball.setPos(mouth.add(shot.scale(1.5)));
            fireball.setDeltaMovement(shot.scale(speed));
            level.addFreshEntity((Entity)fireball);
        }
        level.playSound(null, this.head.blockPosition(), (SoundEvent)ModSounds.FIREBALL.get(), SoundSource.HOSTILE, 6.0f, 1.0f);
    }

    private void tickAggressive(LivingEntity target) {
        if (target == null) {
            this.transitionTo(DevourerPhase.IDLE);
            return;
        }
        this.steerWithCommit(target, this.currentSpeed((Double)DogConfig.COMMON.aggressiveSpeed.get()), (Double)DogConfig.COMMON.aggressiveTurnRateDeg.get(), true);
        ++this.phaseTicks;
        if (this.phaseTicks >= (int)(300.0 * this.tempo())) {
            double healthFraction = this.head.getHealth() / this.head.getMaxHealth();
            if (this.head.isPhaseTwo() && healthFraction <= 0.25 && !this.maelstromLast) {
                this.maelstromLast = true;
                this.transitionTo(DevourerPhase.MAELSTROM);
            } else if (healthFraction <= 0.9) {
                this.maelstromLast = false;
                this.transitionTo(DevourerPhase.LASER);
            } else {
                this.transitionTo(DevourerPhase.PASSIVE);
            }
        }
    }

    private void tickLaser(LivingEntity target) {
        boolean volleysDone;
        if (target == null) {
            this.transitionTo(DevourerPhase.IDLE);
            return;
        }
        double tempo = this.tempo();
        if (this.laserCenter == null) {
            this.laserCenter = this.liftOrbitCentre(target.position());
            this.laserPhi = this.head.getRandom().nextDouble() * Math.PI * 2.0;
            this.laserApproaching = true;
        }
        Vec3 u = new Vec3(Math.cos(this.laserPhi), 0.0, Math.sin(this.laserPhi));
        Vec3 v = new Vec3(0.0, 1.0, 0.0);
        if (this.laserApproaching) {
            boolean arrived;
            Vec3 rel = this.head.position().subtract(this.laserCenter);
            Vec3 planar = u.scale(rel.dot(u)).add(v.scale(rel.dot(v)));
            if (planar.lengthSqr() < 1.0E-6) {
                planar = u;
            }
            Vec3 nearestOrbitPoint = this.laserCenter.add(planar.normalize().scale(20.0));
            this.steer(nearestOrbitPoint, 2.8, 25.0);
            ++this.laserApproachTicks;
            boolean bl = arrived = this.head.position().distanceToSqr(nearestOrbitPoint) < 16.0;
            if (arrived || this.laserApproachTicks >= 60) {
                this.laserTheta = Math.atan2(rel.dot(v), rel.dot(u));
                this.laserApproaching = false;
                this.laserOrbitTicks = 0;
                this.laserNextVolleyTick = (int)(20.0 * tempo);
            }
            return;
        }
        ++this.laserOrbitTicks;
        this.laserCenter = this.liftOrbitCentre(this.laserCenter.lerp(target.position(), 0.05));
        this.laserPhi += Math.toRadians(2.0);
        this.laserTheta += 0.13999999999999999;
        u = new Vec3(Math.cos(this.laserPhi), 0.0, Math.sin(this.laserPhi));
        Vec3 newPos = this.laserCenter.add(u.scale(Math.cos(this.laserTheta) * 20.0).add(v.scale(Math.sin(this.laserTheta) * 20.0)));
        Vec3 delta = newPos.subtract(this.head.position());
        this.head.setDeltaMovement(delta);
        if (delta.lengthSqr() > 1.0E-6) {
            this.faceAlong(delta.normalize());
        }
        this.containTarget(target);
        if (this.laserVolleyIndex < (Integer)DogConfig.COMMON.laserVolleyCount.get() && this.laserOrbitTicks >= this.laserNextVolleyTick) {
            boolean desperate = this.head.isPhaseTwo() && (double)(this.head.getHealth() / this.head.getMaxHealth()) <= 0.25;
            boolean deceptive = !desperate && this.head.getRandom().nextFloat() < ((Double)DogConfig.COMMON.laserDeceptiveChance.get()).floatValue();
            int telegraph = (int)((double)((float)((Integer)DogConfig.COMMON.laserTelegraphTicks.get()).intValue() * (desperate ? 1.9f : (deceptive ? 1.5f : 1.0f))) * tempo);
            DogLaserVolleyEntity volley = this.spawnVolley(target, telegraph, deceptive);
            ++this.laserVolleyIndex;
            int finalBurstStart = volley != null ? volley.getFinalBurstStartTicks() : telegraph;
            int gap = (int)((double)((Integer)DogConfig.COMMON.laserFireToNextGapTicks.get()).intValue() * tempo) + (deceptive ? (int)(20.0 * tempo) : 0);
            this.laserNextVolleyTick = this.laserOrbitTicks + finalBurstStart + gap;
        }
        boolean bl = volleysDone = this.laserVolleyIndex >= (Integer)DogConfig.COMMON.laserVolleyCount.get() && this.laserOrbitTicks >= this.laserNextVolleyTick + 25;
        if (volleysDone || this.laserOrbitTicks >= (int)(500.0 * tempo)) {
            this.transitionTo(DevourerPhase.PASSIVE);
        }
    }

    private void tickMaelstrom(@Nullable LivingEntity target) {
        if (target == null) {
            this.transitionTo(DevourerPhase.IDLE);
            return;
        }
        ++this.maelstromStageTicks;
        if (this.maelstromTucking) {
            this.tickMaelstromTuck(target);
        } else if (this.maelstromDiving) {
            this.tickMaelstromDive(target);
        } else {
            this.beginMaelstromTuck();
        }
    }

    private void beginMaelstromTuck() {
        this.maelstromRift = this.head.position();
        this.broadcastPhase2((byte)9, this.maelstromRift);
        this.head.level().playSound(null, BlockPos.containing((Position)this.maelstromRift), (SoundEvent)ModSounds.RIFT_TELEPORT.get(), SoundSource.HOSTILE, 9.0f, 0.9f);
        this.consumeAngle = 0.0;
        this.maelstromTucking = true;
        this.maelstromStageTicks = 0;
    }

    private void tickMaelstromTuck(LivingEntity target) {
        boolean tailIn;
        if (this.maelstromRift == null) {
            this.maelstromTucking = false;
            return;
        }
        this.tickConsumeCircle(this.maelstromRift, 13.0, 5.0);
        Entity tail = this.head.getTailEntity();
        boolean bl = tailIn = tail == null || tail.position().distanceToSqr(this.maelstromRift) < 49.0;
        if (!tailIn && this.maelstromStageTicks < 55) {
            return;
        }
        double angle = this.head.getRandom().nextDouble() * Math.PI * 2.0;
        Vec3 exit = target.getEyePosition().add(Math.cos(angle) * 30.0, 10.0, Math.sin(angle) * 30.0);
        Vec3 dive = target.getEyePosition().subtract(exit).normalize();
        this.broadcastPhase2((byte)9, exit);
        this.head.moveTo(exit.x, exit.y, exit.z, this.head.getYRot(), this.head.getXRot());
        this.faceAlong(dive);
        this.head.pullBodyThrough(exit);
        this.head.level().playSound(null, BlockPos.containing((Position)exit), (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 9.0f, 1.05f);
        this.head.level().broadcastEntityEvent((Entity)this.head, (byte)61);
        this.spawnMaelstromBarrage(exit, dive, target);
        this.commitDir = dive;
        double speed = this.currentSpeed((Double)DogConfig.COMMON.aggressiveSpeed.get()) * (Double)DogConfig.COMMON.surgeSpeedMultiplier.get() * 1.4;
        this.head.setDeltaMovement(dive.scale(speed));
        this.faceAlong(dive);
        this.maelstromRift = exit;
        this.maelstromTucking = false;
        this.maelstromDiving = true;
        this.maelstromStageTicks = 0;
    }

    private void tickMaelstromDive(LivingEntity target) {
        boolean past;
        Vec3 aim;
        if (this.commitDir != null && (aim = target.getEyePosition().subtract(this.head.position())).lengthSqr() > 1.0E-6) {
            this.commitDir = DevourerPhaseGoal.bendToward(this.commitDir, aim.normalize(), 7.0);
        }
        this.driveAlongCommit(this.currentSpeed((Double)DogConfig.COMMON.aggressiveSpeed.get()) * (Double)DogConfig.COMMON.surgeSpeedMultiplier.get() * 1.4);
        if (this.head.tickCount % 3 == 0) {
            this.head.level().broadcastEntityEvent((Entity)this.head, (byte)62);
        }
        boolean bl = past = this.maelstromRift != null && this.head.position().distanceToSqr(this.maelstromRift) > 3025.0;
        if (past || this.maelstromStageTicks >= 40) {
            ++this.maelstromLunge;
            this.maelstromDiving = false;
            this.maelstromRift = null;
            this.commitDir = null;
            if (this.maelstromLunge >= 5) {
                this.transitionTo(DevourerPhase.PASSIVE);
            }
        }
    }

    private void spawnMaelstromBarrage(Vec3 rift, Vec3 dive, LivingEntity target) {
        ServerLevel level = (ServerLevel)this.head.level();
        Vec3 side = dive.cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 1.0E-6) {
            side = dive.cross(new Vec3(1.0, 0.0, 0.0));
        }
        side = side.normalize();
        Vec3 up = side.cross(dive).normalize();
        double speed = (Double)DogConfig.COMMON.fireballSpeed.get();
        this.spawnFireballRingAt(rift, dive, side, up, 18, 0.0, 0.62, speed);
        this.spawnFireballRingAt(rift, dive, side, up, 12, 0.2617993877991494, 0.42, speed);
        Vec3 aim = this.predictAim(target, speed).subtract(rift).normalize();
        for (int i = 0; i < 7; ++i) {
            double a = Math.toRadians(-24.0 + 48.0 * (double)i / 6.0);
            Vec3 shot = aim.scale(Math.cos(a)).add(side.scale(Math.sin(a))).normalize();
            this.spawnFireball(level, rift.add(shot.scale(3.0)), shot.scale(speed * 1.1));
        }
        level.playSound(null, BlockPos.containing((Position)rift), (SoundEvent)ModSounds.FIREBALL.get(), SoundSource.HOSTILE, 8.0f, 0.85f);
    }

    private void spawnFireballRingAt(Vec3 rift, Vec3 dive, Vec3 side, Vec3 up, int count, double phase, double radialMix, double speed) {
        ServerLevel level = (ServerLevel)this.head.level();
        for (int i = 0; i < count; ++i) {
            double angle = phase + (double)i * (Math.PI * 2 / (double)count);
            Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 velocity = dive.scale(1.0 - radialMix).add(radial.scale(radialMix)).normalize().scale(speed);
            this.spawnFireball(level, rift.add(radial.scale(3.0)), velocity);
        }
    }

    private void spawnFireball(ServerLevel level, Vec3 pos, Vec3 velocity) {
        DogFireballEntity.makeRoomFor((Level)level, (Integer)DogConfig.COMMON.maxConcurrentFireballs.get());
        DogFireballEntity fireball = (DogFireballEntity)((EntityType)ModEntities.FIREBALL.get()).create((Level)level);
        if (fireball == null) {
            return;
        }
        fireball.setOwner((Entity)this.head);
        fireball.setPos(pos);
        fireball.setDeltaMovement(velocity);
        level.addFreshEntity((Entity)fireball);
    }

    private void tickDying(@Nullable LivingEntity target) {
        if (this.deathTicks == 0) {
            this.deathInitialSegments = Math.max(1, this.head.remainingSegmentCount());
            this.broadcastPhase2((byte)10, this.head.position());
        }
        ++this.deathTicks;
        if (this.deathTicks < 172) {
            Vec3 v = this.head.getDeltaMovement();
            double sp = v.length();
            Vec3 dir = sp > 1.0E-4 ? v.scale(1.0 / sp) : this.head.getLookAngle();
            this.head.setDeltaMovement(dir.scale(Math.max(0.05, sp * 0.95)));
            this.faceAlong(dir);
        } else {
            this.head.setDeltaMovement(Vec3.ZERO);
        }
        if (this.deathTicks <= 168) {
            Vec3 pos;
            double progress = (double)this.deathTicks / 168.0;
            int targetRemoved = (int)((double)this.deathInitialSegments * Math.pow(progress, 2.2));
            int removedSoFar = this.deathInitialSegments - this.head.remainingSegmentCount();
            int budget = 5;
            for (int n = removedSoFar; n < targetRemoved && budget > 0 && (pos = this.head.removeRandomSegment()) != null; ++n, --budget) {
                this.head.level().playSound(null, BlockPos.containing((Position)pos), (SoundEvent)ModSounds.SEGMENT_BREAK.get(), SoundSource.HOSTILE, 3.0f, 0.8f + this.head.getRandom().nextFloat() * 0.4f);
                this.broadcastPhase2((byte)11, pos);
            }
        }
        if (this.deathTicks == 182) {
            this.broadcastPhase2((byte)12, this.head.position());
        }
        if (this.deathTicks == 188) {
            this.broadcastPhase2((byte)13, this.head.position());
            this.head.level().playSound(null, this.head.blockPosition(), (SoundEvent)ModSounds.DEATH_EXPLOSION.get(), SoundSource.HOSTILE, 14.0f, 1.0f);
            this.head.level().playSound(null, this.head.blockPosition(), (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 14.0f, 0.75f);
        }
        if (this.deathTicks >= 200) {
            this.head.finishFuneral();
        }
    }

    private void beginTransition(@Nullable LivingEntity target) {
        Vec3 anchor = target != null ? target.position() : this.head.position();
        Vec3 vortex = anchor.add(0.0, 45.0, 0.0);
        this.head.setVortexPos(vortex);
        this.transitionTo(DevourerPhase.TRANSITION);
        this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.RIFT_OPEN.get(), SoundSource.HOSTILE, 10.0f, 1.0f);
        this.broadcastPhase2((byte)0, vortex);
    }

    private void tickTransition(@Nullable LivingEntity target) {
        Vec3 vortex = this.head.getVortexPos();
        block0 : switch (this.transitionStage) {
            case OPENING: {
                boolean inPosition;
                Vec3 staging = vortex.add(0.0, -30.0, 0.0);
                this.steer(staging, 3.25, 20.0);
                ++this.transitionTicks;
                boolean bl = inPosition = this.head.position().distanceToSqr(staging) < 49.0;
                if ((this.transitionTicks < 30 || !inPosition) && this.transitionTicks < 110) break;
                this.transitionTicks = 0;
                this.transitionStage = TransitionStage.DIVE;
                break;
            }
            case DIVE: {
                this.steer(vortex, 2.6, 20.0);
                if (!(this.head.position().distanceToSqr(vortex) < 16.0)) break;
                this.transitionStage = TransitionStage.CONSUME;
                Vec3 rel = this.head.position().subtract(vortex);
                this.consumeAngle = Math.atan2(rel.z, rel.x);
                this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.RIFT_TELEPORT.get(), SoundSource.HOSTILE, 10.0f, 1.0f);
                this.broadcastPhase2((byte)1, vortex);
                break;
            }
            case CONSUME: {
                boolean tailIn;
                this.tickConsumeCircle(vortex);
                ++this.consumeTicks;
                Entity tail = this.head.getTailEntity();
                boolean bl = tailIn = tail == null || tail.position().distanceToSqr(vortex) < 49.0;
                if (!tailIn && this.consumeTicks < 300) break;
                this.transitionStage = TransitionStage.HOLD;
                this.transitionTicks = 0;
                this.broadcastPhase2((byte)2, vortex);
                break;
            }
            case HOLD: {
                this.tickConsumeCircle(vortex);
                ++this.transitionTicks;
                switch (this.transitionTicks) {
                    case 1: {
                        this.broadcastPhase2((byte)3, vortex);
                        break block0;
                    }
                    case 110: {
                        this.crack((byte)4, vortex, false);
                        break block0;
                    }
                    case 130: {
                        this.crack((byte)5, vortex, false);
                        break block0;
                    }
                    case 170: {
                        this.crack((byte)6, vortex, true);
                        break block0;
                    }
                    case 188: {
                        this.unleash(target, vortex);
                        break block0;
                    }
                }
            }
        }
    }

    private void tickConsumeCircle(Vec3 vortex) {
        this.tickConsumeCircle(vortex, 3.5);
    }

    private void tickConsumeCircle(Vec3 vortex, double speed) {
        this.tickConsumeCircle(vortex, speed, 2.0);
    }

    private void tickConsumeCircle(Vec3 vortex, double speed, double radius) {
        this.consumeAngle += speed / radius;
        Vec3 newPos = vortex.add(Math.cos(this.consumeAngle) * radius, 0.0, Math.sin(this.consumeAngle) * radius);
        Vec3 delta = newPos.subtract(this.head.position());
        this.head.setDeltaMovement(delta);
        if (delta.lengthSqr() > 1.0E-6) {
            this.faceAlong(delta.normalize());
        }
    }

    private void crack(byte stage, Vec3 vortex, boolean isBreak) {
        this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)(isBreak ? ModSounds.RIFT_BREAK : ModSounds.RIFT_CRACK).get(), SoundSource.HOSTILE, 12.0f, 1.0f);
        this.broadcastPhase2(stage, vortex);
    }

    private void unleash(@Nullable LivingEntity target, Vec3 vortex) {
        LivingEntity victim = target != null ? target : this.head.level().getNearestPlayer((Entity)this.head, 256.0);
        Vec3 dir = victim != null ? victim.getEyePosition().subtract(vortex).normalize() : new Vec3(0.0, -1.0, 0.0);
        this.head.setPhaseTwo();
        this.transitionTo(DevourerPhase.AGGRESSIVE);
        this.setChargeState(ChargeState.SURGE);
        this.commitDir = dir;
        double speed = this.currentSpeed((Double)DogConfig.COMMON.aggressiveSpeed.get()) * (Double)DogConfig.COMMON.surgeSpeedMultiplier.get();
        this.head.setDeltaMovement(dir.scale(speed));
        this.faceAlong(dir);
        this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 12.0f, 0.9f);
        this.head.level().playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.SPAWN.get(), SoundSource.HOSTILE, 10.0f, 1.0f);
        this.broadcastPhase2((byte)7, vortex);
        this.head.broadcastScriptedTaunt("dog.taunt.p2", true);
        if (victim != null) {
            this.spawnFireballFan(victim, vortex, dir);
        }
    }

    private void spawnFireballFan(LivingEntity victim, Vec3 vortex, Vec3 dir) {
        ServerLevel level = (ServerLevel)this.head.level();
        Vec3 side = dir.cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 1.0E-6) {
            side = dir.cross(new Vec3(1.0, 0.0, 0.0));
        }
        side = side.normalize();
        Vec3 up = side.cross(dir).normalize();
        double speed = (Double)DogConfig.COMMON.fireballSpeed.get() * 1.1;
        for (int row = 0; row < 3; ++row) {
            double pitch = Math.toRadians(-15.0 + 30.0 * (double)row / 2.0);
            double stagger = (row & 1) == 1 ? 0.5 : 0.0;
            for (int col = 0; col < 6; ++col) {
                double yaw = Math.toRadians(-35.0 + 70.0 * ((double)col + stagger) / 5.0);
                Vec3 shot = dir.scale(Math.cos(yaw) * Math.cos(pitch)).add(side.scale(Math.sin(yaw) * Math.cos(pitch))).add(up.scale(Math.sin(pitch))).normalize();
                DogFireballEntity fireball = (DogFireballEntity)((EntityType)ModEntities.FIREBALL.get()).create((Level)level);
                if (fireball == null) continue;
                fireball.setOwner((Entity)this.head);
                fireball.setPos(vortex.add(shot.scale(4.0)));
                fireball.setDeltaMovement(shot.scale(speed));
                level.addFreshEntity((Entity)fireball);
            }
        }
        level.playSound(null, BlockPos.containing((Position)vortex), (SoundEvent)ModSounds.FIREBALL.get(), SoundSource.HOSTILE, 8.0f, 0.8f);
    }

    private void broadcastPhase2(byte stage, Vec3 pos) {
        this.broadcastPhase2(stage, pos, 256.0);
    }

    private void broadcastPhase2(byte stage, Vec3 pos, double range) {
        ClientboundPhase2Packet packet = new ClientboundPhase2Packet(stage, pos.x, pos.y, pos.z);
        boolean everyone = range >= Double.MAX_VALUE;
        for (ServerPlayer player : ((ServerLevel)this.head.level()).players()) {
            if (!everyone && !(player.position().distanceToSqr(pos) < range * range)) continue;
            DogNetwork.sendToPlayer(player, packet);
        }
    }

    private void containTarget(LivingEntity target) {
        if (this.laserCenter == null) {
            return;
        }
        Vec3 fromCenter = target.position().subtract(this.laserCenter);
        double dx = fromCenter.x;
        double dz = fromCenter.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        double rampStart = 14.0;
        boolean corrected = false;
        if (distance > rampStart) {
            Vec3 outwardUnit = new Vec3(dx / distance, 0.0, dz / distance);
            if (distance > 20.0) {
                Vec3 velocity = target.getDeltaMovement();
                double outwardSpeed = velocity.dot(outwardUnit);
                if (outwardSpeed > 0.0) {
                    velocity = velocity.subtract(outwardUnit.scale(outwardSpeed));
                }
                target.setDeltaMovement(velocity.subtract(outwardUnit.scale(0.5)));
            } else {
                double strength = (distance - rampStart) / (20.0 - rampStart) * 0.8;
                target.push(-outwardUnit.x * strength, 0.0, -outwardUnit.z * strength);
            }
            corrected = true;
        }
        if (fromCenter.y > 20.0) {
            Vec3 velocity = target.getDeltaMovement();
            if (velocity.y > 0.0) {
                velocity = new Vec3(velocity.x, 0.0, velocity.z);
            }
            target.setDeltaMovement(velocity.subtract(0.0, 0.5, 0.0));
            corrected = true;
        }
        if (corrected) {
            target.hurtMarked = true;
        }
    }

    @Nullable
    private DogLaserVolleyEntity spawnVolley(LivingEntity target, int telegraphTicks, boolean deceptive) {
        LaserPatternSpec pattern;
        ServerLevel level = (ServerLevel)this.head.level();
        DogLaserVolleyEntity volley = (DogLaserVolleyEntity)((EntityType)ModEntities.VOLLEY.get()).create((Level)level);
        if (volley == null) {
            return null;
        }
        boolean phaseTwoNow = this.head.isPhaseTwo();
        float healthNow = this.head.getHealth() / this.head.getMaxHealth();
        this.lastPattern = pattern = LaserPatternLibrary.pick(this.head.getRandom(), phaseTwoNow, healthNow, this.lastPattern);
        if (pattern == null) {
            return null;
        }
        Vec3 spawnPos = pattern.spawn() == LaserPatternSpec.Spawn.CASTER ? this.head.position() : target.position();
        int anchorId = -1;
        LaserPatternSpec.Anchors anchors = new LaserPatternSpec.Anchors(target.getEyePosition().subtract(spawnPos), target.position().subtract(spawnPos), this.head.position().subtract(spawnPos));
        int cap = (Integer)DogConfig.COMMON.maxBeamsPerVolley.get();
        List<DogLaserVolleyEntity.Beam> beams = pattern.build(this.head.getRandom(), anchors, cap);
        List<LaserPatternSpec> extras = LaserPatternLibrary.targetSpawned(phaseTwoNow, healthNow);
        Vec3 focus = target.getEyePosition().subtract(spawnPos);
        ArrayList<DogLaserVolleyEntity.Beam> combined = new ArrayList<DogLaserVolleyEntity.Beam>(beams);
        boolean desperate = this.head.isPhaseTwo() && (double)(this.head.getHealth() / this.head.getMaxHealth()) <= 0.25;
        DogLaserVolleyEntity.Beam bigBeam = null;
        if (this.head.isPhaseTwo()) {
            Vec3 muzzle = this.head.position().subtract(spawnPos);
            Vec3 aim = target.getEyePosition().subtract(this.head.position()).normalize();
            bigBeam = new DogLaserVolleyEntity.Beam(muzzle, aim, 140.0f, 4.0f);
            int lockTick = desperate ? (int)((float)telegraphTicks * 0.44f) : (deceptive ? (int)((float)telegraphTicks * 0.55f) : 1);
            volley.setTrackingBigBeam(muzzle, Math.max(1, lockTick), target.getId(), aim);
            if (!deceptive && !desperate) {
                combined.add(bigBeam);
            }
        }
        volley.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        if (desperate) {
            Vec3 recenter = target.position().subtract(spawnPos);
            LaserPatternSpec first = this.pickExtra(extras, pattern, null);
            LaserPatternSpec second = this.pickExtra(extras, pattern, first);
            ArrayList<DogLaserVolleyEntity.Beam> b = new ArrayList<DogLaserVolleyEntity.Beam>(DevourerPhaseGoal.offsetBeams(this.buildExtraPattern(first, target), recenter));
            ArrayList<DogLaserVolleyEntity.Beam> c = new ArrayList<DogLaserVolleyEntity.Beam>(DevourerPhaseGoal.offsetBeams(this.buildExtraPattern(second, target), recenter));
            if (bigBeam != null) {
                c.add(bigBeam);
            }
            volley.initTriple(combined, b, c, telegraphTicks);
            level.addFreshEntity((Entity)volley);
            return volley;
        }
        List<DogLaserVolleyEntity.Beam> secondBeams = List.of();
        if (deceptive) {
            LaserPatternSpec secondPattern = this.pickExtra(extras, pattern, null);
            Vec3 recenter = target.position().subtract(spawnPos);
            ArrayList<DogLaserVolleyEntity.Beam> second = new ArrayList<DogLaserVolleyEntity.Beam>(DevourerPhaseGoal.offsetBeams(this.buildExtraPattern(secondPattern, target), recenter));
            if (bigBeam != null) {
                second.add(bigBeam);
            }
            secondBeams = second;
        }
        volley.init(combined, telegraphTicks, anchorId, secondBeams);
        level.addFreshEntity((Entity)volley);
        return volley;
    }

    @Nullable
    private LaserPatternSpec pickExtra(List<LaserPatternSpec> candidates, @Nullable LaserPatternSpec excludeA, @Nullable LaserPatternSpec excludeB) {
        int total = 0;
        for (LaserPatternSpec spec : candidates) {
            if (spec == excludeA || spec == excludeB) continue;
            total += spec.weight();
        }
        if (total <= 0) {
            return null;
        }
        int roll = this.head.getRandom().nextInt(total);
        for (LaserPatternSpec spec : candidates) {
            if (spec == excludeA || spec == excludeB || (roll -= spec.weight()) >= 0) continue;
            return spec;
        }
        return null;
    }

    private List<DogLaserVolleyEntity.Beam> buildExtraPattern(@Nullable LaserPatternSpec spec, LivingEntity target) {
        if (spec == null) {
            return List.of();
        }
        Vec3 origin = target.position();
        LaserPatternSpec.Anchors anchors = new LaserPatternSpec.Anchors(target.getEyePosition().subtract(origin), Vec3.ZERO, this.head.position().subtract(origin));
        return spec.build(this.head.getRandom(), anchors, (Integer)DogConfig.COMMON.maxBeamsPerVolley.get());
    }

    private static List<DogLaserVolleyEntity.Beam> offsetBeams(List<DogLaserVolleyEntity.Beam> list, Vec3 offset) {
        if (offset.lengthSqr() < 1.0E-6) {
            return list;
        }
        ArrayList<DogLaserVolleyEntity.Beam> out = new ArrayList<DogLaserVolleyEntity.Beam>(list.size());
        for (DogLaserVolleyEntity.Beam beam : list) {
            out.add(new DogLaserVolleyEntity.Beam(beam.origin().add(offset), beam.direction(), beam.length()));
        }
        return out;
    }

    private double currentSpeed(double baseSpeed) {
        double healthFraction = this.head.getHealth() / this.head.getMaxHealth();
        double multiplier = 1.0;
        for (double threshold : SPEED_THRESHOLDS) {
            if (!(healthFraction <= threshold)) continue;
            multiplier += 0.15;
        }
        if (this.head.isPhaseTwo()) {
            multiplier *= ((Double)DogConfig.COMMON.phase2SpeedMultiplier.get()).doubleValue();
        }
        return baseSpeed * multiplier;
    }

    private Vec3 predictAim(LivingEntity target, double speed) {
        Vec3 eye = target.getEyePosition();
        Vec3 perTick = new Vec3(target.getX() - target.xo, target.getY() - target.yo, target.getZ() - target.zo);
        if (perTick.lengthSqr() < 1.0E-6) {
            return eye;
        }
        double interceptTicks = Math.min(this.head.position().distanceTo(eye) / Math.max(speed, 0.1), 30.0);
        return eye.add(perTick.scale(interceptTicks));
    }

    private void steerWithCommit(LivingEntity target, double speed, double turnRateDeg, boolean surgeCharges) {
        Vec3 aim = this.predictAim(target, speed);
        double turnRadius = speed / Math.toRadians(turnRateDeg);
        double distance = this.head.position().distanceTo(aim);
        if (this.chargeState == ChargeState.STEER && distance < turnRadius * 2.0) {
            this.setChargeState(surgeCharges ? ChargeState.LOCK : ChargeState.SURGE, surgeCharges);
            this.lockTicksLeft = 8;
            this.surgeTicks = 0;
            this.commitDir = aim.subtract(this.head.position()).normalize();
        } else if (this.chargeState == ChargeState.SURGE && (distance > turnRadius * 3.0 || this.surgeTicks >= 32)) {
            this.setChargeState(ChargeState.STEER);
            this.commitDir = null;
            if (!surgeCharges && this.head.isPhaseTwo()) {
                this.beginWeave();
            }
        }
        switch (this.chargeState) {
            case STEER: {
                if (this.weaveTicks > 0 && !surgeCharges && this.weaveDir != null) {
                    --this.weaveTicks;
                    Vec3 weaveTarget = target.position().add(this.weaveDir.scale(24.0));
                    this.steer(weaveTarget, speed, turnRateDeg);
                    break;
                }
                this.steer(aim, speed, turnRateDeg);
                break;
            }
            case LOCK: {
                this.commitDir = aim.subtract(this.head.position()).normalize();
                this.driveAlongCommit(speed * 0.5);
                if (--this.lockTicksLeft > 0) break;
                this.setChargeState(ChargeState.SURGE);
                this.surgeTicks = 0;
                this.head.level().broadcastEntityEvent((Entity)this.head, (byte)61);
                this.head.level().playSound(null, this.head.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.5f, 1.45f);
                break;
            }
            case SURGE: {
                Vec3 liveAim;
                ++this.surgeTicks;
                if (surgeCharges && this.head.isPhaseTwo() && this.commitDir != null && (liveAim = aim.subtract(this.head.position())).lengthSqr() > 1.0E-6) {
                    this.commitDir = DevourerPhaseGoal.bendToward(this.commitDir, liveAim.normalize(), 7.0);
                }
                this.driveAlongCommit(surgeCharges ? speed * (Double)DogConfig.COMMON.surgeSpeedMultiplier.get() : speed);
                if (!surgeCharges || this.head.tickCount % 3 != 0) break;
                this.head.level().broadcastEntityEvent((Entity)this.head, (byte)62);
            }
        }
    }

    private void beginWeave() {
        Vec3 velocity = this.head.getDeltaMovement();
        Vec3 forward = velocity.lengthSqr() > 1.0E-6 ? velocity.normalize() : new Vec3(1.0, 0.0, 0.0);
        Vec3 side = forward.cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 1.0E-6) {
            side = forward.cross(new Vec3(1.0, 0.0, 0.0));
        }
        side = side.normalize();
        this.weaveDir = this.head.getRandom().nextBoolean() ? side : side.scale(-1.0);
        this.weaveTicks = 18;
    }

    private void driveAlongCommit(double speed) {
        Vec3 velocity = this.head.getDeltaMovement();
        Vec3 dir = velocity.lengthSqr() < 1.0E-6 ? this.commitDir : DevourerPhaseGoal.bendToward(velocity.normalize(), this.commitDir, 45.0);
        dir = this.liftFromGround(dir);
        this.head.setDeltaMovement(dir.scale(speed));
        this.faceAlong(dir);
    }

    private void steer(Vec3 targetPos, double speed, double turnRateDeg) {
        Vec3 desired = targetPos.subtract(this.head.position());
        if (desired.lengthSqr() < 1.0E-6) {
            return;
        }
        desired = desired.normalize();
        Vec3 velocity = this.head.getDeltaMovement();
        Vec3 currentDir = velocity.lengthSqr() < 1.0E-6 ? desired : velocity.normalize();
        Vec3 newDir = this.liftFromGround(DevourerPhaseGoal.bendToward(currentDir, desired, turnRateDeg));
        this.head.setDeltaMovement(newDir.scale(speed));
        this.faceAlong(newDir);
    }

    private Vec3 liftFromGround(Vec3 dir) {
        double strength = (Double)DogConfig.COMMON.groundAvoidance.get();
        if (strength <= 0.0 || DevourerPhaseGoal.isAltitudeScripted(this.head.getPhase())) {
            return dir;
        }
        double clearance = (Double)DogConfig.COMMON.groundClearance.get();
        double depth = this.preferredFloorY(clearance) - this.head.getY();
        if (depth <= 0.0) {
            return dir;
        }
        double lift = Mth.clamp((double)(depth / Math.max(1.0, clearance)), (double)0.0, (double)1.0) * strength;
        Vec3 lifted = dir.add(0.0, lift, 0.0);
        return lifted.lengthSqr() < 1.0E-6 ? dir : lifted.normalize();
    }

    private Vec3 liftOrbitCentre(Vec3 centre) {
        if ((Double)DogConfig.COMMON.groundAvoidance.get() <= 0.0) {
            return centre;
        }
        double clearance = (Double)DogConfig.COMMON.groundClearance.get();
        double lowest = (double)this.head.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor((double)centre.x), Mth.floor((double)centre.z)) + clearance;
        double minCentreY = lowest + 20.0;
        return centre.y >= minCentreY ? centre : new Vec3(centre.x, minCentreY, centre.z);
    }

    private double preferredFloorY(double clearance) {
        int x = Mth.floor((double)this.head.getX());
        int z = Mth.floor((double)this.head.getZ());
        return (double)this.head.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + clearance;
    }

    private static boolean isAltitudeScripted(DevourerPhase phase) {
        return phase == DevourerPhase.INTRO || phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DEPARTING || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.DYING;
    }

    private static Vec3 bendToward(Vec3 currentDir, Vec3 desired, double maxTurnDeg) {
        double maxTurn;
        double angle = Math.acos(Mth.clamp((double)currentDir.dot(desired), (double)-1.0, (double)1.0));
        if (angle <= (maxTurn = Math.toRadians(maxTurnDeg)) || angle < 1.0E-4) {
            return desired;
        }
        double sinAngle = Math.sin(angle);
        double a = Math.sin(angle - maxTurn) / sinAngle;
        double b = Math.sin(maxTurn) / sinAngle;
        return currentDir.scale(a).add(desired.scale(b)).normalize();
    }

    private void faceAlong(Vec3 direction) {
        if (direction.horizontalDistanceSqr() > 1.0E-6) {
            float yaw = (float)(Math.atan2(direction.z, direction.x) * 57.29577951308232) - 90.0f;
            this.head.setYRot(yaw);
        }
        double horizontal = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
        float pitch = (float)(-(Math.atan2(direction.y, horizontal) * 57.29577951308232));
        this.head.setXRot(pitch);
    }

    private void transitionTo(DevourerPhase newPhase) {
        this.head.setPhase(newPhase);
        this.phaseTicks = 0;
        this.introTicks = 0;
        this.introDescended = false;
        this.introCircleTicks = 0;
        this.introOrbitAngle = 0.0;
        this.setChargeState(ChargeState.STEER);
        this.lockTicksLeft = 0;
        this.surgeTicks = 0;
        this.weaveTicks = 0;
        this.weaveDir = null;
        this.commitDir = null;
        this.laserApproaching = false;
        this.laserApproachTicks = 0;
        this.laserOrbitTicks = 0;
        this.laserTheta = 0.0;
        this.laserPhi = 0.0;
        this.laserCenter = null;
        this.laserVolleyIndex = 0;
        this.laserNextVolleyTick = 0;
        this.transitionStage = TransitionStage.OPENING;
        this.transitionTicks = 0;
        this.consumeAngle = 0.0;
        this.consumeTicks = 0;
        this.maelstromLunge = 0;
        this.maelstromDiving = false;
        this.maelstromTucking = false;
        this.maelstromStageTicks = 0;
        this.maelstromRift = null;
    }

    private static enum ChargeState {
        STEER,
        LOCK,
        SURGE;

    }

    private static enum TransitionStage {
        OPENING,
        DIVE,
        CONSUME,
        HOLD;

    }

    private static enum DevourStage {
        SWOOP,
        CARRY,
        REEL;

    }
}

