package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.sever.entity.effect.projectile.EntityAnnihilatorMissile;
import com.eeeab.eeeabsmobs.sever.entity.effect.projectile.EntityPulsedGrenade;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.eeeab.eeeabsmobs.sever.init.EffectInit;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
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
 * The Realm Warden's fight, made harder: between its own blows it runs <b>combos</b> of ours, two or three moves back to back
 * (three in its second phase, with shorter rests). Every move is shown before it lands, drawn with the mods' electricity art
 * through {@link RealmFx} (no particles). Hits are its own melee ({@code mobAttack}) scaled from its live attack damage, so the
 * datapack's armor rules apply; the mod's electrified effect stacks on whatever it hits.
 * <ul>
 * <li><b>Booster Dash</b>: a target lock, a lane on the floor, the booster roars and it is down the lane in half a second, a stomp
 * at the end. Often twice in a row.</li>
 * <li><b>Arc Beam</b>: power gathers at its chest, then a beam of lightning (the Cloud Golem's way, in the guardian laser's art)
 * sweeps across you; twice, there and back, in its second phase.</li>
 * <li><b>Chain Lightning</b>: up to three of you locked on, then bolts from its arms that jump on to whoever stands near.</li>
 * <li><b>EMP Bomb</b>: it lobs the Earthshaker's pulsed grenades; where each lands a disc closes and beeps, then an EMP: struck,
 * electrified, slowed, shields knocked down.</li>
 * <li><b>Overcharge</b>: it charges, crackling, both fists come down and a shock ring races out with lightning columns; jump it.</li>
 * <li><b>Tesla Lines</b>: it pounds the floor and lightning comes down in a running line at each of you.</li>
 * <li><b>Missile Rain</b>: rings close round each of you and the Annihilator's missiles come down on them.</li>
 * </ul>
 * Overloaded (its second phase, after {@link RealmDirector}'s Overload) everything is red, hits a fifth harder on top of its raised
 * attack, and it has three more, the power out of the ground turned on you:
 * <ul>
 * <li><b>Supernova</b>: it rises off the floor on its booster and a red star gathers over it, rings falling in; the floor round it
 * goes red; then the star bursts: everything in the ring it can see is thrown and burned, a second ring of geysers after. Get out
 * of the ring or behind something.</li>
 * <li><b>Collapsing Stars</b>: small red stars come down over each of you and burst where they land.</li>
 * <li><b>Red Eruption</b>: both fists into the floor; it cracks out in lines toward each of you and red power erupts along
 * them, then under where you stood.</li>
 * </ul>
 * While a move runs it has no AI of its own ("pinned"); it can still be hurt.
 */
public final class RealmFight {
    private static final String PIN = "GroidRealmPin", FLOAT = "GroidRealmFloat";
    private static final double RANGE = 32;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next = -1, pinUntil, busyUntil;
        int last = -1;
    }

    private static final Map<EntityRealmWarden, State> STATES = new WeakHashMap<>();

    public enum Move { DASH, BEAM, VOLLEY, EMP, NOVA, TESLA, RAIN, SUPERNOVA, STARS, ERUPTION }

    /** Our clips on its body ({@code client.RealmClips}, same order): made in Blockbench for these moves. */
    private enum Clip { BEAM, BEAM_LONG, SUPERNOVA, STARS, ERUPTION, VOLLEY, DASH, RAIN }

    private static final Move[][] COMBOS = {
            {Move.TESLA, Move.DASH}, {Move.BEAM}, {Move.VOLLEY, Move.DASH}, {Move.EMP, Move.VOLLEY}, {Move.NOVA}, {Move.DASH, Move.TESLA}, {Move.RAIN, Move.BEAM}};
    private static final Move[][] COMBOS_MAD = {
            {Move.DASH, Move.DASH, Move.NOVA}, {Move.BEAM, Move.VOLLEY, Move.DASH}, {Move.EMP, Move.TESLA, Move.DASH}, {Move.RAIN, Move.VOLLEY, Move.BEAM},
            {Move.VOLLEY, Move.DASH, Move.DASH}, {Move.NOVA, Move.BEAM}, {Move.SUPERNOVA}, {Move.DASH, Move.SUPERNOVA}, {Move.STARS, Move.DASH, Move.BEAM},
            {Move.ERUPTION, Move.VOLLEY}, {Move.STARS, Move.ERUPTION}, {Move.ERUPTION, Move.DASH, Move.STARS}};

    // machine sounds: its own mod's relicrons and guardians, Cataclysm's Prowler, Watcher and Harbinger, the Engineer's beeper; a missing mod is silent
    private static final String LOCK = "eeeabsmobs:infrared_ray.target_lock", WHINE = "eeeabsmobs:entity.nameless_guardian.accumulating",
            LASER = "eeeabsmobs:guardian_laser.shoot", ZAP = "eeeabsmobs:entity.relic_observer.attack", GRENADE = "eeeabsmobs:entity.relic_earthshaker.launch_grenade",
            MISSILE = "eeeabsmobs:entity.relic_annihilator.launch", PULSE = "eeeabsmobs:entity.relic_observer.electric_pulse",
            BEEP = "illageandspillage:entity.engineer.beeper.beep", SPOOL = "cataclysm:prowler_saw_spin_attack", CLANK = "cataclysm:robot_hurt",
            BEAM_PREP = "cataclysm:harbinger_deathlaser_prepare", BEAM_FIRE = "cataclysm:death_laser", BOLT = "cataclysm:harbinger_laser",
            EMP = "cataclysm:emp_activated", ROCKET = "cataclysm:rocket_launch";

    private RealmFight() {}

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        // a pin that never ended (server stopped mid-move): let it go
        if (event.getEntity() instanceof EntityRealmWarden m && event.getLevel() instanceof ServerLevel) unpin(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        for (EntityRealmWarden m : RealmDirector.tracked()) {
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
            if (RealmDirector.held(m)) {
                // a scene took it (its overload): what it was doing is called off
                if (s != null) {
                    s.tasks.clear();
                    s.busyUntil = 0;
                    s.next = now + 60;
                }
                unpin(m);
                continue;
            }
            if (!CineConfig.on(CineConfig.REALM_WARDEN_FIGHT) || !m.isActive()) continue;
            if (s == null) STATES.put(m, s = new State());
            if (s.next < 0) s.next = now + 80;
            if (now < s.next || now < s.busyUntil || !ready(m)) continue;
            if (players(level, m).isEmpty()) continue;
            combo(level, m, s, now);
        }
    }

    /** Free to start: on the floor, between its own animations, not leaping. */
    private static boolean ready(EntityRealmWarden m) {
        return m.getAnimation() == AnimatedEntity.NO_ANIMATION && m.onGround() && m.getLeapStage() == EntityRealmWarden.LeapStage.LEAP
                && !m.getPersistentData().contains(PIN);
    }

    /** A combo now ({@code /groid realm combo} too). */
    public static void combo(ServerLevel level, EntityRealmWarden m, long now) {
        combo(level, m, STATES.computeIfAbsent(m, k -> new State()), now);
    }

    private static void combo(ServerLevel level, EntityRealmWarden m, State s, long now) {
        boolean mad = m.isSecondPhase();
        Move[][] pool = mad ? COMBOS_MAD : COMBOS;
        int pick;
        do pick = level.random.nextInt(pool.length); while (pick == s.last && pool.length > 1);
        s.last = pick;
        long at = now;
        for (Move mv : pool[pick]) {
            long when = at;
            at += duration(mv, mad) + (mad ? 3 : 6);
            s.tasks.add(new Task(when, () -> run(level, m, s, mv, level.getGameTime())));
        }
        s.busyUntil = at;
        s.next = at + (mad ? 30 : 55) + level.random.nextInt(mad ? 25 : 35);
    }

    /** One move now ({@code /groid realm move <name>} too). */
    public static void start(ServerLevel level, EntityRealmWarden m, Move move, long now) {
        State s = STATES.computeIfAbsent(m, k -> new State());
        s.busyUntil = now + duration(move, m.isSecondPhase());
        run(level, m, s, move, now);
    }

    private static int duration(Move mv, boolean mad) {
        return switch (mv) {
            case DASH -> DASH_WIND + DASH_RUN + 10;
            case BEAM -> beamCharge(mad) + (mad ? BEAM_RUN * 2 : BEAM_RUN);
            case VOLLEY -> mad ? 28 : 22;
            case EMP -> 26;
            case NOVA -> novaCharge(mad) + 14;
            case TESLA -> mad ? 26 : 34;
            case RAIN -> 30;
            case SUPERNOVA -> SUPER_CHARGE + 30;
            case STARS -> STAR_FALL + 20;
            case ERUPTION -> 48;
        };
    }

    private static void run(ServerLevel level, EntityRealmWarden m, State s, Move mv, long now) {
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty() || !m.isAlive()) return;
        boolean mad = m.isSecondPhase();
        switch (mv) {
            case DASH -> dash(level, m, s, ps, now, mad);
            case BEAM -> beam(level, m, s, ps, now, mad);
            case VOLLEY -> volley(level, m, s, ps, now, mad);
            case EMP -> emp(level, m, s, ps, now, mad);
            case NOVA -> nova(level, m, s, now, mad);
            case TESLA -> tesla(level, m, s, ps, now, mad);
            case RAIN -> rain(level, m, s, ps, now, mad);
            case SUPERNOVA -> supernova(level, m, s, now);
            case STARS -> stars(level, m, s, ps, now);
            case ERUPTION -> eruption(level, m, s, ps, now);
        }
    }

    private static List<ServerPlayer> players(ServerLevel level, EntityRealmWarden m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private static List<LivingEntity> foes(ServerLevel level, EntityRealmWarden m, Vec3 c, double r, double h) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, h, r),
                v -> v != m && v.isAlive() && !m.isAlliedTo(v) && !(v instanceof Player p && (p.isCreative() || p.isSpectator()))
                        && v.position().subtract(c).horizontalDistance() <= r);
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ helpers

    /** Drawn red: it is overloaded. */
    private static int red(EntityRealmWarden m) {
        return m.isSecondPhase() ? RealmFx.RED : 0;
    }

    /** Electricity goes through a quarter of the armor: it is worn at three quarters against it. */
    private static final float SHOCK_ARMOR = 0.75F;
    private static final ResourceKey<DamageType> SHOCK = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "realm_shock"));

    /**
     * Its own blow, {@code mult} of its live attack damage (a fifth more overloaded); {@code shock} is electricity: it leaves (or
     * deepens) the mod's electrified and goes through a quarter of the armor ({@code groidcinematics:realm_shock}, which vanilla's
     * armor skips: the armor is applied here at three quarters, toughness too; protection enchantments and Resistance still count).
     * A body blow (the dash) is its plain melee.
     */
    private static boolean strike(EntityRealmWarden m, LivingEntity v, float mult, boolean shock) {
        float dmg = (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult * (m.isSecondPhase() ? 1.2F : 1F);
        if (shock) dmg = CombatRules.getDamageAfterAbsorb(dmg, v.getArmorValue() * SHOCK_ARMOR, (float) v.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * SHOCK_ARMOR);
        DamageSource src = shock ? new DamageSource(m.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SHOCK), m)
                : m.damageSources().mobAttack(m);
        if (!v.hurt(src, dmg)) return false;
        if (shock) {
            MobEffectInstance had = v.getEffect(EffectInit.ELECTRIFIED_EFFECT.get());
            int amp = had == null ? 0 : Math.min(had.getAmplifier() + 1, 4);
            v.addEffect(new MobEffectInstance(EffectInit.ELECTRIFIED_EFFECT.get(), 150, amp, false, false, true), m);
        }
        return true;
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

    private static String snd(String id) {
        return "eeeabsmobs:entity.realm_warden." + id;
    }

    private static void play(EntityRealmWarden m, Animation a) {
        m.playAnimation(a);
    }

    /** One of our clips on it, {@code skip} ticks in (a faster telegraph starts it further along). */
    private static void clip(ServerLevel level, EntityRealmWarden m, Clip c, int skip) {
        RealmFx.send(level, RealmFx.ANIM, m, m.position(), new Vec3(skip, 0, 0), 1, c.ordinal());
    }

    /** No AI of its own for {@code ticks}: it does our move, not its own (it can still be hurt). */
    private static void pin(EntityRealmWarden m, State s, long now, int ticks) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(PIN)) {
            tag.putBoolean(PIN, m.isNoAi());
            m.setNoAi(true);
            m.getNavigation().stop();
        }
        s.pinUntil = Math.max(s.pinUntil, now + ticks);
    }

    private static void unpin(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        if (tag.contains(FLOAT)) {
            m.setNoGravity(false);
            tag.remove(FLOAT);
        }
        if (!tag.contains(PIN)) return;
        m.setNoAi(tag.getBoolean(PIN));
        tag.remove(PIN);
    }

    private static void face(EntityRealmWarden m, Vec3 at) {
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
    private static Vec3 onBody(EntityRealmWarden m, double fwd, double up, double right) {
        Vec3 f = Vec3.directionFromRotation(0, m.yBodyRot);
        return m.position().add(f.scale(fwd)).add(0, up, 0).add(new Vec3(-f.z, 0, f.x).scale(right));
    }

    private static Vec3 chest(EntityRealmWarden m) {
        return onBody(m, 1.2, m.getBbHeight() * 0.62, 0);
    }

    private static void shake(ServerLevel level, Vec3 at, float r, float mag, int ticks) {
        EntityCameraShake.cameraShake(level, at, r, mag, 0, ticks);
    }

    /** The closest {@code n} of the players, nearest first. */
    private static List<ServerPlayer> nearest(EntityRealmWarden m, List<ServerPlayer> ps, int n) {
        List<ServerPlayer> l = new ArrayList<>(ps);
        l.sort(Comparator.comparingDouble(m::distanceToSqr));
        return l.subList(0, Math.min(n, l.size()));
    }

    // ------------------------------------------------------------------ booster dash

    private static final int DASH_WIND = 9, DASH_RUN = 10;

    private static void dash(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = ps.stream().filter(q -> m.distanceToSqr(q) <= 26 * 26).max(Comparator.comparingDouble(m::distanceToSqr)).orElse(ps.get(0));
        pin(m, s, now, DASH_WIND + DASH_RUN + 2);
        double speed = mad ? 2.3 : 1.9;
        Vec3[] dir = {flat(p.position().subtract(m.position()))};
        face(m, p.position());
        clip(level, m, Clip.DASH, 0);
        RealmFx.on(level, red(m) | RealmFx.LOCK, p, DASH_WIND + 2, 1);
        RealmFx.on(level, red(m) | RealmFx.THRUST, m, DASH_WIND, 0.4F);
        RealmFx.send(level, red(m) | RealmFx.LANE, m.position(), m.position().add(dir[0].scale(speed * DASH_RUN + 2)), DASH_WIND + 2, 3.2F);
        sound(level, m.position(), SPOOL, 2.5F, 0.75F);
        sound(level, p.position(), LOCK, 2F, 1F);
        sound(level, m.position(), snd("airflow"), 2F, 0.8F);
        Set<UUID> hit = new HashSet<>();
        boolean[] stopped = {false};
        at(s, now + DASH_WIND, () -> {
            sound(level, m.position(), snd("launch"), 3F, 1.1F);
            sound(level, m.position(), snd("whoosh"), 2.5F, 0.8F);
            RealmFx.on(level, red(m) | RealmFx.THRUST, m, DASH_RUN + 2, 1.4F);
        });
        for (long t = now + DASH_WIND; t < now + DASH_WIND + DASH_RUN; t++) {
            at(s, t, () -> {
                if (stopped[0]) return;
                Vec3 d = dir[0];
                m.move(MoverType.SELF, new Vec3(d.x * speed, -0.5, d.z * speed));
                face(m, m.position().add(d));
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(1.2).move(d.scale(0.8)),
                        v -> v != m && v.isAlive() && !m.isAlliedTo(v))) {
                    if (!hit.add(v.getUUID())) continue;
                    if (strike(m, v, 1.0F, false)) knock(v, m.position().subtract(d), 2.0, 0.6);
                    sound(level, v.position(), snd("attack"), 2F, 1F);
                    sound(level, v.position(), CLANK, 1.5F, 0.7F);
                    RealmFx.send(level, red(m) | RealmFx.BURST, v.position().add(0, 1, 0), v.position(), 10, 3F);
                    shake(level, v.position(), 12F, 0.2F, 8);
                }
                if (m.horizontalCollision) {
                    stopped[0] = true;
                    shake(level, m.position(), 16F, 0.3F, 10);
                    sound(level, m.position(), snd("shake_ground"), 2.5F, 1F);
                }
            });
        }
        at(s, now + DASH_WIND + DASH_RUN, () -> {
            play(m, EntityRealmWarden.STOMP_ANIMATION2);
            RealmFx.send(level, red(m) | RealmFx.RING, m.position(), m.position(), 14, 6F);
        });
    }

    // ------------------------------------------------------------------ arc beam

    private static final int BEAM_CHARGE = 16, BEAM_RUN = 26;

    /** Overloaded, it charges faster. */
    private static int beamCharge(boolean mad) {
        return mad ? 10 : BEAM_CHARGE;
    }

    private static void beam(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = nearest(m, ps, 1).get(0);
        int run = mad ? BEAM_RUN * 2 : BEAM_RUN;
        int charge = beamCharge(mad);
        pin(m, s, now, charge + run + 2);
        face(m, p.position());
        // the charge at its chest, both hands drawn in; it fires thrusting them out, braced
        clip(level, m, mad ? Clip.BEAM_LONG : Clip.BEAM, 0);
        RealmFx.send(level, red(m) | RealmFx.CHARGE, m, chest(m), new Vec3(1.2, m.getBbHeight() * 0.62, 0), charge + 2, 1.6F);
        RealmFx.on(level, red(m) | RealmFx.LOCK, p, charge, 1);
        RealmFx.on(level, red(m) | RealmFx.ARCS, m, charge, 1F);
        sound(level, m.position(), BEAM_PREP, 3F, 0.9F);
        sound(level, p.position(), LOCK, 2F, 0.9F);
        // the sweep: from one side of you across to the other (and back in its second phase)
        Vec3 to = p.position().add(0, p.getBbHeight() * 0.5, 0).subtract(chest(m));
        float yaw0 = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG);
        double pitch = Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z));
        float side = level.random.nextBoolean() ? 1F : -1F;
        at(s, now + charge, () -> {
            sound(level, m.position(), BEAM_FIRE, 3.5F, 1F);
            sound(level, m.position(), LASER, 2.5F, 1F);
            shake(level, m.position(), 20F, 0.15F, run);
        });
        Set<UUID> recently = new HashSet<>();
        for (int i = 0; i < run; i++) {
            int tt = i;
            at(s, now + charge + i, () -> {
                float k = tt / (float) BEAM_RUN;
                float sweep = k <= 1 ? (k * 2 - 1) : (1 - (k - 1)) * 2 - 1;
                float yaw = yaw0 + side * 32F * sweep;
                Vec3 dir = new Vec3(Math.cos(Math.toRadians(yaw)) * Math.cos(pitch), Math.sin(pitch), Math.sin(Math.toRadians(yaw)) * Math.cos(pitch));
                face(m, m.position().add(dir));
                Vec3 from = chest(m);
                Vec3 far = from.add(dir.scale(30));
                HitResult hr = level.clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
                Vec3 end = hr.getType() == HitResult.Type.MISS ? far : hr.getLocation();
                RealmFx.send(level, red(m) | RealmFx.BEAM, m, from, end, 3, 1.4F);
                if (tt % 6 == 0) RealmFx.send(level, red(m) | RealmFx.BURST, end, end, 8, 2.5F);
                if (tt % 5 == 0) {
                    recently.clear();
                    for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(1.5), v -> v != m && v.isAlive() && !m.isAlliedTo(v))) {
                        Vec3 c = v.position().add(0, v.getBbHeight() * 0.5, 0);
                        if (distToSegment(c, from, end) > 1.3 + v.getBbWidth() * 0.5 || !recently.add(v.getUUID())) continue;
                        strike(m, v, 0.45F, true);
                    }
                }
            });
        }
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    // ------------------------------------------------------------------ chain lightning

    private static void volley(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        int charge = mad ? 9 : 13;
        pin(m, s, now, charge + 1);
        List<LivingEntity> aim = new ArrayList<>(nearest(m, ps, 3));
        face(m, aim.get(0).position());
        clip(level, m, Clip.VOLLEY, 13 - charge);
        for (LivingEntity v : aim) RealmFx.on(level, red(m) | RealmFx.LOCK, v, charge, 1);
        RealmFx.send(level, red(m) | RealmFx.CHARGE, m, onBody(m, 1.0, 2.6, 1.3), new Vec3(1.0, 2.6, 1.3), charge, 1.1F);
        RealmFx.send(level, red(m) | RealmFx.CHARGE, m, onBody(m, 1.0, 2.6, -1.3), new Vec3(1.0, 2.6, -1.3), charge, 1.1F);
        sound(level, m.position(), WHINE, 2.5F, 1.4F);
        for (LivingEntity v : aim) sound(level, v.position(), LOCK, 1.5F, 1.1F);
        at(s, now + charge, () -> zap(level, m, aim));
        if (mad) at(s, now + charge + 10, () -> zap(level, m, new ArrayList<>(nearest(m, players(level, m), 3))));
    }

    private static void zap(ServerLevel level, EntityRealmWarden m, List<LivingEntity> aim) {
        int i = 0;
        for (LivingEntity v : aim) {
            if (!v.isAlive() || v.level() != level || m.distanceToSqr(v) > 40 * 40) continue;
            Vec3 hand = onBody(m, 1.0, 2.6, (i++ % 2 == 0) ? 1.3 : -1.3);
            Vec3 to = v.position().add(0, v.getBbHeight() * 0.55, 0);
            RealmFx.send(level, red(m) | RealmFx.BOLT, hand, to, 8, 0.22F);
            RealmFx.send(level, red(m) | RealmFx.BURST, to, to, 8, 2.2F);
            sound(level, to, BOLT, 3F, 1F);
            sound(level, to, ZAP, 2F, 1.1F);
            strike(m, v, 0.7F, true);
            // on to whoever stands near
            int jumps = 0;
            for (LivingEntity w : foes(level, m, v.position(), 7, 3)) {
                if (w == v || jumps++ >= 2) continue;
                Vec3 wt = w.position().add(0, w.getBbHeight() * 0.55, 0);
                RealmFx.send(level, red(m) | RealmFx.BOLT, to, wt, 8, 0.16F);
                strike(m, w, 0.5F, true);
            }
        }
        sound(level, m.position(), PULSE, 2.5F, 1F);
    }

    // ------------------------------------------------------------------ emp bomb

    private static final int BOMB_FLIGHT = 22, BOMB_FUSE = 22;

    private static void emp(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        pin(m, s, now, 18);
        List<Vec3> spots = new ArrayList<>();
        for (ServerPlayer p : nearest(m, ps, mad ? 3 : 2)) spots.add(Powers.floor(level, p.position().add(p.getDeltaMovement().scale(10))));
        if (mad) spots.add(Powers.floor(level, spots.get(0).add((level.random.nextDouble() - 0.5) * 10, 0, (level.random.nextDouble() - 0.5) * 10)));
        face(m, spots.get(0));
        play(m, EntityRealmWarden.ELBOW_STRIKE_ANIMATION);
        for (int i = 0; i < spots.size(); i++) {
            Vec3 spot = spots.get(i);
            long launch = now + 4 + i * 3L;
            at(s, launch, () -> lob(level, m, spot));
            RealmFx.send(level, red(m) | RealmFx.DISC, spot, spot, (int) (launch - now) + BOMB_FLIGHT + (mad ? 12 : BOMB_FUSE), 6F);
            long land = launch + BOMB_FLIGHT;
            int fuse = mad ? 12 : BOMB_FUSE;
            for (int b = 0; b < 3; b++) at(s, land + b * (fuse / 3L), () -> sound(level, spot, BEEP, 2F, 1.2F + (mad ? 0.3F : 0F)));
            at(s, land + fuse, () -> detonate(level, m, spot));
        }
    }

    /** The Earthshaker's pulsed grenade, arced onto {@code spot}. */
    private static void lob(ServerLevel level, EntityRealmWarden m, Vec3 spot) {
        Vec3 from = onBody(m, 0.6, 3.6, 0);
        EntityPulsedGrenade g = new EntityPulsedGrenade(level, m, false);
        g.setRadius(2F);
        g.setPos(from.x, from.y, from.z);
        double gr = 0.03, T = BOMB_FLIGHT;
        Vec3 d = spot.subtract(from);
        g.setDeltaMovement(d.x / T, (d.y + gr * T * (T - 1) / 2) / T, d.z / T);
        level.addFreshEntity(g);
        sound(level, from, GRENADE, 2F, 1F);
    }

    /** The EMP: a volt explosion, a ring, lightning round the spot; everything in it struck, electrified, slowed, shields down. */
    private static void detonate(ServerLevel level, EntityRealmWarden m, Vec3 c) {
        sound(level, c, EMP, 4F, 1F);
        sound(level, c, snd("blast"), 3F, 1.1F);
        shake(level, c, 22F, 0.35F, 14);
        RealmFx.send(level, red(m) | RealmFx.BURST, c.add(0, 1, 0), c, 14, 7F);
        RealmFx.send(level, red(m) | RealmFx.RING, c, c, 16, 8F);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + level.random.nextDouble() * 0.5;
            Vec3 to = Powers.floor(level, c.add(Math.cos(a) * 5, 0, Math.sin(a) * 5));
            RealmFx.send(level, red(m) | RealmFx.BOLT, c.add(0, 0.6, 0), to.add(0, 0.1, 0), 7, 0.14F);
        }
        for (LivingEntity v : foes(level, m, c, 6, 3)) {
            if (!strike(m, v, 0.9F, true)) continue;
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1));
            if (v instanceof Player pl && pl.isBlocking()) pl.disableShield(true);
            knock(v, c, 0.6, 0.35);
        }
    }

    // ------------------------------------------------------------------ overcharge

    private static final int NOVA_CHARGE = 22;

    private static int novaCharge(boolean mad) {
        return mad ? 14 : NOVA_CHARGE;
    }

    private static void nova(ServerLevel level, EntityRealmWarden m, State s, long now, boolean mad) {
        int charge = novaCharge(mad);
        pin(m, s, now, charge + 14);
        Vec3 c = m.position();
        double r = mad ? 15 : 12;
        RealmFx.send(level, red(m) | RealmFx.DISC, c, c, charge, (float) r);
        RealmFx.send(level, red(m) | RealmFx.CHARGE, m, chest(m), new Vec3(0.6, m.getBbHeight() * 0.6, 0), charge, 2.2F);
        RealmFx.on(level, red(m) | RealmFx.ARCS, m, charge + 6, 1.8F);
        sound(level, c, WHINE, 4F, 0.9F);
        sound(level, c, BEAM_PREP, 3F, 0.7F);
        at(s, now + charge - 12, () -> play(m, EntityRealmWarden.DOUBLE_FIST_SLAM_ANIMATION));
        at(s, now + charge, () -> {
            sound(level, c, EMP, 4F, 0.8F);
            sound(level, c, snd("shock"), 4F, 0.9F);
            sound(level, c, snd("blast"), 3F, 0.8F);
            shake(level, c, 30F, 0.35F, 18);
            RealmFx.send(level, red(m) | RealmFx.BURST, c.add(0, 1.2, 0), c, 14, 8F);
            RealmFx.send(level, red(m) | RealmFx.RING, c, c, 14, (float) r + 1);
            int n = mad ? 12 : 8;
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                for (int ring = 0; ring < (mad ? 2 : 1); ring++) {
                    double rr = 4 + ring * 4;
                    Vec3 at = Powers.floor(level, c.add(Math.cos(a + ring * 0.3) * rr, 0, Math.sin(a + ring * 0.3) * rr));
                    long delay = 2 + ring * 3L;
                    at(s, level.getGameTime() + delay, () -> RealmFx.send(level, red(m) | RealmFx.STRIKE, at, at, 10, 4.5F));
                }
            }
        });
        // the ring races out along the floor: off the floor you are over it
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i <= 14; i++) {
            double rad = 1 + (r - 1) * i / 14.0;
            at(s, now + charge + i, () -> {
                for (LivingEntity v : foes(level, m, c, rad + 1.5, 3)) {
                    double d = v.position().subtract(c).horizontalDistance();
                    if (Math.abs(d - rad) > 1.5 || v.getY() - c.y > 0.9 || !hit.add(v.getUUID())) continue;
                    if (strike(m, v, 1.0F, true)) knock(v, c, 1.2, 0.5);
                }
            });
        }
    }

    // ------------------------------------------------------------------ tesla lines

    private static void tesla(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        pin(m, s, now, 22);
        face(m, ps.get(0).position());
        play(m, EntityRealmWarden.GROUND_POUND_ANIMATION);
        sound(level, m.position(), snd("short_hum"), 2F, 0.8F);
        float[] fan = mad ? new float[]{-22, 0, 22} : new float[]{0};
        int warn = mad ? 9 : 17;
        for (ServerPlayer p : nearest(m, ps, 3)) {
            Vec3 dir0 = flat(p.position().subtract(m.position()));
            double len = Math.min(24, Math.sqrt(m.distanceToSqr(p)) + 6);
            for (float off : fan) {
                Vec3 dir = dir0.yRot(off * Mth.DEG_TO_RAD);
                Vec3 o = m.position().add(dir.scale(2));
                RealmFx.send(level, red(m) | RealmFx.LANE, o, o.add(dir.scale(len)), warn, 2.4F);
                Set<UUID> hit = new HashSet<>();
                for (int i = 0; i < len; i += 2) {
                    Vec3 at = Powers.floor(level, o.add(dir.scale(i)));
                    int step = i;
                    at(s, now + warn + i / 2, () -> {
                        RealmFx.send(level, red(m) | RealmFx.STRIKE, at, at, 9, 4F);
                        if (step % 6 == 0) sound(level, at, BOLT, 1.6F, 0.9F + level.random.nextFloat() * 0.3F);
                        for (LivingEntity v : foes(level, m, at, 1.6, 2.5))
                            if (hit.add(v.getUUID()) && strike(m, v, 0.75F, true)) knock(v, at, 0.5, 0.55);
                    });
                }
            }
        }
        at(s, now + warn, () -> sound(level, m.position(), snd("shock"), 3F, 1F));
    }

    // ------------------------------------------------------------------ missile rain

    private static void rain(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        pin(m, s, now, 24);
        face(m, ps.get(0).position());
        clip(level, m, Clip.RAIN, 0);
        sound(level, m.position(), "eeeabsmobs:entity.relic_annihilator.active_scope", 3F, 1F);
        List<Vec3> marks = new ArrayList<>();
        int each = mad ? 6 : 4;
        for (ServerPlayer p : nearest(m, ps, 4)) {
            RealmFx.on(level, red(m) | RealmFx.LOCK, p, 14, 1);
            sound(level, p.position(), LOCK, 1.5F, 1.1F);
            for (int i = 0; i < each; i++) {
                Vec3 at = i == 0 ? p.position() : p.position().add((level.random.nextDouble() - 0.5) * 9, 0, (level.random.nextDouble() - 0.5) * 9);
                at = Powers.floor(level, at);
                marks.add(at);
                RealmFx.send(level, red(m) | RealmFx.DISC, at, at, 46, 2.4F);
            }
        }
        for (int i = 0; i < marks.size(); i++) {
            Vec3 mark = marks.get(i);
            int side = i % 2;
            at(s, now + 6 + i * 2L, () -> {
                Vec3 look = flat(Vec3.directionFromRotation(0, m.yBodyRot));
                Vec3 right = new Vec3(-look.z, 0, look.x);
                Vec3 sideV = side == 0 ? right.scale(-1) : right;
                Vec3 from = m.position().add(look.scale(-0.5)).add(0, 3.5, 0).add(sideV.scale(0.6));
                Vec3 up = sideV.add(0, 2.5, 0).normalize();
                EntityAnnihilatorMissile missile = new EntityAnnihilatorMissile(level, m, EntityAnnihilatorMissile.ElementType.SPARKFERNO);
                missile.setTargetPos(null, mark);
                missile.setPos(from.x, from.y, from.z);
                missile.shoot(up.x, up.y, up.z, 1.2F, 6F);
                quick(missile, 4 + side * 2);
                level.addFreshEntity(missile);
                sound(level, from, side == 0 ? ROCKET : MISSILE, 1.5F, 0.9F + level.random.nextFloat() * 0.3F);
            });
        }
        RealmFx.on(level, red(m) | RealmFx.THRUST, m, 24, 0.3F);
    }

    /**
     * The Annihilator's missile, quicker: it turns onto its mark after {@code delay} ticks (its own: 10-18) and is at its full speed
     * the moment it does (its own: a 15-tick ramp).
     */
    private static void quick(EntityAnnihilatorMissile missile, int delay) {
        try {
            var f = EntityAnnihilatorMissile.class.getDeclaredField("trackingDelayTime");
            f.setAccessible(true);
            f.setInt(missile, delay);
            var a = EntityAnnihilatorMissile.class.getDeclaredField("accelerationStartTick");
            a.setAccessible(true);
            a.setInt(missile, -100);
        } catch (ReflectiveOperationException ignored) {
            // the mod changed: its own pace
        }
    }

    // ------------------------------------------------------------------ supernova (overloaded)

    private static final int SUPER_CHARGE = 56;
    private static final double SUPER_R = 15;

    private static void supernova(ServerLevel level, EntityRealmWarden m, State s, long now) {
        pin(m, s, now, SUPER_CHARGE + 24);
        Vec3 c = m.position();
        m.setNoGravity(true);
        m.getPersistentData().putBoolean(FLOAT, true);
        // arms up to the star as it rises, then both fists down as it bursts
        clip(level, m, Clip.SUPERNOVA, 0);
        Vec3 star = c.add(0, m.getBbHeight() + 3.2, 0);
        RealmFx.send(level, RealmFx.RED | RealmFx.STAR, star, star, SUPER_CHARGE, 2.6F);
        RealmFx.send(level, RealmFx.RED | RealmFx.DISC, c, c, SUPER_CHARGE, (float) SUPER_R);
        RealmFx.on(level, RealmFx.RED | RealmFx.ARCS, m, SUPER_CHARGE, 2F);
        RealmFx.on(level, RealmFx.RED | RealmFx.THRUST, m, SUPER_CHARGE, 0.8F);
        sound(level, c, WHINE, 4F, 0.6F);
        sound(level, c, BEAM_PREP, 4F, 0.5F);
        sound(level, c, "minecraft:entity.warden.sonic_charge", 4F, 0.6F);
        sound(level, c, snd("launch"), 3F, 0.7F);
        // it rises on its booster and hangs there while the star gathers
        for (int i = 0; i < SUPER_CHARGE; i++) {
            int tt = i;
            at(s, now + i, () -> {
                double lift = tt < 16 ? 0.18 : 0;
                m.setDeltaMovement(0, lift, 0);
                m.move(MoverType.SELF, new Vec3(0, lift, 0));
                if (tt % 14 == 0) sound(level, star, snd("short_hum"), 3F, 0.6F + tt / (float) SUPER_CHARGE);
                if (tt == SUPER_CHARGE - 14) sound(level, star, "minecraft:entity.warden.sonic_charge", 5F, 1.2F);
            });
        }
        at(s, now + SUPER_CHARGE, () -> {
            m.setNoGravity(false);
            m.getPersistentData().remove(FLOAT);
            Vec3 floor = Powers.floor(level, c);
            sound(level, star, "minecraft:entity.warden.sonic_boom", 5F, 0.6F);
            sound(level, star, "minecraft:entity.generic.explode", 5F, 0.5F);
            sound(level, star, EMP, 5F, 0.6F);
            sound(level, star, snd("blast"), 5F, 0.6F);
            shake(level, c, 40F, 0.6F, 30);
            RealmFx.send(level, RealmFx.RED | RealmFx.SUPERNOVA, floor, floor, 26, (float) SUPER_R + 1);
            RealmFx.send(level, RealmFx.RED | RealmFx.RING, floor, floor, 18, (float) SUPER_R + 2);
            for (LivingEntity v : foes(level, m, floor, SUPER_R, 8)) {
                double d = v.position().subtract(floor).horizontalDistance();
                // cover halves it: what the star cannot see is only half burned
                boolean seen = level.clip(new ClipContext(star, v.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getType() == HitResult.Type.MISS;
                float mult = (float) (1.7 - 0.8 * d / SUPER_R) * (seen ? 1F : 0.45F);
                if (strike(m, v, mult, true)) {
                    knock(v, floor, seen ? 2.2 : 1.0, 0.8);
                    v.setSecondsOnFire(seen ? 5 : 2);
                }
            }
            // and a ring of geysers after, rolling out
            for (int ring = 0; ring < 3; ring++) {
                double rr = 5 + ring * 4.5;
                int n = 8 + ring * 5;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + ring * 0.4;
                    Vec3 at = Powers.floor(level, floor.add(Math.cos(a) * rr, 0, Math.sin(a) * rr));
                    geyser(level, m, s, at, 6 + ring * 6, 3.5F + ring * 0.5F, 0.6F);
                }
            }
        });
    }

    /** Power out of the floor at {@code at}: a crack {@code warn} ticks, then it erupts; whoever is on it is struck and thrown up. */
    private static void geyser(ServerLevel level, EntityRealmWarden m, State s, Vec3 at, int warn, float height, float mult) {
        long now = level.getGameTime();
        RealmFx.send(level, RealmFx.RED | RealmFx.GEYSER, at, new Vec3(warn, 0, 0), warn + 16, height);
        at(s, now + warn, () -> {
            if (level.random.nextInt(3) == 0) sound(level, at, "minecraft:entity.blaze.shoot", 1.6F, 0.5F + level.random.nextFloat() * 0.3F);
            if (level.random.nextInt(3) == 0) sound(level, at, snd("shock"), 1.4F, 1.2F);
            for (LivingEntity v : foes(level, m, at, 1.5, 3))
                if (strike(m, v, mult, true)) knock(v, at, 0.3, 0.9);
        });
    }

    // ------------------------------------------------------------------ collapsing stars (overloaded)

    private static final int STAR_FALL = 22;

    private static void stars(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now) {
        pin(m, s, now, 20);
        face(m, ps.get(0).position());
        // it flings both arms up and calls them down
        clip(level, m, Clip.STARS, 0);
        RealmFx.send(level, RealmFx.RED | RealmFx.CHARGE, m, chest(m), new Vec3(1.2, m.getBbHeight() * 0.62, 0), 16, 1.4F);
        sound(level, m.position(), WHINE, 3F, 1.2F);
        sound(level, m.position(), "eeeabsmobs:entity.relic_annihilator.active_scope", 3F, 0.8F);
        int i = 0;
        for (ServerPlayer p : nearest(m, ps, 4)) {
            RealmFx.on(level, RealmFx.RED | RealmFx.LOCK, p, 14, 1);
            for (int k = 0; k < 3; k++, i++) {
                Vec3 lead = p.position().add(p.getDeltaMovement().scale(8));
                Vec3 spot = Powers.floor(level, k == 0 ? lead : lead.add((level.random.nextDouble() - 0.5) * 8, 0, (level.random.nextDouble() - 0.5) * 8));
                long born = now + 10 + i * 3L;
                Vec3 sky = spot.add(0, 7, 0);
                at(s, born, () -> {
                    RealmFx.send(level, RealmFx.RED | RealmFx.STAR, sky, sky, STAR_FALL, 0.9F);
                    RealmFx.send(level, RealmFx.RED | RealmFx.DISC, spot, spot, STAR_FALL, 3.5F);
                    sound(level, sky, "minecraft:block.beacon.activate", 1.5F, 1.6F);
                });
                at(s, born + STAR_FALL - 4, () -> RealmFx.send(level, RealmFx.RED | RealmFx.BOLT, sky, spot, 6, 0.3F));
                at(s, born + STAR_FALL, () -> {
                    RealmFx.send(level, RealmFx.RED | RealmFx.SUPERNOVA, spot, spot, 16, 4F);
                    sound(level, spot, "minecraft:entity.generic.explode", 2.5F, 1.1F);
                    sound(level, spot, EMP, 2F, 1.4F);
                    shake(level, spot, 14F, 0.25F, 8);
                    for (LivingEntity v : foes(level, m, spot, 3.5, 3))
                        if (strike(m, v, 0.9F, true)) {
                            knock(v, spot, 1.0, 0.7);
                            v.setSecondsOnFire(3);
                        }
                });
            }
        }
    }

    // ------------------------------------------------------------------ red eruption (overloaded)

    private static void eruption(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now) {
        pin(m, s, now, 32);
        face(m, ps.get(0).position());
        // both arms up overhead, then down into the floor
        clip(level, m, Clip.ERUPTION, 0);
        RealmFx.on(level, RealmFx.RED | RealmFx.ARCS, m, 14, 1.4F);
        sound(level, m.position(), snd("hum"), 3F, 0.6F);
        sound(level, m.position(), WHINE, 3F, 0.8F);
        long slam = now + 12;
        at(s, slam, () -> {
            Vec3 c = m.position();
            sound(level, c, snd("shake_ground"), 4F, 0.7F);
            sound(level, c, snd("blast"), 3F, 0.7F);
            shake(level, c, 26F, 0.4F, 14);
            RealmFx.send(level, RealmFx.RED | RealmFx.RING, c, c, 14, 7F);
            RealmFx.send(level, RealmFx.RED | RealmFx.BURST, c.add(0, 0.6, 0), c, 12, 6F);
            // lines of geysers cracking out toward each of you (and to the sides of you), then one under where you stood
            List<Vec3> dirs = new ArrayList<>();
            for (ServerPlayer p : nearest(m, players(level, m), 3)) {
                Vec3 d = flat(p.position().subtract(c));
                dirs.add(d);
                dirs.add(d.yRot(0.55F));
                dirs.add(d.yRot(-0.55F));
                geyser(level, m, s, Powers.floor(level, p.position()), 18, 6F, 1.1F);
            }
            for (Vec3 d : dirs) {
                for (int i = 2; i < 22; i += 2) {
                    Vec3 at = Powers.floor(level, c.add(d.scale(i)));
                    geyser(level, m, s, at, 4 + i * 2 / 3, 3.2F + i * 0.06F, 0.8F);
                }
            }
        });
    }
}
