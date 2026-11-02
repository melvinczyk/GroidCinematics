package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFirePillarEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFireWaveEntity;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class MelkorAttackEffects {
    private static final double GRAVITY_PER_TICK = 0.08;
    private static final double MAX_LEAP_SPEED_PER_TICK = 1.5;
    private static final double LEAP_GROUND_OVERSHOOT = 5.0;
    public static final double NON_PLAYER_DAMAGE_FACTOR = 3.0;

    private MelkorAttackEffects() {
    }

    private static double arcHeight(int flightTicks, double gravityMultiplier, double peakBoost) {
        double g = 0.08 * gravityMultiplier;
        return g * (double)flightTicks * (double)flightTicks / 8.0 * peakBoost;
    }

    public static void leapTowardTarget(MelkorEntity boss, @Nullable LivingEntity target, int flightTicks, double peakBoost, double gravityMultiplier, double standoff) {
        if (target == null) {
            return;
        }
        int ticks = Math.max(1, flightTicks);
        Vec3 delta = target.position().subtract(boss.position());
        double flat = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (flat > 0.01) {
            double reach;
            double effective = Math.min(standoff, flat * 0.5);
            double keep = (flat - effective) / flat;
            if (flat * keep > (reach = 1.5 * (double)ticks)) {
                keep = reach / flat;
            }
            delta = new Vec3(delta.x * keep, delta.y, delta.z * keep);
        }
        delta = new Vec3(delta.x, delta.y - 5.0, delta.z);
        boss.startScriptedLeap(delta, MelkorAttackEffects.arcHeight(ticks, gravityMultiplier, peakBoost), ticks);
    }

    public static void diveForward(MelkorEntity boss, double forward, double down, int ticks) {
        float yaw = boss.getYRot() * ((float)Math.PI / 180);
        double dx = (double)(-Mth.sin((float)yaw)) * forward;
        double dz = (double)Mth.cos((float)yaw) * forward;
        boss.startScriptedLeap(new Vec3(dx, -down, dz), 0.0, Math.max(1, ticks));
    }

    public static void teleportNearTarget(MelkorEntity boss, @Nullable LivingEntity target, double distance, double heightOffset) {
        if (target == null) {
            return;
        }
        Vec3 toBoss = boss.position().subtract(target.position());
        double flat = Math.sqrt(toBoss.x * toBoss.x + toBoss.z * toBoss.z);
        Vec3 axis = flat < 0.01 ? MelkorAttackEffects.flatForward(target) : new Vec3(toBoss.x / flat, 0.0, toBoss.z / flat);
        Vec3 to = target.position().add(axis.scale(distance)).add(0.0, heightOffset, 0.0);
        boss.cancelScriptedLeap();
        boss.teleportTo(to.x, to.y, to.z);
        MelkorAttackEffects.faceTargetInstantly(boss, target);
    }

    public static void beginTimeSkip(MelkorEntity boss, @Nullable LivingEntity target) {
        Object object;
        boss.setInvisible(true);
        boss.triggerSkipFlash();
        boss.setClockVisual(2);
        SoundEvent sound = ModSounds.get("slb.te.skip");
        if (sound != null && (object = boss.level()) instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)object;
            for (ServerPlayer player : server.players()) {
                if (!((double)player.distanceTo((Entity)boss) <= 100.0)) continue;
                server.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.HOSTILE, 5.0f, 1.0f);
            }
        }
    }

    public static void endTimeSkip(MelkorEntity boss, @Nullable LivingEntity target) {
        boss.setInvisible(false);
        boss.setClockVisual(0);
    }

    public static void spawnLandingBurst(MelkorEntity boss, double radius) {
        MelkorAttackEffects.spawnLandingBurst(boss, radius, 0.0);
    }

    public static void spawnLandingBurst(MelkorEntity boss, double radius, double forward) {
        Level level = boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel)level;
        float yaw = boss.getYRot() * ((float)Math.PI / 180);
        double x = boss.getX() - (double)Mth.sin((float)yaw) * forward;
        double z = boss.getZ() + (double)Mth.cos((float)yaw) * forward;
        BlockPos below = BlockPos.containing((double)x, (double)boss.getY(), (double)z).below();
        BlockState state = server.getBlockState(below);
        double y = boss.getY() + 0.1;
        if (!state.isAir()) {
            server.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, state), x, y, z, 120, radius * 0.5, 0.2, radius * 0.5, 0.35);
        }
        server.sendParticles((ParticleOptions)ParticleTypes.FLAME, x, y, z, 40, radius * 0.4, 0.1, radius * 0.4, 0.08);
        server.sendParticles((ParticleOptions)ParticleTypes.CLOUD, x, y, z, 30, radius * 0.35, 0.05, radius * 0.35, 0.12);
    }

    public static List<LivingEntity> victims(MelkorEntity boss, AABB area) {
        return boss.level().getEntitiesOfClass(LivingEntity.class, area, victim -> {
            Player p;
            if (victim == boss || victim instanceof MelkorEntity) {
                return false;
            }
            if (victim instanceof Player && ((p = (Player)victim).isSpectator() || p.isCreative())) {
                return false;
            }
            return victim.isAlive() && victim.isAttackable();
        });
    }

    public static void hurtVictim(LivingEntity victim, DamageSource source, double amount) {
        double scaled = victim instanceof Player ? amount : amount * 3.0;
        victim.hurt(source, (float)scaled);
    }

    public static void landingImpact(MelkorEntity boss, double radius, double damage) {
        MelkorAttackEffects.landingImpact(boss, radius, damage, 0.0);
    }

    public static void landingImpact(MelkorEntity boss, double radius, double damage, double burstForward) {
        MelkorAttackEffects.spawnLandingBurst(boss, radius, burstForward);
        double scaled = damage * (Double)MelkorConfig.DAMAGE_MULTIPLIER.get();
        AABB box = boss.getBoundingBox().inflate(radius + 1.0);
        for (LivingEntity victim : MelkorAttackEffects.victims(boss, box)) {
            if ((double)victim.distanceTo((Entity)boss) > radius) continue;
            MelkorAttackEffects.hurtVictim(victim, boss.damageSources().mobAttack((LivingEntity)boss), scaled);
        }
    }

    public static void spawnFirePillar(MelkorEntity boss, int variant, double forward) {
        if (boss.getPhase() != 2) {
            return;
        }
        MelkorAttackEffects.spawnFirePillarForced(boss, variant, forward);
    }

    public static void spawnFirePillarAtTarget(MelkorEntity boss, @Nullable LivingEntity target) {
        if (target == null || boss.level().isClientSide) {
            return;
        }
        if ((double)boss.distanceTo((Entity)target) > 16.0) {
            return;
        }
        if (boss.getPhase() != 2) {
            return;
        }
        MelkorFirePillarEntity pillar = (MelkorFirePillarEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_PILLAR.get()).create(boss.level());
        if (pillar == null) {
            return;
        }
        pillar.setVariant(0);
        pillar.snapToGround(boss.level(), target.getX(), target.getY(), target.getZ());
        pillar.setYRot(boss.getYRot());
        pillar.yRotO = boss.getYRot();
        boss.level().addFreshEntity((Entity)pillar);
    }

    public static void spawnBigFirePillarAtTarget(MelkorEntity boss, @Nullable LivingEntity target) {
        if (target == null || boss.level().isClientSide || boss.getPhase() != 2) {
            return;
        }
        if ((double)boss.distanceTo((Entity)target) > 50.0) {
            return;
        }
        MelkorFirePillarEntity pillar = (MelkorFirePillarEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_PILLAR.get()).create(boss.level());
        if (pillar == null) {
            return;
        }
        pillar.setVariant(1);
        pillar.snapToGround(boss.level(), target.getX(), target.getY(), target.getZ());
        pillar.setYRot(boss.getYRot());
        pillar.yRotO = boss.getYRot();
        boss.level().addFreshEntity((Entity)pillar);
    }

    public static void spawnPlayerFireWave(Level level, Player player, double forward) {
        if (level.isClientSide) {
            return;
        }
        MelkorFireWaveEntity wave = (MelkorFireWaveEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_WAVE.get()).create(level);
        if (wave == null) {
            return;
        }
        float yaw = player.getYRot() * ((float)Math.PI / 180);
        double x = player.getX() - (double)Mth.sin((float)yaw) * forward;
        double z = player.getZ() + (double)Mth.cos((float)yaw) * forward;
        wave.moveTo(x, player.getY(), z, player.getYRot(), 0.0f);
        wave.yRotO = player.getYRot();
        wave.setPlayerOwner(player, (Double)MelkorConfig.SPEAR_WAVE_DAMAGE.get());
        level.addFreshEntity((Entity)wave);
    }

    public static void spawnPlayerFirePillar(Level level, Player player, Vec3 at) {
        if (level.isClientSide) {
            return;
        }
        MelkorFirePillarEntity pillar = (MelkorFirePillarEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_PILLAR.get()).create(level);
        if (pillar == null) {
            return;
        }
        pillar.setVariant(1);
        pillar.snapToGround(level, at.x, at.y, at.z);
        pillar.setPlayerOwner(player, (Double)MelkorConfig.SPEAR_PILLAR_DAMAGE.get());
        level.addFreshEntity((Entity)pillar);
    }

    public static void spawnFirePillarForced(MelkorEntity boss, int variant, double forward) {
        if (boss.level().isClientSide) {
            return;
        }
        MelkorFirePillarEntity pillar = (MelkorFirePillarEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_PILLAR.get()).create(boss.level());
        if (pillar == null) {
            return;
        }
        float yaw = boss.getYRot() * ((float)Math.PI / 180);
        double x = boss.getX() - (double)Mth.sin((float)yaw) * forward;
        double z = boss.getZ() + (double)Mth.cos((float)yaw) * forward;
        pillar.setVariant(variant);
        pillar.snapToGround(boss.level(), x, boss.getY(), z);
        pillar.setYRot(boss.getYRot());
        pillar.yRotO = boss.getYRot();
        boss.level().addFreshEntity((Entity)pillar);
    }

    public static void spawnFireWave(MelkorEntity boss, double forward) {
        if (boss.level().isClientSide) {
            return;
        }
        MelkorFireWaveEntity wave = (MelkorFireWaveEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_WAVE.get()).create(boss.level());
        if (wave == null) {
            return;
        }
        float yaw = boss.getYRot() * ((float)Math.PI / 180);
        double x = boss.getX() - (double)Mth.sin((float)yaw) * forward;
        double z = boss.getZ() + (double)Mth.cos((float)yaw) * forward;
        wave.moveTo(x, boss.getY(), z, boss.getYRot(), 0.0f);
        wave.yRotO = boss.getYRot();
        boss.level().addFreshEntity((Entity)wave);
    }

    private static Vec3 flatForward(LivingEntity entity) {
        float yaw = entity.getYRot() * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
    }

    public static void faceTarget(MelkorEntity boss, @Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        float wanted = MelkorAttackEffects.wantedYaw(boss, target);
        float next = boss.getYRot() + Mth.wrapDegrees((float)(wanted - boss.getYRot())) * 0.5f;
        MelkorAttackEffects.applyYaw(boss, next);
    }

    public static void faceTargetInstantly(MelkorEntity boss, @Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        MelkorAttackEffects.applyYaw(boss, MelkorAttackEffects.wantedYaw(boss, target));
    }

    private static float wantedYaw(MelkorEntity boss, LivingEntity target) {
        double dx = target.getX() - boss.getX();
        double dz = target.getZ() - boss.getZ();
        return (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
    }

    private static void applyYaw(MelkorEntity boss, float yaw) {
        boss.setYRot(yaw);
        boss.setYHeadRot(yaw);
        boss.setYBodyRot(yaw);
        boss.setXRot(0.0f);
        boss.yRotO = yaw;
        boss.yBodyRotO = yaw;
        boss.yHeadRotO = yaw;
    }
}

