package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.wisp.Wisps;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>Watchers</b>: Wandering Eyes (the Space Station's own scouts) set drifting through the End, and, rarely, the Nether and the
 * Overworld's night sky. A Watcher never attacks. One that keeps a player in sight (at most {@code huntSight} blocks, a clear line) for
 * {@code huntScanSeconds} puts a {@link Mark} on them. Break the line, kill it, or go unseen and the scan falls back.
 */
public final class Watchers {
    public static final String TAG = "GroidWatcher";
    private static final ResourceLocation EYE = new ResourceLocation("legendary_monsters", "wandering_eye");
    private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.44F, 0.76F, 0.35F), 1.1F);

    private static final class Scan {
        UUID player;
        int ticks;
        long cool;
        Vec3 goal;
    }

    private static final Map<UUID, Scan> SCANS = new HashMap<>();

    private Watchers() {}

    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(EYE);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || !CineConfig.on(CineConfig.HUNT) || !available()) return;
        long now = level.getGameTime();
        if (now % 20 == 7) for (ServerPlayer p : level.players()) if (eligible(p)) trySpawn(level, p);
        for (ServerPlayer p : level.players()) {
            if (!eligible(p)) continue;
            for (Mob eye : eyesAround(level, p, 96)) tick(level, eye, now);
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
            chance = 0.06;
            cap = 3;
        } else if (level.dimension() == Level.NETHER) {
            chance = 0.006;
            cap = 1;
        } else if (level.dimension() == Level.OVERWORLD && !level.isDay() && p.getY() > 90) {
            chance = 0.004;
            cap = 1;
        } else return;
        if (Mark.get(p) >= Mark.MAX || eyesAround(level, p, 110).size() >= cap || level.random.nextDouble() > chance) return;
        spawn(level, p, 45, 70);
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
            if (!level.noCollision(eye) || !level.hasChunkAt(eye.blockPosition())) continue;
            eye.finalizeSpawn(level, level.getCurrentDifficultyAt(eye.blockPosition()), MobSpawnType.TRIGGERED, null, null);
            eye.setPersistenceRequired();
            eye.setNoAi(true);
            eye.setNoGravity(true);
            eye.getPersistentData().putBoolean(TAG, true);
            level.addFreshEntity(eye);
            return eye;
        }
        return null;
    }

    // ------------------------------------------------------------------ one Watcher

    private static void tick(ServerLevel level, Mob eye, long now) {
        Scan s = SCANS.computeIfAbsent(eye.getUUID(), k -> new Scan());
        ServerPlayer target = null;
        for (ServerPlayer p : level.players()) {
            if (!eligible(p)) continue;
            double sight = Mark.veiled(p, now) ? Math.min(15, CineConfig.HUNT_SIGHT.get()) : CineConfig.HUNT_SIGHT.get();
            if (eye.distanceTo(p) > sight || !seen(eye, p)) continue;
            if (target == null || p.getUUID().equals(s.player)) target = p;
        }
        int need = (int) Math.round(CineConfig.HUNT_SCAN_SECONDS.get() * 20) * (target != null && Mark.veiled(target, now) ? 2 : 1);
        if (now < s.cool || target == null) {
            if (s.ticks > 0) s.ticks = Math.max(0, s.ticks - 2);
            wander(level, eye, s);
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
            s.cool = now + 20 * 25;                                         // it has its answer; it drifts off for a while
            s.goal = eye.position().add(eye.position().subtract(target.position()).normalize().scale(30));
            int mark = Mark.add(target, 1);
            level.playSound(null, target.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 1.0F, 0.6F);
            level.sendParticles(GREEN, target.getX(), target.getY() + 1, target.getZ(), 40, 0.5, 0.9, 0.5, 0.02);
            Wisps.warn(target, Wisps.Kind.HUNT_SCANNED, eye, mark);
            Pursuers.arm(target, level, mark);
        }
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

    private static void wander(ServerLevel level, Mob eye, Scan s) {
        if (s.goal == null || eye.position().distanceToSqr(s.goal) < 4) {
            s.goal = eye.position().add((level.random.nextDouble() - 0.5) * 40, (level.random.nextDouble() - 0.5) * 10, (level.random.nextDouble() - 0.5) * 40);
        }
        Vec3 d = s.goal.subtract(eye.position());
        Vec3 step = d.normalize().scale(0.06);
        Vec3 next = eye.position().add(step);
        eye.setYRot((float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90));
        eye.setYHeadRot(eye.getYRot());
        eye.setXRot(0);
        eye.setPos(next);                                                  // it drifts, through nothing: a blocked step picks a new goal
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

    // ------------------------------------------------------------------ what one leaves

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob eye) || !eye.getPersistentData().getBoolean(TAG) || eye.level().isClientSide) return;
        SCANS.remove(eye.getUUID());
        int mark = event.getSource().getEntity() instanceof net.minecraft.world.entity.player.Player pl ? Mark.get(pl) : 0;
        if (eye.getRandom().nextDouble() < 0.12 + 0.08 * mark) {
            event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(eye.level(), eye.getX(), eye.getY(), eye.getZ(),
                    new net.minecraft.world.item.ItemStack(NullEye.ITEM.get())));
        }
    }
}
