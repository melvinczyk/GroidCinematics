package com.groid.cinematics.compat.eeeab.nameless;

import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityFallingBlock;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianBlade;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianLaser;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.eeeab.eeeabsmobs.sever.entity.util.ShockWaveUtils;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.compat.eeeab.realm.RealmFx;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Nameless Guardian's fight, made harder: between its own blows it runs <b>combos</b> of ours, two moves back to back (three in
 * its madness, with shorter rests), and its own skills come round half again as often (twice as often mad). Every move is its own
 * weapons, the mod's own entities with its own models and art: the Guardian Blades that run along the floor, its eye laser, the
 * ground breaking up under its shockwaves (EEEAB's falling blocks), its camera shake. The warnings are {@link RealmFx}'s lanes,
 * locks, discs and rings (EEEAB's ring and glow art, in its own blue). No particles of ours.
 * <ul>
 * <li><b>Blade Fan</b>: it brings the axe down (its own ground slam) and a fan of blades runs out at you.</li>
 * <li><b>Rupture</b>: a slam, and the floor breaks up in lines racing out to each of you.</li>
 * <li><b>Hunting Lunge</b>: a lock, a lane, and it pounces down it; often twice.</li>
 * <li><b>Sky Breaker</b>: it leaps onto the one furthest away; where it lands the floor bursts in a ring and blades run out all round.</li>
 * <li><b>Searing Sweep</b>: its eye laser, swept across you (there and back, mad).</li>
 * </ul>
 * Mad (its powered state), harder and quicker, with three more:
 * <ul>
 * <li><b>Thousand Edges</b>: three rings of blades out from it, one after the other, each turned against the last.</li>
 * <li><b>Eye of the Storm</b>: it turns all the way round with its laser down on the floor; it starts behind you. Jump it.</li>
 * <li><b>Falling Sky</b>: leap after leap, onto each of you in turn.</li>
 * </ul>
 * While a move runs it has no AI of its own ("pinned"); it can still be hurt. Our lasers break no blocks.
 */
public final class NamelessFight {
    private static final String PIN = "GroidNamelessPin", FLOAT = "GroidNamelessFloat";
    private static final double RANGE = 32;
    private static final UUID HUNT_SPEED = UUID.fromString("8c7d1e2a-4b3f-4a51-9e60-1f2a3b4c5d61");
    private static final UUID MAD_ATTACK = UUID.fromString("8c7d1e2a-4b3f-4a51-9e60-1f2a3b4c5d62");
    private static final UUID MAD_SPEED = UUID.fromString("8c7d1e2a-4b3f-4a51-9e60-1f2a3b4c5d63");

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next = -1, pinUntil, busyUntil;
        int last = -1;
    }

    private static final Map<EntityNamelessGuardian, State> STATES = new WeakHashMap<>();
    /** Our lasers: they burn, but break no blocks (a full turn on the floor would cut its chamber's grates open over the lava). */
    private static final Set<Entity> OUR_LASERS = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    public enum Move { FAN, RUPTURE, LUNGE, LEAP, SWEEP, EDGES, STORM, SKY }

    private static final Move[][] COMBOS = {
            {Move.FAN, Move.LUNGE}, {Move.RUPTURE}, {Move.SWEEP}, {Move.LUNGE, Move.FAN}, {Move.LEAP}, {Move.RUPTURE, Move.LUNGE}, {Move.LEAP, Move.FAN}};
    private static final Move[][] COMBOS_MAD = {
            {Move.LUNGE, Move.LUNGE, Move.FAN}, {Move.EDGES, Move.LUNGE}, {Move.STORM}, {Move.SKY}, {Move.SWEEP, Move.RUPTURE},
            {Move.LEAP, Move.EDGES}, {Move.FAN, Move.RUPTURE, Move.LUNGE}, {Move.STORM, Move.LUNGE}, {Move.RUPTURE, Move.SKY}};

    // its own sounds
    private static final String E = "eeeabsmobs:", WHOOSH = E + "entity.nameless_guardian.whoosh", POUNCE = E + "entity.nameless_guardian.pre_pounce",
            WHINE = E + "entity.nameless_guardian.accumulating", WHINE_END = E + "entity.nameless_guardian.accumulating_end", CREAK = E + "entity.nameless_guardian.creak",
            STEP = E + "entity.nameless_guardian.step", AXE = E + "giant_axe_hit", LASER = E + "laser", LOCK = E + "infrared_ray.target_lock";

    private NamelessFight() {}

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof EntityNamelessGuardian m) || !(event.getLevel() instanceof ServerLevel)) return;
        // a pin that never ended (server stopped mid-move): let it go
        unpin(m);
        // it hunts: quicker on its feet
        var spd = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null && spd.getModifier(HUNT_SPEED) == null && CineConfig.on(CineConfig.NAMELESS_GUARDIAN_FIGHT))
            spd.addPermanentModifier(new AttributeModifier(HUNT_SPEED, "Groid hunt", 0.15, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    @SubscribeEvent
    public static void onGrief(net.minecraftforge.event.entity.EntityMobGriefingEvent event) {
        if (OUR_LASERS.contains(event.getEntity())) event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        for (EntityNamelessGuardian m : NamelessDirector.tracked()) {
            if (m.level() != level) continue;
            State s = STATES.get(m);
            if (s != null) {
                for (int i = 0; i < s.tasks.size(); ) {
                    Task t = s.tasks.get(i);
                    if (now >= t.at) {
                        s.tasks.remove(i);
                        if (m.isAlive() && !m.isRemoved()) t.run.run();
                    } else i++;
                }
                if (now >= s.pinUntil) unpin(m);
            }
            if (!m.isAlive() || m.isRemoved()) {
                unpin(m);
                STATES.remove(m);
                continue;
            }
            if (NamelessDirector.held(m)) {
                // a scene took it (its madness): what it was doing is called off
                if (s != null) {
                    s.tasks.clear();
                    s.busyUntil = 0;
                    s.next = now + 60;
                }
                unpin(m);
                continue;
            }
            boolean on = CineConfig.on(CineConfig.NAMELESS_GUARDIAN_FIGHT);
            madBonus(m, on && m.isPowered());
            if (!on || !m.isActive()) continue;
            hurry(m, now);
            if (s == null) STATES.put(m, s = new State());
            if (s.next < 0) s.next = now + 60;
            if (now < s.next || now < s.busyUntil || !ready(m)) continue;
            if (players(level, m).isEmpty()) continue;
            combo(level, m, s, now);
        }
    }

    /** Free to start: on the floor, between its own animations, not in its weak spell (that is the players' turn), someone to fight. */
    private static boolean ready(EntityNamelessGuardian m) {
        return m.getAnimation() == AnimatedEntity.NO_ANIMATION && m.onGround() && m.noConflictingTasks() && m.getTarget() != null
                && !m.getPersistentData().contains(PIN);
    }

    /** Its own skills come round quicker: half again as often, twice as often mad. */
    private static void hurry(EntityNamelessGuardian m, long now) {
        if (!m.isPowered() && now % 2 != 0) return;
        if (m.getPounceTick() > 0) m.setPounceTick(m.getPounceTick() - 1);
        if (m.getSmashTick() > 0) m.setSmashTick(m.getSmashTick() - 1);
        if (m.getLeapTick() > 0) m.setLeapTick(m.getLeapTick() - 1);
        if (m.getLaserTick() > 0) m.setLaserTick(m.getLaserTick() - 1);
        if (m.getShakeGroundTick() > 0) m.setShakeGroundTick(m.getShakeGroundTick() - 1);
    }

    /** Mad: a quarter harder (every hit of its own and of ours comes from its attack damage) and a little faster, for as long as it lasts. */
    private static void madBonus(EntityNamelessGuardian m, boolean mad) {
        var atk = m.getAttribute(Attributes.ATTACK_DAMAGE);
        var spd = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (atk == null || spd == null) return;
        boolean has = atk.getModifier(MAD_ATTACK) != null;
        if (mad && !has) {
            atk.addTransientModifier(new AttributeModifier(MAD_ATTACK, "Groid madness", 0.25, AttributeModifier.Operation.MULTIPLY_BASE));
            spd.addTransientModifier(new AttributeModifier(MAD_SPEED, "Groid madness", 0.1, AttributeModifier.Operation.MULTIPLY_BASE));
        } else if (!mad && has) {
            atk.removeModifier(MAD_ATTACK);
            spd.removeModifier(MAD_SPEED);
        }
    }

    /** A combo now ({@code /groid nameless combo} too). */
    public static void combo(ServerLevel level, EntityNamelessGuardian m, long now) {
        combo(level, m, STATES.computeIfAbsent(m, k -> new State()), now);
    }

    private static void combo(ServerLevel level, EntityNamelessGuardian m, State s, long now) {
        boolean mad = m.isPowered();
        Move[][] pool = mad ? COMBOS_MAD : COMBOS;
        int pick;
        do pick = level.random.nextInt(pool.length); while (pick == s.last && pool.length > 1);
        s.last = pick;
        long at = now;
        for (Move mv : pool[pick]) {
            long when = at;
            at += duration(mv, mad) + (mad ? 2 : 5);
            s.tasks.add(new Task(when, () -> run(level, m, s, mv, level.getGameTime())));
        }
        s.busyUntil = at;
        s.next = at + (mad ? 30 : 50) + level.random.nextInt(mad ? 25 : 35);
    }

    /** One move now ({@code /groid nameless move <name>} too). */
    public static void start(ServerLevel level, EntityNamelessGuardian m, Move move, long now) {
        State s = STATES.computeIfAbsent(m, k -> new State());
        s.busyUntil = now + duration(move, m.isPowered());
        run(level, m, s, move, now);
    }

    private static int duration(Move mv, boolean mad) {
        return switch (mv) {
            case FAN -> fanHit(mad) + (mad ? 22 : 14);
            case RUPTURE -> RUPTURE_HIT - (mad ? 8 : 0) + RUPTURE_RUN + 8;
            case LUNGE -> lungeWind(mad) + LUNGE_RUN + 12;
            case LEAP -> LEAP_WIND + LEAP_AIR + 20;
            case SWEEP -> LASER_CHARGE + (mad ? SWEEP_RUN * 2 : SWEEP_RUN) + 6;
            case EDGES -> EDGES_HIT + 26;
            case STORM -> LASER_CHARGE + STORM_RUN + 6;
            case SKY -> 3 * (LEAP_WIND / 2 + LEAP_AIR + 8) + 12;
        };
    }

    private static void run(ServerLevel level, EntityNamelessGuardian m, State s, Move mv, long now) {
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty() || !m.isAlive()) return;
        boolean mad = m.isPowered();
        switch (mv) {
            case FAN -> fan(level, m, s, ps, now, mad);
            case RUPTURE -> rupture(level, m, s, ps, now, mad);
            case LUNGE -> lunge(level, m, s, ps, now, mad);
            case LEAP -> leap(level, m, s, far(m, ps), now, mad, LEAP_WIND);
            case SWEEP -> sweep(level, m, s, ps, now, mad);
            case EDGES -> edges(level, m, s, now);
            case STORM -> storm(level, m, s, ps, now);
            case SKY -> sky(level, m, s, ps, now);
        }
    }

    private static List<ServerPlayer> players(ServerLevel level, EntityNamelessGuardian m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private static List<LivingEntity> foes(ServerLevel level, EntityNamelessGuardian m, Vec3 c, double r, double h) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, h, r),
                v -> v != m && v.isAlive() && !m.isAlliedTo(v) && !(v instanceof Player p && (p.isCreative() || p.isSpectator()))
                        && v.position().subtract(c).horizontalDistance() <= r);
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Its own blow on {@code v}: the mod's own damage ({@code guardianHurtTarget}: its live attack damage × {@code mult}, plus its share
     * of the target's health; armor as the mod does it), a little harder mad. No life drain (that stays its own blows').
     */
    private static boolean strike(EntityNamelessGuardian m, LivingEntity v, float mult, boolean shield) {
        return m.guardianHurtTarget(m.damageSources().mobAttack(m), m, v, mult, m.isPowered() ? 1.15F : 1F, false, shield, false);
    }

    private static void knock(LivingEntity v, Vec3 from, double out, double up) {
        Vec3 d = v.position().subtract(from).multiply(1, 0, 1);
        d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
        v.setDeltaMovement(v.getDeltaMovement().add(d.x * out, up, d.z * out));
        v.hurtMarked = true;
    }

    private static void sound(ServerLevel level, Vec3 at, String id, float vol, float pitch) {
        SoundEvent e = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
        if (e != null) level.playSound(null, at.x, at.y, at.z, e, SoundSource.HOSTILE, vol, pitch);
    }

    /** One of its own animations, {@code skip} ticks in (a quicker telegraph starts further along). */
    private static void play(EntityNamelessGuardian m, Animation a, int skip) {
        m.playAnimation(a);
        if (skip > 0) m.setAnimationTick(skip);
    }

    /**
     * Back to standing: ends {@code a}, one of its animations we borrowed, before its own goals could take it up (a later move may
     * already have started another: that one is left alone).
     */
    private static void still(EntityNamelessGuardian m, Animation a) {
        if (m.getAnimation() != a) return;
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
    }

    /** No AI of its own for {@code ticks}: it does our move, not its own (it can still be hurt). */
    private static void pin(EntityNamelessGuardian m, State s, long now, int ticks) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(PIN)) {
            tag.putBoolean(PIN, m.isNoAi());
            m.setNoAi(true);
            m.getNavigation().stop();
        }
        s.pinUntil = Math.max(s.pinUntil, now + ticks);
    }

    private static void unpin(EntityNamelessGuardian m) {
        CompoundTag tag = m.getPersistentData();
        if (tag.contains(FLOAT)) {
            m.setNoGravity(false);
            tag.remove(FLOAT);
        }
        if (!tag.contains(PIN)) return;
        m.setNoAi(tag.getBoolean(PIN));
        tag.remove(PIN);
    }

    private static float yawTo(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    private static void face(EntityNamelessGuardian m, Vec3 at) {
        Vec3 d = at.subtract(m.position());
        if (d.horizontalDistanceSqr() < 1e-4) return;
        float yaw = yawTo(m.position(), at);
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    /** A point on its body: {@code fwd} ahead, {@code up} high, {@code right} to its right. */
    private static Vec3 onBody(EntityNamelessGuardian m, double fwd, double up, double right) {
        Vec3 f = Vec3.directionFromRotation(0, m.yBodyRot);
        return m.position().add(f.scale(fwd)).add(0, up, 0).add(new Vec3(-f.z, 0, f.x).scale(right));
    }

    /** Its core (the mod's own core part: 2.6 up, 0.8 ahead). */
    private static Vec3 core(EntityNamelessGuardian m) {
        return onBody(m, 0.8, 2.6, 0);
    }

    private static void shake(ServerLevel level, Vec3 at, float r, float mag, int ticks) {
        EntityCameraShake.cameraShake(level, at, r, mag, 0, ticks);
    }

    private static List<ServerPlayer> nearest(EntityNamelessGuardian m, List<ServerPlayer> ps, int n) {
        List<ServerPlayer> l = new ArrayList<>(ps);
        l.sort(Comparator.comparingDouble(m::distanceToSqr));
        return l.subList(0, Math.min(n, l.size()));
    }

    private static ServerPlayer far(EntityNamelessGuardian m, List<ServerPlayer> ps) {
        return ps.stream().filter(q -> m.distanceToSqr(q) <= 28 * 28).max(Comparator.comparingDouble(m::distanceToSqr)).orElse(ps.get(0));
    }

    /** One of its Guardian Blades at {@code at}, running out along {@code angle} (radians, x = cos, z = sin). */
    private static void blade(ServerLevel level, EntityNamelessGuardian m, Vec3 at, double angle, boolean wobble) {
        EntityGuardianBlade b = new EntityGuardianBlade(level, m, at.x, at.y, at.z, (float) angle, wobble);
        level.addFreshEntity(b);
    }

    private static double angleOf(Vec3 dir) {
        return Math.atan2(dir.z, dir.x);
    }

    /**
     * Its own shockwave (the floor breaking up into EEEAB's falling blocks), {@code dist} out along {@code dir} across {@code arc}
     * (a share of a half turn: 2 all round); what it catches on the floor is struck and thrown up (once, through {@code hit}).
     */
    private static void wave(ServerLevel level, EntityNamelessGuardian m, Vec3 dir, int dist, double arc, float fall, float mult, Set<UUID> hit) {
        float body = m.yBodyRot;
        m.yBodyRot = yawTo(Vec3.ZERO, dir);
        List<Entity> caught;
        try {
            caught = ShockWaveUtils.doAdvShockWave(m, dist, fall, arc, 0, 3, true, true, 0F);
        } finally {
            m.yBodyRot = body;
        }
        for (Entity e : caught) {
            if (e instanceof EntityFallingBlock || !(e instanceof LivingEntity v) || v == m || !hit.add(v.getUUID())) continue;
            if (v instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (!v.onGround()) continue;
            if (strike(m, v, mult, false)) knock(v, m.position(), 0.4, 0.55);
        }
    }

    // ------------------------------------------------------------------ blade fan

    private static int fanHit(boolean mad) {
        return mad ? 16 : 24;
    }

    private static void fan(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        int hit = fanHit(mad);
        pin(m, s, now, hit + (mad ? 20 : 12));
        face(m, p.position());
        // its own ground slam (the axe comes down at 24)
        play(m, EntityNamelessGuardian.SHAKEGROUND_ATTACK_ANIMATION1, 24 - hit);
        sound(level, m.position(), CREAK, 2F, 0.8F);
        int n = mad ? 7 : 5;
        double spread = mad ? 1.6 : 1.1;
        Vec3 dir = flat(p.position().subtract(m.position()));
        double a0 = angleOf(dir);
        for (int i = 0; i < n; i++) {
            double a = a0 - spread / 2 + spread * i / (n - 1);
            Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a));
            Vec3 o = m.position().add(d.scale(2.5));
            RealmFx.send(level, RealmFx.LANE, o, o.add(d.scale(18)), hit + 2, 1.4F);
        }
        at(s, now + hit - 5, () -> sound(level, m.position(), WHOOSH, 2F, 0.9F));
        at(s, now + hit, () -> {
            sound(level, m.position(), AXE, 1.8F, 0.3F);
            shake(level, m.position(), 20F, 0.2F, 10);
            RealmFx.send(level, RealmFx.RING, m.position(), m.position(), 12, 5F);
            for (int i = 0; i < n; i++) {
                double a = a0 - spread / 2 + spread * i / (n - 1);
                blade(level, m, m.position().add(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5), a, false);
            }
        });
        if (mad) at(s, now + hit + 9, () -> {
            // a second fan, between the first's blades
            sound(level, m.position(), WHOOSH, 2F, 1.1F);
            for (int i = 0; i < n - 1; i++) {
                double a = a0 - spread / 2 + spread * (i + 0.5) / (n - 1);
                blade(level, m, m.position().add(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5), a, true);
            }
        });
        at(s, now + hit + (mad ? 18 : 12), () -> still(m, EntityNamelessGuardian.SHAKEGROUND_ATTACK_ANIMATION1));
    }

    // ------------------------------------------------------------------ rupture

    private static final int RUPTURE_HIT = 26, RUPTURE_RUN = 14;

    private static void rupture(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        int hit = RUPTURE_HIT - (mad ? 8 : 0);
        pin(m, s, now, hit + RUPTURE_RUN + 4);
        face(m, ps.get(0).position());
        // its own heaviest slam (both hands on the axe, at 26)
        play(m, EntityNamelessGuardian.SHAKEGROUND_ATTACK_ANIMATION3, RUPTURE_HIT - hit);
        sound(level, m.position(), POUNCE, 2F, 0.7F);
        List<Vec3> dirs = new ArrayList<>();
        for (ServerPlayer p : nearest(m, ps, 3)) {
            Vec3 d = flat(p.position().subtract(m.position()));
            dirs.add(d);
            if (mad) {
                dirs.add(d.yRot(0.45F));
                dirs.add(d.yRot(-0.45F));
            }
        }
        for (Vec3 d : dirs) {
            Vec3 o = m.position().add(d.scale(2));
            RealmFx.send(level, RealmFx.LANE, o, o.add(d.scale(RUPTURE_RUN * 2 - 2)), hit + 4, 2.4F);
        }
        at(s, now + hit, () -> {
            sound(level, m.position(), AXE, 2F, 0.25F);
            sound(level, m.position(), "minecraft:entity.generic.explode", 1.5F, 0.6F);
            shake(level, m.position(), 24F, 0.3F, 16);
        });
        Set<UUID> hitSet = new HashSet<>();
        for (int i = 0; i < RUPTURE_RUN; i++) {
            int dist = 2 + i * 2;
            at(s, now + hit + i, () -> {
                for (Vec3 d : dirs) wave(level, m, d, dist, 0.1, mad ? 3F : 2F, 0.8F, hitSet);
                if (dist % 8 == 2) sound(level, m.position().add(dirs.get(0).scale(dist)), STEP, 1.5F, 0.6F);
            });
        }
        at(s, now + hit + 12, () -> still(m, EntityNamelessGuardian.SHAKEGROUND_ATTACK_ANIMATION3));
    }

    // ------------------------------------------------------------------ hunting lunge

    private static final int LUNGE_RUN = 9;

    private static int lungeWind(boolean mad) {
        return mad ? 8 : 13;
    }

    private static void lunge(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = ps.stream().filter(q -> m.distanceToSqr(q) <= 22 * 22).max(Comparator.comparingDouble(m::distanceToSqr)).orElse(ps.get(0));
        int wind = lungeWind(mad);
        pin(m, s, now, wind + LUNGE_RUN + 10);
        double speed = mad ? 2.1 : 1.7;
        Vec3 dir = flat(p.position().subtract(m.position()));
        face(m, p.position());
        // its own pounce: the crouch, the spring, the landing
        play(m, EntityNamelessGuardian.POUNCE_ATTACK_ANIMATION1, 17 - wind);
        RealmFx.on(level, RealmFx.LOCK, p, wind + 2, 1);
        RealmFx.send(level, RealmFx.LANE, m.position(), m.position().add(dir.scale(speed * LUNGE_RUN + 2)), wind + 2, 3.2F);
        sound(level, m.position(), POUNCE, 2.5F, 1F);
        sound(level, p.position(), LOCK, 2F, 1F);
        Set<UUID> hit = new HashSet<>();
        boolean[] stopped = {false};
        at(s, now + wind, () -> {
            play(m, EntityNamelessGuardian.POUNCE_ATTACK_ANIMATION2, 0);
            sound(level, m.position(), WHOOSH, 2.5F, 0.8F);
        });
        for (long t = now + wind; t < now + wind + LUNGE_RUN; t++) {
            at(s, t, () -> {
                if (stopped[0]) return;
                m.move(MoverType.SELF, new Vec3(dir.x * speed, -0.5, dir.z * speed));
                face(m, m.position().add(dir));
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(1.2).move(dir.scale(0.8)),
                        v -> v != m && v.isAlive() && !m.isAlliedTo(v) && !(v instanceof Player pl && (pl.isCreative() || pl.isSpectator())))) {
                    if (!hit.add(v.getUUID())) continue;
                    if (strike(m, v, 1.1F, true)) knock(v, m.position().subtract(dir), 1.8, 0.6);
                    sound(level, v.position(), AXE, 1.5F, 0.6F);
                    shake(level, v.position(), 12F, 0.2F, 8);
                }
                if (m.horizontalCollision) {
                    stopped[0] = true;
                    shake(level, m.position(), 16F, 0.3F, 10);
                }
            });
        }
        at(s, now + wind + LUNGE_RUN, () -> {
            play(m, EntityNamelessGuardian.POUNCE_ATTACK_ANIMATION3, 0);
            sound(level, m.position(), STEP, 2F, 0.8F);
            RealmFx.send(level, RealmFx.RING, m.position(), m.position(), 12, 4.5F);
        });
        at(s, now + wind + LUNGE_RUN + 9, () -> still(m, EntityNamelessGuardian.POUNCE_ATTACK_ANIMATION3));
    }

    // ------------------------------------------------------------------ sky breaker

    private static final int LEAP_WIND = 12, LEAP_AIR = 18;

    /** A leap onto {@code p}: crouch {@code wind} ticks, an arc through the air, the floor bursting where it lands. */
    private static void leap(ServerLevel level, EntityNamelessGuardian m, State s, ServerPlayer p, long now, boolean mad, int wind) {
        pin(m, s, now, wind + LEAP_AIR + 16);
        face(m, p.position());
        // its own leap: the crouch (it springs at 12)
        play(m, EntityNamelessGuardian.LEAP_ANIMATION, LEAP_WIND - wind);
        Vec3 from = m.position();
        Vec3 land = Powers.floor(level, p.position().add(p.getDeltaMovement().scale(LEAP_AIR * 0.5)));
        double r = mad ? 7 : 6;
        RealmFx.send(level, RealmFx.DISC, land, land, wind + LEAP_AIR, (float) r);
        RealmFx.on(level, RealmFx.LOCK, p, wind + LEAP_AIR - 4, 1);
        sound(level, from, POUNCE, 2.5F, 0.8F);
        sound(level, p.position(), LOCK, 2F, 0.9F);
        double h = 5 + Math.min(4, from.distanceTo(land) * 0.25);
        at(s, now + wind, () -> {
            m.setNoGravity(true);
            m.getPersistentData().putBoolean(FLOAT, true);
            sound(level, m.position(), WHOOSH, 3F, 0.6F);
            shake(level, m.position(), 14F, 0.2F, 6);
        });
        for (int i = 1; i <= LEAP_AIR; i++) {
            double k = i / (double) LEAP_AIR;
            Vec3 want = from.lerp(land, k).add(0, 4 * h * k * (1 - k), 0);
            at(s, now + wind + i, () -> {
                m.move(MoverType.SELF, want.subtract(m.position()));
                m.setDeltaMovement(Vec3.ZERO);
                face(m, land.add(land.subtract(from)));
            });
        }
        at(s, now + wind + LEAP_AIR, () -> {
            m.setNoGravity(false);
            m.getPersistentData().remove(FLOAT);
            Vec3 c = m.position();
            // its own smash down on landing
            play(m, EntityNamelessGuardian.SMASH_DOWN_ANIMATION, 0);
            sound(level, c, AXE, 2.5F, 0.3F);
            sound(level, c, "minecraft:entity.generic.explode", 2F, 0.7F);
            shake(level, c, 30F, 0.45F, 18);
            RealmFx.send(level, RealmFx.RING, c, c, 14, (float) r + 1);
            for (LivingEntity v : foes(level, m, c, 2.8, 3)) if (strike(m, v, 1.3F, true)) knock(v, c, 1.6, 0.7);
            int n = mad ? 12 : 8;
            double off = level.random.nextDouble() * Math.PI;
            for (int i = 0; i < n; i++) {
                double a = off + i * Math.PI * 2 / n;
                blade(level, m, c.add(Math.cos(a) * 2.6, 0, Math.sin(a) * 2.6), a, true);
            }
        });
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            int dist = 2 + i * 2;
            at(s, now + wind + LEAP_AIR + 1 + i, () -> wave(level, m, Vec3.directionFromRotation(0, m.yBodyRot), dist, 2, mad ? 3F : 2F, 0.6F, hit));
        }
        at(s, now + wind + LEAP_AIR + 14, () -> still(m, EntityNamelessGuardian.SMASH_DOWN_ANIMATION));
    }

    // ------------------------------------------------------------------ searing sweep

    private static final int LASER_CHARGE = 20, SWEEP_RUN = 36, STORM_RUN = 56;

    /**
     * Its own eye laser (EEEAB's guardian laser, its own damage), aimed by turning its head: it follows where the head points. It
     * charges 20 ticks (the laser's own), then fires for {@code run}.
     */
    private static void laser(ServerLevel level, EntityNamelessGuardian m, int run) {
        Vec3 eye = m.position().add(0, m.getBbHeight() * 0.8, 0);
        EntityGuardianLaser l = new EntityGuardianLaser(level, m, eye.x, eye.y, eye.z, run);
        l.setDamage((float) (m.getAttributeValue(Attributes.ATTACK_DAMAGE) / 3.0));
        OUR_LASERS.add(l);
        level.addFreshEntity(l);
        play(m, EntityNamelessGuardian.LASER_ANIMATION, 0);
        sound(level, m.position(), WHINE, 2F, 3.5F);
    }

    /** Its head (and the laser with it) on {@code yaw}, pitched {@code pitch} (degrees, down positive). */
    private static void aim(EntityNamelessGuardian m, float yaw, float pitch) {
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
        m.setYBodyRot(yaw);
        m.setYRot(yaw);
        m.setXRot(pitch);
    }

    private static float pitchTo(EntityNamelessGuardian m, Vec3 at) {
        Vec3 eye = m.position().add(0, m.getBbHeight() * 0.8, 0);
        Vec3 d = at.subtract(eye);
        return (float) (-Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
    }

    private static void sweep(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        int run = mad ? SWEEP_RUN * 2 : SWEEP_RUN;
        pin(m, s, now, LASER_CHARGE + run + 4);
        face(m, p.position());
        laser(level, m, run);
        RealmFx.on(level, RealmFx.LOCK, p, LASER_CHARGE, 1);
        sound(level, p.position(), LOCK, 2F, 0.9F);
        Vec3 aimAt = p.position().add(0, p.getBbHeight() * 0.5, 0);
        float yaw0 = yawTo(m.position(), aimAt);
        float side = level.random.nextBoolean() ? 1F : -1F;
        for (int i = 0; i < LASER_CHARGE; i++) at(s, now + i, () -> aim(m, yawTo(m.position(), p.position()), pitchTo(m, p.position().add(0, p.getBbHeight() * 0.5, 0))));
        at(s, now + LASER_CHARGE, () -> {
            sound(level, m.position(), LASER, 2F, 1F);
            shake(level, m.position(), 18F, 0.12F, run);
        });
        for (int i = 0; i < run; i++) {
            int tt = i;
            at(s, now + LASER_CHARGE + i, () -> {
                // from one side of where you stood across to the other (and back, mad)
                float k = tt / (float) SWEEP_RUN;
                float sw = k <= 1 ? (k * 2 - 1) : (1 - (k - 1)) * 2 - 1;
                aim(m, yaw0 + side * 38F * sw, pitchTo(m, aimAt));
            });
        }
        at(s, now + LASER_CHARGE + run - 6, () -> sound(level, m.position(), WHINE_END, 2F, 2.5F));
        at(s, now + LASER_CHARGE + run + 2, () -> still(m, EntityNamelessGuardian.LASER_ANIMATION));
    }

    // ------------------------------------------------------------------ thousand edges (mad)

    private static final int EDGES_HIT = 22;

    private static void edges(ServerLevel level, EntityNamelessGuardian m, State s, long now) {
        pin(m, s, now, EDGES_HIT + 24);
        Vec3 c = m.position();
        // its own lobbed smash (the ground breaks all round it at 22)
        play(m, EntityNamelessGuardian.SMASHATTACK_ANIMATION, 0);
        RealmFx.send(level, RealmFx.CHARGE, m, core(m), new Vec3(0.8, 2.6, 0), EDGES_HIT, 1.6F);
        RealmFx.send(level, RealmFx.DISC, c, c, EDGES_HIT, 9F);
        sound(level, c, WHINE, 2.5F, 2F);
        sound(level, c, CREAK, 2F, 0.6F);
        double off = level.random.nextDouble() * Math.PI;
        for (int ring = 0; ring < 3; ring++) {
            int n = 8 + ring * 4;
            int rr = ring;
            at(s, now + EDGES_HIT + ring * 6L, () -> {
                sound(level, c, WHOOSH, 2.5F, 0.8F + rr * 0.15F);
                sound(level, c, AXE, 1.5F, 0.3F + rr * 0.1F);
                shake(level, c, 22F, 0.25F, 8);
                RealmFx.send(level, RealmFx.RING, c, c, 12, 6F + rr * 2);
                for (int i = 0; i < n; i++) {
                    double a = off + rr * Math.PI / n + i * Math.PI * 2 / n;
                    blade(level, m, c.add(Math.cos(a) * 3, 0, Math.sin(a) * 3), a, rr > 0);
                }
            });
        }
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            int dist = 2 + i * 2;
            at(s, now + EDGES_HIT + i, () -> wave(level, m, Vec3.directionFromRotation(0, m.yBodyRot), dist, 2, 3F, 0.6F, hit));
        }
        at(s, now + EDGES_HIT + 18, () -> still(m, EntityNamelessGuardian.SMASHATTACK_ANIMATION));
    }

    // ------------------------------------------------------------------ eye of the storm (mad)

    private static void storm(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        pin(m, s, now, LASER_CHARGE + STORM_RUN + 4);
        Vec3 c = m.position();
        // the beam down on the floor where you stand, turned all the way round; it starts behind you
        float pitch = Mth.clamp(pitchTo(m, p.position()), 8F, 40F);
        float yaw0 = yawTo(c, p.position()) + 180F;
        float side = level.random.nextBoolean() ? 1F : -1F;
        aim(m, yaw0, pitch);
        laser(level, m, STORM_RUN);
        double reach = (m.getBbHeight() * 0.8) / Math.tan(Math.toRadians(pitch));
        RealmFx.send(level, RealmFx.RING, c, c, LASER_CHARGE, (float) Math.min(30, reach));
        RealmFx.send(level, RealmFx.DISC, c, c, LASER_CHARGE + STORM_RUN, (float) Math.min(30, reach + 1.5));
        sound(level, c, CREAK, 2.5F, 0.7F);
        for (int i = 0; i < LASER_CHARGE; i++) at(s, now + i, () -> aim(m, yaw0, pitch));
        at(s, now + LASER_CHARGE, () -> {
            sound(level, c, LASER, 2.5F, 0.8F);
            shake(level, c, 22F, 0.15F, STORM_RUN);
        });
        for (int i = 0; i < STORM_RUN; i++) {
            int tt = i;
            at(s, now + LASER_CHARGE + i, () -> {
                float k = tt / (float) (STORM_RUN - 1);
                aim(m, yaw0 + side * 360F * k * k * (3 - 2 * k), pitch);
                if (tt % 14 == 0) sound(level, c, STEP, 1.6F, 0.7F);
            });
        }
        at(s, now + LASER_CHARGE + STORM_RUN - 6, () -> sound(level, c, WHINE_END, 2F, 2.5F));
        at(s, now + LASER_CHARGE + STORM_RUN + 2, () -> still(m, EntityNamelessGuardian.LASER_ANIMATION));
    }

    // ------------------------------------------------------------------ falling sky (mad)

    private static void sky(ServerLevel level, EntityNamelessGuardian m, State s, List<ServerPlayer> ps, long now) {
        long at = now;
        int wind = LEAP_WIND / 2;
        for (int i = 0; i < 3; i++) {
            int k = i;
            at(s, at, () -> {
                List<ServerPlayer> live = players(level, m);
                if (live.isEmpty()) return;
                // each of you in turn, furthest first
                live.sort(Comparator.comparingDouble(q -> -m.distanceToSqr(q)));
                leap(level, m, s, live.get(k % live.size()), level.getGameTime(), true, wind);
            });
            at += wind + LEAP_AIR + 8;
        }
    }
}
