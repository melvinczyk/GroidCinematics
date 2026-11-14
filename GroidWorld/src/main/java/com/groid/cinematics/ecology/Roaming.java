package com.groid.cinematics.ecology;

import com.groid.cinematics.CineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GROID: roaming beasts (docs/proposals/BEAST_ECOLOGY.md, section 3). The gem-fed beasts live in the far-out lands only (past the orb distances), each in its
 * own habitat ({@link Habitats}): every 45 s a player out there may meet one (or its group) arriving 48-96 blocks off, out of sight, in a biome it belongs
 * to, by day or by night as it keeps, on the ground, in the water, in the air or in a cave. Never more than a couple near one player, never inside the
 * orb distance. A roamer nobody is near (no player within 160 blocks) leaves the world again, so the land does not fill up.
 */
public final class Roaming {
    public static final String TAG = "groid_roamer";
    private static final int CHECK_TICKS = 900;
    private static final int SWEEP_TICKS = 600;
    private static final double NEAR = 160;

    private Roaming() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(Roaming::tick);
        Temper.init();
        com.groid.cinematics.core.command.CineCommand.branch(EcologyCommands::command);
    }

    private static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        long now = server.getTickCount();
        if (now % SWEEP_TICKS == 0) sweep(server);
        if (now % CHECK_TICKS != 0 || !CineConfig.BEAST_ROAMING.get()) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.isSpectator() || !farOut(p)) continue;
            if (p.getRandom().nextDouble() >= CineConfig.BEAST_ROAM_CHANCE.get()) continue;
            if (nearby(p) >= CineConfig.BEAST_ROAM_NEARBY.get()) continue;
            arrive(p, null);
        }
    }

    /** Past the orb distance of the player's dimension (the far-out lands). */
    public static boolean farOut(ServerPlayer p) {
        ResourceKey<Level> dim = p.level().dimension();
        int far = dim == Level.NETHER ? CineConfig.ORB_FAR_NETHER.get() : dim == Level.END ? CineConfig.ORB_FAR_END.get() : CineConfig.ORB_FAR_OVERWORLD.get();
        return Math.max(Math.abs(p.getX()), Math.abs(p.getZ())) >= far;
    }

    private static int nearby(ServerPlayer p) {
        return p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(NEAR), en -> en.getTags().contains(TAG) && en.getTags().contains(TAG + "_lead")).size();
    }

    /** A roamer arrives near the player: a habitat matched by dimension, biome and time of day, or the one named. Returns what came, or empty. */
    public static Optional<String> arrive(ServerPlayer p, Habitats.Habitat only) {
        ServerLevel level = p.serverLevel();
        RandomSource r = p.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            double a = r.nextDouble() * Math.PI * 2, d = only != null ? 24 + r.nextDouble() * 12 : 48 + r.nextDouble() * 48;
            int x = Mth.floor(p.getX() + Math.cos(a) * d), z = Mth.floor(p.getZ() + Math.sin(a) * d);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            Holder<Biome> biome = level.getBiome(new BlockPos(x, Mth.floor(p.getY()), z));
            List<Habitats.Habitat> fits = new ArrayList<>();
            int total = 0;
            for (Habitats.Habitat h : Habitats.ALL) {
                if (only != null && h != only) continue;
                if (only == null && !(h.dim() == level.dimension() && h.time().fits(level) && h.lives(biome))) continue;
                if (type(h.id()) == null) continue;
                fits.add(h); total += h.weight();
            }
            if (fits.isEmpty()) continue;
            int pick = r.nextInt(total);
            Habitats.Habitat h = fits.get(0);
            for (Habitats.Habitat f : fits) { pick -= f.weight(); if (pick < 0) { h = f; break; } }
            BlockPos at = place(level, p, h.place(), x, z, r);
            if (at == null) continue;
            Mob lead = spawn(level, h.id(), at, r, true);
            if (lead == null) continue;
            int group = h.min() + r.nextInt(h.max() - h.min() + 1);
            for (int i = 1; i < group; i++) spawn(level, h.id(), at.offset(r.nextInt(9) - 4, 0, r.nextInt(9) - 4), r, false);
            if (h.escort() != null) {
                int n = h.escortMin() + r.nextInt(h.escortMax() - h.escortMin() + 1);
                for (int i = 0; i < n; i++) spawn(level, h.escort(), at.offset(r.nextInt(11) - 5, 0, r.nextInt(11) - 5), r, false);
            }
            return Optional.of(h.name() + " x" + group + (h.escort() != null ? " with escorts" : "") + " at " + at.toShortString());
        }
        return Optional.empty();
    }

    private static BlockPos place(ServerLevel level, ServerPlayer p, Habitats.Place place, int x, int z, RandomSource r) {
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (place == Habitats.Place.CAVE) {
            int py = Mth.floor(p.getY());
            for (int k = 0; k < 24; k++) {
                int y = py - 12 + r.nextInt(25);
                if (y >= surface - 8) continue;
                BlockPos b = new BlockPos(x, y, z);
                if (level.getBlockState(b.below()).isSolid() && open(level, b, 4) && !level.canSeeSky(b)) return b;
            }
            return null;
        }
        if (surface <= level.getMinBuildHeight() + 2) return null;                       // the End's void
        if (level.dimension() == Level.NETHER) {                                         // under the bedrock roof: find a floor near the player's height
            int py = Mth.floor(p.getY());
            for (int y = py + 16; y > py - 24; y--) {
                BlockPos b = new BlockPos(x, y, z);
                if (level.getBlockState(b.below()).isSolid() && open(level, b, 5) && level.getFluidState(b.below()).isEmpty()) return b;
            }
            return null;
        }
        BlockPos top = new BlockPos(x, surface, z);
        boolean water = level.getFluidState(top.below()).is(FluidTags.WATER);
        return switch (place) {
            case WATER -> water ? top.below() : null;
            case GROUND -> !water && open(level, top, 5) ? top : null;
            case SHORE -> open(level, top, 5) ? top : null;
            case AIR -> open(level, top.above(18), 6) ? top.above(18) : null;
            default -> null;
        };
    }

    private static boolean open(ServerLevel level, BlockPos b, int up) {
        for (int i = 0; i < up; i++) if (!level.getBlockState(b.above(i)).getCollisionShape(level, b.above(i)).isEmpty()) return false;
        return true;
    }

    private static Mob spawn(ServerLevel level, String id, BlockPos at, RandomSource r, boolean lead) {
        EntityType<?> t = type(id);
        if (t == null || !(t.create(level) instanceof Mob m)) return null;
        m.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, r.nextFloat() * 360F, 0F);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.NATURAL, null, null);
        m.setPersistenceRequired();          // ours to clear (sweep), not vanilla's despawn rules
        m.addTag(TAG);
        if (lead) m.addTag(TAG + "_lead");
        level.addFreshEntity(m);
        return m;
    }

    public static EntityType<?> type(String id) {
        ResourceLocation rl = new ResourceLocation("groidcinematics", id);
        return ForgeRegistries.ENTITY_TYPES.containsKey(rl) ? ForgeRegistries.ENTITY_TYPES.getValue(rl) : null;
    }

    /** Roamers with no player within 160 blocks go back into the wilds. */
    private static void sweep(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            List<Entity> gone = new ArrayList<>();
            for (Entity en : level.getAllEntities())
                if (en.getTags().contains(TAG) && en.isAlive() && (!(en instanceof Mob m) || m.getTarget() == null)
                        && level.getNearestPlayer(en, NEAR) == null) gone.add(en);
            gone.forEach(Entity::discard);
        }
    }

    static TagKey<Biome> tag(String s) {
        return TagKey.create(Registries.BIOME, new ResourceLocation(s));
    }
}
