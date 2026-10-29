package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexthe666.citadel.animation.Animation;
import com.groid.cinematics.gear.armor.power.Powers;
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
 * Its blows are magic (ignore armor; fire resistance does not null them).
 * <ul>
 * <li><b>Primordial magma</b> is the deadliest thing in the fight: whoever stands on it while it glows loses health every quarter second as
 * <b>true damage</b> ({@link #trueHurt}): armor, fire protection, Fire Resistance, Resistance, absorption and enchantments do nothing, and it
 * bites harder the longer they stay on it.</li>
 * <li><b>Ash Rain</b>: tephra comes down on and round each of you.</li>
 * <li><b>Fissure Ring</b>: the ground splits in a ring that rolls out from it; jump it.</li>
 * <li><b>Magma Surge</b>: the floor under each of you turns to primordial magma for a while.</li>
 * <li><b>Ember Brand</b>: one of you is branded and detonates in four seconds; spread out.</li>
 * <li><b>Meteor Fall</b>: it roars and great stones are called down on each of you, marked first; the craters keep burning.</li>
 * <li><b>Tail Sweep</b>: its tail lashes round behind it in a wide wedge, drawn first; stay in front, or out of the arc.</li>
 * <li><b>Hoof Kick</b>: a long lane ahead of it is marked, then kicked; step out of it. Enraged, two lanes in a V.</li>
 * <li><b>Magma Geysers</b>: a line of vents runs out from it toward each of you and erupts one after another, each leaving magma.</li>
 * <li><b>Primal Flood</b> (enraged only): the floor all round turns to primordial magma but for a few islands of blue fire; get on one.</li>
 * <li><b>Enrage</b>: at half health it is faster, hits harder, and rests a third as long; its moves strike more places.</li>
 * </ul>
 */
public final class LuxFight {
    /** Ticks between bites of the primordial magma, the first bite, the extra each further bite adds, and the most it adds (bites in a row). */
    private static final int EVERY = 5;
    private static final float BITE = 1.5F;
    private static final float BITE_MORE = 0.3F;
    private static final int BITES_MAX = 6;
    private static final String BURN = "GroidLuxBurn";
    /** The magma's fire is red (dust), not the orange of ordinary flame. */
    private static final net.minecraft.core.particles.DustParticleOptions RED = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.85F, 0.03F, 0.02F), 1.7F);
    private static final String STUN = "GroidLuxStun";
    private static final int STUN_TICKS = 80;
    private static final UUID RAGE_SPEED = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a01");
    private static final UUID RAGE_HIT = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a02");
    private static final double RANGE = 48;
    private static final int WARN = 30;
    /** How long each move runs (index = move), before it rests: ash rain, fissure ring, magma surge, ember brand, meteor fall, tail sweep, hoof kick, geysers, flood. */
    private static final int[] MOVE_TICKS = {75, 55, 55, 85, 100, 65, 65, 90, 160};

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next;
        long reactAt;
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
        var d = p.getPersistentData();
        if (p.isCreative() || p.isSpectator() || !p.isAlive() || !onGlowingMagma(p)) {
            if (d.contains(BURN)) d.remove(BURN);
            return;
        }
        int n = Math.min(BITES_MAX, d.getInt(BURN) + 1);
        d.putInt(BURN, n);
        ServerLevel level = p.serverLevel();
        trueHurt(p, level.damageSources().magic(), BITE + BITE_MORE * (n - 1));
        level.sendParticles(RED, p.getX(), p.getY() + 0.4, p.getZ(), 6, 0.3, 0.3, 0.3, 0.04);
        level.sendParticles(RED, p.getX(), p.getY() + 0.2, p.getZ(), 2, 0.3, 0.2, 0.3, 0.02);
        if (n % 2 == 1) level.playSound(null, p.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 0.6F, 0.7F + 0.1F * n);
    }

    /**
     * {@code take} health off {@code v} that nothing turns aside: not armor, fire protection, Fire Resistance, Resistance, absorption or enchantments.
     * A lethal one goes through hurt() first (so a totem may still answer it), then by force.
     */
    private static void trueHurt(LivingEntity v, net.minecraft.world.damagesource.DamageSource src, float take) {
        if (v.getHealth() - take <= 0.5F) {
            v.invulnerableTime = 0;
            v.hurt(src, 100000F);
            if (v.isAlive() && !v.isDeadOrDying() && v.getHealth() <= 0.5F + take) {
                v.setHealth(0.0F);
                v.die(src);
            }
        } else {
            v.setHealth(v.getHealth() - take);
            v.hurtTime = v.hurtDuration = 10;
            v.animateHurt(0F);
        }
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
            stompStun(level, m, a);
            if (react(level, m, s, a, now)) continue;
            if (now < s.next || a != IAnimatedEntity.NO_ANIMATION || !m.onGround()) continue;
            List<ServerPlayer> ps = players(level, m);
            if (ps.isEmpty()) continue;
            boolean mad = enraged(m);
            int move;
            do move = level.random.nextInt(mad ? 9 : 8); while (move == s.last);          // the Flood (8) is for the enraged only
            s.last = move;
            int rest = (mad ? 30 : 75) + level.random.nextInt(mad ? 25 : 35);
            perform(level, m, s, ps, now, mad, move);
            s.next = now + MOVE_TICKS[move] + rest;
        }
    }


    /** Runs one move now: {@code /groid lux move <name>}, for testing. False if there is nobody near to aim at. */
    static boolean force(LuxtructosaurusEntity m, int move) {
        if (!(m.level() instanceof ServerLevel level)) return false;
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty()) return false;
        State s = STATES.computeIfAbsent(m, k -> new State());
        long now = level.getGameTime();
        perform(level, m, s, ps, now, true, move);
        s.next = now + MOVE_TICKS[move] + 60;
        return true;
    }

    private static void perform(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad, int move) {
        switch (move) {
            case 0 -> ashRain(level, m, s, ps, now, mad);
            case 1 -> fissureRing(level, m, s, now, mad);
            case 2 -> magmaSurge(level, m, s, ps, now, mad);
            case 3 -> emberBrand(level, m, s, ps, now, mad);
            case 4 -> meteorFall(level, m, s, ps, now, mad);
            case 5 -> tailSweep(level, m, s, now, mad);
            case 6 -> hoofKick(level, m, s, now, mad);
            case 7 -> magmaGeysers(level, m, s, ps, now, mad);
            default -> primalFlood(level, m, s, ps, now);
        }
    }

    static final String[] MOVES = {"ash_rain", "fissure_ring", "magma_surge", "ember_brand", "meteors", "tail_sweep", "kick", "geysers", "flood"};


    // ------------------------------------------------------------------ up close, and the stun

    /** A stomp that lands stuns whoever is under it (the mod's own stomp, ours, and the Fissure Ring's alike). */
    private static void stompStun(ServerLevel level, LuxtructosaurusEntity m, Animation a) {
        if (a != LuxtructosaurusEntity.ANIMATION_STOMP) return;
        int t = m.getAnimationTick();
        if (t < 28 || t > 32) return;
        Vec3 c = m.position();
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c, c).inflate(11, 4, 11),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().subtract(c).horizontalDistance() <= 11)) stun(level, p);
    }

    /** Four seconds in which they cannot move, jump, mine or strike. */
    private static void stun(ServerLevel level, ServerPlayer p) {
        long until = level.getGameTime() + STUN_TICKS;
        if (p.getPersistentData().getLong(STUN) >= until - 5) return;
        p.getPersistentData().putLong(STUN, until);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, STUN_TICKS, 6, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, STUN_TICKS, 128, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, STUN_TICKS, 4, false, false));
        p.stopUsingItem();
        level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1F, 0.6F);
    }

    private static boolean stunned(net.minecraft.world.entity.player.Player p) {
        return p.getPersistentData().getLong(STUN) > p.level().getGameTime();
    }

    @SubscribeEvent
    public static void onStunnedTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || !stunned(p)) return;
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(0, Math.min(0, v.y), 0);
        p.hurtMarked = true;
        if (p.tickCount % 4 == 0)
            p.serverLevel().sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + p.getBbHeight() + 0.3, p.getZ(), 4, 0.3, 0.1, 0.3, 0.05);
    }

    @SubscribeEvent
    public static void onStunnedStrike(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    /**
     * Stand next to it and it answers: from behind, its tail; from in front or beside, a stomp when you are under it, else a kick. It does not wait
     * for its next move; it only needs to be standing free (no animation playing).
     */
    private static boolean react(ServerLevel level, LuxtructosaurusEntity m, State s, Animation a, long now) {
        if (a != IAnimatedEntity.NO_ANIMATION || !m.onGround() || now < s.reactAt) return false;
        Vec3 c = m.position();
        ServerPlayer near = null;
        for (ServerPlayer p : players(level, m)) {
            if (!m.getBoundingBox().inflate(6, 4, 6).intersects(p.getBoundingBox())) continue;
            if (near == null || p.distanceToSqr(m) < near.distanceToSqr(m)) near = p;
        }
        if (near == null) return false;
        boolean mad = enraged(m);
        Vec3 f = facing(m);
        Vec3 rel = near.position().subtract(c).multiply(1, 0, 1);
        double dot = rel.lengthSqr() < 1e-4 ? 1 : rel.normalize().dot(f);
        s.reactAt = now + (mad ? 25 : 40);
        s.next = Math.max(s.next, now + 45);
        if (dot < -0.3) {
            play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 1F);
            at(s, now + 14, () -> swat(level, m, c, f.scale(-1), 18, 0.2, mad ? 16F : 12F, 1.6));
        } else if (rel.length() < 11 && level.random.nextFloat() < 0.55F) {
            play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1F);
            at(s, now + 30, () -> {
                Powers.shake(level, c, 18, 0.9F, 14);
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c, c).inflate(11, 4, 11),
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().subtract(c).horizontalDistance() <= 11)) {
                    hurt(level, m, p, mad ? 16F : 12F);
                    stun(level, p);
                }
            });
        } else {
            play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_KICK : LuxtructosaurusEntity.ANIMATION_RIGHT_KICK);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_KICK, 3F, 1F);
            at(s, now + 8, () -> swat(level, m, c, f, 14, 0.5, mad ? 16F : 12F, 1.5));
        }
        return true;
    }

    /** What stands in the half-plane arc ahead of {@code dir} within {@code reach} (and {@code cos} of it) is struck and thrown. */
    private static void swat(ServerLevel level, LuxtructosaurusEntity m, Vec3 c, Vec3 dir, double reach, double cos, float dmg, double push) {
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(reach, 5, reach),
                v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && !(v instanceof ServerPlayer p && (p.isCreative() || p.isSpectator())))) {
            Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
            if (rel.length() > reach || rel.lengthSqr() < 1e-4 || rel.normalize().dot(dir) < cos) continue;
            hurt(level, m, v, dmg);
            Vec3 out = rel.normalize().scale(push);
            v.setDeltaMovement(v.getDeltaMovement().add(out.x, 0.6, out.z));
            v.hurtMarked = true;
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
                scorch(level, at, rad, level.getGameTime() + 160);
            });
        }
    }

    /** The floor within {@code rad} of {@code at} turned to glowing primordial magma until game time {@code until}. */
    private static void scorch(ServerLevel level, BlockPos at, int rad, long until) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-rad, -1, -rad), at.offset(rad, 1, rad))) {
            if (Math.sqrt(q.distSqr(at)) > rad + 0.5) continue;
            lay(level, q, until);
        }
    }

    /** One floor block turned to glowing primordial magma until {@code until} (solid ground with air over it; nothing with a block entity, nothing unbreakable). */
    private static void lay(ServerLevel level, BlockPos q, long until) {
        BlockState st = level.getBlockState(q);
        if (!st.isSolidRender(level, q) || st.getDestroySpeed(level, q) < 0 || level.getBlockEntity(q) != null
                || !level.getBlockState(q.above()).isAir() || st.is(ACBlockRegistry.PRIMAL_MAGMA.get())) return;
        BlockPos key = q.immutable();
        SURGED.put(key, new Object[]{st, until, level});
        level.setBlock(key, ACBlockRegistry.PRIMAL_MAGMA.get().defaultBlockState().setValue(PrimalMagmaBlock.ACTIVE, true), 3);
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
                    level.sendParticles(RED, p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.6, 0.3, 0.02);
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
                }
            });
        }
    }

    // ------------------------------------------------------------------ meteor fall

    /** It roars and the sky answers: a great stone is called down on each of you (twice, then thrice, enraged; the later ones where you are running to). */
    private static void meteorFall(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SUMMON, 3F, 0.8F);
        at(s, now + 75, () -> m.getPersistentData().remove(MOVE));
        int waves = mad ? 3 : 2;
        int k = 0;
        for (ServerPlayer p : ps) {
            if (k++ >= 5) break;
            for (int w = 0; w < waves; w++) {
                int lead = w == 0 ? 0 : 14;
                long start = now + 16 + w * 24L + k * 3L;
                at(s, start, () -> {
                    if (!p.isAlive()) return;
                    Vec3 v = p.getDeltaMovement();
                    meteor(level, m, s, start, Powers.floor(level, p.position().add(v.x * lead, 0, v.z * lead)));
                });
            }
        }
    }

    private static final int METEOR_FALL = 32;

    /** One great stone: its ground marked and tightening, a burning streak down out of the sky on a slant, the blast, and a crater that keeps burning. Breaks no block. */
    private static void meteor(ServerLevel level, LuxtructosaurusEntity m, State s, long start, Vec3 land) {
        Vec3 away = land.subtract(m.position()).multiply(1, 0, 1);
        Vec3 dir = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        Vec3 sky = land.subtract(dir.scale(16)).add(0, 34, 0);
        sound(level, BlockPos.containing(land), ACSoundRegistry.TEPHRA_WHISTLE, 3F, 0.6F);
        for (int t = 0; t < METEOR_FALL; t++) {
            double k = (t + 1) / (double) METEOR_FALL;
            Vec3 at = sky.lerp(land, k * k);
            at(s, start + t, () -> {
                ring(level, land, 6 * (1 - k) + 1.5, RED);
                ring(level, land, 5.5, ACParticleRegistry.TEPHRA_SMALL.get());
                level.sendParticles(ACParticleRegistry.TEPHRA.get(), at.x, at.y, at.z, 4, 0.5, 0.5, 0.5, 0);
                level.sendParticles(RED, at.x, at.y + 0.8, at.z, 10, 0.7, 0.9, 0.7, 0.03);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.6, at.z, 5, 0.6, 0.7, 0.6, 0.01);
                level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 2, 0.5, 0.5, 0.5, 0);
            });
        }
        at(s, start + METEOR_FALL, () -> {
            BlockPos pos = BlockPos.containing(land);
            sound(level, pos, ACSoundRegistry.TEPHRA_HIT, 4F, 0.6F);
            sound(level, pos, ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 0.8F);
            Powers.shake(level, land, 22, 1.2F, 30);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, land.x, land.y + 0.5, land.z, 2, 0.6, 0.2, 0.6, 0);
            level.sendParticles(ParticleTypes.LAVA, land.x, land.y + 0.3, land.z, 30, 2, 0.4, 2, 0);
            level.sendParticles(RED, land.x, land.y + 0.5, land.z, 80, 3, 0.6, 3, 0.15);
            level.sendParticles(ACParticleRegistry.MUSHROOM_CLOUD_EXPLOSION.get(), land.x, land.y + 0.5, land.z, 1, 0, 0, 0, 0);
            level.sendParticles(ACParticleRegistry.LUXTRUCTOSAURUS_ASH.get(), land.x, land.y + 2, land.z, 40, 3, 2, 3, 0.05);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(land, land).inflate(6.5, 4, 6.5),
                    v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity))) {
                double d = v.position().subtract(land).horizontalDistance();
                if (d > 6.5) continue;
                hurt(level, m, v, (float) Math.max(10, 22 - d * 2));
                Vec3 out = v.position().subtract(land).multiply(1, 0, 1);
                out = out.lengthSqr() < 1e-4 ? Vec3.ZERO : out.normalize().scale(1.1);
                v.setDeltaMovement(v.getDeltaMovement().add(out.x, 0.9, out.z));
                v.hurtMarked = true;
            }
            scorch(level, pos.below(), 2, level.getGameTime() + 110);
        });
    }

    // ------------------------------------------------------------------ tail sweep

    /** It lashes its tail round behind it: the wedge is drawn growing for a second and a half, then the tail swings through it. In front is safe. */
    private static void tailSweep(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        Vec3 c = m.position();
        Vec3 back = facing(m).scale(-1);
        double reach = mad ? 28 : 24;
        double half = Math.toRadians(mad ? 100 : 75);
        int warn = 36;
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 0.7F);
        for (long t = now; t < now + warn; t += 3) {
            double k = (t - now) / (double) warn;
            at(s, t, () -> wedge(level, c, back, half, 4 + (reach - 4) * k, reach));
        }
        at(s, now + warn, () -> play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP));
        for (int i = 0; i <= 10; i++) {                                                // the lash, a spoke sweeping through the wedge
            double k = i / 10.0;
            at(s, now + warn + 8 + i, () -> {
                Vec3 d = turn(back, -half + 2 * half * k);
                for (double r = 4; r <= reach; r += 1.2) {
                    level.sendParticles(ACParticleRegistry.TEPHRA_SMALL.get(), c.x + d.x * r, c.y + 0.5, c.z + d.z * r, 1, 0.1, 0.3, 0.1, 0.02);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x + d.x * r, c.y + 0.7, c.z + d.z * r, 1, 0.1, 0.2, 0.1, 0.01);
                }
            });
        }
        at(s, now + warn + 12, () -> {
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1.3F);
            Powers.shake(level, c, 18, 0.9F, 14);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(reach + 1, 4, reach + 1),
                    v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && !(v instanceof ServerPlayer p && (p.isCreative() || p.isSpectator())))) {
                Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
                double d = rel.length();
                if (d > reach + 1 || d < 0.5 || Math.abs(v.getY() - c.y) > 4 || Math.acos(Math.min(1, rel.normalize().dot(back))) > half) continue;
                hurt(level, m, v, mad ? 20F : 16F);
                Vec3 out = rel.normalize().scale(1.5);
                v.setDeltaMovement(v.getDeltaMovement().add(out.x, 0.55, out.z));
                v.hurtMarked = true;
            }
        });
    }

    // ------------------------------------------------------------------ hoof kick

    /** A lane out from its feet is marked and fills; then it kicks, and what stood in it is hurled. Enraged, two lanes in a V. */
    private static void hoofKick(ServerLevel level, LuxtructosaurusEntity m, State s, long now, boolean mad) {
        Vec3 c = m.position();
        Vec3 f = facing(m);
        List<Vec3> lanes = mad ? List.of(turn(f, -0.3), turn(f, 0.3)) : List.of(f);
        double len = 26, half = 3.2;
        int warn = 26;
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 0.9F);
        for (long t = now; t < now + warn; t += 3) {
            double k = (t - now) / (double) warn;
            for (Vec3 d : lanes) at(s, t, () -> lane(level, c, d, half, len, 2 + (len - 2) * k));
        }
        boolean left = level.random.nextBoolean();
        at(s, now + warn, () -> {
            play(m, left ? LuxtructosaurusEntity.ANIMATION_LEFT_KICK : LuxtructosaurusEntity.ANIMATION_RIGHT_KICK);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_KICK, 3F, 1F);
        });
        at(s, now + warn + 7, () -> {
            Powers.shake(level, c, 18, 0.8F, 12);
            java.util.Set<UUID> hit = new java.util.HashSet<>();
            for (Vec3 d : lanes) {
                for (double r = 2; r <= len; r += 1.5) {
                    level.sendParticles(ACParticleRegistry.TEPHRA.get(), c.x + d.x * r, c.y + 0.4, c.z + d.z * r, 3, 0.8, 0.3, 0.8, 0.12);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x + d.x * r, c.y + 0.5, c.z + d.z * r, 1, 0.6, 0.2, 0.6, 0.02);
                }
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(len + 1, 4, len + 1),
                        v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && !(v instanceof ServerPlayer p && (p.isCreative() || p.isSpectator())))) {
                    Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
                    double along = rel.dot(d), side = Math.abs(rel.x * d.z - rel.z * d.x);
                    if (along < 2 || along > len || side > half || Math.abs(v.getY() - c.y) > 3.5 || !hit.add(v.getUUID())) continue;
                    hurt(level, m, v, mad ? 19F : 15F);
                    v.setDeltaMovement(v.getDeltaMovement().add(d.x * 1.7, 0.7, d.z * 1.7));
                    v.hurtMarked = true;
                }
            }
        });
    }

    // ------------------------------------------------------------------ magma geysers

    /** It stamps, and a line of vents runs out from it toward each of you (nearest two; three enraged), each marked, then erupting one after another. */
    private static void magmaGeysers(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        play(m, LuxtructosaurusEntity.ANIMATION_STOMP);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 0.8F);
        Vec3 c = m.position();
        List<ServerPlayer> pool = new ArrayList<>(ps);
        pool.sort(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(m)));
        int targets = Math.min(mad ? 3 : 2, pool.size());
        long erupt = now + 36;
        for (int i = 0; i < targets; i++) {
            Vec3 d = pool.get(i).position().subtract(c).multiply(1, 0, 1);
            if (d.lengthSqr() < 16) d = facing(m);
            Vec3 toward = d.normalize();
            double reach = Math.min(32, d.length() + 6);
            for (int l = 0; l < (mad ? 3 : 1); l++) {
                Vec3 dir = mad ? turn(toward, (l - 1) * 0.28) : toward;
                int n = (int) ((reach - 7) / 3.4) + 1;
                for (int v = 0; v < n; v++) {
                    Vec3 vent = Powers.floor(level, c.add(dir.scale(7 + v * 3.4)));
                    long go = erupt + v * 3L;
                    for (long t = now + 4; t < go; t += 4) at(s, t, () -> {
                        ring(level, vent, 2.2, ACParticleRegistry.TEPHRA_SMALL.get());
                        ring(level, vent, 1.2, ACParticleRegistry.BLACK_VENT_SMOKE.get());
                    });
                    at(s, go, () -> geyser(level, m, vent, mad));
                }
            }
        }
    }

    private static void geyser(ServerLevel level, LuxtructosaurusEntity m, Vec3 at, boolean mad) {
        BlockPos pos = BlockPos.containing(at);
        sound(level, pos, ACSoundRegistry.TEPHRA_HIT, 2F, 0.7F);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, 14, 0.8, 0.3, 0.8, 0);
        for (int h = 0; h < 8; h++) {
            level.sendParticles(RED, at.x, at.y + h, at.z, 8, 0.4, 0.3, 0.4, 0.04);
            level.sendParticles(RED, at.x, at.y + h + 0.5, at.z, 3, 0.4, 0.3, 0.4, 0.03);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 8, at.z, 6, 0.6, 0.5, 0.6, 0.03);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.4, 0, 2.4).expandTowards(0, 7, 0).expandTowards(0, -1, 0),
                v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && v.position().subtract(at).horizontalDistance() <= 2.4)) {
            hurt(level, m, v, mad ? 17F : 13F);
            v.setDeltaMovement(v.getDeltaMovement().x, 1.1, v.getDeltaMovement().z);
            v.hurtMarked = true;
        }
        scorch(level, pos.below(), 1, level.getGameTime() + 70);
    }

    // ------------------------------------------------------------------ primal flood

    /**
     * Enraged only. It roars; blue fire rings a few islands of ground (one near each of you, and one spare) and the rest of the floor, all round it,
     * turns to primordial magma for five seconds. Whoever is not on an island stands in the deadliest thing in the fight.
     */
    private static void primalFlood(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now) {
        m.getPersistentData().putBoolean(MOVE, true);
        play(m, LuxtructosaurusEntity.ANIMATION_ROAR);
        sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ROAR, 3F, 0.7F);
        at(s, now + 75, () -> m.getPersistentData().remove(MOVE));
        Vec3 c = m.position();
        double R = 22, isle = 3.6;
        List<Vec3> isles = new ArrayList<>();
        for (ServerPlayer p : ps) {
            if (isles.size() >= 5) break;
            isles.add(isleNear(level, c, p.position(), R - isle - 1));
        }
        isles.add(isleNear(level, c, c.add(level.random.nextDouble() * 12 - 6, 0, level.random.nextDouble() * 12 - 6), R - isle - 1));
        int warn = 48;
        for (long t = now; t < now + warn; t += 4) {
            long tt = t;
            at(s, t, () -> {
                ring(level, c, R, ACParticleRegistry.TEPHRA_SMALL.get());
                ring(level, c, R, RED);
                for (Vec3 i : isles) {
                    ring(level, i, isle, ParticleTypes.SOUL_FIRE_FLAME);
                    ring(level, i, isle * 0.5, ParticleTypes.SOUL_FIRE_FLAME);
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, i.x, i.y + 0.3, i.z, 3, 0.3, 0.8, 0.3, 0.02);
                }
                if ((tt - now) % 16 == 0) sound(level, m.blockPosition(), ACSoundRegistry.TEPHRA_WHISTLE, 2F, 0.5F + (tt - now) / 96F);
            });
        }
        at(s, now + warn, () -> {
            long until = level.getGameTime() + 100;
            sound(level, m.blockPosition(), ACSoundRegistry.TEPHRA_HIT, 4F, 0.5F);
            Powers.shake(level, c, 30, 1.0F, 30);
            BlockPos mid = m.blockPosition();
            BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
            for (int dx = (int) -R; dx <= R; dx++) {
                for (int dz = (int) -R; dz <= R; dz++) {
                    if (Math.sqrt(dx * dx + dz * dz) > R) continue;
                    double x = mid.getX() + dx + 0.5, z = mid.getZ() + dz + 0.5;
                    if (isles.stream().anyMatch(i -> (x - i.x) * (x - i.x) + (z - i.z) * (z - i.z) <= isle * isle)) continue;
                    for (int dy = 3; dy >= -5; dy--) {                                // the topmost solid floor in the column
                        q.set(mid.getX() + dx, mid.getY() + dy, mid.getZ() + dz);
                        BlockState st = level.getBlockState(q);
                        if (st.isSolidRender(level, q) && level.getBlockState(q.above()).isAir()) {
                            lay(level, q, until);
                            break;
                        }
                    }
                }
            }
        });
    }

    /** A spot of floor 5 to 9 blocks from {@code near}, kept inside {@code max} of {@code c}. */
    private static Vec3 isleNear(ServerLevel level, Vec3 c, Vec3 near, double max) {
        double a = level.random.nextDouble() * Math.PI * 2, r = 5 + level.random.nextDouble() * 4;
        Vec3 at = near.add(Math.cos(a) * r, 0, Math.sin(a) * r);
        Vec3 off = at.subtract(c).multiply(1, 0, 1);
        if (off.length() > max) at = c.add(off.normalize().scale(max));
        return Powers.floor(level, new Vec3(at.x, near.y, at.z));
    }

    // ------------------------------------------------------------------ shapes

    private static Vec3 facing(LuxtructosaurusEntity m) {
        return Vec3.directionFromRotation(0F, m.yBodyRot);
    }

    /** {@code v} turned by {@code a} radians about the vertical. */
    private static Vec3 turn(Vec3 v, double a) {
        double cos = Math.cos(a), sin = Math.sin(a);
        return new Vec3(v.x * cos - v.z * sin, v.y, v.x * sin + v.z * cos);
    }

    /** A wedge on the ground from {@code c} along {@code dir}: both edges out to {@code reach}, and an arc at {@code r}. */
    private static void wedge(ServerLevel level, Vec3 c, Vec3 dir, double half, double r, double reach) {
        var edge = ACParticleRegistry.TEPHRA_SMALL.get();
        for (double d = 3; d <= reach; d += 2) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 e = turn(dir, side * half);
                level.sendParticles(edge, c.x + e.x * d, c.y + 0.15, c.z + e.z * d, 1, 0, 0.05, 0, 0.0);
            }
        }
        int n = (int) Math.max(8, 2 * half * r / 1.6);
        for (int i = 0; i <= n; i++) {
            Vec3 e = turn(dir, -half + 2 * half * i / n);
            level.sendParticles(RED, c.x + e.x * r, c.y + 0.15, c.z + e.z * r, 1, 0, 0.05, 0, 0.0);
        }
    }

    /** A lane on the ground from {@code c} along {@code dir}, {@code half} either side, out to {@code len}: both edges, and a bar at {@code r}. */
    private static void lane(ServerLevel level, Vec3 c, Vec3 dir, double half, double len, double r) {
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        for (double d = 2; d <= len; d += 2) {
            for (int sgn = -1; sgn <= 1; sgn += 2)
                level.sendParticles(ACParticleRegistry.TEPHRA_SMALL.get(), c.x + dir.x * d + side.x * half * sgn, c.y + 0.15, c.z + dir.z * d + side.z * half * sgn, 1, 0, 0.05, 0, 0.0);
        }
        for (double w = -half; w <= half; w += 0.8)
            level.sendParticles(RED, c.x + dir.x * r + side.x * w, c.y + 0.15, c.z + dir.z * r + side.z * w, 1, 0, 0.05, 0, 0.0);
    }

    private static void ring(ServerLevel level, Vec3 c, double r, net.minecraft.core.particles.ParticleOptions type) {
        int pts = (int) Math.max(12, r * 6);
        for (int i = 0; i < pts; i++) {
            double a = Math.PI * 2 * i / pts;
            level.sendParticles(type, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.0);
        }
    }
}
