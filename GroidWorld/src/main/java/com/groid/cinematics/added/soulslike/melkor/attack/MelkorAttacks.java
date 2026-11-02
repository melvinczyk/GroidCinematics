package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.attack.AttackRange;
import com.groid.cinematics.added.soulslike.melkor.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.melkor.attack.HitShape;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttack;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttackEffects;
import com.groid.cinematics.added.soulslike.melkor.attack.SoundCue;
import com.groid.cinematics.added.soulslike.melkor.attack.TimedAction;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;

public final class MelkorAttacks {
    private static final double BASE = 8.0;
    private static final Map<String, MelkorAttack> BY_ID = new LinkedHashMap<String, MelkorAttack>();
    public static final List<String> JUMP_BACK_FOLLOW_UPS;
    public static final List<String> JUMP_BACK_FOLLOW_UPS_PHASE_2;

    private static void register(MelkorAttack attack) {
        BY_ID.put(attack.id(), attack);
    }

    private static SoundCue[] fireBursts(int ... leaves) {
        SoundCue[] cues = new SoundCue[leaves.length];
        for (int i = 0; i < leaves.length; ++i) {
            cues[i] = new SoundCue((double)leaves[i] / 20.0, "slb.te.small_fire_burst");
        }
        return cues;
    }

    public static MelkorAttack byId(String id) {
        return BY_ID.get(id);
    }

    public static List<MelkorAttack> all() {
        return List.copyOf(BY_ID.values());
    }

    private MelkorAttacks() {
    }

