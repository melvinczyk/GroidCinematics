package com.groid.cinematics.compat.legendary.obliterator.hunt;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.wisp.Wisps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>Annihilation Pursuers</b>, sent for a {@link Mark}ed player: the Space Station's own hound, tagged to its quarry. It comes through a rift
 * 40 to 60 blocks off, never gives up, and <b>follows through every dimension</b>: the player changes world and, a little later, one steps out
 * of a rift in the new one. At Mark 5 the <b>Hunt Alpha</b> comes too (twice the life and bite); killing it clears the Mark.
 */
public final class Pursuers {
    public static final String TAG = "GroidPursuer", OWNER = "GroidPursuerFor", ALPHA = "GroidAlpha";
    private static final ResourceLocation ID = new ResourceLocation("legendary_monsters", "annihilation_pursuer");
    private static final AttributeModifier ALPHA_LIFE = new AttributeModifier(UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e01"), "alpha life", 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier ALPHA_BITE = new AttributeModifier(UUID.fromString("5b0a7c11-6e1d-4d52-9a47-2c1d7a0b9e02"), "alpha bite", 0.6, AttributeModifier.Operation.MULTIPLY_TOTAL);

    /** Seconds between pursuers for each Mark. */
    private static final int[] EVERY = {0, 150, 110, 80, 55, 40};
    private static final Map<UUID, Long> NEXT = new HashMap<>();
    /** Every tagged pursuer that is loaded (so no wide searches). */
    private static final Set<Mob> LIVE = Collections.newSetFromMap(new WeakHashMap<>());

    private Pursuers() {}

    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(ID);
    }

    /** A scan has just raised the Mark: the first pursuer is due sooner than the usual gap. */
    public static void arm(ServerPlayer p, ServerLevel level, int mark) {
        long first = level.getGameTime() + 20L * Math.max(8, EVERY[Math.min(mark, 5)] / 3);
        NEXT.merge(p.getUUID(), first, Math::min);
    }

    /** The player's next pursuer comes {@code ticks} sooner (a Seeker Drone is tagging them). */
    public static void hasten(ServerPlayer p, long ticks) {
        NEXT.computeIfPresent(p.getUUID(), (k, v) -> v - ticks);
    }

    private static int wanted(int mark) {
        return mark <= 0 ? 0 : mark <= 2 ? 1 : 2;
    }

