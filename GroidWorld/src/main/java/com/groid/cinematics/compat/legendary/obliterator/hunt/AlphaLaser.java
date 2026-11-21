package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The Annihilation Alpha's <b>eye laser</b>: with its quarry in sight {@link #NEAR} to {@link #FAR} blocks off, it stops, its eyes <b>charge</b>
 * ({@link #CHARGE} ticks, a thin red line already on them) and it fires twin beams for {@link #FIRE} ticks, a pulse every {@link #PULSE}. The aim
 * <b>sweeps after its quarry</b> the whole time ({@link #TURN_CHARGE} degrees a tick while it charges, {@link #TURN_FIRE} while it fires: fast enough
 * that running sideways does not shake it; cover does, since walls stop the beam). The burst is short, and it hunts on until it fires again after
 * {@link #COOL_MIN} to {@link #COOL_MAX} ticks.
 * <p>
 * The beams are an {@link AlphaBeam} (its own model) between its eyes; the sounds are the Obliterator's own laser and the harm is Legendary Monsters' own
 * {@code laser} damage, caused by the Alpha, so its {@link Pursuers#ALPHA_STAT} scaling applies to it like any of its blows. Each pulse is {@link #HARM}
 * of its live attack damage ({@link Pursuers#attack}: the pack's datapack and levelling are on it; never under a plain slash's). The laser does not unmake (take hearts off) the way its bite does.
 */
public final class AlphaLaser {
    public static final int NEAR = 6, FAR = 40, CHARGE = 24, FIRE = 24, PULSE = 4, COOL_MIN = 100, COOL_MAX = 160;
    /** Its charge sound runs 2.14 s and builds to its end: played this much faster it ends as the charge does (2.14 / 1.8 = 1.19 s = CHARGE ticks). */
    public static final float CHARGE_PITCH = 1.8F;
    /** The share of its target's armour (and toughness) the laser goes through. */
    public static final float PIERCE = 0.5F;
    public static final float HARM = 0.3F, TURN_CHARGE = 12F, TURN_FIRE = 5F;
    /** Between its eyes: this high on the Alpha as drawn (its model, scaled) and this far in front of its middle. */
    public static final double EYE_Y = 6.15, EYE_FORWARD = 0.75;
    private static final double REACH = FAR + 10, WIDTH = 0.8;
    private static final ResourceKey<DamageType> LASER = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("legendary_monsters", "laser"));
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> TEAM = net.minecraft.tags.TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("legendary_monsters", "annihilation_team"));
    static final String HOLD = "GroidAlphaLaser";

    private static final class Shot {
        int phase;                // 0 waiting, 1 charging, 2 firing
        int tick;
        int next = 60;            // the first shot comes a while after it arrives
        boolean force;            // dev: the next shot whatever it is doing
        Vec3 dir = new Vec3(0, 0, 1);
        AlphaBeam fx;
    }

    private static final Map<Mob, Shot> SHOTS = new WeakHashMap<>();

    private AlphaLaser() {}

    /** Every server tick, for an Alpha hunting {@code p} in its own world. {@code free}: not mid-move of its own, not leaving. */
    static void tick(ServerLevel level, Mob m, ServerPlayer p, boolean free) {
        Shot s = SHOTS.computeIfAbsent(m, k -> new Shot());
        if (s.phase == 0) {
            if (--s.next > 0 || !(free || s.force)) return;
            double d = m.distanceTo(p);
            if (d < NEAR || d > FAR || !m.hasLineOfSight(p)) return;
            s.phase = 1;
            s.tick = 0;
            s.force = false;
            s.dir = want(m, p);
            m.getPersistentData().putBoolean(HOLD, true);
            m.setNoAi(true);                                                   // it stands for the shot: its own moves wait
            m.getNavigation().stop();
            m.setDeltaMovement(0, Math.min(0, m.getDeltaMovement().y), 0);
            pose(m, 1);
            play(level, m, "annihilation_laser_charge", SoundEvents.BEACON_POWER_SELECT, 2.0F, CHARGE_PITCH);
        }
        if (!m.isAlive() || p.level() != level || !p.isAlive()) {
            stop(m);
            return;
        }
        s.tick++;
        s.dir = turn(s.dir, want(m, p), s.phase == 1 ? TURN_CHARGE : TURN_FIRE);
        face(m, s.dir);
        Vec3 from = mid(m);
        Vec3 to = end(level, m, from, s.dir);
        beam(level, s, from, to);
        if (s.phase == 1) {
            if (s.tick >= CHARGE) {
                s.phase = 2;
                s.tick = 0;
                pose(m, 2);
                play(level, m, "single_annihilation_laser_shoot", SoundEvents.GUARDIAN_ATTACK, 2.4F, 1.1F);
            }
            return;
        }
        if ((s.tick - 1) % PULSE == 0) pulse(level, m, from, to);
        if (s.tick >= FIRE) stop(m);
    }

    /** The shot is over (or cut short): it hunts on, and fires again in a while. */
    static void stop(Mob m) {
        Shot s = SHOTS.get(m);
        if (s != null && s.phase != 0) {
            s.phase = 0;
            s.next = COOL_MIN + m.getRandom().nextInt(COOL_MAX - COOL_MIN);
            if (s.fx != null) s.fx.discard();
            s.fx = null;
            pose(m, 0);
        }
        release(m);
    }

    /** Gives it its AI back if a shot was holding it (also on load: a world saved mid-shot). */
    static void release(Mob m) {
        if (m.getPersistentData().getBoolean(HOLD)) {
            m.getPersistentData().remove(HOLD);
            if (!m.getPersistentData().getBoolean(Pursuers.LEAVING)) m.setNoAi(false);
        }
    }

    /** Dev: its next shot as soon as it can see its quarry in range, cutting short whatever move it is in. */
    static void soon(Mob m) {
        Shot s = SHOTS.computeIfAbsent(m, k -> new Shot());
        if (s.phase != 0) return;
        s.next = 0;
        s.force = true;
        Pursuers.calm(m);
    }

    static boolean firing(Mob m) {
        Shot s = SHOTS.get(m);
        return s != null && s.phase != 0;
    }

    /** True for the laser's harm (not a bite). */
    static boolean laser(DamageSource source) {
        return source.is(LASER);
    }

    private static void pose(Mob m, int state) {
        if (m instanceof AnnihilationAlpha a) a.setLaser(state);
    }

    /** The beams between its eyes: put (or moved) where it looks, as long as the shot reaches, and the charge-up's sparks at its eyes. */
    private static void beam(ServerLevel level, Shot s, Vec3 from, Vec3 to) {
        if (s.fx == null || s.fx.isRemoved()) {
            var type = HuntEntities.beamType();
            if (type == null || !(type.create(level) instanceof AlphaBeam b)) {
                com.groid.cinematics.GroidCinematics.LOG.warn("[hunt] Alpha laser: no beam entity ({})", type);
                return;
            }
            s.fx = b;
            b.moveTo(from.x, from.y, from.z);
            boolean added = level.addFreshEntity(b);
            com.groid.cinematics.GroidCinematics.LOG.info("[hunt] Alpha laser beam entity {} added: {}", b.getId(), added);
        }
        double yaw = Math.toDegrees(Math.atan2(-s.dir.x, s.dir.z)), pitch = -Math.toDegrees(Math.asin(Mth.clamp(s.dir.y, -1, 1)));
        s.fx.setPos(from.x, from.y, from.z);
        s.fx.set(s.phase, (float) from.distanceTo(to), (float) yaw, (float) pitch);
        if (s.phase == 1) level.sendParticles(new DustParticleOptions(new Vector3f(1F, 0.05F, 0.05F), 1.4F), from.x, from.y, from.z, 2, 0.3, 0.1, 0.3, 0);
    }

    private static void pulse(ServerLevel level, Mob m, Vec3 from, Vec3 to) {
        var types = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        DamageSource src = types.getHolder(LASER).map(h -> new DamageSource(h, m)).orElseGet(() -> m.damageSources().mobAttack(m));
        float harm = Math.max(Pursuers.slash(), Pursuers.attack(m)) * HARM;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(WIDTH + 1), v -> v != m && v.isAlive() && !(v instanceof HuntMob) && !v.getType().is(TEAM))) {
            if (e instanceof Mob o && o.getPersistentData().getBoolean(Pursuers.TAG)) continue;
            if (distToSegment(e.getBoundingBox().getCenter(), from, to) > WIDTH + e.getBbWidth() * 0.5) continue;
            float before = e.getHealth();
            if (e.hurt(src, harm)) com.groid.cinematics.GroidCinematics.LOG.info("[hunt] Alpha laser: {} for {} ({} of a slash, before its scaling): {} -> {}",
                    e.getName().getString(), harm, HARM, before, e.getHealth());
            if (e.getHealth() < before) level.sendParticles(new DustParticleOptions(new Vector3f(1F, 0.1F, 0.1F), 0.9F), e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 6, 0.35, 0.4, 0.35, 0);
        }
        level.sendParticles(new DustParticleOptions(new Vector3f(1F, 0.15F, 0.1F), 2.2F), to.x, to.y, to.z, 14, 0.4, 0.4, 0.4, 0);
    }

    /** Where the line along {@code dir} stops: the first wall, or its reach. */
    private static Vec3 end(ServerLevel level, Mob m, Vec3 from, Vec3 dir) {
        Vec3 far = from.add(dir.scale(REACH));
        return level.clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getLocation();
    }

    /** Between its eyes, from where it stands and faces. */
    public static Vec3 mid(Mob m) {
        double yaw = Math.toRadians(m.getYRot());
        return m.position().add(0, EYE_Y, 0).add(-Math.sin(yaw) * EYE_FORWARD, 0, Math.cos(yaw) * EYE_FORWARD);
    }

    /** The way from its eyes to its quarry's chest. */
    private static Vec3 want(Mob m, ServerPlayer p) {
        Vec3 d = p.getEyePosition().subtract(0, 0.3, 0).subtract(mid(m));
        return d.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : d.normalize();
    }

    /** {@code dir} turned toward {@code to} by at most {@code max} degrees. */
    private static Vec3 turn(Vec3 dir, Vec3 to, float max) {
        double angle = Math.acos(Mth.clamp(dir.dot(to), -1, 1));
        double lim = Math.toRadians(max);
        if (angle <= lim || angle < 1e-4) return to;
        double t = lim / angle, sin = Math.sin(angle);
        return dir.scale(Math.sin((1 - t) * angle) / sin).add(to.scale(Math.sin(t * angle) / sin)).normalize();
    }

    private static void face(Mob m, Vec3 dir) {
        float yaw = (float) (Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90);
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
    }

    private static void play(ServerLevel level, Mob m, String lm, SoundEvent fallback, float volume, float pitch) {
        SoundEvent own = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("legendary_monsters", lm));
        level.playSound(null, m.blockPosition(), own != null ? own : fallback, SoundSource.HOSTILE, volume, pitch);
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Math.max(0, Math.min(1, p.subtract(a).dot(ab) / ab.lengthSqr()));
        return p.distanceTo(a.add(ab.scale(t)));
    }
}
