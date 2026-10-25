package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityElectromagnetic;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntitySurge;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityTelegraph;
import com.eeeab.eeeabsmobs.sever.entity.effect.projectile.EntityAnnihilatorMissile;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.eeeab.eeeabsmobs.sever.init.EffectInit;
import com.eeeab.eeeabsmobs.sever.init.ParticleInit;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 * The Realm Warden's fight, made harder: between its own blows it makes <b>one move of ours at a time</b>, a breath between, each
 * shown before it lands. Everything is the mod's own: its surges, the guardians' electromagnetic shockwaves, the Annihilator's
 * missiles, its telegraph rings, its electrified effect, its sounds. Hits are its own melee ({@code mobAttack}) scaled from its live
 * attack damage, so the datapack's armor rules apply.
 * <ul>
 * <li><b>Surge Lance</b>: it pounds the floor and the Warden's surges spring up in a line racing out at each of you (a fan of three in
 * its second phase). The line crackles first: step off it.</li>
 * <li><b>Overcharge</b>: it stands and charges inside its own blue ring, then both fists come down and discharges: shockwaves roll
 * out on every side and whoever is on the floor inside the ring is struck. Get out or be in the air. Twice, and ringed with surges,
 * in its second phase.</li>
 * <li><b>Conduction Mark</b>: one of you (two in its second phase) is marked, a ring of sparks closing on you; when it closes, lightning
 * leaps from the Warden to you and on to anyone within six blocks of you. Spread out.</li>
 * <li><b>Booster Rush</b>: it turns on the farthest of you, the booster on its back roars, and it charges down the lane it drew;
 * whatever is in the lane is thrown; it ends in a stomp.</li>
 * <li><b>Missile Rain</b>: its telegraph rings come up round each of you and the Annihilator's missiles are fired high off its back,
 * coming down on the rings.</li>
 * </ul>
 * While it charges or rushes it has no AI of its own ("pinned"), and it can be hit: those are the openings.
 */
public final class RealmFight {
    private static final String PIN = "GroidRealmPin";
    private static final double RANGE = 32;
    private static final int BLUE = -16744193, RED = -57312;