    // ------------------------------------------------------------------ the hunt, a second at a time

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.getGameTime() % 20 != 3) return;
        if (!CineConfig.on(CineConfig.HUNT) || !available()) return;
        long now = level.getGameTime();
        for (Mob m : new ArrayList<>(LIVE)) {
            if (m.level() != level || m.isRemoved()) continue;
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(UUID.fromString(m.getPersistentData().getString(OWNER)));
            if (owner == null || !owner.isAlive() || owner.level() != level || Mark.get(owner) <= 0) {
                vanish(level, m);                                          // its quarry is gone, elsewhere (a fresh one is sent there) or free
            } else if (m.getTarget() != owner) m.setTarget(owner);
        }
        for (ServerPlayer p : level.players()) {
            int mark = Mark.get(p);
            if (mark <= 0 || p.isSpectator() || p.isCreative()) continue;
            int have = mine(level, p).size();
            if (have >= wanted(mark) || now < NEXT.getOrDefault(p.getUUID(), 0L)) continue;
            if (mark >= Mark.MAX && !hasAlpha(level, p)) {
                if (spawn(level, p, true) != null) Wisps.warn(p, Wisps.Kind.HUNT_PURSUER);
            } else if (spawn(level, p, false) != null) {
                Wisps.warn(p, Wisps.Kind.HUNT_PURSUER);
            }
            NEXT.put(p.getUUID(), now + 20L * EVERY[mark]);
        }
    }

    private static List<Mob> mine(ServerLevel level, ServerPlayer p) {
        String id = p.getStringUUID();
        List<Mob> out = new ArrayList<>();
        for (Mob m : LIVE) if (m.level() == level && m.isAlive() && id.equals(m.getPersistentData().getString(OWNER))) out.add(m);
        return out;
    }

    private static boolean hasAlpha(ServerLevel level, ServerPlayer p) {
        for (Mob m : mine(level, p)) if (m.getPersistentData().getBoolean(ALPHA)) return true;
        return false;
    }

    // ------------------------------------------------------------------ crossing worlds

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !CineConfig.on(CineConfig.HUNT) || p.getServer() == null) return;
        int mark = Mark.get(p);
        if (mark <= 0) return;
        String id = p.getStringUUID();
        for (ServerLevel other : p.getServer().getAllLevels()) {
            if (other == p.level()) continue;
            for (Mob m : new ArrayList<>(LIVE)) if (m.level() == other && id.equals(m.getPersistentData().getString(OWNER))) vanish(other, m);
        }
        // it knows where you went: 12, 10, 8, 6 or 4 seconds after the crossing
        NEXT.put(p.getUUID(), p.level().getGameTime() + 20L * (14 - 2 * mark));
        Wisps.warn(p, Wisps.Kind.HUNT_CROSSING);
    }

    // ------------------------------------------------------------------ coming, going

    /** One Pursuer (or, {@code alpha}, the Hunt Alpha) out of a rift 40 to 60 blocks from {@code p}. Null if no floor was found. */
    public static Mob spawn(ServerLevel level, ServerPlayer p, boolean alpha) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(ID);
        if (type == null) return null;
        for (int tries = 0; tries < 30; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 40 + level.random.nextDouble() * 20;
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = floor(level, p, x, z);
            if (at == null || !(type.create(level) instanceof Mob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - at.getZ(), p.getX() - at.getX())) - 90), 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            var tag = m.getPersistentData();
            tag.putBoolean(TAG, true);
            tag.putString(OWNER, p.getStringUUID());
            if (alpha) {
                tag.putBoolean(ALPHA, true);
                var life = m.getAttribute(Attributes.MAX_HEALTH);
                if (life != null) life.addPermanentModifier(ALPHA_LIFE);
                m.setHealth(m.getMaxHealth());
                var bite = m.getAttribute(Attributes.ATTACK_DAMAGE);
                if (bite != null) bite.addPermanentModifier(ALPHA_BITE);
                m.setCustomName(Component.literal("The Hunt Alpha"));
                m.setCustomNameVisible(true);
            }
            m.setTarget(p);
            level.addFreshEntity(m);
            LIVE.add(m);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, m.getX(), m.getY() + 1.4, m.getZ(), 60, 0.5, 1.0, 0.5, 0.15);
            level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + 1.4, m.getZ(), 20, 0.4, 0.9, 0.4, 0.05);
            level.playSound(null, at, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.5F, 1.3F);
            return m;
        }
        return null;
    }

    private static void vanish(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, m.getX(), m.getY() + 1.4, m.getZ(), 30, 0.4, 0.9, 0.4, 0.1);
        m.discard();
    }

    /** Open floor at (x, z): the surface in the Overworld, any floor within reach of the player elsewhere (the End's islands included). */
    static BlockPos floor(ServerLevel level, ServerPlayer p, int x, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) return null;
        for (int y = p.getBlockY() + 10; y > p.getBlockY() - 14; y--) {
            BlockPos b = new BlockPos(x, y, z);
            if (ok(level, b)) return b;
        }
        return null;
    }

    private static boolean ok(ServerLevel level, BlockPos b) {
        return level.getFluidState(b.below()).isEmpty() && !level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty()
                && level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
                && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty();
    }

    @SubscribeEvent
    public static void onJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob m && !event.getLevel().isClientSide && m.getPersistentData().getBoolean(TAG)) LIVE.add(m);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob m) || m.level().isClientSide || !m.getPersistentData().getBoolean(ALPHA)) return;
        if (m.level() instanceof ServerLevel level) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(UUID.fromString(m.getPersistentData().getString(OWNER)));
            if (p == null) return;
            Mark.set(p, 0);
            NEXT.remove(p.getUUID());
            p.displayClientMessage(Component.literal("The Hunt is over."), true);
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 0.7F);
        }
    }
}
