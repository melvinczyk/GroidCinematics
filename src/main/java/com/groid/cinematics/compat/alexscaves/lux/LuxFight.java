package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Luxtructosaurus' fight, made harder. It makes <b>one move at a time</b>, a breath between, and every move is drawn on the ground first.
 * Damage is magic (ignores armor, and fire resistance does not null it).
 * <ul>
 * <li><b>Primordial magma</b> burns whoever stands on it while it glows, whatever they wear.</li>
 * <li><b>Ash Rain</b>: tephra comes down on and round each of you.</li>
 * <li><b>Fissure Ring</b>: the ground splits in a ring that rolls out from it; jump it.</li>
 * <li><b>Magma Surge</b>: the floor under each of you turns to primordial magma for a while.</li>
 * <li><b>Ember Brand</b>: one of you is branded and detonates in four seconds; spread out.</li>
 * <li><b>Enrage</b>: at half health it is faster, hits harder, and rests half as long; its moves strike more places.</li>
 * </ul>
 */
public final class LuxFight {
    private static final int EVERY = 10;
    private static final float DAMAGE = 3F;
    private static final UUID RAGE_SPEED = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a01");
    private static final UUID RAGE_HIT = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a02");
    private static final double RANGE = 48;
    private static final int WARN = 30;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next;
        int last = -1;
    }

    private static final Map<LuxtructosaurusEntity, State> STATES = new WeakHashMap<>();
    /** Floor Magma Surge turned: where, what it was, when it goes back. */
    private static final Map<BlockPos, Object[]> SURGED = new HashMap<>();

    private LuxFight() {}

    // ------------------------------------------------------------------ primordial magma

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || p.tickCount % EVERY != 0) return;
        if (p.isCreative() || p.isSpectator() || !p.isAlive()) return;
        if (!onGlowingMagma(p)) return;
        p.hurt(p.level().damageSources().magic(), DAMAGE);
        p.setSecondsOnFire(4);
    }

    private static boolean onGlowingMagma(ServerPlayer p) {
        BlockPos feet = p.blockPosition();
        return glowing(p, feet) || glowing(p, feet.below());
    }

    private static boolean glowing(ServerPlayer p, BlockPos pos) {
        BlockState s = p.level().getBlockState(pos);
        return s.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get()) || s.is(ACBlockRegistry.PRIMAL_MAGMA.get()) && s.getValue(PrimalMagmaBlock.ACTIVE);
    }

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        restore(level, now, false);
        for (LuxtructosaurusEntity m : LuxDirector.tracked()) {
            if (m.level() != level) continue;
            State s = STATES.computeIfAbsent(m, k -> new State());
            for (int i = 0; i < s.tasks.size(); ) {
                Task t = s.tasks.get(i);
                if (now >= t.at) {
                    s.tasks.remove(i);
                    if (m.isAlive()) t.run.run();
                } else i++;
            }
            if (!m.isAlive()) {
                restore(level, now, true);
                STATES.remove(m);
                continue;
            }
            rage(m);
            var a = m.getAnimation();
            if (LuxDirector.busy(m) || a == LuxtructosaurusEntity.ANIMATION_SUMMON || a == LuxtructosaurusEntity.ANIMATION_ROAR
                    || a == LuxtructosaurusEntity.ANIMATION_EPIC_DEATH) continue;
            if (now < s.next || a != IAnimatedEntity.NO_ANIMATION || !m.onGround()) continue;
            List<ServerPlayer> ps = players(level, m);
            if (ps.isEmpty()) continue;
            boolean mad = enraged(m);
            int move;
            do move = level.random.nextInt(4); while (move == s.last);
            s.last = move;
            int rest = (mad ? 60 : 110) + level.random.nextInt(40);
            switch (move) {
                case 0 -> ashRain(level, m, s, ps, now, mad);
                case 1 -> fissureRing(level, m, s, now, mad);
                case 2 -> magmaSurge(level, m, s, ps, now, mad);
                default -> emberBrand(level, m, s, ps, now, mad);
            }
            s.next = now + (move == 0 ? 75 : move == 3 ? 85 : 55) + rest;
        }
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) {
        for (ServerLevel l : event.getServer().getAllLevels()) restore(l, Long.MAX_VALUE, true);
    }

    private static List<ServerPlayer> players(ServerLevel level, LuxtructosaurusEntity m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    private static void hurt(ServerLevel level, LuxtructosaurusEntity m, LivingEntity v, float amount) {
        v.hurt(level.damageSources().indirectMagic(m, m), amount);
    }

    // ------------------------------------------------------------------ enrage

    private static boolean enraged(LuxtructosaurusEntity m) {
        return m.getHealth() <= m.getMaxHealth() * 0.5F;
    }

    /** Below half health: quicker and harder-hitting (re-applied if lost on reload). */
    private static void rage(LuxtructosaurusEntity m) {
        var speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        var hit = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (!enraged(m)) return;
        if (speed != null && speed.getModifier(RAGE_SPEED) == null) {
            speed.addTransientModifier(new AttributeModifier(RAGE_SPEED, "groid lux rage", 0.25, AttributeModifier.Operation.MULTIPLY_TOTAL));
            sound((ServerLevel) m.level(), m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 0.8F);
        }
        if (hit != null && hit.getModifier(RAGE_HIT) == null)
            hit.addTransientModifier(new AttributeModifier(RAGE_HIT, "groid lux rage", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    // ------------------------------------------------------------------ ash rain

    /** Marks the roar as one of ours, so {@link LuxDirector} does not take it for the Mountain Speaks. */
    static final String MOVE = "GroidLuxMove";

    private static void play(LuxtructosaurusEntity m, Animation a) {
        m.setAnimation(a);
        m.setAnimationTick(0);
    }

    private static void sound(ServerLevel level, BlockPos at, net.minecraftforge.registries.RegistryObject<net.minecraft.sounds.SoundEvent> e, float vol, float pitch) {
        level.playSound(null, at, e.get(), SoundSource.HOSTILE, vol, pitch);
    }

    /** It rears and roars, and the mod's own tephra is flung high from it, each arcing down on one of you. */
    private static void ashRain(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        at(s, now + 75, () -> m.getPersistentData().remove(MOVE));
        int volleys = mad ? 9 : 6;
        for (int i = 0; i < volleys; i++) {
            at(s, now + 14 + i * 5, () -> {
                List<ServerPlayer> alive = players(level, m);
                if (alive.isEmpty()) return;
                for (ServerPlayer p : alive) {
                    TephraEntity t = new TephraEntity(level, m);
                    t.setPos(m.getX() + (level.random.nextDouble() - 0.5) * 3, m.getY() + m.getBbHeight() * 0.8, m.getZ() + (level.random.nextDouble() - 0.5) * 3);
                    t.setMaxScale(1.2F + level.random.nextFloat() * 1.2F);
                    t.setArcingTowards(p.getUUID());
                    t.shoot((level.random.nextDouble() - 0.5) * 0.4, 1, (level.random.nextDouble() - 0.5) * 0.4, 2.2F + level.random.nextFloat() * 0.6F, 3F);
                    level.addFreshEntity(t);
                }
            });
        }
    }

    // ------------------------------------------------------------------ fissure ring

    /** It rears and brings its foot down (the mod's stomp, which splits the ground itself), and a shockwave rolls out of the slam. */
    private static void fissureRing(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1F);
        double max = mad ? 28 : 22;
        long go = now + 30;
        java.util.Set<UUID> hit = new java.util.HashSet<>();
        for (int r = 3; r <= max; r++) {
            final double rad = r;
            at(s, go + (r - 3) * 2L / 3, () -> {
                Vec3 c = m.position();
                if (rad == 3) sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_STOMP, 4F, 1F);
                ring(level, c, rad, ACParticleRegistry.TEPHRA_SMALL.get());
                if (((int) rad) % 3 == 0) ring(level, c, rad, ACParticleRegistry.LUXTRUCTOSAURUS_ASH.get());
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c, c).inflate(rad + 2, 4, rad + 2),
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && !hit.contains(p.getUUID()))) {
                    double d = p.position().subtract(c).horizontalDistance();
                    // the wave runs along the ground: a foot clear of it, you are over it
                    if (Math.abs(d - rad) <= 1.6 && p.getY() - c.y < 0.9) {
                        hit.add(p.getUUID());
                        hurt(level, m, p, mad ? 14F : 10F);
                        p.setSecondsOnFire(4);
                        Vec3 away = p.position().subtract(c).multiply(1, 0, 1).normalize().scale(0.7);
                        p.setDeltaMovement(p.getDeltaMovement().add(away.x, 0.6, away.z));
                        p.hurtMarked = true;
                    }
                }
            });
        }
    }

    // ------------------------------------------------------------------ magma surge

    private static void magmaSurge(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 0.8F);
        for (ServerPlayer p : ps) {
            BlockPos at = p.blockPosition().below();
            Vec3 c = Vec3.atBottomCenterOf(at).add(0, 1, 0);
            int rad = mad ? 4 : 3;
            for (long t = now; t < now + WARN + 10; t += 4) at(s, t, () -> { ring(level, c, rad, ACParticleRegistry.TEPHRA_SMALL.get()); ring(level, c, rad, ACParticleRegistry.BLACK_VENT_SMOKE.get()); });
            at(s, now + WARN + 10, () -> {
                sound(level, at, ACSoundRegistry.TEPHRA_HIT, 2F, 0.6F);
                for (BlockPos q : BlockPos.betweenClosed(at.offset(-rad, -1, -rad), at.offset(rad, 1, rad))) {
                    if (Math.sqrt(q.distSqr(at)) > rad + 0.5) continue;
                    BlockState st = level.getBlockState(q);
                    BlockPos up = q.above();
                    if (!st.isSolidRender(level, q) || st.getDestroySpeed(level, q) < 0 || level.getBlockEntity(q) != null
                            || !level.getBlockState(up).isAir() || st.is(ACBlockRegistry.PRIMAL_MAGMA.get())) continue;
                    BlockPos key = q.immutable();
                    SURGED.put(key, new Object[]{st, level.getGameTime() + 160, level});
                    level.setBlock(key, ACBlockRegistry.PRIMAL_MAGMA.get().defaultBlockState().setValue(PrimalMagmaBlock.ACTIVE, true), 3);
                }
            });
        }
    }

    private static void restore(ServerLevel level, long now, boolean all) {
        if (SURGED.isEmpty()) return;
        for (var it = SURGED.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            Object[] v = e.getValue();
            if (v[2] != level) continue;
            if (all || now >= (long) v[1]) {
                if (level.getBlockState(e.getKey()).is(ACBlockRegistry.PRIMAL_MAGMA.get())) level.setBlock(e.getKey(), (BlockState) v[0], 3);
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------ ember brand

    private static void emberBrand(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        List<ServerPlayer> pool = new ArrayList<>(ps);
        int n = Math.min(mad ? 2 : 1, pool.size());
        play(m, LuxtructosaurusEntity.ANIMATION_SPEW_FLAMES);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_BREATH, 3F, 1F);
        for (int i = 0; i < n; i++) {
            ServerPlayer p = pool.remove(level.random.nextInt(pool.size()));
            p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            for (long t = now; t < now + 80; t += 4) {
                long tt = t;
                at(s, t, () -> {
                    if (!p.isAlive()) return;
                    level.sendParticles(ACParticleRegistry.TEPHRA_FLAME.get(), p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.6, 0.3, 0.02);
                    ring(level, p.position(), 5 - 4.0 * (tt - now) / 80.0, ACParticleRegistry.TEPHRA_SMALL.get());
                    if ((tt - now) % 20 == 0) sound(level, p.blockPosition(), ACSoundRegistry.TEPHRA_WHISTLE, 1.5F, 0.6F + (tt - now) / 80F);
                });
            }
            at(s, now + 80, () -> {
                if (!p.isAlive()) return;
                Vec3 c = p.position();
                level.sendParticles(ACParticleRegistry.MUSHROOM_CLOUD_EXPLOSION.get(), c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                level.sendParticles(ACParticleRegistry.TEPHRA.get(), c.x, c.y + 1, c.z, 30, 2, 1, 2, 0.3);
                sound(level, p.blockPosition(), ACSoundRegistry.TEPHRA_HIT, 3F, 0.6F);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(5, 3, 5),
                        v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && v.position().subtract(c).horizontalDistance() <= 5)) {
                    hurt(level, m, v, v == p ? 8F : 14F);        // the bearer takes less; the ones stood beside them take the blast
                    v.setSecondsOnFire(6);
                }
            });
        }
    }

    private static void ring(ServerLevel level, Vec3 c, double r, net.minecraft.core.particles.ParticleOptions type) {
        int pts = (int) Math.max(12, r * 6);
        for (int i = 0; i < pts; i++) {
            double a = Math.PI * 2 * i / pts;
            level.sendParticles(type, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.0);
        }
    }
}
