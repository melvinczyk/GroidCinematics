package com.groid.cinematics.added.soulslike.nightlord.entity;

import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.nightlord.attack.Attack;
import com.groid.cinematics.added.soulslike.nightlord.attack.AttackEffects;
import com.groid.cinematics.added.soulslike.nightlord.attack.AttackMotion;
import com.groid.cinematics.added.soulslike.nightlord.attack.CombatAttackEvaluator;
import com.groid.cinematics.added.soulslike.nightlord.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.nightlord.attack.SoundCue;
import com.groid.cinematics.added.soulslike.nightlord.attack.TimedAction;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.entity.AttackRange;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class NightLordAttackGoal
extends Goal {
    private static final Logger LOG = LogUtils.getLogger();
    private static final double RECOVERY_LENGTH = 1.0;
    private static final Map<String, String> RECOVERY_MAP = Map.ofEntries(Map.entry("soc_light", "light_recovery"), Map.entry("aw_light", "aw_light_recovery"), Map.entry("soc_heavy", "heavy_recovery"), Map.entry("soc_heavy_teleport_in", "heavy_recovery"), Map.entry("aw_heavy", "aw_heavy_recovery"), Map.entry("aw_heavy_teleport_in", "aw_heavy_recovery"), Map.entry("soc_abyss", "abyss_recovery"), Map.entry("soc_abyss_teleport_in", "abyss_recovery"), Map.entry("aw_abyss", "aw_abyss_recovery"), Map.entry("aw_abyss_teleport_in", "aw_abyss_recovery"), Map.entry("aw_abyss_combo", "lightning_jump_recovery"), Map.entry("soc_gael", "gael_recovery"), Map.entry("soc_gael_teleport_in", "gael_recovery"), Map.entry("aw_gael", "aw_lightning_jump_recovery"), Map.entry("aw_gael_teleport_in", "aw_lightning_jump_recovery"), Map.entry("soc_nameless", "nameless_recovery"), Map.entry("soc_nameless_teleport_in", "nameless_recovery"), Map.entry("soc_thrust", "nameless_recovery"), Map.entry("soc_jump_back_kamehameha", "kamehameha_recovery"), Map.entry("soc_kamehameha", "kamehameha_recovery"), Map.entry("soc_lightning_jump", "lightning_jump_recovery"), Map.entry("soc_special_attack", "lightning_jump_recovery"), Map.entry("soc_lightning_smash", "lightning_smash_recovery"), Map.entry("soc_lightning_catch", "gael_recovery"), Map.entry("aw_gael2", "aw_gael_recovery"), Map.entry("aw_gael4", "aw_lightning_jump_recovery"));
    private final NightLordEntity boss;
    private Attack currentAttack;
    private double attackTimeSeconds;
    private double animTimeSeconds;
    private int motionEndTick = -1;
    private final Set<SoundCue> playedCues = new HashSet<SoundCue>();
    private final Set<TimedAction> playedActions = new HashSet<TimedAction>();
    private boolean inRecovery;
    private double recoveryTimeSeconds;
    private boolean approaching;
    private double approachTimeSeconds;
    private int pathRecalculateCooldown;
    private double lastPathTargetX = Double.MAX_VALUE;
    private double lastPathTargetY;
    private double lastPathTargetZ;
    private static final double APPROACH_UNTIL_CLOSE = 4.0;
    private static final double APPROACH_UNTIL_MID = 8.5;
    private static final float STOP_AT_MID_CHANCE = 0.45f;
    private double approachUntil = 4.0;
    private static final double MAX_APPROACH_SECONDS = 4.0;
    private static final float APPROACH_CHANCE = 0.6f;
    private LivingEntity heldTarget;
    private boolean teleportingOut;
    private boolean justJumpedBack;
    private boolean breathing;
    private boolean retreatingBreather;
    private double breatherTimeSeconds;
    private int breatherCooldownTicks;
    private static final double BREATHER_SECONDS = 3.0;
    private static final int BREATHER_COOLDOWN_TICKS = 300;
    private static final double FACING_LEAD = 5.0;
    private static final double TARGET_WEIGHT = 5.0;
    private static final double RUN_SPEED_PHASE_1 = 0.15;
    private static final double RUN_SPEED_PHASE_2 = 0.651;
    private int idleTicks;
    private boolean teleportVisualDone;
    private static final double DAMAGE_WINDOW_HEIGHT = 1.0;

    public NightLordAttackGoal(NightLordEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private CombatAttackEvaluator evaluator() {
        return this.boss.getEvaluator();
    }

    public boolean canUse() {
        if (this.boss.isPhaseChanging()) {
            return false;
        }
        LivingEntity target = this.boss.getTarget();
        if (target == null && this.currentAttack != null) {
            target = this.heldTarget;
        }
        return target != null && target.isAlive() && (double)this.boss.distanceTo((Entity)target) <= 50.0;
    }

    public boolean canContinueToUse() {
        if (this.boss.isPhaseChanging()) {
            return false;
        }
        if (this.currentAttack != null || this.inRecovery) {
            return this.heldTarget != null && this.heldTarget.isAlive();
        }
        return this.canUse();
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            target = this.heldTarget;
        }
        if (target == null) {
            return;
        }
        if (this.breatherCooldownTicks > 0) {
            --this.breatherCooldownTicks;
        }
        if (!this.approaching) {
            if (this.currentAttack == null) {
                this.faceTarget(target, 5.0, false);
            } else {
                double[] window = this.currentAttack.rotationWindow();
                if (this.animTimeSeconds >= window[0] && this.animTimeSeconds < window[1]) {
                    this.faceTarget(target, this.currentAttack.rotationLead(), this.currentAttack.rotationPitch());
                } else {
                    this.holdFacing();
                }
            }
        }
        if (this.inRecovery) {
            this.boss.getNavigation().stop();
            this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
            this.recoveryTimeSeconds += 0.05;
            if (this.recoveryTimeSeconds >= 0.6) {
                this.inRecovery = false;
                this.recoveryTimeSeconds = 0.0;
                this.evaluator().resetCombo();
                this.beginPostRecoveryMove();
            }
            return;
        }
        if (this.breathing) {
            this.breatherTimeSeconds += 0.05;
            if (this.breatherTimeSeconds >= 1.5) {
                this.breathing = false;
                this.retreatingBreather = false;
                this.boss.getNavigation().stop();
                this.boss.triggerCinematicAnimation(null);
                this.startNextAttack(target);
            } else if (this.retreatingBreather) {
                float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
                this.boss.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
                this.boss.move(MoverType.SELF, new Vec3((double)Mth.sin((float)yaw) * 0.1, 0.0, (double)(-Mth.cos((float)yaw)) * 0.1));
            } else {
                this.startLocomotionClip();
                this.steerAndAdvance(target);
            }
            return;
        }
        if (this.approaching) {
            this.approachTimeSeconds += 0.05;
            if ((double)this.boss.distanceTo((Entity)target) <= this.approachUntil || this.approachTimeSeconds >= 4.0) {
                this.approaching = false;
                this.boss.getNavigation().stop();
                this.startNextAttack(target);
            } else {
                this.startLocomotionClip();
                this.steerAndAdvance(target);
            }
            return;
        }
        if (this.currentAttack == null) {
            this.boss.releaseAllGravityHolds();
            if (++this.idleTicks > 40) {
                this.idleTicks = 0;
                this.beginApproach(target, 4.0);
                return;
            }
            this.boss.getNavigation().stop();
            this.startNextAttack(target);
            return;
        }
        this.idleTicks = 0;
        if (this.animTimeSeconds < this.currentAttack.chaseUntilSeconds()) {
            Vec3 toTarget = target.position().subtract(this.boss.position());
            double flat = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
            if (flat > 1.5) {
                double step = this.currentAttack.chaseSpeed();
                this.boss.move(MoverType.SELF, new Vec3(toTarget.x / flat * step, 0.0, toTarget.z / flat * step));
            }
        } else {
            this.boss.getNavigation().stop();
        }
        this.attackTimeSeconds += 0.05;
        int blendTicks = this.currentAttack.blendTicks() >= 0 ? this.currentAttack.blendTicks() : 8;
        this.animTimeSeconds = this.attackTimeSeconds - (double)blendTicks / 20.0;
        if (this.animTimeSeconds < 0.0) {
            return;
        }
        this.applyRootMotion();
        this.applyTextureSetWindow();
        this.applyTeleportVisual();
        this.applyDamageWindows(target);
        this.applySoundCues();
        this.applyTimedActions(target);
        double endAt = this.currentAttack.animationLength() + this.currentAttack.extraTailSeconds();
        if (this.teleportingOut) {
            endAt = this.currentAttack.teleportOutLength();
        } else if (this.currentAttack.trimTail()) {
            endAt = Math.max(endAt - 0.4, this.currentAttack.lastEventTime());
        }
        if (this.animTimeSeconds >= endAt) {
            Attack finished = this.currentAttack;
            this.evaluator().onAttackFinished(finished, this.boss.getMoveset(), this.boss.getPhase());
            this.settleEndRotation(finished);
            this.justJumpedBack = finished.id().endsWith("jump_back");
            if (this.teleportingOut) {
                LOG.debug("[NightLord] {} finished, teleport variant -> teleport_in follows", finished.id());
                this.evaluator().forceRandomTeleportIn(this.boss.getMoveset(), this.boss.getPhase());
                this.currentAttack = null;
                this.attackTimeSeconds = 0.0;
                this.boss.releaseGravity(NightLordEntity.GravityHold.ROOT_MOTION);
                this.boss.releaseGravity(NightLordEntity.GravityHold.SCRIPTED);
                this.boss.clearCurrentAttack();
                this.startNextAttack(target);
                return;
            }
            if (finished.id().equals("soc_special_attack")) {
                this.boss.armSpecialAttack(1960);
            }
            this.boss.rollMovesetSwitch();
            this.boss.setTextureSet(0);
            this.boss.setLightningBone(0);
            this.boss.setInvulnerable(false);
            this.currentAttack = null;
            this.attackTimeSeconds = 0.0;
            this.boss.releaseGravity(NightLordEntity.GravityHold.ROOT_MOTION);
            this.boss.releaseGravity(NightLordEntity.GravityHold.SCRIPTED);
            this.boss.clearCurrentAttack();
            if (this.justJumpedBack && this.evaluator().hasForcedAttack()) {
                this.maybeBeginApproach(target);
            } else if (finished.requiresRecovery() || !this.evaluator().shouldContinueCombo(this.boss.getPhase())) {
                String recovAnim = this.resolveRecovery(finished);
                this.inRecovery = true;
                this.recoveryTimeSeconds = 0.0;
                if (recovAnim != null) {
                    this.boss.triggerCinematicAnimation(recovAnim, 0);
                }
                this.playRecoverySounds();
            } else {
                this.maybeBeginApproach(target);
            }
        }
    }

    private void settleEndRotation(Attack finished) {
        int rotated = finished.endsRotated();
        if (rotated == 0) {
            return;
        }
        this.boss.snapTransitionsThisTick();
        if (rotated % 360 != 0) {
            AttackEffects.turnAround(this.boss);
        }
    }

    private void applyRootMotion() {
        String anim = this.currentAttack.animationName();
        if (!AttackMotion.hasMotion(anim)) {
            return;
        }
        int tick = (int)Math.round(this.animTimeSeconds / 0.05);
        if (tick > this.motionEndTick) {
            this.boss.releaseGravity(NightLordEntity.GravityHold.ROOT_MOTION);
            return;
        }
        double[] step = AttackMotion.step(anim, tick);
        if (step == null) {
            return;
        }
        float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
        double sin = Mth.sin((float)yaw);
        double cos = Mth.cos((float)yaw);
        double left = step[0];
        double forward = step[2];
        Vec3 delta = new Vec3(-sin * forward + cos * left, step[1], cos * forward + sin * left);
        this.boss.setDeltaMovement(Vec3.ZERO);
        this.boss.move(MoverType.SELF, delta);
        this.boss.hasImpulse = true;
    }

    private void steerAndAdvance(LivingEntity target) {
        this.boss.getNavigation().stop();
        this.faceTarget(target, 5.0, false);
        double perTick = this.boss.getPhase() == 2 ? 0.651 : 0.15;
        float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
        Vec3 forward = new Vec3((double)(-Mth.sin((float)yaw)) * perTick, 0.0, (double)Mth.cos((float)yaw) * perTick);
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.boss.move(MoverType.SELF, forward);
        this.boss.hasImpulse = true;
    }

    private void faceTarget(LivingEntity target, double lead, boolean withPitch) {
        double dz;
        double dx = target.getX() - this.boss.getX();
        double flat = Math.sqrt(dx * dx + (dz = target.getZ() - this.boss.getZ()) * dz);
        if (flat < 1.0E-4) {
            return;
        }
        float current = this.boss.getYRot() * ((float)Math.PI / 180);
        double fx = -Mth.sin((float)current);
        double fz = Mth.cos((float)current);
        double bx = 5.0 * (dx / flat) + lead * fx;
        double bz = 5.0 * (dz / flat) + lead * fz;
        float turned = (float)(Mth.atan2((double)bz, (double)bx) * 57.2957763671875) - 90.0f;
        this.boss.setYRot(turned);
        this.boss.yBodyRot = turned;
        this.boss.yHeadRot = turned;
        if (withPitch) {
            double dy = target.getEyeY() - this.boss.getEyeY();
            double by = 5.0 * (dy / Math.sqrt(dy * dy + flat * flat)) + lead * (double)(-Mth.sin((float)(this.boss.getXRot() * ((float)Math.PI / 180))));
            double bflat = Math.sqrt(bx * bx + bz * bz);
            this.boss.setXRot((float)(-(Mth.atan2((double)by, (double)bflat) * 57.2957763671875)));
        } else {
            this.boss.setXRot(0.0f);
        }
    }

    private void holdFacing() {
        float held;
        this.boss.yBodyRot = held = this.boss.getYRot();
        this.boss.yHeadRot = held;
        this.boss.setYHeadRot(held);
    }

    private void beginPostRecoveryMove() {
        this.boss.triggerCinematicAnimation(null);
        if (this.breatherCooldownTicks <= 0 && !this.justJumpedBack && !this.evaluator().hasForcedAttack()) {
            this.breathing = true;
            this.breatherTimeSeconds = 0.0;
            this.breatherCooldownTicks = 500;
            this.pathRecalculateCooldown = 0;
            boolean bl = this.retreatingBreather = this.boss.getPhase() == 2;
            if (this.retreatingBreather) {
                this.boss.triggerCinematicAnimation(this.boss.getMoveset() == Moveset.AW ? "aw_backwards" : "backwards", 8);
            }
            return;
        }
        this.approaching = true;
        this.approachTimeSeconds = 0.0;
        this.pathRecalculateCooldown = 0;
        this.lastPathTargetX = Double.MAX_VALUE;
        this.approachUntil = this.boss.getRandom().nextFloat() < 0.45f ? 8.5 : 4.0;
        this.startLocomotionClip();
    }

    private void beginApproach(LivingEntity target, double until) {
        this.approaching = true;
        this.approachTimeSeconds = 0.0;
        this.pathRecalculateCooldown = 0;
        this.lastPathTargetX = Double.MAX_VALUE;
        this.approachUntil = until;
        this.startLocomotionClip();
    }

    private void startLocomotionClip() {
        String clip;
        String string = clip = this.boss.getPhase() == 2 ? "running" : "walking";
        if (!clip.equals(this.boss.currentAnimationName())) {
            this.boss.triggerCinematicAnimation(clip);
        }
    }

    private void maybeBeginApproach(LivingEntity target) {
        if (this.evaluator().hasForcedAttack()) {
            return;
        }
        if (this.justJumpedBack) {
            return;
        }
        if ((double)this.boss.distanceTo((Entity)target) <= 4.0) {
            return;
        }
        if (this.boss.getRandom().nextFloat() >= 0.6f) {
            return;
        }
        this.approaching = true;
        this.approachTimeSeconds = 0.0;
        this.pathRecalculateCooldown = 0;
        this.lastPathTargetX = Double.MAX_VALUE;
        this.approachUntil = this.boss.getRandom().nextFloat() < 0.45f ? 8.5 : 4.0;
    }

    private double moveSpeed() {
        return this.boss.getPhase() == 2 ? 1.85 : 1.15;
    }

    private void startNextAttack(LivingEntity target) {
        Attack next;
        AttackRange range = AttackRange.fromDistance(this.boss.distanceTo((Entity)target));
        if (this.justJumpedBack && range == AttackRange.CLOSE) {
            range = AttackRange.MID;
        }
        if ((next = this.evaluator().pickAttack(this.boss.getMoveset(), this.boss.getPhase(), range, this.boss.tickCount, this.boss.getHealth() / this.boss.getMaxHealth())) == null) {
            this.beginApproach(target, 4.0);
            return;
        }
        this.idleTicks = 0;
        this.heldTarget = target;
        this.teleportingOut = this.evaluator().mayTeleportOut(next);
        LOG.debug("[NightLord] attack {} ({}), phase {}, {} blocks, combo {}", new Object[]{next.id(), this.boss.getMoveset(), this.boss.getPhase(), String.format("%.1f", Float.valueOf(this.boss.distanceTo((Entity)target))), this.evaluator().comboCount()});
        if (this.teleportingOut) {
            this.evaluator().markTeleportUsed();
            LOG.debug("[NightLord] {} starting as teleport variant ({})", next.id(), next.teleportOutAnimation());
        } else if (next.id().endsWith("_teleport_in")) {
            LOG.debug("[NightLord] {} starting - teleportingOut was {}", next.id(), this.teleportingOut);
        }
        this.evaluator().markUsed(next, this.boss.tickCount);
        this.boss.cancelScriptedLeap();
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.currentAttack = next;
        this.attackTimeSeconds = 0.0;
        this.animTimeSeconds = 0.0;
        this.playedCues.clear();
        this.playedActions.clear();
        this.teleportVisualDone = false;
        this.motionEndTick = AttackMotion.lastMotionTick(next.animationName());
        if (this.motionEndTick >= 0) {
            this.boss.holdGravity(NightLordEntity.GravityHold.ROOT_MOTION);
        } else {
            this.boss.releaseGravity(NightLordEntity.GravityHold.ROOT_MOTION);
        }
        if (!next.id().endsWith("_teleport_in")) {
            this.boss.setTeleportVisual(TeleportVisual.NONE);
        }
        this.boss.setTextureSet(0);
        this.boss.setLightningBone(0);
        this.boss.triggerAttackAnimation(next, this.teleportingOut ? next.teleportOutAnimation() : null);
        if (next.triggerSound() != null) {
            this.boss.playCueSound(next.triggerSound());
        }
    }

    private String resolveRecovery(Attack attack) {
        return RECOVERY_MAP.get(attack.id());
    }

    private void playRecoverySounds() {
        if (this.boss.getMoveset() == Moveset.AW) {
            this.boss.playCueSound("slb.aw.armor");
            this.boss.playCueSound("slb.aw.breathing");
        } else {
            this.boss.playCueSound("slb.soc.armor");
            this.boss.playCueSound("slb.soc.breathing");
        }
    }

    private void applySoundCues() {
        for (SoundCue cue : this.currentAttack.soundCues()) {
            if (!(this.animTimeSeconds >= cue.atSeconds()) || !this.playedCues.add(cue)) continue;
            this.boss.playCueSound(cue.soundId());
        }
    }

    private void applyTextureSetWindow() {
        boolean inside;
        int set = this.currentAttack.textureSet();
        boolean windowed = set != 0;
        boolean bl = inside = !windowed || this.animTimeSeconds >= this.currentAttack.textureSetFrom() && this.animTimeSeconds < this.currentAttack.textureSetUntil();
        if (windowed) {
            this.boss.setTextureSet(inside ? set : 0);
        }
        this.boss.setLightningBone(inside ? this.currentAttack.lightningBone() : 0);
    }

    private void applyTeleportVisual() {
        if (!this.teleportingOut || this.teleportVisualDone) {
            return;
        }
        if (this.animTimeSeconds < this.currentAttack.teleportVisualAt()) {
            return;
        }
        this.teleportVisualDone = true;
        this.boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE);
        this.boss.playCueSound("slb.lothran.teleport.out");
    }

    private void applyTimedActions(LivingEntity target) {
        for (TimedAction action : this.currentAttack.timedActions()) {
            if (!(this.animTimeSeconds >= action.atSeconds()) || !this.playedActions.add(action)) continue;
            action.run(this.boss, target);
        }
    }

    private void applyDamageWindows(LivingEntity target) {
        for (DamageWindow window : this.currentAttack.damageWindows()) {
            if (!window.isActive(this.animTimeSeconds, this.boss.getPhase())) continue;
            DamageSource source = this.boss.damageSources().mobAttack((LivingEntity)this.boss);
            double damage = window.damage() * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            if (window.radial()) {
                Level level = this.boss.level();
                if (!(level instanceof ServerLevel)) continue;
                ServerLevel radialLevel = (ServerLevel)level;
                for (LivingEntity player : AttackEffects.victims(radialLevel, this.boss, this.boss.getBoundingBox().inflate(window.reach()))) {
                    if ((double)player.distanceTo((Entity)this.boss) > window.reach()) continue;
                    AttackEffects.hurtVictim(player, source, damage);
                    if (!this.currentAttack.hitParticle()) continue;
                    this.spawnHitParticles(player.position().add(0.0, (double)(player.getBbHeight() / 2.0f), 0.0));
                }
                continue;
            }
            Vec3 look = this.boss.getLookAngle().normalize();
            Vec3 origin = this.boss.position().add(0.0, 1.0, 0.0);
            AABB hitbox = new AABB(origin, origin.add(look.scale(window.reach()))).inflate(1.0);
            Level level = this.boss.level();
            if (!(level instanceof ServerLevel)) continue;
            ServerLevel sl = (ServerLevel)level;
            for (LivingEntity player : AttackEffects.victims(sl, this.boss, hitbox)) {
                if (!hitbox.intersects(player.getBoundingBox())) continue;
                AttackEffects.hurtVictim(player, source, damage);
                if (!this.currentAttack.hitParticle()) continue;
                this.spawnHitParticles(player.position().add(0.0, (double)(player.getBbHeight() / 2.0f), 0.0));
            }
        }
    }

    private void spawnHitParticles(Vec3 at) {
        Level level = this.boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        SimpleParticleType particle = this.boss.getMoveset() == Moveset.AW ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK;
        serverLevel.sendParticles((ParticleOptions)particle, at.x, at.y, at.z, 30, 0.5, 0.5, 0.5, 0.05);
    }

    public void stop() {
        this.currentAttack = null;
        this.attackTimeSeconds = 0.0;
        this.inRecovery = false;
        this.recoveryTimeSeconds = 0.0;
        this.approaching = false;
        this.approachTimeSeconds = 0.0;
        this.breathing = false;
        this.breatherTimeSeconds = 0.0;
        this.boss.releaseAllGravityHolds();
        this.boss.setTextureSet(0);
        this.boss.setLightningBone(0);
        this.boss.setInvulnerable(false);
        this.playedCues.clear();
        this.playedActions.clear();
        this.boss.clearCurrentAttack();
        if (this.teleportingOut && !this.boss.isPhaseChanging()) {
            this.boss.setTeleportVisual(TeleportVisual.NONE);
        }
        this.teleportingOut = false;
        this.teleportVisualDone = false;
        this.heldTarget = null;
        this.evaluator().clearForcedAttack();
        if (!this.boss.isPhaseChanging()) {
            this.boss.triggerCinematicAnimation(null);
        }
    }
}

