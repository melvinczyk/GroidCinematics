package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.RogueSummon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Helvar's Soul Riders: his top knights, sent for a player who has hurt his host. A rider comes mounted ({@code geckolib.host.SoulRider}),
 * hunts its one player across the world without rest and drinks their soul; when its mount is felled the knight on it ({@code
 * RiderKnight}) is thrown clear and fights on foot. Nothing here touches GeckoLib: the bodies are found by registry name, so without it
 * there are no riders.
 *
 * <p><b>Heat.</b> Every one of his that a player kills warms them (a Standard-Bearer far more); the warmer, the likelier a rider is sent
 * ({@link CineConfig#RIDER_CHANCE} each second per hundred heat, at most one per {@link CineConfig#RIDER_COOLDOWN} minutes); sending one spends the heat.
 * <p><b>Soul debt.</b> What a rider drinks is taken off the player's maximum health ({@link #DEBT_HEARTS} per drink, up to
 * {@link #MAX_DEBT}), for {@link #DEBT_TICKS} unless it is drunk again. It is paid back the moment the knight falls.
 */
public final class SoulRiders {
    public static final String RIDER = "groidcinematics:soul_rider", KNIGHT = "groidcinematics:soul_rider_knight";
    public static final String TAG = "GroidRider", TARGET = "GroidRiderTarget", HEAT = "GroidRiderHeat", NEXT = "GroidRiderNext", ACTIVE = "GroidRiderActive";
    public static final String DEBT = "GroidSoulDebt", DEBT_UNTIL = "GroidSoulDebtUntil";
    public static final int DEBT_TICKS = 20 * 120, MAX_DEBT = 5;
    public static final double DEBT_HEARTS = 1.0;                       // hearts (2 health) per drink
    private static final UUID DEBT_ID = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1109");

    /** Every rider body in the world (the mounted and the knight), weakly held. */
    private static final Set<Mob> LIVE = Collections.newSetFromMap(new WeakHashMap<>());

    private SoulRiders() {}

    // ------------------------------------------------------------------ heat and the hunt

    /** The player has hurt his host: {@code amount} of heat (1 for a soldier, a dozen for a Standard). */
    public static void heat(ServerPlayer p, int amount) {
        if (p.isCreative() || p.isSpectator()) return;
        p.getPersistentData().putInt(HEAT, Math.min(400, p.getPersistentData().getInt(HEAT) + amount));
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide() && e.getEntity() instanceof Mob m && m.getPersistentData().getBoolean(TAG)) LIVE.add(m);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0) return;
        MinecraftServer server = e.getServer();
        long now = server.overworld().getGameTime();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            applyDebt(p, now);
            if (!CineConfig.ENABLED.get() || !CineConfig.HELVAR_WATCH.get() || !(p.level() instanceof ServerLevel level)) continue;
            double chance = CineConfig.RIDER_CHANCE.get();
            int heat = p.getPersistentData().getInt(HEAT);
            if (chance <= 0 || heat < CineConfig.RIDER_MIN_HEAT.get() || heat <= 0 || p.isCreative() || p.isSpectator() || level.getDifficulty() == Difficulty.PEACEFUL) continue;
            if (level.dimension() != Level.NETHER && (level.dimension() != Level.OVERWORLD || level.isDay())) continue;
            if (now < p.getPersistentData().getLong(NEXT) || active(level, p) != null || level.random.nextDouble() >= chance * heat / 100.0) continue;
            hunt(level, p);
        }
        // a rider with no one left to hunt rides off: nobody within a long way for a long while
        for (var it = LIVE.iterator(); it.hasNext(); ) {
            Mob m = it.next();
            if (m.isRemoved() || !(m.level() instanceof ServerLevel level)) { it.remove(); continue; }
            Player near = level.getNearestPlayer(m, 192);
            int far = near == null || near.isSpectator() ? m.getPersistentData().getInt("GroidRiderAlone") + 1 : 0;
            m.getPersistentData().putInt("GroidRiderAlone", far);
            if (far > 150) {
                level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 2, m.getZ(), 30, 0.8, 1.5, 0.8, 0.05);
                m.discard();
                it.remove();
            }
        }
    }

    /** The rider (mounted or on foot) now hunting this player, or null. */
    public static Mob active(ServerLevel level, Player p) {
        String id = p.getPersistentData().getString(ACTIVE);
        if (id.isEmpty()) return null;
        try {
            Entity e = level.getEntity(UUID.fromString(id));
            if (e instanceof Mob m && m.isAlive()) return m;
        } catch (IllegalArgumentException ignored) {
        }
        return null;
    }

    /** Sends a mounted Soul Rider for {@code p}, riding in from afar. False if no ground could be found. */
    public static boolean hunt(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 46, 64, true);
    }

    /** Testing: the mounted rider rises close enough to see the whole rising. */
    public static boolean huntNear(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 18, 22, true);
    }

    /** The dismounted knight, a few blocks ahead (testing). */
    public static boolean spawnKnight(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, KNIGHT, 10, 14, false);
    }

    private static boolean spawn(ServerLevel level, ServerPlayer p, String id, double near, double far, boolean omen) {
        var key = new ResourceLocation(id);
        if (level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER) return false;          // his reach: the Overworld and the Nether, no further
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(key)) return false;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(key);
        for (int tries = 0; tries < 40; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = floor(level, p, x, z);
            if (at == null || (omen && !RogueSummon.wild(level, p, at)) || !(type.create(level) instanceof Mob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - at.getZ(), p.getX() - at.getX())) - 90), 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            m.getPersistentData().putBoolean(TAG, true);
            m.getPersistentData().putString(TARGET, p.getStringUUID());
            m.setTarget(p);
            level.addFreshEntity(m);
            LIVE.add(m);
            claim(p, m);
            p.getPersistentData().putInt(HEAT, 0);
            p.getPersistentData().putLong(NEXT, level.getGameTime() + 20L * 60 * CineConfig.RIDER_COOLDOWN.get());
            if (omen) {
                // he sends them as he sends his envoys: the seal burns, the ground quakes, and it climbs out of the earth in a pillar of soul-fire
                RogueSummon.rise(level, m, at.getY(), p.getUUID(), false, 1.7F);
                p.displayClientMessage(Component.literal("Something is riding for you.").withStyle(net.minecraft.ChatFormatting.DARK_AQUA, net.minecraft.ChatFormatting.ITALIC), true);
            }
            return true;
        }
        return false;
    }

    /** Hands the hunt to a body (the knight takes it over from the mount). */
    public static void claim(Player p, Mob m) {
        p.getPersistentData().putString(ACTIVE, m.getStringUUID());
    }

    /** Where a rider can stand near (x, z): the surface in the Overworld, any open floor within reach of the player elsewhere. */
    private static BlockPos floor(ServerLevel level, ServerPlayer p, int x, int z) {
        if (level.dimension() == Level.OVERWORLD) {
            BlockPos s = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            return clear(level, s) ? s : null;
        }
        int y0 = p.getBlockY() + 12;
        for (int y = y0; y > p.getBlockY() - 14; y--) {
            BlockPos b = new BlockPos(x, y, z);
            if (!level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty() && clear(level, b)) return b;
        }
        return null;
    }

    private static boolean clear(ServerLevel level, BlockPos b) {
        if (!level.getFluidState(b.below()).isEmpty() || level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty()) return false;
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                for (int dy = 0; dy < 6; dy++) {
                    BlockPos c = b.offset(dx, dy, dz);
                    if (!level.getBlockState(c).getCollisionShape(level, c).isEmpty()) return false;
                }
        return true;
    }

    /** The nearest player a rider may hunt within {@code reach}, or null. */
    public static ServerPlayer prey(ServerLevel level, Mob rider, double reach) {
        ServerPlayer best = null;
        double bd = reach * reach;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE || !p.isAlive()) continue;
            double d = p.distanceToSqr(rider);
            if (d < bd) {
                bd = d;
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ soul debt

    /** One more drink taken from {@code v}: a heart off their maximum, for a while longer. */
    public static void debt(LivingEntity v, long now) {
        if (!(v instanceof ServerPlayer p)) return;
        var d = p.getPersistentData();
        d.putInt(DEBT, Math.min(MAX_DEBT, d.getInt(DEBT) + 1));
        d.putLong(DEBT_UNTIL, now + DEBT_TICKS);
        applyDebt(p, now);
    }

    /** The debt is paid: the knight has fallen (or the rider gave up). */
    public static void forgive(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.getPersistentData().putInt(DEBT, 0);
            applyDebt(p, server.overworld().getGameTime());
        }
    }

    /** Keeps the player's maximum health at what they owe (also after a respawn or a relog). */
    private static void applyDebt(ServerPlayer p, long now) {
        AttributeInstance max = p.getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        var d = p.getPersistentData();
        int stacks = d.getInt(DEBT);
        if (stacks > 0 && now >= d.getLong(DEBT_UNTIL)) {
            stacks = 0;
            d.putInt(DEBT, 0);
        }
        AttributeModifier old = max.getModifier(DEBT_ID);
        double want = -2.0 * DEBT_HEARTS * stacks;
        if (stacks == 0) {
            if (old != null) max.removeModifier(DEBT_ID);
        } else if (old == null || old.getAmount() != want) {
            if (old != null) max.removeModifier(DEBT_ID);
            max.addTransientModifier(new AttributeModifier(DEBT_ID, "helvar_soul_debt", want, AttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    /** What a hunted player is owed in the hunt's eyes: is this the one it is after? */
    public static boolean hunts(Mob rider, Entity who) {
        return who.getStringUUID().equals(rider.getPersistentData().getString(TARGET));
    }

    public static Vec3 forward(Entity e) {
        return Vec3.directionFromRotation(0, e.getYRot());
    }
}
