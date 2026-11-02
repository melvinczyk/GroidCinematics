package com.groid.cinematics.added.soulslike.nightlord.entity;

import com.groid.cinematics.added.soulslike.nightlord.attack.CombatAttackEvaluator;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import java.util.EnumSet;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class NightLordPhaseChangeGoal
extends Goal {
    private static final double CINEMATIC_TOTAL = 12.65;
    private static final double BLEND = 0.4;
    private static final double RETREAT_DISTANCE = 15.0;
    private static final double WALK_STEP = 0.15;
    private static final double WALK_STANDOFF = 4.0;
    private final NightLordEntity boss;
    private double timer = -0.4;
    private boolean firstCryFired;
    private boolean secondCryFired;
    private boolean darknessFired;
    private boolean titleFired;
    private boolean musicFired;
    private boolean teleportFired;
    private boolean walkAnimFired;
    private boolean phaseSetFired;

    public NightLordPhaseChangeGoal(NightLordEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.TARGET));
    }

    private CombatAttackEvaluator evaluator() {
        return this.boss.getEvaluator();
    }

    public boolean canUse() {
        return this.boss.isPhaseChanging();
    }

    public boolean canContinueToUse() {
        return this.boss.isPhaseChanging();
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void start() {
        this.timer = -0.4;
        this.firstCryFired = false;
        this.secondCryFired = false;
        this.darknessFired = false;
        this.titleFired = false;
        this.musicFired = false;
        this.teleportFired = false;
        this.walkAnimFired = false;
        this.phaseSetFired = false;
        this.boss.getNavigation().stop();
        this.boss.triggerCinematicAnimation("death");
    }

    public void tick() {
        this.timer += 0.05;
        this.boss.getNavigation().stop();
        if (!this.firstCryFired && this.timer >= 0.0) {
            this.firstCryFired = true;
            this.boss.playCueSound("slb.soc.death.1");
        }
        if (!this.secondCryFired && this.timer >= 0.45) {
            this.secondCryFired = true;
            this.boss.playCueSound("slb.soc.death.2");
        }
        if (!this.darknessFired && this.timer >= 2.6) {
            this.darknessFired = true;
            this.boss.playCueSound("slb.soc.death.3");
            this.applyDarknessToNearbyPlayers();
        }
        if (!this.titleFired && this.timer >= 4.5) {
            this.titleFired = true;
            this.sendBlackTitle();
        }
        if (!this.musicFired && this.timer >= 4.25) {
            this.musicFired = true;
            this.boss.switchMusicTrack("slb.nl.music.2");
            this.boss.armSpecialAttack(1960);
        }
        if (!this.teleportFired && this.timer >= 7.25) {
            this.teleportFired = true;
            this.teleportBossAway();
            this.spawnTeleportParticles();
        }
        if (!this.walkAnimFired && this.timer >= 7.3) {
            this.walkAnimFired = true;
            this.boss.triggerCinematicAnimation("phase_change_walking");
            this.boss.playCueSound("slb.soc.armor");
        }
        if (this.walkAnimFired && this.timer < 12.65) {
            this.walkTowardTarget();
        }
        if (!this.phaseSetFired && this.timer >= 7.65) {
            this.phaseSetFired = true;
            this.finishPhaseChange();
        }
        if (this.timer >= 13.15) {
            this.boss.clearPhaseChanging();
        }
    }

    private void applyDarknessToNearbyPlayers() {
        Level level = this.boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        for (ServerPlayer player : serverLevel.players()) {
            if (!(this.boss.distanceTo((Entity)player) <= 50.0f)) continue;
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 1, false, false));
        }
    }

    private void sendBlackTitle() {
        Level level = this.boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        MutableComponent black = Component.literal((String)"\ue001").withStyle(s -> s.withFont(new ResourceLocation("groidcinematics", "soulslike/" + "default")));
        ClientboundSetTitlesAnimationPacket timingsPacket = new ClientboundSetTitlesAnimationPacket(10, 80, 10);
        ClientboundSetTitleTextPacket titlePacket = new ClientboundSetTitleTextPacket((Component)black);
        for (ServerPlayer player : serverLevel.players()) {
            if (!(this.boss.distanceTo((Entity)player) <= 75.0f)) continue;
            player.connection.send((Packet)timingsPacket);
            player.connection.send((Packet)titlePacket);
        }
    }

    private void teleportBossAway() {
        LivingEntity target = this.boss.getTarget();
        Vec3 forward = target != null ? target.position().subtract(this.boss.position()).normalize() : this.boss.getLookAngle();
        Vec3 dest = this.boss.position().subtract(forward.scale(15.0));
        this.boss.teleportTo(dest.x, dest.y, dest.z);
        if (target != null) {
            this.boss.lookAt(EntityAnchorArgument.Anchor.EYES, target.position());
        }
    }

    private void walkTowardTarget() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            return;
        }
        Vec3 to = target.position().subtract(this.boss.position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        if (flat <= 4.0) {
            return;
        }
        float yaw = (float)(Mth.atan2((double)to.z, (double)to.x) * 57.29577951308232) - 90.0f;
        this.boss.setYRot(yaw);
        this.boss.yBodyRot = yaw;
        this.boss.setYHeadRot(yaw);
        float rad = yaw * ((float)Math.PI / 180);
        Vec3 step = new Vec3((double)(-Mth.sin((float)rad)) * 0.15, 0.0, (double)Mth.cos((float)rad) * 0.15);
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.boss.move(MoverType.SELF, step);
        this.boss.hasImpulse = true;
    }

    private void spawnTeleportParticles() {
        Level level = this.boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        DustColorTransitionOptions dust = new DustColorTransitionOptions(new Vector3f(0.2f, 0.4f, 1.0f), new Vector3f(1.0f, 1.0f, 1.0f), 1.5f);
        serverLevel.sendParticles((ParticleOptions)dust, this.boss.getX(), this.boss.getY() + (double)(this.boss.getBbHeight() / 2.0f), this.boss.getZ(), 80, 1.0, 1.0, 1.0, 0.3);
    }

    private void finishPhaseChange() {
        this.boss.heal(this.boss.getMaxHealth());
        this.boss.setPhase(2);
        this.evaluator().resetCombo();
    }
}

