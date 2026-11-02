package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.entity.ModEntities;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import com.groid.cinematics.added.soulslike.nightlord.entity.effect.EffectEntity;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import com.groid.cinematics.added.soulslike.nightlord.util.ServerScheduler;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slf4j.Logger;

public final class AttackEffects {
    private static final Logger LOG = LogUtils.getLogger();
    private static final double STRIKE_RADIUS = 4.0;
    private static final int STRIKE_WARNING_TICKS = 60;
    private static final int STRIKE_INTERVAL_TICKS = 40;
    private static final int IMPACT_LINGER_TICKS = 20;
    private static final double FIRE_WAVE_DISTANCE = 4.0;
    private static final int FIRE_WAVE_DAMAGE_FRAME = 6;
    private static final double FIRE_WAVE_RADIUS = 3.0;
    private static final double AW_JUMP_DAMAGE = 8.0;
    private static final double BEAM_START = 4.0;
    private static final double BEAM_LENGTH = 50.0;
    private static final double BEAM_RADIUS = 2.0;
    private static final double BEAM_DAMAGE = 4.0;
    private static final double GRAVITY_PER_TICK = 0.08;
    private static final double SOC_GAEL_DAMAGE = 9.0;
    private static final double LANDING_STANDOFF = 5.0;
    private static final double MAX_LEAP_SPEED_PER_TICK = 1.5;
    private static final double LEAP_GROUND_OVERSHOOT = 5.0;
    private static final double ORB_SPEED_PER_TICK = 0.19;
    private static final int ORB_LIFETIME_TICKS = 180;
    private static final int ORB_HOVER_TICKS = 20;
    private static final double ORB_SPREAD = 1.5;
    private static final double ORB_HIT_RADIUS = 1.6;
    public static final double NON_PLAYER_DAMAGE_FACTOR = 3.0;

    public static void teleportNearTarget(NightLordEntity boss, LivingEntity target, double distance, double heightOffset) {
        Vec3 toBoss = boss.position().subtract(target.position());
        double flat = Math.sqrt(toBoss.x * toBoss.x + toBoss.z * toBoss.z);
        Vec3 axis = flat < 0.01 ? AttackEffects.flatForward(target) : new Vec3(toBoss.x / flat, 0.0, toBoss.z / flat);
        Vec3 front = target.position().add(axis.scale(distance)).add(0.0, heightOffset, 0.0);
        AttackEffects.teleportFacingTarget(boss, target, front);
    }

    public static void teleportInFrontOfTarget(NightLordEntity boss, LivingEntity target, double distance) {
        Vec3 toBoss = boss.position().subtract(target.position());
        double flat = Math.sqrt(toBoss.x * toBoss.x + toBoss.z * toBoss.z);
        Vec3 axis = flat < 0.01 ? AttackEffects.flatForward(target) : new Vec3(toBoss.x / flat, 0.0, toBoss.z / flat);
        Vec3 to = target.position().add(axis.scale(distance));
        AttackEffects.teleportFacingTarget(boss, target, to);
    }