    private record Task(long at, Runnable run) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        long next = -1, pinUntil;
        int last = -1;
    }

    private static final Map<EntityRealmWarden, State> STATES = new WeakHashMap<>();

    public enum Move { LANCE, OVERCHARGE, MARK, RUSH, RAIN }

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
            if (!CineConfig.on(CineConfig.REALM_WARDEN_FIGHT) || !m.isActive() || RealmDirector.held(m)) continue;
            if (s == null) STATES.put(m, s = new State());
            // a breath after it wakes before the first
            if (s.next < 0) s.next = now + 100;
            if (now < s.next || !ready(m)) continue;
            List<ServerPlayer> ps = players(level, m);
            if (ps.isEmpty()) continue;
            int move;
            do move = level.random.nextInt(Move.values().length); while (move == s.last);
            start(level, m, s, Move.values()[move], ps, now);
        }
    }

    /** Free to start a move: on the floor, between its own animations, not leaping. */
    private static boolean ready(EntityRealmWarden m) {
        return m.getAnimation() == AnimatedEntity.NO_ANIMATION && m.onGround() && m.getLeapStage() == EntityRealmWarden.LeapStage.LEAP
                && !m.getPersistentData().contains(PIN);
    }

    /** One move now ({@code /groid realm move <name>} too). */
    public static void start(ServerLevel level, EntityRealmWarden m, Move move, long now) {
        List<ServerPlayer> ps = players(level, m);
        if (ps.isEmpty()) return;
        start(level, m, STATES.computeIfAbsent(m, k -> new State()), move, ps, now);
    }

    private static void start(ServerLevel level, EntityRealmWarden m, State s, Move move, List<ServerPlayer> ps, long now) {
        boolean mad = m.isSecondPhase();
        s.last = move.ordinal();
        int took = switch (move) {
            case LANCE -> lance(level, m, s, ps, now, mad);
            case OVERCHARGE -> overcharge(level, m, s, now, mad);
            case MARK -> mark(level, m, s, ps, now, mad);
            case RUSH -> rush(level, m, s, ps, now, mad);
            case RAIN -> rain(level, m, s, ps, now, mad);
        };
        s.next = now + took + (mad ? 70 : 120) + level.random.nextInt(mad ? 40 : 60);
    }

    private static List<ServerPlayer> players(ServerLevel level, EntityRealmWarden m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private static List<LivingEntity> foes(ServerLevel level, EntityRealmWarden m, Vec3 c, double r, double h) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, h, r),
                v -> v != m && v.isAlive() && !m.isAlliedTo(v) && !(v instanceof ServerPlayer p && (p.isCreative() || p.isSpectator()))
                        && v.position().subtract(c).horizontalDistance() <= r);
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ helpers

    /** Its own blow, {@code mult} of its live attack damage; {@code shock} leaves (or deepens) the mod's electrified. */
    private static boolean strike(EntityRealmWarden m, LivingEntity v, float mult, boolean shock) {
        float dmg = (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult;
        if (!v.hurt(m.damageSources().mobAttack(m), dmg)) return false;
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

    /** Machine sounds from the pack (EEEAB's relicrons and guardians, the Harbinger's, the Engineer's beeper); a missing mod is silent. */
    private static final String LOCK = "eeeabsmobs:infrared_ray.target_lock", WHINE = "eeeabsmobs:entity.nameless_guardian.accumulating",
            PULSE = "eeeabsmobs:entity.relic_observer.electric_pulse", SCOPE = "eeeabsmobs:entity.relic_annihilator.active_scope",
            MISSILE = "eeeabsmobs:entity.relic_annihilator.launch", WINDUP = "eeeabsmobs:entity.relic_earthshaker.pre_attack",
            BEEP = "illageandspillage:entity.engineer.beeper.beep", EMP = "cataclysm:emp_activated", MODE = "cataclysm:harbinger_mode_change",
            SPOOL = "cataclysm:harbinger_charge_prepare", DASH = "cataclysm:harbinger_charge";

    private static void play(EntityRealmWarden m, Animation a) {
        m.playAnimation(a);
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

    private static void ring(ServerLevel level, Vec3 c, double r, ParticleOptions type) {
        int pts = (int) Math.max(10, r * 5);
        for (int i = 0; i < pts; i++) {
            double a = Math.PI * 2 * i / pts;
            level.sendParticles(type, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0.03, 0, 0.0);
        }
    }

    private static void line(ServerLevel level, Vec3 a, Vec3 b, double step, ParticleOptions type, int each) {
        Vec3 d = b.subtract(a);
        int n = Math.max(1, (int) (d.length() / step));
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.add(d.scale(i / (double) n));
            level.sendParticles(type, p.x, p.y, p.z, each, 0.05, 0.05, 0.05, 0.0);
        }
    }

    /** A crackling bolt, jagged: the visible arc of Conduction Mark. */
    private static void bolt(ServerLevel level, Vec3 a, Vec3 b) {
        Vec3 prev = a;
        int seg = Math.max(3, (int) (a.distanceTo(b) / 2));
        for (int i = 1; i <= seg; i++) {
            Vec3 q = a.lerp(b, i / (double) seg);
            if (i < seg) q = q.add((level.random.nextDouble() - 0.5) * 1.2, (level.random.nextDouble() - 0.5) * 1.2, (level.random.nextDouble() - 0.5) * 1.2);
            line(level, prev, q, 0.3, ParticleTypes.ELECTRIC_SPARK, 2);
            prev = q;
        }
        line(level, a, b, 1.6, ParticleInit.GUARDIAN_SPARK.get(), 1);
    }

    /** Fire and smoke out of the booster on its back. */
    private static void booster(ServerLevel level, EntityRealmWarden m, int n) {
        Vec3 back = Vec3.directionFromRotation(0, m.yBodyRot).scale(-1.25);
        Vec3 at = m.position().add(back).add(0, m.getBbHeight() * 0.62, 0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, n, 0.2, 0.2, 0.2, 0.04);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y - 0.3, at.z, n / 2 + 1, 0.2, 0.2, 0.2, 0.03);
    }

    // ------------------------------------------------------------------ surge lance

    private static int lance(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        pin(m, s, now, 40);
        face(m, ps.get(0).position());
        play(m, EntityRealmWarden.GROUND_POUND_ANIMATION);
        sound(level, m.position(), snd("short_hum"), 2F, 0.8F);
        sound(level, m.position(), WINDUP, 2F, 0.9F);
        List<ServerPlayer> aim = new ArrayList<>(ps);
        aim.sort(Comparator.comparingDouble(m::distanceToSqr));
        float[] fan = mad ? new float[]{-20, 0, 20} : new float[]{0};
        for (ServerPlayer p : aim.subList(0, Math.min(3, aim.size()))) {
            Vec3 dir0 = flat(p.position().subtract(m.position()));
            double len = Math.min(26, Math.sqrt(m.distanceToSqr(p)) + 7);
            for (float off : fan) {
                Vec3 dir = dir0.yRot(off * Mth.DEG_TO_RAD);
                Vec3 o = m.position().add(dir.scale(1.6));
                for (long t = now; t < now + 17; t += 2) at(s, t, () -> line(level, o.add(0, 0.2, 0), o.add(dir.scale(len)).add(0, 0.2, 0), 0.8, ParticleTypes.ELECTRIC_SPARK, 1));
                float yaw = (float) Math.atan2(dir.z, dir.x);
                at(s, now + 17, () -> {
                    for (int i = 0; i < len; i++) {
                        Vec3 at = Powers.floor(level, o.add(dir.scale(i)));
                        level.addFreshEntity(new EntitySurge(level, at.x, at.y, at.z, yaw, i / 2, m));
                    }
                });
            }
        }
        return 40;
    }

    // ------------------------------------------------------------------ overcharge

    private static final int CHARGE = 44;

    private static int overcharge(ServerLevel level, EntityRealmWarden m, State s, long now, boolean mad) {
        int took = CHARGE + (mad ? 34 : 18);
        pin(m, s, now, took);
        Vec3 c = m.position();
        double r = mad ? 11 : 9;
        EntityTelegraph.spawn(level, c.add(0, 0.1, 0), CHARGE, BLUE, (float) r);
        sound(level, c, snd("hum"), 3F, 0.7F);
        sound(level, c, MODE, 3F, 0.9F);
        at(s, now + 6, () -> sound(level, c, WHINE, 4F, 0.9F));
        for (long t = now; t < now + CHARGE; t += 2) {
            long tt = t;
            at(s, t, () -> {
                float k = (tt - now) / (float) CHARGE;
                Vec3 body = m.position().add(0, m.getBbHeight() * 0.6, 0);
                level.sendParticles(ParticleInit.GUARDIAN_SPARK.get(), body.x, body.y, body.z, 2 + (int) (6 * k), 1.0, 1.3, 1.0, 0.05);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, body.x, body.y, body.z, 3 + (int) (10 * k), 1.2, 1.6, 1.2, 0.25);
                ring(level, c, r * (1 - k) + 1.5 * k, ParticleTypes.ELECTRIC_SPARK);
                if ((tt - now) % 14 == 0) sound(level, c, snd("short_hum"), 2.5F, 0.8F + 0.6F * k);
            });
        }
        // both fists come down on the discharge (the slam is its tick 12)
        at(s, now + CHARGE - 12, () -> play(m, EntityRealmWarden.DOUBLE_FIST_SLAM_ANIMATION));
        at(s, now + CHARGE, () -> discharge(level, m, c, r, 0F, mad));
        if (mad) at(s, now + CHARGE + 16, () -> discharge(level, m, c, r, 11.25F, true));
        return took;
    }

    private static void discharge(ServerLevel level, EntityRealmWarden m, Vec3 c, double r, float turn, boolean mad) {
        sound(level, c, snd("shock"), 4F, 0.9F);
        sound(level, c, snd("blast"), 3F, 0.8F);
        sound(level, c, EMP, 4F, 0.9F);
        EntityCameraShake.cameraShake(level, c, 30F, 0.25F, 0, 18);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1, c.z, 120, r * 0.4, 1, r * 0.4, 0.6);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
        for (int i = 0; i < 16; i++) {
            float yaw = m.getYRot() + turn + i * 22.5F;
            EntityElectromagnetic.shoot(level, m, c.add(Vec3.directionFromRotation(0, yaw).scale(2.5)), 2.5F, 13, 1, yaw, false);
        }
        if (mad && turn == 0F) {
            for (int ring = 0; ring < 2; ring++) {
                double rr = 6 + ring * 5;
                int n = 10 + ring * 6;
                for (int i = 0; i < n; i++) {
                    float a = (float) (i * Math.PI * 2 / n);
                    Vec3 at = Powers.floor(level, c.add(Mth.cos(a) * rr, 0, Mth.sin(a) * rr));
                    level.addFreshEntity(new EntitySurge(level, at.x, at.y, at.z, a, 4 + ring * 5, m));
                }
            }
        }
        for (LivingEntity v : foes(level, m, c, r, 3)) {
            // the floor carries it: off the floor, you are over it
            if (!v.onGround() && v.getY() - c.y > 0.6) continue;
            if (strike(m, v, 1.0F, true)) knock(v, c, 1.1, 0.45);
        }
    }

    // ------------------------------------------------------------------ conduction mark

    private static final int MARK = 70;

    private static int mark(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        List<ServerPlayer> pool = new ArrayList<>(ps);
        int n = Math.min(mad ? 2 : 1, pool.size());
        sound(level, m.position(), snd("hum"), 3F, 1.3F);
        for (int i = 0; i < n; i++) {
            ServerPlayer p = pool.remove(level.random.nextInt(pool.size()));
            p.addEffect(new MobEffectInstance(MobEffects.GLOWING, MARK + 10, 0, false, false));
            sound(level, p.position(), LOCK, 2F, 1F);
            for (long t = now; t < now + MARK; t += 3) {
                long tt = t;
                at(s, t, () -> {
                    if (!p.isAlive()) return;
                    float k = (tt - now) / (float) MARK;
                    ring(level, p.position(), 4.5 - 3.9 * k, ParticleTypes.ELECTRIC_SPARK);
                    level.sendParticles(ParticleInit.GUARDIAN_SPARK.get(), p.getX(), p.getY() + 1, p.getZ(), 1 + (int) (3 * k), 0.4, 0.6, 0.4, 0.02);
                    if ((tt - now) % 18 == 0 && tt > now) sound(level, p.position(), BEEP, 1.4F, 0.9F + 0.6F * k);
                });
            }
            at(s, now + MARK, () -> {
                if (!p.isAlive() || p.isRemoved() || p.level() != level || m.distanceToSqr(p) > 48 * 48) return;
                Vec3 from = m.position().add(0, m.getBbHeight() * 0.72, 0);
                Vec3 to = p.position().add(0, 1, 0);
                bolt(level, from, to);
                sound(level, to, snd("shock"), 3F, 1.2F);
                sound(level, to, "minecraft:entity.lightning_bolt.impact", 1.5F, 1.4F);
                sound(level, to, PULSE, 2.5F, 1.1F);
                strike(m, p, 0.8F, true);
                // and on to whoever stands near the bearer
                for (LivingEntity v : foes(level, m, p.position(), 6, 3)) {
                    if (v == p) continue;
                    bolt(level, to, v.position().add(0, v.getBbHeight() * 0.5, 0));
                    strike(m, v, 0.8F, true);
                }
            });
        }
        return MARK;
    }

    // ------------------------------------------------------------------ booster rush

    private static final int WIND = 26, RUSH = 16;

    private static int rush(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        ServerPlayer p = ps.stream().filter(q -> m.distanceToSqr(q) <= 28 * 28).max(Comparator.comparingDouble(m::distanceToSqr)).orElse(ps.get(0));
        int took = WIND + RUSH + 12;
        pin(m, s, now, took);
        sound(level, m.position(), snd("short_hum"), 2F, 0.9F);
        sound(level, m.position(), SPOOL, 3F, 0.9F);
        at(s, now + WIND / 2, () -> sound(level, m.position(), LOCK, 3F, 0.9F));
        Vec3[] dir = {flat(p.position().subtract(m.position()))};
        double speed = mad ? 1.6 : 1.35;
        double len = speed * RUSH;
        for (long t = now; t < now + WIND; t++) {
            long tt = t;
            at(s, t, () -> {
                // it tracks you for the first half, then the lane is set
                if (tt - now < WIND / 2 && p.isAlive()) dir[0] = flat(p.position().subtract(m.position()));
                face(m, m.position().add(dir[0]));
                booster(level, m, (tt - now) > WIND / 2 ? 4 : 1);
                if ((tt - now) % 6 == 0) sound(level, m.position(), snd("airflow"), 1.5F, 0.7F + (tt - now) / (float) WIND);
                if ((tt - now) % 2 == 0) {
                    Vec3 o = m.position().add(0, 0.2, 0);
                    Vec3 sd = new Vec3(-dir[0].z, 0, dir[0].x).scale(1.3);
                    line(level, o.add(sd), o.add(sd).add(dir[0].scale(len)), 1.0, ParticleTypes.ELECTRIC_SPARK, 1);
                    line(level, o.subtract(sd), o.subtract(sd).add(dir[0].scale(len)), 1.0, ParticleTypes.ELECTRIC_SPARK, 1);
                }
            });
        }
        Set<UUID> hit = new HashSet<>();
        boolean[] stopped = {false};
        at(s, now + WIND, () -> {
            sound(level, m.position(), snd("launch"), 2.5F, 1F);
            sound(level, m.position(), snd("whoosh"), 2F, 0.7F);
            sound(level, m.position(), DASH, 3F, 1F);
        });
        for (long t = now + WIND; t < now + WIND + RUSH; t++) {
            at(s, t, () -> {
                if (stopped[0]) return;
                Vec3 d = dir[0];
                m.move(MoverType.SELF, new Vec3(d.x * speed, -0.5, d.z * speed));
                face(m, m.position().add(d));
                booster(level, m, 6);
                level.sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 0.3, m.getZ(), 3, 0.6, 0.1, 0.6, 0.02);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(1.0).move(d.scale(0.8)),
                        v -> v != m && v.isAlive() && !m.isAlliedTo(v))) {
                    if (!hit.add(v.getUUID())) continue;
                    if (strike(m, v, 1.1F, true)) knock(v, m.position().subtract(d), 1.8, 0.55);
                    sound(level, v.position(), snd("attack"), 2F, 1F);
                    EntityCameraShake.cameraShake(level, v.position(), 12F, 0.2F, 0, 8);
                }
                if (m.horizontalCollision) {
                    stopped[0] = true;
                    EntityCameraShake.cameraShake(level, m.position(), 16F, 0.3F, 0, 10);
                    sound(level, m.position(), snd("shake_ground"), 2.5F, 1F);
                }
            });
        }
        at(s, now + WIND + RUSH, () -> play(m, EntityRealmWarden.STOMP_ANIMATION2));
        return took;
    }

    // ------------------------------------------------------------------ missile rain

    private static int rain(ServerLevel level, EntityRealmWarden m, State s, List<ServerPlayer> ps, long now, boolean mad) {
        pin(m, s, now, 36);
        face(m, ps.get(0).position());
        sound(level, m.position(), snd("hum"), 3F, 0.9F);
        sound(level, m.position(), SCOPE, 3F, 1F);
        for (ServerPlayer p : ps) sound(level, p.position(), LOCK, 1.5F, 1.1F);
        List<Vec3> marks = new ArrayList<>();
        int each = mad ? 6 : 4;
        for (ServerPlayer p : ps.subList(0, Math.min(4, ps.size()))) {
            for (int i = 0; i < each; i++) {
                Vec3 at = i == 0 ? p.position() : p.position().add((level.random.nextDouble() - 0.5) * 9, 0, (level.random.nextDouble() - 0.5) * 9);
                at = Powers.floor(level, at);
                marks.add(at);
                EntityTelegraph.spawn(level, at.add(0, 0.1, 0), 50, RED, 2.4F);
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
                missile.shoot(up.x, up.y, up.z, 0.5F, 6F);
                level.addFreshEntity(missile);
                booster(level, m, 3);
                sound(level, from, side == 0 ? snd("launch") : MISSILE, 1.5F, 0.9F + level.random.nextFloat() * 0.3F);
            });
        }
        return 36 + marks.size() * 2;
    }
}
