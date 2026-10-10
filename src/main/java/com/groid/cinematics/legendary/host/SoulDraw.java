package com.groid.cinematics.legendary.host;

import com.groid.cinematics.lore.helvar.army.Aggro;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * The Charred knights' own attack: the <b>draw</b>. A danger zone closes round the knight and it throws its arms up (our pose, on the mod's
 * own model); then, for {@link #DRAW} ticks, the soul of everyone in it who it can see is drawn out in a stream of souls into the knight:
 * damage that no armour turns, healing the knight. The Revenant also <b>drags</b> them in. It is held where it stands, and cannot be
 * stopped by being outrun, only by leaving the zone, breaking sight, or hitting it hard enough ({@link #BREAK}) to make it reel.
 */
final class SoulDraw {
    static final int WIND = 28, DRAW = 76, REEL = 50;
    static final float BREAK = 0.13F;
    private final Mob m;
    private final boolean drag;
    private final float radius;
    private final Consumer<Boolean> pose;
    private final BooleanSupplier idle;
    private int phase;                                    // 0 ready, 1 winding, 2 drawing, 3 reeling
    private long started, next = 160;
    private float taken;
    private final Map<UUID, SoulFx> streams = new HashMap<>();

    SoulDraw(Mob m, boolean drag, float radius, Consumer<Boolean> pose, BooleanSupplier idle) {
        this.m = m;
        this.drag = drag;
        this.radius = radius;
        this.pose = pose;
        this.idle = idle;
    }

    void hit(float amount) {
        if (phase == 1 || phase == 2) taken += amount;
    }

    void tick() {
        if (!(m.level() instanceof ServerLevel level) || !m.isAlive()) {
            if (phase != 0) finish(false);
            return;
        }
        long t = m.tickCount, age = t - started;
        switch (phase) {
            case 0 -> {
                LivingEntity target = m.getTarget();
                if (target == null || t < next || !idle.getAsBoolean() || !target.isAlive()) return;
                double d = m.distanceTo(target);
                if (d < 2.5 || d > radius + 3 || !m.hasLineOfSight(target)) return;
                phase = 1;
                started = t;
                taken = 0;
                m.getNavigation().stop();
                m.setNoAi(true);
                pose.accept(true);
                SoulFx.decal(level, m.position(), radius, WIND);
                level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2F, 0.55F);
            }
            case 1 -> {
                if (broken(level)) return;
                if (age >= WIND) {
                    phase = 2;
                    started = t;
                    level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.5F, 0.4F);
                    level.playSound(null, m.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1.5F, 0.5F);
                }
            }
            case 2 -> {
                if (broken(level)) return;
                if (age % 10 == 5) drain(level);
                for (var it = streams.entrySet().iterator(); it.hasNext(); ) {
                    var en = it.next();
                    if (!en.getValue().isAlive()) it.remove();
                }
                if (age >= DRAW) finish(true);
            }
            case 3 -> {
                if (age >= REEL) {
                    phase = 0;
                    m.setNoAi(false);
                    next = t + 20 * 6;
                }
            }
            default -> {}
        }
    }

    private boolean broken(ServerLevel level) {
        if (taken < m.getMaxHealth() * BREAK) return false;
        level.playSound(null, m.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.6F, 0.5F);
        for (SoulFx s : streams.values()) if (s.isAlive()) s.discard();
        streams.clear();
        pose.accept(false);
        phase = 3;
        started = m.tickCount;
        return true;
    }

    private void drain(ServerLevel level) {
        Vec3 c = m.position();
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(radius, 3, radius), v -> v.isAlive() && v != m
                && !Aggro.hosts(v) && (v instanceof AbstractVillager || v instanceof Player p && !p.isCreative() && !p.isSpectator())
                && v.distanceTo(m) <= radius && m.hasLineOfSight(v))) {
            float take = com.groid.cinematics.lore.helvar.army.SoulBlows.drink(m, v, com.groid.cinematics.CineConfig.HOST_DRAIN.get().floatValue(), true);
            if (take > 0) m.heal(take * 2F);
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 1, true, false));
            if (drag) {
                Vec3 in = c.subtract(v.position()).multiply(1, 0, 1);
                if (in.length() > 2.2) {
                    in = in.normalize().scale(0.55);
                    v.push(in.x, 0.1, in.z);
                    v.hurtMarked = true;
                }
            }
            SoulFx s = streams.get(v.getUUID());
            if (s == null || !s.isAlive()) streams.put(v.getUUID(), SoulFx.stream(level, v, m, DRAW + WIND - (int) (m.tickCount - started) + 6));
            level.playSound(null, v.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.6F + level.random.nextFloat() * 0.3F);
        }
    }

    private void finish(boolean done) {
        for (SoulFx s : streams.values()) if (s.isAlive()) s.discard();
        streams.clear();
        pose.accept(false);
        m.setNoAi(false);
        phase = 0;
        next = m.tickCount + 20 * (done ? 14 : 6) + m.getRandom().nextInt(80);
    }
}
