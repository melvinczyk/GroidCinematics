package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.wisp.Wisps;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>Watchers</b>: Wandering Eyes (the Space Station's own scouts), the Obliterator's eyes in every world once the Dragon is dead. One comes out
 * of nothing near a player (often in the End, now and then anywhere else, day or night), drifts in to look, and blinks out after a while. One that
 * keeps a player in sight (at most {@code huntSight} blocks, a clear line) for {@code huntScanSeconds} puts a {@link Mark} on them, then drifts off.
 * Break the line or go unseen and the scan falls back; <b>kill any Wandering Eye</b> and the Mark goes down by one.
 */
public final class Watchers {
    public static final String TAG = "GroidWatcher";
    private static final ResourceLocation EYE = new ResourceLocation("legendary_monsters", "wandering_eye");
    private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.44F, 0.76F, 0.35F), 1.1F);
    /** Seconds a Watcher stays before it blinks out (unless it is in the middle of a scan). */
    private static final int STAY = 90;

    private static final class Scan {
        UUID player;
        int ticks;
        long cool, born;
        Vec3 goal;
    }

    private static final Map<UUID, Scan> SCANS = new HashMap<>();

    private Watchers() {}

    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(EYE);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || !available()) return;
        boolean on = CineConfig.on(CineConfig.HUNT) && HuntState.on(level.getServer());
        long now = level.getGameTime();
        if (on && now % 20 == 7) for (ServerPlayer p : level.players()) if (eligible(p)) trySpawn(level, p);
        for (ServerPlayer p : level.players()) {
            if (!eligible(p)) continue;
            for (Mob eye : eyesAround(level, p, 96)) {
                if (!on) blink(level, eye);
                else tick(level, eye, now);
            }
        }
    }

    private static boolean eligible(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative();
    }

    private static List<Mob> eyesAround(ServerLevel level, ServerPlayer p, double r) {
        return level.getEntitiesOfClass(Mob.class, new AABB(p.position(), p.position()).inflate(r), e -> e.getPersistentData().getBoolean(TAG) && e.isAlive());
    }

    // ------------------------------------------------------------------ spawning

    private static void trySpawn(ServerLevel level, ServerPlayer p) {
        double chance;
        int cap;
        if (level.dimension() == Level.END) {
            chance = 0.05;                                                 // about one every 20 s, up to three: its own sea
            cap = 3;
        } else {
            chance = level.dimension() == Level.OVERWORLD && !level.isDay() ? 0.008 : 0.005;   // one every two to three minutes
            cap = 1;
        }
        if (Mark.get(p) >= Mark.MAX || eyesAround(level, p, 110).size() >= cap || level.random.nextDouble() > chance) return;
        spawn(level, p, 40, 60);
    }

    /** One Watcher in open air {@code near} to {@code far} blocks from {@code p}. Null if no room was found. */
    public static Mob spawn(ServerLevel level, ServerPlayer p, double near, double far) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(EYE);
        if (type == null) return null;
        for (int tries = 0; tries < 20; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            double y = p.getY() + 3 + level.random.nextDouble() * 10;
            Vec3 at = new Vec3(p.getX() + Math.cos(a) * r, y, p.getZ() + Math.sin(a) * r);
            if (!(type.create(level) instanceof Mob eye)) return null;
            eye.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360F, 0);
            if (!level.hasChunkAt(eye.blockPosition()) || !level.noCollision(eye)) continue;
            eye.finalizeSpawn(level, level.getCurrentDifficultyAt(eye.blockPosition()), MobSpawnType.TRIGGERED, null, null);
            eye.setNoAi(true);                                             // not kept: left 128 blocks behind, it is gone
            eye.setNoGravity(true);
            eye.getPersistentData().putBoolean(TAG, true);
            level.addFreshEntity(eye);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 20, 0.3, 0.3, 0.3, 0.05);
            return eye;
        }
        return null;
    }

    /** It blinks out: back to wherever it looks from. */
    private static void blink(ServerLevel level, Mob eye) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, eye.getX(), eye.getY() + 0.5, eye.getZ(), 24, 0.3, 0.3, 0.3, 0.08);
        level.playSound(null, eye.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 0.5F, 1.4F);
        SCANS.remove(eye.getUUID());
        eye.discard();
    }

    // ------------------------------------------------------------------ one Watcher

    private static void tick(ServerLevel level, Mob eye, long now) {
        Scan s = SCANS.computeIfAbsent(eye.getUUID(), k -> new Scan());
        if (s.born == 0) s.born = now;
        if (now - s.born > 20L * STAY && s.ticks == 0) {
            blink(level, eye);
            return;
        }
        ServerPlayer target = null;
        ServerPlayer nearest = null;
        for (ServerPlayer p : level.players()) {
            if (!eligible(p)) continue;
            if (nearest == null || eye.distanceToSqr(p) < eye.distanceToSqr(nearest)) nearest = p;
            double sight = Mark.veiled(p, now) ? Math.min(15, CineConfig.HUNT_SIGHT.get()) : CineConfig.HUNT_SIGHT.get();
            if (eye.distanceTo(p) > sight || !seen(eye, p)) continue;
            if (target == null || p.getUUID().equals(s.player)) target = p;
        }
        int need = (int) Math.round(CineConfig.HUNT_SCAN_SECONDS.get() * 20) * (target != null && Mark.veiled(target, now) ? 2 : 1);
        if (now < s.cool || target == null || Mark.get(target) >= Mark.MAX) {
            if (s.ticks > 0) s.ticks = Math.max(0, s.ticks - 2);
            wander(level, eye, s, now < s.cool ? null : nearest);
            return;
        }
        if (!target.getUUID().equals(s.player)) {
            s.player = target.getUUID();
            s.ticks = 0;
            Wisps.warn(target, Wisps.Kind.HUNT_WATCHER, eye, compass(target, eye));
        }
        face(eye, target);
        s.ticks++;
        if (s.ticks % 4 == 0) ring(level, target, s.ticks / (double) need);
        if (s.ticks % 10 == 0) {
            level.playSound(null, target.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.get(), SoundSource.HOSTILE, 0.5F, 0.5F + 1.2F * s.ticks / need);
        }
        if (s.ticks >= need) {
            s.ticks = 0;
            s.cool = now + 20 * 25;                                         // it has its answer; it drifts off, and soon goes
            s.born = Math.min(s.born, now - 20L * (STAY - 20));
            s.goal = eye.position().add(eye.position().subtract(target.position()).normalize().scale(30));
            scanned(level, target, eye);
        }
    }

    /** A finished scan (a Watcher's, or a Seeker Drone's): one more Mark, and at the hunting level the hound is sent. */
    static void scanned(ServerLevel level, ServerPlayer target, Mob by) {
        int mark = Mark.add(target, 1);
        level.playSound(null, target.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 1.0F, 0.6F);
        level.sendParticles(GREEN, target.getX(), target.getY() + 1, target.getZ(), 40, 0.5, 0.9, 0.5, 0.02);
        Wisps.warn(target, Wisps.Kind.HUNT_SCANNED, by, mark);
        if (mark >= Mark.HUNTED) Pursuers.arm(target, Math.max(8, 30 - 5 * mark));
    }

    /** A clear line, and not hidden: invisible, or a carved pumpkin on the head. */
    private static boolean seen(Mob eye, ServerPlayer p) {
        if (p.isInvisible() || p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) return false;
        return eye.hasLineOfSight(p);
    }

    private static void face(Mob eye, ServerPlayer p) {
        Vec3 d = p.getEyePosition().subtract(eye.position());
        eye.setYRot((float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90));
        eye.yRotO = eye.getYRot();
        eye.setYHeadRot(eye.getYRot());
        eye.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
    }

    private static void ring(ServerLevel level, ServerPlayer p, double progress) {
        double r = 1.4 - 0.9 * Math.min(1, progress);
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12;
            level.sendParticles(GREEN, p.getX() + Math.cos(a) * r, p.getY() + 1.0, p.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    /** It drifts, through nothing; with someone to look for, it drifts in toward them (to some 20 blocks off and above), else anywhere. */
    private static void wander(ServerLevel level, Mob eye, Scan s, ServerPlayer seek) {
        if (seek != null && eye.distanceTo(seek) > 18) {
            Vec3 off = eye.position().subtract(seek.position()).multiply(1, 0, 1);
            off = off.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : off.normalize();
            s.goal = seek.position().add(off.scale(16)).add(0, 6, 0);
        } else if (s.goal == null || eye.position().distanceToSqr(s.goal) < 4) {
            s.goal = eye.position().add((level.random.nextDouble() - 0.5) * 40, (level.random.nextDouble() - 0.5) * 10, (level.random.nextDouble() - 0.5) * 40);
        }
        Vec3 d = s.goal.subtract(eye.position());
        if (d.lengthSqr() < 1e-4) return;
        Vec3 step = d.normalize().scale(seek != null ? 0.12 : 0.06);
        Vec3 next = eye.position().add(step);
        eye.setYRot((float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90));
        eye.setYHeadRot(eye.getYRot());
        eye.setXRot(0);
        eye.setPos(next);                                                  // a blocked step picks a new goal
        if (!level.noCollision(eye)) {
            eye.setPos(next.subtract(step));
            s.goal = null;
        }
    }

    private static String compass(ServerPlayer p, Mob eye) {
        double dx = eye.getX() - p.getX(), dz = eye.getZ() - p.getZ();
        double a = Math.toDegrees(Math.atan2(dz, dx));
        String[] n = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return n[(int) Math.floorMod(Math.round(a / 45.0), 8)];
    }

    // ------------------------------------------------------------------ killing one

    /** Any Wandering Eye, ours or the Station's own: its killer's Mark goes down by one. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob eye) || eye.level().isClientSide()) return;
        SCANS.remove(eye.getUUID());
        if (!EYE.equals(ForgeRegistries.ENTITY_TYPES.getKey(eye.getType()))) return;
        if (event.getSource().getEntity() instanceof ServerPlayer p) eased(p);
    }

    /** The killer of an Eye or a Seeker: one Mark less. */
    static void eased(ServerPlayer p) {
        if (Mark.get(p) <= 0 || !HuntState.on(p.getServer())) return;
        int now = Mark.add(p, -1);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8F, 1.4F);
        Wisps.warn(p, Wisps.Kind.HUNT_EASED, now);
    }
}
