package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.RogueSummon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Comparator;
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
 * <p><b>The hunt does not end.</b> Once sent, a rider is tracked every second ({@link #track}): its chunks are kept loaded wherever it is, past
 * 110 blocks it rides the soul road ({@code RiderBoss#soulRoad}) toward the player, if the player crosses to the other dimension it follows
 * through after a few seconds, and it only rides off if the player logs out or leaves his reach. Run, and it will still arrive.
 * <p><b>Soul debt.</b> What a rider drinks is taken off the player's maximum health ({@code riderDebtHearts} per drink, up to
 * {@code riderMaxDebt}), for {@code riderDebtSeconds} unless it is drunk again. It is paid back the moment the knight falls.
 */
public final class SoulRiders {
    public static final String RIDER = "groidcinematics:soul_rider", KNIGHT = "groidcinematics:soul_rider_knight",
            PALE_RIDER = "groidcinematics:pale_soul_rider", PALE_KNIGHT = "groidcinematics:pale_soul_rider_knight";
    public static final String TAG = "GroidRider", TARGET = "GroidRiderTarget", HEAT = "GroidRiderHeat", NEXT = "GroidRiderNext", ACTIVE = "GroidRiderActive", HEAT_COOL_AT = "GroidRiderHeatCoolAt";
    public static final String DEBT = "GroidSoulDebt", DEBT_UNTIL = "GroidSoulDebtUntil";
    public static final String LAST_POS = "GroidRiderAt", LAST_DIM = "GroidRiderDim", LOST = "GroidRiderLost", ELSEWHERE = "GroidRiderElsewhere", HEARD = "GroidRiderHeard", HOUNDED = "GroidRiderHounded";
    /** Keeps a rider's chunks loaded (and ticking) while it hunts, wherever it is. */
    private static final TicketType<ChunkPos> HUNT_TICKET = TicketType.create("groid_rider", Comparator.comparingLong(ChunkPos::toLong), 60);
    private static final UUID DEBT_ID = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1109");

    /** Every rider body in the world (the mounted and the knight), weakly held. */
    private static final Set<Mob> LIVE = Collections.newSetFromMap(new WeakHashMap<>());

    private SoulRiders() {}

    // ------------------------------------------------------------------ heat and the hunt

    /** The player has hurt his host: {@code amount} of heat (1 for a soldier, a dozen for a Standard). */
    public static void heat(ServerPlayer p, int amount) {
        if (p.isCreative() || p.isSpectator()) return;
        int before = p.getPersistentData().getInt(HEAT), after = Math.min(400, before + amount), need = CineConfig.RIDER_MIN_HEAT.get();
        p.getPersistentData().putInt(HEAT, after);
        // the Wisp says so when he starts to notice (half way) and when he has (a rider may come)
        if (need > 0 && before < need && after >= need) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.HOT);
        else if (paleReady(after) && !paleReady(before)) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.PALEHEAT);
        else if (need > 1 && before < need / 2 && after >= need / 2) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.WARM);
    }

    /** Is {@code heat} enough for the rider sent to be the Pale Rider? */
    public static boolean paleReady(int heat) {
        return CineConfig.PALE_ENABLED.get() && heat >= Math.max(CineConfig.RIDER_MIN_HEAT.get() + 1, CineConfig.PALE_MIN_HEAT.get());
    }

    /** How warm Helvar's attention on this player is (see {@link CineConfig#RIDER_MIN_HEAT}). */
    public static int heatOf(Player p) {
        return p.getPersistentData().getInt(HEAT);
    }

    /** Ticks before another rider may be sent for this player (0: none to wait for). */
    public static long waitTicks(ServerPlayer p) {
        return Math.max(0, p.getPersistentData().getLong(NEXT) - p.getServer().overworld().getGameTime());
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
            cool(p, now);
            if (CineConfig.ENABLED.get()) track(server, p);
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
            boolean lonely = near == null || near.isSpectator();
            if (lonely && hunted(server, m)) lonely = false;                    // its player is out there somewhere: it is on the road
            int far = lonely ? m.getPersistentData().getInt("GroidRiderAlone") + 1 : 0;
            m.getPersistentData().putInt("GroidRiderAlone", far);
            if (far > 150) {
                level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 2, m.getZ(), 30, 0.8, 1.5, 0.8, 0.05);
                m.discard();
                it.remove();
            }
        }
    }

    /** Helvar's attention wanders: each minute a little heat goes ({@link CineConfig#HEAT_COOL}). */
    private static void cool(ServerPlayer p, long now) {
        var data = p.getPersistentData();
        long next = data.getLong(HEAT_COOL_AT);
        if (next == 0 || now < next) {
            if (next == 0) data.putLong(HEAT_COOL_AT, now + 20 * 60);
            return;
        }
        data.putLong(HEAT_COOL_AT, now + 20 * 60);
        int cool = CineConfig.HEAT_COOL.get(), heat = data.getInt(HEAT);
        if (cool > 0 && heat > 0) data.putInt(HEAT, Math.max(0, heat - cool));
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

    /** Is this rider's player online in a dimension it can follow them in? */
    private static boolean hunted(MinecraftServer server, Mob rider) {
        try {
            ServerPlayer p = server.getPlayerList().getPlayer(UUID.fromString(rider.getPersistentData().getString(TARGET)));
            return p != null && p.isAlive() && !p.isSpectator();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** The rider hunting {@code p}, in whatever dimension it is loaded in. */
    private static Mob find(MinecraftServer server, Player p) {
        String id = p.getPersistentData().getString(ACTIVE);
        if (id.isEmpty()) return null;
        try {
            UUID u = UUID.fromString(id);
            for (ServerLevel l : server.getAllLevels()) if (l.getEntity(u) instanceof Mob m) return m;
        } catch (IllegalArgumentException ignored) {
        }
        return null;
    }

    /**
     * Once a second, for a player a rider is hunting: keep it loaded, call it across the map, follow them through the portal, and let them hear it
     * coming.
     */
    private static void track(MinecraftServer server, ServerPlayer p) {
        var data = p.getPersistentData();
        if (data.getString(ACTIVE).isEmpty() || !p.isAlive() || p.isSpectator()) return;
        Mob r = find(server, p);
        if (r == null) {
            // not loaded (a restart, or its chunk was let go): wake the chunk it was last seen in, and if nothing is there for half a minute it is gone
            ServerLevel at = data.contains(LAST_DIM) ? server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new ResourceLocation(data.getString(LAST_DIM)))) : null;
            if (at != null) at.getChunkSource().addRegionTicket(HUNT_TICKET, new ChunkPos(BlockPos.of(data.getLong(LAST_POS))), 2, new ChunkPos(BlockPos.of(data.getLong(LAST_POS))));
            if (data.getInt(LOST) + 1 > 30) {
                data.putString(ACTIVE, "");
                data.putInt(LOST, 0);
            } else data.putInt(LOST, data.getInt(LOST) + 1);
            return;
        }
        data.putInt(LOST, 0);
        if (!(r.level() instanceof ServerLevel rl) || !r.isAlive()) return;
        ChunkPos cp = new ChunkPos(r.blockPosition());
        rl.getChunkSource().addRegionTicket(HUNT_TICKET, cp, 2, cp);
        data.putLong(LAST_POS, r.blockPosition().asLong());
        data.putString(LAST_DIM, rl.dimension().location().toString());
        if (rl != p.level()) {
            // they went through a portal: after a few seconds it comes after them, as it was (same health), out of the ground near them
            int gone = data.getInt(ELSEWHERE) + 1;
            data.putInt(ELSEWHERE, gone);
            if (gone >= 5 && p.level() instanceof ServerLevel pl && pl.getDifficulty() != Difficulty.PEACEFUL) {
                float frac = r.getHealth() / r.getMaxHealth();
                String kind = ForgeRegistries.ENTITY_TYPES.getKey(r.getType()).toString();
                boolean wasPale = r instanceof com.groid.cinematics.geckolib.host.RiderBoss rb && rb.isPale();
                Mob m = spawnMob(pl, p, kind, 60, 90, true, 40, true, wasPale);
                if (m == null) m = spawnMob(pl, p, kind, 20, 50, true, 40, true, wasPale);
                if (m != null) {                                                // else it tries again next second: it does not give up on you
                    rl.sendParticles(ParticleTypes.SOUL, r.getX(), r.getY() + 2, r.getZ(), 40, 0.8, 1.5, 0.8, 0.05);
                    r.discard();
                    m.setHealth(Math.max(1F, m.getMaxHealth() * frac));
                    data.putInt(ELSEWHERE, 0);
                }
            }
            return;
        }
        data.putInt(ELSEWHERE, 0);
        double d = r.distanceTo(p);
        if (r instanceof com.groid.cinematics.geckolib.host.RiderBoss boss && d > 110) boss.soulRoad(p);
        // and it sends its hounds ahead: two at a time, never more than three out for you, so that you are found before it is
        if (d > 45 && CineConfig.RIDER_HOUNDS.get() && p.level() instanceof ServerLevel pl2 && pl2.getGameTime() >= data.getLong(HOUNDED)
                && pl2.getDifficulty() != Difficulty.PEACEFUL && (pl2.dimension() == Level.OVERWORLD || pl2.dimension() == Level.NETHER)) {
            String me = p.getStringUUID();
            int out = pl2.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(160), m -> m.isAlive() && me.equals(m.getPersistentData().getString(Hounds.FOR)) && !m.getPersistentData().getBoolean(Hounds.EVENT)).size();
            data.putLong(HOUNDED, pl2.getGameTime() + 20L * 40);
            boolean paleR = r instanceof com.groid.cinematics.geckolib.host.RiderBoss rb2 && rb2.isPale();
            int cap = paleR ? 5 : 3, per = paleR ? 3 : 2;
            for (int i = 0; i < per && out + i < cap; i++) Hounds.spawn(pl2, p, 38, 54, 20L * CineConfig.RIDER_HOUND_SECONDS.get(), false, true);
            if (out < cap) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.HOUNDS);
        }
        // far off, you hear it: a neigh or a toll from its side, every so often
        if (d > 60 && p.level() instanceof ServerLevel pl && pl.getGameTime() - data.getLong(HEARD) > 20 * 14) {
            data.putLong(HEARD, pl.getGameTime());
            Vec3 way = r.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(26);
            BlockPos at = BlockPos.containing(p.getX() + way.x, p.getY(), p.getZ() + way.z);
            pl.playSound(null, at, r instanceof com.groid.cinematics.geckolib.host.SoulRider ? HostSfx.RIDER_NEIGH : SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1.4F, 0.55F);
            pl.sendParticles(ParticleTypes.SOUL, at.getX() + 0.5, p.getY() + 1.5, at.getZ() + 0.5, 12, 1.5, 1.0, 1.5, 0.03);
        }
    }

    /** Sends a mounted Soul Rider for {@code p}: it rises hundreds of blocks away and rides the soul road to them. Closer only if no ground that far would do. False if none could be found. */
    public static boolean hunt(ServerLevel level, ServerPlayer p) {
        boolean pale = paleReady(heatOf(p));
        return spawn(level, p, RIDER, 300, 420, true, 8, pale) || spawn(level, p, RIDER, 120, 200, true, 12, pale) || spawn(level, p, RIDER, 46, 64, true, 40, pale);
    }

    /** Testing: sends the Pale Rider whatever the player's heat. */
    public static boolean huntPale(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 300, 420, true, 8, true) || spawn(level, p, RIDER, 120, 200, true, 12, true) || spawn(level, p, RIDER, 46, 64, true, 40, true);
    }

    /** Testing: the Pale Rider rises close enough to see the whole rising. */
    public static boolean huntPaleNear(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 18, 22, true, 40, true);
    }

    /** Testing: the mounted rider rises close enough to see the whole rising. */
    public static boolean huntNear(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 18, 22, true);
    }

    /** Testing: the mounted rider rises 360 to 400 blocks away, to be watched coming over the soul road. */
    public static boolean huntFar(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, RIDER, 360, 400, false);
    }

    /** The dismounted knight, a few blocks ahead (testing). */
    public static boolean spawnKnight(ServerLevel level, ServerPlayer p) {
        return spawn(level, p, KNIGHT, 10, 14, false);
    }

    private static boolean spawn(ServerLevel level, ServerPlayer p, String id, double near, double far, boolean omen) {
        return spawn(level, p, id, near, far, omen, 40);
    }

    private static boolean spawn(ServerLevel level, ServerPlayer p, String id, double near, double far, boolean omen, int tries) {
        return spawn(level, p, id, near, far, omen, tries, false);
    }

    private static boolean spawn(ServerLevel level, ServerPlayer p, String id, double near, double far, boolean omen, int tries, boolean pale) {
        return spawnMob(level, p, id, near, far, omen, tries, false, pale) != null;
    }

    /** {@code follow}: it is crossing after a player into a dimension (any dimension: once it has your scent, it does not matter where you go). */
    private static Mob spawnMob(ServerLevel level, ServerPlayer p, String id, double near, double far, boolean omen, int maxTries, boolean follow, boolean pale) {
        if (pale && !id.contains("pale_")) id = id.replace("soul_rider", "pale_soul_rider");                      // the Pale Rider is its own entity
        var key = new ResourceLocation(id);
        if (!follow && level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER) return null;          // it is only sent in the Overworld and the Nether
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(key)) return null;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(key);
        for (int tries = 0; tries < maxTries; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = floor(level, p, x, z);
            if (at == null || !(type.create(level) instanceof Mob m)) continue;
            if (pale && m instanceof com.groid.cinematics.geckolib.host.RiderBoss rb) rb.makePale();   // enlarge first: the box we test is the box it will wear
            Vec3 spot = Land.stand(level, m, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 8);
            if (spot == null || (omen && !RogueSummon.wild(level, p, BlockPos.containing(spot)))) continue;
            m.moveTo(spot.x, spot.y, spot.z, (float) (Math.toDegrees(Math.atan2(p.getZ() - spot.z, p.getX() - spot.x)) - 90), 0);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(spot)), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            m.getPersistentData().putBoolean(TAG, true);
            m.getPersistentData().putString(TARGET, p.getStringUUID());
            m.setTarget(p);
            level.addFreshEntity(m);
            LIVE.add(m);
            claim(p, m);
            // far from anyone, its chunk would be let go the moment it was made: hold it, and remember where
            ChunkPos home = new ChunkPos(BlockPos.containing(spot));
            level.getChunkSource().addRegionTicket(HUNT_TICKET, home, 2, home);
            p.getPersistentData().putLong(LAST_POS, BlockPos.containing(spot).asLong());
            p.getPersistentData().putString(LAST_DIM, level.dimension().location().toString());
            p.getPersistentData().putInt(HEAT, 0);
            p.getPersistentData().putLong(NEXT, level.getGameTime() + 20L * 60 * (pale ? Math.max(CineConfig.PALE_COOLDOWN.get(), CineConfig.RIDER_COOLDOWN.get()) : CineConfig.RIDER_COOLDOWN.get()));
            if (omen) {
                // he sends them as he sends his envoys: the seal burns, the ground quakes, and it climbs out of the earth in a pillar of soul-fire
                RogueSummon.rise(level, m, spot.y, p.getUUID(), false, 1.7F);
                com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, pale ? com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.PALE : com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.RIDER);
                boolean afar = m.distanceTo(p) > 150;
                if (pale) {
                    // the ground shakes and the world goes dark with ash and soul-light, and then lifts: something very large is coming
                    if (CineConfig.PALE_OMEN.get()) com.groid.cinematics.net.CineNetwork.send(p, new com.groid.cinematics.net.CineNetwork.PaleOmen(follow ? 0.5F : 1F));
                    level.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.8F, 0.4F);
                }                                                                       // no words on the screen: the Wisp says it
                if (afar) {
                    // the dread arrives long before the rider does: a toll from nowhere, and the sky holds its breath
                    level.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.55F, 0.45F);
                    level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.5F);
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 60, 0, true, false));
                }
            }
            return m;
        }
        return null;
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
        d.putInt(DEBT, Math.min(CineConfig.RIDER_MAX_DEBT.get(), d.getInt(DEBT) + 1));
        d.putLong(DEBT_UNTIL, now + 20L * CineConfig.RIDER_DEBT_SECONDS.get());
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
        double want = -2.0 * CineConfig.RIDER_DEBT_HEARTS.get() * stacks;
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
