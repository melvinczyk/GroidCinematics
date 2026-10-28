package com.groid.cinematics.compat.ydtwo.twisted;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.armor.power.Powers;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Twisted Warden made a real threat. It <b>only hunts players</b> (anything else that would draw its attention is refused), it never
 * loses them (the nearest within 96 blocks, seen or not), it is faster, and its own skills come back sooner. Its reach was short and its
 * area small, so its own blows are backed up here: the swipes strike on out to {@value #SWIPE_REACH} blocks and wide round it, the spin
 * pulls in and strikes out to {@value #SPIN_REACH}, the sonic boom is flanked by two more, and the roar strikes everything within
 * {@value #ROAR_REACH}. Between its own skills it runs <b>combos</b> of seven moves of ours, each shown before it lands (drawn with
 * the mods' soul and shockwave art through {@link TwistedFx}, no particles):
 * <ul>
 * <li><b>Pounce</b>: it crouches and leaps at where you stand, a mark on the floor closing; it lands with a shock ring across the
 * ground.</li>
 * <li><b>Rampage</b>: a lane on the floor to you, then it charges down it, steering after you, and finishes with a double swipe.</li>
 * <li><b>Soul Shriek</b>: a cone drawn on the floor, then a shriek that strikes, throws and blinds everything in it; twice.</li>
 * <li><b>Seismic Quake</b>: three stamps, three waves racing out across the floor; jump them.</li>
 * <li><b>Tendril Lash</b>: lanes at each of you, then columns of souls erupting down them one after another.</li>
 * <li><b>Sonic Barrage</b>: it draws breath, then three salvos of sonic beams at each of you in turn.</li>
 * <li><b>Soul Pull</b>: everything within its reach dragged in toward its maw, then a crushing release and its own swipe.</li>
 * </ul>
 * Below half its health it is enraged: faster, harder, combos of three, shorter rests. While a move of ours runs it has no AI of its
 * own ("pinned"); it can still be hurt.
 */
public final class TwistedFight {
    private static final String PIN = "GroidTwistedPin";
    private static final UUID SPEED = UUID.fromString("7c1d3b52-8a44-4f0e-9b6a-3e0f5d2c8a31"), RAGE_SPEED = UUID.fromString("7c1d3b52-8a44-4f0e-9b6a-3e0f5d2c8a32"),
            RAGE_ATTACK = UUID.fromString("7c1d3b52-8a44-4f0e-9b6a-3e0f5d2c8a33"), FOLLOW = UUID.fromString("7c1d3b52-8a44-4f0e-9b6a-3e0f5d2c8a34");
    private static final double RANGE = 96;
    /** How far its own blows now reach (it was 9, 7 and 10). */
    public static final double SWIPE_REACH = 15, SPIN_REACH = 15, ROAR_REACH = 20;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next = -1, pinUntil, busyUntil, spinPulse;
        int last = -1;
        boolean boomSeen;
    }

    private static final Map<TwistedWardenEntity, State> STATES = new WeakHashMap<>();

    public enum Move { POUNCE, RAMPAGE, SHRIEK, QUAKE, LASH, BARRAGE, PULL }

    /** Our clips on its body ({@code client.TwistedClips}, same order): made in Blockbench for these moves. */
    public enum Clip { POUNCE, RAMPAGE, SHRIEK, QUAKE, LASH, BARRAGE, PULL }

    private static final Move[][] COMBOS = {
            {Move.RAMPAGE}, {Move.SHRIEK, Move.POUNCE}, {Move.LASH}, {Move.PULL, Move.QUAKE}, {Move.BARRAGE}, {Move.POUNCE, Move.LASH}, {Move.QUAKE, Move.RAMPAGE}};
    private static final Move[][] COMBOS_RAGE = {
            {Move.POUNCE, Move.RAMPAGE, Move.QUAKE}, {Move.SHRIEK, Move.BARRAGE, Move.POUNCE}, {Move.LASH, Move.PULL, Move.QUAKE}, {Move.RAMPAGE, Move.RAMPAGE, Move.SHRIEK},
            {Move.BARRAGE, Move.LASH, Move.POUNCE}, {Move.PULL, Move.QUAKE, Move.RAMPAGE}, {Move.POUNCE, Move.POUNCE, Move.QUAKE}, {Move.LASH, Move.BARRAGE, Move.SHRIEK, Move.PULL}};

    private static final String SONIC_BOOM = "minecraft:entity.warden.sonic_boom", SONIC_CHARGE = "minecraft:entity.warden.sonic_charge", ROAR = "minecraft:entity.warden.roar",
            IMPACT = "minecraft:entity.warden.attack_impact", HEART = "minecraft:entity.warden.heartbeat", ANGRY = "minecraft:entity.warden.angry",
            TENDRILS = "minecraft:entity.warden.tendril_clicks", EMERGE = "minecraft:entity.warden.emerge", DIG = "minecraft:entity.warden.dig",
            WIND = "ydtwo:twisted_warden.soul_wind", WHISPER = "ydtwo:twisted_warden.soul_whispers", ECHO = "ydtwo:twisted_warden.soul_echoes",
            MOUTH = "ydtwo:twisted_warden.mouth_open", SPIN = "ydtwo:twisted_warden.spin";

    /** How long the blast of its sonic boom lasts: what a beam we draw of it is sent for. */
    private static final int BOOM_TICKS = TwistedWardenEntity.SONIC_BOOM_BLAST_END_TICK - TwistedWardenEntity.SONIC_BOOM_BLAST_START_TICK;

    private static Field swipeCd, sonicCd, spinCd, roarCd, vomitCd, gapTicks, boomFired;

    static {
        try {
            swipeCd = field("swipeCooldown");
            sonicCd = field("sonicBoomCooldown");
            spinCd = field("spinAttackCooldown");
            roarCd = field("roarCooldown");
            vomitCd = field("vomitCooldown");
            gapTicks = field("specialAbilityGapTicks");
            boomFired = field("sonicBoomFired");
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.warn("[twisted] could not reach its cooldowns (its skills keep their own pace): {}", ex.toString());
        }
    }

    private static Field field(String name) throws NoSuchFieldException {
        Field f = TwistedWardenEntity.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private TwistedFight() {}

    // ------------------------------------------------------------------ hunting players only

    /** Nothing but a player is ever its target. */
    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof TwistedWardenEntity) || event.getNewTarget() == null || !CineConfig.on(CineConfig.TWISTED_WARDEN_FIGHT)) return;
        if (!(event.getNewTarget() instanceof ServerPlayer p) || !prey(p)) event.setCanceled(true);
    }

    private static boolean prey(ServerPlayer p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        // a pin that never ended (server stopped mid-move): let it go
        if (event.getEntity() instanceof TwistedWardenEntity m && event.getLevel() instanceof ServerLevel) {
            unpin(m);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        for (TwistedWardenEntity m : TwistedDirector.tracked()) {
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
            if (TwistedDirector.held(m) || m.isDormantBeforeIntro() || m.isIntroActive() || m.isDeathSequenceActive()) {
                if (s != null) {
                    s.tasks.clear();
                    s.busyUntil = 0;
                    s.next = now + 60;
                    unpin(m);
                }
                continue;
            }
            if (!CineConfig.on(CineConfig.TWISTED_WARDEN_FIGHT)) continue;
            if (s == null) STATES.put(m, s = new State());
            if (s.next < 0) s.next = now + 50;
            empower(m);
            hunt(level, m);
            quicken(m);
            reach(level, m, s, now);
            if (now < s.next || now < s.busyUntil || !ready(m)) continue;
            if (players(level, m).isEmpty()) continue;
            combo(level, m, s, now);
        }
    }

    private static boolean enraged(TwistedWardenEntity m) {
        return m.getHealth() < m.getMaxHealth() * 0.5F;
    }

    /** Faster, with a longer nose; enraged, faster again and harder. Permanent modifiers, once each. */
    private static void empower(TwistedWardenEntity m) {
        mod(m.getAttribute(Attributes.MOVEMENT_SPEED), SPEED, 0.3, AttributeModifier.Operation.MULTIPLY_BASE, true);
        mod(m.getAttribute(Attributes.FOLLOW_RANGE), FOLLOW, 64, AttributeModifier.Operation.ADDITION, true);
        boolean mad = enraged(m);
        mod(m.getAttribute(Attributes.MOVEMENT_SPEED), RAGE_SPEED, 0.25, AttributeModifier.Operation.MULTIPLY_BASE, mad);
        mod(m.getAttribute(Attributes.ATTACK_DAMAGE), RAGE_ATTACK, 0.3, AttributeModifier.Operation.MULTIPLY_BASE, mad);
    }

    private static void mod(AttributeInstance a, UUID id, double amount, AttributeModifier.Operation op, boolean on) {
        if (a == null) return;
        boolean has = a.getModifier(id) != null;
        if (on && !has) a.addPermanentModifier(new AttributeModifier(id, "Groid twisted warden", amount, op));
        else if (!on && has) a.removeModifier(id);
    }

    /** The nearest player, seen or not, is its target; nothing else ever is. */
    private static void hunt(ServerLevel level, TwistedWardenEntity m) {
        LivingEntity t = m.getTarget();
        if (t instanceof ServerPlayer p && prey(p) && m.distanceToSqr(p) < RANGE * RANGE) return;
        ServerPlayer best = null;
        for (ServerPlayer p : players(level, m)) if (best == null || m.distanceToSqr(p) < m.distanceToSqr(best)) best = p;
        m.setTarget(best);
    }

    /** Its skills back sooner: the gaps between its own, and its own cooldowns, capped. */
    private static void quicken(TwistedWardenEntity m) {
        boolean mad = enraged(m);
        cap(m, swipeCd, 2);
        cap(m, gapTicks, mad ? 14 : 28);
        cap(m, sonicCd, mad ? 70 : 110);
        cap(m, spinCd, mad ? 80 : 130);
        cap(m, vomitCd, mad ? 120 : 200);
        cap(m, roarCd, mad ? 220 : 320);
    }

    private static void cap(TwistedWardenEntity m, Field f, int max) {
        if (f == null) return;
        try {
            if (f.getInt(m) > max) f.setInt(m, max);
        } catch (IllegalAccessException ignored) {
            // the mod changed under us: its own pace
        }
    }

    /** Free to start: on the floor, between its own actions, not pinned already. */
    private static boolean ready(TwistedWardenEntity m) {
        return !m.isDoingAction() && m.onGround() && !m.getPersistentData().contains(PIN) && !m.isPreTurning();
    }

    // ------------------------------------------------------------------ its own blows, reaching further

    /** What its own skills strike now they run: the swipes out to 15, the spin in to 15 and pulling, the boom flanked, the roar striking. */
    private static void reach(ServerLevel level, TwistedWardenEntity m, State s, long now) {
        int id = m.getActionId(), t = m.getActionTick();
        if (id == TwistedWardenEntity.ACTION_SWIPE_ONE && (t == TwistedWardenEntity.SWIPE_ONE_FIRST_START_TICK + 1 || t == TwistedWardenEntity.SWIPE_ONE_SECOND_START_TICK + 1)) swipe(level, m);
        else if (id == TwistedWardenEntity.ACTION_SWIPE_TWO && (t == TwistedWardenEntity.SWIPE_TWO_FIRST_START_TICK + 1 || t == TwistedWardenEntity.SWIPE_TWO_SECOND_START_TICK + 1)) swipe(level, m);
        else if (id == TwistedWardenEntity.ACTION_SPIN_ATTACK && m.isSpinLoopActive() && now >= s.spinPulse) {
            s.spinPulse = now + 10;
            spin(level, m);
        } else if (id == TwistedWardenEntity.ACTION_ROAR && t == TwistedWardenEntity.ROAR_EFFECT_START_TICK) roar(level, m);
        boolean fired = false;
        if (boomFired != null && id == TwistedWardenEntity.ACTION_SONIC_BOOM) {
            try {
                fired = boomFired.getBoolean(m);
            } catch (IllegalAccessException ignored) {
                // its own boom only
            }
        }
        if (fired && !s.boomSeen) flank(level, m);
        s.boomSeen = fired;
    }

    /** Past its own swipe's cone (16 degrees, 9 blocks): everything within 15 blocks and 70 degrees of where it faces. */
    private static void swipe(ServerLevel level, TwistedWardenEntity m) {
        Vec3 fwd = m.getBodyForwardFlat();
        Vec3 mouth = m.position().add(fwd.scale(3));
        TwistedFx.send(level, TwistedFx.RING, m.position(), m.position(), 12, 6F);
        sound(level, m.position(), IMPACT, 4F, 0.7F);
        for (ServerPlayer p : players(level, m)) {
            Vec3 d = p.position().subtract(m.position());
            double dist = d.horizontalDistance();
            if (dist > SWIPE_REACH || Math.abs(d.y) > 9 || dist < 0.5) continue;
            double ang = Math.toDegrees(Math.acos(Mth.clamp(fwd.dot(new Vec3(d.x, 0, d.z).normalize()), -1, 1)));
            if (ang > 70 || (dist <= 9 && ang <= 16)) continue;
            if (strike(m, p, 1.5F)) knock(p, mouth.subtract(fwd), 1.9, 0.7);
        }
    }

    /** Its spin strikes only 7 blocks round it: out to 15, the rest dragged in toward it, a ring racing out. */
    private static void spin(ServerLevel level, TwistedWardenEntity m) {
        TwistedFx.send(level, TwistedFx.RING, m.position(), m.position(), 14, (float) SPIN_REACH);
        sound(level, m.position(), WIND, 4F, 1.1F);
        for (ServerPlayer p : players(level, m)) {
            Vec3 d = p.position().subtract(m.position());
            double dist = d.horizontalDistance();
            if (dist <= 7 || dist > SPIN_REACH || Math.abs(d.y) > 10) continue;
            if (strike(m, p, 0.9F)) p.setDeltaMovement(p.getDeltaMovement().add(-d.x / dist * 0.9, 0.35, -d.z / dist * 0.9));
            p.hurtMarked = true;
        }
    }

    /** Its sonic boom goes down one line, drawn twice as big (its own beam, scaled by the client): that line strikes as wide, and two more, 24 degrees either side, drawn with a copy of its blast, alongside. */
    private static void flank(ServerLevel level, TwistedWardenEntity m) {
        Vec3 dir = m.getSonicBoomDirection();
        if (dir == null || dir.lengthSqr() < 1e-4) return;
        dir = dir.normalize();
        Vec3 from = m.getMouthVisualOrigin(1F);
        double len = 45 * TwistedFx.BOOM_SCALE, width = 2.5 * TwistedFx.BOOM_SCALE;
        for (int sgn = -1; sgn <= 1; sgn += 1) {
            double a = Math.toRadians(TwistedFx.FLANK_DEGREES * sgn);
            Vec3 d = new Vec3(dir.x * Math.cos(a) - dir.z * Math.sin(a), dir.y, dir.x * Math.sin(a) + dir.z * Math.cos(a)).normalize();
            beam(level, m, from, d, len, width, sgn == 0 ? 1F : 1.3F, true, sgn != 0);
        }
    }

    /** Its roar only darkens and weakens (10 blocks): the sound of it now strikes everything within 20. */
    private static void roar(ServerLevel level, TwistedWardenEntity m) {
        TwistedFx.send(level, TwistedFx.RING, m.position(), m.position(), 18, (float) ROAR_REACH);
        TwistedFx.send(level, TwistedFx.BURST, m.position().add(0, m.getBbHeight() * 0.5, 0), m.position(), 14, 8F);
        shake(level, m.position(), 40F, 0.35F, 16);
        for (ServerPlayer p : players(level, m)) {
            Vec3 d = p.position().subtract(m.position());
            double dist = d.horizontalDistance();
            if (dist > ROAR_REACH || Math.abs(d.y) > 12) continue;
            if (strike(m, p, 1.1F)) knock(p, m.position(), 2.2, 0.8);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false, true), m);
        }
    }

    // ------------------------------------------------------------------ combos

    /** A combo now ({@code /groid twisted combo} too). */
    public static void combo(ServerLevel level, TwistedWardenEntity m, long now) {
        combo(level, m, STATES.computeIfAbsent(m, k -> new State()), now);
    }

    private static void combo(ServerLevel level, TwistedWardenEntity m, State s, long now) {
        boolean mad = enraged(m);
        Move[][] pool = mad ? COMBOS_RAGE : COMBOS;
        int pick;
        do pick = level.random.nextInt(pool.length); while (pick == s.last && pool.length > 1);
        s.last = pick;
        long at = now;
        for (Move mv : pool[pick]) {
            long when = at;
            at += duration(mv, mad) + (mad ? 4 : 8);
            s.tasks.add(new Task(when, () -> run(level, m, s, mv, level.getGameTime())));
        }
        s.busyUntil = at;
        s.next = at + (mad ? 18 : 40) + level.random.nextInt(mad ? 20 : 30);
    }

    /** One move now ({@code /groid twisted move <name>} too). */
    public static void start(ServerLevel level, TwistedWardenEntity m, Move move, long now) {
        State s = STATES.computeIfAbsent(m, k -> new State());
        s.busyUntil = now + duration(move, enraged(m));
        run(level, m, s, move, now);
    }

    private static int duration(Move mv, boolean mad) {
        return switch (mv) {
            case POUNCE -> POUNCE_WIND + POUNCE_AIR + 16;
            case RAMPAGE -> RAMP_WIND + RAMP_RUN + 22;
            case SHRIEK -> SHRIEK_WIND + 34;
            case QUAKE -> 16 * 3 + 12;
            case LASH -> (mad ? 14 : 18) + 40;
            case BARRAGE -> BARRAGE_CHARGE + 10 * 3 + 12;
            case PULL -> PULL_RUN + 26;
        };
    }

    private static void run(ServerLevel level, TwistedWardenEntity m, State s, Move mv, long now) {
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty() || !m.isAlive()) return;
        boolean mad = enraged(m);
        switch (mv) {
            case POUNCE -> pounce(level, m, s, ps, now, mad);
            case RAMPAGE -> rampage(level, m, s, ps, now, mad);
            case SHRIEK -> shriek(level, m, s, ps, now, mad);
            case QUAKE -> quake(level, m, s, now, mad);
            case LASH -> lash(level, m, s, ps, now, mad);
            case BARRAGE -> barrage(level, m, s, ps, now, mad);
            case PULL -> pull(level, m, s, ps, now, mad);
        }
    }

    private static List<ServerPlayer> players(ServerLevel level, TwistedWardenEntity m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE, 40, RANGE), TwistedFight::prey);
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ helpers

    /** Its blow, {@code mult} of its live attack damage, dealt by it (armor applies; iframes do not shield you from a second move of ours). */
    private static boolean strike(TwistedWardenEntity m, LivingEntity v, float mult) {
        float dmg = (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult;
        v.invulnerableTime = 0;
        return v.hurt(m.damageSources().mobAttack(m), dmg);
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

    /** One of our clips on it, {@code skip} ticks in (a faster telegraph starts it further along). */
    private static void clip(ServerLevel level, TwistedWardenEntity m, Clip c, int skip) {
        TwistedFx.send(level, TwistedFx.ANIM, m, m.position(), new Vec3(skip, 0, 0), 1, c.ordinal());
    }

    /** No AI of its own for {@code ticks}: it does our move, not its own (it can still be hurt). */
    private static void pin(TwistedWardenEntity m, State s, long now, int ticks) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(PIN)) {
            tag.putBoolean(PIN, m.isNoAi());
            m.setNoAi(true);
            m.getNavigation().stop();
        }
        s.pinUntil = Math.max(s.pinUntil, now + ticks);
    }

    private static void unpin(TwistedWardenEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(PIN)) return;
        m.setNoAi(tag.getBoolean(PIN));
        tag.remove(PIN);
    }

    private static void face(TwistedWardenEntity m, Vec3 at) {
        Vec3 d = at.subtract(m.position());
        if (d.horizontalDistanceSqr() < 1e-4) return;
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    /** A point on its body: {@code fwd} ahead, {@code up} high, {@code right} to its right. */
    private static Vec3 onBody(TwistedWardenEntity m, double fwd, double up, double right) {
        Vec3 f = Vec3.directionFromRotation(0, m.yBodyRot);
        return m.position().add(f.scale(fwd)).add(0, up, 0).add(new Vec3(-f.z, 0, f.x).scale(right));
    }

    private static Vec3 mouth(TwistedWardenEntity m) {
        return onBody(m, m.getBbWidth() * 0.45, m.getBbHeight() * 0.7, 0);
    }

    private static void shake(ServerLevel level, Vec3 at, float r, float mag, int ticks) {
        Powers.shake(level, at, r, mag, ticks);
    }

    private static List<ServerPlayer> nearest(TwistedWardenEntity m, List<ServerPlayer> ps, int n) {
        List<ServerPlayer> l = new ArrayList<>(ps);
        l.sort(Comparator.comparingDouble(m::distanceToSqr));
        return l.subList(0, Math.min(n, l.size()));
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    /** A sonic beam from {@code from} along {@code dir}: stopped by the first wall, striking players within {@code width} of its line ({@code draw}: our own drawing of it, else the mod's own is on screen). */
    private static void beam(ServerLevel level, TwistedWardenEntity m, Vec3 from, Vec3 dir, double len, double width, float mult, boolean knock, boolean draw) {
        Vec3 far = from.add(dir.scale(len));
        HitResult hr = level.clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        Vec3 end = hr.getType() == HitResult.Type.MISS ? far : hr.getLocation();
        if (draw) TwistedFx.send(level, TwistedFx.BEAM, m, from, end, BOOM_TICKS, (float) width);
        if (mult != 1F || draw) sound(level, from, SONIC_BOOM, 4F, 0.9F);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(from, end).inflate(width + 1), TwistedFight::prey)) {
            Vec3 c = p.position().add(0, p.getBbHeight() * 0.5, 0);
            if (distToSegment(c, from, end) > width + p.getBbWidth() * 0.5) continue;
            if (strike(m, p, mult) && knock) knock(p, from, 1.6, 0.5);
        }
    }

    // ------------------------------------------------------------------ pounce

    private static final int POUNCE_WIND = 14, POUNCE_AIR = 20;

    private static void pounce(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        pin(m, s, now, POUNCE_WIND + POUNCE_AIR + 6);
        face(m, p.position());
        clip(level, m, Clip.POUNCE, 0);
        Vec3[] mark = {p.position()};
        TwistedFx.on(level, TwistedFx.LOCK, p, POUNCE_WIND, 1);
        sound(level, m.position(), ANGRY, 4F, 0.7F);
        sound(level, m.position(), WIND, 3F, 0.8F);
        // while it crouches the mark follows them a little, then sets
        for (int i = 0; i < POUNCE_WIND - 3; i++) {
            at(s, now + i, () -> {
                mark[0] = mark[0].lerp(p.position(), 0.35);
                face(m, mark[0]);
            });
        }
        Vec3[] start = {null};
        at(s, now + POUNCE_WIND, () -> {
            start[0] = m.position();
            sound(level, m.position(), EMERGE, 4F, 0.8F);
            sound(level, m.position(), IMPACT, 3F, 0.6F);
            TwistedFx.send(level, TwistedFx.BURST, m.position().add(0, 1, 0), m.position(), 10, 6F);
            shake(level, m.position(), 30F, 0.3F, 8);
        });
        for (int i = 0; i < POUNCE_AIR; i++) {
            int k = i;
            at(s, now + POUNCE_WIND + i, () -> {
                if (start[0] == null) return;
                double t0 = k / (double) POUNCE_AIR, t1 = (k + 1) / (double) POUNCE_AIR, h = 9;
                Vec3 a = start[0].add(mark[0].subtract(start[0]).scale(t0)).add(0, 4 * h * t0 * (1 - t0), 0);
                Vec3 b = start[0].add(mark[0].subtract(start[0]).scale(t1)).add(0, 4 * h * t1 * (1 - t1), 0);
                m.setDeltaMovement(Vec3.ZERO);
                m.move(MoverType.SELF, b.subtract(a));
                face(m, mark[0]);
            });
        }
        at(s, now + POUNCE_WIND + POUNCE_AIR, () -> {
            Vec3 c = m.position();
            double reach = mad ? 16 : 13;
            sound(level, c, IMPACT, 5F, 0.6F);
            sound(level, c, ROAR, 3F, 1.2F);
            TwistedFx.send(level, TwistedFx.RING, c, c, 16, (float) reach);
            TwistedFx.send(level, TwistedFx.CRACK, c, c, 40, (float) reach * 0.7F);
            TwistedFx.send(level, TwistedFx.BURST, c.add(0, 1.5, 0), c, 14, 10F);
            shake(level, c, 50F, 0.6F, 18);
            for (ServerPlayer v : players(level, m)) {
                Vec3 d = v.position().subtract(c);
                double dist = d.horizontalDistance();
                if (dist > reach || Math.abs(d.y) > 10) continue;
                float mult = (float) (2.4 - 1.4 * dist / reach);
                if (strike(m, v, mult)) knock(v, c, 2.0 - dist / reach, 0.9);
            }
        });
    }

    // ------------------------------------------------------------------ rampage

    private static final int RAMP_WIND = 12, RAMP_RUN = 24;

    private static void rampage(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        pin(m, s, now, RAMP_WIND + RAMP_RUN + 24);
        double speed = mad ? 1.5 : 1.25;
        Vec3[] dir = {flat(p.position().subtract(m.position()))};
        face(m, p.position());
        clip(level, m, Clip.RAMPAGE, 0);
        TwistedFx.on(level, TwistedFx.LOCK, p, RAMP_WIND + 2, 1);
        sound(level, m.position(), ANGRY, 4F, 0.6F);
        sound(level, p.position(), TENDRILS, 3F, 0.8F);
        Set<UUID> hit = new HashSet<>();
        boolean[] stopped = {false};
        for (int i = 0; i < RAMP_WIND; i++) {
            at(s, now + i, () -> face(m, m.position().add(flat(p.position().subtract(m.position())))));
        }
        at(s, now + RAMP_WIND, () -> {
            sound(level, m.position(), ROAR, 5F, 0.9F);
            sound(level, m.position(), WIND, 3F, 0.7F);
            dir[0] = flat(p.position().subtract(m.position()));
        });
        for (int i = 0; i < RAMP_RUN; i++) {
            int k = i;
            at(s, now + RAMP_WIND + i, () -> {
                if (stopped[0]) return;
                // it steers after them as it runs, a few degrees a tick
                Vec3 want = flat(p.position().subtract(m.position()));
                dir[0] = flat(dir[0].scale(0.82).add(want.scale(0.18)));
                m.move(MoverType.SELF, new Vec3(dir[0].x * speed, -0.5, dir[0].z * speed));
                face(m, m.position().add(dir[0]));
                if (k % 4 == 0) {
                    sound(level, m.position(), IMPACT, 2.5F, 0.6F + k * 0.01F);
                    TwistedFx.send(level, TwistedFx.BURST, m.position().add(0, 0.6, 0), m.position(), 8, 4F);
                    shake(level, m.position(), 24F, 0.15F, 5);
                }
                for (ServerPlayer v : level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(2.2).move(dir[0].scale(1.5)), TwistedFight::prey)) {
                    if (!hit.add(v.getUUID())) continue;
                    if (strike(m, v, 1.6F)) knock(v, m.position().subtract(dir[0]), 2.4, 0.7);
                    sound(level, v.position(), IMPACT, 4F, 0.8F);
                    TwistedFx.send(level, TwistedFx.BURST, v.position().add(0, 1, 0), v.position(), 10, 5F);
                }
                if (m.horizontalCollision) {
                    stopped[0] = true;
                    shake(level, m.position(), 40F, 0.4F, 12);
                    sound(level, m.position(), IMPACT, 5F, 0.5F);
                }
            });
        }
        // the finish: a double swipe, the wide one
        at(s, now + RAMP_WIND + RAMP_RUN + 2, () -> {
            Vec3 f = flat(p.position().subtract(m.position()));
            face(m, m.position().add(f));
            TwistedFx.send(level, TwistedFx.RING, m.position(), m.position(), 12, 8F);
            sound(level, m.position(), IMPACT, 5F, 0.7F);
            for (ServerPlayer v : players(level, m)) {
                Vec3 d = v.position().subtract(m.position());
                double dist = d.horizontalDistance();
                if (dist > 12 || dist < 0.5 || Math.abs(d.y) > 8) continue;
                if (Math.toDegrees(Math.acos(Mth.clamp(f.dot(new Vec3(d.x, 0, d.z).normalize()), -1, 1))) > 80) continue;
                if (strike(m, v, 1.7F)) knock(v, m.position().subtract(f), 2.2, 0.8);
            }
        });
    }

    // ------------------------------------------------------------------ soul shriek

    private static final int SHRIEK_WIND = 22;

    private static void shriek(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        pin(m, s, now, SHRIEK_WIND + 40);
        face(m, p.position());
        clip(level, m, Clip.SHRIEK, 0);
        double reach = mad ? 34 : 28;
        TwistedFx.send(level, TwistedFx.CHARGE, m, mouth(m), new Vec3(m.getBbWidth() * 0.45, m.getBbHeight() * 0.7, 0), SHRIEK_WIND, 5F);
        sound(level, m.position(), SONIC_CHARGE, 5F, 0.7F);
        sound(level, m.position(), MOUTH, 4F, 0.9F);
        for (int i = 0; i < SHRIEK_WIND; i++) at(s, now + i, () -> face(m, p.position()));
        for (int shout = 0; shout < 2; shout++) {
            long when = now + SHRIEK_WIND + shout * 14L;
            at(s, when, () -> {
                Vec3 f = flat(m.getBodyForwardFlat());
                Vec3 from = mouth(m);
                sound(level, from, ROAR, 6F, 0.8F);
                sound(level, from, ECHO, 4F, 1F);
                shake(level, m.position(), 50F, 0.45F, 14);
                TwistedFx.send(level, TwistedFx.RING, m.position(), m.position(), 14, 10F);
                TwistedFx.send(level, TwistedFx.BEAM, m, from, from.add(f.scale(reach)), BOOM_TICKS, 6F);
                TwistedFx.send(level, TwistedFx.BURST, from, from, 10, 8F);
                for (ServerPlayer v : players(level, m)) {
                    Vec3 d = v.position().subtract(m.position());
                    double dist = d.horizontalDistance();
                    if (dist > reach || dist < 0.5 || Math.abs(d.y) > 14) continue;
                    if (Math.toDegrees(Math.acos(Mth.clamp(f.dot(new Vec3(d.x, 0, d.z).normalize()), -1, 1))) > 48) continue;
                    if (strike(m, v, 1.4F)) knock(v, from, 2.4, 0.5);
                    v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0, false, false, true), m);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false, true), m);
                }
            });
        }
    }

    // ------------------------------------------------------------------ seismic quake

    private static void quake(ServerLevel level, TwistedWardenEntity m, State s, long now, boolean mad) {
        pin(m, s, now, 16 * 3 + 12);
        clip(level, m, Clip.QUAKE, 0);
        double[] radii = mad ? new double[]{12, 20, 28} : new double[]{10, 17, 24};
        sound(level, m.position(), HEART, 5F, 0.6F);
        for (int i = 0; i < 3; i++) {
            int k = i;
            at(s, now + 8 + i * 16L, () -> {
                Vec3 c = m.position();
                sound(level, c, IMPACT, 6F, 0.55F + k * 0.1F);
                sound(level, c, DIG, 4F, 0.6F);
                shake(level, c, 60F, 0.5F, 12);
                TwistedFx.send(level, TwistedFx.RING, c, c, 14, (float) radii[k]);
                TwistedFx.send(level, TwistedFx.CRACK, c, c, 30, (float) radii[k] * 0.6F);
                TwistedFx.send(level, TwistedFx.BURST, c.add(0, 1, 0), c, 10, 6F + k * 2);
                // the wave reaches each of them as it passes: on the ground, it strikes; in the air (jumped), it does not
                for (ServerPlayer v : players(level, m)) {
                    double dist = v.position().subtract(c).horizontalDistance();
                    if (dist > radii[k] + 1.5) continue;
                    long delay = (long) (dist / radii[k] * 12);
                    at(s, level.getGameTime() + delay, () -> {
                        if (!v.isAlive() || v.getY() > c.y + 1.4 || v.getAbilities().flying) return;
                        if (strike(m, v, 1.3F)) knock(v, c, 0.9, 0.95);
                    });
                }
            });
        }
    }

    // ------------------------------------------------------------------ tendril lash

    private static void lash(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        int warn = mad ? 14 : 18;
        pin(m, s, now, warn + 44);
        clip(level, m, Clip.LASH, 0);
        sound(level, m.position(), TENDRILS, 5F, 0.7F);
        sound(level, m.position(), WHISPER, 4F, 0.9F);
        Vec3 o = m.position();
        List<Vec3> lanes = new ArrayList<>();
        for (ServerPlayer p : nearest(m, ps, 4)) {
            Vec3 d = flat(p.position().subtract(o));
            lanes.add(d);
            if (mad) {
                for (int sgn = -1; sgn <= 1; sgn += 2) {
                    double a = Math.toRadians(20 * sgn);
                    lanes.add(new Vec3(d.x * Math.cos(a) - d.z * Math.sin(a), 0, d.x * Math.sin(a) + d.z * Math.cos(a)));
                }
            }
        }
        for (int step = 0; step < 15; step++) {
            int k = step;
            at(s, now + warn + k * 2L, () -> {
                for (Vec3 d : lanes) {
                    Vec3 c = o.add(d.scale(3 + k * 2));
                    Vec3 g = floor(level, c, o.y);
                    TwistedFx.send(level, TwistedFx.SPIKE, g, new Vec3(0, 0, 0), 12, 5.5F);
                    if (k % 2 == 0) sound(level, g, TENDRILS, 2.5F, 0.8F + k * 0.03F);
                    for (ServerPlayer v : level.getEntitiesOfClass(ServerPlayer.class, new AABB(g, g).inflate(2.4, 4, 2.4), TwistedFight::prey)) {
                        if (v.position().subtract(g).horizontalDistance() > 2.4) continue;
                        if (strike(m, v, 1.1F)) {
                            v.setDeltaMovement(v.getDeltaMovement().add(0, 1.1, 0));
                            v.hurtMarked = true;
                        }
                    }
                }
                if (k == 0) shake(level, o, 40F, 0.3F, 24);
            });
        }
    }

    /** The floor at {@code c}'s x and z, found within 6 blocks of {@code y}. */
    private static Vec3 floor(ServerLevel level, Vec3 c, double y) {
        Vec3 from = new Vec3(c.x, y + 4, c.z), to = new Vec3(c.x, y - 8, c.z);
        HitResult hr = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        return hr.getType() == HitResult.Type.MISS ? new Vec3(c.x, y, c.z) : hr.getLocation();
    }

    // ------------------------------------------------------------------ sonic barrage

    private static final int BARRAGE_CHARGE = 24;

    private static void barrage(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        int salvos = mad ? 4 : 3;
        pin(m, s, now, BARRAGE_CHARGE + 10 * salvos + 8);
        clip(level, m, Clip.BARRAGE, 0);
        TwistedFx.send(level, TwistedFx.CHARGE, m, mouth(m), new Vec3(m.getBbWidth() * 0.45, m.getBbHeight() * 0.7, 0), BARRAGE_CHARGE, 6F);
        for (ServerPlayer p : nearest(m, ps, 3)) TwistedFx.on(level, TwistedFx.LOCK, p, BARRAGE_CHARGE, 1);
        sound(level, m.position(), SONIC_CHARGE, 6F, 0.6F);
        sound(level, m.position(), MOUTH, 4F, 0.8F);
        for (int i = 0; i < BARRAGE_CHARGE; i++) {
            at(s, now + i, () -> {
                ServerPlayer p = nearest(m, players(level, m), 1).isEmpty() ? null : nearest(m, players(level, m), 1).get(0);
                if (p != null) face(m, p.position());
            });
        }
        for (int i = 0; i < salvos; i++) {
            int k = i;
            at(s, now + BARRAGE_CHARGE + i * 10L, () -> {
                List<ServerPlayer> targets = nearest(m, players(level, m), 3);
                if (targets.isEmpty()) return;
                Vec3 from = mouth(m);
                for (ServerPlayer p : targets) {
                    // each at the point it will be a moment from now, a little off true: step sideways and it misses
                    Vec3 lead = p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(4)).add(0, p.getBbHeight() * 0.5, 0);
                    Vec3 d = lead.subtract(from).normalize();
                    beam(level, m, from, d, 48, 1.8, 1.3F, true, true);
                }
                shake(level, m.position(), 40F, 0.3F, 6);
                if (k == 0) sound(level, from, ROAR, 4F, 1.3F);
            });
        }
    }

    // ------------------------------------------------------------------ soul pull

    private static final int PULL_RUN = 36;

    private static void pull(ServerLevel level, TwistedWardenEntity m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        double reach = mad ? 30 : 26;
        pin(m, s, now, PULL_RUN + 26);
        clip(level, m, Clip.PULL, 0);
        Vec3 maw = mouth(m);
        TwistedFx.send(level, TwistedFx.PULL, maw, maw, PULL_RUN, (float) reach);
        sound(level, m.position(), WIND, 6F, 0.6F);
        sound(level, m.position(), MOUTH, 5F, 0.7F);
        sound(level, m.position(), WHISPER, 5F, 0.8F);
        for (int i = 0; i < PULL_RUN; i++) {
            int k = i;
            at(s, now + i, () -> {
                ServerPlayer lead = nearest(m, players(level, m), 1).isEmpty() ? null : nearest(m, players(level, m), 1).get(0);
                if (lead != null) face(m, lead.position());
                if (k % 8 == 0) sound(level, m.position(), ECHO, 3F, 0.8F + k * 0.01F);
                for (ServerPlayer v : players(level, m)) {
                    Vec3 d = m.position().subtract(v.position()).multiply(1, 0, 1);
                    double dist = d.length();
                    if (dist > reach || dist < 3) continue;
                    double pullBy = 0.1 + 0.12 * (1 - dist / reach) + 0.1 * k / PULL_RUN;
                    Vec3 n = d.normalize();
                    // a block or two of floor lift, so a step or a stair does not hold them
                    v.setDeltaMovement(v.getDeltaMovement().multiply(0.85, 1, 0.85).add(n.x * pullBy, v.onGround() ? 0.04 : 0, n.z * pullBy));
                    v.hurtMarked = true;
                }
                if (k % 12 == 6) shake(level, m.position(), 40F, 0.12F, 6);
            });
        }
        at(s, now + PULL_RUN, () -> {
            Vec3 c = m.position();
            sound(level, c, IMPACT, 6F, 0.5F);
            sound(level, c, ROAR, 5F, 0.7F);
            TwistedFx.send(level, TwistedFx.RING, c, c, 14, 9F);
            TwistedFx.send(level, TwistedFx.BURST, mouth(m), c, 12, 9F);
            shake(level, c, 50F, 0.5F, 14);
            for (ServerPlayer v : players(level, m)) {
                double dist = v.position().subtract(c).horizontalDistance();
                if (dist > 9 || Math.abs(v.getY() - c.y) > 8) continue;
                if (strike(m, v, 2.0F)) knock(v, c, 2.0, 0.8);
            }
        });
        // and straight into its own swipe at whoever is nearest
        at(s, now + PULL_RUN + 8, () -> {
            unpin(m);
            ServerPlayer p = nearest(m, players(level, m), 1).isEmpty() ? null : nearest(m, players(level, m), 1).get(0);
            if (p == null || m.isDoingAction()) return;
            if (level.random.nextBoolean()) m.startSwipeOne(p);
            else m.startSwipeTwo(p);
        });
    }
}
