package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.groid.cinematics.added.soulslike.nightlord.attack.Attack;
import com.groid.cinematics.added.soulslike.nightlord.attack.AttackEffects;
import com.groid.cinematics.added.soulslike.nightlord.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.nightlord.attack.SoundCue;
import com.groid.cinematics.added.soulslike.nightlord.attack.TimedAction;
import com.groid.cinematics.added.soulslike.nightlord.entity.AttackRange;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class NightLordAttacks {
    private static final String TELEPORT_IN_SOUND = "slb.lothran.teleport.in";
    public static final String TELEPORT_OUT_SOUND = "slb.lothran.teleport.out";
    public static final List<Attack> ALL = List.of(Attack.builder("soc_light").animation("light", 0.75).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).damageWindow(0.38, 0.42, 6.0, 3.0).triggerSound("slb.soc.light.1").soundCues(new SoundCue(0.0, "slb.soc.light.2")).tail(-0.3).teleportOut("light_teleport_out", 0.75, 0.1).build(), Attack.builder("soc_heavy").animation("heavy", 1.5).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).damageWindow(0.88, 0.92, 10.0, 3.0).triggerSound("slb.soc.heavy.1").soundCues(new SoundCue(0.65, "slb.soc.heavy.2")).tail(0.45).teleportOut("heavy_teleport_out", 1.5, 0.5).build(), Attack.builder("soc_jump_back").animation("jump_back", 0.6).lockFacing().movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).triggerSound("slb.soc.jump_back").keepFullLength().cooldown(2.0).build(), Attack.builder("soc_thrust").animation("thrust", 0.65).rotationUntil(0.1).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.MID).weight(0.0).damageWindow(0.1, 0.3, 7.0, 4.0).soundCues(new SoundCue(0.0, "slb.soc.thrust.2")).timedActions(new TimedAction(0.3, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnLightningRain(boss, 1, 6.0, 8.0);
        }
    })).blend(0).build(), Attack.builder("soc_abyss").animation("abyss", 2.5).rotationUntil(0.85).endsRotated(-360).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(3.0).damageWindow(0.85, 1.5, 9.0, 3.5).soundCues(new SoundCue(0.0, "slb.soc.abyss.1"), new SoundCue(0.6, "slb.soc.abyss.2"), new SoundCue(1.55, "slb.soc.breathing")).timedActions(new TimedAction(0.9, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnLightningRain(boss, 1, 6.0, 8.0);
        }
    }), new TimedAction(1.1, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnLightningRain(boss, 1, 6.0, 8.0);
        }
    }), new TimedAction(1.25, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnLightningRain(boss, 1, 6.0, 8.0);
        }
    })).keepFullLength().teleportOut("abyss_teleport_out", 2.5, 1.55).build(), Attack.builder("soc_abyss_teleport_in").animation("abyss_teleport_in", 2.5).rotationUntil(0.85).endsRotated(-360).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(0.0).damageWindow(0.85, 1.5, 9.0, 3.5).soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.0, "slb.soc.abyss.1"), new SoundCue(0.6, "slb.soc.abyss.2"), new SoundCue(1.55, "slb.soc.breathing")).timedActions(new TimedAction(0.0, (boss, target) -> AttackEffects.teleportNearTarget(boss, target, 3.0, 0.0)), new TimedAction(0.0, (boss, target) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, target) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.8, (boss, target) -> boss.setTeleportVisual(TeleportVisual.NONE))).keepFullLength().blend(0).build(), Attack.builder("soc_heavy_teleport_in").animation("heavy_teleport_in", 1.5).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.MID).weight(0.0).damageWindow(0.88, 0.92, 10.0, 3.0).triggerSound("slb.soc.heavy.1").soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.65, "slb.soc.heavy.2")).timedActions(new TimedAction(0.0, (boss, target) -> AttackEffects.teleportNearTarget(boss, target, 3.0, 0.0)), new TimedAction(0.0, (boss, target) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, target) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.3, (boss, target) -> boss.setTeleportVisual(TeleportVisual.NONE))).tail(0.45).blend(0).build(), Attack.builder("soc_gael_teleport_in").animation("gael_teleport_in", 3.3).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.FAR, AttackRange.MID).weight(0.0).damageWindows(DamageWindow.radial(2.48, 2.52, 9.0, 5.0, 1)).soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.0, "slb.soc.gael.1"), new SoundCue(0.9, "slb.soc.gael.2"), new SoundCue(2.5, "slb.soc.fire")).timedActions(new TimedAction(0.0, (boss, target) -> AttackEffects.teleportNearTarget(boss, target, 5.0, 3.0)), new TimedAction(0.0, (boss, t) -> boss.holdGravity(NightLordEntity.GravityHold.SCRIPTED)), new TimedAction(0.75, (boss, t) -> {
        boss.releaseGravity(NightLordEntity.GravityHold.SCRIPTED);
        AttackEffects.diveForward(boss, 4.0, 5.0, 10);
    }), new TimedAction(2.5, (boss, t) -> {
        Level patt21614$temp = boss.level();
        if (patt21614$temp instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)patt21614$temp;
            AttackEffects.socGaelParticles(sl, boss);
        }
    }), new TimedAction(0.05, (boss, t) -> boss.scheduleOnLanding(b -> {
        b.schedule(7, AttackEffects::socGaelImpact);
        if (b.getPhase() != 2) {
            return;
        }
        b.schedule(5, b2 -> AttackEffects.spawnLandingShock(b2, 6.0, 10.0, false));
        b.schedule(35, b2 -> AttackEffects.spawnInstantLightningAtTarget(b2, t, 9.0));
    })), new TimedAction(0.0, (boss, target) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, target) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.8, (boss, target) -> boss.setTeleportVisual(TeleportVisual.NONE))).keepFullLength().blend(0).build(), Attack.builder("soc_nameless_teleport_in").animation("nameless_teleport_in", 1.8).rotationWindow(0.05, 1.3).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.FAR).weight(0.0).damageWindow(1.3, 1.5, 7.0, 5.5).triggerSound("slb.soc.abyss.1").soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.65, "slb.soc.thrust.1"), new SoundCue(1.35, "slb.soc.thrust.2")).timedActions(new TimedAction(1.4, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnDelayedLightningAhead(boss, 5.0, 8.0);
        }
    }), new TimedAction(0.0, (boss, target) -> AttackEffects.teleportNearTarget(boss, target, 10.0, 0.0)), new TimedAction(0.0, (boss, target) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, target) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.8, (boss, target) -> boss.setTeleportVisual(TeleportVisual.NONE))).keepFullLength().blend(0).build(), Attack.builder("soc_gael").animation("gael", 3.3).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.FAR, AttackRange.MID).weight(3.0).damageWindows(DamageWindow.radial(2.48, 2.52, 9.0, 5.0, 1)).soundCues(new SoundCue(0.0, "slb.soc.gael.1"), new SoundCue(0.9, "slb.soc.gael.2"), new SoundCue(2.5, "slb.soc.fire")).timedActions(new TimedAction(0.1, (boss, t) -> {
        AttackEffects.leapTowardTarget(boss, t, 18, 2.4, 0.9, 1.5);
        boss.scheduleOnLanding(b -> b.schedule(7, AttackEffects::socGaelImpact));
    }), new TimedAction(2.5, (boss, t) -> {
        Level patt31760$temp = boss.level();
        if (patt31760$temp instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)patt31760$temp;
            AttackEffects.socGaelParticles(sl, boss);
        }
        if (boss.getPhase() == 2) {
            AttackEffects.spawnInstantLightningAtTarget(boss, t, 9.0);
        }
    })).keepFullLength().teleportOut("gael_teleport_out", 3.3, 2.35).build(), Attack.builder("soc_nameless").animation("nameless", 1.8).rotationWindow(0.05, 1.3).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.FAR, AttackRange.MID).weight(3.0).damageWindow(1.6, 1.8, 7.0, 5.5).triggerSound("slb.soc.abyss.1").soundCues(new SoundCue(0.65, "slb.soc.thrust.1"), new SoundCue(1.35, "slb.soc.thrust.2")).timedActions(new TimedAction(1.4, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnDelayedLightningAhead(boss, 5.0, 8.0);
        }
    }), new TimedAction(1.6, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnLightningRain(boss, 1, 6.0, 8.0);
        }
    })).keepFullLength().teleportOut("nameless_teleport_out", 1.8, 0.85).build(), Attack.builder("soc_lightning_jump").animation("lightning_jump", 4.15).lightningBone(1).textureSet(1).rotationUntil(3.15).movesets(Moveset.SOC).phases(2).ranges(AttackRange.MID, AttackRange.FAR).weight(6.0).cooldown(9.0).triggerSound("slb.soc.lightning_jump.1").soundCues(new SoundCue(0.7, "slb.soc.lightning_jump.2"), new SoundCue(1.1, "slb.soc.lightning_jump.3"), new SoundCue(3.0, "slb.soc.lightning_jump.4")).timedActions(new TimedAction(0.9, (boss, t) -> {
        AttackEffects.leapTowardTarget(boss, t, 45, 1.0);
        boss.scheduleOnLanding(b -> {
            AttackEffects.spawnLandingShock(b, 25.0, 10.0, false);
            AttackEffects.spawnLightningRain(b, 7, 15.0, 8.0);
        });
    })).build(), Attack.builder("soc_lightning_smash").animation("lightning_smash", 4.1).lightningBone(2).textureSet(2, 2.0).movesets(Moveset.SOC).phases(2).ranges(AttackRange.MID, AttackRange.FAR).weight(6.0).triggerSound("slb.soc.phase_change.4").soundCues(new SoundCue(1.75, "slb.soc.phase_change.3")).timedActions(new TimedAction(2.0, (boss, t) -> AttackEffects.spawnLandingShock(boss, 22.0, 12.0, false)), new TimedAction(2.0, (boss, t) -> AttackEffects.spawnLightningRain(boss, 3, 15.0, 8.0)), new TimedAction(2.5, (boss, t) -> AttackEffects.spawnLightningRain(boss, 2, 15.0, 8.0)), new TimedAction(3.0, (boss, t) -> AttackEffects.spawnLightningRain(boss, 2, 15.0, 8.0))).teleportOut("lightning_smash_teleport_out", 4.1, 3.15).build(), Attack.builder("soc_lightning_catch").animation("lightning_catch", 2.85).lightningBone(1).textureSet(1).rotationUntil(1.45).movesets(Moveset.SOC).phases(2).ranges(AttackRange.MID, AttackRange.FAR).weight(6.0).soundCues(new SoundCue(0.0, "slb.soc.lightning_jump.1"), new SoundCue(0.0, "slb.soc.lightning_jump.2"), new SoundCue(0.8, "slb.soc.lightning_jump.3"), new SoundCue(1.2, "slb.soc.phase_change.3")).timedActions(new TimedAction(0.0, (boss, t) -> boss.setTeleportVisual(TeleportVisual.LIGHTNING_SPEAR)), new TimedAction(1.6, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE)), new TimedAction(0.0, (boss, t) -> {
        AttackEffects.leapTowardTargetExact(boss, t, 29, 1.0);
        boss.scheduleOnLanding(b -> {
            AttackEffects.spawnLandingShock(b, 25.0, 10.0, false);
            AttackEffects.spawnLightningRain(b, 7, 15.0, 8.0);
        });
    })).build(), Attack.builder("soc_jump_back_kamehameha").animation("aw_jump_back_kamehameha_into_aw_kamehameha", 5.65).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(0.0).damageWindow(0.8, 5.0, 16.0, 6.0).triggerSound("slb.soc.jump_back").build(), Attack.builder("aw_light").animation("aw_light", 0.85).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).damageWindow(0.38, 0.42, 6.0, 3.0).soundCues(new SoundCue(0.0, "slb.aw.light")).noHitParticle().tail(-0.3).build(), Attack.builder("aw_heavy").animation("aw_heavy", 1.2).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).damageWindow(0.58, 0.62, 10.0, 3.0).triggerSound("slb.aw.voice").soundCues(new SoundCue(0.35, "slb.aw.heavy")).noHitParticle().timedActions(new TimedAction(0.55, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnFireWave(boss, 9.0);
        }
    })).teleportOut("aw_heavy_teleport_out", 1.55, 0.6).build(), Attack.builder("aw_jump_back").animation("jump_back", 0.6).lockFacing().movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).triggerSound("slb.soc.jump_back").keepFullLength().cooldown(2.0).build(), Attack.builder("aw_abyss").animation("aw_abyss", 2.5).rotationUntil(0.85).endsRotated(-360).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE).weight(3.0).damageWindow(0.85, 1.5, 9.0, 3.5).soundCues(new SoundCue(0.0, "slb.aw.abyss")).teleportOut("aw_abyss_teleport_out", 2.5, 1.55).build(), Attack.builder("aw_gael").animation("aw_gael", 0.9).rotationWindow(0.1, 0.9).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(3.0).soundCues(new SoundCue(0.0, "slb.aw.voice"), new SoundCue(0.0, "slb.aw.jump.1"), new SoundCue(0.75, "slb.aw.jump.2")).timedActions(new TimedAction(0.1, (boss, t) -> {
        AttackEffects.leapTowardTarget(boss, t, 16, 1.0, 3.2, 1.5);
        boss.scheduleOnLanding(b -> b.schedule(3, b2 -> AttackEffects.awLightningJumpImpact(b2)));
    }), new TimedAction(1.05, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnFireWave(boss, 9.0);
        }
    })).keepFullLength().tail(0.5).teleportOut("aw_gael_teleport_out", 1.45, 0.5).build(), Attack.builder("aw_abyss_teleport_in").animation("aw_abyss_teleport_in", 2.5).rotationUntil(0.85).endsRotated(-360).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(0.0).damageWindow(0.85, 1.5, 9.0, 3.5).soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.0, "slb.aw.abyss")).timedActions(new TimedAction(0.0, (boss, target) -> AttackEffects.teleportNearTarget(boss, target, 3.0, 0.0)), new TimedAction(0.0, (boss, target) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, target) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.8, (boss, target) -> boss.setTeleportVisual(TeleportVisual.NONE))).blend(0).build(), Attack.builder("aw_gael_teleport_in").animation("aw_gael_teleport_in", 0.9).rotationWindow(0.05, 0.9).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(0.0).soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.0, "slb.aw.voice"), new SoundCue(0.0, "slb.aw.jump.1"), new SoundCue(0.75, "slb.aw.jump.2")).timedActions(new TimedAction(0.0, (boss, t) -> AttackEffects.teleportNearTarget(boss, t, 5.0, 3.0)), new TimedAction(0.0, (boss, tt) -> boss.holdGravity(NightLordEntity.GravityHold.SCRIPTED)), new TimedAction(0.9, (boss, tt) -> {
        boss.releaseGravity(NightLordEntity.GravityHold.SCRIPTED);
        AttackEffects.diveForward(boss, 4.0, 5.0, 6);
    }), new TimedAction(0.05, (boss, tt) -> boss.scheduleOnLanding(b -> AttackEffects.awLightningJumpImpact(b))), new TimedAction(0.0, (boss, t) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, t) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.8, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE)), new TimedAction(1.05, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnFireWave(boss, 9.0);
        }
    })).keepFullLength().tail(0.7).blend(0).build(), Attack.builder("aw_heavy_teleport_in").animation("aw_heavy_teleport_in", 1.45).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.MID).weight(0.0).damageWindow(0.83, 0.87, 10.0, 3.0).triggerSound("slb.aw.voice").soundCues(new SoundCue(0.0, "slb.lothran.teleport.in"), new SoundCue(0.6, "slb.aw.heavy")).timedActions(new TimedAction(0.0, (boss, t) -> AttackEffects.teleportInFrontOfTarget(boss, t, 3.0)), new TimedAction(0.0, (boss, t) -> boss.setTeleportVisual(TeleportVisual.LIGHT_CIRCLE)), new TimedAction(0.25, (boss, t) -> boss.setTeleportVisual(TeleportVisual.TELEPORT_LIGHT_CIRCLE)), new TimedAction(0.55, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE)), new TimedAction(0.8, (boss, t) -> {
        if (boss.getPhase() == 2) {
            AttackEffects.spawnFireWave(boss, 9.0);
        }
    })).tail(0.45).blend(0).build(), Attack.builder("soc_special_attack").animation("special_attack_full", 9.3).movesets(Moveset.SOC).phases(2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(0.0).soundCues(new SoundCue(0.0, "slb.soc.lightning_jump.1"), new SoundCue(0.0, "slb.lothran.player_light_wave"), new SoundCue(0.7, "slb.soc.lightning_jump.2"), new SoundCue(2.0, "slb.lothran.followup_light_wave"), new SoundCue(3.5, "slb.lothran.player_light_wave"), new SoundCue(4.5, "slb.soc.lightning_jump.2"), new SoundCue(4.75, "slb.lothran.followup_light_wave"), new SoundCue(5.9, "slb.lothran.player_light_wave"), new SoundCue(6.9, "slb.soc.lightning_jump.2"), new SoundCue(7.15, "slb.lothran.followup_light_wave")).timedActions(new TimedAction(0.0, (boss, t) -> boss.switchMusicTrackOnce("slb.nl.music.3")), new TimedAction(0.0, (boss, t) -> AttackEffects.chooseSpecialElement(boss)), new TimedAction(0.9, (boss, t) -> {
        AttackEffects.leapStraightUp(boss, 45, 0.45, 2.0);
        int el = AttackEffects.currentSpecialElement(boss);
        boss.scheduleOnLanding(b -> AttackEffects.spawnElementWaves(b, el, 5, 40.0, 7.0));
    }), new TimedAction(4.55, (boss, t) -> {
        AttackEffects.leapStraightUp(boss, 27, 1.0, 2.5);
        int el = AttackEffects.chooseSpecialElement(boss);
        boss.scheduleOnLanding(b -> AttackEffects.spawnElementWaves(b, el, 5, 40.0, 7.0));
    }), new TimedAction(6.95, (boss, t) -> {
        AttackEffects.leapStraightUp(boss, 27, 1.0, 2.5);
        int el = AttackEffects.chooseSpecialElement(boss);
        boss.scheduleOnLanding(b -> AttackEffects.spawnElementWaves(b, el, 5, 40.0, 7.0));
    }), new TimedAction(9.2, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE))).build(), Attack.builder("soc_gigant_lightning_bolt").animation("gigant_lightning_bolt", 14.35).lightningBone(3).textureSet(1, 6.0, 13.0).movesets(Moveset.SOC).phases(2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).healthBelow(0.3333333333333333).weight(4.0).rotationWindow(7.0, 14.35).keepFullLength().cooldown(60.0).soundCues(new SoundCue(0.0, "slb.soc.phase_change.1"), new SoundCue(0.5, "slb.soc.lightning_jump.1"), new SoundCue(2.0, "slb.soc.lightning_jump.2"), new SoundCue(6.85, "slb.soc.lightning_jump.3"), new SoundCue(10.9, "slb.lothran.followup_light_wave"), new SoundCue(11.85, "slb.soc.phase_change.3")).timedActions(new TimedAction(4.0, (boss, t) -> AttackEffects.playInTheSky(boss, "slb.soc.lightning_charge.1", 10.0f)), new TimedAction(9.0, (boss, t) -> AttackEffects.playInTheSky(boss, "slb.soc.lightning_charge.1", 10.0f)), new TimedAction(9.0, (boss, t) -> AttackEffects.playInTheSky(boss, "slb.lothran.player_light_wave", 7.0f)), new TimedAction(2.15, (boss, t) -> boss.setInvulnerable(true)), new TimedAction(6.75, (boss, t) -> AttackEffects.teleportOntoRandomPlayer(boss)), new TimedAction(7.0, (boss, t) -> {
        AttackEffects.spawnLandingShock(boss, 30.0, 20.0);
        AttackEffects.spawnLightningRain(boss, 7, 15.0, 8.0);
    }), new TimedAction(12.15, (boss, t) -> {
        boss.setInvulnerable(false);
        AttackEffects.spawnLandingShock(boss, 30.0, 20.0);
        AttackEffects.spawnLightningRain(boss, 7, 15.0, 8.0);
    }), new TimedAction(12.25, (boss, t) -> AttackEffects.spawnLightWaves(boss, 5, 40.0, 7.0))).build(), Attack.builder("aw_abyss_combo").animation("aw_abyss_combo", 4.35).rotationUntil(0.85).endsRotated(-360).movesets(Moveset.AW).phases(2).ranges(AttackRange.CLOSE).weight(0.0).keepFullLength().damageWindow(0.85, 1.5, 9.0, 3.5).soundCues(new SoundCue(0.0, "slb.aw.abyss"), new SoundCue(1.6, "slb.aw.abyss"), new SoundCue(3.45, "slb.aw.voice"), new SoundCue(3.5, "slb.aw.jump.1"), new SoundCue(4.2, "slb.aw.jump.2")).timedActions(new TimedAction(3.5, (boss, t) -> {
        AttackEffects.leapTowardTarget(boss, t, 16, 1.0, 2.6);
        boss.scheduleOnLanding(b -> {
            AttackEffects.awGaelImpact(b);
            if (b.getPhase() == 2) {
                AttackEffects.spawnFireWave(b, 9.0);
            }
        });
    })).tail(0.5).build(), Attack.builder("aw_scream").animation("scream", 6.7).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(3.0).cooldown(45.0).keepFullLength().soundCues(new SoundCue(0.0, "slb.soc.armor"), new SoundCue(0.35, "slb.soc.death.2"), new SoundCue(6.3, "slb.soc.armor")).timedActions(new TimedAction(0.35, (boss, t) -> AttackEffects.spawnNightOrbs(boss, t, 8.0))).lockFacing().build(), Attack.builder("soc_kamehameha").animation("kamehameha", 5.05).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(3.0).cooldown(45.0).rotationWindow(0.0, 2.15).triggerSound("slb.soc.kamehameha.1").soundCues(new SoundCue(2.05, "slb.soc.kamehameha.2"), new SoundCue(3.55, "slb.soc.orb.1")).timedActions(NightLordAttacks.buildBeamTicks()).build(), Attack.builder("aw_gael2").animation("aw_gael2", 2.0).rotationUntil(0.7).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(3.0).keepFullLength().soundCues(new SoundCue(0.0, "slb.aw.gael.1"), new SoundCue(0.75, "slb.aw.gael.2")).timedActions(new TimedAction(0.1, (boss, t) -> {
        AttackEffects.leapTowardTarget(boss, t, 12, 1.6, 3.0);
        boss.scheduleOnLanding(b -> {
            b.schedule(5, b2 -> AttackEffects.awLightningJumpImpact(b2, false));
            if (b.getPhase() == 2) {
                AttackEffects.spawnFireWave(b, 9.0);
            }
        });
    })).teleportOut("aw_gael2_teleport_out", 2.0, 1.05).build(), Attack.builder("aw_gael4").animation("aw_gael4", 1.35).rotationUntil(0.7).movesets(Moveset.AW).phases(1, 2).ranges(AttackRange.CLOSE, AttackRange.MID, AttackRange.FAR).weight(3.0).keepFullLength().timedActions(new TimedAction(0.9, (boss, t) -> {
        AttackEffects.awLightningJumpImpact(boss, false);
        if (boss.getPhase() == 2) {
            AttackEffects.spawnFireWave(boss, 9.0);
        }
    })).soundCues(new SoundCue(0.0, "slb.aw.roll.1"), new SoundCue(0.55, "slb.aw.roll.2")).chaseTarget(0.7, 0.33).teleportOut("aw_gael4_teleport_out", 1.35, 0.4).build(), Attack.builder("soc_heavy_backflip").animation("heavy_backflip", 1.6).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE).weight(0.0).keepFullLength().damageWindow(0.88, 0.92, 10.0, 3.0).triggerSound("slb.soc.heavy.1").soundCues(new SoundCue(0.65, "slb.soc.heavy.2"), new SoundCue(1.4, "slb.soc.running")).teleportOut("heavy_backflip_teleport_out", 1.6, 0.65).build(), Attack.builder("soc_heavy_backflip2").animation("heavy_backflip2", 1.6).movesets(Moveset.SOC).phases(1, 2).ranges(AttackRange.CLOSE).weight(0.0).keepFullLength().damageWindow(0.88, 0.92, 10.0, 3.0).triggerSound("slb.soc.heavy.1").build(), Attack.builder("soc_running_lightning_throw").animation("running_to_lightning_throw", 1.55).lightningBone(1).movesets(Moveset.SOC).phases(2).ranges(AttackRange.MID, AttackRange.FAR).weight(0.0).soundCues(new SoundCue(0.0, "slb.soc.lightning_throw.1")).timedActions(new TimedAction(0.0, (boss, t) -> boss.setTeleportVisual(TeleportVisual.LIGHTNING_SPEAR)), new TimedAction(1.25, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE))).build(), Attack.builder("soc_backwards_lightning_throw").animation("backwards_to_lightning_throw", 1.8).lightningBone(1).movesets(Moveset.SOC).phases(2).ranges(AttackRange.CLOSE, AttackRange.MID).weight(0.0).soundCues(new SoundCue(0.0, "slb.soc.lightning_throw.1")).timedActions(new TimedAction(0.0, (boss, t) -> boss.setTeleportVisual(TeleportVisual.LIGHTNING_SPEAR)), new TimedAction(1.25, (boss, t) -> boss.setTeleportVisual(TeleportVisual.NONE))).build());

    private static TimedAction[] buildBeamTicks() {
        ArrayList<TimedAction> out = new ArrayList<TimedAction>();
        for (double t = 2.15; t <= 5.05; t += 0.05) {
            out.add(new TimedAction(t, (boss, target) -> AttackEffects.tickKamehamehaBeam(boss)));
        }
        return out.toArray(new TimedAction[0]);
    }

    private NightLordAttacks() {
    }
}