    public static void spawnLightningRain(NightLordEntity boss, int strikes, double spread, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            AttackEffects.playAt(sl, boss.getX(), boss.getY() + 50.0, boss.getZ(), "slb.soc.lightning_jump.5", 10.0f, 1.0f);
            for (int i = 0; i < strikes; ++i) {
                boss.schedule(i * 40, b -> {
                    RandomSource rng = b.getRandom();
                    double angle = rng.nextDouble() * Math.PI * 2.0;
                    double dist = 4.0 + rng.nextDouble() * spread;
                    double x = b.getX() + Math.cos(angle) * dist;
                    double z = b.getZ() + Math.sin(angle) * dist;
                    double y = AttackEffects.groundHeight(sl, x, b.getY(), z);
                    AttackEffects.telegraphedStrike(sl, b, x, y, z, damage, 4.0);
                });
            }
        }
    }

    private static int sizeStage(double radius) {
        if (radius > 12.0) {
            return 2;
        }
        return radius > 5.0 ? 1 : 0;
    }

    private static EffectEntity spawnShockwave(ServerLevel sl, double x, double y, double z, double radius, int lifeTicks) {
        EffectEntity e = new EffectEntity((EntityType<? extends EffectEntity>)((EntityType)ModEntities.VISUAL_EFFECT.get()), (Level)sl);
        e.moveTo(x, y + 0.05, z, 0.0f, 0.0f);
        e.configure(0, AttackEffects.sizeStage(radius), lifeTicks);
        sl.addFreshEntity((Entity)e);
        return e;
    }

    private static void detonateStrike(ServerLevel sl, NightLordEntity boss, double x, double y, double z, double damage, EffectEntity shockwave, double radius) {
        if (shockwave != null && shockwave.isAlive()) {
            shockwave.markImpact();
            shockwave.setLifeTicks(20);
        } else {
            EffectEntity fresh = AttackEffects.spawnShockwave(sl, x, y, z, radius, 20);
            fresh.markImpact();
        }
        EffectEntity bolt = new EffectEntity((EntityType<? extends EffectEntity>)((EntityType)ModEntities.VISUAL_EFFECT.get()), (Level)sl);
        bolt.moveTo(x, y, z, 0.0f, 0.0f);
        bolt.configure(1, AttackEffects.sizeStage(radius), 20);
        sl.addFreshEntity((Entity)bolt);
        sl.sendParticles((ParticleOptions)ParticleTypes.END_ROD, x, y + 0.2, z, 60, 0.0, 0.0, 0.0, 0.7);
        AttackEffects.playAt(sl, x, y, z, "slb.soc.lightning_strike", 2.0f, 1.0f);
        double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
        DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
        for (LivingEntity player : AttackEffects.victims(sl, boss, new AABB(x - radius, y - 2.0, z - radius, x + radius, y + 4.0, z + radius))) {
            AttackEffects.hurtVictim(player, src, scaled);
        }
    }

    private static void telegraphedStrike(ServerLevel sl, NightLordEntity boss, double x, double y, double z, double damage, double radius) {
        EffectEntity wave = AttackEffects.spawnShockwave(sl, x, y, z, radius, 80);
        boss.schedule(60, b -> AttackEffects.detonateStrike(sl, b, x, y, z, damage, wave, radius));
    }

    public static void spawnLandingShock(NightLordEntity boss, double radius, double damage) {
        AttackEffects.spawnLandingShock(boss, radius, damage, true);
    }

    public static void spawnLandingShock(NightLordEntity boss, double radius, double damage, boolean withBolt) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double x = boss.getX();
            double y = boss.getY() + 0.3;
            double z = boss.getZ();
            EffectEntity wave = AttackEffects.spawnShockwave(sl, x, boss.getY(), z, radius, 20);
            wave.markImpact();
            if (withBolt) {
                EffectEntity bolt = new EffectEntity((EntityType<? extends EffectEntity>)((EntityType)ModEntities.VISUAL_EFFECT.get()), (Level)sl);
                bolt.moveTo(x, boss.getY(), z, 0.0f, 0.0f);
                bolt.configure(1, AttackEffects.sizeStage(radius), 20);
                sl.addFreshEntity((Entity)bolt);
            }
            sl.sendParticles((ParticleOptions)ParticleTypes.END_ROD, x, y + 0.2, z, 120, 0.0, 0.0, 0.0, 0.9);
            AttackEffects.playAt(sl, x, y, z, "slb.soc.lightning_strike", 2.5f, 1.2f);
            double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
            AttackEffects.victims(sl, boss, boss.getBoundingBox().inflate(radius)).forEach(p -> AttackEffects.hurtVictim(p, src, scaled));
        }
    }

    public static void spawnInstantLightningAtTarget(NightLordEntity boss, LivingEntity target, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double x = target.getX();
            double z = target.getZ();
            double y = AttackEffects.groundHeight(sl, x, target.getY(), z);
            AttackEffects.detonateStrike(sl, boss, x, y, z, damage, null, 4.0);
        }
    }

    public static void spawnDelayedLightningAhead(NightLordEntity boss, double distance, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            float rad = boss.yBodyRot * ((float)Math.PI / 180);
            double x = boss.getX() - (double)Mth.sin((float)rad) * distance;
            double z = boss.getZ() + (double)Mth.cos((float)rad) * distance;
            double y = AttackEffects.groundHeight(sl, x, boss.getY(), z);
            AttackEffects.telegraphedStrike(sl, boss, x, y, z, damage, 4.0);
        }
    }

    public static void spawnDelayedLightningAtTarget(NightLordEntity boss, LivingEntity target, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double x = target.getX();
            double z = target.getZ();
            double y = AttackEffects.groundHeight(sl, x, target.getY(), z);
            AttackEffects.telegraphedStrike(sl, boss, x, y, z, damage, 4.0);
        }
    }

    public static void socGaelImpact(NightLordEntity boss) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double scaled = 9.0 * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
            for (LivingEntity player : AttackEffects.victims(sl, boss, boss.getBoundingBox().inflate(5.0))) {
                if ((double)player.distanceTo((Entity)boss) > 5.0) continue;
                AttackEffects.hurtVictim(player, src, scaled);
            }
            if (boss.getPhase() == 2) {
                AttackEffects.spawnLandingShock(boss, 4.0, 9.0, false);
            } else {
                AttackEffects.socGaelParticles(sl, boss);
            }
        }
    }

    public static void socGaelParticles(ServerLevel sl, NightLordEntity boss) {
        sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY() + 0.2, boss.getZ(), 90, 2.0, 0.0, 2.0, 0.75);
    }

    public static void awLightningJumpImpact(NightLordEntity boss) {
        AttackEffects.awLightningJumpImpact(boss, true);
    }

    public static void awLightningJumpImpact(NightLordEntity boss, boolean withSoulFire) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            float rad = boss.yBodyRot * ((float)Math.PI / 180);
            Vec3 dir = new Vec3((double)(-Mth.sin((float)rad)), 0.0, (double)Mth.cos((float)rad));
            double scaled = 8.0 * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
            HashSet<LivingEntity> hit = new HashSet<LivingEntity>();
            for (int step = 1; step <= 4; ++step) {
                Vec3 at = boss.position().add(dir.scale((double)step));
                hit.addAll(AttackEffects.victims(sl, boss, new AABB(at.x - 1.5, at.y - 1.5, at.z - 1.5, at.x + 1.5, at.y + 1.5, at.z + 1.5)).stream().filter(p -> p.position().distanceTo(at) <= 1.5).toList());
            }
            for (LivingEntity player : hit) {
                AttackEffects.hurtVictim(player, src, scaled);
            }
            Vec3 fx = boss.position().add(dir.scale(3.0));
            sl.sendParticles((ParticleOptions)new DustColorTransitionOptions(new Vector3f(0.0f, 0.0f, 1.0f), new Vector3f(1.0f, 0.0f, 1.0f), 1.0f), fx.x, fx.y, fx.z, 20, 0.5, 0.0, 0.5, 0.1);
            if (withSoulFire) {
                sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, fx.x, fx.y, fx.z, 40, 0.5, 0.0, 0.5, 0.75);
            }
        }
    }

    public static void awGaelImpact(NightLordEntity boss) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double scaled = 8.0 * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
            for (LivingEntity player : AttackEffects.victims(sl, boss, boss.getBoundingBox().inflate(5.0))) {
                AttackEffects.hurtVictim(player, src, scaled);
            }
            float yaw = boss.yBodyRot * ((float)Math.PI / 180);
            Vec3 fx = boss.position().add(new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw)));
            sl.sendParticles((ParticleOptions)new DustColorTransitionOptions(new Vector3f(0.0f, 0.0f, 1.0f), new Vector3f(1.0f, 0.0f, 1.0f), 1.0f), fx.x, fx.y, fx.z, 10, 1.5, 0.0, 1.5, 0.1);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, fx.x, fx.y, fx.z, 25, 0.5, 0.0, 0.5, 0.75);
        }
    }

    public static void spawnFireWave(NightLordEntity boss, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            float yaw = boss.yBodyRot;
            float rad = yaw * ((float)Math.PI / 180);
            double x = boss.getX() - (double)Mth.sin((float)rad) * 4.0;
            double z = boss.getZ() + (double)Mth.cos((float)rad) * 4.0;
            double y = AttackEffects.groundHeight(sl, x, boss.getY(), z);
            EffectEntity wave = new EffectEntity((EntityType<? extends EffectEntity>)((EntityType)ModEntities.VISUAL_EFFECT.get()), (Level)sl);
            wave.moveTo(x, y + 0.05, z, yaw, 0.0f);
            wave.yRotO = yaw;
            wave.configure(2, 0, EffectEntity.framesOf(2));
            sl.addFreshEntity((Entity)wave);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 50, 3.0, 0.0, 5.0, 0.5);
            AttackEffects.playAt(sl, x, y, z, "slb.aw.fire", 2.0f, 1.0f);
            double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            boss.schedule(6, b -> {
                DamageSource src = b.damageSources().mobAttack((LivingEntity)b);
                for (LivingEntity player : AttackEffects.victims(sl, b, new AABB(x - 3.0, y - 2.0, z - 3.0, x + 3.0, y + 3.0, z + 3.0))) {
                    AttackEffects.hurtVictim(player, src, scaled);
                }
            });
        }
    }

    public static int chooseSpecialElement(NightLordEntity boss) {
        int element = boss.nextSpecialElement();
        boss.setTeleportVisual(switch (element) {
            case 1 -> TeleportVisual.LIGHT_ORB;
            case 2 -> TeleportVisual.FIRE_ORB;
            case 3 -> TeleportVisual.POISON_ORB;
            case 4 -> TeleportVisual.SLOWNESS_ORB;
            default -> TeleportVisual.WEAKNESS_ORB;
        });
        return element;
    }

    public static int currentSpecialElement(NightLordEntity boss) {
        return switch (boss.getTeleportVisual()) {
            case LIGHT_ORB -> 1;
            case FIRE_ORB -> 2;
            case POISON_ORB -> 3;
            case SLOWNESS_ORB -> 4;
            default -> 5;
        };
    }

    public static void tickKamehamehaBeam(NightLordEntity boss) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            Vec3 dir = boss.getLookAngle();
            Vec3 origin = boss.position().add(dir.scale(4.0));
            Vec3 end = origin.add(dir.scale(50.0));
            double scaled = 4.0 * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
            DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
            AABB box = new AABB(origin, end).inflate(2.0);
            for (LivingEntity player : AttackEffects.victims(sl, boss, box)) {
                Vec3 rel = player.position().add(0.0, (double)(player.getBbHeight() / 2.0f), 0.0).subtract(origin);
                double along = rel.dot(dir);
                if (along < 0.0 || along > 50.0 || rel.subtract(dir.scale(along)).length() > 2.0) continue;
                AttackEffects.hurtVictim(player, src, scaled);
            }
        }
    }

    public static void spawnElementWaves(NightLordEntity boss, int element, int lanes, double reach, double damage) {
        AttackEffects.runWaves(boss, lanes, reach, (sl, b, x, y, z, width) -> AttackEffects.elementWaveStep(sl, b, element, x, y, z, width, damage));
    }

    public static void spawnLightWaves(NightLordEntity boss, int lanes, double reach, double damage) {
        AttackEffects.runWaves(boss, lanes, reach, (sl, b, x, y, z, width) -> AttackEffects.lightWaveStep(sl, b, x, y, z, width, damage));
    }

    private static void runWaves(NightLordEntity boss, int lanes, double reach, WaveStep step) {
        Level level = boss.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel sl = (ServerLevel)level;
        for (WavePoint p : AttackEffects.waveLayout(sl, (LivingEntity)boss, lanes, reach)) {
            boss.schedule(p.delayTicks(), b -> step.run(sl, (NightLordEntity)(b), p.x(), p.y(), p.z(), p.width()));
        }
    }

    public static List<WavePoint> waveLayout(ServerLevel sl, LivingEntity source, int lanes, double reach) {
        float baseYaw = source.getYRot();
        double laneWidth = 1.6;
        int steps = (int)Math.ceil(reach / 1.5);
        ArrayList<WavePoint> out = new ArrayList<WavePoint>(lanes * steps);
        for (int lane = 0; lane < lanes; ++lane) {
            double spreadDeg = ((double)lane - (double)(lanes - 1) / 2.0) * (120.0 / (double)Math.max(1, lanes - 1));
            double yaw = Math.toRadians((double)baseYaw + spreadDeg);
            double dirX = -Math.sin(yaw);
            double dirZ = Math.cos(yaw);
            for (int i = 1; i <= steps; ++i) {
                double dist = (double)i * 1.5;
                double px = source.getX() + dirX * dist;
                double pz = source.getZ() + dirZ * dist;
                double py = AttackEffects.groundHeight(sl, px, source.getY(), pz);
                out.add(new WavePoint((int)Math.round((double)i * 0.6), px, py, pz, laneWidth));
            }
        }
        return out;
    }

    public static void spawnElementWavesFromPlayer(Player player, int element, int lanes, double reach, double damage) {
        Level level = player.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel sl = (ServerLevel)level;
        DamageSource src = player.damageSources().playerAttack(player);
        for (WavePoint p : AttackEffects.waveLayout(sl, (LivingEntity)player, lanes, reach)) {
            ServerScheduler.schedule(sl, p.delayTicks(), () -> {
                sl.sendParticles(AttackEffects.elementParticle(element), p.x(), p.y() + 0.4, p.z(), 34, p.width() / 2.0, 0.35, p.width() / 2.0, 0.03);
                AABB box = new AABB(p.x() - p.width(), p.y() - 1.5, p.z() - p.width(), p.x() + p.width(), p.y() + 3.0, p.z() + p.width());
                for (LivingEntity victim : sl.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (victim instanceof Player) continue;
                    victim.hurt(src, (float)damage);
                    AttackEffects.applyElement(victim, element);
                }
            });
        }
    }

    private static void lightWaveStep(ServerLevel sl, NightLordEntity boss, double x, double y, double z, double width, double damage) {
        sl.sendParticles((ParticleOptions)new DustColorTransitionOptions(new Vector3f(0.0f, 0.0f, 1.0f), new Vector3f(1.0f, 0.0f, 1.0f), 1.0f), x, y + 0.4, z, 34, width / 2.0, 0.35, width / 2.0, 0.03);
        sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.4, z, 12, width / 2.0, 0.2, width / 2.0, 0.02);
        double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
        DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
        for (LivingEntity player : AttackEffects.victims(sl, boss, new AABB(x - width, y - 1.5, z - width, x + width, y + 3.0, z + width))) {
            AttackEffects.hurtVictim(player, src, scaled);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
    }

    private static ParticleOptions elementParticle(int element) {
        return switch (element) {
            case 1 -> ParticleTypes.TOTEM_OF_UNDYING;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> AttackEffects.dust(0.0f, 1.0f, 0.0f);
            case 4 -> AttackEffects.dust(0.3529412f, 0.42352942f, 0.5058824f);
            default -> AttackEffects.dust(0.47843137f, 0.47843137f, 0.47843137f);
        };
    }

    private static void elementWaveStep(ServerLevel sl, NightLordEntity boss, int element, double x, double y, double z, double width, double damage) {
        sl.sendParticles(AttackEffects.elementParticle(element), x, y + 0.4, z, 34, width / 2.0, 0.35, width / 2.0, 0.03);
        double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
        DamageSource src = boss.damageSources().mobAttack((LivingEntity)boss);
        for (LivingEntity player : AttackEffects.victims(sl, boss, new AABB(x - width, y - 1.5, z - width, x + width, y + 3.0, z + width))) {
            AttackEffects.hurtVictim(player, src, scaled);
            AttackEffects.applyElement(player, element);
        }
    }

    private static ParticleOptions dust(float r, float g, float b) {
        return new DustParticleOptions(new Vector3f(r, g, b), 2.0f);
    }

    private static void applyElement(LivingEntity target, int element) {
        switch (element) {
            case 1: {
                break;
            }
            case 2: {
                target.setSecondsOnFire(6);
                break;
            }
            case 3: {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2, false, true));
                break;
            }
            case 4: {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1, false, true));
                break;
            }
            default: {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 2, false, true));
            }
        }
    }

    public static void turnAround(NightLordEntity boss) {
        float flipped = Mth.wrapDegrees((float)(boss.getYRot() + 180.0f));
        boss.setYRot(flipped);
        boss.yBodyRot = flipped;
        boss.yHeadRot = flipped;
        boss.setYHeadRot(flipped);
        boss.yRotO = flipped;
        boss.yBodyRotO = flipped;
        boss.yHeadRotO = flipped;
    }

    private static double groundHeight(ServerLevel level, double x, double startY, double z) {
        BlockPos probe = BlockPos.containing((double)x, (double)(startY + 2.0), (double)z);
        for (int i = 0; i < 8 && level.getBlockState(probe).isAir(); ++i) {
            probe = probe.below();
        }
        return (double)probe.getY() + 1.0;
    }

    public static void leapTowardTarget(NightLordEntity boss, LivingEntity target, int flightTicks, double peakBoost) {
        AttackEffects.leapTowardTarget(boss, target, flightTicks, peakBoost, 1.0);
    }

    public static void leapTowardTarget(NightLordEntity boss, LivingEntity target, int flightTicks, double peakBoost, double gravityMultiplier) {
        AttackEffects.leapTowardTarget(boss, target, flightTicks, peakBoost, gravityMultiplier, 5.0);
    }

    public static void leapTowardTargetExact(NightLordEntity boss, LivingEntity target, int flightTicks, double peakBoost) {
        AttackEffects.leapTowardTarget(boss, target, flightTicks, peakBoost, 1.0, 5.0, 0.0);
    }

    public static void leapTowardTarget(NightLordEntity boss, LivingEntity target, int flightTicks, double peakBoost, double gravityMultiplier, double standoff) {
        AttackEffects.leapTowardTarget(boss, target, flightTicks, peakBoost, gravityMultiplier, standoff, 5.0);
    }

    public static void leapTowardTarget(NightLordEntity boss, LivingEntity target, int flightTicks, double peakBoost, double gravityMultiplier, double standoff, double groundOvershoot) {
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
        delta = new Vec3(delta.x, delta.y - groundOvershoot, delta.z);
        boss.startScriptedLeap(delta, AttackEffects.arcHeight(ticks, gravityMultiplier, peakBoost), ticks);
    }

    private static double arcHeight(int flightTicks, double gravityMultiplier, double peakBoost) {
        double g = 0.08 * gravityMultiplier;
        return g * (double)flightTicks * (double)flightTicks / 8.0 * peakBoost;
    }

    public static void lungeTowardTarget(NightLordEntity boss, LivingEntity target, double standoff, double speed) {
        AttackEffects.lungeTowardTarget(boss, target, standoff, speed, 0.0);
    }

    public static void lungeTowardTarget(NightLordEntity boss, LivingEntity target, double standoff, double speed, double downward) {
        Vec3 delta = target.position().subtract(boss.position());
        double flat = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (!(flat <= standoff)) {
            double vy = downward > 0.0 ? -downward : boss.getDeltaMovement().y;
            boss.setDeltaMovement(delta.x / flat * speed, vy, delta.z / flat * speed);
            boss.hasImpulse = true;
        }
    }

    public static void diveForward(NightLordEntity boss, double forward, double down, int ticks) {
        float yaw = boss.getYRot() * ((float)Math.PI / 180);
        double dx = (double)(-Mth.sin((float)yaw)) * forward;
        double dz = (double)Mth.cos((float)yaw) * forward;
        boss.startScriptedLeap(new Vec3(dx, -down, dz), 0.0, Math.max(1, ticks));
    }

    public static void leapStraightUp(NightLordEntity boss, int flightTicks, double peakBoost) {
        AttackEffects.leapStraightUp(boss, flightTicks, peakBoost, 1.0);
    }

    public static void leapStraightUp(NightLordEntity boss, int flightTicks, double peakBoost, double gravityMultiplier) {
        int ticks = Math.max(1, flightTicks);
        boss.startScriptedLeap(new Vec3(0.0, -5.0, 0.0), AttackEffects.arcHeight(ticks, gravityMultiplier, peakBoost), ticks);
    }

    public static void spawnMovesetSwitchBurst(NightLordEntity boss, Moveset next) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, boss.getX(), boss.getY(), boss.getZ(), 250, 0.0, 0.0, 0.0, 1.0);
        }
    }

    public static void spawnNightOrbs(NightLordEntity boss, LivingEntity target, double damage) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            int darkness = 180;
            for (LivingEntity player : AttackEffects.victims(sl, boss, boss.getBoundingBox().inflate(50.0))) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, darkness, 1, false, false));
            }
            int[][] offsets = new int[][]{{20, 3, 0}, {-20, 4, 0}, {0, 5, 20}, {0, 6, -20}, {14, 7, 14}, {-14, 3, 14}, {14, 4, -14}, {-14, 6, -14}, {10, 3, -5}, {-10, 5, 7}, {7, 6, 10}, {-6, 4, -12}};
            double bx = boss.getX();
            double by = boss.getY();
            double bz = boss.getZ();
            for (int[] o : offsets) {
                double jx = (boss.getRandom().nextDouble() - 0.5) * 6.0;
                double jz = (boss.getRandom().nextDouble() - 0.5) * 6.0;
                double jy = (boss.getRandom().nextDouble() - 0.5) * 2.0;
                double[] pos = new double[]{bx + (double)o[0] * 1.5 + jx, by + (double)o[1] + jy, bz + (double)o[2] * 1.5 + jz};
                boolean[] spent = new boolean[]{false};
                for (int t = 0; t <= 200; ++t) {
                    boolean hovering = t < 20;
                    boss.schedule(t, b -> {
                        Level patt47937$temp;
                        if (!spent[0] && (patt47937$temp = b.level()) instanceof ServerLevel) {
                            double dz;
                            double dy;
                            ServerLevel world = (ServerLevel)patt47937$temp;
                            if (hovering) {
                                world.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos[0], pos[1], pos[2], 10, 0.22, 0.22, 0.22, 0.004);
                                world.sendParticles((ParticleOptions)ParticleTypes.SOUL, pos[0], pos[1], pos[2], 4, 0.18, 0.18, 0.18, 0.002);
                                return;
                            }
                            double dx = target.getX() - pos[0];
                            double dist = Math.sqrt(dx * dx + (dy = target.getY() + 1.0 - pos[1]) * dy + (dz = target.getZ() - pos[2]) * dz);
                            if (dist <= 1.6) {
                                spent[0] = true;
                                world.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos[0], pos[1], pos[2], 40, 0.4, 0.4, 0.4, 0.18);
                                double scaled = damage * (Double)NightLordConfig.DAMAGE_MULTIPLIER.get();
                                AttackEffects.hurtVictim(target, b.damageSources().mobAttack((LivingEntity)b), scaled);
                                return;
                            }
                            if (dist > 0.001) {
                                pos[0] = pos[0] + dx / dist * 0.19;
                                pos[1] = pos[1] + dy / dist * 0.19;
                                pos[2] = pos[2] + dz / dist * 0.19;
                            }
                            world.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos[0], pos[1], pos[2], 8, 0.18, 0.18, 0.18, 0.005);
                            world.sendParticles((ParticleOptions)ParticleTypes.SOUL, pos[0], pos[1], pos[2], 3, 0.15, 0.15, 0.15, 0.002);
                            return;
                        }
                    });
                }
            }
        }
    }

    public static void spawnDeathBurst(NightLordEntity boss) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)lvl;
            double x = boss.getX();
            double y = boss.getY() + (double)(boss.getBbHeight() / 2.0f);
            double z = boss.getZ();
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 600, 0.0, 0.0, 0.0, 1.4);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, x, y, z, 300, 0.0, 0.0, 0.0, 0.9);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 250, 2.0, 2.0, 2.0, 0.25);
            sl.sendParticles((ParticleOptions)new DustColorTransitionOptions(new Vector3f(0.0f, 0.55f, 1.0f), new Vector3f(1.0f, 1.0f, 1.0f), 3.0f), x, y, z, 200, 1.5, 1.5, 1.5, 0.1);
            AttackEffects.playAt(sl, x, y, z, "slb.soc.death.4", 3.0f, 1.0f);
        }
    }

    private static void playAt(ServerLevel sl, double x, double y, double z, String soundId, float volume, float pitch) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            sl.playSound(null, x, y, z, sound, SoundSource.HOSTILE, volume, pitch);
        }
    }

    public static void playInTheSky(NightLordEntity boss, String soundId, float volume) {
        Level level = boss.level();
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            AttackEffects.playAt(sl, boss.getX(), boss.getY() + 50.0, boss.getZ(), soundId, volume, 1.0f);
        }
    }

    public static void teleportOntoRandomPlayer(NightLordEntity boss) {
        Level lvl = boss.level();
        if (lvl instanceof ServerLevel) {
            LivingEntity pick;
            ServerLevel sl = (ServerLevel)lvl;
            List candidates = sl.getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(50.0), p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
            LivingEntity livingEntity = pick = candidates.isEmpty() ? boss.getTarget() : (LivingEntity)candidates.get(boss.getRandom().nextInt(candidates.size()));
            if (pick == null) {
                return;
            }
            boss.teleportTo(pick.getX(), pick.getY(), pick.getZ());
            boss.setXRot(0.0f);
        }
    }

    public static void hurtVictim(LivingEntity victim, DamageSource source, double amount) {
        double scaled = victim instanceof Player ? amount : amount * 3.0;
        victim.hurt(source, (float)scaled);
    }

    public static List<LivingEntity> victims(ServerLevel level, NightLordEntity boss, AABB area) {
        return level.getEntitiesOfClass(LivingEntity.class, area, victim -> {
            Player p;
            if (victim == boss || victim instanceof NightLordEntity) {
                return false;
            }
            if (victim instanceof Player && ((p = (Player)victim).isSpectator() || p.isCreative())) {
                return false;
            }
            return victim.isAlive() && victim.isAttackable();
        });
    }

    private static Vec3 flatForward(LivingEntity target) {
        Vec3 forward = target.getLookAngle();
        return new Vec3(forward.x, 0.0, forward.z).normalize();
    }

    private static void teleportFacingTarget(NightLordEntity boss, LivingEntity target, Vec3 destination) {
        float yaw;
        boss.teleportTo(destination.x, destination.y, destination.z);
        boss.getLookControl().setLookAt((Entity)target);
        boss.lookAt(EntityAnchorArgument.Anchor.EYES, target.position());
        boss.yBodyRot = yaw = boss.getYRot();
        boss.yBodyRotO = yaw;
        boss.yHeadRot = yaw;
        boss.yHeadRotO = yaw;
        boss.yRotO = yaw;
    }

    private static boolean hasSolidGroundBelow(Level level, Vec3 pos) {
        BlockPos ground = BlockPos.containing((Position)pos).below();
        return !level.getBlockState(ground).isAir() && level.getBlockState(ground.above()).isAir();
    }

    private AttackEffects() {
    }

    private static interface WaveStep {
        public void run(ServerLevel var1, NightLordEntity var2, double var3, double var5, double var7, double var9);
    }

    public record WavePoint(int delayTicks, double x, double y, double z, double width) {
    }
}