    static {
        MelkorAttacks.register(MelkorAttack.builder("light").animation("light", 1.95).ranges(AttackRange.CLOSE).phases(1, 2).weight(1.0).triggerSound("slb.aw.light").damage(DamageWindow.at(0.4, 8.0, 4.5, HitShape.FRONT_SPHERE), DamageWindow.at(1.35, 8.0, 3.0, HitShape.CORRIDOR)).sounds(new SoundCue(1.1, "slb.aw.heavy")).followUp(MelkorAttack.FollowUp.chance(0.0, 0.33, "light_alternative")).followUp(MelkorAttack.FollowUp.withinDistance(1.85, 3.0, 15.0, "light_combo2")).recoveryHold(0.5).recovery("heavy_recovery").build());
        MelkorAttacks.register(MelkorAttack.builder("light_alternative").animation("light_alternative", 2.1).ranges(AttackRange.CLOSE).phases(1, 2).weight(0.0).damage(DamageWindow.at(0.4, 8.0, 4.5, HitShape.FRONT_SPHERE), DamageWindow.at(1.4, 8.0, 3.0, HitShape.CORRIDOR)).sounds(new SoundCue(1.15, "slb.soc.heavy.2"), new SoundCue(1.9, "slb.soc.running")).rotationUntil(1.45).followUp(MelkorAttack.FollowUp.always(2.1, "thrust_windup")).build());
        MelkorAttacks.register(MelkorAttack.builder("light_combo2").animation("malkor_light_combo_part2", 1.6).phases(1, 2).weight(0.0).damage(DamageWindow.at(1.15, 8.0, 4.0, HitShape.CORRIDOR)).sounds(new SoundCue(0.25, "slb.aw.roll.1"), new SoundCue(0.8, "slb.aw.roll.2")).actions(new TimedAction(1.15, (boss, target) -> MelkorAttackEffects.spawnLandingBurst(boss, 4.0, 6.0)), new TimedAction(1.2, (boss, target) -> MelkorAttackEffects.spawnFirePillar(boss, 0, 6.0))).recoveryHold(0.5).alwaysRecover().recovery("lightning_jump_recovery").rotationUntil(0.85).chaseUntil(0.85).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("heavy").animation("heavy", 2.05).ranges(AttackRange.CLOSE).phases(1, 2).weight(1.0).damage(DamageWindow.at(0.95, 8.0, 3.0, HitShape.CORRIDOR), DamageWindow.at(1.7, 8.0, 4.5, HitShape.FRONT_SPHERE)).sounds(new SoundCue(0.65, "slb.aw.heavy"), new SoundCue(1.25, "slb.aw.light")).followUp(MelkorAttack.FollowUp.chance(0.0, 0.33, "heavy_alternative")).followUp(MelkorAttack.FollowUp.chance(1.95, 0.75, "heavy_combo2")).recoveryHold(0.5).recovery("light_recovery").build());
        MelkorAttacks.register(MelkorAttack.builder("heavy_alternative").animation("heavy_alternative", 1.6).ranges(AttackRange.CLOSE).phases(1, 2).weight(0.0).damage(DamageWindow.at(0.9, 8.0, 3.0, HitShape.CORRIDOR)).sounds(new SoundCue(0.65, "slb.soc.heavy.2"), new SoundCue(1.4, "slb.soc.running")).rotationUntil(0.95).blend(0).followUp(MelkorAttack.FollowUp.always(1.6, "thrust_windup")).build());
        MelkorAttacks.register(MelkorAttack.builder("heavy_combo2").animation("malkor_heavy_combo2_part2", 1.15).phases(1, 2).weight(0.0).damage(DamageWindow.span(0.6, 0.8, 8.0, 4.0, HitShape.CORRIDOR)).sounds(new SoundCue(0.5, "slb.aw.thrust.2")).recovery("nameless_recovery").rotationUntil(0.6).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("gael").animation("gael", 1.45).ranges(AttackRange.MID).phases(1, 2).weight(1.0).cooldown(6.0).triggerSound("slb.aw.voice").sounds(new SoundCue(0.0, "slb.aw.jump.1")).sounds(new SoundCue(0.75, "slb.aw.jump.2")).actions(new TimedAction(0.1, (boss, target) -> {
            MelkorAttackEffects.leapTowardTarget(boss, target, 16, 1.0, 3.2, 1.5);
            boss.scheduleOnLanding(b -> b.schedule(3, b2 -> MelkorAttackEffects.landingImpact(b2, 5.0, 8.0, 6.0)));
        })).followUp(MelkorAttack.FollowUp.chance(0.0, 0.5, "jump_attack_2")).recoveryHold(0.5).alwaysRecover().recovery("lightning_jump_recovery").rotationWindow(0.1, 0.9).build());
        MelkorAttacks.register(MelkorAttack.builder("jump_attack_2").animation("malkor_jump_attack_2", 2.0).phases(1, 2).weight(0.0).triggerSound("slb.aw.gael.1").sounds(new SoundCue(0.75, "slb.aw.gael.2")).actions(new TimedAction(0.1, (boss, target) -> {
            MelkorAttackEffects.leapTowardTarget(boss, target, 16, 1.0, 3.2, 0.5);
            boss.scheduleOnLanding(b -> b.schedule(3, b2 -> {
                MelkorAttackEffects.landingImpact(b2, 5.0, 8.0);
                MelkorAttackEffects.spawnFirePillarAtTarget(b2, target);
            }));
        })).recovery("gael_recovery").rotationUntil(0.7).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("jump_back").animation("jump_back", 1.1).ranges(AttackRange.CLOSE).phases(1, 2).weight(2.0).triggerSound("slb.soc.jump_back").lockFacing().build());
        MelkorAttacks.register(MelkorAttack.builder("fire_cracks_backwards").animation("backwards_to_malkor_fire_cracks", 2.75).ranges(AttackRange.FAR).phases(2).weight(0.0).cooldown(20.0).damage(DamageWindow.at(0.65, 8.0, 4.5, HitShape.FRONT_SPHERE), DamageWindow.at(1.65, 8.0, 3.0, HitShape.CORRIDOR)).sounds(new SoundCue(1.4, "slb.soc.heavy.2")).actions(new TimedAction(0.65, (boss, target) -> MelkorAttackEffects.spawnFireWave(boss, 4.0)), new TimedAction(1.65, (boss, target) -> MelkorAttackEffects.spawnFireWave(boss, 4.0))).recovery("backwards_to_idle").rotationUntil(2.75).build());
        MelkorAttacks.register(MelkorAttack.builder("fire_cracks_combo").animation("jump_back_to_malkor_fire_cracks_combo", 2.3).phases(2).weight(0.0).damage(DamageWindow.at(0.7, 8.0, 4.5, HitShape.FRONT_SPHERE), DamageWindow.at(1.7, 8.0, 3.0, HitShape.CORRIDOR)).sounds(new SoundCue(1.45, "slb.soc.heavy.2")).actions(new TimedAction(0.7, (boss, target) -> MelkorAttackEffects.spawnFireWave(boss, 4.0)), new TimedAction(1.7, (boss, target) -> MelkorAttackEffects.spawnFireWave(boss, 4.0))).recovery("heavy_recovery").blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("timeskip_gael").animation("timeskip_gael", 2.35).phases(1, 2).weight(0.0).sounds(new SoundCue(1.1, "slb.aw.gael.2")).actions(new TimedAction(0.0, MelkorAttackEffects::beginTimeSkip), new TimedAction(0.3, MelkorAttackEffects::endTimeSkip), new TimedAction(0.1, (boss, target) -> {
            MelkorAttackEffects.teleportNearTarget(boss, target, 5.0, 3.0);
            boss.holdGravity(MelkorEntity.GravityHold.SCRIPTED);
        }), new TimedAction(1.05, (boss, target) -> {
            boss.releaseGravity(MelkorEntity.GravityHold.SCRIPTED);
            MelkorAttackEffects.diveForward(boss, 4.0, 5.0, 10);
            boss.scheduleOnLanding(b -> b.schedule(3, b2 -> {
                MelkorAttackEffects.landingImpact(b2, 5.0, 8.0);
                MelkorAttackEffects.spawnFirePillarAtTarget(b2, target);
            }));
        })).recovery("gael_recovery").rotationUntil(1.05).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("timeskip_heavy").animation("timeskip_heavy", 2.05).phases(1, 2).weight(0.0).damage(DamageWindow.at(1.7, 8.0, 4.5, HitShape.FRONT_SPHERE)).sounds(new SoundCue(0.65, "slb.aw.heavy"), new SoundCue(1.05, "slb.aw.light"), new SoundCue(1.25, "slb.aw.light")).actions(new TimedAction(0.0, MelkorAttackEffects::beginTimeSkip), new TimedAction(0.1, (boss, target) -> MelkorAttackEffects.teleportNearTarget(boss, target, -4.0, 0.0)), new TimedAction(0.3, MelkorAttackEffects::endTimeSkip)).followUp(MelkorAttack.FollowUp.chance(2.0, 0.5, "heavy_combo2")).recovery("light_recovery").rotationWindow(0.15, 2.05).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("timeskip_light").animation("timeskip_light", 2.5).phases(1, 2).weight(0.0).damage(DamageWindow.at(0.95, 8.0, 4.5, HitShape.FRONT_SPHERE)).sounds(new SoundCue(0.5, "slb.aw.light"), new SoundCue(1.65, "slb.aw.heavy"), new SoundCue(2.45, "slb.aw.light")).actions(new TimedAction(0.0, MelkorAttackEffects::beginTimeSkip), new TimedAction(0.1, (boss, target) -> MelkorAttackEffects.teleportNearTarget(boss, target, -4.0, 0.0)), new TimedAction(0.3, MelkorAttackEffects::endTimeSkip)).followUp(MelkorAttack.FollowUp.withinDistance(2.45, 3.0, 15.0, "light_combo2")).recovery("heavy_recovery").rotationWindow(0.15, 2.5).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("thrust_windup").animation("jump_back_to_thrust", 0.75).phases(1, 2).weight(0.0).followUp(MelkorAttack.FollowUp.always(0.75, "thrust")).recovery("nameless_recovery").lockFacing().blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("thrust").animation("thrust", 0.65).phases(1, 2).weight(0.0).triggerSound("slb.soc.thrust.2").damage(DamageWindow.span(0.1, 0.3, 8.0, 4.0, HitShape.CORRIDOR)).recovery("nameless_recovery").rotationUntil(0.1).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("timeskip_jump").animation("timeskip_jump", 4.6).phases(1, 2).weight(0.0).damage(DamageWindow.span(0.95, 1.6, 8.0, 5.0, HitShape.RADIAL), DamageWindow.span(2.35, 3.0, 8.0, 5.0, HitShape.RADIAL)).sounds(MelkorAttacks.fireBursts(16, 19, 22, 25, 28, 31, 34, 37, 40, 43, 46, 49, 52, 55, 58, 61)).sounds(new SoundCue(3.0, "slb.soc.breathing")).actions(new TimedAction(0.0, (boss, target) -> {
            MelkorAttackEffects.beginTimeSkip(boss, target);
            boss.setClockMode(3);
        }), new TimedAction(0.1, (boss, target) -> {
            MelkorAttackEffects.teleportNearTarget(boss, target, 5.0, 1.0);
            boss.holdGravity(MelkorEntity.GravityHold.SCRIPTED);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.getEvaluator().setTimeSkipTimer(400);
        }), new TimedAction(0.3, MelkorAttackEffects::endTimeSkip), new TimedAction(0.9, (boss, target) -> {
            boss.releaseGravity(MelkorEntity.GravityHold.SCRIPTED);
            boss.setSpinningVisible(true);
            boss.setClockVisual(2);
        }), new TimedAction(1.3, (boss, target) -> boss.setClockMode(4)), new TimedAction(1.6, (boss, target) -> boss.setRotationMode(11)), new TimedAction(2.3, (boss, target) -> boss.setRotationMode(0)), new TimedAction(2.7, (boss, target) -> boss.setClockMode(1)), new TimedAction(2.95, MelkorAttackEffects::faceTargetInstantly), new TimedAction(3.0, (boss, target) -> {
            boss.setSpinningVisible(false);
            boss.setClockVisual(0);
        }), new TimedAction(3.6, MelkorAttackEffects::spawnBigFirePillarAtTarget), new TimedAction(4.55, (boss, target) -> boss.getEvaluator().setTimeSkipTimer(100))).followUp(MelkorAttack.FollowUp.chance(0.0, 0.5, "timeskip_jump3")).recovery("abyss_recovery").alwaysRecover().recoveryBlend(0).lockFacing().blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("timeskip_jump3").animation("timeskip_jump3", 8.0).phases(1, 2).weight(0.0).damage(DamageWindow.span(0.85, 1.5, 8.0, 5.0, HitShape.RADIAL), DamageWindow.spanRepeating(2.2, 6.4, 8.0, 2.0, HitShape.RADIAL)).sounds(MelkorAttacks.fireBursts(14, 17, 20, 23, 26, 29, 32, 35, 38, 41, 44, 45, 47, 48, 50, 51, 53, 56, 59, 62, 65, 68, 71, 74, 77, 80, 83, 86, 89, 92, 95, 98, 101, 104, 107, 110, 113, 116, 119, 122, 124, 125, 128, 129)).actions(new TimedAction(0.0, (boss, target) -> {
            MelkorAttackEffects.beginTimeSkip(boss, target);
            boss.setClockMode(3);
        }), new TimedAction(0.1, (boss, target) -> {
            MelkorAttackEffects.teleportNearTarget(boss, target, 5.0, 1.0);
            boss.holdGravity(MelkorEntity.GravityHold.SCRIPTED);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.getEvaluator().setTimeSkipTimer(600);
        }), new TimedAction(0.3, MelkorAttackEffects::endTimeSkip), new TimedAction(0.8, (boss, target) -> {
            boss.releaseGravity(MelkorEntity.GravityHold.SCRIPTED);
            boss.setSpinningVisible(true);
            boss.setClockVisual(2);
        }), new TimedAction(1.2, (boss, target) -> boss.setClockMode(4)), new TimedAction(1.5, (boss, target) -> boss.setRotationMode(11)), new TimedAction(2.2, (boss, target) -> boss.setRotationMode(12)), new TimedAction(2.6, (boss, target) -> boss.setClockMode(4)), new TimedAction(5.5, (boss, target) -> {
            boss.setRotationMode(0);
            boss.setClockMode(1);
        }), new TimedAction(6.4, MelkorAttackEffects::faceTargetInstantly), new TimedAction(6.45, (boss, target) -> {
            boss.setSpinningVisible(false);
            boss.setClockVisual(0);
        }), new TimedAction(7.1, MelkorAttackEffects::spawnBigFirePillarAtTarget), new TimedAction(7.95, (boss, target) -> boss.getEvaluator().setTimeSkipTimer(100))).recovery("abyss_recovery").alwaysRecover().recoveryBlend(0).lockFacing().blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("running_sideways").animation("jump_back_to_running_sideways_part1", 1.5).phases(1, 2).weight(0.0).sounds(new SoundCue(0.45, "slb.soc.running"), new SoundCue(0.6, "slb.soc.armor"), new SoundCue(0.75, "slb.soc.running"), new SoundCue(0.9, "slb.soc.armor"), new SoundCue(1.05, "slb.soc.running"), new SoundCue(1.2, "slb.soc.armor"), new SoundCue(1.35, "slb.soc.running"), new SoundCue(1.5, "slb.soc.armor")).actions(new TimedAction(0.05, (boss, target) -> {
            boss.setStrafing(true);
            boss.getEvaluator().setTimeSkipTimer(300);
        }), new TimedAction(1.45, (boss, target) -> {
            boss.setStrafing(false);
            boss.setInvisible(true);
            boss.setClockVisual(2);
        })).followUp(MelkorAttack.FollowUp.always(1.5, "running_sideways_2")).recovery("abyss_recovery").recoveryBlend(0).blend(0).build());
        MelkorAttacks.register(MelkorAttack.builder("running_sideways_2").animation("malkor_running_sideways_part2", 1.2).phases(1, 2).weight(0.0).sounds(new SoundCue(0.15, "slb.soc.running"), new SoundCue(0.3, "slb.soc.armor"), new SoundCue(0.45, "slb.soc.running"), new SoundCue(0.6, "slb.soc.armor"), new SoundCue(0.75, "slb.soc.running"), new SoundCue(0.9, "slb.soc.armor"), new SoundCue(1.05, "slb.soc.running"), new SoundCue(1.2, "slb.soc.armor")).actions(new TimedAction(0.0, (boss, target) -> {
            MelkorAttackEffects.beginTimeSkip(boss, target);
            boss.setStrafing(true);
        }), new TimedAction(0.2, MelkorAttackEffects::endTimeSkip), new TimedAction(1.15, (boss, target) -> {
            boss.setStrafing(false);
            boss.setInvisible(true);
            boss.setClockVisual(2);
        })).followUp(MelkorAttack.FollowUp.always(1.2, "timeskip_jump")).recovery("abyss_recovery").recoveryBlend(0).blend(0).build());
        JUMP_BACK_FOLLOW_UPS = List.of("gael", "gael", "thrust_windup", "thrust_windup", "running_sideways");
        JUMP_BACK_FOLLOW_UPS_PHASE_2 = List.of("gael", "gael", "thrust_windup", "thrust_windup", "running_sideways", "fire_cracks_combo", "fire_cracks_combo");
    }
}

