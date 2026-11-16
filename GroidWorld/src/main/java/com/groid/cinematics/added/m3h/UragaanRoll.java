package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastAnim;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastEngageGoal;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.m3h.entity.UragaanEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.269: Uragaan rolls everywhere (owner, 2026-11-15: "it should prefer to roll everywhere, similar to how Rathalos prefers to fly ... an
 * unstoppable force that moves the player too and stops at nothing"). Its way of closing distance, server side, from {@link UragaanEntity#baseTick}:
 * <ol>
 * <li>CURL (1.5 s, {@code roll_start}: the mod's own curl): it stops and tucks into a ball.</li>
 * <li>ROLL ({@code roll_loop}, the client's own loop while {@link UragaanEntity#DATA_groidroll}): {@link #SPEED} straight on, steering toward its prey at
 * {@link #TURN} a tick (so it overshoots and curves back), climbing {@link #STEP} blocks, deaf to knockback (it sets its own motion each tick).
 * Whatever it rolls over takes a slam and is carried: thrown along the roll and up. Ends after {@link #MAX_ROLL}, when it lost its prey and has rolled
 * a while, or when a wall holds it.</li>
 * <li>UNCURL (1 s, {@code roll_end}), then a short {@link #COOL} before the next roll; its moves (BeastKit) and the mod's attacks have it in between.</li>
 * </ol>
 * Slowness 10 is kept on it while it rolls: every M3H procedure and the kit read that as "a move is playing" (BeastEngageGoal.busy) and wait.
 */
public final class UragaanRoll {
    private UragaanRoll() {}

    static final double SPEED = 0.65;        // blocks a tick: 13 b/s
    static final float TURN = 6F;            // degrees a tick
    static final float STEP = 2.1F;          // it rolls up 2-block steps
    static final int CURL = 30, UNCURL = 20, MAX_ROLL = 180, COOL = 40, START_AT = 6;   // ticks; START_AT: blocks to its prey

    private enum Phase { NONE, CURL, ROLL, UNCURL }

    private static final class S {
        Phase p = Phase.NONE;
        int t, cool = 20, stuck;
        float yaw;
        float step = -1;
        final Map<Integer, Integer> hit = new HashMap<>();
    }

    private static final Map<UragaanEntity, S> ST = new WeakHashMap<>();

    public static boolean rolling(UragaanEntity e) {
        S s = ST.get(e);
        return s != null && s.p != Phase.NONE;
    }

    public static void tick(UragaanEntity e) {
        if (e.level().isClientSide()) return;
        S s = ST.computeIfAbsent(e, k -> new S());
        if (!e.isAlive()) {
            end(e, s);
            return;
        }
        LivingEntity prey = e.getTarget() != null && e.getTarget().isAlive() ? e.getTarget() : null;
        switch (s.p) {
            case NONE -> {
                if (s.cool > 0) {
                    s.cool--;
                    return;
                }
                if (!wants(e, prey)) return;
                s.p = Phase.CURL;
                s.t = 0;
                s.yaw = prey != null ? yawTo(e, prey.position()) : e.getYRot();
                BeastKit.play(e, "roll_start");
                hold(e, CURL + 5);
            }
            case CURL -> {
                stop(e);
                if (prey != null) face(e, s, yawTo(e, prey.position()), 10F);
                if (++s.t >= CURL) {
                    s.p = Phase.ROLL;
                    s.t = 0;
                    s.hit.clear();
                    if (s.step < 0) s.step = e.maxUpStep();
                    e.setMaxUpStep(STEP);
                    e.getEntityData().set(UragaanEntity.DATA_groidroll, true);
                }
            }
            case ROLL -> {
                s.t++;
                hold(e, 5);
                if (prey != null) face(e, s, yawTo(e, prey.position()), TURN);
                Vec3 dir = Vec3.directionFromRotation(0, s.yaw);
                Vec3 v = e.getDeltaMovement();
                e.setDeltaMovement(dir.x * SPEED, v.y, dir.z * SPEED);
                e.getNavigation().stop();
                crush(e, s, dir);
                s.stuck = e.horizontalCollision ? s.stuck + 1 : 0;
                boolean lost = prey == null && s.t > 50;
                if (s.t >= MAX_ROLL || lost || s.stuck > 12) {
                    s.p = Phase.UNCURL;
                    s.t = 0;
                    e.getEntityData().set(UragaanEntity.DATA_groidroll, false);
                    e.setMaxUpStep(s.step);
                    BeastKit.play(e, "roll_end");
                    hold(e, UNCURL + 5);
                }
            }
            case UNCURL -> {
                stop(e);
                if (++s.t >= UNCURL) {
                    s.p = Phase.NONE;
                    s.cool = COOL + e.getRandom().nextInt(40);
                }
            }
        }
    }

    /** Its prey is away (or it wanders far): roll, unless a move or the mod's own roll is playing. */
    private static boolean wants(UragaanEntity e, LivingEntity prey) {
        if (!e.onGround() || e.isInWater() || BeastEngageGoal.busy(e) || BeastAnim.current(e) != null) return false;
        if (e.getEntityData().get(UragaanEntity.DATA_uragaanrolling)) return false;
        if (prey != null) return e.distanceTo(prey) > START_AT;
        return e.getNavigation().isInProgress() && e.getRandom().nextInt(60) == 0;   // calm: now and then it rolls off where it was going
    }

    /** Everything it rolls over: a slam (once every 10 ticks each), and carried along the roll and thrown up. */
    private static void crush(UragaanEntity e, S s, Vec3 dir) {
        DamageSource src = new DamageSource(e.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "m3h_uragaan_damage"))));
        for (LivingEntity v : e.level().getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(0.8, 0.2, 0.8), x -> x != e && x.isAlive())) {
            if (v instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator())) continue;
            int last = s.hit.getOrDefault(v.getId(), -100);
            v.setDeltaMovement(dir.x * 1.5, 0.55, dir.z * 1.5);   // carried: thrown ahead of the ball, every touch
            v.hurtMarked = true;
            if (e.tickCount - last >= 10) {
                s.hit.put(v.getId(), e.tickCount);
                BeastDamage.hurt(v, src, e, BeastDamage.Move.SLAM, e.getEntityData().get(UragaanEntity.DATA_uragstrength));
            }
        }
    }

    private static void face(UragaanEntity e, S s, float want, float max) {
        s.yaw += Mth.clamp(Mth.wrapDegrees(want - s.yaw), -max, max);
        e.setYRot(s.yaw);
        e.yBodyRot = s.yaw;
        e.yHeadRot = s.yaw;
    }

    private static float yawTo(UragaanEntity e, Vec3 p) {
        return (float) (Mth.atan2(p.z - e.getZ(), p.x - e.getX()) * Mth.RAD_TO_DEG) - 90F;
    }

    private static void stop(UragaanEntity e) {
        Vec3 v = e.getDeltaMovement();
        e.setDeltaMovement(v.x * 0.5, v.y, v.z * 0.5);
        e.getNavigation().stop();
    }

    /** Slowness 10: its legs' AI, the kit and every M3H procedure leave it alone (they read this as a move playing). */
    private static void hold(UragaanEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 10, false, false));
    }

    private static void end(UragaanEntity e, S s) {
        if (s.p == Phase.ROLL) e.getEntityData().set(UragaanEntity.DATA_groidroll, false);
        s.p = Phase.NONE;
    }
}
