package com.groid.cinematics.added.abyssal.entity.ai.module.basic;

import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AbyssalTaunt {
    private static final int TAUNT_TICKS = 28;
    private static final float HEAL_AMOUNT = 60.0f;

    private AbyssalTaunt() {
    }

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        Player player;
        LivingEntity target = boss.getTarget();
        if (!(target instanceof Player) || !(player = (Player)target).isAlive()) {
            boss.resetAttack();
            return;
        }
        if (!SkillCastHelper.snapCasterToGround(boss, sl, 3.5)) {
            boss.resetAttack();
            return;
        }
        boss.getNavigation().stop();
        boss.setDeltaMovement(Vec3.ZERO);
        boss.hasImpulse = true;
        if (boss.attackTick == 1) {
            boss.heal(60.0f);
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, false, true, true));
            boss.playSound(SoundEvents.WARDEN_ROAR, 2.6f, 0.92f);
            boss.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.8f, 0.76f);
            AbyssalEffects.spawnFearBurst(sl, boss.position().add(0.0, 1.5, 0.0), 0.45, 0.6);
        }
        if (boss.attackTick % 6 == 0) {
            AbyssalEffects.spawnCharge(sl, boss.position().add(0.0, 2.0, 0.0), 0.25, 0.35);
        }
        if (boss.attackTick >= 28) {
            boss.resetAttack();
        }
    }
}

